package ua.syt0r.kanji.core.sync.google

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

const val GOOGLE_DRIVE_APPDATA_SCOPE = "https://www.googleapis.com/auth/drive.appdata"

@Serializable
data class StoredGoogleAuthData(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val expiresAtEpochMillis: Long? = null,
    val accountEmail: String? = null,
    val isSignedIn: Boolean = false
)

interface GoogleAuthTokenStorage {
    suspend fun load(): StoredGoogleAuthData?
    suspend fun save(data: StoredGoogleAuthData)
    suspend fun clear()
}

class GoogleAuthRequiredException(
    message: String? = null,
    cause: Throwable? = null
) : Exception(message, cause)

sealed interface GoogleAuthState {
    data object Loading : GoogleAuthState
    data object SignedOut : GoogleAuthState
    data object SigningIn : GoogleAuthState
    data class SignedIn(val email: String? = null) : GoogleAuthState
    data class Error(
        val message: String? = null,
        val isConfigurationMissing: Boolean = false
    ) : GoogleAuthState
}

enum class GoogleSyncUnavailableReason {
    ConfigurationMissing,
    PlayServicesUnavailable
}

interface GoogleAuthManager {
    val state: StateFlow<GoogleAuthState>
    val isConfigured: Boolean
    val unavailableReason: GoogleSyncUnavailableReason?
        get() = if (isConfigured) null else GoogleSyncUnavailableReason.ConfigurationMissing
    fun signIn()
    fun cancelSignIn()
    fun signOut()
    suspend fun getAccessToken(forceRefresh: Boolean = false): Result<String>
    suspend fun onAuthInvalidated()
}

internal suspend fun fetchGoogleDriveUserEmail(
    httpClient: HttpClient,
    json: Json,
    accessToken: String
): String? = runCatching {
    val response = httpClient.get("https://www.googleapis.com/drive/v3/about?fields=user(emailAddress)") {
        header(HttpHeaders.Authorization, "Bearer $accessToken")
    }
    if (response.status != HttpStatusCode.OK) return@runCatching null
    val root = json.parseToJsonElement(response.bodyAsText()).jsonObject
    root["user"]?.jsonObject?.get("emailAddress")?.jsonPrimitive?.content?.takeIf { it.isNotBlank() }
}.getOrNull()
