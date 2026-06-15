
package com.mypackage.uei_app.ui.screens.app


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mypackage.uei_app.data.models.Team
import com.mypackage.uei_app.data.models.TeamInfo
import com.mypackage.uei_app.data.models.UserIndex
import com.mypackage.uei_app.ui.theme.UEIAppTheme
import com.mypackage.uei_app.ui.viewmodels.TeamUIState
import kotlinx.serialization.Serializable


@Serializable
data class AddUserToTeamScreen(
    val teamId: String
)


@Composable
fun AddUserToTeam(
    paddingValues: PaddingValues,
    teamState: TeamUIState,
    userIndex: List<UserIndex>,
    onAddUser: (team: Team, ownerIndex: UserIndex, toAddIndex: UserIndex) -> Unit,
    onCancel: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedUser by remember { mutableStateOf<UserIndex?>(null) }


    // Obtener información del equipo
    val currentTeam = when (teamState) {
        is TeamUIState.TeamWithTasks -> teamState.team
        is TeamUIState.TeamWithNoTasks -> teamState.team
        else -> null
    }


    // Filtrar usuarios que ya están en el equipo
    val existingUserIds = currentTeam?.info?.users?.map { it.userId }?.toSet() ?: emptySet()
    val availableUsers = userIndex.filter { user ->
        user.userId !in existingUserIds &&
                user.userName.contains(searchQuery, ignoreCase = true)
    }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(paddingValues)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))


            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.PersonAdd,
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Agregar miembro",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    currentTeam?.let {
                        Text(
                            text = it.info.teamName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }


            Spacer(modifier = Modifier.height(24.dp))


            // Barra de búsqueda
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Buscar usuario...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Buscar"
                    )
                },
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )


            Spacer(modifier = Modifier.height(16.dp))


            // Lista de usuarios disponibles
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                if (availableUsers.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PersonAdd,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                            Text(
                                text = if (searchQuery.isEmpty())
                                    "No hay usuarios disponibles"
                                else
                                    "No se encontraron usuarios",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(availableUsers) { user ->
                            UserSelectionCard(
                                user = user,
                                isSelected = selectedUser?.userId == user.userId,
                                onClick = {
                                    selectedUser = if (selectedUser?.userId == user.userId) null else user
                                }
                            )
                        }
                    }
                }
            }


            Spacer(modifier = Modifier.height(16.dp))


            // Botones de acción
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cancelar")
                }


                Button(
                    onClick = {
                        selectedUser?.let { user ->
                            currentTeam?.let { team ->
                                userIndex.find { u -> u.userId == team.info.owner }?.let { owner ->
                                    onAddUser(team, owner, user)
                                }

                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    enabled = selectedUser != null,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Agregar")
                }
            }


            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}


@Composable
private fun UserSelectionCard(
    user: UserIndex,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val backgroundColor = if (isSelected)
        colors.primaryContainer
    else
        colors.surfaceVariant


    val borderColor = if (isSelected)
        colors.primary
    else
        Color.Transparent


    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 2.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = backgroundColor,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar circular con iniciales
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) colors.primary else colors.secondary
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = user.userName.take(2).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }


                // Información del usuario
                Column {
                    Text(
                        text = user.userName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) colors.onPrimaryContainer else colors.onSurfaceVariant
                    )
                    Text(
                        text = "ID: ${user.userId.take(8)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSelected)
                            colors.onPrimaryContainer.copy(alpha = 0.7f)
                        else
                            colors.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }


            // Indicador de selección
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Seleccionado",
                    tint = colors.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}


// ────────────────────────────────────────────────────────────
// PREVIEWS
// ────────────────────────────────────────────────────────────
/*

@Preview(
    name = "Add User to Team (Light)",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun AddUserToTeamPreview_Light() {
    val mockUserIndex = listOf(
        UserIndex(userId = "user1", userName = "María García"),
        UserIndex(userId = "user2", userName = "Carlos López"),
        UserIndex(userId = "user3", userName = "Ana Martínez"),
        UserIndex(userId = "user4", userName = "Juan Pérez")
    )


    val mockTeam = Team(
        info = TeamInfo(
            teamId = "team1",
            teamName = "Proyecto Final",
            owner = "owner1",
            users = listOf(
                TeamInfo.User(userId = "owner1", userName = "Owner User")
            )
        ),
        sharedTasks = emptyList()
    )


    UEIAppTheme(darkTheme = false) {
        AddUserToTeam(
            paddingValues = PaddingValues(0.dp),
            teamState = TeamUIState.TeamWithNoTasks(mockTeam),
            userIndex = mockUserIndex,
            onAddUser = { _, _ -> },
            onCancel = {}
        )
    }
}


@Preview(
    name = "Add User to Team (Dark)",
    showBackground = true,
    showSystemUi = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AddUserToTeamPreview_Dark() {
    val mockUserIndex = listOf(
        UserIndex(userId = "user1", userName = "María García"),
        UserIndex(userId = "user2", userName = "Carlos López"),
        UserIndex(userId = "user3", userName = "Ana Martínez"),
        UserIndex(userId = "user4", userName = "Juan Pérez")
    )


    val mockTeam = Team(
        info = TeamInfo(
            teamId = "team1",
            teamName = "Proyecto Final",
            owner = "owner1",
            users = listOf(
                TeamInfo.User(userId = "owner1", userName = "Owner User")
            )
        ),
        sharedTasks = emptyList()
    )


    UEIAppTheme(darkTheme = true) {
        AddUserToTeam(
            paddingValues = PaddingValues(0.dp),
            teamState = TeamUIState.TeamWithNoTasks(mockTeam),
            userIndex = mockUserIndex,
            onAddUser = { _, _ -> },
            onCancel = {}
        )
    }
}
*/