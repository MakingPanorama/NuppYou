package com.icrying.nupp.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PersonPin
import androidx.compose.material.icons.outlined.School
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.icrying.nupp.model.HomeViewModel
import com.icrying.nupp.ui.home.buttons.CompactDashboardTitle
import com.icrying.nupp.ui.home.buttons.LargeDashboardTitle
import kotlinx.serialization.Serializable

@Serializable object EducationGraph
@Serializable object Education
@Serializable object Performance
@Serializable object IndividualPlan
@Serializable object MidSessionControl
@Serializable object Debts
@Serializable object TeachersGraph
@Serializable
data class TeacherSchedule(val teacherId: Int?)
@Serializable object Teachers
@Composable
fun HomeRoute(
    homeViewModel: HomeViewModel = viewModel(),
    onNavigateToEducation: () -> Unit,
    onNavigateToTeachers: () -> Unit
) {
    HomeScreen(
        onNavigateToEducation = onNavigateToEducation,
        onNavigateToTeachers = onNavigateToTeachers
    )
}

@Composable
fun HomeScreen(
    onNavigateToEducation: () -> Unit,
    onNavigateToTeachers: () -> Unit
) {
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp, 44.dp),
        maxItemsInEachRow = 2,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        LargeDashboardTitle(
            title = "Навчання",
            imageVector = Icons.Outlined.School,
            onClick = onNavigateToEducation,
            modifier = Modifier
                .weight(1f),
            subtitle = "Індивідуальний план, оцінки, заборгованості",
        )
        LargeDashboardTitle(
            title = "Розклад викладача",
            imageVector = Icons.Outlined.PersonPin,
            onClick = onNavigateToTeachers,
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