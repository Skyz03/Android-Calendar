package com.sky.calendarreflect.domain.model

data class Stats(
    val totalHours: Float,
    val meetingHours: Float,
    val focusHours: Float,
    val score: Int,
    val categoryBreakdown: Map<String, Float>,
    val dailyHours: Map<String, Float>
)

data class OverviewData(
    val stats: Stats,
    val latestReflection: Reflection?
)
