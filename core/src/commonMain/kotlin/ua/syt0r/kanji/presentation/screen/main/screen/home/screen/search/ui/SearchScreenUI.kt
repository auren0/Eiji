package ua.syt0r.kanji.presentation.screen.main.screen.home.screen.search.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.Dismiss
import io.github.composefluent.icons.regular.History
import io.github.composefluent.icons.regular.ChevronUp
import io.github.composefluent.icons.regular.Search
import io.github.composefluent.icons.regular.SearchInfo
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import ua.syt0r.kanji.presentation.common.ui.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import ua.syt0r.kanji.core.app_data.data.JapaneseWord
import ua.syt0r.kanji.presentation.common.CollapsibleContainer
import ua.syt0r.kanji.presentation.common.CollapsibleContainerState
import ua.syt0r.kanji.presentation.common.FuriganaWordHeadline
import ua.syt0r.kanji.presentation.common.JapaneseWordUI
import ua.syt0r.kanji.presentation.common.MultiplatformBackHandler
import ua.syt0r.kanji.presentation.common.copyCentered
import ua.syt0r.kanji.presentation.common.isNearListEnd
import ua.syt0r.kanji.presentation.common.rememberCollapsibleContainerState
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.LocalReducedMotion
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.pressScale
import ua.syt0r.kanji.presentation.common.ExtraSpacer
import ua.syt0r.kanji.presentation.common.rememberExtraListSpacerState
import ua.syt0r.kanji.presentation.common.trackList
import ua.syt0r.kanji.presentation.common.trackOverlay
import ua.syt0r.kanji.presentation.common.ui.EijiCard
import ua.syt0r.kanji.presentation.common.ui.buildHighlightedAnnotatedString
import ua.syt0r.kanji.presentation.common.ui.kanji.HighlightedLetter
import ua.syt0r.kanji.presentation.dialog.SaveWordDialog
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.search.SearchScreenContract
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.search.SearchScreenContract.ScreenState
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.search.data.ExactCharacterMatch
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.search.data.RadicalSearchState

@Composable
fun SearchScreenUI(
    state: State<ScreenState>,
    radicalsState: State<RadicalSearchState>,
    onSubmitInput: (String) -> Unit,
    onRadicalsSectionExpanded: () -> Unit,
    onRadicalsSelected: (Set<String>) -> Unit,
    onCharacterClick: (String) -> Unit,
    onWordClick: (JapaneseWord) -> Unit,
    onScrolledToEnd: () -> Unit,
    onWordFeedback: (JapaneseWord) -> Unit,
    historyState: State<List<String>> = remember { mutableStateOf(emptyList()) },
    onSubmitQuery: (String) -> Unit = onSubmitInput,
    onRemoveHistoryItem: (String) -> Unit = {},
    onClearHistory: () -> Unit = {}
) {

    val coroutineScope = rememberCoroutineScope()
    val sheetAnimationSpec = Motion.tweenSpec<Float>(
        ms = Motion.ScreenTransitionMs,
        easing = Motion.EmphasizedDecelerate
    )
    val sheetState = rememberModalBottomSheetState(
        initialValue = ModalBottomSheetValue.Hidden,
        animationSpec = sheetAnimationSpec
    )

    if (sheetState.isVisible) {
        MultiplatformBackHandler { coroutineScope.launch { sheetState.hide() } }
    }

    val inputState = rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue())
    }
    val selectedRadicalsState = rememberSaveable {
        mutableStateOf(emptySet<String>())
    }

    LaunchedEffect(Unit) {
        snapshotFlow { inputState.value.text }
            .onEach { onSubmitInput(it) }
            .launchIn(this)
        snapshotFlow { selectedRadicalsState.value }
            .onEach { onRadicalsSelected(it) }
            .launchIn(this)
    }

    ModalBottomSheetLayout(
        sheetState = sheetState,
        modifier = Modifier.fillMaxSize().clipToBounds(),
        sheetShape = RoundedCornerShape(
            topStart = Dimens.RadiusDialog,
            topEnd = Dimens.RadiusDialog
        ),
        sheetBackgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        scrimColor = Color.Black.copy(alpha = 0.52f),
        sheetContent = {
            Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                RadicalSearch(
                    state = radicalsState,
                    selectedRadicals = selectedRadicalsState,
                    onCharacterClick = {
                        inputState.value = inputState.value.run {
                            val newText = text + it
                            TextFieldValue(
                                text = newText,
                                selection = TextRange(newText.length)
                            )
                        }
                    }
                )
            }
        }
    ) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = Dimens.WideContentWidth)
                    .fillMaxSize()
            ) {

                val searchContainerState = rememberCollapsibleContainerState()
                val reducedMotion = LocalReducedMotion.current

                CollapsibleContainer(
                    state = searchContainerState,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    InputSection(
                        inputState = inputState,
                        onSubmitQuery = onSubmitQuery,
                        onOpenRadicalSearch = {
                            onRadicalsSectionExpanded()
                            coroutineScope.launch {
                                sheetState.show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
            ) {
                val isProgressVisible = remember { derivedStateOf { state.value.isLoading } }
                androidx.compose.animation.AnimatedVisibility(
                    visible = isProgressVisible.value,
                    enter = fadeIn(Motion.tweenSpec(Motion.FastDurationMs, reducedMotion = reducedMotion)),
                    exit = fadeOut(Motion.tweenSpec(Motion.FastDurationMs, reducedMotion = reducedMotion))
                ) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxSize(),
                        trackColor = MaterialTheme.colorScheme.background
                    )
                }
            }

            if (inputState.value.text.isBlank()) {
                SearchHistoryOrPrompt(
                    history = historyState.value,
                    onHistoryItemClick = { query ->
                        inputState.value = TextFieldValue(
                            text = query,
                            selection = TextRange(query.length)
                        )
                        onSubmitQuery(query)
                    },
                    onRemoveHistoryItem = onRemoveHistoryItem,
                    onClearHistory = onClearHistory
                )
            } else {
                ListContent(
                    screenState = state.value,
                    searchContainerState = searchContainerState,
                    onCharacterClick = onCharacterClick,
                    onWordClick = onWordClick,
                    onScrolledToEnd = onScrolledToEnd
                )
            }

            }
        }

    }

}

@Composable
private fun InputSection(
    inputState: MutableState<TextFieldValue>,
    onSubmitQuery: (String) -> Unit,
    onOpenRadicalSearch: () -> Unit,
    modifier: Modifier
) {

    var enteredText by inputState
    val interactionSource = remember { MutableInteractionSource() }
    val radicalInteractionSource = remember { MutableInteractionSource() }
    val isInputFocused = remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val reducedMotion = LocalReducedMotion.current

    val isHintVisible = remember {
        derivedStateOf { enteredText.text.isEmpty() }
    }
    val textColor = MaterialTheme.colorScheme.onSurface
    val hintColor = MaterialTheme.colorScheme.onSurfaceVariant
    val borderColor by animateColorAsState(
        targetValue = if (isInputFocused.value) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
        },
        animationSpec = Motion.tweenSpec(ms = Motion.FastDurationMs),
        label = "searchInputBorder"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = Dimens.ContentPadding),
        shape = RoundedCornerShape(Dimens.RadiusCard),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(Dimens.DividerThickness, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(start = 2.dp)
                    .size(38.dp)
                    .pressScale(radicalInteractionSource, pressedScale = 0.94f)
                    .clip(RoundedCornerShape(Dimens.RadiusMedium))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                    .clickable(
                        interactionSource = radicalInteractionSource,
                        indication = LocalIndication.current,
                        onClick = onOpenRadicalSearch
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "部",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            ) {
                BasicTextField(
                    value = enteredText,
                    onValueChange = { enteredText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isInputFocused.value = it.isFocused },
                    maxLines = 1,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            onSubmitQuery(enteredText.text)
                            keyboardController?.hide()
                        }
                    ),
                    interactionSource = interactionSource,
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = textColor)
                )

                androidx.compose.animation.AnimatedVisibility(
                    visible = isHintVisible.value,
                    enter = fadeIn(Motion.tweenSpec(Motion.FastDurationMs, reducedMotion = reducedMotion)),
                    exit = fadeOut(Motion.tweenSpec(Motion.FastDurationMs, reducedMotion = reducedMotion))
                ) {
                    Text(
                        text = resolveString { search.inputHint },
                        style = MaterialTheme.typography.bodyLarge,
                        color = hintColor.copy(alpha = 0.75f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            androidx.compose.animation.AnimatedVisibility(
                visible = enteredText.text.isNotEmpty(),
                enter = fadeIn(Motion.tweenSpec(Motion.FastDurationMs, reducedMotion = reducedMotion)),
                exit = fadeOut(Motion.tweenSpec(Motion.FastDurationMs, reducedMotion = reducedMotion))
            ) {
                IconButton(
                    onClick = { enteredText = TextFieldValue() }
                ) {
                    Icon(
                        imageVector = Icons.Regular.Dismiss,
                        contentDescription = resolveString { search.clearInputContentDescription }
                    )
                }
            }
        }
    }

}

@Composable
private fun SearchHistoryOrPrompt(
    history: List<String>,
    onHistoryItemClick: (String) -> Unit,
    onRemoveHistoryItem: (String) -> Unit,
    onClearHistory: () -> Unit
) {
    if (history.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(Dimens.ContentPadding),
            contentAlignment = Alignment.Center
        ) {
            EijiCard(modifier = Modifier.widthIn(max = Dimens.ScreenWidth)) {
                Column(
                    modifier = Modifier.padding(Dimens.ContentPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(Dimens.RadiusCard))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Regular.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Text(
                        text = resolveString { search.emptyInputMessage },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = Dimens.ContentPadding)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = resolveString { search.recentSearchesTitle },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(onClick = onClearHistory) {
                        Text(text = resolveString { search.clearHistory })
                    }
                }
            }
            item {
                EijiCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        history.forEachIndexed { index, item ->
                            if (index > 0) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = Dimens.CardPadding),
                                    thickness = Dimens.DividerThickness,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                )
                            }
                            val interactionSource = remember { MutableInteractionSource() }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .pressScale(interactionSource, pressedScale = 0.985f)
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = LocalIndication.current,
                                        onClick = { onHistoryItemClick(item) }
                                    )
                                    .padding(start = Dimens.CardPadding, end = 6.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
                            ) {
                                Icon(
                                    imageVector = Icons.Regular.History,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = item,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                IconButton(onClick = { onRemoveHistoryItem(item) }) {
                                    Icon(
                                        imageVector = Icons.Regular.Dismiss,
                                        contentDescription = resolveString { search.removeHistoryItemContentDescription },
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(Dimens.ContentPadding)) }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ListContent(
    screenState: ScreenState,
    searchContainerState: CollapsibleContainerState,
    onCharacterClick: (String) -> Unit,
    onWordClick: (JapaneseWord) -> Unit,
    onScrolledToEnd: () -> Unit
) {

    val listState = rememberLazyListState()

    LaunchedEffect(screenState.query) {
        listState.scrollToItem(0)
    }

    val currentWordsState = screenState.words.value
    val isEmptyResult = !screenState.isLoading &&
        screenState.query.isNotEmpty() &&
        screenState.exactCharacter == null &&
        screenState.characters.isEmpty() &&
        currentWordsState.totalCount == 0

    if (isEmptyResult) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(Dimens.ContentPadding),
            contentAlignment = Alignment.Center
        ) {
            EijiCard(modifier = Modifier.widthIn(max = Dimens.ScreenWidth)) {
                Column(
                    modifier = Modifier.padding(Dimens.ContentPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(Dimens.RadiusCard))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Regular.SearchInfo,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Text(
                        text = resolveString { search.noResultsTitle },
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = resolveString { search.noResultsSubtitle(screenState.query) },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        return
    }

    val canLoadMoreWords = remember(screenState) {
        derivedStateOf { screenState.words.value.canLoadMore }
    }

    if (canLoadMoreWords.value) {
        LaunchedEffect(screenState.query) {
            snapshotFlow { listState.layoutInfo }
                .map { it.isNearListEnd(SearchScreenContract.LoadMoreWordsFromEndThreshold) }
                .filter { it }
                .collect { onScrolledToEnd() }
        }
    }

    val shouldShowScrollUpButton = remember {
        derivedStateOf { listState.firstVisibleItemIndex > 10 }
    }

    var wordToAddToVocabDeck by remember { mutableStateOf<JapaneseWord?>(null) }
    wordToAddToVocabDeck?.let {
        SaveWordDialog(
            word = it,
            onDismissRequest = { wordToAddToVocabDeck = null }
        )
    }

    Box {

        val extraListSpacerState = rememberExtraListSpacerState()

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .trackList(extraListSpacerState)
                .nestedScroll(searchContainerState.nestedScrollConnection)
        ) {

            screenState.exactCharacter?.let { exact ->
                item(key = "exact_${exact.character}") {
                    ExactCharacterCard(
                        match = exact,
                        highlightTerms = screenState.highlightTerms,
                        onClick = { onCharacterClick(exact.character) }
                    )
                }
            }

            if (screenState.characters.isNotEmpty()) {
                item(key = "characters_header") {
                    SearchHeader(
                        text = resolveString { search.charactersTitle(screenState.characters.size) }
                    )
                }

                item(key = "characters_row") {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item { Spacer(modifier = Modifier.width(12.dp)) }
                        items(screenState.characters) {
                            HighlightedLetter(
                                letter = it,
                                onClick = onCharacterClick,
                                aspectRatioConstraintOrientation = Orientation.Vertical
                            )
                        }
                        item { Spacer(modifier = Modifier.width(12.dp)) }
                    }
                }
            }

            if (currentWordsState.totalCount > 0) {
                stickyHeader(key = "words_header") {
                    SearchHeader(
                        text = resolveString { search.wordsTitle(currentWordsState.totalCount) }
                    )
                }

                item { Spacer(Modifier.height(8.dp)) }

                itemsIndexed(currentWordsState.items) { index, word ->
                    JapaneseWordUI(
                        index = index,
                        word = word,
                        onClick = { onWordClick(word) },
                        addWordToVocabDeckClick = { wordToAddToVocabDeck = word },
                        headline = {
                            FuriganaWordHeadline(
                                reading = word.reading,
                                glossary = word.combinedGlossary(),
                                onFuriganaClick = onCharacterClick,
                                highlightTerms = screenState.highlightTerms
                            )
                        }
                    )
                }
            }

            extraListSpacerState.ExtraSpacer(this)

        }

        val reducedMotion = LocalReducedMotion.current
        AnimatedVisibility(
            visible = shouldShowScrollUpButton.value,
            enter = if (reducedMotion) fadeIn(Motion.tweenSpec(reducedMotion = true)) else scaleIn(
                Motion.tweenSpec(Motion.FastDurationMs, Motion.EmphasizedDecelerate, false)
            ),
            exit = if (reducedMotion) fadeOut(Motion.tweenSpec(reducedMotion = true)) else scaleOut(
                Motion.tweenSpec(Motion.FastDurationMs, reducedMotion = false)
            ),
            modifier = Modifier.align(Alignment.BottomEnd)
                .padding(bottom = 16.dp, end = 16.dp)
                .trackOverlay(extraListSpacerState)
        ) {
            val coroutineScope = rememberCoroutineScope()
            val fabInteractionSource = remember { MutableInteractionSource() }
            FloatingActionButton(
                onClick = {
                    coroutineScope.launch { listState.scrollToItem(0) }
                    coroutineScope.launch { searchContainerState.expand() }
                },
                interactionSource = fabInteractionSource,
                shape = RoundedCornerShape(Dimens.RadiusCard),
                modifier = Modifier.pressScale(fabInteractionSource, pressedScale = 0.94f)
            ) {
                Icon(Icons.Regular.ChevronUp, null)
            }
        }

    }

}

@Composable
private fun ExactCharacterCard(
    match: ExactCharacterMatch,
    highlightTerms: List<String>,
    onClick: () -> Unit
) {
    val highlightStyle = SpanStyle(
        background = MaterialTheme.colorScheme.primaryContainer,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        fontWeight = FontWeight.SemiBold
    )
    val interactionSource = remember { MutableInteractionSource() }

    EijiCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.ContentPadding, vertical = Dimens.SpacingBig)
            .pressScale(interactionSource, pressedScale = 0.985f),
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    onClick = onClick
                )
                .padding(Dimens.CardPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingLarge)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(Dimens.RadiusMedium))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = match.character,
                    fontSize = 44.sp,
                    style = MaterialTheme.typography.headlineLarge.copyCentered(),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = resolveString { search.exactMatchTitle },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                if (match.isKana) {
                    val kanaLabel = if (match.isHiragana) {
                        resolveString { hiragana }
                    } else {
                        resolveString { katakana }
                    }
                    Text(
                        text = kanaLabel,
                        style = MaterialTheme.typography.titleMedium
                    )
                    match.romaji?.let { romaji ->
                        Text(
                            text = buildHighlightedAnnotatedString(romaji, highlightTerms, highlightStyle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    if (match.meanings.isNotEmpty()) {
                        val meaningsText = match.meanings.take(4).joinToString(", ")
                        Text(
                            text = buildHighlightedAnnotatedString(meaningsText, highlightTerms, highlightStyle),
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (match.onReadings.isNotEmpty()) {
                        val onLabel = resolveString { onyomi }
                        val onText = "$onLabel: ${match.onReadings.take(4).joinToString("、")}"
                        Text(
                            text = buildHighlightedAnnotatedString(onText, highlightTerms, highlightStyle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (match.kunReadings.isNotEmpty()) {
                        val kunLabel = resolveString { kunyomi }
                        val kunText = "$kunLabel: ${match.kunReadings.take(4).joinToString("、")}"
                        Text(
                            text = buildHighlightedAnnotatedString(kunText, highlightTerms, highlightStyle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchHeader(text: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.ContentPadding, vertical = 10.dp)
                .wrapContentSize(Alignment.CenterStart)
        )
        HorizontalDivider(
            thickness = Dimens.DividerThickness,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        )
    }
}
