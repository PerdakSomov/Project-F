package com.projectF.app.model

import java.time.DayOfWeek

/**
 * Everything that is stored in the cloud for one player.
 * toMap / fromMap turn it into plain values that Firestore understands.
 */
data class SavedGame(
    val player: PlayerState,
    val daysOff: Set<DayOfWeek>,
    val anonymous: Boolean,
    val onboardingDone: Boolean,
    val lastNicknameChange: Long?,
    val missedInRow: Int,
    val equippedId: String,
    /** programId -> exerciseId -> target (the player's own reps/time settings) */
    val programTargets: Map<String, Map<String, Int>>,
    /** UTC date of today's tasks, "yyyy-MM-dd" */
    val day: String,
    val finishedToday: Boolean,
    /** Program that today's tasks belong to (can differ from equippedId until tomorrow) */
    val tasksProgramId: String,
    val taskCurrent: Map<String, Int>,
    val taskTarget: Map<String, Int>,
    val questCurrent: Map<String, Int>
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "nickname" to player.nickname,
        "level" to player.level,
        "xp" to player.xp,
        "hp" to player.hp,
        "currentStamina" to player.currentStamina,
        "freePoints" to player.freePoints,
        "streakDays" to player.streakDays,
        "stats" to mapOf(
            "strength" to player.stats.strength,
            "stamina" to player.stats.stamina,
            "agility" to player.stats.agility,
            "intelligence" to player.stats.intelligence,
            "sense" to player.stats.sense
        ),
        "totals" to player.totals,
        "daysOff" to daysOff.map { it.name },
        "anonymous" to anonymous,
        "onboardingDone" to onboardingDone,
        "lastNicknameChange" to lastNicknameChange,
        "missedInRow" to missedInRow,
        "equippedId" to equippedId,
        "programTargets" to programTargets,
        "day" to day,
        "finishedToday" to finishedToday,
        "tasksProgramId" to tasksProgramId,
        "taskCurrent" to taskCurrent,
        "taskTarget" to taskTarget,
        "questCurrent" to questCurrent
    )

    companion object {
        /** A brand new player. */
        fun fresh(nickname: String, day: String) = SavedGame(
            player = PlayerState(nickname = nickname),
            daysOff = emptySet(),
            anonymous = false,
            onboardingDone = false,
            lastNicknameChange = null,
            missedInRow = 0,
            equippedId = CLASSIC_PROGRAM.id,
            programTargets = programTargetsOf(DEFAULT_PROGRAMS),
            day = day,
            finishedToday = false,
            tasksProgramId = CLASSIC_PROGRAM.id,
            taskCurrent = emptyMap(),
            taskTarget = emptyMap(),
            questCurrent = emptyMap()
        )

        fun fromMap(data: Map<String, Any?>): SavedGame {
            val stats = data["stats"].asMap()
            val player = PlayerState(
                nickname = data["nickname"] as? String ?: "Player",
                level = data["level"].asInt(1),
                xp = data["xp"].asInt(0),
                hp = data["hp"].asInt(500),
                currentStamina = data["currentStamina"].asInt(BASE_STAMINA),
                stats = PlayerStats(
                    strength = stats["strength"].asInt(1),
                    stamina = stats["stamina"].asInt(1),
                    agility = stats["agility"].asInt(1),
                    intelligence = stats["intelligence"].asInt(1),
                    sense = stats["sense"].asInt(1)
                ),
                freePoints = data["freePoints"].asInt(0),
                streakDays = data["streakDays"].asInt(0),
                totals = data["totals"].asIntMap()
            )
            val daysOff = (data["daysOff"] as? List<*>)
                ?.mapNotNull { name -> runCatching { DayOfWeek.valueOf(name as String) }.getOrNull() }
                ?.toSet()
                ?: emptySet()
            return SavedGame(
                player = player,
                daysOff = daysOff,
                anonymous = data["anonymous"] as? Boolean ?: false,
                onboardingDone = data["onboardingDone"] as? Boolean ?: false,
                lastNicknameChange = (data["lastNicknameChange"] as? Number)?.toLong(),
                missedInRow = data["missedInRow"].asInt(0),
                equippedId = data["equippedId"] as? String ?: CLASSIC_PROGRAM.id,
                programTargets = data["programTargets"].asMap().mapValues { it.value.asIntMap() },
                day = data["day"] as? String ?: "",
                finishedToday = data["finishedToday"] as? Boolean ?: false,
                tasksProgramId = data["tasksProgramId"] as? String ?: CLASSIC_PROGRAM.id,
                taskCurrent = data["taskCurrent"].asIntMap(),
                taskTarget = data["taskTarget"].asIntMap(),
                questCurrent = data["questCurrent"].asIntMap()
            )
        }
    }
}

// ---- small helpers for reading Firestore values (numbers can come back as Long or Double) ----

private fun Any?.asInt(default: Int): Int = (this as? Number)?.toInt() ?: default

@Suppress("UNCHECKED_CAST")
private fun Any?.asMap(): Map<String, Any?> = (this as? Map<String, Any?>) ?: emptyMap()

private fun Any?.asIntMap(): Map<String, Int> = asMap().mapValues { it.value.asInt(0) }

// ---- rebuilding the live lists from saved values ----

/** The default programs with the player's own reps/time targets applied. */
fun programsWithTargets(targets: Map<String, Map<String, Int>>): List<WorkoutProgram> =
    DEFAULT_PROGRAMS.map { program ->
        program.copy(
            exercises = program.exercises.map { exercise ->
                exercise.copy(target = targets[program.id]?.get(exercise.id) ?: exercise.target)
            }
        )
    }

fun programTargetsOf(programs: List<WorkoutProgram>): Map<String, Map<String, Int>> =
    programs.associate { program ->
        program.id to program.exercises.associate { exercise -> exercise.id to exercise.target }
    }

fun buildTasks(
    programId: String,
    current: Map<String, Int>,
    target: Map<String, Int>
): List<DailyItem> {
    val program = DEFAULT_PROGRAMS.firstOrNull { it.id == programId } ?: CLASSIC_PROGRAM
    return program.exercises.map { exercise ->
        exercise.toDailyItem().copy(
            current = current[exercise.id] ?: 0,
            target = target[exercise.id] ?: exercise.target
        )
    }
}

fun buildQuests(current: Map<String, Int>): List<DailyItem> =
    DEFAULT_QUESTS.map { quest -> quest.copy(current = current[quest.id] ?: 0) }
