package ua.syt0r.kanji.core.theme_manager

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.Locale

actual fun applyAppLocale(languageTag: String) {
    Locale.setDefault(Locale.forLanguageTag(languageTag))
    val targetLocales = LocaleListCompat.forLanguageTags(languageTag)
    if (AppCompatDelegate.getApplicationLocales() != targetLocales) {
        AppCompatDelegate.setApplicationLocales(targetLocales)
    }
}
