package com.projectF.app.model

/** The five character attributes that can be upgraded with free points. */
enum class Attribute(val label: String) {
    STRENGTH("STRENGTH"),
    STAMINA("STAMINA"),
    AGILITY("AGILITY"),
    INTELLIGENCE("INTELLIGENCE"),
    SENSE("SENSE")
}

enum class ItemUnit { REPS, SECONDS, KM, MINUTES, LITERS, TIMES }

/** Text for a value in its unit, e.g. 300 SECONDS -> "5:00", 2 KM -> "2 km". */
fun formatAmount(value: Int, unit: ItemUnit): String = when (unit) {
    ItemUnit.REPS, ItemUnit.TIMES -> "$value"
    ItemUnit.SECONDS -> "${value / 60}:${(value % 60).toString().padStart(2, '0')}"
    ItemUnit.KM -> "$value km"
    ItemUnit.MINUTES -> "$value min"
    ItemUnit.LITERS -> "$value L"
}

/**
 * One line of the Daily Task or Daily Quest list, e.g. "Sit Ups 12 / 60".
 * step = how much one press of "+" adds.
 */
data class DailyItem(
    val id: String,
    val title: String,
    val current: Int,
    val target: Int,
    val unit: ItemUnit = ItemUnit.REPS,
    val step: Int = 1
) {
    val isDone: Boolean get() = current >= target
}

data class LeaderboardEntry(
    val position: Int,
    val nickname: String,
    val level: Int
)
