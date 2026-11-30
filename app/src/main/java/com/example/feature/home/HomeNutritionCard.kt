package com.example.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.component.KinetiqAnimatedCounter
import com.example.core.designsystem.component.KinetiqSectionHeader
import com.example.core.designsystem.component.KinetiqSurfaceCard
import com.example.core.designsystem.component.MacroProgressBar
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme
import kotlin.math.abs
import kotlin.math.roundToInt

/** Sub-3s glanceable nutrition summary card tapping directly to Nutrition tab. */
@Composable
internal fun HomeNutritionCard(
    uiState: HomeUiState,
    onNavigateToNutrition: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    val overTarget = uiState.caloriesConsumed > uiState.caloriesTarget
    val delta = abs(uiState.caloriesTarget - uiState.caloriesConsumed)

    KinetiqSurfaceCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onNavigateToNutrition
    ) {
        KinetiqSectionHeader(
            title = "Daily Fuel",
            subtitle = "${uiState.caloriesConsumed} of ${uiState.caloriesTarget} kcal",
            action = {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (overTarget) colors.destructiveContainer else colors.accentContainer,
                    shadowElevation = 0.dp,
                    tonalElevation = 0.dp,
                    border = BorderStroke(
                        KinetiqSpacing.HairlineWidth,
                        if (overTarget) colors.destructive else colors.accent
                    )
                ) {
                    KinetiqAnimatedCounter(
                        value = delta,
                        style = type.metricMicro,
                        color = if (overTarget) colors.onDestructiveContainer else colors.onAccentContainer,
                        format = { if (overTarget) "+$it kcal over" else "$it kcal left" },
                        modifier = Modifier.padding(horizontal = KinetiqSpacing.Space8, vertical = 4.dp)
                    )
                }
            }
        )
        Spacer(modifier = Modifier.height(KinetiqSpacing.Space12))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space12)
        ) {
            MacroProgressBar(
                label = "PROTEIN",
                valueText = "${uiState.proteinG.roundToInt()}/${uiState.proteinTargetG}g",
                progress = uiState.proteinG.toFloat() / uiState.proteinTargetG.coerceAtLeast(1),
                barColor = colors.success,
                modifier = Modifier.weight(1f)
            )
            MacroProgressBar(
                label = "CARBS",
                valueText = "${uiState.carbsG.roundToInt()}/${uiState.carbsTargetG}g",
                progress = uiState.carbsG.toFloat() / uiState.carbsTargetG.coerceAtLeast(1),
                barColor = colors.textPrimary,
                modifier = Modifier.weight(1f)
            )
            MacroProgressBar(
                label = "FAT",
                valueText = "${uiState.fatG.roundToInt()}/${uiState.fatTargetG}g",
                progress = uiState.fatG.toFloat() / uiState.fatTargetG.coerceAtLeast(1),
                barColor = colors.warning,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
