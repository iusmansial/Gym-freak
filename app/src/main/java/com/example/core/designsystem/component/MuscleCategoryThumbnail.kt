package com.example.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme
import com.example.core.model.MuscleGroup

@DrawableRes
fun muscleCategoryDrawableRes(group: MuscleGroup): Int = when (group) {
    MuscleGroup.CHEST -> R.drawable.muscle_chest
    MuscleGroup.BACK -> R.drawable.muscle_back
    MuscleGroup.SHOULDERS -> R.drawable.muscle_shoulders
    MuscleGroup.BICEPS, MuscleGroup.TRICEPS, MuscleGroup.FOREARMS -> R.drawable.muscle_arms
    MuscleGroup.QUADRICEPS, MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES, MuscleGroup.CALVES -> R.drawable.muscle_legs
    MuscleGroup.CORE -> R.drawable.muscle_core
    MuscleGroup.CARDIO -> R.drawable.muscle_cardio
    MuscleGroup.FULL_BODY -> R.drawable.muscle_full_body
}

/**
 * Mounts `#000000`-baked `muscle_*.webp` inside a machined Dark Emblem Frame (`#141416`)
 * with `1.dp` hairline border so medallions stay cohesive on both Obsidian Dark and Warm Paper Light.
 */
@Composable
fun MuscleCategoryThumbnail(
    muscleGroup: MuscleGroup,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    isCompleted: Boolean = false
) {
    val colors = KinetiqTheme.colors
    val radius = if (size <= 38.dp) 10.dp else KinetiqSpacing.RadiusControl
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(radius),
        color = colors.emblemFrame,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(
            KinetiqSpacing.HairlineWidth,
            if (isCompleted) colors.success else colors.borderHairline
        )
    ) {
        Image(
            painter = painterResource(id = muscleCategoryDrawableRes(muscleGroup)),
            contentDescription = muscleGroup.label,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/** Purposeful hardware empty state with centered vector emblem and optional 1-tap CTA. */
@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    KinetiqSurfaceCard(
        modifier = modifier.fillMaxWidth(),
        padding = KinetiqSpacing.Space20
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(KinetiqSpacing.Space12))
            Text(
                text = title,
                style = type.titleCard,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(KinetiqSpacing.Space4))
            Text(
                text = description,
                style = type.bodySecondary,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = KinetiqSpacing.Space8)
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(KinetiqSpacing.Space16))
                KinetiqPrimaryButton(
                    text = actionLabel,
                    onClick = onAction,
                    height = KinetiqSpacing.MinTouchTarget
                )
            }
        }
    }
}
