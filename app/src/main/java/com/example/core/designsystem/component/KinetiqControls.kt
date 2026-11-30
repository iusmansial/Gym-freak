package com.example.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.motion.KinetiqMotion
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme

/** Minimum-48dp hardware filter/selection chip replacing unstyled Material FilterChips. */
@Composable
fun KinetiqChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    val bg by animateColorAsState(
        targetValue = if (selected) colors.accentContainer else colors.surfaceElevated,
        animationSpec = KinetiqMotion.stateSnap(),
        label = "chip_bg"
    )
    val border by animateColorAsState(
        targetValue = if (selected) colors.accent else colors.borderHairline,
        animationSpec = KinetiqMotion.stateSnap(),
        label = "chip_border"
    )
    Surface(
        modifier = modifier
            .defaultMinSize(minWidth = KinetiqSpacing.MinTouchTarget, minHeight = KinetiqSpacing.MinTouchTarget)
            .clip(RoundedCornerShape(KinetiqSpacing.RadiusControl))
            .kinetiqPressClickable(onClick = onClick),
        shape = RoundedCornerShape(KinetiqSpacing.RadiusControl),
        color = bg,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(KinetiqSpacing.HairlineWidth, border)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = KinetiqSpacing.Space12),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = type.bodySecondary.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium),
                color = if (selected) colors.onAccentContainer else colors.textSecondary,
                maxLines = 1
            )
        }
    }
}

/** Accessible `>= 48.dp` toggle preference row styled cleanly to `KinetiqTheme.colors`. */
@Composable
fun KinetiqToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = KinetiqSpacing.MinTouchTarget)
            .kinetiqPressClickable(scaleDown = 0.99f) { onCheckedChange(!checked) }
            .padding(vertical = KinetiqSpacing.Space4),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = KinetiqSpacing.Space12)) {
            Text(text = title, style = type.bodyPrimary.copy(fontWeight = FontWeight.Medium), color = colors.textPrimary)
            Text(text = subtitle, style = type.bodySecondary, color = colors.textSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onAccent,
                checkedTrackColor = colors.accent,
                uncheckedThumbColor = colors.textSecondary,
                uncheckedTrackColor = colors.surfaceElevated,
                uncheckedBorderColor = colors.borderHairline
            )
        )
    }
}
