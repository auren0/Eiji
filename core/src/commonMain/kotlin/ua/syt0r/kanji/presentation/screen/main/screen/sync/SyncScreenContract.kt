package ua.syt0r.kanji.presentation.screen.main.screen.sync

import kotlinx.coroutines.flow.StateFlow
import ua.syt0r.kanji.core.sync.SyncSafetyBackupEntry
import ua.syt0r.kanji.core.sync.SyncSafetyBackupRetention
import ua.syt0r.kanji.core.sync.SyncState
import ua.syt0r.kanji.core.sync.google.GoogleSyncUnavailableReason
import ua.syt0r.kanji.core.user_data.preferences.PreferencesSyncDataInfo

interface SyncScreenContract {

    interface ViewModel {
        val state: StateFlow<ScreenState>
        val safetyBackupsState: StateFlow<SafetyBackupsUiState>
        fun signIn()
        fun cancelSignIn()
        fun signOut()
        fun sync()
        fun restoreSafetyBackup(entry: SyncSafetyBackupEntry)
        fun deleteSafetyBackup(entry: SyncSafetyBackupEntry)
        fun deleteSafetyBackupsOlderThanNewest(keepCount: Int = SyncSafetyBackupRetention.KEEP_NEWEST_BULK_COUNT)
        fun deleteAllSafetyBackups()
        fun setSafetyBackupsLimit(limit: Int)
        fun dismissSafetyBackupMessage()
    }

    data class SafetyBackupsUiState(
        val backups: List<SyncSafetyBackupEntry> = emptyList(),
        val keepLimit: Int = SyncSafetyBackupRetention.DEFAULT_LIMIT,
        val restoringFileName: String? = null,
        val isDeleting: Boolean = false,
        val restoreResult: SafetyBackupRestoreResult? = null,
        val deleteError: String? = null
    ) {
        val totalSizeBytes: Long
            get() = backups.sumOf { it.sizeBytes }

        val isBusy: Boolean
            get() = restoringFileName != null || isDeleting
    }

    sealed interface SafetyBackupRestoreResult {
        data object Success : SafetyBackupRestoreResult
        data class Error(val message: String?) : SafetyBackupRestoreResult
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
