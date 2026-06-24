package com.sky.calendarreflect.data.api.google

import com.sky.calendarreflect.BuildConfig
import com.sky.calendarreflect.data.local.GoogleAuthHelper
import com.sky.calendarreflect.data.local.TokenProvider
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object GoogleApiClient {

    fun createCalendarService(tokenProvider: TokenProvider, authHelper: GoogleAuthHelper): GoogleCalendarApiService =
        buildRetrofit(tokenProvider, authHelper).create(GoogleCalendarApiService::class.java)

    fun createTasksService(tokenProvider: TokenProvider, authHelper: GoogleAuthHelper): GoogleTasksApiService =
        buildRetrofit(tokenProvider, authHelper).create(GoogleTasksApiService::class.java)

    private fun buildRetrofit(tokenProvider: TokenProvider, authHelper: GoogleAuthHelper): Retrofit {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
            else HttpLoggingInterceptor.Level.NONE
        }

        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val token = tokenProvider.getAccessToken()
                val req = chain.request().newBuilder().apply {
                    if (token != null) header("Authorization", "Bearer $token")
                }.build()
                chain.proceed(req)
            }
            .authenticator { _, response ->
                // Prevent infinite retry loop
                if (response.priorResponse != null) return@authenticator null
                val newToken = authHelper.refreshAccessTokenSync() ?: return@authenticator null
                tokenProvider.saveAccessToken(newToken)
                response.request.newBuilder()
                    .header("Authorization", "Bearer $newToken")
                    .build()
            }
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.GOOGLE_API_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
