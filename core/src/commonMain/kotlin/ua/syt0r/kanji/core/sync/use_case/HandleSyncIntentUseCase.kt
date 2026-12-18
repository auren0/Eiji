package ua.syt0r.kanji.core.sync.use_case

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import ua.syt0r.kanji.core.logger.Logger
import ua.syt0r.kanji.core.sync.SyncConflictResolveStrategy
import ua.syt0r.kanji.core.sync.SyncDataDiffType
import ua.syt0r.kanji.core.sync.SyncIntent
import ua.syt0r.kanji.core.sync.SyncIssue
import ua.syt0r.kanji.core.sync.SyncState

interface HandleSyncIntentUseCase {
    suspend operator fun invoke(coroutineScope: CoroutineScope, intent: SyncIntent): Flow<SyncState>
}

class DefaultHandleSyncIntentUseCase(
    private val refreshSyncStateUseCase: RefreshSyncStateUseCase,
    private val uploadSyncDataUseCase: UploadSyncDataUseCase,
    private val applyRemoteSyncDataUseCase: ApplyRemoteSyncDataUseCase,
    private val createTrackingChangesSyncStateUseCase: CreateTrackingChangesSyncStateUseCase,
) : HandleSyncIntentUseCase {

    override suspend fun invoke(
        coroutineScope: CoroutineScope,
        intent: SyncIntent
    ): Flow<SyncState> {

        return when (intent) {
            SyncIntent.Cancel -> flowOf(SyncState.Canceled)

            SyncIntent.Refresh -> flow {
                emit(SyncState.Refreshing(isSilent = true))
                Logger.d("Handling refresh intent")

                val refreshResult = refreshSyncStateUseCase()
                Logger.d("Refresh sync, refreshResult[$refreshResult]")

                refreshResult.asConflictSyncState()?.let {
                    emit(it)
                    return@flow
                }

                emit(refreshResult.toActiveSyncState(coroutineScope, isSilent = true))
            }

            SyncIntent.AutoSync -> flow {
                emit(SyncState.Refreshing(isSilent = true))
                Logger.d("Handling auto-sync intent")

                val refreshResult = refreshSyncStateUseCase()
                Logger.d("Auto-sync refreshResult[$refreshResult]")

                val shouldAutoUpload = when (refreshResult) {
                    is SyncStateRefreshResult.NoRemoteData -> {
                        refreshResult.localDataInfo.dataTimestamp != null
                    }

                    is SyncStateRefreshResult.WithRemoteData -> {
                        refreshResult.diffType == SyncDataDiffType.LocalNewer
                    }

                    is SyncStateRefreshResult.Error -> false
                }

                if (shouldAutoUpload) {
                    handleUpload(coroutineScope, isSilent = true)
                    return@flow
                }

                // Never overwrite local data silently: prompt user on RemoteNewer / Incompatible / RemoteUnsupported
                refreshResult.asConflictSyncState()?.let {
                    emit(it)
                    return@flow
                }

                emit(refreshResult.toActiveSyncState(coroutineScope, isSilent = true))
            }

            SyncIntent.Sync -> flow {
                emit(SyncState.Refreshing(isSilent = false))
                Logger.d("Handling manual sync intent")

                val refreshResult = refreshSyncStateUseCase()
                Logger.d("Manual sync refreshResult[$refreshResult]")

                val isNoRemoteData = refreshResult is SyncStateRefreshResult.NoRemoteData
                val isLocalNewer = refreshResult is SyncStateRefreshResult.WithRemoteData &&
                        refreshResult.diffType == SyncDataDiffType.LocalNewer

                if (isNoRemoteData || isLocalNewer) {
                    handleUpload(coroutineScope, isSilent = false)
                    return@flow
                }

                // Never overwrite local data silently: always ask user on RemoteNewer / Incompatible / RemoteUnsupported
                refreshResult.asConflictSyncState()?.let {
                    emit(it)
                    return@flow
                }

                Logger.d("Data is already up to date")
                emit(refreshResult.toActiveSyncState(coroutineScope, isSilent = false))
            }

            is SyncIntent.ResolveConflict -> flow {
                Logger.d("Handling resolve conflict intent: ${intent.strategy}")
                when (intent.strategy) {
                    SyncConflictResolveStrategy.UploadLocal -> {
                        handleUpload(coroutineScope, isSilent = false)
                    }

                    SyncConflictResolveStrategy.DownloadRemote -> {
                        handleDownload(coroutineScope)
                    }
                }
            }
        }

    }

    private suspend fun FlowCollector<SyncState>.handleUpload(
        coroutineScope: CoroutineScope,
        isSilent: Boolean
    ) {
        Logger.logMethod()
        emit(SyncState.Uploading(isSilent = isSilent))

        val uploadResult = uploadSyncDataUseCase()
        Logger.d("uploadResult[$uploadResult]")

        val updatedSyncState = when (uploadResult) {
            UploadSyncDataResult.Success -> createTrackingChangesSyncStateUseCase(coroutineScope)
            is UploadSyncDataResult.Fail -> SyncState.Error.Api(
                issue = uploadResult.issue,
                isSilent = isSilent && uploadResult.issue == SyncIssue.NoConnection
            )
        }

        emit(updatedSyncState)
    }

    private suspend fun FlowCollector<SyncState>.handleDownload(coroutineScope: CoroutineScope) {
        Logger.logMethod()
        emit(SyncState.Downloading)

        val applySyncResult = applyRemoteSyncDataUseCase()
        Logger.d("applySyncResult[$applySyncResult]")

        val updatedSyncState = when (applySyncResult) {
            ApplySyncResult.Success -> createTrackingChangesSyncStateUseCase(coroutineScope)
            is ApplySyncResult.Fail -> SyncState.Error.Api(applySyncResult.issue, isSilent = false)
        }

        emit(updatedSyncState)
    }

    private suspend fun SyncStateRefreshResult.toActiveSyncState(
        coroutineScope: CoroutineScope,
        isSilent: Boolean
    ): SyncState {
        return when (this) {
            is SyncStateRefreshResult.NoRemoteData -> {
                SyncState.TrackingChanges.NoRemoteData
            }

            is SyncStateRefreshResult.WithRemoteData -> {
                createTrackingChangesSyncStateUseCase(coroutineScope)
            }

            is SyncStateRefreshResult.Error -> SyncState.Error.Api(
                issue = issue,
                isSilent = isSilent && issue == SyncIssue.NoConnection
            )
        }
    }

    private fun SyncStateRefreshResult.asConflictSyncState(): SyncState.Conflict? {
        return takeIf {
            it is SyncStateRefreshResult.WithRemoteData && it.diffType !in setOf(
                SyncDataDiffType.Equal, SyncDataDiffType.LocalNewer
            )
        }?.run {
            this as SyncStateRefreshResult.WithRemoteData
            SyncState.Conflict(
                diffType = diffType,
                remoteDataInfo = remoteDataInfo,
                localDataInfo = localDataInfo,
                cachedDataInfo = cachedDataInfo
            )
        }
    }

}
