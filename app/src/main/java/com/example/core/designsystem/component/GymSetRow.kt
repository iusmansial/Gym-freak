package com.example.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.common.DateUtils
import com.example.core.common.KinetiqHapticEvent
import com.example.core.designsystem.motion.KinetiqMotion
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme
import com.example.core.designsystem.theme.LocalKinetiqHaptics
import com.example.core.model.SetType
import com.example.core.model.TrackingMode

/** Column header aligned 1:1 with [GymSetRow] (`SET | LAST | KG/LB | REPS | DONE`). */
@Composable
fun GymSetHeaderRow(
    trackingMode: TrackingMode,
    weightUnitLabel: String,
    modifier: Modifier = Modifier
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    val thirdLabel = when (trackingMode) {
        TrackingMode.WEIGHT_REPS -> weightUnitLabel.uppercase()
        TrackingMode.BODYWEIGHT_REPS -> "LOAD"
        TrackingMode.DURATION_SECONDS -> "MODE"
        TrackingMode.DISTANCE_TIME -> "DIST"
    }
    val fourthLabel = when (trackingMode) {
        TrackingMode.DURATION_SECONDS, TrackingMode.DISTANCE_TIME -> "TIME"
        else -> "REPS"
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = KinetiqSpacing.Space8, vertical = KinetiqSpacing.Space4),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8)
    ) {
        Text("SET", style = type.labelMicro, color = colors.textSecondary, textAlign = TextAlign.Center, modifier = Modifier.width(48.dp))
        Text("LAST", style = type.labelMicro, color = colors.textSecondary, textAlign = TextAlign.Center, modifier = Modifier.weight(0.95f))
        Text(thirdLabel, style = type.labelMicro, color = colors.textSecondary, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        Text(fourthLabel, style = type.labelMicro, color = colors.textSecondary, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        Text("DONE", style = type.labelMicro, color = colors.textSecondary, textAlign = TextAlign.Center, modifier = Modifier.width(56.dp))
    }
}

/**
 * Crown-jewel v3 gym-floor set row (`>= 56.dp` height, `>= 48.dp` targets, `tnum` digits).
 * Never renders a small inline delete `X` beside `DONE`; supports long-press contextual deletion.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GymSetRow(
    setNumber: Int,
    setType: SetType,
    trackingMode: TrackingMode,
    lastHint: String,
    weightText: String,
    repsOrDurationText: String,
    isCompleted: Boolean,
    onCycleSetType: () -> Unit,
    onCopyLast: () -> Unit,
    onWeightChange: (String) -> Unit,
    onRepsOrDurationChange: (String) -> Unit,
    onToggleCompleted: () -> Unit,
    onRequestDelete: () -> Unit,
    modifier: Modifier = Modifier,
    isPrBroken: Boolean = false,
    rpeValue: Float? = null,
    isFocusedWeight: Boolean = false,
    isFocusedReps: Boolean = false
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    val haptics = LocalKinetiqHaptics.current

    val rowBg by animateColorAsState(
        targetValue = if (isCompleted) colors.successContainer else colors.surface,
        animationSpec = KinetiqMotion.stateSnap(),
        label = "set_row_bg"
    )
    val rowBorder by animateColorAsState(
        targetValue = if (isCompleted) colors.success else colors.borderSubtle,
        animationSpec = KinetiqMotion.stateSnap(),
        label = "set_row_border"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(KinetiqSpacing.RadiusControl))
            .background(rowBg)
            .border(KinetiqSpacing.HairlineWidth, rowBorder, RoundedCornerShape(KinetiqSpacing.RadiusControl))
            .combinedClickable(
                onClick = {},
                onLongClick = {
                    haptics.trigger(KinetiqHapticEvent.StepperIncrement)
                    onRequestDelete()
                }
            )
            .padding(horizontal = KinetiqSpacing.Space8, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = KinetiqSpacing.GymPrimaryHeight),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8)
        ) {
            SetTypeBadgeControl(setNumber, setType) {
                haptics.trigger(KinetiqHapticEvent.StepperIncrement)
                onCycleSetType()
            }

            Box(
                modifier = Modifier
                    .weight(0.95f)
                    .height(KinetiqSpacing.MinTouchTarget)
                    .clip(RoundedCornerShape(8.dp))
                    .kinetiqPressClickable {
                        haptics.trigger(KinetiqHapticEvent.StepperIncrement)
                        onCopyLast()
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = lastHint.ifBlank { "—" },
                    style = type.metricMicro,
                    color = if (lastHint.isBlank()) colors.textTertiary else colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (trackingMode == TrackingMode.BODYWEIGHT_REPS || trackingMode == TrackingMode.DURATION_SECONDS) {
                SetModeLabelBox(
                    label = if (trackingMode == TrackingMode.DURATION_SECONDS) "HOLD" else "BW",
                    modifier = Modifier.weight(1f)
                )
            } else {
                SetNumericBox(weightText, onWeightChange, "0", true, isFocusedWeight, Modifier.weight(1f))
            }

            if (trackingMode == TrackingMode.DURATION_SECONDS) {
                val secondsVal = repsOrDurationText.toLongOrNull()
                val formattedHold = if (secondsVal != null) DateUtils.formatDurationMmSs(secondsVal) else repsOrDurationText
                SetNumericBox(
                    value = formattedHold,
                    onValueChange = { onRepsOrDurationChange(it.filter { c -> c.isDigit() }.take(4)) },
                    placeholder = "00:45",
                    isDecimal = false,
                    isFocused = isFocusedReps,
                    modifier = Modifier.weight(1f)
                )
            } else {
                SetNumericBox(
                    value = repsOrDurationText,
                    onValueChange = { onRepsOrDurationChange(it.filter { c -> c.isDigit() }.take(3)) },
                    placeholder = "10",
                    isDecimal = false,
                    isFocused = isFocusedReps,
                    modifier = Modifier.weight(1f)
                )
            }

            SetDoneButton(
                isCompleted = isCompleted,
                isPrBroken = isPrBroken,
                onToggleCompleted = onToggleCompleted
            )
        }

        if ((isCompleted && isPrBroken) || rpeValue != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.padding(start = 56.dp),
                horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isCompleted && isPrBroken) {
                    RowBadge("PR", colors.milestoneContainer, colors.onMilestoneContainer, colors.milestone)
                }
                if (rpeValue != null) {
                    RowBadge("@RPE $rpeValue", colors.surfaceElevated, colors.textSecondary, colors.borderHairline)
                }
            }
        }
    }
}
