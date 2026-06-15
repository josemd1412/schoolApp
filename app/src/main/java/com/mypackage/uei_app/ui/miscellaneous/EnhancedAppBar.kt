package com.mypackage.uei_app.ui.miscellaneous

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview

/**
 * Enhanced TopAppBar con:
 * - Navigation Icon (izquierda): Botón de Notificaciones
 * @param isDarkTheme Estado actual del tema (true = oscuro, false = claro)
 * @param onNotificationClick Callback cuando se presiona el botón de notificaciones
 * @param onThemeToggle Callback cuando se presiona el botón de cambio de tema
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnhancedAppBar(
    isDarkTheme: Boolean = false,
    invitationCount: Int = 0,
    onNotificationClick: () -> Unit = {},
    onThemeToggle: () -> Unit = {}
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = "UEI App",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        navigationIcon = {
            IconButton(onClick = onNotificationClick) {
                BadgedBox(
                    badge = {
                        if (invitationCount > 0) {
                            Badge(
                                containerColor = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Ver Notificaciones",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        actions = {
            IconButton(onClick = onThemeToggle) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = if (isDarkTheme) "Cambiar a modo claro" else "Cambiar a modo oscuro",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

// ────────────────────────────────────────────────────────────
// PREVIEW
// ────────────────────────────────────────────────────────────

@Preview(name = "Light Theme", showBackground = true)
@Composable
private fun EnhancedAppBarPreview_Light() {
    com.mypackage.uei_app.ui.theme.UEIAppTheme(darkTheme = false) {
        EnhancedAppBar(
            isDarkTheme = false,
            invitationCount = 0,
            onNotificationClick = { println("Notificaciones presionadas") },
            onThemeToggle = { println("Theme toggle presionado") }
        )
    }
}

@Preview(name = "Dark Theme", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun EnhancedAppBarPreview_Dark() {
    com.mypackage.uei_app.ui.theme.UEIAppTheme(darkTheme = true) {
        EnhancedAppBar(
            isDarkTheme = true,
            invitationCount = 0,
            onNotificationClick = { println("Notificaciones presionadas") },
            onThemeToggle = { println("Theme toggle presionado") }
        )
    }
}

@Preview(name = "With Invitations", showBackground = true)
@Composable
private fun EnhancedAppBarPreview_WithInvitations() {
    com.mypackage.uei_app.ui.theme.UEIAppTheme(darkTheme = false) {
        EnhancedAppBar(
            isDarkTheme = false,
            invitationCount = 3,
            onNotificationClick = { println("Notificaciones presionadas") },
            onThemeToggle = { println("Theme toggle presionado") }
        )
    }
}
