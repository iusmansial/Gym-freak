package com.example.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.core.model.ActivityLevel
import com.example.core.model.EquipmentAccess
import com.example.core.model.ExperienceLevel
import com.example.core.model.FitnessGoal
import com.example.core.model.ThemePolarity
import com.example.core.model.UnitSystem
import com.example.data.model.ThemeMode

/** Athlete biometrics, macro targets, and legacy-compatible preference fields. */
@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Athlete",
    val age: Int = 28,
    val isMale: Boolean = true,
    val heightCm: Double = 178.0,
    val currentWeightKg: Double = 76.0,
    val goal: String = FitnessGoal.BUILD_MUSCLE.name,
    val activityLevel: String = ActivityLevel.MODERATE.name,
    val unitSystem: String = UnitSystem.METRIC.name,
    val themeMode: String = ThemeMode.OBSIDIAN_VOLT.name,
    val restTimerVibrate: Boolean = true,
    val restTimerSound: Boolean = true,
    val workoutRemindersEnabled: Boolean = false,
    val defaultRestSeconds: Int = 90,
    val dailyCalorieTarget: Int = 2400,
    val proteinTargetG: Int = 160,
    val carbsTargetG: Int = 260,
    val fatTargetG: Int = 75,
    val waterTargetMl: Int = 2800,
    val hasCompletedOnboarding: Boolean = false,
    val experienceLevel: String = ExperienceLevel.INTERMEDIATE.name,
    val equipmentAccess: String = EquipmentAccess.FULL_GYM.name
) {
    fun goalEnum(): FitnessGoal = runCatching { FitnessGoal.valueOf(goal) }.getOrDefault(FitnessGoal.MAINTAIN)
    fun activityEnum(): ActivityLevel = runCatching { ActivityLevel.valueOf(activityLevel) }.getOrDefault(ActivityLevel.MODERATE)
    fun unitEnum(): UnitSystem = UnitSystem.fromStored(unitSystem)
    fun themeEnum(): ThemeMode = ThemeMode.fromStored(themeMode)
    fun polarityEnum(): ThemePolarity = ThemePolarity.fromStored(themeMode)
    fun experienceEnum(): ExperienceLevel = ExperienceLevel.fromStored(experienceLevel)
    fun equipmentAccessEnum(): EquipmentAccess = EquipmentAccess.fromStored(equipmentAccess)
}
