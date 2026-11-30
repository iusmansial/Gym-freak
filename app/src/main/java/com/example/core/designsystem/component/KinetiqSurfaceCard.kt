package com.example.core.designsystem.component

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme

/**
 * Canonical opaque hardware card with `0.dp` drop/tonal shadows and crisp `1.dp` hairline border.
 * Replaces legacy `KinetiqCard` and radial-glow `KinetiqHeroCard`.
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
    val shape = RoundedCornerShape(KinetiqSpacing.RadiusCard)
    val resolvedBorder = borderColor ?: if (accentBorder) colors.accent else colors.borderHairline
    val clickableModifier = if (onClick != null) {
        modifier
            .defaultMinSize(minHeight = KinetiqSpacing.MinTouchTarget)
            .clip(shape)
            .kinetiqPressClickable(onClick = onClick)
    } else {
        modifier
    }

    Surface(
        modifier = clickableModifier,
        shape = shape,
        color = if (elevated) colors.surfaceElevated else colors.surface,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(KinetiqSpacing.HairlineWidth, resolvedBorder)
    ) {
        Column(
            modifier = Modifier.padding(padding),
            content = content
        )
    }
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

/** Compact elevated telemetry tile enforcing tabular figures (`tnum`). */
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
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(KinetiqSpacing.RadiusControl),
        color = colors.surfaceElevated,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(KinetiqSpacing.HairlineWidth, colors.borderHairline)
    ) {
        Column(modifier = Modifier.padding(KinetiqSpacing.Space12)) {
            Text(text = label, style = type.labelMicro, color = labelColor, maxLines = 1)
            Spacer(modifier = Modifier.height(KinetiqSpacing.Space4))
            Text(text = value, style = type.metricRow, color = valueColor, maxLines = 1)
        }
    }
}
