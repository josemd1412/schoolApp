package com.mypackage.uei_app.ui.screens.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mypackage.uei_app.data.models.PersonalTask
import com.mypackage.uei_app.data.models.PersonalTaskStatus
import com.mypackage.uei_app.data.models.Tag
import com.mypackage.uei_app.data.models.User
import com.mypackage.uei_app.data.models.UserProfile
import com.mypackage.uei_app.ui.components.PersonalTaskDashboard
import com.mypackage.uei_app.ui.components.midnight.*
import com.mypackage.uei_app.ui.theme.stitch.*
import com.mypackage.uei_app.ui.viewmodels.UserUIState
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.*

@Serializable
object PersonalTasksScreen

enum class TaskFilter {
    ALL, PENDING, OVERDUE
}

@Composable
fun PersonalTasks(
    onCreateTask: () -> Unit,
    userState: UserUIState,
    paddingValues: PaddingValues,
    onPersonalTaskChecked: (task: PersonalTask) -> Unit
) {
    var userPersonalTaskList: List<PersonalTask> = emptyList()

    when (userState) {
        UserUIState.UserNotFound -> {
            Splash(modifier = Modifier.padding(paddingValues))
            return
        }
        is UserUIState.HasTeams -> {
            userPersonalTaskList = userState.user.personalTasks
        }
        is UserUIState.NoTeams -> {
            userPersonalTaskList = userState.user.personalTasks
        }
    }

    var selectedFilter by remember { mutableStateOf(TaskFilter.ALL) }

    val filteredTasks = when (selectedFilter) {
        TaskFilter.ALL -> userPersonalTaskList
        TaskFilter.PENDING -> userPersonalTaskList.filter { it.personalTaskStatus == PersonalTaskStatus.PENDING }
        TaskFilter.OVERDUE -> userPersonalTaskList.filter { it.personalTaskStatus == PersonalTaskStatus.OUT_OF_TIME }
    }.sortedWith { task, task1 ->
        val comp = PersonalTaskStatus.toIntValue(task.personalTaskStatus)
            .compareTo(PersonalTaskStatus.toIntValue(task1.personalTaskStatus))
        if (comp == 0) (task.createdAt.compareTo(task1.createdAt)) * -1 else comp
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = MaterialTheme.midnightSpacing.space4),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.midnightSpacing.space4)
            ) {
                // Header
                item {
                    Spacer(modifier = Modifier.height(MaterialTheme.midnightSpacing.space2))

                    Column(
                        verticalArrangement = Arrangement.spacedBy(MaterialTheme.midnightSpacing.space3)
                    ) {
                        Text(
                            text = "Mis Tareas",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                // Filter chips
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedFilter == TaskFilter.ALL,
                            onClick = { selectedFilter = TaskFilter.ALL },
                            label = {
                                Text(
                                    "TODAS (${userPersonalTaskList.filter { it.personalTaskStatus != PersonalTaskStatus.DONE }.size})",
                                    style = MetadataStyle
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(MaterialTheme.midnightRadius.full)
                        )

                        FilterChip(
                            selected = selectedFilter == TaskFilter.PENDING,
                            onClick = { selectedFilter = TaskFilter.PENDING },
                            label = {
                                Text(
                                    "PENDIENTES (${userPersonalTaskList.count { it.personalTaskStatus == PersonalTaskStatus.PENDING }})",
                                    style = MetadataStyle
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(MaterialTheme.midnightRadius.full)
                        )

                        FilterChip(
                            selected = selectedFilter == TaskFilter.OVERDUE,
                            onClick = { selectedFilter = TaskFilter.OVERDUE },
                            label = {
                                Text(
                                    "VENCIDAS (${userPersonalTaskList.count { it.personalTaskStatus == PersonalTaskStatus.OUT_OF_TIME }})",
                                    style = MetadataStyle
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(MaterialTheme.midnightRadius.full)
                        )
                    }
                }

                // Task list
                if (filteredTasks.isEmpty()) {
                    item {
                        MidnightCard(backgroundColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(MaterialTheme.midnightSpacing.space8),
                                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "No hay tareas para mostrar",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    item {
                        PersonalTaskDashboard(
                            modifier = Modifier.fillMaxWidth(),
                            tasks = filteredTasks,
                            onItemChecked = onPersonalTaskChecked
                        )
                    }
                }

                // Bottom spacing for FAB
                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }

            // FloatingActionButton fuera de LazyColumn, dentro del Box
            FloatingActionButton(
                onClick = onCreateTask,
                modifier = Modifier
                    .align(alignment = Alignment.BottomEnd)
                    .padding(bottom = 100.dp, end = 20.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(MaterialTheme.midnightRadius.xl)
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Nueva tarea",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun PersonalTasksPreview() {
    MidnightArchitectTheme(darkTheme = true) {
        val mockTasks = listOf(
            PersonalTask(
                taskId = "1",
                taskName = "Terminar lab de Sistemas Operativos",
                taskDescription = "Completar el laboratorio de SO",
                personalTaskStatus = PersonalTaskStatus.PENDING,
                createdAt = System.currentTimeMillis(),
                deadLine = System.currentTimeMillis() + 86400000,
                tags = listOf(Tag("cui", "11111"))
            ),
            PersonalTask(
                taskId = "2",
                taskName = "Revisar código del proyecto",
                taskDescription = "Code review",
                personalTaskStatus = PersonalTaskStatus.OUT_OF_TIME,
                createdAt = System.currentTimeMillis(),
                deadLine = System.currentTimeMillis() - 86400000,

                tags = listOf(Tag("cui", "11111"))
            ),
            PersonalTask(
                taskId = "3",
                taskName = "Estudiar para examen de Base de Datos",
                taskDescription = "Repasar temas 1-5",
                personalTaskStatus = PersonalTaskStatus.PENDING,
                createdAt = System.currentTimeMillis(),
                deadLine = System.currentTimeMillis() + 172800000,

                tags = listOf(Tag("cui", "11111"))
            )
        )

        val mockUser = User(
            profile = UserProfile(
                userId = "123",
                username = "Jose MD",
                teams = emptyList()
            ),
            personalTasks = mockTasks
        )

        PersonalTasks(
            onCreateTask = {},
            userState = UserUIState.NoTeams(user = mockUser),
            paddingValues = PaddingValues(0.dp),
            onPersonalTaskChecked = {}
        )
    }
}
