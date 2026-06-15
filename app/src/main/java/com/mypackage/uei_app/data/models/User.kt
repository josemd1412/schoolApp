package com.mypackage.uei_app.data.models

import com.mypackage.uei_app.data.models.dtos.UserIndexDto
import kotlinx.serialization.Serializable

/*
* El perfil de un usuario.
* Contiene información acerca de su id, su nombre, y la lista de equipos a la que pertenece
* (tanto equipos donde participa como miembro y como administrador)
* */
data class User(
    val profile : UserProfile,
    val personalTasks : List<PersonalTask>
)

data class UserProfile (
    val userId: String,
    val username: String,
    val teams : List<Team>
){
    data class Team(
        val teamId : String,
        val teamName:String,
        val owner: Boolean
    )
}

/*Esto es un modelo de usuario usado en la autenticación
* Va como clase si en el futuro quizás necesitemos algo mas
* de la autenticación de firebase
* Por el momento, sólo el uid
* */
data class AuthUser(
    val uid : String?,
    val hasEmailStored : Boolean,
    val hasProfile : Boolean
)

/*
* Esta es una clase que representa los contenidos del índice de usuarios
* */
@Serializable
data class UserIndex(
    val userId: String,
    val userName : String
)

fun UserIndex.toDto() = UserIndexDto(
    userId = this.userId,
    extra = this.userName
)
