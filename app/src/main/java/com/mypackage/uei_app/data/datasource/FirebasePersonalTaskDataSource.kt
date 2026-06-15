package com.mypackage.uei_app.data.datasource

import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import com.google.firebase.database.getValue
import com.mypackage.uei_app.data.models.PersonalTaskStatus
import com.mypackage.uei_app.data.models.dtos.PersonalTaskDto
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/*
* Provee abstracción de operaciones sobre la base de datos relacionado a tareas personales
* /users/teams/$teamId
* */

class FirebasePersonalTaskDataSource (
    private val personalTaskRootRef : DatabaseReference = Firebase.database.reference.child("tasks").child("personal")
) {

    fun observePersonalTasksOfUser(userId:String) : Flow<List<PersonalTaskDto>> = callbackFlow {
        val personalTaskRef = personalTaskRootRef.child(userId)
        val listener  = object : ValueEventListener{
            override fun onDataChange(p0: DataSnapshot) {
                val tasks = mutableListOf<PersonalTaskDto>()
                for( task in p0.children){
                    task.getValue<PersonalTaskDto.PersonalTaskMetadata>()?.let { metadata ->
                        tasks.add( PersonalTaskDto(taskId = task.key!!, extra = metadata) )
                    }
                }
                trySend(tasks)
            }

            override fun onCancelled(p0: DatabaseError) {
                close(p0.toException())
            }
        }

        personalTaskRef.addValueEventListener(listener)
        awaitClose { personalTaskRef.removeEventListener(listener) }
    }

    suspend fun createNewPersonalTask(userId: String, task : PersonalTaskDto.PersonalTaskMetadata) : Unit =
        suspendCancellableCoroutine { continuation ->
            val taskRef = personalTaskRootRef.child(userId).push()
            val key = taskRef.key!!

            taskRef.setValue(task)
                .addOnSuccessListener {
                    continuation.resume(Unit)
                }
                .addOnFailureListener { exception ->
                    continuation.resumeWithException(exception)
                }

            continuation.invokeOnCancellation {  }
        }

    suspend fun deletePersonalTask(userId: String, taskId: String) : Unit =
        suspendCancellableCoroutine { continuation ->
            val taskRef = personalTaskRootRef.child(userId).child(taskId)
            taskRef.removeValue()
                .addOnSuccessListener { continuation.resume(Unit) }
                .addOnFailureListener { exception -> continuation.resumeWithException(exception) }
            continuation.invokeOnCancellation {  }
        }

    suspend fun updatePersonalTaskStatus(userId: String, taskId: String, status: PersonalTaskStatus) : Unit =
        suspendCancellableCoroutine { continuation ->
            val taskRef = personalTaskRootRef.child(userId).child(taskId)
            taskRef.updateChildren( mapOf("taskStatus" to status.name) )
                .addOnSuccessListener { continuation.resume(Unit)  }
                .addOnFailureListener { exception -> continuation.resumeWithException(exception) }
            continuation.invokeOnCancellation {  }
        }

}