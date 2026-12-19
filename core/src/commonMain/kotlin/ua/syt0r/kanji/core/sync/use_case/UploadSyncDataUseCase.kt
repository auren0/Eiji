package ua.syt0r.kanji.core.sync.use_case

import io.ktor.utils.io.toByteArray
import ua.syt0r.kanji.core.backup.BackupManager
import ua.syt0r.kanji.core.file.PlatformFileHandler
import ua.syt0r.kanji.core.logger.Logger
import ua.syt0r.kanji.core.sync.SyncBackupFileProvider
import ua.syt0r.kanji.core.sync.SyncIssue
import ua.syt0r.kanji.core.sync.SyncSafetyBackupFileProvider
import ua.syt0r.kanji.core.sync.SyncSafetyBackupRetention
import ua.syt0r.kanji.core.sync.google.GoogleDriveSyncApi
import ua.syt0r.kanji.core.user_data.preferences.PreferencesContract

interface UploadSyncDataUseCase {
    suspend operator fun invoke(): UploadSyncDataResult
}

sealed interface UploadSyncDataResult {
    object Success : UploadSyncDataResult
    data class Fail(val issue: SyncIssue) : UploadSyncDataResult
}

class DefaultUploadSyncDataUseCase(
    private val getLocalSyncDataInfoUseCase: GetLocalSyncDataInfoUseCase,
    private val getLocalSyncDataSummaryUseCase: GetLocalSyncDataSummaryUseCase,
    private val appPreferences: PreferencesContract.AppPreferences,
    private val googleDriveSyncApi: GoogleDriveSyncApi,
    private val syncBackupFileProvider: SyncBackupFileProvider,
    private val platformFileHandler: PlatformFileHandler,
    private val backupManager: BackupManager,
    private val syncSafetyBackupFileProvider: SyncSafetyBackupFileProvider? = null
) : UploadSyncDataUseCase {

    override suspend fun invoke(): UploadSyncDataResult {
        Logger.logMethod()
        val backupFile = syncBackupFileProvider()
        return try {
            val localSyncDataInfo = getLocalSyncDataInfoUseCase()
            val localSummary = getLocalSyncDataSummaryUseCase()
            backupManager.backupTo(backupFile)
            val zipBytes = platformFileHandler.read(backupFile).toByteArray()

            val existingFile = googleDriveSyncApi.getRemoteSyncFile().getOrThrow()
            if (existingFile != null) {
                // Keep previous cloud version in appDataFolder before overwriting
                googleDriveSyncApi.backupRemoteSyncFile(existingFile).getOrThrow()
            }

            googleDriveSyncApi.uploadSyncFile(
                existingFileId = existingFile?.fileId,
                syncDataInfo = localSyncDataInfo,
                summary = localSummary,
                zipBytes = zipBytes,
                extraFileIdsToDelete = existingFile?.extraDuplicateFileIds.orEmpty()
            ).getOrThrow()

            appPreferences.lastSyncedDataInfo.set(localSyncDataInfo)

            syncSafetyBackupFileProvider?.let { provider ->
                runCatching {
                    val keepLimit = SyncSafetyBackupRetention.normalizeLimit(
                        appPreferences.syncSafetyBackupsLimit.get()
                    )
                    provider.pruneBackups(keepLimit)
                }.onFailure {
                    Logger.d("Failed to prune old safety backups after upload: ${it.message}")
                }
            }

            UploadSyncDataResult.Success
        } catch (t: Throwable) {
            Logger.d("Upload sync failed: ${t.message}")
            UploadSyncDataResult.Fail(issue = SyncIssue.classify(t))
        } finally {
            runCatching { platformFileHandler.delete(backupFile) }
        }
    }

}
