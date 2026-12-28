package com.icrying.nupp.ui.home.education

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.icrying.nupp.model.education.PerfomanceViewModel
import com.icrying.nupp.model.education.PerformanceState
import com.icrying.nupp.ui.home.buttons.BackTopBar

@Composable
fun PerformanceRoute(
    performanceViewModel: PerfomanceViewModel = viewModel(),
    onBack: () -> Unit
) {
    val state by performanceViewModel.perfomanceState.collectAsStateWithLifecycle()
    PerformanceScreen(
        performanceState = state,
        onBack = onBack
    )
}

@Composable
fun PerformanceScreen(
    performanceState: PerformanceState,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            BackTopBar("Успішність", onBack = onBack)
        }
    ) {innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding).padding(14.dp)
        ) { }
    }
}