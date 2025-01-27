package com.cakecom.request

data class EventRequest(
    val eventDate: String,
    val eventType: String,
    val title: String,
    val message: String?,
    val recurring: Boolean?,
    val recurrencePattern: String?
)

data class DeleteEventRequest(
    val eventDate: String,            // Date of the event
    val eventType: String,            // Type of the event
)

data class DeleteOrderRequest(
    val canceledReason: String
)
