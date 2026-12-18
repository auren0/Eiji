import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.Instant
import ua.syt0r.kanji.core.backup.BackupInfo
import ua.syt0r.kanji.core.backup.BackupManager
import ua.syt0r.kanji.core.file.PlatformFile
import ua.syt0r.kanji.core.file.PlatformFileHandler
import ua.syt0r.kanji.core.suspended_property.SuspendedProperty
import ua.syt0r.kanji.core.sync.CurrentSyncDataVersion
import ua.syt0r.kanji.core.sync.SyncBackupFileProvider
import ua.syt0r.kanji.core.sync.SyncConflictResolveStrategy
import ua.syt0r.kanji.core.sync.SyncDataDiffType
import ua.syt0r.kanji.core.sync.SyncIntent
import ua.syt0r.kanji.core.sync.SyncSafetyBackupFileProvider
import ua.syt0r.kanji.core.sync.SyncState
import ua.syt0r.kanji.core.sync.google.DefaultGoogleDriveSyncApi
import ua.syt0r.kanji.core.sync.google.GoogleDriveSyncApi
import ua.syt0r.kanji.core.sync.google.JvmGoogleAuthTokenStorage
import ua.syt0r.kanji.core.sync.google.RemoteSyncFile
import ua.syt0r.kanji.core.sync.google.StoredGoogleAuthData
import ua.syt0r.kanji.core.sync.use_case.ApplyRemoteSyncDataUseCase
import ua.syt0r.kanji.core.sync.use_case.ApplySyncResult
import ua.syt0r.kanji.core.sync.use_case.CreateTrackingChangesSyncStateUseCase
import ua.syt0r.kanji.core.sync.use_case.DefaultApplyRemoteSyncDataUseCase
import ua.syt0r.kanji.core.sync.use_case.DefaultHandleSyncIntentUseCase
import ua.syt0r.kanji.core.sync.use_case.GetLocalSyncDataInfoUseCase
import ua.syt0r.kanji.core.sync.use_case.RefreshSyncStateUseCase
import ua.syt0r.kanji.core.sync.use_case.SyncStateRefreshResult
import ua.syt0r.kanji.core.sync.use_case.UploadSyncDataResult
import ua.syt0r.kanji.core.sync.use_case.UploadSyncDataUseCase
import ua.syt0r.kanji.core.sync.use_case.computeSyncDataDiffType
import ua.syt0r.kanji.core.user_data.preferences.PreferencesContract
import ua.syt0r.kanji.core.user_data.preferences.PreferencesSyncDataInfo
import java.io.File
import java.nio.file.Files
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import ua.syt0r.kanji.core.logger.LoggerConfiguration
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
    fun `autoSync never applies remote data silently on RemoteNewer or Incompatible`(): Unit = runBlocking {
        val local = PreferencesSyncDataInfo("id-1", CurrentSyncDataVersion, 1000L)
        val remote = PreferencesSyncDataInfo("id-1", CurrentSyncDataVersion, 2000L)
        var applyCalled = false
        var uploadCalled = false

        val handler = DefaultHandleSyncIntentUseCase(
            refreshSyncStateUseCase = object : RefreshSyncStateUseCase {
                override suspend fun invoke() = SyncStateRefreshResult.WithRemoteData(
                    diffType = SyncDataDiffType.RemoteNewer,
                    localDataInfo = local,
                    cachedDataInfo = local,
                    remoteDataInfo = remote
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
                override suspend fun invoke(coroutineScope: kotlinx.coroutines.CoroutineScope) =
                    SyncState.TrackingChanges.WithRemoteData(kotlinx.coroutines.flow.MutableStateFlow(false))
            }
        )

        val autoStates = handler(this, SyncIntent.AutoSync).toList()
        assertIs<SyncState.Conflict>(autoStates.last())
        assertFalse(applyCalled)
        assertFalse(uploadCalled)

        val manualStates = handler(this, SyncIntent.Sync).toList()
        assertIs<SyncState.Conflict>(manualStates.last())
        assertFalse(applyCalled)

        val resolveStates = handler(this, SyncIntent.ResolveConflict(SyncConflictResolveStrategy.DownloadRemote)).toList()
        assertTrue(applyCalled)
        assertIs<SyncState.TrackingChanges.WithRemoteData>(resolveStates.last())
        Unit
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

                override suspend fun uploadSyncFile(
                    existingFileId: String?,
                    syncDataInfo: PreferencesSyncDataInfo,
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
            val prefs = java.lang.reflect.Proxy.newProxyInstance(
                PreferencesContract.AppPreferences::class.java.classLoader,
                arrayOf(PreferencesContract.AppPreferences::class.java)
            ) { _, method, _ ->
                when (method.name) {
                    "getLocalDataId" -> localIdProp
                    "getLocalDataTimestamp" -> localTsProp
                    "getLastSyncedDataInfo" -> lastSyncedProp
                    else -> error("Unexpected call: ${method.name}")
                }
            } as PreferencesContract.AppPreferences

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
                },
                platformFileHandler = fakeFileHandler,
                backupManager = fakeBackup
            )

            val result = useCase()
            assertIs<ApplySyncResult.Success>(result)
            assertEquals(
                listOf("readInfo:sync.zip", "safetyBackup:safety.zip", "restore:sync.zip"),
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

            // Verify no file on disk contains plaintext token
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
