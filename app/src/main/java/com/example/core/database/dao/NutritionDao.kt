package com.example.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.core.database.entity.DietPlanDayEntity
import com.example.core.database.entity.FoodItemEntity
import com.example.core.database.entity.MealLogEntity
import com.example.core.database.entity.SavedMealEntity
import com.example.core.database.entity.WaterLogEntity
import kotlinx.coroutines.flow.Flow

/** Aggregated daily calories projection replacing full-table scans on charts. */
data class DailyCalorieSummary(
    val dateIso: String,
    val totalCalories: Int,
    val totalProteinG: Double,
    val totalCarbsG: Double,
    val totalFatG: Double
)

/** Aggregated daily hydration total in milliliters. */
data class DailyWaterSummary(
    val dateIso: String,
    val totalMl: Int
)

@Dao
interface NutritionDao {
    @Query("SELECT * FROM food_items ORDER BY isFavorite DESC, usageCount DESC, lastUsedAtMillis DESC, name ASC")
    fun observeFoods(): Flow<List<FoodItemEntity>>

    @Query("SELECT * FROM food_items ORDER BY name ASC")
    suspend fun getFoodsOnce(): List<FoodItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFood(food: FoodItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoods(foods: List<FoodItemEntity>)

    @Update
    suspend fun updateFood(food: FoodItemEntity)

    @Query("UPDATE food_items SET isFavorite = :fav WHERE id = :id")
    suspend fun setFoodFavorite(id: Long, fav: Boolean)

    @Query("UPDATE food_items SET usageCount = usageCount + 1, lastUsedAtMillis = :usedAtMillis WHERE id = :id")
    suspend fun recordFoodUsage(id: Long, usedAtMillis: Long)

    @Query("DELETE FROM food_items WHERE id = :id")
    suspend fun deleteFood(id: Long)

    @Query("SELECT * FROM meal_logs ORDER BY dateIso DESC, loggedAtMillis DESC")
    fun observeAllMealLogs(): Flow<List<MealLogEntity>>

    @Query("SELECT * FROM meal_logs WHERE dateIso = :dateIso ORDER BY loggedAtMillis DESC")
    fun observeMealLogsForDate(dateIso: String): Flow<List<MealLogEntity>>

    @Query(
        """
        SELECT dateIso, COALESCE(SUM(calories), 0) AS totalCalories,
               COALESCE(SUM(proteinG), 0.0) AS totalProteinG,
               COALESCE(SUM(carbsG), 0.0) AS totalCarbsG,
               COALESCE(SUM(fatG), 0.0) AS totalFatG
        FROM meal_logs WHERE dateIso BETWEEN :startIso AND :endIso
        GROUP BY dateIso ORDER BY dateIso ASC
        """
    )
    fun observeDailyCalorieSummariesBetween(startIso: String, endIso: String): Flow<List<DailyCalorieSummary>>

    @Query("SELECT * FROM meal_logs ORDER BY dateIso DESC, loggedAtMillis DESC")
    suspend fun getAllMealLogsOnce(): List<MealLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealLog(log: MealLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealLogs(logs: List<MealLogEntity>)

    @Query("DELETE FROM meal_logs WHERE id = :id")
    suspend fun deleteMealLog(id: Long)

    @Query("SELECT * FROM saved_meals ORDER BY isFavorite DESC, usageCount DESC, lastUsedAtMillis DESC, name ASC")
    fun observeSavedMeals(): Flow<List<SavedMealEntity>>

    @Query("SELECT * FROM saved_meals ORDER BY name ASC")
    suspend fun getSavedMealsOnce(): List<SavedMealEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedMeal(meal: SavedMealEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedMeals(meals: List<SavedMealEntity>)

    @Query("UPDATE saved_meals SET usageCount = usageCount + 1, lastUsedAtMillis = :usedAtMillis WHERE id = :id")
    suspend fun recordSavedMealUsage(id: Long, usedAtMillis: Long)

    @Delete
    suspend fun deleteSavedMeal(meal: SavedMealEntity)

    @Query("SELECT * FROM diet_plan_days ORDER BY dayOfWeek ASC")
    fun observeDietPlanDays(): Flow<List<DietPlanDayEntity>>

    @Query("SELECT * FROM diet_plan_days ORDER BY dayOfWeek ASC")
    suspend fun getDietPlanDaysOnce(): List<DietPlanDayEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDietPlanDay(entry: DietPlanDayEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDietPlanDays(entries: List<DietPlanDayEntity>)

    @Query("DELETE FROM diet_plan_days WHERE id = :id")
    suspend fun deleteDietPlanDay(id: String)

    @Query("SELECT * FROM water_logs ORDER BY dateIso DESC, timestampMillis DESC")
    fun observeAllWaterLogs(): Flow<List<WaterLogEntity>>

    @Query("SELECT COALESCE(SUM(amountMl), 0) FROM water_logs WHERE dateIso = :dateIso")
    fun observeWaterSumForDate(dateIso: String): Flow<Int>

    @Query("SELECT dateIso, COALESCE(SUM(amountMl), 0) AS totalMl FROM water_logs WHERE dateIso BETWEEN :startIso AND :endIso GROUP BY dateIso ORDER BY dateIso ASC")
    fun observeDailyWaterBetween(startIso: String, endIso: String): Flow<List<DailyWaterSummary>>

    @Query("SELECT * FROM water_logs ORDER BY dateIso DESC, timestampMillis DESC")
    suspend fun getAllWaterLogsOnce(): List<WaterLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterLog(log: WaterLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterLogs(logs: List<WaterLogEntity>)

    @Query("DELETE FROM water_logs WHERE id = :id")
    suspend fun deleteWaterLog(id: Long)

    @Query("DELETE FROM food_items")
    suspend fun clearFoods()

    @Query("DELETE FROM meal_logs")
    suspend fun clearMealLogs()

    @Query("DELETE FROM saved_meals")
    suspend fun clearSavedMeals()

    @Query("DELETE FROM diet_plan_days")
    suspend fun clearDietPlanDays()

    @Query("DELETE FROM water_logs")
    suspend fun clearWaterLogs()
}
