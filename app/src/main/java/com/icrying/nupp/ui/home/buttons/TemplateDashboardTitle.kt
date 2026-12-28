package com.icrying.nupp.ui.home.buttons

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PermContactCalendar
import androidx.compose.material.icons.outlined.PersonPin
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.nupp.ui.theme.NUPPTheme
import com.example.nupp.ui.theme.onSuccessContainer
import com.example.nupp.ui.theme.onWarningContainer
import com.example.nupp.ui.theme.successContainer
import com.example.nupp.ui.theme.warningContainer

@Composable
fun LargeDashboardTitle(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    title: String,
    imageVector: ImageVector,
    subtitle: String? = null,
    badgeText: String? = null,
    badgeTextColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    surfaceBadgeColor: Color = MaterialTheme.colorScheme.surface.copy(0.5f),
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    extraContent: (@Composable () -> Unit)? = null
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(200.dp),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        contentColor = contentColor
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        ) {
            Row(
               modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = imageVector,
                    contentDescription = null,
                    modifier = Modifier.size(32.dp)
                )

                if (badgeText != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = surfaceBadgeColor
                    ) {
                        Text(
                            text = badgeText,
                            color = badgeTextColor,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(8.dp, 8.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp),) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = contentColor.copy(alpha = 0.8f)
                    )
                }
            }

            if (extraContent != null) {
                extraContent()
            }
            /*Spacer(modifier = Modifier.weight(1f))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = null
                )
            } */
        }
    }
}

@Composable
fun CompactDashboardTitle(
    onClick: () -> Unit,
    title: String,
    imageVector: ImageVector,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    descriptionText: String? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp, 12.dp)
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = imageVector,
                contentDescription = title,
                modifier = Modifier.size(28.dp)
            )

            VerticalDivider(
                modifier = Modifier.fillMaxHeight(),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Column(
                modifier = Modifier.padding(8.dp).weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                if (descriptionText != null) {
                    Text(
                        style = MaterialTheme.typography.labelMedium,
                        color = contentColor.copy(alpha = 0.8f),
                        text = descriptionText
                    )
                }
            }

            Box(
                modifier = Modifier,
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = "Назад",
                )
            }
        }
    }
}

@Preview(name = "Dark", showBackground = true, showSystemUi = true, device = "id:pixel_9", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SmallDashboardTilePreview() {
    NUPPTheme() {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp, 44.dp), // <-- відступ по краях екрана тепер тут
            maxItemsInEachRow = 2,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LargeDashboardTitle(
                title = "Навчання",
                imageVector = Icons.Outlined.School,
                onClick = {},
                modifier = Modifier
                    .weight(1f),
                badgeText = "61.74",
                subtitle = "Індивідуальний план, оцінки, заборгованості",
            )
            LargeDashboardTitle(
                title = "Розклад викладача",
                imageVector = Icons.Outlined.PersonPin,
                onClick = {},
                subtitle = "Пошук викладача по ПІБ",
                modifier = Modifier
                    .weight(1f)
            )

            CompactDashboardTitle(
                onClick = {},
                title = "Фінансування",
                imageVector = Icons.Outlined.Payments,
                descriptionText = "Відомості про сплату за навчання"
            )
            CompactDashboardTitle(
                onClick = {},
                title = "Розклад дзвінків",
                imageVector = Icons.Outlined.Alarm
            )
        }
    }
}