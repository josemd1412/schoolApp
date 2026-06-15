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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mypackage.uei_app.data.models.Team
import com.mypackage.uei_app.data.models.TeamInfo
import com.mypackage.uei_app.ui.theme.UEIAppTheme
import com.mypackage.uei_app.ui.viewmodels.TeamUIState
import kotlinx.serialization.Serializable


@Serializable
data class RemoveUserFromTeamScreen(
    val teamId: String
)


@Composable
fun RemoveUserFromTeam(
    paddingValues: PaddingValues,
    teamState: TeamUIState,
    onRemoveUser: (team : Team, userId: String) -> Unit,
    onCancel: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedUser by remember { mutableStateOf<TeamInfo.User?>(null) }
    var showConfirmDialog by remember { mutableStateOf(false) }


    // Obtener información del equipo
    val currentTeam = when (teamState) {
        is TeamUIState.TeamWithTasks -> teamState.team
        is TeamUIState.TeamWithNoTasks -> teamState.team
        else -> null
    }


    // Filtrar usuarios (excluir al owner)
    val teamMembers = currentTeam?.info?.users?.filter { user ->
        user.userId != currentTeam.info.owner &&
                user.userName.contains(searchQuery, ignoreCase = true)
    } ?: emptyList()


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
                    imageVector = Icons.Default.PersonRemove,
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Eliminar miembro",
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
                placeholder = { Text("Buscar miembro...") },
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


            // Lista de miembros del equipo
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                if (teamMembers.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PersonRemove,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                            Text(
                                text = if (searchQuery.isEmpty())
                                    "No hay miembros para eliminar"
                                else
                                    "No se encontraron miembros",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "El owner no puede ser eliminado",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(teamMembers) { user ->
                            MemberRemovalCard(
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
                    onClick = { showConfirmDialog = true },
                    modifier = Modifier.weight(1f),
                    enabled = selectedUser != null,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonRemove,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Eliminar")
                }
            }


            Spacer(modifier = Modifier.height(16.dp))
        }
    }


    // Diálogo de confirmación
    if (showConfirmDialog && selectedUser != null && currentTeam != null) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "¿Confirmar eliminación?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Estás por eliminar a:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                    ) {
                        Text(
                            text = selectedUser!!.userName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Text(
                        text = "Esta acción eliminará al usuario del equipo y no podrá acceder a las tareas compartidas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRemoveUser(currentTeam, selectedUser!!.userId)
                        showConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}


@Composable
private fun MemberRemovalCard(
    user: TeamInfo.User,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val backgroundColor = if (isSelected)
        colors.errorContainer.copy(alpha = 0.3f)
    else
        colors.surfaceVariant


    val borderColor = if (isSelected)
        colors.error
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
                            if (isSelected) colors.error else colors.secondary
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
                        color = if (isSelected) colors.onErrorContainer else colors.onSurfaceVariant
                    )
                    Text(
                        text = "ID: ${user.userId.take(8)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSelected)
                            colors.onErrorContainer.copy(alpha = 0.7f)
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
                    tint = colors.error,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}


// ────────────────────────────────────────────────────────────
// PREVIEWS
// ────────────────────────────────────────────────────────────


@Preview(
    name = "Remove User from Team (Light)",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun RemoveUserFromTeamPreview_Light() {
    val mockTeam = Team(
        info = TeamInfo(
            teamId = "team1",
            teamName = "Proyecto Final",
            owner = "owner1",
            users = listOf(
                TeamInfo.User(userId = "owner1", userName = "Owner User"),
                TeamInfo.User(userId = "user1", userName = "María García"),
                TeamInfo.User(userId = "user2", userName = "Carlos López"),
                TeamInfo.User(userId = "user3", userName = "Ana Martínez")
            )
        ),
        sharedTasks = emptyList()
    )


    UEIAppTheme(darkTheme = false) {
        RemoveUserFromTeam(
            paddingValues = PaddingValues(0.dp),
            teamState = TeamUIState.TeamWithNoTasks(mockTeam),
            onRemoveUser = { _, _ -> },
            onCancel = {}
        )
    }
}


@Preview(
    name = "Remove User from Team (Dark)",
    showBackground = true,
    showSystemUi = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun RemoveUserFromTeamPreview_Dark() {
    val mockTeam = Team(
        info = TeamInfo(
            teamId = "team1",
            teamName = "Proyecto Final",
            owner = "owner1",
            users = listOf(
                TeamInfo.User(userId = "owner1", userName = "Owner User"),
                TeamInfo.User(userId = "user1", userName = "María García"),
                TeamInfo.User(userId = "user2", userName = "Carlos López"),
                TeamInfo.User(userId = "user3", userName = "Ana Martínez")
            )
        ),
        sharedTasks = emptyList()
    )


    UEIAppTheme(darkTheme = true) {
        RemoveUserFromTeam(
            paddingValues = PaddingValues(0.dp),
            teamState = TeamUIState.TeamWithNoTasks(mockTeam),
            onRemoveUser = { _, _ -> },
            onCancel = {}
        )
    }
}
