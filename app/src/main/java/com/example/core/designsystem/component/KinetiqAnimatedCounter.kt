package com.example.core.designsystem.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import com.example.core.designsystem.motion.KinetiqMotion

/**
 * 120fps rolling vertical digit counter locked to `tnum` tabular figures so layout widths
 * remain rock-solid while values increment or decrement.
 */
@Composable
fun KinetiqAnimatedCounter(
    value: Int,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    maxLines: Int = 1,
    format: (Int) -> String = { it.toString() }
) {
    val tabularStyle = remember(style) {
        if (style.fontFeatureSettings?.contains("tnum") == true) style
        else style.copy(fontFeatureSettings = "tnum")
    }

    AnimatedContent(
        targetState = value,
        transitionSpec = {
            val slideUp = targetState >= initialState
            val enter = slideInVertically(animationSpec = KinetiqMotion.counterSpring()) { height ->
                if (slideUp) height / 2 else -height / 2
            } + fadeIn(animationSpec = KinetiqMotion.stateSnap())
            val exit = slideOutVertically(animationSpec = KinetiqMotion.counterSpring()) { height ->
                if (slideUp) -height / 2 else height / 2
            } + fadeOut(animationSpec = KinetiqMotion.stateSnap())
            (enter togetherWith exit).using(SizeTransform(clip = false))
        },
        modifier = modifier,
        label = "kinetiq_counter"
    ) { animatedValue ->
        Text(
            text = format(animatedValue),
            style = tabularStyle,
            color = color,
            maxLines = maxLines,
            softWrap = false,
            overflow = TextOverflow.Clip
        )
    }
}

/**
 * Variant for formatted pre-computed telemetry strings (e.g., volume `"4.2t"`, clock `"01:30"`).
 */
@Composable
fun KinetiqAnimatedMetricText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    maxLines: Int = 1
) {
    val tabularStyle = remember(style) {
        if (style.fontFeatureSettings?.contains("tnum") == true) style
        else style.copy(fontFeatureSettings = "tnum")
    }

    AnimatedContent(
        targetState = text,
        transitionSpec = {
            val enter = slideInVertically(animationSpec = KinetiqMotion.counterSpring()) { it / 3 } +
                fadeIn(animationSpec = KinetiqMotion.stateSnap())
            val exit = slideOutVertically(animationSpec = KinetiqMotion.counterSpring()) { -it / 3 } +
                fadeOut(animationSpec = KinetiqMotion.stateSnap())
            (enter togetherWith exit).using(SizeTransform(clip = false))
        },
        modifier = modifier,
        label = "kinetiq_metric_text"
    ) { targetText ->
        Text(
            text = targetText,
            style = tabularStyle,
            color = color,
            maxLines = maxLines,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}
