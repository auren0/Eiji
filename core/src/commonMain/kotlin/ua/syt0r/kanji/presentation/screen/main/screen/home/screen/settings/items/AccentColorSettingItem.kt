package ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.items

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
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
import io.github.composefluent.icons.regular.Checkmark
import ua.syt0r.kanji.core.theme_manager.ThemeManager
import ua.syt0r.kanji.core.theme_manager.rememberSystemAccentSeedColor
import ua.syt0r.kanji.core.user_data.preferences.PreferencesAccentColor
import ua.syt0r.kanji.presentation.common.MultiplatformDialog
import ua.syt0r.kanji.presentation.common.resources.string.StringResolveScope
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.DefaultFallbackAccentColor
import ua.syt0r.kanji.presentation.common.theme.hslToColor
import ua.syt0r.kanji.presentation.common.theme.parseHexColorOrNull
import ua.syt0r.kanji.presentation.common.theme.presetColorOrNull
import ua.syt0r.kanji.presentation.common.theme.toHexRgb
import ua.syt0r.kanji.presentation.common.theme.toHsl
import ua.syt0r.kanji.presentation.screen.main.MainNavigationState
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.SettingsScreenContract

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

        ListItem(
            headlineContent = { Text(resolveString { settings.accentColorTitle }) },
            supportingContent = { Text(subtitle) },
            trailingContent = {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(activePreviewColor)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                )
            },
            modifier = Modifier
                .clip(MaterialTheme.shapes.medium)
                .fillMaxWidth()
                .clickable { showPicker = true }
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
    var saturation by remember { mutableFloatStateOf(initialHsl.saturation.coerceIn(0.15f, 1f)) }
    var lightness by remember { mutableFloatStateOf(initialHsl.lightness.coerceIn(0.20f, 0.80f)) }
    var hexInput by remember { mutableStateOf(initialCustomColor.toHexRgb()) }

    val customColor = hslToColor(hue, saturation, lightness)

    MultiplatformDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(resolveString { settings.accentColorTitle }) },
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val isSystemSelected = selectedAccent == PreferencesAccentColor.System
                ListItem(
                    headlineContent = { Text(resolveString { settings.accentColorSystem }) },
                    leadingContent = {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(systemSeedColor)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                        )
                    },
                    trailingContent = {
                        if (isSystemSelected) {
                            Icon(Icons.Regular.Checkmark, null)
                        }
                    },
                    colors = ListItemDefaults.colors(
                        containerColor = if (isSystemSelected) {
                            MaterialTheme.colorScheme.surfaceVariant
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.large)
                        .clickable { selectedAccent = PreferencesAccentColor.System }
                )

                Text(
                    text = resolveString { settings.accentColorPresets },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PresetAccentOptions.forEach { preset ->
                        val color = preset.presetColorOrNull() ?: DefaultFallbackAccentColor
                        val isSelected = selectedAccent == preset
                        Box(
                            modifier = Modifier
                                .size(40.dp)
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
                                )
                                .clickable { selectedAccent = preset },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Regular.Checkmark,
                                    contentDescription = null,
                                    tint = if (color.luminance() > 0.45f) Color.Black else Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                Text(
                    text = resolveString { settings.accentColorCustom },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val isCustomSelected = selectedAccent == PreferencesAccentColor.Custom
                    Box(
                        modifier = Modifier
                            .size(44.dp)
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
                            )
                            .clickable { selectedAccent = PreferencesAccentColor.Custom },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCustomSelected) {
                            Icon(
                                imageVector = Icons.Regular.Checkmark,
                                contentDescription = null,
                                tint = if (customColor.luminance() > 0.45f) Color.Black else Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    OutlinedTextField(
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
                        label = { Text(resolveString { settings.accentColorHexLabel }) },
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
                        valueRange = 0.1f..1f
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
