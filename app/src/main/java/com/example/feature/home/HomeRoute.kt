package com.example.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.di.AppContainer
import com.example.di.ViewModelFactories

/** Home destination collecting only [HomeViewModel.uiState]. */
@Composable
fun HomeRoute(
    appContainer: AppContainer,
    onLiveWorkoutOpened: () -> Unit,
    onNavigateToWorkouts: () -> Unit,
    onNavigateToNutrition: () -> Unit,
    onNavigateToProgress: () -> Unit,
    onOpenDesignKit: () -> Unit,
    onShowMessage: (String) -> Unit,
    bottomChromePadding: Dp = 0.dp
) {
    val vm: HomeViewModel = viewModel(
        factory = ViewModelFactories.create {
            HomeViewModel(
                container = appContainer,
                onLiveWorkoutOpened = onLiveWorkoutOpened,
                onMessage = onShowMessage
            )
        }
    )
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        onSelectDow = vm::selectDayOfWeek,
        onStartRoutine = vm::startRoutineWorkout,
        onResumeActive = vm::resumeActiveWorkout,
        onQuickWorkout = vm::startQuickWorkout,
        onRepeatLast = vm::repeatLastWorkout,
        onLogWater = vm::logQuickWater,
        onNavigateToWorkouts = onNavigateToWorkouts,
        onNavigateToNutrition = onNavigateToNutrition,
        onNavigateToProgress = onNavigateToProgress,
        onOpenDesignKit = onOpenDesignKit,
        bottomChromePadding = bottomChromePadding
    )
}
