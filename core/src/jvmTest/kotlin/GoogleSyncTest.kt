import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.Instant
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import ua.syt0r.kanji.core.backup.BackupInfo
import ua.syt0r.kanji.core.backup.BackupManager
import ua.syt0r.kanji.core.file.PlatformFile
import ua.syt0r.kanji.core.file.PlatformFileHandler
import ua.syt0r.kanji.core.logger.LoggerConfiguration
import ua.syt0r.kanji.core.suspended_property.SuspendedProperty
import ua.syt0r.kanji.core.sync.CurrentSyncDataVersion
import ua.syt0r.kanji.core.sync.DefaultSyncManager
import ua.syt0r.kanji.core.sync.JvmSyncSafetyBackupFileProvider
import ua.syt0r.kanji.core.sync.SyncBackupFileProvider
import ua.syt0r.kanji.core.sync.SyncConflictResolveStrategy
import ua.syt0r.kanji.core.sync.SyncDataDiffType
import ua.syt0r.kanji.core.sync.SyncDataSummary
import ua.syt0r.kanji.core.sync.SyncFeatureState
import ua.syt0r.kanji.core.sync.SyncIntent
import ua.syt0r.kanji.core.sync.SyncSafetyBackupEntry
import ua.syt0r.kanji.core.sync.SyncSafetyBackupFileProvider
import ua.syt0r.kanji.core.sync.SyncSafetyBackupRetention
import ua.syt0r.kanji.core.sync.SyncState
import ua.syt0r.kanji.core.sync.google.DefaultGoogleDriveSyncApi
import ua.syt0r.kanji.core.sync.google.GoogleAuthManager
import ua.syt0r.kanji.core.sync.google.GoogleAuthState
import ua.syt0r.kanji.core.sync.google.GoogleDriveSyncApi
import ua.syt0r.kanji.core.sync.google.JvmGoogleAuthTokenStorage
import ua.syt0r.kanji.core.sync.google.RemoteSyncFile
import ua.syt0r.kanji.core.sync.google.StoredGoogleAuthData
import ua.syt0r.kanji.core.sync.use_case.ApplyRemoteSyncDataUseCase
import ua.syt0r.kanji.core.sync.use_case.ApplySyncResult
import ua.syt0r.kanji.core.sync.use_case.CreateTrackingChangesSyncStateUseCase
import ua.syt0r.kanji.core.sync.use_case.DefaultApplyRemoteSyncDataUseCase
import ua.syt0r.kanji.core.sync.use_case.DefaultHandleSyncIntentUseCase
import ua.syt0r.kanji.core.sync.use_case.DefaultUploadSyncDataUseCase
import ua.syt0r.kanji.core.sync.use_case.GetLocalSyncDataInfoUseCase
import ua.syt0r.kanji.core.sync.use_case.GetLocalSyncDataSummaryUseCase
import ua.syt0r.kanji.core.sync.use_case.HandleSyncIntentUseCase
import ua.syt0r.kanji.core.sync.use_case.RefreshSyncStateUseCase
import ua.syt0r.kanji.core.sync.use_case.SyncStateRefreshResult
import ua.syt0r.kanji.core.sync.use_case.UploadSyncDataResult
import ua.syt0r.kanji.core.sync.use_case.UploadSyncDataUseCase
import ua.syt0r.kanji.core.sync.use_case.computeSyncDataDiffType
import ua.syt0r.kanji.core.sync.use_case.isSafeDirectUpload
import ua.syt0r.kanji.core.user_data.preferences.PreferencesContract
import ua.syt0r.kanji.core.user_data.preferences.PreferencesSyncDataInfo
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GoogleSyncTest {

    @BeforeTest
    fun setUp() {
        stopKoin()
        startKoin {
            modules(module { single { LoggerConfiguration(isEnabled = false) } })
        }
    }

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun `diffType detects equal, local newer, remote newer, unsupported, and conflicts safely`() {
        val base = PreferencesSyncDataInfo("id-1", CurrentSyncDataVersion, 1000L)
        val newer = PreferencesSyncDataInfo("id-1", CurrentSyncDataVersion, 2000L)
        val other = PreferencesSyncDataInfo("id-2", CurrentSyncDataVersion, 2000L)
        val future = PreferencesSyncDataInfo("id-1", CurrentSyncDataVersion + 1, 2000L)

        assertEquals(SyncDataDiffType.Equal, computeSyncDataDiffType(base, base, base))
        assertEquals(SyncDataDiffType.RemoteUnsupported, computeSyncDataDiffType(base, future, base))
        assertEquals(SyncDataDiffType.RemoteNewer, computeSyncDataDiffType(base, newer, base))
        assertEquals(SyncDataDiffType.LocalNewer, computeSyncDataDiffType(newer, base, base))

        // No cached sync state with differing remote => Conflict (never silently overwrite!)
        assertEquals(SyncDataDiffType.Incompatible, computeSyncDataDiffType(base, newer, null))
        assertEquals(SyncDataDiffType.Incompatible, computeSyncDataDiffType(newer, base, null))

        // Diverged local & remote since last sync => Conflict
        val remoteDiverged = PreferencesSyncDataInfo("id-1", CurrentSyncDataVersion, 2500L)
        assertEquals(SyncDataDiffType.Incompatible, computeSyncDataDiffType(newer, remoteDiverged, base))

        // Different dataIds => Conflict
        assertEquals(SyncDataDiffType.Incompatible, computeSyncDataDiffType(base, other, base))
    }

    @Test
    fun `isSafeDirectUpload blocks empty local, unknown remote summary, or shrinking counts`() {
        val empty = SyncDataSummary(decksCount = 0, reviewsCount = 0)
        val small = SyncDataSummary(decksCount = 2, reviewsCount = 50)
        val large = SyncDataSummary(decksCount = 5, reviewsCount = 200)

        assertFalse(isSafeDirectUpload(empty, empty))
        assertFalse(isSafeDirectUpload(empty, small))
        assertFalse(isSafeDirectUpload(large, null))
        assertFalse(isSafeDirectUpload(small, large))
        assertFalse(isSafeDirectUpload(SyncDataSummary(5, 100), SyncDataSummary(5, 200)))
        assertFalse(isSafeDirectUpload(SyncDataSummary(4, 300), SyncDataSummary(5, 200)))
        assertTrue(isSafeDirectUpload(large, small))
        assertTrue(isSafeDirectUpload(large, large))
    }

    @Test
    fun `autoSync is disabled on start and after practice`(): Unit = runBlocking {
        val receivedIntents = mutableListOf<SyncIntent>()
        val fakeAuth = object : GoogleAuthManager {
            override val state: StateFlow<GoogleAuthState> =
                MutableStateFlow(GoogleAuthState.SignedIn("user@example.com"))
            override val isConfigured: Boolean = true
            override fun signIn() = Unit
            override fun cancelSignIn() = Unit
            override fun signOut() = Unit
            override suspend fun getAccessToken(forceRefresh: Boolean) = Result.success("token")
            override suspend fun onAuthInvalidated() = Unit
        }
        val fakeHandler = object : HandleSyncIntentUseCase {
            override suspend fun invoke(coroutineScope: CoroutineScope, intent: SyncIntent): Flow<SyncState> {
                receivedIntents += intent
                return flowOf(SyncState.Idle)
            }
        }

        val syncManager = DefaultSyncManager(
            googleAuthManager = fakeAuth,
            handleSyncIntentUseCase = fakeHandler,
            dispatcher = Dispatchers.Unconfined
        )

        delay(50)
        val enabled = assertIs<SyncFeatureState.Enabled>(syncManager.state.value)
        assertEquals(SyncState.Idle, enabled.state.value)
        assertTrue(receivedIntents.isEmpty(), "Auto-sync on start/sign-in must not run")

        syncManager.syncAfterPractice()
        delay(50)
        assertTrue(receivedIntents.isEmpty(), "Auto-sync after practice must not run")
        Unit
    }

    @Test
    fun `empty local DB or NoRemoteData never uploads without confirmation showing counts`(): Unit = runBlocking {
        val local = PreferencesSyncDataInfo("id-1", CurrentSyncDataVersion, 2000L)
        val emptyLocalSummary = SyncDataSummary(decksCount = 0, reviewsCount = 0)
        val nonEmptyLocalSummary = SyncDataSummary(decksCount = 3, reviewsCount = 80)
        var uploadCalled = false
        var applyCalled = false

        fun makeHandler(refreshResult: SyncStateRefreshResult) = DefaultHandleSyncIntentUseCase(
            refreshSyncStateUseCase = object : RefreshSyncStateUseCase {
                override suspend fun invoke() = refreshResult
            },
            uploadSyncDataUseCase = object : UploadSyncDataUseCase {
                override suspend fun invoke(): UploadSyncDataResult {
                    uploadCalled = true
                    return UploadSyncDataResult.Success
                }
            },
            applyRemoteSyncDataUseCase = object : ApplyRemoteSyncDataUseCase {
                override suspend fun invoke(): ApplySyncResult {
                    applyCalled = true
                    return ApplySyncResult.Success
                }
            },
            createTrackingChangesSyncStateUseCase = object : CreateTrackingChangesSyncStateUseCase {
                override suspend fun invoke(coroutineScope: CoroutineScope) =
                    SyncState.TrackingChanges.WithRemoteData(MutableStateFlow(false))
            }
        )

        // 1. NoRemoteData + empty local -> ConfirmUpload conflict, never uploads directly
        val emptyNoRemoteHandler = makeHandler(
            SyncStateRefreshResult.NoRemoteData(
                localDataInfo = local,
                cachedDataInfo = null,
                localSummary = emptyLocalSummary
            )
        )
        val autoStates = emptyNoRemoteHandler(this, SyncIntent.AutoSync).toList()
        assertEquals(SyncState.Idle, autoStates.last())
        assertFalse(uploadCalled)

        val manualEmptyStates = emptyNoRemoteHandler(this, SyncIntent.Sync).toList()
        val emptyConflict = assertIs<SyncState.Conflict>(manualEmptyStates.last())
        assertEquals(SyncDataDiffType.ConfirmUpload, emptyConflict.diffType)
        assertEquals(emptyLocalSummary, emptyConflict.localSummary)
        assertNull(emptyConflict.remoteSummary)
        assertFalse(uploadCalled)

        // 2. NoRemoteData + non-empty local -> ConfirmUpload conflict showing counts before first upload
        val nonEmptyNoRemoteHandler = makeHandler(
            SyncStateRefreshResult.NoRemoteData(
                localDataInfo = local,
                cachedDataInfo = null,
                localSummary = nonEmptyLocalSummary
            )
        )
        val manualFirstUploadStates = nonEmptyNoRemoteHandler(this, SyncIntent.Sync).toList()
        val firstConflict = assertIs<SyncState.Conflict>(manualFirstUploadStates.last())
        assertEquals(SyncDataDiffType.ConfirmUpload, firstConflict.diffType)
        assertEquals(nonEmptyLocalSummary, firstConflict.localSummary)
        assertFalse(uploadCalled)

        // 3. LocalNewer but local is EMPTY over non-empty cloud -> ConfirmUpload, never silently uploads
        val remote = PreferencesSyncDataInfo("id-1", CurrentSyncDataVersion, 1000L)
        val remoteSummary = SyncDataSummary(decksCount = 4, reviewsCount = 250)
        val emptyOverRemoteHandler = makeHandler(
            SyncStateRefreshResult.WithRemoteData(
                diffType = SyncDataDiffType.LocalNewer,
                localDataInfo = local,
                cachedDataInfo = remote,
                remoteDataInfo = remote,
                localSummary = emptyLocalSummary,
                remoteSummary = remoteSummary
            )
        )
        val emptyOverRemoteStates = emptyOverRemoteHandler(this, SyncIntent.Sync).toList()
        val emptyOverRemoteConflict = assertIs<SyncState.Conflict>(emptyOverRemoteStates.last())
        assertEquals(SyncDataDiffType.ConfirmUpload, emptyOverRemoteConflict.diffType)
        assertEquals(emptyLocalSummary, emptyOverRemoteConflict.localSummary)
        assertEquals(remoteSummary, emptyOverRemoteConflict.remoteSummary)
        assertFalse(uploadCalled)

        // 4. LocalNewer with unknown (legacy) remote summary -> ConfirmUpload, never silently uploads
        val unknownRemoteHandler = makeHandler(
            SyncStateRefreshResult.WithRemoteData(
                diffType = SyncDataDiffType.LocalNewer,
                localDataInfo = local,
                cachedDataInfo = remote,
                remoteDataInfo = remote,
                localSummary = nonEmptyLocalSummary,
                remoteSummary = null
            )
        )
        val unknownRemoteStates = unknownRemoteHandler(this, SyncIntent.Sync).toList()
        val unknownConflict = assertIs<SyncState.Conflict>(unknownRemoteStates.last())
        assertEquals(SyncDataDiffType.ConfirmUpload, unknownConflict.diffType)
        assertNull(unknownConflict.remoteSummary)
        assertFalse(uploadCalled)

        // 5. LocalNewer with clearly growing non-empty local vs known remote -> allowed on manual Sync
        val safeGrowingHandler = makeHandler(
            SyncStateRefreshResult.WithRemoteData(
                diffType = SyncDataDiffType.LocalNewer,
                localDataInfo = local,
                cachedDataInfo = remote,
                remoteDataInfo = remote,
                localSummary = SyncDataSummary(decksCount = 4, reviewsCount = 260),
                remoteSummary = remoteSummary
            )
        )
        val safeStates = safeGrowingHandler(this, SyncIntent.Sync).toList()
        assertIs<SyncState.TrackingChanges.WithRemoteData>(safeStates.last())
        assertTrue(uploadCalled)
        assertFalse(applyCalled)
        Unit
    }

    @Test
    fun `never applies remote data without conflict dialog showing both sides counts`(): Unit = runBlocking {
        val local = PreferencesSyncDataInfo("id-1", CurrentSyncDataVersion, 1000L)
        val remote = PreferencesSyncDataInfo("id-1", CurrentSyncDataVersion, 2000L)
        val localSummary = SyncDataSummary(decksCount = 5, reviewsCount = 300)
        val remoteSummary = SyncDataSummary(decksCount = 0, reviewsCount = 0)
        var applyCalled = false
        var uploadCalled = false

        val handler = DefaultHandleSyncIntentUseCase(
            refreshSyncStateUseCase = object : RefreshSyncStateUseCase {
                override suspend fun invoke() = SyncStateRefreshResult.WithRemoteData(
                    diffType = SyncDataDiffType.RemoteNewer,
                    localDataInfo = local,
                    cachedDataInfo = local,
                    remoteDataInfo = remote,
                    localSummary = localSummary,
                    remoteSummary = remoteSummary
                )
            },
            uploadSyncDataUseCase = object : UploadSyncDataUseCase {
                override suspend fun invoke(): UploadSyncDataResult {
                    uploadCalled = true
                    return UploadSyncDataResult.Success
                }
            },
            applyRemoteSyncDataUseCase = object : ApplyRemoteSyncDataUseCase {
                override suspend fun invoke(): ApplySyncResult {
                    applyCalled = true
                    return ApplySyncResult.Success
                }
            },
            createTrackingChangesSyncStateUseCase = object : CreateTrackingChangesSyncStateUseCase {
                override suspend fun invoke(coroutineScope: CoroutineScope) =
                    SyncState.TrackingChanges.WithRemoteData(MutableStateFlow(false))
            }
        )

        val autoStates = handler(this, SyncIntent.AutoSync).toList()
        assertEquals(SyncState.Idle, autoStates.last())
        assertFalse(applyCalled)
        assertFalse(uploadCalled)

        val manualStates = handler(this, SyncIntent.Sync).toList()
        val conflict = assertIs<SyncState.Conflict>(manualStates.last())
        assertEquals(SyncDataDiffType.RemoteNewer, conflict.diffType)
        assertEquals(localSummary, conflict.localSummary)
        assertEquals(remoteSummary, conflict.remoteSummary)
        assertFalse(applyCalled)

        val resolveStates = handler(this, SyncIntent.ResolveConflict(SyncConflictResolveStrategy.DownloadRemote)).toList()
        assertTrue(applyCalled)
        assertIs<SyncState.TrackingChanges.WithRemoteData>(resolveStates.last())
        Unit
    }

    @Test
    fun `uploadSyncData backs up previous cloud version before overwriting and aborts if backup fails`(): Unit = runBlocking {
        val tempDir = Files.createTempDirectory("eiji-upload-sync-test").toFile()
        try {
            val backupFile = PlatformFile(File(tempDir, "sync.zip"))
            val existingRemote = RemoteSyncFile(
                fileId = "cloud-file-1",
                syncDataInfo = PreferencesSyncDataInfo("id-1", CurrentSyncDataVersion, 1000L),
                summary = SyncDataSummary(decksCount = 3, reviewsCount = 100)
            )
            val localMeta = PreferencesSyncDataInfo("id-1", CurrentSyncDataVersion, 2000L)
            val localSummary = SyncDataSummary(decksCount = 4, reviewsCount = 150)

            val callOrder = mutableListOf<String>()
            var failCloudBackup = false
            var uploadedSummary: SyncDataSummary? = null

            val fakeDrive = object : GoogleDriveSyncApi {
                override suspend fun getRemoteSyncFile() = Result.success(existingRemote)
                override suspend fun downloadSyncFile(fileId: String) = error("Not called directly")
                override suspend fun backupRemoteSyncFile(remoteFile: RemoteSyncFile): Result<Unit> {
                    callOrder += "backupRemote:${remoteFile.fileId}"
                    return if (failCloudBackup) {
                        Result.failure(IllegalStateException("Drive backup failed"))
                    } else {
                        Result.success(Unit)
                    }
                }

                override suspend fun uploadSyncFile(
                    existingFileId: String?,
                    syncDataInfo: PreferencesSyncDataInfo,
                    summary: SyncDataSummary,
                    zipBytes: ByteArray,
                    extraFileIdsToDelete: List<String>
                ): Result<RemoteSyncFile> {
                    callOrder += "upload:$existingFileId"
                    uploadedSummary = summary
                    return Result.success(RemoteSyncFile(existingFileId ?: "new-id", syncDataInfo, summary))
                }
            }

            val fakeBackup = object : BackupManager {
                override suspend fun backupTo(location: PlatformFile) {
                    location.javaFile.writeBytes(byteArrayOf(0x50, 0x4B, 0x03, 0x04))
                }

                override suspend fun readInfoFrom(location: PlatformFile) = error("Not used")
                override suspend fun restoreFrom(location: PlatformFile) = error("Not used")
            }

            val fakeFileHandler = object : PlatformFileHandler {
                override fun read(file: PlatformFile) = ByteReadChannel(file.javaFile.readBytes())
                override suspend fun write(file: PlatformFile, channel: ByteReadChannel) = Unit
                override fun delete(file: PlatformFile) {
                    file.javaFile.delete()
                }
            }

            val lastSyncedProp = InMemorySuspendedProperty<PreferencesSyncDataInfo?>(null)
            val prefs = createFakePrefs(lastSyncedProp = lastSyncedProp)

            val useCase = DefaultUploadSyncDataUseCase(
                getLocalSyncDataInfoUseCase = object : GetLocalSyncDataInfoUseCase {
                    override suspend fun invoke() = localMeta
                },
                getLocalSyncDataSummaryUseCase = object : GetLocalSyncDataSummaryUseCase {
                    override suspend fun invoke() = localSummary
                },
                appPreferences = prefs,
                googleDriveSyncApi = fakeDrive,
                syncBackupFileProvider = object : SyncBackupFileProvider {
                    override fun invoke() = backupFile
                },
                platformFileHandler = fakeFileHandler,
                backupManager = fakeBackup
            )

            // Success case: cloud backup MUST run BEFORE upload
            val ok = useCase()
            assertIs<UploadSyncDataResult.Success>(ok)
            assertEquals(listOf("backupRemote:cloud-file-1", "upload:cloud-file-1"), callOrder)
            assertEquals(localSummary, uploadedSummary)
            assertEquals(localMeta, lastSyncedProp.get())

            // Failure case: if cloud backup fails, upload MUST NOT happen
            callOrder.clear()
            failCloudBackup = true
            val failed = useCase()
            assertIs<UploadSyncDataResult.Fail>(failed)
            assertEquals(listOf("backupRemote:cloud-file-1"), callOrder)
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `applyRemoteSyncData always saves local safety backup before restoring`(): Unit = runBlocking {
        val tempDir = Files.createTempDirectory("eiji-apply-sync-test").toFile()
        try {
            val syncFile = PlatformFile(File(tempDir, "sync.zip"))
            val safetyFile = PlatformFile(File(tempDir, "safety.zip"))
            val callOrder = mutableListOf<String>()

            val remoteMeta = PreferencesSyncDataInfo("remote-id", CurrentSyncDataVersion, 5000L)
            val fakeDrive = object : GoogleDriveSyncApi {
                override suspend fun getRemoteSyncFile() = Result.success(
                    RemoteSyncFile(fileId = "file-1", syncDataInfo = remoteMeta)
                )

                override suspend fun downloadSyncFile(fileId: String) = Result.success(
                    ByteReadChannel(byteArrayOf(1, 2, 3, 4))
                )

                override suspend fun backupRemoteSyncFile(remoteFile: RemoteSyncFile) = error("Not used")

                override suspend fun uploadSyncFile(
                    existingFileId: String?,
                    syncDataInfo: PreferencesSyncDataInfo,
                    summary: SyncDataSummary,
                    zipBytes: ByteArray,
                    extraFileIdsToDelete: List<String>
                ) = error("Not used")
            }

            val fakeBackup = object : BackupManager {
                override suspend fun backupTo(location: PlatformFile) {
                    callOrder += "safetyBackup:${location.javaFile.name}"
                    location.javaFile.writeBytes(byteArrayOf(9, 9))
                }

                override suspend fun readInfoFrom(location: PlatformFile): BackupInfo {
                    callOrder += "readInfo:${location.javaFile.name}"
                    return BackupInfo(CurrentSyncDataVersion, 5000L, "database.sqlite")
                }

                override suspend fun restoreFrom(location: PlatformFile) {
                    callOrder += "restore:${location.javaFile.name}"
                }
            }

            val fakeFileHandler = object : PlatformFileHandler {
                override fun read(file: PlatformFile) = ByteReadChannel(file.javaFile.readBytes())
                override suspend fun write(file: PlatformFile, channel: ByteReadChannel) {
                    file.javaFile.writeBytes(byteArrayOf(1, 2, 3, 4))
                }

                override fun delete(file: PlatformFile) {
                    file.javaFile.delete()
                }
            }

            val localIdProp = InMemorySuspendedProperty("local-id")
            val localTsProp = InMemorySuspendedProperty<Instant?>(Instant.fromEpochMilliseconds(1000L))
            val lastSyncedProp = InMemorySuspendedProperty<PreferencesSyncDataInfo?>(null)
            val prefs = createFakePrefs(localIdProp, localTsProp, lastSyncedProp)

            val useCase = DefaultApplyRemoteSyncDataUseCase(
                googleDriveSyncApi = fakeDrive,
                appPreferences = prefs,
                getLocalSyncDataInfoUseCase = object : GetLocalSyncDataInfoUseCase {
                    override suspend fun invoke() = remoteMeta
                },
                syncBackupFileProvider = object : SyncBackupFileProvider {
                    override fun invoke() = syncFile
                },
                syncSafetyBackupFileProvider = object : SyncSafetyBackupFileProvider {
                    override fun invoke() = safetyFile
                    override fun listBackups(): List<SyncSafetyBackupEntry> = emptyList()
                    override fun deleteBackup(entry: SyncSafetyBackupEntry) = false
                    override fun deleteBackups(entries: List<SyncSafetyBackupEntry>) = 0
                    override fun pruneBackups(maxToKeep: Int): Int {
                        callOrder += "prune:$maxToKeep"
                        return 0
                    }
                },
                platformFileHandler = fakeFileHandler,
                backupManager = fakeBackup
            )

            val result = useCase()
            assertIs<ApplySyncResult.Success>(result)
            assertEquals(
                listOf("readInfo:sync.zip", "safetyBackup:safety.zip", "restore:sync.zip", "prune:5"),
                callOrder
            )
            assertTrue(safetyFile.javaFile.exists(), "Local safety backup must persist after restore")
            assertFalse(syncFile.javaFile.exists(), "Temporary downloaded sync file should be cleaned up")
            assertEquals(remoteMeta, lastSyncedProp.get())
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `safety backup retention selects oldest above limit and never deletes newest copy`() {
        assertEquals(5, SyncSafetyBackupRetention.DEFAULT_LIMIT)
        assertEquals(listOf(3, 5, 10), SyncSafetyBackupRetention.LIMIT_OPTIONS)
        assertEquals(3, SyncSafetyBackupRetention.normalizeLimit(3))
        assertEquals(5, SyncSafetyBackupRetention.normalizeLimit(5))
        assertEquals(10, SyncSafetyBackupRetention.normalizeLimit(10))
        assertEquals(5, SyncSafetyBackupRetention.normalizeLimit(0))
        assertEquals(5, SyncSafetyBackupRetention.normalizeLimit(99))

        val entries = (1..7).map { i ->
            SyncSafetyBackupEntry(
                file = PlatformFile(File("pre_sync_${i * 1000L}.zip")),
                fileName = "pre_sync_${i * 1000L}.zip",
                timestampMillis = i * 1000L,
                sizeBytes = i * 100L
            )
        }.shuffled()

        // Limit 5: deletes 2 oldest (1000, 2000)
        assertEquals(
            listOf("pre_sync_2000.zip", "pre_sync_1000.zip"),
            SyncSafetyBackupRetention.selectBackupsToDelete(entries, 5).map { it.fileName }
        )

        // Limit 3: deletes 4 oldest
        assertEquals(
            listOf("pre_sync_4000.zip", "pre_sync_3000.zip", "pre_sync_2000.zip", "pre_sync_1000.zip"),
            SyncSafetyBackupRetention.selectBackupsToDelete(entries, 3).map { it.fileName }
        )

        // Limit 10 (> count): deletes nothing
        assertTrue(SyncSafetyBackupRetention.selectBackupsToDelete(entries, 10).isEmpty())

        // Limit <= 0: never deletes the newest copy (pre_sync_7000.zip)
        val deletedForZero = SyncSafetyBackupRetention.selectBackupsToDelete(entries, 0).map { it.fileName }
        assertEquals(6, deletedForZero.size)
        assertFalse(deletedForZero.contains("pre_sync_7000.zip"))

        // Single backup: never deleted regardless of limit
        val single = listOf(entries.first())
        assertTrue(SyncSafetyBackupRetention.selectBackupsToDelete(single, 0).isEmpty())
        assertTrue(SyncSafetyBackupRetention.selectBackupsToDelete(single, 1).isEmpty())
    }

    @Test
    fun `safety backup provider never prunes on invoke and supports pruning and deletion`() {
        val tempDir = Files.createTempDirectory("eiji-safety-retention-test").toFile()
        try {
            val backupDir = File(tempDir, "sync_safety_backups").apply { mkdirs() }
            (1..7).forEach { i ->
                File(backupDir, "pre_sync_${i * 1000L}.zip").writeBytes(ByteArray(i * 100))
            }

            val provider = JvmSyncSafetyBackupFileProvider(dataDirectoryProvider = { tempDir })

            // invoke() must NOT delete existing backups before the new copy is written
            provider()
            assertEquals(7, provider.listBackups().size)

            // pruneBackups(5) removes the 2 oldest and keeps 5 newest
            assertEquals(2, provider.pruneBackups(5))
            assertEquals(
                listOf(
                    "pre_sync_7000.zip",
                    "pre_sync_6000.zip",
                    "pre_sync_5000.zip",
                    "pre_sync_4000.zip",
                    "pre_sync_3000.zip"
                ),
                provider.listBackups().map { it.fileName }
            )

            // pruneBackups(3) keeps newest 3
            assertEquals(2, provider.pruneBackups(3))
            assertEquals(
                listOf("pre_sync_7000.zip", "pre_sync_6000.zip", "pre_sync_5000.zip"),
                provider.listBackups().map { it.fileName }
            )

            // pruneBackups(0) never deletes the newest copy
            assertEquals(2, provider.pruneBackups(0))
            assertEquals(listOf("pre_sync_7000.zip"), provider.listBackups().map { it.fileName })

            // Single explicit delete removes the entry
            val remaining = provider.listBackups().single()
            assertTrue(provider.deleteBackup(remaining))
            assertTrue(provider.listBackups().isEmpty())
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `applyRemoteSyncData prunes only after successful restore and keeps all backups on failure`(): Unit = runBlocking {
        val tempDir = Files.createTempDirectory("eiji-apply-retention-test").toFile()
        try {
            val backupDir = File(tempDir, "sync_safety_backups").apply { mkdirs() }
            listOf(1000L, 2000L, 3000L, 4000L).forEach { ts ->
                File(backupDir, "pre_sync_$ts.zip").writeBytes(ByteArray(64))
            }

            val provider = JvmSyncSafetyBackupFileProvider(dataDirectoryProvider = { tempDir })
            val syncFile = PlatformFile(File(tempDir, "sync.zip"))
            val remoteMeta = PreferencesSyncDataInfo("remote-id", CurrentSyncDataVersion, 9000L)
            var shouldFailRestore = true

            val fakeDrive = object : GoogleDriveSyncApi {
                override suspend fun getRemoteSyncFile() = Result.success(
                    RemoteSyncFile(fileId = "file-1", syncDataInfo = remoteMeta)
                )

                override suspend fun downloadSyncFile(fileId: String) = Result.success(
                    ByteReadChannel(byteArrayOf(1, 2, 3, 4))
                )

                override suspend fun backupRemoteSyncFile(remoteFile: RemoteSyncFile) = error("Not used")
                override suspend fun uploadSyncFile(
                    existingFileId: String?,
                    syncDataInfo: PreferencesSyncDataInfo,
                    summary: SyncDataSummary,
                    zipBytes: ByteArray,
                    extraFileIdsToDelete: List<String>
                ) = error("Not used")
            }

            val fakeBackup = object : BackupManager {
                override suspend fun backupTo(location: PlatformFile) {
                    location.javaFile.writeBytes(byteArrayOf(7, 8, 9))
                }

                override suspend fun readInfoFrom(location: PlatformFile) =
                    BackupInfo(CurrentSyncDataVersion, 9000L, "database.sqlite")

                override suspend fun restoreFrom(location: PlatformFile) {
                    if (shouldFailRestore) error("Simulated restore failure")
                }
            }

            val fakeFileHandler = object : PlatformFileHandler {
                override fun read(file: PlatformFile) = ByteReadChannel(file.javaFile.readBytes())
                override suspend fun write(file: PlatformFile, channel: ByteReadChannel) {
                    file.javaFile.writeBytes(byteArrayOf(1, 2, 3, 4))
                }

                override fun delete(file: PlatformFile) {
                    file.javaFile.delete()
                }
            }

            val prefs = createFakePrefs(
                safetyBackupsLimitProp = InMemorySuspendedProperty(3)
            )

            val useCase = DefaultApplyRemoteSyncDataUseCase(
                googleDriveSyncApi = fakeDrive,
                appPreferences = prefs,
                getLocalSyncDataInfoUseCase = object : GetLocalSyncDataInfoUseCase {
                    override suspend fun invoke() = remoteMeta
                },
                syncBackupFileProvider = object : SyncBackupFileProvider {
                    override fun invoke() = syncFile
                },
                syncSafetyBackupFileProvider = provider,
                platformFileHandler = fakeFileHandler,
                backupManager = fakeBackup
            )

            // 1. On restore failure: new safety backup is written and NO old backups are deleted (4 + 1 = 5)
            val failed = useCase()
            assertIs<ApplySyncResult.Fail>(failed)
            assertEquals(5, provider.listBackups().size)

            // 2. On successful restore with keepLimit = 3: new copy written, restore succeeds, then pruned to newest 3
            delay(5)
            shouldFailRestore = false
            val succeeded = useCase()
            assertIs<ApplySyncResult.Success>(succeeded)
            val afterSuccess = provider.listBackups()
            assertEquals(3, afterSuccess.size)
            assertFalse(afterSuccess.any { it.fileName == "pre_sync_1000.zip" })
            assertFalse(afterSuccess.any { it.fileName == "pre_sync_2000.zip" })
            assertFalse(afterSuccess.any { it.fileName == "pre_sync_3000.zip" })
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `safety backup provider lists backups newest first with timestamps and sizes`() {
        val tempDir = Files.createTempDirectory("eiji-safety-list-test").toFile()
        try {
            val backupDir = File(tempDir, "sync_safety_backups").apply { mkdirs() }
            File(backupDir, "pre_sync_1000.zip").writeBytes(ByteArray(128))
            File(backupDir, "pre_sync_3000.zip").writeBytes(ByteArray(512))
            File(backupDir, "pre_sync_2000.zip").writeBytes(ByteArray(256))
            File(backupDir, "ignored.txt").writeText("not a zip")

            val provider = JvmSyncSafetyBackupFileProvider(dataDirectoryProvider = { tempDir })
            val list = provider.listBackups()

            assertEquals(3, list.size)
            assertEquals("pre_sync_3000.zip", list[0].fileName)
            assertEquals(3000L, list[0].timestampMillis)
            assertEquals(512L, list[0].sizeBytes)
            assertEquals("pre_sync_2000.zip", list[1].fileName)
            assertEquals("pre_sync_1000.zip", list[2].fileName)
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `multipart related payload contains metadata json and zip payload`() {
        val boundary = "test_boundary"
        val json = """{"name":"eiji-sync-backup.zip"}"""
        val zip = byteArrayOf(0x50, 0x4B, 0x03, 0x04)
        val payload = DefaultGoogleDriveSyncApi.buildMultipartRelatedPayload(boundary, json, zip)
        val text = payload.decodeToString()
        assertTrue(text.contains("--test_boundary\r\nContent-Type: application/json; charset=UTF-8\r\n\r\n$json"))
        assertTrue(text.contains("--test_boundary\r\nContent-Type: application/zip\r\n\r\n"))
        assertTrue(text.endsWith("\r\n--test_boundary--\r\n"))
    }

    @Test
    fun `jvm token storage encrypts tokens on disk and clears cleanly`() = runBlocking {
        val tempDir = Files.createTempDirectory("eiji-token-storage-test").toFile()
        try {
            val storage = JvmGoogleAuthTokenStorage(dataDirectoryProvider = { tempDir })
            assertNull(storage.load())

            val secretToken = "ya29.super-secret-token-value-12345"
            val data = StoredGoogleAuthData(
                accessToken = secretToken,
                refreshToken = "1//refresh-secret-67890",
                expiresAtEpochMillis = 999999999L,
                accountEmail = "user@example.com",
                isSignedIn = true
            )
            storage.save(data)

            val loaded = storage.load()
            assertEquals(data, loaded)

            tempDir.listFiles().orEmpty().forEach { file ->
                val raw = file.readBytes().decodeToString()
                assertFalse(raw.contains(secretToken), "Token must not be stored in plaintext on disk")
                assertFalse(raw.contains("1//refresh-secret-67890"), "Refresh token must not be stored in plaintext")
            }

            storage.clear()
            assertNull(storage.load())
        } finally {
            tempDir.deleteRecursively()
        }
    }

    private fun createFakePrefs(
        localIdProp: InMemorySuspendedProperty<String> = InMemorySuspendedProperty("local-id"),
        localTsProp: InMemorySuspendedProperty<Instant?> = InMemorySuspendedProperty(Instant.fromEpochMilliseconds(1000L)),
        lastSyncedProp: InMemorySuspendedProperty<PreferencesSyncDataInfo?> = InMemorySuspendedProperty(null),
        safetyBackupsLimitProp: InMemorySuspendedProperty<Int> = InMemorySuspendedProperty(SyncSafetyBackupRetention.DEFAULT_LIMIT)
    ): PreferencesContract.AppPreferences {
        return java.lang.reflect.Proxy.newProxyInstance(
            PreferencesContract.AppPreferences::class.java.classLoader,
            arrayOf(PreferencesContract.AppPreferences::class.java)
        ) { _, method, _ ->
            when (method.name) {
                "getLocalDataId" -> localIdProp
                "getLocalDataTimestamp" -> localTsProp
                "getLastSyncedDataInfo" -> lastSyncedProp
                "getSyncSafetyBackupsLimit" -> safetyBackupsLimitProp
                else -> error("Unexpected call: ${method.name}")
            }
        } as PreferencesContract.AppPreferences
    }

    private class InMemorySuspendedProperty<T>(private var current: T) : SuspendedProperty<T> {
        override val key: String = "test"
        private val flow = MutableSharedFlow<T>(extraBufferCapacity = 4)
        override val onModified: SharedFlow<T> = flow
        override suspend fun isModified(): Boolean = true
        override suspend fun get(): T = current
        override suspend fun set(value: T) {
            current = value
            flow.tryEmit(value)
        }

        override suspend fun backup(): kotlinx.serialization.json.JsonPrimitive? = null
        override suspend fun restore(value: kotlinx.serialization.json.JsonPrimitive) = Unit
    }

}
