package com.example.data.model

typealias MuscleGroup = com.example.core.model.MuscleGroup
typealias Equipment = com.example.core.model.Equipment
typealias TrackingMode = com.example.core.model.TrackingMode
typealias MealType = com.example.core.model.MealType
typealias FoodCategory = com.example.core.model.FoodCategory
typealias FitnessGoal = com.example.core.model.FitnessGoal
typealias ActivityLevel = com.example.core.model.ActivityLevel
typealias UnitSystem = com.example.core.model.UnitSystem
typealias SessionStatus = com.example.core.model.SessionStatus
typealias SetType = com.example.core.model.SetType
typealias ExperienceLevel = com.example.core.model.ExperienceLevel
typealias EquipmentAccess = com.example.core.model.EquipmentAccess
typealias UnitConverter = com.example.core.common.UnitConverter

/** Legacy theme enum preserved during Strangler Fig transition until Stages 2 & 7 retire it. */
enum class ThemeMode(val label: String, val subtitle: String = "") {
    OBSIDIAN_VOLT("Obsidian Volt", "Electric chartreuse on deep midnight"),
    CARBON_EMBER("Carbon Ember", "Signal ember coral on matte onyx"),
    ARCTIC_MINT("Arctic Mint", "Nordic mint on abyss slate"),
    MIDNIGHT_COBALT("Midnight Cobalt", "Electric cobalt on indigo carbon"),
    LIGHT("Alabaster Studio", "Editorial ivory & crisp obsidian"),
    SYSTEM("System", "Match device dark/light");

    companion object {
        fun fromStored(raw: String?): ThemeMode {
            if (raw.isNullOrBlank()) return OBSIDIAN_VOLT
            if (raw.equals("DARK", ignoreCase = true)) return OBSIDIAN_VOLT
            return entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: OBSIDIAN_VOLT
        }
    }
}
