package com.sky.calendarreflect.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import com.sky.calendarreflect.ui.theme.categoryColor

@Composable
fun TimeBreakdownChart(categoryBreakdown: Map<String, Float>) {
    if (categoryBreakdown.isEmpty()) return
    val total = categoryBreakdown.values.sum()
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        val diameter = minOf(size.width, size.height) * 0.8f
        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
        var startAngle = -90f
        categoryBreakdown.entries.forEach { (category, hours) ->
            val sweep = (hours / total) * 360f
            drawArc(
                color = categoryColor(category),
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = true,
                topLeft = topLeft,
                size = Size(diameter, diameter)
            )
            startAngle += sweep
        }
    }
}
