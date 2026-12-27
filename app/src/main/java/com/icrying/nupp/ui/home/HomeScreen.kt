package com.icrying.nupp.ui.home

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.icrying.nupp.model.HomeViewModel
import kotlinx.serialization.Serializable

@Serializable object Education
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

}