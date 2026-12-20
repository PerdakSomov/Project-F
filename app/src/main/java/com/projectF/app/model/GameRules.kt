package com.projectF.app.model

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

// ---- Numbers from the game design ----
const val BASE_LEVEL_XP = 500          // cost of level 1
const val XP_STEP_PER_LEVEL = 150      // every next level costs this much more
const val DAILY_TASKS_XP = 300         // all daily tasks done
const val QUEST_XP = 50                // each optional daily quest done
const val MISSED_DAYS_TO_WIPE = 2      // missed days in a row that wipe all progress
const val BASE_STAMINA = 100
const val STAMINA_PER_POINT = 5        // each point in Stamina (after the first one)

val RANKS = listOf("F", "E", "D", "C", "B", "A", "S", "SS", "SSS", "T", "Z")

/** XP needed to go from [level] to the next level: 500, 650, 800... */
fun xpForLevel(level: Int): Int = BASE_LEVEL_XP + XP_STEP_PER_LEVEL * (level - 1)

/** Rank changes every 10 levels. After Z: Z1 = level 110, Z2 = level 120... */
fun rankForLevel(level: Int): String {
    val index = level / 10
    return if (index < RANKS.size) RANKS[index] else "Z${index - (RANKS.size - 1)}"
}

/** Adds XP, handles several level-ups at once. Each level-up gives 1 free point. */
fun PlayerState.addXp(amount: Int): PlayerState {
    var newLevel = level
    var newXp = xp + amount
    var points = freePoints
    while (newXp >= xpForLevel(newLevel)) {
        newXp -= xpForLevel(newLevel)
        newLevel++
        points++
    }
    return copy(level = newLevel, xp = newXp, freePoints = points)
}

/** Spends one free point. Stamina also raises the stamina bar by 5. */
fun PlayerState.spendPoint(attribute: Attribute): PlayerState {
    if (freePoints <= 0) return this
    val bonus = if (attribute == Attribute.STAMINA) STAMINA_PER_POINT else 0
    return copy(
        stats = stats.plusOne(attribute),
        freePoints = freePoints - 1,
        currentStamina = currentStamina + bonus
    )
}

/** Adds to the total of one exercise (shown on the Profile screen). */
fun PlayerState.addTotal(exerciseId: String, amount: Int): PlayerState =
    copy(totals = totals + (exerciseId to (total(exerciseId) + amount)))

/**
 * Clock of the game. offsetMillis is the difference between the Firebase server and the phone,
 * set at login, so changing the time on the phone does not move the daily reset.
 */
object GameClock {
    @Volatile
    var offsetMillis: Long = 0L

    fun nowMillis(): Long = System.currentTimeMillis() + offsetMillis
}

/** Today's date in UTC. The daily reset happens when this date changes. */
fun utcToday(): LocalDate =
    Instant.ofEpochMilli(GameClock.nowMillis()).atZone(ZoneOffset.UTC).toLocalDate()

/**
 * Number of missed days in a row after a day change. A finished day resets the counter to 0,
 * a day off changes nothing, every other day without Finish adds 1.
 * When the result reaches MISSED_DAYS_TO_WIPE the player loses all progress.
 */
fun missedDaysAfter(
    lastDay: LocalDate,
    lastDayFinished: Boolean,
    newDay: LocalDate,
    daysOff: Set<DayOfWeek>,
    missedInRow: Int
): Int {
    var missed = missedInRow
    var day = lastDay
    var finished = lastDayFinished
    while (day.isBefore(newDay)) {
        if (finished) {
            missed = 0
        } else if (day.dayOfWeek !in daysOff) {
            missed++
        }
        finished = false
        day = day.plusDays(1)
    }
    return missed
}
