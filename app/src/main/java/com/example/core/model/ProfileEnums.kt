package com.example.core.model

/** Primary athlete goal governing calorie offsets in Mifflin-St Jeor target estimation. */
enum class FitnessGoal(val label: String, val calorieDelta: Int) {
    LOSE_FAT("Fat Loss", -400),
    MAINTAIN("Maintain", 0),
    RECOMP("Body Recomp", -150),
    BUILD_MUSCLE("Build Muscle", 300)
}

/** Weekly non-exercise + training activity multiplier. */
enum class ActivityLevel(val label: String, val multiplier: Double) {
    SEDENTARY("Sedentary", 1.2),
    LIGHT("Lightly Active", 1.375),
    MODERATE("Moderately Active", 1.55),
    ACTIVE("Very Active", 1.725),
    ATHLETE("Athlete", 1.9)
}

/** Training age tier used for starter split recommendations. */
enum class ExperienceLevel(val label: String, val subtitle: String) {
    BEGINNER("Beginner", "0–6 months • Guided fundamentals"),
    INTERMEDIATE("Intermediate", "6–24 months • Progressive overload"),
    ADVANCED("Advanced", "2+ years • High volume & intensity");

    companion object {
        fun fromStored(raw: String?): ExperienceLevel =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: INTERMEDIATE
    }
}

/** Equipment environment available to the athlete. */
enum class EquipmentAccess(val label: String, val subtitle: String) {
    FULL_GYM("Full Gym", "Barbells, cables, machines & dumbbells"),
    DUMBBELLS_HOME("Home Dumbbells", "Dumbbells, bench & bodyweight"),
    BODYWEIGHT_ONLY("Bodyweight", "Zero equipment calisthenics");

    companion object {
        fun fromStored(raw: String?): EquipmentAccess =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: FULL_GYM
    }
}
