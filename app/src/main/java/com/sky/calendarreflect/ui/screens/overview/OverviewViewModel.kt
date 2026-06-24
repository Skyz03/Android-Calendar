package com.sky.calendarreflect.ui.screens.overview

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sky.calendarreflect.data.local.dao.EventDao
import com.sky.calendarreflect.data.repository.ReflectionRepository
import com.sky.calendarreflect.domain.model.OverviewData
import com.sky.calendarreflect.domain.usecase.TriggerSyncUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class OverviewUiState {
    object Loading : OverviewUiState()
    object Syncing : OverviewUiState()
    data class Success(val data: OverviewData) : OverviewUiState()
    data class Error(val message: String) : OverviewUiState()
}

@HiltViewModel
class OverviewViewModel @Inject constructor(
    private val reflectionRepository: ReflectionRepository,
    private val triggerSyncUseCase: TriggerSyncUseCase,
    private val eventDao: EventDao
) : ViewModel() {

    private val _uiState = MutableStateFlow<OverviewUiState>(OverviewUiState.Loading)
    val uiState: StateFlow<OverviewUiState> = _uiState.asStateFlow()

    private val _syncing = MutableStateFlow(false)
    val syncing: StateFlow<Boolean> = _syncing.asStateFlow()

    init {
        viewModelScope.launch {
            if (eventDao.getCount() == 0) {
                // First launch — auto-sync before showing data
                syncAndLoad()
            } else {
                loadOverview()
            }
        }
    }

    fun loadOverview() {
        viewModelScope.launch {
            _uiState.value = OverviewUiState.Loading
            try {
                val data = reflectionRepository.getOverview()
                Log.d("Overview", "totalHours=${data.stats.totalHours} events fetched from DB")
                _uiState.value = OverviewUiState.Success(data)
            } catch (e: Exception) {
                Log.e("Overview", "loadOverview failed", e)
                _uiState.value = OverviewUiState.Error(e.message ?: "Failed to load overview")
            }
        }
    }

    fun triggerSync() {
        viewModelScope.launch { syncAndLoad() }
    }

    private suspend fun syncAndLoad() {
        _uiState.value = OverviewUiState.Syncing
        _syncing.value = true
        try {
            triggerSyncUseCase()
            val data = reflectionRepository.getOverview()
            Log.d("Overview", "Sync done — totalHours=${data.stats.totalHours}")
            _uiState.value = OverviewUiState.Success(data)
        } catch (e: Exception) {
            Log.e("Overview", "sync failed", e)
            _uiState.value = OverviewUiState.Error(e.message ?: "Sync failed")
        } finally {
            _syncing.value = false
        }
    }
}
