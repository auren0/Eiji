package ua.syt0r.kanji.presentation.screen.main.screen.sync

import kotlinx.coroutines.CoroutineScope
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
import ua.syt0r.kanji.core.sync.CurrentSyncDataVersion
import ua.syt0r.kanji.core.sync.SyncFeatureState
import ua.syt0r.kanji.core.sync.SyncManager
import ua.syt0r.kanji.core.sync.google.GoogleAuthManager
import ua.syt0r.kanji.core.sync.google.GoogleAuthState
import ua.syt0r.kanji.core.sync.use_case.GetLocalSyncDataInfoUseCase
import ua.syt0r.kanji.core.user_data.preferences.PreferencesContract
import ua.syt0r.kanji.core.user_data.preferences.PreferencesSyncDataInfo
import ua.syt0r.kanji.presentation.screen.main.screen.sync.SyncScreenContract.ScreenState

class SyncScreenViewModel(
    coroutineScope: CoroutineScope,
    private val googleAuthManager: GoogleAuthManager,
    private val syncManager: SyncManager,
    private val appPreferences: PreferencesContract.AppPreferences,
    private val getLocalSyncDataInfoUseCase: GetLocalSyncDataInfoUseCase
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

    init {
        screenStateFlow()
            .onEach { _state.value = it }
            .launchIn(coroutineScope)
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
