package com.mypackage.uei_app.data.repositories

import com.mypackage.uei_app.data.datasource.FirebaseInvitationDataSource
import com.mypackage.uei_app.data.datasource.FirebasePersonalTaskDataSource
import com.mypackage.uei_app.data.datasource.FirebaseUserDataSource
import com.mypackage.uei_app.data.models.Invitation
import com.mypackage.uei_app.data.models.User
import com.mypackage.uei_app.data.models.UserIndex
import com.mypackage.uei_app.data.models.dtos.InvitationDto
import com.mypackage.uei_app.data.models.dtos.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class UserRepository (
    private val userDataSource: FirebaseUserDataSource ,
    private val taskDataSource: FirebasePersonalTaskDataSource
) : IUserRepository{

    override suspend fun createUser(userId: String, username: String) {
        try{
            userDataSource.createProfile(userId,username)
        }catch (e : Exception){
            //TODO(Algo malo pasó, agrega algo aquí)
        }
    }


    override fun observeUser( userId : String ): Flow<User?> =
        combine(
            userDataSource.observeProfile(userId),
            taskDataSource.observePersonalTasksOfUser(userId)
        ){ profileDto, taskDtoList ->
            if(profileDto != null){
                User(
                    profile = profileDto.toDomain(),
                    personalTasks = taskDtoList.map { it.toDomain() }
                )
            }else{
                null
            }
        }

    override fun observeUserIndex() : Flow<List<UserIndex>> =
        userDataSource.observeIndex().map { list ->
            println("map: $list")
            list.map { index ->
                index.toDomain()
            }
        }
}