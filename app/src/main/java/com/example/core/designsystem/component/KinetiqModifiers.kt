package com.example.core.designsystem.component

import androidx.compose.ui.Modifier
import com.example.core.designsystem.motion.KinetiqMotion
import com.example.core.designsystem.motion.kinetiqPressable

/** Tactile hardware press-scale click modifier (`0.96f` spring physics, `>= 48.dp` recommended). */
fun Modifier.kinetiqPressClickable(
    enabled: Boolean = true,
    scaleDown: Float = KinetiqMotion.PRESS_SCALE,
    onClick: () -> Unit
): Modifier = kinetiqPressable(
    enabled = enabled,
    pressScale = scaleDown,
    onClick = onClick
)
