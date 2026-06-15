package com.mypackage.uei_app.data.datasource

import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import com.google.firebase.database.getValue
import com.mypackage.uei_app.data.models.dtos.TeamDto
import com.mypackage.uei_app.data.models.dtos.UserIndexDto
import com.mypackage.uei_app.data.models.dtos.UserProfileDto
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

/*
* Clase encargada de abstraer la dirección /users/profiles/$userId y manejar operaciones sobre ésta
* Toma como constructor una referencia a la raíz
* */
class FirebaseUserDataSource(
    private val profileRef : DatabaseReference = Firebase.database.reference.child("users").child("profiles"),
    private val indexRef : DatabaseReference = Firebase.database.reference.child("users").child("index"),
) {
    /*
    * Devuelve un Flow (cold) de un perfil de usuario. (Algo así como un canal)
    * */
    fun observeProfile(userId: String) : Flow<UserProfileDto?>  = callbackFlow {
        //Referencia al perfil
        val userRef = profileRef.child(userId)

        //Listener que se anclará a la base de datos
        val listener = object : ValueEventListener {

            override fun onDataChange(p0: DataSnapshot) {
                val extra = p0.getValue<UserProfileDto.UserProfileMetadata>()
                if(extra != null){
                    //Envía por el flow el elemento
                    trySend(UserProfileDto(
                        userId = p0.key!!,
                        extra = extra
                    ))
                }else{
                    trySend(null)
                }
            }

            override fun onCancelled(p0: DatabaseError) {
                //Si ocurre un error, cierra el canal
                close(p0.toException())
            }
        }

        //Se ancla el listener
        userRef.addValueEventListener(listener)
        //Si en la corrutina, el listener falla (llama a close() ), entonces lo quitamos.
        awaitClose { userRef.removeEventListener(listener) }

    }

    /*
    * Observa al índice de usuarios que existe en "users/index"
    * */

    fun observeIndex() : Flow<List<UserIndexDto>> = callbackFlow {
        //Referencia al índice
        val listener = object : ValueEventListener{
            override fun onDataChange(p0: DataSnapshot) {
                val temp : MutableList<UserIndexDto> = mutableListOf()
                for( entry in p0.children){
                    entry.getValue<String>()?.let {
                        temp.add(UserIndexDto(
                            entry.key!!,
                            it
                        ))
                    }
                }
                trySend(temp)
            }

            override fun onCancelled(p0: DatabaseError) {
                close(p0.toException())
            }

        }
        indexRef.addValueEventListener(listener)
        awaitClose { indexRef.removeEventListener(listener) }

    }

    /*
    * Escribe un nuevo perfil de usuario (nota, si ya existe uno va a sobreescribirlo por completo)
    * Devuelve un booleano que representa si la operación tuvo éxito o fue cancelado
    * Arroja un error si la operación fue cancelada por Firebase
    * */
    suspend fun createProfile(userId:String,userName:String) =
        suspendCancellableCoroutine { continuation ->
            val userRef = profileRef.child(userId)
            val indexRef = indexRef.child(userId)

            userRef.setValue(
                UserProfileDto.UserProfileMetadata(
                    userName = userName
                )
            ).addOnSuccessListener {
                indexRef.setValue(userName)
                    .addOnSuccessListener {
                        continuation.resume(Unit)
                    }
                    .addOnFailureListener { indexException ->
                        userRef.removeValue().addOnCompleteListener { continuation.resumeWithException(indexException)}
                    }
            }.addOnFailureListener { exception ->
                continuation.resumeWithException(exception)
            }
            continuation.invokeOnCancellation { } //TODO(Si se ve el caso, implementar una mejor lógica de cancelación de escritura)

        }

    /*
    * Crea un nuevo equipo en la lista de equipos de un usuario
    * Devuelve el id del equipo creado
    * Arroja un error si la operación fue cancelada por Firebase o por algun motivo
    * */
    suspend fun registerTeam(userId:String, teamId:String, teamData : UserProfileDto.Team) =
        suspendCancellableCoroutine { continuation ->
            profileRef.child(userId).child("teams")
                .child(teamId)
                .setValue(teamData)
                .addOnSuccessListener {
                    //Si esta operación también se realize con éxito, devuelve el id creado
                    continuation.resume(Unit)
                }
                .addOnFailureListener { exception ->
                    continuation.resumeWithException(exception)
                }

            continuation.invokeOnCancellation { } //TODO(Si se ve el caso, implementar una mejor lógica de cancelación de escritura)

        }
    suspend fun unregisterTeam(userId:String, teamId: String) = suspendCancellableCoroutine { continuation ->
        profileRef.child(userId).child("teams")
            .child(teamId)
            .removeValue()
            .addOnSuccessListener {
                continuation.resume(Unit)
            }
            .addOnFailureListener { exception ->
                continuation.resumeWithException(exception)
            }
        continuation.invokeOnCancellation {  }
    }

}