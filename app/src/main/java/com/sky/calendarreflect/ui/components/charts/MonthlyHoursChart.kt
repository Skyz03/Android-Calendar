package com.sky.calendarreflect.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import com.sky.calendarreflect.domain.model.Reflection
import com.sky.calendarreflect.ui.theme.Accent
import com.sky.calendarreflect.ui.theme.TextTertiary

@Composable
fun MonthlyHoursChart(reflections: List<Reflection>) {
    if (reflections.isEmpty()) return
    val maxHours = reflections.maxOf { it.totalHours }
    val peakId = reflections.maxByOrNull { it.totalHours }?.id
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
    ) {
        val barWidth = size.width / (reflections.size * 2f)
        reflections.forEachIndexed { i, reflection ->
            val barHeight = if (maxHours > 0) (reflection.totalHours / maxHours) * (size.height * 0.9f) else 0f
            val x = i * (barWidth * 2f) + barWidth / 2f
            drawRect(
                color = if (reflection.id == peakId) Accent else TextTertiary,
                topLeft = Offset(x, size.height - barHeight),
                size = Size(barWidth, barHeight)
            )
        }
    }
}
