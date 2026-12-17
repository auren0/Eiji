package ua.syt0r.kanji.presentation.screen.main.screen.home.screen.search

import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.IO
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ua.syt0r.kanji.core.analytics.AnalyticsManager
import ua.syt0r.kanji.core.logger.Logger
import ua.syt0r.kanji.core.user_data.preferences.PreferencesContract
import ua.syt0r.kanji.presentation.common.PaginatableJapaneseWordList
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.search.SearchScreenContract.ScreenState
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.search.data.RadicalSearchState

private data class QueryRequest(
    val input: String,
    val immediate: Boolean
)

class SearchViewModel(
    private val viewModelScope: CoroutineScope,
    private val processInputUseCase: SearchScreenContract.ProcessInputUseCase,
    private val loadMoreWordsUseCase: SearchScreenContract.LoadMoreWordsUseCase,
    private val loadRadicalsUseCase: SearchScreenContract.LoadRadicalsUseCase,
    private val searchByRadicalsUseCase: SearchScreenContract.SearchByRadicalsUseCase,
    private val updateEnabledRadicalsUseCase: SearchScreenContract.UpdateEnabledRadicalsUseCase,
    private val appPreferences: PreferencesContract.AppPreferences,
    private val analyticsManager: AnalyticsManager
) : SearchScreenContract.ViewModel {

    private val searchQueriesChannel = Channel<QueryRequest>(Channel.BUFFERED)
    private val loadMoreWordsChannel = Channel<Int>(Channel.RENDEZVOUS, BufferOverflow.DROP_LATEST)

    private val radicalsDataInitialLoadChannel = Channel<Unit>(Channel.BUFFERED)
    private val radicalsLoadedCompletable = CompletableDeferred<Unit>()
    private val radicalsSearchQueriesChannel = Channel<Set<String>>(Channel.BUFFERED)

    override val state = mutableStateOf(
        ScreenState(
            isLoading = false,
            exactCharacter = null,
            characters = emptyList(),
            words = mutableStateOf(PaginatableJapaneseWordList(0, emptyList())),
            query = "",
            highlightTerms = emptyList()
        )
    )

    override val radicalsState = mutableStateOf(
        RadicalSearchState(
            radicalsListItems = emptyList(),
            characterListItems = emptyList(),
            isLoading = true
        )
    )

    override val historyState = mutableStateOf<List<String>>(emptyList())

    init {
        loadSearchHistory()
        handleSearchQueries()
        handleRadicalsLoading(radicalsLoadedCompletable)
        handleRadicalSearchQueries(radicalsLoadedCompletable)
        handleLoadMoreWordsRequests()
    }

    override fun search(input: String) {
        Logger.d("sending input $input")
        searchQueriesChannel.trySend(QueryRequest(input = input, immediate = input.isBlank()))
    }

    override fun submitQuery(input: String) {
        val trimmed = input.trim()
        if (trimmed.isNotEmpty()) {
            addToHistory(trimmed)
        }
        searchQueriesChannel.trySend(QueryRequest(input = input, immediate = true))
    }

    override fun recordCurrentQueryToHistory() {
        val currentQuery = state.value.query.trim()
        if (currentQuery.isNotEmpty()) {
            addToHistory(currentQuery)
        }
    }

    override fun removeHistoryItem(query: String) {
        val updated = historyState.value.filterNot { it == query }
        historyState.value = updated
        viewModelScope.launch(Dispatchers.IO) {
            appPreferences.searchHistory.set(updated)
        }
    }

    override fun clearHistory() {
        historyState.value = emptyList()
        viewModelScope.launch(Dispatchers.IO) {
            appPreferences.searchHistory.set(emptyList())
        }
    }

    override fun loadMoreWords() {
        Logger.d(">>")
        val currentState = state.value.words.value
        loadMoreWordsChannel.trySend(currentState.items.size)
    }

    override fun loadRadicalsData() {
        radicalsDataInitialLoadChannel.trySend(Unit)
    }

    override fun radicalsSearch(radicals: Set<String>) {
        radicalsSearchQueriesChannel.trySend(radicals)
    }

    private fun loadSearchHistory() = viewModelScope.launch {
        historyState.value = withContext(Dispatchers.IO) {
            appPreferences.searchHistory.get()
        }
    }

    private fun addToHistory(query: String) {
        val updated = buildList {
            add(query)
            addAll(historyState.value.filterNot { it == query })
        }.take(SearchScreenContract.MaxHistorySize)
        historyState.value = updated
        viewModelScope.launch(Dispatchers.IO) {
            appPreferences.searchHistory.set(updated)
        }
    }

    @OptIn(FlowPreview::class)
    private fun handleSearchQueries() = viewModelScope.launch {
        searchQueriesChannel.consumeAsFlow()
            .debounce { req ->
                if (req.immediate || req.input.isBlank()) 0L
                else SearchScreenContract.SearchDebounceMillis
            }
            .distinctUntilChanged { old, new -> old.input == new.input }
            .onEach { req ->
                Logger.d("loading for ${req.input}")
                if (req.input.isBlank()) {
                    state.value = ScreenState(
                        isLoading = false,
                        exactCharacter = null,
                        characters = emptyList(),
                        words = mutableStateOf(PaginatableJapaneseWordList(0, emptyList())),
                        query = "",
                        highlightTerms = emptyList()
                    )
                } else {
                    state.value = state.value.copy(isLoading = true)
                }
            }
            .collectLatest { req ->
                val input = req.input
                if (input.isBlank()) return@collectLatest
                kotlin.runCatching {
                    Logger.d("start searching for $input")
                    val result = withContext(Dispatchers.IO) {
                        Logger.d("processing input $input in background")
                        processInputUseCase.process(input).also {
                            Logger.d("finished searching for $input")
                        }
                    }
                    Logger.d("applying new state for $input")
                    state.value = result
                }.onFailure { Logger.d("search for $input was interrupted, reason[$it]") }
            }
    }

    private fun handleRadicalsLoading(radicalsLoadedCompletable: CompletableDeferred<Unit>) {
        radicalsDataInitialLoadChannel.consumeAsFlow()
            .take(1)
            .onEach {
                val updatedState = withContext(Dispatchers.IO) {
                    RadicalSearchState(
                        radicalsListItems = loadRadicalsUseCase.load(),
                        characterListItems = emptyList(),
                        isLoading = false
                    )
                }
                radicalsState.value = updatedState
                radicalsLoadedCompletable.complete(Unit)
            }
            .launchIn(viewModelScope)
    }

    private fun handleRadicalSearchQueries(
        radicalsLoadedCompletable: CompletableDeferred<Unit>
    ) = viewModelScope.launch {
        radicalsSearchQueriesChannel.consumeAsFlow()
            .distinctUntilChanged()
            .onStart { radicalsLoadedCompletable.await() }
            .onEach { radicalsState.value = radicalsState.value.copy(isLoading = true) }
            .collectLatest { radicals ->
                val currentState = radicalsState.value

                val updatedState = async(Dispatchers.IO) {
                    val searchResult = searchByRadicalsUseCase.search(radicals)
                    val updatedRadicals = updateEnabledRadicalsUseCase.update(
                        allRadicals = currentState.radicalsListItems,
                        selectedRadicals = radicals
                    )
                    RadicalSearchState(
                        radicalsListItems = updatedRadicals,
                        characterListItems = searchResult.listData,
                        isLoading = false
                    )
                }

                radicalsState.value = updatedState.await()
            }
    }

    private fun handleLoadMoreWordsRequests() = viewModelScope.launch {
        loadMoreWordsChannel.consumeAsFlow()
            .collect { loadMoreWordsUseCase.loadMore(state.value) }
    }

}
