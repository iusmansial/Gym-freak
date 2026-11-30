package com.example.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.motion.KinetiqMotion
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme

/** Precision progress ring with `GaugeSpring` physics and zero per-frame allocations. */
@Composable
fun ActivityRing(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 88.dp,
    strokeWidth: Dp = 8.dp,
    centerContent: @Composable () -> Unit = {}
) {
    var mounted by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { mounted = true }
    val clamped = progress.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = if (mounted) clamped else 0f,
        animationSpec = KinetiqMotion.gaugeSpring(),
        label = "activity_ring"
    )
    val trackColor = remember(color) { color.copy(alpha = 0.16f) }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(size)
                .drawWithCache {
                    val strokePx = strokeWidth.toPx()
                    val inset = strokePx / 2f
                    val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
                    val topLeft = Offset(inset, inset)
                    val strokeStyle = Stroke(width = strokePx, cap = StrokeCap.Round)
                    onDrawBehind {
                        drawRingTrackAndArc(
                            trackColor = trackColor,
                            activeColor = color,
                            fraction = animated,
                            topLeft = topLeft,
                            arcSize = arcSize,
                            strokeStyle = strokeStyle
                        )
                    }
                }
        )
        centerContent()
    }
}

/** Concentric Move / Calories / Hydration gauge ring triad rendered with zero per-frame heap allocations. */
@Composable
fun TripleActivityRings(
    outerProgress: Float,
    middleProgress: Float,
    innerProgress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 104.dp,
    strokeWidth: Dp = 9.dp
) {
    val colors = KinetiqTheme.colors
    var mounted by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { mounted = true }
    val p1 by animateFloatAsState(if (mounted) outerProgress.coerceIn(0f, 1f) else 0f, KinetiqMotion.gaugeSpring(), label = "r1")
    val p2 by animateFloatAsState(if (mounted) middleProgress.coerceIn(0f, 1f) else 0f, KinetiqMotion.gaugeSpring(), label = "r2")
    val p3 by animateFloatAsState(if (mounted) innerProgress.coerceIn(0f, 1f) else 0f, KinetiqMotion.gaugeSpring(), label = "r3")

    val outerTrack = remember(colors.accent) { colors.accent.copy(alpha = 0.16f) }
    val midTrack = remember(colors.success) { colors.success.copy(alpha = 0.16f) }
    val innerTrack = remember(colors.hydration) { colors.hydration.copy(alpha = 0.16f) }

    Box(
        modifier = modifier
            .size(size)
            .drawWithCache {
                val strokePx = strokeWidth.toPx()
                val gapPx = 4.dp.toPx()
                val step = strokePx + gapPx
                val strokeStyle = Stroke(width = strokePx, cap = StrokeCap.Round)

                fun ringSpec(index: Int): Pair<Offset, Size> {
                    val inset = strokePx / 2f + index * step
                    val diameter = (this.size.minDimension - inset * 2f).coerceAtLeast(0f)
                    return Offset(inset, inset) to Size(diameter, diameter)
                }

                val (tl0, sz0) = ringSpec(0)
                val (tl1, sz1) = ringSpec(1)
                val (tl2, sz2) = ringSpec(2)

                onDrawBehind {
                    if (sz0.width > 0f) drawRingTrackAndArc(outerTrack, colors.accent, p1, tl0, sz0, strokeStyle)
                    if (sz1.width > 0f) drawRingTrackAndArc(midTrack, colors.success, p2, tl1, sz1, strokeStyle)
                    if (sz2.width > 0f) drawRingTrackAndArc(innerTrack, colors.hydration, p3, tl2, sz2, strokeStyle)
                }
            }
    )
}

private fun DrawScope.drawRingTrackAndArc(
    trackColor: Color,
    activeColor: Color,
    fraction: Float,
    topLeft: Offset,
    arcSize: Size,
    strokeStyle: Stroke
) {
    drawArc(
        color = trackColor,
        startAngle = -90f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = strokeStyle
    )
    if (fraction > 0.001f) {
        drawArc(
            color = activeColor,
            startAngle = -90f,
            sweepAngle = fraction * 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = strokeStyle
        )
    }
}

/** Segmented macro bar using tabular numerals (`tnum`) and spring fill physics. */
@Composable
fun MacroProgressBar(
    label: String,
    valueText: String,
    progress: Float,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    var mounted by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { mounted = true }
    val fillFraction by animateFloatAsState(
        targetValue = if (mounted) progress.coerceIn(0f, 1f) else 0f,
        animationSpec = KinetiqMotion.gaugeSpring(),
        label = "macro_bar_$label"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = type.labelMicro, color = colors.textSecondary)
            Text(text = valueText, style = type.metricMicro, color = colors.textPrimary)
        }
        Spacer(modifier = Modifier.height(KinetiqSpacing.Space4))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(colors.surfaceElevated)
        ) {
            if (fillFraction > 0.001f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fillFraction)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(barColor)
                )
            }
        }
    }
}
