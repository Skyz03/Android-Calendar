package com.sky.calendarreflect.data.local

import com.google.gson.Gson
import com.sky.calendarreflect.data.local.entities.ReflectionEntity
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs
import kotlin.math.min

object ReflectionEngine {

    private val gson = Gson()

    fun compute(
        events: List<com.sky.calendarreflect.data.local.entities.EventEntity>,
        period: String,
        periodStart: LocalDate,
        periodEnd: LocalDate
    ): ReflectionEntity {
        val nonAllDay = events.filter { !it.isAllDay }

        fun durationHours(e: com.sky.calendarreflect.data.local.entities.EventEntity) =
            (e.endAt - e.startAt) / 3_600_000f

        val totalHours = nonAllDay.sumOf { durationHours(it).toDouble() }.toFloat()
        val meetingHours = nonAllDay.filter { it.category == "Meeting" }.sumOf { durationHours(it).toDouble() }.toFloat()
        val focusHours = nonAllDay.filter { it.category == "Focus" }.sumOf { durationHours(it).toDouble() }.toFloat()

        val categoryBreakdown: Map<String, Float> = nonAllDay
            .groupBy { it.category }
            .mapValues { (_, evts) -> evts.sumOf { durationHours(it).toDouble() }.toFloat() }

        val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val dailyHours: Map<String, Float> = days.associateWith { day ->
            nonAllDay.filter { event ->
                val dow = Instant.ofEpochMilli(event.startAt)
                    .atZone(ZoneId.systemDefault())
                    .dayOfWeek
                    .getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                dow == day
            }.sumOf { durationHours(it).toDouble() }.toFloat()
        }

        val score = computeScore(totalHours, focusHours, categoryBreakdown, period)

        val topCategory = categoryBreakdown.maxByOrNull { it.value }?.key
        val peakDay = dailyHours.maxByOrNull { it.value }?.takeIf { it.value > 0 }?.key

        val focusRatio = if (totalHours > 0) focusHours / totalHours else 0f
        val meetingRatio = if (totalHours > 0) meetingHours / totalHours else 0f

        val highlights = buildList {
            if (focusRatio > 0.25f) add("Strong focus — %.1fh of deep work".format(focusHours))
            else if (totalHours > 0 && focusHours < 2f) add("Consider adding focus blocks (only %.1fh this $period)".format(focusHours))
            if (meetingRatio > 0.5f) add("Heavy meeting load: ${(meetingRatio * 100).toInt()}% of time in meetings")
            if (topCategory != null && topCategory != "Other") add("$topCategory was your top category")
            if (score >= 75) add("Great balance this $period")
        }

        val summary = when {
            totalHours == 0f -> "No calendar events found for this $period."
            score >= 75 -> "A productive $period with good focus and balance."
            score >= 50 -> "A moderate $period — some focus time with mixed priorities."
            else -> "A lighter $period with room to grow."
        }

        val insightsJson = gson.toJson(
            mapOf("topCategory" to topCategory, "peakDay" to peakDay, "highlights" to highlights)
        )

        return ReflectionEntity(
            id = "local_${period}_${periodStart}",
            period = period,
            periodStart = periodStart.toString(),
            periodEnd = periodEnd.toString(),
            summary = summary,
            totalHours = totalHours,
            meetingHours = meetingHours,
            focusHours = focusHours,
            score = score,
            categoryBreakdownJson = gson.toJson(categoryBreakdown),
            insightsJson = insightsJson,
            cachedAt = System.currentTimeMillis()
        )
    }

    private fun computeScore(
        totalHours: Float,
        focusHours: Float,
        breakdown: Map<String, Float>,
        period: String
    ): Int {
        if (totalHours == 0f) return 0
        val idealHours = if (period == "weekly") 30f else 120f
        val focusRatioScore = (focusHours / totalHours).coerceIn(0f, 1f) * 40f
        val balanceScore = maxOf(0f, 40f - abs(totalHours - idealHours) * 2f)
        val diversityScore = min(breakdown.size / 4f, 1f) * 20f
        return (focusRatioScore + balanceScore + diversityScore).toInt().coerceIn(0, 100)
    }
}
