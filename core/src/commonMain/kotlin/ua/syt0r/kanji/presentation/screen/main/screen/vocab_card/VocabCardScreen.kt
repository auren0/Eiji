package ua.syt0r.kanji.presentation.screen.main.screen.vocab_card

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowLeft
import io.github.composefluent.icons.filled.CaretDown
import ua.syt0r.kanji.presentation.common.ui.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import ua.syt0r.kanji.presentation.common.ui.Icon
import ua.syt0r.kanji.presentation.common.ui.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import ua.syt0r.kanji.Res
import ua.syt0r.kanji.core.user_data.database.VocabCardData
import ua.syt0r.kanji.presentation.common.AppCheckBox
import ua.syt0r.kanji.presentation.common.AppDropdownMenu
import ua.syt0r.kanji.presentation.common.AppDropdownMenuItem
import ua.syt0r.kanji.presentation.common.AppListItem
import ua.syt0r.kanji.presentation.common.ui.EijiTextField
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.pressScale
import ua.syt0r.kanji.presentation.common.ui.EijiCard
import ua.syt0r.kanji.presentation.common.ui.FancyLoading
import ua.syt0r.kanji.presentation.dialog.SaveWordDialog
import ua.syt0r.kanji.presentation.getMultiplatformViewModel
import ua.syt0r.kanji.presentation.screen.main.MainNavigationState
import ua.syt0r.kanji.presentation.screen.main.screen.vocab_card.VocabCardScreenContract.ScreenState
import ua.syt0r.kanji.presentation.screen.main.screen.vocab_card.VocabCardScreenContract.VocabCardResultStorage
import ua.syt0r.kanji.vocab_card_action_add
import ua.syt0r.kanji.vocab_card_action_edit
import ua.syt0r.kanji.vocab_card_action_save
import ua.syt0r.kanji.vocab_card_dictionary_meaning
import ua.syt0r.kanji.vocab_card_kana
import ua.syt0r.kanji.vocab_card_kanji
import ua.syt0r.kanji.vocab_card_meaning
import ua.syt0r.kanji.vocab_card_title

@Composable
fun VocabCardScreen(
    navigationState: MainNavigationState,
    screenMode: VocabCardScreenMode,
    cardData: SuggestedVocabCardData
) {

    LaunchedEffect(Unit) {
        VocabCardResultStorage.resetResult()
    }

    val viewModel = getMultiplatformViewModel<VocabCardScreenContract.ViewModel>(
        screenMode,
        cardData
    )
    val screenState = viewModel.state.collectAsState()
    ScreenUI(
        screenState = screenState,
        navigateBack = { navigationState.navigateBack() },
        setResultAndLeave = { result ->
            VocabCardResultStorage.setResult(result)
            navigationState.navigateBack()
        }
    )

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScreenUI(
    screenState: State<ScreenState>,
    navigateBack: () -> Unit,
    setResultAndLeave: (VocabCardEditResult) -> Unit
) {

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.vocab_card_title),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(Icons.Regular.ArrowLeft, null)
                    }
                }
            )
        }
    ) {

        ScreenContent(it, screenState) { screenState ->

            val labelStyle = MaterialTheme.typography.labelMedium
            val textFieldModifier = Modifier.fillMaxWidth()

            EijiCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.ContentPadding)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Dimens.CardPadding),
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
                ) {
                    CompactCheckBoxRow(
                        text = stringResource(Res.string.vocab_card_kanji),
                        checked = screenState.kanjiEnabled
                    )

                    EijiTextField(
                        value = screenState.kanji.value,
                        onValueChange = { screenState.kanji.value = it },
                        readOnly = screenState.kanjiEnabled.value.not(),
                        singleLine = false,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        trailingContent = {
                            ReadingSuggestionButton(
                                fieldValue = screenState.kanji,
                                options = screenState.kanjiOptions,
                                enabled = screenState.kanjiOptions.isNotEmpty()
                            )
                        },
                        modifier = textFieldModifier
                    )

                    Text(
                        text = stringResource(Res.string.vocab_card_kana),
                        style = labelStyle,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = Dimens.SpacingSmall)
                    )

                    EijiTextField(
                        value = screenState.kana.value,
                        onValueChange = { screenState.kana.value = it },
                        singleLine = false,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        trailingContent = {
                            ReadingSuggestionButton(
                                fieldValue = screenState.kana,
                                options = screenState.kanaOptions,
                                enabled = screenState.kanaOptions.isNotEmpty()
                            )
                        },
                        modifier = textFieldModifier
                    )

                    Text(
                        text = stringResource(Res.string.vocab_card_meaning),
                        style = labelStyle,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = Dimens.SpacingSmall)
                    )

                    val meaning = screenState.meaningData.selectedMeaning
                    val readOnly = screenState.meaningData.useDictionaryMeaning.value
                    EijiTextField(
                        value = meaning.value,
                        onValueChange = { meaning.value = it },
                        readOnly = readOnly,
                        singleLine = false,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        trailingContent = {
                            MeaningSuggestionButton(
                                fieldValue = meaning,
                                options = screenState.meaningData.meaningOptions,
                                readOnly = readOnly
                            )
                        },
                        modifier = textFieldModifier
                    )

                    if (screenState.meaningData.dictionaryMeaning != null) {
                        CompactCheckBoxRow(
                            text = stringResource(Res.string.vocab_card_dictionary_meaning),
                            checked = screenState.meaningData.useDictionaryMeaning
                        )
                    }
                }
            }


            Spacer(Modifier.weight(1f))

            var vocabCardDataForSaving by remember { mutableStateOf<VocabCardData?>(null) }
            vocabCardDataForSaving?.let {
                SaveWordDialog(
                    cardData = it,
                    onDismissRequest = { vocabCardDataForSaving = null },
                    onSaved = navigateBack
                )
            }


            val cardState = screenState.cardState.value

            if (cardState is VocabCardEditState.Invalid) {
                Text(
                    text = stringResource(cardState.message),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(
                            horizontal = Dimens.ContentPadding,
                            vertical = Dimens.SpacingMid
                        )
                        .fillMaxWidth()
                        .wrapContentWidth()
                )
            }

            val submitInteraction = remember { MutableInteractionSource() }
            Button(
                onClick = {
                    cardState as VocabCardEditState.Valid
                    when (val mode = screenState.mode) {
                        VocabCardScreenMode.Save -> {
                            vocabCardDataForSaving = cardState.cardData
                        }

                        is VocabCardScreenMode.Edit -> {
                            val result = VocabCardEditResult.Existing(
                                cardData = cardState.cardData,
                                dictionaryMeaning = cardState.dictionaryMeaning,
                                index = mode.index
                            )
                            setResultAndLeave(result)
                        }

                        VocabCardScreenMode.New -> {
                            val result = VocabCardEditResult.New(
                                cardData = cardState.cardData,
                                dictionaryMeaning = cardState.dictionaryMeaning
                            )
                            setResultAndLeave(result)
                        }
                    }

                },
                enabled = cardState is VocabCardEditState.Valid,
                interactionSource = submitInteraction,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.ContentPadding)
                    .padding(top = Dimens.SpacingBig)
                    .height(48.dp)
                    .pressScale(submitInteraction, pressedScale = 0.98f),
                shape = RoundedCornerShape(Dimens.RadiusMedium)
            ) {
                val text = when (screenState.mode) {
                    VocabCardScreenMode.Save -> stringResource(
                        Res.string.vocab_card_action_save
                    )

                    is VocabCardScreenMode.Edit -> stringResource(
                        Res.string.vocab_card_action_edit
                    )

                    VocabCardScreenMode.New -> stringResource(
                        Res.string.vocab_card_action_add
                    )
                }
                Text(text)

            }

        }

    }

}

@Composable
private fun CompactCheckBoxRow(
    text: String,
    checked: MutableState<Boolean>
) {

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.RadiusSmall))
            .clickable { checked.value = checked.value.not() }
            .padding(vertical = Dimens.SpacingSmall)
    ) {

        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )

        AppCheckBox(checked = checked.value)

    }
}

@Composable
private fun ReadingSuggestionButton(
    fieldValue: MutableState<String>,
    options: List<VocabCardReadingSuggestion>,
    enabled: Boolean = true
) {

    var expand by remember { mutableStateOf(false) }

    IconButton(
        onClick = { expand = true },
        enabled = options.isNotEmpty() && enabled
    ) {
        Icon(Icons.Filled.CaretDown, null)

        AppDropdownMenu(
            expanded = expand,
            onDismissRequest = { expand = false }
        ) {
            options.forEach {
                AppDropdownMenuItem(
                    onClick = {
                        fieldValue.value = it.reading
                        expand = false
                    }
                ) {
                    when {
                        it.matchingReadings.isEmpty() -> Text(it.reading)
                        else -> Text("${it.reading} [${it.matchingReadings.joinToString()}]")
                    }

                }
            }
        }
    }

}

@Composable
private fun MeaningSuggestionButton(
    fieldValue: MutableState<String>,
    options: List<String>,
    readOnly: Boolean
) {

    var expand by remember { mutableStateOf(false) }

    IconButton(
        onClick = { expand = true },
        enabled = options.isNotEmpty() && !readOnly
    ) {
        Icon(Icons.Filled.CaretDown, null)

        AppDropdownMenu(
            expanded = expand,
            onDismissRequest = { expand = false }
        ) {
            options.forEach {
                AppDropdownMenuItem(
                    onClick = {
                        fieldValue.value = it
                        expand = false
                    }
                ) {
                    Text(it)
                }
            }
        }
    }

}


@Composable
private fun ScreenContent(
    scaffoldPaddings: PaddingValues,
    state: State<ScreenState>,
    content: @Composable ColumnScope.(ScreenState.Loaded) -> Unit
) {
    Crossfade(
        targetState = state.value,
        animationSpec = Motion.tweenSpec(),
        label = "VocabCardScreenState",
        modifier = Modifier
            .padding(scaffoldPaddings)
            .fillMaxSize()
    ) {

        when (it) {
            ScreenState.Loading -> FancyLoading(Modifier.fillMaxSize().wrapContentWidth())
            is ScreenState.Loaded -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentWidth()
                    .widthIn(max = Dimens.CompactContentWidth)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = Dimens.SpacingBig)
            ) {
                content(it)
            }
        }

    }
}