package ua.syt0r.kanji.presentation.screen.main.screen.sync

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import ua.syt0r.kanji.presentation.common.ui.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import ua.syt0r.kanji.presentation.common.ui.IconButton
import androidx.compose.material3.MaterialTheme
import ua.syt0r.kanji.presentation.common.ui.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import ua.syt0r.kanji.presentation.common.ui.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.filled.ErrorCircle
import io.github.composefluent.icons.filled.Stop
import io.github.composefluent.icons.regular.ArrowLeft
import io.github.composefluent.icons.regular.ArrowSync
import io.github.composefluent.icons.regular.Checkmark
import io.github.composefluent.icons.regular.Cloud
import io.github.composefluent.icons.regular.CloudCheckmark
import io.github.composefluent.icons.regular.CloudSync
import io.github.composefluent.icons.regular.Delete
import io.github.composefluent.icons.regular.History
import io.github.composefluent.icons.regular.PersonCircle
import io.github.composefluent.icons.regular.ShieldCheckmark
import io.github.composefluent.icons.regular.SignOut
import io.github.composefluent.icons.regular.Storage
import kotlinx.datetime.Instant
import kotlinx.datetime.format
import ua.syt0r.kanji.core.format
import ua.syt0r.kanji.core.sync.SyncIssue
import ua.syt0r.kanji.core.sync.SyncSafetyBackupEntry
import ua.syt0r.kanji.core.sync.SyncSafetyBackupRetention
import ua.syt0r.kanji.core.sync.SyncState
import ua.syt0r.kanji.core.sync.google.GoogleSyncUnavailableReason
import ua.syt0r.kanji.core.toLocalDateTime
import ua.syt0r.kanji.core.user_data.preferences.PreferencesSyncDataInfo
import ua.syt0r.kanji.presentation.common.CommonDateTimeFormat
import ua.syt0r.kanji.presentation.common.MultiplatformDialog
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.LocalReducedMotion
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.extraColorScheme
import ua.syt0r.kanji.presentation.common.theme.pressScale
import ua.syt0r.kanji.presentation.common.ui.EijiCard
import ua.syt0r.kanji.presentation.common.ui.FancyLoading
import ua.syt0r.kanji.presentation.common.ui.FilterChip
import ua.syt0r.kanji.presentation.common.ui.Icon
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.dashboard_common.IndicatorCircle
import ua.syt0r.kanji.presentation.screen.main.screen.sync.SyncScreenContract.SafetyBackupRestoreResult
import ua.syt0r.kanji.presentation.screen.main.screen.sync.SyncScreenContract.SafetyBackupsUiState
import ua.syt0r.kanji.presentation.screen.main.screen.sync.SyncScreenContract.ScreenState

private sealed interface PendingSafetyBackupDialog {
    data class Restore(val entry: SyncSafetyBackupEntry) : PendingSafetyBackupDialog
    data class DeleteSingle(val entry: SyncSafetyBackupEntry) : PendingSafetyBackupDialog
    data class DeleteOlder(val countToDelete: Int) : PendingSafetyBackupDialog
    data class DeleteAll(val count: Int, val totalSizeBytes: Long) : PendingSafetyBackupDialog
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyncScreenUI(
    state: State<ScreenState>,
    safetyBackupsState: State<SafetyBackupsUiState>,
    onUpClick: () -> Unit,
    signIn: () -> Unit,
    cancelSignIn: () -> Unit,
    signOut: () -> Unit,
    sync: () -> Unit,
    restoreSafetyBackup: (SyncSafetyBackupEntry) -> Unit,
    deleteSafetyBackup: (SyncSafetyBackupEntry) -> Unit,
    deleteOlderSafetyBackups: () -> Unit,
    deleteAllSafetyBackups: () -> Unit,
    setSafetyBackupsLimit: (Int) -> Unit
) {

    val strings = resolveString { this.sync }
    val reducedMotion = LocalReducedMotion.current
    var pendingDialog by remember { mutableStateOf<PendingSafetyBackupDialog?>(null) }

    when (val dialog = pendingDialog) {
        is PendingSafetyBackupDialog.Restore -> {
            val formattedDate = Instant.fromEpochMilliseconds(dialog.entry.timestampMillis)
                .toLocalDateTime()
                .format(CommonDateTimeFormat)
            val formattedSize = formatBackupSize(dialog.entry.sizeBytes)
            MultiplatformDialog(
                onDismissRequest = { pendingDialog = null },
                title = { Text(strings.safetyBackupRestoreConfirmTitle) },
                content = {
                    Text(
                        text = strings.safetyBackupRestoreConfirmMessage.format(
                            formattedDate,
                            formattedSize
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                buttons = {
                    TextButton(onClick = { pendingDialog = null }) {
                        Text(strings.cancelSignInButton)
                    }
                    Button(
                        onClick = {
                            pendingDialog = null
                            restoreSafetyBackup(dialog.entry)
                        }
                    ) {
                        Text(strings.safetyBackupRestoreConfirmButton)
                    }
                }
            )
        }

        is PendingSafetyBackupDialog.DeleteSingle -> {
            val formattedDate = Instant.fromEpochMilliseconds(dialog.entry.timestampMillis)
                .toLocalDateTime()
                .format(CommonDateTimeFormat)
            val formattedSize = formatBackupSize(dialog.entry.sizeBytes)
            MultiplatformDialog(
                onDismissRequest = { pendingDialog = null },
                title = { Text(strings.safetyBackupDeleteConfirmTitle) },
                content = {
                    Text(
                        text = strings.safetyBackupDeleteConfirmMessage.format(
                            formattedDate,
                            formattedSize
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                buttons = {
                    TextButton(onClick = { pendingDialog = null }) {
                        Text(strings.cancelSignInButton)
                    }
                    Button(
                        onClick = {
                            pendingDialog = null
                            deleteSafetyBackup(dialog.entry)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Text(strings.safetyBackupDeleteConfirmButton)
                    }
                }
            )
        }

        is PendingSafetyBackupDialog.DeleteOlder -> {
            MultiplatformDialog(
                onDismissRequest = { pendingDialog = null },
                title = { Text(strings.safetyBackupsDeleteOlderConfirmTitle) },
                content = {
                    Text(
                        text = strings.safetyBackupsDeleteOlderConfirmMessage.format(
                            dialog.countToDelete.toString()
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                buttons = {
                    TextButton(onClick = { pendingDialog = null }) {
                        Text(strings.cancelSignInButton)
                    }
                    Button(
                        onClick = {
                            pendingDialog = null
                            deleteOlderSafetyBackups()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Text(strings.safetyBackupDeleteConfirmButton)
                    }
                }
            )
        }

        is PendingSafetyBackupDialog.DeleteAll -> {
            MultiplatformDialog(
                onDismissRequest = { pendingDialog = null },
                title = { Text(strings.safetyBackupsDeleteAllConfirmTitle) },
                content = {
                    Text(
                        text = strings.safetyBackupsDeleteAllConfirmMessage.format(
                            dialog.count.toString(),
                            formatBackupSize(dialog.totalSizeBytes)
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                buttons = {
                    TextButton(onClick = { pendingDialog = null }) {
                        Text(strings.cancelSignInButton)
                    }
                    Button(
                        onClick = {
                            pendingDialog = null
                            deleteAllSafetyBackups()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Text(strings.safetyBackupDeleteConfirmButton)
                    }
                }
            )
        }

        null -> Unit
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.title) },
                navigationIcon = {
                    IconButton(onClick = onUpClick) {
                        Icon(Icons.Regular.ArrowLeft, null)
                    }
                }
            )
        }
    ) { paddingValues ->

        AnimatedContent(
            targetState = state.value,
            contentKey = {
                when (it) {
                    ScreenState.Loading -> "loading"
                    is ScreenState.SignedOut -> "signed_out"
                    is ScreenState.SignedIn -> "signed_in"
                }
            },
            transitionSpec = { Motion.fadeTransition(reducedMotion = reducedMotion) },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            label = "SyncScreenState"
        ) { screenState ->

            when (screenState) {
                ScreenState.Loading -> {
                    FancyLoading(Modifier.fillMaxSize().wrapContentSize())
                }

                is ScreenState.SignedOut -> {
                    SignedOutContent(
                        state = screenState,
                        safetyBackupsState = safetyBackupsState.value,
                        signIn = signIn,
                        cancelSignIn = cancelSignIn,
                        onRestoreBackupClick = { pendingDialog = PendingSafetyBackupDialog.Restore(it) },
                        onDeleteBackupClick = { pendingDialog = PendingSafetyBackupDialog.DeleteSingle(it) },
                        onDeleteOlderClick = { count ->
                            pendingDialog = PendingSafetyBackupDialog.DeleteOlder(count)
                        },
                        onDeleteAllClick = { count, totalSize ->
                            pendingDialog = PendingSafetyBackupDialog.DeleteAll(count, totalSize)
                        },
                        onKeepLimitSelected = setSafetyBackupsLimit
                    )
                }

                is ScreenState.SignedIn -> {
                    SignedInContent(
                        state = screenState,
                        safetyBackupsState = safetyBackupsState.value,
                        signIn = signIn,
                        signOut = signOut,
                        sync = sync,
                        onRestoreBackupClick = { pendingDialog = PendingSafetyBackupDialog.Restore(it) },
                        onDeleteBackupClick = { pendingDialog = PendingSafetyBackupDialog.DeleteSingle(it) },
                        onDeleteOlderClick = { count ->
                            pendingDialog = PendingSafetyBackupDialog.DeleteOlder(count)
                        },
                        onDeleteAllClick = { count, totalSize ->
                            pendingDialog = PendingSafetyBackupDialog.DeleteAll(count, totalSize)
                        },
                        onKeepLimitSelected = setSafetyBackupsLimit
                    )
                }
            }

        }

    }

}

@Composable
private fun SyncScrollableColumn(
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .wrapContentWidth()
            .widthIn(max = Dimens.CompactContentWidth)
            .fillMaxWidth()
            .padding(horizontal = Dimens.ContentPadding, vertical = Dimens.SpacingBig),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingLarge)
    ) {
        content()
        Spacer(Modifier.height(Dimens.SpacingMid))
    }
}

@Composable
private fun SignedOutContent(
    state: ScreenState.SignedOut,
    safetyBackupsState: SafetyBackupsUiState,
    signIn: () -> Unit,
    cancelSignIn: () -> Unit,
    onRestoreBackupClick: (SyncSafetyBackupEntry) -> Unit,
    onDeleteBackupClick: (SyncSafetyBackupEntry) -> Unit,
    onDeleteOlderClick: (Int) -> Unit,
    onDeleteAllClick: (Int, Long) -> Unit,
    onKeepLimitSelected: (Int) -> Unit
) {
    val strings = resolveString { this.sync }
    val localData = state.localDataState.collectAsState().value

    SyncScrollableColumn {
        EijiCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimens.ContentPadding),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingLarge)
                ) {
                    IconBadge(
                        imageVector = Icons.Regular.CloudSync,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = strings.guideTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strings.googleDriveSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = strings.guideMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                SafetyInfoRow(text = strings.offlineNote)

                if (state.isSigningIn) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Dimens.RadiusMedium))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .padding(Dimens.CardPadding),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = strings.signingInMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = cancelSignIn) {
                            Text(strings.cancelSignInButton)
                        }
                    }
                } else {
                    val signInInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = signIn,
                        enabled = !state.isConfigurationMissing,
                        interactionSource = signInInteraction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .pressScale(signInInteraction, pressedScale = 0.98f),
                        shape = RoundedCornerShape(Dimens.RadiusMedium)
                    ) {
                        Icon(Icons.Regular.CloudSync, null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.signInButton,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        if (state.isConfigurationMissing) {
            val isPlayServicesMissing =
                state.unavailableReason == GoogleSyncUnavailableReason.PlayServicesUnavailable
            ErrorBannerCard(
                title = if (isPlayServicesMissing) strings.playServicesMissingTitle else strings.notConfiguredTitle,
                message = if (isPlayServicesMissing) strings.playServicesMissingMessage else strings.notConfiguredMessage
            )
        } else if (state.errorMessage != null) {
            ErrorBannerCard(
                title = strings.errorOtherTitle,
                message = state.errorMessage
            )
        }

        LocalSyncDataCard(localData = localData)

        SafetyBackupsCard(
            state = safetyBackupsState,
            onRestoreClick = onRestoreBackupClick,
            onDeleteClick = onDeleteBackupClick,
            onDeleteOlderClick = onDeleteOlderClick,
            onDeleteAllClick = onDeleteAllClick,
            onKeepLimitSelected = onKeepLimitSelected
        )
    }
}

@Composable
private fun SignedInContent(
    state: ScreenState.SignedIn,
    safetyBackupsState: SafetyBackupsUiState,
    signIn: () -> Unit,
    signOut: () -> Unit,
    sync: () -> Unit,
    onRestoreBackupClick: (SyncSafetyBackupEntry) -> Unit,
    onDeleteBackupClick: (SyncSafetyBackupEntry) -> Unit,
    onDeleteOlderClick: (Int) -> Unit,
    onDeleteAllClick: (Int, Long) -> Unit,
    onKeepLimitSelected: (Int) -> Unit
) {
    val strings = resolveString { this.sync }
    val syncState = state.syncState.collectAsState().value
    val localData = state.localDataState.collectAsState().value

    val isBusy = syncState is SyncState.Refreshing ||
            syncState is SyncState.Uploading ||
            syncState is SyncState.Downloading

    SyncScrollableColumn {
        // Connected Google Account Card
        EijiCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimens.CardPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
            ) {
                IconBadge(
                    imageVector = Icons.Regular.PersonCircle,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = strings.connectedAccountTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = state.email ?: strings.connectedAccountFallback,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = signOut,
                    shape = RoundedCornerShape(Dimens.RadiusMedium)
                ) {
                    Icon(Icons.Regular.SignOut, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.signOutButton,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        // Sync Status Card
        SyncStatusCard(syncState = syncState)

        // Error details if any
        if (syncState is SyncState.Error.Api) {
            SyncErrorCard(
                issue = syncState.issue,
                onReSignIn = signIn
            )
        }

        // Local Data + Safety Backup Card
        LocalSyncDataCard(
            localData = localData,
            showSafetyNote = true
        )

        // Primary Sync Now Button
        val syncInteraction = remember { MutableInteractionSource() }
        Button(
            onClick = sync,
            enabled = !isBusy,
            interactionSource = syncInteraction,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .pressScale(syncInteraction, pressedScale = 0.98f),
            shape = RoundedCornerShape(Dimens.RadiusMedium),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        ) {
            if (isBusy) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Icon(Icons.Regular.ArrowSync, null)
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = strings.syncButton,
                style = MaterialTheme.typography.labelLarge
            )
        }

        SafetyBackupsCard(
            state = safetyBackupsState,
            onRestoreClick = onRestoreBackupClick,
            onDeleteClick = onDeleteBackupClick,
            onDeleteOlderClick = onDeleteOlderClick,
            onDeleteAllClick = onDeleteAllClick,
            onKeepLimitSelected = onKeepLimitSelected
        )
    }
}

@Composable
private fun SyncStatusCard(syncState: SyncState) {
    val strings = resolveString { this.sync }

    val statusMessage: String
    val borderColor: Color?
    val leadingIcon: ImageVector
    val trailingContent: @Composable () -> Unit

    when (syncState) {
        SyncState.Idle -> {
            statusMessage = strings.statusMessageIdle
            borderColor = null
            leadingIcon = Icons.Regular.Cloud
            trailingContent = {}
        }

        is SyncState.Refreshing -> {
            statusMessage = strings.statusMessageLoading
            borderColor = null
            leadingIcon = Icons.Regular.CloudSync
            trailingContent = {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            }
        }

        is SyncState.Conflict -> {
            statusMessage = strings.statusMessageDataDiffer
            borderColor = MaterialTheme.extraColorScheme.due.copy(alpha = 0.5f)
            leadingIcon = Icons.Regular.CloudSync
            trailingContent = {
                IndicatorCircle(MaterialTheme.extraColorScheme.due, modifier = Modifier.size(12.dp))
            }
        }

        is SyncState.TrackingChanges -> {
            val uploadAvailable = syncState.uploadAvailable.collectAsState().value
            if (uploadAvailable) {
                statusMessage = strings.statusMessageLocalNewer
                borderColor = null
                leadingIcon = Icons.Regular.Cloud
                trailingContent = {
                    IndicatorCircle(MaterialTheme.extraColorScheme.due, modifier = Modifier.size(12.dp))
                }
            } else {
                statusMessage = strings.statusMessageUpToDate
                borderColor = MaterialTheme.extraColorScheme.success.copy(alpha = 0.45f)
                leadingIcon = Icons.Regular.CloudCheckmark
                trailingContent = {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(Dimens.RadiusSmall))
                            .background(MaterialTheme.extraColorScheme.success),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Regular.Checkmark,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.surface
                        )
                    }
                }
            }
        }

        is SyncState.Error.Api -> {
            statusMessage = strings.statusMessageError
            borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
            leadingIcon = Icons.Regular.Cloud
            trailingContent = {
                IndicatorCircle(MaterialTheme.colorScheme.error, modifier = Modifier.size(12.dp))
            }
        }

        is SyncState.Uploading -> {
            statusMessage = strings.statusMessageUploading
            borderColor = null
            leadingIcon = Icons.Regular.CloudSync
            trailingContent = {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            }
        }

        SyncState.Downloading -> {
            statusMessage = strings.statusMessageDownloading
            borderColor = null
            leadingIcon = Icons.Regular.CloudSync
            trailingContent = {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            }
        }

        SyncState.Canceled -> {
            statusMessage = strings.statusMessageCanceled
            borderColor = null
            leadingIcon = Icons.Regular.Cloud
            trailingContent = {
                Icon(Icons.Filled.Stop, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    EijiCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = borderColor ?: MaterialTheme.colorScheme.outlineVariant
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.CardPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
        ) {
            IconBadge(
                imageVector = leadingIcon,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = strings.statusTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = statusMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            trailingContent()
        }
    }
}

@Composable
private fun SyncErrorCard(
    issue: SyncIssue,
    onReSignIn: () -> Unit
) {
    val strings = resolveString { this.sync }

    val title: String
    val message: String
    val showSignInAction: Boolean

    when (issue) {
        SyncIssue.NoConnection -> {
            title = strings.errorNoConnectionTitle
            message = strings.errorNoConnectionMessage
            showSignInAction = false
        }

        SyncIssue.NotAuthenticated -> {
            title = strings.errorSessionExpiredTitle
            message = strings.errorSessionExpiredMessage
            showSignInAction = true
        }

        is SyncIssue.Other -> {
            title = strings.errorOtherTitle
            message = issue.throwable.message ?: strings.errorOtherMessageFallback
            showSignInAction = false
        }
    }

    ErrorBannerCard(
        title = title,
        message = message,
        actionLabel = if (showSignInAction) strings.signInButton else null,
        onActionClick = if (showSignInAction) onReSignIn else null
    )
}

@Composable
private fun ErrorBannerCard(
    title: String,
    message: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    EijiCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.CardPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
            ) {
                Icon(
                    imageVector = Icons.Filled.ErrorCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (actionLabel != null && onActionClick != null) {
                OutlinedButton(
                    onClick = onActionClick,
                    shape = RoundedCornerShape(Dimens.RadiusMedium)
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
private fun LocalSyncDataCard(
    localData: PreferencesSyncDataInfo,
    showSafetyNote: Boolean = false
) {
    val strings = resolveString { this.sync }
    val formattedTimestamp = localData.dataTimestamp
        ?.let { Instant.fromEpochMilliseconds(it) }
        ?.toLocalDateTime()
        ?.format(CommonDateTimeFormat)
        ?: "-"

    EijiCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.CardPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
            ) {
                IconBadge(
                    imageVector = Icons.Regular.Storage,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = strings.localDataTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = strings.localDataIdTemplate.format(localData.dataId.ifBlank { "-" }),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1
                    )
                    Text(
                        text = strings.localDataTimestampTemplate.format(formattedTimestamp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (showSafetyNote) {
                SafetyInfoRow(text = strings.safetyBackupNote)
            }
        }
    }
}

@Composable
private fun SafetyInfoRow(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.RadiusSmall))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f))
            .padding(horizontal = Dimens.SpacingBig, vertical = Dimens.SpacingMid),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
    ) {
        Icon(
            imageVector = Icons.Regular.ShieldCheckmark,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SafetyBackupsCard(
    state: SafetyBackupsUiState,
    onRestoreClick: (SyncSafetyBackupEntry) -> Unit,
    onDeleteClick: (SyncSafetyBackupEntry) -> Unit,
    onDeleteOlderClick: (Int) -> Unit,
    onDeleteAllClick: (Int, Long) -> Unit,
    onKeepLimitSelected: (Int) -> Unit
) {
    val strings = resolveString { this.sync }
    val olderCount = (state.backups.size - SyncSafetyBackupRetention.KEEP_NEWEST_BULK_COUNT)
        .coerceAtLeast(0)

    EijiCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.CardPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
            ) {
                IconBadge(
                    imageVector = Icons.Regular.History,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = strings.safetyBackupsTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = strings.safetyBackupsSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = strings.safetyBackupsSummaryTemplate.format(
                            state.backups.size.toString(),
                            formatBackupSize(state.totalSizeBytes)
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Dimens.RadiusSmall))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f))
                    .padding(horizontal = Dimens.SpacingBig, vertical = Dimens.SpacingSmall),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
            ) {
                Text(
                    text = strings.safetyBackupsKeepLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)) {
                    SyncSafetyBackupRetention.LIMIT_OPTIONS.forEach { option ->
                        FilterChip(
                            selected = state.keepLimit == option,
                            onClick = { onKeepLimitSelected(option) },
                            label = {
                                Text(
                                    text = option.toString(),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        )
                    }
                }
            }

            when (val result = state.restoreResult) {
                SafetyBackupRestoreResult.Success -> {
                    Text(
                        text = strings.safetyBackupRestoreSuccess,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.extraColorScheme.success
                    )
                }

                is SafetyBackupRestoreResult.Error -> {
                    Text(
                        text = strings.safetyBackupRestoreError.format(
                            result.message ?: strings.errorOtherMessageFallback
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                null -> Unit
            }

            state.deleteError?.let { errorMessage ->
                Text(
                    text = strings.safetyBackupDeleteError.format(
                        errorMessage.ifBlank { strings.errorOtherMessageFallback }
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (state.backups.isEmpty()) {
                Text(
                    text = strings.safetyBackupsEmpty,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall),
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
                ) {
                    OutlinedButton(
                        onClick = { onDeleteOlderClick(olderCount) },
                        enabled = olderCount > 0 && !state.isBusy,
                        shape = RoundedCornerShape(Dimens.RadiusMedium)
                    ) {
                        Text(
                            text = strings.safetyBackupsDeleteOlderButton,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    OutlinedButton(
                        onClick = { onDeleteAllClick(state.backups.size, state.totalSizeBytes) },
                        enabled = !state.isBusy,
                        shape = RoundedCornerShape(Dimens.RadiusMedium),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Regular.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.safetyBackupsDeleteAllButton,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)) {
                    state.backups.forEach { entry ->
                        val isRestoring = state.restoringFileName == entry.fileName
                        val formattedDate = Instant.fromEpochMilliseconds(entry.timestampMillis)
                            .toLocalDateTime()
                            .format(CommonDateTimeFormat)
                        val formattedSize = formatBackupSize(entry.sizeBytes)

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(Dimens.RadiusSmall))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f))
                                .padding(horizontal = Dimens.SpacingBig, vertical = Dimens.SpacingMid),
                            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = formattedDate,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = formattedSize,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(
                                    Dimens.SpacingSmall,
                                    Alignment.End
                                ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { onRestoreClick(entry) },
                                    enabled = !state.isBusy,
                                    shape = RoundedCornerShape(Dimens.RadiusMedium)
                                ) {
                                    if (isRestoring) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Text(
                                            text = strings.safetyBackupRestoreButton,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = { onDeleteClick(entry) },
                                    enabled = !state.isBusy,
                                    shape = RoundedCornerShape(Dimens.RadiusMedium),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Regular.Delete,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = strings.safetyBackupDeleteButton,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatBackupSize(sizeBytes: Long): String {
    return when {
        sizeBytes < 1024L -> "$sizeBytes B"
        sizeBytes < 1024L * 1024L -> {
            val kbTimes10 = (sizeBytes * 10L) / 1024L
            "${kbTimes10 / 10}.${kbTimes10 % 10} KB"
        }

        else -> {
            val mbTimes10 = (sizeBytes * 10L) / (1024L * 1024L)
            "${mbTimes10 / 10}.${mbTimes10 % 10} MB"
        }
    }
}

@Composable
private fun IconBadge(
    imageVector: ImageVector,
    containerColor: Color,
    contentColor: Color
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(Dimens.RadiusMedium))
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(22.dp)
        )
    }
}
