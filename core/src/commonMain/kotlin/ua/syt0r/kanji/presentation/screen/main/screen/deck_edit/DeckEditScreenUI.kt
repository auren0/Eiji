package ua.syt0r.kanji.presentation.screen.main.screen.deck_edit

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowLeft
import io.github.composefluent.icons.regular.Add
import io.github.composefluent.icons.filled.AddCircle
import io.github.composefluent.icons.filled.DismissCircle
import io.github.composefluent.icons.regular.Checkmark
import io.github.composefluent.icons.regular.Delete
import io.github.composefluent.icons.regular.Save
import androidx.compose.material3.ExperimentalMaterial3Api
import ua.syt0r.kanji.presentation.common.ui.FloatingActionButton
import ua.syt0r.kanji.presentation.common.ui.Icon
import ua.syt0r.kanji.presentation.common.ui.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import ua.syt0r.kanji.presentation.common.ExtraListSpacerState
import ua.syt0r.kanji.presentation.common.MultiplatformBackHandler
import ua.syt0r.kanji.presentation.common.rememberExtraListSpacerState
import ua.syt0r.kanji.presentation.common.resources.string.StringResolveScope
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.LocalReducedMotion
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.extraColorScheme
import ua.syt0r.kanji.presentation.common.theme.pressScale
import ua.syt0r.kanji.presentation.common.ui.EijiCard
import ua.syt0r.kanji.presentation.common.ui.FancyLoading
import ua.syt0r.kanji.presentation.screen.main.screen.deck_edit.DeckEditScreenContract.ScreenState
import ua.syt0r.kanji.presentation.screen.main.screen.deck_edit.ui.DeckEditLeaveConfirmationDialog
import ua.syt0r.kanji.presentation.screen.main.screen.deck_edit.ui.DeckEditUnknownCharactersDialog
import ua.syt0r.kanji.presentation.screen.main.screen.deck_edit.ui.DeleteDeckDialog
import ua.syt0r.kanji.presentation.screen.main.screen.deck_edit.ui.LetterDeckEditingUI
import ua.syt0r.kanji.presentation.screen.main.screen.deck_edit.ui.SaveDeckDialog
import ua.syt0r.kanji.presentation.screen.main.screen.deck_edit.ui.VocabDeckEditingUI

@Composable
fun DeckEditScreenUI(
    configuration: DeckEditScreenConfiguration,
    state: State<ScreenState>,
    navigateBack: () -> Unit,
    submitSearch: (String) -> Unit,
    dismissSearchResult: () -> Unit,
    onItemClick: (DeckEditListItem) -> Unit,
    toggleRemoval: (DeckEditListItem) -> Unit,
    editItem: (VocabDeckEditListItem) -> Unit,
    saveChanges: () -> Unit,
    deleteDeck: () -> Unit,
    addNewVocabCardClick: () -> Unit,
    onCompleted: (ScreenState.Completed) -> Unit
) {

    val snackbarHostState = remember { SnackbarHostState() }
    val extraListSpacerState = rememberExtraListSpacerState()

    var showLeaveConfirmationDialog by remember { mutableStateOf(false) }
    if (showLeaveConfirmationDialog) {
        DeckEditLeaveConfirmationDialog(
            onDismissRequest = { showLeaveConfirmationDialog = false },
            onConfirmation = navigateBack
        )
    }

    var showDeleteConfirmationDialog by remember { mutableStateOf(false) }
    if (showDeleteConfirmationDialog) {
        DeleteDeckDialog(
            configuration = configuration as DeckEditScreenConfiguration.EditExisting,
            onDismissRequest = { showDeleteConfirmationDialog = false },
            onDeleteConfirmed = {
                deleteDeck()
                showDeleteConfirmationDialog = false
            }
        )
    }

    val shouldHandleBackClick by remember {
        derivedStateOf {
            state.value.let { it as? ScreenState.Loaded }?.confirmExit?.value ?: false
        }
    }

    if (shouldHandleBackClick) {
        MultiplatformBackHandler { showLeaveConfirmationDialog = true }
    }

    Scaffold(
        topBar = {
            Toolbar(
                state = state,
                configuration = configuration,
                navigateUp = {
                    if (shouldHandleBackClick) {
                        showLeaveConfirmationDialog = true
                    } else {
                        navigateBack()
                    }
                },
                onDeleteClick = { showDeleteConfirmationDialog = true },
                addNewVocabCardClick = addNewVocabCardClick
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->

        val reducedMotion = LocalReducedMotion.current
        val transition = updateTransition(
            targetState = state.value,
            label = "State Update Transition"
        )
        transition.AnimatedContent(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            transitionSpec = { Motion.fadeTransition(reducedMotion = reducedMotion) },
            contentKey = { it::class }
        ) { screenState ->

            when (screenState) {
                ScreenState.Loading,
                ScreenState.Deleting,
                ScreenState.SavingChanges -> FancyLoading(Modifier.fillMaxSize().wrapContentSize())

                is ScreenState.Loaded -> {
                    LoadedState(
                        screenState = screenState,
                        extraListSpacerState = extraListSpacerState,
                        onInputSubmit = submitSearch,
                        dismissSearchResult = dismissSearchResult,
                        onItemClick = onItemClick,
                        toggleRemoval = toggleRemoval,
                        editItem = editItem,
                        onSaveConfirmed = saveChanges
                    )
                }

                is ScreenState.Completed -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().wrapContentWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(resolveString { deckEdit.completeMessage })
                        Icon(
                            imageVector = Icons.Regular.Checkmark,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .background(MaterialTheme.extraColorScheme.success, CircleShape)
                                .size(24.dp)
                                .padding(2.dp)
                        )
                    }
                    LaunchedEffect(Unit) {
                        delay(600)
                        onCompleted(screenState)
                    }
                }

            }

        }

    }

}

private data class ToolbarButtonsState(
    val showVocabReadingSwapButton: Boolean,
    val showDeckDeleteButton: Boolean,
    val showNewVocabCardButton: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Toolbar(
    state: State<ScreenState>,
    configuration: DeckEditScreenConfiguration,
    navigateUp: () -> Unit,
    onDeleteClick: () -> Unit,
    addNewVocabCardClick: () -> Unit
) {

    TopAppBar(
        title = {
            Text(
                text = resolveString {
                    when (configuration) {
                        is DeckEditScreenConfiguration.LetterDeck.Edit,
                        is DeckEditScreenConfiguration.VocabDeck.Edit -> deckEdit.ediTitle

                        is DeckEditScreenConfiguration.LetterDeck,
                        is DeckEditScreenConfiguration.VocabDeck -> deckEdit.createTitle
                    }
                }
            )
        },
        navigationIcon = {
            IconButton(onClick = navigateUp) {
                Icon(
                    imageVector = Icons.Regular.ArrowLeft,
                    contentDescription = null
                )
            }
        },
        actions = {
            val toolbarButtonsState by remember {
                derivedStateOf {
                    val isLoaded = state.value is ScreenState.Loaded
                    ToolbarButtonsState(
                        showVocabReadingSwapButton = isLoaded &&
                                configuration is DeckEditScreenConfiguration.VocabDeck,
                        showDeckDeleteButton = isLoaded &&
                                configuration is DeckEditScreenConfiguration.EditExisting,
                        showNewVocabCardButton = isLoaded &&
                                configuration is DeckEditScreenConfiguration.VocabDeck
                    )
                }
            }
            if (toolbarButtonsState.showNewVocabCardButton) {
                IconButton(addNewVocabCardClick) {
                    Icon(Icons.Regular.Add, null)
                }
            }
            if (toolbarButtonsState.showDeckDeleteButton) {
                IconButton(onDeleteClick) {
                    Icon(Icons.Regular.Delete, null)
                }
            }
        }
    )
}

@Composable
private fun LoadedState(
    screenState: ScreenState.Loaded,
    extraListSpacerState: ExtraListSpacerState,
    onInputSubmit: (String) -> Unit,
    dismissSearchResult: () -> Unit,
    onItemClick: (DeckEditListItem) -> Unit,
    toggleRemoval: (DeckEditListItem) -> Unit,
    editItem: (VocabDeckEditListItem) -> Unit,
    onSaveConfirmed: () -> Unit
) {

    var showTitleInputDialog by remember { mutableStateOf(false) }
    if (showTitleInputDialog) {
        SaveDeckDialog(
            title = screenState.title,
            onConfirm = onSaveConfirmed,
            onDismissRequest = { showTitleInputDialog = false }
        )
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        when (screenState) {
            is ScreenState.LetterDeckEditing -> {
                LetterDeckEditingUI(
                    screenState = screenState,
                    extraListSpacerState = extraListSpacerState,
                    submitSearch = onInputSubmit,
                    onItemClick = onItemClick,
                    toggleRemoval = toggleRemoval
                )

                screenState.lastSearchResult.value
                    ?.takeIf { it.unknownCharacters.isNotEmpty() }
                    ?.let {
                        DeckEditUnknownCharactersDialog(
                            characters = it.unknownCharacters,
                            onDismissRequest = dismissSearchResult
                        )
                    }
            }

            is ScreenState.VocabDeckEditing -> {
                VocabDeckEditingUI(
                    screenState = screenState,
                    extraListSpacerState = extraListSpacerState,
                    onItemClick = onItemClick,
                    toggleRemoval = toggleRemoval,
                    editItem = editItem
                )
            }
        }

        val shouldShow = remember {
            derivedStateOf {
                val letterEditingState = screenState as? ScreenState.LetterDeckEditing
                letterEditingState?.searching?.value?.not() ?: true
            }
        }

        val reducedMotion = LocalReducedMotion.current
        AnimatedVisibility(
            visible = shouldShow.value,
            enter = if (reducedMotion) fadeIn(Motion.tweenSpec(reducedMotion = true)) else scaleIn(
                Motion.tweenSpec(Motion.FastDurationMs, Motion.EmphasizedDecelerate, false)
            ),
            exit = if (reducedMotion) fadeOut(Motion.tweenSpec(reducedMotion = true)) else scaleOut(
                Motion.tweenSpec(Motion.FastDurationMs, reducedMotion = false)
            ),
            modifier = Modifier.align(Alignment.BottomEnd)
        ) {
            val fabInteractionSource = remember { MutableInteractionSource() }
            FloatingActionButton(
                modifier = Modifier
                    .padding(Dimens.ContentPadding)
                    .pressScale(fabInteractionSource, pressedScale = 0.94f)
                    .onGloballyPositioned { extraListSpacerState.updateOverlay(it) },
                interactionSource = fabInteractionSource,
                shape = RoundedCornerShape(Dimens.RadiusCard),
                onClick = { showTitleInputDialog = true },
                content = { Icon(Icons.Regular.Save, null) }
            )
        }

    }

}

interface DeckEditingMode {
    val icon: ImageVector
    val titleResolver: StringResolveScope<String>
}

@Composable
fun <T : DeckEditingMode> DeckEditingModeSelector(
    selectedMode: MutableState<T>,
    availableOptions: List<T>
) {

    EijiCard(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentWidth(align = Alignment.Start)
    ) {
        Row(
            modifier = Modifier
                .height(IntrinsicSize.Min)
                .width(IntrinsicSize.Min)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            availableOptions.forEach {
                val isSelected = selectedMode.value == it
                val interactionSource = remember { MutableInteractionSource() }
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                    animationSpec = Motion.tweenSpec(ms = Motion.FastDurationMs),
                    label = "deckEditModeBg"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = Motion.tweenSpec(ms = Motion.FastDurationMs),
                    label = "deckEditModeContent"
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .pressScale(interactionSource, pressedScale = 0.97f)
                        .clip(RoundedCornerShape(Dimens.RadiusMedium))
                        .background(bgColor)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = LocalIndication.current,
                            onClick = { selectedMode.value = it }
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .wrapContentSize(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(it.icon, null, tint = contentColor)
                    Text(
                        text = resolveString(it.titleResolver),
                        style = MaterialTheme.typography.labelLarge,
                        color = contentColor
                    )
                }
            }
        }
    }

}

@Composable
fun DeckEditItemActionIndicator(
    action: State<DeckEditItemAction>,
    modifier: Modifier = Modifier
) {
    when (action.value) {
        DeckEditItemAction.Nothing -> {}
        DeckEditItemAction.Add -> Icon(
            imageVector = Icons.Filled.AddCircle,
            contentDescription = null,
            modifier = modifier.background(MaterialTheme.colorScheme.onError, CircleShape),
            tint = MaterialTheme.extraColorScheme.success
        )

        DeckEditItemAction.Remove -> Icon(
            imageVector = Icons.Filled.DismissCircle,
            contentDescription = null,
            modifier = modifier.background(MaterialTheme.colorScheme.onError, CircleShape),
            tint = MaterialTheme.colorScheme.error
        )
    }
}
