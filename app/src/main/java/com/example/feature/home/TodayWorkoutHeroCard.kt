package com.example.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.common.DateUtils
import com.example.core.designsystem.component.EmptyStateView
import com.example.core.designsystem.component.KinetiqSecondaryButton
import com.example.core.designsystem.component.KinetiqSurfaceCard
import com.example.core.designsystem.component.MuscleCategoryThumbnail
import com.example.core.designsystem.component.kinetiqPressClickable
import com.example.core.designsystem.icon.KinetiqIcons
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme
import com.example.core.model.TrackingMode
import java.util.Locale

/** Glanceable workout split preview or dual-polarity Recovery / Empty Schedule state. */
@Composable
internal fun TodayWorkoutHeroCard(
    uiState: HomeUiState,
    onResetToToday: () -> Unit,
    onNavigateToWorkouts: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    val isViewingToday = uiState.selectedDow == uiState.todayDow
    val dayTitle = if (isViewingToday) "TODAY'S SPLIT" else "${DateUtils.dayNameFull(uiState.selectedDow).uppercase(Locale.US)}'S SPLIT"
    val workout = uiState.selectedDayWorkout

    if (workout == null && !uiState.hasAnyRoutine) {
        EmptyStateView(
            icon = KinetiqIcons.FullBody,
            title = "No Training Split Active",
            description = "Browse a starter 3–5 day split in Workouts or start a quick session below.",
            actionLabel = "Browse Splits",
            onAction = onNavigateToWorkouts,
            modifier = modifier
        )
        return
    }

    KinetiqSurfaceCard(
        modifier = modifier.fillMaxWidth(),
        accentBorder = workout != null && isViewingToday && !uiState.completedToday
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(dayTitle, style = type.labelMicro, color = colors.onAccentContainer)
            when {
                !isViewingToday -> Surface(
                    modifier = Modifier
                        .defaultMinSize(minWidth = KinetiqSpacing.MinTouchTarget, minHeight = KinetiqSpacing.MinTouchTarget)
                        .clip(RoundedCornerShape(KinetiqSpacing.RadiusControl))
                        .kinetiqPressClickable(onClick = onResetToToday),
                    shape = RoundedCornerShape(KinetiqSpacing.RadiusControl),
                    color = colors.surfaceElevated,
                    shadowElevation = 0.dp,
                    tonalElevation = 0.dp,
                    border = BorderStroke(KinetiqSpacing.HairlineWidth, colors.borderHairline)
                ) {
                    Box(modifier = Modifier.padding(horizontal = KinetiqSpacing.Space12), contentAlignment = Alignment.Center) {
                        Text("Today", style = type.labelMicro, color = colors.onAccentContainer)
                    }
                }
                uiState.completedToday -> Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = colors.successContainer,
                    shadowElevation = 0.dp,
                    tonalElevation = 0.dp,
                    border = BorderStroke(KinetiqSpacing.HairlineWidth, colors.success)
                ) {
                    Text(
                        "Completed",
                        style = type.labelMicro,
                        color = colors.onSuccessContainer,
                        modifier = Modifier.padding(horizontal = KinetiqSpacing.Space8, vertical = 4.dp)
                    )
                }
                uiState.activePlanName != null -> Text(
                    text = uiState.activePlanName,
                    style = type.bodySecondary,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(KinetiqSpacing.Space8))

        if (workout != null) {
            Text(workout.routineName, style = type.headlineSection, color = colors.textPrimary)
            if (workout.focusTag.isNotBlank()) {
                Text(workout.focusTag, style = type.bodySecondary, color = colors.textSecondary)
            }
            if (workout.totalWorkingSets > 0) {
                Spacer(modifier = Modifier.height(KinetiqSpacing.Space8))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.surfaceElevated,
                    shadowElevation = 0.dp,
                    tonalElevation = 0.dp,
                    border = BorderStroke(KinetiqSpacing.HairlineWidth, colors.borderHairline)
                ) {
                    Text(
                        text = "~${workout.estimatedMinutes}m • ${workout.totalWorkingSets} sets",
                        style = type.metricMicro,
                        color = colors.onAccentContainer,
                        modifier = Modifier.padding(horizontal = KinetiqSpacing.Space8, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(KinetiqSpacing.Space12))
            workout.exercises.forEach { ex ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        MuscleCategoryThumbnail(muscleGroup = ex.muscleGroup, size = 32.dp)
                        Spacer(modifier = Modifier.width(KinetiqSpacing.Space8))
                        Text(
                            text = ex.name,
                            style = type.bodyPrimary.copy(fontWeight = FontWeight.Medium),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(KinetiqSpacing.Space8))
                    val metricText = if (ex.trackingMode == TrackingMode.DURATION_SECONDS) {
                        "${ex.targetSets} × ${DateUtils.formatDurationMmSs(ex.targetReps.toLong())}"
                    } else {
                        "${ex.targetSets} × ${ex.targetReps}"
                    }
                    Text(metricText, style = type.metricMicro, color = colors.textSecondary)
                }
            }
            if (workout.extraCount > 0) {
                Text(
                    text = "+${workout.extraCount} more exercises",
                    style = type.bodySecondary,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        } else {
            RestDayRecoveryContent(onNavigateToWorkouts = onNavigateToWorkouts)
        }
    }
}

@Composable
private fun RestDayRecoveryContent(onNavigateToWorkouts: () -> Unit) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(width = 88.dp, height = 68.dp),
            shape = RoundedCornerShape(KinetiqSpacing.RadiusControl),
            color = if (colors.isDark) colors.emblemFrame else colors.surfaceElevated,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
            border = BorderStroke(KinetiqSpacing.HairlineWidth, colors.borderHairline)
        ) {
            if (colors.isDark) {
                Image(
                    painter = painterResource(id = R.drawable.visual_rest_day),
                    contentDescription = "Planned recovery day",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(contentAlignment = Alignment.Center) {
                    Icon(KinetiqIcons.RestTimer, "Planned recovery day", tint = colors.onAccentContainer, modifier = Modifier.size(28.dp))
                }
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text("Planned Recovery", style = type.titleCard, color = colors.textPrimary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                "Rest day keeps your streak alive. Focus on mobility, sleep, hydration & protein.",
                style = type.bodySecondary,
                color = colors.textSecondary
            )
        }
    }
    Spacer(modifier = Modifier.height(KinetiqSpacing.Space12))
    KinetiqSecondaryButton(
        text = "Edit Weekly Schedule",
        onClick = onNavigateToWorkouts,
        modifier = Modifier.fillMaxWidth()
    )
}
