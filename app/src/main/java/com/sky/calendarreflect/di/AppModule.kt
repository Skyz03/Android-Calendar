package com.sky.calendarreflect.di

import android.content.Context
import androidx.room.Room
import com.sky.calendarreflect.data.api.google.GoogleApiClient
import com.sky.calendarreflect.data.api.google.GoogleCalendarApiService
import com.sky.calendarreflect.data.api.google.GoogleTasksApiService
import com.sky.calendarreflect.data.local.AppDatabase
import com.sky.calendarreflect.data.local.GoogleAuthHelper
import com.sky.calendarreflect.data.local.TokenProvider
import com.sky.calendarreflect.data.local.dao.EventDao
import com.sky.calendarreflect.data.local.dao.ReflectionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "calendar_reflect_db").build()

    @Provides
    fun provideReflectionDao(db: AppDatabase): ReflectionDao = db.reflectionDao()

    @Provides
    fun provideEventDao(db: AppDatabase): EventDao = db.eventDao()

    @Provides
    @Singleton
    fun provideGoogleCalendarApiService(
        tokenProvider: TokenProvider,
        authHelper: GoogleAuthHelper
    ): GoogleCalendarApiService = GoogleApiClient.createCalendarService(tokenProvider, authHelper)

    @Provides
    @Singleton
    fun provideGoogleTasksApiService(
        tokenProvider: TokenProvider,
        authHelper: GoogleAuthHelper
    ): GoogleTasksApiService = GoogleApiClient.createTasksService(tokenProvider, authHelper)
}
