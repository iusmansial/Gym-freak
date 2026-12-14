package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.MuscleGroup
import kotlin.math.hypot

/**
 * Normalized Bezier segment in [0..1] x [0..1] figure coordinates.
 */
internal sealed interface NormSeg {
    data class Cubic(
        val cx1: Float, val cy1: Float,
        val cx2: Float, val cy2: Float,
        val x: Float, val y: Float
    ) : NormSeg

    data class Line(val x: Float, val y: Float) : NormSeg
}

internal data class NormPoint(val x: Float, val y: Float)

internal data class NormClosedShape(
    val startX: Float,
    val startY: Float,
    val segments: List<NormSeg>,
    val mirror: Boolean = true
) {
    fun toComposePaths(w: Float, h: Float): List<Path> {
        val left = buildPath(w, h, flipX = false)
        return if (mirror) listOf(left, buildPath(w, h, flipX = true)) else listOf(left)
    }

    private fun buildPath(w: Float, h: Float, flipX: Boolean): Path {
        fun px(nx: Float) = (if (flipX) 1f - nx else nx) * w
        fun py(ny: Float) = ny * h
        return Path().apply {
            moveTo(px(startX), py(startY))
            segments.forEach { seg ->
                when (seg) {
                    is NormSeg.Cubic -> cubicTo(
                        px(seg.cx1), py(seg.cy1),
                        px(seg.cx2), py(seg.cy2),
                        px(seg.x), py(seg.y)
                    )
                    is NormSeg.Line -> lineTo(px(seg.x), py(seg.y))
                }
            }
            close()
        }
    }

    fun toHitPolygons(): List<List<NormPoint>> {
        val left = samplePolygon(flipX = false)
        return if (mirror) listOf(left, samplePolygon(flipX = true)) else listOf(left)
    }

    private fun samplePolygon(flipX: Boolean, stepsPerCurve: Int = 7): List<NormPoint> {
        fun fx(nx: Float) = if (flipX) 1f - nx else nx
        val pts = mutableListOf<NormPoint>()
        var curX = fx(startX)
        var curY = startY
        pts += NormPoint(curX, curY)
        segments.forEach { seg ->
            when (seg) {
                is NormSeg.Line -> {
                    curX = fx(seg.x)
                    curY = seg.y
                    pts += NormPoint(curX, curY)
                }
                is NormSeg.Cubic -> {
                    val x0 = curX
                    val y0 = curY
                    val x1 = fx(seg.cx1)
                    val y1 = seg.cy1
                    val x2 = fx(seg.cx2)
                    val y2 = seg.cy2
                    val x3 = fx(seg.x)
                    val y3 = seg.y
                    for (i in 1..stepsPerCurve) {
                        val t = i.toFloat() / stepsPerCurve
                        val mt = 1f - t
                        val px = mt * mt * mt * x0 + 3f * mt * mt * t * x1 + 3f * mt * t * t * x2 + t * t * t * x3
                        val py = mt * mt * mt * y0 + 3f * mt * mt * t * y1 + 3f * mt * t * t * y2 + t * t * t * y3
                        pts += NormPoint(px, py)
                    }
                    curX = x3
                    curY = y3
                }
            }
        }
        return pts
    }

    fun boundsY(): Pair<Float, Float> {
        var minY = startY
        var maxY = startY
        segments.forEach { seg ->
            when (seg) {
                is NormSeg.Line -> {
                    if (seg.y < minY) minY = seg.y
                    if (seg.y > maxY) maxY = seg.y
                }
                is NormSeg.Cubic -> {
                    minY = minOf(minY, seg.cy1, seg.cy2, seg.y)
                    maxY = maxOf(maxY, seg.cy1, seg.cy2, seg.y)
                }
            }
        }
        return minY to maxY
    }
}

internal data class MuscleAnatomyRegion(
    val muscle: MuscleGroup,
    val shapes: List<NormClosedShape>
)

enum class BodyViewSide {
    FRONT,
    BACK
}

/**
 * Palette specifically tuned for the sculpted 3D studio anatomical mannequin
 * in Obsidian Volt (Dark) and Alabaster Studio (Light).
 */
data class AnatomyStudioPalette(
    val isDark: Boolean,
    val stageBackdropCenter: Color,
    val stageBackdropEdge: Color,
    val floorShadow: Color,
    val mannequinTop: Color,
    val mannequinMid: Color,
    val mannequinBottom: Color,
    val mannequinRim: Color,
    val landmarkLine: Color,
    val neutralMuscleTop: Color,
    val neutralMuscleBottom: Color,
    val muscleSeam: Color,
    val muscleTopSpecular: Color,
    val selectedOutline: Color
) {
    companion object {
        fun forTheme(isDark: Boolean, accent: Color): AnatomyStudioPalette = if (isDark) {
            AnatomyStudioPalette(
                isDark = true,
                stageBackdropCenter = Color(0xFF1F2636),
                stageBackdropEdge = Color(0xFF0D1017),
                floorShadow = Color.Black.copy(alpha = 0.56f),
                mannequinTop = Color(0xFF2D354A),
                mannequinMid = Color(0xFF1F2535),
                mannequinBottom = Color(0xFF141824),
                mannequinRim = Color(0xFF5A6888).copy(alpha = 0.54f),
                landmarkLine = Color(0xFF93A2C2).copy(alpha = 0.22f),
                neutralMuscleTop = Color(0xFF3C4660),
                neutralMuscleBottom = Color(0xFF272E41),
                muscleSeam = Color(0xFF0A0D14).copy(alpha = 0.76f),
                muscleTopSpecular = Color.White.copy(alpha = 0.11f),
                selectedOutline = accent
            )
        } else {
            AnatomyStudioPalette(
                isDark = false,
                stageBackdropCenter = Color(0xFFFFFFFF),
                stageBackdropEdge = Color(0xFFEBEAE2),
                floorShadow = Color(0xFF1A1E26).copy(alpha = 0.15f),
                mannequinTop = Color(0xFFEAE9E2),
                mannequinMid = Color(0xFFD9D8CE),
                mannequinBottom = Color(0xFFC5C4B9),
                mannequinRim = Color(0xFF5A5E68).copy(alpha = 0.40f),
                landmarkLine = Color(0xFF4C505B).copy(alpha = 0.23f),
                neutralMuscleTop = Color(0xFFD2D1C6),
                neutralMuscleBottom = Color(0xFFBDBCB0),
                muscleSeam = Color(0xFF4F535E).copy(alpha = 0.38f),
                muscleTopSpecular = Color.White.copy(alpha = 0.34f),
                selectedOutline = accent
            )
        }
    }
}

/**
 * Cached pixel-scaled Compose [Path] geometry for a single figure side so animation frames
 * and mode/selection updates perform zero [Path] allocations.
 */
internal class AnatomyCanvasCache(val side: BodyViewSide) {
    private var cachedWidth: Float = -1f
    private var cachedHeight: Float = -1f

    data class CachedLandmarkPath(val path: Path, val alphaMultiplier: Float)
    data class CachedLandmarkLine(
        val start: Offset,
        val end: Offset,
        val strokeWidthDp: Float,
        val alphaMultiplier: Float
    )
    data class CachedShapeGroup(
        val paths: List<Path>,
        val startY: Float,
        val endY: Float
    )
    data class CachedRegion(
        val muscle: MuscleGroup,
        val shapeGroups: List<CachedShapeGroup>
    )

    var silhouettePath: Path = Path()
        private set
    var landmarkPaths: List<CachedLandmarkPath> = emptyList()
        private set
    var landmarkLines: List<CachedLandmarkLine> = emptyList()
        private set
    var regions: List<CachedRegion> = emptyList()
        private set

    fun ensureBuilt(w: Float, h: Float) {
        if (cachedWidth == w && cachedHeight == h) return
        cachedWidth = w
        cachedHeight = h

        silhouettePath = AnatomicalBodyModel.buildSilhouettePath(w, h)
        val builtPaths = mutableListOf<CachedLandmarkPath>()
        val builtLines = mutableListOf<CachedLandmarkLine>()

        if (side == BodyViewSide.FRONT) {
            // Chin / jaw contour separating face from neck
            builtPaths += CachedLandmarkPath(
                path = Path().apply {
                    moveTo(w * 0.434f, h * 0.118f)
                    cubicTo(w * 0.456f, h * 0.140f, w * 0.480f, h * 0.146f, w * 0.500f, h * 0.146f)
                    cubicTo(w * 0.520f, h * 0.146f, w * 0.544f, h * 0.140f, w * 0.566f, h * 0.118f)
                },
                alphaMultiplier = 1.3f
            )

            // Sternocleidomastoid neck V-lines, clavicles, patella contours & anterior shin ridge
            listOf(false, true).forEach { mirror ->
                fun fx(x: Float) = (if (mirror) 1f - x else x) * w
                builtPaths += CachedLandmarkPath(
                    path = Path().apply {
                        moveTo(fx(0.490f), h * 0.194f)
                        cubicTo(fx(0.436f), h * 0.188f, fx(0.364f), h * 0.186f, fx(0.312f), h * 0.196f)
                    },
                    alphaMultiplier = 1.0f
                )
                builtPaths += CachedLandmarkPath(
                    path = Path().apply {
                        moveTo(fx(0.452f), h * 0.148f)
                        cubicTo(fx(0.466f), h * 0.168f, fx(0.482f), h * 0.182f, fx(0.494f), h * 0.192f)
                    },
                    alphaMultiplier = 0.85f
                )
                // Patella (kneecap) architectural contour
                builtPaths += CachedLandmarkPath(
                    path = Path().apply {
                        moveTo(fx(0.356f), h * 0.720f)
                        cubicTo(fx(0.374f), h * 0.710f, fx(0.398f), h * 0.710f, fx(0.412f), h * 0.722f)
                        cubicTo(fx(0.402f), h * 0.736f, fx(0.372f), h * 0.736f, fx(0.356f), h * 0.720f)
                    },
                    alphaMultiplier = 0.95f
                )
                // Subtle anterior tibia (shinbone) crest distinguishing front lower leg from back
                builtLines += CachedLandmarkLine(
                    start = Offset(fx(0.386f), h * 0.746f),
                    end = Offset(fx(0.384f), h * 0.892f),
                    strokeWidthDp = 0.85f,
                    alphaMultiplier = 0.75f
                )
            }

            // Subtle athletic pelvic/groin contour
            builtPaths += CachedLandmarkPath(
                path = Path().apply {
                    moveTo(w * 0.344f, h * 0.484f)
                    cubicTo(w * 0.394f, h * 0.514f, w * 0.456f, h * 0.538f, w * 0.500f, h * 0.542f)
                    cubicTo(w * 0.544f, h * 0.538f, w * 0.606f, h * 0.514f, w * 0.656f, h * 0.484f)
                },
                alphaMultiplier = 0.85f
            )
        } else {
            // Subtle cervical nape tendon lines (replaces horizontal skull line)
            listOf(false, true).forEach { mirror ->
                fun fx(x: Float) = (if (mirror) 1f - x else x) * w
                builtPaths += CachedLandmarkPath(
                    path = Path().apply {
                        moveTo(fx(0.468f), h * 0.130f)
                        cubicTo(fx(0.474f), h * 0.144f, fx(0.478f), h * 0.154f, fx(0.476f), h * 0.164f)
                    },
                    alphaMultiplier = 0.9f
                )
                // Posterior knee crease (popliteal)
                builtPaths += CachedLandmarkPath(
                    path = Path().apply {
                        moveTo(fx(0.344f), h * 0.722f)
                        cubicTo(fx(0.372f), h * 0.728f, fx(0.398f), h * 0.728f, fx(0.418f), h * 0.722f)
                    },
                    alphaMultiplier = 1.0f
                )
                // Achilles tendon vertical highlight
                builtLines += CachedLandmarkLine(
                    start = Offset(fx(0.380f), h * 0.878f),
                    end = Offset(fx(0.382f), h * 0.946f),
                    strokeWidthDp = 1.15f,
                    alphaMultiplier = 1.0f
                )
            }
            // Central spinal furrow from cervical base to sacrum
            builtLines += CachedLandmarkLine(
                start = Offset(w * 0.500f, h * 0.164f),
                end = Offset(w * 0.500f, h * 0.468f),
                strokeWidthDp = 1.0f,
                alphaMultiplier = 1.1f
            )
        }

        landmarkPaths = builtPaths
        landmarkLines = builtLines

        val sourceRegions = if (side == BodyViewSide.FRONT) {
            AnatomicalBodyModel.FrontRegions
        } else {
            AnatomicalBodyModel.BackRegions
        }
        regions = sourceRegions.map { region ->
            CachedRegion(
                muscle = region.muscle,
                shapeGroups = region.shapes.map { shape ->
                    val (minY, maxY) = shape.boundsY()
                    val startY = (minY * h).coerceAtLeast(0f)
                    val endY = (maxY * h).coerceAtLeast(startY + 1f)
                    CachedShapeGroup(
                        paths = shape.toComposePaths(w, h),
                        startY = startY,
                        endY = endY
                    )
                }
            )
        }
    }
}

/**
 * Pure-Kotlin anatomical path geometry and exact hit-testing for Front & Back human silhouettes.
 * Designed for canvas aspectRatio ~0.56f (w / h) with classical 8-head athletic proportions.
 */
object AnatomicalBodyModel {

    internal const val FIGURE_ASPECT_RATIO = 0.56f

    private fun shape(
        sx: Float,
        sy: Float,
        mirror: Boolean = true,
        block: MutableList<NormSeg>.() -> Unit
    ): NormClosedShape {
        val segs = mutableListOf<NormSeg>()
        segs.block()
        return NormClosedShape(sx, sy, segs, mirror)
    }

    private fun MutableList<NormSeg>.c(
        cx1: Float, cy1: Float,
        cx2: Float, cy2: Float,
        x: Float, y: Float
    ) {
        add(NormSeg.Cubic(cx1, cy1, cx2, cy2, x, y))
    }

    private fun MutableList<NormSeg>.l(x: Float, y: Float) {
        add(NormSeg.Line(x, y))
    }

    /**
     * Left half of the unified continuous athletic human silhouette from crown (0.50, 0.022)
     * down to pelvic center (0.50, 0.550). Mirrored seamlessly across x = 0.50 to close the full body.
     */
    private val LeftSilhouetteSegments: List<NormSeg> = buildList {
        // Cranium crown -> temple -> sculpted ear -> athletic jawline -> muscular neck
        c(0.454f, 0.022f, 0.424f, 0.038f, 0.422f, 0.066f)
        c(0.412f, 0.070f, 0.411f, 0.092f, 0.422f, 0.098f)
        c(0.425f, 0.114f, 0.435f, 0.128f, 0.445f, 0.138f)
        c(0.444f, 0.150f, 0.440f, 0.160f, 0.430f, 0.168f)

        // Upper trapezius slope -> rounded acromion & outer deltoid cap
        c(0.404f, 0.178f, 0.348f, 0.184f, 0.278f, 0.198f)
        c(0.228f, 0.206f, 0.202f, 0.232f, 0.198f, 0.264f)

        // Outer upper arm -> subtle elbow narrowing -> brachioradialis forearm bulge -> wrist
        c(0.192f, 0.300f, 0.182f, 0.344f, 0.172f, 0.376f)
        c(0.150f, 0.402f, 0.138f, 0.432f, 0.132f, 0.464f)
        c(0.124f, 0.490f, 0.118f, 0.508f, 0.114f, 0.522f)

        // Natural athletic relaxed hand silhouette (tapered outer palm -> slim fingers -> thumb notch)
        c(0.104f, 0.538f, 0.102f, 0.562f, 0.108f, 0.584f)
        c(0.114f, 0.596f, 0.126f, 0.596f, 0.134f, 0.584f)
        c(0.140f, 0.574f, 0.146f, 0.560f, 0.150f, 0.550f)
        c(0.156f, 0.554f, 0.164f, 0.552f, 0.164f, 0.542f)
        c(0.162f, 0.534f, 0.158f, 0.526f, 0.155f, 0.520f)

        // Inner forearm -> elbow crease -> inner upper arm -> armpit axilla
        c(0.174f, 0.492f, 0.206f, 0.454f, 0.220f, 0.422f)
        c(0.230f, 0.402f, 0.236f, 0.390f, 0.242f, 0.380f)
        c(0.256f, 0.352f, 0.272f, 0.318f, 0.296f, 0.282f)

        // Athletic V-taper torso: lat/ribcage -> waist -> iliac crest -> outer hip
        c(0.304f, 0.316f, 0.318f, 0.356f, 0.330f, 0.388f)
        c(0.340f, 0.412f, 0.344f, 0.432f, 0.340f, 0.452f)
        c(0.334f, 0.476f, 0.316f, 0.498f, 0.304f, 0.534f)

        // Outer thigh (vastus lateralis) -> outer knee -> lateral calf -> outer ankle
        c(0.288f, 0.578f, 0.292f, 0.638f, 0.314f, 0.688f)
        c(0.322f, 0.706f, 0.328f, 0.716f, 0.326f, 0.728f)
        c(0.308f, 0.758f, 0.306f, 0.796f, 0.318f, 0.830f)
        c(0.330f, 0.864f, 0.348f, 0.892f, 0.356f, 0.918f)

        // Grounded athletic foot (slight outward studio turn)
        c(0.340f, 0.938f, 0.316f, 0.954f, 0.318f, 0.968f)
        c(0.322f, 0.978f, 0.398f, 0.978f, 0.416f, 0.970f)
        c(0.426f, 0.956f, 0.418f, 0.934f, 0.408f, 0.916f)

        // Inner Achilles -> fuller medial calf -> inner knee -> vastus medialis -> inner thigh -> pelvis
        c(0.412f, 0.880f, 0.432f, 0.844f, 0.440f, 0.806f)
        c(0.444f, 0.774f, 0.436f, 0.748f, 0.432f, 0.726f)
        c(0.446f, 0.696f, 0.454f, 0.660f, 0.464f, 0.616f)
        c(0.474f, 0.578f, 0.486f, 0.556f, 0.500f, 0.550f)
    }

    /**
     * Builds the unified closed Path for the continuous sculpted human silhouette.
     */
    fun buildSilhouettePath(w: Float, h: Float): Path {
        var curX = 0.500f
        var curY = 0.022f
        val leftStartX = curX
        val leftStartY = curY

        data class ReverseCubic(
            val p0x: Float, val p0y: Float,
            val c1x: Float, val c1y: Float,
            val c2x: Float, val c2y: Float,
            val p3x: Float, val p3y: Float
        )

        val cubics = ArrayList<ReverseCubic>(LeftSilhouetteSegments.size)
        LeftSilhouetteSegments.forEach { seg ->
            when (seg) {
                is NormSeg.Cubic -> {
                    cubics += ReverseCubic(curX, curY, seg.cx1, seg.cy1, seg.cx2, seg.cy2, seg.x, seg.y)
                    curX = seg.x
                    curY = seg.y
                }
                is NormSeg.Line -> {
                    cubics += ReverseCubic(curX, curY, curX, curY, seg.x, seg.y, seg.x, seg.y)
                    curX = seg.x
                    curY = seg.y
                }
            }
        }

        return Path().apply {
            moveTo(leftStartX * w, leftStartY * h)
            cubics.forEach { rc ->
                cubicTo(
                    rc.c1x * w, rc.c1y * h,
                    rc.c2x * w, rc.c2y * h,
                    rc.p3x * w, rc.p3y * h
                )
            }
            // Mirror right side from pelvis back up to crown
            for (i in cubics.lastIndex downTo 0) {
                val rc = cubics[i]
                cubicTo(
                    (1f - rc.c2x) * w, rc.c2y * h,
                    (1f - rc.c1x) * w, rc.c1y * h,
                    (1f - rc.p0x) * w, rc.p0y * h
                )
            }
            close()
        }
    }

    internal val FrontRegions: List<MuscleAnatomyRegion> = listOf(
        // Anterior & Lateral Deltoids (Shoulders — sculpted rounded cap with V-tip insertion)
        MuscleAnatomyRegion(
            muscle = MuscleGroup.SHOULDERS,
            shapes = listOf(
                shape(0.304f, 0.198f) {
                    c(0.242f, 0.204f, 0.206f, 0.228f, 0.202f, 0.262f)
                    c(0.200f, 0.280f, 0.206f, 0.294f, 0.216f, 0.298f)
                    c(0.248f, 0.286f, 0.280f, 0.264f, 0.302f, 0.236f)
                    c(0.310f, 0.220f, 0.312f, 0.204f, 0.304f, 0.198f)
                }
            )
        ),
        // Sculpted Fan-Shaped Pectoralis Major (Chest — arched clavicular line & tapering humeral insertion)
        MuscleAnatomyRegion(
            muscle = MuscleGroup.CHEST,
            shapes = listOf(
                shape(0.490f, 0.216f) {
                    c(0.440f, 0.204f, 0.368f, 0.208f, 0.314f, 0.224f)
                    c(0.306f, 0.242f, 0.304f, 0.262f, 0.312f, 0.280f)
                    c(0.330f, 0.304f, 0.368f, 0.316f, 0.422f, 0.316f)
                    c(0.464f, 0.316f, 0.486f, 0.304f, 0.491f, 0.286f)
                    c(0.493f, 0.262f, 0.493f, 0.236f, 0.490f, 0.216f)
                }
            )
        ),
        // Biceps Brachii (Sleek fusiform belly cleanly connecting deltoid insertion to elbow crease)
        MuscleAnatomyRegion(
            muscle = MuscleGroup.BICEPS,
            shapes = listOf(
                shape(0.282f, 0.286f) {
                    c(0.258f, 0.286f, 0.230f, 0.294f, 0.206f, 0.304f)
                    c(0.192f, 0.328f, 0.186f, 0.354f, 0.190f, 0.374f)
                    c(0.204f, 0.384f, 0.224f, 0.384f, 0.238f, 0.372f)
                    c(0.256f, 0.346f, 0.270f, 0.316f, 0.282f, 0.286f)
                }
            )
        ),
        // Forearms (Brachioradialis + Flexors)
        MuscleAnatomyRegion(
            muscle = MuscleGroup.FOREARMS,
            shapes = listOf(
                shape(0.180f, 0.386f) {
                    c(0.156f, 0.410f, 0.144f, 0.436f, 0.138f, 0.468f)
                    c(0.132f, 0.490f, 0.126f, 0.504f, 0.122f, 0.512f)
                    c(0.134f, 0.516f, 0.144f, 0.516f, 0.152f, 0.510f)
                    c(0.176f, 0.482f, 0.206f, 0.448f, 0.222f, 0.410f)
                    c(0.222f, 0.396f, 0.204f, 0.384f, 0.180f, 0.386f)
                }
            )
        ),
        // Core: Sculpted 6-Pack Rectus Abdominis + Flanking External Obliques
        MuscleAnatomyRegion(
            muscle = MuscleGroup.CORE,
            shapes = listOf(
                // Upper Ab Block
                shape(0.416f, 0.328f) {
                    c(0.442f, 0.326f, 0.468f, 0.326f, 0.490f, 0.330f)
                    c(0.493f, 0.342f, 0.493f, 0.356f, 0.490f, 0.366f)
                    c(0.464f, 0.370f, 0.436f, 0.370f, 0.416f, 0.364f)
                    c(0.410f, 0.354f, 0.410f, 0.338f, 0.416f, 0.328f)
                },
                // Mid Ab Block
                shape(0.418f, 0.376f) {
                    c(0.442f, 0.374f, 0.468f, 0.374f, 0.490f, 0.378f)
                    c(0.493f, 0.390f, 0.493f, 0.404f, 0.490f, 0.414f)
                    c(0.466f, 0.418f, 0.438f, 0.418f, 0.420f, 0.412f)
                    c(0.414f, 0.402f, 0.414f, 0.386f, 0.418f, 0.376f)
                },
                // Lower-Mid Ab Block
                shape(0.424f, 0.424f) {
                    c(0.446f, 0.422f, 0.470f, 0.422f, 0.490f, 0.426f)
                    c(0.493f, 0.438f, 0.493f, 0.452f, 0.490f, 0.462f)
                    c(0.468f, 0.466f, 0.446f, 0.464f, 0.430f, 0.458f)
                    c(0.422f, 0.448f, 0.420f, 0.434f, 0.424f, 0.424f)
                },
                // Lower Tapered V-Ab
                shape(0.436f, 0.472f) {
                    c(0.454f, 0.470f, 0.474f, 0.470f, 0.491f, 0.474f)
                    c(0.493f, 0.492f, 0.493f, 0.510f, 0.490f, 0.522f)
                    c(0.474f, 0.518f, 0.456f, 0.506f, 0.444f, 0.492f)
                    c(0.438f, 0.484f, 0.434f, 0.478f, 0.436f, 0.472f)
                },
                // External Obliques (Waist Framing)
                shape(0.324f, 0.322f) {
                    c(0.350f, 0.328f, 0.378f, 0.334f, 0.402f, 0.340f)
                    c(0.402f, 0.382f, 0.406f, 0.430f, 0.416f, 0.468f)
                    c(0.390f, 0.478f, 0.364f, 0.482f, 0.344f, 0.472f)
                    c(0.350f, 0.444f, 0.352f, 0.420f, 0.340f, 0.388f)
                    c(0.330f, 0.362f, 0.320f, 0.342f, 0.324f, 0.322f)
                }
            )
        ),
        // Quadriceps: Cohesive Multi-Head Sculpted Thigh following natural inguinal V-line
        MuscleAnatomyRegion(
            muscle = MuscleGroup.QUADRICEPS,
            shapes = listOf(
                // Outer Sweep (Vastus Lateralis)
                shape(0.312f, 0.528f) {
                    c(0.296f, 0.576f, 0.298f, 0.636f, 0.320f, 0.688f)
                    c(0.328f, 0.702f, 0.340f, 0.704f, 0.350f, 0.696f)
                    c(0.356f, 0.652f, 0.358f, 0.598f, 0.356f, 0.546f)
                    c(0.344f, 0.534f, 0.326f, 0.528f, 0.312f, 0.528f)
                },
                // Central Pillar (Rectus Femoris)
                shape(0.362f, 0.546f) {
                    c(0.386f, 0.552f, 0.410f, 0.560f, 0.428f, 0.572f)
                    c(0.426f, 0.616f, 0.414f, 0.664f, 0.392f, 0.700f)
                    c(0.380f, 0.704f, 0.368f, 0.700f, 0.360f, 0.686f)
                    c(0.360f, 0.642f, 0.360f, 0.590f, 0.362f, 0.546f)
                },
                // Inner Teardrop (Vastus Medialis + Adductor sweep)
                shape(0.434f, 0.572f) {
                    c(0.454f, 0.576f, 0.464f, 0.600f, 0.456f, 0.638f)
                    c(0.448f, 0.668f, 0.438f, 0.698f, 0.420f, 0.706f)
                    c(0.408f, 0.708f, 0.400f, 0.696f, 0.406f, 0.678f)
                    c(0.418f, 0.646f, 0.428f, 0.608f, 0.434f, 0.572f)
                }
            )
        ),
        // Anterior Lower Legs (Lateral Tibialis Anterior + Peeking Medial Gastrocnemius flanking the neutral Tibia shin ridge)
        MuscleAnatomyRegion(
            muscle = MuscleGroup.CALVES,
            shapes = listOf(
                // Lateral Tibialis Anterior & Peroneus Sweep
                shape(0.332f, 0.744f) {
                    c(0.314f, 0.772f, 0.314f, 0.808f, 0.328f, 0.840f)
                    c(0.340f, 0.868f, 0.354f, 0.890f, 0.364f, 0.900f)
                    c(0.372f, 0.866f, 0.374f, 0.818f, 0.370f, 0.764f)
                    c(0.360f, 0.746f, 0.346f, 0.742f, 0.332f, 0.744f)
                },
                // Peeking Inner Medial Gastrocnemius Flare (stops cleanly above ankle, leaving front shin clear)
                shape(0.424f, 0.752f) {
                    c(0.438f, 0.778f, 0.438f, 0.810f, 0.426f, 0.838f)
                    c(0.418f, 0.854f, 0.410f, 0.864f, 0.402f, 0.864f)
                    c(0.400f, 0.834f, 0.402f, 0.796f, 0.406f, 0.764f)
                    c(0.412f, 0.754f, 0.418f, 0.750f, 0.424f, 0.752f)
                }
            )
        )
    )

    internal val BackRegions: List<MuscleAnatomyRegion> = listOf(
        // Posterior Deltoids (Shoulders)
        MuscleAnatomyRegion(
            muscle = MuscleGroup.SHOULDERS,
            shapes = listOf(
                shape(0.298f, 0.198f) {
                    c(0.242f, 0.204f, 0.206f, 0.228f, 0.202f, 0.264f)
                    c(0.202f, 0.280f, 0.212f, 0.292f, 0.226f, 0.294f)
                    c(0.258f, 0.284f, 0.286f, 0.266f, 0.304f, 0.238f)
                    c(0.312f, 0.220f, 0.312f, 0.204f, 0.298f, 0.198f)
                }
            )
        ),
        // Back: Cohesive Trapezius Hood + Sweeping Latissimus Dorsi V-Taper + Lumbar Erector Columns (no X-crossing)
        MuscleAnatomyRegion(
            muscle = MuscleGroup.BACK,
            shapes = listOf(
                // Upper & Mid Trapezius Diamond
                shape(0.448f, 0.160f) {
                    c(0.412f, 0.176f, 0.358f, 0.186f, 0.314f, 0.200f)
                    c(0.324f, 0.226f, 0.354f, 0.252f, 0.394f, 0.278f)
                    c(0.436f, 0.304f, 0.470f, 0.334f, 0.493f, 0.362f)
                    c(0.495f, 0.304f, 0.495f, 0.224f, 0.493f, 0.162f)
                    c(0.478f, 0.160f, 0.464f, 0.160f, 0.448f, 0.160f)
                },
                // Sweeping Latissimus Dorsi + Teres Wing
                shape(0.310f, 0.244f) {
                    c(0.298f, 0.276f, 0.308f, 0.324f, 0.326f, 0.370f)
                    c(0.336f, 0.400f, 0.344f, 0.424f, 0.352f, 0.442f)
                    c(0.386f, 0.438f, 0.418f, 0.420f, 0.442f, 0.394f)
                    c(0.464f, 0.370f, 0.476f, 0.358f, 0.478f, 0.352f)
                    c(0.444f, 0.318f, 0.396f, 0.288f, 0.354f, 0.264f)
                    c(0.334f, 0.254f, 0.320f, 0.248f, 0.310f, 0.244f)
                },
                // Lower Back (Erector Spinae Lumbar Columns)
                shape(0.493f, 0.372f) {
                    c(0.495f, 0.402f, 0.495f, 0.438f, 0.491f, 0.464f)
                    c(0.456f, 0.466f, 0.412f, 0.464f, 0.374f, 0.452f)
                    c(0.404f, 0.436f, 0.434f, 0.414f, 0.458f, 0.388f)
                    c(0.472f, 0.374f, 0.484f, 0.370f, 0.493f, 0.372f)
                }
            )
        ),
        // Triceps (Sculpted Horseshoe — Curved Lateral Head + Sweeping Long Head converging at elbow tendon)
        MuscleAnatomyRegion(
            muscle = MuscleGroup.TRICEPS,
            shapes = listOf(
                // Outer Lateral Head (cleanly below Posterior Deltoid seam — zero overlap)
                shape(0.202f, 0.299f) {
                    c(0.190f, 0.322f, 0.184f, 0.348f, 0.190f, 0.372f)
                    c(0.202f, 0.380f, 0.214f, 0.378f, 0.222f, 0.362f)
                    c(0.230f, 0.338f, 0.238f, 0.316f, 0.244f, 0.297f)
                    c(0.230f, 0.297f, 0.216f, 0.298f, 0.202f, 0.299f)
                },
                // Inner Long Head
                shape(0.284f, 0.288f) {
                    c(0.268f, 0.290f, 0.256f, 0.294f, 0.248f, 0.300f)
                    c(0.244f, 0.324f, 0.236f, 0.350f, 0.228f, 0.370f)
                    c(0.240f, 0.372f, 0.252f, 0.360f, 0.264f, 0.342f)
                    c(0.274f, 0.322f, 0.280f, 0.304f, 0.284f, 0.288f)
                }
            )
        ),
        // Posterior Forearms (Extensors)
        MuscleAnatomyRegion(
            muscle = MuscleGroup.FOREARMS,
            shapes = listOf(
                shape(0.180f, 0.386f) {
                    c(0.156f, 0.410f, 0.144f, 0.436f, 0.138f, 0.468f)
                    c(0.132f, 0.490f, 0.126f, 0.504f, 0.122f, 0.512f)
                    c(0.134f, 0.516f, 0.144f, 0.516f, 0.152f, 0.510f)
                    c(0.176f, 0.482f, 0.206f, 0.448f, 0.222f, 0.410f)
                    c(0.222f, 0.396f, 0.204f, 0.384f, 0.180f, 0.386f)
                }
            )
        ),
        // Glutes (Sculpted Gluteus Maximus & Medius proportioned cleanly above the hip fold)
        MuscleAnatomyRegion(
            muscle = MuscleGroup.GLUTES,
            shapes = listOf(
                shape(0.334f, 0.474f) {
                    c(0.314f, 0.498f, 0.306f, 0.528f, 0.314f, 0.554f)
                    c(0.332f, 0.568f, 0.374f, 0.574f, 0.424f, 0.568f)
                    c(0.464f, 0.562f, 0.488f, 0.546f, 0.492f, 0.524f)
                    c(0.493f, 0.506f, 0.491f, 0.488f, 0.486f, 0.476f)
                    c(0.440f, 0.472f, 0.378f, 0.470f, 0.334f, 0.474f)
                }
            )
        ),
        // Hamstrings (Tapered Biceps Femoris + Semitendinosus nested cleanly below gluteal fold)
        MuscleAnatomyRegion(
            muscle = MuscleGroup.HAMSTRINGS,
            shapes = listOf(
                // Outer Hamstring (Biceps Femoris)
                shape(0.312f, 0.574f) {
                    c(0.302f, 0.616f, 0.308f, 0.662f, 0.328f, 0.702f)
                    c(0.340f, 0.712f, 0.356f, 0.712f, 0.366f, 0.698f)
                    c(0.376f, 0.664f, 0.382f, 0.624f, 0.382f, 0.584f)
                    c(0.356f, 0.584f, 0.330f, 0.580f, 0.312f, 0.574f)
                },
                // Inner Hamstring (Semitendinosus)
                shape(0.390f, 0.584f) {
                    c(0.420f, 0.580f, 0.446f, 0.574f, 0.464f, 0.570f)
                    c(0.462f, 0.614f, 0.448f, 0.662f, 0.430f, 0.702f)
                    c(0.416f, 0.712f, 0.398f, 0.710f, 0.388f, 0.696f)
                    c(0.386f, 0.660f, 0.388f, 0.622f, 0.390f, 0.584f)
                }
            )
        ),
        // Posterior Calves (Iconic Twin-Belly Gastrocnemius Diamond + Soleus)
        MuscleAnatomyRegion(
            muscle = MuscleGroup.CALVES,
            shapes = listOf(
                // Lateral Head (Higher Peak)
                shape(0.332f, 0.742f) {
                    c(0.314f, 0.768f, 0.314f, 0.802f, 0.326f, 0.832f)
                    c(0.338f, 0.856f, 0.358f, 0.870f, 0.376f, 0.870f)
                    c(0.378f, 0.832f, 0.378f, 0.782f, 0.376f, 0.748f)
                    c(0.360f, 0.740f, 0.344f, 0.740f, 0.332f, 0.742f)
                },
                // Medial Head (Slightly Lower, Fuller Sweep)
                shape(0.426f, 0.744f) {
                    c(0.438f, 0.772f, 0.438f, 0.808f, 0.426f, 0.838f)
                    c(0.416f, 0.862f, 0.398f, 0.876f, 0.382f, 0.876f)
                    c(0.382f, 0.836f, 0.382f, 0.786f, 0.382f, 0.748f)
                    c(0.398f, 0.742f, 0.414f, 0.742f, 0.426f, 0.744f)
                },
                // Soleus & Lower Calf Taper
                shape(0.346f, 0.862f) {
                    c(0.360f, 0.878f, 0.372f, 0.896f, 0.380f, 0.910f)
                    c(0.388f, 0.898f, 0.400f, 0.880f, 0.410f, 0.864f)
                    c(0.392f, 0.876f, 0.366f, 0.876f, 0.346f, 0.862f)
                }
            )
        )
    )

    private data class PrecomputedHitTarget(
        val muscle: MuscleGroup,
        val polygons: List<List<NormPoint>>
    )

    private val frontHitTargets: List<PrecomputedHitTarget> by lazy { precompute(FrontRegions) }
    private val backHitTargets: List<PrecomputedHitTarget> by lazy { precompute(BackRegions) }

    private fun precompute(regions: List<MuscleAnatomyRegion>): List<PrecomputedHitTarget> =
        regions.map { region ->
            PrecomputedHitTarget(
                muscle = region.muscle,
                polygons = region.shapes.flatMap { it.toHitPolygons() }
            )
        }

    fun musclesOnSide(side: BodyViewSide): Set<MuscleGroup> =
        (if (side == BodyViewSide.FRONT) FrontRegions else BackRegions).map { it.muscle }.toSet()

    /**
     * Exact anatomical point-in-polygon hit-testing with an aspect-ratio-corrected circular
     * touch-slop radius (~2.2% of figure height) so narrow seams between abs/quads/forearms
     * respond cleanly without falsely grabbing taps on the head, hands, or feet.
     */
    fun hitTest(side: BodyViewSide, nx: Float, ny: Float): MuscleGroup? {
        if (!nx.isFinite() || !ny.isFinite() || nx !in 0f..1f || ny !in 0f..1f) return null
        val targets = if (side == BodyViewSide.FRONT) frontHitTargets else backHitTargets

        // 1. Exact point-in-polygon check
        for (target in targets) {
            if (target.polygons.any { pointInPolygon(nx, ny, it) }) {
                return target.muscle
            }
        }

        // 2. Circular aspect-corrected touch-slop fallback (handles thin muscles & internal fascia seams)
        var bestMuscle: MuscleGroup? = null
        var bestDist = 0.022f // ~2.2% of figure height in true circular screen proportions
        for (target in targets) {
            for (poly in target.polygons) {
                val dist = aspectCorrectedDistanceToPolygon(nx, ny, poly)
                if (dist < bestDist) {
                    bestDist = dist
                    bestMuscle = target.muscle
                }
            }
        }
        return bestMuscle
    }

    /**
     * Returns all muscle groups whose exact sampled polygons contain `(nx, ny)` (used by geometry tests).
     */
    internal fun exactHitsAt(side: BodyViewSide, nx: Float, ny: Float): List<MuscleGroup> {
        val targets = if (side == BodyViewSide.FRONT) frontHitTargets else backHitTargets
        return targets.filter { t -> t.polygons.any { pointInPolygon(nx, ny, it) } }.map { it.muscle }
    }

    private fun pointInPolygon(x: Float, y: Float, poly: List<NormPoint>): Boolean {
        if (poly.size < 3) return false
        var inside = false
        var j = poly.lastIndex
        for (i in poly.indices) {
            val xi = poly[i].x
            val yi = poly[i].y
            val xj = poly[j].x
            val yj = poly[j].y
            val intersects = ((yi > y) != (yj > y)) &&
                (x < (xj - xi) * (y - yi) / ((yj - yi).takeIf { it != 0f } ?: 1e-6f) + xi)
            if (intersects) inside = !inside
            j = i
        }
        return inside
    }

    private fun aspectCorrectedDistanceToPolygon(px: Float, py: Float, poly: List<NormPoint>): Float {
        if (poly.isEmpty()) return Float.MAX_VALUE
        val sx = FIGURE_ASPECT_RATIO
        val spx = px * sx
        var minDist = Float.MAX_VALUE
        for (i in poly.indices) {
            val a = poly[i]
            val b = poly[(i + 1) % poly.size]
            val ax = a.x * sx
            val ay = a.y
            val bx = b.x * sx
            val by = b.y
            val dx = bx - ax
            val dy = by - ay
            val lenSq = dx * dx + dy * dy
            val t = if (lenSq <= 1e-8f) 0f else (((spx - ax) * dx + (py - ay) * dy) / lenSq).coerceIn(0f, 1f)
            val projX = ax + t * dx
            val projY = ay + t * dy
            val d = hypot(spx - projX, py - projY)
            if (d < minDist) minDist = d
        }
        return minDist
    }
}

/**
 * Renders the sculpted 3D studio anatomical human figure (Front or Back) with:
 * - Zero per-frame Path allocations via [AnatomyCanvasCache]
 * - Soft ambient studio lighting & grounded floor shadow
 * - Unified continuous 8-head athletic mannequin silhouette with directional 3D studio lighting
 * - Muscle fills clipped cleanly inside the mannequin contour so strokes never bleed outside
 * - Layered multi-pass muscle rendering so multi-head regions (Back, Core, Quads, Calves)
 *   display luminous outer selection halos without harsh neon internal X-seams
 */
internal fun DrawScope.drawSculptedAnatomyFigure(
    cache: AnatomyCanvasCache,
    palette: AnatomyStudioPalette,
    heatColorFor: (MuscleGroup) -> Color?,
    selectedMuscle: MuscleGroup,
    selectionPulse: Float
) {
    val w = size.width
    val h = size.height
    if (w <= 1f || h <= 1f) return
    cache.ensureBuilt(w, h)

    // 1. Soft floor shadow grounding the athletic figure
    val shadowCenter = Offset(w * 0.50f, h * 0.976f)
    val shadowWidth = w * 0.50f
    val shadowHeight = h * 0.028f
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(palette.floorShadow, Color.Transparent),
            center = shadowCenter,
            radius = shadowWidth * 0.56f
        ),
        topLeft = Offset(shadowCenter.x - shadowWidth * 0.5f, shadowCenter.y - shadowHeight * 0.5f),
        size = Size(shadowWidth, shadowHeight)
    )

    // 2. Unified Continuous Sculpted Body Silhouette
    val silhouette = cache.silhouettePath
    // Vertical studio key-light gradient
    drawPath(
        path = silhouette,
        brush = Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to palette.mannequinTop,
                0.38f to palette.mannequinMid,
                1.00f to palette.mannequinBottom
            ),
            startY = h * 0.02f,
            endY = h * 0.98f
        )
    )
    // Directional top-left studio cylindrical rim shading for 3D sculptural depth
    drawPath(
        path = silhouette,
        brush = Brush.horizontalGradient(
            colorStops = arrayOf(
                0.08f to Color.Black.copy(alpha = if (palette.isDark) 0.22f else 0.09f),
                0.32f to Color.White.copy(alpha = if (palette.isDark) 0.07f else 0.22f),
                0.50f to Color.White.copy(alpha = if (palette.isDark) 0.05f else 0.14f),
                0.70f to Color.Black.copy(alpha = if (palette.isDark) 0.06f else 0.04f),
                0.92f to Color.Black.copy(alpha = if (palette.isDark) 0.30f else 0.14f)
            ),
            startX = w * 0.08f,
            endX = w * 0.92f
        )
    )

    // 3. Structural Landmarks & Interactive Muscles Clipped Cleanly Inside Body Contour
    clipPath(silhouette) {
        drawCachedAnatomicalLandmarks(cache = cache, palette = palette)

        // Draw unselected regions first, then selected region on top (no extra list allocation)
        cache.regions.forEach { region ->
            if (region.muscle != selectedMuscle) {
                drawCachedMuscleRegion(
                    region = region,
                    activeHeatColor = heatColorFor(region.muscle),
                    isSelected = false,
                    selectionPulse = selectionPulse,
                    palette = palette
                )
            }
        }
        cache.regions.forEach { region ->
            if (region.muscle == selectedMuscle) {
                drawCachedMuscleRegion(
                    region = region,
                    activeHeatColor = heatColorFor(region.muscle),
                    isSelected = true,
                    selectionPulse = selectionPulse,
                    palette = palette
                )
            }
        }
    }

    // 4. Crisp Architectural Silhouette Contour Rim on top of clipped fills
    drawPath(
        path = silhouette,
        color = palette.mannequinRim,
        style = Stroke(width = 1.0.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawCachedAnatomicalLandmarks(
    cache: AnatomyCanvasCache,
    palette: AnatomyStudioPalette
) {
    val baseStroke = Stroke(width = 0.92.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val baseAlpha = palette.landmarkLine.alpha
    cache.landmarkPaths.forEach { item ->
        drawPath(
            path = item.path,
            color = palette.landmarkLine.copy(alpha = (baseAlpha * item.alphaMultiplier).coerceIn(0f, 1f)),
            style = baseStroke
        )
    }
    cache.landmarkLines.forEach { line ->
        drawLine(
            color = palette.landmarkLine.copy(alpha = (baseAlpha * line.alphaMultiplier).coerceIn(0f, 1f)),
            start = line.start,
            end = line.end,
            strokeWidth = line.strokeWidthDp.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawCachedMuscleRegion(
    region: AnatomyCanvasCache.CachedRegion,
    activeHeatColor: Color?,
    isSelected: Boolean,
    selectionPulse: Float,
    palette: AnatomyStudioPalette
) {
    val isLit = activeHeatColor != null
    val isMultiHead = region.shapeGroups.size > 1
    val rimColor = if (isLit) {
        lerp(palette.selectedOutline, Color.White, if (palette.isDark) 0.24f else 0.0f)
    } else {
        palette.selectedOutline
    }

    // PASS 1: Outer Biometric Glow & Behind-Fill Selection Halo (drawn BEFORE all fills so
    // adjacent heads in multi-part groups like Back/Quads/Core never have glow muddy their fills!)
    region.shapeGroups.forEach { group ->
        group.paths.forEach { path ->
            if (activeHeatColor != null) {
                val glowWidth = if (isSelected) (4.4f + 1.8f * selectionPulse).dp.toPx() else 2.8.dp.toPx()
                drawPath(
                    path = path,
                    color = activeHeatColor.copy(alpha = if (palette.isDark) 0.28f else 0.18f),
                    style = Stroke(width = glowWidth, join = StrokeJoin.Round, cap = StrokeCap.Round)
                )
            } else if (isSelected) {
                val auraWidth = (4.2f + 1.8f * selectionPulse).dp.toPx()
                drawPath(
                    path = path,
                    color = palette.selectedOutline.copy(alpha = if (palette.isDark) 0.28f else 0.18f),
                    style = Stroke(width = auraWidth, join = StrokeJoin.Round, cap = StrokeCap.Round)
                )
            }

            if (isSelected) {
                // Behind-fill crisp outer halo: neighboring fills cover interior seams while outer perimeter pops cleanly
                val baseHalo = if (isMultiHead) 1.95f else 2.5f
                val outerHaloWidth = (baseHalo + 0.45f * selectionPulse).dp.toPx()
                drawPath(
                    path = path,
                    color = rimColor.copy(alpha = if (palette.isDark) 0.88f else 0.84f),
                    style = Stroke(width = outerHaloWidth, join = StrokeJoin.Round, cap = StrokeCap.Round)
                )
            }
        }
    }

    // PASS 2: Sculpted 3D Volumetric Muscle Belly Fills (covers interior half of behind-fill strokes!)
    region.shapeGroups.forEach { group ->
        val fillBrush = when {
            activeHeatColor != null -> {
                val topHighlight = lerp(activeHeatColor, Color.White, if (palette.isDark) 0.26f else 0.20f)
                val bottomShade = lerp(activeHeatColor, Color.Black, if (palette.isDark) 0.28f else 0.16f)
                Brush.verticalGradient(
                    colors = listOf(topHighlight, activeHeatColor, bottomShade),
                    startY = group.startY,
                    endY = group.endY
                )
            }
            isSelected -> {
                val tintTop = lerp(
                    palette.neutralMuscleTop,
                    palette.selectedOutline,
                    if (palette.isDark) 0.34f else 0.24f
                )
                val tintBottom = lerp(
                    palette.neutralMuscleBottom,
                    palette.selectedOutline,
                    if (palette.isDark) 0.16f else 0.12f
                )
                Brush.verticalGradient(
                    colors = listOf(tintTop, tintBottom),
                    startY = group.startY,
                    endY = group.endY
                )
            }
            else -> {
                Brush.verticalGradient(
                    colors = listOf(palette.neutralMuscleTop, palette.neutralMuscleBottom),
                    startY = group.startY,
                    endY = group.endY
                )
            }
        }
        val specularBrush = Brush.verticalGradient(
            colors = listOf(palette.muscleTopSpecular, Color.Transparent),
            startY = group.startY,
            endY = group.startY + (group.endY - group.startY) * 0.45f
        )

        group.paths.forEach { path ->
            drawPath(path = path, brush = fillBrush)
            drawPath(path = path, brush = specularBrush)
        }
    }

    // PASS 3: Refined Anatomical Fascia Seams & Selection Finish
    region.shapeGroups.forEach { group ->
        group.paths.forEach { path ->
            if (!isSelected) {
                drawPath(
                    path = path,
                    color = palette.muscleSeam,
                    style = Stroke(
                        width = 0.78.dp.toPx(),
                        join = StrokeJoin.Round,
                        cap = StrokeCap.Round
                    )
                )
            } else if (isMultiHead) {
                // Multi-head regions (Back, Core, Quads, Triceps, Hamstrings, Calves):
                // Keep internal seams sculpted & subtle rather than bright neon X-lines;
                // the behind-fill outer halo already spotlights the outer contour cleanly!
                drawPath(
                    path = path,
                    color = palette.muscleSeam.copy(alpha = if (palette.isDark) 0.62f else 0.42f),
                    style = Stroke(
                        width = 0.85.dp.toPx(),
                        join = StrokeJoin.Round,
                        cap = StrokeCap.Round
                    )
                )
                drawPath(
                    path = path,
                    color = rimColor.copy(alpha = if (palette.isDark) 0.36f else 0.32f),
                    style = Stroke(
                        width = 0.9.dp.toPx(),
                        join = StrokeJoin.Round,
                        cap = StrokeCap.Round
                    )
                )
            } else {
                // Single-belly regions (Chest, Shoulders, Biceps, Forearms, Glutes): crisp accent rim
                drawPath(
                    path = path,
                    color = rimColor,
                    style = Stroke(
                        width = (1.35f + 0.25f * selectionPulse).dp.toPx(),
                        join = StrokeJoin.Round,
                        cap = StrokeCap.Round
                    )
                )
            }
        }
    }
}

/**
 * Theme-calibrated zoomed anatomical mini-badge for the selected muscle inspector.
 * Highlights the exact individual muscle group (all 11 groups visually distinct) in its live
 * volume/recovery color across both Obsidian Volt (Dark) and Alabaster Studio (Light).
 */
@Composable
internal fun AnatomicalMuscleMiniBadge(
    muscleGroup: MuscleGroup,
    highlightColor: Color,
    palette: AnatomyStudioPalette,
    size: Dp = 42.dp,
    cornerRadius: Dp = 12.dp,
    modifier: Modifier = Modifier
) {
    val side = remember(muscleGroup) {
        when (muscleGroup) {
            MuscleGroup.BACK,
            MuscleGroup.TRICEPS,
            MuscleGroup.GLUTES,
            MuscleGroup.HAMSTRINGS -> BodyViewSide.BACK
            else -> BodyViewSide.FRONT
        }
    }
    // Zoom viewport centerY and scale tailored to frame each specific muscle group with studio breathing room
    val (focusY, zoom) = remember(muscleGroup) {
        when (muscleGroup) {
            MuscleGroup.CHEST -> 0.27f to 1.90f
            MuscleGroup.BACK -> 0.31f to 1.62f
            MuscleGroup.SHOULDERS -> 0.24f to 1.80f
            MuscleGroup.BICEPS -> 0.33f to 1.75f
            MuscleGroup.TRICEPS -> 0.33f to 1.75f
            MuscleGroup.FOREARMS -> 0.44f to 1.60f
            MuscleGroup.CORE -> 0.41f to 1.90f
            MuscleGroup.QUADRICEPS -> 0.61f to 1.80f
            MuscleGroup.GLUTES -> 0.52f to 1.90f
            MuscleGroup.HAMSTRINGS -> 0.63f to 1.80f
            MuscleGroup.CALVES -> 0.81f to 1.85f
            else -> 0.45f to 1.25f
        }
    }
    val cache = remember(side) { AnatomyCanvasCache(side) }

    Surface(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "${muscleGroup.label} anatomy icon" },
        shape = RoundedCornerShape(cornerRadius),
        color = palette.stageBackdropEdge,
        border = BorderStroke(0.75.dp, highlightColor.copy(alpha = if (palette.isDark) 0.42f else 0.36f))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasW = this.size.width
            val canvasH = this.size.height
            if (canvasW <= 1f || canvasH <= 1f) return@Canvas

            // Subtle radial spotlight matching the active muscle's highlight
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        highlightColor.copy(alpha = if (palette.isDark) 0.22f else 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(canvasW * 0.5f, canvasH * 0.5f),
                    radius = canvasW * 0.68f
                ),
                radius = canvasW * 0.68f,
                center = Offset(canvasW * 0.5f, canvasH * 0.5f)
            )

            // Virtual figure box preserving 0.56 aspect ratio zoomed into focusY
            val figW = canvasW * zoom
            val figH = figW / AnatomicalBodyModel.FIGURE_ASPECT_RATIO
            cache.ensureBuilt(figW, figH)

            val dx = (canvasW - figW) * 0.5f
            val dy = canvasH * 0.5f - figH * focusY

            withTransform({
                translate(left = dx, top = dy)
            }) {
                val silhouette = cache.silhouettePath
                drawPath(
                    path = silhouette,
                    brush = Brush.verticalGradient(
                        colors = listOf(palette.mannequinTop, palette.mannequinBottom),
                        startY = 0f,
                        endY = figH
                    )
                )
                clipPath(silhouette) {
                    cache.regions.forEach { region ->
                        val isTarget = region.muscle == muscleGroup
                        region.shapeGroups.forEach { group ->
                            val brush = if (isTarget) {
                                Brush.verticalGradient(
                                    colors = listOf(
                                        lerp(highlightColor, Color.White, if (palette.isDark) 0.25f else 0.16f),
                                        highlightColor
                                    ),
                                    startY = group.startY,
                                    endY = group.endY
                                )
                            } else {
                                Brush.verticalGradient(
                                    colors = listOf(palette.neutralMuscleTop, palette.neutralMuscleBottom),
                                    startY = group.startY,
                                    endY = group.endY
                                )
                            }
                            group.paths.forEach { p ->
                                if (isTarget) {
                                    drawPath(
                                        path = p,
                                        color = highlightColor.copy(alpha = 0.42f),
                                        style = Stroke(width = 2.6.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round)
                                    )
                                }
                                drawPath(path = p, brush = brush)
                                drawPath(
                                    path = p,
                                    color = palette.muscleSeam,
                                    style = Stroke(width = 0.6.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round)
                                )
                            }
                        }
                    }
                }
                drawPath(
                    path = silhouette,
                    color = palette.mannequinRim,
                    style = Stroke(width = 0.9.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round)
                )
            }
        }
    }
}
