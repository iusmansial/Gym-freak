package com.example.core.backup

import com.example.core.database.entity.BodyProgressEntity
import com.example.core.database.entity.DietPlanDayEntity
import com.example.core.database.entity.FoodItemEntity
import com.example.core.database.entity.MealLogEntity
import com.example.core.database.entity.SavedMealEntity
import com.example.core.database.entity.WaterLogEntity
import org.json.JSONObject

/** Parses nutrition, hydration, and body progress tables safely in memory. */
internal object JsonBackupNutritionParser {

    fun parseFoods(root: JSONObject): List<FoodItemEntity> = mapArray(root, "foods") { o ->
        FoodItemEntity(
            id = o.optLong("id", 0),
            name = o.getString("name"),
            category = o.optString("category", "MEAL"),
            servingLabel = o.optString("servingLabel", "100 g"),
            calories = o.optInt("calories", 0),
            proteinG = o.optDouble("proteinG", 0.0),
            carbsG = o.optDouble("carbsG", 0.0),
            fatG = o.optDouble("fatG", 0.0),
            isCustom = o.optBoolean("isCustom", false),
            isFavorite = o.optBoolean("isFavorite", false),
            lastUsedAtMillis = o.optLong("lastUsedAtMillis", 0L),
            usageCount = o.optInt("usageCount", 0)
        )
    }

    fun parseMealLogs(root: JSONObject): List<MealLogEntity> = mapArray(root, "mealLogs") { o ->
        MealLogEntity(
            id = o.optLong("id", 0),
            dateIso = o.getString("dateIso"),
            mealType = o.getString("mealType"),
            foodName = o.getString("foodName"),
            servingLabel = o.optString("servingLabel", "1 serving"),
            quantity = o.optDouble("quantity", 1.0),
            calories = o.optInt("calories", 0),
            proteinG = o.optDouble("proteinG", 0.0),
            carbsG = o.optDouble("carbsG", 0.0),
            fatG = o.optDouble("fatG", 0.0),
            loggedAtMillis = o.optLong("loggedAtMillis", System.currentTimeMillis())
        )
    }

    fun parseSavedMeals(root: JSONObject): List<SavedMealEntity> = mapArray(root, "savedMeals") { o ->
        SavedMealEntity(
            id = o.optLong("id", 0),
            name = o.getString("name"),
            mealType = o.optString("mealType", "LUNCH"),
            description = o.optString("description", ""),
            totalCalories = o.optInt("totalCalories", 0),
            totalProteinG = o.optDouble("totalProteinG", 0.0),
            totalCarbsG = o.optDouble("totalCarbsG", 0.0),
            totalFatG = o.optDouble("totalFatG", 0.0),
            ingredientsSummary = o.optString("ingredientsSummary", ""),
            isFavorite = o.optBoolean("isFavorite", true),
            lastUsedAtMillis = o.optLong("lastUsedAtMillis", 0L),
            usageCount = o.optInt("usageCount", 0)
        )
    }

    fun parseDietPlanDays(root: JSONObject): List<DietPlanDayEntity> = mapArray(root, "dietPlanDays") { o ->
        DietPlanDayEntity(
            id = o.getString("id"),
            dayOfWeek = o.getInt("dayOfWeek"),
            mealType = o.getString("mealType"),
            mealTitle = o.getString("mealTitle"),
            ingredientsSummary = o.optString("ingredientsSummary", ""),
            calories = o.optInt("calories", 0),
            proteinG = o.optDouble("proteinG", 0.0),
            carbsG = o.optDouble("carbsG", 0.0),
            fatG = o.optDouble("fatG", 0.0)
        )
    }

    fun parseWaterLogs(root: JSONObject): List<WaterLogEntity> = mapArray(root, "waterLogs") { o ->
        WaterLogEntity(
            id = o.optLong("id", 0),
            dateIso = o.getString("dateIso"),
            amountMl = o.optInt("amountMl", 250),
            timestampMillis = o.optLong("timestampMillis", System.currentTimeMillis())
        )
    }

    fun parseBodyProgress(
        root: JSONObject,
        photoVaultManager: PhotoVaultManager?
    ): List<BodyProgressEntity> = mapArray(root, "bodyProgress") { o ->
        val fileName = o.optNullableString("photoFileName")
        val resolvedPhotoPath = photoVaultManager?.resolveExistingPhotoPath(fileName)
        BodyProgressEntity(
            id = o.optLong("id", 0),
            dateIso = o.getString("dateIso"),
            weightKg = o.optNullableDouble("weightKg"),
            bodyFatPct = o.optNullableDouble("bodyFatPct"),
            chestCm = o.optNullableDouble("chestCm"),
            waistCm = o.optNullableDouble("waistCm"),
            armCm = o.optNullableDouble("armCm"),
            legCm = o.optNullableDouble("legCm"),
            notes = o.optString("notes", ""),
            photoPath = resolvedPhotoPath,
            recordedAtMillis = o.optLong("recordedAtMillis", System.currentTimeMillis())
        )
    }
}
