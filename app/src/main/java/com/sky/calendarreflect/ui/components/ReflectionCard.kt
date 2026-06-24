package com.sky.calendarreflect.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sky.calendarreflect.domain.model.Reflection
import com.sky.calendarreflect.ui.theme.Accent
import com.sky.calendarreflect.ui.theme.Surface
import com.sky.calendarreflect.ui.theme.TextSecondary

@Composable
fun ReflectionCard(reflection: Reflection, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = reflection.periodStart,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Score: ${reflection.score}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Accent
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = reflection.summary, style = MaterialTheme.typography.bodyLarge)
            if (reflection.insights.highlights.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                reflection.insights.highlights.forEach { highlight ->
                    Text(text = "• $highlight", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }
    }
}
