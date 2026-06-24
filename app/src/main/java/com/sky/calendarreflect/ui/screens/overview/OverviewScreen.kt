package com.sky.calendarreflect.ui.screens.overview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sky.calendarreflect.ui.components.CategoryAccordion
import com.sky.calendarreflect.ui.components.PeriodToggle
import com.sky.calendarreflect.ui.components.ReflectionCard
import com.sky.calendarreflect.ui.components.StatCard
import com.sky.calendarreflect.ui.components.SyncButton
import com.sky.calendarreflect.ui.components.charts.DayActivityChart
import com.sky.calendarreflect.ui.components.charts.TimeBreakdownChart
import com.sky.calendarreflect.ui.theme.Background

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OverviewScreen(viewModel: OverviewViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val syncing by viewModel.syncing.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var periodIndex by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Calendar Reflect", style = MaterialTheme.typography.titleLarge) },
                actions = { SyncButton(onClick = { viewModel.triggerSync() }, enabled = !syncing) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is OverviewUiState.Loading -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) { CircularProgressIndicator() }
            }
            is OverviewUiState.Syncing -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Fetching your calendar…", style = MaterialTheme.typography.bodySmall)
                }
            }
            is OverviewUiState.Error -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) { Text(text = state.message, color = MaterialTheme.colorScheme.error) }
            }
            is OverviewUiState.Success -> {
                val data = state.data
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { PeriodToggle(selectedIndex = periodIndex, onSelect = { periodIndex = it }) }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatCard("Total", "%.1fh".format(data.stats.totalHours), Modifier.weight(1f))
                            StatCard("Meetings", "%.1fh".format(data.stats.meetingHours), Modifier.weight(1f))
                            StatCard("Focus", "%.1fh".format(data.stats.focusHours), Modifier.weight(1f))
                        }
                    }
                    item { TimeBreakdownChart(data.stats.categoryBreakdown) }
                    item { DayActivityChart(data.stats.dailyHours) }
                    item { CategoryAccordion(data.stats.categoryBreakdown) }
                    data.latestReflection?.let { reflection ->
                        item { ReflectionCard(reflection) }
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}
