package com.example.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.common.KinetiqHapticEvent
import com.example.core.designsystem.motion.KinetiqMotion
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme
import com.example.core.designsystem.theme.LocalKinetiqHaptics
import com.example.core.model.SetType

@Composable
internal fun SetTypeBadgeControl(setNumber: Int, setType: SetType, onClick: () -> Unit) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    val (bg, fg, label) = when (setType) {
        SetType.WORKING -> Triple(colors.surfaceElevated, colors.textPrimary, setNumber.toString())
        SetType.WARMUP -> Triple(colors.hydrationContainer, colors.onHydrationContainer, SetType.WARMUP.shortTag)
        SetType.DROP -> Triple(colors.warningContainer, colors.onWarningContainer, SetType.DROP.shortTag)
        SetType.FAILURE -> Triple(colors.destructiveContainer, colors.onDestructiveContainer, SetType.FAILURE.shortTag)
    }
    Box(
        modifier = Modifier
            .size(KinetiqSpacing.MinTouchTarget)
            .clip(RoundedCornerShape(KinetiqSpacing.RadiusControl))
            .kinetiqPressClickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(bg)
                .border(KinetiqSpacing.HairlineWidth, colors.borderHairline, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = label, style = type.metricMicro.copy(fontWeight = FontWeight.Bold), color = fg)
        }
    }
}

@Composable
internal fun SetNumericBox(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isDecimal: Boolean,
    isFocused: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    Box(
        modifier = modifier
            .height(KinetiqSpacing.MinTouchTarget)
            .clip(RoundedCornerShape(KinetiqSpacing.RadiusControl))
            .background(colors.surfaceElevated)
            .border(
                KinetiqSpacing.HairlineWidth,
                if (isFocused) colors.accent else colors.borderHairline,
                RoundedCornerShape(KinetiqSpacing.RadiusControl)
            )
            .padding(horizontal = KinetiqSpacing.Space4),
        contentAlignment = Alignment.Center
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = type.metricRow.copy(color = colors.textPrimary, textAlign = TextAlign.Center),
            cursorBrush = SolidColor(colors.accent),
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isDecimal) KeyboardType.Decimal else KeyboardType.Number
            ),
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(placeholder, style = type.metricRow, color = colors.textTertiary, textAlign = TextAlign.Center)
                }
                inner()
            }
        )
    }
}

@Composable
internal fun RowBadge(
    text: String,
    bg: Color,
    fg: Color,
    border: Color
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = bg,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(KinetiqSpacing.HairlineWidth, border)
    ) {
        Text(
            text = text,
            style = KinetiqTheme.typography.labelMicro,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
internal fun SetModeLabelBox(
    label: String,
    modifier: Modifier = Modifier
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    Box(
        modifier = modifier
            .height(KinetiqSpacing.MinTouchTarget)
            .clip(RoundedCornerShape(KinetiqSpacing.RadiusControl))
            .background(colors.surfaceElevated)
            .border(KinetiqSpacing.HairlineWidth, colors.borderHairline, RoundedCornerShape(KinetiqSpacing.RadiusControl)),
        contentAlignment = Alignment.Center
    ) {
        Text(text = label, style = type.labelMicro, color = colors.textSecondary)
    }
}

@Composable
internal fun SetDoneButton(
    isCompleted: Boolean,
    isPrBroken: Boolean,
    onToggleCompleted: () -> Unit
) {
    val colors = KinetiqTheme.colors
    val haptics = LocalKinetiqHaptics.current
    val doneBg by animateColorAsState(
        targetValue = if (isCompleted) colors.success else colors.surfaceElevated,
        animationSpec = KinetiqMotion.stateSnap(),
        label = "done_bg"
    )
    Surface(
        modifier = Modifier
            .width(56.dp)
            .height(KinetiqSpacing.MinTouchTarget)
            .clip(RoundedCornerShape(KinetiqSpacing.RadiusControl))
            .kinetiqPressClickable {
                haptics.trigger(
                    if (!isCompleted && isPrBroken) KinetiqHapticEvent.PrBroken
                    else KinetiqHapticEvent.SetComplete
                )
                onToggleCompleted()
            },
        shape = RoundedCornerShape(KinetiqSpacing.RadiusControl),
        color = doneBg,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(KinetiqSpacing.HairlineWidth, if (isCompleted) colors.success else colors.borderHairline)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = if (isCompleted) "Completed" else "Complete set",
                tint = if (isCompleted) colors.onSuccess else colors.textSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
