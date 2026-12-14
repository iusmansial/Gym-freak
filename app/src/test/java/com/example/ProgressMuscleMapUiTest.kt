package com.example

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.data.local.BodyProgressEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.model.MuscleGroup
import com.example.data.model.MuscleRecoveryStatus
import com.example.data.model.RecoveryBand
import com.example.data.model.SessionStatus
import com.example.data.model.ThemeMode
import com.example.data.model.UnitSystem
import com.example.ui.components.AnatomicalBodyModel
import com.example.ui.components.BodyViewSide
import com.example.ui.components.InteractiveMuscleMapCard
import com.example.ui.components.resolveMuscleHeatColor
import com.example.ui.screens.ProgressScreen
import com.example.ui.theme.AlabasterExtendedColors
import com.example.ui.theme.KinetiqTheme
import com.example.ui.theme.ObsidianVoltExtendedColors
import com.example.ui.viewmodel.ExerciseRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
class ProgressMuscleMapUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun pumpFrames(totalMs: Long = 400L) {
        val steps = (totalMs / 16L).coerceAtLeast(1)
        repeat(steps.toInt()) {
            ShadowLooper.idleMainLooper()
            composeRule.mainClock.advanceTimeByFrame()
        }
        ShadowLooper.idleMainLooper()
    }

    private fun sampleRecoveryMap(): Map<MuscleGroup, MuscleRecoveryStatus> = mapOf(
        MuscleGroup.CHEST to MuscleRecoveryStatus(
            muscleGroup = MuscleGroup.CHEST,
            weeklyWorkingSets = 12,
            recoveryPercent = 35,
            band = RecoveryBand.FATIGUED,
            lastTrainedIso = "2026-12-11",
            hoursSinceTrained = 12,
            averageRpe = 9.0
        ),
        MuscleGroup.BACK to MuscleRecoveryStatus(
            muscleGroup = MuscleGroup.BACK,
            weeklyWorkingSets = 9,
            recoveryPercent = 72,
            band = RecoveryBand.RECOVERING,
            lastTrainedIso = "2026-12-10",
            hoursSinceTrained = 36,
            averageRpe = 8.5
        ),
        MuscleGroup.SHOULDERS to MuscleRecoveryStatus(
            muscleGroup = MuscleGroup.SHOULDERS,
            weeklyWorkingSets = 6,
            recoveryPercent = 90,
            band = RecoveryBand.FRESH,
            lastTrainedIso = "2026-12-09",
            hoursSinceTrained = 62,
            averageRpe = 8.0
        ),
        MuscleGroup.QUADRICEPS to MuscleRecoveryStatus(
            muscleGroup = MuscleGroup.QUADRICEPS,
            weeklyWorkingSets = 10,
            recoveryPercent = 42,
            band = RecoveryBand.FATIGUED,
            lastTrainedIso = "2026-12-11",
            hoursSinceTrained = 18,
            averageRpe = 9.5
        ),
        MuscleGroup.BICEPS to MuscleRecoveryStatus(
            muscleGroup = MuscleGroup.BICEPS,
            weeklyWorkingSets = 4,
            recoveryPercent = 94,
            band = RecoveryBand.FRESH,
            lastTrainedIso = "2026-12-08",
            hoursSinceTrained = 80,
            averageRpe = 8.0
        ),
        MuscleGroup.TRICEPS to MuscleRecoveryStatus(
            muscleGroup = MuscleGroup.TRICEPS,
            weeklyWorkingSets = 4,
            recoveryPercent = 65,
            band = RecoveryBand.RECOVERING,
            lastTrainedIso = "2026-12-10",
            hoursSinceTrained = 30,
            averageRpe = 8.5
        ),
        MuscleGroup.GLUTES to MuscleRecoveryStatus(
            muscleGroup = MuscleGroup.GLUTES,
            weeklyWorkingSets = 8,
            recoveryPercent = 58,
            band = RecoveryBand.RECOVERING,
            lastTrainedIso = "2026-12-10",
            hoursSinceTrained = 38,
            averageRpe = 8.0
        ),
        MuscleGroup.HAMSTRINGS to MuscleRecoveryStatus(
            muscleGroup = MuscleGroup.HAMSTRINGS,
            weeklyWorkingSets = 5,
            recoveryPercent = 88,
            band = RecoveryBand.FRESH,
            lastTrainedIso = "2026-12-09",
            hoursSinceTrained = 64,
            averageRpe = 8.0
        ),
        MuscleGroup.CORE to MuscleRecoveryStatus(
            muscleGroup = MuscleGroup.CORE,
            weeklyWorkingSets = 3,
            recoveryPercent = 100,
            band = RecoveryBand.FRESH,
            lastTrainedIso = "2026-12-07",
            hoursSinceTrained = 110,
            averageRpe = 7.5
        ),
        MuscleGroup.CALVES to MuscleRecoveryStatus(
            muscleGroup = MuscleGroup.CALVES,
            weeklyWorkingSets = 14,
            recoveryPercent = 46,
            band = RecoveryBand.FATIGUED,
            lastTrainedIso = "2026-12-11",
            hoursSinceTrained = 16,
            averageRpe = 9.0
        ),
        MuscleGroup.FOREARMS to MuscleRecoveryStatus(
            muscleGroup = MuscleGroup.FOREARMS,
            weeklyWorkingSets = 5,
            recoveryPercent = 82,
            band = RecoveryBand.RECOVERING,
            lastTrainedIso = "2026-12-10",
            hoursSinceTrained = 28,
            averageRpe = 8.0
        )
    )

    private val samplePrs = listOf(
        ExerciseRecord(
            exerciseId = 1L,
            exerciseName = "Barbell Bench Press",
            muscleGroup = MuscleGroup.CHEST.name,
            bestWeightKg = 100.0,
            bestReps = 5,
            estimated1RmKg = 116.7,
            bestDateIso = "2026-12-11",
            totalCompletedSets = 18,
            historyPoints = emptyList()
        ),
        ExerciseRecord(
            exerciseId = 2L,
            exerciseName = "Weighted Pull-Ups",
            muscleGroup = MuscleGroup.BACK.name,
            bestWeightKg = 25.0,
            bestReps = 8,
            estimated1RmKg = 31.7,
            bestDateIso = "2026-12-10",
            totalCompletedSets = 14,
            historyPoints = emptyList()
        ),
        ExerciseRecord(
            exerciseId = 3L,
            exerciseName = "Barbell Back Squat",
            muscleGroup = MuscleGroup.QUADRICEPS.name,
            bestWeightKg = 140.0,
            bestReps = 5,
            estimated1RmKg = 163.3,
            bestDateIso = "2026-12-11",
            totalCompletedSets = 16,
            historyPoints = emptyList()
        )
    )

    @Test
    fun `anatomical body hit testing accurately resolves every front and back muscle and rejects empty space`() {
        // Front anatomical landmarks (symmetric checks on left & right halves)
        assertEquals(MuscleGroup.CHEST, AnatomicalBodyModel.hitTest(BodyViewSide.FRONT, 0.40f, 0.26f))
        assertEquals(MuscleGroup.CHEST, AnatomicalBodyModel.hitTest(BodyViewSide.FRONT, 0.60f, 0.26f))
        assertEquals(MuscleGroup.SHOULDERS, AnatomicalBodyModel.hitTest(BodyViewSide.FRONT, 0.25f, 0.24f))
        assertEquals(MuscleGroup.SHOULDERS, AnatomicalBodyModel.hitTest(BodyViewSide.FRONT, 0.75f, 0.24f))
        assertEquals(MuscleGroup.BICEPS, AnatomicalBodyModel.hitTest(BodyViewSide.FRONT, 0.23f, 0.33f))
        assertEquals(MuscleGroup.BICEPS, AnatomicalBodyModel.hitTest(BodyViewSide.FRONT, 0.77f, 0.33f))
        assertEquals(MuscleGroup.FOREARMS, AnatomicalBodyModel.hitTest(BodyViewSide.FRONT, 0.16f, 0.45f))
        assertEquals(MuscleGroup.FOREARMS, AnatomicalBodyModel.hitTest(BodyViewSide.FRONT, 0.84f, 0.45f))
        assertEquals(MuscleGroup.CORE, AnatomicalBodyModel.hitTest(BodyViewSide.FRONT, 0.46f, 0.40f))
        assertEquals(MuscleGroup.CORE, AnatomicalBodyModel.hitTest(BodyViewSide.FRONT, 0.54f, 0.40f))
        assertEquals(MuscleGroup.QUADRICEPS, AnatomicalBodyModel.hitTest(BodyViewSide.FRONT, 0.39f, 0.62f))
        assertEquals(MuscleGroup.QUADRICEPS, AnatomicalBodyModel.hitTest(BodyViewSide.FRONT, 0.61f, 0.62f))
        assertEquals(MuscleGroup.CALVES, AnatomicalBodyModel.hitTest(BodyViewSide.FRONT, 0.35f, 0.81f))
        assertEquals(MuscleGroup.CALVES, AnatomicalBodyModel.hitTest(BodyViewSide.FRONT, 0.65f, 0.81f))

        // Back anatomical landmarks
        assertEquals(MuscleGroup.SHOULDERS, AnatomicalBodyModel.hitTest(BodyViewSide.BACK, 0.25f, 0.24f))
        assertEquals(MuscleGroup.BACK, AnatomicalBodyModel.hitTest(BodyViewSide.BACK, 0.42f, 0.24f))
        assertEquals(MuscleGroup.BACK, AnatomicalBodyModel.hitTest(BodyViewSide.BACK, 0.36f, 0.34f))
        assertEquals(MuscleGroup.BACK, AnatomicalBodyModel.hitTest(BodyViewSide.BACK, 0.64f, 0.34f))
        assertEquals(MuscleGroup.TRICEPS, AnatomicalBodyModel.hitTest(BodyViewSide.BACK, 0.22f, 0.33f))
        assertEquals(MuscleGroup.TRICEPS, AnatomicalBodyModel.hitTest(BodyViewSide.BACK, 0.78f, 0.33f))
        assertEquals(MuscleGroup.FOREARMS, AnatomicalBodyModel.hitTest(BodyViewSide.BACK, 0.16f, 0.45f))
        assertEquals(MuscleGroup.GLUTES, AnatomicalBodyModel.hitTest(BodyViewSide.BACK, 0.40f, 0.53f))
        assertEquals(MuscleGroup.GLUTES, AnatomicalBodyModel.hitTest(BodyViewSide.BACK, 0.60f, 0.53f))
        assertEquals(MuscleGroup.HAMSTRINGS, AnatomicalBodyModel.hitTest(BodyViewSide.BACK, 0.38f, 0.65f))
        assertEquals(MuscleGroup.HAMSTRINGS, AnatomicalBodyModel.hitTest(BodyViewSide.BACK, 0.62f, 0.65f))
        assertEquals(MuscleGroup.CALVES, AnatomicalBodyModel.hitTest(BodyViewSide.BACK, 0.37f, 0.80f))
        assertEquals(MuscleGroup.CALVES, AnatomicalBodyModel.hitTest(BodyViewSide.BACK, 0.63f, 0.80f))

        // Out-of-bounds, NaN, head crown, and background corners return null safely
        assertNull(AnatomicalBodyModel.hitTest(BodyViewSide.FRONT, 0.02f, 0.02f))
        assertNull(AnatomicalBodyModel.hitTest(BodyViewSide.FRONT, 0.50f, 0.06f))
        assertNull(AnatomicalBodyModel.hitTest(BodyViewSide.BACK, -0.1f, 0.5f))
        assertNull(AnatomicalBodyModel.hitTest(BodyViewSide.BACK, 1.2f, 0.5f))
        assertNull(AnatomicalBodyModel.hitTest(BodyViewSide.FRONT, Float.NaN, 0.5f))
        assertNull(AnatomicalBodyModel.hitTest(BodyViewSide.BACK, 0.5f, Float.POSITIVE_INFINITY))
    }

    @Test
    fun `heat colors stay visually distinct across all volume and recovery tiers in both dark and light themes`() {
        listOf(ObsidianVoltExtendedColors, AlabasterExtendedColors).forEach { palette ->
            val zero = resolveMuscleHeatColor(
                MuscleRecoveryStatus(MuscleGroup.CHEST, 0, 100, RecoveryBand.FRESH, null, null, null),
                modeIndex = 0,
                extras = palette
            )
            val low = resolveMuscleHeatColor(
                MuscleRecoveryStatus(MuscleGroup.CHEST, 3, 90, RecoveryBand.FRESH, "2026-12-10", 40, 8.0),
                modeIndex = 0,
                extras = palette
            )
            val mid = resolveMuscleHeatColor(
                MuscleRecoveryStatus(MuscleGroup.CHEST, 8, 70, RecoveryBand.RECOVERING, "2026-12-10", 30, 8.5),
                modeIndex = 0,
                extras = palette
            )
            val high = resolveMuscleHeatColor(
                MuscleRecoveryStatus(MuscleGroup.CHEST, 14, 35, RecoveryBand.FATIGUED, "2026-12-11", 10, 9.5),
                modeIndex = 0,
                extras = palette
            )
            assertNull(zero)
            assertNotNull(low)
            assertNotNull(mid)
            assertNotNull(high)
            assertNotEquals("Low & Mid volume colors must differ (isDark=${palette.isDark})", low, mid)
            assertNotEquals("Mid & High volume colors must differ (isDark=${palette.isDark})", mid, high)
            assertNotEquals("Low & High volume colors must differ (isDark=${palette.isDark})", low, high)

            val untrainedRec = resolveMuscleHeatColor(
                MuscleRecoveryStatus(MuscleGroup.CHEST, 0, 100, RecoveryBand.FRESH, null, null, null),
                modeIndex = 1,
                extras = palette
            )
            val freshRec = resolveMuscleHeatColor(
                MuscleRecoveryStatus(MuscleGroup.CHEST, 3, 92, RecoveryBand.FRESH, "2026-12-08", 80, 8.0),
                modeIndex = 1,
                extras = palette
            )
            val recoveringRec = resolveMuscleHeatColor(
                MuscleRecoveryStatus(MuscleGroup.CHEST, 6, 65, RecoveryBand.RECOVERING, "2026-12-10", 32, 8.5),
                modeIndex = 1,
                extras = palette
            )
            val fatiguedRec = resolveMuscleHeatColor(
                MuscleRecoveryStatus(MuscleGroup.CHEST, 10, 30, RecoveryBand.FATIGUED, "2026-12-11", 10, 9.5),
                modeIndex = 1,
                extras = palette
            )
            assertNull(untrainedRec)
            assertTrue(setOf(freshRec, recoveringRec, fatiguedRec).size == 3)
        }
    }

    @Test
    fun `interactive muscle map supports canvas taps chip selection and volume recovery toggling`() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            KinetiqTheme(themeMode = ThemeMode.OBSIDIAN_VOLT) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(16.dp)
                ) {
                    InteractiveMuscleMapCard(
                        muscleRecoveryMap = sampleRecoveryMap(),
                        personalRecords = samplePrs,
                        unitSystem = UnitSystem.METRIC
                    )
                }
            }
        }
        pumpFrames(350L)

        // Default selection is Chest in Volume mode
        composeRule.onNodeWithTag("muscle_map_front_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("muscle_map_back_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("muscle_map_inspector").assertIsDisplayed()
        composeRule.onNodeWithText("100 kg").assertIsDisplayed()

        // Tap Back directly on Back anatomy canvas (normalized 0.36, 0.34 -> lats)
        composeRule.onNodeWithTag("muscle_map_back_canvas").performTouchInput {
            click(Offset(width * 0.36f, height * 0.34f))
        }
        pumpFrames(300L)
        composeRule.onNodeWithText("25 kg").assertIsDisplayed()
        composeRule.onNodeWithText("Recovering • 72%").assertIsDisplayed()

        // Tap Quadriceps directly on Front anatomy canvas
        composeRule.onNodeWithTag("muscle_map_front_canvas").performTouchInput {
            click(Offset(width * 0.39f, height * 0.62f))
        }
        pumpFrames(300L)
        composeRule.onNodeWithText("140 kg").assertIsDisplayed()
        composeRule.onNodeWithText("Fatigued • 42%").assertIsDisplayed()

        // Switch to Recovery mode
        composeRule.onNodeWithTag("muscle_map_mode_recovery").performClick()
        pumpFrames(300L)
        composeRule.onNodeWithText("Recovery Readiness").assertIsDisplayed()
        composeRule.onNodeWithText("Untrained").assertIsDisplayed()
        composeRule.onNodeWithText("Fatigued").assertIsDisplayed()

        // Switch back to Volume mode and tap Glutes on Back canvas
        composeRule.onNodeWithTag("muscle_map_mode_volume").performClick()
        pumpFrames(250L)
        composeRule.onNodeWithText("12+ sets").assertIsDisplayed()

        composeRule.onNodeWithTag("muscle_map_back_canvas").performTouchInput {
            click(Offset(width * 0.40f, height * 0.53f))
        }
        pumpFrames(250L)
        composeRule.onNodeWithText("Recovering • 58%").assertIsDisplayed()
    }

    @Test
    fun `progress overview renders full screen cleanly in dark and light themes and captures previews when requested`() {
        val captureEnabled = System.getenv("CAPTURE_VISUAL_PREVIEWS") == "true"
        val previewDir = File("build/outputs/muscle_map_previews").apply { if (captureEnabled) mkdirs() }

        fun savePreview(name: String) {
            if (!captureEnabled) return
            composeRule.runOnUiThread {
                val view = composeRule.activity.window.decorView.rootView
                val width = view.width.coerceAtLeast(1)
                val height = view.height.coerceAtLeast(1)
                val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                view.draw(AndroidCanvas(bmp))
                FileOutputStream(File(previewDir, "$name.png")).use { out ->
                    bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
            }
        }

        // 1. Dark Mode — Empty state (matching user screenshot state)
        composeRule.mainClock.autoAdvance = false
        var scenario by mutableIntStateOf(0)
        composeRule.setContent {
            val mode = if (scenario == 2 || scenario == 4) ThemeMode.LIGHT else ThemeMode.OBSIDIAN_VOLT
            KinetiqTheme(themeMode = mode) {
                when (scenario) {
                    0 -> Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(20.dp)
                    ) {
                        InteractiveMuscleMapCard(
                            muscleRecoveryMap = emptyMap(),
                            personalRecords = emptyList(),
                            unitSystem = UnitSystem.METRIC
                        )
                    }
                    1, 2 -> Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(20.dp)
                    ) {
                        InteractiveMuscleMapCard(
                            muscleRecoveryMap = sampleRecoveryMap(),
                            personalRecords = samplePrs,
                            unitSystem = UnitSystem.METRIC
                        )
                    }
                    else -> ProgressScreen(
                        profile = UserProfileEntity(name = "Hamza", currentWeightKg = 78.5, hasCompletedOnboarding = true),
                        completedSessions = listOf(
                            WorkoutSessionEntity(
                                id = 1L,
                                routineName = "Push Day",
                                dateIso = "2026-12-11",
                                startTimeMillis = 1000L,
                                endTimeMillis = 4600L,
                                status = SessionStatus.COMPLETED.name,
                                totalVolumeKg = 6400.0,
                                totalSetsCompleted = 18
                            )
                        ),
                        bodyProgress = listOf(
                            BodyProgressEntity(id = 1L, dateIso = "2026-12-06", weightKg = 79.1),
                            BodyProgressEntity(id = 2L, dateIso = "2026-12-09", weightKg = 78.8),
                            BodyProgressEntity(id = 3L, dateIso = "2026-12-11", weightKg = 78.5)
                        ),
                        personalRecords = samplePrs,
                        onAddBodyProgress = { _, _ -> },
                        onDeleteBodyProgress = {},
                        muscleVolumeThisWeek = sampleRecoveryMap().mapValues { it.value.weeklyWorkingSets },
                        muscleRecoveryMap = sampleRecoveryMap(),
                        todayIso = "2026-12-12"
                    )
                }
            }
        }

        // Scenario 0: Dark Empty (select Back just like user screenshot!)
        pumpFrames(300L)
        composeRule.onNodeWithTag("muscle_chip_back").performClick()
        pumpFrames(300L)
        composeRule.onNodeWithTag("muscle_map_inspector").assertIsDisplayed()
        composeRule.onNodeWithText("Ready to train").assertIsDisplayed()
        composeRule.onNodeWithText("0/12 sets").assertIsDisplayed()
        savePreview("01_dark_empty_back_selected")

        // Switch to Recovery on completely empty data -> Avg readiness 100%
        composeRule.onNodeWithTag("muscle_map_mode_recovery").performClick()
        pumpFrames(250L)
        composeRule.onNodeWithText("Avg readiness 100% · Ready").assertIsDisplayed()
        composeRule.onNodeWithTag("muscle_map_mode_volume").performClick()
        pumpFrames(250L)

        // Scenario 1: Dark Active Volume (Chest) + Recovery (Back selected to inspect multi-head halo)
        scenario = 1
        pumpFrames(350L)
        savePreview("02_dark_active_volume")
        composeRule.onNodeWithTag("muscle_map_mode_recovery").performClick()
        pumpFrames(250L)
        composeRule.onNodeWithTag("muscle_map_back_canvas").performTouchInput {
            click(Offset(width * 0.36f, height * 0.34f))
        }
        pumpFrames(350L)
        savePreview("03_dark_active_recovery")

        // Scenario 2: Light Active Volume (Chest) + Recovery (Quadriceps selected)
        scenario = 2
        pumpFrames(350L)
        composeRule.onNodeWithTag("muscle_map_mode_volume").performClick()
        pumpFrames(250L)
        composeRule.onNodeWithTag("muscle_map_front_canvas").performTouchInput {
            click(Offset(width * 0.40f, height * 0.26f))
        }
        pumpFrames(350L)
        savePreview("04_light_active_volume")
        composeRule.onNodeWithTag("muscle_map_mode_recovery").performClick()
        pumpFrames(250L)
        composeRule.onNodeWithTag("muscle_map_front_canvas").performTouchInput {
            click(Offset(width * 0.39f, height * 0.62f))
        }
        pumpFrames(350L)
        savePreview("05_light_active_recovery")

        // Scenario 3: Full ProgressScreen Dark
        scenario = 3
        pumpFrames(400L)
        composeRule.onNodeWithText("Progress").assertIsDisplayed()
        composeRule.onNodeWithText("PERFORMANCE TRENDS").assertIsDisplayed()
        savePreview("06_progress_overview_dark_top")

        // Scenario 4: Full ProgressScreen Light
        scenario = 4
        pumpFrames(400L)
        composeRule.onNodeWithText("Progress").assertIsDisplayed()
        savePreview("07_progress_overview_light_top")
    }

    @Test
    fun `inspector formats imperial weight prs and bodyweight rep prs accurately`() {
        composeRule.mainClock.autoAdvance = false
        val bodyweightPr = ExerciseRecord(
            exerciseId = 9L,
            exerciseName = "Hanging Leg Raise",
            muscleGroup = MuscleGroup.CORE.name,
            bestWeightKg = 0.0,
            bestReps = 20,
            estimated1RmKg = 20.0,
            bestDateIso = "2026-12-11",
            totalCompletedSets = 6,
            historyPoints = emptyList()
        )
        composeRule.setContent {
            KinetiqTheme(themeMode = ThemeMode.LIGHT) {
                InteractiveMuscleMapCard(
                    muscleRecoveryMap = sampleRecoveryMap(),
                    personalRecords = samplePrs + bodyweightPr,
                    unitSystem = UnitSystem.IMPERIAL
                )
            }
        }
        pumpFrames(300L)

        // Chest PR (100 kg) -> 220.5 lb
        composeRule.onNodeWithText("220.5 lb").assertIsDisplayed()

        // Tap Core on Front anatomy -> bodyweight PR formatted as "20 reps"
        composeRule.onNodeWithTag("muscle_map_front_canvas").performTouchInput {
            click(Offset(width * 0.46f, height * 0.40f))
        }
        pumpFrames(300L)
        composeRule.onNodeWithText("20 reps").assertIsDisplayed()
    }

    @Test
    fun `reselecting chest on front canvas works after selecting another muscle`() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            KinetiqTheme(themeMode = ThemeMode.OBSIDIAN_VOLT) {
                InteractiveMuscleMapCard(
                    muscleRecoveryMap = sampleRecoveryMap(),
                    personalRecords = samplePrs,
                    unitSystem = UnitSystem.METRIC
                )
            }
        }
        pumpFrames(300L)
        // Starts on Chest
        composeRule.onNodeWithText("100 kg").assertIsDisplayed()

        // Tap Quadriceps on Front canvas FIRST (starts Front canvas pointerInput coroutine while selectedMuscle == CHEST)
        composeRule.onNodeWithTag("muscle_map_front_canvas").performTouchInput {
            click(Offset(width * 0.39f, height * 0.62f))
        }
        pumpFrames(300L)
        composeRule.onNodeWithText("140 kg").assertIsDisplayed()

        // Tap Chest again on Front canvas — must switch back from Quadriceps to Chest!
        composeRule.onNodeWithTag("muscle_map_front_canvas").performTouchInput {
            click(Offset(width * 0.40f, height * 0.26f))
        }
        pumpFrames(300L)
        composeRule.onNodeWithText("100 kg").assertIsDisplayed()
        composeRule.onNodeWithText("Fatigued • 35%").assertIsDisplayed()
    }

    @Test
    fun `head and hands return null on hit test without excessive touch slop bleed`() {
        // Back of skull/head must not falsely hit BACK trapezius
        assertNull(
            "Back of skull should not hit BACK",
            AnatomicalBodyModel.hitTest(BodyViewSide.BACK, 0.50f, 0.115f)
        )
        // Palm/fingers must not falsely hit FOREARMS
        assertNull(
            "Hand palm should not hit FOREARMS",
            AnatomicalBodyModel.hitTest(BodyViewSide.FRONT, 0.115f, 0.565f)
        )
        // Feet must not falsely hit CALVES
        assertNull(
            "Foot should not hit CALVES",
            AnatomicalBodyModel.hitTest(BodyViewSide.FRONT, 0.36f, 0.96f)
        )
    }

    @Test
    fun `non anatomical cardio and full body entries do not skew anatomy map header stats`() {
        composeRule.mainClock.autoAdvance = false
        val cardioOnly = mapOf(
            MuscleGroup.CARDIO to MuscleRecoveryStatus(
                muscleGroup = MuscleGroup.CARDIO,
                weeklyWorkingSets = 10,
                recoveryPercent = 30,
                band = RecoveryBand.FATIGUED,
                lastTrainedIso = "2026-12-11",
                hoursSinceTrained = 8,
                averageRpe = 8.5
            ),
            MuscleGroup.FULL_BODY to MuscleRecoveryStatus(
                muscleGroup = MuscleGroup.FULL_BODY,
                weeklyWorkingSets = 8,
                recoveryPercent = 40,
                band = RecoveryBand.FATIGUED,
                lastTrainedIso = "2026-12-11",
                hoursSinceTrained = 10,
                averageRpe = 9.0
            )
        )
        composeRule.setContent {
            KinetiqTheme(themeMode = ThemeMode.OBSIDIAN_VOLT) {
                InteractiveMuscleMapCard(
                    muscleRecoveryMap = cardioOnly,
                    personalRecords = emptyList(),
                    unitSystem = UnitSystem.METRIC
                )
            }
        }
        pumpFrames(300L)
        // Volume header must reflect 0 anatomical sets, not 18 from Cardio + Full Body
        composeRule.onNodeWithText("Tap any muscle · 0 sets (7d)").assertIsDisplayed()

        // Recovery header must reflect 0 fatigued anatomical muscles matching Avg readiness 100%
        composeRule.onNodeWithTag("muscle_map_mode_recovery").performClick()
        pumpFrames(300L)
        composeRule.onNodeWithText("Avg readiness 100% · Ready").assertIsDisplayed()
    }

    @Test
    fun `progress screen charts respect injected todayIso rather than wall clock`() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            KinetiqTheme(themeMode = ThemeMode.OBSIDIAN_VOLT) {
                ProgressScreen(
                    profile = UserProfileEntity(name = "Hamza", currentWeightKg = 80.0, hasCompletedOnboarding = true),
                    completedSessions = listOf(
                        WorkoutSessionEntity(
                            id = 1L,
                            routineName = "Pull Day",
                            dateIso = "2026-06-14",
                            startTimeMillis = 1000L,
                            endTimeMillis = 4600L,
                            status = SessionStatus.COMPLETED.name,
                            totalVolumeKg = 5200.0,
                            totalSetsCompleted = 15
                        )
                    ),
                    bodyProgress = listOf(
                        BodyProgressEntity(id = 1L, dateIso = "2026-06-10", weightKg = 80.5),
                        BodyProgressEntity(id = 2L, dateIso = "2026-06-14", weightKg = 80.0)
                    ),
                    personalRecords = samplePrs,
                    onAddBodyProgress = { _, _ -> },
                    onDeleteBodyProgress = {},
                    muscleVolumeThisWeek = emptyMap(),
                    muscleRecoveryMap = emptyMap(),
                    todayIso = "2026-06-15"
                )
            }
        }
        pumpFrames(350L)
        // Must plot the 2026-06-14 weigh-in relative to todayIso = 2026-06-15
        composeRule.onNodeWithText("06-14").assertIsDisplayed()
    }

    @Test
    fun `narrow viewport with 1_5x font scale keeps legend and inspector within card bounds without clipping`() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, fontScale = 1.5f)) {
                KinetiqTheme(themeMode = ThemeMode.OBSIDIAN_VOLT) {
                    Box(
                        modifier = Modifier
                            .width(320.dp)
                            .background(MaterialTheme.colorScheme.background)
                            .padding(12.dp)
                    ) {
                        InteractiveMuscleMapCard(
                            muscleRecoveryMap = sampleRecoveryMap(),
                            personalRecords = samplePrs,
                            unitSystem = UnitSystem.METRIC
                        )
                    }
                }
            }
        }
        pumpFrames(350L)
        composeRule.onNodeWithTag("muscle_map_mode_recovery").performClick()
        pumpFrames(300L)
        // Tap Quadriceps directly on Front canvas (works at any viewport width)
        composeRule.onNodeWithTag("muscle_map_front_canvas").performTouchInput {
            click(Offset(width * 0.39f, height * 0.62f))
        }
        pumpFrames(300L)

        // All 4 recovery legend labels must fit completely inside the 320dp viewport with positive width!
        listOf("Untrained", "Fresh", "Recovering", "Fatigued").forEach { label ->
            val bounds = composeRule.onNodeWithText(label).getUnclippedBoundsInRoot()
            assertTrue(
                "Legend '$label' clipped past 320dp viewport: left=${bounds.left}, right=${bounds.right}",
                bounds.left >= 0.dp && bounds.right <= 316.dp && (bounds.right - bounds.left) > 10.dp
            )
        }
        val recoveryToggleBounds = composeRule.onNodeWithTag("muscle_map_mode_recovery").getUnclippedBoundsInRoot()
        assertTrue(
            "Recovery toggle clipped past 320dp viewport: right=${recoveryToggleBounds.right}",
            recoveryToggleBounds.right <= 316.dp
        )
        // Capture narrow 1.5x font-scale preview when requested
        if (System.getenv("CAPTURE_VISUAL_PREVIEWS") == "true") {
            val previewDir = File("build/outputs/muscle_map_previews").apply { mkdirs() }
            composeRule.runOnUiThread {
                val view = composeRule.activity.window.decorView.rootView
                val bmp = Bitmap.createBitmap(view.width.coerceAtLeast(1), view.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
                view.draw(AndroidCanvas(bmp))
                FileOutputStream(File(previewDir, "08_narrow_320dp_fontscale_1_5x.png")).use { out ->
                    bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
            }
        }
    }

    @Test
    fun `anatomical muscle polygons have zero cross-muscle overlap and all 11 groups are reachable`() {
        val seenMuscles = mutableSetOf<MuscleGroup>()
        listOf(BodyViewSide.FRONT, BodyViewSide.BACK).forEach { side ->
            for (ix in 4..96 step 2) {
                val nx = ix / 100f
                for (iy in 4..96 step 1) {
                    val ny = iy / 100f
                    val hits = AnatomicalBodyModel.exactHitsAt(side, nx, ny)
                    assertTrue(
                        "Cross-muscle overlap on $side at ($nx, $ny): $hits",
                        hits.size <= 1
                    )
                    if (hits.size == 1) {
                        seenMuscles += hits.first()
                    }
                }
            }
        }
        val expected = setOf(
            MuscleGroup.CHEST, MuscleGroup.BACK, MuscleGroup.SHOULDERS,
            MuscleGroup.QUADRICEPS, MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES,
            MuscleGroup.BICEPS, MuscleGroup.TRICEPS, MuscleGroup.FOREARMS,
            MuscleGroup.CORE, MuscleGroup.CALVES
        )
        assertEquals("All 11 anatomical muscle groups must be directly hit-testable", expected, seenMuscles)
    }

    @Test
    fun `inspector safely sanitizes out of range status values and empty zero rep PR records`() {
        composeRule.mainClock.autoAdvance = false
        val extremeMap = mapOf(
            MuscleGroup.CHEST to MuscleRecoveryStatus(
                muscleGroup = MuscleGroup.CHEST,
                weeklyWorkingSets = -4,
                recoveryPercent = 145,
                band = RecoveryBand.FRESH,
                lastTrainedIso = "2026-12-11",
                hoursSinceTrained = -3,
                averageRpe = 8.0
            )
        )
        val zeroRepPr = ExerciseRecord(
            exerciseId = 42L,
            exerciseName = "Empty Attempt",
            muscleGroup = MuscleGroup.CHEST.name,
            bestWeightKg = 0.0,
            bestReps = 0,
            estimated1RmKg = 0.0,
            bestDateIso = "2026-12-11",
            totalCompletedSets = 1,
            historyPoints = emptyList()
        )
        composeRule.setContent {
            KinetiqTheme(themeMode = ThemeMode.OBSIDIAN_VOLT) {
                InteractiveMuscleMapCard(
                    muscleRecoveryMap = extremeMap,
                    personalRecords = listOf(zeroRepPr),
                    unitSystem = UnitSystem.METRIC
                )
            }
        }
        pumpFrames(300L)
        composeRule.onNodeWithText("Fresh • 100%").assertIsDisplayed()
        composeRule.onNodeWithText("Trained 0h ago").assertIsDisplayed()
        composeRule.onNodeWithText("0/12 sets").assertIsDisplayed()
        composeRule.onNodeWithText("—").assertIsDisplayed()
    }
}
