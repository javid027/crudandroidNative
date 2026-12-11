package com.app.crudandroidNative.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val eyebrow: String,
    val navLabel: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Home : Screen(
        route = "home",
        title = "Dashboard",
        eyebrow = "TASKFLOW WORKSPACE",
        navLabel = "Home",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home
    )

    data object Tasks : Screen(
        route = "tasks",
        title = "Task Manager",
        eyebrow = "CRUD WORKFLOW",
        navLabel = "Tasks",
        selectedIcon = Icons.Rounded.CheckCircle,
        unselectedIcon = Icons.Outlined.CheckCircle
    )

    data object Counter : Screen(
        route = "counter",
        title = "Smart Counter",
        eyebrow = "PRECISION TALLY",
        navLabel = "Counter",
        selectedIcon = Icons.Rounded.Calculate,
        unselectedIcon = Icons.Outlined.Calculate
    )

    data object Profile : Screen(
        route = "profile",
        title = "Profile",
        eyebrow = "ACCOUNT & APPEARANCE",
        navLabel = "Profile",
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person
    )

    companion object {
        val bottomNavItems: List<Screen> = listOf(Home, Tasks, Counter, Profile)

        fun fromRoute(route: String?): Screen =
            bottomNavItems.firstOrNull { it.route == route } ?: Home
    }
}
