package ua.syt0r.kanji.presentation.screen.main.screen.home.screen.general_dashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.LinearProgressIndicator
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowDownload
import io.github.composefluent.icons.regular.BookSearch
import io.github.composefluent.icons.regular.ChevronRight
import io.github.composefluent.icons.regular.MoreVertical
import io.github.composefluent.icons.regular.Checkmark
import io.github.composefluent.icons.regular.QuestionCircle
import io.github.composefluent.icons.regular.ReOrderDotsVertical
import io.github.composefluent.icons.regular.Edit
import io.github.composefluent.icons.regular.Clock
import io.github.composefluent.icons.regular.HatGraduation
import io.github.composefluent.icons.regular.Settings
import io.github.composefluent.icons.regular.Share
import ua.syt0r.kanji.presentation.common.ui.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import sh.calvin.reorderable.ReorderableColumn
import ua.syt0r.kanji.Res
import ua.syt0r.kanji.core.launchOnInvoke
import ua.syt0r.kanji.core.srs.LetterPracticeType
import ua.syt0r.kanji.core.srs.VocabPracticeType
import ua.syt0r.kanji.dialog_apply
import ua.syt0r.kanji.dialog_cancel
import ua.syt0r.kanji.general_dashboard_downloads
import ua.syt0r.kanji.general_dashboard_header_reviews
import ua.syt0r.kanji.general_dashboard_header_streak_current
import ua.syt0r.kanji.general_dashboard_header_streak_longest
import ua.syt0r.kanji.general_dashboard_social
import ua.syt0r.kanji.general_dashboard_study_target_daily_limit
import ua.syt0r.kanji.general_dashboard_study_target_edit
import ua.syt0r.kanji.general_dashboard_study_target_empty
import ua.syt0r.kanji.general_dashboard_study_target_no_decks
import ua.syt0r.kanji.general_dashboard_study_target_nothing_left
import ua.syt0r.kanji.general_dashboard_study_target_title
import ua.syt0r.kanji.general_dashboard_text_analysis
import ua.syt0r.kanji.general_dashboard_tutorial
import ua.syt0r.kanji.presentation.common.AppDropdownMenu
import ua.syt0r.kanji.presentation.common.AppDropdownMenuItem
import ua.syt0r.kanji.presentation.common.AppListItem
import ua.syt0r.kanji.presentation.common.AppListItemDefaults
import ua.syt0r.kanji.presentation.common.MultiplatformDialog
import ua.syt0r.kanji.presentation.common.ScreenLetterPracticeType
import ua.syt0r.kanji.presentation.common.ScreenVocabPracticeType
import ua.syt0r.kanji.presentation.common.copyCentered
import ua.syt0r.kanji.presentation.common.theme.Dimens
import ua.syt0r.kanji.presentation.common.theme.LocalReducedMotion
import ua.syt0r.kanji.presentation.common.theme.Motion
import ua.syt0r.kanji.presentation.common.theme.pressScale
import ua.syt0r.kanji.presentation.common.theme.snapSizeTransform
import ua.syt0r.kanji.presentation.common.ui.EijiCard
import ua.syt0r.kanji.presentation.common.ui.FancyLoading
import ua.syt0r.kanji.presentation.common.ui.LocalOrientation
import ua.syt0r.kanji.presentation.common.ui.Orientation
import ua.syt0r.kanji.presentation.common.ui.SettingsRow
import ua.syt0r.kanji.presentation.common.ui.SettingsRowDivider
import ua.syt0r.kanji.presentation.screen.main.MainDestination
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.general_dashboard.GeneralDashboardScreenContract.ScreenState
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.general_dashboard.ui.TutorialDialog
import ua.syt0r.kanji.presentation.screen.main.screen.practice_common.PracticeConfigurationCard
import ua.syt0r.kanji.presentation.screen.main.screen.practice_letter.data.LetterPracticeScreenConfiguration
import ua.syt0r.kanji.presentation.screen.main.screen.practice_vocab.data.VocabPracticeScreenConfiguration
import ua.syt0r.kanji.srs_status_due
import ua.syt0r.kanji.srs_status_new
import kotlin.math.roundToInt

@Composable
fun GeneralDashboardScreenUI(
    state: State<ScreenState>,
    navigateToDailyLimitConfiguration: () -> Unit,
    navigateToCreateLetterDeck: () -> Unit,
    navigateToCreateVocabDeck: () -> Unit,
    navigateToLetterPractice: (MainDestination.LetterPractice) -> Unit,
    navigateToVocabPractice: (MainDestination.VocabPractice) -> Unit,
    downloadsClick: () -> Unit,
    socialClick: (SocialButton) -> Unit,
    textAnalysisClick: () -> Unit
) {

    var showTutorialDialog by remember { mutableStateOf(false) }
    if (showTutorialDialog) {
        TutorialDialog { showTutorialDialog = false }
    }

    ScreenLayout(state) { screenState, snackbarHostState ->

        val coroutineScope = rememberCoroutineScope()
        var showStudyTargetsEditDialog by rememberSaveable { mutableStateOf(false) }
        if (showStudyTargetsEditDialog) {
            StudyTargetsEditDialog(
                onDismissRequest = { showStudyTargetsEditDialog = false },
                state = screenState
            )
        }


        Header(screenState)

        StudyTargets(
            state = screenState,
            showEditDialog = { showStudyTargetsEditDialog = true },
            navigateToDailyLimitConfiguration = navigateToDailyLimitConfiguration,
            navigateToCreateLetterDeck = navigateToCreateLetterDeck,
            navigateToCreateVocabDeck = navigateToCreateVocabDeck,
            navigateToLetterPractice = navigateToLetterPractice,
            navigateToVocabPractice = navigateToVocabPractice,
            notifyNothingLeftToStudy = coroutineScope.launchOnInvoke {
                val message = getString(Res.string.general_dashboard_study_target_nothing_left)
                snackbarHostState.showSnackbar(message, withDismissAction = true)
            }
        )

        EijiCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                SettingsRow(
                    title = stringResource(Res.string.general_dashboard_text_analysis),
                    icon = Icons.Regular.BookSearch,
                    onClick = textAnalysisClick
                )
                SettingsRowDivider()
                SocialButton(selected = socialClick)
                SettingsRowDivider()
                SettingsRow(
                    title = stringResource(Res.string.general_dashboard_downloads),
                    icon = Icons.Regular.ArrowDownload,
                    onClick = downloadsClick
                )
                SettingsRowDivider()
                SettingsRow(
                    title = stringResource(Res.string.general_dashboard_tutorial),
                    icon = Icons.Regular.QuestionCircle,
                    onClick = { showTutorialDialog = true }
                )
            }
        }

    }

}

@Composable
private fun StudyTargetsEditDialog(
    onDismissRequest: () -> Unit,
    state: ScreenState.Loaded
) {

    var states by remember {
        mutableStateOf(state.studyTargets.value)
    }

    val toggleEnabledAtIndex = { index: Int ->
        states = states.toMutableList().apply {
            val itemState = get(index).run { copy(enabled = !enabled) }
            set(index, itemState)
        }
    }

    MultiplatformDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(stringResource(Res.string.general_dashboard_study_target_title)) },
        paddedContent = false,
        content = {
            ReorderableColumn(
                list = states.toList(),
                onSettle = { fromIndex, toIndex ->
                    states = states.toList()
                        .toMutableList()
                        .apply { add(toIndex, removeAt(fromIndex)) }
                }
            ) { index, item, _ ->
                val studyTarget = item.studyTarget
                key(studyTarget) {
                    AppListItem(
                        onClick = { toggleEnabledAtIndex(index) },
                        leadingContent = {
                            Icon(Icons.Regular.ReOrderDotsVertical, null, Modifier.draggableHandle())
                        },
                        overlineContent = { Text(stringResource(studyTarget.categoryTitle)) },
                        headlineContent = { Text(stringResource(studyTarget.typeTitleRes)) },
                        trailingContent = {
                            Switch(
                                checked = item.enabled,
                                onCheckedChange = { toggleEnabledAtIndex(index) }
                            )
                        }
                    )
                }
            }
        },
        buttons = {
            TextButton(onDismissRequest) {
                Text(stringResource(Res.string.dialog_cancel))
            }
            TextButton(
                onClick = {
                    state.studyTargets.value = states
                    onDismissRequest()
                }
            ) {
                Text(stringResource(Res.string.dialog_apply))
            }
        }
    )
}

@Composable
private fun SocialButton(selected: (SocialButton) -> Unit) {
    var showDropdown by rememberSaveable { mutableStateOf(false) }

    SettingsRow(
        title = stringResource(Res.string.general_dashboard_social),
        icon = Icons.Regular.Share,
        onClick = { showDropdown = true },
        trailingContent = {
            Box {
                AppDropdownMenu(
                    expanded = showDropdown,
                    onDismissRequest = { showDropdown = false }
                ) {
                    SocialButton.entries.forEach {
                        AppDropdownMenuItem(
                            onClick = {
                                showDropdown = false
                                selected(it)
                            },
                            content = {
                                Icon(painterResource(it.icon), null)
                                Text(stringResource(it.title))
                            }
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun StudyTargets(
    state: ScreenState.Loaded,
    showEditDialog: () -> Unit,
    navigateToDailyLimitConfiguration: () -> Unit,
    navigateToCreateLetterDeck: () -> Unit,
    navigateToCreateVocabDeck: () -> Unit,
    navigateToLetterPractice: (MainDestination.LetterPractice) -> Unit,
    navigateToVocabPractice: (MainDestination.VocabPractice) -> Unit,
    notifyNothingLeftToStudy: () -> Unit
) {

    Column(
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = stringResource(Res.string.general_dashboard_study_target_title),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            var showPopup by remember { mutableStateOf(false) }

            Spacer(Modifier.weight(1f))

            IconButton(
                onClick = { showPopup = true }
            ) {

                Icon(
                    imageVector = Icons.Regular.MoreVertical,
                    contentDescription = null
                )

                AppDropdownMenu(
                    expanded = showPopup,
                    onDismissRequest = { showPopup = false }
                ) {
                    AppDropdownMenuItem(
                        onClick = {
                            showEditDialog()
                            showPopup = false
                        }
                    ) {
                        Icon(Icons.Regular.Edit, null)
                        Text(stringResource(Res.string.general_dashboard_study_target_edit))
                    }
                    AppDropdownMenuItem(
                        onClick = {
                            navigateToDailyLimitConfiguration()
                            showPopup = false
                        }
                    ) {
                        Icon(Icons.Regular.Settings, null)
                        Text(stringResource(Res.string.general_dashboard_study_target_daily_limit))
                    }
                }

            }

        }

        val displayList = state.studyTargets.value.filter { it.enabled }

        if (displayList.isEmpty()) {
            val interactionSource = remember { MutableInteractionSource() }
            EijiCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .pressScale(interactionSource, pressedScale = 0.985f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = interactionSource,
                            indication = LocalIndication.current,
                            onClick = showEditDialog
                        )
                        .padding(Dimens.CardPadding),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
                ) {
                    Text(
                        text = stringResource(Res.string.general_dashboard_study_target_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Regular.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
            ) {
                displayList.forEach {
                    StudyTargetItem(
                        studyTargetState = it,
                        createDeck = {
                            when (it.studyTarget.practiceType) {
                                is LetterPracticeType -> navigateToCreateLetterDeck()
                                is VocabPracticeType -> navigateToCreateVocabDeck()
                            }
                        },
                        startPractice = { cards ->
                            if (cards.isEmpty()) {
                                notifyNothingLeftToStudy()
                                return@StudyTargetItem
                            }
                            when (val practiceType = it.studyTarget.practiceType) {
                                is LetterPracticeType -> {
                                    val configuration = LetterPracticeScreenConfiguration(
                                        cards = cards as List<LetterPracticeScreenConfiguration.Card>,
                                        practiceType = ScreenLetterPracticeType.from(practiceType)
                                    )
                                    val destination = MainDestination.LetterPractice(configuration)
                                    navigateToLetterPractice(destination)
                                }

                                is VocabPracticeType -> {
                                    val configuration = VocabPracticeScreenConfiguration(
                                        cards = cards as List<VocabPracticeScreenConfiguration.Card>,
                                        practiceType = ScreenVocabPracticeType.from(practiceType)
                                    )
                                    val destination = MainDestination.VocabPractice(configuration)
                                    navigateToVocabPractice(destination)
                                }
                            }
                        }
                    )
                }
            }
        }

    }

}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyTargetItem(
    studyTargetState: StudyTargetState,
    createDeck: () -> Unit,
    startPractice: (List<PracticeConfigurationCard>) -> Unit
) {

    val studyTarget = studyTargetState.studyTarget
    val studyProgress = studyTargetState.progress
    val interactionSource = remember { MutableInteractionSource() }

    EijiCard(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactionSource, pressedScale = 0.985f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    onClick = {
                        when (studyProgress) {
                            StudyTargetProgress.NoDecks -> createDeck()
                            is StudyTargetProgress.WithDecks -> {
                                startPractice(studyProgress.options.combinedCards)
                            }
                        }
                    }
                )
                .padding(Dimens.CardPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
            ) {
                Text(
                    text = stringResource(studyTarget.categoryTitle) + " · " + stringResource(studyTarget.typeTitleRes),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Regular.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (studyProgress is StudyTargetProgress.NoDecks) {
                Text(
                    text = stringResource(Res.string.general_dashboard_study_target_no_decks),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                studyProgress as StudyTargetProgress.WithDecks

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMid),
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
                ) {
                    ClickableStudyRow(
                        imageVector = Icons.Regular.HatGraduation,
                        title = stringResource(Res.string.srs_status_new),
                        count = studyProgress.options.newCards.size,
                        onClick = { startPractice(studyProgress.options.newCards) }
                    )

                    ClickableStudyRow(
                        imageVector = Icons.Regular.Clock,
                        title = stringResource(Res.string.srs_status_due),
                        count = studyProgress.options.dueCards.size,
                        onClick = { startPractice(studyProgress.options.dueCards) }
                    )
                }

                val animatedProgress by animateFloatAsState(
                    targetValue = studyProgress.totalProgress.coerceIn(0f, 1f),
                    animationSpec = Motion.tweenSpec(
                        ms = Motion.ProgressDurationMs,
                        easing = Motion.EmphasizedDecelerate
                    ),
                    label = "studyTargetProgress"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingBig)
                ) {
                    LinearProgressIndicator(
                        progress = animatedProgress,
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        backgroundColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        strokeCap = StrokeCap.Round
                    )

                    Text(
                        text = studyProgress.totalProgress.times(100).roundToInt().toString() + "%",
                        style = MaterialTheme.typography.labelMedium.copyCentered(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ClickableStudyRow(
    imageVector: ImageVector,
    title: String,
    count: Int,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val chipShape = RoundedCornerShape(Dimens.RadiusSmall)
    val containerColor = if (count > 0) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = if (count > 0) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .pressScale(interactionSource, pressedScale = 0.96f)
            .clip(chipShape)
            .background(containerColor)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val iconSize = 18.dp
        Icon(
            imageVector = imageVector,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(iconSize)
        )

        val textStyle = MaterialTheme.typography.labelMedium.copyCentered()

        Text(
            text = title,
            style = textStyle,
            color = contentColor
        )

        if (count == 0) {
            Icon(
                imageVector = Icons.Regular.Checkmark,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(iconSize)
            )
        } else {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelLarge.copyCentered(),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun Header(state: ScreenState.Loaded) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMid)
    ) {
        fun Int.numberOrDash(): String = if (this == 0) "-" else toString()
        HeaderStatItem(
            title = stringResource(Res.string.general_dashboard_header_streak_current),
            text = state.stats.currentStreak.numberOrDash(),
            highlight = state.stats.currentStreak > 0,
            modifier = Modifier.weight(1f)
        )
        HeaderStatItem(
            title = stringResource(Res.string.general_dashboard_header_streak_longest),
            text = state.stats.longestStreak.numberOrDash(),
            modifier = Modifier.weight(1f)
        )
        HeaderStatItem(
            title = stringResource(Res.string.general_dashboard_header_reviews),
            text = state.stats.reviewsToday.numberOrDash(),
            highlight = state.stats.reviewsToday > 0,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun HeaderStatItem(
    title: String,
    text: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    EijiCard(
        modifier = modifier.fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = Dimens.SpacingBig, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.headlineSmall,
                color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}


@Composable
private fun ScreenLayout(
    state: State<ScreenState>,
    content: @Composable ColumnScope.(ScreenState.Loaded, SnackbarHostState) -> Unit
) {

    val snackbarHostState = remember { SnackbarHostState() }
    val reducedMotion = LocalReducedMotion.current

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = state.value,
            transitionSpec = {
                Motion.fadeTransition(reducedMotion = reducedMotion) using snapSizeTransform()
            },
            label = "GeneralDashboardState"
        ) { screenState ->

            when (screenState) {
                ScreenState.Loading -> {
                    FancyLoading(Modifier.fillMaxSize().wrapContentSize())
                }

                is ScreenState.Loaded -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .wrapContentWidth()
                        .widthIn(max = Dimens.CompactContentWidth)
                        .fillMaxWidth()
                        .padding(
                            horizontal = Dimens.ContentPadding,
                            vertical = if (LocalOrientation.current == Orientation.Landscape) Dimens.ContentPadding else Dimens.SpacingBig
                        ),
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpacingSection)
                ) {
                    content(screenState, snackbarHostState)
                    Spacer(Modifier.height(Dimens.SpacingMid))
                }

            }

        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
            snackbar = {
                Snackbar(
                    snackbarData = it,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    actionContentColor = MaterialTheme.colorScheme.primary,
                    dismissActionContentColor = MaterialTheme.colorScheme.onSurface
                )
            }
        )

    }

}
