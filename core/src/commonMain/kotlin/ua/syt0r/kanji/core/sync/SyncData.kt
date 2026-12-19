package ua.syt0r.kanji.core.sync

import io.ktor.http.HttpStatusCode
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.Serializable
import ua.syt0r.kanji.core.sync.google.GoogleAuthRequiredException
import ua.syt0r.kanji.core.sync.google.GoogleDriveHttpException
import ua.syt0r.kanji.core.user_data.db.UserDataDatabase
import ua.syt0r.kanji.core.user_data.preferences.PreferencesSyncDataInfo

@Serializable
data class SyncDataSummary(
    val decksCount: Int,
    val reviewsCount: Long
) {
    val isEmpty: Boolean get() = decksCount == 0 && reviewsCount == 0L
}

sealed interface SyncIssue {

    data object NoConnection : SyncIssue
    data object NotAuthenticated : SyncIssue
    data class Other(val throwable: Throwable) : SyncIssue

    companion object {
        private val NetworkErrorSimpleNames = setOf(
            "UnresolvedAddressException",
            "UnknownHostException",
            "ConnectException",
            "NoRouteToHostException",
            "SocketTimeoutException",
            "ConnectTimeoutException",
            "HttpRequestTimeoutException",
            "SocketException",
            "ClosedChannelException"
        )

        fun classify(throwable: Throwable): SyncIssue {
            var current: Throwable? = throwable
            while (current != null) {
                when (current) {
                    is GoogleAuthRequiredException -> return NotAuthenticated
                    is GoogleDriveHttpException -> {
                        if (current.statusCode == HttpStatusCode.Unauthorized) {
                            return NotAuthenticated
                        }
                    }

                    is UnresolvedAddressException -> return NoConnection
                }
                if (current::class.simpleName in NetworkErrorSimpleNames) {
                    return NoConnection
                }
                current = current.cause
            }
            return Other(throwable)
        }
    }

}

sealed interface SyncFeatureState {

    object Loading : SyncFeatureState

    object Disabled : SyncFeatureState

    interface Enabled : SyncFeatureState {
        val state: StateFlow<SyncState>
        fun sync(): CompletableDeferred<SyncState>
        fun autoSync(): CompletableDeferred<SyncState>
        fun cancel()
        fun resolveConflict(strategy: SyncConflictResolveStrategy)
    }

    data class Error(
        val issue: SyncIssue
    ) : SyncFeatureState

}

sealed interface SyncState {

    data object Idle : SyncState

    data class Refreshing(val isSilent: Boolean = false) : SyncState

    sealed interface TrackingChanges : SyncState {
        val uploadAvailable: StateFlow<Boolean>

        object NoRemoteData : TrackingChanges {
            override val uploadAvailable: StateFlow<Boolean> = MutableStateFlow(true)
        }

        data class WithRemoteData(
            override val uploadAvailable: StateFlow<Boolean>
        ) : TrackingChanges

    }

    data class Uploading(val isSilent: Boolean = false) : SyncState

    object Downloading : SyncState

    object Canceled : SyncState

    data class Conflict(
        val diffType: SyncDataDiffType,
        val remoteDataInfo: PreferencesSyncDataInfo?,
        val localDataInfo: PreferencesSyncDataInfo,
        val cachedDataInfo: PreferencesSyncDataInfo?,
        val localSummary: SyncDataSummary,
        val remoteSummary: SyncDataSummary?
    ) : SyncState

    sealed interface Error : SyncState {
        data class Api(
            val issue: SyncIssue,
            val isSilent: Boolean = false
        ) : Error
    }

}

sealed interface SyncIntent {
    object AutoSync : SyncIntent
    object Refresh : SyncIntent
    object Sync : SyncIntent
    data class ResolveConflict(val strategy: SyncConflictResolveStrategy) : SyncIntent
    object Cancel : SyncIntent
}

enum class SyncConflictResolveStrategy { UploadLocal, DownloadRemote }

enum class SyncDataDiffType { Equal, LocalNewer, RemoteNewer, Incompatible, RemoteUnsupported, ConfirmUpload }

val CurrentSyncDataVersion = UserDataDatabase.Schema.version
