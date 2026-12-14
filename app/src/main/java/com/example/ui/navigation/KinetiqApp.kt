package com.example.ui.navigation

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ads.KinetiqAdManager
import com.example.data.local.WorkoutSetEntity
import com.example.data.model.SetType
import com.example.ui.components.BottomGlassFadeVeil
import com.example.ui.components.KinetiqSquircleMedium
import com.example.ui.components.LiquidGlassNavBar
import com.example.ui.components.LiquidGlassNavDestination
import com.example.ui.components.LiquidGlassNavigationRail
import com.example.ui.components.LocalBottomBarClearance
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
import com.example.ui.theme.findActivity
import com.example.ui.theme.ObsidianVoltCanvas
import com.example.ui.viewmodel.FitnessViewModel
import com.example.ui.viewmodel.RestTimerState

const val ROUTE_HOME = "home"
const val ROUTE_WORKOUTS = "workouts"
const val ROUTE_NUTRITION = "nutrition"
const val ROUTE_PROGRESS = "progress"
const val ROUTE_PROFILE = "profile"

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
    val isProfileLoaded by vm.isProfileLoaded.collectAsStateWithLifecycle()
    val showOnboarding by vm.showOnboarding.collectAsStateWithLifecycle()
    val muscleVolumeThisWeek by vm.muscleVolumeThisWeek.collectAsStateWithLifecycle()
    val muscleRecoveryMap by vm.muscleRecoveryMap.collectAsStateWithLifecycle()
    val overloadSuggestions by vm.overloadSuggestions.collectAsStateWithLifecycle()

    val selectedNutritionDate by vm.selectedNutritionDate.collectAsStateWithLifecycle()
    val todayIso by vm.todayIso.collectAsStateWithLifecycle()
    val showLiveWorkout by vm.showLiveWorkout.collectAsStateWithLifecycle()
    val completionSummary by vm.completionSummary.collectAsStateWithLifecycle()
    val snackbarMessage by vm.snackbarMessage.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val latestIsProfileLoaded by rememberUpdatedState(isProfileLoaded)
    val latestShowOnboarding by rememberUpdatedState(showOnboarding)
    val latestHasActiveSession by rememberUpdatedState(activeSession != null)

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, vm) {
        var wasStopped = true
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    if (activity?.isChangingConfigurations != true) {
                        wasStopped = true
                    }
                }
                Lifecycle.Event.ON_RESUME -> {
                    vm.refreshCurrentDateIfNeeded()
                    KinetiqAdManager.preloadAll(context)
                    if (wasStopped && latestIsProfileLoaded) {
                        wasStopped = false
                        activity?.let { act ->
                            KinetiqAdManager.showAppOpenAdIfAvailable(
                                activity = act,
                                hasCompletedOnboarding = !latestShowOnboarding,
                                isWorkoutActive = latestHasActiveSession
                            )
                        }
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            vm.clearSnackbar()
        }
    }

    // Keep navController & destinations stable across theme switches so scroll/tab state persists
    val navController = rememberNavController()
    val destinations = remember {
        listOf(
            LiquidGlassNavDestination(ROUTE_HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
            LiquidGlassNavDestination(ROUTE_WORKOUTS, "Workouts", KinetiqIcons.FullBody, KinetiqIcons.FullBody),
            LiquidGlassNavDestination(ROUTE_NUTRITION, "Nutrition", KinetiqIcons.Nutrition, KinetiqIcons.Nutrition),
            LiquidGlassNavDestination(ROUTE_PROGRESS, "Progress", KinetiqIcons.Progress, KinetiqIcons.Progress),
            LiquidGlassNavDestination(ROUTE_PROFILE, "Profile", Icons.Rounded.Person, Icons.Outlined.Person)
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

    val startupThemeMode = if (isProfileLoaded) profile.themeEnum() else vm.cachedStartupThemeMode
    KinetiqTheme(themeMode = startupThemeMode) {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        val selectedIndex = remember(currentDestination, destinations) {
            destinations.indexOfFirst { dest ->
                currentDestination?.hierarchy?.any { it.route == dest.route } == true
            }.coerceAtLeast(0)
        }

        if (!isProfileLoaded) {
            val preLoadBg = if (!vm.hasCachedStartupTheme) {
                if (isSystemInDarkTheme()) ObsidianVoltCanvas else Color.White
            } else {
                MaterialTheme.colorScheme.background
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(preLoadBg)
            )
        } else if (showOnboarding) {
            OnboardingScreen(
                initialProfile = profile,
                onSetThemeMode = remember(vm) { { mode -> vm.setThemeMode(mode) } },
                onCalculateTargets = remember(vm) {
                    { a, m, h, w, act, g -> vm.estimateNutritionTargets(a, m, h, w, act, g) }
                },
                onComplete = remember(vm) { { p, tid -> vm.completeOnboarding(p, tid) } },
                onSkip = { vm.completeOnboarding(profile.copy(hasCompletedOnboarding = true), null) }
            )
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 680.dp
                val systemNavBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                val bottomClearance = if (useRail) systemNavBottom else 94.dp + systemNavBottom

                CompositionLocalProvider(LocalBottomBarClearance provides bottomClearance) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useRail) {
                            LiquidGlassNavigationRail(
                                destinations = destinations,
                                selectedIndex = selectedIndex,
                                onSelectDestination = navigateTo
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            Scaffold(
                                modifier = Modifier.fillMaxSize(),
                                contentWindowInsets = WindowInsets.safeDrawing.only(
                                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                                )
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
                                    todayIso = todayIso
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
                                    todayIso = todayIso,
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
                                    muscleVolumeThisWeek = muscleVolumeThisWeek,
                                    muscleRecoveryMap = muscleRecoveryMap,
                                    onShowMessage = remember(vm) { { msg -> vm.showMessage(msg) } },
                                    todayIso = todayIso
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
                                    onShowMessage = remember(vm) { { msg -> vm.showMessage(msg) } }
                                )
                            }
                                }
                            }

                            if (!useRail) {
                                BottomGlassFadeVeil(
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                )
                                LiquidGlassNavBar(
                                    destinations = destinations,
                                    selectedIndex = selectedIndex,
                                    onSelectDestination = navigateTo,
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                )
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
                        personalRecords = personalRecords,
                        overloadSuggestions = overloadSuggestions,
                        onUpdateSetRpe = remember<(WorkoutSetEntity, Double?) -> Unit>(vm) { { s, rpe -> vm.updateSetRpe(s, rpe) } },
                        onGenerateWarmups = remember<(Long) -> Unit>(vm) { { seId -> vm.generateWarmupSets(seId) } },
                        onToggleSupersetWithNext = remember<(Long) -> Unit>(vm) { { seId -> vm.toggleSupersetWithNext(seId) } },
                        onUnlinkSuperset = remember<(Long) -> Unit>(vm) { { seId -> vm.unlinkSuperset(seId) } }
                    )
                }
            }

                // Root-level SnackbarHost rendered above both main content and LiveWorkoutScreen overlay
                val snackbarExtras = KinetiqThemeExtras.colors
                val isLiveOverlayVisible = showLiveWorkout && activeSession != null
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(
                            bottom = if (isLiveOverlayVisible || useRail) 16.dp + systemNavBottom else bottomClearance,
                            start = 16.dp,
                            end = 16.dp
                        )
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        shape = KinetiqSquircleMedium,
                        containerColor = snackbarExtras.cardSurfaceElevated,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        actionColor = snackbarExtras.accent
                    )
                }

                // Completion Summary Celebration Modal
                completionSummary?.let { summary ->
                    WorkoutCompletionDialog(
                        summary = summary,
                        unitSystem = profile.unitEnum(),
                        onDismiss = {
                            val finishedDuration = summary.durationSeconds
                            vm.dismissCompletionSummary()
                            activity?.let { act ->
                                KinetiqAdManager.showWorkoutFinishInterstitialIfReady(
                                    activity = act,
                                    workoutDurationSeconds = finishedDuration
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}
