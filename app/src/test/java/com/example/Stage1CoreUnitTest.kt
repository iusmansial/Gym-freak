package com.example

import com.example.core.common.DateUtils
import com.example.core.common.MacroEngine
import com.example.core.common.PlateCalculator
import com.example.core.common.UnitConverter
import com.example.core.database.seed.SeedAssetLoader
import com.example.core.model.ActivityLevel
import com.example.core.model.FitnessGoal
import com.example.core.model.ThemePolarity
import com.example.core.model.TrackingMode
import com.example.core.model.UnitSystem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class Stage1CoreUnitTest {

    @Test
    fun `themePolarity normalizes legacy multi-theme presets cleanly to dual polarity`() {
        assertEquals(ThemePolarity.DARK, ThemePolarity.fromStored("OBSIDIAN_VOLT"))
        assertEquals(ThemePolarity.DARK, ThemePolarity.fromStored("CARBON_EMBER"))
        assertEquals(ThemePolarity.DARK, ThemePolarity.fromStored("ARCTIC_MINT"))
        assertEquals(ThemePolarity.DARK, ThemePolarity.fromStored("MIDNIGHT_COBALT"))
        assertEquals(ThemePolarity.DARK, ThemePolarity.fromStored("dark"))
        assertEquals(ThemePolarity.LIGHT, ThemePolarity.fromStored("LIGHT"))
        assertEquals(ThemePolarity.LIGHT, ThemePolarity.fromStored("light"))
        assertEquals(ThemePolarity.SYSTEM, ThemePolarity.fromStored("SYSTEM"))
        assertEquals(ThemePolarity.DARK, ThemePolarity.fromStored(null))
        assertEquals(ThemePolarity.DARK, ThemePolarity.fromStored("UNKNOWN"))
    }

    @Test
    fun `seed asset loader parses all 110+ exercises with inferred tracking modes`() {
        val exercises = SeedAssetLoader.starterExercises()
        assertTrue(exercises.size >= 110)

        val plank = exercises.first { it.name == "Forearm Plank (Seconds)" }
        assertEquals(TrackingMode.DURATION_SECONDS, plank.trackingModeEnum())

        val run = exercises.first { it.name == "Zone 2 Treadmill Run (min)" }
        assertEquals(TrackingMode.DISTANCE_TIME, run.trackingModeEnum())

        val pushups = exercises.first { it.name == "Push-Ups" }
        assertEquals(TrackingMode.BODYWEIGHT_REPS, pushups.trackingModeEnum())

        val bench = exercises.first { it.name == "Barbell Bench Press" }
        assertEquals(TrackingMode.WEIGHT_REPS, bench.trackingModeEnum())

        assertTrue(SeedAssetLoader.starterFoods().size >= 56)
        assertEquals(5, SeedAssetLoader.starterSavedMeals().size)
        assertEquals(28, SeedAssetLoader.starterDietPlan().size)
        assertEquals(5, SeedAssetLoader.programTemplates().size)
    }

    @Test
    fun `unit converter enforces dot decimal Locale US even when default locale is comma-based`() {
        val previous = Locale.getDefault()
        try {
            Locale.setDefault(Locale.GERMANY)
            assertEquals("82.5 kg", UnitConverter.formatWeight(82.5, UnitSystem.METRIC))
            assertEquals("220.5 lb", UnitConverter.formatWeight(100.0, UnitSystem.IMPERIAL))
            assertEquals("178.0 cm", UnitConverter.formatLength(178.0, UnitSystem.METRIC))
            assertEquals("2.50 L", UnitConverter.formatWater(2500, UnitSystem.METRIC))
            assertEquals("16.9 oz", UnitConverter.formatWater(500, UnitSystem.IMPERIAL))
            assertEquals(82.5, UnitConverter.parseDecimalOrNull("82,5")!!, 0.001)
            assertEquals(82.5, UnitConverter.parseDecimalOrNull("82.5")!!, 0.001)
        } finally {
            Locale.setDefault(previous)
        }
    }

    @Test
    fun `date utils and plate macro engines compute cleanly`() {
        assertEquals("00:00", DateUtils.formatDurationMmSs(0L))
        assertEquals("01:23", DateUtils.formatDurationMmSs(83L))
        assertEquals("1:01:05", DateUtils.formatDurationMmSs(3665L))

        val plates = PlateCalculator.calculatePlatesPerSide(100.0, 20.0, PlateCalculator.MetricPlatesKg)
        assertEquals(listOf(25.0 to 1, 15.0 to 1), plates)

        val split = MacroEngine.macroCalorieShares(160.0, 260.0, 75.0)
        assertEquals(100, split.first + split.second + split.third)
        val targets = MacroEngine.calculateRecommendedTargets(28, true, 178.0, 76.0, ActivityLevel.MODERATE, FitnessGoal.MAINTAIN)
        assertEquals(2693, targets.calories)
    }
}
