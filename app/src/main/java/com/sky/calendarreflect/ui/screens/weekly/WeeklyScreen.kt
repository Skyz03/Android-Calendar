package com.sky.calendarreflect.ui.screens.weekly

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sky.calendarreflect.ui.components.ReflectionCard
import com.sky.calendarreflect.ui.components.charts.HoursTrendChart
import com.sky.calendarreflect.ui.components.charts.ScoreTrendChart
import com.sky.calendarreflect.ui.theme.Background

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeeklyScreen(viewModel: WeeklyViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = Background,
        topBar = {
            TopAppBar(
                title = { Text("Weekly Reflections", style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is WeeklyUiState.Loading -> CircularProgressIndicator(modifier = Modifier.padding(padding))
            is WeeklyUiState.Error -> Text(state.message, modifier = Modifier.padding(padding))
            is WeeklyUiState.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { HoursTrendChart(state.reflections) }
                    item { ScoreTrendChart(state.reflections) }
                    items(state.reflections) { reflection ->
                        ReflectionCard(reflection)
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}
