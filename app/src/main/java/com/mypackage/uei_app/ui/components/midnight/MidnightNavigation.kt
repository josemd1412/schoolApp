package com.mypackage.uei_app.ui.components.midnight

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mypackage.uei_app.ui.theme.stitch.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MidnightTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    onMenuClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    hasNotification: Boolean = false,
    userProfileUrl: String? = null
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = WorkspaceTitleStyle,
                color = MidnightColors.Primary
            )
        },
        modifier = modifier,
        navigationIcon = {
            IconButton(onClick = onMenuClick) {
                Icon(
                    imageVector = Icons.Filled.Dashboard,
                    contentDescription = "Menu",
                    tint = MidnightColors.Primary
                )
            }
        },
        actions = {
            Box {
                IconButton(onClick = onNotificationClick) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notificaciones",
                        tint = MidnightColors.Primary
                    )
                }
                if (hasNotification) {
                    NotificationDot(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-4).dp, y = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))
            MidnightAvatar(
                initials = "AR",
                color = MidnightColors.AvatarColors.Purple,
                size = 36.dp,
                modifier = Modifier.padding(end = 8.dp)
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MidnightColors.SurfaceContainer.copy(alpha = 0.7f),
            titleContentColor = MidnightColors.Primary,
            actionIconContentColor = MidnightColors.Primary
        )
    )
}

data class BottomNavItem(
    val label: String,
    val iconSelected: ImageVector,
    val iconUnselected: ImageVector,
    val route: String
)

val bottomNavItems = listOf(
    BottomNavItem(
        label = "HOME",
        iconSelected = Icons.Filled.Dashboard,
        iconUnselected = Icons.Outlined.Dashboard,
        route = "home"
    ),
    BottomNavItem(
        label = "TASKS",
        iconSelected = Icons.Filled.Assignment,
        iconUnselected = Icons.Outlined.Assignment,
        route = "tasks"
    ),
    BottomNavItem(
        label = "TEAMS",
        iconSelected = Icons.Filled.Group,
        iconUnselected = Icons.Outlined.Group,
        route = "teams"
    ),
    BottomNavItem(
        label = "PLAN",
        iconSelected = Icons.Filled.CalendarToday,
        iconUnselected = Icons.Outlined.CalendarToday,
        route = "plan"
    ),
    BottomNavItem(
        label = "PROFILE",
        iconSelected = Icons.Filled.Person,
        iconUnselected = Icons.Outlined.Person,
        route = "profile"
    )
)

@Composable
fun MidnightBottomNavigation(
    selectedRoute: String,
    onRouteSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier
            .height(80.dp)
            .shadow(
                elevation = 32.dp,
                spotColor = MidnightColors.SurfaceDim.copy(alpha = 0.1f),
                ambientColor = MidnightColors.SurfaceDim.copy(alpha = 0.1f)
            ),
        containerColor = MidnightColors.SurfaceContainer.copy(alpha = 0.7f),
        tonalElevation = 0.dp
    ) {
        bottomNavItems.forEach { item ->
            val isSelected = selectedRoute == item.route

            NavigationBarItem(
                selected = isSelected,
                onClick = { onRouteSelected(item.route) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) item.iconSelected else item.iconUnselected,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        style = MetadataStyle,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MidnightColors.Primary,
                    selectedTextColor = MidnightColors.Primary,
                    unselectedIconColor = MidnightColors.OnSurface.copy(alpha = 0.5f),
                    unselectedTextColor = MidnightColors.OnSurface.copy(alpha = 0.5f),
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}
