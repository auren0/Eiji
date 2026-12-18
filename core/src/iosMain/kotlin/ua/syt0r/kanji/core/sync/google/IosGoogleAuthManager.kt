package ua.syt0r.kanji.core.sync.google

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class IosGoogleAuthManager : GoogleAuthManager {

    private val _state = MutableStateFlow<GoogleAuthState>(GoogleAuthState.SignedOut)
    override val state: StateFlow<GoogleAuthState> = _state
    override val isConfigured: Boolean = false

    override fun signIn() {
        _state.value = GoogleAuthState.Error(isConfigurationMissing = true)
    }

    override fun cancelSignIn() = Unit

    override fun signOut() {
        _state.value = GoogleAuthState.SignedOut
    }

    override suspend fun getAccessToken(forceRefresh: Boolean): Result<String> {
        return Result.failure(GoogleAuthRequiredException("Not supported on iOS"))
    }

    override suspend fun onAuthInvalidated() = Unit

}
