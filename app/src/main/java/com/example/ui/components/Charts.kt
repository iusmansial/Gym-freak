package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NumericSmallStyle
import java.util.Locale

data class ChartPoint(
    val label: String,
    val value: Float
)

@Composable
fun SmoothLineChart(
    points: List<ChartPoint>,
    lineColor: Color,
    unitSuffix: String = "",
    height: Dp = 160.dp,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) return

    val finitePoints = remember(points) { points.filter { it.value.isFinite() } }
    if (finitePoints.isEmpty()) return

    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(finitePoints) { appeared = true }
    val animProgress by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "line_chart_anim"
    )

    val minVal = finitePoints.minOf { it.value }
    val maxVal = finitePoints.maxOf { it.value }
    val range = (maxVal - minVal).takeIf { it > 0.01f } ?: 1f
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val bgColor = MaterialTheme.colorScheme.surface

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Min ${String.format(Locale.US, "%.1f", minVal)}$unitSuffix",
                style = NumericSmallStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Max ${String.format(Locale.US, "%.1f", maxVal)}$unitSuffix",
                style = NumericSmallStyle,
                color = lineColor
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
        ) {
            val padH = 12.dp.toPx()
            val padV = 12.dp.toPx()
            val usableW = size.width - padH * 2
            val usableH = size.height - padV * 2
            if (usableW <= 0f || usableH <= 0f) return@Canvas

            // Subtle horizontal grid lines
            for (i in 0..2) {
                val y = padV + usableH * (i / 2f)
                drawLine(
                    color = gridColor,
                    start = Offset(padH, y),
                    end = Offset(size.width - padH, y),
                    strokeWidth = 0.5.dp.toPx()
                )
            }

            val coords = finitePoints.mapIndexed { idx, p ->
                val x = if (finitePoints.size == 1) {
                    size.width / 2f
                } else {
                    padH + (idx.toFloat() / (finitePoints.size - 1)) * usableW
                }
                val norm = ((p.value - minVal) / range).coerceIn(0f, 1f)
                val targetY = padV + usableH * (1f - norm)
                val y = padV + usableH - ((padV + usableH - targetY) * animProgress)
                Offset(x, y)
            }

            if (coords.size >= 2) {
                val strokePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 0 until coords.lastIndex) {
                        val p0 = coords[i]
                        val p1 = coords[i + 1]
                        val midX = (p0.x + p1.x) / 2f
                        cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                    }
                }
                val fillPath = Path().apply {
                    addPath(strokePath)
                    lineTo(coords.last().x, size.height - padV)
                    lineTo(coords.first().x, size.height - padV)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            lineColor.copy(alpha = 0.22f),
                            lineColor.copy(alpha = 0.0f)
                        ),
                        startY = padV,
                        endY = size.height - padV
                    )
                )
                drawPath(
                    path = strokePath,
                    color = lineColor.copy(alpha = 0.22f),
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = strokePath,
                    color = lineColor,
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            coords.forEach { pt ->
                drawCircle(color = lineColor, radius = 4.2.dp.toPx(), center = pt)
                drawCircle(color = bgColor, radius = 2.0.dp.toPx(), center = pt)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val firstLabel = finitePoints.first().label
            val midLabel = if (finitePoints.size >= 3) finitePoints[finitePoints.size / 2].label else ""
            val lastLabel = if (finitePoints.size > 1) finitePoints.last().label else ""
            Text(firstLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (midLabel.isNotEmpty()) {
                Text(midLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (lastLabel.isNotEmpty()) {
                Text(lastLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun RoundedBarChart(
    bars: List<ChartPoint>,
    barColor: Color,
    targetValue: Float? = null,
    height: Dp = 136.dp,
    modifier: Modifier = Modifier
) {
    val safeBars = remember(bars) {
        bars.map { b -> if (b.value.isFinite()) b else b.copy(value = 0f) }
    }
    if (safeBars.isEmpty()) return

    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(safeBars) { appeared = true }
    val animProgress by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "bar_chart_anim"
    )

    val safeTarget = targetValue?.takeIf { it.isFinite() && it > 0f }
    val maxVal = maxOf(
        safeBars.maxOf { it.value.coerceAtLeast(0f) },
        safeTarget ?: 0f,
        1f
    )
    val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.055f)
    val zeroCapColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val targetLineColor = MaterialTheme.colorScheme.outline

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
        ) {
            if (size.width <= 1f || size.height <= 1f) return@Canvas
            val slotW = size.width / safeBars.size
            val barW = (slotW * 0.44f).coerceIn(8.dp.toPx(), 24.dp.toPx())
            val radius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            val minZeroH = 4.dp.toPx()

            // Subtle mid & bottom architectural hairlines
            for (ratio in listOf(0.5f, 1.0f)) {
                val y = size.height * ratio
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 0.5.dp.toPx()
                )
            }

            safeTarget?.let { target ->
                val y = size.height * (1f - (target / maxVal).coerceIn(0f, 1f))
                drawLine(
                    color = targetLineColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 0.75.dp.toPx()
                )
            }

            safeBars.forEachIndexed { idx, item ->
                val left = idx * slotW + (slotW - barW) / 2f
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(left, 0f),
                    size = Size(barW, size.height),
                    cornerRadius = radius
                )
                val barH = ((item.value / maxVal).coerceIn(0f, 1f)) * size.height * animProgress
                if (barH > 1f) {
                    val barTop = size.height - barH
                    // Soft ambient lift behind active bars
                    drawRoundRect(
                        color = barColor.copy(alpha = 0.16f),
                        topLeft = Offset(left - 2.dp.toPx(), (barTop - 2.dp.toPx()).coerceAtLeast(0f)),
                        size = Size(barW + 4.dp.toPx(), (barH + 2.dp.toPx()).coerceAtMost(size.height)),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(barColor, barColor.copy(alpha = 0.74f)),
                            startY = barTop,
                            endY = size.height
                        ),
                        topLeft = Offset(left, barTop),
                        size = Size(barW, barH),
                        cornerRadius = radius
                    )
                } else {
                    // Subtle resting baseline cap so 0-volume days read unambiguously as empty
                    drawRoundRect(
                        color = zeroCapColor,
                        topLeft = Offset(left, size.height - minZeroH),
                        size = Size(barW, minZeroH),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            bars.forEach { item ->
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (item.value > 0f) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
