package com.example.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.theme.KinetiqMotion
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme

data class KinetiqNavDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
)

/**
 * Clean edge-to-edge docked bottom navigation bar with `1.dp` top hairline divider,
 * `0.dp` drop shadow, `56.dp+` hit zones, and crisp Signal Orange top active indicator.
 */
@Composable
fun KinetiqBottomNavBar(
    destinations: List<KinetiqNavDestination>,
    selectedRoute: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    applyNavigationBarPadding: Boolean = true
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.navBar,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = if (applyNavigationBarPadding) Modifier.navigationBarsPadding() else Modifier
        ) {
            HorizontalDivider(thickness = KinetiqSpacing.HairlineWidth, color = colors.borderHairline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = KinetiqSpacing.Space4, vertical = KinetiqSpacing.Space4),
                verticalAlignment = Alignment.CenterVertically
            ) {
                destinations.forEach { dest ->
                    val isSelected = selectedRoute == dest.route
                    val tint by animateColorAsState(
                        targetValue = if (isSelected) colors.accent else colors.textSecondary,
                        animationSpec = KinetiqMotion.stateSnap(),
                        label = "nav_tint_${dest.route}"
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minWidth = KinetiqSpacing.MinTouchTarget, minHeight = 56.dp)
                            .clip(RoundedCornerShape(KinetiqSpacing.RadiusControl))
                            .kinetiqPressClickable(scaleDown = 0.96f) { onSelect(dest.route) }
                            .testTag("nav_${dest.route}")
                            .padding(vertical = KinetiqSpacing.Space4),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(24.dp)
                                .height(2.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(if (isSelected) colors.accent else Color.Transparent)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Icon(
                            imageVector = dest.icon,
                            contentDescription = dest.label,
                            tint = tint,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = dest.label,
                            style = type.labelMicro,
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
