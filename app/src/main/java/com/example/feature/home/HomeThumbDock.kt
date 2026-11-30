package com.example.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.common.KinetiqHapticEvent
import com.example.core.common.UnitConverter
import com.example.core.designsystem.component.KinetiqPrimaryButton
import com.example.core.designsystem.component.kinetiqPressClickable
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme
import com.example.core.designsystem.theme.LocalKinetiqHaptics
import com.example.core.model.UnitSystem

private const val IMPERIAL_8_OZ_ML = 237
private const val IMPERIAL_16_OZ_ML = 473

/**
 * Lower-40% thumb-zone action dock anchored directly above [KinetiqBottomNavBar].
 * Houses unit-aware hydration chips, quick empty/repeat actions, and the `56.dp` Primary Workout CTA.
 */
@Composable
internal fun HomeThumbDock(
    uiState: HomeUiState,
    onStartRoutine: (Long) -> Unit,
    onResumeActive: () -> Unit,
    onQuickWorkout: () -> Unit,
    onRepeatLast: (Long) -> Unit,
    onLogWater: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    val haptics = LocalKinetiqHaptics.current

    val isImperial = uiState.unitSystem == UnitSystem.IMPERIAL
    val smallWaterMl = if (isImperial) IMPERIAL_8_OZ_ML else 250
    val largeWaterMl = if (isImperial) IMPERIAL_16_OZ_ML else 500
    val smallWaterLabel = if (isImperial) "+8 oz" else "+250 ml"
    val largeWaterLabel = if (isImperial) "+16 oz" else "+500 ml"

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.navBar,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = KinetiqSpacing.HairlineWidth, color = colors.borderHairline)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = KinetiqSpacing.ScreenHorizontal, vertical = KinetiqSpacing.Space12),
                verticalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("HYDRATION", style = type.labelMicro, color = colors.textSecondary)
                        Text(
                            text = UnitConverter.formatWater(uiState.waterConsumedMl, uiState.unitSystem),
                            style = type.metricMicro.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.hydration
                        )
                    }
                    DockWaterChip(
                        label = smallWaterLabel,
                        onClick = {
                            haptics.trigger(KinetiqHapticEvent.StepperIncrement)
                            onLogWater(smallWaterMl)
                        },
                        modifier = Modifier.testTag("home_water_250")
                    )
                    DockWaterChip(
                        label = largeWaterLabel,
                        onClick = {
                            haptics.trigger(KinetiqHapticEvent.StepperIncrement)
                            onLogWater(largeWaterMl)
                        },
                        modifier = Modifier.testTag("home_water_500")
                    )
                    if (uiState.activeSession == null && uiState.lastCompletedSession != null) {
                        DockUtilityChip(
                            icon = Icons.Rounded.Replay,
                            label = "Repeat",
                            onClick = {
                                haptics.trigger(KinetiqHapticEvent.SetComplete)
                                onRepeatLast(uiState.lastCompletedSession.id)
                            },
                            modifier = Modifier.testTag("home_repeat_last_workout_btn")
                        )
                    } else if (uiState.activeSession == null && uiState.selectedDayWorkout != null) {
                        DockUtilityChip(
                            icon = Icons.Rounded.Add,
                            label = "Empty",
                            onClick = {
                                haptics.trigger(KinetiqHapticEvent.SetComplete)
                                onQuickWorkout()
                            },
                            modifier = Modifier.testTag("home_quick_workout_button")
                        )
                    }
                }

                val routine = uiState.selectedDayWorkout
                when {
                    uiState.activeSession != null -> KinetiqPrimaryButton(
                        text = "Resume ${uiState.activeSession.routineName}",
                        leadingIcon = Icons.Rounded.PlayArrow,
                        onClick = {
                            haptics.trigger(KinetiqHapticEvent.SetComplete)
                            onResumeActive()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_start_workout_button")
                    )
                    routine != null -> KinetiqPrimaryButton(
                        text = if (uiState.completedToday && uiState.selectedDow == uiState.todayDow) {
                            "Train Again • ${routine.routineName}"
                        } else {
                            "Start ${routine.routineName}"
                        },
                        leadingIcon = Icons.Rounded.PlayArrow,
                        onClick = {
                            haptics.trigger(KinetiqHapticEvent.SetComplete)
                            onStartRoutine(routine.routineId)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_start_workout_button")
                    )
                    else -> KinetiqPrimaryButton(
                        text = "Start Quick Workout",
                        leadingIcon = Icons.Rounded.PlayArrow,
                        onClick = {
                            haptics.trigger(KinetiqHapticEvent.SetComplete)
                            onQuickWorkout()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_quick_workout_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun DockWaterChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    Surface(
        modifier = modifier
            .defaultMinSize(minWidth = KinetiqSpacing.MinTouchTarget, minHeight = KinetiqSpacing.MinTouchTarget)
            .clip(RoundedCornerShape(KinetiqSpacing.RadiusControl))
            .kinetiqPressClickable(onClick = onClick),
        shape = RoundedCornerShape(KinetiqSpacing.RadiusControl),
        color = colors.hydrationContainer,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(KinetiqSpacing.HairlineWidth, colors.borderHairline)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = KinetiqSpacing.Space12),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = type.metricMicro.copy(fontWeight = FontWeight.SemiBold),
                color = colors.onHydrationContainer,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DockUtilityChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    Surface(
        modifier = modifier
            .defaultMinSize(minWidth = KinetiqSpacing.MinTouchTarget, minHeight = KinetiqSpacing.MinTouchTarget)
            .clip(RoundedCornerShape(KinetiqSpacing.RadiusControl))
            .kinetiqPressClickable(onClick = onClick),
        shape = RoundedCornerShape(KinetiqSpacing.RadiusControl),
        color = colors.surfaceElevated,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(KinetiqSpacing.HairlineWidth, colors.borderHairline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = KinetiqSpacing.Space8),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = label, tint = colors.textPrimary, modifier = Modifier.size(15.dp))
            Text(label, style = type.labelMicro, color = colors.textPrimary, maxLines = 1)
        }
    }
}
