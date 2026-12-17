package ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.items

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.Translate
import ua.syt0r.kanji.core.theme_manager.LanguageManager
import ua.syt0r.kanji.core.user_data.preferences.PreferencesLanguage
import ua.syt0r.kanji.presentation.common.resources.string.StringResolveScope
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.ui.SettingsRow
import ua.syt0r.kanji.presentation.screen.main.MainNavigationState
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.SettingsPreferencePickerDialog
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.SettingsScreenContract
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.SettingsScreenContract.SettingsSection
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.DisplayableEnum

enum class DisplayableLanguage(
    val prefType: PreferencesLanguage,
    override val titleResolver: StringResolveScope<String>
) : DisplayableEnum {

    English(PreferencesLanguage.English, { settings.languageEnglish }),
    Japanese(PreferencesLanguage.Japanese, { settings.languageJapanese }),
    Russian(PreferencesLanguage.Russian, { settings.languageRussian }),
    German(PreferencesLanguage.German, { settings.languageGerman });

    companion object {
        fun from(prefType: PreferencesLanguage): DisplayableLanguage =
            entries.first { it.prefType == prefType }
    }

}

class LanguageSettingItem(
    private val languageManager: LanguageManager
) : SettingsScreenContract.ListItem {

    override val section: SettingsSection = SettingsSection.Appearance

    @Composable
    override fun content(mainNavigationState: MainNavigationState) {
        var showPicker by rememberSaveable { mutableStateOf(false) }

        val currentLanguage = DisplayableLanguage.from(languageManager.currentLanguage.value)

        SettingsRow(
            title = resolveString { settings.languageTitle },
            description = resolveString { settings.languageDescription },
            valueLabel = resolveString(currentLanguage.titleResolver),
            icon = Icons.Regular.Translate,
            onClick = { showPicker = true }
        )

        if (showPicker) {
            SettingsPreferencePickerDialog(
                onDismissRequest = { showPicker = false },
                title = resolveString { settings.languageTitle },
                options = DisplayableLanguage.entries,
                defaultSelected = currentLanguage,
                onSelected = { languageManager.changeLanguage(it.prefType) }
            )
        }
    }

}
