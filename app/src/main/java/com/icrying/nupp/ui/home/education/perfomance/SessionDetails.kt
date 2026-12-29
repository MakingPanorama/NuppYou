package com.icrying.nupp.ui.home.education.perfomance

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Scoreboard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import com.icrying.nupp.communication.auth.DisciplinePerformanceDto
import com.icrying.nupp.communication.auth.StatisticsPerformanceDto
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.roundToInt

@Composable
fun SessionStatistics(
    sessionStatistic: StatisticsPerformanceDto
) {
    var expanded by remember { mutableStateOf(false) }
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "arrowRotation"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier.padding(top = 12.dp),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            onClick = {expanded = !expanded}
        ) {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(16.dp, 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.BarChart,
                    contentDescription = "Середній"
                )
                Text(
                    text = "Статистика",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = scoreToColor(score = (sessionStatistic.averageScore / sessionStatistic.count).roundToInt(), isDark =isSystemInDarkTheme()),
                    modifier = Modifier.padding(6.dp)
                ) {
                    Text(
                        text = BigDecimal.valueOf(sessionStatistic.averageScore / sessionStatistic.count).setScale(2,
                            RoundingMode.DOWN).toPlainString(),
                        modifier = Modifier.padding(12.dp, 8.dp)
                    )
                }
                // end
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "Згорнути" else "Розгорнути",
                    modifier = Modifier.rotate(arrowRotation)
                )
            }
        }
    }
    AnimatedVisibility(
        visible = expanded,
        enter = expandVertically(
            tween(250),
            expandFrom = Alignment.Bottom
        ) + fadeIn(tween(200)),
        exit = shrinkVertically(
            animationSpec = tween(200),
            shrinkTowards = Alignment.Bottom
        ) + fadeOut(tween(150))
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    maxItemsInEachRow = 2,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Scoreboard,
                        contentDescription = "Оцінки"
                    )
                    Text(
                        text = "Оцінки A: ${sessionStatistic.a}, B: ${sessionStatistic.b}, C: ${sessionStatistic.c}, D: ${sessionStatistic.d}, E: ${sessionStatistic.e}, FX: ${sessionStatistic.fx}, F: ${sessionStatistic.f}"
                    )
                }
            }
        }
    }
}

fun scoreToColor(ball100: Boolean? = true, score: Int, isDark: Boolean): Color {
    var hue: Float = 130f
    if (ball100 == true) {
        hue = when {
            score >= 90 -> 130f
            score >= 82 -> 85f
            score >= 74 -> 50f
            score >= 64 -> 25f
            score >= 60 -> 10f
            else -> 0f
        }
    } else {
        hue = when (score) {
            5 -> 130f
            4 -> 85f
            3 -> 50f
            2 -> 25f
            else -> 0f
        }
    }

    val hsl = if (isDark) {
        floatArrayOf(hue, 0.55f, 0.30f)
    } else {
        floatArrayOf(hue, 0.70f, 0.85f)
    }

    return Color(ColorUtils.HSLToColor(hsl))
}

@Composable
fun SessionExpandableButton(
    mark: DisciplinePerformanceDto,
    badgeText: String? = null,
    badgeColorText: Color = MaterialTheme.colorScheme.secondaryContainer,
    badgeColor: Color = MaterialTheme.colorScheme.secondaryContainer
) {
    var expanded by remember { mutableStateOf(false) }

    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "arrowRotation"
    )

    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(top = 12.dp)
    ) {
        Surface(
            onClick = { expanded = !expanded },
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = mark.discipline,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )

                if (badgeText != null)
                {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    ) {
                        Text(
                            style = MaterialTheme.typography.titleMedium,
                            text = badgeText,
                            color = badgeColorText,
                            modifier = Modifier.padding(12.dp, 8.dp)
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "Згорнути" else "Розгорнути",
                    modifier = Modifier.rotate(arrowRotation)
                )
            }
        }
        AnimatedVisibility(visible = expanded) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        maxItemsInEachRow = 2,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Scoreboard,
                            contentDescription = "Оцінка"
                        )
                        Text(
                            text = "Оцінка: ${mark.score100} (${mark.score5})"
                        )
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = "Контроль"
                        )
                        Text(
                            text = "Контроль: ${mark.typeName}"
                        )
                    }

                }
            }
        }

    }
}