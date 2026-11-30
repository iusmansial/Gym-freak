package com.example.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.motion.kinetiqPressable
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme

/**
 * Dimensional Tactile Obsidian Glass card with vertical surface gradient, 1.dp specular light-rim,
 * `0.dp` drop shadow, and GPU press-scale physics (`0.96f`) when clickable.
 */
@Composable
fun KinetiqSurfaceCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    accentBorder: Boolean = false,
    borderColor: Color? = null,
    padding: Dp = KinetiqSpacing.Space16,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = KinetiqTheme.colors
    val shape = remember { RoundedCornerShape(KinetiqSpacing.RadiusCard) }
    val topColor = if (elevated) colors.elevatedTop else colors.surfaceTop
    val bottomColor = if (elevated) colors.elevatedBottom else colors.surfaceBottom
    val resolvedBorder = borderColor ?: if (accentBorder) colors.accent else null

    val panelModifier = modifier
        .let { base ->
            if (onClick != null) {
                base
                    .defaultMinSize(minHeight = KinetiqSpacing.MinTouchTarget)
                    .kinetiqPressable(onClick = onClick)
            } else {
                base
            }
        }
        .kinetiqGlassPanel(
            shape = shape,
            cornerRadius = KinetiqSpacing.RadiusCard,
            topColor = topColor,
            bottomColor = bottomColor,
            baseHairline = colors.borderHairline,
            specularTop = colors.specularTop,
            specularBottom = colors.specularBottom,
            overrideBorderColor = resolvedBorder
        )

    Column(
        modifier = panelModifier.padding(padding),
        content = content
    )
}

/** Crisp hardware section header with optional right-aligned action. */
@Composable
fun KinetiqSectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    action: @Composable (() -> Unit)? = null
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = type.titleCard, color = colors.textPrimary)
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = subtitle, style = type.bodySecondary, color = colors.textSecondary)
            }
        }
        action?.invoke()
    }
}

/** Compact elevated telemetry tile enforcing dimensional glass depth and `tnum`. */
@Composable
fun InlineMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = KinetiqTheme.colors.textPrimary,
    labelColor: Color = KinetiqTheme.colors.textSecondary
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    val shape = remember { RoundedCornerShape(KinetiqSpacing.RadiusControl) }
    Column(
        modifier = modifier
            .kinetiqGlassPanel(
                shape = shape,
                cornerRadius = KinetiqSpacing.RadiusControl,
                topColor = colors.elevatedTop,
                bottomColor = colors.elevatedBottom,
                baseHairline = colors.borderHairline,
                specularTop = colors.specularTop,
                specularBottom = colors.specularBottom
            )
            .padding(KinetiqSpacing.Space12)
    ) {
        Text(text = label, style = type.labelMicro, color = labelColor, maxLines = 1)
        Spacer(modifier = Modifier.height(KinetiqSpacing.Space4))
        Text(text = value, style = type.metricRow, color = valueColor, maxLines = 1)
    }
}
