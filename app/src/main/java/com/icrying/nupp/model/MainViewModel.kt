package com.icrying.nupp.model

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.icrying.nupp.communication.NetworkModule
import com.icrying.nupp.communication.ScheduleApi
import com.icrying.nupp.communication.ScheduleDayDto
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
    private val scheduleApi: ScheduleApi = NetworkModule.scheduleApi
) : ViewModel() {
    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    private val _uiState = MutableStateFlow(createInitialUiState())
    private val _scrollToCurrentDayEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    val scrollToCurrentDayEvent = _scrollToCurrentDayEvent.asSharedFlow()
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    val profileStorage = NetworkModule.profileStorage.profileFlow
    fun onTabClicked(tab: AppTab) {
        if (tab == AppTab.SCHEDULE) {
            val currentDay = LocalDate.now(ZoneId.of("Europe/Kyiv"))
            if (_selectedTab.value == AppTab.SCHEDULE) {
                _uiState.update { current -> current.copy(selectedDay = currentDay) }
                _scrollToCurrentDayEvent.tryEmit(Unit)
            } else {
                loadFromCache()
                _uiState.update {current -> current.copy(selectedDay = currentDay)}
            }
        }

        _selectedTab.value = tab
    }

    init {
        loadFromCache()
    }

    private fun loadFromCache(): Boolean {
        val today = LocalDate.now(ZoneId.of("Europe/Kyiv"))
        val cached = NetworkModule.scheduleStorage.scheduleFlow.value
        if (cached.isNullOrEmpty()) {
            _uiState.update {
                it.copy(days = buildDay(today.minusDays(14), today.plusDays(14)))
            }
            return false
        }
        val mapped = cached.mapKeys { LocalDate.parse(it.key) }

        val minCachedDate = minOf(mapped.keys.min(), today)
        val maxCachedDate = maxOf(mapped.keys.max(), today.plusDays(14))
        val days = buildDay(minCachedDate, maxCachedDate)

        Log.d("ScheduleProbs", "Loaded lessons from cache: $mapped")
        _uiState.update { state ->
            state.copy(lessonsByDay = mapped, days = days )
        }
        return true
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

        refreshSchedule(dateStart = fromDate, dateEnd = toDate, merge = true, direction)
    }

    fun onDateClicked(day: DayItem) {
        if (day.date == _uiState.value.selectedDay) return
        _uiState.update { current ->
            current.copy(selectedDay = day.date)
        }
    }

    fun refreshSchedule(
        dateStart: LocalDate = LocalDate.now().withDayOfMonth(1),
        dateEnd: LocalDate = LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth()), merge: Boolean, direction: LoadDirection? = null) {
        if (merge && _uiState.value.isLoadingMore) return
        if (!merge && _uiState.value.isLoading) return
        if (direction != null && _uiState.value.isLoadingMore) return
        if (direction == null && _uiState.value.isRefreshing) return

        viewModelScope.launch {
            _uiState.update {
                if (direction !=null)  it.copy(isLoadingMore = true)
                else  it.copy(isRefreshing = true)
            }

            try {
                if (profileStorage.value?.accounts.isNullOrEmpty()) {
                    val data = NetworkModule.studentApi.getUserInfo()
                    NetworkModule.profileStorage.save(data)
                }
                val studentID = profileStorage.value?.accounts!!.first().id
                val request = ScheduleRequest(
                    dateStart = dateStart,
                    dateEnd = dateEnd,
                    studentId = studentID // 31224 for e.x
                )
                Log.d("ScheduleProbs", "dateStart -> $dateStart , dateEnd -> $dateEnd", Throwable())

                val date: List<ScheduleDayDto> = scheduleApi.getStudentSchedule(request)
                val lessons = date.toLessons()
                val grouped = lessons.groupBy { LocalDate.parse(it.date) }
                Log.d("ScheduleProbs", "LESSONS: $grouped")

                NetworkModule.scheduleStorage.saveDays(
                    grouped.mapKeys { it.key.toString() }
                )

                Log.d("ScheduleProbs", "Lessons: $grouped")
                val newDays = if (direction != null) buildDay(dateStart, dateEnd) else emptyList()

                _uiState.update { current ->
                    val updatedDays = when (direction) {
                        LoadDirection.NEXT -> (current.days + newDays)
                        LoadDirection.PREVIOUS -> (newDays + current.days)
                        null -> current.days
                    }
                        .distinctBy { it.date }
                        .sortedBy { it.date }

                    val withoutUpdateRange = current.lessonsByDay.filterKeys { date ->
                        date.isBefore(dateStart) || date.isAfter(dateEnd)
                    }
                    current.copy(
                        days = updatedDays,
                        lessonsByDay = if (merge) withoutUpdateRange + grouped else grouped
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

        return ScheduleUiState(
            selectedDay = today,
        )
    }
}