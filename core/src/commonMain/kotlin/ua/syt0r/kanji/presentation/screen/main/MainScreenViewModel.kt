package ua.syt0r.kanji.presentation.screen.main

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.ProducerScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.getString
import ua.syt0r.kanji.BuildConfig
import ua.syt0r.kanji.Res
import ua.syt0r.kanji.core.emitWhenWithSubscribers
import ua.syt0r.kanji.core.format
import ua.syt0r.kanji.core.sync.SyncConflictResolveStrategy
import ua.syt0r.kanji.core.sync.SyncDataDiffType
import ua.syt0r.kanji.core.sync.SyncFeatureState
import ua.syt0r.kanji.core.sync.SyncIssue
import ua.syt0r.kanji.core.sync.SyncManager
import ua.syt0r.kanji.core.sync.SyncState
import ua.syt0r.kanji.core.user_data.database.DatabaseMigrationState
import ua.syt0r.kanji.core.user_data.database.UserDataDatabaseContract
import ua.syt0r.kanji.core.user_data.preferences.PreferencesContract
import ua.syt0r.kanji.presentation.common.resources.string.getStrings
import ua.syt0r.kanji.update_snackbar_action
import ua.syt0r.kanji.update_snackbar_title

class MainScreenViewModel(
    private val viewModelScope: CoroutineScope,
    appPreferences: PreferencesContract.AppPreferences,
    migrationObservable: UserDataDatabaseContract.MigrationObservable,
    private val syncManager: SyncManager
) : MainContract.ViewModel {

    private val _notifications = MutableSharedFlow<MainSnackbarNotification>()
    override val notifications: SharedFlow<MainSnackbarNotification> = _notifications

    override val migrationState: StateFlow<DatabaseMigrationState> = migrationObservable.state

    private val _syncDialogState = MutableStateFlow<SyncDialogState>(SyncDialogState.Hidden)
    override val syncDialogState: StateFlow<SyncDialogState> = _syncDialogState

    override val showVersionChangeDialog: MutableState<Boolean> = mutableStateOf(false)

    init {

        viewModelScope.launch {
            val currentVersion = BuildConfig.versionName
            val showVersionNotification = appPreferences
                .lastAppVersionWhenChangesDialogShown.get() != currentVersion
            if (!showVersionNotification) return@launch

            appPreferences.lastAppVersionWhenChangesDialogShown.set(currentVersion)

            val notification = MainSnackbarNotification(
                message = getString(Res.string.update_snackbar_title),
                isError = false,
                actionLabel = getString(Res.string.update_snackbar_action),
                handleAction = {
                    showVersionChangeDialog.value = true
                    null
                }
            )

            _notifications.emitWhenWithSubscribers(notification)
        }

        syncManager.state
            .flatMapLatest { syncDialogStateFlow(it) }
            .onEach { _syncDialogState.value = it }
            .launchIn(viewModelScope)
    }

    override fun cancelSync() {
        when (val syncState = syncManager.state.value) {
            SyncFeatureState.Disabled,
            SyncFeatureState.Loading -> _syncDialogState.value = SyncDialogState.Hidden

            is SyncFeatureState.Enabled -> {
                _syncDialogState.value = SyncDialogState.Hidden
                syncState.cancel()
            }

            is SyncFeatureState.Error -> _syncDialogState.value = SyncDialogState.Hidden
        }
    }

    override fun resolveSyncConflict(strategy: SyncConflictResolveStrategy) {
        when (val syncState = syncManager.state.value) {
            is SyncFeatureState.Enabled -> syncState.resolveConflict(strategy)
            else -> Unit
        }
    }

    private fun syncDialogStateFlow(
        syncFeatureState: SyncFeatureState
    ) = channelFlow<SyncDialogState> {
        when (syncFeatureState) {
            SyncFeatureState.Disabled,
            SyncFeatureState.Loading -> {
                send(SyncDialogState.Hidden)
            }

            is SyncFeatureState.Error -> {
                send(SyncDialogState.Error.Api(syncFeatureState.issue))
            }

            is SyncFeatureState.Enabled -> {
                syncFeatureState.state
                    .onEach { handleEnabledSyncState(it) }
                    .collect()
            }
        }
    }

    private suspend fun ProducerScope<SyncDialogState>.handleEnabledSyncState(
        syncState: SyncState
    ) {
        val dialogState = when (syncState) {
            SyncState.Idle,
            is SyncState.Refreshing,
            SyncState.Canceled,
            is SyncState.TrackingChanges -> SyncDialogState.Hidden

            is SyncState.Uploading -> {
                if (syncState.isSilent) SyncDialogState.Hidden else SyncDialogState.Uploading
            }

            SyncState.Downloading -> SyncDialogState.Downloading

            is SyncState.Conflict -> {
                when (syncState.diffType) {
                    SyncDataDiffType.RemoteUnsupported -> {
                        notifySyncError(SyncDialogState.Error.Unsupported)
                        SyncDialogState.Hidden
                    }

                    else -> SyncDialogState.Conflict(
                        diffType = syncState.diffType,
                        hasRemoteData = syncState.remoteDataInfo != null,
                        localDataTime = syncState.localDataInfo.dataTimestamp
                            ?.let { Instant.fromEpochMilliseconds(it) }
                            ?.toLocalDateTime(TimeZone.currentSystemDefault()),
                        remoteDataTime = syncState.remoteDataInfo?.dataTimestamp
                            ?.let { Instant.fromEpochMilliseconds(it) }
                            ?.toLocalDateTime(TimeZone.currentSystemDefault()),
                        lastSyncTime = syncState.cachedDataInfo?.dataTimestamp
                            ?.let { Instant.fromEpochMilliseconds(it) }
                            ?.toLocalDateTime(TimeZone.currentSystemDefault()),
                        localSummary = syncState.localSummary,
                        remoteSummary = syncState.remoteSummary
                    )
                }
            }

            is SyncState.Error.Api -> {
                if (!syncState.isSilent) {
                    notifySyncError(SyncDialogState.Error.Api(syncState.issue))
                }
                SyncDialogState.Hidden
            }
        }
        send(dialogState)
    }

    private fun notifySyncError(error: SyncDialogState.Error) {
        val strings = getStrings().syncSnackbar
        val issueDescription = when (error) {
            is SyncDialogState.Error.Api -> {
                when (error.issue) {
                    SyncIssue.NoConnection -> strings.errorNoConnection
                    SyncIssue.NotAuthenticated -> strings.errorNotAuthenticated
                    is SyncIssue.Other -> null
                }
            }

            is SyncDialogState.Error.Unsupported -> strings.errorDataNotSupported
        }

        val snackbarMessage = when {
            issueDescription != null -> strings.errorMessageTemplate.format(issueDescription)
            else -> strings.errorMessageNoReason
        }

        val notification = MainSnackbarNotification(
            message = snackbarMessage,
            isError = true,
            actionLabel = strings.actionButton,
            handleAction = { _syncDialogState.value = error; null }
        )

        viewModelScope.launch { _notifications.emitWhenWithSubscribers(notification) }
    }

}
