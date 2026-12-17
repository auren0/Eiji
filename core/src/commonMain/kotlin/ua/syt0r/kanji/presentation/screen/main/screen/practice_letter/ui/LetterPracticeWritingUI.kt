package ua.syt0r.kanji.presentation.screen.main.screen.practice_letter.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable as foundationClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ChevronRight
import androidx.compose.material.BottomSheetValue
import androidx.compose.material.rememberBottomSheetScaffoldState
import androidx.compose.material.rememberBottomSheetState
import ua.syt0r.kanji.presentation.common.ui.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import ua.syt0r.kanji.core.app_data.data.JapaneseWord
import ua.syt0r.kanji.core.app_data.data.formattedVocabDefinition
import ua.syt0r.kanji.core.app_data.data.withEncodedText
import ua.syt0r.kanji.core.japanese.KanaReading
import ua.syt0r.kanji.presentation.common.AppListItemDefaults
import ua.syt0r.kanji.presentation.common.FuriganaWordHeadline
import ua.syt0r.kanji.presentation.common.MultiplatformBackHandler
import ua.syt0r.kanji.presentation.common.clickable
import ua.syt0r.kanji.presentation.common.copyCentered
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.trackItemPosition
import ua.syt0r.kanji.presentation.common.ui.FuriganaText
import ua.syt0r.kanji.presentation.common.ui.LocalOrientation
import ua.syt0r.kanji.presentation.common.theme.LocalReducedMotion
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.pressScale
import ua.syt0r.kanji.presentation.common.ui.Material3BottomSheetScaffold
import ua.syt0r.kanji.presentation.common.ui.Orientation
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.CharacterWritingProgress
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.PracticeAnswer
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.PracticeAnswerButtonsContainer
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.PracticeAnswerButtonsRow
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.PracticeAnswers
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.SrsAnswerButton
import ua.syt0r.kanji.presentation.screen.main.screen.practice_letter.data.LetterPracticeExampleWord
import ua.syt0r.kanji.presentation.screen.main.screen.practice_letter.data.LetterPracticeLayoutConfiguration
import ua.syt0r.kanji.presentation.screen.main.screen.practice_letter.data.LetterPracticeReviewState

@Composable
fun LetterPracticeWritingUI(
    layoutConfiguration: LetterPracticeLayoutConfiguration.WritingLayoutConfiguration,
    reviewState: LetterPracticeReviewState.Writing,
    onNextClick: (PracticeAnswer) -> Unit,
    speakKana: (KanaReading) -> Unit,
    onWordClick: (JapaneseWord) -> Unit
) {

    val reviewState = rememberUpdatedState(reviewState)

    val infoSectionState = reviewState.asInfoSectionState(layoutConfiguration)
    val wordsBottomSheetState = reviewState.asWordsBottomSheetState()

    val bottomSheetAnimationSpec = Motion.tweenSpec<Float>(
        ms = Motion.ScreenTransitionMs,
        easing = Motion.EmphasizedDecelerate
    )
    val scaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = rememberBottomSheetState(
            initialValue = BottomSheetValue.Collapsed,
            animationSpec = bottomSheetAnimationSpec
        )
    )
    val coroutineScope = rememberCoroutineScope()

    if (scaffoldState.bottomSheetState.isExpanded) {
        MultiplatformBackHandler {
            coroutineScope.launch { scaffoldState.bottomSheetState.collapse() }
        }
    }

    val expressionSectionCoordinates = remember { MutableSharedFlow<LayoutCoordinates?>(1) }
    val bottomSheetScaffoldCoordinates = remember { MutableSharedFlow<LayoutCoordinates?>(1) }

    val onExpressionSectionCoordinatesUpdate: (LayoutCoordinates?) -> Unit = {
        coroutineScope.launch { expressionSectionCoordinates.emit(it) }
    }
    val onBottomSheetScaffoldCoordinatesUpdate: (LayoutCoordinates) -> Unit = {
        coroutineScope.launch { bottomSheetScaffoldCoordinates.emit(it) }
    }

    val bottomSheetHeight = letterPracticeWritingWordsBottomSheetHeight(
        scaffoldCoordinates = bottomSheetScaffoldCoordinates,
        expressionSectionCoordinates = expressionSectionCoordinates
    )

    val openBottomSheet: () -> Unit = {
        coroutineScope.launch { scaffoldState.bottomSheetState.expand() }
    }

    val hideBottomSheet: () -> Unit = {
        coroutineScope.launch { scaffoldState.bottomSheetState.collapse() }
    }

    val answersSection: @Composable BoxScope.() -> Unit = {
        AnswerButtons(
            letterWritingButtonsState = reviewState.toAnswerButtonsState(),
            studyCompleted = { reviewState.value.isStudyMode.value = false },
            answerSelected = onNextClick,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (LocalOrientation.current == Orientation.Portrait) {

        Material3BottomSheetScaffold(
            scaffoldState = scaffoldState,
            sheetContent = {
                LetterPracticeWritingWordsBottomSheet(
                    state = wordsBottomSheetState,
                    sheetContentHeight = bottomSheetHeight,
                    hideSheet = hideBottomSheet,
                    onWordClick = onWordClick
                )
            },
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned(onBottomSheetScaffoldCoordinatesUpdate)
        ) {

            val infoSectionBottomPadding = remember { mutableStateOf(0.dp) }

            LetterPracticeWritingInfoSection(
                state = infoSectionState,
                onExpressionsClick = openBottomSheet,
                onExpressionSectionCoordinatesUpdate = onExpressionSectionCoordinatesUpdate,
                speakKana = speakKana,
                extraBottomPaddingState = infoSectionBottomPadding,
                modifier = Modifier.fillMaxSize(),
            )

            LetterPracticeWritingInputSection(
                state = reviewState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .trackItemPosition {
                        infoSectionBottomPadding.value = it.heightFromScreenBottom
                    }
                    .sizeIn(maxWidth = 400.dp)
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 20.dp)
                    .aspectRatio(1f, matchHeightConstraintsFirst = true)
            )

            answersSection()

        }

    } else {

        val infoSection: @Composable RowScope.() -> Unit = {
            Material3BottomSheetScaffold(
                scaffoldState = scaffoldState,
                sheetContent = {
                    LetterPracticeWritingWordsBottomSheet(
                        state = wordsBottomSheetState,
                        sheetContentHeight = bottomSheetHeight,
                        hideSheet = hideBottomSheet,
                        onWordClick = onWordClick
                    )
                },
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f)
                    .onGloballyPositioned(onBottomSheetScaffoldCoordinatesUpdate)
            ) {
                LetterPracticeWritingInfoSection(
                    state = infoSectionState,
                    onExpressionsClick = openBottomSheet,
                    onExpressionSectionCoordinatesUpdate = onExpressionSectionCoordinatesUpdate,
                    speakKana = speakKana,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        val inputSection: @Composable RowScope.() -> Unit = {
            LetterPracticeWritingInputSection(
                state = reviewState,
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f)
                    .wrapContentSize()
                    .sizeIn(maxWidth = 400.dp)
                    .aspectRatio(1f)
                    .padding(20.dp)
            )
        }

        val (firstSection, secondSection) = when (layoutConfiguration.leftHandedMode) {
            true -> inputSection to infoSection
            false -> infoSection to inputSection
        }

        Box {

            Row(
                modifier = Modifier.fillMaxSize()
            ) {

                firstSection()

                secondSection()

            }

            answersSection()

        }

    }

}


private sealed interface LetterWritingButtonsState {
    object Hidden : LetterWritingButtonsState
    object StudyButtons : LetterWritingButtonsState
    data class DefaultButtons(
        val answers: PracticeAnswers,
        val mistakes: Int,
        val hasPeeked: Boolean
    ) : LetterWritingButtonsState
}

internal fun resolveWritingPracticeAnswer(
    selected: PracticeAnswer,
    answers: PracticeAnswers,
    mistakes: Int,
    hasPeeked: Boolean
): PracticeAnswer {
    return if (hasPeeked) {
        answers.again.copy(mistakes = maxOf(mistakes, 1))
    } else {
        selected.copy(mistakes = mistakes)
    }
}

@Composable
private fun State<LetterPracticeReviewState.Writing>.toAnswerButtonsState(): State<LetterWritingButtonsState> =
    remember {
        derivedStateOf {
            val currentState = value
            val writerState = currentState.writerState.value
            val progress = writerState.progress.value

            when {
                progress is CharacterWritingProgress.Completed.Idle -> {
                    if (currentState.isStudyMode.value) LetterWritingButtonsState.StudyButtons
                    else {
                        val hasPeeked = currentState.hasPeeked.value
                        LetterWritingButtonsState.DefaultButtons(
                            answers = currentState.answers,
                            mistakes = if (hasPeeked) maxOf(progress.mistakes, 1) else progress.mistakes,
                            hasPeeked = hasPeeked
                        )
                    }
                }

                else -> LetterWritingButtonsState.Hidden
            }
        }
    }


@Composable
private fun AnswerButtons(
    letterWritingButtonsState: State<LetterWritingButtonsState>,
    studyCompleted: () -> Unit,
    answerSelected: (PracticeAnswer) -> Unit,
    modifier: Modifier
) {

    val reducedMotion = LocalReducedMotion.current
    val buttonsTransition = updateTransition(letterWritingButtonsState.value, label = "LetterWritingAnswerButtons")
    buttonsTransition.AnimatedContent(
        transitionSpec = {
            if (reducedMotion) {
                Motion.fadeTransition(reducedMotion = true)
            } else {
                (slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Up,
                    animationSpec = Motion.tweenSpec(Motion.StandardDurationMs, Motion.EmphasizedDecelerate, false)
                ) + fadeIn(Motion.tweenSpec(Motion.StandardDurationMs, reducedMotion = false))) togetherWith
                    (slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Down,
                        animationSpec = Motion.tweenSpec(Motion.FastDurationMs, reducedMotion = false)
                    ) + fadeOut(Motion.tweenSpec(Motion.FastDurationMs, reducedMotion = false)))
            }
        },
        contentKey = { it !is LetterWritingButtonsState.Hidden },
        modifier = modifier
    ) { writingButtonsState ->

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {

            when (writingButtonsState) {
                LetterWritingButtonsState.Hidden -> {

                }

                LetterWritingButtonsState.StudyButtons -> {
                    val studyInteraction = remember { MutableInteractionSource() }
                    PracticeAnswerButtonsContainer {
                        Surface(
                            modifier = Modifier
                                .widthIn(max = 420.dp)
                                .fillMaxWidth()
                                .padding(horizontal = Dimens.ContentPadding)
                                .pressScale(studyInteraction, pressedScale = 0.97f),
                            shape = RoundedCornerShape(Dimens.RadiusCard),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .foundationClickable(
                                        interactionSource = studyInteraction,
                                        indication = LocalIndication.current,
                                        onClick = studyCompleted
                                    )
                                    .padding(horizontal = Dimens.CardPadding, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
                            ) {
                                Spacer(Modifier.weight(1f))
                                Text(
                                    text = resolveString { letterPractice.studyFinishedButton },
                                    style = MaterialTheme.typography.titleMedium.copyCentered(),
                                    textAlign = TextAlign.Center
                                )
                                Icon(
                                    imageVector = Icons.Regular.ChevronRight,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(24.dp, 24.dp)
                                        .wrapContentSize(Alignment.CenterStart)
                                )
                            }
                        }
                    }
                }

                is LetterWritingButtonsState.DefaultButtons -> {
                    if (writingButtonsState.hasPeeked) {
                        val focusRequester = remember { FocusRequester() }
                        LaunchedEffect(Unit) { focusRequester.requestFocus() }
                        val submitPeekedMistake = {
                            answerSelected(
                                resolveWritingPracticeAnswer(
                                    selected = writingButtonsState.answers.again,
                                    answers = writingButtonsState.answers,
                                    mistakes = writingButtonsState.mistakes,
                                    hasPeeked = true
                                )
                            )
                        }
                        PracticeAnswerButtonsContainer(
                            modifier = Modifier
                                .focusable()
                                .focusRequester(focusRequester)
                                .onKeyEvent { event ->
                                    if (event.type != KeyEventType.KeyUp) return@onKeyEvent false
                                    when (event.key) {
                                        Key.One, Key.Enter, Key.Spacebar -> {
                                            submitPeekedMistake()
                                            true
                                        }
                                        else -> false
                                    }
                                }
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
                                    interval = writingButtonsState.answers.again.srsAnswer.card.interval,
                                    color = MaterialTheme.colorScheme.error,
                                    onClick = submitPeekedMistake
                                )
                            }
                        }
                    } else {
                        PracticeAnswerButtonsRow(
                            answers = writingButtonsState.answers,
                            onClick = {
                                val updatedAnswer = resolveWritingPracticeAnswer(
                                    selected = it,
                                    answers = writingButtonsState.answers,
                                    mistakes = writingButtonsState.mistakes,
                                    hasPeeked = false
                                )
                                answerSelected(updatedAnswer)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WritingPracticeVocabHeadline(
    word: LetterPracticeExampleWord,
    reveal: Boolean,
    letter: String
) {
    when {
        word.romaji != null -> {
            Text(formattedVocabDefinition(word.romaji, word.word.combinedGlossary()))
        }

        reveal -> {
            FuriganaWordHeadline(
                reading = word.word.reading,
                glossary = word.word.combinedGlossary()
            )
        }

        else -> {
            val text = formattedVocabDefinition(word.word.reading, word.word.combinedGlossary())
                .withEncodedText(letter)
            FuriganaText(text)
        }
    }
}
