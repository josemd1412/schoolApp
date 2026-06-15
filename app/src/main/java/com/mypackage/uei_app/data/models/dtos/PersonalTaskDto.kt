package com.mypackage.uei_app.data.models.dtos

import com.mypackage.uei_app.data.models.PersonalTask
import com.mypackage.uei_app.data.models.PersonalTaskStatus
import com.mypackage.uei_app.data.models.Tag

data class PersonalTaskDto (
    val taskId : String = "",
    val extra : PersonalTaskMetadata
){
    data class PersonalTaskMetadata(
        val taskName: String = "",
        val taskStatus: String = PersonalTaskStatus.PENDING.name,
        val createdAt: Long = System.currentTimeMillis(),
        val deadLine: Long = 0L,
        val taskDescription: String = "",
        val tags: Map<String,String> = emptyMap()
    )
}

fun PersonalTaskDto.toDomain() : PersonalTask{
    return PersonalTask(
        taskId = this.taskId,
        taskName = this.extra.taskName,
        personalTaskStatus = PersonalTaskStatus.valueOf(this.extra.taskStatus),
        createdAt = this.extra.createdAt,
        deadLine = this.extra.deadLine,
        taskDescription = this.extra.taskDescription,
        tags = this.extra.tags.map { (key, value) -> Tag(key, value) }
    )
}