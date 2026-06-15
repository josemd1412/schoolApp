package com.mypackage.uei_app.data.datasource;

import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import com.google.firebase.database.getValue
import com.mypackage.uei_app.data.models.PersonalTaskStatus
import com.mypackage.uei_app.data.models.SharedTaskStatus
import com.mypackage.uei_app.data.models.dtos.SharedTaskDto
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class FirebaseSharedTaskDataSource(
        private val sharedTaskRootRef : DatabaseReference = Firebase.database.reference.child("tasks").child("shared")
) {
        fun observeSharedTasksOfTeam(teamId:String) : Flow<List<SharedTaskDto>> = callbackFlow {
                val sharedTasksRef = sharedTaskRootRef.child(teamId)
                val listener  = object : ValueEventListener{
                        override fun onDataChange(p0: DataSnapshot) {
                                val tasks = mutableListOf<SharedTaskDto>()
                                for( task in p0.children){
                                        task.getValue<SharedTaskDto.SharedTaskMetadata>()?.let { metadata ->
                                                tasks.add(SharedTaskDto(taskId = task.key!!, extra = metadata) )
                                        }
                                }
                                trySend(tasks)
                        }

                        override fun onCancelled(p0: DatabaseError) {
                                close(p0.toException())
                        }
                }

                sharedTasksRef.addValueEventListener(listener)
                awaitClose { sharedTasksRef.removeEventListener(listener) }
        }

        suspend fun createNewSharedTask(teamId: String, task : SharedTaskDto.SharedTaskMetadata) : Unit =
                suspendCancellableCoroutine { continuation ->
                        val taskRef = sharedTaskRootRef.child(teamId).push()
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

        suspend fun deleteSharedTask(teamId: String, taskId: String) : Unit =
                suspendCancellableCoroutine { continuation ->
                        val taskRef = sharedTaskRootRef.child(teamId).child(taskId)
                        taskRef.removeValue()
                                .addOnSuccessListener { continuation.resume(Unit) }
                                .addOnFailureListener { exception -> continuation.resumeWithException(exception) }
                        continuation.invokeOnCancellation {  }
                }

        suspend fun updateSharedTaskStatus(teamId: String, taskId: String, status: SharedTaskStatus, denialReason:String ) : Unit =
                suspendCancellableCoroutine { continuation ->
                        val taskRef = sharedTaskRootRef.child(teamId).child(taskId)
                        taskRef.updateChildren(
                                if(denialReason.isEmpty()) mapOf("taskStatus" to status.name) else mapOf("taskStatus" to status.name, "denialReason" to denialReason)
                        )
                                .addOnCompleteListener { continuation.resume(Unit)  }
                                .addOnFailureListener { exception -> continuation.resumeWithException(exception) }
                        continuation.invokeOnCancellation {  }
                }


}
