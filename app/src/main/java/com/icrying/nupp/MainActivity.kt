package com.icrying.nupp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.example.nupp.ui.theme.NUPPTheme
import com.icrying.nupp.communication.NetworkModule
import com.icrying.nupp.ui.home.Debts
import com.icrying.nupp.ui.home.Education
import com.icrying.nupp.ui.home.EducationGraph
import com.icrying.nupp.ui.home.EducationScreen
import com.icrying.nupp.ui.home.HomeScreen
import com.icrying.nupp.ui.home.IndividualPlan
import com.icrying.nupp.ui.home.MidSessionControl
import com.icrying.nupp.ui.home.Performance
import com.icrying.nupp.ui.home.TeacherSchedule
import com.icrying.nupp.ui.home.Teachers
import com.icrying.nupp.ui.home.TeachersGraph
import com.icrying.nupp.ui.home.education.individual.PlanRoute
import com.icrying.nupp.ui.home.education.midsession.MidSessionRoute
import com.icrying.nupp.ui.home.education.perfomance.PerformanceRoute
import com.icrying.nupp.ui.home.education.teachers.TeachersRoute
import com.icrying.nupp.ui.login.LoginRoute
import com.icrying.nupp.ui.navigation.AppTab
import com.icrying.nupp.ui.navigation.AppTabView
import com.icrying.nupp.ui.navigation.Home
import com.icrying.nupp.ui.navigation.HomeGraph
import com.icrying.nupp.ui.navigation.Profile
import com.icrying.nupp.ui.navigation.Schedule
import com.icrying.nupp.ui.navigation.Settings
import com.icrying.nupp.ui.schedule.ScheduleRoute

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
    navController: NavHostController = rememberNavController(),

    ) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = currentDestination?.let { dest ->
        dest.hasRoute<Home>() || dest.hasRoute<Schedule>() || dest.hasRoute<Settings>() || dest.hasRoute<Profile>()
    } ?: true
    var scheduleTrigger by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(
                    animationSpec = tween(220),
                    initialOffsetY = {fullHeight -> fullHeight}
                ),
                exit = slideOutVertically(
                    animationSpec = tween(250),
                    targetOffsetY = {fullHeight -> fullHeight}
                )
            ) {
                AppTabView(
                    currentDestination = currentDestination,
                    onTabSelected = { tab ->
                        val isCurrentTab = currentDestination?.hierarchy?.any {
                            it.hasRoute(tab.route::class)
                        } == true

                        if (isCurrentTab) {
                            if (tab == AppTab.SCHEDULE) {
                                scheduleTrigger++
                            } else {
                                navController.popBackStack(route = tab.route, inclusive = false)
                            }
                        } else {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeGraph,
            modifier = Modifier.padding(innerPadding),
            enterTransition = {
                val fromIndex = initialState.destination.tabIndex()
                val toIndex = targetState.destination.tabIndex()

                if (fromIndex != -1 && toIndex != -1 && fromIndex != toIndex) {
                    val direction = if (toIndex > fromIndex) 1 else -1
                    slideInHorizontally(
                        animationSpec = tween(280),
                        initialOffsetX = {fullWidth -> fullWidth * direction}
                    )
                } else {
                    fadeIn(animationSpec = tween(220))
                }
            },
            exitTransition = {
                val fromIndex = initialState.destination.tabIndex()
                val toIndex = targetState.destination.tabIndex()

                if (fromIndex != -1 && toIndex != -1 && fromIndex != toIndex) {
                    val direction = if (toIndex > fromIndex) -1 else 1
                    slideOutHorizontally(
                        animationSpec = tween(280),
                        targetOffsetX = { fullWidth -> fullWidth * direction }
                    )
                } else {
                    fadeOut(animationSpec = tween(220))
                }
            },
            popExitTransition = {
                slideOutHorizontally(
                    animationSpec = tween(340),
                    targetOffsetX = {fullWidth -> fullWidth}
                )
            }
        ) {
            navigation<HomeGraph>(startDestination = Home) {
                composable<Home> {
                    HomeScreen(
                        onNavigateToTeachers = { navController.navigate(Teachers) },
                        onNavigateToEducation = { navController.navigate(Education) }
                    )
                }

                navigation<EducationGraph>(startDestination = Education) {
                    composable<Education> { EducationScreen(
                        onPerformanceClick = { navController.navigate(Performance) },
                        onDebtsClick = {navController.navigate(Debts)},
                        onMidSessionClick = {navController.navigate(MidSessionControl)},
                        onIndividualClick = {navController.navigate(IndividualPlan)},
                        onBack = {navController.popBackStack()}
                    ) }
                    composable<Performance> {
                        PerformanceRoute(
                            onBack = {navController.popBackStack()}
                        )
                    }
                    composable<IndividualPlan> { PlanRoute(
                        onBack = {navController.popBackStack()},
                        onTeacherClick = {teacherId ->
                            navController.navigate(TeacherSchedule(teacherId = teacherId))
                        })
                    }
                    composable<MidSessionControl> {
                        MidSessionRoute(
                            onBack = {navController.popBackStack()},
                            onTeacherClick = {teacherId ->
                                navController.navigate(TeacherSchedule(teacherId = teacherId))
                            }
                        )
                    }
                    composable<Debts> {  }

                }

                navigation<TeachersGraph>(startDestination = Teachers) {
                    composable<Teachers> {
                        TeachersRoute(
                            onBack = {navController.popBackStack()},
                            onTeacherClick = {teacherId ->
                                navController.navigate(TeacherSchedule(teacherId))
                            }
                        )
                    }
                    composable<TeacherSchedule> { backStackEntry ->
                        val data = backStackEntry.toRoute<TeacherSchedule>()
                        ScheduleRoute(teacherId = data.teacherId, reselectTrigger = 0, onBack = {navController.popBackStack()})
                    }
                }
            }
            composable<Schedule> {
                ScheduleRoute(reselectTrigger = scheduleTrigger)
            }
            composable<Settings> {

            }
            composable<Profile> {}
        }
    }
}

private fun NavDestination?.tabIndex(): Int {
    if (this == null) return -1
    return when {
        hierarchy.any {it.hasRoute<HomeGraph>() } -> 0
        hierarchy.any {it.hasRoute<Schedule>()} -> 1
        hierarchy.any {it.hasRoute<Settings>()} -> 2
        hierarchy.any {it.hasRoute<Profile>()} -> 3
        else -> -1
    }
}