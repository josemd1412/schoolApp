package com.mypackage.uei_app.data.repositories

import com.mypackage.uei_app.data.datasource.FirebaseEventDataSource
import com.mypackage.uei_app.data.models.EventType
import com.mypackage.uei_app.data.models.dtos.EventDto

class EventRepository (
    private val eventDataSource: FirebaseEventDataSource
) {

    suspend fun publishEventToUser(userId:String,eventType: EventType,idObject:String,nameObject:String ){
        eventDataSource.publishNewEvent(
            toUserId = userId,
            metadata = EventDto.EventDtoMetadata(
                eventType = eventType.name,
                idEventObject = idObject,
                nameEventObject = nameObject,
                notified = false
            )
        )
    }
}