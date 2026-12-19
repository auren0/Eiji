package ua.syt0r.kanji.core.sync.use_case

import ua.syt0r.kanji.core.logger.Logger
import ua.syt0r.kanji.core.sync.CurrentSyncDataVersion
import ua.syt0r.kanji.core.sync.SyncDataDiffType
import ua.syt0r.kanji.core.sync.SyncDataSummary
import ua.syt0r.kanji.core.sync.SyncIssue
import ua.syt0r.kanji.core.sync.google.GoogleDriveSyncApi
import ua.syt0r.kanji.core.user_data.preferences.PreferencesContract
import ua.syt0r.kanji.core.user_data.preferences.PreferencesSyncDataInfo

interface RefreshSyncStateUseCase {
    suspend operator fun invoke(): SyncStateRefreshResult
}

sealed interface SyncStateRefreshResult {

    data class NoRemoteData(
        val localDataInfo: PreferencesSyncDataInfo,
        val cachedDataInfo: PreferencesSyncDataInfo?,
        val localSummary: SyncDataSummary
    ) : SyncStateRefreshResult

    data class WithRemoteData(
        val diffType: SyncDataDiffType,
        val localDataInfo: PreferencesSyncDataInfo,
        val cachedDataInfo: PreferencesSyncDataInfo?,
        val remoteDataInfo: PreferencesSyncDataInfo,
        val localSummary: SyncDataSummary,
        val remoteSummary: SyncDataSummary?
    ) : SyncStateRefreshResult

    data class Error(
        val issue: SyncIssue
    ) : SyncStateRefreshResult

}

class DefaultRefreshSyncStateUseCase(
    private val appPreferences: PreferencesContract.AppPreferences,
    private val getLocalSyncDataInfoUseCase: GetLocalSyncDataInfoUseCase,
    private val getLocalSyncDataSummaryUseCase: GetLocalSyncDataSummaryUseCase,
    private val googleDriveSyncApi: GoogleDriveSyncApi
) : RefreshSyncStateUseCase {

    override suspend fun invoke(): SyncStateRefreshResult {
        Logger.logMethod()
        return googleDriveSyncApi.getRemoteSyncFile().mapCatching { remoteFile ->
            val localSyncDataInfo = getLocalSyncDataInfoUseCase()
            val localSummary = getLocalSyncDataSummaryUseCase()
            val cachedRemoteSyncDataInfo = appPreferences.lastSyncedDataInfo.get()
            if (remoteFile == null) {
                return@mapCatching SyncStateRefreshResult.NoRemoteData(
                    localDataInfo = localSyncDataInfo,
                    cachedDataInfo = cachedRemoteSyncDataInfo,
                    localSummary = localSummary
                )
            }

            val remoteSyncDataInfo = remoteFile.syncDataInfo
                ?: return@mapCatching SyncStateRefreshResult.WithRemoteData(
                    diffType = SyncDataDiffType.Incompatible,
                    localDataInfo = localSyncDataInfo,
                    cachedDataInfo = cachedRemoteSyncDataInfo,
                    remoteDataInfo = PreferencesSyncDataInfo(
                        dataId = "",
                        dataVersion = CurrentSyncDataVersion,
                        dataTimestamp = null
                    ),
                    localSummary = localSummary,
                    remoteSummary = remoteFile.summary
                )

            val diffType = computeSyncDataDiffType(
                local = localSyncDataInfo,
                remote = remoteSyncDataInfo,
                cached = cachedRemoteSyncDataInfo,
                currentVersion = CurrentSyncDataVersion
            )

            SyncStateRefreshResult.WithRemoteData(
                diffType = diffType,
                localDataInfo = localSyncDataInfo,
                cachedDataInfo = cachedRemoteSyncDataInfo,
                remoteDataInfo = remoteSyncDataInfo,
                localSummary = localSummary,
                remoteSummary = remoteFile.summary
            )
        }.getOrElse {
            SyncStateRefreshResult.Error(SyncIssue.classify(it))
        }
    }

}

internal fun computeSyncDataDiffType(
    local: PreferencesSyncDataInfo,
    remote: PreferencesSyncDataInfo,
    cached: PreferencesSyncDataInfo?,
    currentVersion: Long = CurrentSyncDataVersion
): SyncDataDiffType {
    if (remote == local) return SyncDataDiffType.Equal
    if (remote.dataVersion > currentVersion) return SyncDataDiffType.RemoteUnsupported

    val sameDataId = remote.dataId == local.dataId
    val remoteTs = remote.dataTimestamp
    val localTs = local.dataTimestamp

    // Local has not changed since last sync, and remote moved forward
    if (sameDataId && cached == local && remoteTs != null && (localTs == null || remoteTs > localTs)) {
        return SyncDataDiffType.RemoteNewer
    }

    // Remote has not changed since last sync, and local moved forward
    if (sameDataId && cached == remote && localTs != null && (remoteTs == null || localTs > remoteTs)) {
        return SyncDataDiffType.LocalNewer
    }

    // Any ambiguity (first sync with existing remote, divergent devices, different dataIds) => conflict
    return SyncDataDiffType.Incompatible
}
