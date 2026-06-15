package com.mypackage.uei_app.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseException
import com.mypackage.uei_app.data.models.PersonalTask
import com.mypackage.uei_app.data.models.PersonalTaskStatus
import com.mypackage.uei_app.data.models.User
import com.mypackage.uei_app.data.models.UserIndex
import com.mypackage.uei_app.data.models.dtos.PersonalTaskDto
import com.mypackage.uei_app.data.repositories.TaskRepository
import com.mypackage.uei_app.data.repositories.UserRepository
import com.mypackage.uei_app.UEIApplication
import com.mypackage.uei_app.data.models.Invitation
import com.mypackage.uei_app.data.models.dtos.InvitationDto
import com.mypackage.uei_app.data.models.dtos.UserIndexDto
import com.mypackage.uei_app.data.repositories.InvitationRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.collections.emptyList

class UserViewModel (
    private val userId: String,
    private val userRepository: UserRepository,
    private val taskRepository: TaskRepository,
    private val invitationRepository: InvitationRepository
) : ViewModel() {

    //TODO(Corregir esto)
    val user : StateFlow<UserUIState> = userRepository
        .observeUser(userId)
        .filterNotNull()
        .map { user ->
            if(user.profile.teams.isEmpty()){
                UserUIState.NoTeams(user)
            }else{
                UserUIState.HasTeams(user)
            }
        }
        .stateIn(
            scope = viewModelScope,
            initialValue = UserUIState.UserNotFound,
            started = SharingStarted.WhileSubscribed(5000)
        )

    val userIndex : StateFlow<List<UserIndex>> = userRepository
        .observeUserIndex()
        .stateIn(
            scope = viewModelScope,
            initialValue = emptyList<UserIndex>(),
            started = SharingStarted.WhileSubscribed(5000)
        )

    val userInvitations: StateFlow<List<Invitation>> = invitationRepository
        .observeInvitationsOfUser(userId)
        .stateIn(
            scope = viewModelScope,
            initialValue = emptyList<Invitation>(),
            started = SharingStarted.WhileSubscribed(5000)
        )

    fun onPersonalTaskChecked(taskId: String){
        viewModelScope.launch {
            try{
                println("Updating field...")
                taskRepository.updateStatusOfPersonalTask(
                    userId = userId,
                    taskId = taskId,
                    stat = PersonalTaskStatus.DONE
                )
            }catch ( e : FirebaseException ){
                println("Firebase error at UserViewModel - onPersonalTaskChecked: ${e.message}")
            }catch (e : CancellationException){
                throw e
            }catch ( e : Exception){
                println("Unexpected error at UserViewModel - onPersonalTaskChecked: ${e.message}")
            }
        }
    }

    fun onCreateNewPersonalTask( data: PersonalTaskDto.PersonalTaskMetadata ){
        viewModelScope.launch {
            try{
                taskRepository.createPersonalTask(
                    userId = userId,
                    task = data
                )
            }catch ( e : FirebaseException ){
                println("Firebase error at UserViewModel - onCreateNewPersonalTask: ${e.message}")
            }catch (e : CancellationException){
                throw e
            }catch ( e : Exception){
                println("Unexpected error at UserViewModel - onCreateNewPersonalTask: ${e.message}")
            }
        }
    }

    fun checkForExpiredTasks( currentTime : Long ){
        when(val currentState = user.value){
            is UserUIState.HasTeams -> checkForExpiredTasks(currentState.user.profile.userId, currentState.user.personalTasks, currentTime)
            is UserUIState.NoTeams -> checkForExpiredTasks(currentState.user.profile.userId, currentState.user.personalTasks, currentTime)
            UserUIState.UserNotFound -> {}
        }
    }

    private fun checkForExpiredTasks(userId:String, personalTasks: List<PersonalTask>, currentTime : Long ) =
        personalTasks.map { task ->
            if(task.personalTaskStatus == PersonalTaskStatus.PENDING && task.deadLine < currentTime && task.deadLine != 0L){
                viewModelScope.launch {
                    taskRepository.updateStatusOfPersonalTask(userId,task.taskId, PersonalTaskStatus.OUT_OF_TIME)
                }
            }
        }

    fun onAcceptInvitation(invitation: Invitation) {
        viewModelScope.launch {
            try {
                invitationRepository.acceptInvitation(invitation)
            } catch (e: FirebaseException) {
                println("Firebase error at UserViewModel - onAcceptInvitation: ${e.message}")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Unexpected error at UserViewModel - onAcceptInvitation: ${e.message}")
            }
        }
    }

    fun onDeclineInvitation(invitation: Invitation) {
        viewModelScope.launch {
            try {
                invitationRepository.declineInvitation(invitation)
            } catch (e: FirebaseException) {
                println("Firebase error at UserViewModel - onDeclineInvitation: ${e.message}")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Unexpected error at UserViewModel - onDeclineInvitation: ${e.message}")
            }
        }
    }

}

sealed class UserUIState{
    object UserNotFound : UserUIState()
    data class NoTeams(val user : User) : UserUIState()
    data class HasTeams(val user : User) : UserUIState()
}

class UserViewModelFactory(
    private val activity : UEIApplication,
    private val userId : String
) : ViewModelProvider.Factory{
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return UserViewModel(userId,activity.userRepository,activity.taskRepository, activity.invitationRepository) as T
    }
}