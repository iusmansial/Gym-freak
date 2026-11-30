package com.example.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme

/** Primary Signal Orange CTA button (`>= 48.dp`, `56.dp` default for gym-floor ergonomics). */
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
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(height.coerceAtLeast(KinetiqSpacing.MinTouchTarget))
            .defaultMinSize(minWidth = KinetiqSpacing.MinTouchTarget, minHeight = KinetiqSpacing.MinTouchTarget),
        shape = RoundedCornerShape(KinetiqSpacing.RadiusControl),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.accent,
            contentColor = colors.onAccent,
            disabledContainerColor = colors.surfaceElevated,
            disabledContentColor = colors.textTertiary
        ),
        contentPadding = PaddingValues(horizontal = KinetiqSpacing.Space16)
    ) {
        if (leadingIcon != null) {
            Icon(imageVector = leadingIcon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(KinetiqSpacing.Space8))
        }
        Text(
            text = text,
            style = type.bodyPrimary.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Secondary elevated hardware button with `1.dp` hairline border (`>= 48.dp`). */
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
    Surface(
        modifier = modifier
            .height(height.coerceAtLeast(KinetiqSpacing.MinTouchTarget))
            .defaultMinSize(minWidth = KinetiqSpacing.MinTouchTarget)
            .clip(RoundedCornerShape(KinetiqSpacing.RadiusControl))
            .kinetiqPressClickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(KinetiqSpacing.RadiusControl),
        color = colors.surfaceElevated,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(
            KinetiqSpacing.HairlineWidth,
            if (highlighted) colors.accent else colors.borderHairline
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = KinetiqSpacing.Space16),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val contentColor = when {
                !enabled -> colors.textTertiary
                highlighted -> colors.onAccentContainer
                else -> colors.textPrimary
            }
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
        modifier = modifier.height(KinetiqSpacing.MinTouchTarget),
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
