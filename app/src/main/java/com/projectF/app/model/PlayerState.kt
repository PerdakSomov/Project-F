package com.projectF.app.model

data class PlayerStats(
    val strength: Int = 1,
    val stamina: Int = 1,
    val agility: Int = 1,
    val intelligence: Int = 1,
    val sense: Int = 1
) {
    fun valueFor(attribute: Attribute): Int = when (attribute) {
        Attribute.STRENGTH -> strength
        Attribute.STAMINA -> stamina
        Attribute.AGILITY -> agility
        Attribute.INTELLIGENCE -> intelligence
        Attribute.SENSE -> sense
    }

    fun plusOne(attribute: Attribute): PlayerStats = when (attribute) {
        Attribute.STRENGTH -> copy(strength = strength + 1)
        Attribute.STAMINA -> copy(stamina = stamina + 1)
        Attribute.AGILITY -> copy(agility = agility + 1)
        Attribute.INTELLIGENCE -> copy(intelligence = intelligence + 1)
        Attribute.SENSE -> copy(sense = sense + 1)
    }
}

data class PlayerState(
    val nickname: String = "Player",
    val level: Int = 1,
    val xp: Int = 0,
    val hp: Int = 500,
    val maxHp: Int = 500,
    // Current value of the Stamina bar (not the Stamina attribute)
    val currentStamina: Int = BASE_STAMINA,
    val stats: PlayerStats = PlayerStats(),
    val freePoints: Int = 1,
    val streakDays: Int = 0,
    // Total done per exercise id (reps, km or seconds), shown on the Profile screen
    val totals: Map<String, Int> = emptyMap()
) {
    fun total(exerciseId: String): Int = totals[exerciseId] ?: 0

    val rank: String get() = rankForLevel(level)
    val xpToNextLevel: Int get() = xpForLevel(level)
    val maxStamina: Int get() = BASE_STAMINA + STAMINA_PER_POINT * (stats.stamina - 1)
}
