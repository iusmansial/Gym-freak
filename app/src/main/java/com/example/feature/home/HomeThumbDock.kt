package com.example.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.common.KinetiqHapticEvent
import com.example.core.common.UnitConverter
import com.example.core.designsystem.component.KinetiqAnimatedCounter
import com.example.core.designsystem.component.KinetiqFrostedBackdrop
import com.example.core.designsystem.component.KinetiqPrimaryButton
import com.example.core.designsystem.component.kinetiqGlassPanel
import com.example.core.designsystem.motion.kinetiqPressable
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme
import com.example.core.designsystem.theme.LocalKinetiqHaptics
import com.example.core.model.UnitSystem

private const val IMPERIAL_8_OZ_ML = 237
private const val IMPERIAL_16_OZ_ML = 473

/**
 * Translucent frosted lower-40% thumb-zone action dock anchored directly above [KinetiqBottomNavBar].
 * Features `78%–86%` frosted backing, top specular hairline, rolling water counter, and `56.dp` CTA.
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

    Box(modifier = modifier.fillMaxWidth()) {
        KinetiqFrostedBackdrop(modifier = Modifier.matchParentSize())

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
                    KinetiqAnimatedCounter(
                        value = uiState.waterConsumedMl,
                        style = type.metricMicro.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.hydration,
                        format = { UnitConverter.formatWater(it, uiState.unitSystem) }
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

@Composable
private fun DockWaterChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    val shape = remember { RoundedCornerShape(KinetiqSpacing.RadiusControl) }
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = KinetiqSpacing.MinTouchTarget, minHeight = KinetiqSpacing.MinTouchTarget)
            .kinetiqPressable(role = Role.Button, onClick = onClick)
            .kinetiqGlassPanel(
                shape = shape,
                cornerRadius = KinetiqSpacing.RadiusControl,
                topColor = colors.hydrationContainer,
                bottomColor = colors.surfaceBottom,
                baseHairline = colors.borderHairline,
                specularTop = colors.specularTop,
                specularBottom = colors.specularBottom
            )
            .padding(horizontal = KinetiqSpacing.Space12),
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

@Composable
private fun DockUtilityChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    val shape = remember { RoundedCornerShape(KinetiqSpacing.RadiusControl) }
    Row(
        modifier = modifier
            .defaultMinSize(minWidth = KinetiqSpacing.MinTouchTarget, minHeight = KinetiqSpacing.MinTouchTarget)
            .kinetiqPressable(role = Role.Button, onClick = onClick)
            .kinetiqGlassPanel(
                shape = shape,
                cornerRadius = KinetiqSpacing.RadiusControl,
                topColor = colors.elevatedTop,
                bottomColor = colors.elevatedBottom,
                baseHairline = colors.borderHairline,
                specularTop = colors.specularTop,
                specularBottom = colors.specularBottom
            )
            .padding(horizontal = KinetiqSpacing.Space8),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = label, tint = colors.textPrimary, modifier = Modifier.size(15.dp))
        Text(label, style = type.labelMicro, color = colors.textPrimary, maxLines = 1)
    }
}
