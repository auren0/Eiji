package ua.syt0r.kanji.presentation.screen.main.screen.sync

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ua.syt0r.kanji.core.backup.BackupManager
import ua.syt0r.kanji.core.logger.Logger
import ua.syt0r.kanji.core.sync.CurrentSyncDataVersion
import ua.syt0r.kanji.core.sync.SyncFeatureState
import ua.syt0r.kanji.core.sync.SyncManager
import ua.syt0r.kanji.core.sync.SyncSafetyBackupEntry
import ua.syt0r.kanji.core.sync.SyncSafetyBackupFileProvider
import ua.syt0r.kanji.core.sync.google.GoogleAuthManager
import ua.syt0r.kanji.core.sync.google.GoogleAuthState
import ua.syt0r.kanji.core.sync.use_case.GetLocalSyncDataInfoUseCase
import ua.syt0r.kanji.core.user_data.preferences.PreferencesContract
import ua.syt0r.kanji.core.user_data.preferences.PreferencesSyncDataInfo
import ua.syt0r.kanji.presentation.screen.main.screen.sync.SyncScreenContract.SafetyBackupRestoreResult
import ua.syt0r.kanji.presentation.screen.main.screen.sync.SyncScreenContract.SafetyBackupsUiState
import ua.syt0r.kanji.presentation.screen.main.screen.sync.SyncScreenContract.ScreenState

class SyncScreenViewModel(
    private val coroutineScope: CoroutineScope,
    private val googleAuthManager: GoogleAuthManager,
    private val syncManager: SyncManager,
    private val appPreferences: PreferencesContract.AppPreferences,
    private val getLocalSyncDataInfoUseCase: GetLocalSyncDataInfoUseCase,
    private val syncSafetyBackupFileProvider: SyncSafetyBackupFileProvider,
    private val backupManager: BackupManager
) : SyncScreenContract.ViewModel {

    private val localDataState: StateFlow<PreferencesSyncDataInfo> = merge(
        appPreferences.localDataId.onModified,
        appPreferences.localDataTimestamp.onModified
    )
        .map { Unit }
        .onStart { emit(Unit) }
        .map { getLocalSyncDataInfoUseCase() }
        .stateIn(
            scope = coroutineScope,
            started = SharingStarted.Eagerly,
            initialValue = PreferencesSyncDataInfo(
                dataId = "",
                dataVersion = CurrentSyncDataVersion,
                dataTimestamp = null
            )
        )

    private val _state = MutableStateFlow<ScreenState>(ScreenState.Loading)
    override val state: StateFlow<ScreenState> = _state

    private val _safetyBackupsState = MutableStateFlow(SafetyBackupsUiState())
    override val safetyBackupsState: StateFlow<SafetyBackupsUiState> = _safetyBackupsState

    init {
        screenStateFlow()
            .onEach { _state.value = it }
            .launchIn(coroutineScope)

        refreshSafetyBackups()
    }

    override fun signIn() {
        googleAuthManager.signIn()
    }

    override fun cancelSignIn() {
        googleAuthManager.cancelSignIn()
    }

    override fun signOut() {
        googleAuthManager.signOut()
    }

    override fun sync() {
        when (val syncState = syncManager.state.value) {
            is SyncFeatureState.Enabled -> syncState.sync()
            else -> Unit
        }
    }

    override fun restoreSafetyBackup(entry: SyncSafetyBackupEntry) {
        if (_safetyBackupsState.value.restoringFileName != null) return
        coroutineScope.launch {
            _safetyBackupsState.value = _safetyBackupsState.value.copy(
                restoringFileName = entry.fileName,
                restoreResult = null
            )
            val result = runCatching {
                backupManager.restoreFrom(entry.file)
                appPreferences.lastSyncedDataInfo.set(null)
            }
            val updatedBackups = withContext(Dispatchers.IO) {
                runCatching { syncSafetyBackupFileProvider.listBackups() }.getOrElse { emptyList() }
            }
            _safetyBackupsState.value = SafetyBackupsUiState(
                backups = updatedBackups,
                restoringFileName = null,
                restoreResult = result.fold(
                    onSuccess = { SafetyBackupRestoreResult.Success },
                    onFailure = {
                        Logger.d("Failed to restore safety backup[${entry.fileName}]: ${it.message}")
                        SafetyBackupRestoreResult.Error(it.message)
                    }
                )
            )
        }
    }

    override fun dismissSafetyBackupMessage() {
        _safetyBackupsState.value = _safetyBackupsState.value.copy(restoreResult = null)
    }

    private fun refreshSafetyBackups() {
        coroutineScope.launch {
            val backups = withContext(Dispatchers.IO) {
                runCatching { syncSafetyBackupFileProvider.listBackups() }.getOrElse { emptyList() }
            }
            _safetyBackupsState.value = _safetyBackupsState.value.copy(backups = backups)
        }
    }

    private fun screenStateFlow(): Flow<ScreenState> {
        return combine(
            googleAuthManager.state,
            syncManager.state
        ) { authState, syncFeatureState ->
            when (authState) {
                GoogleAuthState.Loading -> ScreenState.Loading

                GoogleAuthState.SignedOut -> ScreenState.SignedOut(
                    isSigningIn = false,
                    errorMessage = null,
                    isConfigurationMissing = !googleAuthManager.isConfigured,
                    unavailableReason = googleAuthManager.unavailableReason,
                    localDataState = localDataState
                )

                GoogleAuthState.SigningIn -> ScreenState.SignedOut(
                    isSigningIn = true,
                    errorMessage = null,
                    isConfigurationMissing = false,
                    unavailableReason = null,
                    localDataState = localDataState
                )

                is GoogleAuthState.Error -> ScreenState.SignedOut(
                    isSigningIn = false,
                    errorMessage = authState.message,
                    isConfigurationMissing = authState.isConfigurationMissing,
                    unavailableReason = if (authState.isConfigurationMissing) {
                        googleAuthManager.unavailableReason
                    } else {
                        null
                    },
                    localDataState = localDataState
                )

                is GoogleAuthState.SignedIn -> when (syncFeatureState) {
                    is SyncFeatureState.Enabled -> ScreenState.SignedIn(
                        email = authState.email,
                        syncState = syncFeatureState.state,
                        localDataState = localDataState
                    )

                    else -> ScreenState.Loading
                }
            }
        }
    }

}
