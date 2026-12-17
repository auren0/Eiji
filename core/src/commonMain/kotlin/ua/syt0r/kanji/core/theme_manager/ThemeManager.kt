package ua.syt0r.kanji.core.theme_manager

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import ua.syt0r.kanji.core.logger.Logger
import ua.syt0r.kanji.core.user_data.preferences.PreferencesAccentColor
import ua.syt0r.kanji.core.user_data.preferences.PreferencesContract
import ua.syt0r.kanji.core.user_data.preferences.PreferencesTheme


open class ThemeManager(
    private val appPreferences: PreferencesContract.AppPreferences,
    dispatcher: CoroutineDispatcher = Dispatchers.Unconfined
) {

    protected val coroutineScope = CoroutineScope(dispatcher)

    private val _currentTheme = mutableStateOf(value = runBlocking { appPreferences.theme.get() })
    val currentTheme: State<PreferencesTheme> = _currentTheme

    private val _currentAccentColor = mutableStateOf(value = runBlocking { appPreferences.accentColor.get() })
    val currentAccentColor: State<PreferencesAccentColor> = _currentAccentColor

    private val _currentCustomAccentHex = mutableStateOf(value = runBlocking { appPreferences.customAccentColorHex.get() })
    val currentCustomAccentHex: State<String> = _currentCustomAccentHex

    init {
        appPreferences.theme
            .onModified
            .onEach { invalidate() }
            .launchIn(coroutineScope)

        appPreferences.accentColor
            .onModified
            .onEach { invalidateAccent() }
            .launchIn(coroutineScope)

        appPreferences.customAccentColorHex
            .onModified
            .onEach { invalidateAccent() }
            .launchIn(coroutineScope)
    }

    fun changeTheme(theme: PreferencesTheme) {
        coroutineScope.launch { appPreferences.theme.set(theme) }
    }

    fun changeAccentColor(accentColor: PreferencesAccentColor) {
        coroutineScope.launch { appPreferences.accentColor.set(accentColor) }
    }

    fun changeCustomAccentColor(hex: String) {
        coroutineScope.launch {
            appPreferences.customAccentColorHex.set(hex)
            appPreferences.accentColor.set(PreferencesAccentColor.Custom)
        }
    }

    fun invalidate() {
        Logger.logMethod()
        coroutineScope.launch {
            val currentTheme = appPreferences.theme.get()
            _currentTheme.value = currentTheme
            platformInvalidate(currentTheme)
        }
    }

    private fun invalidateAccent() {
        coroutineScope.launch {
            _currentAccentColor.value = appPreferences.accentColor.get()
            _currentCustomAccentHex.value = appPreferences.customAccentColorHex.get()
        }
    }

    open fun platformInvalidate(theme: PreferencesTheme) {}

    val isDarkTheme: Boolean
        @Composable
        get() = when (currentTheme.value) {
            PreferencesTheme.System -> isSystemInDarkTheme()
            PreferencesTheme.Light -> false
            PreferencesTheme.Dark, PreferencesTheme.Amoled -> true
        }

    val isAmoledTheme: Boolean
        get() = currentTheme.value == PreferencesTheme.Amoled

}

val LocalThemeManager = compositionLocalOf<ThemeManager> {
    throw IllegalStateException("ThemeManager is not initialized")
}
