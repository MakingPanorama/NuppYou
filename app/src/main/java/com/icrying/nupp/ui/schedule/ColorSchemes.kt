package com.icrying.nupp.ui.schedule

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class LessonBadgeColors(
    val container: Color,
    val content: Color,
    val border: Color,
    val dot: Color
)

object LessonTypeColors {
    @Composable
    fun forType(type: String, darkTheme: Boolean = isSystemInDarkTheme()): LessonBadgeColors {
        val normalized = type.trim().lowercase()
        return when {
            "лекція" in normalized -> if (darkTheme) {
                LessonBadgeColors(Color(0xFF16362B), Color(0xFFBCE5D3), Color(0xFF2A5C4A), Color(0xFF63C59E))
            } else {
                LessonBadgeColors(Color(0xFFE6F2ED), Color(0xFF134E3A), Color(0xFFB7D8CA), Color(0xFF1D7A5A))
            }

            "практична" in normalized || "семінар" in normalized -> if (darkTheme) {
                LessonBadgeColors(Color(0xFF182B4D), Color(0xFFC6DAFF), Color(0xFF2D4F85), Color(0xFF7AA7F5))
            } else {
                LessonBadgeColors(Color(0xFFE8F0FE), Color(0xFF1B4388), Color(0xFFC2D5FA), Color(0xFF2B63C4))
            }

            "лабораторна" in normalized -> if (darkTheme) {
                LessonBadgeColors(Color(0xFF331B4F), Color(0xFFE3CCFF), Color(0xFF5A3485), Color(0xFFC08CFF))
            } else {
                LessonBadgeColors(Color(0xFFF3E8FF), Color(0xFF58238C), Color(0xFFDAC2F7), Color(0xFF7A38BD))
            }

            "екзамен" in normalized || "залік" in normalized || "консультація" in normalized -> if (darkTheme) {
                LessonBadgeColors(Color(0xFF44300A), Color(0xFFFFE19C), Color(0xFF7A5614), Color(0xFFF2BC4B))
            } else {
                LessonBadgeColors(Color(0xFFFEF3C7), Color(0xFF7C4A03), Color(0xFFF5D68A), Color(0xFFB8740A))
            }

            else -> if (darkTheme) {
                LessonBadgeColors(Color(0xFF252927), Color(0xFFD6DCD9), Color(0xFF3F4642), Color(0xFF9AA59F))
            } else {
                LessonBadgeColors(Color(0xFFF1F4F2), Color(0xFF3A423E), Color(0xFFD5DDD8), Color(0xFF5F6B65))
            }
        }
    }
}