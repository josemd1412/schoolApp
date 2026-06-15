package com.mypackage.uei_app.data.models.dtos

import com.mypackage.uei_app.data.models.SharedTask
import com.mypackage.uei_app.data.models.SharedTaskStatus
import com.mypackage.uei_app.data.models.Tag

/*
* Clase que vive bajo la dirección /tasks/shared/$taskId
* /
*   tasks/
*       shared/
*           $taskId/
*               ... (los campos van aqui, son largos asi que no los escribo
*                   pero pueden deducirse de la clase)
* */

data class SharedTaskDto (
    val taskId : String = "",
    val extra : SharedTaskMetadata
){
    data class SharedTaskMetadata(
        val taskName: String = "",
        val taskStatus: String = SharedTaskStatus.PENDING.name,
        val issuedBy: UserIndexDto = UserIndexDto(),
        val issuedTo: UserIndexDto = UserIndexDto(),
        val createdAt: Long = System.currentTimeMillis(),
        val deadLine: Long = 0L,
        val taskDescription: String = "",
        var lastTimeModified: Long = 0L,
        val denialReason: String = "",
        val tags : Map<String,String> = emptyMap()
    )
}

/*
* Transforma el dto a la clase que le corresponde en la app
* */
fun SharedTaskDto.toDomain() : SharedTask{
    return SharedTask(
        taskId = this.taskId,
        taskName = this.extra.taskName,
        sharedTaskStatus = SharedTaskStatus.valueOf(this.extra.taskStatus),
        createdAt = this.extra.createdAt,
        deadLine = this.extra.deadLine,
        taskDescription = this.extra.taskDescription,
        issuedTo = this.extra.issuedTo.toDomain(),
        issuedBy = this.extra.issuedBy.toDomain(),
        lastTimeModified = this.extra.lastTimeModified,
        denialReason = this.extra.denialReason,
        tags = this.extra.tags.map { (key,value) -> Tag(key, value) }
    )
}