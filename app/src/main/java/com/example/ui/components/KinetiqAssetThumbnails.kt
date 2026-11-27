package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.MuscleGroup
import com.example.ui.theme.KinetiqThemeExtras

@DrawableRes
fun muscleDrawableRes(group: MuscleGroup): Int {
    return when (group) {
        MuscleGroup.CHEST -> R.drawable.muscle_chest
        MuscleGroup.BACK -> R.drawable.muscle_back
        MuscleGroup.SHOULDERS -> R.drawable.muscle_shoulders
        MuscleGroup.BICEPS,
        MuscleGroup.TRICEPS,
        MuscleGroup.FOREARMS -> R.drawable.muscle_arms
        MuscleGroup.QUADRICEPS,
        MuscleGroup.HAMSTRINGS,
        MuscleGroup.GLUTES,
        MuscleGroup.CALVES -> R.drawable.muscle_legs
        MuscleGroup.CORE -> R.drawable.muscle_core
        MuscleGroup.CARDIO -> R.drawable.muscle_cardio
        MuscleGroup.FULL_BODY -> R.drawable.muscle_full_body
    }
}

@Composable
fun MuscleCategoryThumbnail(
    muscleGroup: MuscleGroup,
    size: Dp = 42.dp,
    cornerRadius: Dp = 12.dp,
    isCompleted: Boolean = false,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isCompleted) {
        KinetiqThemeExtras.colors.success
    } else {
        Color.White.copy(alpha = 0.08f)
    }

    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(cornerRadius),
        color = Color.Black,
        border = BorderStroke(0.5.dp, borderColor)
    ) {
        Image(
            painter = painterResource(id = muscleDrawableRes(muscleGroup)),
            contentDescription = muscleGroup.label,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}
