package com.mypackage.uei_app.data.repositories

import com.mypackage.uei_app.data.models.Invitation
import com.mypackage.uei_app.data.models.PersonalTaskStatus
import com.mypackage.uei_app.data.models.SharedTaskStatus
import com.mypackage.uei_app.data.models.Team
import com.mypackage.uei_app.data.models.TeamInfo
import com.mypackage.uei_app.data.models.User
import com.mypackage.uei_app.data.models.UserIndex
import com.mypackage.uei_app.data.models.dtos.InvitationDto
import com.mypackage.uei_app.data.models.dtos.PersonalTaskDto
import com.mypackage.uei_app.data.models.dtos.SharedTaskDto
import kotlinx.coroutines.flow.Flow

interface IUserRepository {
    suspend fun createUser(userId: String, username: String)
    fun observeUser(userId: String): Flow<User?>
    fun observeUserIndex(): Flow<List<UserIndex>>
}

interface IInvitationRepository{
    fun observeInvitationsOfUser(userId:String): Flow<List<Invitation>>
    suspend fun sendInvitationTo( metadata : InvitationDto.InvitationMetadata )
    suspend fun declineInvitation( invitation : Invitation )
    suspend fun acceptInvitation( invitation : Invitation )
}

interface ITeamRepository{
    suspend fun createTeam(userId : String, userName : String, teamName : String) : String
    fun observeCurrentTeam() : Flow<Team>
    fun selectTeamToObserve(teamId:String)
    suspend fun deleteTeam(team: Team)
    suspend fun removeMemberFromTeam(team : Team, userId: String)
    suspend fun addMemberToTeam(teamId:String, teamName:String, userId : String, userName : String)
}

interface ITaskRepository{
    suspend fun createPersonalTask( userId:String, task: PersonalTaskDto.PersonalTaskMetadata )
    suspend fun createSharedTask( teamId: String, task: SharedTaskDto.SharedTaskMetadata  )
    suspend fun updateStatusOfPersonalTask( userId: String, taskId: String, stat: PersonalTaskStatus )
    suspend fun updateStatusOfSharedTask( teamId: String, taskId: String, stat: SharedTaskStatus,denialReason: String = "" )
    suspend fun deletePersonalTask( userId:String, taskId:String )
    suspend fun deleteSharedTask( teamId: String, taskId: String )

}