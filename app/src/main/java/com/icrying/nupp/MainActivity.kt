package com.icrying.nupp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nupp.ui.theme.NUPPTheme
import com.icrying.nupp.communication.NetworkModule
import com.icrying.nupp.model.MainViewModel
import com.icrying.nupp.ui.login.LoginRoute
import com.icrying.nupp.ui.navigation.AppTab
import com.icrying.nupp.ui.navigation.AppTabView
import com.icrying.nupp.ui.schedule.ScheduleScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // network
        NetworkModule.init(this)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                lightScrim = android.graphics.Color.TRANSPARENT,
                darkScrim = android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                lightScrim = android.graphics.Color.TRANSPARENT,
                darkScrim = android.graphics.Color.TRANSPARENT
            )
        )



        super.onCreate(savedInstanceState)
        setContent {
            val accessToken by NetworkModule.tokenManager.accessTokenFlow
                .collectAsStateWithLifecycle()
            val isLoggedIn = !accessToken.isNullOrBlank()
            NUPPTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (!isLoggedIn) {
                        LoginRoute()
                    } else {
                        MainScreen()
                    }
                }
            }
        }
    }
}

@Composable
fun MainScreen(
    mainViewModel: MainViewModel = viewModel(),

) {
    val selectedTab by mainViewModel.selectedTab.collectAsStateWithLifecycle()
    val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            AppTabView(
                selectedTab = selectedTab,
                onTabSelected = mainViewModel::onTabClicked
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                //AppTab.HOME -> HomeScreen()
                AppTab.SCHEDULE -> ScheduleScreen(
                    uiState = uiState,
                    scrollToCurrentDay = mainViewModel.scrollToCurrentDayEvent,
                    onDayClick = mainViewModel::onDateClicked,
                    onRefresh = {mainViewModel.refreshSchedule(merge = false)},
                    onLoadDir = mainViewModel::loadMoreOrLessDays
                )
                else -> Unit
            }
        }
    }
}