package com.example.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.common.DateUtils
import com.example.core.database.entity.WorkoutSessionEntity
import com.example.core.designsystem.component.KinetiqAnimatedMetricText
import com.example.core.designsystem.component.KinetiqSurfaceCard
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme
import com.example.core.model.SessionStatus
import kotlinx.coroutines.delay

/** Leaf 1-second active session banner (avoids parent recomposition). */
@Composable
internal fun ActiveSessionHomeBanner(
    session: WorkoutSessionEntity,
    onResume: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    var elapsedSec by remember(session.id, session.startTimeMillis, session.pausedAtEpochMs, session.accumulatedPausedSeconds) {
        mutableLongStateOf(computeSessionElapsedSeconds(session))
    }
    LaunchedEffect(session.id, session.status, session.pausedAtEpochMs, session.accumulatedPausedSeconds) {
        if (session.statusEnum() == SessionStatus.ACTIVE) {
            while (true) {
                elapsedSec = computeSessionElapsedSeconds(session)
                delay(1000L)
            }
        }
    }

    KinetiqSurfaceCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("resume_active_workout_banner"),
        accentBorder = true,
        elevated = true,
        onClick = onResume
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = KinetiqSpacing.Space12)) {
                Text("WORKOUT IN PROGRESS", style = type.labelMicro, color = colors.onAccentContainer)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = session.routineName,
                    style = type.titleCard,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                KinetiqAnimatedMetricText(
                    text = DateUtils.formatDurationMmSs(elapsedSec),
                    style = type.timerDisplay,
                    color = colors.accent
                )
                Text("Tap to resume", style = type.bodySecondary, color = colors.textSecondary)
            }
        }
    }
}

private fun computeSessionElapsedSeconds(session: WorkoutSessionEntity): Long {
    val endPoint = if (session.statusEnum() == SessionStatus.PAUSED && session.pausedAtEpochMs != null) {
        session.pausedAtEpochMs
    } else {
        System.currentTimeMillis()
    }
    return ((endPoint - session.startTimeMillis) / 1000L - session.accumulatedPausedSeconds)
        .coerceAtLeast(session.durationSeconds)
}
