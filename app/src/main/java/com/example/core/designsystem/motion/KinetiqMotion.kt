package com.example.core.designsystem.motion

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.core.common.KinetiqHapticEvent
import com.example.core.designsystem.theme.LocalKinetiqHaptics
import kotlinx.coroutines.delay

/**
 * 120fps physics-based motion tokens and GPU-accelerated interaction modifiers.
 * All transforms mutate `graphicsLayer` only so layout passes never re-run mid-frame.
 */
object KinetiqMotion {
    const val PRESS_SCALE: Float = 0.96f
    const val STAGGER_STEP_MS: Long = 35L
    const val MAX_STAGGER_INDEX: Int = 8

    fun pressSpring(): SpringSpec<Float> =
        spring(dampingRatio = 0.65f, stiffness = 500f)

    fun navPillSpring(): SpringSpec<Float> =
        spring(dampingRatio = 0.72f, stiffness = 420f)

    fun gaugeSpring(): SpringSpec<Float> =
        spring(dampingRatio = 0.85f, stiffness = 350f)

    fun entranceSpring(): SpringSpec<Float> =
        spring(dampingRatio = 0.82f, stiffness = 400f)

    fun springFloat(): SpringSpec<Float> =
        spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 450f)

    fun counterSpring(): FiniteAnimationSpec<IntOffset> =
        spring(dampingRatio = 0.78f, stiffness = 480f)

    fun screenSlideSpring(): FiniteAnimationSpec<IntOffset> =
        spring(dampingRatio = 0.84f, stiffness = 440f)

    fun <T> stateSnap(): TweenSpec<T> =
        tween(durationMillis = 160, easing = FastOutSlowInEasing)

    fun <T> panelTransition(): TweenSpec<T> =
        tween(durationMillis = 220, easing = FastOutSlowInEasing)
}

/**
 * Physics-driven press-scale modifier (`0.96f` with `dampingRatio = 0.65f, stiffness = 500f`)
 * using GPU-only `graphicsLayer` transforms and optional crisp haptic feedback on release click.
 */
fun Modifier.kinetiqPressable(
    enabled: Boolean = true,
    role: Role? = null,
    haptic: KinetiqHapticEvent? = null,
    pressScale: Float = KinetiqMotion.PRESS_SCALE,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptics = LocalKinetiqHaptics.current
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressScale else 1f,
        animationSpec = KinetiqMotion.pressSpring(),
        label = "kinetiqPressScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            role = role,
            onClick = {
                if (haptic != null) {
                    haptics.trigger(haptic)
                }
                onClick()
            }
        )
}

/**
 * Non-blocking GPU entrance animation (`translationY` + `alpha`) for initial dashboard card mounts.
 * Layout hit boxes remain stationary so taps register immediately even during the 35ms stagger sweep.
 */
fun Modifier.kinetiqStaggeredEntrance(
    index: Int,
    enabled: Boolean = true,
    initialOffset: Dp = 12.dp
): Modifier = composed {
    if (!enabled) return@composed this
    val density = LocalDensity.current
    val offsetPx = with(density) { initialOffset.toPx() }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val delayMs = index.coerceIn(0, KinetiqMotion.MAX_STAGGER_INDEX) * KinetiqMotion.STAGGER_STEP_MS
        if (delayMs > 0L) delay(delayMs)
        visible = true
    }

    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = KinetiqMotion.entranceSpring(),
        label = "stagger_$index"
    )

    this.graphicsLayer {
        alpha = progress.coerceIn(0f, 1f)
        translationY = (1f - progress) * offsetPx
    }
}
