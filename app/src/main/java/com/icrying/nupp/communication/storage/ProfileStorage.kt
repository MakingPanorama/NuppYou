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
    private val file = File(context.applicationContext.filesDir, "student_info.json")
    private val json = Json { ignoreUnknownKeys = true }

    private val _profileFlow = MutableStateFlow(loadFromDisk())
    val profileFlow: StateFlow<AccountProfileDto?> = _profileFlow.asStateFlow()
    fun save(profile: AccountProfileDto) {
        file.writeText(json.encodeToString(profile))
        _profileFlow.value = profile
    }
    private fun loadFromDisk(): AccountProfileDto? =
        if (file.exists()) {
            runCatching { json.decodeFromString<AccountProfileDto>(file.readText()) }.getOrNull()
        } else null

    fun clear() {
        if (file.exists()) file.delete()
        _profileFlow.value = null
    }
}

class ScheduleStorage(context: Context) {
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
}