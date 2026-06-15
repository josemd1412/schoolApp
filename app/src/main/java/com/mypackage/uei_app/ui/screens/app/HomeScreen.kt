package com.mypackage.uei_app.ui.screens.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mypackage.uei_app.data.models.*
import com.mypackage.uei_app.ui.components.midnight.*
import com.mypackage.uei_app.ui.theme.stitch.*
import com.mypackage.uei_app.ui.viewmodels.TeamUIState
import com.mypackage.uei_app.ui.viewmodels.UserUIState
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.*

@Serializable
object HomeScreen

@Composable
fun Home(
    paddingValues: PaddingValues,
    userState: UserUIState,
    teamState: TeamUIState,
    onPersonalTaskSectionClick : () -> Unit,
    onSharedTaskSectionClick : () -> Unit,
    onPersonalTaskChecked : (task: PersonalTask) -> Unit,
    onSharedTaskChecked : (userId: String, team: UserProfile.Team, task : SharedTask) -> Unit,
    onSelectTeam: (team: UserProfile.Team) -> Unit,
    onApproveRequestClick : (userId: String, team: UserProfile.Team, task: SharedTask) -> Unit,
    onRejectRequestClick : (userId: String, team: UserProfile.Team, task: SharedTask) -> Unit
){
    var userHasTeams = false
    var currentUserId : String? = null
    var userName = ""
    var userTeamList : List<UserProfile.Team> = emptyList()
    var userPersonalTaskList : List<PersonalTask> = emptyList()
    var teamSelected : UserProfile.Team? = null
    var teamSharedTaskList : List<SharedTask> = emptyList()
println(userState)
    println(teamState)
    when(userState){
        UserUIState.UserNotFound -> {
            Splash(modifier = Modifier.padding(paddingValues))
            return
        }
        is UserUIState.HasTeams -> {
            userHasTeams = true
            currentUserId = userState.user.profile.userId
            userName = userState.user.profile.username
            userTeamList = userState.user.profile.teams
            userPersonalTaskList = userState.user.personalTasks

            when(teamState){
                TeamUIState.NoTeamSelected -> teamSelected = null
                is TeamUIState.TeamWithTasks -> {
                    teamSelected = userTeamList.find { item -> item.teamId == teamState.team.info.teamId }
                    teamSharedTaskList = teamState.team.sharedTasks
                }
                is TeamUIState.TeamWithNoTasks -> {
                    teamSelected = userTeamList.find { item -> item.teamId == teamState.team.info.teamId }
                    teamSharedTaskList = teamState.team.sharedTasks
                }
            }
        }
        is UserUIState.NoTeams -> {
            userHasTeams = false
            currentUserId = userState.user.profile.userId
            userName = userState.user.profile.username
            userPersonalTaskList = userState.user.personalTasks
        }
    }

    val personalTaskList = userPersonalTaskList
        .filter { task -> task.personalTaskStatus != PersonalTaskStatus.DONE }
        .sortedWith { task, task1 ->
            val comp = PersonalTaskStatus.toIntValue(task.personalTaskStatus)
                .compareTo(PersonalTaskStatus.toIntValue(task1.personalTaskStatus))
            if(comp == 0) (task.createdAt.compareTo(task1.createdAt)) * -1 else comp
        }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(paddingValues)
    ){
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = MaterialTheme.midnightSpacing.space4),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.midnightSpacing.space6)
        ){
            item { Spacer(modifier = Modifier.height(MaterialTheme.midnightSpacing.space2)) }

            // Welcome Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    /*Ingresar ID de usuario
                    CodeComment(
                        text = ,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                    )
                    */
                    Text(
                        text = "Buenos días, $userName.",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // Personal Tasks Section
            item {
                MidnightSectionHeader(
                    title = "Mis tareas",
                    badge = personalTaskList.size.toString().padStart(2, '0'),
                    actionText = "Ver todo",
                    onActionClick = onPersonalTaskSectionClick
                )
            }

            if(personalTaskList.isEmpty()){
                item {
                    MidnightCard(backgroundColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(MaterialTheme.midnightSpacing.space8),
                            contentAlignment = Alignment.Center
                        ){
                            Text(
                                text = "No hay tareas personales pendientes",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }else{
                items(personalTaskList.take(3)) { task ->
                    MidnightCard(backgroundColor = MaterialTheme.colorScheme.surfaceContainer) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Checkbox(
                                    checked = false,
                                    onCheckedChange = { onPersonalTaskChecked(task) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = MaterialTheme.colorScheme.primary,
                                        uncheckedColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                    )
                                )
                                Column {
                                    Text(
                                        text = task.taskName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text= SimpleDateFormat("dd MM yyyy", Locale.getDefault()).format(Date(task.createdAt)),
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    )
                                }
                            }

                            MidnightBadge(
                                text = when(task.personalTaskStatus) {
                                    PersonalTaskStatus.PENDING -> "PENDIENTE"
                                    PersonalTaskStatus.OUT_OF_TIME -> "VENCIDA"
                                    PersonalTaskStatus.DONE -> "COMPLETADA"
                                },
                                type = when(task.personalTaskStatus) {
                                    PersonalTaskStatus.PENDING -> BadgeType.PENDING
                                    PersonalTaskStatus.OUT_OF_TIME -> BadgeType.OVERDUE
                                    PersonalTaskStatus.DONE -> BadgeType.COMPLETED
                                }
                            )
                        }
                    }
                }
            }

            // Shared Tasks Section
            item {
                MidnightSectionHeader(
                    title = "Tareas compartidas",
                    actionText = if(userHasTeams) "Ver todo" else null,
                    onActionClick = if(userHasTeams) onSharedTaskSectionClick else null
                )
            }

            item {
                MidnightCard(backgroundColor = MaterialTheme.colorScheme.surfaceContainer) {
                    if(!userHasTeams || teamSelected == null){
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(MaterialTheme.midnightSpacing.space8),
                            contentAlignment = Alignment.Center
                        ){
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Filled.Group,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "No hay equipos a los que pertenezcas",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }else{
                        Column(
                            verticalArrangement = Arrangement.spacedBy(MaterialTheme.midnightSpacing.space4)
                        ) {
                            CodeComment(text = "SELECT_TEAM")

                            // Team count info
                            Text(
                                text = teamSelected.teamName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )

                            if(teamSharedTaskList.isEmpty()){
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = MaterialTheme.midnightSpacing.space4),
                                    contentAlignment = Alignment.Center
                                ){
                                    Text(
                                        text = "No hay tareas compartidas",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }else{
                                Text(
                                    text = "${teamSharedTaskList.size} tareas activas",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(MaterialTheme.midnightSpacing.space4)) }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(name = "Home Screen", showBackground = true)
@Composable
fun HomePreview() {
    MidnightArchitectTheme {
        val mockUser = User(
            profile = UserProfile(
                userId = "123",
                username = "Jose MD",
                teams = listOf(
                    UserProfile.Team(
                        teamId = "1",
                        teamName = "Desarrollo Frontend",
                        owner = true
                    )
                )
            ),
            personalTasks = listOf(
                PersonalTask(
                    taskId = "1",
                    taskName = "Terminar lab de Sistemas Operativos",
                    taskDescription = "Completar el laboratorio de SO",
                    personalTaskStatus = PersonalTaskStatus.PENDING,
                    createdAt = System.currentTimeMillis(),
                    deadLine = System.currentTimeMillis() + 86400000,
                    tags = listOf(Tag("Proyecto", "11111"))
                ),
                PersonalTask(
                    taskId = "2",
                    taskName = "Revisar código del proyecto",
                    taskDescription = "Code review",
                    personalTaskStatus = PersonalTaskStatus.OUT_OF_TIME,
                    createdAt = System.currentTimeMillis(),
                    deadLine = System.currentTimeMillis() - 86400000,
                    tags = listOf(Tag("cui", "1111111"))
                )
            )
        )

        Home(
            paddingValues = PaddingValues(0.dp),
            userState = UserUIState.HasTeams(user = mockUser),
            teamState = TeamUIState.NoTeamSelected,
            onPersonalTaskSectionClick = {},
            onSharedTaskSectionClick = {},
            onPersonalTaskChecked = {},
            onSharedTaskChecked = { _, _, _ -> },
            onSelectTeam = {},
            onApproveRequestClick = { _, _, _ -> },
            onRejectRequestClick = { _, _, _ -> }
        )
    }
}