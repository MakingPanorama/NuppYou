package com.icrying.nupp.ui.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.icrying.nupp.model.DayItem
import com.icrying.nupp.model.Lesson
import com.icrying.nupp.model.LoadDirection
import kotlinx.coroutines.flow.SharedFlow
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

val Shape = RoundedCornerShape(12.dp)

@Composable
fun DayStrip(
    modifier: Modifier = Modifier,
    days: List<DayItem>,
    selectedDay: LocalDate,
    onDayClick: (DayItem) -> Unit,
    lessons: Map<LocalDate, List<Lesson>> = emptyMap(),
    scrollToCurDay: SharedFlow<Unit>,
    isLoadingMore: Boolean,
    onLoadDir: (LoadDirection) -> Unit
) {
    val listState = rememberLazyListState()
    var previousSelectedDate by remember { mutableStateOf<LocalDate?>(null) }

    var anchorDate by remember { mutableStateOf<LocalDate?>(null) }

// Поки користувач не скролить при додаванні — тримаємо першу видиму дату
    LaunchedEffect(days.firstOrNull()?.date) {
        val firstDay = days.firstOrNull()?.date ?: return@LaunchedEffect
        val savedAnchor = anchorDate

        // Якщо спереду додалися дні (нова перша дата стала РАНІШОЮ за збережену)
        if (savedAnchor != null && firstDay.isBefore(savedAnchor)) {
            val newIndexOfAnchor = days.indexOfFirst { it.date == savedAnchor }
            if (newIndexOfAnchor > 0) {
                listState.scrollToItem(
                    index = newIndexOfAnchor,
                    scrollOffset = listState.firstVisibleItemScrollOffset
                )
            }
        }
        anchorDate = firstDay
    }

    val shouldLoadMore by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisibleItemIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0

            totalItems > 0 && lastVisibleItemIndex >= totalItems - 3
        }
    }

    val shouldLoadPrev by remember {
        derivedStateOf {
            listState.layoutInfo.totalItemsCount > 0 &&
                    listState.firstVisibleItemIndex <= 1
        }
    }

    LaunchedEffect(shouldLoadMore, isLoadingMore) {
        if (shouldLoadMore && !isLoadingMore) {
            onLoadDir(LoadDirection.NEXT)
        }
    }

    LaunchedEffect(shouldLoadPrev, isLoadingMore) {
        if (shouldLoadPrev && !isLoadingMore) {
            onLoadDir(LoadDirection.PREVIOUS)
        }
    }

    LaunchedEffect(Unit) {
        scrollToCurDay.collect {
            val index = days.indexOfFirst { it.date == selectedDay }
            if (index != -1) {
                listState.animateScrollToItem((index - 2).coerceAtLeast(0))
            }
        }
    }

    LaunchedEffect(selectedDay, days.isNotEmpty()) {
        val newIndex = days.indexOfFirst { it.date == selectedDay }
        if (newIndex == -1) return@LaunchedEffect

        val prevDate = previousSelectedDate
        if (prevDate == null) {
            // Перша прогрузка: ставимо приблизно по центру
            listState.scrollToItem((newIndex - 2).coerceAtLeast(0))
        } else if (selectedDay != prevDate) {
            val visibleItems = listState.layoutInfo.visibleItemsInfo
            val firstVisible = visibleItems.firstOrNull()?.index ?: 0
            val lastVisible = visibleItems.lastOrNull()?.index ?: 0

            if (selectedDay.isAfter(prevDate)) {
                // Рух ВПЕРЕД: шукаємо наступний день, де є пари
                val nextActiveIndex = (newIndex + 1 until days.size)
                    .firstOrNull { !lessons[days[it].date].isNullOrEmpty() }
                    ?: newIndex

                if (nextActiveIndex >= lastVisible) {
                    listState.animateScrollToItem(
                        (firstVisible + (nextActiveIndex - lastVisible + 1))
                            .coerceAtMost(days.lastIndex)
                    )
                }
            } else {
                // Рух НАЗАД: шукаємо попередній день, де є пари
                val prevActiveIndex = (newIndex - 1 downTo 0)
                    .firstOrNull { !lessons[days[it].date].isNullOrEmpty() }
                    ?: newIndex

                if (prevActiveIndex <= firstVisible) {
                    listState.animateScrollToItem(prevActiveIndex)
                }
            }
        }
        previousSelectedDate = selectedDay
    }

    LazyRow (
        modifier = modifier
            .fillMaxWidth(),
        state = listState,
        contentPadding = PaddingValues(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
    ) {
        itemsIndexed(items = days, key = {_, currentDay -> currentDay.date.toEpochDay() }) { index, currentDay ->
            val isSelected = currentDay.date == selectedDay
            val isEmpty = (lessons[currentDay.date].isNullOrEmpty())
            val showMonth = index == 0 || days[index - 1].date.month != currentDay.date.month
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.height(20.dp)) {
                    if (showMonth) {
                        Text(
                            text = currentDay.date.month.getDisplayName(
                                TextStyle.FULL_STANDALONE,
                                Locale("uk", "UA")
                            ).replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                DayCard(
                    day = currentDay,
                    isSelected = isSelected,
                    onDayClick = onDayClick,
                    isEmpty = isEmpty
                )
            }
        }
    }
}

fun DayOfWeek.toShortUaLabel(): String = when (this) {
    DayOfWeek.MONDAY -> "Пн"
    DayOfWeek.TUESDAY -> "Вт"
    DayOfWeek.WEDNESDAY -> "Ср"
    DayOfWeek.THURSDAY -> "Чт"
    DayOfWeek.FRIDAY -> "Пт"
    DayOfWeek.SATURDAY -> "Сб"
    DayOfWeek.SUNDAY -> "Нд"
}

@Composable
fun DayCard(
    day: DayItem,
    isSelected: Boolean,
    onDayClick: (DayItem) -> Unit,
    isEmpty: Boolean
) {
    Surface(
        modifier = Modifier
            .widthIn(58.dp)
            .height(68.dp)
            .padding(1.dp)
            .clip(Shape)
            .alpha(if (isEmpty) 0.5f else 1f),
        onClick = { onDayClick(day) },
        shape = Shape,
        enabled = !isEmpty,
        color = if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.primaryContainer
        }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = day.shortLabel,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = day.dateLabel,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

fun buildDay(fromDate: LocalDate, toDate: LocalDate): List<DayItem> {
    if (fromDate.isAfter(toDate)) return emptyList()

    val daysCount = (ChronoUnit.DAYS.between(fromDate, toDate) + 1).toInt()
    return List(daysCount) {index ->
        val thisDate = fromDate.plusDays(index.toLong())
        DayItem(
            date = thisDate,
            shortLabel = thisDate.dayOfWeek.toShortUaLabel(),
            dateLabel = thisDate.dayOfMonth.toString()
        )
    }
}
/*fun currentWeekStart(
    zoneId: ZoneId = ZoneId.of("Europe/Kyiv")
): LocalDate {
    val today = LocalDate.now(zoneId)
    return today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
} */


/*@Preview(
    showSystemUi = true,
    showBackground = true
) */
