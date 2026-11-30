package com.example.core.designsystem.theme

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Strict 4dp / 8dp hardware spacing scale & minimum touch-target dimensions. */
object KinetiqSpacing {
    val Space4 = 4.dp
    val Space8 = 8.dp
    val Space12 = 12.dp
    val Space16 = 16.dp
    val Space20 = 20.dp
    val Space24 = 24.dp
    val Space32 = 32.dp

    val ScreenHorizontal = 20.dp
    val DenseHorizontal = 16.dp
    val MinTouchTarget = 48.dp
    val GymPrimaryHeight = 56.dp
    val HairlineWidth = 1.dp

    val RadiusControl = 12.dp
    val RadiusCard = 16.dp
    val RadiusSheet = 20.dp
}

val KinetiqDesignShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(KinetiqSpacing.RadiusControl),
    medium = RoundedCornerShape(KinetiqSpacing.RadiusCard),
    large = RoundedCornerShape(KinetiqSpacing.RadiusSheet),
    extraLarge = RoundedCornerShape(KinetiqSpacing.RadiusSheet)
)

/** Crisp 160ms–250ms hardware motion specs with zero laggy idle loops. */
object KinetiqMotion {
    fun <T> stateSnap(): TweenSpec<T> = tween(durationMillis = 160, easing = FastOutSlowInEasing)
    fun <T> panelTransition(): TweenSpec<T> = tween(durationMillis = 220, easing = FastOutSlowInEasing)

    fun pressSpring() = spring<Float>(dampingRatio = 0.85f, stiffness = 450f)
    fun gaugeSpring() = spring<Float>(dampingRatio = 0.85f, stiffness = 350f)
    fun springFloat() = spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 450f)
}
