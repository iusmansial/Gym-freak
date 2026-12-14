package com.example

import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.local.ExerciseCoachingGuide
import com.example.data.local.ExerciseEntity
import com.example.data.local.ExerciseMotionType
import com.example.data.local.RoutineExerciseEntity
import com.example.data.local.SeedData
import com.example.data.local.SessionExerciseEntity
import com.example.data.local.TrainingPlanEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WeeklyScheduleEntity
import com.example.data.local.WorkoutRoutineEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.local.WorkoutSetEntity
import com.example.data.model.Equipment
import com.example.data.model.MuscleGroup
import com.example.data.model.UnitSystem
import com.example.data.repository.FitnessRepository
import com.example.ui.components.ExerciseClipFormat
import com.example.ui.components.ExerciseClipRegistry
import com.example.ui.components.ExerciseDemoPlayerCard
import com.example.ui.components.ExerciseGuideSheet
import com.example.ui.components.ExercisePickerSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveWorkoutScreen
import com.example.ui.screens.RoutineEditorSheet
import com.example.ui.screens.WorkoutsScreen
import com.example.ui.theme.KinetiqTheme
import com.example.ui.viewmodel.RestTimerState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import androidx.test.core.app.ApplicationProvider

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
class ExerciseGuideUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val benchExercise = ExerciseEntity(
        id = 1L,
        name = "Barbell Bench Press",
        muscleGroup = MuscleGroup.CHEST.name,
        equipment = Equipment.BARBELL.name,
        instructions = "Lower bar to mid-chest and press up.",
        defaultSets = 3,
        defaultReps = 10,
        defaultWeightKg = 60.0,
        defaultRestSeconds = 90
    )

    private val squatExercise = ExerciseEntity(
        id = 2L,
        name = "Barbell Back Squat",
        muscleGroup = MuscleGroup.QUADRICEPS.name,
        equipment = Equipment.BARBELL.name,
        instructions = "Squat to parallel and drive up.",
        defaultSets = 4,
        defaultReps = 8,
        defaultWeightKg = 80.0,
        defaultRestSeconds = 120
    )

    private fun pumpFrames(totalMs: Long = 1000L) {
        val steps = (totalMs / 16L).coerceAtLeast(1)
        repeat(steps.toInt()) {
            ShadowLooper.idleMainLooper()
            composeRule.mainClock.advanceTimeByFrame()
        }
        ShadowLooper.idleMainLooper()
    }

    @Test
    fun `exercise guide sheet displays animated demo controls info and video tutorial action`() {
        composeRule.mainClock.autoAdvance = false
        var dismissed = false

        composeRule.setContent {
            KinetiqTheme {
                ExerciseGuideSheet(
                    exercise = benchExercise,
                    unitSystem = UnitSystem.METRIC,
                    onDismiss = { dismissed = true }
                )
            }
        }
        pumpFrames(1000L)

        composeRule.onNodeWithTag("exercise_guide_title").assertIsDisplayed()
        composeRule.onNodeWithTag("exercise_demo_player").assertIsDisplayed()
        composeRule.onNodeWithTag("exercise_video_tutorial_btn").performScrollTo().assertIsDisplayed()

        // Toggle speed 1x -> 0.5x
        composeRule.onNodeWithTag("demo_speed_btn").performScrollTo()
        composeRule.onNodeWithText("1×").assertIsDisplayed()
        composeRule.onNodeWithTag("demo_speed_btn").performClick()
        pumpFrames(200L)
        composeRule.onNodeWithText("0.5×").assertIsDisplayed()

        // Toggle play -> pause
        composeRule.onNodeWithContentDescription("Pause animation").assertIsDisplayed()
        composeRule.onNodeWithTag("demo_play_pause_btn").performClick()
        pumpFrames(200L)
        composeRule.onNodeWithContentDescription("Play animation").assertIsDisplayed()

        // Tap phase pill 2 -> jumps to phase 2 and remains paused
        composeRule.onNodeWithTag("demo_phase_pill_1").performClick()
        pumpFrames(200L)
        composeRule.onNodeWithContentDescription("Play animation").assertIsDisplayed()

        // Close sheet
        composeRule.onNodeWithTag("exercise_guide_close_btn").performScrollTo().performClick()
        pumpFrames(600L)
        assertTrue(dismissed)
    }

    @Test
    fun `tapping exercise on home screen opens animated guide sheet`() {
        composeRule.mainClock.autoAdvance = false
        val todayDow = FitnessRepository.todayDayOfWeekMon1()
        val plan = TrainingPlanEntity(id = 1L, name = "Push Pull Legs", isActive = true)
        val routine = WorkoutRoutineEntity(id = 10L, planId = 1L, name = "Push Day", focusTag = "Chest")
        val routineEx = RoutineExerciseEntity(id = 100L, routineId = 10L, exerciseId = 1L, orderIndex = 0, targetSets = 3, targetReps = 10)
        val schedule = WeeklyScheduleEntity(id = "1_$todayDow", planId = 1L, dayOfWeek = todayDow, routineId = 10L)

        composeRule.setContent {
            KinetiqTheme {
                HomeScreen(
                    profile = UserProfileEntity(name = "Ali", hasCompletedOnboarding = true),
                    plans = listOf(plan),
                    routines = listOf(routine),
                    routineExercises = listOf(routineEx),
                    exercises = listOf(benchExercise),
                    schedules = listOf(schedule),
                    activeSession = null,
                    activeElapsedSeconds = 0L,
                    completedSessions = emptyList(),
                    mealLogs = emptyList(),
                    waterLogs = emptyList(),
                    onStartRoutine = {},
                    onResumeActiveSession = {},
                    onQuickStartWorkout = {},
                    onLogWater = {},
                    onNavigateToWorkouts = {},
                    onNavigateToNutrition = {},
                    onNavigateToProgress = {}
                )
            }
        }
        pumpFrames(400L)

        composeRule.onNodeWithText("Barbell Bench Press").performClick()
        pumpFrames(1000L)

        composeRule.onNodeWithTag("exercise_demo_player").assertIsDisplayed()
        composeRule.onNodeWithTag("exercise_guide_title").assertIsDisplayed()
    }

    @Test
    fun `tapping exercise in workouts library and schedule opens animated guide sheet`() {
        composeRule.mainClock.autoAdvance = false
        val todayDow = FitnessRepository.todayDayOfWeekMon1()
        val plan = TrainingPlanEntity(id = 1L, name = "Strength Plan", isActive = true)
        val routine = WorkoutRoutineEntity(id = 10L, planId = 1L, name = "Upper Day", focusTag = "Chest")
        val routineEx = RoutineExerciseEntity(id = 100L, routineId = 10L, exerciseId = 1L, orderIndex = 0, targetSets = 3, targetReps = 10)
        val schedule = WeeklyScheduleEntity(id = "1_$todayDow", planId = 1L, dayOfWeek = todayDow, routineId = 10L)

        composeRule.setContent {
            KinetiqTheme {
                WorkoutsScreen(
                    plans = listOf(plan),
                    routines = listOf(routine),
                    routineExercises = listOf(routineEx),
                    schedules = listOf(schedule),
                    exercises = listOf(benchExercise, squatExercise),
                    completedSessions = emptyList(),
                    allSessionExercises = emptyList(),
                    allWorkoutSets = emptyList(),
                    personalRecords = emptyList(),
                    unitSystem = UnitSystem.METRIC,
                    onCreatePlan = { _, _ -> },
                    onSelectPlan = {},
                    onDeletePlan = {},
                    onAssignRoutineToDay = { _, _, _ -> },
                    onSaveRoutine = { _, _, _, _, _, _ -> },
                    onRenameRoutine = { _, _ -> },
                    onDuplicateRoutine = {},
                    onDeleteRoutine = {},
                    onStartRoutine = {},
                    onToggleExerciseFavorite = { _, _ -> },
                    onSaveCustomExercise = {},
                    onUpdateExerciseNotes = { _, _ -> },
                    onDeleteCustomExercise = {},
                    onDeleteCompletedSession = {}
                )
            }
        }
        pumpFrames(400L)

        // Tap exercise inside Schedule tab
        composeRule.onNodeWithText("Barbell Bench Press").performClick()
        pumpFrames(1000L)
        composeRule.onNodeWithTag("exercise_demo_player").assertIsDisplayed()

        // Close sheet and switch to Library tab
        composeRule.onNodeWithTag("exercise_guide_close_btn").performClick()
        pumpFrames(800L)
        composeRule.onNodeWithTag("workouts_tab_2").performClick()
        pumpFrames(400L)

        composeRule.onNodeWithText("Barbell Back Squat").performClick()
        pumpFrames(1000L)
        composeRule.onNodeWithTag("exercise_demo_player").assertIsDisplayed()
    }

    @Test
    fun `tapping exercise header in live workout opens animated guide sheet`() {
        composeRule.mainClock.autoAdvance = false
        val session = WorkoutSessionEntity(
            id = 1L,
            routineName = "Push Day",
            dateIso = "2026-12-09",
            startTimeMillis = 1000L
        )
        val se = SessionExerciseEntity(
            id = 10L,
            sessionId = 1L,
            exerciseId = 1L,
            exerciseName = "Barbell Bench Press",
            muscleGroup = MuscleGroup.CHEST.name,
            isBodyweight = false,
            orderIndex = 0
        )
        val set = WorkoutSetEntity(
            id = 100L,
            sessionExerciseId = 10L,
            setNumber = 1,
            targetReps = 10,
            actualReps = 10,
            weightKg = 60.0
        )

        composeRule.setContent {
            KinetiqTheme {
                LiveWorkoutScreen(
                    session = session,
                    sessionExercises = listOf(se),
                    allSets = listOf(set),
                    exerciseLibrary = listOf(benchExercise),
                    unitSystem = UnitSystem.METRIC,
                    elapsedSeconds = 65L,
                    restTimer = RestTimerState(),
                    defaultRestSeconds = 90,
                    previousPerformanceLookup = { null },
                    onMinimize = {},
                    onTogglePause = {},
                    onToggleSetCompleted = { _, _, _ -> },
                    onUpdateSetValues = { _, _, _ -> },
                    onAddSet = { _, _ -> },
                    onDeleteSet = { _, _ -> },
                    onAddExercise = {},
                    onReplaceExercise = { _, _ -> },
                    onToggleSkipExercise = {},
                    onUpdateExerciseNotes = { _, _ -> },
                    onRemoveExercise = {},
                    onStartCustomRest = {},
                    onAdjustRest = {},
                    onToggleRestPause = {},
                    onSkipRest = {},
                    onFinishWorkout = {},
                    onCancelWorkout = {}
                )
            }
        }
        pumpFrames(400L)

        composeRule.onNodeWithText("Barbell Bench Press").performClick()
        pumpFrames(1000L)

        composeRule.onNodeWithTag("exercise_demo_player").assertIsDisplayed()
        composeRule.onNodeWithTag("exercise_video_tutorial_btn").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `tapping preview icon in exercise picker opens animated guide sheet`() {
        composeRule.mainClock.autoAdvance = false

        composeRule.setContent {
            KinetiqTheme {
                ExercisePickerSheet(
                    exercises = listOf(benchExercise, squatExercise),
                    onAddSingle = {},
                    onDismiss = {}
                )
            }
        }
        pumpFrames(1000L)

        composeRule.onNodeWithTag("picker_preview_1").performClick()
        pumpFrames(1000L)

        composeRule.onNodeWithTag("exercise_demo_player").assertIsDisplayed()
        composeRule.onNodeWithTag("exercise_guide_title").assertIsDisplayed()
    }

    @Test
    fun `tapping exercise in routine editor opens animated guide sheet`() {
        composeRule.mainClock.autoAdvance = false
        val routine = WorkoutRoutineEntity(id = 10L, planId = 1L, name = "Upper", focusTag = "Chest")
        val routineEx = RoutineExerciseEntity(id = 100L, routineId = 10L, exerciseId = 1L, orderIndex = 0)

        composeRule.setContent {
            KinetiqTheme {
                RoutineEditorSheet(
                    editingRoutine = routine,
                    existingRoutineExercises = listOf(routineEx),
                    exerciseLibrary = listOf(benchExercise, squatExercise),
                    unitSystem = UnitSystem.METRIC,
                    onSave = { _, _, _, _ -> },
                    onDismiss = {}
                )
            }
        }
        pumpFrames(1000L)

        composeRule.onNodeWithText("Barbell Bench Press").performClick()
        pumpFrames(1000L)

        composeRule.onNodeWithTag("exercise_demo_player").assertIsDisplayed()
    }

    @Test
    fun `tapping video tutorial button launches youtube form search intent`() {
        composeRule.mainClock.autoAdvance = false

        composeRule.setContent {
            KinetiqTheme {
                ExerciseGuideSheet(
                    exercise = benchExercise,
                    unitSystem = UnitSystem.METRIC,
                    onDismiss = {}
                )
            }
        }
        pumpFrames(1000L)

        composeRule.onNodeWithTag("exercise_video_tutorial_btn").performScrollTo().performClick()
        pumpFrames(200L)

        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val startedIntent = Shadows.shadowOf(app).nextStartedActivity
        assertNotNull(startedIntent)
        assertEquals(Intent.ACTION_VIEW, startedIntent.action)
        assertTrue(startedIntent.dataString!!.contains("youtube.com/results?search_query="))
        assertTrue(startedIntent.dataString!!.contains("Barbell+Bench+Press"))
    }

    @Test
    fun `all 24 exercise motion types render cleanly through full animation cycle`() {
        composeRule.mainClock.autoAdvance = false
        val starter = SeedData.starterExercises()
        val representativeByMotion = ExerciseMotionType.entries.associateWith { targetType ->
            starter.firstOrNull { ExerciseCoachingGuide.resolveMotionType(it) == targetType }
                ?: benchExercise
        }

        var currentMotion by mutableStateOf(ExerciseMotionType.BENCH_PRESS)

        composeRule.setContent {
            KinetiqTheme {
                val ex = representativeByMotion.getValue(currentMotion)
                val guide = ExerciseCoachingGuide.forExercise(ex).copy(motionType = currentMotion)
                ExerciseDemoPlayerCard(exercise = ex, guide = guide)
            }
        }

        ExerciseMotionType.entries.forEach { motion ->
            currentMotion = motion
            pumpFrames(400L)
            composeRule.onNodeWithTag("exercise_demo_player").assertIsDisplayed()
            composeRule.onNodeWithTag("demo_phase_pill_1").performClick()
            pumpFrames(100L)
            composeRule.onNodeWithTag("demo_phase_pill_2").performClick()
            pumpFrames(100L)
            composeRule.onNodeWithTag("demo_play_pause_btn").performClick()
            pumpFrames(200L)
        }
    }

    @Test
    fun `triceps extension phase pills stay synced with extension keyframes and light theme renders cleanly`() {
        composeRule.mainClock.autoAdvance = false
        val ropePushdown = SeedData.starterExercises().first { it.name == "Triceps Rope Pushdown" }

        composeRule.setContent {
            KinetiqTheme(themeMode = com.example.data.model.ThemeMode.LIGHT) {
                ExerciseGuideSheet(
                    exercise = ropePushdown,
                    unitSystem = UnitSystem.IMPERIAL,
                    onDismiss = {}
                )
            }
        }
        pumpFrames(600L)
        // While playing, status remains steady LIVE DEMO instead of auto-switching phase pills
        composeRule.onNodeWithText("LIVE DEMO").assertIsDisplayed()

        composeRule.onNodeWithTag("demo_phase_pill_0").performClick()
        pumpFrames(150L)
        composeRule.onNodeWithText("SETUP • STRETCH").assertIsDisplayed()

        composeRule.onNodeWithTag("demo_phase_pill_1").performClick()
        pumpFrames(150L)
        composeRule.onNodeWithText("EXTEND • LOCKOUT").assertIsDisplayed()

        composeRule.onNodeWithTag("demo_phase_pill_2").performClick()
        pumpFrames(150L)
        composeRule.onNodeWithText("PEAK SQUEEZE").assertIsDisplayed()

        composeRule.onNodeWithTag("exercise_video_tutorial_btn").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `all 24 exercise motion types resolve bundled offline mp4 video clips in app assets`() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        ExerciseClipRegistry.clearCacheForTest()
        val files = ExerciseClipRegistry.listClipFiles(context)
        assertTrue("Expected at least 24 bundled mp4 clips, found ${files.size}", files.size >= 24)

        ExerciseMotionType.entries.forEach { motion ->
            val clip = ExerciseClipRegistry.resolve(context, motion, isDark = true)
            assertNotNull("Missing bundled MP4 clip for $motion", clip)
            assertEquals(ExerciseClipFormat.MP4_VIDEO, clip!!.format)
            context.assets.open(clip.assetPath).use { stream ->
                assertTrue("Clip ${clip.assetPath} should be non-empty", stream.read() != -1)
            }
        }
    }
}
