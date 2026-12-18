package ua.syt0r.kanji.core.sync.google

import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.ByteArrayContent
import io.ktor.utils.io.ByteReadChannel
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import ua.syt0r.kanji.core.logger.Logger
import ua.syt0r.kanji.core.user_data.preferences.PreferencesSyncDataInfo
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

data class RemoteSyncFile(
    val fileId: String,
    val syncDataInfo: PreferencesSyncDataInfo?,
    val extraDuplicateFileIds: List<String> = emptyList()
)

class GoogleDriveHttpException(
    val statusCode: HttpStatusCode,
    override val message: String?
) : Exception(message)

interface GoogleDriveSyncApi {
    suspend fun getRemoteSyncFile(): Result<RemoteSyncFile?>
    suspend fun downloadSyncFile(fileId: String): Result<ByteReadChannel>
    suspend fun uploadSyncFile(
        existingFileId: String?,
        syncDataInfo: PreferencesSyncDataInfo,
        zipBytes: ByteArray,
        extraFileIdsToDelete: List<String> = emptyList()
    ): Result<RemoteSyncFile>
}

class DefaultGoogleDriveSyncApi(
    private val googleAuthManager: GoogleAuthManager,
    private val httpClient: HttpClient,
    private val json: Json = Json { ignoreUnknownKeys = true }
) : GoogleDriveSyncApi {

    override suspend fun getRemoteSyncFile(): Result<RemoteSyncFile?> = runCatching {
        val response = executeAuthorized { token ->
            httpClient.get(DRIVE_FILES_URL) {
                header(HttpHeaders.Authorization, "Bearer $token")
                parameter("spaces", APPDATA_SPACE)
                parameter("q", "name = '$SYNC_FILE_NAME' and trashed = false")
                parameter("fields", "files(id,modifiedTime,appProperties)")
                parameter("orderBy", "modifiedTime desc")
                parameter("pageSize", "10")
            }
        }
        val listResponse = json.decodeFromString<DriveFileListResponse>(response.bodyAsText())
        val first = listResponse.files.firstOrNull() ?: return@runCatching null
        RemoteSyncFile(
            fileId = first.id,
            syncDataInfo = first.appProperties?.toSyncDataInfo(),
            extraDuplicateFileIds = listResponse.files.drop(1).map { it.id }
        )
    }

    override suspend fun downloadSyncFile(fileId: String): Result<ByteReadChannel> = runCatching {
        val response = executeAuthorized { token ->
            httpClient.get("$DRIVE_FILES_URL/$fileId") {
                header(HttpHeaders.Authorization, "Bearer $token")
                parameter("alt", "media")
            }
        }
        response.bodyAsChannel()
    }

    @OptIn(ExperimentalUuidApi::class)
    override suspend fun uploadSyncFile(
        existingFileId: String?,
        syncDataInfo: PreferencesSyncDataInfo,
        zipBytes: ByteArray,
        extraFileIdsToDelete: List<String>
    ): Result<RemoteSyncFile> = runCatching {
        val boundary = "eiji_sync_${Uuid.random().toHexDashString()}"
        val metadataJson = buildMetadataJson(
            isCreate = existingFileId == null,
            syncDataInfo = syncDataInfo
        )
        val multipartBytes = buildMultipartRelatedPayload(
            boundary = boundary,
            metadataJson = metadataJson,
            zipBytes = zipBytes
        )
        val contentType = ContentType("multipart", "related").withParameter("boundary", boundary)

        val response = executeAuthorized { token ->
            if (existingFileId == null) {
                httpClient.post(DRIVE_UPLOAD_URL) {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    parameter("uploadType", "multipart")
                    parameter("fields", "id,appProperties")
                    setBody(ByteArrayContent(multipartBytes, contentType))
                }
            } else {
                httpClient.patch("$DRIVE_UPLOAD_URL/$existingFileId") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    parameter("uploadType", "multipart")
                    parameter("fields", "id,appProperties")
                    setBody(ByteArrayContent(multipartBytes, contentType))
                }
            }
        }

        val uploaded = json.decodeFromString<DriveFileMetadata>(response.bodyAsText())

        extraFileIdsToDelete.forEach { duplicateId ->
            runCatching {
                executeAuthorized { token ->
                    httpClient.delete("$DRIVE_FILES_URL/$duplicateId") {
                        header(HttpHeaders.Authorization, "Bearer $token")
                    }
                }
            }.onFailure {
                Logger.d("Failed to remove duplicate sync file[$duplicateId]: ${it.message}")
            }
        }

        RemoteSyncFile(
            fileId = uploaded.id,
            syncDataInfo = uploaded.appProperties?.toSyncDataInfo() ?: syncDataInfo
        )
    }

    private suspend fun executeAuthorized(
        request: suspend (accessToken: String) -> HttpResponse
    ): HttpResponse {
        val token = googleAuthManager.getAccessToken(forceRefresh = false).getOrThrow()
        var response = request(token)
        if (response.status == HttpStatusCode.Unauthorized) {
            Logger.d("Google Drive returned 401, attempting token refresh")
            googleAuthManager.onAuthInvalidated()
            val refreshedToken = googleAuthManager.getAccessToken(forceRefresh = true).getOrThrow()
            response = request(refreshedToken)
            if (response.status == HttpStatusCode.Unauthorized) {
                throw GoogleAuthRequiredException("Google Drive authorization expired")
            }
        }
        if (response.status.value !in 200..299) {
            val errorBody = runCatching { response.bodyAsText() }.getOrNull().orEmpty()
            Logger.d("Google Drive request failed: status[${response.status}] body[$errorBody]")
            throw GoogleDriveHttpException(
                statusCode = response.status,
                message = errorBody.ifBlank { "${response.status.value} ${response.status.description}" }
            )
        }
        return response
    }

    private fun buildMetadataJson(
        isCreate: Boolean,
        syncDataInfo: PreferencesSyncDataInfo
    ): String {
        val obj: JsonObject = buildJsonObject {
            if (isCreate) {
                put("name", SYNC_FILE_NAME)
                put("parents", buildJsonArray { add(kotlinx.serialization.json.JsonPrimitive(APPDATA_SPACE)) })
            }
            put(
                "appProperties",
                buildJsonObject {
                    put(PROP_DATA_ID, syncDataInfo.dataId)
                    put(PROP_DATA_VERSION, syncDataInfo.dataVersion.toString())
                    put(PROP_DATA_TIMESTAMP, syncDataInfo.dataTimestamp?.toString() ?: "")
                }
            )
        }
        return json.encodeToString(obj)
    }

    private fun Map<String, String>.toSyncDataInfo(): PreferencesSyncDataInfo? {
        val dataId = this[PROP_DATA_ID]?.takeIf { it.isNotBlank() } ?: return null
        val dataVersion = this[PROP_DATA_VERSION]?.toLongOrNull() ?: return null
        val dataTimestamp = this[PROP_DATA_TIMESTAMP]?.takeIf { it.isNotBlank() }?.toLongOrNull()
        return PreferencesSyncDataInfo(
            dataId = dataId,
            dataVersion = dataVersion,
            dataTimestamp = dataTimestamp
        )
    }

    @Serializable
    private data class DriveFileListResponse(
        val files: List<DriveFileMetadata> = emptyList()
    )

    @Serializable
    private data class DriveFileMetadata(
        val id: String,
        val modifiedTime: String? = null,
        val appProperties: Map<String, String>? = null
    )

    companion object {
        const val SYNC_FILE_NAME = "eiji-sync-backup.zip"
        const val APPDATA_SPACE = "appDataFolder"
        private const val DRIVE_FILES_URL = "https://www.googleapis.com/drive/v3/files"
        private const val DRIVE_UPLOAD_URL = "https://www.googleapis.com/upload/drive/v3/files"
        private const val PROP_DATA_ID = "dataId"
        private const val PROP_DATA_VERSION = "dataVersion"
        private const val PROP_DATA_TIMESTAMP = "dataTimestamp"

        internal fun buildMultipartRelatedPayload(
            boundary: String,
            metadataJson: String,
            zipBytes: ByteArray
        ): ByteArray {
            val headerPart = buildString {
                append("--").append(boundary).append("\r\n")
                append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
                append(metadataJson).append("\r\n")
                append("--").append(boundary).append("\r\n")
                append("Content-Type: application/zip\r\n\r\n")
            }.encodeToByteArray()
            val footerPart = "\r\n--$boundary--\r\n".encodeToByteArray()

            val result = ByteArray(headerPart.size + zipBytes.size + footerPart.size)
            headerPart.copyInto(result, destinationOffset = 0)
            zipBytes.copyInto(result, destinationOffset = headerPart.size)
            footerPart.copyInto(result, destinationOffset = headerPart.size + zipBytes.size)
            return result
        }
    }

}
