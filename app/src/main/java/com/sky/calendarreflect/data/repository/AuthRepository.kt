package com.sky.calendarreflect.data.repository

import com.sky.calendarreflect.data.local.TokenProvider
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val tokenProvider: TokenProvider
) {
    fun isLoggedIn(): Boolean = tokenProvider.getAccessToken() != null

    fun saveSession(accessToken: String, name: String?, email: String?, image: String?) {
        tokenProvider.saveAccessToken(accessToken)
        email?.let {
            tokenProvider.saveUserEmail(it)
            tokenProvider.saveAccountEmail(it)
        }
        name?.let { tokenProvider.saveUserName(it) }
        image?.let { tokenProvider.saveUserImage(it) }
    }

    fun signOut() = tokenProvider.clearAll()

    fun getUserName(): String? = tokenProvider.getUserName()
    fun getUserEmail(): String? = tokenProvider.getUserEmail()
    fun getUserImage(): String? = tokenProvider.getUserImage()
}
