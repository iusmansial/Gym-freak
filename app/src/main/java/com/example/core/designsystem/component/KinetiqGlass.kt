package com.example.core.designsystem.component

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme

/**
 * Restrained top-radial atmospheric wash behind primary canvas headers (`8%–12%` opacity).
 * Uses `drawWithCache` so gradients allocate only on size or polarity changes.
 */
fun Modifier.kinetiqAmbientWash(
    accentTint: Color,
    slateTint: Color,
    heightFraction: Float = 0.42f
): Modifier = drawWithCache {
    val maxDim = maxOf(size.width, size.height * heightFraction)
    val accentRadius = (maxDim * 0.85f).coerceAtLeast(1f)
    val slateRadius = (maxDim * 0.95f).coerceAtLeast(1f)
    val accentCenter = Offset(size.width * 0.82f, size.height * 0.06f)
    val slateCenter = Offset(size.width * 0.16f, size.height * 0.02f)

    val accentBrush = Brush.radialGradient(
        colors = listOf(accentTint, Color.Transparent),
        center = accentCenter,
        radius = accentRadius
    )
    val slateBrush = Brush.radialGradient(
        colors = listOf(slateTint, Color.Transparent),
        center = slateCenter,
        radius = slateRadius
    )

    onDrawBehind {
        drawRect(brush = slateBrush)
        drawRect(brush = accentBrush)
    }
}

/**
 * Tactile Obsidian Glass panel background + 1.dp specular light-rim brush (`0.dp` shadow).
 * Draws base depth gradient, subtle outer paper hairline, and top-lit specular rim in one cached pass.
 */
fun Modifier.kinetiqGlassPanel(
    shape: Shape,
    cornerRadius: Dp,
    topColor: Color,
    bottomColor: Color,
    baseHairline: Color,
    specularTop: Color,
    specularBottom: Color,
    borderWidth: Dp = KinetiqSpacing.HairlineWidth,
    overrideBorderColor: Color? = null
): Modifier = this
    .clip(shape)
    .drawWithCache {
        val radiusPx = cornerRadius.toPx()
        val strokePx = borderWidth.toPx()
        val halfStroke = strokePx / 2f
        val cr = CornerRadius(radiusPx, radiusPx)
        val strokeSize = Size(size.width - strokePx, size.height - strokePx)
        val strokeOffset = Offset(halfStroke, halfStroke)

        val fillBrush = Brush.verticalGradient(colors = listOf(topColor, bottomColor))
        val rimBrush = if (overrideBorderColor != null) {
            Brush.verticalGradient(
                colors = listOf(
                    overrideBorderColor,
                    overrideBorderColor.copy(alpha = 0.65f)
                )
            )
        } else {
            Brush.verticalGradient(colors = listOf(specularTop, specularBottom))
        }
        val strokeStyle = Stroke(width = strokePx)

        onDrawBehind {
            drawRoundRect(brush = fillBrush, cornerRadius = cr)
            drawRoundRect(
                color = baseHairline,
                topLeft = strokeOffset,
                size = strokeSize,
                cornerRadius = cr,
                style = strokeStyle
            )
            drawRoundRect(
                brush = rimBrush,
                topLeft = strokeOffset,
                size = strokeSize,
                cornerRadius = cr,
                style = strokeStyle
            )
        }
    }

/**
 * Renders the translucent frosted backing behind `KinetiqBottomNavBar` and `HomeThumbDock`.
 * Applies a static API 31+ RenderEffect refraction layer behind (never over icons/labels),
 * falling back cleanly to translucent `78%–86%` glass on API < 31 with top specular hairline.
 */
@Composable
fun KinetiqFrostedBackdrop(
    modifier: Modifier = Modifier,
    topSpecularColor: Color = KinetiqTheme.colors.chromeSpecularTop,
    glassColor: Color = KinetiqTheme.colors.chromeGlass,
    edgeSheenColor: Color = KinetiqTheme.colors.specularTop
) {
    val sheenBrush = remember(glassColor, edgeSheenColor) {
        Brush.verticalGradient(
            colors = listOf(
                glassColor.copy(alpha = (glassColor.alpha + 0.04f).coerceAtMost(0.92f)),
                glassColor
            )
        )
    }

    Box(modifier = modifier) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .staticApi31GlassBlur()
                    .background(edgeSheenColor.copy(alpha = 0.08f))
            )
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(sheenBrush)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(KinetiqSpacing.HairlineWidth)
                .drawBehind { drawRect(topSpecularColor) }
        )
    }
}

private fun Modifier.staticApi31GlassBlur(): Modifier = composed {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return@composed this
    val effect = remember { createStaticGlassBlurEffect() }
    this.graphicsLayer { renderEffect = effect }
}

@RequiresApi(Build.VERSION_CODES.S)
private fun createStaticGlassBlurEffect() =
    RenderEffect.createBlurEffect(20f, 20f, Shader.TileMode.CLAMP).asComposeRenderEffect()
