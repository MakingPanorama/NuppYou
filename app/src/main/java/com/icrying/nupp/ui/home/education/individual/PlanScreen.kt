package com.icrying.nupp.ui.home.education.individual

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.icrying.nupp.model.education.IndividualPlanViewModel
import com.icrying.nupp.model.education.IndividualState
import com.icrying.nupp.ui.home.buttons.BackTopBar
import com.icrying.nupp.ui.home.buttons.TemplateExpandableButton
import com.icrying.nupp.ui.home.education.perfomance.SessionStrip

@Composable
fun PlanRoute(
    individualView: IndividualPlanViewModel = viewModel(),
    onBack: () -> Unit,
    onTeacherClick: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by individualView.individualState.collectAsStateWithLifecycle()
    PlanScreen(
        state = state,
        onSemesterClick = individualView::onSemesterClick,
        onBack = onBack,
        onRefresh = individualView::fetchIndividualPlan,
        onTeacherClick = onTeacherClick,
        modifier = modifier
    )
}

@Composable
fun PlanScreen(
    state: IndividualState,
    onSemesterClick: (Int) -> Unit,
    onBack: () -> Unit,
    onTeacherClick: (Int?) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier
) {
    Scaffold(
        topBar = { BackTopBar(title = "Індивідуальний план", onBack = onBack) },
        modifier = modifier
    ) { innerPadding ->
        val semesters = state.semesters.orEmpty()
        //val semesterIndex = semesters.indexOfFirst { it.overallSemester == state.selectedSemesters }
        //val individualPlan = state.individualPlan.orEmpty()[semesters[semesterIndex]].orEmpty()
        val initialPage = remember(semesters) {
            semesters
                .indexOfFirst { it.overallSemester == state.selectedSemesters }
                .coerceAtLeast(0)
        }
        val pagerState = rememberPagerState(
            initialPage = initialPage,
            pageCount = { semesters.size }
        )

        LaunchedEffect(state.selectedSemesters, semesters) {
            val targetIndex = semesters.indexOfFirst {
                it.overallSemester == state.selectedSemesters
            }
            if (targetIndex != -1 && pagerState.currentPage != targetIndex && !pagerState.isScrollInProgress) {
                pagerState.animateScrollToPage(targetIndex)
            }
        }

        LaunchedEffect(pagerState.settledPage, semesters, pagerState.isScrollInProgress) {
            if (!pagerState.isScrollInProgress) {
                val semesterAtPage = semesters.getOrNull(pagerState.settledPage)?.overallSemester
                if (semesterAtPage != null && semesterAtPage != state.selectedSemesters) {
                    onSemesterClick(semesterAtPage)
                }
            }
        }
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(14.dp)
        ) {
            if (semesters.isNotEmpty()) {
                SessionStrip(
                    semesters = semesters,
                    onSemesterClick,
                    selectedSemester = state.selectedSemesters
                )
            }

            if (state.warningMessage != null) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(state.warningMessage, textAlign = TextAlign.Center)
                }
            }


            if (semesters.isEmpty()) {
                Text("Немає семестрів")
            } else {
                PullToRefreshBox(
                    isRefreshing = state.isLoading,
                    onRefresh = onRefresh
                ) {
                    HorizontalPager(
                        state = pagerState,
                        key = { index -> semesters.getOrNull(index)?.overallSemester ?: index },
                        modifier = Modifier.fillMaxSize(),
                        pageSpacing = 16.dp,
                        verticalAlignment = Alignment.Top
                    ) { pageIndex ->
                        val pageSemester = semesters[pageIndex].overallSemester
                        val isCurrentPage = pageSemester == state.selectedSemesters
                        val pagePlan =
                            state.individualPlan.orEmpty()[semesters[pageIndex]].orEmpty()
                        when {

                            state.isLoading -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Очікую дані :3")
                                }
                            }

                            /*!state.errorMessage.isNullOrBlank() -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Виникла помилка: ${state.errorMessage}")
                            }
                        }

                        !state.warningMessage.isNullOrEmpty() -> {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Попередження: ${state.warningMessage}", textAlign = TextAlign.Center)
                            }
                        } */

                            else -> {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize() // прибрали зайвий .padding(innerPadding)!
                                ) {
                                    items(
                                        items = pagePlan,
                                        key = { "${it.disciplineName}_${pageSemester}" }
                                    ) { discipline ->
                                        TemplateExpandableButton(
                                            modifier = Modifier,
                                            title = discipline.disciplineName,
                                            pill = {
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(horizontal = 4.dp)
                                                ) {
                                                    discipline.control.forEach { type ->
                                                        Surface(
                                                            color = type.containerColor,
                                                            contentColor = type.contentColor
                                                                ?: Color.White,
                                                            shape = RoundedCornerShape(15)
                                                        ) {
                                                            Text(
                                                                text = type.displayName,
                                                                style = MaterialTheme.typography.labelMedium,
                                                                fontWeight = FontWeight.SemiBold,
                                                                modifier = Modifier.padding(
                                                                    10.dp,
                                                                    4.dp
                                                                )
                                                            )
                                                        }
                                                    }
                                                }
                                            },
                                            content = {
                                                val types = listOfNotNull(
                                                    discipline.lectionTime?.let { "Лекції" to it },
                                                    discipline.practiceTime?.let { "Практичні" to it },
                                                    discipline.seminarTime?.let { "Семінари" to it },
                                                    discipline.laboratoryTime?.let { "Лабораторні" to it },
                                                )


                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(
                                                            horizontal = 16.dp,
                                                            vertical = 12.dp
                                                        ),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    types.forEach { (label, data) ->
                                                        Text(
                                                            text = "$label: $data",
                                                            style = MaterialTheme.typography.bodyMedium
                                                        )
                                                    }

                                                    Text(
                                                        text = "Викладачі: "
                                                    )
                                                    discipline.teacherModels?.forEach { teacher ->
                                                        Surface(
                                                            onClick = { onTeacherClick(teacher.id) },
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
                                                                    text = teacher.fullName ?: "Невідомо",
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
    }
}