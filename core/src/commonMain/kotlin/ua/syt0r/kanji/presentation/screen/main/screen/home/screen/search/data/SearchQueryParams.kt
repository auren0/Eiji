package ua.syt0r.kanji.presentation.screen.main.screen.home.screen.search.data

import ua.syt0r.kanji.core.japanese.hiraganaToKatakana
import ua.syt0r.kanji.core.japanese.isHiragana
import ua.syt0r.kanji.core.japanese.isKana
import ua.syt0r.kanji.core.japanese.isKanji
import ua.syt0r.kanji.core.japanese.isKatakana
import ua.syt0r.kanji.core.japanese.katakanaToHiragana
import ua.syt0r.kanji.core.japanese.romajiToHiragana
import ua.syt0r.kanji.core.japanese.romajiToKatakana

data class SearchQueryParams(
    val rawQuery: String,
    val japaneseQuery: String,
    val romajiHiragana: String,
    val romajiKatakana: String,
    val englishQuery: String,
    val searchJapanese: Boolean,
    val searchEnglish: Boolean,
    val allowEnglishSubstring: Boolean,
    val highlightTerms: List<String>
) {
    val isEmpty: Boolean get() = rawQuery.isEmpty()
}

data class ExactCharacterMatch(
    val character: String,
    val isKana: Boolean,
    val isHiragana: Boolean,
    val meanings: List<String>,
    val onReadings: List<String>,
    val kunReadings: List<String>,
    val romaji: String? = null
)

fun parseSearchQuery(rawInput: String): SearchQueryParams {
    val trimmed = rawInput.trim()
    if (trimmed.isEmpty()) {
        return SearchQueryParams(
            rawQuery = "",
            japaneseQuery = "",
            romajiHiragana = "",
            romajiKatakana = "",
            englishQuery = "",
            searchJapanese = false,
            searchEnglish = false,
            allowEnglishSubstring = false,
            highlightTerms = emptyList()
        )
    }

    val hasJapanese = trimmed.any { it.isKanji() || it.isKana() }
    val hasLatin = trimmed.any { it in 'a'..'z' || it in 'A'..'Z' }

    if (hasJapanese) {
        return SearchQueryParams(
            rawQuery = trimmed,
            japaneseQuery = trimmed,
            romajiHiragana = "",
            romajiKatakana = "",
            englishQuery = "",
            searchJapanese = true,
            searchEnglish = false,
            allowEnglishSubstring = false,
            highlightTerms = listOf(trimmed)
        )
    }

    if (hasLatin) {
        val lower = trimmed.lowercase()
        val isRomajiCandidate = lower.all { it in 'a'..'z' || it == '-' || it == '\'' }
        val hira = if (isRomajiCandidate) {
            lower.romajiToHiragana().takeIf { converted ->
                converted.isNotEmpty() && converted.all { it.isHiragana() || it == 'ー' }
            }.orEmpty()
        } else {
            ""
        }
        val kata = if (hira.isNotEmpty()) {
            lower.romajiToKatakana().takeIf { converted ->
                converted.isNotEmpty() && converted.all { it.isKatakana() || it == 'ー' }
            }.orEmpty()
        } else {
            ""
        }

        // Avoid slow & noisy substring scans on 1-2 char English queries
        val searchEnglish = lower.length >= 2
        val allowEnglishSubstring = lower.length >= 3

        val terms = buildList {
            add(lower)
            if (hira.isNotEmpty()) add(hira)
            if (kata.isNotEmpty()) add(kata)
        }.distinct().sortedByDescending { it.length }

        return SearchQueryParams(
            rawQuery = trimmed,
            japaneseQuery = "",
            romajiHiragana = hira,
            romajiKatakana = kata,
            englishQuery = if (searchEnglish) lower else "",
            searchJapanese = false,
            searchEnglish = searchEnglish,
            allowEnglishSubstring = allowEnglishSubstring,
            highlightTerms = terms
        )
    }

    return SearchQueryParams(
        rawQuery = trimmed,
        japaneseQuery = trimmed,
        romajiHiragana = "",
        romajiKatakana = "",
        englishQuery = "",
        searchJapanese = true,
        searchEnglish = false,
        allowEnglishSubstring = false,
        highlightTerms = listOf(trimmed)
    )
}

fun String.toHiraganaSafe(): String = map { ch ->
    if (ch in '\u30A1'..'\u30F6') katakanaToHiragana(ch) else ch
}.joinToString("")

fun String.toKatakanaSafe(): String = map { ch ->
    if (ch in '\u3041'..'\u3096') hiraganaToKatakana(ch) else ch
}.joinToString("")
