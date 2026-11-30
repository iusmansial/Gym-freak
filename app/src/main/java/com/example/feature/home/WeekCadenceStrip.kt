package com.example.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.common.KinetiqHapticEvent
import com.example.core.designsystem.component.KinetiqSurfaceCard
import com.example.core.designsystem.component.kinetiqPressClickable
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme
import com.example.core.designsystem.theme.LocalKinetiqHaptics
import com.example.domain.WeeklyCadenceSummary

/** Compact 7-day Monday–Sunday cadence strip with `>= 48.dp` day tap targets and `tnum` dates. */
@Composable
internal fun WeekCadenceStrip(
    cadence: WeeklyCadenceSummary,
    selectedDow: Int,
    onSelectDow: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    val haptics = LocalKinetiqHaptics.current
    val hitTarget = cadence.weeklyTargetCount > 0 && cadence.weeklyCompletedCount >= cadence.weeklyTargetCount

    KinetiqSurfaceCard(modifier = modifier.fillMaxWidth(), padding = KinetiqSpacing.Space12) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("WEEKLY CADENCE", style = type.labelMicro, color = colors.textSecondary)
            Text(
                text = "${cadence.weeklyCompletedCount} / ${cadence.weeklyTargetCount} sessions",
                style = type.metricMicro.copy(fontWeight = FontWeight.SemiBold),
                color = if (hitTarget) colors.success else colors.onAccentContainer
            )
        }
        Spacer(modifier = Modifier.height(KinetiqSpacing.Space8))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space4)
        ) {
            cadence.weekDays.forEach { day ->
                val isSelected = day.dow == selectedDow
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 60.dp)
                        .clip(RoundedCornerShape(KinetiqSpacing.RadiusControl))
                        .kinetiqPressClickable(scaleDown = 0.95f) {
                            haptics.trigger(KinetiqHapticEvent.StepperIncrement)
                            onSelectDow(day.dow)
                        },
                    shape = RoundedCornerShape(KinetiqSpacing.RadiusControl),
                    color = if (isSelected) colors.surfaceElevated else colors.surface,
                    shadowElevation = 0.dp,
                    tonalElevation = 0.dp,
                    border = if (isSelected) BorderStroke(KinetiqSpacing.HairlineWidth, colors.borderHairline) else null
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = day.shortLabel.take(1),
                            style = type.labelMicro,
                            color = if (day.isToday) colors.onAccentContainer else colors.textSecondary
                        )
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        day.isCompleted -> colors.success
                                        day.isToday -> colors.accentContainer
                                        else -> colors.surfaceElevated
                                    }
                                )
                                .border(
                                    width = if (day.isToday && !day.isCompleted) 1.5.dp else KinetiqSpacing.HairlineWidth,
                                    color = when {
                                        day.isCompleted -> colors.success
                                        day.isToday -> colors.accent
                                        else -> colors.borderHairline
                                    },
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                day.isCompleted -> Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Done",
                                    tint = colors.onSuccess,
                                    modifier = Modifier.size(15.dp)
                                )
                                day.isRestDay -> Text(
                                    text = "R",
                                    style = type.labelMicro,
                                    color = colors.textSecondary
                                )
                                else -> Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (day.isToday) colors.accent else colors.textTertiary)
                                )
                            }
                        }
                        Text(
                            text = day.dayOfMonth,
                            style = type.metricMicro,
                            color = if (day.isToday) colors.onAccentContainer else colors.textSecondary
                        )
                    }
                }
            }
        }
    }
}
