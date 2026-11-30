package com.example.core.database.repository

import com.example.core.database.dao.DailyCalorieSummary
import com.example.core.database.dao.DailyWaterSummary
import com.example.core.database.dao.NutritionDao
import com.example.core.database.entity.DietPlanDayEntity
import com.example.core.database.entity.FoodItemEntity
import com.example.core.database.entity.MealLogEntity
import com.example.core.database.entity.SavedMealEntity
import com.example.core.database.entity.WaterLogEntity
import com.example.core.model.MealType
import kotlinx.coroutines.flow.Flow
import kotlin.math.roundToInt

/** Repository managing food catalog, meal logging, recipes, diet plans, and hydration. */
class NutritionRepository(
    private val nutritionDao: NutritionDao
) {
    val foodsFlow: Flow<List<FoodItemEntity>> = nutritionDao.observeFoods()
    val mealLogsFlow: Flow<List<MealLogEntity>> = nutritionDao.observeAllMealLogs()
    val savedMealsFlow: Flow<List<SavedMealEntity>> = nutritionDao.observeSavedMeals()
    val dietPlanDaysFlow: Flow<List<DietPlanDayEntity>> = nutritionDao.observeDietPlanDays()
    val waterLogsFlow: Flow<List<WaterLogEntity>> = nutritionDao.observeAllWaterLogs()

    fun observeMealLogsForDate(dateIso: String): Flow<List<MealLogEntity>> =
        nutritionDao.observeMealLogsForDate(dateIso)

    fun observeDailyCalorieSummariesBetween(startIso: String, endIso: String): Flow<List<DailyCalorieSummary>> =
        nutritionDao.observeDailyCalorieSummariesBetween(startIso, endIso)

    fun observeWaterSumForDate(dateIso: String): Flow<Int> =
        nutritionDao.observeWaterSumForDate(dateIso)

    fun observeDailyWaterBetween(startIso: String, endIso: String): Flow<List<DailyWaterSummary>> =
        nutritionDao.observeDailyWaterBetween(startIso, endIso)

    suspend fun logFood(dateIso: String, mealType: MealType, food: FoodItemEntity, quantity: Double) {
        val qty = quantity.coerceIn(0.1, 50.0)
        nutritionDao.insertMealLog(
            MealLogEntity(
                dateIso = dateIso,
                mealType = mealType.name,
                foodName = food.name,
                servingLabel = food.servingLabel,
                quantity = qty,
                calories = (food.calories * qty).roundToInt(),
                proteinG = round1(food.proteinG * qty),
                carbsG = round1(food.carbsG * qty),
                fatG = round1(food.fatG * qty)
            )
        )
        if (food.id > 0L) nutritionDao.recordFoodUsage(food.id, System.currentTimeMillis())
    }

    suspend fun logSavedMeal(dateIso: String, mealType: MealType, meal: SavedMealEntity) {
        nutritionDao.insertMealLog(
            MealLogEntity(
                dateIso = dateIso,
                mealType = mealType.name,
                foodName = meal.name,
                servingLabel = meal.ingredientsSummary.ifEmpty { "1 meal" },
                quantity = 1.0,
                calories = meal.totalCalories,
                proteinG = meal.totalProteinG,
                carbsG = meal.totalCarbsG,
                fatG = meal.totalFatG
            )
        )
        if (meal.id > 0L) nutritionDao.recordSavedMealUsage(meal.id, System.currentTimeMillis())
    }

    suspend fun quickAddCalories(
        dateIso: String,
        mealType: MealType,
        label: String,
        calories: Int,
        proteinG: Double = 0.0,
        carbsG: Double = 0.0,
        fatG: Double = 0.0
    ) {
        val safeCalories = calories.coerceAtLeast(0)
        if (safeCalories <= 0 && proteinG <= 0.0 && carbsG <= 0.0 && fatG <= 0.0) return
        nutritionDao.insertMealLog(
            MealLogEntity(
                dateIso = dateIso,
                mealType = mealType.name,
                foodName = label.trim().ifEmpty { "Quick Add" },
                servingLabel = "Quick entry",
                quantity = 1.0,
                calories = safeCalories,
                proteinG = round1(proteinG.coerceAtLeast(0.0)),
                carbsG = round1(carbsG.coerceAtLeast(0.0)),
                fatG = round1(fatG.coerceAtLeast(0.0))
            )
        )
    }

    suspend fun copyDietDayToLog(dayOfWeek: Int, targetDateIso: String) {
        val entries = nutritionDao.getDietPlanDaysOnce().filter { it.dayOfWeek == dayOfWeek }
        entries.forEach { entry ->
            nutritionDao.insertMealLog(
                MealLogEntity(
                    dateIso = targetDateIso,
                    mealType = entry.mealType,
                    foodName = entry.mealTitle,
                    servingLabel = entry.ingredientsSummary.ifEmpty { "Planned meal" },
                    quantity = 1.0,
                    calories = entry.calories,
                    proteinG = entry.proteinG,
                    carbsG = entry.carbsG,
                    fatG = entry.fatG
                )
            )
        }
    }

    suspend fun deleteMealLog(id: Long) = nutritionDao.deleteMealLog(id)
    suspend fun addCustomFood(food: FoodItemEntity): Long = nutritionDao.insertFood(food)
    suspend fun updateFood(food: FoodItemEntity) = nutritionDao.updateFood(food)
    suspend fun toggleFoodFavorite(id: Long, fav: Boolean) = nutritionDao.setFoodFavorite(id, fav)
    suspend fun deleteCustomFood(id: Long) = nutritionDao.deleteFood(id)
    suspend fun saveMealRecipe(meal: SavedMealEntity): Long = nutritionDao.insertSavedMeal(meal)
    suspend fun deleteSavedMeal(meal: SavedMealEntity) = nutritionDao.deleteSavedMeal(meal)
    suspend fun saveDietPlanEntry(entry: DietPlanDayEntity) = nutritionDao.upsertDietPlanDay(entry)
    suspend fun deleteDietPlanEntry(id: String) = nutritionDao.deleteDietPlanDay(id)

    suspend fun logWater(dateIso: String, amountMl: Int) {
        if (amountMl <= 0) return
        nutritionDao.insertWaterLog(WaterLogEntity(dateIso = dateIso, amountMl = amountMl))
    }

    suspend fun deleteWaterLog(id: Long) = nutritionDao.deleteWaterLog(id)

    private fun round1(value: Double): Double = (value * 10.0).roundToInt() / 10.0
}
