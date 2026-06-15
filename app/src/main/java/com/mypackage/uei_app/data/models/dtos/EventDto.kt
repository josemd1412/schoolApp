package com.mypackage.uei_app.data.models.dtos

import com.mypackage.uei_app.data.models.Event
import com.mypackage.uei_app.data.models.EventType

data class EventDto(
    val id : String = "",
    val extra: EventDtoMetadata
){
    data class EventDtoMetadata(
        val eventType: String = "",
        val idEventObject: String = "",
        val nameEventObject: String = "",
        val notified: Boolean = false
    )
}

fun EventDto.toDomain() : Event{
    return Event(
        eventId = this.id,
        eventType = EventType.valueOf(this.extra.eventType),
        objectId = this.extra.idEventObject,
        objectName =this.extra.nameEventObject,
        notified = this.extra.notified
    )
}

