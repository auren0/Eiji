package ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import ua.syt0r.kanji.presentation.common.ui.Icon
import androidx.compose.material3.MaterialTheme
import ua.syt0r.kanji.presentation.common.ui.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import ua.syt0r.kanji.presentation.common.ui.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.BookInformation
import io.github.composefluent.icons.regular.Chat
import io.github.composefluent.icons.regular.Checkmark
import io.github.composefluent.icons.regular.CloudSync
import io.github.composefluent.icons.regular.Settings
import io.github.composefluent.icons.regular.Storage
import ua.syt0r.kanji.core.sync.google.GoogleSyncUnavailableReason
import ua.syt0r.kanji.presentation.common.MultiplatformDialog
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.LocalReducedMotion
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.pressScale
import ua.syt0r.kanji.presentation.common.ui.LocalOrientation
import ua.syt0r.kanji.presentation.common.ui.Orientation
import ua.syt0r.kanji.presentation.common.ui.SettingsRow
import ua.syt0r.kanji.presentation.common.ui.SettingsRowDivider
import ua.syt0r.kanji.presentation.common.ui.SettingsSectionCard
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.SettingsScreenContract.ScreenState
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.SettingsScreenContract.SettingsSection
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.DisplayableEnum
import kotlin.enums.EnumEntries

@Composable
fun SettingsScreenUI(
    state: State<ScreenState>,
    onBackupButtonClick: () -> Unit,
    onSyncButtonClick: () -> Unit,
    onFeedbackButtonClick: () -> Unit,
    onAboutButtonClick: () -> Unit,
    itemContent: @Composable (SettingsScreenContract.ListItem) -> Unit
) {
    val reducedMotion = LocalReducedMotion.current

    AnimatedContent(
        targetState = state.value,
        transitionSpec = { Motion.fadeTransition(reducedMotion = reducedMotion) },
        label = "SettingsScreenState"
    ) { screenState ->

        when (screenState) {
            ScreenState.Loading -> {
                CircularProgressIndicator(Modifier.fillMaxSize().wrapContentSize())
            }

            is ScreenState.Loaded -> {
                val grouped = remember(screenState.items) {
                    screenState.items.groupBy { it.section }
                }
                val appearanceItems = grouped[SettingsSection.Appearance].orEmpty()
                val learningItems = grouped[SettingsSection.Learning].orEmpty()
                val extraDataItems = grouped[SettingsSection.DataAndSync].orEmpty()
                val extraAppItems = grouped[SettingsSection.App].orEmpty()

                val appearanceSection: @Composable () -> Unit = {
                    if (appearanceItems.isNotEmpty()) {
                        SettingsSectionCard(title = resolveString { settings.sectionAppearance }) {
                            appearanceItems.forEachIndexed { index, item ->
                                if (index > 0) SettingsRowDivider()
                                itemContent(item)
                            }
                        }
                    }
                }

                val learningSection: @Composable () -> Unit = {
                    if (learningItems.isNotEmpty()) {
                        SettingsSectionCard(title = resolveString { settings.sectionLearning }) {
                            learningItems.forEachIndexed { index, item ->
                                if (index > 0) SettingsRowDivider()
                                itemContent(item)
                            }
                        }
                    }
                }

                val dataAndSyncSection: @Composable () -> Unit = {
                    SettingsSectionCard(title = resolveString { settings.sectionDataAndSync }) {
                        SettingsBackupButton(onBackupButtonClick)
                        SettingsRowDivider()
                        SettingsSyncButton(
                            unavailableReason = screenState.syncUnavailableReason,
                            onClick = onSyncButtonClick
                        )
                        extraDataItems.forEach { item ->
                            SettingsRowDivider()
                            itemContent(item)
                        }
                    }
                }

                val appSection: @Composable () -> Unit = {
                    SettingsSectionCard(title = resolveString { settings.sectionApp }) {
                        SettingsFeedbackButton(onFeedbackButtonClick)
                        SettingsRowDivider()
                        SettingsAboutButton(onAboutButtonClick)
                        extraAppItems.forEach { item ->
                            SettingsRowDivider()
                            itemContent(item)
                        }
                    }
                }

                SettingsContent(
                    leftColumn = {
                        appearanceSection()
                        learningSection()
                    },
                    rightColumn = {
                        dataAndSyncSection()
                        appSection()
                    }
                )
            }
        }

    }

}

@Composable
private fun SettingsContent(
    leftColumn: @Composable ColumnScope.() -> Unit,
    rightColumn: @Composable ColumnScope.() -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWide = maxWidth >= 820.dp
        val orientation = LocalOrientation.current
        val horizontalPadding = if (isWide) 28.dp else Dimens.ContentPaddingSmall

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = horizontalPadding, vertical = Dimens.SpacingLarge),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val maxContentWidth = if (isWide) Dimens.WideContentWidth else Dimens.CompactContentWidth

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = maxContentWidth),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSection)
            ) {
                if (orientation == Orientation.Landscape) {
                    Text(
                        text = resolveString { home.settingsTabLabel },
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = Dimens.SpacingSmall)
                    )
                }

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingSection),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSection),
                            content = leftColumn
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSection),
                            content = rightColumn
                        )
                    }
                } else {
                    leftColumn()
                    rightColumn()
                }

                Spacer(Modifier.height(Dimens.SpacingMid))
            }
        }
    }
}

@Composable
fun SettingsSwitchRow(
    title: String,
    message: String,
    isEnabled: Boolean,
    onToggled: () -> Unit,
    icon: ImageVector = Icons.Regular.Settings
) {
    SettingsRow(
        title = title,
        description = message,
        icon = icon,
        onClick = onToggled,
        showChevron = false,
        trailingContent = {
            Switch(
                checked = isEnabled,
                onCheckedChange = { onToggled() },
                colors = SwitchDefaults.colors(
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            )
        }
    )
}

@Composable
fun SettingsBackupButton(onClick: () -> Unit) {
    SettingsRow(
        title = resolveString { settings.backupTitle },
        description = resolveString { settings.backupDescription },
        icon = Icons.Regular.Storage,
        onClick = onClick
    )
}

@Composable
fun SettingsSyncButton(
    unavailableReason: GoogleSyncUnavailableReason? = null,
    onClick: () -> Unit
) {
    val description = when (unavailableReason) {
        GoogleSyncUnavailableReason.PlayServicesUnavailable ->
            resolveString { settings.syncPlayServicesUnavailableDescription }
        else ->
            resolveString { settings.syncDescription }
    }
    SettingsRow(
        title = resolveString { settings.sync },
        description = description,
        icon = Icons.Regular.CloudSync,
        onClick = onClick
    )
}

@Composable
fun SettingsFeedbackButton(onClick: () -> Unit) {
    SettingsRow(
        title = resolveString { settings.feedbackTitle },
        description = resolveString { settings.feedbackDescription },
        icon = Icons.Regular.Chat,
        onClick = onClick
    )
}

@Composable
fun SettingsAboutButton(onClick: () -> Unit) {
    SettingsRow(
        title = resolveString { settings.aboutTitle },
        description = resolveString { settings.aboutDescription },
        icon = Icons.Regular.BookInformation,
        onClick = onClick
    )
}

@Composable
fun SettingsTextButton(
    title: String,
    subtitle: String? = null,
    description: String? = null,
    icon: ImageVector = Icons.Regular.Settings,
    onClick: () -> Unit
) {
    SettingsRow(
        title = title,
        description = description,
        valueLabel = subtitle,
        icon = icon,
        onClick = onClick
    )
}

@Composable
fun <T> SettingsPreferencePickerDialog(
    onDismissRequest: () -> Unit,
    title: String,
    options: EnumEntries<T>,
    defaultSelected: T,
    onSelected: (T) -> Unit
) where T : DisplayableEnum, T : Enum<T> {

    var selected by remember { mutableStateOf(defaultSelected) }

    MultiplatformDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(title) },
        contentVerticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall),
        content = {
            Spacer(Modifier.height(Dimens.SpacingSmall))
            options.forEach { option ->
                val isOptionSelected = selected == option
                val interactionSource = remember { MutableInteractionSource() }
                val containerColor by animateColorAsState(
                    targetValue = if (isOptionSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    } else {
                        Color.Transparent
                    },
                    animationSpec = Motion.tweenSpec(Motion.FastDurationMs),
                    label = "pickerOptionContainer"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (isOptionSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    animationSpec = Motion.tweenSpec(Motion.FastDurationMs),
                    label = "pickerOptionContent"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = Dimens.MinTouchTarget)
                        .clip(RoundedCornerShape(Dimens.RadiusMedium))
                        .background(containerColor)
                        .pressScale(interactionSource, pressedScale = 0.985f)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = LocalIndication.current,
                            onClick = { selected = option }
                        )
                        .padding(horizontal = Dimens.RowPaddingHorizontal, vertical = Dimens.RowPaddingVertical),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
                ) {
                    Text(
                        text = resolveString(option.titleResolver),
                        style = MaterialTheme.typography.bodyLarge,
                        color = contentColor,
                        modifier = Modifier.weight(1f)
                    )
                    if (isOptionSelected) {
                        Icon(
                            imageVector = Icons.Regular.Checkmark,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(Dimens.Icon)
                        )
                    }
                }
            }
            Spacer(Modifier.height(Dimens.SpacingSmall))
        },
        buttons = {
            TextButton(onDismissRequest) {
                Text(resolveString { settings.pickerDialogCancel })
            }
            TextButton(
                onClick = {
                    onSelected(selected)
                    onDismissRequest()
                }
            ) {
                Text(resolveString { settings.pickerDialogApply })
            }
        }
    )

}
