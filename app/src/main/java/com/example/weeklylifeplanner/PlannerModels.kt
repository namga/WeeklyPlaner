package com.example.weeklylifeplanner

import androidx.compose.ui.graphics.Color

internal data class ActivityBlock(
    val id: String,
    val start: Int,
    val end: Int,
    val name: String,
    val emoji: String,
)

internal fun Int.clock(): String = "%02d:%02d".format((this / 60) % 24, this % 60)

internal val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

internal data class Prefs(
    val workStart: Int = 480,
    val sleepStart: Int = 1380,
    val sleepHours: Int = 8,
    val weekendWork: Boolean = false,
    val theme: String = "Fresh mint",
    val view: String = "Day agenda",
    val tracking: Boolean = true,
    val language: String = "English",
    val phoneLayout: Boolean = false,
)

internal val palettes = mapOf(
    "Fresh mint" to Color(0xFF168C75),
    "Sunny peach" to Color(0xFFE87945),
    "Sky blue" to Color(0xFF3979D6),
    "Lavender" to Color(0xFF8061D9),
    "Rose pink" to Color(0xFFD84F83),
)

internal fun plan(p: Prefs, seed: Int): List<List<ActivityBlock>> = List(days.size) { i ->
    val activities = mutableListOf<ActivityBlock>()

    fun add(start: Int, end: Int, name: String, emoji: String) {
        if (start < end) {
            activities += ActivityBlock("$i-$start-$name", start, end, name, emoji)
        }
    }

    add(420, 450, "Wake up & breakfast", "☀️")
    add(450, 480, "Morning routine", "🌿")

    if ((i < 5) || p.weekendWork) {
        val workStart = p.workStart
        add(workStart, workStart + 240, "Work", "💼")
        add(workStart + 240, workStart + 300, "Lunch", "🍽️")
        add(workStart + 300, workStart + 540, "Work", "💼")
        add(workStart + 540, workStart + 570, "Coffee & reset", "☕")
        add(1020, 1080, "Sport", "🏃")
        add(1080, 1140, "Personal time", "💗")
        add(1140, 1185, "Dinner", "🍴")
        add(1185, 1215, "Study / learning", "📚")

        val isMovieDay = ((i + seed) % 2) == 0
        add(
            1215,
            1350,
            if (isMovieDay) "Movie & relax" else "Free time",
            if (isMovieDay) "🎬" else "💜",
        )
        add(1350, p.sleepStart, "Wind down", "🌙")
    } else {
        add(480, 540, "Coffee & slow morning", "☕")
        add(540, 600, if (i == 5) "Outdoor activity" else "Study", if (i == 5) "🌲" else "📚")
        add(600, 660, if (i == 5) "Shopping" else "Outdoor activity", if (i == 5) "🛍️" else "🌳")
        add(660, 720, "Personal time", "💗")
        add(720, 780, "Lunch", "🍽️")
        add(780, 840, if (i == 5) "Sport" else "Study", if (i == 5) "🏃" else "📚")
        add(840, 900, "Personal time", "💗")
        add(900, 960, "Movie / outdoors", "🎬")
        add(960, 1020, "Personal time", "💗")
        add(1020, 1080, "Sport / walk", "🏃")
        add(1080, 1140, "Free time", "💜")
        add(1140, 1200, "Dinner", "🍴")
        add(1200, 1260, "Social / family", "👥")
        add(1260, 1350, "Relax & personal time", "💗")
        add(1350, p.sleepStart, "Wind down", "🌙")
    }

    activities += ActivityBlock("$i-sleep-late", p.sleepStart, 1440, "Sleep", "🌙")
    val sleepEnd = (p.sleepStart + (p.sleepHours * 60)) % 1440
    if (sleepEnd > 0) {
        activities += ActivityBlock("$i-sleep-early", 0, sleepEnd, "Sleep", "🌙")
    }

    activities.sortedBy(ActivityBlock::start)
}
