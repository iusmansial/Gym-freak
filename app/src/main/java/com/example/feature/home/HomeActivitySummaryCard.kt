package com.example.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.common.UnitConverter
import com.example.core.designsystem.component.KinetiqSurfaceCard
import com.example.core.designsystem.component.MuscleCategoryThumbnail
import com.example.core.designsystem.component.TripleActivityRings
import com.example.core.designsystem.icon.KinetiqIcons
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme

/** Daily rings, real weekly lifting volume & muscle focus telemetry (`tnum`, `0.dp` shadow). */
@Composable
internal fun HomeActivitySummaryCard(
    uiState: HomeUiState,
    onNavigateToProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    val calProgress = (uiState.caloriesConsumed.toFloat() / uiState.caloriesTarget.coerceAtLeast(1)).coerceIn(0f, 1f)
    val waterProgress = (uiState.waterConsumedMl.toFloat() / uiState.waterTargetMl.coerceAtLeast(1)).coerceIn(0f, 1f)
    val weekTarget = uiState.cadenceSummary.weeklyTargetCount.coerceAtLeast(1)
    val weekProgress = (uiState.cadenceSummary.weeklyCompletedCount.toFloat() / weekTarget).coerceIn(0f, 1f)

    KinetiqSurfaceCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onNavigateToProgress
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space16)
        ) {
            TripleActivityRings(
                outerProgress = calProgress,
                middleProgress = weekProgress,
                innerProgress = waterProgress,
                size = 96.dp
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8)) {
                RingTelemetryLine(
                    icon = KinetiqIcons.Calories,
                    color = colors.accent,
                    label = "CALORIES",
                    value = "${uiState.caloriesConsumed} / ${uiState.caloriesTarget} kcal"
                )
                RingTelemetryLine(
                    icon = KinetiqIcons.WorkoutComplete,
                    color = colors.success,
                    label = "WEEK GOAL",
                    value = "${uiState.cadenceSummary.weeklyCompletedCount} / ${uiState.cadenceSummary.weeklyTargetCount} done"
                )
                RingTelemetryLine(
                    icon = KinetiqIcons.Water,
                    color = colors.hydration,
                    label = "HYDRATION",
                    value = "${UnitConverter.formatWater(uiState.waterConsumedMl, uiState.unitSystem)} / ${UnitConverter.formatWater(uiState.waterTargetMl, uiState.unitSystem)}"
                )
            }
        }

        Spacer(modifier = Modifier.height(KinetiqSpacing.Space12))
        HorizontalDivider(thickness = KinetiqSpacing.HairlineWidth, color = colors.borderSubtle)
        Spacer(modifier = Modifier.height(KinetiqSpacing.Space12))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("7-DAY VOLUME", style = type.labelMicro, color = colors.textSecondary)
                Text(
                    text = UnitConverter.formatWeight(uiState.weeklyVolumeKg, uiState.unitSystem),
                    style = type.metricRow,
                    color = colors.textPrimary
                )
            }
            val totalSets7d = uiState.weeklyMuscleFocus.sumOf { it.workingSets }
            Text(
                text = if (totalSets7d > 0) "$totalSets7d working sets" else "0 working sets",
                style = type.metricMicro,
                color = if (totalSets7d > 0) colors.onAccentContainer else colors.textSecondary
            )
        }

        if (uiState.weeklyMuscleFocus.isNotEmpty()) {
            Spacer(modifier = Modifier.height(KinetiqSpacing.Space8))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8)
            ) {
                uiState.weeklyMuscleFocus.forEach { stat ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.surfaceElevated,
                        shadowElevation = 0.dp,
                        tonalElevation = 0.dp,
                        border = BorderStroke(KinetiqSpacing.HairlineWidth, colors.borderHairline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = KinetiqSpacing.Space8, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MuscleCategoryThumbnail(muscleGroup = stat.muscleGroup, size = 22.dp)
                            Text(stat.muscleGroup.label, style = type.labelMicro, color = colors.textPrimary)
                            Text("${stat.workingSets}s", style = type.metricMicro, color = colors.onAccentContainer)
                        }
                    }
                }
            }
        } else {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Finish your first session to track 7-day volume & muscle sets.",
                style = type.bodySecondary,
                color = colors.textSecondary
            )
        }
    }
}

@Composable
private fun RingTelemetryLine(
    icon: ImageVector,
    color: Color,
    label: String,
    value: String
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.size(18.dp), contentAlignment = Alignment.Center) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        }
        Spacer(modifier = Modifier.width(KinetiqSpacing.Space8))
        Column {
            Text(label, style = type.labelMicro, color = colors.textSecondary, maxLines = 1)
            Text(
                value,
                style = type.metricMicro.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
