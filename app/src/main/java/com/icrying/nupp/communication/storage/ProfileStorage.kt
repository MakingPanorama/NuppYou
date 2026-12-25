package com.icrying.nupp.communication.storage

import android.content.Context
import com.icrying.nupp.communication.auth.AccountProfileDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import java.io.File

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