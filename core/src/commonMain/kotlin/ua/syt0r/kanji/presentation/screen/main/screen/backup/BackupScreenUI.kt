package ua.syt0r.kanji.presentation.screen.main.screen.backup

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowLeft
import io.github.composefluent.icons.regular.ArrowCounterclockwise
import io.github.composefluent.icons.regular.ArrowDownload
import io.github.composefluent.icons.regular.ArrowReset
import io.github.composefluent.icons.regular.Checkmark
import ua.syt0r.kanji.presentation.common.ui.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import ua.syt0r.kanji.presentation.common.ui.Icon
import ua.syt0r.kanji.presentation.common.ui.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ua.syt0r.kanji.presentation.common.MultiplatformDialog
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.LocalReducedMotion
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.extraColorScheme
import ua.syt0r.kanji.presentation.common.theme.pressScale
import ua.syt0r.kanji.presentation.common.ui.EijiCard
import ua.syt0r.kanji.presentation.screen.main.screen.backup.BackupScreenContract.ScreenState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupScreenUI(
    state: State<ScreenState>,
    onUpButtonClick: () -> Unit,
    createBackup: () -> Unit,
    readBackup: () -> Unit,
    restoreFromBackup: () -> Unit,
    dataDirectoryPath: String? = null
) {

    val strings = resolveString { backup }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.title) },
                navigationIcon = {
                    IconButton(onClick = onUpButtonClick) {
                        Icon(Icons.Regular.ArrowLeft, null)
                    }
                }
            )
        }
    ) { paddingValues ->

        val reducedMotion = LocalReducedMotion.current
        Column(
            modifier = Modifier.padding(paddingValues)
                .fillMaxSize()
                .wrapContentWidth()
                .widthIn(max = Dimens.CompactContentWidth)
                .fillMaxWidth()
                .padding(horizontal = Dimens.ContentPadding, vertical = Dimens.SpacingBig)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingLarge)
        ) {

            val currentState = state.value
            val buttonsEnabled = when (currentState) {
                ScreenState.Loading, ScreenState.UninterruptibleLoading -> false
                else -> true
            }

            EijiCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Dimens.CardPadding)
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
                ) {
                    BackupButton(
                        onClick = createBackup,
                        enabled = buttonsEnabled,
                        icon = Icons.Regular.ArrowDownload,
                        text = strings.backupButton,
                        primary = true
                    )
                    BackupButton(
                        onClick = readBackup,
                        enabled = buttonsEnabled,
                        icon = Icons.Regular.ArrowCounterclockwise,
                        text = strings.restoreButton,
                        primary = false
                    )
                }
            }

            if (dataDirectoryPath != null) {
                EijiCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Dimens.CardPadding),
                        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
                    ) {
                        Text(
                            text = strings.dataDirectoryLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = dataDirectoryPath,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = currentState,
                transitionSpec = { Motion.fadeTransition(reducedMotion = reducedMotion) },
                label = "BackupStateContent"
            ) { animatedState ->
                when (animatedState) {
                    ScreenState.Idle -> {}
                    ScreenState.Loading -> {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    is ScreenState.UninterruptibleLoading -> {
                        MultiplatformDialog(onDismissRequest = {}) {
                            CircularProgressIndicator(
                                modifier = Modifier.fillMaxWidth().height(200.dp).wrapContentSize()
                            )
                        }
                    }

                    is ScreenState.Error -> {
                        EijiCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                        ) {
                            Text(
                                text = animatedState.message ?: strings.unknownError,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(Dimens.CardPadding)
                            )
                        }
                    }

                    is ScreenState.RestoreConfirmation -> {
                        EijiCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(Dimens.CardPadding),
                                verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
                            ) {
                                Text(
                                    text = strings.restoreVersionMessage(
                                        animatedState.backupDbVersion,
                                        animatedState.currentDbVersion
                                    ),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = strings.restoreTimeMessage(animatedState.backupCreateTimestamp),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = strings.restoreNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(Dimens.SpacingSmall))
                                Row(
                                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)
                                ) {
                                    BackupButton(
                                        onClick = restoreFromBackup,
                                        enabled = true,
                                        icon = Icons.Regular.ArrowReset,
                                        text = strings.restoreApplyButton,
                                        primary = true
                                    )
                                }
                            }
                        }
                    }

                    is ScreenState.ActionCompleted -> {
                        EijiCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = MaterialTheme.extraColorScheme.success.copy(alpha = 0.45f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(Dimens.CardPadding),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMid, Alignment.CenterHorizontally)
                            ) {
                                Icon(
                                    imageVector = Icons.Regular.Checkmark,
                                    contentDescription = null,
                                    tint = MaterialTheme.extraColorScheme.success
                                )
                                Text(
                                    text = strings.completeMessage,
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                        }
                    }
                }
            }

        }

    }

}

@Composable
private fun RowScope.BackupButton(
    onClick: () -> Unit,
    enabled: Boolean,
    icon: ImageVector,
    text: String,
    primary: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .pressScale(interactionSource, pressedScale = 0.97f),
        colors = if (primary) {
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        } else {
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        },
        shape = RoundedCornerShape(Dimens.RadiusMedium)
    ) {
        Icon(imageVector = icon, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(text = text, textAlign = TextAlign.Center, style = MaterialTheme.typography.labelLarge)
    }
}
