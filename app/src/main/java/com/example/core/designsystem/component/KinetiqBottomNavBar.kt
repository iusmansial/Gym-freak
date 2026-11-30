package com.example.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.motion.KinetiqMotion
import com.example.core.designsystem.motion.kinetiqPressable
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme

data class KinetiqNavDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
)

/**
 * Frosted translucent docked navigation bar (`78%–86%` opacity + top specular hairline, `0.dp` shadow)
 * with a GPU-translated spring glass pill sliding behind the active tab at 120fps.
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
    val pillShape = remember { RoundedCornerShape(KinetiqSpacing.RadiusControl) }
    val selectedIndex = destinations.indexOfFirst { it.route == selectedRoute }.coerceAtLeast(0)
    val animatedIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = KinetiqMotion.navPillSpring(),
        label = "nav_pill_index"
    )
    val density = LocalDensity.current
    var contentWidthPx by remember { mutableIntStateOf(0) }
    val slotCount = destinations.size.coerceAtLeast(1)
    val slotWidthPx = if (contentWidthPx > 0) contentWidthPx.toFloat() / slotCount else 0f
    val slotWidthDp = with(density) { slotWidthPx.toDp() }

    Box(modifier = modifier.fillMaxWidth()) {
        KinetiqFrostedBackdrop(modifier = Modifier.matchParentSize())

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .let { if (applyNavigationBarPadding) it.navigationBarsPadding() else it }
                .padding(horizontal = KinetiqSpacing.Space8, vertical = 6.dp)
                .onSizeChanged { contentWidthPx = it.width }
        ) {
            if (destinations.isNotEmpty() && slotWidthPx > 0f) {
                Box(
                    modifier = Modifier
                        .width(slotWidthDp)
                        .height(54.dp)
                        .graphicsLayer { translationX = animatedIndex * slotWidthPx }
                        .padding(horizontal = 3.dp, vertical = 1.dp)
                        .clip(pillShape)
                        .background(colors.chromePill)
                        .border(KinetiqSpacing.HairlineWidth, colors.chromePillRim, pillShape)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 4.dp)
                            .width(22.dp)
                            .height(2.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(colors.accent)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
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
                            .clip(pillShape)
                            .kinetiqPressable { onSelect(dest.route) }
                            .testTag("nav_${dest.route}")
                            .padding(top = 8.dp, bottom = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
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
