package com.sky.calendarreflect.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reflections")
data class ReflectionEntity(
    @PrimaryKey val id: String,
    val period: String,
    val periodStart: String,
    val periodEnd: String,
    val summary: String,
    val totalHours: Float,
    val meetingHours: Float,
    val focusHours: Float,
    val score: Int,
    val categoryBreakdownJson: String,
    val insightsJson: String,
    val cachedAt: Long
)
