package ua.syt0r.kanji.presentation.screen.main.screen.practice_letter.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import ua.syt0r.kanji.presentation.common.ui.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.filled.Eye
import io.github.composefluent.icons.regular.Eye
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.ui.kanji.Kanji
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.CharacterWriter
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.CharacterWriterDecorations
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.CharacterWritingProgress
import ua.syt0r.kanji.presentation.screen.main.screen.practice_letter.data.LetterPracticeReviewState

@Composable
fun LetterPracticeWritingInputSection(
    state: State<LetterPracticeReviewState.Writing>,
    modifier: Modifier = Modifier
) {

    val reviewState = state.value
    val writerState = remember { derivedStateOf { state.value.writerState.value } }
    var isPeeking by remember(reviewState) { mutableStateOf(false) }

    val canPeek by remember {
        derivedStateOf {
            val current = state.value
            val progress = current.writerState.value.progress.value
            current.layout.allowPeekingAtKanji &&
                    !current.isStudyMode.value &&
                    progress !is CharacterWritingProgress.Completed
        }
    }

    CharacterWriterDecorations(
        modifier = modifier,
        state = writerState
    ) {

        val transition = updateTransition(
            targetState = writerState.value,
            label = "Different Characters Transition"
        )

        transition.AnimatedContent(
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                ContentTransform(
                    targetContentEnter = fadeIn(),
                    initialContentExit = fadeOut()
                )
            }
        ) { currentWriterState ->

            CharacterWriter(
                state = currentWriterState,
                modifier = Modifier.fillMaxSize()
            )

        }

        if (isPeeking && canPeek) {
            Kanji(
                strokes = reviewState.itemData.strokes,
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
                    .pointerInput(reviewState) {
                        detectTapGestures(
                            onPress = {
                                isPeeking = true
                                reviewState.hasPeeked.value = true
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
