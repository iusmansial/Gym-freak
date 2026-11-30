package com.example.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.common.DateUtils
import com.example.core.common.KinetiqHapticEvent
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme
import com.example.core.designsystem.theme.LocalKinetiqHaptics

/**
 * Lower-40% thumb-zone docked rest timer bar with `48.dp+` hit targets, `tnum` digits,
 * radial progress indicator, and bottom countdown progress bar.
 */
@Composable
fun RestTimerBar(
    remainingSeconds: Int,
    totalSeconds: Int,
    exerciseLabel: String,
    isPaused: Boolean,
    onAdjustSeconds: (Int) -> Unit,
    onTogglePause: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    val haptics = LocalKinetiqHaptics.current
    val safeTotal = totalSeconds.coerceAtLeast(1)
    val fraction = (remainingSeconds.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp),
        shape = RoundedCornerShape(KinetiqSpacing.RadiusCard),
        color = colors.surfaceElevated,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(KinetiqSpacing.HairlineWidth, colors.accent)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = KinetiqSpacing.Space12, vertical = KinetiqSpacing.Space8),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space12)
                ) {
                    ActivityRing(
                        progress = fraction,
                        color = colors.accent,
                        size = 40.dp,
                        strokeWidth = 4.dp
                    )
                    Column {
                        Text(
                            text = DateUtils.formatDurationMmSs(remainingSeconds.toLong()),
                            style = type.timerDisplay,
                            color = colors.textPrimary
                        )
                        if (exerciseLabel.isNotBlank()) {
                            Text(
                                text = exerciseLabel,
                                style = type.bodySecondary,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space4),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TimerControlPill(label = "-15s") {
                        haptics.trigger(KinetiqHapticEvent.StepperIncrement)
                        onAdjustSeconds(-15)
                    }
                    TimerControlPill(label = "+15s") {
                        haptics.trigger(KinetiqHapticEvent.StepperIncrement)
                        onAdjustSeconds(15)
                    }
                    TimerIconBox(
                        onClick = {
                            haptics.trigger(KinetiqHapticEvent.StepperIncrement)
                            onTogglePause()
                        }
                    ) {
                        Icon(
                            imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            contentDescription = if (isPaused) "Resume rest" else "Pause rest",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    TimerIconBox(
                        highlighted = true,
                        onClick = {
                            haptics.trigger(KinetiqHapticEvent.StepperIncrement)
                            onSkip()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Skip rest",
                            tint = colors.onAccentContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(colors.borderHairline)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .height(3.dp)
                        .background(colors.accent)
                )
            }
        }
    }
}

@Composable
private fun TimerControlPill(label: String, onClick: () -> Unit) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    Surface(
        modifier = Modifier
            .defaultMinSize(minWidth = KinetiqSpacing.MinTouchTarget, minHeight = KinetiqSpacing.MinTouchTarget)
            .clip(RoundedCornerShape(KinetiqSpacing.RadiusControl))
            .kinetiqPressClickable(onClick = onClick),
        shape = RoundedCornerShape(KinetiqSpacing.RadiusControl),
        color = colors.surface,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(KinetiqSpacing.HairlineWidth, colors.borderHairline)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = KinetiqSpacing.Space8),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = type.metricMicro.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TimerIconBox(
    highlighted: Boolean = false,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val colors = KinetiqTheme.colors
    Surface(
        modifier = Modifier
            .size(KinetiqSpacing.MinTouchTarget)
            .clip(RoundedCornerShape(KinetiqSpacing.RadiusControl))
            .kinetiqPressClickable(onClick = onClick),
        shape = RoundedCornerShape(KinetiqSpacing.RadiusControl),
        color = if (highlighted) colors.accentContainer else colors.surface,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(
            KinetiqSpacing.HairlineWidth,
            if (highlighted) colors.accent else colors.borderHairline
        )
    ) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}
