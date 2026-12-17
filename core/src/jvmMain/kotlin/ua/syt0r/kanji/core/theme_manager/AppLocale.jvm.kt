package ua.syt0r.kanji.core.theme_manager

import java.util.Locale

actual fun applyAppLocale(languageTag: String) {
    Locale.setDefault(Locale.forLanguageTag(languageTag))
}
