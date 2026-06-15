package com.mypackage.uei_app.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseException
import com.mypackage.uei_app.data.models.SharedTask
import com.mypackage.uei_app.data.models.Team
import com.mypackage.uei_app.data.models.UserIndex
import com.mypackage.uei_app.data.models.dtos.SharedTaskDto
import com.mypackage.uei_app.data.repositories.TaskRepository
import com.mypackage.uei_app.data.repositories.TeamRepository
import com.mypackage.uei_app.UEIApplication
import com.mypackage.uei_app.data.models.EventType
import com.mypackage.uei_app.data.models.Invitation
import com.mypackage.uei_app.data.models.SharedTaskStatus
import com.mypackage.uei_app.data.models.TeamInfo
import com.mypackage.uei_app.data.models.dtos.InvitationDto
import com.mypackage.uei_app.data.models.toDto
import com.mypackage.uei_app.data.repositories.EventRepository
import com.mypackage.uei_app.data.repositories.InvitationRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/*
* Esta clase está encargada de:
* Exponer el estado del equipo seleccionado actual
* Exponer el estado de las tareas compartidas de aquel equipo
* */

class TeamViewModel (
    private val teamRepository: TeamRepository,
    private val taskRepository: TaskRepository,
    private val invitationRepository: InvitationRepository,
    private val eventRepository: EventRepository
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val team : StateFlow<TeamUIState> = teamRepository
        .observeCurrentTeam()
        .flatMapLatest { team ->
            if(team.sharedTasks.isEmpty()){
                flowOf(TeamUIState.TeamWithNoTasks(team))
            }else{
                flowOf(TeamUIState.TeamWithTasks(team))
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = TeamUIState.NoTeamSelected
        )

    fun onSelectTeam(teamId: String){
        viewModelScope.launch {
            try{
                teamRepository.selectTeamToObserve(teamId)
            }catch ( e : FirebaseException ){
                println("Firebase error at TeamViewModel - onSelectTeam: ${e.message}")
            }catch (e : CancellationException){
                throw e
            }catch ( e : Exception){
                println("Unexpected error at TeamViewModel - onSelectTeam: ${e.message}")
            }

        }
    }

    fun onCreateNewSharedTask(teamId: String, task: SharedTaskDto.SharedTaskMetadata){
        viewModelScope.launch {
            try{
                taskRepository.createSharedTask(teamId,task)
                eventRepository.publishEventToUser(
                    task.issuedTo.userId,
                    EventType.NEW_TASK_PUBLISHED,
                    task.issuedBy.userId,
                    task.issuedBy.extra
                )
            }catch ( e : FirebaseException ){
                println("Firebase error at TeamViewModel - onCreateNewSharedTask: ${e.message}")
            }catch (e : CancellationException){
                throw e
            }catch ( e : Exception){
                println("Unexpected error at TeamViewModel - onCreateNewSharedTask: ${e.message}")
            }
        }
    }

    fun onCreateTeam( issuer: UserIndex, members: List<UserIndex>, name: String ) {
        viewModelScope.launch {
            try {
                //Primero crea el equipo
                val teamId = teamRepository.createTeam(
                    issuer.userId, issuer.userName, name
                )
                //Luego invita a los elegidos como miembros
                members.forEach { member ->
                    teamRepository.addMemberToTeam(
                        teamId = teamId,
                        teamName = name,
                        userId = member.userId,
                        userName = member.userName
                    )
                }

            } catch (e: FirebaseException) {
                println("Firebase error at TeamViewModel - createTeam: ${e.message}")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Unexpected error at TeamViewModel - createTeam: ${e.message}")
            }
        }
    }


    fun checkForExpiredTasks( currentTime : Long ){
        when(val currentState = team.value) {
            TeamUIState.NoTeamSelected -> {}
            is TeamUIState.TeamWithNoTasks -> {}
            is TeamUIState.TeamWithTasks -> {
                extendedCheckForExpiredTasks(
                    currentState.team.info.teamId,
                    currentState.team.sharedTasks,
                    currentTime
                )
            }
        }
    }


    private fun extendedCheckForExpiredTasks(teamId:String, sharedTasks: List<SharedTask>, currentTime : Long ){
        viewModelScope.launch {
            sharedTasks.forEach { task ->
                if (task.sharedTaskStatus == SharedTaskStatus.PENDING && task.deadLine < currentTime && task.deadLine != 0L) {

                    taskRepository.updateStatusOfSharedTask(
                        teamId,
                        task.taskId,
                        SharedTaskStatus.OUT_OF_TIME
                    )

                }
            }
        }
    }

    fun onSendInvitation(fromUserIndex: UserIndex, toUserIndex: UserIndex, toTeam: TeamInfo ){
        viewModelScope.launch {
            try{
                teamRepository.addMemberToTeam(
                    teamId = toTeam.teamId,
                    teamName = toTeam.teamName,
                    userId = toUserIndex.userId,
                    userName = toUserIndex.userName
                )
            }catch (e: FirebaseException) {
                println("Firebase error at TeamViewModel - onAcceptInvitation: ${e.message}")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Unexpected error at TeamViewModel - onAcceptInvitation: ${e.message}")
            }

        }
    }

    fun onRemoveUser(team: Team, toRemoveId: String){
        viewModelScope.launch {
            try{
                teamRepository.removeMemberFromTeam(team,toRemoveId)
            }catch (e: FirebaseException) {
                println("Firebase error at TeamViewModel - onAcceptInvitation: ${e.message}")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Unexpected error at TeamViewModel - onAcceptInvitation: ${e.message}")
            }
        }
    }

    fun onMakeDoneRequestOfSharedTask(teamId: String, sharedTask: SharedTask){
        viewModelScope.launch {
            try{
                taskRepository.updateStatusOfSharedTask(
                    teamId,
                    sharedTask.taskId,
                    SharedTaskStatus.PENDING_CONFIRMATION
                )
                eventRepository.publishEventToUser(sharedTask.issuedBy.userId, EventType.NEW_APPROVE_REQUEST_OF_SHARED_TASK,sharedTask.taskId,sharedTask.taskName)
            }catch (e: FirebaseException) {
                println("Firebase error at TeamViewModel - onDoneRequestOfSharedTask: ${e.message}")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Unexpected error at TeamViewModel - onDoneRequestOfSharedTask: ${e.message}")
            }

        }
    }

    fun onApproveDoneRequestOfSharedTask(teamId: String, userId: String, sharedTask: SharedTask){
        if(userId != sharedTask.issuedBy.userId || sharedTask.sharedTaskStatus != SharedTaskStatus.PENDING_CONFIRMATION) return
        viewModelScope.launch {
            try{
                taskRepository.updateStatusOfSharedTask(teamId,sharedTask.taskId, SharedTaskStatus.DONE)
            }catch (e: FirebaseException) {
                println("Firebase error at TeamViewModel - onApproveRequestOfSharedTask: ${e.message}")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Unexpected error at TeamViewModel - onApproveRequestOfSharedTask: ${e.message}")
            }
        }
    }

    fun onRejectDoneRequestOfSharedTask(teamId: String, userId: String, sharedTask: SharedTask, reason: String){
        if(userId != sharedTask.issuedBy.userId || sharedTask.sharedTaskStatus != SharedTaskStatus.PENDING_CONFIRMATION) return
        viewModelScope.launch {
            try{
                taskRepository.updateStatusOfSharedTask(teamId,sharedTask.taskId, SharedTaskStatus.REJECTED_CONFIRMATION,reason)
            }catch (e: FirebaseException) {
                println("Firebase error at TeamViewModel - onApproveRequestOfSharedTask: ${e.message}")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Unexpected error at TeamViewModel - onApproveRequestOfSharedTask: ${e.message}")
            }
        }
    }

    fun deleteTeam(team : Team){
        viewModelScope.launch {
            try{
                teamRepository.deleteTeam(team)
            }catch (e: FirebaseException) {
                println("Firebase error at TeamViewModel - onApproveRequestOfSharedTask: ${e.message}")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Unexpected error at TeamViewModel - onApproveRequestOfSharedTask: ${e.message}")
            }
        }
    }


}

class TeamViewModelFactory(
    private val activity: UEIApplication
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return TeamViewModel(activity.teamRepository,activity.taskRepository,activity.invitationRepository,activity.eventRepository) as T
    }
}

sealed class TeamUIState{
    object NoTeamSelected : TeamUIState()
    data class TeamWithTasks( val team: Team) : TeamUIState()
    data class TeamWithNoTasks(val team : Team) : TeamUIState()
}