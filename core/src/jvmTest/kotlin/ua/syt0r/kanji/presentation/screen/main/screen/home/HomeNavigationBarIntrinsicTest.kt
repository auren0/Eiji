package ua.syt0r.kanji.presentation.screen.main.screen.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Density
import kotlin.test.Test
import ua.syt0r.kanji.core.user_data.preferences.PreferencesAccentColor
import ua.syt0r.kanji.core.user_data.preferences.PreferencesLanguage
import ua.syt0r.kanji.core.user_data.preferences.PreferencesNavigationBarLabelMode
import ua.syt0r.kanji.core.user_data.preferences.PreferencesNavigationBarStyle
import ua.syt0r.kanji.presentation.common.theme.AppTheme
import ua.syt0r.kanji.presentation.common.theme.LocalReducedMotion
import ua.syt0r.kanji.presentation.common.ui.Orientation

class HomeNavigationBarIntrinsicTest {

    @Test
    fun `all 6 navigation bar styles compose safely inside IntrinsicSize Max scrollable column across themes and languages`() {
        val themes = listOf(
            Triple("Light", false, false),
            Triple("Dark", true, false),
            Triple("OLED", true, true)
        )
        val languages = listOf(
            PreferencesLanguage.Russian,
            PreferencesLanguage.German,
            PreferencesLanguage.English
        )

        for (style in PreferencesNavigationBarStyle.entries) {
            for (labelMode in PreferencesNavigationBarLabelMode.entries) {
                for ((themeName, isDark, isOled) in themes) {
                    for (language in languages) {
                        val scene = ImageComposeScene(
                            width = 360,
                            height = 640,
                            density = Density(1f)
                        ) {
                            AppTheme(
                                useDarkTheme = isDark,
                                useAmoledTheme = isOled,
                                orientation = Orientation.Portrait,
                                language = language,
                                accentColor = PreferencesAccentColor.Crimson
                            ) {
                                CompositionLocalProvider(LocalReducedMotion provides true) {
                                    // Mirrors ExperimentalMultiplatformDialog: Column(IntrinsicSize.Max) -> verticalScroll -> HomeNavigationBar
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(IntrinsicSize.Max)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f)
                                                .verticalScroll(rememberScrollState())
                                        ) {
                                            HomeNavigationBar(
                                                availableTabs = HomeScreenTab.VisibleTabs,
                                                selectedTab = HomeScreenTab.Settings,
                                                config = NavigationBarConfig(
                                                    style = style,
                                                    labelMode = labelMode,
                                                    hapticEnabled = false
                                                ),
                                                onTabSelected = {},
                                                applyWindowInsets = false
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        try {
                            scene.render()
                            // Render a second frame so onSizeChanged-driven NavBarLabel sizing settles too
                            scene.render()
                        } catch (t: Throwable) {
                            throw AssertionError(
                                "Failed for style=$style, labelMode=$labelMode, theme=$themeName, lang=$language",
                                t
                            )
                        } finally {
                            scene.close()
                        }
                    }
                }
            }
        }
    }

    @Test
    fun `all 6 navigation bar styles handle empty tabs and narrow screens safely`() {
        for (style in PreferencesNavigationBarStyle.entries) {
            val scene = ImageComposeScene(
                width = 280,
                height = 480,
                density = Density(1f)
            ) {
                AppTheme(
                    useDarkTheme = true,
                    useAmoledTheme = true,
                    orientation = Orientation.Portrait,
                    language = PreferencesLanguage.German,
                    accentColor = PreferencesAccentColor.Crimson
                ) {
                    Column(modifier = Modifier.height(IntrinsicSize.Min)) {
                        HomeNavigationBar(
                            availableTabs = emptyList(),
                            selectedTab = HomeScreenTab.GeneralDashboard,
                            config = NavigationBarConfig(style = style),
                            onTabSelected = {},
                            applyWindowInsets = false
                        )
                        HomeNavigationBar(
                            availableTabs = HomeScreenTab.VisibleTabs,
                            selectedTab = HomeScreenTab.Stats,
                            config = NavigationBarConfig(
                                style = style,
                                labelMode = PreferencesNavigationBarLabelMode.Always
                            ),
                            onTabSelected = {},
                            applyWindowInsets = false
                        )
                    }
                }
            }
            try {
                scene.render()
                scene.render()
            } finally {
                scene.close()
            }
        }
    }

}
