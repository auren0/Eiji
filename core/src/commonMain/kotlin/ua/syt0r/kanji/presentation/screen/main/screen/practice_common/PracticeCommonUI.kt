package ua.syt0r.kanji.presentation.screen.main.screen.practice_common

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowLeft
import io.github.composefluent.icons.regular.ChevronRight
import io.github.composefluent.icons.filled.CaretDown
import io.github.composefluent.icons.regular.DataTrending
import io.github.composefluent.icons.regular.ChevronDown
import io.github.composefluent.icons.regular.ChevronUp
import ua.syt0r.kanji.presentation.common.ui.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import ua.syt0r.kanji.presentation.common.ui.Icon
import ua.syt0r.kanji.presentation.common.ui.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import ua.syt0r.kanji.presentation.common.ui.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import ua.syt0r.kanji.presentation.common.ui.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import ua.syt0r.kanji.Res
import ua.syt0r.kanji.core.user_data.preferences.PreferencesNewCardsOrder
import ua.syt0r.kanji.practice_new_cards_config_first
import ua.syt0r.kanji.practice_new_cards_config_last
import ua.syt0r.kanji.practice_new_cards_config_mixed
import ua.syt0r.kanji.practice_new_cards_config_subtitle
import ua.syt0r.kanji.practice_new_cards_config_title
import ua.syt0r.kanji.practice_summary_button
import ua.syt0r.kanji.practice_summary_empty
import ua.syt0r.kanji.practice_summary_header_reviews
import ua.syt0r.kanji.practice_summary_header_time
import ua.syt0r.kanji.practice_summary_item_insights
import ua.syt0r.kanji.presentation.common.AppDropdownMenu
import ua.syt0r.kanji.presentation.common.AppDropdownMenuItem
import ua.syt0r.kanji.presentation.common.AppListItem
import ua.syt0r.kanji.presentation.common.AppListItemDefaults
import ua.syt0r.kanji.presentation.common.MultiplatformDialog
import ua.syt0r.kanji.presentation.common.resources.string.StringResolveScope
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.LocalReducedMotion
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.extraColorScheme
import ua.syt0r.kanji.presentation.common.theme.pressScale
import ua.syt0r.kanji.presentation.common.theme.snapToBiggerContainerCrossfadeTransitionSpec
import ua.syt0r.kanji.presentation.common.ui.EijiCard
import ua.syt0r.kanji.presentation.common.ui.EijiTextField
import kotlin.math.roundToInt
import kotlin.time.Duration

interface PracticeConfigurationCard

sealed interface PracticeToolbarState {

    object Idle : PracticeToolbarState

    object Configuration : PracticeToolbarState

    data class Review(
        val practiceQueueProgress: PracticeQueueProgress
    ) : PracticeToolbarState

}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeToolbar(
    state: State<PracticeToolbarState>,
    onUpButtonClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        TopAppBar(
            navigationIcon = {
                IconButton(onClick = onUpButtonClick) {
                    Icon(Icons.Regular.ArrowLeft, null)
                }
            },
            title = {
                AnimatedContent(
                    targetState = state.value,
                    transitionSpec = snapToBiggerContainerCrossfadeTransitionSpec(),
                    label = "PracticeToolbarTitle"
                ) {
                    when (it) {
                        PracticeToolbarState.Configuration -> {
                            Text(
                                text = resolveString { commonPractice.configurationTitle }
                            )
                        }

                        else -> {}
                    }
                }
            },
            actions = {
                AnimatedContent(
                    targetState = state.value,
                    transitionSpec = snapToBiggerContainerCrossfadeTransitionSpec(),
                    contentKey = { it is PracticeToolbarState.Review },
                    label = "PracticeToolbarActions"
                ) {
                    when (it) {
                        is PracticeToolbarState.Review -> {
                            val progress = it.practiceQueueProgress
                            PracticeProgressCounter(
                                pending = progress.pending,
                                repeat = progress.repeats,
                                completed = progress.completed
                            )
                        }

                        else -> {}
                    }
                }
            }
        )

        val reviewState = state.value as? PracticeToolbarState.Review
        if (reviewState != null) {
            val total = (reviewState.practiceQueueProgress.pending +
                reviewState.practiceQueueProgress.repeats +
                reviewState.practiceQueueProgress.completed).coerceAtLeast(1)
            val targetProgress = (reviewState.practiceQueueProgress.completed.toFloat() / total.toFloat())
                .coerceIn(0f, 1f)
            val animatedProgress by animateFloatAsState(
                targetValue = targetProgress,
                animationSpec = Motion.tweenSpec(
                    ms = Motion.ProgressDurationMs,
                    easing = Motion.EmphasizedDecelerate
                ),
                label = "practiceSessionProgress"
            )
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier.fillMaxWidth().height(3.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )
        }
    }
}

@Composable
fun PracticeProgressCounter(pending: Int, repeat: Int, completed: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentSize(align = Alignment.CenterEnd),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ToolbarCountItem(
            count = pending,
            color = MaterialTheme.extraColorScheme.pending
        )

        ToolbarCountItem(
            count = repeat,
            color = MaterialTheme.extraColorScheme.due
        )

        ToolbarCountItem(
            count = completed,
            color = MaterialTheme.extraColorScheme.success
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ToolbarCountItem(count: Int, color: Color) {
    CompositionLocalProvider(
        LocalRippleConfiguration provides RippleConfiguration(color)
    ) {
        TextButton(onClick = {}) {
            Box(
                modifier = Modifier
                    .alignBy { it.measuredHeight }
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = count.toString(),
                color = color,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.alignByBaseline()
            )
        }
    }
}


@Composable
fun PracticeConfigurationContainer(
    onClick: () -> Unit,
    practiceTypeMessage: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val startInteraction = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .wrapContentSize()
            .widthIn(max = Dimens.CompactContentWidth)
            .fillMaxWidth()
            .padding(horizontal = Dimens.ContentPadding)
            .padding(bottom = Dimens.ContentPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
    ) {

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
        ) {

            Text(
                text = practiceTypeMessage,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Start,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, top = Dimens.SpacingSmall)
            )

            EijiCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = Dimens.SpacingMid),
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
                ) {
                    content()
                }
            }

        }

        Button(
            onClick = onClick,
            interactionSource = startInteraction,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .pressScale(startInteraction, pressedScale = 0.98f),
            shape = RoundedCornerShape(Dimens.RadiusMedium)
        ) {
            Text(
                text = resolveString { commonPractice.configurationCompleteButton },
                style = MaterialTheme.typography.titleSmall
            )
        }

    }

}

class PracticeConfigurationCardsSelectorState(
    val cardsCount: Int,
    val shuffle: MutableState<Boolean>,
    val newCardsOrder: MutableState<PreferencesNewCardsOrder>
) {
    val range = 1f..cardsCount.toFloat()
    val selectedCountFloatState = mutableStateOf(cardsCount.toFloat())
    val selectedCountIntState = derivedStateOf { selectedCountFloatState.value.roundToInt() }
    val selectedCountTextState = mutableStateOf(selectedCountIntState.value.toString())
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeConfigurationItemsSelector(
    state: PracticeConfigurationCardsSelectorState
) {

    Row(
        modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = resolveString { commonPractice.configurationSelectedItemsLabel },
            style = MaterialTheme.typography.titleMedium
        )

        EijiTextField(
            value = state.selectedCountTextState.value,
            onValueChange = { textValue ->
                state.selectedCountTextState.value = textValue
                textValue.toIntOrNull()?.toFloat()
                    ?.coerceIn(state.range)
                    ?.also { state.selectedCountFloatState.value = it }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.widthIn(min = 80.dp, max = 120.dp)
        )

    }

    Row(
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        Text(text = 1.toString())

        val colors = SliderDefaults.colors(
            activeTrackColor = MaterialTheme.colorScheme.surfaceVariant,
            inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
            activeTickColor = MaterialTheme.colorScheme.primary,
            inactiveTickColor = MaterialTheme.colorScheme.primary
        )

        Slider(
            value = state.selectedCountFloatState.value,
            onValueChange = {
                state.selectedCountFloatState.value = it
                state.selectedCountTextState.value = it.roundToInt().toString()
            },
            valueRange = state.range,
            modifier = Modifier.weight(1f),
            track = {
                SliderDefaults.Track(
                    sliderState = it,
                    thumbTrackGapSize = 2.dp,
                    colors = colors,
                    drawStopIndicator = {},
                    drawTick = { _, _ -> }
                )
            },
            thumb = {
                SliderDefaults.Thumb(
                    interactionSource = remember { MutableInteractionSource() },
                    colors = colors,
                    thumbSize = DpSize(6.dp, 30.dp)
                )
            }
        )

        Text(text = state.cardsCount.toString())

    }

    PracticeConfigurationOption(
        title = resolveString { commonPractice.shuffleConfigurationTitle },
        subtitle = resolveString { commonPractice.shuffleConfigurationMessage },
        checked = state.shuffle.value,
        onChange = { state.shuffle.value = it }
    )

    PracticeConfigurationEnumSelector(
        title = stringResource(Res.string.practice_new_cards_config_title),
        subtitle = stringResource(Res.string.practice_new_cards_config_subtitle),
        values = ScreenNewCardsOrder.entries,
        selected = ScreenNewCardsOrder.from(state.newCardsOrder.value),
        onSelected = { state.newCardsOrder.value = it.repoType }
    )

}

enum class ScreenNewCardsOrder(
    stringResource: StringResource,
    val repoType: PreferencesNewCardsOrder
) : DisplayableEnum {

    First(Res.string.practice_new_cards_config_first, PreferencesNewCardsOrder.First),
    Last(Res.string.practice_new_cards_config_last, PreferencesNewCardsOrder.Last),
    Mixed(Res.string.practice_new_cards_config_mixed, PreferencesNewCardsOrder.Mixed);

    override val titleResolver: StringResolveScope<String> = { stringResource(stringResource) }

    companion object {
        fun from(repoType: PreferencesNewCardsOrder) = entries.first { it.repoType == repoType }
    }

}

@Composable
fun ColumnScope.PracticeConfigurationCharactersPreview(
    characters: List<String>,
    selectedCharactersCount: State<Int>
) {

    var previewExpanded by remember { mutableStateOf(false) }

    Row(
        Modifier.clip(MaterialTheme.shapes.medium)
            .clickable(onClick = { previewExpanded = !previewExpanded })
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .padding(start = 20.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = resolveString { commonPractice.configurationCharactersPreview },
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = { previewExpanded = !previewExpanded }) {
            val icon = if (previewExpanded) Icons.Regular.ChevronUp
            else Icons.Regular.ChevronDown
            Icon(imageVector = icon, contentDescription = null)
        }
    }

    val reducedMotion = LocalReducedMotion.current
    AnimatedVisibility(
        visible = previewExpanded,
        enter = expandVertically(Motion.tweenSpec(Motion.StandardDurationMs, Motion.EmphasizedDecelerate, reducedMotion)) +
            fadeIn(Motion.tweenSpec(Motion.StandardDurationMs, reducedMotion = reducedMotion)),
        exit = shrinkVertically(Motion.tweenSpec(Motion.FastDurationMs, reducedMotion = reducedMotion)) +
            fadeOut(Motion.tweenSpec(Motion.FastDurationMs, reducedMotion = reducedMotion))
    ) {
        Text(
            text = buildAnnotatedString {
                append(characters.joinToString(""))
                addStyle(
                    style = SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)),
                    start = selectedCharactersCount.value.coerceIn(0, length),
                    end = length
                )
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 6.dp),
            style = MaterialTheme.typography.titleLarge
        )
    }
}


@Composable
fun PracticeConfigurationOption(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    enabled: Boolean = true
) {

    PracticeConfigurationItem(
        title = title,
        subtitle = subtitle,
        onClick = { if (enabled) onChange(!checked) }
    ) {

        Switch(
            checked = checked,
            onCheckedChange = { onChange(it) },
            colors = SwitchDefaults.colors(
                uncheckedTrackColor = MaterialTheme.colorScheme.background
            ),
            enabled = enabled
        )
    }

}

@Composable
private fun PracticeConfigurationItem(
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {

    Row(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .run { if (onClick != null) clickable(onClick = onClick) else this }
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = title)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall)
        }

        content()

    }

}

@Composable
private fun PracticeConfigurationDropDownButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    TextButton(
        onClick = onClick,
        colors = ButtonDefaults.textButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        modifier = modifier.width(IntrinsicSize.Max)
    ) {
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Icon(Icons.Filled.CaretDown, null)
    }

}

interface DisplayableEnum {
    val titleResolver: StringResolveScope<String>
}

@Composable
fun <T> PracticeConfigurationEnumSelector(
    title: String,
    subtitle: String,
    values: List<T>,
    selected: T,
    onSelected: (T) -> Unit
) where T : Enum<T>, T : DisplayableEnum {

    PracticeConfigurationItem(
        title = title,
        subtitle = subtitle
    ) {

        var expanded by remember { mutableStateOf(false) }

        Box(
            modifier = Modifier.offset(Dimens.ContentPaddingSmall)
        ) {

            PracticeConfigurationDropDownButton(
                text = resolveString(selected.titleResolver),
                onClick = { expanded = true }
            )

            AppDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                values.forEach {
                    AppDropdownMenuItem(
                        onClick = {
                            onSelected(it)
                            expanded = false
                        },
                        content = { Text(resolveString(it.titleResolver)) }
                    )
                }
            }
        }

    }

}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PracticeSummaryContainer(
    practiceDuration: Duration,
    summaryItemsCount: Int,
    onFinishClick: () -> Unit,
    extraHeaderContent: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {

    val finishInteraction = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .wrapContentSize()
            .widthIn(max = Dimens.CompactContentWidth)
            .fillMaxWidth()
            .padding(horizontal = Dimens.ContentPadding)
            .padding(bottom = Dimens.ContentPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
    ) {

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = Dimens.SpacingMid),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
        ) {

            EijiCard(modifier = Modifier.fillMaxWidth()) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Dimens.CardPadding),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
                ) {

                    PracticeSummaryInfoLabel(
                        title = stringResource(Res.string.practice_summary_header_time),
                        data = resolveString {
                            commonPractice.summaryTimeSpentValue(practiceDuration)
                        }
                    )

                    PracticeSummaryInfoLabel(
                        title = stringResource(Res.string.practice_summary_header_reviews),
                        data = summaryItemsCount.toString()
                    )

                    extraHeaderContent()

                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
            ) {
                content()
            }

        }

        Button(
            onClick = onFinishClick,
            interactionSource = finishInteraction,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .pressScale(finishInteraction, pressedScale = 0.98f),
            shape = RoundedCornerShape(Dimens.RadiusMedium)
        ) {
            Text(
                text = stringResource(Res.string.practice_summary_button),
                style = MaterialTheme.typography.titleSmall
            )
        }

    }

}

@Composable
fun PracticeSummaryEmptyList() {

    EijiCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(Res.string.practice_summary_empty),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 40.dp, horizontal = Dimens.ContentPadding)
                .wrapContentSize()
        )
    }

}

@Composable
fun RowScope.PracticeSummaryInfoLabel(
    title: String,
    data: String
) {
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = data,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}


@OptIn(ExperimentalCoroutinesApi::class)
@Composable
fun PracticeSummaryItem(
    index: Int,
    header: @Composable () -> Unit,
    totalReviews: Deferred<Int>,
    nextInterval: Duration,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    EijiCard(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactionSource, pressedScale = 0.985f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    onClick = onClick
                )
                .padding(horizontal = Dimens.CardPadding, vertical = Dimens.SpacingBig),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
        ) {
            Text(
                text = index.plus(1).toString(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.widthIn(min = 24.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                header()
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Regular.DataTrending,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )

                    Text(
                        text = stringResource(
                            Res.string.practice_summary_item_insights,
                            totalReviews.getCompleted().toString(),
                            resolveString { commonPractice.formattedSrsInterval(nextInterval) }
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(
                imageVector = Icons.Regular.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun PracticeEarlyFinishDialog(
    onDismissRequest: () -> Unit,
    onConfirmClick: () -> Unit
) {

    val strings = resolveString { commonPractice }

    MultiplatformDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(
                text = strings.earlyFinishDialogTitle,
                style = MaterialTheme.typography.headlineSmall
            )
        },
        content = {
            Text(
                text = strings.earlyFinishDialogMessage,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        buttons = {
            TextButton(onClick = onDismissRequest) {
                Text(text = strings.earlyFinishDialogCancelButton)
            }
            TextButton(onClick = onConfirmClick) {
                Text(text = strings.earlyFinishDialogAcceptButton)
            }
        }
    )
}
