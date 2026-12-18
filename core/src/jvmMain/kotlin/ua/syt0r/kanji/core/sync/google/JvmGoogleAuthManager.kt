package ua.syt0r.kanji.core.sync.google

import io.ktor.client.HttpClient
import io.ktor.client.request.forms.submitForm
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.http.URLBuilder
import io.ktor.http.parameters
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import ua.syt0r.kanji.JvmMainBuildConfig
import ua.syt0r.kanji.core.logger.Logger
import ua.syt0r.kanji.core.user_data.preferences.PreferencesContract
import java.awt.Desktop
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.InetAddress
import java.net.ServerSocket
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.URI
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

class JvmGoogleAuthManager(
    private val tokenStorage: GoogleAuthTokenStorage,
    private val appPreferences: PreferencesContract.AppPreferences,
    private val httpClient: HttpClient,
    private val clientId: String = JvmMainBuildConfig.googleDesktopClientId,
    private val clientSecret: String = JvmMainBuildConfig.googleDesktopClientSecret,
    private val json: Json = Json { ignoreUnknownKeys = true }
) : GoogleAuthManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val tokenMutex = Mutex()
    private var signInJob: Job? = null
    @Volatile
    private var activeServerSocket: ServerSocket? = null

    private val _state = MutableStateFlow<GoogleAuthState>(GoogleAuthState.Loading)
    override val state: StateFlow<GoogleAuthState> = _state

    override val isConfigured: Boolean
        get() = clientId.isNotBlank()

    init {
        scope.launch {
            val stored = tokenStorage.load()
            _state.value = if (stored?.isSignedIn == true && !stored.refreshToken.isNullOrBlank()) {
                GoogleAuthState.SignedIn(email = stored.accountEmail)
            } else {
                GoogleAuthState.SignedOut
            }
        }
    }

    override fun signIn() {
        if (!isConfigured) {
            _state.value = GoogleAuthState.Error(isConfigurationMissing = true)
            return
        }

        cancelSignIn()
        signInJob = scope.launch {
            _state.value = GoogleAuthState.SigningIn
            var serverSocket: ServerSocket? = null
            try {
                val codeVerifier = generateRandomUrlSafeString(64)
                val codeChallenge = sha256Base64Url(codeVerifier)
                val expectedState = generateRandomUrlSafeString(32)

                serverSocket = ServerSocket(0, 1, InetAddress.getLoopbackAddress()).apply {
                    soTimeout = AUTH_TIMEOUT_MS
                }
                activeServerSocket = serverSocket
                val port = serverSocket.localPort
                val redirectUri = "http://127.0.0.1:$port$CALLBACK_PATH"

                val authUrl = buildAuthUrl(
                    redirectUri = redirectUri,
                    codeChallenge = codeChallenge,
                    state = expectedState
                )
                openSystemBrowser(authUrl)

                val callbackParams = awaitLoopbackCallback(serverSocket)
                val error = callbackParams["error"]
                if (error != null) {
                    if (error == "access_denied") {
                        _state.value = GoogleAuthState.SignedOut
                    } else {
                        _state.value = GoogleAuthState.Error(message = error)
                    }
                    return@launch
                }

                val returnedState = callbackParams["state"]
                val authCode = callbackParams["code"]
                if (returnedState != expectedState || authCode.isNullOrBlank()) {
                    _state.value = GoogleAuthState.Error(message = "Invalid OAuth callback response")
                    return@launch
                }

                val tokenResponse = exchangeCodeForTokens(
                    code = authCode,
                    codeVerifier = codeVerifier,
                    redirectUri = redirectUri
                )
                val accessToken = tokenResponse.accessToken
                val refreshToken = tokenResponse.refreshToken
                    ?: tokenStorage.load()?.refreshToken
                    ?: error("Google did not return a refresh token")

                val expiresAt = System.currentTimeMillis() + (tokenResponse.expiresIn * 1000L)
                val email = fetchGoogleDriveUserEmail(httpClient, json, accessToken)

                tokenStorage.save(
                    StoredGoogleAuthData(
                        accessToken = accessToken,
                        refreshToken = refreshToken,
                        expiresAtEpochMillis = expiresAt,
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
            } catch (e: SocketException) {
                if (_state.value is GoogleAuthState.SigningIn) {
                    _state.value = GoogleAuthState.SignedOut
                }
            } catch (e: SocketTimeoutException) {
                _state.value = GoogleAuthState.Error(message = "Sign-in timed out")
            } catch (e: Throwable) {
                Logger.d("Desktop Google sign-in failed: ${e.message}")
                _state.value = GoogleAuthState.Error(message = e.message)
            } finally {
                runCatching { serverSocket?.close() }
                if (activeServerSocket === serverSocket) {
                    activeServerSocket = null
                }
            }
        }
    }

    override fun cancelSignIn() {
        runCatching { activeServerSocket?.close() }
        activeServerSocket = null
        signInJob?.cancel()
        signInJob = null
        if (_state.value is GoogleAuthState.SigningIn) {
            _state.value = GoogleAuthState.SignedOut
        }
    }

    override fun signOut() {
        cancelSignIn()
        scope.launch {
            tokenMutex.withLock {
                val stored = tokenStorage.load()
                val tokenToRevoke = stored?.refreshToken ?: stored?.accessToken
                if (!tokenToRevoke.isNullOrBlank()) {
                    runCatching {
                        httpClient.submitForm(
                            url = GOOGLE_REVOKE_ENDPOINT,
                            formParameters = parameters {
                                append("token", tokenToRevoke)
                            }
                        )
                    }
                }
                tokenStorage.clear()
                appPreferences.lastSyncedDataInfo.set(null)
                _state.value = GoogleAuthState.SignedOut
            }
        }
    }

    override suspend fun getAccessToken(forceRefresh: Boolean): Result<String> = tokenMutex.withLock {
        val stored = tokenStorage.load()
        if (stored == null || !stored.isSignedIn || stored.refreshToken.isNullOrBlank()) {
            return@withLock Result.failure(GoogleAuthRequiredException("Not signed in"))
        }

        val now = System.currentTimeMillis()
        val cachedAccessToken = stored.accessToken
        val expiresAt = stored.expiresAtEpochMillis ?: 0L
        if (!forceRefresh && !cachedAccessToken.isNullOrBlank() && expiresAt > now + EXPIRY_MARGIN_MS) {
            return@withLock Result.success(cachedAccessToken)
        }

        if (!isConfigured) {
            return@withLock Result.failure(GoogleAuthRequiredException("Desktop Google client ID is not configured"))
        }

        runCatching {
            val response = httpClient.submitForm(
                url = GOOGLE_TOKEN_ENDPOINT,
                formParameters = parameters {
                    append("client_id", clientId)
                    if (clientSecret.isNotBlank()) {
                        append("client_secret", clientSecret)
                    }
                    append("refresh_token", stored.refreshToken)
                    append("grant_type", "refresh_token")
                }
            )
            val body = response.bodyAsText()
            if (response.status != HttpStatusCode.OK) {
                val errorResponse = runCatching {
                    json.decodeFromString<GoogleOAuthErrorResponse>(body)
                }.getOrNull()
                if (errorResponse?.error == "invalid_grant" || response.status == HttpStatusCode.Unauthorized) {
                    throw GoogleAuthRequiredException("Google refresh token expired or revoked")
                }
                error("Token refresh failed (${response.status.value})")
            }

            val tokenResponse = json.decodeFromString<GoogleTokenResponse>(body)
            val newExpiresAt = System.currentTimeMillis() + (tokenResponse.expiresIn * 1000L)
            val newRefreshToken = tokenResponse.refreshToken ?: stored.refreshToken
            val email = stored.accountEmail
                ?: fetchGoogleDriveUserEmail(httpClient, json, tokenResponse.accessToken)

            tokenStorage.save(
                stored.copy(
                    accessToken = tokenResponse.accessToken,
                    refreshToken = newRefreshToken,
                    expiresAtEpochMillis = newExpiresAt,
                    accountEmail = email,
                    isSignedIn = true
                )
            )
            if (email != null && (_state.value as? GoogleAuthState.SignedIn)?.email == null) {
                _state.value = GoogleAuthState.SignedIn(email = email)
            }
            tokenResponse.accessToken
        }
    }

    override suspend fun onAuthInvalidated() {
        tokenMutex.withLock {
            val stored = tokenStorage.load() ?: return@withLock
            tokenStorage.save(stored.copy(accessToken = null, expiresAtEpochMillis = null))
        }
    }

    private fun buildAuthUrl(
        redirectUri: String,
        codeChallenge: String,
        state: String
    ): String {
        return URLBuilder(GOOGLE_AUTH_ENDPOINT).apply {
            parameters.append("client_id", clientId)
            parameters.append("redirect_uri", redirectUri)
            parameters.append("response_type", "code")
            parameters.append("scope", GOOGLE_DRIVE_APPDATA_SCOPE)
            parameters.append("code_challenge", codeChallenge)
            parameters.append("code_challenge_method", "S256")
            parameters.append("state", state)
            parameters.append("access_type", "offline")
            parameters.append("prompt", "consent")
        }.buildString()
    }

    private suspend fun exchangeCodeForTokens(
        code: String,
        codeVerifier: String,
        redirectUri: String
    ): GoogleTokenResponse {
        val response = httpClient.submitForm(
            url = GOOGLE_TOKEN_ENDPOINT,
            formParameters = parameters {
                append("client_id", clientId)
                if (clientSecret.isNotBlank()) {
                    append("client_secret", clientSecret)
                }
                append("code", code)
                append("code_verifier", codeVerifier)
                append("grant_type", "authorization_code")
                append("redirect_uri", redirectUri)
            }
        )
        val body = response.bodyAsText()
        if (response.status != HttpStatusCode.OK) {
            val errorResponse = runCatching {
                json.decodeFromString<GoogleOAuthErrorResponse>(body)
            }.getOrNull()
            error(errorResponse?.errorDescription ?: errorResponse?.error ?: "Token exchange failed (${response.status.value})")
        }
        return json.decodeFromString(body)
    }

    private suspend fun awaitLoopbackCallback(serverSocket: ServerSocket): Map<String, String> =
        withContext(Dispatchers.IO) {
            while (true) {
                var resultParams: Map<String, String>? = null
                serverSocket.accept().use { socket ->
                    socket.soTimeout = 10_000
                    val reader = BufferedReader(InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))
                    val requestLine = reader.readLine() ?: return@use
                    val target = requestLine.split(" ").getOrNull(1).orEmpty()

                    // Ignore browser requests for /favicon.ico etc.
                    if (!target.startsWith(CALLBACK_PATH)) {
                        val notFound = "HTTP/1.1 404 Not Found\r\nContent-Length: 0\r\nConnection: close\r\n\r\n"
                        socket.getOutputStream().write(notFound.toByteArray(StandardCharsets.UTF_8))
                        socket.getOutputStream().flush()
                        return@use
                    }

                    val query = target.substringAfter("?", "")
                    val params = parseQueryParams(query)
                    val isError = params.containsKey("error")
                    val html = buildCallbackHtml(isSuccess = !isError)
                    val htmlBytes = html.toByteArray(StandardCharsets.UTF_8)
                    val httpResponse = buildString {
                        append("HTTP/1.1 200 OK\r\n")
                        append("Content-Type: text/html; charset=UTF-8\r\n")
                        append("Content-Length: ${htmlBytes.size}\r\n")
                        append("Connection: close\r\n\r\n")
                    }.toByteArray(StandardCharsets.UTF_8)
                    socket.getOutputStream().apply {
                        write(httpResponse)
                        write(htmlBytes)
                        flush()
                    }
                    resultParams = params
                }
                if (resultParams != null) {
                    return@withContext resultParams!!
                }
            }
            @Suppress("UNREACHABLE_CODE")
            emptyMap()
        }

    private fun openSystemBrowser(url: String) {
        val os = System.getProperty("os.name").orEmpty().lowercase()
        val opened = when {
            os.contains("nux") -> runCatching {
                ProcessBuilder("xdg-open", url).start()
                true
            }.getOrDefault(false)

            else -> runCatching {
                if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                    Desktop.getDesktop().browse(URI(url))
                    true
                } else {
                    false
                }
            }.getOrDefault(false)
        }
        if (!opened) {
            if (os.contains("win")) {
                ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", url).start()
            } else if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(URI(url))
            } else {
                error("Could not open system browser")
            }
        }
    }

    private fun parseQueryParams(query: String): Map<String, String> {
        if (query.isBlank()) return emptyMap()
        return query.split("&").mapNotNull { pair ->
            val idx = pair.indexOf('=')
            if (idx <= 0) return@mapNotNull null
            val key = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8.name())
            val value = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8.name())
            key to value
        }.toMap()
    }

    private fun buildCallbackHtml(isSuccess: Boolean): String {
        val title = if (isSuccess) "Eiji — Signed in" else "Eiji — Sign-in canceled"
        val heading = if (isSuccess) "Connected to Google Drive" else "Sign-in was not completed"
        val body = if (isSuccess) {
            "You can close this tab and return to Eiji."
        } else {
            "You can close this tab and try again in Eiji."
        }
        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8">
              <meta name="viewport" content="width=device-width, initial-scale=1.0">
              <title>$title</title>
              <style>
                body { font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
                       display: flex; align-items: center; justify-content: center;
                       min-height: 100vh; margin: 0; background: #141416; color: #f2f2f5; }
                .card { padding: 32px 36px; border-radius: 16px; background: #1e1e22;
                        border: 1px solid #2e2e34; max-width: 420px; text-align: center; }
                h1 { margin: 0 0 12px; font-size: 20px; }
                p { margin: 0; color: #a8a8b3; font-size: 14px; line-height: 1.5; }
              </style>
            </head>
            <body>
              <div class="card">
                <h1>$heading</h1>
                <p>$body</p>
              </div>
            </body>
            </html>
        """.trimIndent()
    }

    private fun generateRandomUrlSafeString(byteLength: Int): String {
        val bytes = ByteArray(byteLength)
        SecureRandom().nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    private fun sha256Base64Url(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(input.toByteArray(StandardCharsets.US_ASCII))
        return Base64.getUrlEncoder().withoutPadding().encodeToString(digest)
    }

    @Serializable
    private data class GoogleTokenResponse(
        @SerialName("access_token") val accessToken: String,
        @SerialName("refresh_token") val refreshToken: String? = null,
        @SerialName("expires_in") val expiresIn: Long = 3600L
    )

    @Serializable
    private data class GoogleOAuthErrorResponse(
        val error: String? = null,
        @SerialName("error_description") val errorDescription: String? = null
    )

    private companion object {
        const val GOOGLE_AUTH_ENDPOINT = "https://accounts.google.com/o/oauth2/v2/auth"
        const val GOOGLE_TOKEN_ENDPOINT = "https://oauth2.googleapis.com/token"
        const val GOOGLE_REVOKE_ENDPOINT = "https://oauth2.googleapis.com/revoke"
        const val CALLBACK_PATH = "/callback"
        const val AUTH_TIMEOUT_MS = 5 * 60 * 1000
        const val EXPIRY_MARGIN_MS = 2L * 60L * 1000L
    }

}
