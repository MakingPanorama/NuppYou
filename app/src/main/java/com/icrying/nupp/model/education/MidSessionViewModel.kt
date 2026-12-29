package com.icrying.nupp.model.education

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.icrying.nupp.communication.NetworkModule
import com.icrying.nupp.communication.auth.MidSessionDisciplineDto
import com.icrying.nupp.communication.auth.MidSessionDto
import com.icrying.nupp.communication.auth.MidSessionRequest
import com.icrying.nupp.communication.auth.SemesterDto
import com.icrying.nupp.communication.auth.StudentApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MidSessionState(
    val selectedSemester: Int = 0,
    val semesters: List<SemesterDto>? = null,
    val data: List<MidSessionDisciplineDto>? = null,
    val errorMessage: String? = null,
    val warningMessage: String? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false
)
class MidSessionViewModel(
    private val studentApi: StudentApi = NetworkModule.studentApi
): ViewModel() {
    private val _midSessionState: MutableStateFlow<MidSessionState> = MutableStateFlow(MidSessionState())
    val midSessionState = _midSessionState.asStateFlow()

    init {
        fetchSemesters()
        fetchMidSessionControlBySemester()
    }

    fun fetchSemesters() {
        viewModelScope.launch {
            _midSessionState.update { it.copy(isLoading = true) }
            try {
                val semesters = studentApi.getSemesterList()
                    .sortedBy { it.overallSemester }
                _midSessionState.update { it.copy(semesters = semesters) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MidSessionDebug", "Error: $e")
            } finally {
                _midSessionState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun fetchMidSessionControlBySemester(isRefreshing: Boolean = false) {
        if (_midSessionState.value.isLoading || _midSessionState.value.isRefreshing || _midSessionState.value.semesters.isNullOrEmpty()) return;

        viewModelScope.launch {
            _midSessionState.update { it.copy(isLoading = (!isRefreshing), isRefreshing = isRefreshing) }
            try {
                val semesters = _midSessionState.value.semesters
                val semester = semesters?.find { it.overallSemester == _midSessionState.value.selectedSemester }
                if (semester == null) {
                    _midSessionState.update { it.copy(errorMessage = "Не знайдено семестр!") }
                    return@launch
                }

                val midsession: MidSessionDto = studentApi.getMidSessionMarks(MidSessionRequest(
                    semester.id
                ))

                _midSessionState.update { it.copy(semesters = semesters, selectedSemester = semester.overallSemester, data = midsession.data) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MidSessionDebug", "Error: $e")
            } finally {
                _midSessionState.update { it.copy(isLoading = false, isRefreshing = false) }
            }
        }
    }

    fun onSemesterClick(semester: Int) {
        if (semester != _midSessionState.value.selectedSemester) {
            _midSessionState.update { it.copy(selectedSemester = semester, data = null) }
            fetchMidSessionControlBySemester()
        }
    }
}