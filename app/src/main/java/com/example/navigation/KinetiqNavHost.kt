package com.example.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.core.designsystem.theme.KinetiqMotion
import com.example.core.model.ThemePolarity
import com.example.di.AppContainer
import com.example.feature.home.HomeRoute

/** Feature-isolated navigation graph mounting Home natively and Strangler-Fig legacy tabs until Stages 3–7. */
@Composable
fun KinetiqNavHost(
    navController: NavHostController,
    appContainer: AppContainer,
    polarity: ThemePolarity,
    onNavigateToRoute: (String) -> Unit,
    onOpenLiveWorkout: () -> Unit,
    onOpenDesignKit: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = KinetiqRoutes.HOME,
        enterTransition = { fadeIn(animationSpec = KinetiqMotion.stateSnap()) },
        exitTransition = { fadeOut(animationSpec = KinetiqMotion.stateSnap()) },
        popEnterTransition = { fadeIn(animationSpec = KinetiqMotion.stateSnap()) },
        popExitTransition = { fadeOut(animationSpec = KinetiqMotion.stateSnap()) },
        modifier = modifier
    ) {
        composable(KinetiqRoutes.HOME) {
            HomeRoute(
                appContainer = appContainer,
                onLiveWorkoutOpened = onOpenLiveWorkout,
                onNavigateToWorkouts = { onNavigateToRoute(KinetiqRoutes.WORKOUTS) },
                onNavigateToNutrition = { onNavigateToRoute(KinetiqRoutes.NUTRITION) },
                onNavigateToProgress = { onNavigateToRoute(KinetiqRoutes.PROGRESS) },
                onOpenDesignKit = onOpenDesignKit,
                onShowMessage = onShowMessage
            )
        }
        composable(KinetiqRoutes.WORKOUTS) {
            LegacyTabScreen(KinetiqRoutes.WORKOUTS, polarity, onShowMessage)
        }
        composable(KinetiqRoutes.NUTRITION) {
            LegacyTabScreen(KinetiqRoutes.NUTRITION, polarity, onShowMessage)
        }
        composable(KinetiqRoutes.PROGRESS) {
            LegacyTabScreen(KinetiqRoutes.PROGRESS, polarity, onShowMessage)
        }
        composable(KinetiqRoutes.PROFILE) {
            LegacyTabScreen(KinetiqRoutes.PROFILE, polarity, onShowMessage)
        }
    }
}
