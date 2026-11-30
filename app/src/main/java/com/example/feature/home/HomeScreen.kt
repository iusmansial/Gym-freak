package com.example.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.component.kinetiqAmbientWash
import com.example.core.designsystem.motion.kinetiqStaggeredEntrance
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme

/**
 * Stateless Kinetiq v3 Glanceable Home Screen.
 * Cards scroll continuously behind the frosted translucent [HomeThumbDock] and [KinetiqBottomNavBar],
 * anchored with a restrained top-radial atmospheric wash and 35ms GPU staggered card entrances.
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
    modifier: Modifier = Modifier,
    bottomChromePadding: Dp = 0.dp
) {
    val colors = KinetiqTheme.colors
    val density = LocalDensity.current
    var dockHeightPx by remember { mutableIntStateOf(0) }
    val dockHeightDp = if (dockHeightPx > 0) with(density) { dockHeightPx.toDp() } else 148.dp

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .kinetiqAmbientWash(
                accentTint = colors.ambientAccent,
                slateTint = colors.ambientSlate,
                heightFraction = 0.44f
            )
            .testTag("home_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = KinetiqSpacing.ScreenHorizontal,
                end = KinetiqSpacing.ScreenHorizontal,
                top = KinetiqSpacing.Space16,
                bottom = bottomChromePadding + dockHeightDp + KinetiqSpacing.Space16
            ),
            verticalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space16)
        ) {
            item(key = "home_header", contentType = "home_header") {
                HomeHeader(
                    uiState = uiState,
                    onOpenDesignKit = onOpenDesignKit,
                    modifier = Modifier.kinetiqStaggeredEntrance(index = 0)
                )
            }

            item(key = "home_week_strip", contentType = "home_week_strip") {
                WeekCadenceStrip(
                    cadence = uiState.cadenceSummary,
                    selectedDow = uiState.selectedDow,
                    onSelectDow = onSelectDow,
                    modifier = Modifier.kinetiqStaggeredEntrance(index = 1)
                )
            }

            if (uiState.activeSession != null) {
                item(key = "home_active_session", contentType = "home_active_session") {
                    ActiveSessionHomeBanner(
                        session = uiState.activeSession,
                        onResume = onResumeActive,
                        modifier = Modifier.kinetiqStaggeredEntrance(index = 2)
                    )
                }
            }

            item(key = "home_today_workout", contentType = "home_today_workout") {
                TodayWorkoutHeroCard(
                    uiState = uiState,
                    onResetToToday = { onSelectDow(uiState.todayDow) },
                    onNavigateToWorkouts = onNavigateToWorkouts,
                    modifier = Modifier.kinetiqStaggeredEntrance(index = 3)
                )
            }

            item(key = "home_activity_summary", contentType = "home_activity_summary") {
                HomeActivitySummaryCard(
                    uiState = uiState,
                    onNavigateToProgress = onNavigateToProgress,
                    modifier = Modifier.kinetiqStaggeredEntrance(index = 4)
                )
            }

            item(key = "home_nutrition_summary", contentType = "home_nutrition_summary") {
                HomeNutritionCard(
                    uiState = uiState,
                    onNavigateToNutrition = onNavigateToNutrition,
                    modifier = Modifier.kinetiqStaggeredEntrance(index = 5)
                )
            }
        }

        HomeThumbDock(
            uiState = uiState,
            onStartRoutine = onStartRoutine,
            onResumeActive = onResumeActive,
            onQuickWorkout = onQuickWorkout,
            onRepeatLast = onRepeatLast,
            onLogWater = onLogWater,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = bottomChromePadding)
                .onSizeChanged { dockHeightPx = it.height }
        )
    }
}
