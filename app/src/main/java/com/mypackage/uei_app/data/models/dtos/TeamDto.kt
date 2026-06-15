package com.mypackage.uei_app.data.models.dtos

import com.mypackage.uei_app.data.models.TeamInfo

/*
* El dto que representa al objeto que vive en /users/teams/$teamId
*
* /
*   users/
*       teams/
*           $teamId/
*               -owner : String
*               -teamName : String
*               users/      (esto funciona como un índice pero para los integrantes de un equipo
*                   - userId : String (username)
* */

data class TeamDto(
    val teamId:String = "",
    val extra: TeamMetadata
){
    data class TeamMetadata(
        val owner: String = "",
        val teamName: String = "",
        val users: Map<String, String> = emptyMap()
    )
}

/*
* Funcion de expansion que transforma el dto a su objeto correspondiente
* */
fun TeamDto.toDomain() : TeamInfo{
    return TeamInfo(
        teamId = this.teamId,
        teamName = this.extra.teamName,
        owner = this.extra.owner,
        users = this.extra.users.map { (key, value) ->
            TeamInfo.User(
                userId = key,
                userName = value
            )
        }
    )
}

