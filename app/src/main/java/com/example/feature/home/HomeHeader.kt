package com.example.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.common.KinetiqHapticEvent
import com.example.core.designsystem.component.KinetiqAnimatedCounter
import com.example.core.designsystem.component.kinetiqPressClickable
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme
import com.example.core.designsystem.theme.LocalKinetiqHaptics

/** Sub-3s glanceable Home header: date kicker, editorial DM Sans headline, animated streak & offline pills. */
@Composable
internal fun HomeHeader(
    uiState: HomeUiState,
    onOpenDesignKit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    val haptics = LocalKinetiqHaptics.current

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = KinetiqSpacing.Space8)) {
                Text(
                    text = "TODAY • ${uiState.headerDateLabel}",
                    style = type.labelMicro,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${uiState.greeting}, ${uiState.athleteName}",
                    style = type.headlineSection,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minWidth = KinetiqSpacing.MinTouchTarget, minHeight = KinetiqSpacing.MinTouchTarget)
                        .clip(CircleShape)
                        .kinetiqPressClickable {
                            haptics.trigger(KinetiqHapticEvent.StepperIncrement)
                            onOpenDesignKit()
                        }
                        .testTag("home_design_kit_btn"),
                    shape = CircleShape,
                    color = colors.accentContainer,
                    shadowElevation = 0.dp,
                    tonalElevation = 0.dp,
                    border = BorderStroke(KinetiqSpacing.HairlineWidth, colors.accent)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = KinetiqSpacing.Space12),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "UI Kit",
                            style = type.labelMicro.copy(fontWeight = FontWeight.Bold),
                            color = colors.onAccentContainer,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(KinetiqSpacing.Space8))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val streak = uiState.cadenceSummary.streakDays
            val hasActiveStreak = streak > 0
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (hasActiveStreak) colors.accentContainer else colors.surface,
                shadowElevation = 0.dp,
                tonalElevation = 0.dp,
                border = BorderStroke(
                    KinetiqSpacing.HairlineWidth,
                    if (hasActiveStreak) colors.accent else colors.borderHairline
                )
            ) {
                if (hasActiveStreak) {
                    KinetiqAnimatedCounter(
                        value = streak,
                        style = type.metricMicro,
                        color = colors.onAccentContainer,
                        format = { "${it}d streak • ${uiState.cadenceSummary.adherencePercent}% wk" },
                        modifier = Modifier.padding(horizontal = KinetiqSpacing.Space8, vertical = 4.dp)
                    )
                } else {
                    Text(
                        text = uiState.cadenceSummary.statusLine,
                        style = type.metricMicro,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(horizontal = KinetiqSpacing.Space8, vertical = 4.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = colors.surface,
                shadowElevation = 0.dp,
                tonalElevation = 0.dp,
                border = BorderStroke(KinetiqSpacing.HairlineWidth, colors.borderHairline)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = KinetiqSpacing.Space8, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(colors.success)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Offline", style = type.labelMicro, color = colors.textSecondary)
                }
            }
        }
    }
}
