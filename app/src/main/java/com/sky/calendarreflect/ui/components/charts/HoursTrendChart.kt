package com.sky.calendarreflect.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.sky.calendarreflect.domain.model.Reflection
import com.sky.calendarreflect.ui.theme.Accent

@Composable
fun HoursTrendChart(reflections: List<Reflection>) {
    if (reflections.size < 2) return
    val maxHours = reflections.maxOf { it.totalHours }
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
    ) {
        val stepX = size.width / (reflections.size - 1).toFloat()
        reflections.forEachIndexed { i, reflection ->
            if (i < reflections.size - 1) {
                val x1 = i * stepX
                val y1 = size.height - (reflection.totalHours / maxHours) * size.height * 0.9f
                val x2 = (i + 1) * stepX
                val y2 = size.height - (reflections[i + 1].totalHours / maxHours) * size.height * 0.9f
                drawLine(
                    color = Accent,
                    start = Offset(x1, y1),
                    end = Offset(x2, y2),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
