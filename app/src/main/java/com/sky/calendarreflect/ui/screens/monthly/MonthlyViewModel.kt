package com.sky.calendarreflect.ui.screens.monthly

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

sealed class MonthlyUiState {
    object Loading : MonthlyUiState()
    data class Success(val reflections: List<Reflection>) : MonthlyUiState()
    data class Error(val message: String) : MonthlyUiState()
}

@HiltViewModel
class MonthlyViewModel @Inject constructor(
    private val getReflectionsUseCase: GetReflectionsUseCase,
    private val triggerSyncUseCase: TriggerSyncUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<MonthlyUiState>(MonthlyUiState.Loading)
    val uiState: StateFlow<MonthlyUiState> = _uiState.asStateFlow()

    init { observeReflections() }

    private fun observeReflections() {
        viewModelScope.launch {
            getReflectionsUseCase("monthly")
                .catch { _uiState.value = MonthlyUiState.Error(it.message ?: "Error") }
                .collect { _uiState.value = MonthlyUiState.Success(it) }
        }
    }

    fun sync() {
        viewModelScope.launch {
            try { triggerSyncUseCase() } catch (_: Exception) {}
        }
    }
}
