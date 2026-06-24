package com.sky.calendarreflect.ui.screens.weekly

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sky.calendarreflect.domain.model.Reflection
import com.sky.calendarreflect.domain.usecase.GetReflectionsUseCase
import com.sky.calendarreflect.domain.usecase.TriggerSyncUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class WeeklyUiState {
    object Loading : WeeklyUiState()
    data class Success(val reflections: List<Reflection>) : WeeklyUiState()
    data class Error(val message: String) : WeeklyUiState()
}

@HiltViewModel
class WeeklyViewModel @Inject constructor(
    private val getReflectionsUseCase: GetReflectionsUseCase,
    private val triggerSyncUseCase: TriggerSyncUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<WeeklyUiState>(WeeklyUiState.Loading)
    val uiState: StateFlow<WeeklyUiState> = _uiState.asStateFlow()

    init { observeReflections() }

    private fun observeReflections() {
        viewModelScope.launch {
            getReflectionsUseCase("weekly")
                .catch { _uiState.value = WeeklyUiState.Error(it.message ?: "Error") }
                .collect { _uiState.value = WeeklyUiState.Success(it) }
        }
    }

    fun sync() {
        viewModelScope.launch {
            try { triggerSyncUseCase() } catch (_: Exception) {}
        }
    }
}
