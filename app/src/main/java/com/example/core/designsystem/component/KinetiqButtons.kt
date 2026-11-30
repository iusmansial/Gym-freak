package com.example.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.motion.kinetiqPressable
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme

/**
 * Primary Signal Orange CTA button (`>= 48.dp`, `56.dp` default) featuring a top-to-bottom sheen
 * (`#FF5E14` -> `#E03E00` in Dark), crisp inner top highlight, and `0.96f` GPU press physics.
 */
@Composable
fun KinetiqPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = KinetiqSpacing.GymPrimaryHeight
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    val shape = remember { RoundedCornerShape(KinetiqSpacing.RadiusControl) }
    val fillTop = if (enabled) colors.accentTop else colors.surfaceElevated
    val fillBottom = if (enabled) colors.accentBottom else colors.surface
    val highlight = if (enabled) colors.accentHighlightRim else colors.borderHairline
    val contentColor = if (enabled) colors.onAccent else colors.textTertiary

    Box(
        modifier = modifier
            .height(height.coerceAtLeast(KinetiqSpacing.MinTouchTarget))
            .defaultMinSize(minWidth = KinetiqSpacing.MinTouchTarget, minHeight = KinetiqSpacing.MinTouchTarget)
            .clip(shape)
            .kinetiqPressable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .drawWithCache {
                val radiusPx = KinetiqSpacing.RadiusControl.toPx()
                val cr = CornerRadius(radiusPx, radiusPx)
                val strokePx = KinetiqSpacing.HairlineWidth.toPx()
                val half = strokePx / 2f
                val strokeSize = Size(size.width - strokePx, size.height - strokePx)
                val strokeOffset = Offset(half, half)
                val fillBrush = Brush.verticalGradient(colors = listOf(fillTop, fillBottom))
                val rimBrush = Brush.verticalGradient(colors = listOf(highlight, Color.Transparent))
                val strokeStyle = Stroke(width = strokePx)
                onDrawBehind {
                    drawRoundRect(brush = fillBrush, cornerRadius = cr)
                    drawRoundRect(
                        brush = rimBrush,
                        topLeft = strokeOffset,
                        size = strokeSize,
                        cornerRadius = cr,
                        style = strokeStyle
                    )
                }
            }
            .padding(horizontal = KinetiqSpacing.Space16),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(KinetiqSpacing.Space8))
            }
            Text(
                text = text,
                style = type.bodyPrimary.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Secondary elevated glass button with `1.dp` specular border (`>= 48.dp`). */
@Composable
fun KinetiqSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    highlighted: Boolean = false,
    enabled: Boolean = true,
    height: Dp = 52.dp
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    val shape = remember { RoundedCornerShape(KinetiqSpacing.RadiusControl) }
    val contentColor = when {
        !enabled -> colors.textTertiary
        highlighted -> colors.onAccentContainer
        else -> colors.textPrimary
    }

    Box(
        modifier = modifier
            .height(height.coerceAtLeast(KinetiqSpacing.MinTouchTarget))
            .defaultMinSize(minWidth = KinetiqSpacing.MinTouchTarget, minHeight = KinetiqSpacing.MinTouchTarget)
            .clip(shape)
            .kinetiqPressable(enabled = enabled, role = Role.Button, onClick = onClick)
            .kinetiqGlassPanel(
                shape = shape,
                cornerRadius = KinetiqSpacing.RadiusControl,
                topColor = colors.elevatedTop,
                bottomColor = colors.elevatedBottom,
                baseHairline = colors.borderHairline,
                specularTop = colors.specularTop,
                specularBottom = colors.specularBottom,
                overrideBorderColor = if (highlighted) colors.accent else null
            )
            .padding(horizontal = KinetiqSpacing.Space16),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(KinetiqSpacing.Space8))
            }
            Text(
                text = text,
                style = type.bodyPrimary.copy(fontWeight = FontWeight.SemiBold),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Unmistakable Crimson outlined destructive trigger (`345–350deg` hue vs `17–18deg` Signal Orange).
 * Resting destructive UI always uses outlined border + verb + confirmation gate, never solid accent fills.
 */
@Composable
fun KinetiqDestructiveOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minWidth = KinetiqSpacing.MinTouchTarget, minHeight = KinetiqSpacing.MinTouchTarget)
            .height(KinetiqSpacing.MinTouchTarget),
        shape = RoundedCornerShape(KinetiqSpacing.RadiusControl),
        border = BorderStroke(KinetiqSpacing.HairlineWidth, colors.destructive),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = colors.destructiveContainer.copy(alpha = 0.55f),
            contentColor = colors.destructive
        ),
        contentPadding = PaddingValues(horizontal = KinetiqSpacing.Space16)
    ) {
        if (leadingIcon != null) {
            Icon(imageVector = leadingIcon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(KinetiqSpacing.Space8))
        }
        Text(
            text = text,
            style = type.bodyPrimary.copy(fontWeight = FontWeight.SemiBold),
            color = colors.onDestructiveContainer,
            maxLines = 1
        )
    }
}
