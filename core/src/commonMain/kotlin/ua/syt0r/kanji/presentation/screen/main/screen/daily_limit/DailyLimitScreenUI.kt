package ua.syt0r.kanji.presentation.screen.main.screen.daily_limit

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowLeft
import io.github.composefluent.icons.regular.Checkmark
import io.github.composefluent.icons.regular.Save
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import ua.syt0r.kanji.presentation.common.ui.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import ua.syt0r.kanji.presentation.common.rememberExtraListSpacerState
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.LocalReducedMotion
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.extraColorScheme
import ua.syt0r.kanji.presentation.common.theme.pressScale
import ua.syt0r.kanji.presentation.common.theme.snapSizeTransform
import ua.syt0r.kanji.presentation.common.theme.snapToBiggerSizeTransform
import ua.syt0r.kanji.presentation.common.ui.EijiCard
import ua.syt0r.kanji.presentation.common.ui.FancyLoading
import ua.syt0r.kanji.presentation.common.ui.SectionHeader
import ua.syt0r.kanji.presentation.screen.main.screen.daily_limit.DailyLimitScreenContract.ScreenState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyLimitScreenUI(
    state: State<ScreenState>,
    saveChanges: () -> Unit,
    navigateBack: () -> Unit,
) {

    val strings = resolveString { dailyLimit }

    ScreenLayout(
        state = state,
        topBarContent = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(Icons.Regular.ArrowLeft, null)
                    }
                }
            )
        },
        loadingStateContent = { FancyLoading(Modifier.fillMaxSize().wrapContentSize()) },
        loadedStateContent = { screenState ->

            EijiCard(modifier = Modifier.fillMaxWidth()) {
                val toggleInteraction = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pressScale(toggleInteraction, pressedScale = 0.985f)
                        .clickable(
                            interactionSource = toggleInteraction,
                            indication = LocalIndication.current,
                            onClick = { screenState.enabled.run { value = !value } }
                        )
                        .padding(Dimens.CardPadding),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = strings.enableSwitchTitle,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = strings.enableSwitchDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = screenState.enabled.value,
                        onCheckedChange = { screenState.enabled.value = it }
                    )
                }
            }

            CategoryContainer(
                title = strings.lettersSectionTitle,
                combinedLimit = screenState.isLetterLimitCombined,
            ) { selectedCombinedLimit ->

                when {
                    selectedCombinedLimit -> {
                        InputColumn(
                            limitItem = screenState.letterCombined
                        )
                    }

                    else -> {
                        screenState.letterSeparate.forEach { (practiceType, limitItem) ->
                            InputColumn(
                                title = resolveString(practiceType.titleResolver),
                                limitItem = limitItem
                            )
                        }
                    }
                }

            }

            CategoryContainer(
                title = strings.vocabSectionTitle,
                combinedLimit = screenState.isVocabLimitCombined,
            ) { selectedCombinedLimit ->

                when {
                    selectedCombinedLimit -> {
                        InputColumn(
                            limitItem = screenState.vocabCombined
                        )
                    }

                    else -> {
                        screenState.vocabSeparate.forEach { (practiceType, limitItem) ->
                            InputColumn(
                                title = resolveString(practiceType.titleResolver),
                                limitItem = limitItem
                            )
                        }
                    }
                }
            }
        },
        loadedStateFabContent = {
            val fabInteractionSource = remember { MutableInteractionSource() }
            ExtendedFloatingActionButton(
                onClick = saveChanges,
                interactionSource = fabInteractionSource,
                shape = RoundedCornerShape(Dimens.RadiusCard),
                modifier = Modifier.pressScale(fabInteractionSource, pressedScale = 0.95f),
                text = { Text(text = strings.button) },
                icon = { Icon(Icons.Regular.Save, null) }
            )
        },
        savingStateContent = { FancyLoading(Modifier.fillMaxSize().wrapContentSize()) },
        doneStateContent = {
            Row(
                modifier = Modifier.fillMaxSize().wrapContentSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = strings.changesSavedMessage
                )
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
                delay(1000)
                navigateBack()
            }
        }
    )

}


@Composable
private fun ScreenLayout(
    state: State<ScreenState>,
    topBarContent: @Composable () -> Unit,
    loadingStateContent: @Composable () -> Unit,
    loadedStateContent: @Composable ColumnScope.(ScreenState.Loaded) -> Unit,
    loadedStateFabContent: @Composable (ScreenState.Loaded) -> Unit,
    savingStateContent: @Composable () -> Unit,
    doneStateContent: @Composable () -> Unit,
) {

    val extraListSpacerState = rememberExtraListSpacerState()
    val reducedMotion = LocalReducedMotion.current

    Scaffold(
        topBar = { topBarContent() },
        floatingActionButton = {
            FabContainer(
                state = state,
                modifier = Modifier.onGloballyPositioned {
                    extraListSpacerState.updateOverlay(it)
                },
                content = loadedStateFabContent
            )
        }
    ) { paddingValues ->

        AnimatedContent(
            targetState = state.value,
            transitionSpec = {
                Motion.fadeTransition(reducedMotion = reducedMotion) using snapSizeTransform()
            },
            label = "DailyLimitState",
            modifier = Modifier.padding(paddingValues)
        ) { screenState ->

            when (screenState) {
                ScreenState.Loading -> loadingStateContent()
                is ScreenState.Loaded -> {

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .onGloballyPositioned { extraListSpacerState.updateList(it) }
                            .verticalScroll(rememberScrollState())
                            .wrapContentWidth()
                            .widthIn(max = Dimens.CompactContentWidth)
                            .fillMaxWidth()
                            .padding(horizontal = Dimens.ContentPadding, vertical = Dimens.SpacingBig),
                        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSection)
                    ) {
                        loadedStateContent(screenState)
                        extraListSpacerState.ExtraSpacer()
                    }

                }

                ScreenState.Saving -> savingStateContent()
                ScreenState.Done -> doneStateContent()
            }

        }
    }

}

@Composable
private fun FabContainer(
    state: State<ScreenState>,
    modifier: Modifier,
    content: @Composable (ScreenState.Loaded) -> Unit
) {

    fun LimitItem.isValid(): Boolean {
        return new.validated.value != null && due.validated.value != null
    }

    val fabState = remember {
        derivedStateOf {
            val loadedState = state.value as? ScreenState.Loaded
                ?: return@derivedStateOf null

            val isLetterInputValid = when {
                loadedState.isLetterLimitCombined.value -> loadedState.letterCombined.isValid()
                else -> loadedState.letterSeparate.all { (_, item) -> item.isValid() }
            }

            val isVocabInputValid = when {
                loadedState.isVocabLimitCombined.value -> loadedState.vocabCombined.isValid()
                else -> loadedState.vocabSeparate.all { (_, item) -> item.isValid() }
            }

            val isInputValid = isLetterInputValid && isVocabInputValid

            loadedState to isInputValid
        }
    }

    val reducedMotion = LocalReducedMotion.current
    AnimatedContent(
        targetState = fabState.value,
        transitionSpec = {
            if (reducedMotion) {
                Motion.fadeTransition(reducedMotion = true) using snapToBiggerSizeTransform()
            } else {
                scaleIn(Motion.tweenSpec(Motion.FastDurationMs, Motion.EmphasizedDecelerate, false)) togetherWith
                    scaleOut(Motion.tweenSpec(Motion.FastDurationMs, reducedMotion = false)) using
                    snapToBiggerSizeTransform()
            }
        },
        label = "DailyLimitFab",
        modifier = modifier
    ) {
        if (it == null || !it.second) return@AnimatedContent
        content(it.first)
    }

}

@Composable
private fun CategoryContainer(
    title: String,
    combinedLimit: MutableState<Boolean>,
    content: @Composable (ColumnScope.(isCombinedLimit: Boolean) -> Unit)
) {
    val reducedMotion = LocalReducedMotion.current

    Column(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(title = title)

        EijiCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                val switchInteraction = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pressScale(switchInteraction, pressedScale = 0.985f)
                        .clickable(
                            interactionSource = switchInteraction,
                            indication = LocalIndication.current,
                            onClick = { combinedLimit.run { value = !value } }
                        )
                        .padding(Dimens.CardPadding),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = resolveString { dailyLimit.combinedLimitSwitchTitle },
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = resolveString { dailyLimit.combinedLimitSwitchDescription },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = combinedLimit.value,
                        onCheckedChange = { combinedLimit.value = it }
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = Dimens.CardPadding),
                    thickness = Dimens.DividerThickness,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                )

                AnimatedContent(
                    targetState = combinedLimit.value,
                    transitionSpec = { Motion.fadeTransition(reducedMotion = reducedMotion) },
                    label = "DailyLimitCombined"
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingLarge),
                        modifier = Modifier.padding(Dimens.CardPadding)
                    ) {
                        content(it)
                    }
                }
            }
        }
    }
}

@Composable
private fun InputColumn(
    title: String? = null,
    limitItem: LimitItem
) {

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
    ) {

        title?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        LimitInputRow(
            indicatorColor = MaterialTheme.extraColorScheme.new,
            label = resolveString { dailyLimit.newLabel },
            input = limitItem.new.input,
            validatedValue = limitItem.new.validated
        )

        LimitInputRow(
            indicatorColor = MaterialTheme.extraColorScheme.due,
            label = resolveString { dailyLimit.dueLabel },
            input = limitItem.due.input,
            validatedValue = limitItem.due.validated
        )

    }

}

@Composable
private fun LimitInputRow(
    indicatorColor: Color,
    label: String,
    input: MutableState<String>,
    validatedValue: State<Int?>
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
    ) {

        Box(
            modifier = Modifier
                .fillMaxHeight(0.75f)
                .width(4.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(indicatorColor)
        )

        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )

        val borderColor = when (validatedValue.value) {
            null -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)
        }

        Surface(
            modifier = Modifier.width(108.dp),
            shape = RoundedCornerShape(Dimens.RadiusMedium),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.5.dp, borderColor)
        ) {
            BasicTextField(
                value = input.value,
                onValueChange = { input.value = it },
                maxLines = 1,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                textStyle = LocalTextStyle.current.copy(
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            )
        }

    }
}
