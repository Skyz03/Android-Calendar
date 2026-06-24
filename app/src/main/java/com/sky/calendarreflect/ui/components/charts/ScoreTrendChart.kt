package com.sky.calendarreflect.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.sky.calendarreflect.domain.model.Reflection
import com.sky.calendarreflect.ui.theme.Accent
import com.sky.calendarreflect.ui.theme.ColorAlert
import com.sky.calendarreflect.ui.theme.ColorWarning

@Composable
fun ScoreTrendChart(reflections: List<Reflection>) {
    if (reflections.size < 2) return
    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
    ) {
        val stepX = size.width / (reflections.size - 1).toFloat()
        // Reference lines at 70 and 40
        val y70 = size.height - (70f / 100f) * size.height * 0.9f
        val y40 = size.height - (40f / 100f) * size.height * 0.9f
        drawLine(ColorWarning, Offset(0f, y70), Offset(size.width, y70), strokeWidth = 1.5f, pathEffect = dash)
        drawLine(ColorAlert, Offset(0f, y40), Offset(size.width, y40), strokeWidth = 1.5f, pathEffect = dash)

        reflections.forEachIndexed { i, reflection ->
            if (i < reflections.size - 1) {
                val x1 = i * stepX
                val y1 = size.height - (reflection.score / 100f) * size.height * 0.9f
                val x2 = (i + 1) * stepX
                val y2 = size.height - (reflections[i + 1].score / 100f) * size.height * 0.9f
                drawLine(Accent, Offset(x1, y1), Offset(x2, y2), strokeWidth = 3f, cap = StrokeCap.Round)
            }
        }
    }
}
