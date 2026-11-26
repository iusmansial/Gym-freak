package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ExerciseEntity
import com.example.data.local.SessionExerciseEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.local.WorkoutSetEntity
import com.example.data.model.SessionStatus
import com.example.data.model.UnitConverter
import com.example.data.model.UnitSystem
import com.example.ui.components.ActivityRing
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.KinetiqCard
import com.example.ui.components.MuscleIconBadge
import com.example.ui.icons.KinetiqIcons
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.theme.NumericLargeStyle
import com.example.ui.theme.NumericMediumStyle
import com.example.ui.theme.NumericSmallStyle
import com.example.ui.viewmodel.RestTimerState
import com.example.ui.viewmodel.WorkoutCompletionSummary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveWorkoutScreen(
    session: WorkoutSessionEntity,
    sessionExercises: List<SessionExerciseEntity>,
    allSets: List<WorkoutSetEntity>,
    exerciseLibrary: List<ExerciseEntity>,
    unitSystem: UnitSystem,
    elapsedSeconds: Long,
    restTimer: RestTimerState,
    defaultRestSeconds: Int,
    previousPerformanceLookup: (Long) -> String?,
    onMinimize: () -> Unit,
    onTogglePause: () -> Unit,
    onToggleSetCompleted: (WorkoutSetEntity, String, Int) -> Unit,
    onUpdateSetValues: (WorkoutSetEntity, Double?, Int) -> Unit,
    onAddSet: (Long, Boolean) -> Unit,
    onDeleteSet: (Long, Long) -> Unit,
    onAddExercise: (ExerciseEntity) -> Unit,
    onReplaceExercise: (SessionExerciseEntity, ExerciseEntity) -> Unit,
    onToggleSkipExercise: (SessionExerciseEntity) -> Unit,
    onUpdateExerciseNotes: (SessionExerciseEntity, String) -> Unit,
    onRemoveExercise: (Long) -> Unit,
    onStartCustomRest: (Int) -> Unit,
    onAdjustRest: (Int) -> Unit,
    onToggleRestPause: () -> Unit,
    onSkipRest: () -> Unit,
    onFinishWorkout: (String) -> Unit,
    onCancelWorkout: () -> Unit
) {
    BackHandler { onMinimize() }

    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    val isPaused = session.statusEnum() == SessionStatus.PAUSED

    val activeExercises = sessionExercises.filter { !it.isSkipped }
    val setsBySe = remember(allSets) { allSets.groupBy { it.sessionExerciseId } }
    val totalSets = activeExercises.sumOf { setsBySe[it.id].orEmpty().size }
    val completedSets = activeExercises.sumOf { se -> setsBySe[se.id].orEmpty().count { it.isCompleted } }
    val progress = if (totalSets > 0) completedSets.toFloat() / totalSets else 0f

    var showCancelConfirm by remember { mutableStateOf(false) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var showExercisePicker by remember { mutableStateOf(false) }
    var replaceTarget by remember { mutableStateOf<SessionExerciseEntity?>(null) }
    var notesTarget by remember { mutableStateOf<SessionExerciseEntity?>(null) }
    var showRestPresetsSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Top Focus Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(
                    onClick = onMinimize,
                    modifier = Modifier.testTag("live_workout_minimize_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Minimize workout"
                    )
                }
                Column {
                    Text(
                        text = session.routineName,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = formatElapsed(elapsedSeconds),
                            style = NumericSmallStyle,
                            color = if (isPaused) extras.calories else extras.accent
                        )
                        Text(
                            text = if (isPaused) " • PAUSED" else " • $completedSets/$totalSets sets",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { showRestPresetsSheet = true },
                    modifier = Modifier.testTag("live_rest_timer_btn")
                ) {
                    Icon(
                        imageVector = KinetiqIcons.RestTimer,
                        contentDescription = "Open rest timer",
                        tint = if (restTimer.isActive) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onTogglePause,
                    modifier = Modifier.testTag("live_pause_resume_btn")
                ) {
                    Icon(
                        imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = if (isPaused) "Resume" else "Pause",
                        tint = if (isPaused) extras.accent else MaterialTheme.colorScheme.onSurface
                    )
                }
                Button(
                    onClick = { showFinishDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extras.accent,
                        contentColor = extras.onAccent
                    ),
                    modifier = Modifier.testTag("live_finish_btn")
                ) {
                    Text("Finish", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Linear progress indicator
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp),
            color = extras.accent,
            trackColor = extras.subtleBorder
        )

        // Floating animated Rest Timer Banner
        AnimatedVisibility(
            visible = restTimer.isActive,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            RestTimerBanner(
                state = restTimer,
                onAdjust = onAdjustRest,
                onTogglePause = onToggleRestPause,
                onSkip = onSkipRest
            )
        }

        // Exercises List
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(sessionExercises, key = { it.id }) { se ->
                val sets = setsBySe[se.id].orEmpty().sortedBy { it.setNumber }
                val prevText = remember(se.exerciseId) { previousPerformanceLookup(se.exerciseId) }
                LiveExerciseCard(
                    sessionExercise = se,
                    sets = sets,
                    unitSystem = unitSystem,
                    previousPerformance = prevText,
                    onToggleSet = { set ->
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleSetCompleted(set, se.exerciseName, se.restSeconds)
                    },
                    onUpdateSet = onUpdateSetValues,
                    onAddSet = { onAddSet(se.id, se.isBodyweight) },
                    onDeleteSet = { setId -> onDeleteSet(setId, se.id) },
                    onReplace = {
                        replaceTarget = se
                        showExercisePicker = true
                    },
                    onToggleSkip = { onToggleSkipExercise(se) },
                    onEditNotes = { notesTarget = se },
                    onRemove = { onRemoveExercise(se.id) }
                )
            }

            // Add exercise & cancel actions
            item {
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                    onClick = {
                        replaceTarget = null
                        showExercisePicker = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("live_add_exercise_btn"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, extras.accent.copy(alpha = 0.5f))
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = extras.accent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Exercise", color = extras.accent, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(10.dp))
                TextButton(
                    onClick = { showCancelConfirm = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("live_cancel_workout_btn")
                ) {
                    Text("Cancel Workout", color = MaterialTheme.colorScheme.error)
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showCancelConfirm) {
        ConfirmActionDialog(
            title = "Cancel Workout?",
            message = "This will discard your current session and any uncompleted progress.",
            confirmLabel = "Discard Session",
            isDestructive = true,
            onConfirm = {
                showCancelConfirm = false
                onCancelWorkout()
            },
            onDismiss = { showCancelConfirm = false }
        )
    }

    if (showFinishDialog) {
        var sessionNotes by remember { mutableStateOf(session.notes) }
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text("Finish Workout?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "$completedSets of $totalSets sets completed in ${formatElapsed(elapsedSeconds)}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = sessionNotes,
                        onValueChange = { sessionNotes = it },
                        label = { Text("Session notes (optional)") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFinishDialog = false
                        onFinishWorkout(sessionNotes)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extras.accent,
                        contentColor = extras.onAccent
                    )
                ) {
                    Text("Complete & Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) { Text("Keep Training") }
            }
        )
    }

    if (notesTarget != null) {
        val target = notesTarget!!
        var noteText by remember(target.id) { mutableStateOf(target.notes) }
        AlertDialog(
            onDismissRequest = { notesTarget = null },
            title = { Text("Notes — ${target.exerciseName}") },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Form cues, seat pin, tempo...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateExerciseNotes(target, noteText)
                        notesTarget = null
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { notesTarget = null }) { Text("Cancel") }
            }
        )
    }

    if (showExercisePicker) {
        var query by remember { mutableStateOf("") }
        val filtered = remember(query, exerciseLibrary) {
            if (query.isBlank()) exerciseLibrary
            else exerciseLibrary.filter {
                it.name.contains(query, ignoreCase = true) ||
                    it.muscleEnum().label.contains(query, ignoreCase = true)
            }
        }
        ModalBottomSheet(onDismissRequest = { showExercisePicker = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = if (replaceTarget != null) "Replace ${replaceTarget!!.exerciseName}" else "Add Exercise to Workout",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search exercises or muscle group...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(
                    modifier = Modifier.height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { ex ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    val target = replaceTarget
                                    if (target != null) onReplaceExercise(target, ex)
                                    else onAddExercise(ex)
                                    showExercisePicker = false
                                    replaceTarget = null
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = extras.cardSurfaceElevated
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MuscleIconBadge(muscleGroup = ex.muscleEnum(), size = 36.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ex.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${ex.muscleEnum().label} • ${ex.equipmentEnum().label}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showRestPresetsSheet) {
        ModalBottomSheet(onDismissRequest = { showRestPresetsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Rest Timer Presets", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "Pick a quick countdown duration. Default rest is ${defaultRestSeconds}s.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(30, 60, 90, 120, 180).forEach { sec ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onStartCustomRest(sec)
                                    showRestPresetsSheet = false
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = extras.accentContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("${sec}s", style = NumericSmallStyle, color = extras.accent)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun RestTimerBanner(
    state: RestTimerState,
    onAdjust: (Int) -> Unit,
    onTogglePause: () -> Unit,
    onSkip: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val progress = if (state.totalSeconds > 0) state.remainingSeconds.toFloat() / state.totalSeconds else 0f
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(18.dp),
        color = extras.cardSurfaceElevated,
        border = BorderStroke(1.dp, extras.accent.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ActivityRing(
                    progress = progress,
                    color = extras.accent,
                    strokeWidth = 5.dp,
                    size = 52.dp
                ) {
                    Text(
                        text = "${state.remainingSeconds}s",
                        style = NumericSmallStyle,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "REST TIMER",
                        style = MaterialTheme.typography.labelMedium,
                        color = extras.accent
                    )
                    Text(
                        text = state.label.ifEmpty { "Recover for next set" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                RestAdjustPill("-15s") { onAdjust(-15) }
                RestAdjustPill("+15s") { onAdjust(15) }
                IconButton(onClick = onTogglePause, modifier = Modifier.size(38.dp)) {
                    Icon(
                        imageVector = if (state.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = "Pause rest timer",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = onSkip, modifier = Modifier.size(38.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Skip rest timer",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun RestAdjustPill(text: String, onClick: () -> Unit) {
    val extras = KinetiqThemeExtras.colors
    Surface(
        modifier = Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = extras.cardSurface
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text, style = NumericSmallStyle, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun LiveExerciseCard(
    sessionExercise: SessionExerciseEntity,
    sets: List<WorkoutSetEntity>,
    unitSystem: UnitSystem,
    previousPerformance: String?,
    onToggleSet: (WorkoutSetEntity) -> Unit,
    onUpdateSet: (WorkoutSetEntity, Double?, Int) -> Unit,
    onAddSet: () -> Unit,
    onDeleteSet: (Long) -> Unit,
    onReplace: () -> Unit,
    onToggleSkip: () -> Unit,
    onEditNotes: () -> Unit,
    onRemove: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    var menuExpanded by remember { mutableStateOf(false) }
    val allDone = sets.isNotEmpty() && sets.all { it.isCompleted }

    KinetiqCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                MuscleIconBadge(
                    muscleGroup = sessionExercise.muscleEnum(),
                    size = 40.dp,
                    tint = if (allDone) extras.success else extras.accent,
                    containerColor = if (allDone) extras.success.copy(alpha = 0.16f) else extras.accentContainer
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = sessionExercise.exerciseName,
                        style = MaterialTheme.typography.titleMedium,
                        textDecoration = if (sessionExercise.isSkipped) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (sessionExercise.isSkipped) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (sessionExercise.isSkipped) "Skipped" else "${sets.count { it.isCompleted }}/${sets.size} done",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (allDone) extras.success else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (previousPerformance != null) {
                            Text(
                                text = "• Prev $previousPerformance",
                                style = MaterialTheme.typography.labelSmall,
                                color = extras.accent
                            )
                        }
                    }
                }
            }

            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "Exercise options")
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text("Exercise Notes") },
                        leadingIcon = { Icon(Icons.Rounded.EditNote, null) },
                        onClick = { menuExpanded = false; onEditNotes() }
                    )
                    DropdownMenuItem(
                        text = { Text("Replace Exercise") },
                        leadingIcon = { Icon(Icons.Rounded.SwapHoriz, null) },
                        onClick = { menuExpanded = false; onReplace() }
                    )
                    DropdownMenuItem(
                        text = { Text(if (sessionExercise.isSkipped) "Restore Exercise" else "Skip Exercise") },
                        leadingIcon = { Icon(Icons.Rounded.SkipNext, null) },
                        onClick = { menuExpanded = false; onToggleSkip() }
                    )
                    DropdownMenuItem(
                        text = { Text("Remove", color = MaterialTheme.colorScheme.error) },
                        leadingIcon = { Icon(Icons.Rounded.DeleteOutline, null, tint = MaterialTheme.colorScheme.error) },
                        onClick = { menuExpanded = false; onRemove() }
                    )
                }
            }
        }

        if (sessionExercise.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = sessionExercise.notes,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (!sessionExercise.isSkipped) {
            Spacer(modifier = Modifier.height(12.dp))
            // Column headers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("SET", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(34.dp))
                if (!sessionExercise.isBodyweight) {
                    Text(unitSystem.weightUnit.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                } else {
                    Text("TYPE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                }
                Text("REPS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Text("DONE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(64.dp), textAlign = TextAlign.Center)
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                sets.forEach { set ->
                    LiveSetRow(
                        set = set,
                        isBodyweight = sessionExercise.isBodyweight,
                        unitSystem = unitSystem,
                        canDelete = sets.size > 1,
                        onToggle = { onToggleSet(set) },
                        onUpdate = { w, r -> onUpdateSet(set, w, r) },
                        onDelete = { onDeleteSet(set.id) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            TextButton(
                onClick = onAddSet,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = extras.accent)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Set", color = extras.accent, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun LiveSetRow(
    set: WorkoutSetEntity,
    isBodyweight: Boolean,
    unitSystem: UnitSystem,
    canDelete: Boolean,
    onToggle: () -> Unit,
    onUpdate: (Double?, Int) -> Unit,
    onDelete: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val displayWeightInit = set.weightKg?.let {
        val v = UnitConverter.displayWeightValue(it, unitSystem)
        if (v % 1.0 == 0.0) v.toInt().toString() else String.format("%.1f", v)
    } ?: ""
    var weightText by remember(set.id, set.weightKg, unitSystem) { mutableStateOf(displayWeightInit) }
    var repsText by remember(set.id, set.actualReps) { mutableStateOf(set.actualReps.toString()) }

    val rowBg by animateColorAsState(
        targetValue = if (set.isCompleted) extras.accentContainer.copy(alpha = 0.65f) else extras.cardSurfaceElevated,
        label = "set_row_bg"
    )
    val checkScale by animateFloatAsState(
        targetValue = if (set.isCompleted) 1.05f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "set_check_scale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(rowBg)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (set.isCompleted) extras.accent else extras.cardSurface),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${set.setNumber}",
                style = NumericSmallStyle,
                color = if (set.isCompleted) extras.onAccent else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (!isBodyweight) {
            CompactNumberInput(
                value = weightText,
                onValueChange = { raw ->
                    weightText = raw
                    val parsed = raw.toDoubleOrNull()
                    if (parsed != null) {
                        onUpdate(UnitConverter.toKg(parsed, unitSystem), repsText.toIntOrNull() ?: set.actualReps)
                    } else if (raw.isEmpty()) {
                        onUpdate(null, repsText.toIntOrNull() ?: set.actualReps)
                    }
                },
                placeholder = "0",
                isDecimal = true,
                modifier = Modifier.weight(1f)
            )
        } else {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(extras.cardSurface),
                contentAlignment = Alignment.Center
            ) {
                Text("Bodyweight", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        CompactNumberInput(
            value = repsText,
            onValueChange = { raw ->
                repsText = raw
                val parsed = raw.toIntOrNull()
                if (parsed != null) {
                    val kg = weightText.toDoubleOrNull()?.let { UnitConverter.toKg(it, unitSystem) }
                    onUpdate(if (isBodyweight) null else kg, parsed)
                }
            },
            placeholder = "${set.targetReps}",
            isDecimal = false,
            modifier = Modifier.weight(1f)
        )

        Box(
            modifier = Modifier
                .width(56.dp)
                .height(38.dp)
                .scale(checkScale)
                .clip(RoundedCornerShape(10.dp))
                .background(if (set.isCompleted) extras.accent else extras.cardSurface)
                .clickable(onClick = onToggle)
                .testTag("set_done_${set.id}"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Mark set completed",
                tint = if (set.isCompleted) extras.onAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }

        if (canDelete && !set.isCompleted) {
            IconButton(onClick = onDelete, modifier = Modifier.size(26.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Delete set",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun CompactNumberInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isDecimal: Boolean,
    modifier: Modifier = Modifier
) {
    val extras = KinetiqThemeExtras.colors
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(extras.cardSurface)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                style = NumericMediumStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }
        BasicTextField(
            value = value,
            onValueChange = { next ->
                val allowed = if (isDecimal) next.filter { it.isDigit() || it == '.' } else next.filter { it.isDigit() }
                if (allowed.length <= 6) onValueChange(allowed)
            },
            singleLine = true,
            textStyle = NumericMediumStyle.copy(
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            ),
            cursorBrush = SolidColor(extras.accent),
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isDecimal) KeyboardType.Decimal else KeyboardType.Number
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun WorkoutCompletionDialog(
    summary: WorkoutCompletionSummary,
    unitSystem: UnitSystem,
    onDismiss: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(extras.accentContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = KinetiqIcons.WorkoutComplete,
                    contentDescription = "Workout complete",
                    tint = extras.accent,
                    modifier = Modifier.size(30.dp)
                )
            }
        },
        title = {
            Text(
                text = "Session Complete",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = summary.routineName,
                    style = MaterialTheme.typography.titleMedium,
                    color = extras.accent
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SummaryStat("DURATION", formatElapsed(summary.durationSeconds))
                    SummaryStat("SETS", "${summary.setsCompleted}")
                    SummaryStat("VOLUME", UnitConverter.formatWeight(summary.totalVolumeKg, unitSystem))
                }
                if (summary.newPrCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = extras.accentContainer
                    ) {
                        Text(
                            text = "${summary.newPrCount} New Personal Record${if (summary.newPrCount > 1) "s" else ""} Set",
                            style = MaterialTheme.typography.labelLarge,
                            color = extras.accent,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = extras.accent,
                    contentColor = extras.onAccent
                )
            ) {
                Text("Done", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun SummaryStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = NumericLargeStyle, color = MaterialTheme.colorScheme.onSurface)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
