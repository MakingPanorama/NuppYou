package com.icrying.nupp.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppTab(val label: String, val icon: ImageVector) {
    HOME("Головна", Icons.Outlined.Home),
    SCHEDULE("Розклад", Icons.Outlined.CalendarMonth),
    BROWSER("Браузер", Icons.Outlined.Settings)
}

@Composable
fun AppTabView(
    selectedTab: AppTab,
    onTabSelected: (AppTab) -> Unit
) {
    NavigationBar {
        AppTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selectedTab,
                onClick = {onTabSelected(tab)},
                icon = { androidx.compose.material3.Icon(tab.icon, contentDescription = tab.label)},
                label = {Text(tab.label)}
            )
        }
    }
}