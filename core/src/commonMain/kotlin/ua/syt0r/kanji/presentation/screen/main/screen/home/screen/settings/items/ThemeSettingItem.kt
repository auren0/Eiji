package ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.items

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.DarkTheme
import kotlinx.coroutines.launch
import ua.syt0r.kanji.core.theme_manager.ThemeManager
import ua.syt0r.kanji.core.user_data.preferences.PreferencesTheme
import ua.syt0r.kanji.presentation.common.resources.string.StringResolveScope
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.ui.SettingsRow
import ua.syt0r.kanji.presentation.screen.main.MainNavigationState
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.SettingsPreferencePickerDialog
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.SettingsScreenContract
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.SettingsScreenContract.SettingsSection
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.DisplayableEnum

enum class DisplayableTheme(
    val prefType: PreferencesTheme,
    override val titleResolver: StringResolveScope<String>
) : DisplayableEnum {

    System(PreferencesTheme.System, { settings.themeSystem }),
    Light(PreferencesTheme.Light, { settings.themeLight }),
    Dark(PreferencesTheme.Dark, { settings.themeDark }),
    Amoled(PreferencesTheme.Amoled, { settings.themeAmoled });

    companion object {
        fun from(prefType: PreferencesTheme): DisplayableTheme =
            entries.first { it.prefType == prefType }
    }

}

class ThemeSettingItem(
    private val themeManager: ThemeManager
) : SettingsScreenContract.ListItem {

    override val section: SettingsSection = SettingsSection.Appearance

    @Composable
    override fun content(mainNavigationState: MainNavigationState) {

        val coroutineScope = rememberCoroutineScope()
        var showPicker by rememberSaveable { mutableStateOf(false) }

        val currentTheme = DisplayableTheme.from(themeManager.currentTheme.value)

        SettingsRow(
            title = resolveString { settings.themeTitle },
            description = resolveString { settings.themeDescription },
            valueLabel = resolveString(currentTheme.titleResolver),
            icon = Icons.Regular.DarkTheme,
            onClick = { showPicker = true }
        )

        if (showPicker) {
            SettingsPreferencePickerDialog(
                onDismissRequest = { showPicker = false },
                title = resolveString { settings.themeTitle },
                options = DisplayableTheme.entries,
                defaultSelected = currentTheme,
                onSelected = { coroutineScope.launch { themeManager.changeTheme(it.prefType) } }
            )
        }

    }

}