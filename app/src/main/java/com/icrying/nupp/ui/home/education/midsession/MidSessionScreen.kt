package com.icrying.nupp.ui.home.education.midsession

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.icrying.nupp.model.education.MidSessionState
import com.icrying.nupp.model.education.MidSessionViewModel
import com.icrying.nupp.ui.home.buttons.BackTopBar
import com.icrying.nupp.ui.home.buttons.TemplateExpandableButton
import com.icrying.nupp.ui.home.education.perfomance.SessionStrip
import com.icrying.nupp.ui.home.education.perfomance.scoreToColor

@Composable
fun MidSessionRoute(
    midSessionView: MidSessionViewModel = viewModel(),
    onBack: () -> Unit,
    onTeacherClick: (Int?) -> Unit
) {
    val state by midSessionView.midSessionState.collectAsStateWithLifecycle()
    MidSessionScreen(
        state = state,
        modifier = Modifier,
        onBack = onBack,
        onSemesterClick = midSessionView::onSemesterClick,
        onRefresh = midSessionView::fetchMidSessionControlBySemester,
        onTeacherClick = onTeacherClick
    )
}

@Composable
fun MidSessionScreen(
    modifier: Modifier = Modifier,
    state: MidSessionState,
    onBack: () -> Unit,
    onSemesterClick: (Int) -> Unit,
    onRefresh: (Boolean) -> Unit,
    onTeacherClick: (Int?) -> Unit,
) {
    Scaffold(
        topBar = { BackTopBar(title = "Міжсесійний контроль", onBack = onBack) }
    ) { innerPadding ->
        val semesters = state.semesters.orEmpty()
        val data = state.data.orEmpty()

        val initialPage = remember(semesters) {
            semesters
                .indexOfFirst { it.overallSemester == state.selectedSemester }
                .coerceAtLeast(0)
        }

        val pagerState = rememberPagerState(
            initialPage = initialPage,
            pageCount = {semesters.size}
        )

        LaunchedEffect(state.selectedSemester, semesters) {
            val targetIndex = semesters.indexOfFirst {
                it.overallSemester == state.selectedSemester
            }
            if (targetIndex != -1 && pagerState.currentPage != targetIndex && !pagerState.isScrollInProgress) {
                pagerState.animateScrollToPage(targetIndex)
            }
        }

        LaunchedEffect(pagerState.settledPage, semesters, pagerState.isScrollInProgress) {
            if (!pagerState.isScrollInProgress) {
                val semesterAtPage = semesters.getOrNull(pagerState.settledPage)?.overallSemester
                if (semesterAtPage != null && semesterAtPage != state.selectedSemester) {
                    onSemesterClick(semesterAtPage)
                }
            }
        }

        Column(
            modifier = modifier
                .padding(innerPadding)
                .padding(14.dp)
        ) {

            SessionStrip(
                semesters = semesters,
                onClick = onSemesterClick,
                selectedSemester = state.selectedSemester
            )

            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = { onRefresh(true) }
            ) {
                HorizontalPager(
                    state = pagerState,
                    key = { index -> semesters.getOrNull(index)?.overallSemester ?: index },
                    pageSpacing = 16.dp,
                    verticalAlignment = Alignment.Top
                ) { pageIndex ->
                    val pageSemester = semesters[pageIndex].overallSemester
                    val isCurrentPage = pageSemester == state.selectedSemester

                    if (!isCurrentPage || (state.isLoading && data.isEmpty())) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            if (state.isLoading && isCurrentPage) {
                                CircularProgressIndicator()
                            }
                        }
                    } else if (data.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Нічого не знайшли :(")
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(
                                items = data,
                                key = { "${it.discipline}_$pageSemester" }
                            ) { discipline ->
                                TemplateExpandableButton(
                                    title = discipline.discipline,
                                    pill = {
                                        discipline.marks.forEach { mark ->
                                            Surface(
                                                color = scoreToColor(ball100 = false, mark.mark ?: 0, isDark = isSystemInDarkTheme()),
                                                modifier = Modifier.padding(horizontal = 6.dp),
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Text("${mark.mark ?: "0"}", modifier = Modifier.padding(horizontal = 14.dp, 6.dp))
                                            }
                                        }
                                    },
                                    content = {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier
                                                .padding(6.dp)
                                        ) {
                                            discipline.marks.forEach { mark ->
                                                Text(
                                                    text = "Викладачі: "
                                                )
                                                Surface(
                                                    onClick = {onTeacherClick(mark.teacher.id)},
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(
                                                            horizontal = 12.dp,
                                                            vertical = 10.dp
                                                        ),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Text(
                                                            text = "${mark.teacher.lastName} ${mark.teacher.firstName} ${mark.teacher.secondName}",
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        Icon(
                                                            imageVector = Icons.Outlined.PersonSearch,
                                                            contentDescription = "Розклад викладача",
                                                            tint = MaterialTheme.colorScheme.primary
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}