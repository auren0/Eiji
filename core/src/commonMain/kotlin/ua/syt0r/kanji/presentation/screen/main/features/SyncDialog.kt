package ua.syt0r.kanji.presentation.screen.main.features

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.CloudArrowDown
import io.github.composefluent.icons.regular.CloudArrowUp
import io.github.composefluent.icons.regular.CloudError
import io.github.composefluent.icons.regular.CloudSync
import io.github.composefluent.icons.regular.Dismiss
import kotlinx.datetime.format
import ua.syt0r.kanji.core.format
import ua.syt0r.kanji.core.sync.SyncConflictResolveStrategy
import ua.syt0r.kanji.core.sync.SyncDataDiffType
import ua.syt0r.kanji.core.sync.SyncDataSummary
import ua.syt0r.kanji.core.sync.SyncIssue
import ua.syt0r.kanji.presentation.common.CommonDateTimeFormat
import ua.syt0r.kanji.presentation.common.MultiplatformDialog
import ua.syt0r.kanji.presentation.common.copyCentered
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.pressScale
import ua.syt0r.kanji.presentation.common.ui.Icon
import ua.syt0r.kanji.presentation.screen.main.SyncDialogState

@Composable
fun SyncDialog(
    state: State<SyncDialogState>,
    cancelSync: () -> Unit,
    resolveConflict: (SyncConflictResolveStrategy) -> Unit,
    navigateToSyncSettings: () -> Unit
) {

    val strings = resolveString { syncDialog }
    val dialogContent: @Composable ColumnScope.() -> Unit
    val dialogButtons: @Composable () -> Unit

    when (val currentState = state.value) {
        SyncDialogState.Hidden -> return

        SyncDialogState.Uploading -> {
            dialogContent = {
                LoadingLayout(
                    imageVector = Icons.Regular.CloudArrowUp,
                    message = strings.uploadingMessage
                )
            }
            dialogButtons = {
                DialogButton(
                    onClick = cancelSync,
                    imageVector = Icons.Regular.Dismiss,
                    label = strings.buttonCancel
                )
            }
        }

        SyncDialogState.Downloading -> {
            dialogContent = {
                LoadingLayout(
                    imageVector = Icons.Regular.CloudArrowDown,
                    message = strings.downloadingMessage
                )
            }
            dialogButtons = {
                DialogButton(
                    onClick = cancelSync,
                    imageVector = Icons.Regular.Dismiss,
                    label = strings.buttonCancel
                )
            }
        }

        is SyncDialogState.Conflict -> {
            dialogContent = {
                val title: String
                val message: String

                when (currentState.diffType) {
                    SyncDataDiffType.RemoteNewer -> {
                        title = strings.conflictRemoteNewerTitle
                        message = strings.conflictRemoteNewerMessage
                    }

                    SyncDataDiffType.Incompatible -> {
                        title = strings.conflictIncompatibleTitle
                        message = strings.conflictIncompatibleMessage
                    }

                    SyncDataDiffType.ConfirmUpload -> {
                        title = strings.conflictConfirmUploadTitle
                        message = strings.conflictConfirmUploadMessage
                    }

                    else -> error("Unexpected diffType[${currentState.diffType}] for conflict state")
                }

                MessageLayout(
                    title = title,
                    message = message,
                    imageVector = Icons.Regular.CloudSync,
                    iconTint = MaterialTheme.colorScheme.primary,
                    iconContainerColor = MaterialTheme.colorScheme.primaryContainer
                )

                Spacer(Modifier.height(Dimens.SpacingSmall))

                SyncComparisonCard(
                    title = strings.conflictLocalSectionTitle,
                    countsText = strings.conflictCountsTemplate.format(
                        currentState.localSummary.decksCount.toString(),
                        currentState.localSummary.reviewsCount.toString()
                    ),
                    updatedText = strings.conflictUpdatedTemplate.format(
                        currentState.localDataTime?.format(CommonDateTimeFormat) ?: "-"
                    ),
                    isEmptyWarning = currentState.localSummary.isEmpty
                )

                SyncComparisonCard(
                    title = strings.conflictRemoteSectionTitle,
                    countsText = when {
                        !currentState.hasRemoteData -> strings.conflictNoRemoteBackup
                        currentState.remoteSummary != null -> strings.conflictCountsTemplate.format(
                            currentState.remoteSummary.decksCount.toString(),
                            currentState.remoteSummary.reviewsCount.toString()
                        )

                        else -> strings.conflictCountsUnknown
                    },
                    updatedText = if (currentState.hasRemoteData) {
                        strings.conflictUpdatedTemplate.format(
                            currentState.remoteDataTime?.format(CommonDateTimeFormat) ?: "-"
                        )
                    } else {
                        null
                    },
                    isEmptyWarning = currentState.hasRemoteData && currentState.remoteSummary?.isEmpty == true
                )

                if (currentState.localSummary.isEmpty) {
                    WarningText(strings.conflictLocalEmptyWarning)
                }

                if (currentState.hasRemoteData && currentState.remoteSummary?.isEmpty == true) {
                    WarningText(strings.conflictRemoteEmptyWarning)
                }

                Text(
                    text = strings.safetyBackupNotice,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }
            dialogButtons = {
                val showUpload = currentState.diffType in setOf(
                    SyncDataDiffType.Incompatible,
                    SyncDataDiffType.ConfirmUpload
                )
                val showDownload = currentState.hasRemoteData && currentState.diffType in setOf(
                    SyncDataDiffType.RemoteNewer,
                    SyncDataDiffType.Incompatible,
                    SyncDataDiffType.ConfirmUpload
                )

                if (showUpload) {
                    DialogButton(
                        onClick = { resolveConflict(SyncConflictResolveStrategy.UploadLocal) },
                        imageVector = Icons.Regular.CloudArrowUp,
                        label = strings.buttonUpload,
                        emphasized = false
                    )
                }

                if (showDownload) {
                    val emphasizeDownload = currentState.diffType == SyncDataDiffType.RemoteNewer &&
                            currentState.remoteSummary?.isEmpty != true
                    DialogButton(
                        onClick = { resolveConflict(SyncConflictResolveStrategy.DownloadRemote) },
                        imageVector = Icons.Regular.CloudArrowDown,
                        label = strings.buttonDownload,
                        emphasized = emphasizeDownload
                    )
                }

                DialogButton(
                    onClick = cancelSync,
                    imageVector = Icons.Regular.Dismiss,
                    label = strings.buttonCancel
                )
            }
        }

        is SyncDialogState.Error.Api -> {
            dialogContent = {
                val title: String
                val message: String

                when (val issue = currentState.issue) {
                    SyncIssue.NoConnection -> {
                        title = strings.errorNoNetworkTitle
                        message = strings.errorNoNetworkMessage
                    }

                    SyncIssue.NotAuthenticated -> {
                        title = strings.errorNotAuthenticatedTitle
                        message = strings.errorNotAuthenticatedMessage
                    }

                    is SyncIssue.Other -> {
                        title = strings.errorUnexpectedErrorTitle
                        message = issue.throwable.message ?: strings.errorUnexpectedErrorMessage
                    }
                }

                MessageLayout(
                    title = title,
                    message = message,
                    imageVector = Icons.Regular.CloudError,
                    iconTint = MaterialTheme.colorScheme.error,
                    iconContainerColor = MaterialTheme.colorScheme.errorContainer
                )
            }
            dialogButtons = {
                if (currentState.issue == SyncIssue.NotAuthenticated) {
                    DialogButton(
                        onClick = navigateToSyncSettings,
                        imageVector = Icons.Regular.CloudSync,
                        label = strings.buttonSyncSettings,
                        emphasized = true
                    )
                }
                DialogButton(
                    onClick = cancelSync,
                    imageVector = Icons.Regular.Dismiss,
                    label = strings.buttonCancel
                )
            }
        }

        is SyncDialogState.Error.Unsupported -> {
            dialogContent = {
                MessageLayout(
                    title = strings.errorUnsupportedDataTitle,
                    message = strings.errorUnsupportedDataMessage,
                    imageVector = Icons.Regular.CloudError,
                    iconTint = MaterialTheme.colorScheme.error,
                    iconContainerColor = MaterialTheme.colorScheme.errorContainer
                )
            }
            dialogButtons = {
                DialogButton(
                    onClick = { resolveConflict(SyncConflictResolveStrategy.UploadLocal) },
                    imageVector = Icons.Regular.CloudArrowUp,
                    label = strings.buttonUpload
                )
                DialogButton(
                    onClick = cancelSync,
                    imageVector = Icons.Regular.Dismiss,
                    label = strings.buttonCancel
                )
            }
        }
    }

    MultiplatformDialog(
        onDismissRequest = {},
        title = { Text(strings.title) },
        content = {
            Column(
                verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
            ) {
                dialogContent()
                Spacer(Modifier.height(Dimens.SpacingMid))
                dialogButtons()
            }
        },
        buttons = { }
    )

}

@Composable
private fun DialogButton(
    onClick: () -> Unit,
    imageVector: ImageVector,
    label: String,
    emphasized: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bgColor = if (emphasized) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = if (emphasized) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactionSource, pressedScale = 0.98f)
            .clip(RoundedCornerShape(Dimens.RadiusMedium))
            .background(bgColor)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(horizontal = Dimens.SpacingLarge, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = null,
            tint = contentColor
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copyCentered(),
            color = contentColor
        )
    }
}

@Composable
private fun LoadingLayout(
    imageVector: ImageVector,
    message: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingBig),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.SpacingBig, vertical = Dimens.SpacingSmall)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(Dimens.RadiusCard))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = imageVector,
                contentDescription = null,
                modifier = Modifier.size(30.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            strokeCap = StrokeCap.Round
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun MessageLayout(
    title: String,
    message: String,
    imageVector: ImageVector = Icons.Regular.CloudSync,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    iconContainerColor: Color = MaterialTheme.colorScheme.primaryContainer
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.SpacingBig)
    ) {
        Box(
            modifier = Modifier
                .padding(bottom = Dimens.SpacingBig)
                .size(56.dp)
                .clip(RoundedCornerShape(Dimens.RadiusCard))
                .background(iconContainerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = imageVector,
                contentDescription = null,
                modifier = Modifier.size(30.dp),
                tint = iconTint
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = Dimens.SpacingSmall)
        )

        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SyncComparisonCard(
    title: String,
    countsText: String,
    updatedText: String?,
    isEmptyWarning: Boolean
) {
    val bgColor = if (isEmptyWarning) {
        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.RadiusMedium))
            .background(bgColor)
            .padding(horizontal = Dimens.SpacingBig, vertical = Dimens.SpacingMid),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = countsText,
            style = MaterialTheme.typography.bodySmall,
            color = if (isEmptyWarning) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
        if (updatedText != null) {
            Text(
                text = updatedText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WarningText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.SpacingSmall)
    )
}
