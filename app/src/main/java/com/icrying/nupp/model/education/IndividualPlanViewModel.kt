package com.icrying.nupp.model.education

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.icrying.nupp.communication.NetworkModule
import com.icrying.nupp.communication.auth.DisciplineDto
import com.icrying.nupp.communication.auth.IndividualPlanRequest
import com.icrying.nupp.communication.auth.SemesterDto
import com.icrying.nupp.communication.auth.StudentApi
import com.icrying.nupp.communication.storage.CacheFile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.util.concurrent.TimeUnit

data class IndividualState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val individualPlan: Map<SemesterDto, List<DisciplineDto>>? = emptyMap(),
    val semesters: List<SemesterDto>? = null,
    val selectedSemesters: Int = -1,
    val errorMessage: String? = null,
    val warningMessage: String? = null
)

val expireCacheTime = TimeUnit.DAYS.toMillis(7)
val isExpired = NetworkModule.profileStorage.isCacheExpired(CacheFile.INDIVIDUAL_PLAN, expireCacheTime)

class IndividualPlanViewModel(
    private val studentApi: StudentApi = NetworkModule.studentApi
): ViewModel() {
    private val _individualState: MutableStateFlow<IndividualState> = MutableStateFlow(IndividualState())
    val individualState = _individualState.asStateFlow()
    init {
        val hasCache = loadFromCache()
        if (!hasCache || isExpired) {
            fetchIndividualPlan()
        }
    }

    fun loadFromCache(): Boolean {
        val cached = NetworkModule.profileStorage.individualFlow.value
        if (cached.isNullOrEmpty()) {
            return false
        }
        val semestersList: List<SemesterDto> = cached.keys.sortedBy { it.overallSemester }

        _individualState.update {
            it.copy(
                individualPlan = cached,
                semesters = semestersList,
                warningMessage = "Дані з кешу ${NetworkModule.profileStorage.getLastCacheDate(
                    CacheFile.INDIVIDUAL_PLAN)}"
            )
        }
        return true
    }

    fun fetchIndividualPlan(isRefreshing: Boolean = false) {
        if (_individualState.value.isLoading || _individualState.value.isRefreshing) return

        viewModelScope.launch {
            _individualState.update { it.copy(isLoading = !isRefreshing, isRefreshing = isRefreshing) }
            try {
                val semesters: List<SemesterDto> = studentApi.getSemesterList()
                    .sortedBy { it.overallSemester }
                val targetSemester = _individualState.value.selectedSemesters
                val index = semesters
                    .indexOfFirst { it.overallSemester == targetSemester }
                    .coerceAtLeast(0)
                _individualState.update { it.copy(semesters = semesters, selectedSemesters = semesters[index].overallSemester) }
                val individualPlanRequest = IndividualPlanRequest(
                    year = semesters[index].year,
                    semester = semesters[index].semester,
                    semesterId = semesters[index].id
                )
                val individualPlan: List<DisciplineDto> = studentApi.getUserIndividualPlan(individualPlanRequest)
                _individualState.update { it.copy(
                    individualPlan = mapOf(semesters[index] to individualPlan),
                    warningMessage = null,
                    errorMessage = null
                ) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("PlanDebug", "Error while fetching individual plan: $e")
                _individualState.update { it.copy(errorMessage = e.localizedMessage ?: "Невідома помилка", warningMessage = "Завантажено з кешу: ${NetworkModule.profileStorage.getLastCacheDate(
                    CacheFile.INDIVIDUAL_PLAN)}") }
            } catch (e: HttpException) {
                _individualState.update { it.copy(errorMessage = e.localizedMessage ?: "Невідома помилка") }
            } finally {
                _individualState.update { it.copy(isLoading = false, isRefreshing = false) }
            }
        }
    }

    fun fetchIndividualById() {
        if (_individualState.value.isLoading || _individualState.value.isRefreshing) return

        viewModelScope.launch {
            _individualState.update { it.copy(isLoading = true) }
            try {
                val semesters = _individualState.value.semesters
                val semesterIndex = semesters?.indexOfFirst { it.overallSemester == _individualState.value.selectedSemesters } ?: -1

                if (semesters.isNullOrEmpty() || semesterIndex == -1) {
                    _individualState.update { it.copy(
                        errorMessage = "Не вдалося знайти дані за цей семестр"
                    ) }
                    return@launch
                }

                val individualRequest = IndividualPlanRequest(
                    year = semesters[semesterIndex].year,
                    semester = semesters[semesterIndex].semester,
                    semesterId = semesters[semesterIndex].id
                )
                val response = studentApi.getUserIndividualPlan(individualRequest)
                if (_individualState.value.individualPlan.orEmpty()[semesters[semesterIndex]] != response) {
                    val updatedMap =
                        _individualState.value.individualPlan.orEmpty() + (semesters[semesterIndex] to response)
                    _individualState.update {
                        it.copy(
                            individualPlan = updatedMap,
                            warningMessage = null,
                        )
                    }
                    NetworkModule.profileStorage.saveIndividualPlanSemester(individualPlan = updatedMap)
                }
                _individualState.update { it.copy(
                    errorMessage = null
                ) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _individualState.update { it.copy(errorMessage = e.localizedMessage ?: "Невідома помилка", warningMessage = "Завантажено з кешу: ${NetworkModule.profileStorage.getLastCacheDate(
                    CacheFile.INDIVIDUAL_PLAN)}") }
            } finally {
                _individualState.update { it.copy(isLoading = false, isRefreshing = false) }
            }
        }
    }

    fun onSemesterClick(semesterNumber: Int) {
        if (semesterNumber != _individualState.value.selectedSemesters) {
            _individualState.update { it.copy(selectedSemesters = semesterNumber) }
            fetchIndividualById()
        }
    }
}