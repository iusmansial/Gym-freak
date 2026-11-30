package com.example.core.designsystem.preview

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.core.common.DateUtils
import com.example.core.designsystem.component.ActivityRing
import com.example.core.designsystem.component.EmptyStateView
import com.example.core.designsystem.component.InlineMetricTile
import com.example.core.designsystem.component.KinetiqAnimatedCounter
import com.example.core.designsystem.component.KinetiqChip
import com.example.core.designsystem.component.KinetiqDestructiveOutlineButton
import com.example.core.designsystem.component.KinetiqPrimaryButton
import com.example.core.designsystem.component.KinetiqSecondaryButton
import com.example.core.designsystem.component.KinetiqSectionHeader
import com.example.core.designsystem.component.KinetiqSurfaceCard
import com.example.core.designsystem.component.KinetiqToggleRow
import com.example.core.designsystem.component.MacroProgressBar
import com.example.core.designsystem.component.MuscleCategoryThumbnail
import com.example.core.designsystem.component.TripleActivityRings
import com.example.core.designsystem.icon.KinetiqIcons
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme
import com.example.core.model.MuscleGroup

@Composable
internal fun TypographySpecimenSection(liveTickSeconds: Long) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography

    KinetiqSectionHeader(
        title = "1. Athletic Editorial Typography & Tnum",
        subtitle = "DM Sans • Barlow Semi Condensed hero stats • IBM Plex Mono telemetry"
    )
    Spacer(modifier = Modifier.height(KinetiqSpacing.Space8))
    KinetiqSurfaceCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("DisplayHero • DM Sans Bold", style = type.displayHero, color = colors.textPrimary)
                Spacer(modifier = Modifier.height(KinetiqSpacing.Space4))
                Text("HeadlineSection • -0.03em", style = type.headlineSection, color = colors.textPrimary)
                Spacer(modifier = Modifier.height(KinetiqSpacing.Space4))
                Text("TitleCard • Tactile Header", style = type.titleCard, color = colors.textPrimary)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("LIVE CLOCK", style = type.labelMicro, color = colors.textSecondary)
                KinetiqAnimatedCounter(
                    value = liveTickSeconds.toInt(),
                    style = type.timerDisplay,
                    color = colors.accent,
                    format = { DateUtils.formatDurationMmSs(it.toLong()) }
                )
            }
        }
        Spacer(modifier = Modifier.height(KinetiqSpacing.Space12))
        Text("BodyPrimary DM Sans • Crisp readability on Obsidian Glass & Warm Paper.", style = type.bodyPrimary, color = colors.textPrimary)
        Spacer(modifier = Modifier.height(KinetiqSpacing.Space4))
        Text("BodySecondary tnum • 80.0 kg × 8 • 142/160g", style = type.bodySecondary, color = colors.textSecondary)
        Spacer(modifier = Modifier.height(KinetiqSpacing.Space4))
        Text("LABELMICRO 11SP • SET • LAST • REPS • PROTEIN", style = type.labelMicro, color = colors.textSecondary)
        Spacer(modifier = Modifier.height(KinetiqSpacing.Space12))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8)) {
            Column(modifier = Modifier.weight(1f)) {
                Text("BARLOW HERO", style = type.labelMicro, color = colors.textSecondary)
                KinetiqAnimatedCounter(
                    value = 2418 + (liveTickSeconds.toInt() % 5) * 25,
                    style = type.metricHero,
                    color = colors.textPrimary
                )
            }
            InlineMetricTile("IBM MONO", "01:30", valueColor = colors.accent, modifier = Modifier.weight(1f))
            InlineMetricTile("KEYPAD", "+2.5", valueColor = colors.success, modifier = Modifier.weight(1f))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ColorSeparationSpecimenSection(onTriggerDestructiveConfirm: () -> Unit) {
    val colors = KinetiqTheme.colors
    KinetiqSectionHeader(
        title = "2. Tactile Glass, Specular Rims & Destructive Split",
        subtitle = "1dp light-rim gradients + CTA sheen • Signal Orange vs Crimson"
    )
    Spacer(modifier = Modifier.height(KinetiqSpacing.Space8))
    KinetiqSurfaceCard(modifier = Modifier.fillMaxWidth(), elevated = true) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8),
            verticalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8)
        ) {
            TokenSwatchPill("Canvas", colors.canvas, colors.textPrimary)
            TokenSwatchPill("Surface", colors.surface, colors.textPrimary)
            TokenSwatchPill("Elevated", colors.surfaceElevated, colors.textPrimary)
            TokenSwatchPill("Signal Orange", colors.accent, colors.onAccent)
            TokenSwatchPill("Complete", colors.success, colors.onSuccess)
            TokenSwatchPill("PR Gold", colors.milestone, colors.onAccent)
            TokenSwatchPill("Warning", colors.warning, colors.onAccent)
            TokenSwatchPill("Crimson Error", colors.destructive, colors.onDestructive)
            TokenSwatchPill("Hydration", colors.hydration, colors.onAccent)
        }
        Spacer(modifier = Modifier.height(KinetiqSpacing.Space16))
        KinetiqPrimaryButton(
            text = "Start Push Day (56dp Primary CTA)",
            onClick = {},
            leadingIcon = Icons.Rounded.PlayArrow,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(KinetiqSpacing.Space8))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8)) {
            KinetiqSecondaryButton(
                text = "Secondary",
                onClick = {},
                modifier = Modifier.weight(1f)
            )
            KinetiqDestructiveOutlineButton(
                text = "Delete Session",
                onClick = onTriggerDestructiveConfirm,
                leadingIcon = Icons.Rounded.DeleteOutline,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TokenSwatchPill(name: String, swatch: Color, textOnSwatch: Color) {
    val colors = KinetiqTheme.colors
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = swatch,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(KinetiqSpacing.HairlineWidth, colors.borderHairline)
    ) {
        Text(
            text = name,
            style = KinetiqTheme.typography.labelMicro,
            color = textOnSwatch,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun RingsAndAssetsSpecimenSection() {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    var keepScreenOn by remember { mutableStateOf(true) }
    var selectedChip by remember { mutableStateOf("Chest") }

    KinetiqSectionHeader(
        title = "3. Telemetry Rings, Chips & Dark Emblem Medallions",
        subtitle = "Zero-blur gauges & #141416 bezels for opaque dark muscle WebPs"
    )
    Spacer(modifier = Modifier.height(KinetiqSpacing.Space8))
    KinetiqSurfaceCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space16)
        ) {
            TripleActivityRings(outerProgress = 0.78f, middleProgress = 0.64f, innerProgress = 0.52f)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8)) {
                MacroProgressBar("PROTEIN", "142 / 160g", 0.89f, colors.success)
                MacroProgressBar("CARBS", "168 / 260g", 0.65f, colors.textPrimary)
                MacroProgressBar("FATS", "48 / 75g", 0.64f, colors.warning)
            }
            ActivityRing(progress = 0.72f, color = colors.accent, size = 60.dp, strokeWidth = 6.dp) {
                Text("72%", style = type.metricMicro, color = colors.textPrimary)
            }
        }
        Spacer(modifier = Modifier.height(KinetiqSpacing.Space12))
        KinetiqToggleRow(
            title = "Keep Screen On During Workouts",
            subtitle = "Maintains display wakefulness between sets",
            checked = keepScreenOn,
            onCheckedChange = { keepScreenOn = it }
        )
        Spacer(modifier = Modifier.height(KinetiqSpacing.Space8))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8),
            verticalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8)
        ) {
            listOf("All", "Chest", "Back", "Legs", "Core").forEach { chip ->
                KinetiqChip(label = chip, selected = selectedChip == chip, onClick = { selectedChip = chip })
            }
        }
        Spacer(modifier = Modifier.height(KinetiqSpacing.Space16))
        Text("DARK EMBLEM FRAME GALLERY (MUSCLE_*.WEBP)", style = type.labelMicro, color = colors.textSecondary)
        Spacer(modifier = Modifier.height(KinetiqSpacing.Space8))
        val previewMuscles = listOf(
            MuscleGroup.CHEST, MuscleGroup.BACK, MuscleGroup.SHOULDERS, MuscleGroup.BICEPS,
            MuscleGroup.QUADRICEPS, MuscleGroup.CORE, MuscleGroup.CARDIO, MuscleGroup.FULL_BODY
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            previewMuscles.forEachIndexed { idx, mg ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    MuscleCategoryThumbnail(muscleGroup = mg, size = 38.dp, isCompleted = idx == 0)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(mg.iconCategory.take(4).uppercase(), style = type.labelMicro, color = colors.textSecondary)
                }
            }
        }
    }
    Spacer(modifier = Modifier.height(KinetiqSpacing.Space12))
    EmptyStateView(
        icon = KinetiqIcons.FullBody,
        title = "No Workouts Logged Yet",
        description = "Start a guided routine or quick empty session to track sets & PRs.",
        actionLabel = "Start Quick Session",
        onAction = {}
    )
}
