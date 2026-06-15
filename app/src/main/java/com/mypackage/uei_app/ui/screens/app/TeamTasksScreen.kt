package com.mypackage.uei_app.ui.screens.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mypackage.uei_app.data.models.SharedTask
import com.mypackage.uei_app.data.models.SharedTaskStatus
import com.mypackage.uei_app.data.models.Tag
import com.mypackage.uei_app.data.models.Team
import com.mypackage.uei_app.data.models.TeamInfo
import com.mypackage.uei_app.data.models.UserIndex
import com.mypackage.uei_app.ui.components.EmptyCard
import com.mypackage.uei_app.ui.components.SharedTaskDashboard
import com.mypackage.uei_app.ui.theme.UEIAppTheme
import com.mypackage.uei_app.ui.theme.appSpacing
import com.mypackage.uei_app.ui.viewmodels.TeamUIState
import kotlinx.serialization.Serializable

@Serializable
data class TeamTasksScreen(
    val teamId: String,
    val userId: String
)

enum class TeamTaskFilter {
    ALL, PENDING_CONFIRMATION, PENDING, OVERDUE
}

@Composable
fun TeamTasks(
    paddingValues: PaddingValues,
    teamState: TeamUIState,
    currentUserId: String,
    onCreateNewTask: (teamId: String, userId: String) -> Unit,
    onItemCheck: (userId: String, team: Team, task: SharedTask) -> Unit,
    onApproveRequestClick: (userId: String, team: Team, task: SharedTask) -> Unit,
    onRejectRequestClick: (userId: String, team: Team, task: SharedTask) -> Unit,
    onDeleteTeam: (teamId: String) -> Unit = {},
    onRemoveUser: (teamId: String) -> Unit = {},
    onAddUser: (teamId: String) -> Unit = {},
    onNavigateToStats: () -> Unit = {}
) {
    var teamName = ""
    var sharedTaskList: List<SharedTask> = emptyList()
    var isOwner = false
    var currentTeam: Team? = null
    println(teamState)
    when (teamState) {
        TeamUIState.NoTeamSelected -> {
            // No hay equipo seleccionado
        }
        is TeamUIState.TeamWithNoTasks -> {
            teamName = teamState.team.info.teamName
            sharedTaskList = emptyList()
            isOwner = teamState.team.info.owner == currentUserId
            currentTeam = teamState.team
        }
        is TeamUIState.TeamWithTasks -> {
            teamName = teamState.team.info.teamName
            sharedTaskList = teamState.team.sharedTasks
            isOwner = teamState.team.info.owner == currentUserId
            currentTeam = teamState.team
        }
    }

    // Si no es owner, filtrar solo las tareas delegadas al usuario
    if (!isOwner) {
        sharedTaskList = sharedTaskList.filter { task ->
            task.issuedTo.userId == currentUserId
        }
    }

    var selectedFilter by remember { mutableStateOf(TeamTaskFilter.ALL) }

    // Aplicar filtro según la opción seleccionada
    val filteredTasks = when (selectedFilter) {
        TeamTaskFilter.ALL -> {
            // Mostrar TODAS las tareas (incluyendo completadas)
            sharedTaskList
        }
        TeamTaskFilter.PENDING_CONFIRMATION -> {
            sharedTaskList.filter { it.sharedTaskStatus == SharedTaskStatus.PENDING_CONFIRMATION }
        }
        TeamTaskFilter.PENDING -> {
            sharedTaskList.filter {
                it.sharedTaskStatus == SharedTaskStatus.PENDING ||
                it.sharedTaskStatus == SharedTaskStatus.REJECTED_CONFIRMATION
            }
        }
        TeamTaskFilter.OVERDUE -> {
            sharedTaskList.filter { it.sharedTaskStatus == SharedTaskStatus.OUT_OF_TIME }
        }
    }

    // Ordenar las tareas según el filtro
    val sortedTasks = when (selectedFilter) {
        TeamTaskFilter.ALL -> {
            // TODAS: primero PENDING_CONFIRMATION, luego PENDING, luego OUT_OF_TIME, luego DONE
            filteredTasks.sortedWith(compareBy { task ->
                when (task.sharedTaskStatus) {
                    SharedTaskStatus.PENDING_CONFIRMATION -> 1
                    SharedTaskStatus.REJECTED_CONFIRMATION -> 2
                    SharedTaskStatus.PENDING -> 3
                    SharedTaskStatus.OUT_OF_TIME -> 4
                    SharedTaskStatus.DONE -> 5
                }
            })
        }
        TeamTaskFilter.PENDING_CONFIRMATION,
        TeamTaskFilter.PENDING,
        TeamTaskFilter.OVERDUE -> {
            // Para filtros específicos, no requieren ordenamiento adicional
            filteredTasks
        }
    }

    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .statusBarsPadding()
            .navigationBarsPadding(),
        color = colors.background
    ) {
        Box(modifier = Modifier.fillMaxSize()) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                HeaderSection(
                    teamName = teamName,
                    isOwner = isOwner,
                    teamId = currentTeam?.info?.teamId ?: "",
                    onDeleteTeam = onDeleteTeam,
                    onRemoveUser = onRemoveUser,
                    onAddUser = onAddUser,
                    onNavigateToStats = onNavigateToStats
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Filter chips
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedFilter == TeamTaskFilter.ALL,
                            onClick = { selectedFilter = TeamTaskFilter.ALL },
                            label = {
                                Text(
                                    "TODAS",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.primary,
                                selectedLabelColor = colors.onPrimary,
                                containerColor = colors.surfaceContainerLow,
                                labelColor = colors.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )

                        FilterChip(
                            selected = selectedFilter == TeamTaskFilter.PENDING_CONFIRMATION,
                            onClick = { selectedFilter = TeamTaskFilter.PENDING_CONFIRMATION },
                            label = {
                                Text(
                                    "POR CONFIRMAR",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.tertiary,
                                selectedLabelColor = colors.onTertiary,
                                containerColor = colors.surfaceContainerLow,
                                labelColor = colors.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedFilter == TeamTaskFilter.PENDING,
                            onClick = { selectedFilter = TeamTaskFilter.PENDING },
                            label = {
                                Text(
                                    "PENDIENTES",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.primary,
                                selectedLabelColor = colors.onPrimary,
                                containerColor = colors.surfaceContainerLow,
                                labelColor = colors.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )

                        FilterChip(
                            selected = selectedFilter == TeamTaskFilter.OVERDUE,
                            onClick = { selectedFilter = TeamTaskFilter.OVERDUE },
                            label = {
                                Text(
                                    "VENCIDAS",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.error,
                                selectedLabelColor = colors.onError,
                                containerColor = colors.surfaceContainerLow,
                                labelColor = colors.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colors.surface
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 10.dp
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = colors.surfaceVariant.copy(alpha = 0.55f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                val taskCount = when (selectedFilter) {
                                    TeamTaskFilter.ALL -> sharedTaskList.size
                                    TeamTaskFilter.PENDING_CONFIRMATION -> sharedTaskList.count { it.sharedTaskStatus == SharedTaskStatus.PENDING_CONFIRMATION }
                                    TeamTaskFilter.PENDING -> sharedTaskList.count { it.sharedTaskStatus == SharedTaskStatus.PENDING }
                                    TeamTaskFilter.OVERDUE -> sharedTaskList.count { it.sharedTaskStatus == SharedTaskStatus.OUT_OF_TIME }
                                }

                                val filterName = when (selectedFilter) {
                                    TeamTaskFilter.ALL -> "todas las tareas"
                                    TeamTaskFilter.PENDING_CONFIRMATION -> "tareas por confirmar"
                                    TeamTaskFilter.PENDING -> "tareas pendientes"
                                    TeamTaskFilter.OVERDUE -> "tareas vencidas"
                                }

                                Text(
                                    text = if (isOwner)
                                        "$taskCount $filterName del equipo"
                                    else
                                        "$taskCount $filterName asignadas",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onSurface
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = if (isOwner)
                                        "Gestiona y supervisa todas las tareas del equipo."
                                    else
                                        "Aquí están las tareas que te han sido asignadas.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                if (sortedTasks.isEmpty()) {
                                    EmptyCard {
                                        Text(
                                            text = when (selectedFilter) {
                                                TeamTaskFilter.ALL -> if (isOwner)
                                                    "No hay tareas en este equipo aún"
                                                else
                                                    "No tienes tareas asignadas"
                                                TeamTaskFilter.PENDING_CONFIRMATION -> "No hay tareas por confirmar"
                                                TeamTaskFilter.PENDING -> "No hay tareas pendientes"
                                                TeamTaskFilter.OVERDUE -> "No hay tareas vencidas"
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.onSurfaceVariant
                                        )
                                    }
                                } else {
                                    SharedTaskDashboard(
                                        modifier = Modifier.fillMaxWidth(),
                                        owner = isOwner,
                                        tasks = sortedTasks,
                                        onItemChecked = { task ->
                                            currentTeam?.let { team ->
                                                onItemCheck(currentUserId, team, task)
                                            }
                                        },
                                        onButtonClicked = { approved, task ->
                                            currentTeam?.let { team ->
                                                if (approved)
                                                    onApproveRequestClick(currentUserId, team, task)
                                                else
                                                    onRejectRequestClick(currentUserId, team, task)
                                            }
                                        }
                                    )
                                }
                            }
                        }

                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }

            // FloatingActionButton fuera del Column, dentro del Box
            if (isOwner && currentTeam != null) {
                FloatingActionButton(
                    onClick = {
                        onCreateNewTask(currentTeam.info.teamId, currentUserId)
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 100.dp, end = 20.dp),
                    containerColor = colors.primary
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Nueva tarea"
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderSection(
    teamName: String,
    isOwner: Boolean,
    teamId: String,
    onDeleteTeam: (teamId: String) -> Unit,
    onRemoveUser: (teamId: String) -> Unit,
    onAddUser: (teamId: String) -> Unit,
    onNavigateToStats: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var showMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeaderChip(
                    text = "Equipo",
                    containerColor = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                    modifier = Modifier.clickable(onClick = {})
                )
                if (isOwner) {
                    HeaderChip(
                        text = "Owner",
                        containerColor = colors.tertiaryContainer,
                        contentColor = colors.onTertiaryContainer
                    )
                }
                HeaderChip(
                    text = "Estadisticas",
                    containerColor = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                    modifier = Modifier.clickable(onClick = onNavigateToStats)
                )
            }

            // Menú de 3 puntos solo visible para el owner
            if (isOwner) {
                Box {
                    IconButton(
                        onClick = { showMenu = true }
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Opciones del equipo",
                            tint = colors.onBackground
                        )
                    }

                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Agregar usuario") },
                            onClick = {
                                showMenu = false
                                onAddUser(teamId)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Eliminar usuario") },
                            onClick = {
                                showMenu = false
                                onRemoveUser(teamId)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Eliminar grupo") },
                            onClick = {
                                showMenu = false
                                onDeleteTeam(teamId)
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = teamName,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colors.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (isOwner)
                "Coordina y delega tareas a los miembros del equipo."
            else
                "Visualiza y completa las tareas asignadas por el equipo.",
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onSurfaceVariant
        )
    }
}

@Composable
private fun HeaderChip(
    text: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        modifier = modifier
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f),
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = contentColor
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewTeamTasksWithTasks() {
    val mockSharedTasks = listOf(
        SharedTask(
            taskId = "task1",
            taskName = "Implementar autenticación",
            taskDescription = "Crear sistema de login con Firebase",
            issuedBy = UserIndex(userId = "user1", userName = "Juan Pérez"),
            issuedTo = UserIndex(userId = "user2", userName = "María García"),
            createdAt = System.currentTimeMillis(),
            deadLine = System.currentTimeMillis() + 86400000,
            sharedTaskStatus = SharedTaskStatus.PENDING,
            lastTimeModified = System.currentTimeMillis(),
            denialReason = "",
            tags = listOf(Tag("cui", "11111"))
        ),
        SharedTask(
            taskId = "task2",
            taskName = "Revisar código",
            taskDescription = "Code review del módulo de pagos",
            issuedBy = UserIndex(userId = "user1", userName = "Juan Pérez"),
            issuedTo = UserIndex(userId = "user3", userName = "Carlos López"),
            createdAt = System.currentTimeMillis(),
            deadLine = System.currentTimeMillis() + 172800000,
            sharedTaskStatus = SharedTaskStatus.PENDING_CONFIRMATION,
            lastTimeModified = System.currentTimeMillis(),
            denialReason = "",

            tags = listOf(Tag("cui", "11111"))
        )
    )

    val mockTeamInfo = TeamInfo(
        teamId = "team1",
        teamName = "Equipo de Desarrollo",
        owner = "user1",
        users = listOf(
            TeamInfo.User(userId = "user1", userName = "Juan Pérez"),
            TeamInfo.User(userId = "user2", userName = "María García"),
            TeamInfo.User(userId = "user3", userName = "Carlos López")
        )
    )

    val mockTeam = Team(
        info = mockTeamInfo,
        sharedTasks = mockSharedTasks
    )

    UEIAppTheme {
        TeamTasks(
            paddingValues = PaddingValues(0.dp),
            teamState = TeamUIState.TeamWithTasks(team = mockTeam),
            currentUserId = "user1",
            onCreateNewTask = { _, _ -> },
            onItemCheck = { _, _, _ -> },
            onApproveRequestClick = { _, _, _ -> },
            onRejectRequestClick = { _, _, _ -> },
            onDeleteTeam = { println("Eliminar equipo: $it") },
            onRemoveUser = { println("Eliminar usuario del equipo: $it") },
            onAddUser = { println("Agregar usuario al equipo: $it") }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Sin Tareas")
@Composable
fun PreviewTeamTasksEmpty() {
    val mockTeamInfo = TeamInfo(
        teamId = "team1",
        teamName = "Equipo Nuevo",
        owner = "user1",
        users = listOf(
            TeamInfo.User(userId = "user1", userName = "Juan Pérez")
        )
    )

    val mockTeam = Team(
        info = mockTeamInfo,
        sharedTasks = emptyList()
    )

    UEIAppTheme {
        TeamTasks(
            paddingValues = PaddingValues(0.dp),
            teamState = TeamUIState.TeamWithNoTasks(team = mockTeam),
            currentUserId = "user1",
            onCreateNewTask = { _, _ -> },
            onItemCheck = { _, _, _ -> },
            onApproveRequestClick = { _, _, _ -> },
            onRejectRequestClick = { _, _, _ -> }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Miembro del Equipo")
@Composable
fun PreviewTeamTasksAsMember() {
    val mockSharedTasks = listOf(
        SharedTask(
            taskId = "task1",
            taskName = "Mi tarea asignada",
            taskDescription = "Tarea que me fue delegada",
            issuedBy = UserIndex(userId = "user1", userName = "Juan Pérez"),
            issuedTo = UserIndex(userId = "user2", userName = "María García"),
            createdAt = System.currentTimeMillis(),
            deadLine = System.currentTimeMillis() + 86400000,
            sharedTaskStatus = SharedTaskStatus.PENDING,
            lastTimeModified = System.currentTimeMillis(),
            denialReason = "",
            tags = listOf(Tag("cui", "11111"))
        )
    )

    val mockTeamInfo = TeamInfo(
        teamId = "team1",
        teamName = "Equipo de Desarrollo",
        owner = "user1",
        users = listOf(
            TeamInfo.User(userId = "user1", userName = "Juan Pérez"),
            TeamInfo.User(userId = "user2", userName = "María García")
        )
    )

    val mockTeam = Team(
        info = mockTeamInfo,
        sharedTasks = mockSharedTasks
    )

    UEIAppTheme {
        TeamTasks(
            paddingValues = PaddingValues(0.dp),
            teamState = TeamUIState.TeamWithTasks(team = mockTeam),
            currentUserId = "user2", // No es owner
            onCreateNewTask = { _, _ -> },
            onItemCheck = { _, _, _ -> },
            onApproveRequestClick = { _, _, _ -> },
            onRejectRequestClick = { _, _, _ -> }
        )
    }
}
