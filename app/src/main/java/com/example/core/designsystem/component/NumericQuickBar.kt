package com.example.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.common.KinetiqHapticEvent
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme
import com.example.core.designsystem.theme.LocalKinetiqHaptics

/**
 * Keyboard/focus accessory dock anchored in the lower thumb zone for rapid weight/rep adjustments
 * without heavy manual typing (`>= 48.dp` targets with `tnum` labels).
 */
@Composable
fun NumericQuickBar(
    decrementLabel: String,
    incrementLabel: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onOpenPlates: () -> Unit,
    onCopyLast: () -> Unit,
    onNextSet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    val haptics = LocalKinetiqHaptics.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.navBar)
    ) {
        HorizontalDivider(thickness = KinetiqSpacing.HairlineWidth, color = colors.borderHairline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = KinetiqSpacing.Space12, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickBarActionKey(label = "Plates") {
                    haptics.trigger(KinetiqHapticEvent.StepperIncrement)
                    onOpenPlates()
                }
                QuickBarActionKey(label = decrementLabel) {
                    haptics.trigger(KinetiqHapticEvent.StepperIncrement)
                    onDecrement()
                }
                QuickBarActionKey(label = incrementLabel) {
                    haptics.trigger(KinetiqHapticEvent.StepperIncrement)
                    onIncrement()
                }
                QuickBarActionKey(label = "Last") {
                    haptics.trigger(KinetiqHapticEvent.StepperIncrement)
                    onCopyLast()
                }
            }

            Surface(
                modifier = Modifier
                    .defaultMinSize(minWidth = 68.dp, minHeight = KinetiqSpacing.MinTouchTarget)
                    .height(KinetiqSpacing.MinTouchTarget)
                    .clip(RoundedCornerShape(KinetiqSpacing.RadiusControl))
                    .kinetiqPressClickable {
                        haptics.trigger(KinetiqHapticEvent.SetComplete)
                        onNextSet()
                    },
                shape = RoundedCornerShape(KinetiqSpacing.RadiusControl),
                color = colors.accent,
                shadowElevation = 0.dp,
                tonalElevation = 0.dp
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = KinetiqSpacing.Space12),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Next",
                        style = type.bodySecondary.copy(fontWeight = FontWeight.Bold),
                        color = colors.onAccent,
                        maxLines = 1
                    )
                }
            }
        }
        HorizontalDivider(thickness = KinetiqSpacing.HairlineWidth, color = colors.borderHairline)
    }
}

@Composable
private fun QuickBarActionKey(label: String, onClick: () -> Unit) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    Surface(
        modifier = Modifier
            .defaultMinSize(minWidth = KinetiqSpacing.MinTouchTarget, minHeight = KinetiqSpacing.MinTouchTarget)
            .height(KinetiqSpacing.MinTouchTarget)
            .clip(RoundedCornerShape(KinetiqSpacing.RadiusControl))
            .kinetiqPressClickable(onClick = onClick),
        shape = RoundedCornerShape(KinetiqSpacing.RadiusControl),
        color = colors.surfaceElevated,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(KinetiqSpacing.HairlineWidth, colors.borderHairline)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = KinetiqSpacing.Space12),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = type.metricMicro.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
                maxLines = 1
            )
        }
    }
}
