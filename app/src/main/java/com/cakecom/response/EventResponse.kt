package com.cakecom.response


data class EventResponse(
    val success: Boolean,
    val message: String,
    val data: List<Event>
)

data class Event(
    val _id: String,
    val eventDate: String,
    val user: String,
    val eventType: String,
    val title: String,
    val message: String,
    val recurring: Boolean,
    val recurrencePattern: String?,
    val createdAt: String,
    val updatedAt: String,
    val __v: Int
)

data class CreateEventResponse(
    val success: Boolean,
    val message: String,
    val data: CreateEventData
)

data class CreateEventData(
    val eventDate: String,
    val user: String,
    val eventType: String,
    val title: String,
    val message: String,
    val recurring: Boolean,
    val id: String,
    val createdAt: String,
    val updatedAt: String,
    val version: Int
)


data class DeleteEventResponse(
    val success: Boolean,
    val message: String,
    val data: DeleteEventData
)

data class DeleteEventData(
    val _id: String,
    val eventDate: String,
    val user: String,
    val eventType: String,
    val title: String,
    val message: String,
    val recurring: Boolean,
    val recurrencePattern: String?,
    val createdAt: String,
    val updatedAt: String,
    val __v: Int
)


data class UpdateEventResponse(
    val success: Boolean,
    val message: String,
    val data: UpdateEventData
)

data class UpdateEventData(
    val _id: String,
    val eventDate: String,
    val user: String,
    val createdAt: String,
    val updatedAt: String,
    val __v: Int
)

data class EventResponseByID(
    val success: Boolean,
    val message: String,
    val data: EventBYID
)

data class EventBYID(
    val _id: String,
    val eventDate: String,
    val user: String,
    val createdAt: String,
    val updatedAt: String,
    val __v: Int,
    val eventType: String,
    val message: String,
    val recurrencePattern: String,
    val recurring: Boolean,
    val title: String
)





