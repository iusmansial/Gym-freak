package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MuscleGroup
import com.example.data.model.MuscleRecoveryStatus
import com.example.data.model.ProGymAnalytics
import com.example.data.model.RecoveryBand
import com.example.data.model.UnitConverter
import com.example.data.model.UnitSystem
import com.example.ui.theme.KinetiqExtendedColors
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.theme.NumericMediumStyle
import com.example.ui.theme.NumericSmallStyle
import com.example.ui.viewmodel.ExerciseRecord
import kotlin.math.roundToInt

private val SharedFrontAnatomyCache by lazy { AnatomyCanvasCache(BodyViewSide.FRONT) }
private val SharedBackAnatomyCache by lazy { AnatomyCanvasCache(BodyViewSide.BACK) }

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

/**
 * Resolves the heat color for a muscle in Volume (`modeIndex == 0`) or Recovery (`modeIndex == 1`) mode.
 * Returns `null` when the muscle is untrained (0 sets in Volume, or never trained in Recovery)
 * so the sculpted neutral studio tone renders cleanly.
 *
 * Importantly, in Alabaster Light mode where `accent == calories` (Studio Ember), the mid-volume
 * tier (6-11 sets) maps to warm studio amber (`extras.fat`) so all 4 tiers stay visually distinct.
 */
internal fun resolveMuscleHeatColor(
    status: MuscleRecoveryStatus?,
    modeIndex: Int,
    extras: KinetiqExtendedColors
): Color? {
    return if (modeIndex == 0) {
        val sets = status?.weeklyWorkingSets ?: 0
        when {
            sets <= 0 -> null
            sets <= 5 -> extras.success
            sets <= 11 -> if (extras.isDark) extras.accent else extras.fat
            else -> extras.calories
        }
    } else {
        val trained = status?.lastTrainedIso != null
        val pct = (status?.recoveryPercent ?: 100).coerceIn(0, 100)
        when {
            !trained -> null
            pct >= 85 -> extras.success
            pct >= 50 -> extras.fat
            else -> extras.calories
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveMuscleMapCard(
    muscleRecoveryMap: Map<MuscleGroup, MuscleRecoveryStatus>,
    personalRecords: List<ExerciseRecord>,
    unitSystem: UnitSystem,
    modifier: Modifier = Modifier
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    val fontScale = LocalDensity.current.fontScale
    var modeIndex by rememberSaveable { mutableIntStateOf(0) } // 0 = 7-Day Volume, 1 = Recovery
    var selectedMuscleName by rememberSaveable { mutableStateOf(MuscleGroup.CHEST.name) }
    val selectedMuscle = remember(selectedMuscleName) {
        runCatching { MuscleGroup.valueOf(selectedMuscleName) }.getOrDefault(MuscleGroup.CHEST)
    }

    val studioPalette = remember(extras.isDark, extras.accent) {
        AnatomyStudioPalette.forTheme(isDark = extras.isDark, accent = extras.accent)
    }

    // Crisp finite tactile focus bloom whenever user selects a muscle or switches mode.
    // Always settles identically at 1.0f after a short damped spring bloom (1.45f -> 1.0f).
    var selectionRevision by remember { mutableIntStateOf(0) }
    val selectionPulseAnim = remember { Animatable(1f) }
    LaunchedEffect(selectionRevision) {
        if (selectionRevision > 0) {
            selectionPulseAnim.snapTo(1.45f)
            selectionPulseAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }
    val selectionPulse = selectionPulseAnim.value

    // Read selectedMuscleName state directly (not a captured val) so pointerInput callbacks never go stale.
    fun selectMuscle(mg: MuscleGroup) {
        if (selectedMuscleName != mg.name) {
            selectedMuscleName = mg.name
        }
        selectionRevision++
    }

    val chipListState = rememberLazyListState()
    LaunchedEffect(selectedMuscle) {
        val idx = AnatomyChipMuscles.indexOf(selectedMuscle)
        if (idx >= 0) {
            chipListState.animateScrollToItem(index = (idx - 1).coerceAtLeast(0))
        }
    }

    val frontMuscles = remember { AnatomicalBodyModel.musclesOnSide(BodyViewSide.FRONT) }
    val backMuscles = remember { AnatomicalBodyModel.musclesOnSide(BodyViewSide.BACK) }
    val selectedOnFront = selectedMuscle in frontMuscles
    val selectedOnBack = selectedMuscle in backMuscles

    // Keep all 3 header aggregates strictly scoped to the 11 anatomical muscles displayed on the map.
    val totalWeeklySets = remember(muscleRecoveryMap) {
        AnatomyChipMuscles.sumOf { mg -> (muscleRecoveryMap[mg]?.weeklyWorkingSets ?: 0).coerceAtLeast(0) }
    }
    val fatiguedCount = remember(muscleRecoveryMap) {
        AnatomyChipMuscles.count { mg ->
            val st = muscleRecoveryMap[mg]
            st != null && st.lastTrainedIso != null && st.band == RecoveryBand.FATIGUED
        }
    }
    val avgReadiness = remember(muscleRecoveryMap) {
        val relevant = AnatomyChipMuscles.map { mg ->
            (muscleRecoveryMap[mg]?.recoveryPercent ?: 100).coerceIn(0, 100)
        }
        if (relevant.isEmpty()) 100 else relevant.average().roundToInt()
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

    val midVolumeColor = if (extras.isDark) extras.accent else extras.fat
    val neutralSwatchColor = if (extras.isDark) Color(0xFF3C4660) else Color(0xFFD2D1C6)

    KinetiqCard(modifier = modifier.fillMaxWidth()) {
        // 1. Responsive Header + Machined Segmented Mode Toggle (stacks cleanly on narrow/large-font viewports)
        val subtitleText = if (modeIndex == 0) {
            if (totalWeeklySets == 0) "Tap any muscle · 0 sets (7d)"
            else "$totalWeeklySets working sets · Last 7 days"
        } else {
            if (fatiguedCount == 0) "Avg readiness $avgReadiness% · Ready"
            else "$fatiguedCount fatigued · Avg $avgReadiness%"
        }
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val stackHeader = maxWidth < 305.dp || fontScale >= 1.35f
            if (stackHeader) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column {
                        Text(
                            text = "MUSCLE MAP",
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.accent,
                            letterSpacing = 1.1.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.bodySmall,
                            color = extras.textMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    MuscleMapModeToggle(
                        modeIndex = modeIndex,
                        onSelect = { idx ->
                            if (modeIndex != idx) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                modeIndex = idx
                                selectionRevision++
                            }
                        }
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "MUSCLE MAP",
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.accent,
                            letterSpacing = 1.1.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.bodySmall,
                            color = extras.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    MuscleMapModeToggle(
                        modeIndex = modeIndex,
                        onSelect = { idx ->
                            if (modeIndex != idx) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                modeIndex = idx
                                selectionRevision++
                            }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Sculpted Studio Front & Back Anatomical Showcase Stage
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = KinetiqSquircleMedium,
            color = studioPalette.stageBackdropEdge,
            border = BorderStroke(0.75.dp, extras.subtleBorder)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        // Subtle dual studio spotlight glow behind Front & Back bodies
                        val leftCenter = Offset(size.width * 0.26f, size.height * 0.44f)
                        val rightCenter = Offset(size.width * 0.74f, size.height * 0.44f)
                        val radius = size.height * 0.56f
                        if (radius > 0f) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(studioPalette.stageBackdropCenter, Color.Transparent),
                                    center = leftCenter,
                                    radius = radius
                                ),
                                radius = radius,
                                center = leftCenter
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(studioPalette.stageBackdropCenter, Color.Transparent),
                                    center = rightCenter,
                                    radius = radius
                                ),
                                radius = radius,
                                center = rightCenter
                            )
                        }
                    }
                    .padding(horizontal = 10.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // FRONT FIGURE
                    AnatomyStageSide(
                        label = "FRONT",
                        side = BodyViewSide.FRONT,
                        isSelectedOnSide = selectedOnFront,
                        studioPalette = studioPalette,
                        muscleRecoveryMap = muscleRecoveryMap,
                        modeIndex = modeIndex,
                        selectedMuscle = selectedMuscle,
                        selectionPulse = selectionPulse,
                        canvasTestTag = "muscle_map_front_canvas",
                        onTapMuscle = { hit ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectMuscle(hit)
                        },
                        modifier = Modifier.weight(1f)
                    )

                    // Subtle architectural centerline divider
                    Box(
                        modifier = Modifier
                            .width(0.75.dp)
                            .height(210.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        extras.subtleBorder.copy(alpha = if (extras.isDark) 0.16f else 0.14f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    // BACK FIGURE
                    AnatomyStageSide(
                        label = "BACK",
                        side = BodyViewSide.BACK,
                        isSelectedOnSide = selectedOnBack,
                        studioPalette = studioPalette,
                        muscleRecoveryMap = muscleRecoveryMap,
                        modeIndex = modeIndex,
                        selectedMuscle = selectedMuscle,
                        selectionPulse = selectionPulse,
                        canvasTestTag = "muscle_map_back_canvas",
                        onTapMuscle = { hit ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectMuscle(hit)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 3. Crisp High-Contrast Adaptive Color Legend Strip (FlowRow prevents clipping at 1.5x+ fontScale / 320dp)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = KinetiqSquircleSmall,
            color = extras.cardSurfaceElevated.copy(alpha = if (extras.isDark) 0.55f else 0.7f),
            border = BorderStroke(0.5.dp, extras.subtleBorder)
        ) {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (modeIndex == 0) {
                    LegendDot(color = neutralSwatchColor, label = "0 sets", isNeutral = true)
                    LegendDot(color = extras.success, label = "1–5")
                    LegendDot(color = midVolumeColor, label = "6–11")
                    LegendDot(color = extras.calories, label = "12+ sets")
                } else {
                    LegendDot(color = neutralSwatchColor, label = "Untrained", isNeutral = true)
                    LegendDot(color = extras.success, label = "Fresh")
                    LegendDot(color = extras.fat, label = "Recovering")
                    LegendDot(color = extras.calories, label = "Fatigued")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 4. Auto-Scrolling Quick Muscle Selector Chips
        LazyRow(
            state = chipListState,
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            contentPadding = PaddingValues(horizontal = 1.dp)
        ) {
            itemsIndexed(AnatomyChipMuscles, key = { _, mg -> mg.name }) { _, mg ->
                val isSelected = selectedMuscle == mg
                val status = muscleRecoveryMap[mg]
                val sets = (status?.weeklyWorkingSets ?: 0).coerceAtLeast(0)
                val heatColor = resolveMuscleHeatColor(status, modeIndex, extras)

                val chipBg = if (isSelected) extras.accentContainer else extras.cardSurfaceElevated
                val chipBorder = if (isSelected) extras.accent else extras.subtleBorder

                Surface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 38.dp)
                        .clip(KinetiqSquircleSmall)
                        .pressScaleClickable(scaleDown = 0.95f) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectMuscle(mg)
                        }
                        .testTag("muscle_chip_${mg.name.lowercase()}"),
                    shape = KinetiqSquircleSmall,
                    color = chipBg,
                    border = BorderStroke(if (isSelected) 1.dp else 0.5.dp, chipBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (heatColor != null) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(heatColor)
                            )
                        } else {
                            // Crisp hollow ring for untrained muscle (always legible on chip surface)
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = 1.2.dp,
                                        color = if (isSelected) extras.accent.copy(alpha = 0.75f) else extras.textTertiary,
                                        shape = CircleShape
                                    )
                            )
                        }
                        Text(
                            text = mg.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isSelected) extras.accent else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                        if (sets > 0) {
                            Text(
                                text = "${sets}s",
                                style = NumericSmallStyle,
                                color = if (isSelected) extras.accent else extras.textMuted,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 5. Studio Muscle Inspector Card
        SelectedMuscleInspectorCard(
            selectedMuscle = selectedMuscle,
            status = selectedStatus,
            bestPr = bestMusclePr,
            unitSystem = unitSystem,
            modeIndex = modeIndex,
            midVolumeColor = midVolumeColor,
            studioPalette = studioPalette
        )
    }
}

@Composable
private fun MuscleMapModeToggle(
    modeIndex: Int,
    onSelect: (Int) -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    Surface(
        shape = KinetiqSquircleSmall,
        color = extras.cardSurfaceElevated,
        border = BorderStroke(0.5.dp, extras.subtleBorder)
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("Volume", "Recovery").forEachIndexed { idx, label ->
                val active = modeIndex == idx
                val bg by animateColorAsState(
                    targetValue = if (active) extras.accentContainer else Color.Transparent,
                    animationSpec = tween(durationMillis = 160),
                    label = "mode_bg_$label"
                )
                val borderCol by animateColorAsState(
                    targetValue = if (active) extras.accent.copy(alpha = 0.75f) else Color.Transparent,
                    animationSpec = tween(durationMillis = 160),
                    label = "mode_border_$label"
                )
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 34.dp)
                        .clip(KinetiqSquircleSmall)
                        .pressScaleClickable(scaleDown = 0.95f) { onSelect(idx) }
                        .testTag("muscle_map_mode_${label.lowercase()}"),
                    shape = KinetiqSquircleSmall,
                    color = bg,
                    border = if (active) BorderStroke(0.75.dp, borderCol) else null
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) extras.accent else extras.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnatomyStageSide(
    label: String,
    side: BodyViewSide,
    isSelectedOnSide: Boolean,
    studioPalette: AnatomyStudioPalette,
    muscleRecoveryMap: Map<MuscleGroup, MuscleRecoveryStatus>,
    modeIndex: Int,
    selectedMuscle: MuscleGroup,
    selectionPulse: Float,
    canvasTestTag: String,
    onTapMuscle: (MuscleGroup) -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = KinetiqThemeExtras.colors
    val pathCache = if (side == BodyViewSide.FRONT) SharedFrontAnatomyCache else SharedBackAnatomyCache
    val currentOnTapMuscle by rememberUpdatedState(onTapMuscle)

    // Pre-rasterize the sculpted Bezier figure into a pixel-exact ImageBitmap so scrolling
    // blits a single GPU texture instead of re-tessellating 40+ clipped Bezier paths per frame.
    val bitmapHolder = remember(side) {
        object {
            var bitmap: ImageBitmap? = null
            var width: Int = 0
            var height: Int = 0
            var key: Any? = null
        }
    }
    val drawScope = remember(side) { CanvasDrawScope() }
    val effectivePulse = if (isSelectedOnSide) selectionPulse else 1f
    val renderKey = remember(studioPalette, muscleRecoveryMap, modeIndex, selectedMuscle, effectivePulse, extras.isDark) {
        listOf(studioPalette, muscleRecoveryMap, modeIndex, selectedMuscle, effectivePulse, extras.isDark)
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Architectural View Pill with Live Active Indicator
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(
                    if (isSelectedOnSide) extras.accentContainer.copy(alpha = 0.7f)
                    else Color.Transparent
                )
                .padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (isSelectedOnSide) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(extras.accent)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 1.0.sp,
                fontWeight = if (isSelectedOnSide) FontWeight.SemiBold else FontWeight.Medium,
                color = if (isSelectedOnSide) extras.accent else extras.textMuted,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(AnatomicalBodyModel.FIGURE_ASPECT_RATIO)
                .testTag(canvasTestTag)
                .semantics {
                    contentDescription = "$label anatomical muscle diagram, ${selectedMuscle.label} selected"
                }
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(side) {
                        detectTapGestures { offset ->
                            if (size.width > 0 && size.height > 0) {
                                val nx = offset.x / size.width
                                val ny = offset.y / size.height
                                AnatomicalBodyModel.hitTest(side, nx, ny)?.let { hit ->
                                    currentOnTapMuscle(hit)
                                }
                            }
                        }
                    }
            ) {
                val w = size.width.roundToInt().coerceAtLeast(1)
                val h = size.height.roundToInt().coerceAtLeast(1)
                val needsRedraw = bitmapHolder.bitmap == null ||
                    bitmapHolder.width != w ||
                    bitmapHolder.height != h ||
                    bitmapHolder.key != renderKey
                if (needsRedraw) {
                    val bmp = if (bitmapHolder.bitmap != null && bitmapHolder.width == w && bitmapHolder.height == h) {
                        bitmapHolder.bitmap!!
                    } else {
                        ImageBitmap(w, h, ImageBitmapConfig.Argb8888)
                    }
                    val canvas = ComposeCanvas(bmp)
                    drawScope.draw(
                        density = this,
                        layoutDirection = LayoutDirection.Ltr,
                        canvas = canvas,
                        size = Size(w.toFloat(), h.toFloat())
                    ) {
                        drawRect(color = Color.Transparent, blendMode = BlendMode.Clear)
                        drawSculptedAnatomyFigure(
                            cache = pathCache,
                            palette = studioPalette,
                            heatColorFor = { mg -> resolveMuscleHeatColor(muscleRecoveryMap[mg], modeIndex, extras) },
                            selectedMuscle = selectedMuscle,
                            selectionPulse = effectivePulse
                        )
                    }
                    bitmapHolder.bitmap = bmp
                    bitmapHolder.width = w
                    bitmapHolder.height = h
                    bitmapHolder.key = renderKey
                }
                bitmapHolder.bitmap?.let { bmp ->
                    drawImage(image = bmp, dstSize = IntSize(w, h))
                }
            }
        }
    }
}

@Composable
private fun SelectedMuscleInspectorCard(
    selectedMuscle: MuscleGroup,
    status: MuscleRecoveryStatus,
    bestPr: ExerciseRecord?,
    unitSystem: UnitSystem,
    modeIndex: Int,
    midVolumeColor: Color,
    studioPalette: AnatomyStudioPalette
) {
    val extras = KinetiqThemeExtras.colors
    val fontScale = LocalDensity.current.fontScale
    val safeSets = status.weeklyWorkingSets.coerceAtLeast(0)
    val safeRecoveryPct = status.recoveryPercent.coerceIn(0, 100)
    val safeHoursSince = status.hoursSinceTrained?.coerceAtLeast(0)

    val readinessColor = when {
        status.lastTrainedIso == null -> extras.success
        status.band == RecoveryBand.FRESH -> extras.success
        status.band == RecoveryBand.RECOVERING -> extras.fat
        else -> extras.calories
    }

    val weeklyTargetSets = 12
    val volumeRatio = (safeSets.toFloat() / weeklyTargetSets.toFloat()).coerceIn(0f, 1f)
    val recoveryRatio = (safeRecoveryPct / 100f).coerceIn(0f, 1f)
    val barTargetProgress = if (modeIndex == 0) volumeRatio else recoveryRatio
    val animatedBarProgress by animateFloatAsState(
        targetValue = barTargetProgress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "inspector_bar_progress"
    )
    val barColor = if (modeIndex == 0) {
        when {
            safeSets <= 0 -> extras.textTertiary
            safeSets <= 5 -> extras.success
            safeSets <= 11 -> midVolumeColor
            else -> extras.calories
        }
    } else {
        readinessColor
    }
    val liveHighlightColor = resolveMuscleHeatColor(status, modeIndex, extras) ?: extras.accent
    val volumeZoneCue = when {
        safeSets <= 0 -> "Target 8–12 sets/wk"
        safeSets <= 5 -> "Building weekly volume"
        safeSets <= 11 -> "Optimal hypertrophy zone"
        else -> "High weekly load"
    }
    val trainedSubtitle = if (status.lastTrainedIso != null) {
        val hrs = safeHoursSince ?: 0
        val timeAgo = if (hrs < 24) "${hrs}h ago" else "${hrs / 24}d ago"
        "Trained $timeAgo"
    } else {
        "Ready to train"
    }
    val formattedPr = bestPr?.let { pr ->
        when {
            pr.bestWeightKg > 0.0 -> UnitConverter.formatWeight(pr.bestWeightKg, unitSystem)
            pr.bestReps > 0 -> "${pr.bestReps} reps"
            else -> null
        }
    } ?: "—"

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("muscle_map_inspector"),
        shape = KinetiqSquircleMedium,
        color = extras.cardSurfaceElevated,
        border = BorderStroke(
            width = 0.75.dp,
            color = if (status.lastTrainedIso != null) readinessColor.copy(alpha = 0.28f) else extras.subtleBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Identity & Readiness Badge (responsive wrap on narrow screens / large font scales)
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val stackBadge = maxWidth < 285.dp || fontScale >= 1.35f
                if (stackBadge) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AnatomicalMuscleMiniBadge(
                                muscleGroup = selectedMuscle,
                                highlightColor = liveHighlightColor,
                                palette = studioPalette,
                                size = 42.dp,
                                cornerRadius = 11.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedMuscle.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = trainedSubtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extras.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        ReadinessStatusPill(
                            label = "${status.band.label} • $safeRecoveryPct%",
                            color = readinessColor
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            AnatomicalMuscleMiniBadge(
                                muscleGroup = selectedMuscle,
                                highlightColor = liveHighlightColor,
                                palette = studioPalette,
                                size = 42.dp,
                                cornerRadius = 11.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedMuscle.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = trainedSubtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extras.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        ReadinessStatusPill(
                            label = "${status.band.label} • $safeRecoveryPct%",
                            color = readinessColor
                        )
                    }
                }
            }

            // Sleek Mode-Aware Progress Bar (Weekly Volume Target OR Recovery Readiness)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (modeIndex == 0) volumeZoneCue else "Recovery Readiness",
                        style = MaterialTheme.typography.labelSmall,
                        color = extras.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (modeIndex == 0) "$safeSets/$weeklyTargetSets sets" else "$safeRecoveryPct%",
                        style = NumericSmallStyle,
                        color = if (modeIndex == 0) {
                            if (safeSets > 0) barColor else extras.textMuted
                        } else {
                            readinessColor
                        },
                        maxLines = 1
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(extras.cardSurface)
                ) {
                    if (animatedBarProgress > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedBarProgress)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(barColor.copy(alpha = 0.78f), barColor)
                                    )
                                )
                        )
                    }
                }
            }

            // Unified 3-Column Architectural Metric Strip (switches to clean stacked rows at narrow + 1.35x+ fontScale so values never truncate)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = KinetiqSquircleSmall,
                color = extras.cardSurface,
                border = BorderStroke(0.5.dp, extras.subtleBorder)
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val stackMetrics = maxWidth < 285.dp && fontScale >= 1.35f
                    val setsColor = if (safeSets > 0) extras.accent else MaterialTheme.colorScheme.onSurface
                    val rpeValue = status.averageRpe?.let { ProGymAnalytics.formatRpe(it) } ?: "—"
                    val prColor = if (formattedPr != "—") extras.success else MaterialTheme.colorScheme.onSurface

                    if (stackMetrics) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            InspectorMetricStackedRow("7-DAY SETS", "$safeSets", setsColor)
                            MetricHorizontalDivider()
                            InspectorMetricStackedRow("LAST RPE", rpeValue, MaterialTheme.colorScheme.onSurface)
                            MetricHorizontalDivider()
                            InspectorMetricStackedRow("BEST PR", formattedPr, prColor)
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            InspectorMetricCell(
                                label = "7-DAY SETS",
                                value = "$safeSets",
                                valueColor = setsColor,
                                modifier = Modifier.weight(1f)
                            )
                            MetricVerticalDivider()
                            InspectorMetricCell(
                                label = "LAST RPE",
                                value = rpeValue,
                                valueColor = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            MetricVerticalDivider()
                            InspectorMetricCell(
                                label = "BEST PR",
                                value = formattedPr,
                                valueColor = prColor,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadinessStatusPill(
    label: String,
    color: Color
) {
    Surface(
        shape = CircleShape,
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(0.75.dp, color.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = label,
                style = NumericSmallStyle,
                fontWeight = FontWeight.SemiBold,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MetricVerticalDivider() {
    val extras = KinetiqThemeExtras.colors
    Box(
        modifier = Modifier
            .width(0.75.dp)
            .height(28.dp)
            .background(extras.subtleBorder)
    )
}

@Composable
private fun MetricHorizontalDivider() {
    val extras = KinetiqThemeExtras.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(0.75.dp)
            .background(extras.subtleBorder)
    )
}

@Composable
private fun InspectorMetricStackedRow(
    label: String,
    value: String,
    valueColor: Color
) {
    val extras = KinetiqThemeExtras.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            letterSpacing = 0.4.sp,
            color = extras.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = NumericMediumStyle,
            color = valueColor,
            maxLines = 1
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String, isNeutral: Boolean = false) {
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
                .border(
                    width = if (isNeutral) 0.85.dp else 0.dp,
                    color = if (isNeutral) extras.textTertiary else Color.Transparent,
                    shape = CircleShape
                )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = extras.textMuted,
            maxLines = 1
        )
    }
}

@Composable
private fun InspectorMetricCell(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val extras = KinetiqThemeExtras.colors
    Column(
        modifier = modifier.padding(horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            letterSpacing = 0.4.sp,
            color = extras.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = NumericMediumStyle,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
