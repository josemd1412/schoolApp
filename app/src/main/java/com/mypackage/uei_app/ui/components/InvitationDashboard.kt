package com.mypackage.uei_app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mypackage.uei_app.data.models.Invitation
import com.mypackage.uei_app.ui.theme.appSpacing

@Composable
fun InvitationDashboard(
    modifier: Modifier = Modifier,
    invitations: List<Invitation>,
    onAcceptClick : (Invitation) -> Unit,
    onDeclineClick: (Invitation) -> Unit
){
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(invitations){ item ->
           InvitationItem(
               invitation = item,
               onAcceptInvitation = onAcceptClick,
               onDeclineInvitation = onDeclineClick
           )
        }
    }
}

@Composable
fun InvitationItem(
    invitation : Invitation,
    onAcceptInvitation : (Invitation) -> Unit,
    onDeclineInvitation: (Invitation) -> Unit
){
    Card (
        modifier = Modifier
            .fillMaxWidth()
            .padding(MaterialTheme.appSpacing.md, MaterialTheme.appSpacing.xs),
        shape = MaterialTheme.shapes.small,
        colors = CardDefaults.cardColors(
            MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(MaterialTheme.appSpacing.cardBorderWidth, MaterialTheme.colorScheme.outline)
    ){
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.appSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ){
            Text(
                modifier = Modifier.weight(2f),
                text = "${invitation.sentFrom.userName} te ha invitado a su equipo ${invitation.toTeamName}"
            )
            Column(
                modifier = Modifier.weight(1.2f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ){
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {onAcceptInvitation(invitation)}
                ) {
                    Text(
                        text = "Aceptar",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {onDeclineInvitation(invitation)}
                ) {
                    Text(
                        text = "Rechazar",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}