package com.sky.calendarreflect.data.local

import android.content.Context
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleAuthHelper @Inject constructor(
    @ApplicationContext private val context: Context,
    private val tokenProvider: TokenProvider
) {
    private val authorizationClient = Identity.getAuthorizationClient(context)

    private val scopes = listOf(
        Scope("https://www.googleapis.com/auth/calendar.readonly"),
        Scope("https://www.googleapis.com/auth/tasks.readonly")
    )

    suspend fun authorizeScopes(accountEmail: String): AuthorizationResult {
        val request = AuthorizationRequest.builder()
            .setRequestedScopes(scopes)
            .build()
        return authorizationClient.authorize(request).await()
    }

    fun refreshAccessTokenSync(): String? {
        val email = tokenProvider.getAccountEmail() ?: return null
        return runBlocking {
            try {
                val result = authorizeScopes(email)
                result.accessToken
            } catch (e: Exception) {
                null
            }
        }
    }
}
