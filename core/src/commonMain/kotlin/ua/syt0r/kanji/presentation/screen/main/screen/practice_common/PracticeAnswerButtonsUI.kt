package ua.syt0r.kanji.presentation.screen.main.screen.practice_common

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ua.syt0r.kanji.core.srs.SrsAnswer
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.AppHapticType
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.LocalAppHapticFeedback
import ua.syt0r.kanji.presentation.common.theme.LocalHapticIndicationSuppressed
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.extraColorScheme
import ua.syt0r.kanji.presentation.common.theme.pressScale
import kotlin.time.Duration

data class PracticeAnswers(
    val again: PracticeAnswer,
    val hard: PracticeAnswer,
    val good: PracticeAnswer,
    val easy: PracticeAnswer
)

data class PracticeAnswer(
    val srsAnswer: SrsAnswer,
    val mistakes: Int = 0
)

@Composable
fun PracticeAnswerButtonsContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {

    Column(
        modifier = modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(bottom = Dimens.ContentPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
    ) {
        HorizontalDivider(
            thickness = Dimens.DividerThickness,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        )
        content()
    }

}

@Composable
fun PracticeAnswerButtonsRow(
    answers: PracticeAnswers,
    enableKeyboardControls: Boolean = true,
    onClick: (PracticeAnswer) -> Unit,
    modifier: Modifier = Modifier
) {

    val keyboardControlsModifier = if (enableKeyboardControls) {
        val focusRequester = remember { FocusRequester() }
        LaunchedEffect(Unit) { focusRequester.requestFocus() }

        Modifier.focusable()
            .focusRequester(focusRequester)
            .onKeyEvent { event ->
                if (event.type != KeyEventType.KeyUp) return@onKeyEvent false

                val srsCard = when (event.key) {
                    Key.One -> answers.again
                    Key.Two -> answers.hard
                    Key.Three -> answers.good
                    Key.Four -> answers.easy
                    else -> null
                }

                srsCard?.let { onClick(it); true } ?: false
            }
    } else {
        Modifier
    }

    PracticeAnswerButtonsContainer(
        modifier = modifier.then(keyboardControlsModifier)
    ) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState())
                .widthIn(min = 360.dp)
                .padding(horizontal = Dimens.ContentPadding)
                .width(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMid),
            verticalAlignment = Alignment.Top
        ) {
            SrsAnswerButton(
                label = resolveString { commonPractice.againButton },
                interval = answers.again.srsAnswer.card.interval,
                onClick = { onClick(answers.again) },
                color = MaterialTheme.colorScheme.error,
                hapticType = AppHapticType.Reject
            )
            SrsAnswerButton(
                label = resolveString { commonPractice.hardButton },
                interval = answers.hard.srsAnswer.card.interval,
                onClick = { onClick(answers.hard) },
                color = MaterialTheme.extraColorScheme.due,
                hapticType = AppHapticType.Tick
            )
            SrsAnswerButton(
                label = resolveString { commonPractice.goodButton },
                interval = answers.good.srsAnswer.card.interval,
                onClick = { onClick(answers.good) },
                color = MaterialTheme.extraColorScheme.success,
                hapticType = AppHapticType.Confirm
            )
            SrsAnswerButton(
                label = resolveString { commonPractice.easyButton },
                interval = answers.easy.srsAnswer.card.interval,
                onClick = { onClick(answers.easy) },
                color = MaterialTheme.extraColorScheme.new,
                hapticType = AppHapticType.Confirm
            )
        }
    }

}

data class ExpandableVocabPracticeAnswersRowState(
    val answers: PracticeAnswers,
    val showButton: Boolean
)

@Composable
fun ExpandablePracticeAnswerButtonsRow(
    state: State<ExpandableVocabPracticeAnswersRowState>,
    onClick: (PracticeAnswer) -> Unit,
    modifier: Modifier = Modifier,
) {

    AnimatedContent(
        targetState = state.value,
        contentKey = {},
        transitionSpec = { fadeIn(snap()) togetherWith fadeOut(snap()) },
        modifier = modifier
    ) { data ->

        val offset = animateFloatAsState(
            targetValue = if (data.showButton) 0f else 1f,
            animationSpec = Motion.tweenSpec(
                ms = Motion.StandardDurationMs,
                easing = Motion.EmphasizedDecelerate
            ),
            label = "expandableAnswerButtonsOffset"
        )

        PracticeAnswerButtonsRow(
            answers = data.answers,
            onClick = onClick,
            enableKeyboardControls = data.showButton,
            modifier = Modifier.graphicsLayer { translationY = size.height * offset.value },
        )

    }

}

@Composable
fun FlashcardPracticeAnswerButtonsRow(
    answers: PracticeAnswers,
    showAnswer: State<Boolean>,
    onRevealAnswerClick: () -> Unit,
    onAnswerClick: (PracticeAnswer) -> Unit
) {

    Box(
        modifier = Modifier.height(IntrinsicSize.Max)
    ) {

        val hiddenButton = @Composable { isVisible: Boolean ->
            val focusRequester = remember { FocusRequester() }
            LaunchedEffect(Unit) { focusRequester.requestFocus() }

            SrsWholeRowButton(
                text = resolveString { commonPractice.flashcardRevealButton },
                onClick = onRevealAnswerClick,
                modifier = Modifier
                    .graphicsLayer { if (!isVisible) alpha = 0f }
                    .focusable()
                    .focusRequester(focusRequester)
                    .onKeyEvent {
                        if (it.type == KeyEventType.KeyUp && it.key == Key.Spacebar) {
                            onRevealAnswerClick()
                            true
                        } else false
                    }
            )

        }

        val revealedButton = @Composable { isVisible: Boolean ->
            PracticeAnswerButtonsRow(
                answers = answers,
                enableKeyboardControls = isVisible,
                onClick = { if (isVisible) onAnswerClick(it) },
                modifier = Modifier.graphicsLayer { if (!isVisible) alpha = 0f }
            )
        }

        // Laying out both for static button size
        when (showAnswer.value) {
            false -> {
                revealedButton(false)
                hiddenButton(true)
            }

            true -> {
                hiddenButton(false)
                revealedButton(true)
            }
        }

    }
}

expect val SrsAnswerButtonTextBlurRadius: Float

@Composable
fun RowScope.SrsAnswerButton(
    label: String,
    interval: Duration,
    color: Color,
    onClick: () -> Unit,
    hapticType: AppHapticType = AppHapticType.Tick
) {
    val interactionSource = remember { MutableInteractionSource() }
    val haptic = LocalAppHapticFeedback.current
    Surface(
        modifier = Modifier
            .weight(1f)
            .pressScale(interactionSource, pressedScale = 0.95f),
        shape = RoundedCornerShape(Dimens.RadiusMedium),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(Dimens.DividerThickness, color.copy(alpha = 0.28f))
    ) {
        CompositionLocalProvider(LocalHapticIndicationSuppressed provides true) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = interactionSource,
                        indication = LocalIndication.current,
                        onClick = {
                            haptic.perform(hapticType)
                            onClick()
                        }
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = resolveString { commonPractice.formattedSrsInterval(interval) },
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    color = color,
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall.copy(
                        shadow = Shadow(color = color, blurRadius = SrsAnswerButtonTextBlurRadius)
                    ),
                    color = color
                )
            }
        }
    }

}

@Composable
private fun SrsWholeRowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }

    PracticeAnswerButtonsContainer(modifier = modifier) {

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentWidth()
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .padding(horizontal = Dimens.ContentPadding)
                .pressScale(interactionSource, pressedScale = 0.97f),
            shape = RoundedCornerShape(Dimens.RadiusCard),
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = interactionSource,
                        indication = LocalIndication.current,
                        onClick = onClick
                    )
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            )
        }

    }

}
