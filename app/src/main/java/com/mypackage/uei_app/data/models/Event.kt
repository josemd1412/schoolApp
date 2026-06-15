package com.mypackage.uei_app.data.models

import com.mypackage.uei_app.data.models.dtos.EventDto

data class Event(
    val eventId : String,
    val eventType: EventType,
    val objectId: String,
    val objectName: String,
    val notified: Boolean
)

enum class EventType {
    NEW_TASK_PUBLISHED,
    INCOMING_EXP_OF_PERSONAL_TASK,
    INCOMING_EXP_OF_SHARED_TASK,
    NEW_APPROVE_REQUEST_OF_SHARED_TASK
}

fun Event.toMetadata() = EventDto.EventDtoMetadata(
    eventType = this.eventType.name,
    idEventObject = this.objectId,
    nameEventObject = this.objectName,
    notified = this.notified
)