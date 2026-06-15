package com.mypackage.uei_app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.mypackage.uei_app.ui.screens.app.HomeScreen
import com.mypackage.uei_app.ui.screens.app.PersonalTasksScreen
import com.mypackage.uei_app.ui.screens.app.TeamScreen
import com.mypackage.uei_app.ui.screens.app.ProfileScreen

sealed class BottomNavItem(
    val route: Any,
    val title: String,
    val icon: ImageVector
) {
    data object Home : BottomNavItem(
        route = HomeScreen,
        title = "Inicio",
        icon = Icons.Default.Home
    )

    data object PersonalTasks : BottomNavItem(
        route = PersonalTasksScreen,
        title = "Personales",
        icon = Icons.Default.AccountCircle
    )

    data object Teams : BottomNavItem(
        route = TeamScreen,
        title = "Equipos",
        icon = Icons.Default.Group
    )

    data object Profile : BottomNavItem(
        route = ProfileScreen,
        title = "Perfil",
        icon = Icons.Default.Person
    )
}

val bottomNavItems = listOf(
    BottomNavItem.Home,
    BottomNavItem.PersonalTasks,
    BottomNavItem.Teams,
    BottomNavItem.Profile
)
