package ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings

import org.koin.core.qualifier.qualifier
import org.koin.dsl.module
import ua.syt0r.kanji.presentation.multiplatformViewModel
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.items.AccentColorSettingItem
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.items.DefaultHomeTabSettingItem
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.items.HapticFeedbackSettingItem
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.items.LanguageSettingItem
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.items.NavigationBarStyleSettingItem
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.items.ThemeSettingItem
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.settings.items.DailyResetTimeSettingItem

val defaultSettingItemsQualifier = qualifier("default_setting_items")
val settingItemsQualifier = qualifier("setting_items")

val settingsScreenModule = module {

    multiplatformViewModel<SettingsScreenContract.ViewModel> {
        SettingsScreenViewModel(
            coroutineScope = it.component1(),
            defaultSettingItems = get(defaultSettingItemsQualifier),
            customSettingItems = get(settingItemsQualifier),
            googleAuthManager = get()
        )
    }

    factory(defaultSettingItemsQualifier) {
        listOf(
            ThemeSettingItem(themeManager = get()),
            AccentColorSettingItem(themeManager = get()),
            NavigationBarStyleSettingItem(appPreferences = get()),
            HapticFeedbackSettingItem(appPreferences = get()),
            LanguageSettingItem(languageManager = get()),
            DefaultHomeTabSettingItem(appPreferences = get()),
            DailyResetTimeSettingItem(appPreferences = get())
        )
    }

    factory(settingItemsQualifier) { listOf<SettingsScreenContract.ListItem>() }

}