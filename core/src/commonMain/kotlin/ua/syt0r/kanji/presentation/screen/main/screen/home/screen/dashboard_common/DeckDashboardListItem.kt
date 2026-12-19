package ua.syt0r.kanji.presentation.screen.main.screen.home.screen.dashboard_common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ChevronRight
import io.github.composefluent.icons.regular.BookInformation
import io.github.composefluent.icons.regular.Edit
import io.github.composefluent.icons.regular.ChevronDown
import io.github.composefluent.icons.regular.MoreVertical
import androidx.compose.material3.ButtonDefaults
import ua.syt0r.kanji.presentation.common.ui.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import ua.syt0r.kanji.presentation.common.ui.Icon
import ua.syt0r.kanji.presentation.common.ui.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import ua.syt0r.kanji.Res
import ua.syt0r.kanji.common_dashboard_deck_details
import ua.syt0r.kanji.common_dashboard_deck_edit
import ua.syt0r.kanji.presentation.common.AppDropdownMenu
import ua.syt0r.kanji.presentation.common.AppDropdownMenuItem
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.textDp
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.LocalReducedMotion
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.extraColorScheme
import ua.syt0r.kanji.presentation.common.theme.pressScale
import ua.syt0r.kanji.presentation.common.ui.EijiCard
import kotlin.time.Duration

const val DeckDashboardListItemHeaderButtonTestTag = "item_header"

@Composable
fun <T> DeckDashboardListItem(
    itemKey: Any,
    title: String,
    elapsedSinceLastReview: Duration?,
    showNewIndicator: Boolean,
    studyProgress: DeckStudyProgress<T>,
    onDetailsClick: () -> Unit,
    onEditClick: () -> Unit,
    navigateToPractice: (List<T>) -> Unit,
    modifier: Modifier = Modifier
) {

    var expanded by rememberSaveable(itemKey) { mutableStateOf(false) }
    val reducedMotion = LocalReducedMotion.current
    val headerInteractionSource = remember { MutableInteractionSource() }

    EijiCard(
        modifier = modifier
            .padding(horizontal = Dimens.ContentPadding)
            .fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {

            Row(
                modifier = Modifier
                    .pressScale(headerInteractionSource, pressedScale = 0.985f)
                    .clickable(
                        interactionSource = headerInteractionSource,
                        indication = LocalIndication.current,
                        onClick = { expanded = !expanded }
                    )
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(vertical = Dimens.SpacingSmall)
                    .testTag(DeckDashboardListItemHeaderButtonTestTag),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
            ) {

                DeckDashboardListItemHeader(
                    title = title,
                    expanded = expanded,
                    elapsedSinceLastReview = elapsedSinceLastReview,
                    onDetailsClick = onDetailsClick,
                    onEditClick = onEditClick,
                    indicatorContent = {
                        PendingReviewsCountIndicator(
                            showNewIndicator = showNewIndicator,
                            new = studyProgress.dailyNew.size,
                            due = studyProgress.dailyDue.size
                        )
                    },
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(
                    animationSpec = Motion.tweenSpec(
                        ms = Motion.StandardDurationMs,
                        easing = Motion.EmphasizedDecelerate,
                        reducedMotion = reducedMotion
                    )
                ) + fadeIn(
                    animationSpec = Motion.tweenSpec(
                        ms = Motion.StandardDurationMs,
                        reducedMotion = reducedMotion
                    )
                ),
                exit = shrinkVertically(
                    animationSpec = Motion.tweenSpec(
                        ms = Motion.FastDurationMs,
                        reducedMotion = reducedMotion
                    )
                ) + fadeOut(
                    animationSpec = Motion.tweenSpec(
                        ms = Motion.FastDurationMs,
                        reducedMotion = reducedMotion
                    )
                )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = Dimens.CardPadding),
                        thickness = Dimens.DividerThickness,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                    DeckDashboardListItemDetails(
                        studyProgress = studyProgress,
                        navigateToPractice = navigateToPractice
                    )
                }
            }

        }
    }

}

@Composable
fun RowScope.DeckDashboardListItemHeader(
    title: String,
    expanded: Boolean,
    elapsedSinceLastReview: Duration?,
    onDetailsClick: () -> Unit,
    onEditClick: () -> Unit,
    indicatorContent: @Composable RowScope.() -> Unit
) {

    Box(
        modifier = Modifier
            .padding(start = Dimens.CardPadding)
            .size(28.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
        contentAlignment = Alignment.Center
    ) {
        val rotation by animateFloatAsState(
            targetValue = if (expanded) -180f else 0f,
            animationSpec = Motion.tweenSpec(ms = Motion.FastDurationMs),
            label = "deckExpandChevron"
        )
        Icon(
            imageVector = Icons.Regular.ChevronDown,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .size(18.dp)
                .graphicsLayer { rotationZ = rotation }
        )
    }

    Column(
        modifier = Modifier
            .weight(1f)
            .padding(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = resolveString {
                commonDashboard.itemTimeMessage(elapsedSinceLastReview)
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

    }

    indicatorContent()

    var showDropdown by remember { mutableStateOf(false) }

    IconButton(
        onClick = { showDropdown = true },
        modifier = Modifier.padding(end = 4.dp)
    ) {

        Icon(Icons.Regular.MoreVertical, null)

        AppDropdownMenu(
            expanded = showDropdown,
            onDismissRequest = { showDropdown = false }
        ) {

            AppDropdownMenuItem(
                onClick = {
                    showDropdown = false
                    onDetailsClick()
                },
                content = {
                    Icon(Icons.Regular.BookInformation, null)
                    Text(stringResource(Res.string.common_dashboard_deck_details))
                }
            )

            AppDropdownMenuItem(
                onClick = {
                    showDropdown = false
                    onEditClick()
                },
                content = {
                    Icon(Icons.Regular.Edit, null)
                    Text(stringResource(Res.string.common_dashboard_deck_edit))
                }
            )

        }

    }

}

@Composable
private fun PendingReviewsCountIndicator(
    showNewIndicator: Boolean,
    new: Int,
    due: Int
) {

    val showNew = new > 0 && showNewIndicator
    val showDue = due > 0
    if (!showNew && !showDue) return

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .height(IntrinsicSize.Min)
            .widthIn(32.dp)
            .background(
                MaterialTheme.colorScheme.surfaceContainerHigh,
                RoundedCornerShape(Dimens.RadiusSmall)
            )
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .wrapContentSize()
    ) {

        CompositionLocalProvider(
            LocalTextStyle provides MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        ) {
            if (showNew) {
                IndicatorCircle(MaterialTheme.extraColorScheme.new)
                Text(text = new.toString())
            }
            if (showDue) {
                IndicatorCircle(MaterialTheme.extraColorScheme.due)
                Text(text = due.toString())
            }
        }
    }

}

@Composable
fun <T> DeckDashboardListItemDetails(
    studyProgress: DeckStudyProgress<T>,
    navigateToPractice: (List<T>) -> Unit
) {

    Column(
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingBig),
        modifier = Modifier.padding(Dimens.CardPadding)
    ) {

        val strings = resolveString { commonDashboard }

        Row(
            modifier = Modifier.height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingLarge)
        ) {

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {

                IndicatorTextRow(
                    color = MaterialTheme.colorScheme.outline,
                    label = strings.itemTotal,
                    items = studyProgress.all,
                    onClick = navigateToPractice
                )

                IndicatorTextRow(
                    color = MaterialTheme.extraColorScheme.success,
                    label = strings.itemDone,
                    items = studyProgress.completed,
                    onClick = navigateToPractice
                )

                IndicatorTextRow(
                    color = MaterialTheme.extraColorScheme.due,
                    label = strings.itemReview,
                    items = studyProgress.due,
                    onClick = navigateToPractice
                )

                IndicatorTextRow(
                    color = MaterialTheme.extraColorScheme.new,
                    label = strings.itemNew,
                    items = studyProgress.new,
                    onClick = navigateToPractice
                )

            }

            Box(
                modifier = Modifier.size(116.dp)
            ) {

                val progressAnimSpec = Motion.tweenSpec<Float>(
                    ms = Motion.ProgressDurationMs,
                    easing = Motion.EmphasizedDecelerate
                )

                PieIndicator(
                    max = studyProgress.all.size.toFloat(),
                    known = animateFloatAsState(
                        targetValue = studyProgress.completed.size.toFloat(),
                        animationSpec = progressAnimSpec,
                        label = "pieKnown"
                    ),
                    review = animateFloatAsState(
                        targetValue = studyProgress.due.size.toFloat(),
                        animationSpec = progressAnimSpec,
                        label = "pieReview"
                    ),
                    new = animateFloatAsState(
                        targetValue = studyProgress.new.size.toFloat(),
                        animationSpec = progressAnimSpec,
                        label = "pieNew"
                    ),
                    modifier = Modifier.fillMaxSize()
                )

                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                fontWeight = FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.textDp,
                            )
                        ) { append(strings.itemGraphProgressTitle) }
                        append("\n")
                        withStyle(
                            SpanStyle(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 20.textDp
                            )
                        ) {
                            append(strings.itemGraphProgressValue(studyProgress.completionPercentage()))
                        }
                    },
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center)
                )

            }

        }

        Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)) {
            Text(
                text = strings.dailyPracticeTitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
            ) {

                QuickPracticeButton(
                    enabled = studyProgress.dailyNew.isNotEmpty(),
                    text = strings.dailyPracticeNew(studyProgress.dailyNew.size),
                    onClick = { navigateToPractice(studyProgress.dailyNew) }
                )

                QuickPracticeButton(
                    enabled = studyProgress.dailyDue.isNotEmpty(),
                    text = strings.dailyPracticeDue(studyProgress.dailyDue.size),
                    onClick = { navigateToPractice(studyProgress.dailyDue) }
                )

            }
        }

    }

}

@Composable
private fun <T> ColumnScope.IndicatorTextRow(
    color: Color,
    label: String,
    items: List<T>,
    onClick: (List<T>) -> Unit
) {

    val interactionSource = remember { MutableInteractionSource() }

    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactionSource, pressedScale = 0.98f)
            .clip(RoundedCornerShape(Dimens.RadiusSmall))
            .clickable(
                enabled = items.isNotEmpty(),
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = { onClick(items) }
            )
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {

        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )

        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp,
                    )
                ) { append(label) }
                withStyle(
                    SpanStyle(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 18.sp
                    )
                ) { append(" ${items.size}") }
            },
            textAlign = TextAlign.Start
        )

        Icon(
            imageVector = Icons.Regular.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f).wrapContentWidth(Alignment.End).size(20.dp)
        )

    }

}

@Composable
private fun PieIndicator(
    max: Float,
    known: State<Float>,
    review: State<Float>,
    new: State<Float>,
    modifier: Modifier = Modifier,
) {

    val knownColor = MaterialTheme.extraColorScheme.success
    val newColor = MaterialTheme.extraColorScheme.new
    val dueColor = MaterialTheme.extraColorScheme.due
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest

    Canvas(
        modifier = modifier
    ) {

        val strokeWidth = 10.dp.toPx()
        val strokeStyle = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round
        )
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        val arcOffset = Offset(strokeWidth, strokeWidth).div(2f)

        drawArc(
            size = arcSize,
            topLeft = arcOffset,
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            style = strokeStyle
        )

        if (max == 0f) {
            drawArc(
                size = arcSize,
                topLeft = arcOffset,
                color = knownColor,
                startAngle = 270f,
                sweepAngle = 360f,
                useCenter = false,
                style = strokeStyle
            )
            return@Canvas
        }

        val strokeParts = listOf(
            knownColor to known.value,
            dueColor to review.value,
            newColor to new.value,
        )

        var accumulatedAngle = 0f
        strokeParts.forEach { (color, value) ->
            if (value > 0f) {
                drawArc(
                    size = arcSize,
                    topLeft = arcOffset,
                    color = color,
                    startAngle = 270f + accumulatedAngle / max * 360,
                    sweepAngle = value / max * 360,
                    useCenter = false,
                    style = strokeStyle
                )
            }
            accumulatedAngle += value
        }

    }
}

@Composable
private fun RowScope.QuickPracticeButton(
    enabled: Boolean,
    text: String,
    onClick: () -> Unit
) {

    val interactionSource = remember { MutableInteractionSource() }

    FilledTonalButton(
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .pressScale(interactionSource, pressedScale = 0.97f),
        interactionSource = interactionSource,
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        shape = RoundedCornerShape(Dimens.RadiusMedium),
        enabled = enabled
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }

}
