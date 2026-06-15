package com.mypackage.uei_app.data.datasource

import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import com.google.firebase.database.getValue
import com.mypackage.uei_app.data.models.dtos.InvitationDto
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class FirebaseInvitationDataSource(
    private val ref : DatabaseReference = Firebase.database.reference.child("users").child("invitations")
) {

    fun observeInvitations(userId : String) : Flow<List<InvitationDto>> = callbackFlow {
        val userRef = ref.child(userId)
        val listener = object : ValueEventListener{
            override fun onDataChange(p0: DataSnapshot) {
                val invList : List<InvitationDto> = p0.children.mapNotNull { inv ->
                    inv.getValue<InvitationDto.InvitationMetadata>()?.let { metadata ->
                        InvitationDto(
                            inv.key!!,
                            extra = metadata
                        )
                    }
                }
                trySend(invList)
            }

            override fun onCancelled(p0: DatabaseError) {
                close(p0.toException())
            }
        }
        userRef.addValueEventListener(listener)
        awaitClose { userRef.removeEventListener(listener) }
    }

    suspend fun sendInvitationTo( metadata: InvitationDto.InvitationMetadata ) : Unit =
        suspendCancellableCoroutine { continuation ->
            val userId = metadata.sentTo.userId
            val userRef = ref.child(userId)
            userRef.child(metadata.toTeamId).setValue( metadata )
                .addOnSuccessListener { continuation.resume(Unit) }
                .addOnFailureListener { exception -> continuation.resumeWithException(exception) }
            continuation.invokeOnCancellation {  }
        }

    suspend fun deleteInvitation( userId:String, invId: String) : Unit =
        suspendCancellableCoroutine { continuation ->
            val userRef = ref.child(userId)
            userRef.child(invId).removeValue()
                .addOnSuccessListener {
                    continuation.resume(Unit)
                }
                .addOnFailureListener { exception ->
                    continuation.resumeWithException(exception)
                }
            continuation.invokeOnCancellation {  }
        }

}