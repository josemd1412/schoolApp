package com.mypackage.uei_app.data.datasource

import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import com.google.firebase.database.getValue
import com.mypackage.uei_app.data.models.dtos.TeamDto
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class FirebaseTeamDataSource(
    private val teamRootRef : DatabaseReference = Firebase.database.reference.child("users").child("teams")
) {

    fun observeTeam(teamId: String) : Flow<TeamDto> =
        callbackFlow {
            val teamRef = teamRootRef.child(teamId)
            val listener = object : ValueEventListener{
                override fun onDataChange(p0: DataSnapshot) {
                    p0.getValue<TeamDto.TeamMetadata>()?.let{ metadata ->
                        trySend(
                            TeamDto(
                                teamId = teamId,
                                extra = metadata
                            )
                        )
                    }
                }

                override fun onCancelled(p0: DatabaseError) {
                    close(p0.toException())
                }
            }

            teamRef.addValueEventListener(listener)
            awaitClose { teamRef.removeEventListener(listener) }
        }

    //Crea un nuevo equipo en /users/teams y devuelve el 'id' del equipo creado
    suspend fun createTeam(teamMetadata: TeamDto.TeamMetadata) : String =
        suspendCancellableCoroutine { continuation ->
            val newTeamRef = teamRootRef.push()
            val key = newTeamRef.key!!
            newTeamRef.setValue(teamMetadata)
                .addOnSuccessListener {
                    continuation.resume(key)
                }
                .addOnFailureListener { exception ->
                    continuation.resumeWithException(exception)
                }
            continuation.invokeOnCancellation {  } //Nada que hacer aqui
        }

    //Elimina un equipo en /users/teams
    suspend fun deleteTeam(teamId : String) : Unit =
        suspendCancellableCoroutine { continuation ->
            val teamRef = teamRootRef.child(teamId)
            teamRef.removeValue()
                .addOnSuccessListener { continuation.resume(Unit) }
                .addOnFailureListener { exception -> continuation.resumeWithException(exception) }
            continuation.invokeOnCancellation { }
        }

    suspend fun addMemberToTeam(teamId: String, userId:String, userName: String) =
        suspendCancellableCoroutine { continuation ->
            val teamRef = teamRootRef.child(teamId).child("users")
            teamRef.child(userId).setValue(userName)
                .addOnSuccessListener {
                    continuation.resume(Unit)
                }
                .addOnFailureListener { exception -> continuation.resumeWithException(exception) }
            continuation.invokeOnCancellation {  }
        }

    suspend fun removeMemberFromTeam(teamId: String, userId: String,) =
        suspendCancellableCoroutine { continuation ->
            val ref = teamRootRef.child(teamId).child("users").child(userId)
            ref.removeValue()
                .addOnSuccessListener {
                    continuation.resume(Unit)
                }
                .addOnFailureListener { exception ->
                    continuation.resumeWithException(exception)
                }
            continuation.invokeOnCancellation {  }
        }



}