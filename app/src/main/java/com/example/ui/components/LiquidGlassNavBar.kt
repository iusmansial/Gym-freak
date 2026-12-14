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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
private val LiquidLensShape = RoundedCornerShape(29.dp)

/**
 * Atmospheric gradient veil placed behind the floating Satin Editorial capsule so
 * scrolling content melts smoothly before reaching the bottom dock area.
 */
@Composable
fun BottomGlassFadeVeil(
    modifier: Modifier = Modifier
) {
    val bg = MaterialTheme.colorScheme.background
    val extras = KinetiqThemeExtras.colors
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val veilBrush = remember(bg, extras.isDark) {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to Color.Transparent,
                0.26f to bg.copy(alpha = if (extras.isDark) 0.72f else 0.68f),
                0.56f to bg.copy(alpha = if (extras.isDark) 0.95f else 0.94f),
                1.00f to bg
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(104.dp + navBottom)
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
    val capsuleShadowColor = if (isDark) Color.Black.copy(alpha = 0.55f) else Color.Black.copy(alpha = 0.09f)

    // Pre-cache invariant brushes to keep sliding spring animation allocation-free
    val capsuleBaseBrush = remember(isDark) {
        if (isDark) {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF141720).copy(alpha = 0.96f),
                    Color(0xFF0E1016).copy(alpha = 0.97f)
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFF3F3EE).copy(alpha = 0.96f),
                    Color(0xFFEBEBE5).copy(alpha = 0.97f)
                )
            )
        }
    }
    val pillBaseBrush = remember(isDark) {
        if (isDark) {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF283245).copy(alpha = 0.94f),
                    Color(0xFF1A202D).copy(alpha = 0.96f)
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFDFEFE),
                    Color(0xFFF2F5F8)
                )
            )
        }
    }
    val pillInsetRimBrush = remember(isDark) {
        Brush.verticalGradient(
            colorStops = if (isDark) {
                arrayOf(
                    0.00f to Color.White.copy(alpha = 0.42f),
                    0.45f to Color.White.copy(alpha = 0.12f),
                    1.00f to Color.White.copy(alpha = 0.28f)
                )
            } else {
                arrayOf(
                    0.00f to Color.White,
                    0.50f to Color.White.copy(alpha = 0.45f),
                    1.00f to Color.White.copy(alpha = 0.92f)
                )
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 10.dp)
            .padding(bottom = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        val horizontalInsetDp = 6.dp
        val verticalInsetDp = 3.dp
        val horizontalInsetPx = with(density) { horizontalInsetDp.toPx() }
        val pillOverhangDp = 3.dp
        val pillOverhangPx = with(density) { pillOverhangDp.toPx() }
        val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        val capsuleHeightDp = if (density.fontScale >= 1.25f) 68.dp else 64.dp

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(capsuleHeightDp)
                .shadow(
                    elevation = if (isDark) 14.dp else 8.dp,
                    shape = LiquidCapsuleShape,
                    ambientColor = capsuleShadowColor,
                    spotColor = capsuleShadowColor
                )
                .clip(LiquidCapsuleShape)
                .onSizeChanged { containerWidthPx = it.width.toFloat() }
                .pointerInput(destinations.size, isRtl) {
                    detectHorizontalDragGestures(
                        onDragStart = { startOffset ->
                            val count = latestDestinations.size
                            if (count <= 1 || containerWidthPx <= 0f) return@detectHorizontalDragGestures
                            val usableW = (containerWidthPx - horizontalInsetPx * 2f).coerceAtLeast(1f)
                            val slotW = usableW / count
                            val logicalX = if (isRtl) (containerWidthPx - startOffset.x) else startOffset.x
                            val rawFrac = ((logicalX - horizontalInsetPx - slotW * 0.5f) / slotW)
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
                            val usableW = (containerWidthPx - horizontalInsetPx * 2f).coerceAtLeast(1f)
                            val slotW = usableW / count
                            val logicalX = if (isRtl) (containerWidthPx - change.position.x) else change.position.x
                            val rawFrac = ((logicalX - horizontalInsetPx - slotW * 0.5f) / slotW)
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

                    // High-density recessed frosted dock (no ghost text; lets raised crystal pill pop)
                    drawRoundRect(brush = capsuleBaseBrush, cornerRadius = corner)

                    // Single subtle hairline edge
                    val rimColor = if (isDark) {
                        Color.White.copy(alpha = 0.10f)
                    } else {
                        Color.Black.copy(alpha = 0.08f)
                    }
                    val rimHalf = 0.4.dp.toPx()
                    drawRoundRect(
                        color = rimColor,
                        topLeft = Offset(rimHalf, rimHalf),
                        size = Size(
                            (size.width - rimHalf * 2f).coerceAtLeast(0f),
                            (size.height - rimHalf * 2f).coerceAtLeast(0f)
                        ),
                        cornerRadius = corner,
                        style = Stroke(width = 0.75.dp.toPx())
                    )
                }
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontalInsetDp, vertical = verticalInsetDp)
            ) {
                val count = destinations.size
                val slotWidthDp = maxWidth / count
                val slotWidthPx = with(density) { slotWidthDp.toPx() }
                val lensOffsetXPx = (animatedLensPosition * slotWidthPx - pillOverhangPx).roundToInt()
                val horizontalBias = ((targetLensPosition - animatedLensPosition).coerceIn(-1f, 1f)) * 0.22f
                val pillShadowColor = if (isDark) Color.Black.copy(alpha = 0.52f) else Color.Black.copy(alpha = 0.14f)

                // Roomy Glossy 3D Curved Water-Glass Bowl Pill
                Box(
                    modifier = Modifier
                        .offset { IntOffset(lensOffsetXPx, 0) }
                        .width(slotWidthDp + pillOverhangDp * 2)
                        .fillMaxHeight()
                        .graphicsLayer {
                            scaleX = lensScaleX
                            scaleY = lensScaleY
                        }
                        .shadow(
                            elevation = if (isDark) 8.dp else 5.dp,
                            shape = LiquidLensShape,
                            ambientColor = pillShadowColor,
                            spotColor = pillShadowColor
                        )
                        .clip(LiquidLensShape)
                        .drawBehind {
                            val lensCorner = CornerRadius(29.dp.toPx(), 29.dp.toPx())
                            val radiusX = (size.width * 0.56f).coerceAtLeast(1f)
                            val yRatio = if (size.width > 0f) (size.height / size.width).coerceAtLeast(0.1f) else 1f

                            // 1. Base crystal fill
                            drawRoundRect(brush = pillBaseBrush, cornerRadius = lensCorner)

                            // 2. 3D elliptical bowl curvature — rounds ALL 4 borders backward into depth
                            withTransform({
                                scale(scaleX = 1f, scaleY = yRatio, pivot = center)
                            }) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colorStops = if (isDark) {
                                            arrayOf(
                                                0.00f to Color.White.copy(alpha = 0.08f),
                                                0.54f to Color.Transparent,
                                                0.78f to Color.Black.copy(alpha = 0.22f),
                                                0.92f to Color.Black.copy(alpha = 0.40f),
                                                1.00f to Color.Black.copy(alpha = 0.54f)
                                            )
                                        } else {
                                            arrayOf(
                                                0.00f to Color.White.copy(alpha = 0.65f),
                                                0.58f to Color.Transparent,
                                                0.80f to Color(0xFF64748B).copy(alpha = 0.09f),
                                                0.92f to Color(0xFF334155).copy(alpha = 0.16f),
                                                1.00f to Color(0xFF1E293B).copy(alpha = 0.21f)
                                            )
                                        },
                                        center = center,
                                        radius = radiusX
                                    ),
                                    radius = radiusX,
                                    center = center
                                )
                            }

                            // 3. Soft curved upper dome water meniscus shine
                            val glossPadX = 7.dp.toPx()
                            val glossPadTop = 2.5.dp.toPx()
                            val glossW = (size.width - glossPadX * 2f).coerceAtLeast(0f)
                            val glossH = size.height * 0.34f
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = ((if (isDark) 0.28f else 0.96f) + scrubGlowBoost * 0.06f).coerceIn(0f, 1f)),
                                        Color.White.copy(alpha = if (isDark) 0.06f else 0.28f),
                                        Color.Transparent
                                    ),
                                    startY = glossPadTop,
                                    endY = glossPadTop + glossH
                                ),
                                topLeft = Offset(glossPadX, glossPadTop),
                                size = Size(glossW, glossH),
                                cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx())
                            )

                            // 4. Lower bowl light-trap caustic + moving drag glint
                            val glintCenterX = size.width * (0.5f + horizontalBias)
                            drawRoundRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = ((if (isDark) 0.22f else 0.72f) + scrubGlowBoost * 0.14f).coerceIn(0f, 1f)),
                                        Color.Transparent
                                    ),
                                    center = Offset(glintCenterX, size.height * 0.18f),
                                    radius = (size.width * 0.58f).coerceAtLeast(1f)
                                ),
                                cornerRadius = lensCorner
                            )
                            drawRoundRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = if (isDark) 0.16f else 0.85f),
                                        Color.Transparent
                                    ),
                                    center = Offset(size.width * 0.5f, size.height * 0.94f),
                                    radius = (size.width * 0.52f).coerceAtLeast(1f)
                                ),
                                cornerRadius = lensCorner
                            )

                            // 5. Recessed inner glass rim highlight tucked slightly behind curved edge
                            val insetRim = 1.6.dp.toPx()
                            val insetCorner = CornerRadius(27.4.dp.toPx(), 27.4.dp.toPx())
                            drawRoundRect(
                                brush = pillInsetRimBrush,
                                topLeft = Offset(insetRim, insetRim),
                                size = Size(
                                    (size.width - insetRim * 2f).coerceAtLeast(0f),
                                    (size.height - insetRim * 2f).coerceAtLeast(0f)
                                ),
                                cornerRadius = insetCorner,
                                style = Stroke(width = 1.1.dp.toPx())
                            )

                            // 6. Outer dark wrap hairline completing the 3D rolled-back border
                            val outerHalf = 0.45.dp.toPx()
                            drawRoundRect(
                                color = if (isDark) Color.Black.copy(alpha = 0.48f) else Color(0xFF1E293B).copy(alpha = 0.16f),
                                topLeft = Offset(outerHalf, outerHalf),
                                size = Size(
                                    (size.width - outerHalf * 2f).coerceAtLeast(0f),
                                    (size.height - outerHalf * 2f).coerceAtLeast(0f)
                                ),
                                cornerRadius = lensCorner,
                                style = Stroke(width = 0.85.dp.toPx())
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
                            targetValue = if (isActive) 1.06f else 0.96f,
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
                                        color = (if (isDark) Color.White else Color.Black).copy(alpha = 0.08f)
                                    ),
                                    role = Role.Tab
                                ) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectDestination(dest.route)
                                }
                                .padding(horizontal = 1.dp, vertical = 3.dp)
                                .testTag("nav_${dest.route}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isActive) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = dest.label,
                                tint = contentTint,
                                modifier = Modifier
                                    .size(20.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = dest.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    letterSpacing = (-0.1).sp,
                                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = contentTint,
                                maxLines = 1,
                                softWrap = false,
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
    val railBrush = remember(isDark) {
        if (isDark) {
            Brush.verticalGradient(
                listOf(
                    Color(0xFF171A23).copy(alpha = 0.96f),
                    Color(0xFF12141B).copy(alpha = 0.97f)
                )
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color(0xFFFCFCFA).copy(alpha = 0.96f),
                    Color(0xFFF6F6F2).copy(alpha = 0.97f)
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
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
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
                            indicatorColor = if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFFE5E5DF)
                        ),
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("nav_${dest.route}")
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
        VerticalDivider(
            thickness = 0.75.dp,
            color = if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f)
        )
    }
}
