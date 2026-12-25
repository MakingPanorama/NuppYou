package com.icrying.nupp.communication.auth

import com.icrying.nupp.communication.LocalDateRuSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import java.time.LocalDate

@Serializable
data class AccountProfileDto(
    val id: Int,
    val username: String,
    val email: String,
    val isBlocked: Boolean,
    val isTeacher: Boolean,
    val isParent: Boolean,
    val isGuestUser: Boolean,
    val accounts: List<StudentProfileDto>
)

@Serializable
data class StudentProfileDto(
    val id: Int,
    val type: Int,
    val firstName: String,
    val lastName: String,
    val secondName: String,
    val isSelected: Boolean,
    val additionalData: AdditionalDataDto
)

@Serializable
data class AdditionalDataDto(
    val blockedByDekanat: Boolean,
    val facultyId: Int,
    val facultyName: String,
    val facultyFullName: String,
    val groupId: Int,
    val groupName: String,
    val specialityId: Int,
    val specialtyName: String,
    val specialtyNameFull: String,
    val course: Int,
    val educationFormId: Int,
    val educationFormName: String,
    val educationLevelId: Int,
    val educationLevelName: String,
    val financeType: Int,
    val contractNumber: String,
    @Serializable(with = LocalDateRuSerializer::class)
    val balanceDate: LocalDate
)

@Serializable
data class LoginRequest(
    val username: String,
    val password: String,
    @SerialName("app_key") val appKey: String = ""
)

@Serializable
data class AuthResponse(
    @SerialName("access_token") val accessToken: String
)

interface StudentApi {
    @GET("additional/user/info")
    suspend fun getUserInfo(): AccountProfileDto

    @POST("login")
    suspend fun logIn(
        @Body request: LoginRequest
    ): AuthResponse
}