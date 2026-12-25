package com.icrying.nupp.communication.auth

import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class TokenManager(private val prefs: SharedPreferences) {
    @Volatile
    private var cachedAccessToken: String? = prefs.getString(KEY_ACCESS_TOKEN, null)
    private val _accessTokenFlow = MutableStateFlow(cachedAccessToken)
    val accessTokenFlow: StateFlow<String?> = _accessTokenFlow.asStateFlow()
    fun saveTokens(accessToken: String, refreshToken: String? = null) {
        cachedAccessToken = accessToken
        _accessTokenFlow.update { accessToken }
        prefs.edit {
            putString(KEY_ACCESS_TOKEN, accessToken)
            .apply {
                if (refreshToken != null) putString(KEY_REFRESH_TOKEN, refreshToken)
            }
        }
    }

    fun getAccessToken(): String? = cachedAccessToken
    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    fun clearAllTokens() {
        cachedAccessToken = null
        prefs.edit {
            remove(KEY_ACCESS_TOKEN)
                .remove(KEY_REFRESH_TOKEN)
        }
    }
    companion object {
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
    }
}