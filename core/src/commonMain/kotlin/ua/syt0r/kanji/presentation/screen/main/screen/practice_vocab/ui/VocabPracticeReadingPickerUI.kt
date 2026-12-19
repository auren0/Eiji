package ua.syt0r.kanji.presentation.screen.main.screen.practice_vocab.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowUpRight
import ua.syt0r.kanji.presentation.common.ui.Button
import androidx.compose.material3.ButtonDefaults
import ua.syt0r.kanji.presentation.common.ui.Icon
import ua.syt0r.kanji.presentation.common.ui.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ua.syt0r.kanji.core.app_data.data.JapaneseWord
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.extraColorScheme
import ua.syt0r.kanji.presentation.common.theme.pressScale
import ua.syt0r.kanji.presentation.common.ui.CenteredBoxWithSide
import ua.syt0r.kanji.presentation.common.ui.EijiCard
import ua.syt0r.kanji.presentation.common.ui.FuriganaText
import ua.syt0r.kanji.presentation.common.ui.LocalOrientation
import ua.syt0r.kanji.presentation.common.ui.Orientation
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.ExpandablePracticeAnswerButtonsRow
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.ExpandableVocabPracticeAnswersRowState
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.PracticeAnswer
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.PracticeAnswers
import ua.syt0r.kanji.presentation.screen.main.screen.practice_vocab.data.SelectedReadingAnswer
import ua.syt0r.kanji.presentation.screen.main.screen.practice_vocab.data.VocabReviewState

@Composable
fun VocabPracticeReadingPickerUI(
    reviewState: VocabReviewState.Reading,
    answers: PracticeAnswers,
    onInfoClick: () -> Unit,
    onAnswerSelected: (String) -> Unit,
    onNextClick: (PracticeAnswer) -> Unit,
    onFeedbackClick: (JapaneseWord) -> Unit
) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
    ) {

        val selectedAnswer by reviewState.selectedAnswer

        EijiCard(
            modifier = Modifier
                .widthIn(max = Dimens.CompactContentWidth)
                .fillMaxWidth()
                .padding(horizontal = Dimens.ContentPadding, vertical = Dimens.SpacingBig)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.ContentPadding, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
            ) {
                FuriganaText(
                    furiganaString = reviewState.displayReading.value,
                    textStyle = MaterialTheme.typography.displayLarge,
                    annotationTextStyle = MaterialTheme.typography.bodyLarge,
                )

                if (selectedAnswer != null || reviewState.showMeaning) {
                    CenteredBoxWithSide(
                        modifier = Modifier.widthIn(max = 400.dp),
                        placeSideContentAtStart = false,
                        centerContent = {
                            Text(
                                text = reviewState.meaning,
                                style = MaterialTheme.typography.displaySmall,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        sideContent = {
                            IconButton(
                                enabled = selectedAnswer != null,
                                onClick = onInfoClick
                            ) {
                                Icon(Icons.Regular.ArrowUpRight, null)
                            }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        val maxItemsInEachRow = when (LocalOrientation.current) {
            Orientation.Portrait -> 2
            Orientation.Landscape -> 4
        }
        val answerRows = reviewState.answers.chunked(maxItemsInEachRow)

        Column(
            modifier = Modifier
                .widthIn(max = Dimens.CompactContentWidth)
                .fillMaxWidth()
                .padding(horizontal = Dimens.ContentPadding, vertical = Dimens.SpacingBig),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
        ) {
            answerRows.forEach { rowAnswers ->

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
                ) {

                    rowAnswers.forEach { answer ->
                        ReadingAnswerButton(
                            answer = answer,
                            selectedAnswer = selectedAnswer,
                            enabled = selectedAnswer == null,
                            onClick = { onAnswerSelected(answer) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    val missingSpots = maxItemsInEachRow - rowAnswers.size
                    if (missingSpots != 0)
                        Spacer(Modifier.weight(missingSpots.toFloat()))

                }

            }
        }

        val updatedState = rememberUpdatedState(reviewState to answers)

        ExpandablePracticeAnswerButtonsRow(
            state = remember {
                derivedStateOf {
                    val (state, updatedAnswers) = updatedState.value
                    ExpandableVocabPracticeAnswersRowState(
                        answers = updatedAnswers,
                        showButton = state.selectedAnswer.value != null
                    )
                }
            },
            onClick = {
                val updatedAnswer = it.copy(
                    mistakes = if (selectedAnswer!!.isCorrect) 0 else 1
                )
                onNextClick(updatedAnswer)
            },
            modifier = Modifier.width(IntrinsicSize.Max)
        )
    }
}


@Composable
private fun ReadingAnswerButton(
    answer: String,
    selectedAnswer: SelectedReadingAnswer?,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val (targetTextColor, targetContainerColor, targetBorderColor) = MaterialTheme.run {
        when {
            answer == selectedAnswer?.correct -> {
                Triple(colorScheme.surface, extraColorScheme.success, extraColorScheme.success)
            }

            answer == selectedAnswer?.selected && !selectedAnswer.isCorrect -> {
                Triple(colorScheme.surface, colorScheme.error, colorScheme.error)
            }

            else -> {
                Triple(
                    colorScheme.onSurface,
                    colorScheme.surfaceContainerLow,
                    colorScheme.outlineVariant.copy(alpha = 0.65f)
                )
            }
        }
    }

    val textColor by animateColorAsState(
        targetValue = targetTextColor,
        animationSpec = Motion.tweenSpec(ms = Motion.FastDurationMs),
        label = "readingAnswerText"
    )
    val containerColor by animateColorAsState(
        targetValue = targetContainerColor,
        animationSpec = Motion.tweenSpec(ms = Motion.FastDurationMs),
        label = "readingAnswerBg"
    )
    val borderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = Motion.tweenSpec(ms = Motion.FastDurationMs),
        label = "readingAnswerBorder"
    )
    val interactionSource = remember { MutableInteractionSource() }

    Button(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(Dimens.RadiusMedium),
        border = BorderStroke(Dimens.DividerThickness, borderColor),
        colors = ButtonDefaults.buttonColors(
            contentColor = textColor,
            disabledContentColor = textColor,
            containerColor = containerColor,
            disabledContainerColor = containerColor
        ),
        enabled = enabled,
        modifier = modifier.pressScale(interactionSource, pressedScale = 0.96f)
    ) {
        Text(
            text = answer,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(vertical = 4.dp)
        )
    }
}
