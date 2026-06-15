package com.mypackage.uei_app.data.models

import kotlinx.serialization.Serializable

@Serializable
data class Team(
    val info: TeamInfo,
    val sharedTasks : List<SharedTask>
)
@Serializable
data class TeamInfo(
    val teamId : String,
    val teamName : String,
    val owner : String,
    val users : List<User>
){
    @Serializable
    data class User(
        val userId : String,
        val userName : String
    )
}