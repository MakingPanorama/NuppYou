package com.icrying.nupp.model

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.icrying.nupp.communication.NetworkModule
import com.icrying.nupp.communication.auth.AccountProfileDto
import com.icrying.nupp.communication.auth.AuthResponse
import com.icrying.nupp.communication.auth.LoginRequest
import com.icrying.nupp.communication.auth.StudentApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import kotlin.coroutines.cancellation.CancellationException

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

class LoginViewModel(
    private val studentApi: StudentApi = NetworkModule.createApi(StudentApi::class.java),
): ViewModel() {
    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState: StateFlow<LoginUiState> = _loginState.asStateFlow()

    fun onUsernameChanged(newUsername: String) {
        _loginState.update { it.copy(username = newUsername) }
    }

    fun onPasswordChanged(newPassword: String) {
        _loginState.update { it.copy(password = newPassword) }
    }

    fun attemptLogIn() {
        val current = _loginState.value

        if (current.isLoading || current.username.isBlank() || current.password.isBlank() ) return

        viewModelScope.launch {
            _loginState.update {it.copy(isLoading = true, errorMessage = null)}
            try {
                val response: AuthResponse = studentApi.logIn(LoginRequest(
                    username = current.username,
                    password = current.password
                ))

                NetworkModule.tokenManager.saveTokens(response.accessToken)
                val infoResponse: AccountProfileDto = studentApi.getUserInfo()
                Log.d("LOGIN", "Account Profile: $infoResponse")
                NetworkModule.profileStorage.save(infoResponse)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                val body = e.response()?.errorBody()?.string()?.trim()
                val errorMessage = body?.takeIf { it.isNotEmpty() } ?: "Помилка ${e.code()}"
                _loginState.update { it.copy(errorMessage=errorMessage) }
            } catch (e: Exception) {
                _loginState.update { it.copy(errorMessage = e.localizedMessage ?: "Помилка мережі") }
            } finally {
                _loginState.update { it.copy(isLoading = false) }
            }
        }
    }
}