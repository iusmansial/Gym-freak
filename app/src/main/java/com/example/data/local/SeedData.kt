package com.example.data.local

import com.example.core.database.seed.SeedAssetLoader
import com.example.core.model.EquipmentAccess
import com.example.core.model.ExperienceLevel
import com.example.core.model.FitnessGoal

typealias TemplateRoutineSpec = com.example.core.model.TemplateRoutineSpec
typealias ProgramTemplate = com.example.core.model.ProgramTemplate

/** Legacy SeedData facade delegating cleanly to externalized `assets/seed` JSON via [SeedAssetLoader]. */
object SeedData {
    fun starterExercises(): List<ExerciseEntity> = SeedAssetLoader.starterExercises()
    fun starterFoods(): List<FoodItemEntity> = SeedAssetLoader.starterFoods()
    fun starterSavedMeals(): List<SavedMealEntity> = SeedAssetLoader.starterSavedMeals()
    fun starterDietPlan(): List<DietPlanDayEntity> = SeedAssetLoader.starterDietPlan()
    fun programTemplates(): List<ProgramTemplate> = SeedAssetLoader.programTemplates()

    fun recommendTemplateId(
        goal: FitnessGoal,
        level: ExperienceLevel,
        equipment: EquipmentAccess,
        daysPerWeek: Int
    ): String = SeedAssetLoader.recommendTemplateId(goal, level, equipment, daysPerWeek)
}
