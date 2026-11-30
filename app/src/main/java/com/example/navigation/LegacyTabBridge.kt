package com.example.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.model.ThemePolarity
import com.example.data.local.WorkoutSetEntity
import com.example.data.model.SetType
import com.example.data.model.ThemeMode
import com.example.ui.screens.LiveWorkoutScreen
import com.example.ui.screens.NutritionScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.WorkoutCompletionDialog
import com.example.ui.screens.WorkoutsScreen
import com.example.ui.theme.KinetiqTheme
import com.example.ui.viewmodel.FitnessViewModel
import com.example.ui.viewmodel.RestTimerState

/**
 * Strangler Fig theme wrapper keeping unmigrated legacy tabs & sheets aligned with
 * the Signal Orange Dual-Polarity token choice until Stages 3–7 upgrade them.
 */
@Composable
fun LegacyThemeBridge(
    polarity: ThemePolarity,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val legacyMode = when (polarity) {
        ThemePolarity.DARK -> ThemeMode.CARBON_EMBER
        ThemePolarity.LIGHT -> ThemeMode.LIGHT
        ThemePolarity.SYSTEM -> if (systemDark) ThemeMode.CARBON_EMBER else ThemeMode.LIGHT
    }
    KinetiqTheme(themeMode = legacyMode, content = content)
}

/** Lazily hosts legacy Workouts, Nutrition, Progress & Profile tabs inside the v3 shell. */
@Composable
fun LegacyTabScreen(
    route: String,
    polarity: ThemePolarity,
    onShowMessage: (String) -> Unit,
    vm: FitnessViewModel = viewModel()
) {
    val snackbar by vm.snackbarMessage.collectAsStateWithLifecycle()
    LaunchedEffect(snackbar) {
        snackbar?.let {
            onShowMessage(it)
            vm.clearSnackbar()
        }
    }

    LegacyThemeBridge(polarity) {
        val profile by vm.profile.collectAsStateWithLifecycle()
        val completedSessions by vm.completedSessions.collectAsStateWithLifecycle()
        val personalRecords by vm.personalRecords.collectAsStateWithLifecycle()
        val muscleVolumeThisWeek by vm.muscleVolumeThisWeek.collectAsStateWithLifecycle()

        when (route) {
            KinetiqRoutes.WORKOUTS -> {
                val plans by vm.plans.collectAsStateWithLifecycle()
                val routines by vm.routines.collectAsStateWithLifecycle()
                val routineExercises by vm.routineExercises.collectAsStateWithLifecycle()
                val schedules by vm.schedules.collectAsStateWithLifecycle()
                val exercises by vm.exercises.collectAsStateWithLifecycle()
                val allSessionExercises by vm.allSessionExercises.collectAsStateWithLifecycle()
                val allWorkoutSets by vm.allWorkoutSets.collectAsStateWithLifecycle()
                WorkoutsScreen(
                    plans = plans, routines = routines, routineExercises = routineExercises,
                    schedules = schedules, exercises = exercises, completedSessions = completedSessions,
                    allSessionExercises = allSessionExercises, allWorkoutSets = allWorkoutSets,
                    personalRecords = personalRecords, unitSystem = profile.unitEnum(),
                    onCreatePlan = remember(vm) { { n, d -> vm.createTrainingPlan(n, d) } },
                    onSelectPlan = remember(vm) { { vm.setActivePlan(it) } },
                    onDeletePlan = remember(vm) { { vm.deleteTrainingPlan(it) } },
                    onAssignRoutineToDay = remember(vm) { { pId, day, rId -> vm.assignRoutineToDay(pId, day, rId) } },
                    onSaveRoutine = remember(vm) { { rId, pId, n, f, nt, items -> vm.saveRoutine(rId, pId, n, f, nt, items) } },
                    onRenameRoutine = remember(vm) { { rId, n -> vm.renameRoutine(rId, n) } },
                    onDuplicateRoutine = remember(vm) { { vm.duplicateRoutine(it) } },
                    onDeleteRoutine = remember(vm) { { vm.deleteRoutine(it) } },
                    onStartRoutine = remember(vm) { { vm.startWorkoutFromRoutine(it) } },
                    onToggleExerciseFavorite = remember(vm) { { id, fav -> vm.toggleExerciseFavorite(id, fav) } },
                    onSaveCustomExercise = remember(vm) { { vm.saveCustomExercise(it) } },
                    onUpdateExerciseNotes = remember(vm) { { ex, nt -> vm.updateExerciseNotes(ex, nt) } },
                    onDeleteCustomExercise = remember(vm) { { vm.deleteCustomExercise(it) } },
                    onDeleteCompletedSession = remember(vm) { { vm.deleteCompletedSession(it) } },
                    onCreateCustomExerciseAndSelect = remember(vm) { { ex, onCreated -> vm.addCustomExerciseAndReturn(ex, onCreated) } },
                    onApplyProgramTemplate = remember<(String) -> Unit>(vm) { { vm.applyProgramTemplate(it) } },
                    onRepeatWorkoutSession = remember<(Long) -> Unit>(vm) { { vm.repeatWorkoutSession(it) } }
                )
            }
            KinetiqRoutes.NUTRITION -> {
                val selectedDate by vm.selectedNutritionDate.collectAsStateWithLifecycle()
                val foods by vm.foods.collectAsStateWithLifecycle()
                val mealLogs by vm.mealLogs.collectAsStateWithLifecycle()
                val savedMeals by vm.savedMeals.collectAsStateWithLifecycle()
                val dietPlanDays by vm.dietPlanDays.collectAsStateWithLifecycle()
                val waterLogs by vm.waterLogs.collectAsStateWithLifecycle()
                val recommended = remember(profile) {
                    vm.estimateNutritionTargets(
                        profile.age, profile.isMale, profile.heightCm, profile.currentWeightKg,
                        profile.activityEnum(), profile.goalEnum()
                    )
                }
                NutritionScreen(
                    profile = profile, selectedDateIso = selectedDate, foods = foods, mealLogs = mealLogs,
                    savedMeals = savedMeals, dietPlanDays = dietPlanDays, waterLogs = waterLogs,
                    recommendedTargets = recommended,
                    onSelectDate = remember(vm) { { vm.setNutritionDate(it) } },
                    onLogFood = remember(vm) { { mt, f, q -> vm.logFood(mt, f, q) } },
                    onLogSavedMeal = remember(vm) { { mt, sm -> vm.logSavedMeal(mt, sm) } },
                    onDeleteMealLog = remember(vm) { { vm.deleteMealLog(it) } },
                    onAddCustomFood = remember(vm) { { vm.addCustomFood(it) } },
                    onToggleFoodFavorite = remember(vm) { { id, fav -> vm.toggleFoodFavorite(id, fav) } },
                    onSaveRecipe = remember(vm) { { vm.saveMealRecipe(it) } },
                    onDeleteRecipe = remember(vm) { { vm.deleteSavedMeal(it) } },
                    onSaveDietPlanEntry = remember(vm) { { vm.saveDietPlanEntry(it) } },
                    onCopyDietDayToLog = remember(vm) { { vm.copyDietDayToSelectedDate(it) } },
                    onLogWater = remember(vm) { { ml, date -> vm.logWater(ml, date) } },
                    onSaveTargets = { c, p, cb, f, w ->
                        vm.updateProfile(profile.copy(dailyCalorieTarget = c, proteinTargetG = p, carbsTargetG = cb, fatTargetG = f, waterTargetMl = w))
                    },
                    onQuickAddCalories = remember(vm) { { mt, lbl, c, p, cb, f -> vm.quickAddCalories(mt, lbl, c, p, cb, f) } }
                )
            }
            KinetiqRoutes.PROGRESS -> {
                val bodyProgress by vm.bodyProgress.collectAsStateWithLifecycle()
                ProgressScreen(
                    profile = profile, completedSessions = completedSessions, bodyProgress = bodyProgress,
                    personalRecords = personalRecords, muscleVolumeThisWeek = muscleVolumeThisWeek,
                    onAddBodyProgress = remember(vm) { { e, uri -> vm.addBodyProgress(e, uri) } },
                    onDeleteBodyProgress = remember(vm) { { vm.deleteBodyProgress(it) } }
                )
            }
            KinetiqRoutes.PROFILE -> ProfileScreen(
                profile = profile, totalWorkouts = completedSessions.size,
                onUpdateProfile = remember(vm) { { vm.updateProfile(it) } },
                onSetThemeMode = remember(vm) { { vm.setThemeMode(it) } },
                onSetUnitSystem = remember(vm) { { vm.setUnitSystem(it) } },
                onExportBackup = remember(vm) { { vm.exportBackup(it) } },
                onImportBackup = remember(vm) { { vm.importBackup(it) } },
                onResetData = remember(vm) { { vm.resetAllData() } },
                onReopenOnboarding = remember<() -> Unit>(vm) { { vm.reopenOnboarding() } },
                onOpenDesignKit = remember<() -> Unit>(vm) { { vm.openDesignKitPreview() } }
            )
        }
    }
}

/** Temporary Strangler Fig overlay hosting LiveWorkoutScreen until Stage 3 migration. */
@Composable
fun LegacyLiveWorkoutOverlayHost(
    polarity: ThemePolarity,
    showLiveOverlay: Boolean,
    vm: FitnessViewModel = viewModel()
) {
    LegacyThemeBridge(polarity) {
        val profile by vm.profile.collectAsStateWithLifecycle()
        val activeSession by vm.activeSession.collectAsStateWithLifecycle()
        val exercises by vm.exercises.collectAsStateWithLifecycle()
        val allSessionExercises by vm.allSessionExercises.collectAsStateWithLifecycle()
        val allWorkoutSets by vm.allWorkoutSets.collectAsStateWithLifecycle()
        val previousPerformanceMap by vm.previousPerformanceMap.collectAsStateWithLifecycle()
        val personalRecords by vm.personalRecords.collectAsStateWithLifecycle()
        val completionSummary by vm.completionSummary.collectAsStateWithLifecycle()

        AnimatedVisibility(
            visible = showLiveOverlay && activeSession != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            val session = activeSession
            if (session != null) {
                val sessionEx = remember(allSessionExercises, session.id) {
                    allSessionExercises.filter { it.sessionId == session.id }.sortedBy { it.orderIndex }
                }
                LiveWorkoutScreen(
                    session = session, sessionExercises = sessionEx, allSets = allWorkoutSets,
                    exerciseLibrary = exercises, unitSystem = profile.unitEnum(),
                    elapsedSeconds = 0L, restTimer = RestTimerState(), defaultRestSeconds = profile.defaultRestSeconds,
                    previousPerformanceLookup = remember(vm) { { exId -> vm.previousPerformanceForExercise(exId) } },
                    onMinimize = remember(vm) { { vm.minimizeLiveWorkout() } },
                    onTogglePause = remember(vm) { { vm.togglePauseWorkout() } },
                    onToggleSetCompleted = remember(vm) { { s, n, r -> vm.toggleSetCompleted(s, n, r) } },
                    onUpdateSetValues = remember(vm) { { s, w, r -> vm.updateSetValues(s, w, r) } },
                    onAddSet = remember(vm) { { seId, bw -> vm.addSetToExercise(seId, bw) } },
                    onDeleteSet = remember(vm) { { sId, seId -> vm.deleteSet(sId, seId) } },
                    onAddExercise = remember(vm) { { vm.addExerciseToSession(it) } },
                    onReplaceExercise = remember(vm) { { se, ex -> vm.replaceSessionExercise(se, ex) } },
                    onToggleSkipExercise = remember(vm) { { vm.toggleSkipExercise(it) } },
                    onUpdateExerciseNotes = remember(vm) { { se, nt -> vm.updateSessionExerciseNotes(se, nt) } },
                    onRemoveExercise = remember(vm) { { vm.removeSessionExercise(it) } },
                    onStartCustomRest = remember(vm) { { sec -> vm.startRestTimer(sec, "Custom Rest") } },
                    onAdjustRest = remember(vm) { { delta -> vm.adjustRestTimer(delta) } },
                    onToggleRestPause = remember(vm) { { vm.toggleRestTimerPause() } },
                    onSkipRest = remember(vm) { { vm.skipRestTimer() } },
                    onFinishWorkout = remember(vm) { { notes -> vm.finishActiveWorkout(notes) } },
                    onCancelWorkout = remember(vm) { { vm.cancelActiveWorkout() } },
                    onAddExercises = remember(vm) { { vm.addExercisesToSession(it) } },
                    onCreateCustomExercise = remember(vm) { { ex, cb -> vm.addCustomExerciseAndReturn(ex, cb) } },
                    previousPerformanceMap = previousPerformanceMap, elapsedSecondsFlow = vm.activeElapsedSeconds,
                    restTimerFlow = vm.restTimer,
                    onUpdateSetType = remember<(WorkoutSetEntity, SetType) -> Unit>(vm) { { s, t -> vm.updateSetType(s, t) } },
                    personalRecords = personalRecords
                )
            }
        }
        completionSummary?.let { summary ->
            WorkoutCompletionDialog(
                summary = summary,
                unitSystem = profile.unitEnum(),
                onDismiss = { vm.dismissCompletionSummary() }
            )
        }
    }
}
