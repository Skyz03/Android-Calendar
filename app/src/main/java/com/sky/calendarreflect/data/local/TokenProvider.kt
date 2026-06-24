package com.sky.calendarreflect.data.local

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenProvider @Inject constructor(@ApplicationContext context: Context) {

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "secure_prefs",
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)
    fun saveAccessToken(token: String) = prefs.edit().putString(KEY_ACCESS_TOKEN, token).apply()
    fun clearAccessToken() = prefs.edit().remove(KEY_ACCESS_TOKEN).apply()

    fun getAccountEmail(): String? = prefs.getString(KEY_ACCOUNT_EMAIL, null)
    fun saveAccountEmail(email: String) = prefs.edit().putString(KEY_ACCOUNT_EMAIL, email).apply()

    fun getUserEmail(): String? = prefs.getString(KEY_USER_EMAIL, null)
    fun saveUserEmail(email: String) = prefs.edit().putString(KEY_USER_EMAIL, email).apply()

    fun getUserName(): String? = prefs.getString(KEY_USER_NAME, null)
    fun saveUserName(name: String) = prefs.edit().putString(KEY_USER_NAME, name).apply()

    fun getUserImage(): String? = prefs.getString(KEY_USER_IMAGE, null)
    fun saveUserImage(image: String) = prefs.edit().putString(KEY_USER_IMAGE, image).apply()

    fun clearAll() = prefs.edit().clear().apply()

    companion object {
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_ACCOUNT_EMAIL = "account_email"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_IMAGE = "user_image"
    }
}
