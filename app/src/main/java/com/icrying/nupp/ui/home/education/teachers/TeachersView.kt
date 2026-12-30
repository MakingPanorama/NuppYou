package com.icrying.nupp.ui.home.education.teachers

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.icrying.nupp.model.education.TeacherSearchState
import com.icrying.nupp.model.education.TeachersViewModel
import com.icrying.nupp.ui.home.buttons.BackTopBar

@Composable
fun TeachersRoute(
    searchView: TeachersViewModel = viewModel(),
    onBack: () -> Unit,
    onTeacherClick: (Int) -> Unit,
) {
    val state by searchView.searchState.collectAsStateWithLifecycle()

    TeachersView(
        state = state,
        onTeacherClick = onTeacherClick,
        onBack = onBack,
        onChangeTeacherName = searchView::onChangeTeacherName,
        onClickSearch = searchView::getTeachersByName
    )
}

@Composable
fun TeachersView(
    state: TeacherSearchState,
    onTeacherClick: (Int) -> Unit,
    onBack: () -> Unit,
    onChangeTeacherName: (String) -> Unit,
    onClickSearch: () -> Unit
) {
    Scaffold(
        topBar = {
            BackTopBar(title = "Пошук викладачів", onBack = onBack)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(12.dp)
        ) {
            Text("TEST")
        }
    }
}