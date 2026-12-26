package com.icrying.nupp.model

import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
data class Lesson(
    val date: String,
    val number: Int,
    val title: String,
    val shortTitle: String,
    val typeLabel: String,
    val timeStart: String,
    val timeEnd: String,
    val classroom: String,
    val teacher: String,
    val groups: String
)

data class DayItem(
    val date: LocalDate,
    val shortLabel: String,
    val dateLabel: String,
)

data class ScheduleUiState(
    val isLoading: Boolean = false,
    val selectedDay: LocalDate,
    val days: List<DayItem> = emptyList(),
    val lessonsByDay: Map<LocalDate, List<Lesson>> = emptyMap(),
    val errorMessage: String? = null,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false
)
