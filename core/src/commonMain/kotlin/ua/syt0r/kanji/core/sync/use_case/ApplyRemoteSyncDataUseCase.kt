package ua.syt0r.kanji.core.sync.use_case

import kotlinx.datetime.Instant
import ua.syt0r.kanji.core.backup.BackupManager
import ua.syt0r.kanji.core.file.PlatformFileHandler
import ua.syt0r.kanji.core.logger.Logger
import ua.syt0r.kanji.core.sync.CurrentSyncDataVersion
import ua.syt0r.kanji.core.sync.SyncBackupFileProvider
import ua.syt0r.kanji.core.sync.SyncIssue
import ua.syt0r.kanji.core.sync.SyncSafetyBackupFileProvider
import ua.syt0r.kanji.core.sync.SyncSafetyBackupRetention
import ua.syt0r.kanji.core.sync.google.GoogleDriveSyncApi
import ua.syt0r.kanji.core.user_data.preferences.PreferencesContract

interface ApplyRemoteSyncDataUseCase {
    suspend operator fun invoke(): ApplySyncResult
}

sealed interface ApplySyncResult {
    data object Success : ApplySyncResult
    data class Fail(val issue: SyncIssue) : ApplySyncResult
}

class DefaultApplyRemoteSyncDataUseCase(
    private val googleDriveSyncApi: GoogleDriveSyncApi,
    private val appPreferences: PreferencesContract.AppPreferences,
    private val getLocalSyncDataInfoUseCase: GetLocalSyncDataInfoUseCase,
    private val syncBackupFileProvider: SyncBackupFileProvider,
    private val syncSafetyBackupFileProvider: SyncSafetyBackupFileProvider,
    private val platformFileHandler: PlatformFileHandler,
    private val backupManager: BackupManager
) : ApplyRemoteSyncDataUseCase {

    override suspend fun invoke(): ApplySyncResult {
        Logger.logMethod()

        val syncBackupFile = syncBackupFileProvider()

        return try {
            val remoteFile = googleDriveSyncApi.getRemoteSyncFile().getOrThrow()
                ?: error("Remote backup not found on Google Drive")

            val channel = googleDriveSyncApi.downloadSyncFile(remoteFile.fileId).getOrThrow()
            platformFileHandler.write(syncBackupFile, channel)

            // Validate downloaded archive before touching local data
            val remoteBackupInfo = backupManager.readInfoFrom(syncBackupFile)
            if (remoteBackupInfo.databaseVersion > CurrentSyncDataVersion) {
                error("Remote backup DB version ${remoteBackupInfo.databaseVersion} is newer than supported $CurrentSyncDataVersion")
            }

            // Always save a persistent local safety backup before applying remote data
            val safetyBackupFile = syncSafetyBackupFileProvider()
            Logger.d("Saving local safety backup before applying remote sync data")
            backupManager.backupTo(safetyBackupFile)

            backupManager.restoreFrom(syncBackupFile)

            val remoteMeta = remoteFile.syncDataInfo
            val syncedInfo = if (remoteMeta != null) {
                appPreferences.localDataId.set(remoteMeta.dataId)
                appPreferences.localDataTimestamp.set(
                    remoteMeta.dataTimestamp?.let { Instant.fromEpochMilliseconds(it) }
                )
                remoteMeta
            } else {
                getLocalSyncDataInfoUseCase()
            }
            appPreferences.lastSyncedDataInfo.set(syncedInfo)

            runCatching {
                val keepLimit = SyncSafetyBackupRetention.normalizeLimit(
                    appPreferences.syncSafetyBackupsLimit.get()
                )
                syncSafetyBackupFileProvider.pruneBackups(keepLimit)
            }.onFailure {
                Logger.d("Failed to prune old safety backups: ${it.message}")
            }

            ApplySyncResult.Success
        } catch (t: Throwable) {
            Logger.d("Apply remote sync failed: ${t.message}")
            ApplySyncResult.Fail(SyncIssue.classify(t))
        } finally {
            runCatching { platformFileHandler.delete(syncBackupFile) }
        }
    }

}
