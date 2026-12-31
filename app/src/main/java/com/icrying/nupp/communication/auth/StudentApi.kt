package com.icrying.nupp.communication.auth

import androidx.compose.ui.graphics.Color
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

/**
 * Модель семестру, що повертається в API
 */
@Serializable
data class SemesterDto(
    val id: Int,
    val year: Int,
    val semester: Int,
    val course: Int,
    @SerialName("number") val overallSemester: Int
)

@Serializable
data class DisciplineDto(
    val disciplineName: String,
    val departmentName: String,
    val departmentFullName: String,
    val group: String? = null,
    val hours: Int,
    val credit: Int,
    @SerialName("type1") val lectionTime: Int? = null,
    @SerialName("type2") val practiceTime: Int? = null,
    @SerialName("type3") val seminarTime: Int? = null,
    @SerialName("type4") val laboratoryTime: Int? = null,
    val control: List<AttestationType>,
    val teachers: List<String>? = emptyList(),
    @SerialName("teacher_models") val teacherModels: List<TeacherDto>? = emptyList()

)

@Serializable
data class TeacherDto(
    val id: Int? = null,
    @SerialName("name") val fullName: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val secondName: String? = null,
    val chairName: String? = null
)

@Serializable
data class OverallPerformanceDto(
    val marks: List<DisciplinePerformanceDto>,
    val statistics: StatisticsPerformanceDto,
    @SerialName("semester_statistics") val semesterStatistics: List<StatisticsPerformanceDto>
)

@Serializable
data class DisciplinePerformanceDto(
    val discipline: String,
    val type: Int,
    val typeName: String,
    val color: String,
    @SerialName("bal5") val score5: Int,
    @SerialName("bal100") val score100: Int,
    @SerialName("ballEcts") val scoreEcts: String,
    val date: String,
    val semesterNumber: Int
)

@Serializable
data class StatisticsPerformanceDto(
    @SerialName("number") val overallSemester: Int? = null,
    val count: Int,
    @SerialName("value") val averageScore: Double,
    @SerialName("A") val a: Int = 0,
    @SerialName("B") val b: Int = 0,
    @SerialName("C") val c: Int = 0,
    @SerialName("D") val d: Int = 0,
    @SerialName("E") val e: Int = 0,
    @SerialName("F") val f: Int = 0,
    @SerialName("FX") val fx: Int = 0
)

// Helper
@Serializable
enum class AttestationType(val displayName: String, val containerColor: Color, val contentColor: Color? = null) {
    @SerialName("Екзамен")
    EXAM(
        "Екзамен",
        containerColor = Color(0xFF7CB342)
    ),
    @SerialName("Диф.залік")
    DIFF_CREDIT("Диф.залік", containerColor = Color(0xFF8A3D02)),
    @SerialName("Курсова робота")
    COURSEWORK("Курсова робота", Color(0xFF42A5F5)),
    @SerialName("РГР")
    RGR("РГР", Color(0xFFEF9A5F))
}

@Serializable
data class MidSessionDto(
    val data: List<MidSessionDisciplineDto>
)

@Serializable
data class MidSessionDisciplineDto(
    val discipline: String,
    val type: Int,
    val marks: List<MarksDto>
)

@Serializable
data class MarksDto(
    val index: Int,
    val mark: Int? = null,
    val teacher: TeacherDto,
    val issetMarks: Boolean
)

@Serializable
data class LoginRequest(
    val username: String,
    val password: String,
    @SerialName("app_key") val appKey: String = "434fd4g45ggf4yh5u906723dsf4"
)

/**
 * Запит для отримання списку [DisciplineDto]
 */
@Serializable
data class IndividualPlanRequest(
    val year: Int,
    val semester: Int,
    val semesterId: Int
)

@Serializable
data class MidSessionRequest(
    val semester: Int
)

@Serializable
data class FindTeacherRequest(
    val name: String
)

@Serializable
data class AuthResponse(
    @SerialName("access_token") val accessToken: String
)


interface StudentApi {
    /**
     * Запит на вхід
     * @param request запит [LoginRequest]
     * @return повертає [AuthResponse.accessToken]
     */
    @POST("login")
    suspend fun logIn(
        @Body request: LoginRequest
    ): AuthResponse

    // Need Auth
    /**
     * Запит на додаткові дані про користувача
     * @return повертає дані про користувача [AccountProfileDto]
     */
    @GET("additional/user/info")
    suspend fun getUserInfo(): AccountProfileDto

    // Need Auth
    /**
     * Завантажує список дисциплін облікового запису
     * @param request задається [IndividualPlanRequest]
     * @return Список дисциплін [DisciplineDto] за вказаний [IndividualPlanRequest.year], [IndividualPlanRequest.semester]. [IndividualPlanRequest.semesterId]
     */
    @POST("/additional/plan/individual")
    suspend fun getUserIndividualPlan(
        @Body request: IndividualPlanRequest
    ): List<DisciplineDto>

    // Need Auth
    /**
     * Завантажує дані про семестр облікового запису
     * @return Повертає список моделей [SemesterDto]
     */
    @GET("/student/semester-list")
    suspend fun getSemesterList(): List<SemesterDto>

    // Need Auth
    /**
     * Запит на інформацію про загальну успішність протягом всього часу.
     */
    @POST("additional/exam/overall-performance")
    suspend fun getOverallPerformance(): OverallPerformanceDto

    // Need Auth
    @POST("additional/attestation/my-marks")
    suspend fun getMidSessionMarks(
        @Body request: MidSessionRequest
    ): MidSessionDto


    // No Auth
    @POST("other/search-teachers")
    suspend fun getSearchTeachers(
        @Body request: FindTeacherRequest
    ): List<TeacherDto>
}