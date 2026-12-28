package com.icrying.nupp.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import kotlinx.serialization.Serializable

@Serializable object HomeGraph
@Serializable object Home
@Serializable object Schedule
@Serializable object Settings
@Serializable object Profile

enum class AppTab(val route: Any,val label: String, val icon: ImageVector) {
    HOME(HomeGraph,"Головна", Icons.Outlined.Home),
    SCHEDULE(Schedule,"Розклад", Icons.Outlined.CalendarMonth),
    SETTINGS(Settings,"Опції", Icons.Outlined.Settings),
    PROFILE(Profile,"Профіль", Icons.Outlined.Person),
}

@Composable
fun AppTabView(
    currentDestination: NavDestination?,
    onTabSelected: (AppTab) -> Unit
) {
    NavigationBar {
        AppTab.entries.forEach { tab ->
            val selected = currentDestination?.hierarchy?.any { dest ->
                dest.hasRoute(tab.route::class)
            } == true
            NavigationBarItem(
                selected = selected,
                onClick = {onTabSelected(tab)},
                icon = { androidx.compose.material3.Icon(tab.icon, contentDescription = tab.label)},
                label = {Text(text = tab.label, softWrap = false, style = MaterialTheme.typography.labelSmall)}
            )
        }
    }
}