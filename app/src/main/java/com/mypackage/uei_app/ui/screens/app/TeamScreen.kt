package com.mypackage.uei_app.ui.screens.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mypackage.uei_app.data.models.User
import com.mypackage.uei_app.data.models.UserProfile
import com.mypackage.uei_app.ui.components.midnight.*
import com.mypackage.uei_app.ui.theme.stitch.*
import com.mypackage.uei_app.ui.viewmodels.UserUIState
import kotlinx.serialization.Serializable

@Serializable
object TeamScreen

@Composable
fun Teams(
    paddingValues: PaddingValues,
    userState: UserUIState,
    onTeamClick: (userId:String, team: UserProfile.Team) -> Unit,
    onNewTeamClick: (userId: String) -> Unit
) {
    var currentUser: String? = null
    var userTeamList: List<UserProfile.Team> = emptyList()

    when (userState) {
        UserUIState.UserNotFound -> {
            Splash(modifier = Modifier.padding(paddingValues))
            return
        }
        is UserUIState.NoTeams -> {
            currentUser = userState.user.profile.userId
            userTeamList = userState.user.profile.teams
        }
        is UserUIState.HasTeams -> {
            currentUser = userState.user.profile.userId
            userTeamList = userState.user.profile.teams
        }
    }

    val userTeams = userTeamList.filter { it.owner }
    val otherTeams = userTeamList.filter { !it.owner }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(paddingValues)
    ) {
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
                        verticalArrangement = Arrangement.spacedBy(MaterialTheme.midnightSpacing.space2)
                    ) {
                        Text(
                            text = "Collaborative Squads",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                // Tus equipos (Owner)
                if (userTeams.isNotEmpty()) {
                    item {
                        MidnightSectionHeader(
                            title = "Tus equipos",
                            badge = userTeams.size.toString().padStart(2, '0')
                        )
                    }

                    items(userTeams) { team ->
                        MidnightCard(
                            onClick = { onTeamClick(currentUser,team) },
                            backgroundColor = MaterialTheme.colorScheme.surfaceContainer,
                            elevation = 4.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MidnightAvatar(
                                        initials = team.teamName.take(2).uppercase(),
                                        color = MidnightColors.AvatarColors.fromString(team.teamName),
                                        size = 56.dp
                                    )

                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = team.teamName,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                MidnightBadge(
                                    text = "OWNER",
                                    type = BadgeType.NEW
                                )
                            }
                        }
                    }
                }

                // Equipos a los que perteneces (Member)
                if (otherTeams.isNotEmpty()) {
                    item {
                        MidnightSectionHeader(
                            title = "Equipos a los que perteneces",
                            badge = otherTeams.size.toString().padStart(2, '0')
                        )
                    }

                    items(otherTeams) { team ->
                        MidnightCard(
                            onClick = { onTeamClick(currentUser,team) },
                            backgroundColor = MaterialTheme.colorScheme.surfaceContainer,
                            elevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MidnightAvatar(
                                        initials = team.teamName.take(2).uppercase(),
                                        color = MidnightColors.AvatarColors.fromString(team.teamName),
                                        size = 56.dp
                                    )

                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = team.teamName,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                MidnightBadge(
                                    text = "MEMBER",
                                    type = BadgeType.PENDING
                                )
                            }
                        }
                    }
                }

                // Empty state cuando no hay equipos
                if (userTeams.isEmpty() && otherTeams.isEmpty()) {
                    item {
                        MidnightCard(
                            onClick = { currentUser?.let { onNewTeamClick(it) } },
                            backgroundColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            elevation = 0.dp
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(MaterialTheme.midnightSpacing.space4)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Group,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                    modifier = Modifier.size(64.dp)
                                )

                                Text(
                                    text = "Launch New Squad",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "Aún no tienes equipos. Crea tu primer equipo para colaborar con otros.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = MaterialTheme.midnightSpacing.space4)
                                )

                            }
                        }
                    }
                }

                // Bottom spacing for FAB
                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        FloatingActionButton(
            onClick = {
                onNewTeamClick(currentUser)
            },
            containerColor = MaterialTheme.colorScheme.primary,
            shape = RoundedCornerShape(MaterialTheme.midnightRadius.xl),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 100.dp, end = 20.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Nuevo equipo",
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }
    }

}

// Preview con equipos (Owner y Member)
@Preview(
    name = "Teams - Con Equipos",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun TeamsWithDataPreview() {
    MidnightArchitectTheme {
        val mockTeams = listOf(
            UserProfile.Team(
                teamId = "1",
                teamName = "Desarrollo Frontend",
                owner = true
            ),
            UserProfile.Team(
                teamId = "2",
                teamName = "Backend Team",
                owner = true
            ),
            UserProfile.Team(
                teamId = "3",
                teamName = "Design System",
                owner = false
            ),
            UserProfile.Team(
                teamId = "4",
                teamName = "QA & Testing",
                owner = false
            )
        )

        val mockUser = User(
            profile = UserProfile(
                userId = "123",
                username = "Jose MD",
                teams = mockTeams
            ),
            personalTasks = emptyList()
        )

        Teams(
            paddingValues = PaddingValues(0.dp),
            userState = UserUIState.HasTeams(user = mockUser),
            onTeamClick = {p0,p1->},
            onNewTeamClick = {}
        )
    }
}

// Preview sin equipos (Empty State)
@Preview(
    name = "Teams - Sin Equipos",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun TeamsEmptyPreview() {
    MidnightArchitectTheme {
        val mockUser = User(
            profile = UserProfile(
                userId = "123",
                username = "Jose MD",
                teams = emptyList()
            ),
            personalTasks = emptyList()
        )

        Teams(
            paddingValues = PaddingValues(0.dp),
            userState = UserUIState.NoTeams(user = mockUser),
            onTeamClick = {p0,p1->},
            onNewTeamClick = {}
        )
    }
}

// Preview solo Owner teams
@Preview(
    name = "Teams - Solo Owner",
    showBackground = true
)
@Composable
fun TeamsOwnerOnlyPreview() {
    MidnightArchitectTheme {
        val mockTeams = listOf(
            UserProfile.Team(
                teamId = "1",
                teamName = "Mi Equipo Principal",
                owner = true
            ),
            UserProfile.Team(
                teamId = "2",
                teamName = "Proyecto Especial",
                owner = true
            )
        )

        val mockUser = User(
            profile = UserProfile(
                userId = "123",
                username = "Jose MD",
                teams = mockTeams
            ),
            personalTasks = emptyList()
        )

        Teams(
            paddingValues = PaddingValues(0.dp),
            userState = UserUIState.HasTeams(user = mockUser),
            onTeamClick = {p0,p1 ->},
            onNewTeamClick = {}
        )
    }
}

