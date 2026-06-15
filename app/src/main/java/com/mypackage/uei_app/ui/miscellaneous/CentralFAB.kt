package com.mypackage.uei_app.ui.miscellaneous

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mypackage.uei_app.ui.theme.stitch.MidnightArchitectTheme
import com.mypackage.uei_app.ui.theme.stitch.MidnightColors
import com.mypackage.uei_app.ui.theme.stitch.midnightRadius

/**
 * Floating Action Button central integrado en el BottomNavigationBar.
 *
 * Se posiciona en el centro de la barra inferior, exactamente entre
 * las secciones de "Personales" y "Equipos".
 *
 * Diseño circular completo con elevación para destacar visualmente.
 *
 * @param onCreatePersonalTask Callback cuando se presiona el botón para crear tarea
 * @param modifier Modificador opcional para personalización adicional
 */
@Composable
fun CentralCreateTaskFAB(
    onCreatePersonalTask: () -> Unit,
    modifier: Modifier = Modifier
) {
    FloatingActionButton(
        onClick = onCreatePersonalTask,
        modifier = modifier
            .size(44.dp), // Tamaño más compacto
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = androidx.compose.foundation.shape.CircleShape, // Completamente circular
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = 6.dp,
            pressedElevation = 8.dp,
            hoveredElevation = 8.dp
        )
    ) {
        Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = "Crear Nueva Tarea Personal",
            modifier = Modifier.size(22.dp) // Icono proporcional
        )
    }
}

/**
 * Versión extendida del FAB con texto "Nueva Tarea"
 * Útil cuando hay más espacio disponible
 */
@Composable
fun CentralCreateTaskExtendedFAB(
    onCreatePersonalTask: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        contentAlignment = Alignment.BottomCenter
    ) {
        ExtendedFloatingActionButton(
            onClick = onCreatePersonalTask,
            modifier = Modifier.padding(bottom = 16.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(20.dp),
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 8.dp,
                pressedElevation = 12.dp
            ),
            icon = {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
            },
            text = {
                Text(
                    text = "Nueva Tarea",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        )
    }
}

// ────────────────────────────────────────────────────────────
// PREVIEWS
// ────────────────────────────────────────────────────────────

@Preview(name = "Central FAB - Standard Light", showBackground = true)
@Composable
private fun CentralCreateTaskFABPreview_Light() {
    com.mypackage.uei_app.ui.theme.UEIAppTheme(darkTheme = false) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CentralCreateTaskFAB(
                    onCreatePersonalTask = { println("Crear tarea presionado") }
                )
            }
        }
    }
}

@Preview(name = "Central FAB - Standard Dark", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CentralCreateTaskFABPreview_Dark() {
    com.mypackage.uei_app.ui.theme.UEIAppTheme(darkTheme = true) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CentralCreateTaskFAB(
                    onCreatePersonalTask = { println("Crear tarea presionado") }
                )
            }
        }
    }
}

@Preview(name = "Central FAB - Extended Light", showBackground = true)
@Composable
private fun CentralCreateTaskExtendedFABPreview_Light() {
    com.mypackage.uei_app.ui.theme.UEIAppTheme(darkTheme = false) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            CentralCreateTaskExtendedFAB(
                onCreatePersonalTask = { println("Crear tarea presionado") }
            )
        }
    }
}

@Preview(name = "Central FAB - Extended Dark", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CentralCreateTaskExtendedFABPreview_Dark() {
    com.mypackage.uei_app.ui.theme.UEIAppTheme(darkTheme = true) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            CentralCreateTaskExtendedFAB(
                onCreatePersonalTask = { println("Crear tarea presionado") }
            )
        }
    }
}
