package com.icrying.nupp.ui.schedule

import android.annotation.SuppressLint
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
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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

@Composable
fun ScheduleRoute(
    mainView: MainViewModel = viewModel()
) {
    val state by mainView.uiState.collectAsStateWithLifecycle()
    val today = LocalDate.now(ZoneId.of("Europe/Kyiv"))

    return ScheduleScreen(
        uiState = state,
        scrollToCurrentDayEvent = mainView.scrollToCurrentDayEvent,
        onDateClicked = mainView::onDateClicked,
        loadDays = mainView::loadMoreOrLessDays,
        onRefresh = {
            mainView.refreshSchedule(
                dateStart = today.minusDays(14),
                dateEnd = today.plusDays(14),
                merge = true
            )
        }
    )
}

@Composable
fun ScheduleScreen(
    uiState: ScheduleUiState,
    scrollToCurrentDayEvent: SharedFlow<Unit>,
    onDateClicked: (DayItem) -> Unit,
    loadDays: (LoadDirection) -> Unit,
    onRefresh: () -> Unit,
    @SuppressLint("ModifierParameter") modifier: Modifier = Modifier
) {
    val kyivZone = remember { ZoneId.of("Europe/Kyiv") }
    val nowTick by produceState(initialValue = LocalDateTime.now(kyivZone)) {
        while (true) {
            delay(60L.seconds)
            value = LocalDateTime.now(kyivZone)
        }
    }

    val days = uiState.days
    val initialPage = remember(days.isNotEmpty()) {
        uiState.days.indexOfFirst { it.date == uiState.selectedDay }.coerceAtLeast(0)
    }
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { uiState.days.size }
    )
    val pullState = rememberPullToRefreshState()

    DisposableEffect(Unit) {
        onDispose {
            //mainView.clearDays()
        }
    }

    LaunchedEffect(Unit) {
        scrollToCurrentDayEvent.collect {
            val targetIndex = uiState.days.indexOfFirst { it.date == uiState.selectedDay }
            if (targetIndex == -1) return@collect

            pagerState.scrollToPage(targetIndex)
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

    LaunchedEffect(days.firstOrNull()?.date) {
        val targetPage = days.indexOfFirst { it.date == uiState.selectedDay }
        if (targetPage != -1 && pagerState.currentPage != targetPage) {
            pagerState.scrollToPage(targetPage)
        }
    }

    LaunchedEffect(pagerState.settledPage, days) {
        val pageDay = days.getOrNull(pagerState.settledPage) ?: return@LaunchedEffect
        if (pageDay.date != uiState.selectedDay) {
            onDateClicked(pageDay)
        }
    }

    Column(
        modifier = modifier.padding(26.dp, 30.dp)
    ) {
        DayStrip(
            days = uiState.days,
            selectedDay = uiState.selectedDay,
            onDayClick = onDateClicked,
            lessons = uiState.lessonsByDay,
            //scrollToCur = scrollToCurrentDay,
            isLoadingMore = uiState.isLoadingMore,
            onLoadDir = loadDays
        )
        Spacer(modifier=modifier.height(16.dp))

        Box(
            modifier = Modifier.pullToRefresh(
                state = pullState,
                isRefreshing = uiState.isRefreshing,
                onRefresh = onRefresh,
                enabled = !pagerState.isScrollInProgress,
                threshold = 120.dp
            )
        ) {
            HorizontalPager(
                state = pagerState,
                key = { index -> days.getOrNull(index)?.date ?: index },
                modifier = Modifier.fillMaxSize(),
                pageSpacing = 16.dp
            ) { pageIndex ->
                val pageDate = days[pageIndex]
                val dayLessons = uiState.lessonsByDay[pageDate.date].orEmpty()
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                ) {
                    if (dayLessons.isEmpty()) {
                        EmptyLessonsState(pageDate.date)
                    } else {
                        ViewLessons(dayLessons, pageDate.date, nowTick)
                    }
                }
            }

            PullToRefreshDefaults.Indicator(
                state = pullState,
                isRefreshing = uiState.isRefreshing,
                modifier = Modifier.align(Alignment.TopCenter),
                maxDistance = 40.dp
            )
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