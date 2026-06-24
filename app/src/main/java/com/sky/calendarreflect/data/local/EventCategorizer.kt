package com.sky.calendarreflect.data.local

object EventCategorizer {

    private val MEETING = setOf(
        "meeting", "meet", "sync", "standup", "stand-up", "1:1", "one-on-one",
        "call", "interview", "review", "retrospective", "retro", "planning",
        "demo", "presentation", "check-in", "kickoff", "debrief", "huddle",
        "scrum", "sprint", "townhall", "all hands", "conference", "briefing"
    )
    private val FOCUS = setOf(
        "focus", "deep work", "coding", "writing", "work block", "heads down",
        "no meetings", "maker time", "think", "draft", "design", "build",
        "implement", "develop", "debug", "research block", "study block"
    )
    private val LEARNING = setOf(
        "course", "class", "lecture", "workshop", "training", "seminar",
        "webinar", "study", "learn", "tutorial", "bootcamp", "certification",
        "lesson", "reading", "book club"
    )
    private val HEALTH = setOf(
        "gym", "workout", "yoga", "run", "running", "jog", "cycle", "cycling",
        "swim", "swimming", "fitness", "exercise", "pilates", "meditation",
        "doctor", "dentist", "therapy", "physiotherapy", "physio",
        "walk", "hike", "crossfit", "spin class"
    )
    private val FAMILY = setOf(
        "family", "kids", "school", "pickup", "drop off", "drop-off",
        "parent", "pediatrician", "soccer", "recital", "school play"
    )
    private val SOCIAL = setOf(
        "lunch", "dinner", "coffee", "drinks", "party", "happy hour",
        "catch up", "catch-up", "networking", "meetup", "date",
        "birthday", "celebration", "gathering"
    )
    private val ADMIN = setOf(
        "admin", "errand", "email", "expense", "report", "invoice",
        "tax", "bank", "paperwork", "filing", "hr", "onboarding",
        "travel", "flight", "hotel", "visa", "payroll"
    )

    fun categorize(title: String, description: String?): String {
        val text = "${title.lowercase()} ${(description ?: "").lowercase()}"
        return when {
            MEETING.any { text.contains(it) } -> "Meeting"
            FOCUS.any { text.contains(it) } -> "Focus"
            LEARNING.any { text.contains(it) } -> "Learning"
            HEALTH.any { text.contains(it) } -> "Health"
            FAMILY.any { text.contains(it) } -> "Family"
            SOCIAL.any { text.contains(it) } -> "Social"
            ADMIN.any { text.contains(it) } -> "Admin"
            else -> "Other"
        }
    }
}
