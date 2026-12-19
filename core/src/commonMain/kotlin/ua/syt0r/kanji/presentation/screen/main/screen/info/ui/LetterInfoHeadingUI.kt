package ua.syt0r.kanji.presentation.screen.main.screen.info.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.Checkmark
import io.github.composefluent.icons.regular.Copy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import ua.syt0r.kanji.presentation.common.ui.Icon
import ua.syt0r.kanji.presentation.common.ui.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filter
import ua.syt0r.kanji.presentation.common.resolveString
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.LocalReducedMotion
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.extraColorScheme
import ua.syt0r.kanji.presentation.common.ui.EijiCard
import ua.syt0r.kanji.presentation.common.ui.kanji.AnimatedKanji
import ua.syt0r.kanji.presentation.common.ui.kanji.KanjiBackground
import ua.syt0r.kanji.presentation.common.ui.kanji.KanjiReadingsContainer
import ua.syt0r.kanji.presentation.screen.main.screen.info.LetterInfoData

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LetterInfoKanaHeading(data: LetterInfoData.Kana) {

    EijiCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.ContentPadding, vertical = Dimens.SpacingMid)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.CardPadding),
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingLarge)
        ) {

            AnimatableCharacter(data.strokes)

            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                val readings = data.reading.let {
                    if (it.alternative != null) listOf(it.nihonShiki) + it.alternative
                    else listOf(it.nihonShiki)
                }

                val messages = listOf(
                    data.kanaSystem.resolveString(),
                    resolveString { info.romajiMessage(readings) }
                )

                Text(
                    text = messages.joinToString("\n"),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium
                )

                CopyButton(data.character)

            }

        }
    }

}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LetterInfoKanjiHeading(data: LetterInfoData.Kanji) {

    EijiCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.ContentPadding, vertical = Dimens.SpacingMid)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.CardPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
        ) {

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.End)
            ) {

                AnimatableCharacter(strokes = data.strokes)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {

                    val messages = listOfNotNull(
                        data.grade?.let { resolveString { info.gradeMessage(it) } },
                        data.jlptLevel?.let { resolveString { info.jlptMessage(it) } },
                        data.frequency?.let { resolveString { info.frequencyMessage(it) } }
                    )

                    if (messages.isNotEmpty()) {
                        Text(
                            text = messages.joinToString("\n"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                }

                CopyButton(data.character)

            }

            if (data.meanings.isNotEmpty()) {
                Text(
                    text = data.meanings.joinToString(),
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            KanjiReadingsContainer(
                on = data.on,
                kun = data.kun,
                modifier = Modifier.fillMaxWidth()
            )

        }
    }

}

@Composable
private fun AnimatableCharacter(strokes: List<Path>) {

    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        EijiCard(
            modifier = Modifier.size(120.dp),
            containerColor = MaterialTheme.colorScheme.surface
        ) {

            Box(modifier = Modifier.fillMaxSize()) {

                KanjiBackground(Modifier.fillMaxSize())

                AnimatedKanji(
                    strokes = strokes,
                    modifier = Modifier.fillMaxSize()
                )

            }

        }

        Text(
            text = resolveString { info.strokesMessage(strokes.size) },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(top = 6.dp)
                .align(Alignment.CenterHorizontally)
        )

    }

}

private const val CopyAnimationDuration = 800L

@Composable
private fun CopyButton(
    copyData: String,
    modifier: Modifier = Modifier
) {

    val clipboardManager = LocalClipboardManager.current
    var copying by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        snapshotFlow { copying }
            .filter { it }
            .collect {
                delay(CopyAnimationDuration)
                copying = false
            }
    }

    IconButton(
        onClick = {
            clipboardManager.setText(AnnotatedString(copyData))
            copying = true
        },
        modifier = modifier
    ) {
        val reducedMotion = LocalReducedMotion.current
        AnimatedContent(
            targetState = copying,
            transitionSpec = {
                if (reducedMotion) {
                    Motion.fadeTransition(reducedMotion = true)
                } else {
                    (fadeIn(Motion.tweenSpec(Motion.FastDurationMs, reducedMotion = false)) +
                        scaleIn(Motion.tweenSpec(Motion.FastDurationMs, Motion.EmphasizedDecelerate, false))) togetherWith
                        (fadeOut(Motion.tweenSpec(Motion.FastDurationMs, reducedMotion = false)) +
                            scaleOut(Motion.tweenSpec(Motion.FastDurationMs, reducedMotion = false)))
                }
            },
            label = "CopyButtonIcon"
        ) {
            if (it) Icon(
                imageVector = Icons.Regular.Checkmark,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .background(MaterialTheme.extraColorScheme.success, CircleShape)
                    .size(24.dp)
                    .padding(2.dp)
            )
            else Icon(Icons.Regular.Copy, null)
        }
    }

}
