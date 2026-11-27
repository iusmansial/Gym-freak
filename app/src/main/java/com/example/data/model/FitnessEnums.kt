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

enum class SessionStatus {
    ACTIVE,
    PAUSED,
    COMPLETED,
    CANCELLED
}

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

enum class ExperienceLevel(val label: String, val subtitle: String) {
    BEGINNER("Beginner", "0–6 months • Guided fundamentals"),
    INTERMEDIATE("Intermediate", "6–24 months • Progressive overload"),
    ADVANCED("Advanced", "2+ years • High volume & intensity");

    companion object {
        fun fromStored(raw: String?): ExperienceLevel =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: INTERMEDIATE
    }
}

enum class EquipmentAccess(val label: String, val subtitle: String) {
    FULL_GYM("Full Gym", "Barbells, cables, machines & dumbbells"),
    DUMBBELLS_HOME("Home Dumbbells", "Dumbbells, bench & bodyweight"),
    BODYWEIGHT_ONLY("Bodyweight", "Zero equipment calisthenics");

    companion object {
        fun fromStored(raw: String?): EquipmentAccess =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: FULL_GYM
    }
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
