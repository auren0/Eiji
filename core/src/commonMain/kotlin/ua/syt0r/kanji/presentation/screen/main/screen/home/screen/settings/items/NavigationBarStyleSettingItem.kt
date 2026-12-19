package ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.items

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import ua.syt0r.kanji.presentation.common.ui.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import ua.syt0r.kanji.presentation.common.ui.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.Checkmark
import io.github.composefluent.icons.regular.PanelLeftExpand
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import ua.syt0r.kanji.core.user_data.preferences.PreferencesContract
import ua.syt0r.kanji.core.user_data.preferences.PreferencesNavigationBarLabelMode
import ua.syt0r.kanji.core.user_data.preferences.PreferencesNavigationBarStyle
import ua.syt0r.kanji.presentation.common.MultiplatformDialog
import ua.syt0r.kanji.presentation.common.resources.string.StringResolveScope
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.pressScale
import ua.syt0r.kanji.presentation.common.ui.Icon
import ua.syt0r.kanji.presentation.common.ui.SettingsRow
import ua.syt0r.kanji.presentation.screen.main.MainNavigationState
import ua.syt0r.kanji.presentation.screen.main.screen.home.HomeNavigationBar
import ua.syt0r.kanji.presentation.screen.main.screen.home.HomeScreenTab
import ua.syt0r.kanji.presentation.screen.main.screen.home.NavigationBarConfig
import ua.syt0r.kanji.presentation.screen.main.screen.home.recommendedLabelMode
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.SettingsScreenContract
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.SettingsScreenContract.SettingsSection

private fun PreferencesNavigationBarStyle.titleResolver(): StringResolveScope<String> = when (this) {
    PreferencesNavigationBarStyle.FloatingIsland -> { { settings.navBarStyleFloatingIsland } }
    PreferencesNavigationBarStyle.ClassicDocked -> { { settings.navBarStyleClassicDocked } }
    PreferencesNavigationBarStyle.DockedActivePill -> { { settings.navBarStyleDockedActivePill } }
    PreferencesNavigationBarStyle.CompactFloatingPill -> { { settings.navBarStyleCompactFloatingPill } }
    PreferencesNavigationBarStyle.DockedTopIndicator -> { { settings.navBarStyleDockedTopIndicator } }
    PreferencesNavigationBarStyle.FloatingGlass -> { { settings.navBarStyleFloatingGlass } }
}

private fun PreferencesNavigationBarStyle.descResolver(): StringResolveScope<String> = when (this) {
    PreferencesNavigationBarStyle.FloatingIsland -> { { settings.navBarStyleFloatingIslandDesc } }
    PreferencesNavigationBarStyle.ClassicDocked -> { { settings.navBarStyleClassicDockedDesc } }
    PreferencesNavigationBarStyle.DockedActivePill -> { { settings.navBarStyleDockedActivePillDesc } }
    PreferencesNavigationBarStyle.CompactFloatingPill -> { { settings.navBarStyleCompactFloatingPillDesc } }
    PreferencesNavigationBarStyle.DockedTopIndicator -> { { settings.navBarStyleDockedTopIndicatorDesc } }
    PreferencesNavigationBarStyle.FloatingGlass -> { { settings.navBarStyleFloatingGlassDesc } }
}

private fun PreferencesNavigationBarLabelMode.titleResolver(): StringResolveScope<String> = when (this) {
    PreferencesNavigationBarLabelMode.Always -> { { settings.navBarShowLabelsAlways } }
    PreferencesNavigationBarLabelMode.ActiveOnly -> { { settings.navBarShowLabelsActiveOnly } }
    PreferencesNavigationBarLabelMode.Never -> { { settings.navBarShowLabelsNever } }
}

class NavigationBarStyleSettingItem(
    private val appPreferences: PreferencesContract.AppPreferences
) : SettingsScreenContract.ListItem {

    override val section: SettingsSection = SettingsSection.Appearance

    @Composable
    override fun content(mainNavigationState: MainNavigationState) {
        val coroutineScope = rememberCoroutineScope()
        var showDialog by rememberSaveable { mutableStateOf(false) }

        var config by remember { mutableStateOf(NavigationBarConfig()) }
        var globalHapticEnabled by remember { mutableStateOf(true) }

        LaunchedEffect(Unit) {
            suspend fun refresh() {
                globalHapticEnabled = appPreferences.hapticFeedbackEnabled.get()
                config = NavigationBarConfig(
                    style = appPreferences.navigationBarStyle.get(),
                    labelMode = appPreferences.navigationBarLabelMode.get(),
                    hapticEnabled = appPreferences.navigationBarHapticEnabled.get()
                )
            }
            refresh()
            merge(
                appPreferences.navigationBarStyle.onModified,
                appPreferences.navigationBarLabelMode.onModified,
                appPreferences.navigationBarHapticEnabled.onModified,
                appPreferences.hapticFeedbackEnabled.onModified
            )
                .onEach { refresh() }
                .launchIn(this)
        }

        SettingsRow(
            title = resolveString { settings.navBarStyleTitle },
            description = resolveString { settings.navBarStyleDescription },
            valueLabel = resolveString(config.style.titleResolver()),
            icon = Icons.Regular.PanelLeftExpand,
            onClick = { showDialog = true }
        )

        if (showDialog) {
            NavigationBarStyleDialog(
                initialConfig = config,
                globalHapticEnabled = globalHapticEnabled,
                onDismissRequest = { showDialog = false },
                onApply = { newConfig ->
                    coroutineScope.launch {
                        appPreferences.navigationBarStyle.set(newConfig.style)
                        appPreferences.navigationBarLabelMode.set(newConfig.labelMode)
                        appPreferences.navigationBarHapticEnabled.set(newConfig.hapticEnabled)
                    }
                    showDialog = false
                }
            )
        }
    }
}

@Composable
private fun NavigationBarStyleDialog(
    initialConfig: NavigationBarConfig,
    globalHapticEnabled: Boolean,
    onDismissRequest: () -> Unit,
    onApply: (NavigationBarConfig) -> Unit
) {
    var selectedStyle by remember { mutableStateOf(initialConfig.style) }
    var selectedLabelMode by remember { mutableStateOf(initialConfig.labelMode) }
    var hapticEnabled by remember { mutableStateOf(initialConfig.hapticEnabled) }
    var previewTab by remember { mutableStateOf(HomeScreenTab.Settings) }

    val previewConfig = NavigationBarConfig(
        style = selectedStyle,
        labelMode = selectedLabelMode,
        hapticEnabled = globalHapticEnabled && hapticEnabled
    )
    val resultConfig = NavigationBarConfig(
        style = selectedStyle,
        labelMode = selectedLabelMode,
        hapticEnabled = hapticEnabled
    )

    MultiplatformDialog(
        onDismissRequest = onDismissRequest,
        paddedContent = false,
        title = { Text(resolveString { settings.navBarStyleTitle }) },
        content = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Spacer(Modifier.height(2.dp))

                // Live interactive preview
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = resolveString { settings.navBarStylePreviewLabel },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Subtle mock page content above the bar
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = resolveString(previewTab.titleResolver),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.65f)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.42f)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f))
                                )
                            }

                            HomeNavigationBar(
                                availableTabs = HomeScreenTab.VisibleTabs,
                                selectedTab = previewTab,
                                config = previewConfig,
                                onTabSelected = { previewTab = it },
                                applyWindowInsets = false
                            )
                        }
                    }
                }

                // 6 style choices
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PreferencesNavigationBarStyle.entries.forEach { style ->
                        val isSelected = selectedStyle == style
                        val interactionSource = remember { MutableInteractionSource() }
                        val containerColor by animateColorAsState(
                            targetValue = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            } else {
                                Color.Transparent
                            },
                            animationSpec = Motion.tweenSpec(Motion.FastDurationMs),
                            label = "navStyleOptionBg"
                        )
                        val titleColor by animateColorAsState(
                            targetValue = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            animationSpec = Motion.tweenSpec(Motion.FastDurationMs),
                            label = "navStyleOptionTitle"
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
                                    onClick = {
                                        selectedStyle = style
                                        selectedLabelMode = style.recommendedLabelMode()
                                    }
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = resolveString(style.titleResolver()),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = titleColor
                                )
                                Text(
                                    text = resolveString(style.descResolver()),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Regular.Checkmark,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(Dimens.Icon)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )

                // Extra option 1: Show labels (Always / Active only / Never)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = resolveString { settings.navBarShowLabelsTitle },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        PreferencesNavigationBarLabelMode.entries.forEach { mode ->
                            val isSelected = selectedLabelMode == mode
                            val interactionSource = remember { MutableInteractionSource() }
                            val bgColor by animateColorAsState(
                                targetValue = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    Color.Transparent
                                },
                                animationSpec = Motion.tweenSpec(Motion.FastDurationMs),
                                label = "labelModeSegmentBg"
                            )
                            val fgColor by animateColorAsState(
                                targetValue = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                animationSpec = Motion.tweenSpec(Motion.FastDurationMs),
                                label = "labelModeSegmentFg"
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = Dimens.MinTouchTarget)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(bgColor)
                                    .pressScale(interactionSource, pressedScale = 0.96f)
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = LocalIndication.current,
                                        onClick = { selectedLabelMode = mode }
                                    )
                                    .padding(horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = resolveString(mode.titleResolver()),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = fgColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Extra option 2: Haptic feedback on tab change (follows global Haptic feedback setting)
                val effectiveHapticChecked = globalHapticEnabled && hapticEnabled
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .heightIn(min = Dimens.MinTouchTarget)
                        .clip(RoundedCornerShape(Dimens.RadiusMedium))
                        .clickable(enabled = globalHapticEnabled) { hapticEnabled = !hapticEnabled }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = resolveString { settings.navBarHapticTitle },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(
                                alpha = if (globalHapticEnabled) 1f else 0.5f
                            )
                        )
                        Text(
                            text = resolveString { settings.navBarHapticDescription },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                alpha = if (globalHapticEnabled) 1f else 0.5f
                            )
                        )
                    }
                    Switch(
                        checked = effectiveHapticChecked,
                        enabled = globalHapticEnabled,
                        onCheckedChange = { hapticEnabled = it },
                        colors = SwitchDefaults.colors(
                            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        )
                    )
                }

                Spacer(Modifier.height(4.dp))
            }
        },
        buttons = {
            TextButton(onDismissRequest) {
                Text(resolveString { settings.pickerDialogCancel })
            }
            TextButton(
                onClick = { onApply(resultConfig) }
            ) {
                Text(resolveString { settings.pickerDialogApply })
            }
        }
    )
}
