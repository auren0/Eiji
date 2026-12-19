package ua.syt0r.kanji.presentation.screen.main.screen.practice_vocab.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.selection.SelectionContainer
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowUpRight
import ua.syt0r.kanji.presentation.common.ui.Icon
import androidx.compose.material3.HorizontalDivider
import ua.syt0r.kanji.presentation.common.ui.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ua.syt0r.kanji.core.app_data.data.FuriganaString
import ua.syt0r.kanji.presentation.common.AutopaddedScrollableColumn
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.LocalReducedMotion
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.ui.CenteredBoxWithSide
import ua.syt0r.kanji.presentation.common.ui.EijiCard
import ua.syt0r.kanji.presentation.common.ui.FuriganaText
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.FlashcardPracticeAnswerButtonsRow
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.PracticeAnswer
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.PracticeAnswers
import ua.syt0r.kanji.presentation.screen.main.screen.practice_vocab.data.VocabReviewState

@Composable
fun VocabPracticeFlashcardUI(
    reviewState: VocabReviewState.Flashcard,
    answers: PracticeAnswers,
    onRevealAnswerClick: () -> Unit,
    onNextClick: (PracticeAnswer) -> Unit,
    onInfoClick: () -> Unit
) {

    AutopaddedScrollableColumn(
        modifier = Modifier.fillMaxSize(),
        bottomOverlayContent = {
            FlashcardPracticeAnswerButtonsRow(
                answers = answers,
                showAnswer = reviewState.showAnswer,
                onRevealAnswerClick = onRevealAnswerClick,
                onAnswerClick = onNextClick
            )
        }
    ) {

        val meaningUI = @Composable {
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
                        enabled = reviewState.showAnswer.value,
                        onClick = onInfoClick
                    ) {
                        Icon(Icons.Regular.ArrowUpRight, null)
                    }
                }
            )
        }

        val wordUI = @Composable { furigana: FuriganaString ->
            FuriganaText(
                furiganaString = furigana,
                textStyle = MaterialTheme.typography.displayLarge,
                annotationTextStyle = MaterialTheme.typography.bodyLarge
            )
        }

        val reducedMotion = LocalReducedMotion.current
        val sentenceUI = @Composable { showTranslation: Boolean ->
            reviewState.exampleSentence?.let {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = Dimens.SpacingMid),
                    thickness = Dimens.DividerThickness,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                )
                SelectionContainer {
                    if (showTranslation) {
                        FuriganaText(
                            it.furigana,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Center),
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Text(
                            text = it.text,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                if (showTranslation) {
                    Spacer(Modifier.height(Dimens.SpacingSmall))
                    SelectionContainer {
                        Text(
                            text = it.translation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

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

                if (reviewState.showMeaningInFront) {

                    meaningUI()

                    AnimatedVisibility(
                        visible = reviewState.showAnswer.value,
                        enter = expandVertically(Motion.tweenSpec(Motion.StandardDurationMs, Motion.EmphasizedDecelerate, reducedMotion)) +
                            fadeIn(Motion.tweenSpec(Motion.StandardDurationMs, reducedMotion = reducedMotion)),
                        exit = shrinkVertically(Motion.tweenSpec(Motion.FastDurationMs, reducedMotion = reducedMotion)) +
                            fadeOut(Motion.tweenSpec(Motion.FastDurationMs, reducedMotion = reducedMotion))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
                        ) {
                            wordUI(reviewState.reading)
                            sentenceUI(true)
                        }
                    }

                } else {

                    val text = reviewState.run { if (showAnswer.value) reading else noFuriganaReading }
                    wordUI(text)

                    AnimatedVisibility(
                        visible = reviewState.showAnswer.value,
                        enter = expandVertically(Motion.tweenSpec(Motion.StandardDurationMs, Motion.EmphasizedDecelerate, reducedMotion)) +
                            fadeIn(Motion.tweenSpec(Motion.StandardDurationMs, reducedMotion = reducedMotion)),
                        exit = shrinkVertically(Motion.tweenSpec(Motion.FastDurationMs, reducedMotion = reducedMotion)) +
                            fadeOut(Motion.tweenSpec(Motion.FastDurationMs, reducedMotion = reducedMotion))
                    ) {
                        meaningUI()
                    }

                    sentenceUI(reviewState.showAnswer.value)

                }

            }
        }

    }

}
