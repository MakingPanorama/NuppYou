package com.icrying.nupp.model.education

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.icrying.nupp.communication.NetworkModule
import com.icrying.nupp.communication.ScheduleApi
import com.icrying.nupp.communication.auth.FindTeacherRequest
import com.icrying.nupp.communication.auth.StudentApi
import com.icrying.nupp.communication.auth.TeacherDto
import com.icrying.nupp.model.Lesson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.time.Duration.Companion.milliseconds

data class TeacherSearchState(
    val teacherName: String = "",
    val teachers: List<TeacherDto>? = null,
    val isRefreshing: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@OptIn(FlowPreview::class)
class TeachersViewModel(
    private val studentApi: StudentApi = NetworkModule.studentApi,
    private val scheduleApi: ScheduleApi = NetworkModule.scheduleApi
): ViewModel() {
    private val _searchState: MutableStateFlow<TeacherSearchState> = MutableStateFlow(TeacherSearchState())
    val searchState: StateFlow<TeacherSearchState> = _searchState.asStateFlow()

    init {
        _searchState
            .map { it.teacherName }
            .distinctUntilChanged()
            .debounce(400L.milliseconds)
            .onEach { name ->
                if (name.length < 3) {
                    _searchState.update { it.copy(teachers = emptyList()) }
                } else {
                    Log.d("TeacherSearchDebug", "Looking for ${_searchState.value.teacherName}")
                    getTeachersByName()
                }
            }
            .launchIn(viewModelScope)
    }

    fun onChangeTeacherName(newName: String) {
        Log.d("TeacherSearchDebug", "The new name: $newName")
        _searchState.update {
            it.copy(teacherName = newName)
        }
    }

    fun getTeachersByName(isRefreshing: Boolean = false) {
        if (_searchState.value.teacherName.isBlank() || _searchState.value.isLoading || _searchState.value.isRefreshing) return

        viewModelScope.launch {
            _searchState.update { it.copy(isLoading = (!isRefreshing), isRefreshing = isRefreshing, errorMessage = null) }
            try {
                val foundTeachers = studentApi.getSearchTeachers(FindTeacherRequest(
                    name = _searchState.value.teacherName
                ))

                _searchState.update { it.copy(teachers = foundTeachers) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("SearchTeacherDebug", "Error: $e")
                _searchState.update { it.copy(errorMessage = e.localizedMessage) }
            } finally {
                _searchState.update { it.copy(isRefreshing = false, isLoading = false) }
            }
        }
    }
}