package com.example.data.model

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

enum class MealType(val label: String, val order: Int) {
    BREAKFAST("Breakfast", 0),
    LUNCH("Lunch", 1),
    DINNER("Dinner", 2),
    SNACK("Snacks", 3)
}

enum class FoodCategory(val label: String) {
    PROTEIN("Protein"),
    CARBS("Grains & Carbs"),
    FRUIT("Fruit"),
    VEGETABLE("Vegetables"),
    DAIRY("Dairy"),
    FATS("Healthy Fats"),
    SNACK("Snacks"),
    BEVERAGE("Beverages"),
    MEAL("Complete Meals")
}

enum class FitnessGoal(val label: String, val calorieDelta: Int) {
    LOSE_FAT("Fat Loss", -400),
    MAINTAIN("Maintain", 0),
    RECOMP("Body Recomp", -150),
    BUILD_MUSCLE("Build Muscle", 300)
}

enum class ActivityLevel(val label: String, val multiplier: Double) {
    SEDENTARY("Sedentary", 1.2),
    LIGHT("Lightly Active", 1.375),
    MODERATE("Moderately Active", 1.55),
    ACTIVE("Very Active", 1.725),
    ATHLETE("Athlete", 1.9)
}

enum class UnitSystem(val label: String, val weightUnit: String, val lengthUnit: String, val volumeUnit: String) {
    METRIC("Metric (kg, cm, ml)", "kg", "cm", "ml"),
    IMPERIAL("Imperial (lb, in, oz)", "lb", "in", "oz")
}

enum class ThemeMode(val label: String) {
    DARK("Obsidian Dark"),
    LIGHT("Alabaster Light"),
    SYSTEM("System Default")
}

enum class SessionStatus {
    ACTIVE,
    PAUSED,
    COMPLETED,
    CANCELLED
}

object UnitConverter {
    const val KG_TO_LB = 2.20462
    const val CM_TO_IN = 0.393701
    const val ML_TO_OZ = 0.033814

    fun formatWeight(kg: Double, unitSystem: UnitSystem): String {
        return if (unitSystem == UnitSystem.METRIC) {
            val formatted = if (kg % 1.0 == 0.0) kg.toInt().toString() else String.format("%.1f", kg)
            "$formatted kg"
        } else {
            val lb = kg * KG_TO_LB
            val formatted = String.format("%.1f", lb)
            "$formatted lb"
        }
    }

    fun displayWeightValue(kg: Double, unitSystem: UnitSystem): Double {
        return if (unitSystem == UnitSystem.METRIC) kg else (kg * KG_TO_LB)
    }

    fun toKg(displayValue: Double, unitSystem: UnitSystem): Double {
        return if (unitSystem == UnitSystem.METRIC) displayValue else (displayValue / KG_TO_LB)
    }

    fun formatLength(cm: Double, unitSystem: UnitSystem): String {
        return if (unitSystem == UnitSystem.METRIC) {
            "${String.format("%.1f", cm)} cm"
        } else {
            "${String.format("%.1f", cm * CM_TO_IN)} in"
        }
    }

    fun toCm(displayValue: Double, unitSystem: UnitSystem): Double {
        return if (unitSystem == UnitSystem.METRIC) displayValue else (displayValue / CM_TO_IN)
    }

    fun formatWater(ml: Int, unitSystem: UnitSystem): String {
        return if (unitSystem == UnitSystem.METRIC) {
            if (ml >= 1000) "${String.format("%.2f", ml / 1000.0)} L" else "$ml ml"
        } else {
            "${String.format("%.1f", ml * ML_TO_OZ)} oz"
        }
    }
}
