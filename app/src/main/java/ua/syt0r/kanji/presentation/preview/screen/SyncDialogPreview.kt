package ua.syt0r.kanji.presentation.preview.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.tooling.preview.Preview
import ua.syt0r.kanji.core.sync.SyncDataDiffType
import ua.syt0r.kanji.core.sync.SyncDataSummary
import ua.syt0r.kanji.core.sync.SyncIssue
import ua.syt0r.kanji.presentation.common.theme.AppTheme
import ua.syt0r.kanji.presentation.screen.main.SyncDialogState
import ua.syt0r.kanji.presentation.screen.main.features.SyncDialog

@Preview
@Composable
private fun BasePreview(
    state: SyncDialogState = SyncDialogState.Uploading
) {
    AppTheme(false) {
        SyncDialog(
            state = rememberUpdatedState(state),
            cancelSync = { },
            resolveConflict = {},
            navigateToSyncSettings = {}
        )
    }
}

@Preview
@Composable
private fun DownloadPreview() = BasePreview(
    state = SyncDialogState.Downloading
)

@Preview
@Composable
private fun AccountErrorPreview() = BasePreview(
    state = SyncDialogState.Error.Api(
        issue = SyncIssue.NotAuthenticated
    )
)

@Preview
@Composable
private fun OtherErrorPreview() = BasePreview(
    state = SyncDialogState.Error.Api(
        issue = SyncIssue.Other(Throwable("Other issue occurred"))
    )
)

@Preview
@Composable
private fun ConflictRemotePreview() = BasePreview(
    state = SyncDialogState.Conflict(
        diffType = SyncDataDiffType.RemoteNewer,
        hasRemoteData = true,
        localDataTime = null,
        remoteDataTime = null,
        lastSyncTime = null,
        localSummary = SyncDataSummary(decksCount = 3, reviewsCount = 120),
        remoteSummary = SyncDataSummary(decksCount = 3, reviewsCount = 150)
    )
)

@Preview
@Composable
private fun ConflictLocalPreview() = BasePreview(
    state = SyncDialogState.Conflict(
        diffType = SyncDataDiffType.Incompatible,
        hasRemoteData = true,
        localDataTime = null,
        remoteDataTime = null,
        lastSyncTime = null,
        localSummary = SyncDataSummary(decksCount = 5, reviewsCount = 420),
        remoteSummary = SyncDataSummary(decksCount = 0, reviewsCount = 0)
    )
)

@Preview
@Composable
private fun RemoteUnsupportedPreview() = BasePreview(
    state = SyncDialogState.Error.Unsupported
)
