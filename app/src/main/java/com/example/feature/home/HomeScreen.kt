package com.example.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme

/**
 * Stateless Kinetiq v3 Glanceable Home Screen.
 * Separates upper-60% scrollable telemetry from the lower-40% thumb-zone action dock.
 */
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onSelectDow: (Int) -> Unit,
    onStartRoutine: (Long) -> Unit,
    onResumeActive: () -> Unit,
    onQuickWorkout: () -> Unit,
    onRepeatLast: (Long) -> Unit,
    onLogWater: (Int) -> Unit,
    onNavigateToWorkouts: () -> Unit,
    onNavigateToNutrition: () -> Unit,
    onNavigateToProgress: () -> Unit,
    onOpenDesignKit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KinetiqTheme.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .testTag("home_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = KinetiqSpacing.ScreenHorizontal,
                end = KinetiqSpacing.ScreenHorizontal,
                top = KinetiqSpacing.Space16,
                bottom = KinetiqSpacing.Space16
            ),
            verticalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space16)
        ) {
            item(key = "home_header", contentType = "home_header") {
                HomeHeader(uiState = uiState, onOpenDesignKit = onOpenDesignKit)
            }

            item(key = "home_week_strip", contentType = "home_week_strip") {
                WeekCadenceStrip(
                    cadence = uiState.cadenceSummary,
                    selectedDow = uiState.selectedDow,
                    onSelectDow = onSelectDow
                )
            }

            if (uiState.activeSession != null) {
                item(key = "home_active_session", contentType = "home_active_session") {
                    ActiveSessionHomeBanner(
                        session = uiState.activeSession,
                        onResume = onResumeActive
                    )
                }
            }

            item(key = "home_today_workout", contentType = "home_today_workout") {
                TodayWorkoutHeroCard(
                    uiState = uiState,
                    onResetToToday = { onSelectDow(uiState.todayDow) },
                    onNavigateToWorkouts = onNavigateToWorkouts
                )
            }

            item(key = "home_activity_summary", contentType = "home_activity_summary") {
                HomeActivitySummaryCard(
                    uiState = uiState,
                    onNavigateToProgress = onNavigateToProgress
                )
            }

            item(key = "home_nutrition_summary", contentType = "home_nutrition_summary") {
                HomeNutritionCard(
                    uiState = uiState,
                    onNavigateToNutrition = onNavigateToNutrition
                )
            }
        }

        HomeThumbDock(
            uiState = uiState,
            onStartRoutine = onStartRoutine,
            onResumeActive = onResumeActive,
            onQuickWorkout = onQuickWorkout,
            onRepeatLast = onRepeatLast,
            onLogWater = onLogWater
        )
    }
}
