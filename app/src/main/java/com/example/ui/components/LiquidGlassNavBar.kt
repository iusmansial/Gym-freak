package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.theme.KinetiqThemeExtras
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Provides bottom scroll clearance (in Dp) so screens can scroll edge-to-edge
 * underneath the floating Liquid Glass Navigation Bar while still allowing the
 * bottom-most cards and action buttons to rest cleanly above the capsule.
 */
val LocalBottomBarClearance = compositionLocalOf<Dp> { 0.dp }

data class LiquidGlassNavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val LiquidCapsuleShape = RoundedCornerShape(32.dp)
private val LiquidLensShape = RoundedCornerShape(26.dp)

/**
 * Atmospheric gradient veil placed behind the floating Liquid Glass capsule so
 * scrolling content melts smoothly into the bottom system inset area.
 */
@Composable
fun BottomGlassFadeVeil(
    modifier: Modifier = Modifier
) {
    val bg = MaterialTheme.colorScheme.background
    val extras = KinetiqThemeExtras.colors
    val veilBrush = remember(bg, extras.isDark) {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to Color.Transparent,
                0.38f to bg.copy(alpha = if (extras.isDark) 0.48f else 0.36f),
                0.76f to bg.copy(alpha = if (extras.isDark) 0.84f else 0.78f),
                1.00f to bg.copy(alpha = if (extras.isDark) 0.96f else 0.94f)
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .height(104.dp)
            .background(veilBrush)
    )
}

/**
 * iOS-inspired Frosted Crystal Liquid Glass bottom navigation capsule featuring:
 * - Translucent frosted crystal outer shell with directional specular prismatic rim
 * - Continuous sliding refractive glass lens pill with spring physics
 * - Velocity-aware elastic liquid stretch during transitions & thumb scrubbing
 * - Direct horizontal drag-to-scrub gesture tracking with per-tab haptic detents
 * - Full theme adaptation across all 5 Kinetiq themes + accessible 48dp touch targets
 */
@Composable
fun LiquidGlassNavBar(
    destinations: List<LiquidGlassNavDestination>,
    selectedIndex: Int,
    onSelectDestination: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (destinations.isEmpty()) return

    val extras = KinetiqThemeExtras.colors
    val colorScheme = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val safeSelectedIndex = selectedIndex.coerceIn(0, destinations.lastIndex)

    var isScrubbing by remember { mutableStateOf(false) }
    var scrubFraction by remember { mutableFloatStateOf(safeSelectedIndex.toFloat()) }
    var lastDetentIndex by remember { mutableIntStateOf(safeSelectedIndex) }
    var containerWidthPx by remember { mutableFloatStateOf(0f) }

    val latestDestinations by rememberUpdatedState(destinations)
    val latestOnSelect by rememberUpdatedState(onSelectDestination)
    val latestSelectedIndex by rememberUpdatedState(safeSelectedIndex)

    val targetLensPosition = if (isScrubbing) scrubFraction else safeSelectedIndex.toFloat()

    // Tight responsive tracking while thumb is scrubbing; silky low-bounce glide on tap/release
    val animatedLensPosition by animateFloatAsState(
        targetValue = targetLensPosition,
        animationSpec = if (isScrubbing) {
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessHigh
            )
        } else {
            spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        },
        label = "liquid_lens_pos"
    )

    // Elastic liquid stretch proportional to lens travel delta + subtle press swell during scrub
    val travelDelta = abs(targetLensPosition - animatedLensPosition).coerceIn(0f, 2f)
    val targetStretchX = 1f + (travelDelta * 0.14f).coerceAtMost(0.24f) + (if (isScrubbing) 0.055f else 0f)
    val targetStretchY = (1f - (travelDelta * 0.04f).coerceAtMost(0.065f)) + (if (isScrubbing) 0.05f else 0f)

    val lensScaleX by animateFloatAsState(
        targetValue = targetStretchX,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "liquid_lens_scale_x"
    )
    val lensScaleY by animateFloatAsState(
        targetValue = targetStretchY,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "liquid_lens_scale_y"
    )
    val scrubGlowBoost by animateFloatAsState(
        targetValue = if (isScrubbing) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "liquid_scrub_glow"
    )

    val highlightedIndex = if (isScrubbing) {
        scrubFraction.roundToInt().coerceIn(0, destinations.lastIndex)
    } else {
        safeSelectedIndex
    }

    val isDark = extras.isDark
    val capsuleShadowColor = if (isDark) Color.Black.copy(alpha = 0.65f) else Color.Black.copy(alpha = 0.16f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        val innerInsetDp = 5.dp
        val innerInsetPx = with(density) { innerInsetDp.toPx() }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .shadow(
                    elevation = if (isDark) 18.dp else 14.dp,
                    shape = LiquidCapsuleShape,
                    ambientColor = capsuleShadowColor,
                    spotColor = capsuleShadowColor
                )
                .clip(LiquidCapsuleShape)
                .onSizeChanged { containerWidthPx = it.width.toFloat() }
                .pointerInput(destinations.size) {
                    detectHorizontalDragGestures(
                        onDragStart = { startOffset ->
                            val count = latestDestinations.size
                            if (count <= 1 || containerWidthPx <= 0f) return@detectHorizontalDragGestures
                            val usableW = (containerWidthPx - innerInsetPx * 2f).coerceAtLeast(1f)
                            val slotW = usableW / count
                            val rawFrac = ((startOffset.x - innerInsetPx - slotW * 0.5f) / slotW)
                                .coerceIn(0f, (count - 1).toFloat())
                            isScrubbing = true
                            scrubFraction = rawFrac
                            val initialIdx = rawFrac.roundToInt().coerceIn(0, count - 1)
                            lastDetentIndex = initialIdx
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val count = latestDestinations.size
                            if (count <= 1 || containerWidthPx <= 0f) return@detectHorizontalDragGestures
                            val usableW = (containerWidthPx - innerInsetPx * 2f).coerceAtLeast(1f)
                            val slotW = usableW / count
                            val rawFrac = ((change.position.x - innerInsetPx - slotW * 0.5f) / slotW)
                                .coerceIn(0f, (count - 1).toFloat())
                            scrubFraction = rawFrac
                            val hovered = rawFrac.roundToInt().coerceIn(0, count - 1)
                            if (hovered != lastDetentIndex) {
                                lastDetentIndex = hovered
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onDragEnd = {
                            val count = latestDestinations.size
                            val targetIdx = scrubFraction.roundToInt().coerceIn(0, count - 1)
                            isScrubbing = false
                            if (targetIdx != latestSelectedIndex) {
                                latestOnSelect(latestDestinations[targetIdx].route)
                            }
                        },
                        onDragCancel = {
                            isScrubbing = false
                        }
                    )
                }
                .drawBehind {
                    val corner = CornerRadius(32.dp.toPx(), 32.dp.toPx())
                    val count = destinations.size.coerceAtLeast(1)
                    val usableW = (size.width - innerInsetPx * 2f).coerceAtLeast(1f)
                    val slotW = usableW / count
                    val lensCenterX = innerInsetPx + (animatedLensPosition + 0.5f) * slotW

                    // 1. Frosted crystal translucent base
                    val baseBrush = if (isDark) {
                        Brush.verticalGradient(
                            colors = listOf(
                                extras.cardSurfaceElevated.copy(alpha = 0.80f),
                                extras.cardSurface.copy(alpha = 0.72f),
                                colorScheme.background.copy(alpha = 0.82f)
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.84f),
                                extras.cardSurface.copy(alpha = 0.76f),
                                extras.cardSurfaceElevated.copy(alpha = 0.80f)
                            )
                        )
                    }
                    drawRoundRect(brush = baseBrush, cornerRadius = corner)

                    // 2. Top-edge crystal frost sheen
                    val sheenBrush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.00f to Color.White.copy(alpha = if (isDark) 0.14f else 0.55f),
                            0.42f to Color.White.copy(alpha = if (isDark) 0.03f else 0.12f),
                            1.00f to Color.Transparent
                        )
                    )
                    drawRoundRect(brush = sheenBrush, cornerRadius = corner)

                    // 3. Dynamic refracted accent caustics tracking the live lens position
                    val causticAlpha = (if (isDark) 0.17f else 0.12f) + scrubGlowBoost * 0.08f
                    val causticBrush = Brush.radialGradient(
                        colors = listOf(
                            extras.accent.copy(alpha = causticAlpha),
                            extras.accent.copy(alpha = causticAlpha * 0.28f),
                            Color.Transparent
                        ),
                        center = Offset(lensCenterX, size.height * 0.52f),
                        radius = (slotW * 1.45f).coerceAtLeast(1f)
                    )
                    drawRoundRect(brush = causticBrush, cornerRadius = corner)

                    // 4. Inner hairline top bevel for curved glass depth
                    val innerInsetStroke = 1.5.dp.toPx()
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (isDark) 0.18f else 0.75f),
                                Color.Transparent,
                                Color.Transparent
                            )
                        ),
                        topLeft = Offset(innerInsetStroke, innerInsetStroke),
                        size = Size(
                            (size.width - innerInsetStroke * 2f).coerceAtLeast(0f),
                            (size.height - innerInsetStroke * 2f).coerceAtLeast(0f)
                        ),
                        cornerRadius = CornerRadius(30.5.dp.toPx(), 30.5.dp.toPx()),
                        style = Stroke(width = 0.75.dp.toPx())
                    )

                    // 5. Crisp directional specular prismatic rim
                    val rimBrush = if (isDark) {
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.00f to Color.White.copy(alpha = 0.38f),
                                0.35f to Color.White.copy(alpha = 0.11f),
                                0.75f to extras.accent.copy(alpha = 0.12f),
                                1.00f to Color.White.copy(alpha = 0.18f)
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.00f to Color.White.copy(alpha = 0.96f),
                                0.45f to Color(0xFF94A3B8).copy(alpha = 0.24f),
                                1.00f to Color(0xFF64748B).copy(alpha = 0.28f)
                            )
                        )
                    }
                    val rimHalf = 0.6.dp.toPx()
                    drawRoundRect(
                        brush = rimBrush,
                        topLeft = Offset(rimHalf, rimHalf),
                        size = Size(
                            (size.width - rimHalf * 2f).coerceAtLeast(0f),
                            (size.height - rimHalf * 2f).coerceAtLeast(0f)
                        ),
                        cornerRadius = corner,
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerInsetDp)
            ) {
                val count = destinations.size
                val slotWidthDp = maxWidth / count
                val slotWidthPx = with(density) { slotWidthDp.toPx() }
                val lensOffsetXPx = (animatedLensPosition * slotWidthPx).roundToInt()
                val horizontalBias = ((targetLensPosition - animatedLensPosition).coerceIn(-1f, 1f)) * 0.22f

                // Sliding Refractive Liquid Glass Lens Pill
                Box(
                    modifier = Modifier
                        .offset { IntOffset(lensOffsetXPx, 0) }
                        .width(slotWidthDp)
                        .fillMaxHeight()
                        .graphicsLayer {
                            scaleX = lensScaleX
                            scaleY = lensScaleY
                        }
                        .clip(LiquidLensShape)
                        .drawBehind {
                            val lensCorner = CornerRadius(26.dp.toPx(), 26.dp.toPx())

                            // Optical crystal droplet body
                            val lensFill = if (isDark) {
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.00f to Color.White.copy(alpha = 0.21f + scrubGlowBoost * 0.07f),
                                        0.38f to extras.accentContainer.copy(alpha = 0.72f),
                                        1.00f to extras.accent.copy(alpha = 0.24f + scrubGlowBoost * 0.06f)
                                    )
                                )
                            } else {
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.00f to Color.White.copy(alpha = 0.96f),
                                        0.55f to Color.White.copy(alpha = 0.80f),
                                        1.00f to extras.accentContainer.copy(alpha = 0.85f)
                                    )
                                )
                            }
                            drawRoundRect(brush = lensFill, cornerRadius = lensCorner)

                            // Pointer-reactive specular reflection sweep across the glass droplet
                            val glintCenterX = size.width * (0.5f + horizontalBias)
                            val glintBrush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (isDark) 0.28f + scrubGlowBoost * 0.12f else 0.72f),
                                    Color.Transparent
                                ),
                                center = Offset(glintCenterX, size.height * 0.18f),
                                radius = (size.width * 0.72f).coerceAtLeast(1f)
                            )
                            drawRoundRect(brush = glintBrush, cornerRadius = lensCorner)

                            // Crisp specular droplet border
                            val lensRim = if (isDark) {
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.00f to Color.White.copy(alpha = 0.56f),
                                        0.45f to extras.accent.copy(alpha = 0.36f),
                                        1.00f to Color.White.copy(alpha = 0.20f)
                                    )
                                )
                            } else {
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.00f to Color.White,
                                        0.50f to extras.accent.copy(alpha = 0.26f),
                                        1.00f to Color(0xFF94A3B8).copy(alpha = 0.22f)
                                    )
                                )
                            }
                            val strokeHalf = 0.55.dp.toPx()
                            drawRoundRect(
                                brush = lensRim,
                                topLeft = Offset(strokeHalf, strokeHalf),
                                size = Size(
                                    (size.width - strokeHalf * 2f).coerceAtLeast(0f),
                                    (size.height - strokeHalf * 2f).coerceAtLeast(0f)
                                ),
                                cornerRadius = lensCorner,
                                style = Stroke(width = 1.1.dp.toPx())
                            )
                        }
                )

                // Foreground Destination Slots
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    destinations.forEachIndexed { index, dest ->
                        val isActive = index == highlightedIndex
                        val contentTint by animateColorAsState(
                            targetValue = if (isActive) extras.accent else extras.textMuted,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "liquid_tint_${dest.route}"
                        )
                        val iconScale by animateFloatAsState(
                            targetValue = if (isActive) 1.09f else 0.96f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "liquid_icon_scale_${dest.route}"
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(LiquidLensShape)
                                .semantics { selected = isActive }
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(
                                        bounded = true,
                                        color = extras.accent.copy(alpha = 0.18f)
                                    ),
                                    role = Role.Tab
                                ) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectDestination(dest.route)
                                }
                                .padding(horizontal = 2.dp, vertical = 4.dp)
                                .testTag("nav_${dest.route}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isActive) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = dest.label,
                                tint = contentTint,
                                modifier = Modifier
                                    .size(21.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = dest.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = contentTint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Adaptive Frosted Crystal NavigationRail for tablets and unfolded foldables (>= 680dp)
 * preserving the same frosted glass aesthetic and specular accent language.
 */
@Composable
fun LiquidGlassNavigationRail(
    destinations: List<LiquidGlassNavDestination>,
    selectedIndex: Int,
    onSelectDestination: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    val isDark = extras.isDark
    val railBrush = remember(extras.cardSurface, extras.cardSurfaceElevated, isDark) {
        if (isDark) {
            Brush.verticalGradient(
                listOf(
                    extras.cardSurfaceElevated.copy(alpha = 0.92f),
                    extras.cardSurface.copy(alpha = 0.88f)
                )
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.94f),
                    extras.cardSurface.copy(alpha = 0.88f)
                )
            )
        }
    }

    Row(modifier = modifier.fillMaxHeight()) {
        NavigationRail(
            containerColor = Color.Transparent,
            modifier = Modifier
                .fillMaxHeight()
                .background(railBrush)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            destinations.forEachIndexed { index, dest ->
                val selected = index == selectedIndex
                NavigationRailItem(
                    selected = selected,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectDestination(dest.route)
                    },
                    icon = {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = dest.label,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = dest.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                            )
                        )
                    },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = extras.accent,
                        selectedTextColor = extras.accent,
                        unselectedIconColor = extras.textMuted,
                        unselectedTextColor = extras.textMuted,
                        indicatorColor = extras.accentContainer.copy(alpha = 0.85f)
                    ),
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("nav_${dest.route}")
                )
            }
        }
        VerticalDivider(
            thickness = 0.75.dp,
            color = if (isDark) Color.White.copy(alpha = 0.12f) else extras.subtleBorder
        )
    }
}
