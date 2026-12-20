package com.projectF.app.model

/** One exercise of a program. step = what "+" adds on the Daily screen AND the edit step. */
data class ExerciseDef(
    val id: String,
    val title: String,
    val target: Int,
    val unit: ItemUnit,
    val step: Int
)

data class WorkoutProgram(
    val id: String,
    val name: String,
    val description: String,
    val exercises: List<ExerciseDef>
)

fun ExerciseDef.toDailyItem() = DailyItem(
    id = id,
    title = title,
    current = 0,
    target = target,
    unit = unit,
    step = step
)

/** Changes the target of one exercise by one step up (+1) or down (-1). Never below one step. */
fun WorkoutProgram.adjusted(exerciseId: String, direction: Int): WorkoutProgram = copy(
    exercises = exercises.map { exercise ->
        if (exercise.id != exerciseId) {
            exercise
        } else {
            exercise.copy(
                target = (exercise.target + direction * exercise.step).coerceAtLeast(exercise.step)
            )
        }
    }
)

val CLASSIC_PROGRAM = WorkoutProgram(
    id = "classic",
    name = "Classic",
    description = "Push ups, sit ups, squats and an outdoor run.",
    exercises = listOf(
        ExerciseDef("pushups", "Diamond Pushups", 60, ItemUnit.REPS, 5),
        ExerciseDef("situps", "Sit Ups", 60, ItemUnit.REPS, 5),
        ExerciseDef("squats", "Squats", 80, ItemUnit.REPS, 5),
        ExerciseDef("run", "Outside Run (KM)", 2, ItemUnit.KM, 1)
    )
)

val CALISTHENICS_PROGRAM = WorkoutProgram(
    id = "calisthenics",
    name = "Calisthenics",
    description = "Bar and bodyweight strength: dips, push ups, pull ups and a handstand hold.",
    exercises = listOf(
        ExerciseDef("dips", "Dips", 30, ItemUnit.REPS, 5),
        ExerciseDef("pushups_floor", "Push Ups", 40, ItemUnit.REPS, 5),
        ExerciseDef("pullups", "Pull Ups", 60, ItemUnit.REPS, 5),
        // 300 seconds = 5 minutes
        ExerciseDef("handstand", "Wall Handstand Hold", 300, ItemUnit.SECONDS, 30)
    )
)

val DEFAULT_PROGRAMS = listOf(CLASSIC_PROGRAM, CALISTHENICS_PROGRAM)

/** Optional daily quests (50 XP each, paid as soon as a quest is done). Same for every program. */
val DEFAULT_QUESTS = listOf(
    DailyItem("water", "Drink Water (Liters)", 0, 2, ItemUnit.LITERS, 1),
    DailyItem("plank", "Hold A Plank (Minutes)", 0, 2, ItemUnit.MINUTES, 1),
    DailyItem("walk", "Go Out For A Walk (Minutes)", 0, 10, ItemUnit.MINUTES, 5),
    DailyItem("deed", "Do A Good Deed", 0, 1, ItemUnit.TIMES, 1),
    DailyItem("breathing", "Do Breathing Exercises", 0, 1, ItemUnit.TIMES, 1)
)
