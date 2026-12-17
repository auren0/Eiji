package ua.syt0r.kanji.presentation.screen.main.screen.home.screen.dashboard_common

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowSort
import io.github.composefluent.icons.regular.Add
import io.github.composefluent.icons.regular.Checkmark
import io.github.composefluent.icons.regular.Dismiss
import io.github.composefluent.icons.regular.ChevronDown
import io.github.composefluent.icons.regular.ChevronUp
import io.github.composefluent.icons.regular.BranchFork
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import ua.syt0r.kanji.presentation.common.ui.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ua.syt0r.kanji.presentation.common.AppDropdownMenuItem
import ua.syt0r.kanji.presentation.common.ExtraListSpacerState
import ua.syt0r.kanji.presentation.common.ScreenPracticeType
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.textDp
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.LocalReducedMotion
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.pressScale
import ua.syt0r.kanji.presentation.common.ui.EijiCard
import ua.syt0r.kanji.presentation.common.ui.FilledTextField
import ua.syt0r.kanji.presentation.common.ui.LocalOrientation
import ua.syt0r.kanji.presentation.common.ui.Orientation


@Composable
fun DeckDashboardLoadedStateContainer(
    extraListSpacerState: ExtraListSpacerState,
    content: LazyListScope.() -> Unit
) {

    val orientation = LocalOrientation.current

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingBig),
        contentPadding = PaddingValues(
            top = if (orientation == Orientation.Landscape) Dimens.ContentPadding else Dimens.SpacingBig,
            bottom = Dimens.SpacingBig
        ),
        modifier = Modifier
            .fillMaxSize()
            .wrapContentWidth()
            .widthIn(max = Dimens.CompactContentWidth)
            .onGloballyPositioned { extraListSpacerState.updateList(it) }
    ) {

        content()

        item { extraListSpacerState.ExtraSpacer() }

    }

}

fun DeckDashboardListState.addMergeItems(
    scope: LazyListScope,
    listMode: DeckDashboardListMode.MergeMode,
) = scope.apply {

    var title by listMode.title
    var selected by listMode.selected

    item {

        EijiCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.ContentPadding)
        ) {
            Column(
                modifier = Modifier.padding(Dimens.CardPadding),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
            ) {
                val strings = resolveString { commonDashboard }
                Text(
                    text = strings.mergeTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                FilledTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    hintContent = {
                        Text(
                            text = strings.mergeTitleHint,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
                ) {
                    Text(
                        text = strings.mergeSelectedCount(selected.size),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { selected = emptySet() },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(strings.mergeClearSelectionButton)
                        Icon(Icons.Regular.Dismiss, null)
                    }
                }
            }
        }

    }

    val listModeKey = DeckDashboardListMode.MergeMode::class.simpleName

    items(
        items = items,
        key = { listModeKey to it.deckId }
    ) {
        val isSelected = selected.contains(it.deckId)
        val onClick = {
            selected = selected.run { if (isSelected) minus(it.deckId) else plus(it.deckId) }
        }
        val interactionSource = remember { MutableInteractionSource() }
        EijiCard(
            modifier = Modifier
                .animateItem()
                .padding(horizontal = Dimens.ContentPadding)
                .fillMaxWidth()
                .pressScale(interactionSource, pressedScale = 0.985f),
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
        ) {
            Row(
                modifier = Modifier
                    .clickable(
                        interactionSource = interactionSource,
                        indication = LocalIndication.current,
                        onClick = onClick
                    )
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.CardPadding, vertical = Dimens.SpacingMid),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = it.title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                RadioButton(
                    selected = isSelected,
                    onClick = onClick
                )
            }
        }
    }

}

@OptIn(ExperimentalFoundationApi::class)
fun DeckDashboardListState.addSortItems(
    scope: LazyListScope,
    listMode: DeckDashboardListMode.SortMode
) = scope.apply {

    var reorderedList by listMode.reorderedList
    var sortByReviewTime by listMode.sortByReviewTime

    item {
        val toggleSwitchValue = { sortByReviewTime = !sortByReviewTime }
        EijiCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.ContentPadding)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(Dimens.CardPadding),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
            ) {
                Text(
                    text = resolveString { commonDashboard.sortTitle },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMid),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Dimens.RadiusMedium))
                        .clickable(onClick = toggleSwitchValue)
                        .padding(vertical = Dimens.SpacingSmall)
                ) {
                    Text(
                        text = resolveString { commonDashboard.sortByTimeTitle },
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = sortByReviewTime,
                        onCheckedChange = { toggleSwitchValue() }
                    )
                }
            }
        }
    }

    val sortEnabled = !sortByReviewTime
    val listModeKey = DeckDashboardListMode.SortMode::class.simpleName

    itemsIndexed(
        items = reorderedList,
        key = { _, item -> listModeKey to item.deckId }
    ) { index, item ->
        EijiCard(
            modifier = Modifier
                .animateItem()
                .padding(horizontal = Dimens.ContentPadding)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = Dimens.CardPadding, end = Dimens.SpacingMid, top = Dimens.SpacingSmall, bottom = Dimens.SpacingSmall),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Row {
                    IconButton(
                        onClick = {
                            val currentList = reorderedList
                            if (index == currentList.size - 1) return@IconButton
                            reorderedList = currentList.withSwappedItems(
                                index1 = index,
                                index2 = index + 1
                            )
                        },
                        enabled = sortEnabled
                    ) {
                        Icon(Icons.Regular.ChevronDown, null)
                    }
                    IconButton(
                        onClick = {
                            if (index == 0) return@IconButton
                            val currentList = reorderedList
                            reorderedList = currentList.withSwappedItems(
                                index1 = index,
                                index2 = index - 1
                            )
                        },
                        enabled = sortEnabled
                    ) {
                        Icon(Icons.Regular.ChevronUp, null)
                    }
                }
            }
        }
    }

}

fun <T> List<T>.withSwappedItems(index1: Int, index2: Int): List<T> {
    val item1 = get(index1)
    val item2 = get(index2)
    return mapIndexed { index, item ->
        when (index) {
            index1 -> item2
            index2 -> item1
            else -> item
        }
    }
}

fun LazyListScope.deckDashboardListModeButtons(
    listState: DeckDashboardListState,
    mergeDecks: (DecksMergeRequestData) -> Unit,
    sortDecks: (DecksSortRequestData) -> Unit,
) = item {

    val reducedMotion = LocalReducedMotion.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.ContentPadding)
    ) {
        AnimatedContent(
            targetState = listState.mode.value,
            transitionSpec = {
                Motion.fadeTransition(
                    ms = Motion.FastDurationMs,
                    reducedMotion = reducedMotion
                )
            },
            label = "DeckListModeButtons"
        ) {

            val strings = resolveString { commonDashboard }

            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                when (it) {
                    is DeckDashboardListMode.Browsing -> {
                        OptionButton(
                            title = strings.mergeButton,
                            icon = Icons.Regular.BranchFork,
                            onClick = {
                                listState.mode.value = DeckDashboardListMode.MergeMode(
                                    selected = mutableStateOf(emptySet()),
                                    title = mutableStateOf("")
                                )
                            },
                            alignment = Alignment.Start
                        )
                        OptionButton(
                            title = strings.sortButton,
                            icon = Icons.Regular.ArrowSort,
                            onClick = {
                                listState.mode.value = DeckDashboardListMode.SortMode(
                                    reorderedList = mutableStateOf(listState.items),
                                    sortByReviewTime = mutableStateOf(listState.sortByReviewTime)
                                )
                            },
                            alignment = Alignment.End
                        )
                    }

                    is DeckDashboardListMode.MergeMode -> {
                        val showConfirmationDialog = remember { mutableStateOf(false) }
                        if (showConfirmationDialog.value) {
                            MergeConfirmationDialog(
                                decks = listState.items,
                                listMode = it,
                                onDismissRequest = { showConfirmationDialog.value = false },
                                onConfirmed = mergeDecks
                            )
                        }
                        OptionButton(
                            title = strings.mergeCancelButton,
                            icon = Icons.Regular.Dismiss,
                            onClick = { listState.mode.value = DeckDashboardListMode.Browsing },
                            alignment = Alignment.Start
                        )
                        val mergeButtonEnabled = remember {
                            derivedStateOf {
                                it.title.value.isNotEmpty() &&
                                        it.selected.value.size > 1
                            }
                        }
                        OptionButton(
                            title = strings.mergeAcceptButton,
                            icon = Icons.Regular.Checkmark,
                            onClick = { showConfirmationDialog.value = true },
                            alignment = Alignment.End,
                            enabled = mergeButtonEnabled.value
                        )
                    }

                    is DeckDashboardListMode.SortMode -> {
                        OptionButton(
                            title = strings.sortCancelButton,
                            icon = Icons.Regular.Dismiss,
                            onClick = { listState.mode.value = DeckDashboardListMode.Browsing },
                            alignment = Alignment.Start
                        )
                        OptionButton(
                            title = strings.sortAcceptButton,
                            icon = Icons.Regular.Checkmark,
                            onClick = {
                                sortDecks(
                                    DecksSortRequestData(
                                        reorderedList = it.reorderedList.value,
                                        sortByTime = it.sortByReviewTime.value
                                    )
                                )
                            },
                            alignment = Alignment.End
                        )
                    }
                }
            }
        }
    }
}

private val modeButtonCornerRadius = 12.dp

@Composable
private fun RowScope.OptionButton(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    alignment: Alignment.Horizontal,
    enabled: Boolean = true
) {
    val buttonShape = when (alignment) {
        Alignment.End -> RoundedCornerShape(
            topEnd = modeButtonCornerRadius,
            bottomEnd = modeButtonCornerRadius
        )

        Alignment.Start -> RoundedCornerShape(
            topStart = modeButtonCornerRadius,
            bottomStart = modeButtonCornerRadius
        )

        else -> throw IllegalStateException("Unsupported alignment")
    }
    val interactionSource = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .pressScale(interactionSource, pressedScale = 0.97f),
        interactionSource = interactionSource,
        shape = buttonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        enabled = enabled
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.align(Alignment.CenterVertically)
                .padding(end = 8.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.align(Alignment.CenterVertically)
        )
    }
}

private const val InlineIconId = "icon"

@Composable
fun DeckDashboardEmptyState() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.ContentPadding),
        contentAlignment = Alignment.Center
    ) {
        EijiCard(
            modifier = Modifier.widthIn(max = Dimens.ScreenWidth)
        ) {
            Text(
                text = resolveString { commonDashboard.emptyScreenMessage(InlineIconId) },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                inlineContent = mapOf(
                    InlineIconId to InlineTextContent(
                        placeholder = Placeholder(
                            width = 24.textDp,
                            height = 24.textDp,
                            placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                        ),
                        children = {
                            Icon(
                                imageVector = Icons.Regular.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.fillMaxSize()
                                    .background(
                                        MaterialTheme.colorScheme.primary,
                                        RoundedCornerShape(6.dp)
                                    )
                                    .padding(4.dp)
                            )
                        }
                    )
                ),
                modifier = Modifier.padding(Dimens.ContentPadding),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun PracticeTypeDropdownItem(
    practiceType: ScreenPracticeType,
    showIndicator: Boolean,
    onClick: () -> Unit
) {
    AppDropdownMenuItem(
        content = {
            Text(
                text = resolveString(practiceType.titleResolver),
                modifier = Modifier.weight(1f)
            )
            IndicatorCircle(
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.alpha(if (showIndicator) 1f else 0f)
            )
        },
        onClick = onClick
    )
}

private val SrsIndicatorCircleMinSize = 8.dp

@Composable
fun IndicatorCircle(
    color: Color = MaterialTheme.colorScheme.primary,
    shape: Shape = CircleShape,
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier.sizeIn(SrsIndicatorCircleMinSize, SrsIndicatorCircleMinSize)
            .background(color, shape)
    )

}
