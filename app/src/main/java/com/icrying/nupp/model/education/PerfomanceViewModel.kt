package com.icrying.nupp.model.education

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.icrying.nupp.communication.NetworkModule
import com.icrying.nupp.communication.auth.OverallPerformanceDto
import com.icrying.nupp.communication.auth.StudentApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PerformanceState(
    val isLoading: Boolean,
    val overallPerformanceDto: OverallPerformanceDto? = null
)

class PerfomanceViewModel(
    private val studentApi: StudentApi = NetworkModule.studentApi
): ViewModel() {
    private val _perfomanceState: MutableStateFlow<PerformanceState> = MutableStateFlow(PerformanceState(
        isLoading = false
    ))
    val perfomanceState = _perfomanceState.asStateFlow()

    fun fetchAllSessions() {
        viewModelScope.launch {
            _perfomanceState.update { it.copy(isLoading = true) }
            try {
                val overallPerformance = studentApi.getOverallPerformance()
                _perfomanceState.update { it.copy(overallPerformanceDto = overallPerformance) }

                Log.d("PerfomanceDebug", "Succesfully loaded data: $overallPerformance")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("PerfomanceDebug", "Error while loading data: $e")
            } finally {
                _perfomanceState.update { it.copy(isLoading = false) }
            }
        }
    }
}