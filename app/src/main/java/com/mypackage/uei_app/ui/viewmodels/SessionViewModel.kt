package com.mypackage.uei_app.ui.viewmodels


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseException
import com.mypackage.uei_app.MainActivity
import com.mypackage.uei_app.data.models.AuthUser
import com.mypackage.uei_app.data.repositories.UserRepository
import com.mypackage.uei_app.data.service.SessionService
import com.mypackage.uei_app.UEIApplication
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SessionViewModel(
    private val sessionService: SessionService,
    private val userRepository: UserRepository
) : ViewModel(){


    val sessionState : StateFlow<SessionStatus> = sessionService
        .observeCurrentUser()
        .map { user ->
            if( user == null){
                SessionStatus.Unauthenticated
            }else{
                if(user.uid != null){
                    if(user.hasProfile) SessionStatus.Authenticated(user.uid) else SessionStatus.NoProfileFound(user.uid)
                }else{
                    if(user.hasEmailStored) SessionStatus.Waiting else SessionStatus.DifferentDevice
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = SessionStatus.Waiting
        )

    fun onSendEmail( email : String ){
        viewModelScope.launch {
            try{
                sessionService.sendEmailTo(email)
            }catch ( e : FirebaseException ){
                println("Firebase error at SessionViewModel - onSignIn: ${e.message}")
            }catch (e : CancellationException){
                throw e
            }catch ( e : Exception){
                println("Unexpected error at SessionViewModel - onSignIn: ${e.message}")
            }
        }

    }

    fun onSaveLink(link : String) = sessionService.saveLink(link)

    fun onSignIn(){
        viewModelScope.launch {
            try{
                sessionService.signIn()
            }catch ( e : FirebaseException ){
                println("Firebase error at SessionViewModel - onSignIn: ${e.message}")
            }catch (e : CancellationException){
                throw e
            }catch ( e : Exception){
                println("Unexpected error at SessionViewModel - onSignIn: ${e.message}")
            }
        }
    }

    fun onSignIn(email : String){
        viewModelScope.launch {
            try{
                sessionService.signIn(email)
            }catch ( e : FirebaseException ){
                println("Firebase error at SessionViewModel - onSignIn: ${e.message}")
            }catch (e : CancellationException){
                throw e
            }catch ( e : Exception){
                println("Unexpected error at SessionViewModel - onSignIn: ${e.message}")
            }
        }
    }

    fun onSignInWithGoogle(idToken: String){
        viewModelScope.launch {
            try{
                sessionService.signInWithGoogle(idToken)
            }catch ( e : FirebaseException ){
                println("Firebase error at SessionViewModel - onSignInWithGoogle: ${e.message}")
            }catch (e : CancellationException){
                throw e
            }catch ( e : Exception){
                println("Unexpected error at SessionViewModel - onSignInWithGoogle: ${e.message}")
            }
        }
    }

    fun onSignOut(){
        viewModelScope.launch {
            sessionService.signOut()
        }
    }

    fun onCreateNewProfile(userId: String, username:String){
        viewModelScope.launch {
            try{
                sessionService.createUserProfile(userId,username)
            }catch ( e : FirebaseException ){
                println("Firebase error at SessionViewModel - onCreateNewProfile: ${e.message}")
            }catch (e : CancellationException){
                throw e
            }catch ( e : Exception){
                println("Unexpected error at SessionViewModel - onCreateNewProfile: ${e.message}")
            }
        }
    }


}

sealed class SessionStatus{
    data class Authenticated( val userUid : String) : SessionStatus()
    data class NoProfileFound( val userUid : String) : SessionStatus()
    object Unauthenticated : SessionStatus()
    object DifferentDevice : SessionStatus()
    object Waiting : SessionStatus()
}

class SessionViewModelFactory(
    private val activity : UEIApplication
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SessionViewModel(activity.sessionService,activity.userRepository) as T
    }
}