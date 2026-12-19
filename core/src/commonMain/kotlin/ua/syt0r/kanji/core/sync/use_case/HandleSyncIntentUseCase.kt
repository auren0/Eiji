package ua.syt0r.kanji.core.sync.use_case

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import ua.syt0r.kanji.core.logger.Logger
import ua.syt0r.kanji.core.sync.SyncConflictResolveStrategy
import ua.syt0r.kanji.core.sync.SyncDataDiffType
import ua.syt0r.kanji.core.sync.SyncDataSummary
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
                // Auto-sync is disabled: never silently upload or apply remote data.
                Logger.d("Ignoring AutoSync intent while auto-sync is disabled")
                emit(SyncState.Idle)
            }

            SyncIntent.Sync -> flow {
                emit(SyncState.Refreshing(isSilent = false))
                Logger.d("Handling manual sync intent")

                val refreshResult = refreshSyncStateUseCase()
                Logger.d("Manual sync refreshResult[$refreshResult]")

                when (refreshResult) {
                    is SyncStateRefreshResult.NoRemoteData -> {
                        // Always ask for explicit confirmation with counts before uploading to empty cloud
                        // (especially when local DB is empty, timestamp is missing, or previous sync existed).
                        emit(
                            SyncState.Conflict(
                                diffType = SyncDataDiffType.ConfirmUpload,
                                remoteDataInfo = null,
                                localDataInfo = refreshResult.localDataInfo,
                                cachedDataInfo = refreshResult.cachedDataInfo,
                                localSummary = refreshResult.localSummary,
                                remoteSummary = null
                            )
                        )
                        return@flow
                    }

                    is SyncStateRefreshResult.WithRemoteData -> {
                        when (refreshResult.diffType) {
                            SyncDataDiffType.Equal -> {
                                Logger.d("Data is already up to date")
                                emit(refreshResult.toActiveSyncState(coroutineScope, isSilent = false))
                                return@flow
                            }

                            SyncDataDiffType.LocalNewer -> {
                                if (
                                    isSafeDirectUpload(
                                        localSummary = refreshResult.localSummary,
                                        remoteSummary = refreshResult.remoteSummary
                                    )
                                ) {
                                    handleUpload(coroutineScope, isSilent = false)
                                } else {
                                    // Local is empty, remote summary unknown, or local has fewer decks/reviews:
                                    // require explicit confirmation showing both sides' counts.
                                    emit(
                                        SyncState.Conflict(
                                            diffType = SyncDataDiffType.ConfirmUpload,
                                            remoteDataInfo = refreshResult.remoteDataInfo,
                                            localDataInfo = refreshResult.localDataInfo,
                                            cachedDataInfo = refreshResult.cachedDataInfo,
                                            localSummary = refreshResult.localSummary,
                                            remoteSummary = refreshResult.remoteSummary
                                        )
                                    )
                                }
                                return@flow
                            }

                            SyncDataDiffType.RemoteNewer,
                            SyncDataDiffType.Incompatible,
                            SyncDataDiffType.RemoteUnsupported,
                            SyncDataDiffType.ConfirmUpload -> {
                                // Never overwrite local data without showing both sides' counts
                                emit(
                                    SyncState.Conflict(
                                        diffType = refreshResult.diffType,
                                        remoteDataInfo = refreshResult.remoteDataInfo,
                                        localDataInfo = refreshResult.localDataInfo,
                                        cachedDataInfo = refreshResult.cachedDataInfo,
                                        localSummary = refreshResult.localSummary,
                                        remoteSummary = refreshResult.remoteSummary
                                    )
                                )
                                return@flow
                            }
                        }
                    }

                    is SyncStateRefreshResult.Error -> {
                        emit(refreshResult.toActiveSyncState(coroutineScope, isSilent = false))
                        return@flow
                    }
                }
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
                cachedDataInfo = cachedDataInfo,
                localSummary = localSummary,
                remoteSummary = remoteSummary
            )
        }
    }

}

internal fun isSafeDirectUpload(
    localSummary: SyncDataSummary,
    remoteSummary: SyncDataSummary?
): Boolean {
    if (localSummary.isEmpty) return false
    if (remoteSummary == null) return false
    if (localSummary.decksCount < remoteSummary.decksCount) return false
    if (localSummary.reviewsCount < remoteSummary.reviewsCount) return false
    return true
}
