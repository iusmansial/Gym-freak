package com.example.core.designsystem.icon

import androidx.compose.ui.graphics.vector.ImageVector
import com.example.core.model.MuscleGroup

/** Unified access point to Kinetiq's `24.dp` / `1.75.dp` geometric vector icon set. */
object KinetiqIcons {
    val Chest: ImageVector get() = WorkoutIcons.Chest
    val Back: ImageVector get() = WorkoutIcons.Back
    val Shoulders: ImageVector get() = WorkoutIcons.Shoulders
    val Arms: ImageVector get() = WorkoutIcons.Arms
    val Legs: ImageVector get() = WorkoutIcons.Legs
    val Core: ImageVector get() = WorkoutIcons.Core
    val Cardio: ImageVector get() = WorkoutIcons.Cardio
    val Running: ImageVector get() = WorkoutIcons.Running
    val Cycling: ImageVector get() = WorkoutIcons.Cycling
    val FullBody: ImageVector get() = WorkoutIcons.FullBody
    val Home: ImageVector get() = MetricIcons.Home
    val Profile: ImageVector get() = MetricIcons.Profile
    val Nutrition: ImageVector get() = MetricIcons.Nutrition
    val Calories: ImageVector get() = MetricIcons.Calories
    val Water: ImageVector get() = MetricIcons.Water
    val Weight: ImageVector get() = MetricIcons.Weight
    val Progress: ImageVector get() = MetricIcons.Progress
    val WorkoutComplete: ImageVector get() = MetricIcons.WorkoutComplete
    val RestTimer: ImageVector get() = MetricIcons.RestTimer

    fun forMuscleGroup(group: MuscleGroup): ImageVector = WorkoutIcons.forMuscleGroup(group)
}
