package ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.items

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import ua.syt0r.kanji.presentation.common.ui.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowReset
import io.github.composefluent.icons.regular.Checkmark
import io.github.composefluent.icons.regular.Color as FluentColorIcon
import ua.syt0r.kanji.core.theme_manager.ThemeManager
import ua.syt0r.kanji.core.theme_manager.rememberSystemAccentSeedColor
import ua.syt0r.kanji.core.user_data.preferences.PreferencesAccentColor
import ua.syt0r.kanji.presentation.common.MultiplatformDialog
import ua.syt0r.kanji.presentation.common.resources.string.StringResolveScope
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.DefaultFallbackAccentColor
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.hslToColor
import ua.syt0r.kanji.presentation.common.theme.parseHexColorOrNull
import ua.syt0r.kanji.presentation.common.theme.pressScale
import ua.syt0r.kanji.presentation.common.theme.presetColorOrNull
import ua.syt0r.kanji.presentation.common.theme.toHexRgb
import ua.syt0r.kanji.presentation.common.theme.toHsl
import ua.syt0r.kanji.presentation.common.ui.EijiTextField
import ua.syt0r.kanji.presentation.common.ui.SettingsRow
import ua.syt0r.kanji.presentation.screen.main.MainNavigationState
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.SettingsScreenContract
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.SettingsScreenContract.SettingsSection

private val PresetAccentOptions = listOf(
    PreferencesAccentColor.Coral,
    PreferencesAccentColor.Crimson,
    PreferencesAccentColor.Blue,
    PreferencesAccentColor.Indigo,
    PreferencesAccentColor.Teal,
    PreferencesAccentColor.Green,
    PreferencesAccentColor.Amber,
    PreferencesAccentColor.Purple
)

private fun PreferencesAccentColor.labelResolver(): StringResolveScope<String> = when (this) {
    PreferencesAccentColor.System -> { { settings.accentColorSystem } }
    PreferencesAccentColor.Coral -> { { settings.accentColorCoral } }
    PreferencesAccentColor.Crimson -> { { settings.accentColorCrimson } }
    PreferencesAccentColor.Blue -> { { settings.accentColorBlue } }
    PreferencesAccentColor.Indigo -> { { settings.accentColorIndigo } }
    PreferencesAccentColor.Teal -> { { settings.accentColorTeal } }
    PreferencesAccentColor.Green -> { { settings.accentColorGreen } }
    PreferencesAccentColor.Amber -> { { settings.accentColorAmber } }
    PreferencesAccentColor.Purple -> { { settings.accentColorPurple } }
    PreferencesAccentColor.Custom -> { { settings.accentColorCustom } }
}

class AccentColorSettingItem(
    private val themeManager: ThemeManager
) : SettingsScreenContract.ListItem {

    override val section: SettingsSection = SettingsSection.Appearance

    @Composable
    override fun content(mainNavigationState: MainNavigationState) {
        var showPicker by rememberSaveable { mutableStateOf(false) }

        val currentAccent = themeManager.currentAccentColor.value
        val currentCustomHex = themeManager.currentCustomAccentHex.value
        val systemSeed = rememberSystemAccentSeedColor()

        val activePreviewColor = when (currentAccent) {
            PreferencesAccentColor.System -> systemSeed ?: MaterialTheme.colorScheme.primary
            PreferencesAccentColor.Custom -> parseHexColorOrNull(currentCustomHex) ?: DefaultFallbackAccentColor
            else -> currentAccent.presetColorOrNull() ?: DefaultFallbackAccentColor
        }

        val subtitle = if (currentAccent == PreferencesAccentColor.Custom) {
            "${resolveString(currentAccent.labelResolver())} ($currentCustomHex)"
        } else {
            resolveString(currentAccent.labelResolver())
        }

        SettingsRow(
            title = resolveString { settings.accentColorTitle },
            description = resolveString { settings.accentColorDescription },
            valueLabel = subtitle,
            icon = Icons.Regular.FluentColorIcon,
            onClick = { showPicker = true },
            trailingContent = {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(activePreviewColor)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                )
            }
        )

        if (showPicker) {
            AccentColorPickerDialog(
                initialAccent = currentAccent,
                initialCustomHex = currentCustomHex,
                systemSeedColor = systemSeed ?: DefaultFallbackAccentColor,
                onDismissRequest = { showPicker = false },
                onApply = { selectedAccent, customHex ->
                    if (selectedAccent == PreferencesAccentColor.Custom) {
                        themeManager.changeCustomAccentColor(customHex)
                    } else {
                        themeManager.changeAccentColor(selectedAccent)
                    }
                    showPicker = false
                }
            )
        }
    }

}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AccentColorPickerDialog(
    initialAccent: PreferencesAccentColor,
    initialCustomHex: String,
    systemSeedColor: Color,
    onDismissRequest: () -> Unit,
    onApply: (PreferencesAccentColor, String) -> Unit
) {
    var selectedAccent by remember { mutableStateOf(initialAccent) }
    val initialCustomColor = remember(initialCustomHex) {
        parseHexColorOrNull(initialCustomHex) ?: DefaultFallbackAccentColor
    }
    val initialHsl = remember(initialCustomColor) { initialCustomColor.toHsl() }

    var hue by remember { mutableFloatStateOf(initialHsl.hue) }
    var saturation by remember { mutableFloatStateOf(initialHsl.saturation.coerceIn(0f, 1f)) }
    var lightness by remember { mutableFloatStateOf(initialHsl.lightness.coerceIn(0.20f, 0.80f)) }
    var hexInput by remember { mutableStateOf(initialCustomColor.toHexRgb()) }
    val defaultHsl = remember { DefaultFallbackAccentColor.toHsl() }

    val customColor = hslToColor(hue, saturation, lightness)

    MultiplatformDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(resolveString { settings.accentColorTitle }) },
        content = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Spacer(Modifier.height(4.dp))
                val isSystemSelected = selectedAccent == PreferencesAccentColor.System
                val systemInteraction = remember { MutableInteractionSource() }
                val systemContainerColor by animateColorAsState(
                    targetValue = if (isSystemSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    animationSpec = Motion.tweenSpec(Motion.FastDurationMs),
                    label = "systemAccentContainer"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = Dimens.MinTouchTarget)
                        .clip(RoundedCornerShape(Dimens.RadiusMedium))
                        .background(systemContainerColor)
                        .pressScale(systemInteraction, pressedScale = 0.985f)
                        .clickable(
                            interactionSource = systemInteraction,
                            indication = LocalIndication.current,
                            onClick = { selectedAccent = PreferencesAccentColor.System }
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(systemSeedColor)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    )
                    Text(
                        text = resolveString { settings.accentColorSystem },
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isSystemSelected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.weight(1f)
                    )
                    if (isSystemSelected) {
                        Icon(
                            imageVector = Icons.Regular.Checkmark,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(Dimens.Icon)
                        )
                    }
                }

                Text(
                    text = resolveString { settings.accentColorPresets },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PresetAccentOptions.forEach { preset ->
                        val color = preset.presetColorOrNull() ?: DefaultFallbackAccentColor
                        val isSelected = selectedAccent == preset
                        val swatchInteraction = remember { MutableInteractionSource() }
                        Box(
                            modifier = Modifier
                                .size(Dimens.MinTouchTarget)
                                .clip(CircleShape)
                                .pressScale(swatchInteraction, pressedScale = 0.92f)
                                .clickable(
                                    interactionSource = swatchInteraction,
                                    indication = LocalIndication.current,
                                    onClick = { selectedAccent = preset }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.onSurface
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        },
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Regular.Checkmark,
                                        contentDescription = null,
                                        tint = if (color.luminance() > 0.45f) Color.Black else Color.White,
                                        modifier = Modifier.size(Dimens.Icon)
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = resolveString { settings.accentColorCustom },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = {
                            hue = defaultHsl.hue
                            saturation = defaultHsl.saturation.coerceIn(0f, 1f)
                            lightness = defaultHsl.lightness.coerceIn(0.20f, 0.80f)
                            hexInput = DefaultFallbackAccentColor.toHexRgb()
                            selectedAccent = PreferencesAccentColor.Custom
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Regular.ArrowReset,
                            contentDescription = null,
                            modifier = Modifier.size(Dimens.Icon)
                        )
                        Spacer(Modifier.size(6.dp))
                        Text(resolveString { settings.accentColorReset })
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val isCustomSelected = selectedAccent == PreferencesAccentColor.Custom
                    val customInteraction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .size(Dimens.MinTouchTarget)
                            .clip(CircleShape)
                            .pressScale(customInteraction, pressedScale = 0.92f)
                            .clickable(
                                interactionSource = customInteraction,
                                indication = LocalIndication.current,
                                onClick = { selectedAccent = PreferencesAccentColor.Custom }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(customColor)
                                .border(
                                    width = if (isCustomSelected) 2.5.dp else 1.dp,
                                    color = if (isCustomSelected) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    },
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isCustomSelected) {
                                Icon(
                                    imageVector = Icons.Regular.Checkmark,
                                    contentDescription = null,
                                    tint = if (customColor.luminance() > 0.45f) Color.Black else Color.White,
                                    modifier = Modifier.size(Dimens.Icon)
                                )
                            }
                        }
                    }

                    EijiTextField(
                        value = hexInput,
                        onValueChange = { value ->
                            val filtered = value.take(7)
                            hexInput = filtered
                            parseHexColorOrNull(filtered)?.let { parsed ->
                                val parsedHsl = parsed.toHsl()
                                hue = parsedHsl.hue
                                saturation = parsedHsl.saturation
                                lightness = parsedHsl.lightness
                                selectedAccent = PreferencesAccentColor.Custom
                            }
                        },
                        label = resolveString { settings.accentColorHexLabel },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = resolveString { settings.accentColorHue },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = hue,
                        onValueChange = {
                            hue = it
                            hexInput = hslToColor(it, saturation, lightness).toHexRgb()
                            selectedAccent = PreferencesAccentColor.Custom
                        },
                        valueRange = 0f..360f
                    )

                    Text(
                        text = resolveString { settings.accentColorSaturation },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = saturation,
                        onValueChange = {
                            saturation = it
                            hexInput = hslToColor(hue, it, lightness).toHexRgb()
                            selectedAccent = PreferencesAccentColor.Custom
                        },
                        valueRange = 0f..1f
                    )

                    Text(
                        text = resolveString { settings.accentColorLightness },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = lightness,
                        onValueChange = {
                            lightness = it
                            hexInput = hslToColor(hue, saturation, it).toHexRgb()
                            selectedAccent = PreferencesAccentColor.Custom
                        },
                        valueRange = 0.2f..0.8f
                    )
                }
            }
        },
        buttons = {
            TextButton(onDismissRequest) {
                Text(resolveString { settings.pickerDialogCancel })
            }
            TextButton(
                onClick = {
                    val finalHex = parseHexColorOrNull(hexInput)?.toHexRgb() ?: customColor.toHexRgb()
                    onApply(selectedAccent, finalHex)
                }
            ) {
                Text(resolveString { settings.pickerDialogApply })
            }
        }
    )
}
