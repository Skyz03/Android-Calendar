package com.sky.calendarreflect.ui.theme

import androidx.compose.ui.graphics.Color

val Background = Color(0xFFF2F2F7)
val Surface = Color(0xFFFFFFFF)
val Accent = Color(0xFF5856D6)
val TextPrimary = Color(0xFF1C1C1E)
val TextSecondary = Color(0xFF8E8E93)
val TextTertiary = Color(0xFFC7C7CC)
val ColorPositive = Color(0xFF34C759)
val ColorWarning = Color(0xFFFF9500)
val ColorAlert = Color(0xFFFF3B30)

val CategoryHealth = Color(0xFF34D399)
val CategoryMeeting = Color(0xFF818CF8)
val CategoryWork = Color(0xFF60A5FA)
val CategoryLearning = Color(0xFFFBBF24)
val CategorySocial = Color(0xFFF472B6)
val CategoryFamily = Color(0xFFFB923C)
val CategoryAdmin = Color(0xFFA78BFA)
val CategoryOther = Color(0xFF94A3B8)

fun categoryColor(category: String): Color = when (category.lowercase()) {
    "health" -> CategoryHealth
    "meeting", "meetings" -> CategoryMeeting
    "work" -> CategoryWork
    "learning" -> CategoryLearning
    "social" -> CategorySocial
    "family" -> CategoryFamily
    "admin" -> CategoryAdmin
    else -> CategoryOther
}
