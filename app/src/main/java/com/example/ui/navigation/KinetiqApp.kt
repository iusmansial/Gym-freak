package com.example.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.designsystem.preview.DesignKitPreviewScreen
import com.example.data.local.WorkoutSetEntity
import com.example.data.model.SetType
import com.example.ui.components.pressScaleClickable
import com.example.ui.icons.KinetiqIcons
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveWorkoutScreen
import com.example.ui.screens.NutritionScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.WorkoutCompletionDialog
import com.example.ui.screens.WorkoutsScreen
import com.example.ui.theme.KinetiqTheme
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.viewmodel.FitnessViewModel
import com.example.ui.viewmodel.RestTimerState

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
    val currentStreakDays by vm.currentStreakDays.collectAsStateWithLifecycle()
    val previousPerformanceMap by vm.previousPerformanceMap.collectAsStateWithLifecycle()
    val showOnboarding by vm.showOnboarding.collectAsStateWithLifecycle()
    val muscleVolumeThisWeek by vm.muscleVolumeThisWeek.collectAsStateWithLifecycle()

    val selectedNutritionDate by vm.selectedNutritionDate.collectAsStateWithLifecycle()
    val showLiveWorkout by vm.showLiveWorkout.collectAsStateWithLifecycle()
    val showDesignKitPreview by vm.showDesignKitPreview.collectAsStateWithLifecycle()
    val completionSummary by vm.completionSummary.collectAsStateWithLifecycle()
    val snackbarMessage by vm.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        if (snackbarMessage != null) {
            snackbarHostState.showSnackbar(snackbarMessage!!)
            vm.clearSnackbar()
        }
    }

    // Keep navController & destinations stable across theme switches so scroll/tab state persists
    val navController = rememberNavController()
    val destinations = remember {
        listOf(
            BottomDestination(ROUTE_HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
            BottomDestination(ROUTE_WORKOUTS, "Workouts", KinetiqIcons.FullBody, KinetiqIcons.FullBody),
            BottomDestination(ROUTE_NUTRITION, "Nutrition", KinetiqIcons.Nutrition, KinetiqIcons.Nutrition),
            BottomDestination(ROUTE_PROGRESS, "Progress", KinetiqIcons.Progress, KinetiqIcons.Progress),
            BottomDestination(ROUTE_PROFILE, "Profile", Icons.Rounded.Person, Icons.Outlined.Person)
        )
    }

    val navigateTo = remember(navController) {
        { route: String ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    KinetiqTheme(themeMode = profile.themeEnum()) {
        val extras = KinetiqThemeExtras.colors
        val haptics = LocalHapticFeedback.current
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        val capsuleSurface = if (extras.isDark) extras.cardSurfaceElevated else extras.cardSurface
        val rimBrush = remember(extras.cardRimTop, extras.cardRimBottom) {
            Brush.verticalGradient(listOf(extras.cardRimTop, extras.cardRimBottom))
        }

        Box(modifier = Modifier.fillMaxSize()) {
        if (showOnboarding) {
            OnboardingScreen(
                initialProfile = profile,
                onSetThemeMode = remember(vm) { { mode -> vm.setThemeMode(mode) } },
                onCalculateTargets = remember(vm) {
                    { a, m, h, w, act, g -> vm.estimateNutritionTargets(a, m, h, w, act, g) }
                },
                onComplete = remember(vm) { { p, tid -> vm.completeOnboarding(p, tid) } },
                onSkip = { vm.completeOnboarding(profile.copy(hasCompletedOnboarding = true), null) },
                onOpenDesignKit = remember(vm) { { vm.openDesignKitPreview() } }
            )
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 680.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail) {
                        Row(modifier = Modifier.fillMaxHeight()) {
                            NavigationRail(
                                containerColor = extras.cardSurface
                            ) {
                                destinations.forEach { dest ->
                                    val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            navigateTo(dest.route)
                                        },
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
                                            unselectedIconColor = extras.textMuted,
                                            unselectedTextColor = extras.textMuted,
                                            indicatorColor = extras.accentContainer
                                        ),
                                        modifier = Modifier
                                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                            .testTag("nav_${dest.route}")
                                    )
                                }
                            }
                            VerticalDivider(
                                thickness = 0.5.dp,
                                color = extras.subtleBorder
                            )
                        }
                    }

                    Scaffold(
                        modifier = Modifier.weight(1f),
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        bottomBar = {
                            if (!useRail) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .navigationBarsPadding()
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(28.dp),
                                        color = capsuleSurface,
                                        shadowElevation = 10.dp,
                                        border = BorderStroke(0.75.dp, rimBrush)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 6.dp, vertical = 6.dp),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            destinations.forEach { dest ->
                                                val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                                                val pillColor by animateColorAsState(
                                                    targetValue = if (selected) extras.accentContainer else Color.Transparent,
                                                    animationSpec = spring(
                                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                                        stiffness = Spring.StiffnessMedium
                                                    ),
                                                    label = "nav_pill_${dest.route}"
                                                )
                                                val contentTint by animateColorAsState(
                                                    targetValue = if (selected) extras.accent else extras.textMuted,
                                                    animationSpec = spring(
                                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                                        stiffness = Spring.StiffnessMedium
                                                    ),
                                                    label = "nav_tint_${dest.route}"
                                                )

                                                Column(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                                        .clip(RoundedCornerShape(22.dp))
                                                        .background(pillColor)
                                                        .pressScaleClickable(scaleDown = 0.95f) {
                                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            navigateTo(dest.route)
                                                        }
                                                        .padding(vertical = 6.dp, horizontal = 2.dp)
                                                        .testTag("nav_${dest.route}"),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center
                                                ) {
                                                    Icon(
                                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                        contentDescription = dest.label,
                                                        tint = contentTint,
                                                        modifier = Modifier.size(21.dp)
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = dest.label,
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                                        ),
                                                        color = contentTint,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_HOME,
                            enterTransition = { fadeIn(animationSpec = tween(140)) },
                            exitTransition = { fadeOut(animationSpec = tween(140)) },
                            popEnterTransition = { fadeIn(animationSpec = tween(140)) },
                            popExitTransition = { fadeOut(animationSpec = tween(140)) },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            composable(ROUTE_HOME) {
                                val onStartRoutine = remember<(Long) -> Unit>(vm) { { id -> vm.startWorkoutFromRoutine(id) } }
                                val onResumeActive = remember<() -> Unit>(vm) { { vm.openLiveWorkout() } }
                                val onQuickStart = remember<() -> Unit>(vm) { { vm.startQuickWorkout() } }
                                val onLogWater = remember<(Int) -> Unit>(vm) { { ml -> vm.logWater(ml) } }
                                val onGoWorkouts = remember<() -> Unit>(navigateTo) { { navigateTo(ROUTE_WORKOUTS) } }
                                val onGoNutrition = remember<() -> Unit>(navigateTo) { { navigateTo(ROUTE_NUTRITION) } }
                                val onGoProgress = remember<() -> Unit>(navigateTo) { { navigateTo(ROUTE_PROGRESS) } }

                                HomeScreen(
                                    profile = profile,
                                    plans = plans,
                                    routines = routines,
                                    routineExercises = routineExercises,
                                    exercises = exercises,
                                    schedules = schedules,
                                    activeSession = activeSession,
                                    activeElapsedSeconds = 0L,
                                    completedSessions = completedSessions,
                                    mealLogs = mealLogs,
                                    waterLogs = waterLogs,
                                    onStartRoutine = onStartRoutine,
                                    onResumeActiveSession = onResumeActive,
                                    onQuickStartWorkout = onQuickStart,
                                    onLogWater = onLogWater,
                                    onNavigateToWorkouts = onGoWorkouts,
                                    onNavigateToNutrition = onGoNutrition,
                                    onNavigateToProgress = onGoProgress,
                                    currentStreakDays = currentStreakDays,
                                    elapsedFlow = vm.activeElapsedSeconds,
                                    muscleVolumeThisWeek = muscleVolumeThisWeek,
                                    lastCompletedSession = completedSessions.firstOrNull(),
                                    onRepeatLastWorkout = remember<(Long) -> Unit>(vm) { { vm.repeatWorkoutSession(it) } },
                                    onOpenDesignKit = remember(vm) { { vm.openDesignKitPreview() } }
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
                                    onCreateCustomExerciseAndSelect = remember(vm) {
                                        { ex, onCreated -> vm.addCustomExerciseAndReturn(ex, onCreated) }
                                    },
                                    onApplyProgramTemplate = remember<(String) -> Unit>(vm) { { vm.applyProgramTemplate(it) } },
                                    onRepeatWorkoutSession = remember<(Long) -> Unit>(vm) { { vm.repeatWorkoutSession(it) } }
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
                                        vm.updateProfile(
                                            profile.copy(
                                                dailyCalorieTarget = c,
                                                proteinTargetG = p,
                                                carbsTargetG = cb,
                                                fatTargetG = f,
                                                waterTargetMl = w
                                            )
                                        )
                                    },
                                    onQuickAddCalories = remember(vm) {
                                        { mt, label, cals, p, c, f -> vm.quickAddCalories(mt, label, cals, p, c, f) }
                                    }
                                )
                            }

                            composable(ROUTE_PROGRESS) {
                                ProgressScreen(
                                    profile = profile,
                                    completedSessions = completedSessions,
                                    bodyProgress = bodyProgress,
                                    personalRecords = personalRecords,
                                    onAddBodyProgress = remember(vm) { { entry, uri -> vm.addBodyProgress(entry, uri) } },
                                    onDeleteBodyProgress = remember(vm) { { vm.deleteBodyProgress(it) } },
                                    muscleVolumeThisWeek = muscleVolumeThisWeek
                                )
                            }

                            composable(ROUTE_PROFILE) {
                                ProfileScreen(
                                    profile = profile,
                                    totalWorkouts = completedSessions.size,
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
                        elapsedSeconds = 0L,
                        restTimer = RestTimerState(),
                        defaultRestSeconds = profile.defaultRestSeconds,
                        previousPerformanceLookup = remember(vm) { { exId -> vm.previousPerformanceForExercise(exId) } },
                        onMinimize = remember(vm) { { vm.minimizeLiveWorkout() } },
                        onTogglePause = remember(vm) { { vm.togglePauseWorkout() } },
                        onToggleSetCompleted = remember(vm) { { set, name, rest -> vm.toggleSetCompleted(set, name, rest) } },
                        onUpdateSetValues = remember(vm) { { set, w, r -> vm.updateSetValues(set, w, r) } },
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
                        onCreateCustomExercise = remember(vm) {
                            { ex, onCreated -> vm.addCustomExerciseAndReturn(ex, onCreated) }
                        },
                        previousPerformanceMap = previousPerformanceMap,
                        elapsedSecondsFlow = vm.activeElapsedSeconds,
                        restTimerFlow = vm.restTimer,
                        onUpdateSetType = remember<(WorkoutSetEntity, SetType) -> Unit>(vm) { { s, t -> vm.updateSetType(s, t) } },
                        personalRecords = personalRecords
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
        AnimatedVisibility(
            visible = showDesignKitPreview,
            enter = fadeIn(animationSpec = tween(160)),
            exit = fadeOut(animationSpec = tween(160))
        ) {
            DesignKitPreviewScreen(
                onClose = { vm.closeDesignKitPreview() }
            )
        }
        }
    }
}
