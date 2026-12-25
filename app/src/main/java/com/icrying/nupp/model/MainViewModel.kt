package com.icrying.nupp.model

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.icrying.nupp.communication.NetworkModule
import com.icrying.nupp.communication.ScheduleApi
import com.icrying.nupp.communication.ScheduleRequest
import com.icrying.nupp.communication.toLessons
import com.icrying.nupp.ui.navigation.AppTab
import com.icrying.nupp.ui.schedule.buildDay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import kotlin.coroutines.cancellation.CancellationException

enum class LoadDirection { NEXT, PREVIOUS }
class MainViewModel(
    private val scheduleApi: ScheduleApi = NetworkModule.createApi(ScheduleApi::class.java)
) : ViewModel() {
    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    private val _uiState = MutableStateFlow(createInitialUiState())
    private val _scrollToCurrentDayEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    val scrollToCurrentDayEvent = _scrollToCurrentDayEvent.asSharedFlow()
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    fun onTabClicked(tab: AppTab) {
        if (tab == AppTab.SCHEDULE) {
            val currentDay = LocalDate.now(ZoneId.of("Europe/Kyiv"))
            //val startMonth = currentDay.withDayOfMonth(1)
            //val endMonth = currentDay.withDayOfMonth(currentDay.lengthOfMonth())

            refreshSchedule(merge=false)
            _scrollToCurrentDayEvent.tryEmit(Unit)
            _uiState.update {current -> current.copy(selectedDay = currentDay)}
        }

        _selectedTab.value = tab
    }

    fun loadMoreOrLessDays(
        direction: LoadDirection = LoadDirection.NEXT,
        count: Long = 14L
    ) {
        val currentState = _uiState.value
        if (currentState.isLoadingMore) return

        val (fromDate, toDate) = when (direction) {
            LoadDirection.NEXT -> {
                val start = currentState.days.last().date.plusDays(1)
                start to start.plusDays(count - 1)
            }

            LoadDirection.PREVIOUS -> {
                val end = currentState.days.first().date.minusDays(1)
                end.minusDays(count - 1) to end
            }
        }
        Log.d(
            "ScheduleProbs",
            "loadMoreDays: dir=$direction, count=$count | from=$fromDate -> to=$toDate"
        )

        val newDays = buildDay(fromDate, toDate)

        _uiState.update { state ->
            val mergedDays = when (direction) {
                LoadDirection.NEXT -> state.days + newDays
                LoadDirection.PREVIOUS -> newDays + state.days
            }.distinctBy { it.date }

            state.copy(
                days = mergedDays
            )
        }
        refreshSchedule(dateStart = fromDate, dateEnd = toDate, merge = true)
    }

    fun onDateClicked(day: DayItem) {
        if (day.date == _uiState.value.selectedDay) return
        _uiState.update { current ->
            current.copy(selectedDay = day.date)
        }
    }

    fun refreshSchedule(
        dateStart: LocalDate = LocalDate.now().withDayOfMonth(1),
        dateEnd: LocalDate = LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth()),
        studentID: Int = 31224, merge: Boolean) {
        if (merge && _uiState.value.isLoadingMore) return
        if (!merge && _uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update {
                if (merge)  it.copy(isLoadingMore = true)
                else  it.copy(isRefreshing = true)
            }

            try {
                val request = ScheduleRequest(
                    dateStart = dateStart,
                    dateEnd = dateEnd,
                    studentId = studentID // 31224 for e.x
                )
                Log.d("ScheduleProbs", "dateStart -> $dateStart , dateEnd -> $dateEnd", Throwable())

                val lessons = scheduleApi.getStudentSchedule(request).toLessons()
                val grouped = lessons.groupBy { LocalDate.parse(it.date) }
                Log.d("ScheduleProbs", "LESSONS: $grouped")

                _uiState.update { current ->
                    current.copy(
                        lessonsByDay = if (merge) current.lessonsByDay + grouped else grouped
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ScheduleProbe", "Refresh failed", e)
            } finally {
                _uiState.update {
                    it.copy(isRefreshing = false, isLoadingMore = false)
                }
            }
        }
    }

    private fun createInitialUiState(): ScheduleUiState {
        val today = LocalDate.now(ZoneId.of("Europe/Kyiv"))
        val days: List<DayItem> = buildDay(today, today.plusDays(14))

        return ScheduleUiState(
            selectedDay = today,
            days = days
        )
    }
}