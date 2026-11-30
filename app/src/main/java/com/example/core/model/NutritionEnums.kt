package com.example.core.model

/** Ordered daily meal slots for Nutrition logging and Diet Planner. */
enum class MealType(val label: String, val order: Int) {
    BREAKFAST("Breakfast", 0),
    LUNCH("Lunch", 1),
    DINNER("Dinner", 2),
    SNACK("Snacks", 3)
}

/** Offline food catalog categories. */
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

/** Estimated daily calorie and macronutrient targets. */
data class MacroEstimate(
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int
)
