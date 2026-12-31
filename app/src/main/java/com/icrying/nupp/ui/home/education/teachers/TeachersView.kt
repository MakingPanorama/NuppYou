package com.icrying.nupp.ui.home.education.teachers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.LineHeightStyle.Alignment
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.icrying.nupp.model.education.TeacherSearchState
import com.icrying.nupp.model.education.TeachersViewModel
import com.icrying.nupp.ui.home.buttons.BackTopBar
import com.icrying.nupp.ui.home.buttons.CompactDashboardTitle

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
            val focusManager = LocalFocusManager.current
            Surface(
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = state.teacherName,
                    onValueChange = onChangeTeacherName,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {Text("ПІБ викладача")},
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Пошук"
                        )
                    },
                    trailingIcon = {
                        if (state.teacherName.isNotEmpty()) {
                            IconButton(onClick = { onChangeTeacherName("") }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Очистити"
                                )
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(
                        onSearch = {focusManager.clearFocus()},
                    )
                )
            }

            if (state.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (!state.teachers.isNullOrEmpty()) {
                LazyColumn(
                    modifier = Modifier.padding(horizontal = 2.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val items = state.teachers
                    items(items, {"${it.lastName}_${it.secondName}_${it.firstName}"}) {teacher ->
                        val fullName = "${teacher.lastName} ${teacher.firstName} ${teacher.secondName}"
                        val teacherId = teacher.id ?: return@items

                        CompactDashboardTitle(
                            title = fullName,
                            imageVector = Icons.Outlined.PersonSearch,
                            onClick = { onTeacherClick(teacherId) },
                            descriptionText = teacher.chairName
                        )
                    }
                }
            }
        }
    }
}