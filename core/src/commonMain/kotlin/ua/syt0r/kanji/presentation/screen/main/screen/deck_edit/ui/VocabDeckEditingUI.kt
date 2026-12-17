package ua.syt0r.kanji.presentation.screen.main.screen.deck_edit.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.text.InlineTextContent
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowRedo
import io.github.composefluent.icons.regular.AddCircle
import io.github.composefluent.icons.regular.Delete
import io.github.composefluent.icons.regular.Edit
import ua.syt0r.kanji.presentation.common.ui.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ua.syt0r.kanji.core.RefreshableData
import ua.syt0r.kanji.core.app_data.data.formattedVocabStringReading
import ua.syt0r.kanji.presentation.common.ExtraListSpacerState
import ua.syt0r.kanji.presentation.common.ExtraSpacer
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.textDp
import ua.syt0r.kanji.presentation.screen.main.screen.deck_edit.DeckEditItemAction
import ua.syt0r.kanji.presentation.screen.main.screen.deck_edit.DeckEditItemActionIndicator
import ua.syt0r.kanji.presentation.screen.main.screen.deck_edit.DeckEditScreenContract.ScreenState
import ua.syt0r.kanji.presentation.screen.main.screen.deck_edit.VocabDeckEditListItem

@Composable
fun VocabDeckEditingUI(
    screenState: ScreenState.VocabDeckEditing,
    extraListSpacerState: ExtraListSpacerState,
    onItemClick: (VocabDeckEditListItem) -> Unit,
    toggleRemoval: (VocabDeckEditListItem) -> Unit,
    editItem: (VocabDeckEditListItem) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {

        val list = screenState.list.value

        if (list.isEmpty()) {
            ScreenMessage(
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentSize()
                    .width(200.dp)
            )
            return@Column
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(400.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .onGloballyPositioned { extraListSpacerState.updateList(it) }
        ) {

            itemsIndexed(list) { index, listItem ->
                val displayCardData = listItem.resultCardData.value

                val title: String = formattedVocabStringReading(
                    displayCardData.kanaReading,
                    displayCardData.kanjiReading
                )
                val subtitle = listItem.meaning.collectAsState()
                val buttonIcon: ImageVector = when (listItem.action.value) {
                    DeckEditItemAction.Nothing -> {
                        Icons.Regular.Delete
                    }

                    DeckEditItemAction.Add -> {
                        Icons.Regular.Delete
                    }

                    DeckEditItemAction.Remove -> {
                        Icons.Regular.ArrowRedo
                    }
                }

                ListItem(
                    leadingContent = { DeckEditItemActionIndicator(listItem.action) },
                    headlineContent = { Text(title) },
                    supportingContent = {
                        Crossfade(subtitle.value) {
                            val text = when (it) {
                                is RefreshableData.Loaded<String> -> it.value
                                is RefreshableData.Loading<*> -> ""
                            }
                            Text(text)
                        }
                    },
                    trailingContent = {
                        Row {
                            IconButton(
                                onClick = { editItem(listItem) }
                            ) {
                                Icon(Icons.Regular.Edit, null)
                            }
                            IconButton(
                                onClick = { toggleRemoval(listItem) }
                            ) {
                                Icon(buttonIcon, null)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onItemClick(listItem) }
                )

            }

            extraListSpacerState.ExtraSpacer(this)

        }

    }

}

@Composable
private fun ScreenMessage(modifier: Modifier) {
    Text(
        text = resolveString { deckEdit.vocabDetailsEmptyMessage(InlineIconId) },
        inlineContent = mapOf(
            InlineIconId to InlineTextContent(
                Placeholder(
                    InlineIconSizeValue.textDp,
                    InlineIconSizeValue.textDp,
                    PlaceholderVerticalAlign.TextCenter
                ),
                children = {
                    Icon(
                        imageVector = Icons.Regular.AddCircle,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            )
        ),
        modifier = modifier,
        textAlign = TextAlign.Center
    )
}

private const val InlineIconId = "icon"
private const val InlineIconSizeValue = 18
