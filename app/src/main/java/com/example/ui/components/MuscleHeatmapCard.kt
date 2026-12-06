package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.MuscleGroup
import com.example.data.model.MuscleRecoveryStatus
import com.example.data.model.ProGymAnalytics
import com.example.data.model.RecoveryBand
import com.example.data.model.UnitConverter
import com.example.data.model.UnitSystem
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.theme.NumericSmallStyle
import com.example.ui.viewmodel.ExerciseRecord

private data class MuscleHitZone(
    val muscle: MuscleGroup,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    fun contains(nx: Float, ny: Float): Boolean = nx in left..right && ny in top..bottom
}

private val FrontHitZones = listOf(
    MuscleHitZone(MuscleGroup.SHOULDERS, 0.14f, 0.17f, 0.34f, 0.28f),
    MuscleHitZone(MuscleGroup.SHOULDERS, 0.66f, 0.17f, 0.86f, 0.28f),
    MuscleHitZone(MuscleGroup.CHEST, 0.31f, 0.20f, 0.69f, 0.34f),
    MuscleHitZone(MuscleGroup.BICEPS, 0.13f, 0.28f, 0.28f, 0.42f),
    MuscleHitZone(MuscleGroup.BICEPS, 0.72f, 0.28f, 0.87f, 0.42f),
    MuscleHitZone(MuscleGroup.FOREARMS, 0.08f, 0.42f, 0.25f, 0.56f),
    MuscleHitZone(MuscleGroup.FOREARMS, 0.75f, 0.42f, 0.92f, 0.56f),
    MuscleHitZone(MuscleGroup.CORE, 0.35f, 0.34f, 0.65f, 0.52f),
    MuscleHitZone(MuscleGroup.QUADRICEPS, 0.29f, 0.53f, 0.71f, 0.77f),
    MuscleHitZone(MuscleGroup.CALVES, 0.30f, 0.77f, 0.70f, 0.95f)
)

private val BackHitZones = listOf(
    MuscleHitZone(MuscleGroup.SHOULDERS, 0.14f, 0.17f, 0.34f, 0.28f),
    MuscleHitZone(MuscleGroup.SHOULDERS, 0.66f, 0.17f, 0.86f, 0.28f),
    MuscleHitZone(MuscleGroup.BACK, 0.30f, 0.18f, 0.70f, 0.48f),
    MuscleHitZone(MuscleGroup.TRICEPS, 0.13f, 0.28f, 0.28f, 0.42f),
    MuscleHitZone(MuscleGroup.TRICEPS, 0.72f, 0.28f, 0.87f, 0.42f),
    MuscleHitZone(MuscleGroup.FOREARMS, 0.08f, 0.42f, 0.25f, 0.56f),
    MuscleHitZone(MuscleGroup.FOREARMS, 0.75f, 0.42f, 0.92f, 0.56f),
    MuscleHitZone(MuscleGroup.GLUTES, 0.30f, 0.49f, 0.70f, 0.61f),
    MuscleHitZone(MuscleGroup.HAMSTRINGS, 0.30f, 0.61f, 0.70f, 0.77f),
    MuscleHitZone(MuscleGroup.CALVES, 0.30f, 0.77f, 0.70f, 0.95f)
)

private val AnatomyChipMuscles = listOf(
    MuscleGroup.CHEST,
    MuscleGroup.BACK,
    MuscleGroup.SHOULDERS,
    MuscleGroup.QUADRICEPS,
    MuscleGroup.HAMSTRINGS,
    MuscleGroup.GLUTES,
    MuscleGroup.BICEPS,
    MuscleGroup.TRICEPS,
    MuscleGroup.FOREARMS,
    MuscleGroup.CORE,
    MuscleGroup.CALVES
)

@Composable
fun InteractiveMuscleMapCard(
    muscleRecoveryMap: Map<MuscleGroup, MuscleRecoveryStatus>,
    personalRecords: List<ExerciseRecord>,
    unitSystem: UnitSystem,
    modifier: Modifier = Modifier
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    var modeIndex by remember { mutableIntStateOf(0) } // 0 = 7-Day Volume, 1 = Recovery
    var selectedMuscle by remember { mutableStateOf(MuscleGroup.CHEST) }

    val neutralFill = extras.cardSurfaceElevated
    val silhouetteStroke = extras.subtleBorder.copy(alpha = 0.85f)

    fun colorForMuscle(mg: MuscleGroup): Color {
        val status = muscleRecoveryMap[mg]
        return if (modeIndex == 0) {
            val sets = status?.weeklyWorkingSets ?: 0
            when {
                sets <= 0 -> neutralFill
                sets <= 5 -> extras.success.copy(alpha = 0.62f)
                sets <= 11 -> extras.accent.copy(alpha = 0.88f)
                else -> extras.calories.copy(alpha = 0.92f)
            }
        } else {
            val pct = status?.recoveryPercent ?: 100
            val trained = status?.lastTrainedIso != null
            when {
                !trained -> neutralFill
                pct >= 85 -> extras.success.copy(alpha = 0.72f)
                pct >= 50 -> extras.fat.copy(alpha = 0.84f)
                else -> extras.calories.copy(alpha = 0.92f)
            }
        }
    }

    val totalWeeklySets = remember(muscleRecoveryMap) {
        muscleRecoveryMap.values.sumOf { it.weeklyWorkingSets }
    }
    val fatiguedCount = remember(muscleRecoveryMap) {
        muscleRecoveryMap.values.count { it.lastTrainedIso != null && it.band == RecoveryBand.FATIGUED }
    }

    val selectedStatus = muscleRecoveryMap[selectedMuscle] ?: MuscleRecoveryStatus(
        muscleGroup = selectedMuscle,
        weeklyWorkingSets = 0,
        recoveryPercent = 100,
        band = RecoveryBand.FRESH,
        lastTrainedIso = null,
        hoursSinceTrained = null,
        averageRpe = null
    )
    val bestMusclePr = remember(selectedMuscle, personalRecords) {
        personalRecords
            .filter { runCatching { MuscleGroup.valueOf(it.muscleGroup) }.getOrNull() == selectedMuscle }
            .maxByOrNull { it.estimated1RmKg }
    }

    KinetiqCard(modifier = modifier.fillMaxWidth()) {
        // Header + Mode Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ANATOMICAL MUSCLE MAP",
                    style = MaterialTheme.typography.labelMedium,
                    color = extras.accent
                )
                Text(
                    text = if (modeIndex == 0) {
                        "$totalWeeklySets working sets in last 7 days"
                    } else {
                        if (fatiguedCount == 0) "All major groups ready or recovering"
                        else "$fatiguedCount muscle group${if (fatiguedCount == 1) "" else "s"} fatigued"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = extras.textMuted
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Volume", "Recovery").forEachIndexed { idx, label ->
                    val active = modeIndex == idx
                    Surface(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .clip(KinetiqSquircleSmall)
                            .pressScaleClickable(scaleDown = 0.95f) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                modeIndex = idx
                            }
                            .testTag("muscle_map_mode_${label.lowercase()}"),
                        shape = KinetiqSquircleSmall,
                        color = if (active) extras.accentContainer else extras.cardSurfaceElevated,
                        border = BorderStroke(0.5.dp, if (active) extras.accent else extras.subtleBorder)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) extras.accent else extras.textMuted
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Front & Back Interactive Silhouettes Side-by-Side
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = KinetiqSquircleMedium,
            color = extras.cardSurfaceElevated.copy(alpha = 0.55f),
            border = BorderStroke(0.5.dp, extras.subtleBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "FRONT",
                        style = MaterialTheme.typography.labelSmall,
                        color = extras.textMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.56f)
                            .testTag("muscle_map_front_canvas")
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(Unit) {
                                    detectTapGestures { offset ->
                                        if (size.width > 0 && size.height > 0) {
                                            val nx = offset.x / size.width
                                            val ny = offset.y / size.height
                                            FrontHitZones.firstOrNull { it.contains(nx, ny) }?.let { hit ->
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                selectedMuscle = hit.muscle
                                            }
                                        }
                                    }
                                }
                        ) {
                            drawFrontAnatomy(
                                colorFor = ::colorForMuscle,
                                selected = selectedMuscle,
                                highlightColor = extras.accent,
                                outlineColor = silhouetteStroke,
                                headColor = neutralFill
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "BACK",
                        style = MaterialTheme.typography.labelSmall,
                        color = extras.textMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.56f)
                            .testTag("muscle_map_back_canvas")
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(Unit) {
                                    detectTapGestures { offset ->
                                        if (size.width > 0 && size.height > 0) {
                                            val nx = offset.x / size.width
                                            val ny = offset.y / size.height
                                            BackHitZones.firstOrNull { it.contains(nx, ny) }?.let { hit ->
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                selectedMuscle = hit.muscle
                                            }
                                        }
                                    }
                                }
                        ) {
                            drawBackAnatomy(
                                colorFor = ::colorForMuscle,
                                selected = selectedMuscle,
                                highlightColor = extras.accent,
                                outlineColor = silhouetteStroke,
                                headColor = neutralFill
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Color Legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (modeIndex == 0) {
                LegendDot(neutralFill, "0 sets")
                LegendDot(extras.success.copy(alpha = 0.7f), "1–5")
                LegendDot(extras.accent, "6–11")
                LegendDot(extras.calories, "12+ sets")
            } else {
                LegendDot(neutralFill, "Untrained")
                LegendDot(extras.success, "Fresh")
                LegendDot(extras.fat, "Recovering")
                LegendDot(extras.calories, "Fatigued")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Accessible Quick Muscle Selector Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AnatomyChipMuscles.forEach { mg ->
                val isSelected = selectedMuscle == mg
                val sets = muscleRecoveryMap[mg]?.weeklyWorkingSets ?: 0
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .clip(KinetiqSquircleSmall)
                        .pressScaleClickable(scaleDown = 0.95f) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedMuscle = mg
                        }
                        .testTag("muscle_chip_${mg.name.lowercase()}"),
                    shape = KinetiqSquircleSmall,
                    color = if (isSelected) extras.accentContainer else extras.cardSurfaceElevated,
                    border = BorderStroke(
                        if (isSelected) 1.dp else 0.5.dp,
                        if (isSelected) extras.accent else extras.subtleBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(colorForMuscle(mg))
                        )
                        Text(
                            text = mg.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) extras.accent else MaterialTheme.colorScheme.onSurface
                        )
                        if (sets > 0) {
                            Text(
                                text = "${sets}s",
                                style = NumericSmallStyle,
                                color = if (isSelected) extras.accent else extras.textMuted
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Selected Muscle Inspector Card
        val readinessColor = when {
            selectedStatus.lastTrainedIso == null -> extras.success
            selectedStatus.band == RecoveryBand.FRESH -> extras.success
            selectedStatus.band == RecoveryBand.RECOVERING -> extras.fat
            else -> extras.calories
        }
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("muscle_map_inspector"),
            shape = KinetiqSquircleMedium,
            color = extras.cardSurfaceElevated,
            border = BorderStroke(0.5.dp, extras.subtleBorder)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        MuscleCategoryThumbnail(
                            muscleGroup = selectedMuscle,
                            size = 36.dp,
                            cornerRadius = 10.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = selectedMuscle.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (selectedStatus.lastTrainedIso != null) {
                                    val hrs = selectedStatus.hoursSinceTrained ?: 0
                                    val timeAgo = if (hrs < 24) "${hrs}h ago" else "${hrs / 24}d ago"
                                    "Last trained ${selectedStatus.lastTrainedIso} ($timeAgo)"
                                } else {
                                    "Ready to train — no recent fatigue"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = extras.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        shape = KinetiqSquircleSmall,
                        color = readinessColor.copy(alpha = 0.16f),
                        border = BorderStroke(0.5.dp, readinessColor.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "${selectedStatus.band.label} • ${selectedStatus.recoveryPercent}%",
                            style = NumericSmallStyle,
                            color = readinessColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InspectorMiniStat(
                        label = "7-DAY SETS",
                        value = "${selectedStatus.weeklyWorkingSets}",
                        valueColor = extras.accent,
                        modifier = Modifier.weight(1f)
                    )
                    InspectorMiniStat(
                        label = "LAST RPE",
                        value = selectedStatus.averageRpe?.let { ProGymAnalytics.formatRpe(it) } ?: "—",
                        valueColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    InspectorMiniStat(
                        label = "BEST PR",
                        value = bestMusclePr?.let { pr ->
                            if (pr.bestWeightKg > 0.0) UnitConverter.formatWeight(pr.bestWeightKg, unitSystem)
                            else "${pr.bestReps} reps"
                        } ?: "—",
                        valueColor = extras.success,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    val extras = KinetiqThemeExtras.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = extras.textMuted
        )
    }
}

@Composable
private fun InspectorMiniStat(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val extras = KinetiqThemeExtras.colors
    Surface(
        modifier = modifier,
        shape = KinetiqSquircleSmall,
        color = extras.cardSurface,
        border = BorderStroke(0.5.dp, extras.subtleBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = extras.textMuted, maxLines = 1)
            Text(value, style = NumericSmallStyle, color = valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

private fun DrawScope.drawMuscleShape(
    path: Path,
    muscle: MuscleGroup,
    colorFor: (MuscleGroup) -> Color,
    selected: MuscleGroup,
    highlightColor: Color,
    outlineColor: Color
) {
    val isSelected = muscle == selected
    drawPath(path = path, color = colorFor(muscle))
    drawPath(
        path = path,
        color = if (isSelected) highlightColor else outlineColor,
        style = Stroke(width = if (isSelected) 2.5.dp.toPx() else 1.dp.toPx())
    )
}

private fun DrawScope.drawHeadAndNeck(headColor: Color, outlineColor: Color) {
    val w = size.width
    val h = size.height
    // Head oval
    drawOval(
        color = headColor,
        topLeft = Offset(w * 0.40f, h * 0.02f),
        size = Size(w * 0.20f, h * 0.115f)
    )
    drawOval(
        color = outlineColor,
        topLeft = Offset(w * 0.40f, h * 0.02f),
        size = Size(w * 0.20f, h * 0.115f),
        style = Stroke(width = 1.dp.toPx())
    )
    // Neck
    drawRoundRect(
        color = headColor,
        topLeft = Offset(w * 0.44f, h * 0.13f),
        size = Size(w * 0.12f, h * 0.055f),
        cornerRadius = CornerRadius(4.dp.toPx())
    )
}

private fun DrawScope.drawFrontAnatomy(
    colorFor: (MuscleGroup) -> Color,
    selected: MuscleGroup,
    highlightColor: Color,
    outlineColor: Color,
    headColor: Color
) {
    val w = size.width
    val h = size.height
    drawHeadAndNeck(headColor, outlineColor)

    fun mirroredPoly(vararg pts: Pair<Float, Float>): Pair<Path, Path> {
        val left = Path().apply {
            pts.forEachIndexed { idx, (x, y) ->
                if (idx == 0) moveTo(w * x, h * y) else lineTo(w * x, h * y)
            }
            close()
        }
        val right = Path().apply {
            pts.forEachIndexed { idx, (x, y) ->
                val mx = 1f - x
                if (idx == 0) moveTo(w * mx, h * y) else lineTo(w * mx, h * y)
            }
            close()
        }
        return left to right
    }

    // Shoulders (Delts)
    val (lDelt, rDelt) = mirroredPoly(
        0.34f to 0.18f, 0.22f to 0.20f, 0.16f to 0.26f, 0.24f to 0.29f, 0.33f to 0.24f
    )
    drawMuscleShape(lDelt, MuscleGroup.SHOULDERS, colorFor, selected, highlightColor, outlineColor)
    drawMuscleShape(rDelt, MuscleGroup.SHOULDERS, colorFor, selected, highlightColor, outlineColor)

    // Chest (Pectorals)
    val (lPec, rPec) = mirroredPoly(
        0.33f to 0.20f, 0.49f to 0.21f, 0.49f to 0.33f, 0.35f to 0.33f, 0.30f to 0.27f
    )
    drawMuscleShape(lPec, MuscleGroup.CHEST, colorFor, selected, highlightColor, outlineColor)
    drawMuscleShape(rPec, MuscleGroup.CHEST, colorFor, selected, highlightColor, outlineColor)

    // Biceps
    val (lBic, rBic) = mirroredPoly(
        0.24f to 0.29f, 0.16f to 0.28f, 0.14f to 0.41f, 0.23f to 0.41f, 0.27f to 0.34f
    )
    drawMuscleShape(lBic, MuscleGroup.BICEPS, colorFor, selected, highlightColor, outlineColor)
    drawMuscleShape(rBic, MuscleGroup.BICEPS, colorFor, selected, highlightColor, outlineColor)

    // Forearms
    val (lFor, rFor) = mirroredPoly(
        0.22f to 0.42f, 0.14f to 0.42f, 0.09f to 0.56f, 0.16f to 0.56f
    )
    drawMuscleShape(lFor, MuscleGroup.FOREARMS, colorFor, selected, highlightColor, outlineColor)
    drawMuscleShape(rFor, MuscleGroup.FOREARMS, colorFor, selected, highlightColor, outlineColor)

    // Core (Abs + Obliques)
    val corePath = Path().apply {
        addRoundRect(
            androidx.compose.ui.geometry.RoundRect(
                rect = Rect(w * 0.36f, h * 0.345f, w * 0.64f, h * 0.515f),
                cornerRadius = CornerRadius(10.dp.toPx())
            )
        )
    }
    drawMuscleShape(corePath, MuscleGroup.CORE, colorFor, selected, highlightColor, outlineColor)
    // Subtle ab divider lines
    drawLine(outlineColor.copy(alpha = 0.45f), Offset(w * 0.50f, h * 0.36f), Offset(w * 0.50f, h * 0.50f), 1.dp.toPx())
    drawLine(outlineColor.copy(alpha = 0.45f), Offset(w * 0.39f, h * 0.41f), Offset(w * 0.61f, h * 0.41f), 1.dp.toPx())
    drawLine(outlineColor.copy(alpha = 0.45f), Offset(w * 0.39f, h * 0.46f), Offset(w * 0.61f, h * 0.46f), 1.dp.toPx())

    // Quadriceps
    val (lQuad, rQuad) = mirroredPoly(
        0.33f to 0.53f, 0.48f to 0.54f, 0.47f to 0.75f, 0.34f to 0.75f, 0.29f to 0.63f
    )
    drawMuscleShape(lQuad, MuscleGroup.QUADRICEPS, colorFor, selected, highlightColor, outlineColor)
    drawMuscleShape(rQuad, MuscleGroup.QUADRICEPS, colorFor, selected, highlightColor, outlineColor)

    // Calves / Lower Legs
    val (lCalf, rCalf) = mirroredPoly(
        0.35f to 0.77f, 0.46f to 0.77f, 0.44f to 0.94f, 0.36f to 0.94f, 0.32f to 0.84f
    )
    drawMuscleShape(lCalf, MuscleGroup.CALVES, colorFor, selected, highlightColor, outlineColor)
    drawMuscleShape(rCalf, MuscleGroup.CALVES, colorFor, selected, highlightColor, outlineColor)
}

private fun DrawScope.drawBackAnatomy(
    colorFor: (MuscleGroup) -> Color,
    selected: MuscleGroup,
    highlightColor: Color,
    outlineColor: Color,
    headColor: Color
) {
    val w = size.width
    val h = size.height
    drawHeadAndNeck(headColor, outlineColor)

    fun mirroredPoly(vararg pts: Pair<Float, Float>): Pair<Path, Path> {
        val left = Path().apply {
            pts.forEachIndexed { idx, (x, y) ->
                if (idx == 0) moveTo(w * x, h * y) else lineTo(w * x, h * y)
            }
            close()
        }
        val right = Path().apply {
            pts.forEachIndexed { idx, (x, y) ->
                val mx = 1f - x
                if (idx == 0) moveTo(w * mx, h * y) else lineTo(w * mx, h * y)
            }
            close()
        }
        return left to right
    }

    // Rear Delts / Shoulders
    val (lDelt, rDelt) = mirroredPoly(
        0.33f to 0.18f, 0.21f to 0.20f, 0.16f to 0.27f, 0.25f to 0.29f, 0.33f to 0.25f
    )
    drawMuscleShape(lDelt, MuscleGroup.SHOULDERS, colorFor, selected, highlightColor, outlineColor)
    drawMuscleShape(rDelt, MuscleGroup.SHOULDERS, colorFor, selected, highlightColor, outlineColor)

    // Upper & Mid Back (Traps + Lats V-taper)
    val backPath = Path().apply {
        moveTo(w * 0.44f, h * 0.16f)
        lineTo(w * 0.56f, h * 0.16f)
        lineTo(w * 0.69f, h * 0.26f)
        lineTo(w * 0.63f, h * 0.48f)
        lineTo(w * 0.37f, h * 0.48f)
        lineTo(w * 0.31f, h * 0.26f)
        close()
    }
    drawMuscleShape(backPath, MuscleGroup.BACK, colorFor, selected, highlightColor, outlineColor)
    drawLine(outlineColor.copy(alpha = 0.45f), Offset(w * 0.50f, h * 0.19f), Offset(w * 0.50f, h * 0.47f), 1.dp.toPx())

    // Triceps
    val (lTri, rTri) = mirroredPoly(
        0.24f to 0.29f, 0.16f to 0.28f, 0.14f to 0.41f, 0.23f to 0.41f, 0.27f to 0.34f
    )
    drawMuscleShape(lTri, MuscleGroup.TRICEPS, colorFor, selected, highlightColor, outlineColor)
    drawMuscleShape(rTri, MuscleGroup.TRICEPS, colorFor, selected, highlightColor, outlineColor)

    // Forearms
    val (lFor, rFor) = mirroredPoly(
        0.22f to 0.42f, 0.14f to 0.42f, 0.09f to 0.56f, 0.16f to 0.56f
    )
    drawMuscleShape(lFor, MuscleGroup.FOREARMS, colorFor, selected, highlightColor, outlineColor)
    drawMuscleShape(rFor, MuscleGroup.FOREARMS, colorFor, selected, highlightColor, outlineColor)

    // Glutes
    val (lGlute, rGlute) = mirroredPoly(
        0.34f to 0.495f, 0.49f to 0.50f, 0.49f to 0.605f, 0.33f to 0.60f, 0.30f to 0.545f
    )
    drawMuscleShape(lGlute, MuscleGroup.GLUTES, colorFor, selected, highlightColor, outlineColor)
    drawMuscleShape(rGlute, MuscleGroup.GLUTES, colorFor, selected, highlightColor, outlineColor)

    // Hamstrings
    val (lHam, rHam) = mirroredPoly(
        0.33f to 0.615f, 0.48f to 0.615f, 0.47f to 0.76f, 0.34f to 0.76f, 0.31f to 0.68f
    )
    drawMuscleShape(lHam, MuscleGroup.HAMSTRINGS, colorFor, selected, highlightColor, outlineColor)
    drawMuscleShape(rHam, MuscleGroup.HAMSTRINGS, colorFor, selected, highlightColor, outlineColor)

    // Calves (Gastrocnemius)
    val (lCalf, rCalf) = mirroredPoly(
        0.35f to 0.775f, 0.46f to 0.775f, 0.44f to 0.94f, 0.36f to 0.94f, 0.32f to 0.84f
    )
    drawMuscleShape(lCalf, MuscleGroup.CALVES, colorFor, selected, highlightColor, outlineColor)
    drawMuscleShape(rCalf, MuscleGroup.CALVES, colorFor, selected, highlightColor, outlineColor)
}
