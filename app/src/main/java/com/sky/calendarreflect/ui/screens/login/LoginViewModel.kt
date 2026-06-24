package com.sky.calendarreflect.ui.screens.login

import android.app.Activity
import android.content.Context
import android.content.IntentSender
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.sky.calendarreflect.data.local.GoogleAuthHelper
import com.sky.calendarreflect.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class LoginUiState {
    object Idle : LoginUiState()
    object Loading : LoginUiState()
    object Success : LoginUiState()
    // Needs user to approve Calendar scope via an Activity intent
    data class NeedsResolution(val intentSender: IntentSender) : LoginUiState()
    data class Error(val message: String) : LoginUiState()
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val googleAuthHelper: GoogleAuthHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    // Holds the signed-in email until scope authorization completes
    private var pendingEmail: String? = null
    private var pendingName: String? = null
    private var pendingImage: String? = null

    fun signInWithGoogle(context: Context, webClientId: String) {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            try {
                val credential = tryGetCredential(context, webClientId)
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)

                pendingEmail = googleIdTokenCredential.id
                pendingName = googleIdTokenCredential.displayName
                pendingImage = googleIdTokenCredential.profilePictureUri?.toString()

                authorizeCalendarScopes(googleIdTokenCredential.id)
            } catch (e: Exception) {
                _uiState.value = LoginUiState.Error(e.message ?: "Sign-in failed")
            }
        }
    }

    private suspend fun authorizeCalendarScopes(email: String) {
        try {
            val result = googleAuthHelper.authorizeScopes(email)
            if (result.hasResolution()) {
                // First time — user needs to grant Calendar + Tasks access
                _uiState.value = LoginUiState.NeedsResolution(result.pendingIntent!!.intentSender)
            } else {
                val accessToken = result.accessToken
                    ?: throw Exception("No access token returned from authorization")
                completeLogin(accessToken)
            }
        } catch (e: Exception) {
            _uiState.value = LoginUiState.Error("Calendar access required: ${e.message}")
        }
    }

    fun onAuthorizationResult(resultCode: Int) {
        if (resultCode == Activity.RESULT_OK) {
            viewModelScope.launch {
                try {
                    val email = pendingEmail ?: return@launch
                    val result = googleAuthHelper.authorizeScopes(email)
                    val accessToken = result.accessToken
                        ?: throw Exception("Authorization did not return an access token")
                    completeLogin(accessToken)
                } catch (e: Exception) {
                    _uiState.value = LoginUiState.Error(e.message ?: "Authorization failed")
                }
            }
        } else {
            _uiState.value = LoginUiState.Error("Calendar access was denied")
        }
    }

    private fun completeLogin(accessToken: String) {
        authRepository.saveSession(
            accessToken = accessToken,
            name = pendingName,
            email = pendingEmail,
            image = pendingImage
        )
        _uiState.value = LoginUiState.Success
    }

    private suspend fun tryGetCredential(
        context: Context,
        webClientId: String
    ): androidx.credentials.Credential {
        val credentialManager = CredentialManager.create(context)

        try {
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(
                    GetGoogleIdOption.Builder()
                        .setFilterByAuthorizedAccounts(true)
                        .setServerClientId(webClientId)
                        .build()
                ).build()
            return credentialManager.getCredential(context, request).credential
        } catch (_: NoCredentialException) {}

        try {
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(
                    GetGoogleIdOption.Builder()
                        .setFilterByAuthorizedAccounts(false)
                        .setServerClientId(webClientId)
                        .build()
                ).build()
            return credentialManager.getCredential(context, request).credential
        } catch (_: NoCredentialException) {}

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(GetSignInWithGoogleOption.Builder(webClientId).build())
            .build()
        return credentialManager.getCredential(context, request).credential
    }
}
