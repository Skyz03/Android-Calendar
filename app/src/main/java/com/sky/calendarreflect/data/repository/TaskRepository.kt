package com.sky.calendarreflect.data.repository

import com.sky.calendarreflect.data.api.google.GoogleTasksApiService
import com.sky.calendarreflect.data.local.dao.EventDao
import com.sky.calendarreflect.data.local.entities.EventEntity
import java.time.Instant
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepository @Inject constructor(
    private val tasksApiService: GoogleTasksApiService,
    private val eventDao: EventDao
) {
    suspend fun syncTasks(userId: String) {
        val lists = tasksApiService.getTaskLists().items ?: return
        val defaultList = lists.firstOrNull() ?: return
        val tasks = tasksApiService.getTasks(defaultList.id).items ?: return
        val entities = tasks.mapNotNull { task ->
            val dueEpoch = task.due?.let { parseIso(it) } ?: return@mapNotNull null
            EventEntity(
                externalId = "task_${task.id}",
                userId = userId,
                title = task.title ?: "Untitled Task",
                startAt = dueEpoch,
                endAt = dueEpoch + 3_600_000L,
                category = "Admin",
                calendarName = "Tasks",
                isAllDay = true,
                isRecurring = false,
                source = "tasks"
            )
        }
        if (entities.isNotEmpty()) eventDao.insertAll(entities)
    }

    private fun parseIso(iso: String): Long =
        Instant.from(DateTimeFormatter.ISO_DATE_TIME.parse(iso)).toEpochMilli()
}
