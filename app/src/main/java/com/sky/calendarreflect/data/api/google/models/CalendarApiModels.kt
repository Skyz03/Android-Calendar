package com.sky.calendarreflect.data.api.google.models

data class CalendarEventsResponse(
    val nextPageToken: String?,
    val items: List<GoogleCalendarEvent> = emptyList()
)

data class GoogleCalendarEvent(
    val id: String,
    val summary: String?,
    val description: String?,
    val start: EventDateTime,
    val end: EventDateTime,
    val recurringEventId: String?,
    val status: String?
)

data class EventDateTime(
    val dateTime: String?,
    val date: String?,
    val timeZone: String?
)

data class CalendarListResponse(val items: List<CalendarListEntry> = emptyList())
data class CalendarListEntry(
    val id: String,
    val summary: String?,
    val primary: Boolean?,
    val accessRole: String?   // "owner", "writer", "reader", "freeBusyReader"
)
