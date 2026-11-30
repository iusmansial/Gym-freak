package com.example.core.database.seed

import android.content.Context
import com.example.core.database.entity.DietPlanDayEntity
import com.example.core.database.entity.ExerciseEntity
import com.example.core.database.entity.FoodItemEntity
import com.example.core.database.entity.SavedMealEntity
import com.example.core.model.EquipmentAccess
import com.example.core.model.ExperienceLevel
import com.example.core.model.FitnessGoal
import com.example.core.model.ProgramTemplate
import com.example.core.model.TemplateRoutineSpec
import com.example.core.model.TrackingMode
import java.io.File

/**
 * Loads offline starter catalogs lazily from `assets/seed` JSON files with in-memory caching.
 * Supports Android [Context.getAssets] and pure-JVM test classpaths seamlessly.
 */
object SeedAssetLoader {
    @Volatile private var exercisesCache: List<ExerciseEntity>? = null
    @Volatile private var foodsCache: List<FoodItemEntity>? = null
    @Volatile private var savedMealsCache: List<SavedMealEntity>? = null
    @Volatile private var dietPlanCache: List<DietPlanDayEntity>? = null
    @Volatile private var programsCache: List<ProgramTemplate>? = null

    fun starterExercises(context: Context? = null): List<ExerciseEntity> =
        exercisesCache ?: MinimalJsonParser.parseArray(readJson(context, "exercises.json")).map { m ->
            ExerciseEntity(
                name = m.str("name"),
                muscleGroup = m.str("muscleGroup"),
                equipment = m.str("equipment"),
                instructions = m.str("instructions"),
                defaultSets = m.int("defaultSets", 3),
                defaultReps = m.int("defaultReps", 10),
                defaultWeightKg = m.optDouble("defaultWeightKg"),
                defaultRestSeconds = m.int("defaultRestSeconds", 90),
                isBodyweight = m.bool("isBodyweight", false),
                isFavorite = m.bool("isFavorite", false),
                trackingMode = TrackingMode.fromStored(m.optStr("trackingMode")).name
            )
        }.also { exercisesCache = it }

    fun starterFoods(context: Context? = null): List<FoodItemEntity> =
        foodsCache ?: MinimalJsonParser.parseArray(readJson(context, "foods.json")).map { m ->
            FoodItemEntity(
                name = m.str("name"),
                category = m.str("category", "PROTEIN"),
                servingLabel = m.str("servingLabel", "100 g"),
                calories = m.int("calories", 0),
                proteinG = m.double("proteinG", 0.0),
                carbsG = m.double("carbsG", 0.0),
                fatG = m.double("fatG", 0.0),
                isFavorite = m.bool("isFavorite", false)
            )
        }.also { foodsCache = it }

    fun starterSavedMeals(context: Context? = null): List<SavedMealEntity> =
        savedMealsCache ?: MinimalJsonParser.parseArray(readJson(context, "saved_meals.json")).map { m ->
            SavedMealEntity(
                name = m.str("name"),
                mealType = m.str("mealType", "LUNCH"),
                description = m.str("description", ""),
                totalCalories = m.int("totalCalories", 0),
                totalProteinG = m.double("totalProteinG", 0.0),
                totalCarbsG = m.double("totalCarbsG", 0.0),
                totalFatG = m.double("totalFatG", 0.0),
                ingredientsSummary = m.str("ingredientsSummary", ""),
                isFavorite = m.bool("isFavorite", true)
            )
        }.also { savedMealsCache = it }

    fun starterDietPlan(context: Context? = null): List<DietPlanDayEntity> =
        dietPlanCache ?: MinimalJsonParser.parseArray(readJson(context, "diet_plan.json")).map { m ->
            DietPlanDayEntity(
                id = m.str("id"),
                dayOfWeek = m.int("dayOfWeek", 1),
                mealType = m.str("mealType", "LUNCH"),
                mealTitle = m.str("mealTitle"),
                ingredientsSummary = m.str("ingredientsSummary", ""),
                calories = m.int("calories", 0),
                proteinG = m.double("proteinG", 0.0),
                carbsG = m.double("carbsG", 0.0),
                fatG = m.double("fatG", 0.0)
            )
        }.also { dietPlanCache = it }

    @Suppress("UNCHECKED_CAST")
    fun programTemplates(context: Context? = null): List<ProgramTemplate> =
        programsCache ?: MinimalJsonParser.parseArray(readJson(context, "programs.json")).map { m ->
            val routinesRaw = (m["routines"] as? List<Any?>).orEmpty().mapNotNull { it as? Map<String, Any?> }
            val routines = routinesRaw.map { r ->
                val exRaw = (r["exercises"] as? List<Any?>).orEmpty().mapNotNull { it as? Map<String, Any?> }
                TemplateRoutineSpec(
                    name = r.str("name"),
                    focusTag = r.str("focusTag"),
                    exercises = exRaw.map { ex ->
                        Triple(
                            ex.str("name"),
                            ex.int("targetSets", 3) to ex.int("targetReps", 10),
                            ex.optDouble("targetWeightKg")
                        )
                    }
                )
            }
            val daysRaw = (m["weeklyDays"] as? Map<String, Any?>).orEmpty()
            val weeklyDays = daysRaw.entries.associate { (k, v) -> k.toInt() to v.toString() }
            ProgramTemplate(
                id = m.str("id"),
                name = m.str("name"),
                description = m.str("description"),
                daysPerWeek = m.int("daysPerWeek", 4),
                targetGoal = FitnessGoal.valueOf(m.str("targetGoal")),
                level = ExperienceLevel.valueOf(m.str("level")),
                equipmentAccess = EquipmentAccess.valueOf(m.str("equipmentAccess")),
                routines = routines,
                weeklyDays = weeklyDays
            )
        }.also { programsCache = it }

    fun recommendTemplateId(
        goal: FitnessGoal,
        level: ExperienceLevel,
        equipment: EquipmentAccess,
        daysPerWeek: Int
    ): String {
        if (equipment == EquipmentAccess.BODYWEIGHT_ONLY) return "bodyweight_3d"
        if (equipment == EquipmentAccess.DUMBBELLS_HOME) return "dumbbell_home_4d"
        if (daysPerWeek <= 3 || level == ExperienceLevel.BEGINNER) return "full_body_3d"
        if (daysPerWeek == 4 || goal == FitnessGoal.RECOMP) return "upper_lower_4d"
        return "ppl_upper_5d"
    }

    private fun readJson(context: Context?, fileName: String): String {
        val assetPath = "seed/$fileName"
        if (context != null) {
            runCatching {
                return context.assets.open(assetPath).bufferedReader(Charsets.UTF_8).use { it.readText() }
            }
        }
        SeedAssetLoader::class.java.classLoader?.getResourceAsStream(assetPath)?.use { stream ->
            return stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        }
        val candidates = listOf(
            File("app/src/main/assets/$assetPath"),
            File("src/main/assets/$assetPath")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Missing seed asset: $assetPath")
        return file.readText(Charsets.UTF_8)
    }

    private fun Map<String, Any?>.str(key: String, default: String = ""): String =
        (this[key] as? String) ?: default
    private fun Map<String, Any?>.optStr(key: String): String? = this[key] as? String
    private fun Map<String, Any?>.int(key: String, default: Int): Int =
        (this[key] as? Number)?.toInt() ?: default
    private fun Map<String, Any?>.double(key: String, default: Double): Double =
        (this[key] as? Number)?.toDouble() ?: default
    private fun Map<String, Any?>.optDouble(key: String): Double? = (this[key] as? Number)?.toDouble()
    private fun Map<String, Any?>.bool(key: String, default: Boolean): Boolean =
        (this[key] as? Boolean) ?: default
}
