package com.icrying.nupp.communication.storage

import android.content.Context
import android.util.Log
import com.icrying.nupp.communication.auth.AccountProfileDto
import com.icrying.nupp.model.Lesson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import java.time.LocalDate

class ProfileStorage(context: Context) {
    private val applicationContext = context.applicationContext
    private val studentInfo = File(applicationContext.filesDir, "student_info.json")
    private val scheduleInfo = File(applicationContext.filesDir, "schedule_info.json")
    private val json = Json { ignoreUnknownKeys = true }

    private val _profileFlow: MutableStateFlow<AccountProfileDto?> = MutableStateFlow(loadFromDisk(studentInfo))
    private val _scheduleFlow: MutableStateFlow<Map<String, List<Lesson>>?> = MutableStateFlow(loadFromDisk(scheduleInfo))
    val profileFlow: StateFlow<AccountProfileDto?> = _profileFlow.asStateFlow()
    val scheduleFlow: StateFlow<Map<String, List<Lesson>>?> = _scheduleFlow.asStateFlow()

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
        val trimmed = current.filterKeys { dateStr ->
            val date =
                runCatching { LocalDate.parse(dateStr) }.getOrNull() ?: return@filterKeys false
            !date.isBefore(minDate) && !date.isAfter(minDate.plusDays(60))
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

    private inline fun <reified T> loadFromDisk(file: File): T? =
        if (file.exists()) {
            runCatching { json.decodeFromString<T>(file.readText()) }.getOrNull()
        } else null

    suspend fun saveSchedule(schedule: Map<String, List<Lesson>>) = save(schedule, _scheduleFlow, scheduleInfo)
    suspend fun saveProfile(profile: AccountProfileDto) = save(profile, _profileFlow, studentInfo)

    fun clear(file: File) {
        if (file.exists()) file.delete()
        _profileFlow.value = null
    }
}

/*class ScheduleStorage(context: Context) {
    private val file = File(context.applicationContext.filesDir, "schedule_cache.json")
    private val json = Json { ignoreUnknownKeys = true }

    // Ключ — дата у форматі ISO ("2026-12-26"), значення — список пар
    private val _scheduleFlow: MutableStateFlow<Map<String, List<Lesson>>?> =
        MutableStateFlow(loadFromDisk())
    val scheduleFlow: StateFlow<Map<String, List<Lesson>>?> = _scheduleFlow.asStateFlow()

    suspend fun saveDays(newDays: Map<String, List<Lesson>>) = withContext(Dispatchers.IO) {
        val current = _scheduleFlow.value?.toMutableMap() ?: mutableMapOf()
        current.putAll(newDays)

        // Залишаємо максимум 1 місяць назад (за бажанням додай і верхню межу plusDays(30))
        val minDate = LocalDate.now().minusDays(30)
        val trimmed = current.filterKeys { dateStr ->
            val date =
                runCatching { LocalDate.parse(dateStr) }.getOrNull() ?: return@filterKeys false
            !date.isBefore(minDate) && !date.isAfter(minDate.plusDays(60))
        }
            .toList()
            .sortedBy { it.first }
            .toMap()

        val tempFile = File(file.parentFile, "${file.name}.tmp")
        tempFile.writeText(json.encodeToString(trimmed))
        Log.d("ScheduleStorage", "saveDays: отримано ${newDays.size}, після фільтру ${trimmed.size}, файл=${file.absolutePath}")
        val renamed = tempFile.renameTo(file)
        Log.d("ScheduleStorage", "renameTo result=$renamed, exists=${file.exists()}, size=${file.length()}")

        _scheduleFlow.value = trimmed
    }

    fun getDay(date: LocalDate): List<Lesson>? = _scheduleFlow.value?.get(date.toString())

    private fun loadFromDisk(): Map<String, List<Lesson>>? =
        if (file.exists()) {
            runCatching {
                json.decodeFromString<Map<String, List<Lesson>>>(file.readText())
            }.getOrNull()
        } else null

    fun clear() {
        if (file.exists()) file.delete()
        _scheduleFlow.value = null
    }
} */