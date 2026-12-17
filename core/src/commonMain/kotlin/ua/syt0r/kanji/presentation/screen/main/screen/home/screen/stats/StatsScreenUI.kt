package ua.syt0r.kanji.presentation.screen.main.screen.home.screen.stats

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ChevronLeft
import io.github.composefluent.icons.regular.ChevronRight
import androidx.compose.material3.Card
import ua.syt0r.kanji.presentation.common.ui.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.ui.AutoSizeText
import ua.syt0r.kanji.presentation.common.ui.FancyLoading
import ua.syt0r.kanji.presentation.common.ui.LocalOrientation
import ua.syt0r.kanji.presentation.common.ui.Orientation
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.stats.StatsScreenContract.ScreenState
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.stats.ui.StatsMonthCalendar
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.stats.ui.StatsYearCalendar

private val StatsCardHeight = 128.dp
private val StatsGridSpacing = 12.dp
private const val CalendarTransitionDurationMs = 240

@Composable
fun StatsScreenUI(
    state: State<ScreenState>
) {

    AnimatedContent(
        targetState = state.value,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        modifier = Modifier.fillMaxSize()
    ) {

        when (it) {
            ScreenState.Loading -> {
                FancyLoading(modifier = Modifier.fillMaxSize().wrapContentSize())
            }

            is ScreenState.Loaded -> {
                LoadedState(it)
            }
        }

    }


}

@Composable
private fun LoadedState(screenState: ScreenState.Loaded) {
    val statsData = screenState.stats
    val strings = resolveString { stats }

    val orientation = LocalOrientation.current
    val maxContentWidth = if (orientation == Orientation.Landscape) 560.dp else 440.dp

    val monthStats = screenState.stats.monthStats
    val selectedMonth = monthStats.selectedTimePeriodState.value
    val goToPreviousMonth = {
        val current = monthStats.selectedTimePeriodState.value
        monthStats.selectedTimePeriodState.value = YearMonth(
            current.monthStart.minus(1, DateTimeUnit.MONTH)
        )
    }
    val goToNextMonth = {
        val current = monthStats.selectedTimePeriodState.value
        monthStats.selectedTimePeriodState.value = YearMonth(
            current.monthStart.plus(1, DateTimeUnit.MONTH)
        )
    }

    val yearStats = screenState.stats.yearStats
    val selectedYear = yearStats.selectedTimePeriodState.value
    val goToPreviousYear = {
        yearStats.selectedTimePeriodState.value = yearStats.selectedTimePeriodState.value - 1
    }
    val goToNextYear = {
        yearStats.selectedTimePeriodState.value = yearStats.selectedTimePeriodState.value + 1
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(StatsGridSpacing),
        modifier = Modifier.fillMaxSize()
            .wrapContentWidth()
            .widthIn(max = maxContentWidth)
            .padding(horizontal = 20.dp)
    ) {

        if (orientation == Orientation.Landscape) {
            item { Spacer(Modifier.height(20.dp)) }
        }

        item {
            Header(text = strings.todayTitle)
        }

        item {
            InfoCardRow(
                firstTitle = strings.formattedDuration(statsData.todayStats.timeSpent),
                firstSubtitle = strings.timeSpentTitle,
                secondTitle = statsData.todayStats.reviews.toString(),
                secondSubtitle = strings.reviewsCountTitle
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .horizontalSwipe(
                        onSwipeLeft = goToNextMonth,
                        onSwipeRight = goToPreviousMonth
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val text = when {
                    monthStats.currentTimePeriod == selectedMonth -> {
                        strings.monthTitle
                    }

                    else -> {
                        strings.monthLabel(selectedMonth.monthStart)
                    }
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = goToPreviousMonth) {
                    Icon(Icons.Regular.ChevronLeft, null)
                }
                IconButton(onClick = goToNextMonth) {
                    Icon(Icons.Regular.ChevronRight, null)
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalSwipe(
                        onSwipeLeft = goToNextMonth,
                        onSwipeRight = goToPreviousMonth
                    )
            ) {
                AnimatedContent(
                    targetState = selectedMonth,
                    transitionSpec = {
                        val direction = if (targetState.monthStart >= initialState.monthStart) {
                            AnimatedContentTransitionScope.SlideDirection.Left
                        } else {
                            AnimatedContentTransitionScope.SlideDirection.Right
                        }
                        (slideIntoContainer(
                            towards = direction,
                            animationSpec = tween(CalendarTransitionDurationMs)
                        ) + fadeIn(tween(CalendarTransitionDurationMs))) togetherWith
                                (slideOutOfContainer(
                                    towards = direction,
                                    animationSpec = tween(CalendarTransitionDurationMs)
                                ) + fadeOut(tween(CalendarTransitionDurationMs)))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { targetMonth ->
                    StatsMonthCalendar(
                        today = statsData.todayStats.date,
                        monthStats = monthStats,
                        yearMonth = targetMonth
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .horizontalSwipe(
                        onSwipeLeft = goToNextYear,
                        onSwipeRight = goToPreviousYear
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val text = when {
                    screenState.stats.todayStats.date.year == selectedYear -> strings.yearTitle
                    else -> selectedYear.toString()
                }
                Header(text = text)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = goToPreviousYear) {
                    Icon(Icons.Regular.ChevronLeft, null)
                }
                IconButton(onClick = goToNextYear) {
                    Icon(Icons.Regular.ChevronRight, null)
                }
            }
        }

        item {
            val yearSwipeConnection = rememberHorizontalOverscrollSwipeConnection(
                onSwipeLeft = goToNextYear,
                onSwipeRight = goToPreviousYear
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .nestedScroll(yearSwipeConnection)
                ) {
                    AnimatedContent(
                        targetState = selectedYear,
                        transitionSpec = {
                            val direction = if (targetState >= initialState) {
                                AnimatedContentTransitionScope.SlideDirection.Left
                            } else {
                                AnimatedContentTransitionScope.SlideDirection.Right
                            }
                            (slideIntoContainer(
                                towards = direction,
                                animationSpec = tween(CalendarTransitionDurationMs)
                            ) + fadeIn(tween(CalendarTransitionDurationMs))) togetherWith
                                    (slideOutOfContainer(
                                        towards = direction,
                                        animationSpec = tween(CalendarTransitionDurationMs)
                                    ) + fadeOut(tween(CalendarTransitionDurationMs)))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { targetYear ->
                        StatsYearCalendar(
                            today = statsData.todayStats.date,
                            stats = statsData.yearStats,
                            selectedYear = targetYear
                        )
                    }
                }
                val yearDaysCount = LocalDate(selectedYear + 1, 1, 1)
                    .minus(1, DateTimeUnit.DAY)
                    .dayOfYear
                Text(
                    text = strings.yearDaysPracticedLabel(
                        yearStats.statsState.value.dateToReviewsMap.size,
                        yearDaysCount
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalSwipe(
                            onSwipeLeft = goToNextYear,
                            onSwipeRight = goToPreviousYear
                        )
                )
            }
        }

        item {
            Header(text = strings.totalTitle)
        }

        item {
            InfoCardRow(
                firstTitle = strings.formattedDuration(statsData.totalStats.timeSpent),
                firstSubtitle = strings.timeSpentTitle,
                secondTitle = statsData.totalStats.reviews.toString(),
                secondSubtitle = strings.reviewsCountTitle
            )
        }

        item {
            InfoCardRow(
                firstTitle = statsData.totalStats.uniqueLettersStudied.toString(),
                firstSubtitle = strings.uniqueLettersReviewed,
                secondTitle = statsData.totalStats.uniqueWordsStudied.toString(),
                secondSubtitle = strings.uniqueWordsReviewed
            )
        }

        item {
            Spacer(Modifier.height(20.dp))
        }

    }
}

@Composable
private fun InfoCardRow(
    firstTitle: String,
    firstSubtitle: String,
    secondTitle: String,
    secondSubtitle: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(StatsGridSpacing)
    ) {
        InfoCard(
            title = firstTitle,
            subtitle = firstSubtitle,
            modifier = Modifier.weight(1f).height(StatsCardHeight)
        )
        InfoCard(
            title = secondTitle,
            subtitle = secondSubtitle,
            modifier = Modifier.weight(1f).height(StatsCardHeight)
        )
    }
}

@Composable
private fun Header(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun InfoCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            AutoSizeText(
                text = title,
                style = MaterialTheme.typography.displayMedium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun Modifier.horizontalSwipe(
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit
): Modifier {
    val currentOnSwipeLeft by rememberUpdatedState(onSwipeLeft)
    val currentOnSwipeRight by rememberUpdatedState(onSwipeRight)
    val thresholdPx = with(LocalDensity.current) { 48.dp.toPx() }

    return pointerInput(thresholdPx) {
        var totalDrag = 0f
        detectHorizontalDragGestures(
            onDragStart = { totalDrag = 0f },
            onDragCancel = { totalDrag = 0f },
            onDragEnd = {
                when {
                    totalDrag <= -thresholdPx -> currentOnSwipeLeft()
                    totalDrag >= thresholdPx -> currentOnSwipeRight()
                }
                totalDrag = 0f
            },
            onHorizontalDrag = { _, dragAmount ->
                totalDrag += dragAmount
            }
        )
    }
}

@Composable
private fun rememberHorizontalOverscrollSwipeConnection(
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit
): NestedScrollConnection {
    val currentOnSwipeLeft by rememberUpdatedState(onSwipeLeft)
    val currentOnSwipeRight by rememberUpdatedState(onSwipeRight)
    val thresholdPx = with(LocalDensity.current) { 56.dp.toPx() }

    return remember(thresholdPx) {
        object : NestedScrollConnection {
            private var overscrollX = 0f

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (source == NestedScrollSource.UserInput && available.x != 0f) {
                    overscrollX += available.x
                } else if (consumed.x != 0f) {
                    overscrollX = 0f
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(
                consumed: Velocity,
                available: Velocity
            ): Velocity {
                when {
                    overscrollX <= -thresholdPx -> currentOnSwipeLeft()
                    overscrollX >= thresholdPx -> currentOnSwipeRight()
                }
                overscrollX = 0f
                return Velocity.Zero
            }
        }
    }
}
