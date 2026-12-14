package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CoachingGuide
import com.example.data.local.ExerciseEntity
import com.example.data.local.ExerciseMotionType
import com.example.data.model.Equipment
import com.example.data.model.MuscleGroup
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.theme.NumericSmallStyle
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ExerciseDemoPlayerCard(
    exercise: ExerciseEntity,
    guide: CoachingGuide,
    onActiveStepChange: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val extras = KinetiqThemeExtras.colors
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val motionType = guide.motionType
    val equipment = exercise.equipmentEnum()

    var isPlaying by remember(exercise.id, exercise.name) { mutableStateOf(true) }
    var slowMo by remember(exercise.id, exercise.name) { mutableStateOf(false) }
    var cycleProgress by remember(exercise.id, exercise.name) { mutableFloatStateOf(0.05f) }
    var selectedStepIndex by remember(exercise.id, exercise.name) { mutableIntStateOf(-1) }
    var seekRequestId by remember(exercise.id, exercise.name) { mutableIntStateOf(0) }
    var seekTargetProgress by remember(exercise.id, exercise.name) { mutableFloatStateOf(0.05f) }
    var clipFailed by remember(exercise.id, exercise.name, extras.isDark) { mutableStateOf(false) }

    val resolvedClip = remember(motionType, extras.isDark, clipFailed) {
        if (clipFailed) null else ExerciseClipRegistry.resolve(context, motionType, extras.isDark)
    }
    val usesHardwareVideoTimeline = resolvedClip?.format == ExerciseClipFormat.MP4_VIDEO

    LaunchedEffect(exercise.id, exercise.name, isPlaying, slowMo, usesHardwareVideoTimeline) {
        if (!isPlaying || usesHardwareVideoTimeline) return@LaunchedEffect
        var lastNanos = 0L
        val cycleDurationSec = if (slowMo) 5.4f else 2.8f
        while (isActive) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dtSec = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.08f)
                    cycleProgress = (cycleProgress + dtSec / cycleDurationSec) % 1f
                }
                lastNanos = frameNanos
            }
        }
    }

    // Only update active step when user explicitly selects a phase pill (no automatic switching during playback)
    LaunchedEffect(selectedStepIndex) {
        onActiveStepChange(selectedStepIndex)
    }

    val phaseStatusText = remember(selectedStepIndex, isPlaying, cycleProgress, motionType) {
        when {
            selectedStepIndex >= 0 -> resolvePhaseStatusLabel(motionType, cycleProgress)
            isPlaying -> "LIVE DEMO"
            else -> "PAUSED"
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("exercise_demo_player"),
        shape = KinetiqSquircleLarge,
        color = extras.cardSurfaceElevated,
        border = BorderStroke(0.75.dp, extras.subtleBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Controls Row: Live Phase Pill + Tempo + Speed & Play/Pause
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = extras.accentContainer,
                        border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isPlaying) extras.accent else extras.fat)
                            )
                            Text(
                                text = phaseStatusText,
                                style = MaterialTheme.typography.labelSmall,
                                color = extras.accent,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Text(
                        text = guide.tempoLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = extras.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 2.dp)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .clip(KinetiqSquircleSmall)
                            .pressScaleClickable(scaleDown = 0.94f) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                slowMo = !slowMo
                            }
                            .testTag("demo_speed_btn"),
                        shape = KinetiqSquircleSmall,
                        color = if (slowMo) extras.accentContainer else extras.cardSurface,
                        border = BorderStroke(
                            0.5.dp,
                            if (slowMo) extras.accent.copy(alpha = 0.55f) else extras.subtleBorder
                        )
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (slowMo) "0.5×" else "1×",
                                style = NumericSmallStyle,
                                color = if (slowMo) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .pressScaleClickable(scaleDown = 0.92f) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val nextPlaying = !isPlaying
                                isPlaying = nextPlaying
                                if (nextPlaying) {
                                    selectedStepIndex = -1
                                }
                            }
                            .testTag("demo_play_pause_btn"),
                        shape = CircleShape,
                        color = extras.accent,
                        contentColor = extras.onAccent
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pause animation" else "Play animation",
                                tint = extras.onAccent,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }

            // Animated Form Stage (Priority: 1. Hardware Looping MP4 -> 2. Animated WebP -> 3. Studio Keyframes -> 4. Matching Slate Vector)
            val illustratedFrames = remember(motionType) { illustratedFramesFor(motionType) }
            val coralAccent = anatomicalCoralHighlight(extras.isDark)
            val lightCardInDarkMode =
                resolvedClip?.format == ExerciseClipFormat.MP4_VIDEO && !resolvedClip.isDarkVariant && extras.isDark
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(248.dp),
                shape = KinetiqSquircleMedium,
                color = if (lightCardInDarkMode) Color.White else extras.cardSurface,
                border = BorderStroke(0.5.dp, extras.subtleBorder)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    when {
                        resolvedClip != null && resolvedClip.format == ExerciseClipFormat.MP4_VIDEO -> {
                            ExerciseVideoClipStage(
                                clip = resolvedClip,
                                fallbackFrames = illustratedFrames,
                                exerciseName = exercise.name,
                                isPlaying = isPlaying,
                                slowMo = slowMo,
                                seekRequestId = seekRequestId,
                                seekTargetProgress = seekTargetProgress,
                                cycleProgress = cycleProgress,
                                isDark = extras.isDark,
                                accentColor = extras.accent,
                                onPlaybackProgress = { p -> cycleProgress = p },
                                onPlaybackError = { clipFailed = true },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        resolvedClip != null && resolvedClip.format == ExerciseClipFormat.ANIMATED_WEBP -> {
                            ExerciseAnimatedWebpStage(
                                clip = resolvedClip,
                                exerciseName = exercise.name,
                                isPlaying = isPlaying,
                                isDark = extras.isDark,
                                accentColor = extras.accent,
                                cycleProgress = cycleProgress,
                                onPlaybackError = { clipFailed = true },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        illustratedFrames != null -> {
                            IllustratedExerciseStage(
                                frames = illustratedFrames,
                                exerciseName = exercise.name,
                                cycleProgress = cycleProgress,
                                isDark = extras.isDark,
                                coralAccent = coralAccent,
                                accentColor = extras.accent,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        else -> {
                            ExerciseMotionCanvas(
                                motionType = motionType,
                                targetMuscle = exercise.muscleEnum(),
                                equipment = equipment,
                                cycleProgress = cycleProgress,
                                isDark = extras.isDark,
                                accentColor = coralAccent,
                                secondaryAccent = coralAccent.copy(alpha = 0.65f),
                                propColor = extras.textMuted,
                                gridColor = extras.subtleBorder,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    // Compact Target Muscle Indicator Badge (matches soft coral muscle highlight on character)
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp),
                        shape = CircleShape,
                        color = if (lightCardInDarkMode) {
                            Color(0xFF141821).copy(alpha = 0.86f)
                        } else {
                            extras.cardSurfaceElevated.copy(alpha = 0.90f)
                        },
                        border = BorderStroke(0.5.dp, coralAccent.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(coralAccent)
                            )
                            Text(
                                text = exercise.muscleEnum().label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = if (lightCardInDarkMode) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Interactive 3-Phase Step Pills (manual tap only — never auto-switches while playing)
            val keyframes = remember(motionType) { keyframeTimesFor(motionType) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                guide.phaseLabels.take(3).forEachIndexed { idx, label ->
                    val isActive = idx == selectedStepIndex
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .heightIn(min = 42.dp)
                            .clip(KinetiqSquircleSmall)
                            .pressScaleClickable(scaleDown = 0.96f) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isPlaying = false
                                selectedStepIndex = idx
                                val target = when (idx) {
                                    0 -> keyframes.first
                                    1 -> keyframes.second
                                    else -> keyframes.third
                                }
                                cycleProgress = target
                                seekTargetProgress = target
                                seekRequestId += 1
                            }
                            .testTag("demo_phase_pill_$idx"),
                        shape = KinetiqSquircleSmall,
                        color = if (isActive) extras.accentContainer else extras.cardSurface,
                        border = BorderStroke(
                            if (isActive) 1.dp else 0.5.dp,
                            if (isActive) extras.accent.copy(alpha = 0.7f) else extras.subtleBorder
                        )
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${idx + 1}. $label",
                                style = MaterialTheme.typography.labelSmall,
                                lineHeight = 14.sp,
                                textAlign = TextAlign.Center,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                color = if (isActive) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun isPullOrPeakFirst(motionType: ExerciseMotionType): Boolean = when (motionType) {
    ExerciseMotionType.PULL_UP,
    ExerciseMotionType.LAT_PULLDOWN,
    ExerciseMotionType.BENT_OVER_ROW,
    ExerciseMotionType.SEATED_ROW,
    ExerciseMotionType.LATERAL_RAISE,
    ExerciseMotionType.BICEP_CURL,
    ExerciseMotionType.TRICEPS_EXTENSION,
    ExerciseMotionType.CHEST_FLY,
    ExerciseMotionType.HIP_THRUST,
    ExerciseMotionType.CALF_RAISE,
    ExerciseMotionType.LEG_CURL,
    ExerciseMotionType.CORE_CRUNCH -> true
    else -> false
}

private fun keyframeTimesFor(motionType: ExerciseMotionType): Triple<Float, Float, Float> {
    return when {
        motionType == ExerciseMotionType.PLANK_HOLD -> Triple(0.05f, 0.45f, 0.80f)
        motionType == ExerciseMotionType.CARDIO_STRIDE -> Triple(0.05f, 0.35f, 0.72f)
        motionType == ExerciseMotionType.FULL_BODY_EXPLOSIVE -> Triple(0.06f, 0.45f, 0.82f)
        isPullOrPeakFirst(motionType) -> Triple(0.06f, 0.36f, 0.56f)
        else -> Triple(0.06f, 0.56f, 0.82f)
    }
}

@Composable
private fun IllustratedExerciseStage(
    frames: IllustratedExerciseFrames,
    exerciseName: String,
    cycleProgress: Float,
    isDark: Boolean,
    coralAccent: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val repFactor = computeRepFactor(cycleProgress)
    val blend = smoothstep(0.08f, 0.92f, repFactor)
    // Optical over-blend keeps the character torso/bench ~99% solid during transition instead of fading hollow
    val zeroAlpha = 1f - smoothstep(0.42f, 1f, blend)
    val oneAlpha = smoothstep(0f, 0.82f, blend)
    val contractionPulse = if (frames.peakIsAtOne) blend else (1f - blend)
    val breathScale = 1f + 0.014f * contractionPulse

    Box(
        modifier = modifier.testTag("illustrated_exercise_stage"),
        contentAlignment = Alignment.Center
    ) {
        // Studio ambient radial spotlight + subtle ground contact shadow
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 1f || h <= 1f) return@Canvas
            val spotCenter = Offset(w * 0.5f, h * 0.46f)
            val spotlightColor = if (isDark) Color(0xFF283040) else Color(0xFFECECE6)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        spotlightColor.copy(alpha = if (isDark) 0.72f else 0.50f),
                        Color.Transparent
                    ),
                    center = spotCenter,
                    radius = w * 0.58f
                ),
                radius = w * 0.58f,
                center = spotCenter
            )
            // Soft coral-red muscle energy aura gently breathing with peak contraction
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        coralAccent.copy(alpha = (0.05f + 0.09f * contractionPulse) * if (isDark) 1.15f else 0.85f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.44f),
                    radius = w * 0.36f
                ),
                radius = w * 0.36f,
                center = Offset(w * 0.5f, h * 0.44f)
            )
            // Soft studio floor contact shadow
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = if (isDark) 0.45f else 0.13f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.89f),
                    radius = w * 0.34f
                ),
                topLeft = Offset(w * 0.18f, h * 0.84f),
                size = Size(w * 0.64f, h * 0.10f)
            )
        }

        // Start / Zero Pose Frame
        Image(
            painter = painterResource(id = frames.poseAtZeroRes),
            contentDescription = "$exerciseName start posture",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .graphicsLayer {
                    alpha = zeroAlpha
                    scaleX = breathScale
                    scaleY = breathScale
                }
        )

        // Peak / One Pose Frame
        Image(
            painter = painterResource(id = frames.poseAtOneRes),
            contentDescription = "$exerciseName peak posture",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .graphicsLayer {
                    alpha = oneAlpha
                    scaleX = breathScale
                    scaleY = breathScale
                }
        )

        // Subtle live rep-cycle progress track along the bottom edge of the stage
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(2.5.dp)
                .background(if (isDark) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.05f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(cycleProgress.coerceIn(0.02f, 1f))
                    .height(2.5.dp)
                    .background(accentColor.copy(alpha = 0.72f))
            )
        }
    }
}

private fun resolvePhaseStatusLabel(motionType: ExerciseMotionType, t: Float): String {
    if (motionType == ExerciseMotionType.PLANK_HOLD) {
        return when {
            t < 0.5f -> "HOLD • BRACE CORE"
            else -> "STEADY BREATHING"
        }
    }
    if (motionType == ExerciseMotionType.CARDIO_STRIDE) {
        return "RHYTHMIC CADENCE"
    }
    if (motionType == ExerciseMotionType.FULL_BODY_EXPLOSIVE) {
        return when {
            t < 0.12f -> "SETUP • RACK"
            t < 0.50f -> "LOAD • SQUAT"
            t < 0.85f -> "DRIVE • OVERHEAD"
            else -> "CONTROL RETURN"
        }
    }
    if (isPullOrPeakFirst(motionType)) {
        val activeVerb = when (motionType) {
            ExerciseMotionType.TRICEPS_EXTENSION -> "EXTEND • LOCKOUT"
            ExerciseMotionType.CHEST_FLY,
            ExerciseMotionType.LATERAL_RAISE,
            ExerciseMotionType.HIP_THRUST,
            ExerciseMotionType.CALF_RAISE,
            ExerciseMotionType.CORE_CRUNCH -> "DRIVE • SQUEEZE"
            else -> "PULL • CONTRACT"
        }
        return when {
            t < 0.14f -> "SETUP • STRETCH"
            t < 0.50f -> activeVerb
            t < 0.62f -> "PEAK SQUEEZE"
            else -> "CONTROL RETURN"
        }
    }
    return when {
        t < 0.14f -> "SETUP • BRACE"
        t < 0.50f -> "LOWER • CONTROL"
        t < 0.62f -> "PAUSE • STRETCH"
        t < 0.93f -> "DRIVE • PRESS"
        else -> "LOCKOUT"
    }
}

private fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
    val t = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

/**
 * Maps cycleProgress [0, 1) into repFactor [0, 1] with smooth dwell at start (0) and peak/bottom (1).
 */
private fun computeRepFactor(t: Float): Float {
    return when {
        t < 0.14f -> 0f
        t < 0.50f -> smoothstep(0.14f, 0.50f, t)
        t < 0.62f -> 1f
        t < 0.92f -> 1f - smoothstep(0.62f, 0.92f, t)
        else -> 0f
    }
}

@Composable
private fun ExerciseMotionCanvas(
    motionType: ExerciseMotionType,
    targetMuscle: MuscleGroup,
    equipment: Equipment,
    cycleProgress: Float,
    isDark: Boolean,
    accentColor: Color,
    secondaryAccent: Color,
    propColor: Color,
    gridColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas
        val rep = computeRepFactor(cycleProgress)
        val palette = ToonBodyPalette.from(
            isDark = isDark,
            accentColor = accentColor,
            secondaryAccent = secondaryAccent,
            propColor = propColor
        )
        val highlights = resolveHighlightZones(motionType, targetMuscle)

        fun pt(nx: Float, ny: Float) = Offset(w * nx, h * ny)
        fun lerpPt(a: Offset, b: Offset, t: Float) = Offset(
            x = a.x + (b.x - a.x) * t,
            y = a.y + (b.y - a.y) * t
        )

        // Dynamic muscular highlight intensity (1 for peak-first/contraction exercises, tracks rep cleanly)
        val flexIntensity = if (motionType == ExerciseMotionType.PLANK_HOLD) {
            0.55f + 0.45f * (0.5f - 0.5f * cos(cycleProgress * 2f * PI.toFloat()))
        } else if (motionType == ExerciseMotionType.CARDIO_STRIDE) {
            0.5f + 0.5f * abs(sin(cycleProgress * 2f * PI.toFloat()))
        } else {
            rep
        }

        val floorY = 0.84f
        val floorPx = h * floorY

        // Subtle studio backdrop glow & gym mat floor line
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accentColor.copy(alpha = if (isDark) 0.11f else 0.08f), Color.Transparent),
                center = pt(0.5f, 0.48f),
                radius = w * 0.45f
            ),
            radius = w * 0.45f,
            center = pt(0.5f, 0.48f)
        )
        drawLine(
            color = gridColor.copy(alpha = 0.70f),
            start = pt(0.08f, floorY),
            end = pt(0.92f, floorY),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )

        val propStroke = 3.5.dp.toPx()

        fun drawMotionGuide(from: Offset, to: Offset) {
            drawLine(
                color = accentColor.copy(alpha = 0.45f),
                start = from,
                end = to,
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
            )
        }

        val quadInt = highlights.intensityFor(HighlightMuscleZone.QUADS, flexIntensity)
        val hamInt = highlights.intensityFor(HighlightMuscleZone.HAMSTRINGS, flexIntensity)
        val calfInt = highlights.intensityFor(HighlightMuscleZone.CALVES, flexIntensity)
        val bicepInt = highlights.intensityFor(HighlightMuscleZone.BICEPS, flexIntensity)
        val tricepInt = highlights.intensityFor(HighlightMuscleZone.TRICEPS, flexIntensity)
        val shoulderInt = highlights.intensityFor(HighlightMuscleZone.SHOULDERS, flexIntensity)
        val thighInt = maxOf(quadInt, hamInt)
        val thighBulgeSide = if (hamInt > quadInt) -1f else 1f
        val armUpperInt = maxOf(bicepInt, tricepInt)
        val armBulgeSide = if (tricepInt > bicepInt) -1f else 1f

        when (motionType) {
            ExerciseMotionType.BENCH_PRESS -> {
                drawFloorShadow(w * 0.50f, floorPx, w * 0.54f, palette.propShadow)
                drawGymBenchProp(0.24f, 0.72f, 0.64f, floorY, palette)

                val head = pt(0.26f, 0.54f)
                val shoulder = pt(0.37f, 0.58f)
                val hip = pt(0.62f, 0.58f)
                val knee = pt(0.75f, 0.62f)
                val foot = pt(0.78f, 0.82f)
                val handTop = pt(0.39f, 0.22f)
                val handBot = pt(0.39f, 0.50f)
                val hand = lerpPt(handTop, handBot, rep)
                val elbow = lerpPt(pt(0.39f, 0.39f), pt(0.33f, 0.66f), rep)

                drawMotionGuide(handTop, handBot)
                drawToonSideTorso(shoulder, hip, facingRight = true, palette = palette, highlights = highlights, repIntensity = flexIntensity)
                drawToonHead(head, palette = palette, facingRight = true, neckAnchor = shoulder)
                drawSculptedLimb(hip, knee, 13f, 15.5f, 10.5f, palette, isShortsUpper = true, muscleHighlightIntensity = thighInt)
                drawSculptedLimb(knee, foot, 9.5f, 11f, 6.5f, palette, bulgeSideSign = -1f, muscleHighlightIntensity = calfInt)
                drawGymSneaker(foot, facingRight = true, palette = palette)

                drawShoulderDeltCap(shoulder, 7.5f, palette, shoulderInt)
                drawSculptedLimb(shoulder, elbow, 9.5f, 11.5f, 7.5f, palette, bulgeSideSign = armBulgeSide, muscleHighlightIntensity = armUpperInt)
                drawSculptedLimb(elbow, hand, 7.5f, 8.5f, 6f, palette)
                drawGrippingFist(hand, palette)
                if (equipment == Equipment.DUMBBELL) drawHexDumbbell(hand, palette) else drawOlympicBarbell(hand, palette)
            }

            ExerciseMotionType.INCLINE_PRESS -> {
                drawFloorShadow(w * 0.50f, floorPx, w * 0.52f, palette.propShadow)
                // Padded incline bench
                drawLine(palette.outline, pt(0.35f, 0.48f), pt(0.35f, floorY), strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
                drawLine(palette.propMetal, pt(0.35f, 0.48f), pt(0.35f, floorY), strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
                drawLine(palette.outline, pt(0.66f, 0.66f), pt(0.66f, floorY), strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
                drawLine(palette.propMetal, pt(0.66f, 0.66f), pt(0.66f, floorY), strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
                drawLine(palette.outline, pt(0.26f, 0.39f), pt(0.56f, 0.66f), strokeWidth = 11.dp.toPx(), cap = StrokeCap.Round)
                drawLine(palette.propPad, pt(0.26f, 0.39f), pt(0.56f, 0.66f), strokeWidth = 7.5.dp.toPx(), cap = StrokeCap.Round)
                drawLine(palette.outline, pt(0.56f, 0.66f), pt(0.72f, 0.66f), strokeWidth = 11.dp.toPx(), cap = StrokeCap.Round)
                drawLine(palette.propPad, pt(0.56f, 0.66f), pt(0.72f, 0.66f), strokeWidth = 7.5.dp.toPx(), cap = StrokeCap.Round)

                val head = pt(0.30f, 0.33f)
                val shoulder = pt(0.38f, 0.42f)
                val hip = pt(0.57f, 0.61f)
                val knee = pt(0.71f, 0.65f)
                val foot = pt(0.75f, 0.82f)
                val handTop = pt(0.41f, 0.14f)
                val handBot = pt(0.41f, 0.36f)
                val hand = lerpPt(handTop, handBot, rep)
                val elbow = lerpPt(pt(0.40f, 0.27f), pt(0.32f, 0.49f), rep)

                drawMotionGuide(handTop, handBot)
                drawToonSideTorso(shoulder, hip, facingRight = true, palette = palette, highlights = highlights, repIntensity = flexIntensity)
                drawToonHead(head, palette = palette, facingRight = true, neckAnchor = shoulder)
                drawSculptedLimb(hip, knee, 13f, 15.5f, 10.5f, palette, isShortsUpper = true, muscleHighlightIntensity = thighInt)
                drawSculptedLimb(knee, foot, 9.5f, 11f, 6.5f, palette, bulgeSideSign = -1f, muscleHighlightIntensity = calfInt)
                drawGymSneaker(foot, facingRight = true, palette = palette)

                drawShoulderDeltCap(shoulder, 7.5f, palette, shoulderInt)
                drawSculptedLimb(shoulder, elbow, 9.5f, 11.5f, 7.5f, palette, bulgeSideSign = armBulgeSide, muscleHighlightIntensity = armUpperInt)
                drawSculptedLimb(elbow, hand, 7.5f, 8.5f, 6f, palette)
                drawGrippingFist(hand, palette)
                if (equipment == Equipment.DUMBBELL) drawHexDumbbell(hand, palette) else drawOlympicBarbell(hand, palette)
            }

            ExerciseMotionType.PUSH_UP -> {
                drawFloorShadow(w * 0.48f, floorPx, w * 0.56f, palette.propShadow)
                val ankle = pt(0.21f, 0.80f)
                val hand = pt(0.70f, 0.80f)
                val hipTop = pt(0.45f, 0.57f)
                val hipBot = pt(0.46f, 0.72f)
                val shoulderTop = pt(0.66f, 0.44f)
                val shoulderBot = pt(0.68f, 0.69f)
                val hip = lerpPt(hipTop, hipBot, rep)
                val shoulder = lerpPt(shoulderTop, shoulderBot, rep)
                val head = Offset(shoulder.x + 0.08f * w, shoulder.y - 0.06f * h)
                val elbow = lerpPt(pt(0.67f, 0.62f), pt(0.58f, 0.70f), rep)
                val knee = lerpPt(ankle, hip, 0.52f)

                drawMotionGuide(shoulderTop, shoulderBot)
                drawGymSneaker(ankle, facingRight = true, palette = palette)
                drawSculptedLimb(knee, ankle, 9f, 10.5f, 6.5f, palette, bulgeSideSign = -1f)
                drawSculptedLimb(hip, knee, 12.5f, 15f, 10f, palette, isShortsUpper = true)
                drawToonSideTorso(shoulder, hip, facingRight = true, palette = palette, highlights = highlights, repIntensity = flexIntensity)
                drawToonHead(head, palette = palette, facingRight = true, neckAnchor = shoulder)

                drawShoulderDeltCap(shoulder, 7.5f, palette, shoulderInt)
                drawSculptedLimb(shoulder, elbow, 9.5f, 11.5f, 7.5f, palette, bulgeSideSign = -1f, muscleHighlightIntensity = armUpperInt)
                drawSculptedLimb(elbow, hand, 7.5f, 8.5f, 6f, palette)
                drawGrippingFist(hand, palette)
            }

            ExerciseMotionType.DIP -> {
                drawFloorShadow(w * 0.50f, floorPx, w * 0.42f, palette.propShadow)
                // Parallel dip rack
                drawLine(palette.outline, pt(0.34f, 0.52f), pt(0.34f, floorY), strokeWidth = propStroke + 2.dp.toPx())
                drawLine(palette.propMetal, pt(0.34f, 0.52f), pt(0.34f, floorY), strokeWidth = propStroke)
                drawLine(palette.outline, pt(0.66f, 0.52f), pt(0.66f, floorY), strokeWidth = propStroke + 2.dp.toPx())
                drawLine(palette.propMetal, pt(0.66f, 0.52f), pt(0.66f, floorY), strokeWidth = propStroke)
                drawLine(palette.outline, pt(0.28f, 0.52f), pt(0.72f, 0.52f), strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
                drawLine(palette.propMetal, pt(0.28f, 0.52f), pt(0.72f, 0.52f), strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)

                val drop = rep * 0.14f
                val head = pt(0.51f, 0.21f + drop)
                val shoulder = pt(0.50f, 0.32f + drop)
                val hip = pt(0.49f, 0.53f + drop)
                val knee = pt(0.47f, 0.68f + drop * 0.5f)
                val foot = pt(0.42f, 0.77f + drop * 0.3f)
                val hand = pt(0.40f, 0.52f)
                val elbow = lerpPt(pt(0.43f, 0.42f), pt(0.34f, 0.40f), rep)

                drawMotionGuide(pt(0.50f, 0.32f), pt(0.50f, 0.46f))
                drawToonSideTorso(shoulder, hip, facingRight = true, palette = palette, highlights = highlights, repIntensity = flexIntensity)
                drawToonHead(head, palette = palette, facingRight = true, neckAnchor = shoulder)
                drawSculptedLimb(hip, knee, 13f, 15.5f, 10.5f, palette, isShortsUpper = true)
                drawSculptedLimb(knee, foot, 9.5f, 11f, 6.5f, palette, bulgeSideSign = -1f)
                drawGymSneaker(foot, facingRight = true, palette = palette)

                drawShoulderDeltCap(shoulder, 7.5f, palette, shoulderInt)
                drawSculptedLimb(shoulder, elbow, 9.5f, 11.5f, 7.5f, palette, bulgeSideSign = armBulgeSide, muscleHighlightIntensity = armUpperInt)
                drawSculptedLimb(elbow, hand, 7.5f, 8.5f, 6f, palette)
                drawGrippingFist(hand, palette)
            }

            ExerciseMotionType.CHEST_FLY -> {
                drawFloorShadow(w * 0.50f, floorPx, w * 0.44f, palette.propShadow)
                drawGymBenchProp(0.36f, 0.64f, 0.72f, floorY, palette)

                val head = pt(0.50f, 0.22f)
                val hip = pt(0.50f, 0.64f)
                val lShoulder = pt(0.41f, 0.35f)
                val rShoulder = pt(0.59f, 0.35f)
                val lHandOpen = pt(0.18f, 0.44f)
                val lHandClosed = pt(0.46f, 0.39f)
                val rHandOpen = pt(0.82f, 0.44f)
                val rHandClosed = pt(0.54f, 0.39f)
                val lHand = lerpPt(lHandOpen, lHandClosed, rep)
                val rHand = lerpPt(rHandOpen, rHandClosed, rep)
                val lElbow = lerpPt(pt(0.28f, 0.46f), pt(0.38f, 0.47f), rep)
                val rElbow = lerpPt(pt(0.72f, 0.46f), pt(0.62f, 0.47f), rep)

                drawMotionGuide(lHandOpen, lHandClosed)
                drawMotionGuide(rHandOpen, rHandClosed)
                drawToonFrontTorso(lShoulder, rShoulder, hip, palette, highlights, flexIntensity)
                drawToonHead(head, palette = palette, neckAnchor = pt(0.50f, 0.33f), frontFacing = true)

                drawShoulderDeltCap(lShoulder, 7f, palette, shoulderInt)
                drawShoulderDeltCap(rShoulder, 7f, palette, shoulderInt)
                drawSculptedLimb(lShoulder, lElbow, 9f, 11f, 7f, palette)
                drawSculptedLimb(lElbow, lHand, 7f, 8f, 5.5f, palette)
                drawSculptedLimb(rShoulder, rElbow, 9f, 11f, 7f, palette)
                drawSculptedLimb(rElbow, rHand, 7f, 8f, 5.5f, palette)
                drawHexDumbbell(lHand, palette, scale = 0.88f)
                drawHexDumbbell(rHand, palette, scale = 0.88f)
                drawGrippingFist(lHand, palette)
                drawGrippingFist(rHand, palette)
            }

            ExerciseMotionType.PULL_UP -> {
                drawFloorShadow(w * 0.50f, floorPx, w * 0.36f, palette.propShadow)
                // Overhead pull-up frame
                drawLine(palette.outline, pt(0.22f, 0.14f), pt(0.78f, 0.14f), strokeWidth = 6.5.dp.toPx(), cap = StrokeCap.Round)
                drawLine(palette.propMetal, pt(0.22f, 0.14f), pt(0.78f, 0.14f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)

                val lift = rep * 0.18f
                val lHand = pt(0.36f, 0.14f)
                val rHand = pt(0.64f, 0.14f)
                val head = pt(0.50f, 0.33f - lift)
                val lShoulder = pt(0.41f, 0.44f - lift)
                val rShoulder = pt(0.59f, 0.44f - lift)
                val hip = pt(0.50f, 0.65f - lift)
                val lKnee = pt(0.46f, 0.74f - lift)
                val rKnee = pt(0.54f, 0.74f - lift)
                val lFoot = pt(0.45f, 0.82f - lift)
                val rFoot = pt(0.55f, 0.82f - lift)
                val lElbow = lerpPt(pt(0.37f, 0.29f), pt(0.30f, 0.35f), rep)
                val rElbow = lerpPt(pt(0.63f, 0.29f), pt(0.70f, 0.35f), rep)

                drawMotionGuide(pt(0.50f, 0.44f), pt(0.50f, 0.26f))
                drawSculptedLimb(Offset(hip.x - 5.dp.toPx(), hip.y), lKnee, 11.5f, 13.5f, 9f, palette, isShortsUpper = true)
                drawSculptedLimb(lKnee, lFoot, 8.5f, 9.5f, 6f, palette)
                drawGymSneaker(lFoot, facingRight = false, palette = palette)
                drawSculptedLimb(Offset(hip.x + 5.dp.toPx(), hip.y), rKnee, 11.5f, 13.5f, 9f, palette, isShortsUpper = true)
                drawSculptedLimb(rKnee, rFoot, 8.5f, 9.5f, 6f, palette)
                drawGymSneaker(rFoot, facingRight = true, palette = palette)

                drawToonFrontTorso(lShoulder, rShoulder, hip, palette, highlights, flexIntensity)
                drawToonHead(head, palette = palette, neckAnchor = pt(0.50f, 0.42f - lift), frontFacing = true)

                drawShoulderDeltCap(lShoulder, 7f, palette, shoulderInt)
                drawShoulderDeltCap(rShoulder, 7f, palette, shoulderInt)
                drawSculptedLimb(lShoulder, lElbow, 9f, 11f, 7f, palette, bulgeSideSign = 1f, muscleHighlightIntensity = bicepInt)
                drawSculptedLimb(lElbow, lHand, 7f, 8f, 5.5f, palette)
                drawSculptedLimb(rShoulder, rElbow, 9f, 11f, 7f, palette, bulgeSideSign = -1f, muscleHighlightIntensity = bicepInt)
                drawSculptedLimb(rElbow, rHand, 7f, 8f, 5.5f, palette)
                drawGrippingFist(lHand, palette)
                drawGrippingFist(rHand, palette)
            }

            ExerciseMotionType.LAT_PULLDOWN -> {
                drawFloorShadow(w * 0.50f, floorPx, w * 0.45f, palette.propShadow)
                // Overhead pulley + bench
                drawLine(palette.outline, pt(0.53f, 0.10f), pt(0.53f, 0.18f), strokeWidth = propStroke + 2.dp.toPx())
                drawLine(palette.propMetal, pt(0.53f, 0.10f), pt(0.53f, 0.18f), strokeWidth = propStroke)
                drawGymBenchProp(0.34f, 0.62f, 0.68f, floorY, palette)

                val head = pt(0.46f, 0.37f)
                val shoulder = pt(0.47f, 0.46f)
                val hip = pt(0.48f, 0.66f)
                val knee = pt(0.63f, 0.66f)
                val foot = pt(0.65f, 0.82f)
                val barTop = pt(0.53f, 0.19f)
                val barBot = pt(0.51f, 0.42f)
                val barPos = lerpPt(barTop, barBot, rep)
                val elbow = lerpPt(pt(0.48f, 0.32f), pt(0.39f, 0.52f), rep)

                drawLine(palette.propMetal.copy(alpha = 0.8f), pt(0.53f, 0.12f), barPos, strokeWidth = 2.dp.toPx())
                drawMotionGuide(barTop, barBot)
                drawToonSideTorso(shoulder, hip, facingRight = true, palette = palette, highlights = highlights, repIntensity = flexIntensity)
                drawToonHead(head, palette = palette, facingRight = true, neckAnchor = shoulder)
                drawSculptedLimb(hip, knee, 13f, 15.5f, 10.5f, palette, isShortsUpper = true)
                drawSculptedLimb(knee, foot, 9.5f, 11f, 6.5f, palette, bulgeSideSign = -1f)
                drawGymSneaker(foot, facingRight = true, palette = palette)

                drawShoulderDeltCap(shoulder, 7.5f, palette, shoulderInt)
                drawSculptedLimb(shoulder, elbow, 9.5f, 11.5f, 7.5f, palette, bulgeSideSign = 1f, muscleHighlightIntensity = bicepInt)
                drawSculptedLimb(elbow, barPos, 7.5f, 8.5f, 6f, palette)
                // Lat pulldown wide bar
                drawLine(palette.outline, Offset(barPos.x - 18.dp.toPx(), barPos.y), Offset(barPos.x + 18.dp.toPx(), barPos.y), strokeWidth = 5.5.dp.toPx(), cap = StrokeCap.Round)
                drawLine(palette.accent, Offset(barPos.x - 18.dp.toPx(), barPos.y), Offset(barPos.x + 18.dp.toPx(), barPos.y), strokeWidth = 3.2.dp.toPx(), cap = StrokeCap.Round)
                drawGrippingFist(barPos, palette)
            }

            ExerciseMotionType.BENT_OVER_ROW -> {
                drawFloorShadow(w * 0.45f, floorPx, w * 0.44f, palette.propShadow)
                val ankle = pt(0.37f, 0.82f)
                val knee = pt(0.42f, 0.64f)
                val hip = pt(0.34f, 0.48f)
                val shoulder = pt(0.58f, 0.36f)
                val head = pt(0.68f, 0.30f)
                val handBot = pt(0.59f, 0.65f)
                val handTop = pt(0.48f, 0.47f)
                val hand = lerpPt(handBot, handTop, rep)
                val elbow = lerpPt(pt(0.58f, 0.51f), pt(0.44f, 0.31f), rep)

                drawMotionGuide(handBot, handTop)
                drawGymSneaker(ankle, facingRight = true, palette = palette)
                drawSculptedLimb(knee, ankle, 10f, 11.5f, 6.5f, palette, bulgeSideSign = -1f)
                drawSculptedLimb(hip, knee, 13.5f, 16f, 10.5f, palette, isShortsUpper = true)
                drawToonSideTorso(shoulder, hip, facingRight = true, palette = palette, highlights = highlights, repIntensity = flexIntensity)
                drawToonHead(head, palette = palette, facingRight = true, neckAnchor = shoulder)

                drawShoulderDeltCap(shoulder, 7.5f, palette, shoulderInt)
                drawSculptedLimb(shoulder, elbow, 9.5f, 11.5f, 7.5f, palette, bulgeSideSign = 1f, muscleHighlightIntensity = bicepInt)
                drawSculptedLimb(elbow, hand, 7.5f, 8.5f, 6f, palette)
                if (equipment == Equipment.DUMBBELL) drawHexDumbbell(hand, palette) else drawOlympicBarbell(hand, palette)
                drawGrippingFist(hand, palette)
            }

            ExerciseMotionType.SEATED_ROW -> {
                drawFloorShadow(w * 0.50f, floorPx, w * 0.54f, palette.propShadow)
                drawGymBenchProp(0.28f, 0.68f, 0.72f, floorY, palette)
                // Cable pulley tower on right
                drawLine(palette.outline, pt(0.84f, 0.25f), pt(0.84f, floorY), strokeWidth = propStroke + 2.dp.toPx())
                drawLine(palette.propMetal, pt(0.84f, 0.25f), pt(0.84f, floorY), strokeWidth = propStroke)

                val hip = pt(0.39f, 0.68f)
                val shoulder = pt(0.38f, 0.43f)
                val head = pt(0.38f, 0.32f)
                val knee = pt(0.57f, 0.67f)
                val foot = pt(0.75f, 0.68f)
                val handStart = pt(0.67f, 0.49f)
                val handEnd = pt(0.44f, 0.52f)
                val hand = lerpPt(handStart, handEnd, rep)
                val elbow = lerpPt(pt(0.53f, 0.48f), pt(0.27f, 0.51f), rep)

                drawLine(palette.propMetal.copy(alpha = 0.8f), pt(0.84f, 0.49f), hand, strokeWidth = 2.dp.toPx())
                drawMotionGuide(handStart, handEnd)
                drawToonSideTorso(shoulder, hip, facingRight = true, palette = palette, highlights = highlights, repIntensity = flexIntensity)
                drawToonHead(head, palette = palette, facingRight = true, neckAnchor = shoulder)
                drawSculptedLimb(hip, knee, 13f, 15.5f, 10.5f, palette, isShortsUpper = true)
                drawSculptedLimb(knee, foot, 9.5f, 11f, 6.5f, palette, bulgeSideSign = -1f)
                drawGymSneaker(foot, facingRight = true, palette = palette)

                drawShoulderDeltCap(shoulder, 7.5f, palette, shoulderInt)
                drawSculptedLimb(shoulder, elbow, 9.5f, 11.5f, 7.5f, palette, bulgeSideSign = 1f, muscleHighlightIntensity = bicepInt)
                drawSculptedLimb(elbow, hand, 7.5f, 8.5f, 6f, palette)
                drawCircle(color = palette.accent, radius = 5.dp.toPx(), center = hand)
                drawGrippingFist(hand, palette)
            }

            ExerciseMotionType.OVERHEAD_PRESS -> {
                drawFloorShadow(w * 0.49f, floorPx, w * 0.34f, palette.propShadow)
                val ankle = pt(0.49f, 0.82f)
                val knee = pt(0.50f, 0.64f)
                val hip = pt(0.49f, 0.49f)
                val shoulder = pt(0.49f, 0.32f)
                val head = pt(0.49f, 0.21f)
                val handTop = pt(0.50f, 0.10f)
                val handBot = pt(0.52f, 0.30f)
                val hand = lerpPt(handTop, handBot, rep)
                val elbow = lerpPt(pt(0.50f, 0.21f), pt(0.54f, 0.41f), rep)

                drawMotionGuide(handTop, handBot)
                drawGymSneaker(ankle, facingRight = true, palette = palette)
                drawSculptedLimb(knee, ankle, 10f, 11.5f, 6.5f, palette, bulgeSideSign = -1f)
                drawSculptedLimb(hip, knee, 13.5f, 16f, 10.5f, palette, isShortsUpper = true)
                drawToonSideTorso(shoulder, hip, facingRight = true, palette = palette, highlights = highlights, repIntensity = flexIntensity)
                drawToonHead(head, palette = palette, facingRight = true, neckAnchor = shoulder)

                drawShoulderDeltCap(shoulder, 8f, palette, shoulderInt)
                drawSculptedLimb(shoulder, elbow, 9.5f, 11.5f, 7.5f, palette, bulgeSideSign = armBulgeSide, muscleHighlightIntensity = tricepInt)
                drawSculptedLimb(elbow, hand, 7.5f, 8.5f, 6f, palette)
                if (equipment == Equipment.DUMBBELL || equipment == Equipment.KETTLEBELL) {
                    drawHexDumbbell(hand, palette)
                } else {
                    drawOlympicBarbell(hand, palette)
                }
                drawGrippingFist(hand, palette)
            }

            ExerciseMotionType.LATERAL_RAISE -> {
                drawFloorShadow(w * 0.50f, floorPx, w * 0.38f, palette.propShadow)
                val head = pt(0.50f, 0.19f)
                val neck = pt(0.50f, 0.28f)
                val hip = pt(0.50f, 0.54f)
                val lShoulder = pt(0.41f, 0.31f)
                val rShoulder = pt(0.59f, 0.31f)
                val lKnee = pt(0.45f, 0.68f)
                val rKnee = pt(0.55f, 0.68f)
                val lFoot = pt(0.43f, 0.82f)
                val rFoot = pt(0.57f, 0.82f)
                val lHandBot = pt(0.38f, 0.56f)
                val lHandTop = pt(0.18f, 0.31f)
                val rHandBot = pt(0.62f, 0.56f)
                val rHandTop = pt(0.82f, 0.31f)
                val lHand = lerpPt(lHandBot, lHandTop, rep)
                val rHand = lerpPt(rHandBot, rHandTop, rep)
                val lElbow = lerpPt(lShoulder, lHand, 0.5f)
                val rElbow = lerpPt(rShoulder, rHand, 0.5f)

                drawMotionGuide(lHandBot, lHandTop)
                drawMotionGuide(rHandBot, rHandTop)
                drawSculptedLimb(Offset(hip.x - 6.dp.toPx(), hip.y), lKnee, 12f, 14f, 9.5f, palette, isShortsUpper = true)
                drawSculptedLimb(lKnee, lFoot, 9f, 10.5f, 6f, palette)
                drawGymSneaker(lFoot, facingRight = false, palette = palette)
                drawSculptedLimb(Offset(hip.x + 6.dp.toPx(), hip.y), rKnee, 12f, 14f, 9.5f, palette, isShortsUpper = true)
                drawSculptedLimb(rKnee, rFoot, 9f, 10.5f, 6f, palette)
                drawGymSneaker(rFoot, facingRight = true, palette = palette)

                drawToonFrontTorso(lShoulder, rShoulder, hip, palette, highlights, flexIntensity)
                drawToonHead(head, palette = palette, neckAnchor = neck, frontFacing = true)

                drawShoulderDeltCap(lShoulder, 8f, palette, shoulderInt)
                drawShoulderDeltCap(rShoulder, 8f, palette, shoulderInt)
                drawSculptedLimb(lShoulder, lElbow, 9f, 10.5f, 7f, palette)
                drawSculptedLimb(lElbow, lHand, 7f, 8f, 5.5f, palette)
                drawSculptedLimb(rShoulder, rElbow, 9f, 10.5f, 7f, palette)
                drawSculptedLimb(rElbow, rHand, 7f, 8f, 5.5f, palette)
                drawHexDumbbell(lHand, palette, scale = 0.9f)
                drawHexDumbbell(rHand, palette, scale = 0.9f)
                drawGrippingFist(lHand, palette)
                drawGrippingFist(rHand, palette)
            }

            ExerciseMotionType.BICEP_CURL -> {
                drawFloorShadow(w * 0.47f, floorPx, w * 0.34f, palette.propShadow)
                val ankle = pt(0.46f, 0.82f)
                val knee = pt(0.47f, 0.65f)
                val hip = pt(0.46f, 0.50f)
                val shoulder = pt(0.46f, 0.31f)
                val head = pt(0.47f, 0.20f)
                val elbow = pt(0.47f, 0.45f)
                val forearmLen = 0.16f * h
                val startAngle = PI.toFloat() * 0.44f
                val endAngle = -PI.toFloat() * 0.38f
                val handBot = Offset(elbow.x + cos(startAngle) * forearmLen, elbow.y + sin(startAngle) * forearmLen)
                val handTop = Offset(elbow.x + cos(endAngle) * forearmLen, elbow.y + sin(endAngle) * forearmLen)
                val angle = startAngle + (endAngle - startAngle) * rep
                val hand = Offset(elbow.x + cos(angle) * forearmLen, elbow.y + sin(angle) * forearmLen)

                drawMotionGuide(handBot, handTop)
                drawGymSneaker(ankle, facingRight = true, palette = palette)
                drawSculptedLimb(knee, ankle, 10f, 11.5f, 6.5f, palette, bulgeSideSign = -1f)
                drawSculptedLimb(hip, knee, 13.5f, 16f, 10.5f, palette, isShortsUpper = true)
                drawToonSideTorso(shoulder, hip, facingRight = true, palette = palette, highlights = highlights, repIntensity = flexIntensity)
                drawToonHead(head, palette = palette, facingRight = true, neckAnchor = shoulder)

                drawShoulderDeltCap(shoulder, 7.5f, palette, shoulderInt)
                drawSculptedLimb(shoulder, elbow, 10f, 12.5f, 7.5f, palette, bulgeSideSign = 1f, muscleHighlightIntensity = bicepInt)
                drawSculptedLimb(elbow, hand, 7.5f, 9f, 6f, palette)
                if (equipment == Equipment.BARBELL) drawOlympicBarbell(hand, palette, plateRadiusDp = 9.5f) else drawHexDumbbell(hand, palette)
                drawGrippingFist(hand, palette)
            }

            ExerciseMotionType.TRICEPS_EXTENSION -> {
                drawFloorShadow(w * 0.50f, floorPx, w * 0.50f, palette.propShadow)
                // Cable pulley tower on right
                drawLine(palette.outline, pt(0.73f, 0.14f), pt(0.73f, floorY), strokeWidth = propStroke + 2.dp.toPx())
                drawLine(palette.propMetal, pt(0.73f, 0.14f), pt(0.73f, floorY), strokeWidth = propStroke)

                val ankle = pt(0.40f, 0.82f)
                val knee = pt(0.41f, 0.65f)
                val hip = pt(0.40f, 0.50f)
                val shoulder = pt(0.42f, 0.31f)
                val head = pt(0.43f, 0.20f)
                val elbow = pt(0.47f, 0.43f)
                val handStart = pt(0.56f, 0.33f)
                val handEnd = pt(0.51f, 0.60f)
                val hand = lerpPt(handStart, handEnd, rep)

                drawLine(palette.propMetal.copy(alpha = 0.78f), pt(0.73f, 0.16f), hand, strokeWidth = 2.dp.toPx())
                drawMotionGuide(handStart, handEnd)
                drawGymSneaker(ankle, facingRight = true, palette = palette)
                drawSculptedLimb(knee, ankle, 10f, 11.5f, 6.5f, palette, bulgeSideSign = -1f)
                drawSculptedLimb(hip, knee, 13.5f, 16f, 10.5f, palette, isShortsUpper = true)
                drawToonSideTorso(shoulder, hip, facingRight = true, palette = palette, highlights = highlights, repIntensity = flexIntensity)
                drawToonHead(head, palette = palette, facingRight = true, neckAnchor = shoulder)

                drawShoulderDeltCap(shoulder, 7.5f, palette, shoulderInt)
                drawSculptedLimb(shoulder, elbow, 10f, 12.5f, 7.5f, palette, bulgeSideSign = -1f, muscleHighlightIntensity = tricepInt)
                drawSculptedLimb(elbow, hand, 7.5f, 8.5f, 6f, palette)
                drawCircle(color = palette.accent, radius = 4.5.dp.toPx(), center = hand)
                drawGrippingFist(hand, palette)
            }

            ExerciseMotionType.SQUAT -> {
                drawFloorShadow(w * 0.51f, floorPx, w * 0.40f, palette.propShadow)
                val ankle = pt(0.52f, 0.82f)
                val kneeStand = pt(0.52f, 0.64f)
                val kneeBot = pt(0.61f, 0.65f)
                val hipStand = pt(0.50f, 0.47f)
                val hipBot = pt(0.39f, 0.66f)
                val shoulderStand = pt(0.50f, 0.28f)
                val shoulderBot = pt(0.47f, 0.45f)

                val knee = lerpPt(kneeStand, kneeBot, rep)
                val hip = lerpPt(hipStand, hipBot, rep)
                val shoulder = lerpPt(shoulderStand, shoulderBot, rep)
                val head = Offset(shoulder.x + 0.02f * w, shoulder.y - 0.10f * h)
                val elbow = Offset(shoulder.x - 0.02f * w, shoulder.y + 0.08f * h)
                val hand = Offset(shoulder.x - 0.04f * w, shoulder.y - 0.01f * h)

                drawMotionGuide(hipStand, hipBot)
                drawGymSneaker(ankle, facingRight = true, palette = palette)
                drawSculptedLimb(knee, ankle, 10.5f, 12.5f, 6.8f, palette, bulgeSideSign = -1f, muscleHighlightIntensity = calfInt)
                drawSculptedLimb(hip, knee, 14f, 17f, 11f, palette, bulgeSideSign = thighBulgeSide, isShortsUpper = true, muscleHighlightIntensity = thighInt)
                drawToonSideTorso(shoulder, hip, facingRight = true, palette = palette, highlights = highlights, repIntensity = flexIntensity)
                drawToonHead(head, palette = palette, facingRight = true, neckAnchor = shoulder)

                drawShoulderDeltCap(shoulder, 7.5f, palette, shoulderInt)
                drawSculptedLimb(shoulder, elbow, 9f, 10.5f, 7f, palette)
                drawSculptedLimb(elbow, hand, 7f, 8f, 6f, palette)
                if (equipment == Equipment.BARBELL) {
                    drawOlympicBarbell(hand, palette, plateRadiusDp = 12f)
                } else if (equipment == Equipment.KETTLEBELL || equipment == Equipment.DUMBBELL) {
                    drawHexDumbbell(Offset(shoulder.x + 0.06f * w, shoulder.y + 0.05f * h), palette)
                }
                drawGrippingFist(hand, palette)
            }

            ExerciseMotionType.LUNGE -> {
                drawFloorShadow(w * 0.48f, floorPx, w * 0.50f, palette.propShadow)
                val frontFoot = pt(0.65f, 0.82f)
                val rearFoot = pt(0.30f, 0.82f)
                val frontKnee = lerpPt(pt(0.62f, 0.65f), pt(0.66f, 0.66f), rep)
                val rearKnee = lerpPt(pt(0.36f, 0.66f), pt(0.36f, 0.78f), rep)
                val hip = lerpPt(pt(0.48f, 0.48f), pt(0.48f, 0.61f), rep)
                val shoulder = lerpPt(pt(0.48f, 0.28f), pt(0.49f, 0.41f), rep)
                val head = Offset(shoulder.x, shoulder.y - 0.10f * h)
                val elbow = Offset(shoulder.x + 0.01f * w, shoulder.y + 0.11f * h)
                val hand = Offset(hip.x + 0.03f * w, hip.y + 0.05f * h)

                drawMotionGuide(pt(0.48f, 0.48f), pt(0.48f, 0.61f))
                // Rear leg first (background)
                drawGymSneaker(rearFoot, facingRight = true, palette = palette, isBackground = true)
                drawSculptedLimb(rearKnee, rearFoot, 9.5f, 11f, 6.2f, palette, bulgeSideSign = -1f, isBackgroundLimb = true)
                drawSculptedLimb(hip, rearKnee, 13f, 15.5f, 10f, palette, isShortsUpper = true, isBackgroundLimb = true)

                // Front leg + torso
                drawGymSneaker(frontFoot, facingRight = true, palette = palette)
                drawSculptedLimb(frontKnee, frontFoot, 10f, 12f, 6.5f, palette, bulgeSideSign = -1f, muscleHighlightIntensity = calfInt)
                drawSculptedLimb(hip, frontKnee, 13.5f, 16.5f, 10.5f, palette, bulgeSideSign = 1f, isShortsUpper = true, muscleHighlightIntensity = thighInt)
                drawToonSideTorso(shoulder, hip, facingRight = true, palette = palette, highlights = highlights, repIntensity = flexIntensity)
                drawToonHead(head, palette = palette, facingRight = true, neckAnchor = shoulder)

                drawShoulderDeltCap(shoulder, 7.5f, palette, shoulderInt)
                drawSculptedLimb(shoulder, elbow, 9f, 10.5f, 7f, palette)
                drawSculptedLimb(elbow, hand, 7f, 8f, 6f, palette)
                if (equipment == Equipment.DUMBBELL) drawHexDumbbell(hand, palette)
                drawGrippingFist(hand, palette)
            }

            ExerciseMotionType.LEG_PRESS_MACHINE -> {
                drawFloorShadow(w * 0.48f, floorPx, w * 0.56f, palette.propShadow)
                // Machine angled seat & sled track
                drawLine(palette.outline, pt(0.22f, 0.52f), pt(0.44f, 0.72f), strokeWidth = 10.dp.toPx(), cap = StrokeCap.Round)
                drawLine(palette.propPad, pt(0.22f, 0.52f), pt(0.44f, 0.72f), strokeWidth = 7.dp.toPx(), cap = StrokeCap.Round)
                drawLine(palette.outline, pt(0.44f, 0.72f), pt(0.80f, 0.34f), strokeWidth = propStroke + 2.dp.toPx())
                drawLine(palette.propMetal, pt(0.44f, 0.72f), pt(0.80f, 0.34f), strokeWidth = propStroke)

                val head = pt(0.26f, 0.45f)
                val shoulder = pt(0.32f, 0.55f)
                val hip = pt(0.43f, 0.67f)
                val footStart = pt(0.68f, 0.38f)
                val footFlexed = pt(0.56f, 0.51f)
                val foot = lerpPt(footStart, footFlexed, rep)
                val knee = lerpPt(pt(0.56f, 0.54f), pt(0.48f, 0.46f), rep)

                drawMotionGuide(footStart, footFlexed)
                drawToonSideTorso(shoulder, hip, facingRight = true, palette = palette, highlights = highlights, repIntensity = flexIntensity)
                drawToonHead(head, palette = palette, facingRight = true, neckAnchor = shoulder)
                drawSculptedLimb(hip, knee, 13.5f, 16.5f, 10.5f, palette, bulgeSideSign = 1f, isShortsUpper = true, muscleHighlightIntensity = thighInt)
                drawSculptedLimb(knee, foot, 10f, 12f, 6.5f, palette, bulgeSideSign = -1f, muscleHighlightIntensity = calfInt)
                drawGymSneaker(foot, facingRight = true, palette = palette)
                // Footplate sled
                drawLine(palette.outline, Offset(foot.x - 7.dp.toPx(), foot.y - 16.dp.toPx()), Offset(foot.x + 7.dp.toPx(), foot.y + 16.dp.toPx()), strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
                drawLine(palette.accent, Offset(foot.x - 7.dp.toPx(), foot.y - 16.dp.toPx()), Offset(foot.x + 7.dp.toPx(), foot.y + 16.dp.toPx()), strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
            }

            ExerciseMotionType.LEG_CURL -> {
                drawFloorShadow(w * 0.50f, floorPx, w * 0.56f, palette.propShadow)
                drawGymBenchProp(0.24f, 0.74f, 0.64f, floorY, palette)

                val head = pt(0.27f, 0.53f)
                val shoulder = pt(0.36f, 0.58f)
                val hip = pt(0.53f, 0.58f)
                val knee = pt(0.72f, 0.60f)
                val footStart = pt(0.86f, 0.60f)
                val footCurled = pt(0.64f, 0.37f)
                val foot = lerpPt(footStart, footCurled, rep)

                drawMotionGuide(footStart, footCurled)
                drawToonSideTorso(shoulder, hip, facingRight = true, palette = palette, highlights = highlights, repIntensity = flexIntensity)
                drawToonHead(head, palette = palette, facingRight = true, neckAnchor = shoulder)
                drawSculptedLimb(hip, knee, 13.5f, 16.5f, 10.5f, palette, bulgeSideSign = thighBulgeSide, isShortsUpper = true, muscleHighlightIntensity = thighInt)
                drawSculptedLimb(knee, foot, 10f, 12f, 6.5f, palette, bulgeSideSign = -1f, muscleHighlightIntensity = calfInt)
                drawGymSneaker(foot, facingRight = false, palette = palette)
                // Ankle roller pad
                drawCircle(color = palette.accent, radius = 5.5.dp.toPx(), center = foot)
                drawCircle(color = palette.outline, radius = 5.5.dp.toPx(), center = foot, style = Stroke(width = 1.6.dp.toPx()))
            }

            ExerciseMotionType.DEADLIFT_HINGE -> {
                drawFloorShadow(w * 0.48f, floorPx, w * 0.42f, palette.propShadow)
                val ankle = pt(0.46f, 0.82f)
                val knee = lerpPt(pt(0.47f, 0.64f), pt(0.51f, 0.65f), rep)
                val hip = lerpPt(pt(0.46f, 0.47f), pt(0.34f, 0.50f), rep)
                val shoulder = lerpPt(pt(0.46f, 0.27f), pt(0.57f, 0.41f), rep)
                val head = Offset(shoulder.x + (0.04f + 0.05f * rep) * w, shoulder.y - 0.09f * h)
                val hand = lerpPt(pt(0.50f, 0.48f), pt(0.56f, 0.69f), rep)
                val elbow = lerpPt(shoulder, hand, 0.48f)

                drawMotionGuide(pt(0.50f, 0.48f), pt(0.56f, 0.69f))
                drawGymSneaker(ankle, facingRight = true, palette = palette)
                drawSculptedLimb(knee, ankle, 10.5f, 12f, 6.5f, palette, bulgeSideSign = -1f)
                drawSculptedLimb(hip, knee, 13.5f, 16.5f, 10.5f, palette, bulgeSideSign = thighBulgeSide, isShortsUpper = true, muscleHighlightIntensity = thighInt)
                drawToonSideTorso(shoulder, hip, facingRight = true, palette = palette, highlights = highlights, repIntensity = flexIntensity)
                drawToonHead(head, palette = palette, facingRight = true, neckAnchor = shoulder)

                drawShoulderDeltCap(shoulder, 7.5f, palette, shoulderInt)
                drawSculptedLimb(shoulder, elbow, 9.5f, 11f, 7.2f, palette)
                drawSculptedLimb(elbow, hand, 7.2f, 8.2f, 6f, palette)
                if (equipment == Equipment.DUMBBELL) drawHexDumbbell(hand, palette) else drawOlympicBarbell(hand, palette, plateRadiusDp = 12f)
                drawGrippingFist(hand, palette)
            }

            ExerciseMotionType.HIP_THRUST -> {
                drawFloorShadow(w * 0.48f, floorPx, w * 0.60f, palette.propShadow)
                drawGymBenchProp(0.18f, 0.38f, 0.56f, floorY, palette)

                val shoulder = pt(0.34f, 0.53f)
                val head = pt(0.25f, 0.46f)
                val knee = pt(0.68f, 0.55f)
                val foot = pt(0.71f, 0.82f)
                val hipBot = pt(0.49f, 0.74f)
                val hipTop = pt(0.51f, 0.54f)
                val hip = lerpPt(hipBot, hipTop, rep)

                drawMotionGuide(hipBot, hipTop)
                drawToonSideTorso(shoulder, hip, facingRight = true, palette = palette, highlights = highlights, repIntensity = flexIntensity)
                drawToonHead(head, palette = palette, facingRight = true, neckAnchor = shoulder)
                drawSculptedLimb(hip, knee, 13.5f, 16.5f, 10.5f, palette, isShortsUpper = true, muscleHighlightIntensity = thighInt)
                drawSculptedLimb(knee, foot, 10f, 12f, 6.5f, palette, bulgeSideSign = -1f)
                drawGymSneaker(foot, facingRight = true, palette = palette)
                if (equipment == Equipment.BARBELL) drawOlympicBarbell(hip, palette, plateRadiusDp = 11f)
            }

            ExerciseMotionType.CALF_RAISE -> {
                drawFloorShadow(w * 0.50f, floorPx, w * 0.32f, palette.propShadow)
                // Calf raise block
                drawRoundRect(
                    color = palette.propPad,
                    topLeft = pt(0.39f, 0.78f),
                    size = Size(w * 0.22f, h * 0.06f),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                drawRoundRect(
                    color = palette.outline,
                    topLeft = pt(0.39f, 0.78f),
                    size = Size(w * 0.22f, h * 0.06f),
                    cornerRadius = CornerRadius(4.dp.toPx()),
                    style = Stroke(width = 1.8.dp.toPx())
                )

                val lift = rep * 0.065f
                val foot = pt(0.51f, 0.77f)
                val ankle = pt(0.48f, 0.76f - lift)
                val knee = pt(0.49f, 0.57f - lift)
                val hip = pt(0.49f, 0.42f - lift)
                val shoulder = pt(0.49f, 0.23f - lift)
                val head = pt(0.49f, 0.13f - lift)

                drawMotionGuide(pt(0.48f, 0.76f), pt(0.48f, 0.70f))
                drawGymSneaker(foot, facingRight = true, palette = palette)
                drawSculptedLimb(foot, ankle, 7f, 7.5f, 6.5f, palette)
                drawSculptedLimb(knee, ankle, 10.5f, 13.5f, 6.8f, palette, bulgeSideSign = -1f, muscleHighlightIntensity = calfInt)
                drawSculptedLimb(hip, knee, 13.5f, 16f, 10.5f, palette, isShortsUpper = true)
                drawToonSideTorso(shoulder, hip, facingRight = true, palette = palette, highlights = highlights, repIntensity = flexIntensity)
                drawToonHead(head, palette = palette, facingRight = true, neckAnchor = shoulder)
                drawShoulderDeltCap(shoulder, 7f, palette, shoulderInt)
            }

            ExerciseMotionType.PLANK_HOLD -> {
                drawFloorShadow(w * 0.48f, floorPx, w * 0.62f, palette.propShadow)
                val breath = 0.5f - 0.5f * cos(cycleProgress * 2f * PI.toFloat())
                val ankle = pt(0.19f, 0.79f)
                val hip = pt(0.45f, 0.64f - breath * 0.01f)
                val shoulder = pt(0.68f, 0.50f)
                val elbow = pt(0.67f, 0.79f)
                val hand = pt(0.77f, 0.79f)
                val head = pt(0.77f, 0.46f)
                val knee = lerpPt(ankle, hip, 0.52f)

                drawLine(
                    color = secondaryAccent.copy(alpha = 0.42f),
                    start = ankle,
                    end = shoulder,
                    strokeWidth = 1.8.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )
                drawGymSneaker(ankle, facingRight = true, palette = palette)
                drawSculptedLimb(knee, ankle, 9f, 10.5f, 6.2f, palette, bulgeSideSign = -1f)
                drawSculptedLimb(hip, knee, 12.5f, 15f, 10f, palette, isShortsUpper = true)
                drawToonSideTorso(shoulder, hip, facingRight = true, palette = palette, highlights = highlights, repIntensity = flexIntensity)
                drawToonHead(head, palette = palette, facingRight = true, neckAnchor = shoulder)

                drawShoulderDeltCap(shoulder, 7.5f, palette, shoulderInt)
                drawSculptedLimb(shoulder, elbow, 9.5f, 11.5f, 7.5f, palette)
                drawSculptedLimb(elbow, hand, 7.5f, 8.5f, 6f, palette)
                drawGrippingFist(hand, palette)
            }

            ExerciseMotionType.CORE_CRUNCH -> {
                drawFloorShadow(w * 0.52f, floorPx, w * 0.58f, palette.propShadow)
                val hip = pt(0.46f, 0.75f)
                val foot = pt(0.77f, 0.79f)
                val knee = pt(0.66f, 0.55f)
                val shoulderOpen = pt(0.24f, 0.75f)
                val shoulderFlex = pt(0.37f, 0.50f)
                val shoulder = lerpPt(shoulderOpen, shoulderFlex, rep)
                val head = Offset(shoulder.x - 0.06f * w * (1f - rep * 0.6f), shoulder.y - 0.08f * h)
                val hand = lerpPt(pt(0.33f, 0.67f), pt(0.55f, 0.51f), rep)
                val elbow = lerpPt(shoulder, hand, 0.5f)

                drawMotionGuide(shoulderOpen, shoulderFlex)
                drawGymSneaker(foot, facingRight = true, palette = palette)
                drawSculptedLimb(knee, foot, 9.5f, 11f, 6.2f, palette, bulgeSideSign = -1f)
                drawSculptedLimb(hip, knee, 13f, 15.5f, 10f, palette, isShortsUpper = true)
                drawToonSideTorso(shoulder, hip, facingRight = true, palette = palette, highlights = highlights, repIntensity = flexIntensity)
                drawToonHead(head, palette = palette, facingRight = true, neckAnchor = shoulder)
                drawShoulderDeltCap(shoulder, 7f, palette, shoulderInt)
                drawSculptedLimb(shoulder, elbow, 9f, 10.5f, 7f, palette)
                drawSculptedLimb(elbow, hand, 7f, 8f, 6f, palette)
                drawGrippingFist(hand, palette)
            }

            ExerciseMotionType.CARDIO_STRIDE -> {
                drawFloorShadow(w * 0.50f, floorPx, w * 0.44f, palette.propShadow)
                val stride = sin(cycleProgress * 2f * PI.toFloat())
                val hip = pt(0.49f, 0.51f)
                val shoulder = pt(0.52f, 0.30f)
                val head = pt(0.54f, 0.19f)
                val kneeA = pt(0.50f + stride * 0.14f, 0.66f - abs(stride) * 0.04f)
                val footA = pt(0.48f + stride * 0.20f, 0.81f - (if (stride > 0) stride * 0.07f else 0f))
                val kneeB = pt(0.50f - stride * 0.14f, 0.66f - abs(stride) * 0.04f)
                val footB = pt(0.48f - stride * 0.20f, 0.81f - (if (stride < 0) -stride * 0.07f else 0f))
                val handA = pt(0.54f - stride * 0.13f, 0.43f)
                val handB = pt(0.54f + stride * 0.13f, 0.43f)

                // Back arm & back leg first
                drawSculptedLimb(shoulder, handB, 8f, 9.5f, 6f, palette, isBackgroundLimb = true)
                drawGymSneaker(footB, facingRight = true, palette = palette, isBackground = true)
                drawSculptedLimb(kneeB, footB, 9f, 10.5f, 6f, palette, isBackgroundLimb = true)
                drawSculptedLimb(hip, kneeB, 12.5f, 14.5f, 9.5f, palette, isShortsUpper = true, isBackgroundLimb = true)

                // Front leg, torso, head, front arm
                drawGymSneaker(footA, facingRight = true, palette = palette)
                drawSculptedLimb(kneeA, footA, 9.5f, 11.5f, 6.2f, palette, bulgeSideSign = -1f, muscleHighlightIntensity = calfInt)
                drawSculptedLimb(hip, kneeA, 13f, 15.5f, 10f, palette, isShortsUpper = true, muscleHighlightIntensity = quadInt)
                drawToonSideTorso(shoulder, hip, facingRight = true, palette = palette, highlights = highlights, repIntensity = flexIntensity)
                drawToonHead(head, palette = palette, facingRight = true, neckAnchor = shoulder)

                drawShoulderDeltCap(shoulder, 7f, palette, shoulderInt)
                val elbowA = lerpPt(shoulder, handA, 0.52f)
                drawSculptedLimb(shoulder, elbowA, 8.5f, 10f, 7f, palette)
                drawSculptedLimb(elbowA, handA, 7f, 8f, 5.5f, palette)
                drawGrippingFist(handA, palette)
            }

            ExerciseMotionType.FULL_BODY_EXPLOSIVE -> {
                drawFloorShadow(w * 0.50f, floorPx, w * 0.40f, palette.propShadow)
                val squatPhase = smoothstep(0.10f, 0.45f, cycleProgress) * (1f - smoothstep(0.45f, 0.72f, cycleProgress))
                val pressPhase = smoothstep(0.48f, 0.82f, cycleProgress) * (1f - smoothstep(0.82f, 0.98f, cycleProgress))
                val fullIntensity = maxOf(squatPhase, pressPhase)

                val ankle = pt(0.50f, 0.82f)
                val knee = lerpPt(pt(0.51f, 0.64f), pt(0.60f, 0.66f), squatPhase)
                val hip = lerpPt(pt(0.49f, 0.48f), pt(0.40f, 0.66f), squatPhase)
                val shoulder = lerpPt(pt(0.49f, 0.29f), pt(0.47f, 0.46f), squatPhase)
                val head = Offset(shoulder.x + 0.01f * w, shoulder.y - 0.10f * h)
                val rackHand = Offset(shoulder.x + 0.03f * w, shoulder.y + 0.02f * h)
                val overheadHand = pt(0.49f, 0.10f)
                val hand = lerpPt(rackHand, overheadHand, pressPhase)
                val elbow = lerpPt(Offset(shoulder.x + 0.05f * w, shoulder.y + 0.09f * h), pt(0.49f, 0.19f), pressPhase)

                drawMotionGuide(pt(0.49f, 0.46f), overheadHand)
                drawGymSneaker(ankle, facingRight = true, palette = palette)
                drawSculptedLimb(knee, ankle, 10f, 12f, 6.5f, palette, bulgeSideSign = -1f)
                drawSculptedLimb(hip, knee, 13.5f, 16.5f, 10.5f, palette, isShortsUpper = true, muscleHighlightIntensity = highlights.intensityFor(HighlightMuscleZone.QUADS, squatPhase))
                drawToonSideTorso(shoulder, hip, facingRight = true, palette = palette, highlights = highlights, repIntensity = fullIntensity)
                drawToonHead(head, palette = palette, facingRight = true, neckAnchor = shoulder)

                drawShoulderDeltCap(shoulder, 7.5f, palette, highlights.intensityFor(HighlightMuscleZone.SHOULDERS, pressPhase))
                drawSculptedLimb(shoulder, elbow, 9.5f, 11.5f, 7.5f, palette)
                drawSculptedLimb(elbow, hand, 7.5f, 8.5f, 6f, palette)
                if (equipment == Equipment.DUMBBELL || equipment == Equipment.KETTLEBELL) {
                    drawHexDumbbell(hand, palette)
                } else {
                    drawOlympicBarbell(hand, palette, plateRadiusDp = 11f)
                }
                drawGrippingFist(hand, palette)
            }
        }
    }
}
