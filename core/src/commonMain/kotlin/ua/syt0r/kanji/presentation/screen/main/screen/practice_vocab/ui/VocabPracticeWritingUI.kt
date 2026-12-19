package ua.syt0r.kanji.presentation.screen.main.screen.practice_vocab.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.filled.Eye
import io.github.composefluent.icons.regular.ArrowUpRight
import io.github.composefluent.icons.regular.Eye
import ua.syt0r.kanji.presentation.common.ui.Icon
import ua.syt0r.kanji.presentation.common.ui.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import ua.syt0r.kanji.core.app_data.data.JapaneseWord
import ua.syt0r.kanji.presentation.common.AutopaddedScrollableColumn
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.extraColorScheme
import ua.syt0r.kanji.presentation.common.ui.CenteredBoxWithSide
import ua.syt0r.kanji.presentation.common.ui.LocalOrientation
import ua.syt0r.kanji.presentation.common.ui.Orientation
import ua.syt0r.kanji.presentation.common.ui.kanji.Kanji
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.CharacterWriter
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.CharacterWriterDecorations
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.CharacterWritingProgress
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.ExpandablePracticeAnswerButtonsRow
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.ExpandableVocabPracticeAnswersRowState
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.PracticeAnswer
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.PracticeAnswerButtonsContainer
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.PracticeAnswers
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.SrsAnswerButton
import ua.syt0r.kanji.presentation.screen.main.screen.practice_letter.ui.resolveWritingPracticeAnswer
import ua.syt0r.kanji.presentation.screen.main.screen.practice_vocab.data.VocabCharacterWritingData
import ua.syt0r.kanji.presentation.screen.main.screen.practice_vocab.data.VocabReviewState

@Composable
fun VocabPracticeWritingUI(
    reviewState: VocabReviewState.Writing,
    answers: PracticeAnswers,
    answerSelected: (PracticeAnswer) -> Unit,
    onInfoClick: () -> Unit,
    onFeedbackClick: (JapaneseWord) -> Unit
) {

    AutoSwitchSelectedItemLaunchedEffect(reviewState)

    val handleAnswer = { answer: PracticeAnswer ->
        val totalMistakes = reviewState.charactersData
            .filterIsInstance<VocabCharacterWritingData.WithStrokes>()
            .map { it.writerState.progress.value }
            .filterIsInstance<CharacterWritingProgress.Completed>()
            .sumOf { it.mistakes }
        val updatedAnswer = resolveWritingPracticeAnswer(
            selected = answer,
            answers = answers,
            mistakes = totalMistakes,
            hasPeeked = reviewState.hasPeeked.value
        )
        answerSelected(updatedAnswer)
    }

    val revealAnswer = remember(reviewState) {
        derivedStateOf {
            reviewState.charactersData.filterIsInstance<VocabCharacterWritingData.WithStrokes>()
                .all { it.writerState.progress.value is CharacterWritingProgress.Completed }
        }
    }

    val showAnswerButtons = remember(reviewState) {
        derivedStateOf {
            reviewState.charactersData.filterIsInstance<VocabCharacterWritingData.WithStrokes>()
                .all { it.writerState.progress.value is CharacterWritingProgress.Completed.Idle }
        }
    }

    val updatedState = rememberUpdatedState(showAnswerButtons to answers)

    val answersRowState = remember {
        derivedStateOf {
            val (updatedShowNextButtonState, updatedAnswers) = updatedState.value
            ExpandableVocabPracticeAnswersRowState(
                answers = updatedAnswers,
                showButton = updatedShowNextButtonState.value
            )
        }
    }

    val selectedReviewState = rememberUpdatedState(reviewState.selected.value)

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        when (LocalOrientation.current) {
            Orientation.Portrait -> {
                AutopaddedScrollableColumn(
                    modifier = Modifier.fillMaxSize(),
                    bottomOverlayContent = {
                        Input(
                            state = selectedReviewState,
                            allowPeekingAtKanji = reviewState.allowPeekingAtKanji,
                            onPeek = { reviewState.hasPeeked.value = true },
                            modifier = Modifier.fillMaxWidth()
                                .padding(20.dp)
                                .wrapContentSize()
                                .widthIn(max = 400.dp)
                                .aspectRatio(1f, matchHeightConstraintsFirst = true)
                        )
                    }
                ) {

                    Progress(
                        reviewState = reviewState,
                        onInfoClick = onInfoClick,
                        revealAnswer = revealAnswer,
                        modifier = Modifier.fillMaxSize().padding(20.dp)
                    )

                }
            }

            Orientation.Landscape -> {
                Row {

                    Progress(
                        reviewState = reviewState,
                        onInfoClick = onInfoClick,
                        revealAnswer = revealAnswer,
                        modifier = Modifier.weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp)
                    )

                    Input(
                        state = selectedReviewState,
                        allowPeekingAtKanji = reviewState.allowPeekingAtKanji,
                        onPeek = { reviewState.hasPeeked.value = true },
                        modifier = Modifier.weight(1f)
                            .fillMaxHeight()
                            .padding(20.dp)
                            .wrapContentSize()
                            .widthIn(max = 400.dp)
                            .aspectRatio(1f, matchHeightConstraintsFirst = true)
                    )

                }
            }
        }

        if (reviewState.hasPeeked.value) {
            ExpandablePeekedAnswerBar(
                answers = answers,
                showButton = showAnswerButtons.value,
                onSubmit = { handleAnswer(answers.again) },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        } else {
            ExpandablePracticeAnswerButtonsRow(
                state = answersRowState,
                onClick = handleAnswer,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

    }

}

@Composable
private fun Progress(
    reviewState: VocabReviewState.Writing,
    revealAnswer: State<Boolean>,
    onInfoClick: () -> Unit,
    modifier: Modifier,
) {

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        CenteredBoxWithSide(
            modifier = Modifier,
            placeSideContentAtStart = false,
            centerContent = {
                Text(
                    text = reviewState.meaning,
                    style = MaterialTheme.typography.displaySmall,
                    textAlign = TextAlign.Center
                )
            },
            sideContent = {
                IconButton(
                    enabled = revealAnswer.value,
                    onClick = onInfoClick
                ) {
                    Icon(Icons.Regular.ArrowUpRight, null)
                }
            },
        )

        if (reviewState.showKanaReading) {
            Text(
                text = reviewState.kanaReading,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
        }

        val lazyListState = rememberLazyListState()
        AutoscrollCharacterIndicatorRowLaunchedEffect(reviewState, lazyListState)

        LazyRow(
            modifier = Modifier,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            state = lazyListState
        ) {

            items(reviewState.charactersData) {
                CharacterStateIndicator(
                    characterData = it,
                    selectedState = reviewState.selected
                )
            }

        }
    }

}

@Composable
private fun ExpandablePeekedAnswerBar(
    answers: PracticeAnswers,
    showButton: Boolean,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val offset by animateFloatAsState(
        targetValue = if (showButton) 0f else 1f,
        animationSpec = Motion.tweenSpec(
            ms = Motion.StandardDurationMs,
            easing = Motion.EmphasizedDecelerate
        ),
        label = "expandablePeekedAnswerOffset"
    )

    val keyboardModifier = if (showButton) {
        val focusRequester = remember { FocusRequester() }
        LaunchedEffect(Unit) { focusRequester.requestFocus() }
        Modifier
            .focusable()
            .focusRequester(focusRequester)
            .onKeyEvent { event ->
                if (event.type != KeyEventType.KeyUp) return@onKeyEvent false
                when (event.key) {
                    Key.One, Key.Enter, Key.Spacebar -> {
                        onSubmit()
                        true
                    }

                    else -> false
                }
            }
    } else {
        Modifier
    }

    PracticeAnswerButtonsContainer(
        modifier = modifier
            .graphicsLayer { translationY = size.height * offset }
            .then(keyboardModifier)
    ) {
        Text(
            text = resolveString { letterPractice.peekedMistakeNote },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Row(
            modifier = Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            SrsAnswerButton(
                label = resolveString { commonPractice.againButton },
                interval = answers.again.srsAnswer.card.interval,
                color = MaterialTheme.colorScheme.error,
                onClick = onSubmit
            )
        }
    }
}

@Composable
private fun Input(
    state: State<VocabCharacterWritingData>,
    allowPeekingAtKanji: Boolean,
    onPeek: () -> Unit,
    modifier: Modifier
) {

    val currentCharacter = state.value
    var isPeeking by remember(currentCharacter) { mutableStateOf(false) }

    val canPeek by remember(allowPeekingAtKanji) {
        derivedStateOf {
            val current = state.value as? VocabCharacterWritingData.WithStrokes
            allowPeekingAtKanji &&
                    current != null &&
                    current.writerState.progress.value !is CharacterWritingProgress.Completed
        }
    }

    CharacterWriterDecorations(
        modifier = modifier,
        state = remember {
            derivedStateOf {
                state.value.let { it as? VocabCharacterWritingData.WithStrokes }?.writerState
            }
        }
    ) {

        Crossfade(
            targetState = state.value,
            animationSpec = Motion.tweenSpec(ms = Motion.FastDurationMs),
            label = "vocabWritingCharacterCrossfade"
        ) {

            when (it) {
                is VocabCharacterWritingData.NoStrokes -> {}
                is VocabCharacterWritingData.WithStrokes -> CharacterWriter(
                    state = it.writerState,
                    modifier = Modifier.fillMaxSize()
                )
            }

        }

        val strokesToPeek = (state.value as? VocabCharacterWritingData.WithStrokes)
            ?.writerState?.strokes
        if (isPeeking && canPeek && strokesToPeek != null) {
            Kanji(
                strokes = strokesToPeek,
                strokeColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxSize()
            )
        }

        if (canPeek) {
            val peekContentDescription = resolveString { letterPractice.peekButton }
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .size(42.dp)
                    .semantics { contentDescription = peekContentDescription }
                    .pointerInput(currentCharacter) {
                        detectTapGestures(
                            onPress = {
                                isPeeking = true
                                onPeek()
                                try {
                                    tryAwaitRelease()
                                } finally {
                                    isPeeking = false
                                }
                            }
                        )
                    },
                shape = CircleShape,
                color = if (isPeeking) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isPeeking) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                ),
                shadowElevation = 2.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPeeking) Icons.Filled.Eye else Icons.Regular.Eye,
                        contentDescription = null,
                        tint = if (isPeeking) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

    }

}

private enum class CharacterWritingDisplayState { NoWritingData, Writing, Correct, Failed }

@Composable
private fun CharacterStateIndicator(
    characterData: VocabCharacterWritingData,
    selectedState: MutableState<VocabCharacterWritingData>
) {

    val state = when (characterData) {
        is VocabCharacterWritingData.NoStrokes -> {
            CharacterWritingDisplayState.NoWritingData
        }

        is VocabCharacterWritingData.WithStrokes -> {
            when (val status = characterData.writerState.progress.value) {
                CharacterWritingProgress.Writing -> {
                    CharacterWritingDisplayState.Writing
                }

                is CharacterWritingProgress.Completed -> {
                    if (status.isCorrect) CharacterWritingDisplayState.Correct
                    else CharacterWritingDisplayState.Failed
                }

            }
        }
    }

    val targetBorderColor = when (state) {
        CharacterWritingDisplayState.NoWritingData,
        CharacterWritingDisplayState.Writing -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)

        CharacterWritingDisplayState.Failed -> MaterialTheme.colorScheme.error
        CharacterWritingDisplayState.Correct -> MaterialTheme.extraColorScheme.success
    }
    val borderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = Motion.tweenSpec(ms = Motion.FastDurationMs),
        label = "vocabCharIndicatorBorder"
    )
    val underlineColor by animateColorAsState(
        targetValue = if (characterData == selectedState.value) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = Motion.tweenSpec(ms = Motion.FastDurationMs),
        label = "vocabCharIndicatorUnderline"
    )

    val textColor = when (state) {
        CharacterWritingDisplayState.NoWritingData -> MaterialTheme.colorScheme
            .onSurfaceVariant.copy(alpha = 0.6f)

        CharacterWritingDisplayState.Writing -> MaterialTheme.colorScheme.surfaceContainerLow
        CharacterWritingDisplayState.Correct,
        CharacterWritingDisplayState.Failed -> MaterialTheme.colorScheme.onSurface
    }

    Column(
        modifier = Modifier.width(IntrinsicSize.Max),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        Text(
            text = characterData.character,
            color = textColor,
            modifier = Modifier
                .size(42.dp)
                .clip(MaterialTheme.shapes.small)
                .clickable(
                    enabled = state != CharacterWritingDisplayState.NoWritingData
                ) { selectedState.value = characterData }
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .border(2.dp, borderColor, MaterialTheme.shapes.small)
                .wrapContentSize()
        )

        Box(
            Modifier.fillMaxWidth()
                .height(3.dp)
                .padding(horizontal = 4.dp)
                .clip(CircleShape)
                .background(underlineColor)
        )

    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@Composable
private fun AutoSwitchSelectedItemLaunchedEffect(reviewState: VocabReviewState.Writing) {
    LaunchedEffect(reviewState) {
        val completedItemIndexes = mutableSetOf<Int>()
        val selectedStateToIndexFlow = snapshotFlow {
            val selected = reviewState.selected.value
            val index = reviewState.charactersData.indexOf(selected)
            selected to index
        }

        selectedStateToIndexFlow.filter { (state, index) -> !completedItemIndexes.contains(index) }
            // Filters selected data with completed statuses only
            .flatMapLatest { (state: VocabCharacterWritingData, index: Int) ->
                if (state !is VocabCharacterWritingData.WithStrokes)
                    return@flatMapLatest flow<Int> { }

                val writingStatusFlow = snapshotFlow { state.writerState.progress.value }
                writingStatusFlow.filterIsInstance<CharacterWritingProgress.Completed>()
                    .map { index }
            }
            .onEach { index ->
                completedItemIndexes.add(index)
                delay(800)
                val nextState = reviewState.charactersData
                    .filterIsInstance<VocabCharacterWritingData.WithStrokes>()
                    .find { it.writerState.progress.value !is CharacterWritingProgress.Completed }
                    ?: return@onEach
                reviewState.selected.value = nextState
            }
            .collect()
    }
}

@Composable
fun AutoscrollCharacterIndicatorRowLaunchedEffect(
    reviewState: VocabReviewState.Writing,
    lazyListState: LazyListState
) {
    LaunchedEffect(reviewState) {
        snapshotFlow { reviewState.selected.value }
            .collectLatest {
                val index = reviewState.charactersData.indexOf(it)

                val offset = lazyListState.layoutInfo.visibleItemsInfo.firstOrNull()
                    ?.size?.times(3) ?: return@collectLatest

                val firstVisibleItemIndex = lazyListState.firstVisibleItemIndex
                if (index < firstVisibleItemIndex + 3)
                    lazyListState.animateScrollToItem(index, -offset)

                val lastVisibleItemIndex = lazyListState.layoutInfo.visibleItemsInfo.last().index
                if (index > lastVisibleItemIndex - 3)
                    lazyListState.animateScrollToItem(index, offset)
            }
    }
}
