package com.sky.calendarreflect.data.repository

import android.util.Log
import com.sky.calendarreflect.data.api.google.GoogleCalendarApiService
import com.sky.calendarreflect.data.api.google.models.GoogleCalendarEvent
import com.sky.calendarreflect.data.local.EventCategorizer
import com.sky.calendarreflect.data.local.ReflectionEngine
import com.sky.calendarreflect.data.local.TokenProvider
import com.sky.calendarreflect.data.local.dao.EventDao
import com.sky.calendarreflect.data.local.dao.ReflectionDao
import com.sky.calendarreflect.data.local.entities.EventEntity
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncRepository @Inject constructor(
    private val calendarApiService: GoogleCalendarApiService,
    private val taskRepository: TaskRepository,
    private val eventDao: EventDao,
    private val reflectionDao: ReflectionDao,
    private val tokenProvider: TokenProvider
) {
    suspend fun triggerSync() {
        val userId = tokenProvider.getUserEmail() ?: error("Not logged in")
        val isFirstSync = eventDao.getCount() == 0
        val weeksBack = if (isFirstSync) 26L else 4L

        val timeMax = ZonedDateTime.now()
        val timeMin = timeMax.minusWeeks(weeksBack)
        val formatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME

        val calendars = try {
            calendarApiService.listCalendars().items
                .filter { it.accessRole in listOf("owner", "writer", "reader") }
                .also { Log.d("Sync", "Found ${it.size} calendars: ${it.map { c -> c.summary }}") }
        } catch (e: Exception) {
            Log.w("Sync", "Failed to list calendars, falling back to primary: ${e.message}")
            listOf(com.sky.calendarreflect.data.api.google.models.CalendarListEntry("primary", "Primary", true, "owner"))
        }

        val seen = mutableSetOf<String>()
        val allEvents = calendars.flatMap { calendar ->
            try {
                fetchAllPages(calendar.id, formatter.format(timeMin), formatter.format(timeMax))
                    .also { Log.d("Sync", "  ${calendar.summary}: ${it.size} events") }
            } catch (e: Exception) {
                Log.w("Sync", "  ${calendar.summary}: failed (${e.message})")
                emptyList()
            }
        }.filter { seen.add(it.id) } // deduplicate shared events by ID

        Log.d("Sync", "API returned ${allEvents.size} events total (deduplicated)")

        val entities = allEvents
            .filter { it.status != "cancelled" }
            .map { it.toEntity(userId) }

        val timedEvents = entities.filter { !it.isAllDay }
        val allDayEvents = entities.filter { it.isAllDay }
        Log.d("Sync", "After map: ${entities.size} entities — ${timedEvents.size} timed, ${allDayEvents.size} all-day")
        if (timedEvents.isNotEmpty()) {
            Log.d("Sync", "Sample timed event: title=${timedEvents[0].title}, start=${timedEvents[0].startAt}, category=${timedEvents[0].category}")
        }

        eventDao.deleteAll()
        eventDao.insertAll(entities)
        Log.d("Sync", "Saved ${entities.size} events to Room. DB count now: ${eventDao.getCount()}")

        try { taskRepository.syncTasks(userId) } catch (_: Exception) {}

        recomputeReflections(entities)
    }

    private suspend fun fetchAllPages(calendarId: String, timeMin: String, timeMax: String): List<GoogleCalendarEvent> {
        val results = mutableListOf<GoogleCalendarEvent>()
        var pageToken: String? = null
        do {
            val response = calendarApiService.listEvents(
                calendarId = java.net.URLEncoder.encode(calendarId, "UTF-8"),
                timeMin = timeMin,
                timeMax = timeMax,
                pageToken = pageToken
            )
            results += response.items
            pageToken = response.nextPageToken
        } while (pageToken != null)
        return results
    }

    private fun GoogleCalendarEvent.toEntity(userId: String): EventEntity {
        val startMillis = start.dateTime?.let { parseRfc3339(it) }
            ?: LocalDate.parse(start.date!!).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val endMillis = end.dateTime?.let { parseRfc3339(it) }
            ?: (startMillis + 86_400_000L)

        return EventEntity(
            externalId = id,
            userId = userId,
            title = summary ?: "Untitled",
            startAt = startMillis,
            endAt = endMillis,
            category = EventCategorizer.categorize(summary ?: "", description),
            calendarName = "Google Calendar",
            isAllDay = start.dateTime == null,
            isRecurring = recurringEventId != null,
            source = "google"
        )
    }

    private suspend fun recomputeReflections(events: List<EventEntity>) {
        reflectionDao.deleteAll()
        val zone = ZoneId.systemDefault()
        val reflections = mutableListOf<com.sky.calendarreflect.data.local.entities.ReflectionEntity>()

        events.groupBy { event ->
            Instant.ofEpochMilli(event.startAt).atZone(zone).toLocalDate()
                .with(DayOfWeek.MONDAY)
        }.forEach { (weekStart, weekEvents) ->
            reflections += ReflectionEngine.compute(weekEvents, "weekly", weekStart, weekStart.plusDays(6))
        }

        events.groupBy { event ->
            Instant.ofEpochMilli(event.startAt).atZone(zone).toLocalDate().withDayOfMonth(1)
        }.forEach { (monthStart, monthEvents) ->
            reflections += ReflectionEngine.compute(monthEvents, "monthly", monthStart, monthStart.plusMonths(1).minusDays(1))
        }

        reflectionDao.insertAll(reflections)
    }

    private fun parseRfc3339(s: String): Long =
        Instant.from(DateTimeFormatter.ISO_OFFSET_DATE_TIME.parse(s)).toEpochMilli()
}
