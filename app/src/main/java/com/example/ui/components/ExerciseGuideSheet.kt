package com.example.ui.components

import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ExerciseCoachingGuide
import com.example.data.local.ExerciseEntity
import com.example.data.model.UnitConverter
import com.example.data.model.UnitSystem
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.theme.NumericSmallStyle
import com.example.ui.viewmodel.ExerciseRecord

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExerciseGuideSheet(
    exercise: ExerciseEntity,
    unitSystem: UnitSystem = UnitSystem.METRIC,
    personalRecord: ExerciseRecord? = null,
    onToggleFavorite: ((Long, Boolean) -> Unit)? = null,
    onUpdateNotes: ((ExerciseEntity, String) -> Unit)? = null,
    onDeleteCustom: ((Long) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val guide = remember(exercise.id, exercise.name, exercise.muscleGroup, exercise.equipment, exercise.instructions) {
        ExerciseCoachingGuide.forExercise(exercise)
    }

    var isFavorite by remember(exercise.id, exercise.isFavorite) { mutableStateOf(exercise.isFavorite) }
    var noteText by remember(exercise.id, exercise.name, exercise.notes) { mutableStateOf(exercise.notes) }
    var activeStepIndex by remember(exercise.id, exercise.name) { mutableIntStateOf(-1) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extras.cardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    MuscleCategoryThumbnail(
                        muscleGroup = exercise.muscleEnum(),
                        size = 48.dp,
                        cornerRadius = 12.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = exercise.name,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("exercise_guide_title")
                        )
                        Text(
                            text = "${exercise.muscleEnum().label} • ${exercise.equipmentEnum().label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onToggleFavorite != null) {
                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleFavorite(exercise.id, isFavorite)
                                isFavorite = !isFavorite
                            },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isFavorite) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("exercise_guide_close_btn")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close exercise guide")
                    }
                }
            }

            // Offline Animated Exercise Form Demo
            ExerciseDemoPlayerCard(
                exercise = exercise,
                guide = guide,
                onActiveStepChange = { activeStepIndex = it }
            )

            // Exercise Information Metadata Strip
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GuideMetaPill(
                    label = guide.difficulty.uppercase(),
                    accented = true
                )
                GuideMetaPill(
                    label = "Target: ${exercise.muscleEnum().label}"
                )
                if (guide.secondaryMuscles.isNotEmpty()) {
                    GuideMetaPill(
                        label = "Assisting: ${guide.secondaryMuscles.joinToString(", ")}"
                    )
                }
                GuideMetaPill(
                    label = "${exercise.defaultSets}×${exercise.defaultReps} • Rest ${exercise.defaultRestSeconds}s" +
                        if (exercise.isBodyweight) " • Bodyweight" else ""
                )
            }

            // Personal Record Card
            if (personalRecord != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = KinetiqSquircleMedium,
                    color = extras.accentContainer,
                    border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("PERSONAL RECORD", style = MaterialTheme.typography.labelSmall, color = extras.accent)
                            val bestLabel = if (personalRecord.bestWeightKg > 0.0) {
                                "${UnitConverter.formatWeight(personalRecord.bestWeightKg, unitSystem)} × ${personalRecord.bestReps}"
                            } else {
                                "${personalRecord.bestReps} reps"
                            }
                            Text(bestLabel, style = MaterialTheme.typography.titleMedium)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("EST. 1RM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                if (personalRecord.bestWeightKg > 0.0) {
                                    UnitConverter.formatWeight(personalRecord.estimated1RmKg, unitSystem)
                                } else {
                                    "${personalRecord.bestReps} reps"
                                },
                                style = NumericSmallStyle
                            )
                        }
                    }
                }
            }

            // Step-by-Step Form Cues (Synced with Animation Phase)
            Text("How to Perform", style = MaterialTheme.typography.titleSmall)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                guide.steps.forEachIndexed { idx, step ->
                    val isCurrent = idx == activeStepIndex
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = KinetiqSquircleSmall,
                        color = if (isCurrent) extras.accentContainer.copy(alpha = 0.45f) else extras.cardSurfaceElevated,
                        border = BorderStroke(
                            if (isCurrent) 1.dp else 0.5.dp,
                            if (isCurrent) extras.accent.copy(alpha = 0.65f) else extras.subtleBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(if (isCurrent) extras.accent else extras.cardSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = NumericSmallStyle,
                                    color = if (isCurrent) extras.onAccent else extras.accent
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Common Mistake & Breathing Cues
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = KinetiqSquircleMedium,
                color = extras.cardSurfaceElevated,
                border = BorderStroke(0.5.dp, extras.subtleBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "COMMON MISTAKE TO AVOID",
                            style = MaterialTheme.typography.labelSmall,
                            color = extras.fat
                        )
                        Text(
                            text = guide.commonMistake,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "BREATHING & TEMPO",
                            style = MaterialTheme.typography.labelSmall,
                            color = extras.success
                        )
                        Text(
                            text = guide.breathingCue,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Optional Online Video Tutorial Launcher (zero APK bloat)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clip(KinetiqSquircleMedium)
                    .pressScaleClickable(scaleDown = 0.98f) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val url = ExerciseCoachingGuide.videoSearchUrl(exercise.name)
                        val launched = runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, url.toUri()).apply {
                                if (context !is android.app.Activity) {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                            }
                            context.startActivity(intent)
                        }.isSuccess
                        if (!launched) {
                            Toast.makeText(
                                context,
                                "No browser or video app available to open tutorial",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    .testTag("exercise_video_tutorial_btn"),
                shape = KinetiqSquircleMedium,
                color = extras.cardSurfaceElevated,
                border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OndemandVideo,
                            contentDescription = null,
                            tint = extras.accent,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Watch Video Tutorial",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Opens YouTube form guide (requires internet)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Open external video",
                        tint = extras.accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Personal Notes & Custom Delete (when enabled, e.g. Exercise Library)
            if (onUpdateNotes != null) {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Personal Exercise Notes") },
                    shape = KinetiqSquircleSmall,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (exercise.isCustom && onDeleteCustom != null) {
                        OutlinedButton(
                            onClick = {
                                onDeleteCustom(exercise.id)
                                onDismiss()
                            },
                            shape = KinetiqSquircleMedium,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Delete", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    Button(
                        onClick = {
                            onUpdateNotes(exercise, noteText)
                            onDismiss()
                        },
                        shape = KinetiqSquircleMedium,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = extras.accent,
                            contentColor = extras.onAccent
                        )
                    ) {
                        Text("Save Notes", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideMetaPill(
    label: String,
    accented: Boolean = false
) {
    val extras = KinetiqThemeExtras.colors
    Surface(
        shape = KinetiqSquircleSmall,
        color = if (accented) extras.accentContainer else extras.cardSurfaceElevated,
        border = BorderStroke(
            0.5.dp,
            if (accented) extras.accent.copy(alpha = 0.45f) else extras.subtleBorder
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (accented) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}
