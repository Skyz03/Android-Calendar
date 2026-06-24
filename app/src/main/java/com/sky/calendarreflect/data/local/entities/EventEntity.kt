package com.sky.calendarreflect.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey val externalId: String,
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
