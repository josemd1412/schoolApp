package com.mypackage.uei_app.ui.screens.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mypackage.uei_app.data.models.UserIndex
import com.mypackage.uei_app.ui.components.midnight.*
import com.mypackage.uei_app.ui.theme.stitch.*
import kotlinx.serialization.Serializable

@Serializable
data class NewTeamScreen(
    val userId: String
)

// Data class for selected members (using UserIndex for compatibility)
data class SelectedMember(
    val userIndex: UserIndex,
    val avatarColor: Color
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewTeam(
    issuer: String,
    paddingValues: PaddingValues,
    userIndex: List<UserIndex>,
    onCreateTeam: (userId: String, selectedUsers: List<UserIndex>, teamName: String) -> Unit
) {
    val userIndexList = userIndex.filter { it.userId != issuer }

    var teamName by remember { mutableStateOf("") }
    var teamDescription by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedMembers by remember { mutableStateOf<List<SelectedMember>>(emptyList()) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(paddingValues)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Top Spacing
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Context Header
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        text = "Construye tu equipo",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-1).sp
                    )

                    Text(
                        text = "Ingrese el nombre del equipo, agregue a sus miebros y cree su equipo.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.widthIn(max = 480.dp)
                    )
                }
            }

            // Team Identity Section (Icon + Name + Description)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.Top
                ) {

                    // Name and Description Fields
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        // Team Name Field
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Nombre de equipo:",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )

                            OutlinedTextField(
                                value = teamName,
                                onValueChange = { teamName = it },
                                placeholder = {
                                    Text(
                                        "<Nombre del equipo>",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(MaterialTheme.midnightRadius.xl),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    cursorColor = MaterialTheme.colorScheme.primary
                                ),
                                textStyle = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }

                        // Team Description Field
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Descripción:",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )

                            OutlinedTextField(
                                value = teamDescription,
                                onValueChange = { teamDescription = it },
                                placeholder = {
                                    Text(
                                        "Misión del equipo",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2,
                                maxLines = 3,
                                shape = RoundedCornerShape(MaterialTheme.midnightRadius.xl),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    cursorColor = MaterialTheme.colorScheme.primary
                                ),
                                textStyle = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            // Member Invitation Section
            item {
                MidnightCard(
                    backgroundColor = MaterialTheme.colorScheme.surfaceContainer,
                    elevation = 8.dp
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        // Section Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Agregar Equipo",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Search/Add Members Dropdown
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    "Invitar miembros...",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "Search",
                                    tint = MaterialTheme.colorScheme.outline
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(MaterialTheme.midnightRadius.xl),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                focusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.1f),
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.1f),
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                cursorColor = MaterialTheme.colorScheme.primary
                            )
                        )

                        // Show available users when searching
                        if (searchQuery.isNotEmpty()) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                userIndexList
                                    .filter {
                                        it.userName.contains(searchQuery, ignoreCase = true) &&
                                                selectedMembers.none { selected -> selected.userIndex.userId == it.userId }
                                    }
                                    .take(5)
                                    .forEach { user ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable {
                                                    selectedMembers = selectedMembers + SelectedMember(
                                                        userIndex = user,
                                                        avatarColor = MidnightColors.AvatarColors.fromString(
                                                            user.userName
                                                        )
                                                    )
                                                    searchQuery = ""
                                                }
                                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            MidnightAvatar(
                                                initials = user.userName.take(2).uppercase(),
                                                color = MidnightColors.AvatarColors.fromString(user.userName),
                                                size = 32.dp
                                            )
                                            Text(
                                                text = user.userName,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                            }
                        }

                        // Selected Members Chips
                        if (selectedMembers.isNotEmpty()) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                selectedMembers.forEach { member ->
                                    MemberChip(
                                        member = member,
                                        onRemove = {
                                            selectedMembers = selectedMembers.filter {
                                                it.userIndex.userId != member.userIndex.userId
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Action Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Create Team Button (Primary)
                    Button(
                        onClick = {
                            onCreateTeam(
                                issuer,
                                selectedMembers.map { it.userIndex },
                                teamName
                            )
                        },
                        enabled = teamName.isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .shadow(
                                elevation = if (teamName.isNotBlank()) 12.dp else 0.dp,
                                shape = RoundedCornerShape(MaterialTheme.midnightRadius.xl),
                                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                            ),
                        shape = RoundedCornerShape(MaterialTheme.midnightRadius.xl),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        ),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Box(
                            modifier = if (teamName.isNotBlank()) Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.primaryContainer
                                        )
                                    )
                                )
                            else Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surfaceContainerLow),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Crear Equipo",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Decorative Element
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        repeat(8) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .background(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                        RoundedCornerShape(50)
                                    )
                            )
                        }
                    }
                }
            }

            // Bottom Spacing
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun MemberChip(
    member: SelectedMember,
    onRemove: () -> Unit
) {
    Box(
        modifier = Modifier
            .height(40.dp)
            .background(
                MaterialTheme.colorScheme.surfaceContainerHigh,
                RoundedCornerShape(MaterialTheme.midnightRadius.xl)
            )
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
                RoundedCornerShape(MaterialTheme.midnightRadius.xl)
            )
            .padding(start = 12.dp, end = 8.dp, top = 6.dp, bottom = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Mini Avatar
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(member.avatarColor),
                contentAlignment = Alignment.Center
            ) {
                // Determinar color de texto basado en la luminancia del fondo
                val luminance = (0.299f * member.avatarColor.red + 0.587f * member.avatarColor.green + 0.114f * member.avatarColor.blue)
                val textColor = if (luminance > 0.5f) Color.Black else Color.White

                Text(
                    text = member.userIndex.userName.take(2).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
            }

            Text(
                text = member.userIndex.userName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )

            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(20.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Remove member",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// Preview
@Preview(
    name = "New Team Screen",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun NewTeamPreview() {
    MidnightArchitectTheme {
        val mockUserIndex = listOf(
            UserIndex("1", "Alex Rivera"),
            UserIndex("2", "Sofia Chen"),
            UserIndex("3", "Marcus Thorne"),
            UserIndex("4", "Emma Wilson")
        )

        NewTeam(
            issuer = "current_user",
            paddingValues = PaddingValues(0.dp),
            userIndex = mockUserIndex,
            onCreateTeam = { _, _, _ -> }
        )
    }
}