package com.example.core.model

/** Anatomical muscle category driving library filtering, emblem icons, and weekly balance. */
enum class MuscleGroup(val label: String, val iconCategory: String) {
    CHEST("Chest", "chest"),
    BACK("Back", "back"),
    SHOULDERS("Shoulders", "shoulders"),
    BICEPS("Biceps", "arms"),
    TRICEPS("Triceps", "arms"),
    FOREARMS("Forearms", "arms"),
    QUADRICEPS("Quadriceps", "legs"),
    HAMSTRINGS("Hamstrings", "legs"),
    GLUTES("Glutes", "legs"),
    CALVES("Calves", "legs"),
    CORE("Core", "core"),
    CARDIO("Cardio", "cardio"),
    FULL_BODY("Full Body", "full_body")
}

/** Equipment type used for filtering exercises and barbell plate math. */
enum class Equipment(val label: String) {
    BARBELL("Barbell"),
    DUMBBELL("Dumbbell"),
    CABLE("Cable"),
    MACHINE("Machine"),
    BODYWEIGHT("Bodyweight"),
    KETTLEBELL("Kettlebell"),
    RESISTANCE_BAND("Band"),
    CARDIO_MACHINE("Cardio Machine")
}

/** Defines which telemetry columns GymSetRow renders for an exercise. */
enum class TrackingMode(val label: String) {
    WEIGHT_REPS("Weight & Reps"),
    BODYWEIGHT_REPS("Bodyweight Reps"),
    DURATION_SECONDS("Duration (Seconds)"),
    DISTANCE_TIME("Distance & Time");

    companion object {
        fun fromStored(raw: String?): TrackingMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: WEIGHT_REPS
    }
}

/** Lifecycle status of a tracked workout session. */
enum class SessionStatus {
    ACTIVE,
    PAUSED,
    COMPLETED,
    CANCELLED
}

/** Tactical classification for individual logged sets; warm-up sets are excluded from PRs/volume. */
enum class SetType(val shortTag: String, val label: String) {
    WORKING("W", "Working"),
    WARMUP("WU", "Warm-up"),
    DROP("D", "Drop Set"),
    FAILURE("F", "To Failure");

    companion object {
        fun fromStored(raw: String?): SetType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: WORKING
    }
}
