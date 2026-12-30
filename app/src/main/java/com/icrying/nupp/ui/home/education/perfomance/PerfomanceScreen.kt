package com.icrying.nupp.ui.home.education.perfomance

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.icrying.nupp.model.education.PerformanceState
import com.icrying.nupp.model.education.PerformanceViewModel
import com.icrying.nupp.ui.home.buttons.BackTopBar

@Composable
fun PerformanceRoute(
    performanceViewModel: PerformanceViewModel = viewModel(),
    onBack: () -> Unit
) {
    val state by performanceViewModel.performanceState.collectAsStateWithLifecycle()
    PerformanceScreen(
        performanceState = state,
        onBack = onBack,
        onSemesterClick = performanceViewModel::onSemesterClick,
        onRefresh = performanceViewModel::fetchOverallPerformance
    )
}

@Composable
fun PerformanceScreen(
    performanceState: PerformanceState,
    onBack: () -> Unit,
    onSemesterClick: (Int) -> Unit,
    onRefresh: () -> Unit
) {
    val marks = performanceState.overallPerformanceDto?.marks.orEmpty()
    val semesters = remember(performanceState.semesterList, marks) {
        val nonEmptySemesterNumbers = marks
            .map { it.semesterNumber }
            .toSet()

        performanceState.semesterList
            .orEmpty()
            .filter { it.overallSemester in nonEmptySemesterNumbers }
            .sortedBy { it.overallSemester }
    }

    val semesterStat = performanceState.overallPerformanceDto?.semesterStatistics.orEmpty()
    val initialPage = remember(semesters, performanceState.selectedSemester) {
        semesters
            .indexOfFirst { it.overallSemester == performanceState.selectedSemester }
            .coerceAtLeast(0)
    }

    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { semesters.size }
    )

    LaunchedEffect(pagerState.settledPage, semesters) {
        val semesterAtPage = semesters.getOrNull(pagerState.settledPage)?.overallSemester
        if (semesterAtPage != null && semesterAtPage != performanceState.selectedSemester) {
            onSemesterClick(semesterAtPage)
        }
    }

    Scaffold(
        topBar = {
            BackTopBar("Успішність", onBack = onBack)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(14.dp)
        ) {

            val initialPage = remember(semesters) {
                semesters
                    .indexOfFirst { it.overallSemester == performanceState.selectedSemester }
                    .coerceAtLeast(0)
            }
            val pagerState = rememberPagerState(
                initialPage = initialPage,
                pageCount = { semesters.size }
            )


            LaunchedEffect(performanceState.selectedSemester, semesters) {
                val targetIndex = semesters.indexOfFirst {
                    it.overallSemester == performanceState.selectedSemester
                }
                if (targetIndex != -1 && pagerState.currentPage != targetIndex && !pagerState.isScrollInProgress) {
                    pagerState.animateScrollToPage(targetIndex)
                }
            }

            LaunchedEffect(pagerState.settledPage, semesters, pagerState.isScrollInProgress) {
                if (!pagerState.isScrollInProgress) {
                    val semesterAtPage =
                        semesters.getOrNull(pagerState.settledPage)?.overallSemester
                    if (semesterAtPage != null && semesterAtPage != performanceState.selectedSemester) {
                        onSemesterClick(semesterAtPage)
                    }
                }
            }

            SessionStrip(
                semesters = semesters,
                onClick = onSemesterClick,
                selectedSemester = performanceState.selectedSemester
            )

            PullToRefreshBox(
                isRefreshing = performanceState.isLoading,
                onRefresh = onRefresh
            ) {
                HorizontalPager(
                    state = pagerState,
                    key = { index -> semesters.getOrNull(index)?.overallSemester ?: index },
                    modifier = Modifier.fillMaxSize(),
                    pageSpacing = 16.dp,
                    verticalAlignment = Alignment.Top
                ) { pageIndex ->
                    when {
                        performanceState.isLoading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }

                        semesters.isEmpty() -> {
                            Text("Не вдалося завантажити дані :(")
                        }

                        else -> {
                            val pageData = semesters[pageIndex]
                            val filtered =
                                marks.filter { it.semesterNumber == pageData.overallSemester }
                            val selectedSemesterIndex =
                                semesterStat.indexOfFirst { it.overallSemester == pageData.overallSemester }

                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                if (semesterStat.isNotEmpty()) {
                                    item(
                                        "session_statistics_$selectedSemesterIndex"
                                    ) {
                                        SessionStatistics(
                                            sessionStatistic = semesterStat[selectedSemesterIndex]
                                        )
                                    }
                                }
                                items(
                                    filtered,
                                    { "${it.semesterNumber}_${it.discipline}_${it.type}" }) { discipline ->
                                    SessionExpandableButton(
                                        mark = discipline,
                                        badgeText = discipline.scoreEcts,
                                        badgeColor = scoreToColor(
                                            score = discipline.score100,
                                            isDark = isSystemInDarkTheme()
                                        ),
                                        badgeColorText = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}