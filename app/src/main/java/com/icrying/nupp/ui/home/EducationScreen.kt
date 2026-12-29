package com.icrying.nupp.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AmpStories
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.StackedBarChart
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.icrying.nupp.ui.home.buttons.BackTopBar
import com.icrying.nupp.ui.home.buttons.CompactDashboardTitle

@Composable
fun EducationScreen(
    onBack: () -> Unit,
    onPerformanceClick: () -> Unit,
    onIndividualClick: () -> Unit,
    onMidSessionClick: () -> Unit,
    onDebtsClick: () -> Unit
) {
    Scaffold(
        topBar = {
            BackTopBar(title = "Навчання", onBack = onBack)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CompactDashboardTitle(
                onClick = onIndividualClick,
                title = "Індивідуальний план",
                imageVector = Icons.Outlined.CollectionsBookmark
            )
            CompactDashboardTitle(
                onClick = onPerformanceClick,
                title = "Статистика та сесія",
                imageVector = Icons.Outlined.StackedBarChart
            )
            CompactDashboardTitle(
                onClick = onMidSessionClick,
                title = "Міжсесійний контроль",
                imageVector = Icons.Outlined.AmpStories
            )
            CompactDashboardTitle(
                onClick = onDebtsClick,
                title = "Заборгованості",
                containerColor = Color(0xDAE04343).copy(alpha=0.7f),
                imageVector = Icons.Outlined.ErrorOutline
            )
        }
    }
}