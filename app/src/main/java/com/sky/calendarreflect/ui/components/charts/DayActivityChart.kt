package com.sky.calendarreflect.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import com.sky.calendarreflect.ui.theme.Accent

@Composable
fun DayActivityChart(dailyHours: Map<String, Float>) {
    if (dailyHours.isEmpty()) return
    val maxHours = dailyHours.values.maxOrNull() ?: return
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
    ) {
        val barWidth = size.width / (days.size * 2f)
        days.forEachIndexed { i, day ->
            val hours = dailyHours[day] ?: 0f
            val barHeight = if (maxHours > 0) (hours / maxHours) * (size.height * 0.8f) else 0f
            val x = i * (barWidth * 2f) + barWidth / 2f
            drawRect(
                color = Accent,
                topLeft = Offset(x, size.height - barHeight),
                size = Size(barWidth, barHeight)
            )
        }
    }
}
