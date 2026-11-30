package com.example.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.core.designsystem.motion.KinetiqMotion
import com.example.core.model.ThemePolarity
import com.example.di.AppContainer
import com.example.feature.home.HomeRoute

private val TopRouteOrder = mapOf(
    KinetiqRoutes.HOME to 0,
    KinetiqRoutes.WORKOUTS to 1,
    KinetiqRoutes.NUTRITION to 2,
    KinetiqRoutes.PROGRESS to 3,
    KinetiqRoutes.PROFILE to 4
)

/** Feature-isolated navigation graph with 120fps directional spring transitions and glass bottom chrome support. */
@Composable
fun KinetiqNavHost(
    navController: NavHostController,
    appContainer: AppContainer,
    polarity: ThemePolarity,
    onNavigateToRoute: (String) -> Unit,
    onOpenLiveWorkout: () -> Unit,
    onOpenDesignKit: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    bottomChromePadding: Dp = 0.dp
) {
    NavHost(
        navController = navController,
        startDestination = KinetiqRoutes.HOME,
        enterTransition = {
            val from = TopRouteOrder[initialState.destination.route] ?: 0
            val to = TopRouteOrder[targetState.destination.route] ?: 0
            val dir = if (to >= from) 1 else -1
            slideInHorizontally(animationSpec = KinetiqMotion.screenSlideSpring()) { it / 8 * dir } +
                fadeIn(animationSpec = KinetiqMotion.stateSnap())
        },
        exitTransition = {
            val from = TopRouteOrder[initialState.destination.route] ?: 0
            val to = TopRouteOrder[targetState.destination.route] ?: 0
            val dir = if (to >= from) 1 else -1
            slideOutHorizontally(animationSpec = KinetiqMotion.screenSlideSpring()) { -it / 8 * dir } +
                fadeOut(animationSpec = KinetiqMotion.stateSnap())
        },
        popEnterTransition = {
            slideInHorizontally(animationSpec = KinetiqMotion.screenSlideSpring()) { -it / 8 } +
                fadeIn(animationSpec = KinetiqMotion.stateSnap())
        },
        popExitTransition = {
            slideOutHorizontally(animationSpec = KinetiqMotion.screenSlideSpring()) { it / 8 } +
                fadeOut(animationSpec = KinetiqMotion.stateSnap())
        },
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
                onShowMessage = onShowMessage,
                bottomChromePadding = bottomChromePadding
            )
        }
        composable(KinetiqRoutes.WORKOUTS) {
            Box(modifier = Modifier.padding(bottom = bottomChromePadding)) {
                LegacyTabScreen(KinetiqRoutes.WORKOUTS, polarity, onShowMessage)
            }
        }
        composable(KinetiqRoutes.NUTRITION) {
            Box(modifier = Modifier.padding(bottom = bottomChromePadding)) {
                LegacyTabScreen(KinetiqRoutes.NUTRITION, polarity, onShowMessage)
            }
        }
        composable(KinetiqRoutes.PROGRESS) {
            Box(modifier = Modifier.padding(bottom = bottomChromePadding)) {
                LegacyTabScreen(KinetiqRoutes.PROGRESS, polarity, onShowMessage)
            }
        }
        composable(KinetiqRoutes.PROFILE) {
            Box(modifier = Modifier.padding(bottom = bottomChromePadding)) {
                LegacyTabScreen(KinetiqRoutes.PROFILE, polarity, onShowMessage)
            }
        }
    }
}
