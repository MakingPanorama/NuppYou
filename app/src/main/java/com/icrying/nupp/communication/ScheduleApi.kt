package com.icrying.nupp.communication

import com.icrying.nupp.model.Lesson
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import retrofit2.http.Body
import retrofit2.http.POST
import java.time.LocalDate
import java.time.format.DateTimeFormatter

object LocalDateIsoSerializer : KSerializer<LocalDate> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("LocalDateIso", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: LocalDate) {
        encoder.encodeString(value.toString()) // "YYYY-MM-DD"
    }

    override fun deserialize(decoder: Decoder): LocalDate =
        LocalDate.parse(decoder.decodeString())
}

object LocalDateRuSerializer : KSerializer<LocalDate> {
    private val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("LocalDateRu", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: LocalDate) {
        encoder.encodeString(value.format(formatter)) // "25.12.2026"
    }

    override fun deserialize(decoder: Decoder): LocalDate =
        LocalDate.parse(decoder.decodeString(), formatter)
}

@Serializable
data class ScheduleRequest(
    @Serializable(with = LocalDateIsoSerializer::class)
    val dateStart: LocalDate,
    @Serializable(with = LocalDateIsoSerializer::class)
    val dateEnd: LocalDate,
    val studentId: Int? = null,
/    val teacherId: Int? = null
)

@Serializable
data class ScheduleDayDto(
    val date: String,
    val lessons: List<LessonSlotDto>
)

@Serializable
data class LessonSlotDto(
    val number: Int = 0,
    val periods: List<PeriodDto> = emptyList()
)

@Serializable
data class PeriodDto(
    val disciplineId: Int = 0,
    val disciplineFullName: String = "",
    val disciplineShortName: String = "",
    val classroom: String = "",
    val timeStart: String = "",
    val timeEnd: String = "",
    val teachersName: String = "",
    val teachersNameFull: String = "",
    val type: Int = 0,
    val typeStr: String = "",
    val groups: String = "",
    val notice: String = "",
    val info: String = ""
)

interface ScheduleApi {
    @POST("time-table/student")
    suspend fun getStudentSchedule(
        @Body request: ScheduleRequest
    ): List<ScheduleDayDto>

    @POST("time-table/teacher")
    suspend fun getTeacherSchedule(
        @Body request: ScheduleRequest
    ): List<ScheduleDayDto>
}

fun List<ScheduleDayDto>.toLessons(): List<Lesson> = flatMap { day ->
    day.lessons.flatMap { slot ->
        slot.periods.mapNotNull { period ->
            val isHiddenPlaceholder =
                period.disciplineId == 0 &&
                        period.disciplineFullName.isBlank() &&
                        period.disciplineShortName.startsWith("Приховано", ignoreCase = true)

            if (isHiddenPlaceholder) return@mapNotNull null

            val title = period.disciplineFullName.ifBlank { period.disciplineShortName }

            Lesson(
                date = day.date,
                number = slot.number,
                title = title,
                shortTitle = period.disciplineShortName,
                typeLabel = period.typeStr,
                timeStart = period.timeStart,
                timeEnd = period.timeEnd,
                classroom = period.classroom,
                teacher = period.teachersName,
                groups = period.groups
            )
        }
    }
}