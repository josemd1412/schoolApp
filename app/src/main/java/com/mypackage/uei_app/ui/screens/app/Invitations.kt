package com.mypackage.uei_app.ui.screens.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mypackage.uei_app.data.models.Invitation
import com.mypackage.uei_app.data.models.InvitationStatus
import com.mypackage.uei_app.data.models.UserIndex
import com.mypackage.uei_app.ui.components.AppDefaultDisplaySection
import com.mypackage.uei_app.ui.components.EmptyCard
import com.mypackage.uei_app.ui.components.InvitationDashboard
import com.mypackage.uei_app.ui.theme.UEIAppTheme
import com.mypackage.uei_app.ui.theme.appSpacing
import com.mypackage.uei_app.ui.viewmodels.UserUIState
import kotlinx.serialization.Serializable

@Serializable
object InvitationsScreen

@Composable
fun Invitations(
    paddingValues: PaddingValues,
    invitationList : List<Invitation>,
    onAcceptInvitation: (Invitation) -> Unit,
    onDeclineInvitation : (Invitation) -> Unit
){
    println(invitationList)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentAlignment = Alignment.Center
    ){
        AppDefaultDisplaySection(
            title = "Invitaciones recibidas",
            innerPadding = MaterialTheme.appSpacing.md,
            extPadding = 0.dp,
            titleContentPadding = MaterialTheme.appSpacing.sm,
            height = 0.8f,
            width = 0.9f
        ) {
            if(invitationList.isEmpty()){
                EmptyCard() {
                    Text("No hay invitaciones")
                }
            }else{
                InvitationDashboard(
                    modifier = Modifier.fillMaxSize().padding(MaterialTheme.appSpacing.sm),
                    invitations = invitationList,
                    onAcceptClick = onAcceptInvitation ,
                    onDeclineClick = onDeclineInvitation
                )
            }
        }
    }
}

// ────────────────────────────────────────────────────────────
// PREVIEWS
// ────────────────────────────────────────────────────────────

@Preview(
    name = "Invitations - With Data (Light)",
    showBackground = true,
    showSystemUi = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun InvitationsPreview_WithData_Light() {
    val mockInvitations = listOf(
        Invitation(
            invId = "inv1",
            toTeamId = "team1",
            toTeamName = "Proyecto Sistemas Operativos",
            sentTo = UserIndex(
                userId = "user1",
                userName = "Jose Martinez"
            ),
            sentFrom = UserIndex(
                userId = "user2",
                userName = "Maria Rodriguez"
            ),
            sentAt = System.currentTimeMillis() - 3600000, // 1 hora atrás
            status = InvitationStatus.PENDING
        ),
        Invitation(
            invId = "inv2",
            toTeamId = "team2",
            toTeamName = "Desarrollo Mobile UEI",
            sentTo = UserIndex(
                userId = "user1",
                userName = "Jose Martinez"
            ),
            sentFrom = UserIndex(
                userId = "user3",
                userName = "Carlos Sanchez"
            ),
            sentAt = System.currentTimeMillis() - 7200000, // 2 horas atrás
            status = InvitationStatus.PENDING
        ),
        Invitation(
            invId = "inv3",
            toTeamId = "team3",
            toTeamName = "Lab Base de Datos",
            sentTo = UserIndex(
                userId = "user1",
                userName = "Jose Martinez"
            ),
            sentFrom = UserIndex(
                userId = "user4",
                userName = "Ana Garcia"
            ),
            sentAt = System.currentTimeMillis() - 86400000, // 1 día atrás
            status = InvitationStatus.PENDING
        )
    )

    UEIAppTheme(darkTheme = false) {
        Invitations(
            paddingValues = PaddingValues(0.dp),
            invitationList = mockInvitations,
            onAcceptInvitation = { println("Accepted: ${it.toTeamName}") },
            onDeclineInvitation = { println("Declined: ${it.toTeamName}") }
        )
    }
}

@Preview(
    name = "Invitations - With Data (Dark)",
    showBackground = true,
    showSystemUi = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun InvitationsPreview_WithData_Dark() {
    val mockInvitations = listOf(
        Invitation(
            invId = "inv1",
            toTeamId = "team1",
            toTeamName = "Proyecto Sistemas Operativos",
            sentTo = UserIndex(
                userId = "user1",
                userName = "Jose Martinez"
            ),
            sentFrom = UserIndex(
                userId = "user2",
                userName = "Maria Rodriguez"
            ),
            sentAt = System.currentTimeMillis() - 3600000,
            status = InvitationStatus.PENDING
        ),
        Invitation(
            invId = "inv2",
            toTeamId = "team2",
            toTeamName = "Desarrollo Mobile UEI",
            sentTo = UserIndex(
                userId = "user1",
                userName = "Jose Martinez"
            ),
            sentFrom = UserIndex(
                userId = "user3",
                userName = "Carlos Sanchez"
            ),
            sentAt = System.currentTimeMillis() - 7200000,
            status = InvitationStatus.PENDING
        ),
        Invitation(
            invId = "inv3",
            toTeamId = "team3",
            toTeamName = "Lab Base de Datos",
            sentTo = UserIndex(
                userId = "user1",
                userName = "Jose Martinez"
            ),
            sentFrom = UserIndex(
                userId = "user4",
                userName = "Ana Garcia"
            ),
            sentAt = System.currentTimeMillis() - 86400000,
            status = InvitationStatus.PENDING
        )
    )

    UEIAppTheme(darkTheme = true) {
        Invitations(
            paddingValues = PaddingValues(0.dp),
            invitationList = mockInvitations,
            onAcceptInvitation = { println("Accepted: ${it.toTeamName}") },
            onDeclineInvitation = { println("Declined: ${it.toTeamName}") }
        )
    }
}

@Preview(
    name = "Invitations - Empty State (Light)",
    showBackground = true,
    showSystemUi = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun InvitationsPreview_Empty_Light() {
    UEIAppTheme(darkTheme = false) {
        Invitations(
            paddingValues = PaddingValues(0.dp),
            invitationList = emptyList(),
            onAcceptInvitation = {},
            onDeclineInvitation = {}
        )
    }
}

@Preview(
    name = "Invitations - Empty State (Dark)",
    showBackground = true,
    showSystemUi = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun InvitationsPreview_Empty_Dark() {
    UEIAppTheme(darkTheme = true) {
        Invitations(
            paddingValues = PaddingValues(0.dp),
            invitationList = emptyList(),
            onAcceptInvitation = {},
            onDeclineInvitation = {}
        )
    }
}

@Preview(
    name = "Invitations - Single Invitation",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun InvitationsPreview_Single() {
    val singleInvitation = listOf(
        Invitation(
            invId = "inv1",
            toTeamId = "team1",
            toTeamName = "Proyecto Final - Ingeniería de Software",
            sentTo = UserIndex(
                userId = "user1",
                userName = "Jose Martinez"
            ),
            sentFrom = UserIndex(
                userId = "user2",
                userName = "Maria Rodriguez"
            ),
            sentAt = System.currentTimeMillis() - 1800000, // 30 minutos atrás
            status = InvitationStatus.PENDING
        )
    )

    UEIAppTheme {
        Invitations(
            paddingValues = PaddingValues(16.dp),
            invitationList = singleInvitation,
            onAcceptInvitation = { println("Accepted: ${it.toTeamName}") },
            onDeclineInvitation = { println("Declined: ${it.toTeamName}") }
        )
    }
}

@Preview(
    name = "Invitations - Many Invitations (Scrollable)",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun InvitationsPreview_ManyInvitations() {
    val manyInvitations = List(8) { index ->
        Invitation(
            invId = "inv$index",
            toTeamId = "team$index",
            toTeamName = when (index % 5) {
                0 -> "Proyecto Sistemas Operativos"
                1 -> "Desarrollo Mobile"
                2 -> "Base de Datos Avanzada"
                3 -> "Arquitectura de Software"
                else -> "Redes y Telecomunicaciones"
            },
            sentTo = UserIndex(
                userId = "user1",
                userName = "Jose Martinez"
            ),
            sentFrom = UserIndex(
                userId = "user${index + 2}",
                userName = when (index % 4) {
                    0 -> "Maria Rodriguez"
                    1 -> "Carlos Sanchez"
                    2 -> "Ana Garcia"
                    else -> "Luis Fernandez"
                }
            ),
            sentAt = System.currentTimeMillis() - (index * 3600000L), // Diferentes tiempos
            status = InvitationStatus.PENDING
        )
    }

    UEIAppTheme(darkTheme = true) {
        Invitations(
            paddingValues = PaddingValues(0.dp),
            invitationList = manyInvitations,
            onAcceptInvitation = { println("Accepted: ${it.toTeamName}") },
            onDeclineInvitation = { println("Declined: ${it.toTeamName}") }
        )
    }
}