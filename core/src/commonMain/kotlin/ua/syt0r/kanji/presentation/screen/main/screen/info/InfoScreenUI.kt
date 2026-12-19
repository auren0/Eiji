package ua.syt0r.kanji.presentation.screen.main.screen.info

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowLeft
import io.github.composefluent.icons.regular.ChevronUp
import ua.syt0r.kanji.presentation.common.ui.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import ua.syt0r.kanji.presentation.common.ui.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import ua.syt0r.kanji.presentation.common.ui.Icon
import ua.syt0r.kanji.presentation.common.ui.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import io.ktor.http.URLProtocol
import io.ktor.http.appendPathSegments
import io.ktor.http.buildUrl
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import ua.syt0r.kanji.Res
import ua.syt0r.kanji.core.app_data.Sentence
import ua.syt0r.kanji.core.app_data.data.JapaneseWord
import ua.syt0r.kanji.info_no_data_copy
import ua.syt0r.kanji.info_no_data_jisho
import ua.syt0r.kanji.info_no_data_letter
import ua.syt0r.kanji.info_no_data_vocab
import ua.syt0r.kanji.presentation.common.AppListItem
import ua.syt0r.kanji.presentation.common.resources.string.StringResolveScope
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.ExpandButton
import ua.syt0r.kanji.presentation.common.ExtraListSpacerState
import ua.syt0r.kanji.presentation.common.FuriganaWordHeadline
import ua.syt0r.kanji.presentation.common.JapaneseWordUI
import ua.syt0r.kanji.presentation.common.PaginateableState
import ua.syt0r.kanji.presentation.common.copyCentered
import ua.syt0r.kanji.presentation.common.rememberExtraListSpacerState
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.LocalReducedMotion
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.neutralButtonColors
import ua.syt0r.kanji.presentation.common.theme.pressScale
import ua.syt0r.kanji.presentation.common.trackOverlay
import ua.syt0r.kanji.presentation.common.ui.ClickableFuriganaText
import ua.syt0r.kanji.presentation.common.ui.EijiCard
import ua.syt0r.kanji.presentation.screen.main.screen.info.InfoScreenContract.ScreenState
import ua.syt0r.kanji.presentation.screen.main.screen.info.ui.LetterInfoUI
import ua.syt0r.kanji.presentation.screen.main.screen.info.ui.VocabInfoUI


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoScreenUI(
    state: State<ScreenState>,
    onUpButtonClick: () -> Unit,
    onLetterClick: (String) -> Unit,
    onWordClick: (JapaneseWord) -> Unit
) {

    ScreenLayout(
        state = state,
        toolbar = {
            TopAppBar(
                title = { Text(text = "") },
                navigationIcon = {
                    IconButton(onClick = onUpButtonClick) {
                        Icon(Icons.Regular.ArrowLeft, null)
                    }
                }
            )
        },
        letter = { data, listState, listSpacerState ->
            LetterInfoUI(
                letterData = data,
                listState = listState,
                listSpacerState = listSpacerState,
                onFuriganaClick = onLetterClick,
                onWordClick = onWordClick
            )
        },
        vocab = { data, listState, listSpacerState ->
            VocabInfoUI(
                vocabData = data,
                listState = listState,
                listSpacerState = listSpacerState,
                onLetterClick = onLetterClick
            )
        },
        noData = {

            val searchTerm: String
            val message: String

            when (it) {
                is InfoScreenData.Letter -> {
                    searchTerm = it.letter
                    message = stringResource(Res.string.info_no_data_letter, it.letter)
                }

                is InfoScreenData.Vocab -> {
                    searchTerm = it.kanjiReading ?: it.kanaReading ?: it.id!!.toString()
                    message = stringResource(Res.string.info_no_data_vocab, searchTerm)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(Dimens.ContentPadding),
                contentAlignment = Alignment.Center
            ) {
                EijiCard(modifier = Modifier.widthIn(max = Dimens.ScreenWidth).fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(Dimens.ContentPadding),
                        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMid),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyLarge
                        )

                        val clipboardManager = LocalClipboardManager.current
                        Button(
                            onClick = { clipboardManager.setText(AnnotatedString(searchTerm)) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(Dimens.RadiusMedium),
                            colors = ButtonDefaults.neutralButtonColors()
                        ) {
                            Text(text = stringResource(Res.string.info_no_data_copy))
                        }

                        val uriHandler = LocalUriHandler.current
                        Button(
                            onClick = {
                                uriHandler.openUri(InfoScreenContract.getJishoSearchUrl(searchTerm))
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(Dimens.RadiusMedium),
                            colors = ButtonDefaults.neutralButtonColors()
                        ) {
                            Text(text = stringResource(Res.string.info_no_data_jisho))
                        }
                    }
                }
            }

        }
    )

}


@Composable
private fun ScreenLayout(
    state: State<ScreenState>,
    toolbar: @Composable () -> Unit,
    letter: @Composable (LetterInfoData, LazyListState, ExtraListSpacerState) -> Unit,
    vocab: @Composable (VocabInfoData, LazyListState, ExtraListSpacerState) -> Unit,
    noData: @Composable (InfoScreenData) -> Unit
) {

    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val listState = rememberLazyListState()

    val extraListSpacerState = rememberExtraListSpacerState()

    val shouldShowScrollButton = remember {
        derivedStateOf { listState.firstVisibleItemIndex != 0 }
    }

    val reducedMotion = LocalReducedMotion.current

    Scaffold(
        topBar = { toolbar() },
        floatingActionButton = {
            AnimatedVisibility(
                visible = shouldShowScrollButton.value,
                enter = if (reducedMotion) fadeIn(Motion.tweenSpec(reducedMotion = true)) else scaleIn(
                    Motion.tweenSpec(Motion.FastDurationMs, Motion.EmphasizedDecelerate, false)
                ),
                exit = if (reducedMotion) fadeOut(Motion.tweenSpec(reducedMotion = true)) else scaleOut(
                    Motion.tweenSpec(Motion.FastDurationMs, reducedMotion = false)
                ),
                modifier = Modifier.trackOverlay(extraListSpacerState)
            ) {
                val fabInteractionSource = remember { MutableInteractionSource() }
                FloatingActionButton(
                    onClick = { coroutineScope.launch { listState.scrollToItem(0) } },
                    interactionSource = fabInteractionSource,
                    shape = RoundedCornerShape(Dimens.RadiusCard),
                    modifier = Modifier.pressScale(fabInteractionSource, pressedScale = 0.94f)
                ) {
                    Icon(Icons.Regular.ChevronUp, contentDescription = null)
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) {

        AnimatedContent(
            targetState = state.value,
            transitionSpec = { Motion.fadeTransition(reducedMotion = reducedMotion) },
            label = "InfoScreenState",
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
        ) { screenState ->

            when (screenState) {

                ScreenState.Loading -> {
                    LoadingState()
                }

                is ScreenState.NoData -> {
                    noData(screenState.data)
                }

                is ScreenState.Loaded.Letter -> {
                    letter(screenState.data, listState, extraListSpacerState)
                }

                is ScreenState.Loaded.Vocab -> {
                    vocab(screenState.data, listState, extraListSpacerState)
                }
            }

        }

    }


}

@Composable
private fun LoadingState() {
    Box(Modifier.fillMaxSize(), Alignment.Center) {
        CircularProgressIndicator()
    }
}

@OptIn(ExperimentalFoundationApi::class)
fun LazyListScope.infoScreenExpandableSection(
    headerText: String,
    headerCount: Int,
    expanded: MutableState<Boolean>,
    expandedContent: LazyListScope.() -> Unit
) {
    infoScreenExpandableSection(
        headerTextResolver = { headerText },
        headerCount = headerCount,
        expanded = expanded,
        expandedContent = expandedContent
    )
}

@OptIn(ExperimentalFoundationApi::class)
fun LazyListScope.infoScreenExpandableSection(
    headerTextResolver: StringResolveScope<String>,
    headerCount: Int,
    expanded: MutableState<Boolean>,
    expandedContent: LazyListScope.() -> Unit
) {

    stickyHeader {
        ExpandableSectionHeader(resolveString(headerTextResolver), headerCount, expanded)
    }

    if (expanded.value) {
        expandedContent()
    }

}

private fun <T> LazyListScope.paginateableContent(
    paginateable: PaginateableState<T>,
    item: @Composable (Int, T) -> Unit
) {
    itemsIndexed(paginateable.list) { index, listItem -> item(index, listItem) }

    if (paginateable.canLoadMore) {
        item {
            CircularProgressIndicator(
                modifier = Modifier.fillMaxWidth()
                    .padding(vertical = 16.dp)
                    .wrapContentSize()
            )
        }
    }
}


@Composable
private fun ExpandableSectionHeader(
    headerText: String,
    headerCount: Int,
    expanded: MutableState<Boolean>
) {

    val toggleExpanded = { expanded.value = expanded.value.not() }
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    onClick = toggleExpanded
                )
                .padding(horizontal = Dimens.ContentPadding, vertical = Dimens.SpacingMid),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$headerText ($headerCount)",
                style = MaterialTheme.typography.labelLarge.copyCentered(),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            ExpandButton(
                expanded = expanded.value,
                onClick = toggleExpanded,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.offset(2.dp)
            )
        }
        HorizontalDivider(
            thickness = Dimens.DividerThickness,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        )
    }

}

fun LazyListScope.infoScreenExpandableVocabSection(
    expanded: MutableState<Boolean>,
    paginateable: PaginateableState<JapaneseWord>,
    onWordClick: (JapaneseWord) -> Unit,
    addWordToVocabDeckClick: (JapaneseWord) -> Unit,
    onFuriganaClick: (String) -> Unit
) {

    infoScreenExpandableSection(
        headerTextResolver = { info.vocabHeader },
        headerCount = paginateable.total,
        expanded = expanded,
        expandedContent = {
            paginateableContent(
                paginateable = paginateable,
                item = { index, word ->
                    JapaneseWordUI(
                        index = index,
                        headline = {
                            SelectionContainer {
                                FuriganaWordHeadline(
                                    reading = word.reading,
                                    glossary = word.combinedGlossary(),
                                    onFuriganaClick = onFuriganaClick
                                )
                            }
                        },
                        onClick = { onWordClick(word) },
                        addWordToVocabDeckClick = { addWordToVocabDeckClick(word) }
                    )
                }
            )
        }
    )

}

fun LazyListScope.infoScreenExpandableSentenceSection(
    expanded: MutableState<Boolean>,
    paginateable: PaginateableState<Sentence>,
    onFuriganaClick: (String) -> Unit
) {

    infoScreenExpandableSection(
        headerTextResolver = { info.sentencesHeader },
        headerCount = paginateable.total,
        expanded = expanded,
        expandedContent = {
            paginateableContent(
                paginateable = paginateable,
                item = { index, sentence ->
                    AppListItem(
                        leadingContent = { InfoScreenPaddedListIndex(index) },
                        headlineContent = {
                            ClickableFuriganaText(
                                furiganaString = sentence.furigana,
                                onClick = onFuriganaClick
                            )
                        },
                        supportingContent = { SelectionContainer { Text(sentence.translation) } }
                    )
                }
            )
        }
    )

}

@Composable
fun InfoScreenPaddedListIndex(i: Int) {
    Text(text = (i + 1).toString())
}
