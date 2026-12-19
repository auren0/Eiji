package ua.syt0r.kanji.presentation.screen.main.screen.sync

import kotlinx.coroutines.flow.StateFlow
import ua.syt0r.kanji.core.sync.SyncState
import ua.syt0r.kanji.core.sync.google.GoogleSyncUnavailableReason
import ua.syt0r.kanji.core.user_data.preferences.PreferencesSyncDataInfo

interface SyncScreenContract {

    interface ViewModel {
        val state: StateFlow<ScreenState>
        fun signIn()
        fun cancelSignIn()
        fun signOut()
        fun sync()
    }

    sealed interface ScreenState {
        data object Loading : ScreenState

        data class SignedOut(
            val isSigningIn: Boolean,
            val errorMessage: String?,
            val isConfigurationMissing: Boolean,
            val unavailableReason: GoogleSyncUnavailableReason? = null,
            val localDataState: StateFlow<PreferencesSyncDataInfo>
        ) : ScreenState

        data class SignedIn(
            val email: String?,
            val syncState: StateFlow<SyncState>,
            val localDataState: StateFlow<PreferencesSyncDataInfo>
        ) : ScreenState
    }

}
