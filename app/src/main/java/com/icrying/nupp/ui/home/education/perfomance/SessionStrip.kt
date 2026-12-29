package com.icrying.nupp.ui.home.education.perfomance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.icrying.nupp.communication.auth.SemesterDto
import com.icrying.nupp.ui.schedule.Shape

@Composable
fun SessionStrip(
    semesters: List<SemesterDto>,
    onClick: (Int) -> Unit,
    selectedSemester: Int
)
{
    val semesterByCourse = remember(semesters) {
        semesters
            .sortedBy { it.overallSemester }
            .groupBy { it.course }
    }

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        semesterByCourse.forEach { (course, courseSemesters) ->
            item(key = "course_$course") {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "$course курс",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        courseSemesters.forEach { semester ->
                            val periodLabel = (semester.semester + 1).toString()
                            val isSelected = selectedSemester == semester.overallSemester

                            Surface(
                                modifier = Modifier
                                    .padding(3.dp)
                                    .widthIn(58.dp)
                                    .height(68.dp)
                                    .padding(1.dp)
                                    .clip(Shape),
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                onClick = { onClick(semester.overallSemester) },
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        style = MaterialTheme.typography.titleLarge,
                                        text = periodLabel,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}