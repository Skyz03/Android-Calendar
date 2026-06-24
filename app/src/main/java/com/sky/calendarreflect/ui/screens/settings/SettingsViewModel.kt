package com.sky.calendarreflect.ui.screens.settings

import androidx.lifecycle.ViewModel
import com.sky.calendarreflect.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    val userName get() = authRepository.getUserName()
    val userEmail get() = authRepository.getUserEmail()
    val userImage get() = authRepository.getUserImage()

    fun signOut() = authRepository.signOut()
}
