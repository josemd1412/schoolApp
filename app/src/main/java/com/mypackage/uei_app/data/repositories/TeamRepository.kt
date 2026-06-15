package com.mypackage.uei_app.data.repositories

import androidx.compose.runtime.mutableStateOf
import com.google.firebase.FirebaseException
import com.mypackage.uei_app.data.datasource.FirebaseSharedTaskDataSource
import com.mypackage.uei_app.data.datasource.FirebaseTeamDataSource
import com.mypackage.uei_app.data.datasource.FirebaseUserDataSource
import com.mypackage.uei_app.data.models.Team
import com.mypackage.uei_app.data.models.dtos.TeamDto
import com.mypackage.uei_app.data.models.dtos.UserProfileDto
import com.mypackage.uei_app.data.models.dtos.toDomain
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest

class TeamRepository (
    private val teamDataSource : FirebaseTeamDataSource,
    private val userDataSource: FirebaseUserDataSource,
    private val sharedTaskDataSource: FirebaseSharedTaskDataSource,
) : ITeamRepository  {

    private val _selectedTeam: MutableStateFlow<String?> = MutableStateFlow(null)

    override suspend fun createTeam(userId : String, userName : String, teamName : String): String {
        val teamId = teamDataSource.createTeam(
            TeamDto.TeamMetadata(
                userId,
                teamName,
                mapOf(userId to userName)
            )
        )
        try{
            userDataSource.registerTeam(
                userId = userId,
                teamId = teamId,
                teamData = UserProfileDto.Team(
                    teamName = teamName,
                    owner = true
                )
            )
        }catch (e : FirebaseException){
            //Si ocurre un error, entonces elimina el equipo creado
            teamDataSource.deleteTeam(teamId)
            throw e
        }
        return teamId
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeCurrentTeam(): Flow<Team> =
        _selectedTeam
            .filterNotNull()
            .flatMapLatest { teamId ->
                combine(
                    teamDataSource.observeTeam(teamId = teamId),
                    sharedTaskDataSource.observeSharedTasksOfTeam(teamId = teamId)
                ){ team, taskList ->
                    Team(
                        info = team.toDomain(),
                        sharedTasks = taskList.map { it.toDomain() }
                    )
                }
            }

    override fun selectTeamToObserve(teamId: String) {
        _selectedTeam.value = teamId
    }

    override suspend fun deleteTeam(team: Team) {
        //Primero elimina cada usuario que tenga este equipo registrado en su índice personal
        team.info.users.filter{ user -> user.userId != team.info.owner }.forEach { user ->
            userDataSource.unregisterTeam(user.userId,team.info.teamId)
        }
        //Luego elimina el equipo
        teamDataSource.deleteTeam(team.info.teamId)
        userDataSource.unregisterTeam(team.info.owner,team.info.teamId)
    }

    override suspend fun removeMemberFromTeam(
        team: Team,
        userId: String
    ) {
        //Elimina la entrada al equipo que el usuario posee en su perfil
        userDataSource.unregisterTeam(userId,team.info.teamId)
        //Y también quítalo de la lista de equipos del equipo
        teamDataSource.removeMemberFromTeam(team.info.teamId,userId)
    }

    override suspend fun addMemberToTeam(teamId:String, teamName:String, userId: String, userName : String) {
        userDataSource.registerTeam(userId,teamId, UserProfileDto.Team(
            teamName = teamName,
            owner = false
        ))

        teamDataSource.addMemberToTeam(
            teamId = teamId,
            userId = userId,
            userName = userName
        )

    }


}