package com.mypackage.uei_app.data.datasource;

import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import com.google.firebase.database.getValue
import com.mypackage.uei_app.data.models.dtos.EventDto
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class FirebaseEventDataSource(
    private val eventRootRef : DatabaseReference = Firebase.database.reference.child("users").child("events")
) {


    fun observeEventsOfUser(userId: String) : Flow<List<EventDto>> = callbackFlow {
        val ref = eventRootRef.child(userId)
        val listener  = object : ValueEventListener{
            override fun onDataChange(p0: DataSnapshot) {
                println("observeEventsTriggered ${userId}")
                val tempList = mutableListOf<EventDto>()
                p0.children.forEach { eventSnap ->
                    val key = eventSnap.key!!
                    eventSnap.getValue<EventDto.EventDtoMetadata>()?.let { metadata ->
                        tempList.add(EventDto(key,metadata))
                    }
                }
                trySend(tempList)
            }

            override fun onCancelled(p0: DatabaseError) {
                close(p0.toException())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }


    suspend fun publishNewEvent(toUserId: String, metadata: EventDto.EventDtoMetadata) =
        suspendCancellableCoroutine { continuation ->
            val ref = eventRootRef.child(toUserId).push()
            ref.setValue(metadata)
                .addOnSuccessListener {
                    continuation.resume(Unit)
                }
                .addOnFailureListener { exception ->
                    continuation.resumeWithException(exception)
                }
            continuation.invokeOnCancellation {  }
        }

    suspend fun markEventNotified(userId : String, eventId : String) =
        suspendCancellableCoroutine { continuation ->
            val ref = eventRootRef.child(userId).child(eventId)
            ref.updateChildren(
                mapOf("notified" to true )
            )
                .addOnSuccessListener {
                    continuation.resume(Unit)
                }
                .addOnFailureListener { e ->
                    continuation.resumeWithException(e)
                }
            continuation.invokeOnCancellation {  }
        }

    suspend fun deleteEvent(userId: String, eventId: String) : Unit =
        suspendCancellableCoroutine { continuation ->
            val ref = eventRootRef.child(userId).child(eventId)
            ref.removeValue()
                .addOnSuccessListener { continuation.resume(Unit) }
                .addOnFailureListener { continuation.resumeWithException(it) }
            continuation.invokeOnCancellation {  }
        }

}
