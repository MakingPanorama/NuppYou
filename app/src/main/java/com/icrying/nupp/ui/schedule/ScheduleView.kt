package com.icrying.nupp.ui.schedule

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.icrying.nupp.model.DayItem
import com.icrying.nupp.model.LoadDirection
import com.icrying.nupp.model.MainViewModel
import com.icrying.nupp.model.ScheduleUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharedFlow
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.time.Duration.Companion.seconds
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ScheduleScreen(
    mainView: MainViewModel = viewModel(),
    scrollToCurrentDay: SharedFlow<Unit>,
    onDayClick: (DayItem) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val kyivZone = remember { ZoneId.of("Europe/Kyiv") }
    val nowTick by produceState(initialValue = LocalDateTime.now(kyivZone)) {
        while (true) {
            delay(60L.seconds)
            value = LocalDateTime.now(kyivZone)
        }
    }

    val uiState = mainView.uiState.collectAsStateWithLifecycle().value
    val days = uiState.days
    val initialPage = remember(days.isNotEmpty()) {
        uiState.days.indexOfFirst { it.date == uiState.selectedDay }.coerceAtLeast(0)
    }
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { uiState.days.size }
    )

    DisposableEffect(Unit) {
        onDispose {
            //mainView.clearDays()
        }
    }

    LaunchedEffect(uiState.selectedDay) {
        val targetPage = days.indexOfFirst { it.date == uiState.selectedDay }
        if (targetPage == -1 || pagerState.settledPage == targetPage) return@LaunchedEffect

        val distance = kotlin.math.abs(pagerState.currentPage - targetPage)
        if (distance <= 2) {
            pagerState.animateScrollToPage(targetPage)
        } else {
            pagerState.scrollToPage(targetPage)
        }
    }

    LaunchedEffect(pagerState.settledPage, days) {
        val pageDate = days.getOrNull(pagerState.settledPage) ?: return@LaunchedEffect
        if (pageDate != uiState.selectedDay) {
            onDayClick(pageDate)
        }
    }

    Column(
        modifier = modifier.padding(26.dp, 30.dp)
    ) {
        //val dayLessons = uiState.lessonsByDay[uiState.selectedDay].orEmpty()
        DayStrip(
            days = uiState.days,
            selectedDay = uiState.selectedDay,
            onDayClick = onDayClick,
            lessons = uiState.lessonsByDay,
            scrollToCurDay = scrollToCurrentDay,
            isLoadingMore = uiState.isLoadingMore,
            onLoadDir = mainView::loadMoreOrLessDays
        )
        Spacer(modifier=modifier.height(16.dp))

        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = modifier.fillMaxSize()
        ) {
            HorizontalPager(
                state = pagerState,
                key = { index -> uiState.days[index].date.toEpochDay() },
                modifier = Modifier.fillMaxSize(),
                pageSpacing = 16.dp
            ) { pageIndex ->
                val pageDate = uiState.days[pageIndex].date
                val dayLessons = uiState.lessonsByDay[pageDate].orEmpty()
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                ) {
                    if (dayLessons.isEmpty()) {
                        EmptyLessonsState(uiState.selectedDay)
                    } else {
                        ViewLessons(dayLessons, uiState.selectedDay, nowTick)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyLessonsState(selectedDay: LocalDate?) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (selectedDay != null) {
                "На цей день пар немає"
            } else {
                "Оберіть день, щоб переглянути розклад"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}