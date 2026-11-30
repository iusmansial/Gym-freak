package com.example.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.common.KinetiqHapticEvent
import com.example.core.designsystem.component.KinetiqBottomNavBar
import com.example.core.designsystem.motion.KinetiqMotion
import com.example.core.designsystem.preview.DesignKitPreviewScreen
import com.example.core.designsystem.theme.KinetiqDesignTheme
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme
import com.example.core.designsystem.theme.LocalKinetiqHaptics
import com.example.di.AppContainer
import com.example.di.ViewModelFactories
import com.example.feature.onboarding.OnboardingRoute

/**
 * Clean v3 application shell with zero-flash DataStore boot gating, docked `1.dp` hairline nav,
 * and adaptive NavigationRail on tablets (`>= 680.dp`).
 */
@Composable
fun KinetiqAppShell(
    appContainer: AppContainer,
    shellViewModel: KinetiqAppShellViewModel = viewModel(
        factory = ViewModelFactories.create { KinetiqAppShellViewModel(appContainer) }
    )
) {
    val uiState by shellViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarMessage by shellViewModel.snackbarMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            shellViewModel.clearSnackbar()
        }
    }

    KinetiqDesignTheme(
        polarity = uiState.themePolarity,
        hapticController = appContainer.hapticController
    ) {
        val colors = KinetiqTheme.colors
        val type = KinetiqTheme.typography
        val haptics = LocalKinetiqHaptics.current

        Box(modifier = Modifier.fillMaxSize().background(colors.canvas)) {
            when (uiState.hasCompletedOnboarding) {
                null -> Box(modifier = Modifier.fillMaxSize().background(colors.canvas).testTag("boot_hold_surface"))
                false -> OnboardingRoute(
                    appContainer = appContainer,
                    onOpenDesignKit = shellViewModel::openDesignKitPreview
                )
                true -> {
                    val navController = rememberNavController()
                    val backStack by navController.currentBackStackEntryAsState()
                    val currentRoute = backStack?.destination?.route
                    var legacyLiveMounted by remember { mutableStateOf(false) }

                    LaunchedEffect(uiState.showLiveOverlay, uiState.activeSession?.id) {
                        if (uiState.showLiveOverlay || uiState.activeSession != null) {
                            legacyLiveMounted = true
                        }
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

                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val useRail = maxWidth >= 680.dp
                        Row(modifier = Modifier.fillMaxSize()) {
                            if (useRail) {
                                NavigationRail(containerColor = colors.navBar) {
                                    KinetiqRoutes.TopDestinations.forEach { dest ->
                                        val selected = backStack?.destination?.hierarchy?.any { it.route == dest.route } == true
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = {
                                                haptics.trigger(KinetiqHapticEvent.StepperIncrement)
                                                navigateTo(dest.route)
                                            },
                                            icon = { Icon(dest.icon, dest.label, modifier = Modifier.size(20.dp)) },
                                            label = { Text(dest.label, style = type.labelMicro) },
                                            colors = NavigationRailItemDefaults.colors(
                                                selectedIconColor = colors.accent,
                                                selectedTextColor = colors.accent,
                                                unselectedIconColor = colors.textSecondary,
                                                unselectedTextColor = colors.textSecondary,
                                                indicatorColor = colors.accentContainer
                                            ),
                                            modifier = Modifier
                                                .defaultMinSize(minWidth = KinetiqSpacing.MinTouchTarget, minHeight = KinetiqSpacing.MinTouchTarget)
                                                .testTag("nav_${dest.route}")
                                        )
                                    }
                                }
                                VerticalDivider(thickness = KinetiqSpacing.HairlineWidth, color = colors.borderHairline, modifier = Modifier.fillMaxHeight())
                            }

                            Scaffold(
                                modifier = Modifier.weight(1f),
                                containerColor = colors.canvas,
                                contentWindowInsets = WindowInsets.safeDrawing,
                                snackbarHost = {
                                    SnackbarHost(snackbarHostState) { data ->
                                        Surface(
                                            shape = RoundedCornerShape(KinetiqSpacing.RadiusControl),
                                            color = colors.surfaceElevated,
                                            shadowElevation = 0.dp,
                                            tonalElevation = 0.dp,
                                            border = BorderStroke(KinetiqSpacing.HairlineWidth, colors.borderHairline),
                                            modifier = Modifier.padding(horizontal = KinetiqSpacing.Space16, vertical = KinetiqSpacing.Space8)
                                        ) {
                                            Snackbar(
                                                snackbarData = data,
                                                containerColor = Color.Transparent,
                                                contentColor = colors.textPrimary,
                                                actionColor = colors.accent
                                            )
                                        }
                                    }
                                },
                                bottomBar = {
                                    if (!useRail) {
                                        KinetiqBottomNavBar(
                                            destinations = KinetiqRoutes.TopDestinations,
                                            selectedRoute = currentRoute,
                                            onSelect = { route ->
                                                haptics.trigger(KinetiqHapticEvent.StepperIncrement)
                                                navigateTo(route)
                                            }
                                        )
                                    }
                                }
                            ) { innerPadding ->
                                val layoutDir = LocalLayoutDirection.current
                                KinetiqNavHost(
                                    navController = navController,
                                    appContainer = appContainer,
                                    polarity = uiState.themePolarity,
                                    onNavigateToRoute = navigateTo,
                                    onOpenLiveWorkout = shellViewModel::openLiveOverlay,
                                    onOpenDesignKit = shellViewModel::openDesignKitPreview,
                                    onShowMessage = shellViewModel::showMessage,
                                    bottomChromePadding = innerPadding.calculateBottomPadding(),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(
                                            top = innerPadding.calculateTopPadding(),
                                            start = innerPadding.calculateStartPadding(layoutDir),
                                            end = innerPadding.calculateEndPadding(layoutDir)
                                        )
                                )
                            }
                        }
                    }

                    if (legacyLiveMounted) {
                        LegacyLiveWorkoutOverlayHost(
                            polarity = uiState.themePolarity,
                            showLiveOverlay = uiState.showLiveOverlay
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = uiState.showDesignKitPreview,
                enter = fadeIn(KinetiqMotion.stateSnap()),
                exit = fadeOut(KinetiqMotion.stateSnap())
            ) {
                DesignKitPreviewScreen(onClose = shellViewModel::closeDesignKitPreview)
            }
        }
    }
}
