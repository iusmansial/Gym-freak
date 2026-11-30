package com.example.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.motion.KinetiqMotion
import com.example.core.designsystem.theme.KinetiqTheme
import java.util.Locale

data class KinetiqChartPoint(
    val label: String,
    val value: Float
)

/** Crisp 1.dp-gridline line chart bound strictly to [KinetiqTheme] tokens with zero per-frame allocations. */
@Composable
fun KinetiqLineChart(
    points: List<KinetiqChartPoint>,
    lineColor: Color,
    unitSuffix: String = "",
    height: Dp = 156.dp,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) return
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography

    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(points) { appeared = true }
    val animProgress by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = KinetiqMotion.gaugeSpring(),
        label = "v3_line_chart"
    )

    val (minVal, maxVal, range) = remember(points) {
        val mn = points.minOf { it.value }
        val mx = points.maxOf { it.value }
        Triple(mn, mx, (mx - mn).takeIf { it > 0.01f } ?: 1f)
    }
    val reusablePath = remember { Path() }
    val reusableX = remember(points) { FloatArray(points.size) }
    val reusableTargetY = remember(points) { FloatArray(points.size) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = "Min ${String.format(Locale.US, "%.1f", minVal)}$unitSuffix",
                style = type.metricMicro,
                color = colors.textSecondary
            )
            Text(
                text = "Max ${String.format(Locale.US, "%.1f", maxVal)}$unitSuffix",
                style = type.metricMicro,
                color = lineColor
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .drawWithCache {
                    val padH = 12.dp.toPx()
                    val padV = 12.dp.toPx()
                    val usableW = size.width - padH * 2
                    val usableH = size.height - padV * 2
                    val strokeStyle = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    val gridStrokePx = 1.dp.toPx()
                    val dotOuterRadius = 4.dp.toPx()
                    val dotInnerRadius = 1.8.dp.toPx()

                    for (idx in points.indices) {
                        reusableX[idx] = if (points.size == 1) {
                            size.width / 2f
                        } else {
                            padH + (idx.toFloat() / (points.size - 1)) * usableW
                        }
                        val norm = ((points[idx].value - minVal) / range).coerceIn(0f, 1f)
                        reusableTargetY[idx] = padV + usableH * (1f - norm)
                    }

                    onDrawBehind {
                        for (i in 0..2) {
                            val y = padV + usableH * (i / 2f)
                            drawLine(
                                color = colors.borderHairline,
                                start = Offset(padH, y),
                                end = Offset(size.width - padH, y),
                                strokeWidth = gridStrokePx
                            )
                        }

                        val baselineY = padV + usableH
                        if (points.size >= 2) {
                            reusablePath.reset()
                            val firstY = baselineY - (baselineY - reusableTargetY[0]) * animProgress
                            reusablePath.moveTo(reusableX[0], firstY)
                            var prevY = firstY
                            for (i in 0 until points.lastIndex) {
                                val nextY = baselineY - (baselineY - reusableTargetY[i + 1]) * animProgress
                                val midX = (reusableX[i] + reusableX[i + 1]) / 2f
                                reusablePath.cubicTo(midX, prevY, midX, nextY, reusableX[i + 1], nextY)
                                prevY = nextY
                            }
                            drawPath(path = reusablePath, color = lineColor, style = strokeStyle)
                        }

                        for (idx in points.indices) {
                            val y = baselineY - (baselineY - reusableTargetY[idx]) * animProgress
                            val center = Offset(reusableX[idx], y)
                            drawCircle(color = lineColor, radius = dotOuterRadius, center = center)
                            drawCircle(color = colors.surface, radius = dotInnerRadius, center = center)
                        }
                    }
                }
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            val midLabel = if (points.size >= 3) points[points.size / 2].label else ""
            val lastLabel = if (points.size > 1) points.last().label else ""
            Text(points.first().label, style = type.metricMicro, color = colors.textSecondary)
            if (midLabel.isNotEmpty()) Text(midLabel, style = type.metricMicro, color = colors.textSecondary)
            if (lastLabel.isNotEmpty()) Text(lastLabel, style = type.metricMicro, color = colors.textSecondary)
        }
    }
}

/** Crisp bar chart with `1.dp` target hairline, `0.dp` shadow, and zero per-frame allocations. */
@Composable
fun KinetiqBarChart(
    bars: List<KinetiqChartPoint>,
    barColor: Color,
    targetValue: Float? = null,
    height: Dp = 132.dp,
    modifier: Modifier = Modifier
) {
    if (bars.isEmpty()) return
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography

    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(bars) { appeared = true }
    val animProgress by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = KinetiqMotion.gaugeSpring(),
        label = "v3_bar_chart"
    )

    val maxVal = remember(bars, targetValue) {
        maxOf(bars.maxOf { it.value }, targetValue ?: 0f, 1f)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .drawWithCache {
                    val slotW = size.width / bars.size
                    val barW = (slotW * 0.46f).coerceIn(8.dp.toPx(), 24.dp.toPx())
                    val radius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    val targetStrokePx = 1.dp.toPx()

                    onDrawBehind {
                        targetValue?.let { target ->
                            val y = size.height * (1f - (target / maxVal).coerceIn(0f, 1f))
                            drawLine(
                                color = colors.borderHairline,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = targetStrokePx
                            )
                        }

                        for (idx in bars.indices) {
                            val left = idx * slotW + (slotW - barW) / 2f
                            drawRoundRect(
                                color = colors.surfaceElevated,
                                topLeft = Offset(left, 0f),
                                size = Size(barW, size.height),
                                cornerRadius = radius
                            )
                            val barH = ((bars[idx].value / maxVal).coerceIn(0f, 1f)) * size.height * animProgress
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
                }
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            bars.forEach { Text(it.label, style = type.metricMicro, color = colors.textSecondary) }
        }
    }
}
