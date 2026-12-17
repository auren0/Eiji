import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import ua.syt0r.kanji.core.app_data.AppDataDatabaseResourceName
import ua.syt0r.kanji.core.app_data.SqlDelightAppDataRepository
import ua.syt0r.kanji.core.app_data.db.AppDataDatabase
import ua.syt0r.kanji.presentation.common.ui.findHighlightRanges
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.search.data.parseSearchQuery
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.search.use_case.SearchScreenProcessInputUseCase
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.measureTimedValue

class SearchRankingTest {

    private lateinit var driver: JdbcSqliteDriver
    private lateinit var repository: SqlDelightAppDataRepository
    private lateinit var processInputUseCase: SearchScreenProcessInputUseCase

    @BeforeTest
    fun setUp() {
        val dbFile = File("src/commonMain/composeResources/files/$AppDataDatabaseResourceName")
        assertTrue(dbFile.exists(), "App data DB not found at ${dbFile.absolutePath}")
        driver = JdbcSqliteDriver("jdbc:sqlite:${dbFile.absolutePath}")
        val db = AppDataDatabase(driver)
        repository = SqlDelightAppDataRepository(CompletableDeferred(db))
        processInputUseCase = SearchScreenProcessInputUseCase(repository)
    }

    @AfterTest
    fun tearDown() {
        driver.close()
    }

    @Test
    fun searchKanjiHi_returnsExactCardAndExactWordFirst() = runBlocking {
        val (state, duration) = measureTimedValue { processInputUseCase.process("日") }

        assertNotNull(state.exactCharacter)
        assertEquals("日", state.exactCharacter?.character)
        assertTrue("日" !in state.characters, "Exact character should not be duplicated in other characters")

        val words = state.words.value.items
        assertTrue(words.isNotEmpty())
        assertEquals("日", words.first().reading.kanjiReading)
        assertTrue(duration.inWholeMilliseconds < 1000, "1-char kanji query took too long: $duration")
    }

    @Test
    fun searchHiraganaHi_returnsExactKanaCardAndExactKanaWordFirst() = runBlocking {
        val (state, duration) = measureTimedValue { processInputUseCase.process("ひ") }

        assertNotNull(state.exactCharacter)
        assertEquals("ひ", state.exactCharacter?.character)
        assertEquals("hi", state.exactCharacter?.romaji)
        assertTrue(state.characters.isNotEmpty())
        assertEquals("日", state.characters.first())

        val words = state.words.value.items
        assertTrue(words.isNotEmpty())
        assertEquals("ひ", words.first().reading.kanaReading)
        assertTrue(duration.inWholeMilliseconds < 1000, "1-char kana query took too long: $duration")
    }

    @Test
    fun searchRomajiHi_returnsExactKanaCardAndExactKanaWordFirst() = runBlocking {
        val state = processInputUseCase.process("hi")

        assertNotNull(state.exactCharacter)
        assertEquals("ひ", state.exactCharacter?.character)

        val words = state.words.value.items
        assertTrue(words.isNotEmpty())
        assertEquals("ひ", words.first().reading.kanaReading)
    }

    @Test
    fun searchEnglishSun_returnsSunKanjiAndSunWordFirst() = runBlocking {
        val state = processInputUseCase.process("sun")

        assertTrue(state.characters.isNotEmpty())
        assertEquals("日", state.characters.first())

        val words = state.words.value.items
        assertTrue(words.isNotEmpty())
        val firstWord = words.first()
        assertEquals("太陽", firstWord.reading.kanjiReading)
        assertTrue(firstWord.glossary.any { it.equals("sun", ignoreCase = true) })
    }

    @Test
    fun searchCompoundNihon_returnsNihonFirst() = runBlocking {
        val state = processInputUseCase.process("日本")

        assertNull(state.exactCharacter)
        assertEquals(listOf("日", "本"), state.characters)

        val words = state.words.value.items
        assertTrue(words.isNotEmpty())
        assertEquals("日本", words.first().reading.kanjiReading)
    }

    @Test
    fun paginationPreservesGlobalSqlRankingOrder() = runBlocking {
        val params = parseSearchQuery("日")
        val first20 = repository.searchWords(
            query = params.japaneseQuery,
            hiragana = params.romajiHiragana,
            katakana = params.romajiKatakana,
            english = params.englishQuery,
            searchJapanese = params.searchJapanese,
            searchEnglish = params.searchEnglish,
            allowEnglishSubstring = params.allowEnglishSubstring,
            offset = 0,
            limit = 20
        )
        val page1 = repository.searchWords(
            query = params.japaneseQuery,
            hiragana = params.romajiHiragana,
            katakana = params.romajiKatakana,
            english = params.englishQuery,
            searchJapanese = params.searchJapanese,
            searchEnglish = params.searchEnglish,
            allowEnglishSubstring = params.allowEnglishSubstring,
            offset = 0,
            limit = 10
        )
        val page2 = repository.searchWords(
            query = params.japaneseQuery,
            hiragana = params.romajiHiragana,
            katakana = params.romajiKatakana,
            english = params.englishQuery,
            searchJapanese = params.searchJapanese,
            searchEnglish = params.searchEnglish,
            allowEnglishSubstring = params.allowEnglishSubstring,
            offset = 10,
            limit = 10
        )

        assertEquals(first20.map { it.id }, (page1 + page2).map { it.id })
        assertEquals(20, first20.map { it.id }.distinct().size)
    }

    @Test
    fun highlightRangesMatchesCaseInsensitiveAndJapanese() {
        assertEquals(listOf(0..2, 5..7), findHighlightRanges("Sun, sunlight", listOf("sun")))
        assertEquals(listOf(0..0), findHighlightRanges("日本", listOf("日")))
    }

}
