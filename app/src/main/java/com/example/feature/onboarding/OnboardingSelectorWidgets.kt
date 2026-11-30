package com.example.feature.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.component.kinetiqPressClickable
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme

@Composable
internal fun OnboardingOptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clip(RoundedCornerShape(KinetiqSpacing.RadiusControl))
            .kinetiqPressClickable(onClick = onClick),
        shape = RoundedCornerShape(KinetiqSpacing.RadiusControl),
        color = if (selected) colors.accentContainer else colors.surface,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(KinetiqSpacing.HairlineWidth, if (selected) colors.accent else colors.borderHairline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = KinetiqSpacing.Space16, vertical = KinetiqSpacing.Space12),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = KinetiqSpacing.Space12)) {
                Text(
                    text = title,
                    style = type.bodyPrimary.copy(fontWeight = FontWeight.SemiBold),
                    color = if (selected) colors.onAccentContainer else colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = type.bodySecondary,
                    color = colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (selected) colors.accent else colors.surfaceElevated)
                    .border(KinetiqSpacing.HairlineWidth, if (selected) colors.accent else colors.borderHairline, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selected",
                        tint = colors.onAccent,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun OnboardingSegmentedPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    Surface(
        modifier = modifier
            .defaultMinSize(minWidth = KinetiqSpacing.MinTouchTarget, minHeight = KinetiqSpacing.MinTouchTarget)
            .clip(RoundedCornerShape(KinetiqSpacing.RadiusControl))
            .kinetiqPressClickable(onClick = onClick),
        shape = RoundedCornerShape(KinetiqSpacing.RadiusControl),
        color = if (selected) colors.accentContainer else colors.surfaceElevated,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(KinetiqSpacing.HairlineWidth, if (selected) colors.accent else colors.borderHairline)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = KinetiqSpacing.Space12, vertical = KinetiqSpacing.Space12),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = type.bodySecondary.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                color = if (selected) colors.onAccentContainer else colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun OnboardingNumericTile(
    label: String,
    value: String,
    unitSuffix: String,
    onValueChange: (String) -> Unit,
    isDecimal: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    Surface(
        modifier = modifier.defaultMinSize(minHeight = 56.dp),
        shape = RoundedCornerShape(KinetiqSpacing.RadiusControl),
        color = colors.surfaceElevated,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(KinetiqSpacing.HairlineWidth, colors.borderHairline)
    ) {
        Column(modifier = Modifier.padding(horizontal = KinetiqSpacing.Space12, vertical = KinetiqSpacing.Space8)) {
            Text(text = label, style = type.labelMicro, color = colors.textSecondary, maxLines = 1)
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = type.metricRow.copy(color = colors.textPrimary),
                    cursorBrush = SolidColor(colors.accent),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (isDecimal) KeyboardType.Decimal else KeyboardType.Number
                    ),
                    modifier = Modifier.weight(1f)
                )
                if (unitSuffix.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = unitSuffix, style = type.metricMicro, color = colors.textSecondary)
                }
            }
        }
    }
}
