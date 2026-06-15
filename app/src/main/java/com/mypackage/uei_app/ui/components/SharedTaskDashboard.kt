package com.mypackage.uei_app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mypackage.uei_app.data.models.SharedTask
import com.mypackage.uei_app.data.models.SharedTaskStatus
import com.mypackage.uei_app.data.models.Tag
import com.mypackage.uei_app.data.models.UserIndex
import com.mypackage.uei_app.ui.theme.UEIAppTheme
import com.mypackage.uei_app.ui.theme.appColors
import com.mypackage.uei_app.ui.theme.appSpacing
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter



@Composable
fun SharedTaskDashboard(
    owner: Boolean,
    modifier: Modifier= Modifier,
    tasks: List<SharedTask>,
    onItemChecked: (task: SharedTask) -> Unit,
    onButtonClicked: ( approved: Boolean, task: SharedTask) -> Unit
) {
    var expandedTaskId by remember { mutableStateOf("") }
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            MaterialTheme.appSpacing.cardBorderWidth,
            MaterialTheme.colorScheme.outline
        )
    ) {
        println("🟢 SharedTaskDashboard.kt:72 - Column iniciado (reemplazando LazyColumn para evitar conflictos de scroll)")
        Column(
            modifier = Modifier.padding(MaterialTheme.appSpacing.md)
        ) {
            tasks.forEach { task ->
                println("🟢 SharedTaskDashboard.kt:77 - Renderizando item: ${task.taskId}")
                SharedTaskItem(
                    owner = owner,
                    modifier = Modifier.fillMaxWidth(),
                    isExpanded = expandedTaskId == task.taskId,
                    onItemClicked = {
                        expandedTaskId = if (expandedTaskId == task.taskId) "" else task.taskId
                    },
                    onItemChecked = { onItemChecked(task) },
                    task = task,
                    onButtonClick = { p0 ->  onButtonClicked(p0,task) }
                )
            }
        }
    }
}

@Composable
fun SharedTaskItem(
    owner: Boolean,
    modifier: Modifier = Modifier,
    isExpanded: Boolean,
    task: SharedTask,
    onItemClicked : () -> Unit,
    onItemChecked: () -> Unit,
    onButtonClick: (Boolean) -> Unit
) {
    val sharedTaskStatusColor = when (task.sharedTaskStatus) {
        (SharedTaskStatus.DONE) -> {
            MaterialTheme.appColors.priorityLow
        }

        (SharedTaskStatus.PENDING) -> {
            MaterialTheme.appColors.priorityMedium
        }

        (SharedTaskStatus.OUT_OF_TIME) -> {
            MaterialTheme.appColors.priorityHigh
        }

        (SharedTaskStatus.PENDING_CONFIRMATION) -> {
            MaterialTheme.colorScheme.primary
        }

        (SharedTaskStatus.REJECTED_CONFIRMATION) ->{
            MaterialTheme.appColors.priorityMedium
        }

    }


    Card (
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = MaterialTheme.appSpacing.xs),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(2.dp, sharedTaskStatusColor),
        onClick = onItemClicked
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Header compacto
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if(!owner && task.sharedTaskStatus != SharedTaskStatus.DONE && task.sharedTaskStatus != SharedTaskStatus.PENDING_CONFIRMATION){
                        CircularCheckbox(
                            modifier = Modifier,
                            checked = false,
                            onCheckedChange = { onItemChecked() },
                        )
                    }

                    Text(
                        text = task.taskName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = if (isExpanded) Int.MAX_VALUE else 1,
                        overflow = if (isExpanded) TextOverflow.Clip else TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = task.sharedTaskStatus.stat,
                    style = MaterialTheme.typography.labelLarge,
                    color = sharedTaskStatusColor,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            // Contenido expandido
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Tarea
                    DetailRow(
                        label = "Tarea:",
                        value = task.taskName
                    )

                    // Descripción
                    DetailRow(
                        label = "Descripción:",
                        value = task.taskDescription
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )

                    // Fecha límite
                    if(task.deadLine!=0L){
                        DetailRow(
                            label = "Hasta:",
                            value = Instant.ofEpochMilli(task.deadLine)
                                .atZone(ZoneId.systemDefault())
                                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                        )
                    }

                    // Creador
                    DetailRow(
                        label = "Creador:",
                        value = task.issuedBy.userName
                    )

                    // Delegado a
                    DetailRow(
                        label = "Delegado a:",
                        value = task.issuedTo.userName
                    )

                    // Botones de acción (solo para owner con tareas pendientes de confirmación)
                    if(owner && task.sharedTaskStatus == SharedTaskStatus.PENDING_CONFIRMATION){
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = { onButtonClick(false) },
                                modifier = Modifier.weight(1f),
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                                )
                            ) {
                                Text("Rechazar")
                            }

                            Button(
                                onClick = { onButtonClick(true) },
                                modifier = Modifier.weight(1f),
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            ) {
                                Text("Aprobar")
                            }
                        }
                    }

                    // Razón de rechazo (si existe)
                    if(task.sharedTaskStatus == SharedTaskStatus.REJECTED_CONFIRMATION && task.denialReason.isNotEmpty()){
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )

                        DetailRow(
                            label = "Razón de rechazo:",
                            value = task.denialReason,
                            valueColor = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = valueColor
        )
    }
}

// ============================================
// PREVIEWS
// ============================================

@Preview(
    name = "Owner - Con tareas pendientes de confirmación",
    showBackground = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_NO
)
@Composable
fun SharedTaskDashboardOwnerPreview() {
    UEIAppTheme {
        val mockTasks = listOf(
            SharedTask(
                taskId = "task1",
                taskName = "Implementar autenticación con Firebase",
                taskDescription = "Crear sistema de login y registro usando Firebase Authentication",
                issuedBy = UserIndex(userId = "owner1", userName = "Juan Pérez (Owner)"),
                issuedTo = UserIndex(userId = "member1", userName = "María García"),
                createdAt = System.currentTimeMillis() - 86400000,
                deadLine = System.currentTimeMillis() + 172800000,
                sharedTaskStatus = SharedTaskStatus.PENDING_CONFIRMATION,
                lastTimeModified = System.currentTimeMillis(),
                denialReason = "",
                tags = listOf(Tag("Backend", "FF5722"))
            ),
            SharedTask(
                taskId = "task2",
                taskName = "Diseñar UI para dashboard",
                taskDescription = "Crear mockups y prototipos para el dashboard principal",
                issuedBy = UserIndex(userId = "owner1", userName = "Juan Pérez (Owner)"),
                issuedTo = UserIndex(userId = "member2", userName = "Carlos López"),
                createdAt = System.currentTimeMillis() - 172800000,
                deadLine = System.currentTimeMillis() + 86400000,
                sharedTaskStatus = SharedTaskStatus.PENDING,
                lastTimeModified = System.currentTimeMillis(),
                denialReason = "",
                tags = listOf(Tag("Design", "2196F3"))
            ),
            SharedTask(
                taskId = "task3",
                taskName = "Configurar base de datos",
                taskDescription = "Setup inicial de Firestore con colecciones y reglas de seguridad",
                issuedBy = UserIndex(userId = "owner1", userName = "Juan Pérez (Owner)"),
                issuedTo = UserIndex(userId = "member3", userName = "Ana Martínez"),
                createdAt = System.currentTimeMillis() - 259200000,
                deadLine = System.currentTimeMillis() - 86400000,
                sharedTaskStatus = SharedTaskStatus.OUT_OF_TIME,
                lastTimeModified = System.currentTimeMillis(),
                denialReason = "",
                tags = listOf(Tag("Database", "4CAF50"))
            ),
            SharedTask(
                taskId = "task4",
                taskName = "Escribir tests unitarios",
                taskDescription = "Crear suite de tests para módulo de autenticación",
                issuedBy = UserIndex(userId = "owner1", userName = "Juan Pérez (Owner)"),
                issuedTo = UserIndex(userId = "member1", userName = "María García"),
                createdAt = System.currentTimeMillis() - 345600000,
                deadLine = System.currentTimeMillis() - 172800000,
                sharedTaskStatus = SharedTaskStatus.DONE,
                lastTimeModified = System.currentTimeMillis(),
                denialReason = "",
                tags = listOf(Tag("Testing", "9C27B0"))
            )
        )

        SharedTaskDashboard(
            owner = true,
            modifier = Modifier.fillMaxWidth(),
            tasks = mockTasks,
            onItemChecked = { task ->
                println("Task checked: ${task.taskName}")
            },
            onButtonClicked = { approved, task ->
                println("Task ${task.taskName} ${if (approved) "approved" else "rejected"}")
            }
        )
    }
}

@Preview(
    name = "Owner - Dark Mode",
    showBackground = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun SharedTaskDashboardOwnerDarkPreview() {
    UEIAppTheme(darkTheme = true) {
        val mockTasks = listOf(
            SharedTask(
                taskId = "task1",
                taskName = "Revisar Pull Request #42",
                taskDescription = "Revisar y aprobar cambios en módulo de reportes",
                issuedBy = UserIndex(userId = "owner1", userName = "Admin"),
                issuedTo = UserIndex(userId = "member1", userName = "Developer 1"),
                createdAt = System.currentTimeMillis(),
                deadLine = System.currentTimeMillis() + 86400000,
                sharedTaskStatus = SharedTaskStatus.PENDING_CONFIRMATION,
                lastTimeModified = System.currentTimeMillis(),
                denialReason = "",
                tags = listOf(Tag("Code Review", "FF9800"))
            ),
            SharedTask(
                taskId = "task2",
                taskName = "Actualizar documentación",
                taskDescription = "Actualizar README y guías de contribución",
                issuedBy = UserIndex(userId = "owner1", userName = "Admin"),
                issuedTo = UserIndex(userId = "member2", userName = "Developer 2"),
                createdAt = System.currentTimeMillis(),
                deadLine = System.currentTimeMillis() + 172800000,
                sharedTaskStatus = SharedTaskStatus.REJECTED_CONFIRMATION,
                lastTimeModified = System.currentTimeMillis(),
                denialReason = "Necesita más detalles técnicos",
                tags = listOf(Tag("Documentation", "00BCD4"))
            )
        )

        SharedTaskDashboard(
            owner = true,
            modifier = Modifier.fillMaxWidth(),
            tasks = mockTasks,
            onItemChecked = {},
            onButtonClicked = { _, _ -> }
        )
    }
}

@Preview(
    name = "Member - Vista de miembro del equipo",
    showBackground = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_NO
)
@Composable
fun SharedTaskDashboardMemberPreview() {
    UEIAppTheme {
        val mockTasks = listOf(
            SharedTask(
                taskId = "task1",
                taskName = "Implementar feature de búsqueda",
                taskDescription = "Agregar funcionalidad de búsqueda con filtros avanzados",
                issuedBy = UserIndex(userId = "owner1", userName = "Project Manager"),
                issuedTo = UserIndex(userId = "member1", userName = "Yo"),
                createdAt = System.currentTimeMillis() - 86400000,
                deadLine = System.currentTimeMillis() + 259200000,
                sharedTaskStatus = SharedTaskStatus.PENDING,
                lastTimeModified = System.currentTimeMillis(),
                denialReason = "",
                tags = listOf(Tag("Feature", "3F51B5"))
            ),
            SharedTask(
                taskId = "task2",
                taskName = "Corregir bug en login",
                taskDescription = "Solucionar problema de sesión que expira prematuramente",
                issuedBy = UserIndex(userId = "owner1", userName = "Project Manager"),
                issuedTo = UserIndex(userId = "member1", userName = "Yo"),
                createdAt = System.currentTimeMillis() - 172800000,
                deadLine = System.currentTimeMillis() + 86400000,
                sharedTaskStatus = SharedTaskStatus.PENDING,
                lastTimeModified = System.currentTimeMillis(),
                denialReason = "",
                tags = listOf(Tag("Bug Fix", "F44336"))
            ),
            SharedTask(
                taskId = "task3",
                taskName = "Optimizar consultas a DB",
                taskDescription = "Mejorar performance de queries más lentas",
                issuedBy = UserIndex(userId = "owner1", userName = "Project Manager"),
                issuedTo = UserIndex(userId = "member1", userName = "Yo"),
                createdAt = System.currentTimeMillis() - 259200000,
                deadLine = System.currentTimeMillis() + 172800000,
                sharedTaskStatus = SharedTaskStatus.PENDING_CONFIRMATION,
                lastTimeModified = System.currentTimeMillis(),
                denialReason = "",
                tags = listOf(Tag("Performance", "FFEB3B"))
            )
        )

        SharedTaskDashboard(
            owner = false,
            modifier = Modifier.fillMaxWidth(),
            tasks = mockTasks,
            onItemChecked = { task ->
                println("Member checked task: ${task.taskName}")
            },
            onButtonClicked = { _, _ -> }
        )
    }
}

@Preview(
    name = "Todos los estados",
    showBackground = true,
    heightDp = 800
)
@Composable
fun SharedTaskDashboardAllStatesPreview() {
    UEIAppTheme {
        val mockTasks = listOf(
            SharedTask(
                taskId = "task1",
                taskName = "PENDING - Tarea pendiente",
                taskDescription = "Esta tarea está en estado pendiente",
                issuedBy = UserIndex(userId = "owner1", userName = "Owner"),
                issuedTo = UserIndex(userId = "member1", userName = "Member"),
                createdAt = System.currentTimeMillis(),
                deadLine = System.currentTimeMillis() + 86400000,
                sharedTaskStatus = SharedTaskStatus.PENDING,
                lastTimeModified = System.currentTimeMillis(),
                denialReason = "",
                tags = listOf(Tag("Status", "FFC107"))
            ),
            SharedTask(
                taskId = "task2",
                taskName = "DONE - Tarea completada",
                taskDescription = "Esta tarea fue completada exitosamente",
                issuedBy = UserIndex(userId = "owner1", userName = "Owner"),
                issuedTo = UserIndex(userId = "member1", userName = "Member"),
                createdAt = System.currentTimeMillis() - 172800000,
                deadLine = System.currentTimeMillis() - 86400000,
                sharedTaskStatus = SharedTaskStatus.DONE,
                lastTimeModified = System.currentTimeMillis(),
                denialReason = "",
                tags = listOf(Tag("Status", "4CAF50"))
            ),
            SharedTask(
                taskId = "task3",
                taskName = "OUT_OF_TIME - Tarea vencida",
                taskDescription = "Esta tarea está fuera de tiempo",
                issuedBy = UserIndex(userId = "owner1", userName = "Owner"),
                issuedTo = UserIndex(userId = "member1", userName = "Member"),
                createdAt = System.currentTimeMillis() - 259200000,
                deadLine = System.currentTimeMillis() - 86400000,
                sharedTaskStatus = SharedTaskStatus.OUT_OF_TIME,
                lastTimeModified = System.currentTimeMillis(),
                denialReason = "",
                tags = listOf(Tag("Status", "F44336"))
            ),
            SharedTask(
                taskId = "task4",
                taskName = "PENDING_CONFIRMATION - Esperando aprobación",
                taskDescription = "Esta tarea está esperando confirmación del owner",
                issuedBy = UserIndex(userId = "owner1", userName = "Owner"),
                issuedTo = UserIndex(userId = "member1", userName = "Member"),
                createdAt = System.currentTimeMillis() - 86400000,
                deadLine = System.currentTimeMillis() + 86400000,
                sharedTaskStatus = SharedTaskStatus.PENDING_CONFIRMATION,
                lastTimeModified = System.currentTimeMillis(),
                denialReason = "",
                tags = listOf(Tag("Status", "2196F3"))
            ),
            SharedTask(
                taskId = "task5",
                taskName = "REJECTED_CONFIRMATION - Rechazada",
                taskDescription = "Esta tarea fue rechazada por el owner",
                issuedBy = UserIndex(userId = "owner1", userName = "Owner"),
                issuedTo = UserIndex(userId = "member1", userName = "Member"),
                createdAt = System.currentTimeMillis() - 172800000,
                deadLine = System.currentTimeMillis() + 172800000,
                sharedTaskStatus = SharedTaskStatus.REJECTED_CONFIRMATION,
                lastTimeModified = System.currentTimeMillis(),
                denialReason = "Falta información en la implementación",
                tags = listOf(Tag("Status", "9C27B0"))
            )
        )

        SharedTaskDashboard(
            owner = true,
            modifier = Modifier.fillMaxWidth(),
            tasks = mockTasks,
            onItemChecked = {},
            onButtonClicked = { _, _ -> }
        )
    }
}

@Preview(
    name = "Empty - Sin tareas",
    showBackground = true
)
@Composable
fun SharedTaskDashboardEmptyPreview() {
    UEIAppTheme {
        SharedTaskDashboard(
            owner = true,
            modifier = Modifier.fillMaxWidth(),
            tasks = emptyList(),
            onItemChecked = {},
            onButtonClicked = { _, _ -> }
        )
    }
}
