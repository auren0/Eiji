package ua.syt0r.kanji.presentation.screen.main.screen.home.screen.dashboard_common

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.Add
import io.github.composefluent.icons.filled.CaretDown
import ua.syt0r.kanji.presentation.common.ui.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import ua.syt0r.kanji.presentation.common.ui.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.dp
import ua.syt0r.kanji.presentation.common.AppDropdownMenu
import ua.syt0r.kanji.presentation.common.ScreenLetterPracticeType
import ua.syt0r.kanji.presentation.common.ScreenPracticeType
import ua.syt0r.kanji.presentation.common.ScreenVocabPracticeType
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.LocalReducedMotion
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.pressScale
import kotlin.math.max

data class DeckDashboardPracticeTypeItem<T : ScreenPracticeType>(
    val practiceType: T,
    val hasPendingReviews: Boolean
)

typealias LetterDeckDashboardPracticeTypeItem = DeckDashboardPracticeTypeItem<ScreenLetterPracticeType>
typealias VocabDeckDashboardPracticeTypeItem = DeckDashboardPracticeTypeItem<ScreenVocabPracticeType>

@Composable
fun <T : ScreenPracticeType> AnimatedContentScope.DeckDashboardBottomBar(
    items: List<DeckDashboardPracticeTypeItem<T>>,
    selectedItem: MutableState<DeckDashboardPracticeTypeItem<T>>,
    onFabClick: () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    DeckDashboardBottomBarLayout(
        modifier = Modifier.fillMaxWidth(),
        centralContent = {
            var dropdownExpanded by remember { mutableStateOf(false) }
            val item = selectedItem.value
            val pillInteractionSource = remember { MutableInteractionSource() }
            Box {
                Surface(
                    modifier = Modifier.pressScale(pillInteractionSource, pressedScale = 0.97f),
                    shape = RoundedCornerShape(Dimens.RadiusMedium),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        Dimens.DividerThickness,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(Dimens.RadiusMedium))
                            .clickable(
                                interactionSource = pillInteractionSource,
                                indication = LocalIndication.current,
                                onClick = { dropdownExpanded = true }
                            )
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val practiceTypeLabel = resolveString(item.practiceType.titleResolver)
                        Text(
                            text = resolveString {
                                commonDashboard.selectedPracticeTypeTemplate(practiceTypeLabel)
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(
                            imageVector = Icons.Filled.CaretDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                AppDropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false }
                ) {

                    items.forEach { dropDownItem ->
                        PracticeTypeDropdownItem(
                            practiceType = dropDownItem.practiceType,
                            showIndicator = dropDownItem.hasPendingReviews,
                            onClick = {
                                selectedItem.value = dropDownItem
                                dropdownExpanded = false
                            }
                        )
                    }

                }
            }
        },
        fabContent = {
            val fabInteractionSource = remember { MutableInteractionSource() }
            FloatingActionButton(
                onClick = onFabClick,
                interactionSource = fabInteractionSource,
                shape = RoundedCornerShape(Dimens.RadiusCard),
                modifier = Modifier
                    .pressScale(fabInteractionSource, pressedScale = 0.94f)
                    .animateEnterExit(
                        enter = if (reducedMotion) fadeIn(Motion.tweenSpec(reducedMotion = true)) else scaleIn(
                            Motion.tweenSpec(Motion.FastDurationMs, Motion.EmphasizedDecelerate, false)
                        ),
                        exit = if (reducedMotion) fadeOut(Motion.tweenSpec(reducedMotion = true)) else scaleOut(
                            Motion.tweenSpec(Motion.FastDurationMs, reducedMotion = false)
                        )
                    )
            ) {
                Icon(
                    imageVector = Icons.Regular.Add,
                    contentDescription = null
                )
            }
        }
    )
}

private val ExtraBackgroundVerticalPadding = 4.dp

@Composable
private fun DeckDashboardBottomBarLayout(
    centralContent: @Composable () -> Unit,
    fabContent: @Composable () -> Unit,
    modifier: Modifier
) {

    Layout(
        modifier = modifier,
        content = {
            Box(
                modifier = Modifier.padding(vertical = ExtraBackgroundVerticalPadding)
            ) {
                centralContent()
            }

            fabContent()

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable(false) { } // Prevents clicks from passing through
            ) {
                HorizontalDivider(
                    modifier = Modifier.width(Dimens.CompactContentWidth).align(Alignment.TopCenter),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                )
            }
        }
    ) { measurables, constraints ->

        val fabPadding = 20.dp.roundToPx()

        val indicatorPlaceable = measurables[0].measure(constraints.copy(minWidth = 0))
        val fabPlaceable = measurables[1].measure(constraints.copy(minWidth = 0))
        val backgroundPlaceable = measurables[2].measure(
            constraints.copy(maxHeight = indicatorPlaceable.height)
        )

        val availableWidth = constraints.maxWidth
        val minWidthIfSingleLine = availableWidth / 2 + indicatorPlaceable.width / 2 +
                fabPlaceable.width + fabPadding * 2

        val fitsSingleLine = availableWidth > minWidthIfSingleLine

        val height: Int = when {
            fitsSingleLine -> max(indicatorPlaceable.height, fabPlaceable.height + fabPadding)
            else -> indicatorPlaceable.height + fabPadding + fabPlaceable.height
        }

        val indicatorY = height - indicatorPlaceable.height

        layout(
            width = availableWidth,
            height = height
        ) {

            backgroundPlaceable.place(
                x = 0,
                y = indicatorY
            )

            fabPlaceable.place(
                x = constraints.maxWidth - fabPlaceable.width - fabPadding,
                y = 0
            )

            indicatorPlaceable.place(
                x = availableWidth / 2 - indicatorPlaceable.width / 2,
                y = indicatorY
            )

        }
    }
}
