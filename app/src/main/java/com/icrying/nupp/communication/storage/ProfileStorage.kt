package com.icrying.nupp.communication.storage

import android.content.Context
import android.util.Log
import com.icrying.nupp.communication.auth.AccountProfileDto
import com.icrying.nupp.communication.auth.DisciplineDto
import com.icrying.nupp.communication.auth.SemesterDto
import com.icrying.nupp.model.Lesson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Date
import java.util.Locale

enum class CacheFile(val fileName: String) {
    STUDENT_INFO("student_info.json"),
    INDIVIDUAL_PLAN("individual_info.json"),
    SCHEDULE_INFO("schedule_info.json")
}

class ProfileStorage(context: Context) {
    private val applicationContext = context.applicationContext
    private val studentInfo = File(applicationContext.filesDir, "student_info.json")
    private val scheduleInfo = File(applicationContext.filesDir, "schedule_info.json")
    private val individualInfo = File(applicationContext.filesDir, "individual_info.json")
    private val json = Json {
        ignoreUnknownKeys = true
        allowStructuredMapKeys = true
    }

    private val _profileFlow: MutableStateFlow<AccountProfileDto?> = MutableStateFlow(loadFromDisk(studentInfo))
    private val _scheduleFlow: MutableStateFlow<Map<String, List<Lesson>>?> = MutableStateFlow(loadFromDisk(scheduleInfo))
    private val _individualFlow: MutableStateFlow<Map<SemesterDto, List<DisciplineDto>>?> = MutableStateFlow(loadFromDisk(individualInfo))
    val profileFlow: StateFlow<AccountProfileDto?> = _profileFlow.asStateFlow()
    val scheduleFlow: StateFlow<Map<String, List<Lesson>>?> = _scheduleFlow.asStateFlow()
    val individualFlow: StateFlow<Map<SemesterDto, List<DisciplineDto>>?> = _individualFlow.asStateFlow()

    private suspend inline fun <reified T> save(
        data: T,
        flow: MutableStateFlow<T?>,
        file: File
        ) = withContext(Dispatchers.IO) {

        file.writeText(json.encodeToString(data))
        flow.value = data
    }

    /**
     * Окрема функція для розкладу пар, так як використовується обрізання даних максимум місяць вперед/назад від сьогоднішнього дня
     */
    suspend fun saveDays(newDays: Map<String, List<Lesson>>) = withContext(Dispatchers.IO) {
        val current = _scheduleFlow.value?.toMutableMap() ?: mutableMapOf()
        current.putAll(newDays)

        // Залишаємо максимум 1 місяць назад (за бажанням додай і верхню межу plusDays(30))
        val minDate = LocalDate.now().minusDays(30)
        val maxDate = LocalDate.now().plusDays(30)
        val trimmed = current.filterKeys { dateStr ->
            val date =
                runCatching { LocalDate.parse(dateStr) }.getOrNull() ?: return@filterKeys false
            !date.isBefore(minDate) && !date.isAfter(maxDate)
        }
            .toList()
            .sortedBy { it.first }
            .toMap()

        val tempFile = File(scheduleInfo.parentFile, "${scheduleInfo.name}.tmp")
        tempFile.writeText(json.encodeToString(trimmed))
        Log.d("ScheduleStorage", "saveDays: отримано ${newDays.size}, після фільтру ${trimmed.size}, файл=${scheduleInfo.absolutePath}")
        val renamed = tempFile.renameTo(scheduleInfo)
        Log.d("ScheduleStorage", "renameTo result=$renamed, exists=${scheduleInfo.exists()}, size=${scheduleInfo.length()}")

        _scheduleFlow.value = trimmed
    }

    fun getLastCacheDate(cacheFile: CacheFile): String? {
        val file = File(applicationContext.filesDir, cacheFile.fileName)
        if (!file.exists()) return null

        val formatter = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        return formatter.format(Date(file.lastModified()))
    }

    fun isCacheExpired(cacheFile: CacheFile, maxAgeMillis: Long): Boolean {
        val file = when (cacheFile) {
            CacheFile.STUDENT_INFO -> studentInfo
            CacheFile.INDIVIDUAL_PLAN -> individualInfo
            CacheFile.SCHEDULE_INFO -> scheduleInfo
        }
        return file.isExpired(maxAgeMillis)
    }

    private fun File.isExpired(maxAgeMillis: Long): Boolean {
        return !exists() || System.currentTimeMillis() - lastModified() > maxAgeMillis
    }

    private inline fun <reified T> loadFromDisk(file: File): T? =
        if (file.exists()) {
            runCatching { json.decodeFromString<T>(file.readText()) }.getOrNull()
        } else null

    suspend fun saveSchedule(schedule: Map<String, List<Lesson>>) = save(schedule, _scheduleFlow, scheduleInfo)
    suspend fun saveProfile(profile: AccountProfileDto) = save(profile, _profileFlow, studentInfo)
    suspend fun saveIndividualPlanSemester(individualPlan: Map<SemesterDto, List<DisciplineDto>>) = save(individualPlan, _individualFlow, individualInfo)

    fun clear(file: File) {
        if (file.exists()) file.delete()
        _profileFlow.value = null
    }
}