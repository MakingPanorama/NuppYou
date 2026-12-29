package com.icrying.nupp.model.education

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.icrying.nupp.communication.NetworkModule
import com.icrying.nupp.communication.auth.DisciplineDto
import com.icrying.nupp.communication.auth.OverallPerformanceDto
import com.icrying.nupp.communication.auth.SemesterDto
import com.icrying.nupp.communication.auth.StudentApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PerformanceState(
    val isLoading: Boolean = false,
    val overallPerformanceDto: OverallPerformanceDto? = null,
    val semesterList: List<SemesterDto>? = null,
    val selectedSemester: Int = -1,
    val errorMessage: String? = null
)

class PerformanceViewModel(
    private val studentApi: StudentApi = NetworkModule.studentApi
): ViewModel() {
    private val _performanceState: MutableStateFlow<PerformanceState> = MutableStateFlow(PerformanceState())
    val performanceState = _performanceState.asStateFlow()

    init {
        fetchOverallPerformance()
    }

    fun fetchOverallPerformance() {
        if (_performanceState.value.isLoading) return

        viewModelScope.launch {
            _performanceState.update { it.copy(isLoading = true) }
            try {
                val overallPerformance = studentApi.getOverallPerformance()
                val semesterList = studentApi.getSemesterList()
                _performanceState.update { it.copy(semesterList = semesterList, overallPerformanceDto = overallPerformance, selectedSemester = semesterList.last().overallSemester) }
                Log.d("PerformanceDebug", "Successfully loaded data: $overallPerformance")
                Log.d("PerformanceDebug", "Received semesters data: $semesterList")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("PerformanceDebug", "Error while fetching data: $e")
                _performanceState.update { it.copy(errorMessage = e.localizedMessage ?: "Невідома помилка") }
            } finally {
                _performanceState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onSemesterClick(semesterNumber: Int) {
        if (semesterNumber != _performanceState.value.selectedSemester) {
            _performanceState.update { it.copy(selectedSemester = semesterNumber) }
        }
    }
}