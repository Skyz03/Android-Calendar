package com.sky.calendarreflect.data.api.google

import com.sky.calendarreflect.data.api.google.models.CalendarEventsResponse
import com.sky.calendarreflect.data.api.google.models.CalendarListResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface GoogleCalendarApiService {

    @GET("calendar/v3/users/me/calendarList")
    suspend fun listCalendars(
        @Query("fields") fields: String = "items(id,summary,primary,accessRole)"
    ): CalendarListResponse

    @GET("calendar/v3/calendars/{calendarId}/events")
    suspend fun listEvents(
        @Path(value = "calendarId", encoded = true) calendarId: String,
        @Query("timeMin") timeMin: String,
        @Query("timeMax") timeMax: String,
        @Query("singleEvents") singleEvents: Boolean = true,
        @Query("orderBy") orderBy: String = "startTime",
        @Query("maxResults") maxResults: Int = 2500,
        @Query("pageToken") pageToken: String? = null,
        @Query("fields") fields: String = "nextPageToken,items(id,summary,description,start,end,recurringEventId,status)"
    ): CalendarEventsResponse
}
