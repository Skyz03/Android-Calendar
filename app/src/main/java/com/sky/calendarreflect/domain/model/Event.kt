package com.sky.calendarreflect.domain.model

data class Event(
    val externalId: String,
    val userId: String,
    val title: String,
    val startAt: Long,
    val endAt: Long,
    val category: String,
    val calendarName: String?,
    val isAllDay: Boolean,
    val isRecurring: Boolean,
    val source: String
)
