package ua.syt0r.kanji.presentation.screen.main.screen.deck_details.ui

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import ua.syt0r.kanji.presentation.common.ui.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ua.syt0r.kanji.presentation.common.CollapsibleContainer
import ua.syt0r.kanji.presentation.common.ExtraListSpacerState
import ua.syt0r.kanji.presentation.common.ExtraSpacer
import ua.syt0r.kanji.presentation.common.rememberCollapsibleContainerState
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.pressScale
import ua.syt0r.kanji.presentation.common.ui.EijiCard
import ua.syt0r.kanji.presentation.screen.main.screen.deck_details.DeckDetailsCharacterBox
import ua.syt0r.kanji.presentation.screen.main.screen.deck_details.DeckDetailsConfigurationRow
import ua.syt0r.kanji.presentation.screen.main.screen.deck_details.data.DeckDetailsConfiguration
import ua.syt0r.kanji.presentation.screen.main.screen.deck_details.data.DeckDetailsListItem
import ua.syt0r.kanji.presentation.screen.main.screen.deck_details.data.DeckDetailsVisibleData


@Composable
fun DeckDetailsItemsUI(
    configuration: DeckDetailsConfiguration.LetterDeckConfiguration,
    selectionModeEnabled: MutableState<Boolean>,
    visibleData: DeckDetailsVisibleData.Items,
    extraListSpacerState: ExtraListSpacerState,
    onConfigurationUpdate: (DeckDetailsConfiguration.LetterDeckConfiguration) -> Unit,
    onCharacterClick: (String) -> Unit,
    onSelectionToggled: (DeckDetailsListItem) -> Unit,
) {

    if (visibleData.items.isEmpty()) {
        Column {
            DeckDetailsConfigurationRow(
                configuration = configuration,
                kanaGroupsMode = false,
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

    Column {

        val collapsibleConfigurationContainerState = rememberCollapsibleContainerState()

        CollapsibleContainer(collapsibleConfigurationContainerState) {
            DeckDetailsConfigurationRow(
                configuration = configuration,
                kanaGroupsMode = false,
                onConfigurationUpdate = onConfigurationUpdate
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(300.dp),
            contentPadding = PaddingValues(top = Dimens.SpacingMid, bottom = Dimens.SpacingMid),
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMid),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMid),
            modifier = Modifier.fillMaxSize()
                .padding(horizontal = Dimens.ContentPadding)
                .nestedScroll(collapsibleConfigurationContainerState.nestedScrollConnection)
        ) {

            items(
                items = visibleData.items,
                key = { it.key.value },
            ) {
                LetterListItem(
                    item = it,
                    isSelectionModeEnabled = selectionModeEnabled,
                    configuration = configuration,
                    onCharacterClick = onCharacterClick,
                    onSelectionToggled = onSelectionToggled,
                    modifier = Modifier.animateItem()
                )
            }

            extraListSpacerState.ExtraSpacer(this)

        }

    }

}

@Composable
private fun LetterListItem(
    item: DeckDetailsListItem.Letter,
    isSelectionModeEnabled: State<Boolean>,
    configuration: DeckDetailsConfiguration.LetterDeckConfiguration,
    onCharacterClick: (String) -> Unit,
    onSelectionToggled: (DeckDetailsListItem.Letter) -> Unit,
    modifier: Modifier = Modifier
) {

    val interactionSource = remember { MutableInteractionSource() }
    val isSelected = isSelectionModeEnabled.value && item.selected.value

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
                    enabled = isSelectionModeEnabled.value,
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    onClick = { onSelectionToggled(item) }
                )
                .padding(Dimens.SpacingBig),
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingBig),
            verticalAlignment = Alignment.CenterVertically
        ) {

            val summary = item.data.summaryMap.getValue(configuration.practiceType)

            DeckDetailsCharacterBox(
                character = item.data.character,
                srsStatus = summary.srsItemStatus,
                onClick = { onCharacterClick(item.data.character) }
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {

                val strings = resolveString { deckDetails }

                Text(
                    text = strings.expectedReviewDate(summary.expectedReviewDate),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = strings.lastReviewDate(summary.lastReviewDate),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = strings.repetitions(summary.repeats),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = strings.lapses(summary.lapses),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isSelectionModeEnabled.value) {
                RadioButton(
                    selected = item.selected.value,
                    onClick = { onSelectionToggled(item) }
                )
            }

        }
    }

}
