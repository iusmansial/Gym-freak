package com.example.core.common

import com.example.core.model.ActivityLevel
import com.example.core.model.FitnessGoal
import com.example.core.model.MacroEstimate
import kotlin.math.roundToInt

/** Pure Mifflin-St Jeor calorie and macronutrient recommendation engine. */
object MacroEngine {
    fun calculateRecommendedTargets(
        age: Int,
        isMale: Boolean,
        heightCm: Double,
        weightKg: Double,
        activityLevel: ActivityLevel,
        goal: FitnessGoal
    ): MacroEstimate {
        val bmr = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * age) + if (isMale) 5.0 else -161.0
        val tdee = bmr * activityLevel.multiplier
        val calories = (tdee + goal.calorieDelta).coerceIn(1300.0, 5000.0).roundToInt()
        val proteinG = (weightKg * 2.0).roundToInt().coerceIn(70, 300)
        val fatG = ((calories * 0.27) / 9.0).roundToInt().coerceIn(40, 150)
        val remainingCalories = (calories - (proteinG * 4) - (fatG * 9)).coerceAtLeast(120)
        val carbsG = (remainingCalories / 4.0).roundToInt()
        return MacroEstimate(calories, proteinG, carbsG, fatG)
    }

    fun macroCalorieShares(proteinG: Double, carbsG: Double, fatG: Double): Triple<Int, Int, Int> {
        val pCal = (proteinG * 4.0).coerceAtLeast(0.0)
        val cCal = (carbsG * 4.0).coerceAtLeast(0.0)
        val fCal = (fatG * 9.0).coerceAtLeast(0.0)
        val total = pCal + cCal + fCal
        if (total <= 0.0) return Triple(0, 0, 0)
        val pPct = ((pCal / total) * 100.0).roundToInt()
        val cPct = ((cCal / total) * 100.0).roundToInt()
        val fPct = (100 - pPct - cPct).coerceAtLeast(0)
        return Triple(pPct, cPct, fPct)
    }
}
