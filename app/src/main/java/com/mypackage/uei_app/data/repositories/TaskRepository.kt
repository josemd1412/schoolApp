package com.mypackage.uei_app.data.repositories

import com.mypackage.uei_app.data.datasource.FirebasePersonalTaskDataSource
import com.mypackage.uei_app.data.datasource.FirebaseSharedTaskDataSource
import com.mypackage.uei_app.data.models.PersonalTaskStatus
import com.mypackage.uei_app.data.models.SharedTaskStatus
import com.mypackage.uei_app.data.models.dtos.PersonalTaskDto
import com.mypackage.uei_app.data.models.dtos.SharedTaskDto

class TaskRepository (
    private val personalTaskDataSource: FirebasePersonalTaskDataSource,
    private val sharedTaskDataSource: FirebaseSharedTaskDataSource
) : ITaskRepository {

    override suspend fun createPersonalTask(userId: String, task: PersonalTaskDto.PersonalTaskMetadata) {
        personalTaskDataSource.createNewPersonalTask(
            userId,
            task
        )
    }

    override suspend fun createSharedTask(teamId: String, task: SharedTaskDto.SharedTaskMetadata) {
        sharedTaskDataSource.createNewSharedTask(
            teamId,
            task
        )
    }

    override suspend fun updateStatusOfPersonalTask(
        userId: String,
        taskId: String,
        stat: PersonalTaskStatus
    ) {
        personalTaskDataSource.updatePersonalTaskStatus(
            userId,
            taskId,
            stat
        )
    }

    override suspend fun updateStatusOfSharedTask(
        teamId: String,
        taskId: String,
        stat: SharedTaskStatus,
        denialReason: String
    ) {
        sharedTaskDataSource.updateSharedTaskStatus(
            teamId,
            taskId,
            stat,
            denialReason
        )
    }

    override suspend fun deletePersonalTask( userId: String, taskId: String ) {
        personalTaskDataSource.deletePersonalTask(
            userId,
            taskId
        )
    }

    override suspend fun deleteSharedTask( teamId: String, taskId:String ) {
        sharedTaskDataSource.deleteSharedTask(
            teamId,
            taskId
        )
    }
}