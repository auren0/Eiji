package ua.syt0r.kanji.presentation.screen.main.screen.home.screen.search.use_case

import androidx.compose.runtime.mutableStateOf
import ua.syt0r.kanji.core.app_data.AppDataRepository
import ua.syt0r.kanji.core.app_data.data.ReadingType
import ua.syt0r.kanji.core.japanese.isHiragana
import ua.syt0r.kanji.core.japanese.isKana
import ua.syt0r.kanji.core.japanese.isKanji
import ua.syt0r.kanji.core.japanese.kanaToRomaji
import ua.syt0r.kanji.presentation.common.PaginatableJapaneseWordList
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.search.SearchScreenContract
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.search.data.ExactCharacterMatch
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.search.data.parseSearchQuery
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.search.data.toHiraganaSafe
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.search.data.toKatakanaSafe

class SearchScreenProcessInputUseCase(
    private val appDataRepository: AppDataRepository
) : SearchScreenContract.ProcessInputUseCase {

    override suspend fun process(
        input: String
    ): SearchScreenContract.ScreenState {
        val params = parseSearchQuery(input)
        if (params.isEmpty) {
            return SearchScreenContract.ScreenState(
                isLoading = false,
                exactCharacter = null,
                characters = emptyList(),
                words = mutableStateOf(PaginatableJapaneseWordList(0, emptyList())),
                query = "",
                highlightTerms = emptyList()
            )
        }

        val exactCandidate = when {
            params.rawQuery.length == 1 && (params.rawQuery[0].isKanji() || params.rawQuery[0].isKana()) -> {
                params.rawQuery
            }

            !params.searchJapanese && params.romajiHiragana.length == 1 && params.romajiHiragana[0].isHiragana() -> {
                params.romajiHiragana
            }

            else -> null
        }

        val exactCharacter = exactCandidate?.let { loadExactCharacterMatch(it) }

        val otherCharacters = LinkedHashSet<String>()

        if (params.searchJapanese) {
            for (ch in params.rawQuery) {
                val charString = ch.toString()
                if (isKnownCharacter(charString)) {
                    otherCharacters.add(charString)
                }
            }
        }

        if (!params.searchJapanese && params.romajiKatakana.length == 1) {
            if (isKnownCharacter(params.romajiKatakana)) {
                otherCharacters.add(params.romajiKatakana)
            }
        }

        if (params.searchEnglish) {
            val meaningKanji = appDataRepository.searchKanjiByMeaning(
                query = params.englishQuery,
                limit = CharacterSearchLimit
            )
            otherCharacters.addAll(meaningKanji)
        }

        val kanaReadingForKanji = when {
            params.romajiHiragana.isNotEmpty() -> {
                params.romajiHiragana to params.romajiKatakana.ifEmpty { params.romajiHiragana.toKatakanaSafe() }
            }

            params.searchJapanese && params.rawQuery.all { it.isKana() || it == 'ー' } -> {
                params.rawQuery.toHiraganaSafe() to params.rawQuery.toKatakanaSafe()
            }

            else -> null
        }

        if (kanaReadingForKanji != null) {
            val (hira, kata) = kanaReadingForKanji
            val readingKanji = appDataRepository.searchKanjiByReading(
                hiragana = hira,
                katakana = kata,
                limit = CharacterSearchLimit
            )
            otherCharacters.addAll(readingKanji)
        }

        if (exactCharacter != null) {
            otherCharacters.remove(exactCharacter.character)
        }

        val hasWordQuery = params.searchJapanese ||
            params.romajiHiragana.isNotEmpty() ||
            params.romajiKatakana.isNotEmpty() ||
            params.searchEnglish

        val (wordsCount, words) = if (hasWordQuery) {
            val count = appDataRepository.searchWordsCount(
                query = params.japaneseQuery,
                hiragana = params.romajiHiragana,
                katakana = params.romajiKatakana,
                english = params.englishQuery,
                searchJapanese = params.searchJapanese,
                searchEnglish = params.searchEnglish,
                allowEnglishSubstring = params.allowEnglishSubstring
            )
            val list = if (count > 0) {
                appDataRepository.searchWords(
                    query = params.japaneseQuery,
                    hiragana = params.romajiHiragana,
                    katakana = params.romajiKatakana,
                    english = params.englishQuery,
                    searchJapanese = params.searchJapanese,
                    searchEnglish = params.searchEnglish,
                    allowEnglishSubstring = params.allowEnglishSubstring,
                    offset = 0,
                    limit = SearchScreenContract.InitialWordsCount
                )
            } else {
                emptyList()
            }
            count to list
        } else {
            0 to emptyList()
        }

        return SearchScreenContract.ScreenState(
            isLoading = false,
            exactCharacter = exactCharacter,
            characters = otherCharacters.toList(),
            words = mutableStateOf(PaginatableJapaneseWordList(wordsCount, words)),
            query = params.rawQuery,
            highlightTerms = params.highlightTerms
        )
    }

    private suspend fun isKnownCharacter(charString: String): Boolean {
        if (charString.length != 1) return false
        val ch = charString[0]
        val hasStrokes = appDataRepository.getStrokes(charString).isNotEmpty()
        if (!hasStrokes) return false
        return if (ch.isKana()) {
            true
        } else {
            appDataRepository.getReadings(charString).isNotEmpty() ||
                appDataRepository.getMeanings(charString).isNotEmpty()
        }
    }

    private suspend fun loadExactCharacterMatch(charString: String): ExactCharacterMatch? {
        if (!isKnownCharacter(charString)) return null
        val ch = charString[0]
        return if (ch.isKana()) {
            ExactCharacterMatch(
                character = charString,
                isKana = true,
                isHiragana = ch.isHiragana(),
                meanings = emptyList(),
                onReadings = emptyList(),
                kunReadings = emptyList(),
                romaji = charString.kanaToRomaji()
            )
        } else {
            val meanings = appDataRepository.getMeanings(charString)
            val readings = appDataRepository.getReadings(charString)
            ExactCharacterMatch(
                character = charString,
                isKana = false,
                isHiragana = false,
                meanings = meanings,
                onReadings = readings.filterValues { it == ReadingType.ON }.keys.toList(),
                kunReadings = readings.filterValues { it == ReadingType.KUN }.keys.toList(),
                romaji = null
            )
        }
    }

    companion object {
        private const val CharacterSearchLimit = 30
    }

}
