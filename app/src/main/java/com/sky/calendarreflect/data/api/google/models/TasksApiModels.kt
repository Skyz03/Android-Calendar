package com.sky.calendarreflect.data.api.google.models

data class TaskListsResponse(val items: List<GoogleTaskList>?)
data class GoogleTaskList(val id: String, val title: String?)
data class TasksResponse(val items: List<GoogleTask>?)
data class GoogleTask(
    val id: String,
    val title: String?,
    val status: String?,
    val due: String?,
    val completed: String?,
    val notes: String?
)
