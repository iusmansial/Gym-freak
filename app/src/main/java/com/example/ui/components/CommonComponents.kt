package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.MuscleGroup
import com.example.ui.icons.KinetiqIcons
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.theme.NumericSmallStyle

val KinetiqSquircleLarge = RoundedCornerShape(CornerSize(22.dp))
val KinetiqSquircleMedium = RoundedCornerShape(CornerSize(16.dp))
val KinetiqSquircleSmall = RoundedCornerShape(CornerSize(12.dp))

fun Modifier.pressScaleClickable(
    enabled: Boolean = true,
    scaleDown: Float = 0.975f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) scaleDown else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "press_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            enabled = enabled,
            onClick = onClick
        )
}

@Composable
fun KinetiqCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    borderColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val containerColor = if (elevated) extras.cardSurfaceElevated else extras.cardSurface
    val borderBrush = if (borderColor != null) {
        SolidColor(borderColor)
    } else {
        Brush.verticalGradient(listOf(extras.cardRimTop, extras.cardRimBottom))
    }
    val cardModifier = if (onClick != null) {
        modifier
            .clip(KinetiqSquircleLarge)
            .pressScaleClickable(onClick = onClick)
    } else {
        modifier
    }

    Surface(
        modifier = cardModifier,
        shape = KinetiqSquircleLarge,
        color = containerColor,
        border = BorderStroke(0.75.dp, borderBrush)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content
        )
    }
}

@Composable
fun KinetiqHeroCard(
    modifier: Modifier = Modifier,
    glowColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val resolvedGlow = (glowColor ?: extras.heroGlow).copy(alpha = 0.14f)
    val borderBrush = Brush.verticalGradient(listOf(extras.cardRimTop, extras.cardRimBottom))
    val cardModifier = if (onClick != null) {
        modifier
            .clip(KinetiqSquircleLarge)
            .pressScaleClickable(onClick = onClick)
    } else {
        modifier
    }

    Surface(
        modifier = cardModifier,
        shape = KinetiqSquircleLarge,
        color = extras.cardSurface,
        border = BorderStroke(0.75.dp, borderBrush)
    ) {
        Box(
            modifier = Modifier.drawBehind {
                val center = Offset(size.width * 0.88f, size.height * 0.14f)
                val radius = size.maxDimension * 0.72f
                if (radius > 0f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(resolvedGlow, Color.Transparent),
                            center = center,
                            radius = radius
                        ),
                        radius = radius,
                        center = center
                    )
                }
            }
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                content = content
            )
        }
    }
}

@Composable
fun SegmentedPillBar(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "segment"
) {
    val extras = KinetiqThemeExtras.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = KinetiqSquircleMedium,
        color = extras.cardSurface,
        border = BorderStroke(0.5.dp, extras.subtleBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val bg by animateColorAsState(
                    targetValue = if (selected) extras.accent else Color.Transparent,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "seg_bg"
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) extras.onAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "seg_fg"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(KinetiqSquircleSmall)
                        .background(bg)
                        .pressScaleClickable(scaleDown = 0.96f) { onSelect(index) }
                        .testTag("${testTagPrefix}_$index"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = KinetiqThemeExtras.colors.accent
                )
            }
        }
    }
}

@Composable
fun ActivityRing(
    progress: Float,
    color: Color,
    trackColor: Color = color.copy(alpha = 0.14f),
    strokeWidth: Dp = 8.dp,
    size: Dp = 72.dp,
    modifier: Modifier = Modifier,
    centerContent: @Composable () -> Unit = {}
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "ring_progress"
    )

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animatedProgress > 0f) {
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        centerContent()
    }
}

@Composable
fun TripleActivityRings(
    outerProgress: Float,
    middleProgress: Float,
    innerProgress: Float,
    outerColor: Color,
    middleColor: Color,
    innerColor: Color,
    size: Dp = 112.dp,
    modifier: Modifier = Modifier
) {
    val ringSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessLow
    )
    val p1 by animateFloatAsState(
        targetValue = outerProgress.coerceIn(0f, 1f),
        animationSpec = ringSpring,
        label = "outer_ring"
    )
    val p2 by animateFloatAsState(
        targetValue = middleProgress.coerceIn(0f, 1f),
        animationSpec = ringSpring,
        label = "mid_ring"
    )
    val p3 by animateFloatAsState(
        targetValue = innerProgress.coerceIn(0f, 1f),
        animationSpec = ringSpring,
        label = "inner_ring"
    )

    Canvas(modifier = modifier.size(size)) {
        val stroke = 9.dp.toPx()
        val gap = 4.dp.toPx()

        fun drawRing(inset: Float, progress: Float, color: Color) {
            val diameter = this.size.minDimension - (inset * 2)
            if (diameter <= 0f) return
            val topLeft = Offset(inset, inset)
            val arcSize = Size(diameter, diameter)
            drawArc(
                color = color.copy(alpha = 0.14f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            if (progress > 0f) {
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = progress * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }

        val inset1 = stroke / 2f
        val inset2 = inset1 + stroke + gap
        val inset3 = inset2 + stroke + gap

        drawRing(inset1, p1, outerColor)
        drawRing(inset2, p2, middleColor)
        drawRing(inset3, p3, innerColor)
    }
}

@Composable
fun MacroProgressBar(
    label: String,
    currentG: Double,
    targetG: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    val ratio = if (targetG > 0) (currentG / targetG.toDouble()).toFloat().coerceIn(0f, 1f) else 0f
    val animated by animateFloatAsState(
        targetValue = ratio,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "macro_$label"
    )

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${currentG.toInt()} / ${targetG}g",
                style = NumericSmallStyle,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.14f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Composable
fun MuscleIconBadge(
    muscleGroup: MuscleGroup,
    size: Dp = 40.dp,
    tint: Color = KinetiqThemeExtras.colors.accent,
    containerColor: Color = KinetiqThemeExtras.colors.accentContainer
) {
    val extras = KinetiqThemeExtras.colors
    Box(
        modifier = Modifier
            .size(size)
            .clip(KinetiqSquircleSmall)
            .background(containerColor)
            .border(0.5.dp, extras.subtleBorder, KinetiqSquircleSmall),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = KinetiqIcons.forMuscleGroup(muscleGroup),
            contentDescription = muscleGroup.label,
            tint = tint,
            modifier = Modifier.size(size * 0.54f)
        )
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val extras = KinetiqThemeExtras.colors
    KinetiqCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(extras.accentContainer)
                    .border(0.5.dp, extras.subtleBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = extras.accent,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onAction,
                    shape = KinetiqSquircleSmall,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extras.accent,
                        contentColor = extras.onAccent
                    )
                ) {
                    Text(actionLabel, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun ConfirmActionDialog(
    title: String,
    message: String,
    confirmLabel: String,
    isDestructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = extras.cardSurfaceElevated,
        shape = KinetiqSquircleLarge,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = KinetiqSquircleSmall,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) MaterialTheme.colorScheme.error else extras.accent,
                    contentColor = if (isDestructive) MaterialTheme.colorScheme.onError else extras.onAccent
                )
            ) {
                Text(confirmLabel, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
