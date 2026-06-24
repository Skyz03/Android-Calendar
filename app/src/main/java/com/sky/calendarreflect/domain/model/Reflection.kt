package com.sky.calendarreflect.domain.model

data class Reflection(
    val id: String,
    val period: String,
    val periodStart: String,
    val periodEnd: String,
    val summary: String,
    val totalHours: Float,
    val meetingHours: Float,
    val focusHours: Float,
    val score: Int,
    val categoryBreakdown: Map<String, Float>,
    val insights: Insights
)

data class Insights(
    val topCategory: String?,
    val peakDay: String?,
    val highlights: List<String>
)
