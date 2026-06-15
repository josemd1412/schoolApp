package com.mypackage.uei_app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mypackage.uei_app.data.models.PersonalTask
import com.mypackage.uei_app.data.models.PersonalTaskStatus
import com.mypackage.uei_app.data.models.Tag
import com.mypackage.uei_app.ui.theme.UEIAppTheme
import com.mypackage.uei_app.ui.theme.appColors
import com.mypackage.uei_app.ui.theme.appSpacing
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun PersonalTaskDashboard(
    modifier: Modifier = Modifier,
    tasks: List<PersonalTask>,
    onItemChecked: (task: PersonalTask) -> Unit,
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
        Column(
            modifier = Modifier.padding(MaterialTheme.appSpacing.md)
        ) {
            tasks.forEach { task ->
                PersonalTaskItem(
                    task = task,
                    isExpanded = expandedTaskId == task.taskId,
                    onItemChecked = { onItemChecked(task) },
                    onItemClicked = {
                        expandedTaskId = if (expandedTaskId == task.taskId) "" else task.taskId
                    }
                )
            }
        }
    }
}

@Composable
fun PersonalTaskItem(
    task: PersonalTask,
    isExpanded: Boolean,
    onItemChecked: () -> Unit,
    onItemClicked: () -> Unit
) {
    val personalTaskStatusColor = when (task.personalTaskStatus) {
        PersonalTaskStatus.DONE -> MaterialTheme.appColors.priorityLow
        PersonalTaskStatus.PENDING -> MaterialTheme.appColors.priorityMedium
        PersonalTaskStatus.OUT_OF_TIME -> MaterialTheme.appColors.priorityHigh
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MaterialTheme.appSpacing.xs),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(2.dp, personalTaskStatusColor),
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
                    if (task.personalTaskStatus != PersonalTaskStatus.DONE) {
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
                    text = task.personalTaskStatus.stat,
                    style = MaterialTheme.typography.labelLarge,
                    color = personalTaskStatusColor,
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
                    // Tags (si existen)
                    if (task.tags.isNotEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Tags:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                task.tags.forEach { tag ->
                                    TagChip(tag = tag)
                                }
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    }

                    // Título
                    PersonalTaskDetailRow(
                        label = "Tarea:",
                        value = task.taskName
                    )

                    // Descripción
                    PersonalTaskDetailRow(
                        label = "Descripción:",
                        value = task.taskDescription
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )

                    // Fecha límite
                    if(task.deadLine!=0L){
                        PersonalTaskDetailRow(
                            label = "Fecha Límite:",
                            value = Instant.ofEpochMilli(task.deadLine)
                                .atZone(ZoneId.systemDefault())
                                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                            valueColor = if (task.personalTaskStatus == PersonalTaskStatus.OUT_OF_TIME)
                                MaterialTheme.colorScheme.error
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                }
            }
        }
    }
}

@Composable
private fun PersonalTaskDetailRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurfaceVariant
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

@Composable
private fun TagChip(tag: Tag) {
    val tagColor = if (tag.tagValue.isNotEmpty()) {
        try {
            Color(android.graphics.Color.parseColor("#${tag.tagValue}"))
        } catch (e: Exception) {
            MaterialTheme.colorScheme.tertiary
        }
    } else {
        MaterialTheme.colorScheme.tertiary
    }

    Surface(
        shape = MaterialTheme.shapes.small,
        color = tagColor.copy(alpha = 0.2f),
        border = BorderStroke(1.dp, tagColor),
        modifier = Modifier
    ) {
        Text(
            text = tag.tagName,
            style = MaterialTheme.typography.labelSmall,
            color = tagColor,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

// ============================================
// PREVIEWS
// ============================================

@Preview(
    name = "Personal Tasks - Con tags",
    showBackground = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_NO
)
@Composable
fun PersonalTaskDashboardPreview() {
    UEIAppTheme {
        val mockTasks = listOf(
            PersonalTask(
                taskId = "task1",
                taskName = "Completar proyecto de Android",
                taskDescription = "Finalizar la implementación del dashboard y las pantallas de tareas",
                personalTaskStatus = PersonalTaskStatus.PENDING,
                createdAt = System.currentTimeMillis() - 86400000,
                deadLine = System.currentTimeMillis() + 172800000,
                tags = listOf(
                    Tag("Android", "4CAF50"),
                    Tag("Urgente", "F44336")
                )
            ),
            PersonalTask(
                taskId = "task2",
                taskName = "Estudiar para examen de Base de Datos",
                taskDescription = "Repasar temas de normalización, SQL avanzado y transacciones",
                personalTaskStatus = PersonalTaskStatus.PENDING,
                createdAt = System.currentTimeMillis() - 172800000,
                deadLine = System.currentTimeMillis() + 86400000,
                tags = listOf(
                    Tag("Estudio", "2196F3"),
                    Tag("Universidad", "FF9800")
                )
            ),
            PersonalTask(
                taskId = "task3",
                taskName = "Revisar documentación del proyecto",
                taskDescription = "Actualizar README y documentación técnica",
                personalTaskStatus = PersonalTaskStatus.OUT_OF_TIME,
                createdAt = System.currentTimeMillis() - 259200000,
                deadLine = System.currentTimeMillis() - 86400000,
                tags = listOf(
                    Tag("Docs", "9C27B0")
                )
            ),
            PersonalTask(
                taskId = "task4",
                taskName = "Hacer ejercicio",
                taskDescription = "Rutina de gimnasio - Día de pierna",
                personalTaskStatus = PersonalTaskStatus.DONE,
                createdAt = System.currentTimeMillis() - 345600000,
                deadLine = System.currentTimeMillis() - 172800000,
                tags = listOf(
                    Tag("Salud", "00BCD4")
                )
            )
        )

        PersonalTaskDashboard(
            modifier = Modifier.fillMaxWidth(),
            tasks = mockTasks,
            onItemChecked = { task ->
                println("Task checked: ${task.taskName}")
            }
        )
    }
}

@Preview(
    name = "Personal Tasks - Dark Mode",
    showBackground = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun PersonalTaskDashboardDarkPreview() {
    UEIAppTheme(darkTheme = true) {
        val mockTasks = listOf(
            PersonalTask(
                taskId = "task1",
                taskName = "Implementar autenticación",
                taskDescription = "Agregar Firebase Authentication con Google Sign-In",
                personalTaskStatus = PersonalTaskStatus.PENDING,
                createdAt = System.currentTimeMillis(),
                deadLine = System.currentTimeMillis() + 86400000,
                tags = listOf(
                    Tag("Backend", "FF5722"),
                    Tag("Firebase", "FFEB3B")
                )
            ),
            PersonalTask(
                taskId = "task2",
                taskName = "Fix bug en login",
                taskDescription = "Corregir problema de sesión que expira prematuramente",
                personalTaskStatus = PersonalTaskStatus.OUT_OF_TIME,
                createdAt = System.currentTimeMillis() - 172800000,
                deadLine = System.currentTimeMillis() - 43200000,
                tags = listOf(
                    Tag("Bug", "F44336"),
                    Tag("Critical", "E91E63")
                )
            )
        )

        PersonalTaskDashboard(
            modifier = Modifier.fillMaxWidth(),
            tasks = mockTasks,
            onItemChecked = {}
        )
    }
}

@Preview(
    name = "Sin tags",
    showBackground = true
)
@Composable
fun PersonalTaskNoTagsPreview() {
    UEIAppTheme {
        val mockTasks = listOf(
            PersonalTask(
                taskId = "task1",
                taskName = "Tarea sin etiquetas",
                taskDescription = "Esta tarea no tiene tags asociados",
                personalTaskStatus = PersonalTaskStatus.PENDING,
                createdAt = System.currentTimeMillis(),
                deadLine = System.currentTimeMillis() + 86400000,
                tags = emptyList()
            )
        )

        PersonalTaskDashboard(
            modifier = Modifier.fillMaxWidth(),
            tasks = mockTasks,
            onItemChecked = {}
        )
    }
}
