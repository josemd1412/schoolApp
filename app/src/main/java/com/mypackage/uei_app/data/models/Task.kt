package com.mypackage.uei_app.data.models

import kotlinx.serialization.Serializable


data class PersonalTask(
    val taskId:String,
    val taskName: String,
    val personalTaskStatus: PersonalTaskStatus,
    val createdAt: Long = System.currentTimeMillis(),
    val deadLine: Long,
    val taskDescription: String,
    val tags: List<Tag>
)

@Serializable
data class SharedTask(
    val taskId: String,
    val taskName: String,
    val sharedTaskStatus: SharedTaskStatus,
    val issuedBy: UserIndex,
    val issuedTo: UserIndex,
    val createdAt: Long,
    val deadLine: Long,
    val taskDescription: String,
    var lastTimeModified: Long,
    val denialReason: String,
    val tags: List<Tag>
)


enum class PersonalTaskStatus(val stat:String){
    DONE("Realizado"),
    PENDING("Pendiente"),
    OUT_OF_TIME("Vencido");
    companion object {
        fun toIntValue(t : PersonalTaskStatus) : Int{
            val result = when(t){
                PersonalTaskStatus.PENDING -> 0
                PersonalTaskStatus.OUT_OF_TIME -> 1
                PersonalTaskStatus.DONE -> 2
            }
            return result
        }
    }
}

enum class SharedTaskStatus(val stat:String){
    DONE("Realizado"),
    PENDING_CONFIRMATION("Pendiente de confirmación"),
    REJECTED_CONFIRMATION("Rechazado"),
    PENDING("Pendiente"),
    OUT_OF_TIME("Vencido");
    companion object {
        fun toIntValue(t : SharedTaskStatus) : Int{
            val result = when(t){
                SharedTaskStatus.DONE -> 0
                SharedTaskStatus.PENDING_CONFIRMATION -> 2
                SharedTaskStatus.PENDING -> 4
                SharedTaskStatus.REJECTED_CONFIRMATION -> 3
                SharedTaskStatus.OUT_OF_TIME -> 1
            }
            return result
        }
    }
}


