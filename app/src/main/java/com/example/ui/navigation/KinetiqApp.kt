package com.example.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.icons.KinetiqIcons
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveWorkoutScreen
import com.example.ui.screens.NutritionScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.WorkoutCompletionDialog
import com.example.ui.screens.WorkoutsScreen
import com.example.ui.theme.KinetiqTheme
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.viewmodel.FitnessViewModel

const val ROUTE_HOME = "home"
const val ROUTE_WORKOUTS = "workouts"
const val ROUTE_NUTRITION = "nutrition"
const val ROUTE_PROGRESS = "progress"
const val ROUTE_PROFILE = "profile"

private data class BottomDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun KinetiqApp(vm: FitnessViewModel = viewModel()) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val exercises by vm.exercises.collectAsStateWithLifecycle()
    val plans by vm.plans.collectAsStateWithLifecycle()
    val routines by vm.routines.collectAsStateWithLifecycle()
    val routineExercises by vm.routineExercises.collectAsStateWithLifecycle()
    val schedules by vm.schedules.collectAsStateWithLifecycle()
    val activeSession by vm.activeSession.collectAsStateWithLifecycle()
    val completedSessions by vm.completedSessions.collectAsStateWithLifecycle()
    val allSessionExercises by vm.allSessionExercises.collectAsStateWithLifecycle()
    val allWorkoutSets by vm.allWorkoutSets.collectAsStateWithLifecycle()
    val foods by vm.foods.collectAsStateWithLifecycle()
    val mealLogs by vm.mealLogs.collectAsStateWithLifecycle()
    val savedMeals by vm.savedMeals.collectAsStateWithLifecycle()
    val dietPlanDays by vm.dietPlanDays.collectAsStateWithLifecycle()
    val waterLogs by vm.waterLogs.collectAsStateWithLifecycle()
    val bodyProgress by vm.bodyProgress.collectAsStateWithLifecycle()
    val personalRecords by vm.personalRecords.collectAsStateWithLifecycle()

    val selectedNutritionDate by vm.selectedNutritionDate.collectAsStateWithLifecycle()
    val showLiveWorkout by vm.showLiveWorkout.collectAsStateWithLifecycle()
    val activeElapsedSeconds by vm.activeElapsedSeconds.collectAsStateWithLifecycle()
    val restTimer by vm.restTimer.collectAsStateWithLifecycle()
    val completionSummary by vm.completionSummary.collectAsStateWithLifecycle()
    val snackbarMessage by vm.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        if (snackbarMessage != null) {
            snackbarHostState.showSnackbar(snackbarMessage!!)
            vm.clearSnackbar()
        }
    }

    KinetiqTheme(themeMode = profile.themeEnum()) {
        val extras = KinetiqThemeExtras.colors
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination

        val destinations = remember {
            listOf(
                BottomDestination(ROUTE_HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
                BottomDestination(ROUTE_WORKOUTS, "Workouts", KinetiqIcons.FullBody, KinetiqIcons.FullBody),
                BottomDestination(ROUTE_NUTRITION, "Nutrition", KinetiqIcons.Nutrition, KinetiqIcons.Nutrition),
                BottomDestination(ROUTE_PROGRESS, "Progress", KinetiqIcons.Progress, KinetiqIcons.Progress),
                BottomDestination(ROUTE_PROFILE, "Profile", Icons.Rounded.Person, Icons.Outlined.Person)
            )
        }

        fun navigateTo(route: String) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 680.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = extras.cardSurface
                        ) {
                            destinations.forEach { dest ->
                                val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    },
                                    label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = extras.accent,
                                        selectedTextColor = extras.accent,
                                        indicatorColor = extras.accentContainer
                                    ),
                                    modifier = Modifier.testTag("nav_${dest.route}")
                                )
                            }
                        }
                    }

                    Scaffold(
                        modifier = Modifier.weight(1f),
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        bottomBar = {
                            if (!useRail) {
                                NavigationBar(
                                    containerColor = extras.cardSurface,
                                    tonalElevation = 0.dp
                                ) {
                                    destinations.forEach { dest ->
                                        val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateTo(dest.route) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = dest.label,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = dest.label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    maxLines = 1
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = extras.accent,
                                                selectedTextColor = extras.accent,
                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                indicatorColor = extras.accentContainer
                                            ),
                                            modifier = Modifier.testTag("nav_${dest.route}")
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_HOME,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            composable(ROUTE_HOME) {
                                HomeScreen(
                                    profile = profile,
                                    plans = plans,
                                    routines = routines,
                                    routineExercises = routineExercises,
                                    exercises = exercises,
                                    schedules = schedules,
                                    activeSession = activeSession,
                                    activeElapsedSeconds = activeElapsedSeconds,
                                    completedSessions = completedSessions,
                                    mealLogs = mealLogs,
                                    waterLogs = waterLogs,
                                    onStartRoutine = { vm.startWorkoutFromRoutine(it) },
                                    onResumeActiveSession = { vm.openLiveWorkout() },
                                    onQuickStartWorkout = { vm.startQuickWorkout() },
                                    onLogWater = { ml -> vm.logWater(ml) },
                                    onNavigateToWorkouts = { navigateTo(ROUTE_WORKOUTS) },
                                    onNavigateToNutrition = { navigateTo(ROUTE_NUTRITION) },
                                    onNavigateToProgress = { navigateTo(ROUTE_PROGRESS) }
                                )
                            }

                            composable(ROUTE_WORKOUTS) {
                                WorkoutsScreen(
                                    plans = plans,
                                    routines = routines,
                                    routineExercises = routineExercises,
                                    schedules = schedules,
                                    exercises = exercises,
                                    completedSessions = completedSessions,
                                    allSessionExercises = allSessionExercises,
                                    allWorkoutSets = allWorkoutSets,
                                    personalRecords = personalRecords,
                                    unitSystem = profile.unitEnum(),
                                    onCreatePlan = { n, d -> vm.createTrainingPlan(n, d) },
                                    onSelectPlan = { vm.setActivePlan(it) },
                                    onDeletePlan = { vm.deleteTrainingPlan(it) },
                                    onAssignRoutineToDay = { pId, day, rId -> vm.assignRoutineToDay(pId, day, rId) },
                                    onSaveRoutine = { rId, pId, n, f, nt, items -> vm.saveRoutine(rId, pId, n, f, nt, items) },
                                    onRenameRoutine = { rId, n -> vm.renameRoutine(rId, n) },
                                    onDuplicateRoutine = { vm.duplicateRoutine(it) },
                                    onDeleteRoutine = { vm.deleteRoutine(it) },
                                    onStartRoutine = { vm.startWorkoutFromRoutine(it) },
                                    onToggleExerciseFavorite = { id, fav -> vm.toggleExerciseFavorite(id, fav) },
                                    onSaveCustomExercise = { vm.saveCustomExercise(it) },
                                    onUpdateExerciseNotes = { ex, nt -> vm.updateExerciseNotes(ex, nt) },
                                    onDeleteCustomExercise = { vm.deleteCustomExercise(it) },
                                    onDeleteCompletedSession = { vm.deleteCompletedSession(it) }
                                )
                            }

                            composable(ROUTE_NUTRITION) {
                                val recommended = remember(profile) {
                                    vm.estimateNutritionTargets(
                                        age = profile.age,
                                        isMale = profile.isMale,
                                        heightCm = profile.heightCm,
                                        weightKg = profile.currentWeightKg,
                                        activityLevel = profile.activityEnum(),
                                        goal = profile.goalEnum()
                                    )
                                }
                                NutritionScreen(
                                    profile = profile,
                                    selectedDateIso = selectedNutritionDate,
                                    foods = foods,
                                    mealLogs = mealLogs,
                                    savedMeals = savedMeals,
                                    dietPlanDays = dietPlanDays,
                                    waterLogs = waterLogs,
                                    recommendedTargets = recommended,
                                    onSelectDate = { vm.setNutritionDate(it) },
                                    onLogFood = { mt, f, q -> vm.logFood(mt, f, q) },
                                    onLogSavedMeal = { mt, sm -> vm.logSavedMeal(mt, sm) },
                                    onDeleteMealLog = { vm.deleteMealLog(it) },
                                    onAddCustomFood = { vm.addCustomFood(it) },
                                    onToggleFoodFavorite = { id, fav -> vm.toggleFoodFavorite(id, fav) },
                                    onSaveRecipe = { vm.saveMealRecipe(it) },
                                    onDeleteRecipe = { vm.deleteSavedMeal(it) },
                                    onSaveDietPlanEntry = { vm.saveDietPlanEntry(it) },
                                    onCopyDietDayToLog = { vm.copyDietDayToSelectedDate(it) },
                                    onLogWater = { ml, date -> vm.logWater(ml, date) },
                                    onSaveTargets = { c, p, cb, f, w ->
                                        vm.updateProfile(
                                            profile.copy(
                                                dailyCalorieTarget = c,
                                                proteinTargetG = p,
                                                carbsTargetG = cb,
                                                fatTargetG = f,
                                                waterTargetMl = w
                                            )
                                        )
                                    }
                                )
                            }

                            composable(ROUTE_PROGRESS) {
                                ProgressScreen(
                                    profile = profile,
                                    completedSessions = completedSessions,
                                    bodyProgress = bodyProgress,
                                    personalRecords = personalRecords,
                                    onAddBodyProgress = { entry, uri -> vm.addBodyProgress(entry, uri) },
                                    onDeleteBodyProgress = { vm.deleteBodyProgress(it) }
                                )
                            }

                            composable(ROUTE_PROFILE) {
                                ProfileScreen(
                                    profile = profile,
                                    totalWorkouts = completedSessions.size,
                                    onUpdateProfile = { vm.updateProfile(it) },
                                    onSetThemeMode = { vm.setThemeMode(it) },
                                    onSetUnitSystem = { vm.setUnitSystem(it) },
                                    onExportBackup = { vm.exportBackup(it) },
                                    onImportBackup = { vm.importBackup(it) },
                                    onResetData = { vm.resetAllData() }
                                )
                            }
                        }
                    }
                }
            }

            // Full-Screen Live Workout Focus Overlay
            AnimatedVisibility(
                visible = showLiveWorkout && activeSession != null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                val session = activeSession
                if (session != null) {
                    val sessionEx = remember(allSessionExercises, session.id) {
                        allSessionExercises.filter { it.sessionId == session.id }.sortedBy { it.orderIndex }
                    }
                    LiveWorkoutScreen(
                        session = session,
                        sessionExercises = sessionEx,
                        allSets = allWorkoutSets,
                        exerciseLibrary = exercises,
                        unitSystem = profile.unitEnum(),
                        elapsedSeconds = activeElapsedSeconds,
                        restTimer = restTimer,
                        defaultRestSeconds = profile.defaultRestSeconds,
                        previousPerformanceLookup = { exId -> vm.previousPerformanceForExercise(exId) },
                        onMinimize = { vm.minimizeLiveWorkout() },
                        onTogglePause = { vm.togglePauseWorkout() },
                        onToggleSetCompleted = { set, name, rest -> vm.toggleSetCompleted(set, name, rest) },
                        onUpdateSetValues = { set, w, r -> vm.updateSetValues(set, w, r) },
                        onAddSet = { seId, bw -> vm.addSetToExercise(seId, bw) },
                        onDeleteSet = { sId, seId -> vm.deleteSet(sId, seId) },
                        onAddExercise = { vm.addExerciseToSession(it) },
                        onReplaceExercise = { se, ex -> vm.replaceSessionExercise(se, ex) },
                        onToggleSkipExercise = { vm.toggleSkipExercise(it) },
                        onUpdateExerciseNotes = { se, nt -> vm.updateSessionExerciseNotes(se, nt) },
                        onRemoveExercise = { vm.removeSessionExercise(it) },
                        onStartCustomRest = { sec -> vm.startRestTimer(sec, "Custom Rest") },
                        onAdjustRest = { delta -> vm.adjustRestTimer(delta) },
                        onToggleRestPause = { vm.toggleRestTimerPause() },
                        onSkipRest = { vm.skipRestTimer() },
                        onFinishWorkout = { notes -> vm.finishActiveWorkout(notes) },
                        onCancelWorkout = { vm.cancelActiveWorkout() }
                    )
                }
            }

            // Completion Summary Celebration Modal
            completionSummary?.let { summary ->
                WorkoutCompletionDialog(
                    summary = summary,
                    unitSystem = profile.unitEnum(),
                    onDismiss = { vm.dismissCompletionSummary() }
                )
            }
        }
    }
}
