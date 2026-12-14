package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.data.local.ExerciseMotionType

/**
 * Optional paired static WebP keyframe fallback for a movement when an MP4 clip is absent.
 * All 24 [ExerciseMotionType] movements now ship compact looping MP4 clips in `assets/exercise_clips/`.
 */
data class IllustratedExerciseFrames(
    @DrawableRes val poseAtZeroRes: Int,
    @DrawableRes val poseAtOneRes: Int,
    val peakIsAtOne: Boolean
)

/**
 * Subtle warm coral-red anatomical muscle highlight color matching the studio athlete clips.
 */
fun anatomicalCoralHighlight(isDark: Boolean): Color =
    if (isDark) Color(0xFFE96E5B) else Color(0xFFDF5C49)

/**
 * Returns optional static keyframe drawables if bundled; returns `null` now that all 24 movements
 * use compact offline MP4 loops, keeping APK size minimal.
 */
fun illustratedFramesFor(motionType: ExerciseMotionType): IllustratedExerciseFrames? = null
