package com.sky.calendarreflect.ui.components

import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun PeriodToggle(selectedIndex: Int, onSelect: (Int) -> Unit) {
    TabRow(selectedTabIndex = selectedIndex) {
        Tab(selected = selectedIndex == 0, onClick = { onSelect(0) }, text = { Text("Week") })
        Tab(selected = selectedIndex == 1, onClick = { onSelect(1) }, text = { Text("Month") })
    }
}
