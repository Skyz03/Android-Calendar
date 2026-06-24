package com.sky.calendarreflect.data.repository

import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.sky.calendarreflect.data.local.dao.EventDao
import com.sky.calendarreflect.data.local.dao.ReflectionDao
import com.sky.calendarreflect.data.local.entities.ReflectionEntity
import com.sky.calendarreflect.domain.model.Insights
import com.sky.calendarreflect.domain.model.OverviewData
import com.sky.calendarreflect.domain.model.Reflection
import com.sky.calendarreflect.domain.model.Stats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReflectionRepository @Inject constructor(
    private val reflectionDao: ReflectionDao,
    private val eventDao: EventDao
) {
    private val gson = Gson()

    fun getReflections(period: String): Flow<List<Reflection>> =
        reflectionDao.getReflectionsByPeriod(period).map { it.map { e -> e.toDomain() } }

    suspend fun getOverview(): OverviewData {
        val zone = ZoneId.systemDefault()
        val now = ZonedDateTime.now(zone).toInstant().toEpochMilli()
        val sevenDaysAgo = ZonedDateTime.now(zone).minusDays(7).toInstant().toEpochMilli()

        Log.d("Sync", "Last 7 days: $sevenDaysAgo → $now")
        Log.d("Sync", "Total events in DB: ${eventDao.getCount()}")
        val weekEvents = eventDao.getEventsBetween(sevenDaysAgo, now)
        Log.d("Sync", "Events in last 7 days (timed only): ${weekEvents.size}")

        fun hours(e: com.sky.calendarreflect.data.local.entities.EventEntity) =
            (e.endAt - e.startAt) / 3_600_000f

        val totalHours = weekEvents.sumOf { hours(it).toDouble() }.toFloat()
        val meetingHours = weekEvents.filter { it.category == "Meeting" }.sumOf { hours(it).toDouble() }.toFloat()
        val focusHours = weekEvents.filter { it.category == "Focus" }.sumOf { hours(it).toDouble() }.toFloat()

        val categoryBreakdown = weekEvents.groupBy { it.category }
            .mapValues { (_, evts) -> evts.sumOf { hours(it).toDouble() }.toFloat() }

        val days = (6 downTo 0).map { daysBack ->
            ZonedDateTime.now(zone).minusDays(daysBack.toLong())
                .dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
        }
        val dailyHours = days.associateWith { day ->
            weekEvents.filter { event ->
                Instant.ofEpochMilli(event.startAt).atZone(zone).dayOfWeek
                    .getDisplayName(TextStyle.SHORT, Locale.ENGLISH) == day
            }.sumOf { hours(it).toDouble() }.toFloat()
        }

        val score = if (totalHours == 0f) 0
        else {
            val f = (focusHours / totalHours).coerceIn(0f, 1f) * 40f
            val b = maxOf(0f, 40f - kotlin.math.abs(totalHours - 30f) * 2f)
            val d = minOf(categoryBreakdown.size / 4f, 1f) * 20f
            (f + b + d).toInt().coerceIn(0, 100)
        }

        val latestReflection = reflectionDao.getLatest()?.toDomain()

        return OverviewData(
            stats = Stats(totalHours, meetingHours, focusHours, score, categoryBreakdown, dailyHours),
            latestReflection = latestReflection
        )
    }

    private fun ReflectionEntity.toDomain(): Reflection {
        val mapType = object : TypeToken<Map<String, Float>>() {}.type
        val insightsType = object : TypeToken<Map<String, Any>>() {}.type
        val breakdown: Map<String, Float> = gson.fromJson(categoryBreakdownJson, mapType)
        val insightsMap: Map<String, Any> = gson.fromJson(insightsJson, insightsType)

        @Suppress("UNCHECKED_CAST")
        val highlights = (insightsMap["highlights"] as? List<String>) ?: emptyList()

        return Reflection(
            id = id, period = period, periodStart = periodStart, periodEnd = periodEnd,
            summary = summary, totalHours = totalHours, meetingHours = meetingHours,
            focusHours = focusHours, score = score, categoryBreakdown = breakdown,
            insights = Insights(
                topCategory = insightsMap["topCategory"] as? String,
                peakDay = insightsMap["peakDay"] as? String,
                highlights = highlights
            )
        )
    }
}
