package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.local.ExerciseMotionType
import com.example.data.model.MuscleGroup
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

enum class HighlightMuscleZone {
    CHEST,
    LATS_BACK,
    SHOULDERS,
    BICEPS,
    TRICEPS,
    QUADS,
    HAMSTRINGS,
    GLUTES,
    CALVES,
    CORE
}

data class MuscleHighlightSpec(
    val primary: Set<HighlightMuscleZone>,
    val secondary: Set<HighlightMuscleZone> = emptySet()
)

/**
 * Resolves exact primary & secondary anatomical zones to glow on the Toon Bodybuilder
 * for any combination of [ExerciseMotionType] and [MuscleGroup].
 */
fun resolveHighlightZones(
    motionType: ExerciseMotionType,
    targetMuscle: MuscleGroup
): MuscleHighlightSpec {
    return when (motionType) {
        ExerciseMotionType.BENCH_PRESS,
        ExerciseMotionType.INCLINE_PRESS,
        ExerciseMotionType.PUSH_UP,
        ExerciseMotionType.CHEST_FLY -> MuscleHighlightSpec(
            primary = setOf(HighlightMuscleZone.CHEST),
            secondary = setOf(HighlightMuscleZone.SHOULDERS, HighlightMuscleZone.TRICEPS)
        )
        ExerciseMotionType.DIP -> if (targetMuscle == MuscleGroup.CHEST) {
            MuscleHighlightSpec(
                primary = setOf(HighlightMuscleZone.CHEST),
                secondary = setOf(HighlightMuscleZone.TRICEPS, HighlightMuscleZone.SHOULDERS)
            )
        } else {
            MuscleHighlightSpec(
                primary = setOf(HighlightMuscleZone.TRICEPS),
                secondary = setOf(HighlightMuscleZone.CHEST, HighlightMuscleZone.SHOULDERS)
            )
        }
        ExerciseMotionType.PULL_UP,
        ExerciseMotionType.LAT_PULLDOWN,
        ExerciseMotionType.BENT_OVER_ROW,
        ExerciseMotionType.SEATED_ROW -> MuscleHighlightSpec(
            primary = setOf(HighlightMuscleZone.LATS_BACK),
            secondary = setOf(HighlightMuscleZone.BICEPS, HighlightMuscleZone.SHOULDERS)
        )
        ExerciseMotionType.OVERHEAD_PRESS -> MuscleHighlightSpec(
            primary = setOf(HighlightMuscleZone.SHOULDERS),
            secondary = setOf(HighlightMuscleZone.TRICEPS, HighlightMuscleZone.CORE)
        )
        ExerciseMotionType.LATERAL_RAISE -> MuscleHighlightSpec(
            primary = setOf(HighlightMuscleZone.SHOULDERS),
            secondary = setOf(HighlightMuscleZone.LATS_BACK)
        )
        ExerciseMotionType.BICEP_CURL -> MuscleHighlightSpec(
            primary = setOf(HighlightMuscleZone.BICEPS),
            secondary = setOf(HighlightMuscleZone.SHOULDERS)
        )
        ExerciseMotionType.TRICEPS_EXTENSION -> MuscleHighlightSpec(
            primary = setOf(HighlightMuscleZone.TRICEPS),
            secondary = setOf(HighlightMuscleZone.SHOULDERS)
        )
        ExerciseMotionType.SQUAT,
        ExerciseMotionType.LEG_PRESS_MACHINE -> when (targetMuscle) {
            MuscleGroup.GLUTES -> MuscleHighlightSpec(
                primary = setOf(HighlightMuscleZone.GLUTES),
                secondary = setOf(HighlightMuscleZone.QUADS, HighlightMuscleZone.HAMSTRINGS)
            )
            else -> MuscleHighlightSpec(
                primary = setOf(HighlightMuscleZone.QUADS),
                secondary = setOf(HighlightMuscleZone.GLUTES, HighlightMuscleZone.CORE)
            )
        }
        ExerciseMotionType.LUNGE -> if (targetMuscle == MuscleGroup.GLUTES) {
            MuscleHighlightSpec(
                primary = setOf(HighlightMuscleZone.GLUTES),
                secondary = setOf(HighlightMuscleZone.QUADS, HighlightMuscleZone.HAMSTRINGS)
            )
        } else {
            MuscleHighlightSpec(
                primary = setOf(HighlightMuscleZone.QUADS, HighlightMuscleZone.GLUTES),
                secondary = setOf(HighlightMuscleZone.HAMSTRINGS)
            )
        }
        ExerciseMotionType.LEG_CURL -> MuscleHighlightSpec(
            primary = setOf(HighlightMuscleZone.HAMSTRINGS),
            secondary = setOf(HighlightMuscleZone.GLUTES, HighlightMuscleZone.CALVES)
        )
        ExerciseMotionType.DEADLIFT_HINGE -> when (targetMuscle) {
            MuscleGroup.HAMSTRINGS -> MuscleHighlightSpec(
                primary = setOf(HighlightMuscleZone.HAMSTRINGS),
                secondary = setOf(HighlightMuscleZone.GLUTES, HighlightMuscleZone.LATS_BACK)
            )
            MuscleGroup.GLUTES -> MuscleHighlightSpec(
                primary = setOf(HighlightMuscleZone.GLUTES),
                secondary = setOf(HighlightMuscleZone.HAMSTRINGS)
            )
            else -> MuscleHighlightSpec(
                primary = setOf(HighlightMuscleZone.HAMSTRINGS, HighlightMuscleZone.GLUTES),
                secondary = setOf(HighlightMuscleZone.LATS_BACK, HighlightMuscleZone.QUADS)
            )
        }
        ExerciseMotionType.HIP_THRUST -> MuscleHighlightSpec(
            primary = setOf(HighlightMuscleZone.GLUTES),
            secondary = setOf(HighlightMuscleZone.HAMSTRINGS, HighlightMuscleZone.CORE)
        )
        ExerciseMotionType.CALF_RAISE -> MuscleHighlightSpec(
            primary = setOf(HighlightMuscleZone.CALVES),
            secondary = emptySet()
        )
        ExerciseMotionType.PLANK_HOLD,
        ExerciseMotionType.CORE_CRUNCH -> MuscleHighlightSpec(
            primary = setOf(HighlightMuscleZone.CORE),
            secondary = setOf(HighlightMuscleZone.SHOULDERS)
        )
        ExerciseMotionType.CARDIO_STRIDE -> MuscleHighlightSpec(
            primary = setOf(HighlightMuscleZone.QUADS, HighlightMuscleZone.CALVES),
            secondary = setOf(HighlightMuscleZone.GLUTES, HighlightMuscleZone.CORE)
        )
        ExerciseMotionType.FULL_BODY_EXPLOSIVE -> MuscleHighlightSpec(
            primary = setOf(HighlightMuscleZone.QUADS, HighlightMuscleZone.SHOULDERS),
            secondary = setOf(HighlightMuscleZone.GLUTES, HighlightMuscleZone.CORE)
        )
    }
}

class ToonBodyPalette(
    val isDark: Boolean,
    val accent: Color,
    val secondaryAccent: Color,
    val skin: Color,
    val skinShadow: Color,
    val outline: Color,
    val shorts: Color,
    val shortsTrim: Color,
    val sneaker: Color,
    val sneakerSole: Color,
    val hair: Color,
    val propMetal: Color,
    val propPad: Color,
    val propShadow: Color
) {
    companion object {
        fun from(
            isDark: Boolean,
            accentColor: Color,
            secondaryAccent: Color,
            propColor: Color
        ): ToonBodyPalette {
            return if (isDark) {
                ToonBodyPalette(
                    isDark = true,
                    accent = accentColor,
                    secondaryAccent = secondaryAccent,
                    skin = Color(0xFFD0D6DE),
                    skinShadow = Color(0xFF96A0AE),
                    outline = Color(0xFF141820),
                    shorts = Color(0xFF282E38),
                    shortsTrim = Color(0xFF454E5E),
                    sneaker = Color(0xFF2E3440),
                    sneakerSole = Color(0xFFBAC2CE),
                    hair = Color(0xFF2B303A),
                    propMetal = Color(0xFF8C95A4),
                    propPad = Color(0xFF232833),
                    propShadow = Color.Black.copy(alpha = 0.44f)
                )
            } else {
                ToonBodyPalette(
                    isDark = false,
                    accent = accentColor,
                    secondaryAccent = secondaryAccent,
                    skin = Color(0xFFD4DAE2),
                    skinShadow = Color(0xFF9EA7B5),
                    outline = Color(0xFF1D222C),
                    shorts = Color(0xFF2C323D),
                    shortsTrim = Color(0xFF4A5363),
                    sneaker = Color(0xFF343B47),
                    sneakerSole = Color(0xFFDCE1E8),
                    hair = Color(0xFF2A2F3A),
                    propMetal = Color(0xFF6B7280),
                    propPad = Color(0xFF323846),
                    propShadow = Color.Black.copy(alpha = 0.14f)
                )
            }
        }
    }
}

internal fun MuscleHighlightSpec.intensityFor(
    zone: HighlightMuscleZone,
    repIntensity: Float
): Float = when {
    primary.contains(zone) -> (0.45f + 0.55f * repIntensity).coerceIn(0.45f, 1f)
    secondary.contains(zone) -> (0.18f + 0.24f * repIntensity).coerceIn(0.18f, 0.42f)
    else -> 0f
}

internal fun DrawScope.drawFloorShadow(
    centerX: Float,
    floorY: Float,
    widthPx: Float,
    color: Color
) {
    if (widthPx <= 1f) return
    val shadowRadius = (widthPx * 0.55f).coerceAtLeast(1f)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(color, Color.Transparent),
            center = Offset(centerX, floorY),
            radius = shadowRadius
        ),
        topLeft = Offset(centerX - widthPx * 0.5f, floorY - 4.5.dp.toPx()),
        size = Size(widthPx, 9.dp.toPx())
    )
}

internal fun DrawScope.drawGymBenchProp(
    leftX: Float,
    rightX: Float,
    topY: Float,
    floorY: Float,
    palette: ToonBodyPalette
) {
    val w = size.width
    val h = size.height
    val lx = w * leftX
    val rx = w * rightX
    val ty = h * topY
    val fy = h * floorY
    val legStroke = 4.dp.toPx()

    // Legs & floor feet
    drawLine(palette.outline, Offset(lx + 10.dp.toPx(), ty + 6.dp.toPx()), Offset(lx + 10.dp.toPx(), fy), strokeWidth = legStroke + 2.5.dp.toPx(), cap = StrokeCap.Round)
    drawLine(palette.propMetal, Offset(lx + 10.dp.toPx(), ty + 6.dp.toPx()), Offset(lx + 10.dp.toPx(), fy), strokeWidth = legStroke, cap = StrokeCap.Round)
    drawLine(palette.outline, Offset(rx - 10.dp.toPx(), ty + 6.dp.toPx()), Offset(rx - 10.dp.toPx(), fy), strokeWidth = legStroke + 2.5.dp.toPx(), cap = StrokeCap.Round)
    drawLine(palette.propMetal, Offset(rx - 10.dp.toPx(), ty + 6.dp.toPx()), Offset(rx - 10.dp.toPx(), fy), strokeWidth = legStroke, cap = StrokeCap.Round)

    // Upholstered pad with outline & top cushion highlight
    val padH = 9.5.dp.toPx()
    drawRoundRect(
        color = palette.propPad,
        topLeft = Offset(lx, ty - padH * 0.45f),
        size = Size(rx - lx, padH),
        cornerRadius = CornerRadius(4.5.dp.toPx())
    )
    drawRoundRect(
        color = palette.outline,
        topLeft = Offset(lx, ty - padH * 0.45f),
        size = Size(rx - lx, padH),
        cornerRadius = CornerRadius(4.5.dp.toPx()),
        style = Stroke(width = 1.8.dp.toPx())
    )
    drawLine(
        color = Color.White.copy(alpha = 0.14f),
        start = Offset(lx + 5.dp.toPx(), ty - padH * 0.22f),
        end = Offset(rx - 5.dp.toPx(), ty - padH * 0.22f),
        strokeWidth = 1.5.dp.toPx(),
        cap = StrokeCap.Round
    )
}

internal fun DrawScope.drawOlympicBarbell(
    center: Offset,
    palette: ToonBodyPalette,
    plateRadiusDp: Float = 12f,
    tiltedAngle: Float = 0f,
    showBarHalfDp: Float = 24f
) {
    val r = plateRadiusDp.dp.toPx()
    val rad = tiltedAngle * (PI.toFloat() / 180f)
    val dx = cos(rad)
    val dy = sin(rad)
    val barHalf = showBarHalfDp.dp.toPx()
    val p1 = Offset(center.x - dx * barHalf, center.y - dy * barHalf)
    val p2 = Offset(center.x + dx * barHalf, center.y + dy * barHalf)

    // Chrome barbell shaft with comic outline
    drawLine(palette.outline, p1, p2, strokeWidth = 5.5.dp.toPx(), cap = StrokeCap.Round)
    drawLine(Color(0xFFB4BCCB), p1, p2, strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)

    // Bumper plate outer rubber + outline + inner accent ring + steel hub
    drawCircle(color = Color(0xFF1D2230), radius = r, center = center)
    drawCircle(color = palette.outline, radius = r, center = center, style = Stroke(width = 2.dp.toPx()))
    drawCircle(color = Color(0xFF565E6E), radius = r * 0.72f, center = center, style = Stroke(width = 2.dp.toPx()))
    drawCircle(color = Color(0xFFD0D7E3), radius = r * 0.28f, center = center)
    drawCircle(color = palette.outline, radius = r * 0.28f, center = center, style = Stroke(width = 1.2.dp.toPx()))
}

internal fun DrawScope.drawHexDumbbell(
    center: Offset,
    palette: ToonBodyPalette,
    scale: Float = 1f
) {
    val wPx = 21.dp.toPx() * scale
    val hPx = 11.dp.toPx() * scale
    val plateW = 6.5.dp.toPx() * scale

    // Knurled steel handle bar
    drawLine(
        color = palette.outline,
        start = Offset(center.x - wPx * 0.42f, center.y),
        end = Offset(center.x + wPx * 0.42f, center.y),
        strokeWidth = 4.2.dp.toPx() * scale
    )
    drawLine(
        color = Color(0xFFBFC7D5),
        start = Offset(center.x - wPx * 0.42f, center.y),
        end = Offset(center.x + wPx * 0.42f, center.y),
        strokeWidth = 2.4.dp.toPx() * scale
    )

    // Left & Right Hex Heads with accent stripe
    listOf(center.x - wPx * 0.5f, center.x + wPx * 0.5f - plateW).forEach { leftEdge ->
        drawRoundRect(
            color = Color(0xFF232938),
            topLeft = Offset(leftEdge, center.y - hPx * 0.5f),
            size = Size(plateW, hPx),
            cornerRadius = CornerRadius(2.5.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFF4B5363),
            topLeft = Offset(leftEdge + 1.3.dp.toPx(), center.y - hPx * 0.28f),
            size = Size((plateW - 2.6.dp.toPx()).coerceAtLeast(1.5f), hPx * 0.56f),
            cornerRadius = CornerRadius(1.2.dp.toPx())
        )
        drawRoundRect(
            color = palette.outline,
            topLeft = Offset(leftEdge, center.y - hPx * 0.5f),
            size = Size(plateW, hPx),
            cornerRadius = CornerRadius(2.5.dp.toPx()),
            style = Stroke(width = 1.6.dp.toPx())
        )
    }
}

/**
 * Draws a sculpted cartoon bodybuilder limb segment with tapered muscular curvature,
 * bold comic outline, cel shading, optional athletic clothing fill, and anatomical muscle pulse.
 */
internal fun DrawScope.drawSculptedLimb(
    start: Offset,
    end: Offset,
    startWidthDp: Float,
    midBulgeWidthDp: Float,
    endWidthDp: Float,
    palette: ToonBodyPalette,
    bulgeSideSign: Float = 1f,
    isShortsUpper: Boolean = false,
    muscleHighlightIntensity: Float = 0f,
    isBackgroundLimb: Boolean = false
) {
    val dx = end.x - start.x
    val dy = end.y - start.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val ux = dx / len
    val uy = dy / len
    // Unit normal vector
    val nx = -uy
    val ny = ux

    val flexScale = 1f + muscleHighlightIntensity * 0.14f
    val r0 = (startWidthDp * 0.5f).dp.toPx()
    val rMidOuter = (midBulgeWidthDp * 0.5f * flexScale).dp.toPx()
    val rMidInner = (midBulgeWidthDp * 0.42f).dp.toPx()
    val r1 = (endWidthDp * 0.5f).dp.toPx()

    val sA = Offset(start.x + nx * r0, start.y + ny * r0)
    val sB = Offset(start.x - nx * r0, start.y - ny * r0)
    val eA = Offset(end.x + nx * r1, end.y + ny * r1)
    val eB = Offset(end.x - nx * r1, end.y - ny * r1)

    val midCenter = Offset(start.x + dx * 0.44f, start.y + dy * 0.44f)
    val cA = Offset(
        midCenter.x + nx * (if (bulgeSideSign >= 0f) rMidOuter else rMidInner) * 1.15f,
        midCenter.y + ny * (if (bulgeSideSign >= 0f) rMidOuter else rMidInner) * 1.15f
    )
    val cB = Offset(
        midCenter.x - nx * (if (bulgeSideSign < 0f) rMidOuter else rMidInner) * 1.15f,
        midCenter.y - ny * (if (bulgeSideSign < 0f) rMidOuter else rMidInner) * 1.15f
    )

    val limbPath = Path().apply {
        moveTo(sA.x, sA.y)
        quadraticTo(cA.x, cA.y, eA.x, eA.y)
        lineTo(eB.x, eB.y)
        quadraticTo(cB.x, cB.y, sB.x, sB.y)
        close()
    }

    val baseFill = when {
        isShortsUpper && isBackgroundLimb -> palette.shorts.copy(alpha = 0.78f)
        isShortsUpper -> palette.shorts
        isBackgroundLimb -> palette.skinShadow
        else -> palette.skin
    }

    // Round end-caps so joints blend seamlessly
    drawCircle(color = baseFill, radius = r0, center = start)
    drawCircle(color = if (isShortsUpper && !isBackgroundLimb) palette.skin else baseFill, radius = r1, center = end)

    drawPath(path = limbPath, color = baseFill)

    // Compression shorts thigh cuff when segment represents upper leg
    if (isShortsUpper) {
        val shortsSplit = Offset(start.x + dx * 0.68f, start.y + dy * 0.68f)
        val rKneeSkin = r1 + (rMidOuter - r1) * 0.35f
        val skinKneePath = Path().apply {
            val kA = Offset(shortsSplit.x + nx * rKneeSkin, shortsSplit.y + ny * rKneeSkin)
            val kB = Offset(shortsSplit.x - nx * rKneeSkin, shortsSplit.y - ny * rKneeSkin)
            moveTo(kA.x, kA.y)
            lineTo(eA.x, eA.y)
            lineTo(eB.x, eB.y)
            lineTo(kB.x, kB.y)
            close()
        }
        drawPath(path = skinKneePath, color = if (isBackgroundLimb) palette.skinShadow else palette.skin)
        drawLine(
            color = palette.shortsTrim,
            start = Offset(shortsSplit.x + nx * rKneeSkin, shortsSplit.y + ny * rKneeSkin),
            end = Offset(shortsSplit.x - nx * rKneeSkin, shortsSplit.y - ny * rKneeSkin),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // Cel shadow edge on non-bulge side for comic depth
    if (!isBackgroundLimb && !isShortsUpper) {
        drawLine(
            color = palette.skinShadow.copy(alpha = 0.52f),
            start = Offset(start.x + dx * 0.14f - nx * r0 * 0.55f, start.y + dy * 0.14f - ny * r0 * 0.55f),
            end = Offset(start.x + dx * 0.82f - nx * r1 * 0.55f, start.y + dy * 0.82f - ny * r1 * 0.55f),
            strokeWidth = (startWidthDp * 0.18f).dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // Glowing Target Muscle Overlay (on muscle belly)
    if (muscleHighlightIntensity > 0.05f && !isBackgroundLimb) {
        val muscleCenter = Offset(
            start.x + dx * 0.44f + nx * (rMidOuter * 0.28f * bulgeSideSign),
            start.y + dy * 0.44f + ny * (rMidOuter * 0.28f * bulgeSideSign)
        )
        val glowRad = (midBulgeWidthDp * 0.95f).dp.toPx() + 5.dp.toPx() * muscleHighlightIntensity
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.accent.copy(alpha = (0.48f * muscleHighlightIntensity).coerceIn(0.14f, 0.55f)),
                    Color.Transparent
                ),
                center = muscleCenter,
                radius = glowRad
            ),
            radius = glowRad,
            center = muscleCenter
        )
        // Anatomical muscle belly patch
        val bellyLen = len * 0.30f
        val bellyA = Offset(muscleCenter.x - ux * bellyLen * 0.55f, muscleCenter.y - uy * bellyLen * 0.55f)
        val bellyB = Offset(muscleCenter.x + ux * bellyLen * 0.55f, muscleCenter.y + uy * bellyLen * 0.55f)
        drawLine(
            color = palette.accent.copy(alpha = (0.36f + 0.52f * muscleHighlightIntensity).coerceIn(0.32f, 0.88f)),
            start = bellyA,
            end = bellyB,
            strokeWidth = (midBulgeWidthDp * 0.52f).dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // Bold crisp comic outline ONLY along the outer muscular contours (no cross-bar seams at joints)
    val outlineStroke = if (isBackgroundLimb) 1.5.dp.toPx() else 2.1.dp.toPx()
    val sideEdgeA = Path().apply {
        moveTo(sA.x, sA.y)
        quadraticTo(cA.x, cA.y, eA.x, eA.y)
    }
    val sideEdgeB = Path().apply {
        moveTo(sB.x, sB.y)
        quadraticTo(cB.x, cB.y, eB.x, eB.y)
    }
    drawPath(
        path = sideEdgeA,
        color = palette.outline,
        style = Stroke(width = outlineStroke, join = StrokeJoin.Round, cap = StrokeCap.Round)
    )
    drawPath(
        path = sideEdgeB,
        color = palette.outline,
        style = Stroke(width = outlineStroke, join = StrokeJoin.Round, cap = StrokeCap.Round)
    )
}

internal fun DrawScope.drawShoulderDeltCap(
    center: Offset,
    radiusDp: Float,
    palette: ToonBodyPalette,
    highlightIntensity: Float,
    isBackground: Boolean = false
) {
    val r = (radiusDp * (1f + highlightIntensity * 0.1f)).dp.toPx()
    val baseFill = if (isBackground) palette.skinShadow else palette.skin
    drawCircle(color = baseFill, radius = r, center = center)

    if (highlightIntensity > 0.05f && !isBackground) {
        val glowR = r * 2.1f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.accent.copy(alpha = (0.46f * highlightIntensity).coerceIn(0.14f, 0.55f)),
                    Color.Transparent
                ),
                center = center,
                radius = glowR
            ),
            radius = glowR,
            center = center
        )
        drawCircle(
            color = palette.accent.copy(alpha = (0.42f + 0.48f * highlightIntensity).coerceIn(0.35f, 0.88f)),
            radius = r * 0.72f,
            center = center
        )
    }
    // Draw only top/outer dome arc so the deltoid blends seamlessly into chest & upper arm without a ring sticker seam
    drawArc(
        color = palette.outline,
        startAngle = 195f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(center.x - r, center.y - r),
        size = Size(r * 2f, r * 2f),
        style = Stroke(width = if (isBackground) 1.5.dp.toPx() else 2.dp.toPx(), cap = StrokeCap.Round)
    )
}

internal fun DrawScope.drawToonHead(
    center: Offset,
    palette: ToonBodyPalette,
    facingRight: Boolean = true,
    neckAnchor: Offset? = null,
    frontFacing: Boolean = false
) {
    val r = 10.6.dp.toPx()

    // Muscular neck & trap bridge
    if (neckAnchor != null) {
        drawLine(
            color = palette.outline,
            start = center,
            end = neckAnchor,
            strokeWidth = 11.6.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = palette.skinShadow,
            start = center,
            end = neckAnchor,
            strokeWidth = 8.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // Face / skull fill + jaw shadow
    drawCircle(color = palette.skin, radius = r, center = center)
    drawCircle(
        color = palette.skinShadow.copy(alpha = 0.45f),
        radius = r * 0.88f,
        center = Offset(center.x + (if (facingRight) -1.dp.toPx() else 1.dp.toPx()), center.y + 1.2.dp.toPx())
    )
    drawCircle(color = palette.skin, radius = r * 0.76f, center = Offset(center.x, center.y - 1.dp.toPx()))

    // Stylized athletic hair + sweat headband
    if (frontFacing) {
        drawArc(
            color = palette.hair,
            startAngle = 195f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(center.x - r * 0.96f, center.y - r * 1.02f),
            size = Size(r * 1.92f, r * 1.5f),
            style = Stroke(width = 4.6.dp.toPx(), cap = StrokeCap.Round)
        )
        // Subtle dark athletic hair trim
        drawLine(
            color = palette.shortsTrim,
            start = Offset(center.x - r * 0.88f, center.y - r * 0.34f),
            end = Offset(center.x + r * 0.88f, center.y - r * 0.34f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    } else {
        val startAngle = if (facingRight) 160f else 205f
        val sweep = 175f
        drawArc(
            color = palette.hair,
            startAngle = startAngle,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = Offset(center.x - r * 0.95f, center.y - r * 0.98f),
            size = Size(r * 1.9f, r * 1.65f),
            style = Stroke(width = 4.8.dp.toPx(), cap = StrokeCap.Round)
        )
        // Determined brow/eye dot + headband
        val dir = if (facingRight) 1f else -1f
        drawLine(
            color = palette.shortsTrim,
            start = Offset(center.x - r * 0.82f, center.y - r * 0.28f),
            end = Offset(center.x + r * 0.82f, center.y - r * 0.28f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(
            color = palette.outline,
            radius = 1.6.dp.toPx(),
            center = Offset(center.x + dir * r * 0.45f, center.y - r * 0.02f)
        )
    }

    // Crisp comic head outline
    drawCircle(
        color = palette.outline,
        radius = r,
        center = center,
        style = Stroke(width = 2.2.dp.toPx())
    )
}

internal fun DrawScope.drawGrippingFist(
    center: Offset,
    palette: ToonBodyPalette
) {
    val r = 4.5.dp.toPx()
    drawCircle(color = palette.skin, radius = r, center = center)
    drawCircle(color = palette.outline, radius = r, center = center, style = Stroke(width = 1.8.dp.toPx()))
}

internal fun DrawScope.drawGymSneaker(
    ankle: Offset,
    facingRight: Boolean,
    palette: ToonBodyPalette,
    isBackground: Boolean = false
) {
    val dir = if (facingRight) 1f else -1f
    val len = 14.dp.toPx()
    val heelOffset = if (facingRight) -4.dp.toPx() else -10.dp.toPx()
    val topY = ankle.y - 4.dp.toPx()
    val shoeH = 8.5.dp.toPx()

    // Upper sneaker
    drawRoundRect(
        color = if (isBackground) palette.sneaker.copy(alpha = 0.72f) else palette.sneaker,
        topLeft = Offset(ankle.x + heelOffset, topY),
        size = Size(len, shoeH),
        cornerRadius = CornerRadius(3.5.dp.toPx())
    )
    // White athletic midsole
    drawRoundRect(
        color = if (isBackground) palette.sneakerSole.copy(alpha = 0.7f) else palette.sneakerSole,
        topLeft = Offset(ankle.x + heelOffset, topY + shoeH - 3.dp.toPx()),
        size = Size(len, 3.dp.toPx()),
        cornerRadius = CornerRadius(1.5.dp.toPx())
    )
    // Neutral sneaker stripe
    drawLine(
        color = Color(0xFF6B7484),
        start = Offset(ankle.x + dir * 1.dp.toPx(), topY + 2.5.dp.toPx()),
        end = Offset(ankle.x + dir * 5.dp.toPx(), topY + 4.dp.toPx()),
        strokeWidth = 1.8.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawRoundRect(
        color = palette.outline,
        topLeft = Offset(ankle.x + heelOffset, topY),
        size = Size(len, shoeH),
        cornerRadius = CornerRadius(3.5.dp.toPx()),
        style = Stroke(width = 1.6.dp.toPx())
    )
}

/**
 * Draws a broad, V-taper muscular side-view bodybuilder torso with ribcage/pec depth,
 * tapered waist, athletic compression shorts at the pelvis, and glowing Chest / Back / Core / Glute plates.
 */
internal fun DrawScope.drawToonSideTorso(
    shoulder: Offset,
    hip: Offset,
    facingRight: Boolean,
    palette: ToonBodyPalette,
    highlights: MuscleHighlightSpec,
    repIntensity: Float
) {
    val dx = hip.x - shoulder.x
    val dy = hip.y - shoulder.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val ux = dx / len
    val uy = dy / len

    // Front vector points toward facing direction; ensure chest faces +facingRight even when torso is horizontal
    val rawNx = -uy
    val rawNy = ux
    val dirSign = if (facingRight) 1f else -1f
    val dotWithFacing = rawNx * dirSign
    val fx: Float
    val fy: Float
    if (abs(dotWithFacing) > 0.25f) {
        val flip = if (dotWithFacing >= 0f) 1f else -1f
        fx = rawNx * flip
        fy = rawNy * flip
    } else {
        // Horizontal bench press / plank: chest points upward (-Y for supine bench press, downward +Y for plank/pushup handled via vertical check)
        val chestUp = rawNy
        val flip = if (chestUp <= 0f) 1f else -1f
        fx = rawNx * flip
        fy = rawNy * flip
    }

    val chestFwd = 15.dp.toPx()
    val backDepth = 10.5.dp.toPx()
    val waistFwd = 7.4.dp.toPx()
    val waistBack = 7.8.dp.toPx()
    val hipFwd = 9.2.dp.toPx()
    val hipBack = 11.2.dp.toPx()

    val shFront = Offset(shoulder.x + fx * chestFwd, shoulder.y + fy * chestFwd)
    val shBack = Offset(shoulder.x - fx * backDepth, shoulder.y - fy * backDepth)
    val waistPt = Offset(shoulder.x + dx * 0.66f, shoulder.y + dy * 0.66f)
    val waistF = Offset(waistPt.x + fx * waistFwd, waistPt.y + fy * waistFwd)
    val waistB = Offset(waistPt.x - fx * waistBack, waistPt.y - fy * waistBack)
    val hipF = Offset(hip.x + fx * hipFwd, hip.y + fy * hipFwd)
    val hipB = Offset(hip.x - fx * hipBack, hip.y - fy * hipBack)
    val pelvisRoundEnd = Offset(hip.x + ux * 6.dp.toPx(), hip.y + uy * 6.dp.toPx())

    // Heroic ribcage & V-taper side-view torso
    val chestMid = Offset(shoulder.x + dx * 0.25f + fx * (chestFwd * 1.06f), shoulder.y + dy * 0.25f + fy * (chestFwd * 1.06f))
    val torsoPath = Path().apply {
        moveTo(shFront.x, shFront.y)
        quadraticTo(chestMid.x, chestMid.y, waistF.x, waistF.y)
        lineTo(hipF.x, hipF.y)
        quadraticTo(pelvisRoundEnd.x, pelvisRoundEnd.y, hipB.x, hipB.y)
        lineTo(waistB.x, waistB.y)
        quadraticTo(shoulder.x + dx * 0.30f - fx * (backDepth * 1.08f), shoulder.y + dy * 0.30f - fy * (backDepth * 1.08f), shBack.x, shBack.y)
        quadraticTo(shoulder.x + fx * 2.dp.toPx() - ux * 5.dp.toPx(), shoulder.y + fy * 2.dp.toPx() - uy * 5.dp.toPx(), shFront.x, shFront.y)
        close()
    }
    drawPath(path = torsoPath, color = palette.skin)

    // Cel shadow along posterior back/ribs
    val backShade = Path().apply {
        val midF = Offset((shFront.x + shBack.x) * 0.5f, (shFront.y + shBack.y) * 0.5f)
        moveTo(midF.x, midF.y)
        lineTo(hip.x, hip.y)
        lineTo(hipB.x, hipB.y)
        lineTo(shBack.x, shBack.y)
        close()
    }
    drawPath(path = backShade, color = palette.skinShadow.copy(alpha = 0.45f))

    // Shorts pelvis waistband & rounded hip cup
    val shortsTopPt = Offset(shoulder.x + dx * 0.72f, shoulder.y + dy * 0.72f)
    val shortsPath = Path().apply {
        val stF = Offset(shortsTopPt.x + fx * (hipFwd - 1.dp.toPx()), shortsTopPt.y + fy * (hipFwd - 1.dp.toPx()))
        val stB = Offset(shortsTopPt.x - fx * (hipBack - 0.5.dp.toPx()), shortsTopPt.y - fy * (hipBack - 0.5.dp.toPx()))
        moveTo(stF.x, stF.y)
        lineTo(hipF.x, hipF.y)
        quadraticTo(pelvisRoundEnd.x, pelvisRoundEnd.y, hipB.x, hipB.y)
        lineTo(stB.x, stB.y)
        close()
    }
    drawPath(path = shortsPath, color = palette.shorts)
    drawLine(
        color = palette.shortsTrim,
        start = Offset(shortsTopPt.x + fx * (hipFwd - 1.dp.toPx()), shortsTopPt.y + fy * (hipFwd - 1.dp.toPx())),
        end = Offset(shortsTopPt.x - fx * (hipBack - 0.5.dp.toPx()), shortsTopPt.y - fy * (hipBack - 0.5.dp.toPx())),
        strokeWidth = 2.dp.toPx()
    )

    // Anatomical Target Muscle Plates on Side Torso:
    fun drawZoneGlow(zoneCenter: Offset, radiusDp: Float, intensity: Float) {
        if (intensity <= 0.05f) return
        val rad = radiusDp.dp.toPx() + 6.dp.toPx() * intensity
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.accent.copy(alpha = (0.50f * intensity).coerceIn(0.15f, 0.58f)), Color.Transparent),
                center = zoneCenter,
                radius = rad
            ),
            radius = rad,
            center = zoneCenter
        )
        drawCircle(
            color = palette.accent.copy(alpha = (0.42f + 0.50f * intensity).coerceIn(0.35f, 0.88f)),
            radius = (radiusDp * 0.55f).dp.toPx(),
            center = zoneCenter
        )
    }

    // Chest Pec Plate
    val chestIntensity = highlights.intensityFor(HighlightMuscleZone.CHEST, repIntensity)
    val pecCenter = Offset(shoulder.x + dx * 0.24f + fx * 6.5.dp.toPx(), shoulder.y + dy * 0.24f + fy * 6.5.dp.toPx())
    drawZoneGlow(pecCenter, 12f, chestIntensity)

    // Back / Lat Wing
    val backIntensity = highlights.intensityFor(HighlightMuscleZone.LATS_BACK, repIntensity)
    val latCenter = Offset(shoulder.x + dx * 0.30f - fx * 4.5.dp.toPx(), shoulder.y + dy * 0.30f - fy * 4.5.dp.toPx())
    drawZoneGlow(latCenter, 13f, backIntensity)

    // Core / Abs
    val coreIntensity = highlights.intensityFor(HighlightMuscleZone.CORE, repIntensity)
    val coreCenter = Offset(shoulder.x + dx * 0.54f + fx * 4.dp.toPx(), shoulder.y + dy * 0.54f + fy * 4.dp.toPx())
    drawZoneGlow(coreCenter, 12f, coreIntensity)

    // Glutes
    val gluteIntensity = highlights.intensityFor(HighlightMuscleZone.GLUTES, repIntensity)
    val gluteCenter = Offset(hip.x - fx * 6.dp.toPx(), hip.y - fy * 6.dp.toPx())
    drawZoneGlow(gluteCenter, 11f, gluteIntensity)

    // Subtle pec line definition + comic torso outline
    drawLine(
        color = palette.outline.copy(alpha = 0.45f),
        start = Offset(shoulder.x + dx * 0.32f + fx * 2.dp.toPx(), shoulder.y + dy * 0.32f + fy * 2.dp.toPx()),
        end = Offset(shoulder.x + dx * 0.32f + fx * 11.dp.toPx(), shoulder.y + dy * 0.32f + fy * 11.dp.toPx()),
        strokeWidth = 1.4.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawPath(
        path = torsoPath,
        color = palette.outline,
        style = Stroke(width = 2.2.dp.toPx(), join = StrokeJoin.Round)
    )
}

/**
 * Draws a front-facing V-taper bodybuilder torso (used for Chest Fly, Pull-Ups, and Lateral Raises)
 * with sculpted traps, wide lats, bilateral pecs, abs, compression shorts, and glowing target zones.
 */
internal fun DrawScope.drawToonFrontTorso(
    lShoulder: Offset,
    rShoulder: Offset,
    hip: Offset,
    palette: ToonBodyPalette,
    highlights: MuscleHighlightSpec,
    repIntensity: Float
) {
    val midShoulder = Offset((lShoulder.x + rShoulder.x) * 0.5f, (lShoulder.y + rShoulder.y) * 0.5f)
    val torsoDy = hip.y - midShoulder.y
    val shoulderSpan = abs(rShoulder.x - lShoulder.x)
    val waistHalf = (shoulderSpan * 0.29f).coerceAtLeast(8.5.dp.toPx())
    val hipHalf = (shoulderSpan * 0.34f).coerceAtLeast(10.dp.toPx())
    val latFlare = (shoulderSpan * 0.44f).coerceAtLeast(13.dp.toPx())

    val lArmpit = Offset(midShoulder.x - latFlare, midShoulder.y + torsoDy * 0.26f)
    val rArmpit = Offset(midShoulder.x + latFlare, midShoulder.y + torsoDy * 0.26f)
    val lWaist = Offset(hip.x - waistHalf, midShoulder.y + torsoDy * 0.73f)
    val rWaist = Offset(hip.x + waistHalf, midShoulder.y + torsoDy * 0.73f)
    val lHipOut = Offset(hip.x - hipHalf, hip.y)
    val rHipOut = Offset(hip.x + hipHalf, hip.y)
    val crotchCenter = Offset(hip.x, hip.y + 6.5.dp.toPx())

    // Heroic athletic V-taper torso path with curved trapezius & sculpted waist
    val vTorso = Path().apply {
        moveTo(lShoulder.x, lShoulder.y - 2.dp.toPx())
        quadraticTo(midShoulder.x - shoulderSpan * 0.22f, midShoulder.y - 6.dp.toPx(), midShoulder.x, midShoulder.y - 7.dp.toPx())
        quadraticTo(midShoulder.x + shoulderSpan * 0.22f, midShoulder.y - 6.dp.toPx(), rShoulder.x, rShoulder.y - 2.dp.toPx())
        lineTo(rArmpit.x, rArmpit.y)
        quadraticTo(rWaist.x + 1.5.dp.toPx(), rWaist.y - 4.dp.toPx(), rWaist.x, rWaist.y)
        lineTo(rHipOut.x, rHipOut.y)
        quadraticTo(crotchCenter.x, crotchCenter.y + 1.5.dp.toPx(), lHipOut.x, lHipOut.y)
        lineTo(lWaist.x, lWaist.y)
        quadraticTo(lWaist.x - 1.5.dp.toPx(), lWaist.y - 4.dp.toPx(), lArmpit.x, lArmpit.y)
        close()
    }
    drawPath(path = vTorso, color = palette.skin)

    // Oblique cel shadow on torso edges for comic muscle depth
    val rightCel = Path().apply {
        moveTo(rArmpit.x, rArmpit.y)
        lineTo(rWaist.x, rWaist.y)
        lineTo(rWaist.x - 4.dp.toPx(), rWaist.y)
        lineTo(rArmpit.x - 5.dp.toPx(), rArmpit.y)
        close()
    }
    drawPath(path = rightCel, color = palette.skinShadow.copy(alpha = 0.35f))

    // Contoured athletic compression trunks (tapered V-cut instead of blocky rectangle)
    val shortsPath = Path().apply {
        moveTo(lWaist.x, lWaist.y)
        lineTo(rWaist.x, rWaist.y)
        lineTo(rHipOut.x, rHipOut.y + 2.dp.toPx())
        quadraticTo(crotchCenter.x, crotchCenter.y + 2.dp.toPx(), lHipOut.x, lHipOut.y + 2.dp.toPx())
        close()
    }
    drawPath(path = shortsPath, color = palette.shorts)
    drawLine(
        color = palette.shortsTrim,
        start = lWaist,
        end = rWaist,
        strokeWidth = 2.dp.toPx()
    )

    // Sculpted Pec & Ab lines
    val pecY = midShoulder.y + torsoDy * 0.28f
    val pecW = shoulderSpan * 0.34f
    val pecH = torsoDy * 0.17f

    val chestInt = highlights.intensityFor(HighlightMuscleZone.CHEST, repIntensity)
    val latInt = highlights.intensityFor(HighlightMuscleZone.LATS_BACK, repIntensity)
    val coreInt = highlights.intensityFor(HighlightMuscleZone.CORE, repIntensity)

    // Bilateral Pec Plates
    listOf(-1f, 1f).forEach { side ->
        val cx = midShoulder.x + side * pecW * 0.56f
        if (chestInt > 0.05f && pecW > 0.5f) {
            val pecGlowRadius = (pecW * 1.15f).coerceAtLeast(1f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.accent.copy(alpha = (0.48f * chestInt).coerceIn(0.14f, 0.58f)), Color.Transparent),
                    center = Offset(cx, pecY),
                    radius = pecGlowRadius
                ),
                radius = pecGlowRadius,
                center = Offset(cx, pecY)
            )
            drawRoundRect(
                color = palette.accent.copy(alpha = (0.38f + 0.50f * chestInt).coerceIn(0.32f, 0.85f)),
                topLeft = Offset(cx - pecW * 0.44f, pecY - pecH * 0.48f),
                size = Size(pecW * 0.88f, pecH),
                cornerRadius = CornerRadius(4.dp.toPx())
            )
        }
        drawArc(
            color = palette.outline.copy(alpha = 0.42f),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - pecW * 0.45f, pecY - pecH * 0.4f),
            size = Size(pecW * 0.9f, pecH * 0.95f),
            style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round)
        )
    }

    // Lat Wings
    if (latInt > 0.05f) {
        listOf(lArmpit, rArmpit).forEach { pit ->
            val latCenter = Offset(pit.x + (if (pit.x < midShoulder.x) 4.dp.toPx() else -4.dp.toPx()), pit.y + torsoDy * 0.14f)
            val rad = 13.dp.toPx() + 6.dp.toPx() * latInt
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.accent.copy(alpha = (0.48f * latInt).coerceIn(0.15f, 0.58f)), Color.Transparent),
                    center = latCenter,
                    radius = rad
                ),
                radius = rad,
                center = latCenter
            )
            drawCircle(
                color = palette.accent.copy(alpha = (0.40f + 0.48f * latInt).coerceIn(0.35f, 0.86f)),
                radius = 5.5.dp.toPx(),
                center = latCenter
            )
        }
    }

    // Core 6-pack zone
    if (coreInt > 0.05f) {
        val corePt = Offset(midShoulder.x, midShoulder.y + torsoDy * 0.52f)
        drawRoundRect(
            color = palette.accent.copy(alpha = (0.36f + 0.50f * coreInt).coerceIn(0.32f, 0.86f)),
            topLeft = Offset(corePt.x - waistHalf * 0.52f, corePt.y - torsoDy * 0.12f),
            size = Size(waistHalf * 1.04f, torsoDy * 0.24f),
            cornerRadius = CornerRadius(4.dp.toPx())
        )
    } else {
        // Subtle 6-pack line definition
        val abTopY = midShoulder.y + torsoDy * 0.42f
        val abBotY = midShoulder.y + torsoDy * 0.65f
        drawLine(
            color = palette.outline.copy(alpha = 0.25f),
            start = Offset(midShoulder.x, abTopY),
            end = Offset(midShoulder.x, abBotY),
            strokeWidth = 1.2.dp.toPx()
        )
    }

    // Bold outline
    drawPath(
        path = vTorso,
        color = palette.outline,
        style = Stroke(width = 2.2.dp.toPx(), join = StrokeJoin.Round)
    )
}
