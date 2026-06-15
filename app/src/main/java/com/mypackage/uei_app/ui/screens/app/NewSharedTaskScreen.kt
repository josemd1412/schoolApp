package com.mypackage.uei_app.ui.screens.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mypackage.uei_app.data.models.Tag
import com.mypackage.uei_app.data.models.Team
import com.mypackage.uei_app.data.models.TeamInfo
import com.mypackage.uei_app.data.models.UserIndex
import com.mypackage.uei_app.data.models.dtos.SharedTaskDto
import com.mypackage.uei_app.data.models.dtos.UserIndexDto
import com.mypackage.uei_app.ui.components.SharedTaskForm
import com.mypackage.uei_app.ui.theme.UEIAppTheme
import com.mypackage.uei_app.ui.viewmodels.TeamUIState
import kotlinx.serialization.Serializable

@Serializable
data class NewSharedTaskScreen(
    val teamId: String,
    val issuerId: String
)

@Composable
fun NewSharedTask(
    userId: String,
    teamState: TeamUIState,
    paddingValues: PaddingValues,
    onSubmit: (SharedTaskDto.SharedTaskMetadata) -> Unit
) {
    var newSharedTaskName by remember { mutableStateOf("") }
    var newSharedTaskDescription by remember { mutableStateOf("") }
    var newSharedTaskDeadline by remember { mutableLongStateOf(0L) }
    var newSharedTaskDelegatedTo by remember { mutableStateOf<UserIndex?>(null) }
    var inputError by remember { mutableStateOf(false) }
    var selectedTags by remember { mutableStateOf(emptyList<Tag>()) }

    val colors = MaterialTheme.colorScheme

    val teamUsers: List<TeamInfo.User> = when(teamState){
        TeamUIState.NoTeamSelected -> {emptyList()}
        is TeamUIState.TeamWithNoTasks -> {teamState.team.info.users}
        is TeamUIState.TeamWithTasks -> {teamState.team.info.users}
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .statusBarsPadding()
            .navigationBarsPadding(),
        color = colors.background
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            DecorativeShapes()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
            Spacer(modifier = Modifier.height(10.dp))

            HeaderSection()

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
                            Text(
                                text = "Completa los datos",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Registra la tarea, el responsable y la fecha límite.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            SharedTaskForm(
                                modifier = Modifier.fillMaxWidth(),
                                users = teamUsers,
                                userLabel = { it.userName },
                                onNameFieldChange = {
                                    newSharedTaskName = it
                                    if (inputError) inputError = false
                                },
                                onDescriptionFieldChange = {
                                    newSharedTaskDescription = it
                                },
                                onSelectedDateChange = {
                                    newSharedTaskDeadline = it
                                },
                                onSelectedUserChange = {
                                    newSharedTaskDelegatedTo = UserIndex(it.userId,it.userName)
                                    if (inputError) inputError = false
                                },
                                onTagDataChange = { tags ->
                                    selectedTags = tags
                                }
                            )
                        }
                    }

                    if (inputError) {
                        Spacer(modifier = Modifier.height(16.dp))

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = colors.errorContainer
                        ) {
                            Text(
                                text = "Debes ingresar el nombre de la tarea y seleccionar a quién delegarla.",
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onErrorContainer,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Button(
                        onClick = {
                            val delegatedTo = newSharedTaskDelegatedTo

                            if (newSharedTaskName.isBlank() || delegatedTo == null) {
                                inputError = true
                            } else {
                                teamUsers.find { it.userId == userId }?.let { index ->
                                    onSubmit(
                                        SharedTaskDto.SharedTaskMetadata(
                                            taskName = newSharedTaskName.trim(),
                                            taskDescription = newSharedTaskDescription.trim(),
                                            issuedBy = UserIndexDto(index.userId, index.userName),
                                            issuedTo = UserIndexDto(delegatedTo.userId, delegatedTo.userName),
                                            deadLine = newSharedTaskDeadline,
                                            tags = selectedTags.associate { it.tagName to it.tagValue }
                                        )
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary
                        )
                    ) {
                        Text(
                            text = "Crear nueva tarea delegada",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun HeaderSection() {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HeaderChip(
                text = "Nombre grupo",
                containerColor = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Nueva tarea delegada",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colors.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun HeaderChip(
    text: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        modifier = Modifier.border(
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

@Composable
private fun DecorativeShapes() {
    val colors = MaterialTheme.colorScheme

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .size(170.dp)
                .offset(x = (-45).dp, y = (-25).dp)
                .clip(CircleShape)
                .background(colors.primaryContainer.copy(alpha = 0.95f))
        )

        Box(
            modifier = Modifier
                .size(110.dp)
                .offset(x = 285.dp, y = 110.dp)
                .clip(CircleShape)
                .background(colors.secondaryContainer.copy(alpha = 0.85f))
        )

        Box(
            modifier = Modifier
                .size(95.dp)
                .offset(x = 12.dp, y = 540.dp)
                .clip(CircleShape)
                .background(colors.tertiaryContainer.copy(alpha = 0.80f))
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewNewSharedTask() {
    val mockTeamInfo = TeamInfo(
        teamId = "team1",
        teamName = "Equipo de Desarrollo",
        owner = "user1",
        users = listOf(
            TeamInfo.User(userId = "user1", userName = "Juan Pérez"),
            TeamInfo.User(userId = "user2", userName = "María García"),
            TeamInfo.User(userId = "user3", userName = "Carlos López"),
            TeamInfo.User(userId = "user4", userName = "Ana Martínez")
        )
    )

    val mockTeamState = TeamUIState.TeamWithNoTasks(
        team = com.mypackage.uei_app.data.models.Team(
            info = mockTeamInfo,
            sharedTasks = emptyList()
        )
    )

    UEIAppTheme {
        NewSharedTask(
            userId = "user1",
            teamState = mockTeamState,
            paddingValues = PaddingValues(0.dp),
            onSubmit = { metadata ->
                println("Tarea creada: ${metadata.taskName}")
            }
        )
    }
}