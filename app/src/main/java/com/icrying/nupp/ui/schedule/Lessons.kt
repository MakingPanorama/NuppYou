package com.icrying.nupp.ui.schedule

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PersonPin
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.icrying.nupp.model.Lesson
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun ViewLessons(
    lessons: List<Lesson>,
    selectedDay: LocalDate,
    now: LocalDateTime,
    modifier: Modifier = Modifier
) {
    Column {
        lessons.forEach { lesson ->
            val lessonTypeColor = LessonTypeColors.forType(lesson.typeLabel)
            val status = LessonTimeHelper.statusFor(
                selectedDay = selectedDay,
                timeStart = lesson.timeStart,
                timeEnd = lesson.timeEnd,
                now = now
            )
            val isFinished = (status !== null && (status.label.lowercase() == "закінчена" || status.label.lowercase() == "очікування"))
            val isActive = (status !== null && status.label.lowercase() == "йде")
            val alpha = if (isFinished) 0.5f else 1f

            val isDark = isSystemInDarkTheme()

            val activeContainer = if (isDark) Color(0xFF132A1A) else Color(0xFFC8E6C9)

            Surface(
                color = if (isActive) activeContainer else MaterialTheme.colorScheme.surface,
                shape = Shape,
                modifier = modifier
                    .fillMaxWidth()
                    .padding(0.dp, 8.dp)
                    .alpha(alpha),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = modifier
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = modifier
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Text(
                                text = "${lesson.number} пара",
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier
                                    .padding(6.dp, 2.dp)
                            )
                        }

                        Surface(
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                modifier = modifier
                                    .padding(6.dp, 2.dp),
                                text = "${lesson.timeStart}-${lesson.timeEnd}",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }

                        Box(
                            contentAlignment = Alignment.CenterEnd,
                            modifier = Modifier
                                .fillMaxWidth()
                        ) {
                            Surface(
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant
                                ),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Row(
                                    modifier = modifier.padding(8.dp, 0.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Circle,
                                        contentDescription = null,
                                        modifier = modifier.size(6.dp),
                                        tint = lessonTypeColor.dot
                                    )
                                    Text(
                                        modifier = modifier
                                            .padding(6.dp, 2.dp),
                                        text = lesson.typeLabel,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                            }
                        }

                        if (!isFinished) {
                            Surface(
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Text(
                                    modifier = modifier
                                        .padding(6.dp, 2.dp),
                                    text = status!!.label,
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                        }
                    }
                    Text(
                        style = MaterialTheme.typography.titleMedium,
                        text = "(${lesson.shortTitle}): ${lesson.title}"
                    )
                    FlowRow(
                        verticalArrangement = Arrangement.Center,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                null,
                                Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = lesson.classroom
                            )
                        }
                        Text(
                            style = MaterialTheme.typography.bodyMedium,
                            text = "·"
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Group,
                                null,
                                Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = lesson.groups
                            )
                        }
                        Text(
                            style = MaterialTheme.typography.bodyMedium,
                            text = "·"
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PersonPin,
                                null,
                                Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = lesson.teacher
                            )
                        }
                    }
                }
            }
        }
    }
}

enum class LessonStatus(val label: String) {
    UPCOMING("Очікування"),
    IN_PROGRESS("Йде"),
    FINISHED("Закінчена"),
}

object LessonTimeHelper {
    private val kyivZone: ZoneId = ZoneId.of("Europe/Kyiv")
    private val timeFormatters = listOf(
        DateTimeFormatter.ofPattern("H:mm"),
        DateTimeFormatter.ofPattern("H:mm:ss")
    )

    fun parseTimeOrNull(raw: String): LocalTime? {
        val cleaned = raw.trim()
        if (cleaned.isEmpty()) return null
        for (formatter in timeFormatters) {
            runCatching { LocalTime.parse(cleaned, formatter) }
                .getOrNull()
                ?.let { return it }
        }
        return null
    }

    fun statusFor(
        selectedDay: LocalDate,
        timeStart: String,
        timeEnd: String,
        now: LocalDateTime = LocalDateTime.now(kyivZone)
    ): LessonStatus? {
        val today = now.toLocalDate()
        if (selectedDay.isBefore(today)) return LessonStatus.FINISHED
        if (selectedDay.isAfter(today)) return LessonStatus.UPCOMING

        val start = parseTimeOrNull(timeStart) ?: return null
        val end = parseTimeOrNull(timeEnd) ?: return null

        val startAt = LocalDateTime.of(selectedDay, start)
        val endAt = LocalDateTime.of(selectedDay, end)

        return when {
            now.isBefore(startAt) -> LessonStatus.UPCOMING
            !now.isAfter(endAt) -> LessonStatus.IN_PROGRESS
            else -> LessonStatus.FINISHED
        }
    }
}