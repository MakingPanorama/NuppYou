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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class TeacherSearchState(
    val teacherName: String = "",
    val teachers: List<TeacherDto>? = null,
    val isRefreshing: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class TeachersViewModel(
    private val studentApi: StudentApi = NetworkModule.studentApi,
    private val scheduleApi: ScheduleApi = NetworkModule.scheduleApi
): ViewModel() {
    private val _searchState: MutableStateFlow<TeacherSearchState> = MutableStateFlow(TeacherSearchState())
    private val state = _searchState.value

    val searchState: StateFlow<TeacherSearchState> = _searchState.asStateFlow()

    fun onChangeTeacherName(newName: String) {
        if (newName != state.teacherName) {
            _searchState.update {
                it.copy(teacherName = newName)
            }
        }
    }

    fun getTeachersByName(isRefreshing: Boolean = false) {
        if (state.teacherName.isBlank() || state.isLoading || state.isRefreshing) return

        viewModelScope.launch {
            _searchState.update { it.copy(isLoading = (!isRefreshing), isRefreshing = isRefreshing, errorMessage = null) }
            try {
                val foundTeachers = studentApi.getSearchTeachers(FindTeacherRequest(
                    name = state.teacherName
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