package com.mypackage.uei_app.data.models.dtos

import com.mypackage.uei_app.data.models.UserIndex
import com.mypackage.uei_app.data.models.UserProfile

/*
* Objetos que existen en Firebase Realtime Database
* UserProfileDto representa a los objetos en la dirección /users/profile/$userId de la base de datos
* UserProfileMetadata y la otra clase Teams es una manera de mantener intacta la estructura de árbol
* de la entidad que vive en /users/profile/$userId, de esa manera la serialización es directa
*
* */

/*
* /
*   users/
*       profile/
*           $userId/
*               -userName:String
*               teams/
*                   $teamId/
*                       -teamName:String
*                       -owner:Boolean
* */

data class UserProfileDto(
    val userId: String = "",
    val extra: UserProfileMetadata,
){
    data class UserProfileMetadata(
        val userName: String = "",
        val teams: Map<String, Team> = emptyMap()
    )
    data class Team(
        val teamName : String = "",
        val owner : Boolean = false
    )
}

/*
* Esta clase representa el índice que se mantiene de usuarios
* (para no andar cargando todos los perfiles si necesitamos obtener a todos los usuarios)
* Resulta útil para el caso de uso "Invitar usuario al equipo"
* Nota: Es posible que simplifiquemos el objeto
* */
data class UserIndexDto(
    val userId : String = "",
    val extra : String = ""
)


/*
* Función que extiende el dto y lo conecta con la clase que se usa en la app
* */
fun UserProfileDto.toDomain() : UserProfile{
    return UserProfile(
        userId = this.userId,
        username = this.extra.userName,
        teams = this.extra.teams.map { (key, value) ->
            UserProfile.Team(
                teamId = key,
                teamName = value.teamName,
                owner = value.owner
            )
        }
    )
}

/*
* No quiero usar una clase exclusiva para este índice - entonces solo lo transforma en un par
* */
fun UserIndexDto.toDomain() : UserIndex{
    return UserIndex(this.userId,this.extra)
}