package ua.syt0r.kanji.presentation.screen.main.screen.home.screen.search.use_case

import androidx.compose.runtime.MutableState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import ua.syt0r.kanji.core.app_data.AppDataRepository
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.search.SearchScreenContract
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.search.data.parseSearchQuery

class SearchScreenLoadMoreWordsUseCase(
    private val appDataRepository: AppDataRepository
) : SearchScreenContract.LoadMoreWordsUseCase {

    override suspend fun loadMore(state: SearchScreenContract.ScreenState) {
        val params = parseSearchQuery(state.query)
        if (params.isEmpty) return

        val wordsState = state.words as MutableState
        val currentWords = wordsState.value
        if (!currentWords.canLoadMore) return

        wordsState.value = withContext(Dispatchers.IO) {
            val nextPage = appDataRepository.searchWords(
                query = params.japaneseQuery,
                hiragana = params.romajiHiragana,
                katakana = params.romajiKatakana,
                english = params.englishQuery,
                searchJapanese = params.searchJapanese,
                searchEnglish = params.searchEnglish,
                allowEnglishSubstring = params.allowEnglishSubstring,
                offset = currentWords.items.size,
                limit = SearchScreenContract.LoadMoreWordsCount
            )
            val newItems = currentWords.items + nextPage
            currentWords.copy(items = newItems)
        }
    }

}
