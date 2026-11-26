package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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

    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(points) { appeared = true }
    val animProgress by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(650, easing = FastOutSlowInEasing),
        label = "line_chart_anim"
    )

    val minVal = points.minOf { it.value }
    val maxVal = points.maxOf { it.value }
    val range = (maxVal - minVal).takeIf { it > 0.01f } ?: 1f
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val bgColor = MaterialTheme.colorScheme.surface

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Min ${String.format("%.1f", minVal)}$unitSuffix",
                style = NumericSmallStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Max ${String.format("%.1f", maxVal)}$unitSuffix",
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

            // Subtle horizontal grid lines
            for (i in 0..2) {
                val y = padV + usableH * (i / 2f)
                drawLine(
                    color = gridColor,
                    start = Offset(padH, y),
                    end = Offset(size.width - padH, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val coords = points.mapIndexed { idx, p ->
                val x = if (points.size == 1) {
                    size.width / 2f
                } else {
                    padH + (idx.toFloat() / (points.size - 1)) * usableW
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
                        colors = listOf(lineColor.copy(alpha = 0.24f), Color.Transparent),
                        startY = padV,
                        endY = size.height - padV
                    )
                )
                drawPath(
                    path = strokePath,
                    color = lineColor,
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            coords.forEach { pt ->
                drawCircle(color = lineColor, radius = 4.5.dp.toPx(), center = pt)
                drawCircle(color = bgColor, radius = 2.2.dp.toPx(), center = pt)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val firstLabel = points.first().label
            val midLabel = if (points.size >= 3) points[points.size / 2].label else ""
            val lastLabel = if (points.size > 1) points.last().label else ""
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
    if (bars.isEmpty()) return

    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(bars) { appeared = true }
    val animProgress by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "bar_chart_anim"
    )

    val maxVal = maxOf(
        bars.maxOf { it.value },
        targetValue ?: 0f,
        1f
    )
    val trackColor = barColor.copy(alpha = 0.14f)
    val targetLineColor = MaterialTheme.colorScheme.outline

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
        ) {
            val slotW = size.width / bars.size
            val barW = (slotW * 0.46f).coerceIn(8.dp.toPx(), 24.dp.toPx())
            val radius = CornerRadius(6.dp.toPx(), 6.dp.toPx())

            targetValue?.let { target ->
                val y = size.height * (1f - (target / maxVal).coerceIn(0f, 1f))
                drawLine(
                    color = targetLineColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            bars.forEachIndexed { idx, item ->
                val left = idx * slotW + (slotW - barW) / 2f
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(left, 0f),
                    size = Size(barW, size.height),
                    cornerRadius = radius
                )
                val barH = ((item.value / maxVal).coerceIn(0f, 1f)) * size.height * animProgress
                if (barH > 1f) {
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(left, size.height - barH),
                        size = Size(barW, barH),
                        cornerRadius = radius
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
