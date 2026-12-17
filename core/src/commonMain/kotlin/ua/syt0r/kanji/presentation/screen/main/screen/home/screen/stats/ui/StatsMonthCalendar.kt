package ua.syt0r.kanji.presentation.screen.main.screen.home.screen.stats.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import ua.syt0r.kanji.presentation.common.copyCentered
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.stats.RefreshableStats
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.stats.TimePeriodStats
import ua.syt0r.kanji.presentation.screen.main.screen.home.screen.stats.YearMonth


private val DayLabels = listOf("月", "火", "水", "木", "金", "土", "日")
private val MonthCalendarMaxWidth = 320.dp
private val DayCellHeight = 40.dp
private val DayCircleDiameter = 34.dp
private val TodayOuterRingDiameter = 38.dp
private val TodayStrokeWidth = 1.5.dp

sealed interface MonthCalendarItem {

    val dayNumber: Int

    data class DayFromOtherMonth(override val dayNumber: Int) : MonthCalendarItem

    data class DayFromCurrentMonth(
        override val dayNumber: Int,
        val isPracticed: Boolean,
        val isToday: Boolean
    ) : MonthCalendarItem

}

@Composable
fun StatsMonthCalendar(
    today: LocalDate,
    monthStats: RefreshableStats<YearMonth, TimePeriodStats>,
    yearMonth: YearMonth = monthStats.selectedTimePeriodState.value
) {

    val currentStats = monthStats.statsState.value

    val firstDayOfMonth = yearMonth.monthStart
    val firstDay = firstDayOfMonth.minus(
        DatePeriod(days = firstDayOfMonth.dayOfWeek.isoDayNumber - 1)
    )

    val lastDayOfMonth = firstDayOfMonth.plus(1, DateTimeUnit.MONTH)
        .minus(1, DateTimeUnit.DAY)
    val lastDay = lastDayOfMonth.plus(
        value = 7 - lastDayOfMonth.dayOfWeek.isoDayNumber,
        unit = DateTimeUnit.DAY
    )

    val gridItems = mutableListOf<MonthCalendarItem>()

    var day = firstDay
    while (day <= lastDay) {
        if (day.month != yearMonth.month) {
            gridItems.add(MonthCalendarItem.DayFromOtherMonth(dayNumber = day.dayOfMonth))
        } else {
            gridItems.add(
                MonthCalendarItem.DayFromCurrentMonth(
                    dayNumber = day.dayOfMonth,
                    isPracticed = currentStats.dateToReviewsMap.containsKey(day),
                    isToday = day == today
                )
            )
        }
        day = day.plus(1, DateTimeUnit.DAY)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentWidth(Alignment.CenterHorizontally)
            .widthIn(max = MonthCalendarMaxWidth),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            DayLabels.forEach {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelMedium.copyCentered(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        gridItems.chunked(7).forEach { weekDays ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                weekDays.forEach { MonthCalendarDay(it) }
            }
        }
    }

}

@Composable
private fun RowScope.MonthCalendarDay(item: MonthCalendarItem) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)

    val isPracticed = item is MonthCalendarItem.DayFromCurrentMonth && item.isPracticed
    val isToday = item is MonthCalendarItem.DayFromCurrentMonth && item.isToday

    val textColor = when {
        item is MonthCalendarItem.DayFromOtherMonth -> mutedColor
        isPracticed -> onPrimaryColor
        isToday -> primaryColor
        else -> onSurfaceColor
    }

    val fontWeight = if (isPracticed || isToday) FontWeight.Medium else FontWeight.Normal

    Box(
        modifier = Modifier
            .weight(1f)
            .height(DayCellHeight)
            .drawBehind {
                val circleRadius = (DayCircleDiameter / 2).toPx()
                val strokeWidth = TodayStrokeWidth.toPx()

                if (isPracticed) {
                    drawCircle(
                        color = primaryColor,
                        radius = circleRadius
                    )
                }
                if (isToday) {
                    val ringRadius = if (isPracticed) {
                        (TodayOuterRingDiameter / 2).toPx() - strokeWidth / 2f
                    } else {
                        circleRadius - strokeWidth / 2f
                    }
                    drawCircle(
                        color = primaryColor,
                        radius = ringRadius,
                        style = Stroke(width = strokeWidth)
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = item.dayNumber.toString(),
            color = textColor,
            fontWeight = fontWeight,
            style = MaterialTheme.typography.bodyMedium.copyCentered()
        )
    }
}
