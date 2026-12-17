package ua.syt0r.kanji.presentation.screen.main.screen.sync

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowLeft
import io.github.composefluent.icons.regular.ChevronRight
import io.github.composefluent.icons.regular.Checkmark
import io.github.composefluent.icons.filled.ErrorCircle
import io.github.composefluent.icons.regular.Storage
import io.github.composefluent.icons.regular.ArrowSync
import io.github.composefluent.icons.regular.Cloud
import io.github.composefluent.icons.filled.Stop
import androidx.compose.material3.ExperimentalMaterial3Api
import ua.syt0r.kanji.presentation.common.ui.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.datetime.Instant
import kotlinx.datetime.format
import ua.syt0r.kanji.core.ApiRequestIssue
import ua.syt0r.kanji.core.format
import ua.syt0r.kanji.core.sync.SyncState
import ua.syt0r.kanji.core.toLocalDateTime
import ua.syt0r.kanji.core.user_data.preferences.PreferencesSyncDataInfo
import ua.syt0r.kanji.presentation.common.CommonDateTimeFormat
import ua.syt0r.kanji.presentation.common.InvertedButton
import ua.syt0r.kanji.presentation.common.ScrollableScreenContainer
import ua.syt0r.kanji.presentation.common.clickable
import ua.syt0r.kanji.presentation.common.copyCentered
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.errorColors
import ua.syt0r.kanji.presentation.common.theme.extraColorScheme
import ua.syt0r.kanji.presentation.common.theme.snapToBiggerContainerCrossfadeTransitionSpec
import ua.syt0r.kanji.presentation.common.ui.FancyLoading
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.dashboard_common.IndicatorCircle
import ua.syt0r.kanji.presentation.screen.main.screen.sync.SyncScreenContract.ScreenState

@Composable
fun SyncScreenUI(
    state: State<ScreenState>,
    onUpClick: () -> Unit,
    navigateToAccountScreen: () -> Unit,
    navigateToDiscord: () -> Unit,
    sync: () -> Unit,
) {

    val strings = resolveString { this.sync }

    ScreenContainer(
        state = state,
        onUpClick = onUpClick,
        loading = { FancyLoading(Modifier.fillMaxSize().wrapContentSize()) },
        guide = { screenState ->

            ScrollableScreenContainer {

                Text(
                    text = strings.guideTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp)
                )

                Text(
                    text = strings.guideMessage,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 16.dp)
                )

                GuideListItem(
                    position = 1,
                    headerText = strings.guideStepAccountTitle,
                    supportText = strings.guideStepAccountTitle,
                    isCompleted = screenState.isSignedIn,
                    onClick = navigateToAccountScreen
                )

                GuideListItem(
                    position = 2,
                    headerText = strings.guideStepSubscriptionTitle,
                    supportText = strings.guideStepSubscriptionMessage,
                    isCompleted = false,
                    onClick = navigateToDiscord
                )

            }

        },
        syncEnabled = { screenState ->
            ScrollableScreenContainer {

                val syncState = screenState.syncState.collectAsState().value
                SyncStatusListItem(syncState)

                if (syncState is SyncState.Error.Api) {
                    SyncErrorListItem(
                        issue = syncState.issue,
                        navigateToAccountScreen = navigateToAccountScreen
                    )
                }

                LocalSyncDataListItem(
                    localData = screenState.localDataState.collectAsState().value
                )

                Spacer(Modifier.weight(1f))

                InvertedButton(
                    onClick = sync,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.syncButton)
                    Icon(Icons.Regular.ArrowSync, null)
                }

            }
        },
        accountError = {
            ScrollableScreenContainer {
                ListItem(
                    leadingContent = { Icon(Icons.Filled.ErrorCircle, null) },
                    headlineContent = { Text(strings.accountErrorMessage) },
                    colors = ListItemDefaults.errorColors(),
                    modifier = Modifier.clip(MaterialTheme.shapes.medium)
                )
            }
        }
    )

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScreenContainer(
    state: State<ScreenState>,
    onUpClick: () -> Unit,
    loading: @Composable () -> Unit,
    guide: @Composable (screenState: ScreenState.Guide) -> Unit,
    syncEnabled: @Composable (screenState: ScreenState.SyncEnabled) -> Unit,
    accountError: @Composable () -> Unit
) {

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(resolveString { sync.title }) },
                navigationIcon = {
                    IconButton(onUpClick) {
                        Icon(Icons.Regular.ArrowLeft, null)
                    }
                }
            )
        }
    ) { paddingValues ->

        AnimatedContent(
            targetState = state.value,
            modifier = Modifier.padding(paddingValues).padding(horizontal = 20.dp),
            transitionSpec = snapToBiggerContainerCrossfadeTransitionSpec()
        ) { screenState ->

            when (screenState) {
                ScreenState.Loading -> loading()
                is ScreenState.Guide -> guide(screenState)
                is ScreenState.SyncEnabled -> syncEnabled(screenState)
                ScreenState.AccountError -> accountError()
            }

        }

    }

}

@Composable
private fun GuideListItem(
    position: Int,
    isCompleted: Boolean,
    headerText: String,
    supportText: String,
    onClick: () -> Unit,
) {
    ListItem(
        leadingContent = {
            val textColor: Color
            val bgColor: Color

            when {
                isCompleted -> {
                    textColor = MaterialTheme.colorScheme.onPrimary
                    bgColor = MaterialTheme.extraColorScheme.success
                }

                else -> {
                    textColor = MaterialTheme.colorScheme.onSurfaceVariant
                    bgColor = MaterialTheme.colorScheme.surfaceVariant
                }
            }

            Text(
                text = position.toString(),
                color = textColor,
                style = MaterialTheme.typography.bodyMedium.copyCentered(),
                modifier = Modifier
                    .background(bgColor, CircleShape)
                    .width(IntrinsicSize.Max)
                    .aspectRatio(1f)
                    .padding(8.dp)
                    .wrapContentSize(unbounded = true)
            )
        },
        headlineContent = { Text(headerText) },
        supportingContent = { Text(supportText) },
        trailingContent = { Icon(Icons.Regular.ChevronRight, null) },
        modifier = Modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
    )

}

@Composable
private fun SyncStatusListItem(syncState: SyncState) {

    val strings = resolveString { sync }
    val statusMessage: String
    val statusIndicator: @Composable () -> Unit

    when (syncState) {
        SyncState.Refreshing -> {
            statusMessage = strings.statusMessageLoading
            statusIndicator = {}
        }

        is SyncState.Conflict -> {
            statusMessage = strings.statusMessageDataDiffer
            statusIndicator = {}
        }

        is SyncState.TrackingChanges -> {
            val uploadAvailable = syncState.uploadAvailable.collectAsState().value
            when {
                uploadAvailable -> {
                    statusMessage = strings.statusMessageLocalNewer
                    statusIndicator = {
                        IndicatorCircle(
                            MaterialTheme.extraColorScheme.due,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                else -> {
                    statusMessage = strings.statusMessageUpToDate
                    statusIndicator = {
                        Icon(
                            imageVector = Icons.Regular.Checkmark,
                            contentDescription = null,
                            modifier = Modifier
                                .size(24.dp)
                                .background(
                                    color = MaterialTheme.extraColorScheme.success,
                                    shape = MaterialTheme.shapes.small
                                ),
                            tint = MaterialTheme.colorScheme.surface
                        )
                    }
                }
            }
        }

        is SyncState.Error.Api -> {
            statusMessage = strings.statusMessageError
            statusIndicator = { IndicatorCircle(MaterialTheme.colorScheme.error) }
        }

        SyncState.Uploading -> {
            statusMessage = strings.statusMessageUploading
            statusIndicator = {}
        }

        SyncState.Downloading -> {
            statusMessage = strings.statusMessageDownloading
            statusIndicator = {}
        }

        SyncState.Canceled -> {
            statusMessage = strings.statusMessageCanceled
            statusIndicator = { Icon(Icons.Filled.Stop, null) }
        }
    }

    ListItem(
        leadingContent = { Icon(Icons.Regular.Cloud, null) },
        headlineContent = { Text(strings.statusTitle) },
        supportingContent = { Text(statusMessage) },
        trailingContent = statusIndicator
    )
}


@Composable
private fun SyncErrorListItem(
    issue: ApiRequestIssue,
    navigateToAccountScreen: () -> Unit
) {
    val strings = resolveString { sync }

    val title: String
    val message: String
    val trailingIcon: ImageVector?
    val onClick: (() -> Unit)?

    when (issue) {
        ApiRequestIssue.NoConnection -> {
            title = strings.errorNoConnectionTitle
            message = strings.errorNoConnectionMessage
            trailingIcon = null
            onClick = null
        }

        ApiRequestIssue.NoSubscription -> {
            title = strings.errorNoSubscriptionTitle
            message = strings.errorNoSubscriptionMessage
            trailingIcon = Icons.Regular.ChevronRight
            onClick = navigateToAccountScreen
        }

        ApiRequestIssue.NotAuthenticated -> {
            title = strings.errorSessionExpiredTitle
            message = strings.errorSessionExpiredMessage
            trailingIcon = Icons.Regular.ChevronRight
            onClick = navigateToAccountScreen
        }

        is ApiRequestIssue.Other -> {
            title = strings.errorOtherTitle
            message = issue.throwable.message ?: strings.errorOtherMessageFallback
            trailingIcon = null
            onClick = null
        }
    }

    ListItem(
        leadingContent = { Icon(Icons.Filled.ErrorCircle, null) },
        headlineContent = { Text(title) },
        supportingContent = { Text(message) },
        trailingContent = trailingIcon?.let {
            { Icon(it, null) }
        },
        colors = ListItemDefaults.errorColors(),
        modifier = Modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick)
    )

}

@Composable
private fun LocalSyncDataListItem(
    localData: PreferencesSyncDataInfo
) {

    val strings = resolveString { sync }

    ListItem(
        modifier = Modifier.clip(MaterialTheme.shapes.medium),
        leadingContent = { Icon(Icons.Regular.Storage, null) },
        headlineContent = { Text(strings.localDataTitle) },
        supportingContent = {

            Column {

                Text(
                    text = strings.localDataIdTemplate.format(localData.dataId),
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )

                val formattedTimestamp = localData.dataTimestamp
                    ?.let { Instant.fromEpochMilliseconds(it) }
                    ?.toLocalDateTime()
                    ?.format(CommonDateTimeFormat)
                    ?: "-"

                Text(
                    text = strings.localDataTimestampTemplate.format(formattedTimestamp)
                )

            }
        }
    )
}
