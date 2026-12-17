import ua.syt0r.kanji.core.user_data.preferences.PreferencesLanguage
import ua.syt0r.kanji.presentation.common.resources.string.EnglishStrings
import ua.syt0r.kanji.presentation.common.resources.string.GermanStrings
import ua.syt0r.kanji.presentation.common.resources.string.JapaneseStrings
import ua.syt0r.kanji.presentation.common.resources.string.RussianStrings
import ua.syt0r.kanji.presentation.common.resources.string.getStrings
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class LanguageStringsTest {

    @Test
    fun defaultGetStringsIsEnglishRegardlessOfSystemLocale() {
        val originalLocale = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("ru"))
            assertEquals(EnglishStrings, getStrings())
        } finally {
            Locale.setDefault(originalLocale)
        }
    }

    @Test
    fun allFourLanguagesProvideDistinctNonEmptyTranslations() {
        val en = getStrings(PreferencesLanguage.English)
        val ja = getStrings(PreferencesLanguage.Japanese)
        val ru = getStrings(PreferencesLanguage.Russian)
        val de = getStrings(PreferencesLanguage.German)

        assertEquals(EnglishStrings, en)
        assertEquals(JapaneseStrings, ja)
        assertEquals(RussianStrings, ru)
        assertEquals(GermanStrings, de)

        val settingsTitles = listOf(en, ja, ru, de).map { it.settings.languageTitle }
        assertEquals(4, settingsTitles.distinct().size)
        assertTrue(settingsTitles.all { it.isNotBlank() })

        assertNotEquals(en.home.searchTabLabel, ru.home.searchTabLabel)
        assertNotEquals(en.home.searchTabLabel, de.home.searchTabLabel)
        assertNotEquals(ru.home.searchTabLabel, de.home.searchTabLabel)
    }

}
