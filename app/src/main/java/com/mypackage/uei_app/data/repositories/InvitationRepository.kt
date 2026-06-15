package com.mypackage.uei_app.data.repositories

import com.google.firebase.FirebaseException
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseException
import com.mypackage.uei_app.data.datasource.FirebaseInvitationDataSource
import com.mypackage.uei_app.data.datasource.FirebaseTeamDataSource
import com.mypackage.uei_app.data.datasource.FirebaseUserDataSource
import com.mypackage.uei_app.data.models.Invitation
import com.mypackage.uei_app.data.models.dtos.InvitationDto
import com.mypackage.uei_app.data.models.dtos.UserProfileDto
import com.mypackage.uei_app.data.models.dtos.toDomain
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class InvitationRepository(
    private val invDataSource : FirebaseInvitationDataSource,
    private val teamDataSource : FirebaseTeamDataSource,
    private val userDataSource : FirebaseUserDataSource
)  : IInvitationRepository{
    override fun observeInvitationsOfUser(userId: String): Flow<List<Invitation>> =
        invDataSource.observeInvitations(userId).map { list ->
            list.map { inv ->
                inv.toDomain()
            }
        }

    override suspend fun sendInvitationTo(metadata: InvitationDto.InvitationMetadata) =
        invDataSource.sendInvitationTo(metadata)

    override suspend fun declineInvitation( invitation: Invitation) =
        invDataSource.deleteInvitation( invitation.sentTo.userId, invitation.invId)

    override suspend fun acceptInvitation(invitation: Invitation) {
        //Para aceptar una invitación, primero debemos registrar al usuario en el índice de miembros
        //en el objeto de equipo
        teamDataSource.addMemberToTeam(invitation.toTeamId,invitation.sentTo.userId,invitation.sentTo.userName)
        try{
            //Luego, registrarlo en su propio perfil
            userDataSource.registerTeam(invitation.sentTo.userId,invitation.toTeamId, UserProfileDto.Team(
                invitation.toTeamName,false
            ))
            invDataSource.deleteInvitation(invitation.sentTo.userId,invitation.invId)
        }catch (e : CancellationException){
            throw e
        }catch (e : DatabaseException){
            teamDataSource.removeMemberFromTeam(teamId = invitation.toTeamId, userId = invitation.sentTo.userId)
        }
    }
}