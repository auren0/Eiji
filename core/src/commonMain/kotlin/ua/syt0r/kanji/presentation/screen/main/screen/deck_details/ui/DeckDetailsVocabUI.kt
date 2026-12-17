package ua.syt0r.kanji.presentation.screen.main.screen.deck_details.ui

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import ua.syt0r.kanji.presentation.common.ui.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ua.syt0r.kanji.core.srs.SrsItemStatus
import ua.syt0r.kanji.presentation.common.CollapsibleContainer
import ua.syt0r.kanji.presentation.common.ExtraListSpacerState
import ua.syt0r.kanji.presentation.common.ExtraSpacer
import ua.syt0r.kanji.presentation.common.ScreenVocabPracticeType
import ua.syt0r.kanji.presentation.common.copyCentered
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.filled.RadioButton
import io.github.composefluent.icons.regular.Circle
import ua.syt0r.kanji.presentation.common.rememberCollapsibleContainerState
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.extraColorScheme
import ua.syt0r.kanji.presentation.common.theme.pressScale
import ua.syt0r.kanji.presentation.common.ui.EijiCard
import ua.syt0r.kanji.presentation.screen.main.screen.deck_details.DeckDetailsConfigurationRow
import ua.syt0r.kanji.presentation.screen.main.screen.deck_details.DeckDetailsScreenContract.ScreenState
import ua.syt0r.kanji.presentation.screen.main.screen.deck_details.data.DeckDetailsConfiguration
import ua.syt0r.kanji.presentation.screen.main.screen.deck_details.data.DeckDetailsListItem
import ua.syt0r.kanji.presentation.screen.main.screen.deck_details.data.DeckDetailsVisibleData

@Composable
fun DeckDetailsVocabUI(
    screenState: ScreenState.Loaded.Vocab,
    visibleData: DeckDetailsVisibleData.Vocab,
    extraListSpacerState: ExtraListSpacerState,
    onConfigurationUpdate: (DeckDetailsConfiguration.VocabDeckConfiguration) -> Unit,
    toggleItemSelection: (DeckDetailsListItem.Vocab) -> Unit,
    onCardClick: (DeckDetailsListItem.Vocab) -> Unit
) {

    if (visibleData.items.isEmpty()) {
        Column {
            DeckDetailsConfigurationRow(
                configuration = screenState.configuration.value,
                onConfigurationUpdate = onConfigurationUpdate
            )

            Box(
                modifier = Modifier
                    .padding(Dimens.ContentPadding)
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                EijiCard(modifier = Modifier.widthIn(max = Dimens.ScreenWidth)) {
                    Text(
                        text = resolveString { deckDetails.emptyListMessage },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(Dimens.ContentPadding)
                    )
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        val collapsibleConfigurationContainerState = rememberCollapsibleContainerState()

        CollapsibleContainer(
            state = collapsibleConfigurationContainerState,
            modifier = Modifier.fillMaxWidth()
        ) {
            DeckDetailsConfigurationRow(
                configuration = screenState.configuration.value,
                onConfigurationUpdate = onConfigurationUpdate
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(340.dp),
            contentPadding = PaddingValues(top = Dimens.SpacingMid, bottom = Dimens.SpacingMid),
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMid),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMid),
            modifier = Modifier.fillMaxSize()
                .padding(horizontal = Dimens.ContentPadding)
                .nestedScroll(collapsibleConfigurationContainerState.nestedScrollConnection)
        ) {

            val selectionMode = screenState.isSelectionModeEnabled.value

            itemsIndexed(
                items = visibleData.items,
                key = { _, it -> it.key.value }
            ) { index, vocab ->

                WordItem(
                    listIndex = index,
                    vocab = vocab,
                    practiceType = screenState.configuration.value.practiceType,
                    selectionMode = selectionMode,
                    onClick = {
                        if (selectionMode) {
                            toggleItemSelection(vocab)
                        } else {
                            onCardClick(vocab)
                        }
                    },
                    modifier = Modifier.animateItem()
                )

            }

            extraListSpacerState.ExtraSpacer(this)

        }

    }
}


@Composable
private fun WordItem(
    listIndex: Int,
    vocab: DeckDetailsListItem.Vocab,
    practiceType: ScreenVocabPracticeType,
    selectionMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {

    val interactionSource = remember { MutableInteractionSource() }
    val isSelected = selectionMode && vocab.selected.value
    val srsIndicatorColor = when (vocab.data.srsStatus.getValue(practiceType)) {
        SrsItemStatus.New -> MaterialTheme.extraColorScheme.new
        SrsItemStatus.Done -> MaterialTheme.extraColorScheme.success
        SrsItemStatus.Review -> MaterialTheme.extraColorScheme.due
    }

    EijiCard(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interactionSource, pressedScale = 0.985f),
        containerColor = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        borderColor = if (isSelected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    onClick = onClick
                )
                .height(IntrinsicSize.Min)
                .padding(horizontal = Dimens.CardPadding, vertical = Dimens.SpacingBig),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(min = 28.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(4.dp)
                        .background(srsIndicatorColor, RoundedCornerShape(4.dp))
                )
                Text(
                    text = (listIndex + 1).toString(),
                    style = MaterialTheme.typography.labelMedium.copyCentered(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = vocab.data.reading,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = vocab.data.meaning,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (selectionMode) {
                Icon(
                    imageVector = if (vocab.selected.value) Icons.Filled.RadioButton
                    else Icons.Regular.Circle,
                    contentDescription = null,
                    tint = if (vocab.selected.value) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

}
