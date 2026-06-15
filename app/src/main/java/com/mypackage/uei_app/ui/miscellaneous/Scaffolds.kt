package com.mypackage.uei_app.ui.miscellaneous

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.mypackage.uei_app.ui.navigation.bottomNavItems
import com.mypackage.uei_app.ui.screens.app.HomeScreen
import com.mypackage.uei_app.ui.screens.app.InvitationsScreen


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppScaffold(
    navController: NavController,
    invitationCount: Int = 0,
    pagerState: PagerState? = null,
    onPageSelected: (Int) -> Unit = {},
    isDarkTheme: Boolean = false,
    onThemeToggle: () -> Unit = {},
    onCreatePersonalTask: () -> Unit = {},
    content: @Composable (padding : PaddingValues) -> Unit
){
    val currentBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry.value?.destination?.route

    // Determinar si estamos en una de las pantallas principales (en el pager)
    val isOnMainScreen = currentRoute == HomeScreen::class.qualifiedName

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.systemBars,
        topBar = {
            EnhancedAppBar(
                isDarkTheme = isDarkTheme,
                invitationCount = invitationCount,
                onNotificationClick = {
                    // Navegar a la pantalla de Invitaciones
                    navController.navigate(InvitationsScreen) {
                        launchSingleTop = true
                    }
                },
                onThemeToggle = onThemeToggle
            )
        },
        bottomBar = {
            // BottomAppBar con FAB integrado en el centro
            BottomAppBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp,
                contentPadding = PaddingValues(
                    start = 8.dp,
                    end = 8.dp,
                    top = 8.dp,
                    bottom = 20.dp  // Padding para botones del sistema Android
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp), // Altura fija para los items
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Primeros 2 items (Home y Personal)
                    bottomNavItems.take(2).forEachIndexed { index, item ->
                        val selected = if (pagerState != null && isOnMainScreen) {
                            pagerState.currentPage == index
                        } else {
                            currentRoute == item.route::class.qualifiedName
                        }

                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                // Si estamos en una pantalla de detalle, navegar primero a HomeScreen
                                if (!isOnMainScreen) {
                                    navController.navigate(HomeScreen) {
                                        popUpTo(HomeScreen) {
                                            inclusive = false
                                        }
                                        launchSingleTop = true
                                    }
                                }

                                // Luego animar el pager a la página correcta
                                if (pagerState != null) {
                                    onPageSelected(index)
                                } else {
                                    navController.navigate(item.route) {
                                        popUpTo(HomeScreen) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxHeight(), // Usar toda la altura disponible
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (item.title == "Invitaciones" && invitationCount > 0) {
                                            Badge(
                                                containerColor = MaterialTheme.colorScheme.error,
                                                contentColor = Color.White
                                            ) {
                                                Text(
                                                    text = "$invitationCount",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Black
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = item.title,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }

                    // FAB Central integrado
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .offset(y = (-10).dp), // FAB más bajo y menos elevado
                        contentAlignment = Alignment.Center
                    ) {
                        CentralCreateTaskFAB(
                            onCreatePersonalTask = onCreatePersonalTask
                        )
                    }

                    // Últimos 2 items (Teams e Invitations)
                    bottomNavItems.drop(2).forEachIndexed { localIndex, item ->
                        val index = localIndex + 2 // Ajustar índice original
                        val selected = if (pagerState != null && isOnMainScreen) {
                            pagerState.currentPage == index
                        } else {
                            currentRoute == item.route::class.qualifiedName
                        }

                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                // Si estamos en una pantalla de detalle, navegar primero a HomeScreen
                                if (!isOnMainScreen) {
                                    navController.navigate(HomeScreen) {
                                        popUpTo(HomeScreen) {
                                            inclusive = false
                                        }
                                        launchSingleTop = true
                                    }
                                }

                                // Luego animar el pager a la página correcta
                                if (pagerState != null) {
                                    onPageSelected(index)
                                } else {
                                    navController.navigate(item.route) {
                                        popUpTo(HomeScreen) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxHeight(), // Usar toda la altura disponible
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (item.title == "Invitaciones" && invitationCount > 0) {
                                            Badge(
                                                containerColor = MaterialTheme.colorScheme.error,
                                                contentColor = Color.White
                                            ) {
                                                Text(
                                                    text = "$invitationCount",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Black
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = item.title,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        content(paddingValues)
    }
}
