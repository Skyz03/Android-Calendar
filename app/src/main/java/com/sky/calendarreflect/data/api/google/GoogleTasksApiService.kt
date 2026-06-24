package com.sky.calendarreflect.data.api.google

import com.sky.calendarreflect.data.api.google.models.TaskListsResponse
import com.sky.calendarreflect.data.api.google.models.TasksResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface GoogleTasksApiService {
    @GET("tasks/v1/users/@me/lists")
    suspend fun getTaskLists(): TaskListsResponse

    @GET("tasks/v1/lists/{taskListId}/tasks")
    suspend fun getTasks(
        @Path("taskListId") taskListId: String,
        @Query("showCompleted") showCompleted: Boolean = false,
        @Query("maxResults") maxResults: Int = 100,
        @Query("fields") fields: String = "items(id,title,status,due,notes)"
    ): TasksResponse
}
