package ua.syt0r.kanji.presentation.screen.main.screen.deck_edit.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.Dismiss
import io.github.composefluent.icons.regular.DeveloperBoard
import io.github.composefluent.icons.regular.Search
import ua.syt0r.kanji.presentation.common.ui.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ua.syt0r.kanji.presentation.common.CollapsibleContainer
import ua.syt0r.kanji.presentation.common.ExtraListSpacerState
import ua.syt0r.kanji.presentation.common.rememberCollapsibleContainerState
import ua.syt0r.kanji.presentation.common.resources.string.StringResolveScope
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.LocalReducedMotion
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.snapSizeTransform
import ua.syt0r.kanji.presentation.screen.main.screen.deck_edit.DeckEditItemActionIndicator
import ua.syt0r.kanji.presentation.screen.main.screen.deck_edit.DeckEditListItem
import ua.syt0r.kanji.presentation.screen.main.screen.deck_edit.DeckEditScreenContract.ScreenState
import ua.syt0r.kanji.presentation.screen.main.screen.deck_edit.DeckEditingMode
import ua.syt0r.kanji.presentation.screen.main.screen.deck_edit.DeckEditingModeSelector
import ua.syt0r.kanji.presentation.screen.main.screen.deck_edit.LetterDeckEditListItem


@Composable
fun LetterDeckEditingUI(
    screenState: ScreenState.LetterDeckEditing,
    extraListSpacerState: ExtraListSpacerState,
    submitSearch: (String) -> Unit,
    onItemClick: (DeckEditListItem) -> Unit,
    toggleRemoval: (DeckEditListItem) -> Unit,
) {

    val deckEditingMode = rememberSaveable { mutableStateOf(LetterDeckEditingMode.Search) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {

        val collapsibleContainerState = rememberCollapsibleContainerState()

        CollapsibleContainer(collapsibleContainerState) {

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {

                DeckEditingModeSelector(
                    selectedMode = deckEditingMode,
                    availableOptions = listOf(
                        LetterDeckEditingMode.Search,
                        LetterDeckEditingMode.Removal
                    )
                )

                val reducedMotion = LocalReducedMotion.current
                AnimatedContent(
                    targetState = deckEditingMode.value,
                    transitionSpec = {
                        Motion.fadeTransition(ms = Motion.FastDurationMs, reducedMotion = reducedMotion) using
                            snapSizeTransform()
                    },
                    label = "LetterDeckEditMode",
                    modifier = Modifier.fillMaxWidth()
                ) {
                    when (it) {
                        LetterDeckEditingMode.Search -> {
                            CharacterInputField(
                                isEnabled = !screenState.searching.value,
                                onInputSubmit = submitSearch
                            )
                        }

                        LetterDeckEditingMode.Removal,
                        LetterDeckEditingMode.ResetSrs -> Box(Modifier.fillMaxWidth()) // To avoid expand animation
                    }
                }

            }

        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(50.dp),
            modifier = Modifier.fillMaxWidth()
                .onGloballyPositioned { extraListSpacerState.updateList(it) }
                .nestedScroll(collapsibleContainerState.nestedScrollConnection)
        ) {

            items(screenState.listState.value) {
                ListItem(
                    item = it,
                    onClick = {
                        when (deckEditingMode.value) {
                            LetterDeckEditingMode.Search -> onItemClick(it)
                            LetterDeckEditingMode.Removal -> toggleRemoval(it)
                            LetterDeckEditingMode.ResetSrs -> TODO()
                        }
                    }
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                extraListSpacerState.ExtraSpacer()
            }

        }

    }

}

private enum class LetterDeckEditingMode(
    override val icon: ImageVector,
    override val titleResolver: StringResolveScope<String>
) : DeckEditingMode {
    Search(
        icon = Icons.Regular.Search,
        titleResolver = { deckEdit.editingModeSearchTitle }
    ),
    Removal(
        icon = Icons.Regular.Dismiss,
        titleResolver = { deckEdit.editingModeRemovalTitle }
    ),
    ResetSrs(
        icon = Icons.Regular.DeveloperBoard,
        titleResolver = { TODO() }
    )
}

@Composable
private fun CharacterInputField(
    isEnabled: Boolean,
    onInputSubmit: (String) -> Unit
) {

    var enteredText by remember { mutableStateOf("") }
    val interactionSource = remember { MutableInteractionSource() }

    val softwareKeyboardController = LocalSoftwareKeyboardController.current
    val handleSubmit: () -> Unit = {
        onInputSubmit(enteredText)
        enteredText = ""
        softwareKeyboardController?.hide()
    }

    var isInputFocused by remember { mutableStateOf(false) }
    val reducedMotion = LocalReducedMotion.current
    val borderColor by animateColorAsState(
        targetValue = if (isInputFocused) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
        },
        animationSpec = Motion.tweenSpec(ms = Motion.FastDurationMs),
        label = "deckEditInputBorder"
    )

    val textColor = MaterialTheme.colorScheme.onSurface
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.RadiusCard),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(Dimens.DividerThickness, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(
                onClick = { enteredText = "" }
            ) {
                Icon(Icons.Regular.Dismiss, null)
            }

            Box(modifier = Modifier.weight(1f)) {

                BasicTextField(
                    value = enteredText,
                    onValueChange = { enteredText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isInputFocused = it.isFocused },
                    maxLines = 1,
                    singleLine = true,
                    interactionSource = interactionSource,
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = textColor),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions { handleSubmit() }
                )

                androidx.compose.animation.AnimatedVisibility(
                    visible = !isInputFocused && enteredText.isEmpty(),
                    enter = fadeIn(Motion.tweenSpec(Motion.FastDurationMs, reducedMotion = reducedMotion)),
                    exit = fadeOut(Motion.tweenSpec(Motion.FastDurationMs, reducedMotion = reducedMotion))
                ) {
                    Text(
                        text = resolveString { deckEdit.searchHint },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                    )
                }

            }

            IconButton(
                onClick = handleSubmit,
                enabled = isEnabled
            ) {
                Icon(Icons.Regular.Search, null, tint = MaterialTheme.colorScheme.primary)
            }

        }
    }

}

@Composable
private fun LazyGridItemScope.ListItem(
    item: LetterDeckEditListItem,
    onClick: () -> Unit
) {

    Box(
        modifier = Modifier.animateItem()
            .clip(MaterialTheme.shapes.medium)
            .aspectRatio(1f)
            .clickable(onClick = onClick)
    ) {

        Text(
            text = item.character,
            modifier = Modifier.align(Alignment.Center),
            fontSize = 32.sp
        )

        DeckEditItemActionIndicator(
            action = item.action,
            modifier = Modifier.align(Alignment.BottomEnd)
        )

    }

}
