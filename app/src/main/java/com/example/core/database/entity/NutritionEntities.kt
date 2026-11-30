package com.example.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.core.model.FoodCategory
import com.example.core.model.MealType

/** Food database item (built-in seed or custom user item). */
@Entity(tableName = "food_items")
data class FoodItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String = FoodCategory.PROTEIN.name,
    val servingLabel: String = "100 g",
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val isCustom: Boolean = false,
    val isFavorite: Boolean = false,
    val lastUsedAtMillis: Long = 0L,
    val usageCount: Int = 0
) {
    fun categoryEnum(): FoodCategory =
        runCatching { FoodCategory.valueOf(category) }.getOrDefault(FoodCategory.MEAL)
}

/** Logged food or quick-add entry indexed by `(dateIso, mealType)` for fast daily queries. */
@Entity(
    tableName = "meal_logs",
    indices = [
        Index("dateIso"),
        Index(value = ["dateIso", "mealType"])
    ]
)
data class MealLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val mealType: String = MealType.BREAKFAST.name,
    val foodName: String,
    val servingLabel: String,
    val quantity: Double = 1.0,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val loggedAtMillis: Long = System.currentTimeMillis()
) {
    fun mealTypeEnum(): MealType =
        runCatching { MealType.valueOf(mealType) }.getOrDefault(MealType.SNACK)
}

/** 1-tap repeatable saved meal / recipe bundle. */
@Entity(tableName = "saved_meals")
data class SavedMealEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val mealType: String = MealType.LUNCH.name,
    val description: String = "",
    val totalCalories: Int,
    val totalProteinG: Double,
    val totalCarbsG: Double,
    val totalFatG: Double,
    val ingredientsSummary: String = "",
    val isFavorite: Boolean = true,
    val lastUsedAtMillis: Long = 0L,
    val usageCount: Int = 0
) {
    fun mealTypeEnum(): MealType =
        runCatching { MealType.valueOf(mealType) }.getOrDefault(MealType.LUNCH)
}

/** Planned weekly diet meal slot (`id` = `"${dayOfWeek}_${mealType}"`). */
@Entity(tableName = "diet_plan_days")
data class DietPlanDayEntity(
    @PrimaryKey val id: String,
    val dayOfWeek: Int,
    val mealType: String,
    val mealTitle: String,
    val ingredientsSummary: String = "",
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double
) {
    fun mealTypeEnum(): MealType =
        runCatching { MealType.valueOf(mealType) }.getOrDefault(MealType.LUNCH)
}

/** Water intake entry stored canonically in milliliters (`ml`). */
@Entity(tableName = "water_logs", indices = [Index("dateIso")])
data class WaterLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val amountMl: Int,
    val timestampMillis: Long = System.currentTimeMillis()
)
