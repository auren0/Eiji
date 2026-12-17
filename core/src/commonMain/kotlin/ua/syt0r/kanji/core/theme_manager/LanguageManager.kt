package ua.syt0r.kanji.core.theme_manager

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import ua.syt0r.kanji.core.user_data.preferences.PreferencesContract
import ua.syt0r.kanji.core.user_data.preferences.PreferencesLanguage

expect fun applyAppLocale(languageTag: String)

class LanguageManager(
    private val appPreferences: PreferencesContract.AppPreferences,
    dispatcher: CoroutineDispatcher = Dispatchers.Unconfined
) {

    private val coroutineScope = CoroutineScope(dispatcher)

    private val _currentLanguage = mutableStateOf(
        runBlocking { appPreferences.language.get() }.also {
            applyAppLocale(it.tag)
        }
    )
    val currentLanguage: State<PreferencesLanguage> = _currentLanguage

    init {
        appPreferences.language
            .onModified
            .onEach { invalidate() }
            .launchIn(coroutineScope)
    }

    fun changeLanguage(language: PreferencesLanguage) {
        applyAppLocale(language.tag)
        _currentLanguage.value = language
        coroutineScope.launch { appPreferences.language.set(language) }
    }

    fun invalidate() {
        coroutineScope.launch {
            val language = appPreferences.language.get()
            applyAppLocale(language.tag)
            _currentLanguage.value = language
        }
    }

}
