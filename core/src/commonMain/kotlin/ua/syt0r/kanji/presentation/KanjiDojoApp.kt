package ua.syt0r.kanji.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.koin.compose.koinInject
import ua.syt0r.kanji.core.theme_manager.LanguageManager
import ua.syt0r.kanji.core.theme_manager.ThemeManager
import ua.syt0r.kanji.core.user_data.preferences.PreferencesContract
import ua.syt0r.kanji.presentation.common.DialogOverlayHost
import ua.syt0r.kanji.presentation.common.theme.AppTheme
import ua.syt0r.kanji.presentation.common.ui.Orientation
import ua.syt0r.kanji.presentation.screen.main.MainScreen
import ua.syt0r.kanji.presentation.screen.main.features.DeepLinkHandler

@Composable
fun KanjiDojoApp(
    windowSizeClass: WindowSizeClass,
    deepLinkHandler: DeepLinkHandler = koinInject(),
    themeManager: ThemeManager = koinInject(),
    languageManager: LanguageManager = koinInject(),
    appPreferences: PreferencesContract.AppPreferences = koinInject()
) {

    val orientation = when (windowSizeClass.widthSizeClass) {
        WindowWidthSizeClass.Expanded -> Orientation.Landscape
        else -> Orientation.Portrait
    }

    val language = languageManager.currentLanguage.value
    var hapticFeedbackEnabled by remember { mutableStateOf(true) }

    LaunchedEffect(appPreferences) {
        hapticFeedbackEnabled = appPreferences.hapticFeedbackEnabled.get()
        appPreferences.hapticFeedbackEnabled.onModified
            .onEach { hapticFeedbackEnabled = it }
            .launchIn(this)
    }

    AppTheme(
        useDarkTheme = themeManager.isDarkTheme,
        useAmoledTheme = themeManager.isAmoledTheme,
        accentColor = themeManager.currentAccentColor.value,
        customAccentHex = themeManager.currentCustomAccentHex.value,
        language = language,
        orientation = orientation,
        hapticFeedbackEnabled = hapticFeedbackEnabled
    ) {
        key(language) {
            Surface {
                DialogOverlayHost {
                    Box(
                        modifier = Modifier.safeDrawingPadding()
                    ) {
                        MainScreen(deepLinkHandler)
                    }
                }
            }
        }
    }

}
