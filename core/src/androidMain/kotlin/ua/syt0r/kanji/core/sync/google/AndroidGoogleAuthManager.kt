package ua.syt0r.kanji.core.sync.google

import android.app.Activity
import android.content.Context
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.ClearTokenRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.common.api.Scope
import com.google.android.gms.tasks.Task
import io.ktor.client.HttpClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import ua.syt0r.kanji.core.logger.Logger
import ua.syt0r.kanji.core.user_data.preferences.PreferencesContract
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class AndroidGoogleAuthManager(
    private val context: Context,
    private val activityBridge: AndroidGoogleAuthActivityBridge,
    private val tokenStorage: GoogleAuthTokenStorage,
    private val appPreferences: PreferencesContract.AppPreferences,
    private val httpClient: HttpClient,
    private val json: Json = Json { ignoreUnknownKeys = true }
) : GoogleAuthManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val tokenMutex = Mutex()
    private var signInJob: Job? = null

    private val _state = MutableStateFlow<GoogleAuthState>(GoogleAuthState.Loading)
    override val state: StateFlow<GoogleAuthState> = _state

    private fun isPlayServicesAvailable(): Boolean = runCatching {
        GoogleApiAvailability.getInstance()
            .isGooglePlayServicesAvailable(context) == ConnectionResult.SUCCESS
    }.getOrDefault(false)

    override val isConfigured: Boolean
        get() = isPlayServicesAvailable()

    override val unavailableReason: GoogleSyncUnavailableReason?
        get() = if (isPlayServicesAvailable()) null else GoogleSyncUnavailableReason.PlayServicesUnavailable

    init {
        scope.launch {
            val stored = tokenStorage.load()
            _state.value = if (stored?.isSignedIn == true) {
                GoogleAuthState.SignedIn(email = stored.accountEmail)
            } else {
                GoogleAuthState.SignedOut
            }
        }
    }

    override fun signIn() {
        if (!isPlayServicesAvailable()) {
            _state.value = GoogleAuthState.Error(isConfigurationMissing = true)
            return
        }
        signInJob?.cancel()
        signInJob = scope.launch {
            _state.value = GoogleAuthState.SigningIn
            try {
                val activity = activityBridge.currentActivity
                    ?: error("Activity is not available")

                val request = buildAuthorizationRequest()
                val authClient = Identity.getAuthorizationClient(activity)
                var authResult = authClient.authorize(request).awaitTask()

                if (authResult.hasResolution()) {
                    val pendingIntent = authResult.pendingIntent
                        ?: error("Missing authorization PendingIntent")
                    val activityResult = activityBridge.launchIntentSender(pendingIntent.intentSender)
                    if (activityResult.resultCode != Activity.RESULT_OK) {
                        _state.value = GoogleAuthState.SignedOut
                        return@launch
                    }
                    authResult = Identity.getAuthorizationClient(context)
                        .getAuthorizationResultFromIntent(activityResult.data)
                }

                val accessToken = authResult.accessToken
                    ?: error("Google did not return an access token")

                val email = authResult.toGoogleSignInAccount()?.email
                    ?: fetchGoogleDriveUserEmail(httpClient, json, accessToken)

                tokenStorage.save(
                    StoredGoogleAuthData(
                        accessToken = accessToken,
                        expiresAtEpochMillis = System.currentTimeMillis() + DEFAULT_TOKEN_TTL_MS,
                        accountEmail = email,
                        isSignedIn = true
                    )
                )

                _state.value = GoogleAuthState.SignedIn(email = email)
            } catch (e: CancellationException) {
                if (_state.value is GoogleAuthState.SigningIn) {
                    _state.value = GoogleAuthState.SignedOut
                }
                throw e
            } catch (e: Throwable) {
                Logger.d("Android Google sign-in failed: ${e.message}")
                _state.value = GoogleAuthState.Error(message = e.message)
            }
        }
    }

    override fun cancelSignIn() {
        signInJob?.cancel()
        signInJob = null
        if (_state.value is GoogleAuthState.SigningIn) {
            _state.value = GoogleAuthState.SignedOut
        }
    }

    override fun signOut() {
        signInJob?.cancel()
        signInJob = null
        scope.launch {
            tokenMutex.withLock {
                val stored = tokenStorage.load()
                val oldToken = stored?.accessToken
                if (!oldToken.isNullOrBlank()) {
                    runCatching {
                        val clearRequest = ClearTokenRequest.builder()
                            .setToken(oldToken)
                            .build()
                        Identity.getAuthorizationClient(context).clearToken(clearRequest).awaitTask()
                    }
                }
                runCatching {
                    Identity.getSignInClient(context).signOut().awaitTask()
                }
                tokenStorage.clear()
                appPreferences.lastSyncedDataInfo.set(null)
                _state.value = GoogleAuthState.SignedOut
            }
        }
    }

    override suspend fun getAccessToken(forceRefresh: Boolean): Result<String> = tokenMutex.withLock {
        val stored = tokenStorage.load()
        if (stored == null || !stored.isSignedIn) {
            return@withLock Result.failure(GoogleAuthRequiredException("Not signed in"))
        }

        val now = System.currentTimeMillis()
        val cachedToken = stored.accessToken
        val expiresAt = stored.expiresAtEpochMillis ?: 0L
        if (!forceRefresh && !cachedToken.isNullOrBlank() && expiresAt > now + EXPIRY_MARGIN_MS) {
            return@withLock Result.success(cachedToken)
        }

        runCatching {
            val authClient = Identity.getAuthorizationClient(context)
            if (forceRefresh && !cachedToken.isNullOrBlank()) {
                runCatching {
                    val clearRequest = ClearTokenRequest.builder()
                        .setToken(cachedToken)
                        .build()
                    authClient.clearToken(clearRequest).awaitTask()
                }
            }

            val authResult = authClient.authorize(buildAuthorizationRequest()).awaitTask()
            if (authResult.hasResolution()) {
                throw GoogleAuthRequiredException("Google authorization requires user interaction")
            }

            val newToken = authResult.accessToken
                ?: throw GoogleAuthRequiredException("Google authorization returned no access token")

            val email = stored.accountEmail
                ?: authResult.toGoogleSignInAccount()?.email
                ?: fetchGoogleDriveUserEmail(httpClient, json, newToken)

            tokenStorage.save(
                stored.copy(
                    accessToken = newToken,
                    expiresAtEpochMillis = System.currentTimeMillis() + DEFAULT_TOKEN_TTL_MS,
                    accountEmail = email,
                    isSignedIn = true
                )
            )
            if (email != null && (_state.value as? GoogleAuthState.SignedIn)?.email == null) {
                _state.value = GoogleAuthState.SignedIn(email = email)
            }
            newToken
        }
    }

    override suspend fun onAuthInvalidated() {
        tokenMutex.withLock {
            val stored = tokenStorage.load() ?: return@withLock
            tokenStorage.save(stored.copy(accessToken = null, expiresAtEpochMillis = null))
        }
    }

    private fun buildAuthorizationRequest(): AuthorizationRequest {
        return AuthorizationRequest.builder()
            .setRequestedScopes(listOf(Scope(GOOGLE_DRIVE_APPDATA_SCOPE)))
            .build()
    }

    private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { result ->
            if (cont.isActive) cont.resume(result)
        }
        addOnFailureListener { exception ->
            if (cont.isActive) cont.resumeWithException(exception)
        }
        addOnCanceledListener {
            cont.cancel()
        }
    }

    private companion object {
        const val DEFAULT_TOKEN_TTL_MS = 50L * 60L * 1000L
        const val EXPIRY_MARGIN_MS = 2L * 60L * 1000L
    }

}
