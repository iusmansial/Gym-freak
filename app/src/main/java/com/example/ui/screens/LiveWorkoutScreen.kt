package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Whatshot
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ExerciseCoachingGuide
import com.example.data.local.ExerciseEntity
import com.example.data.local.SessionExerciseEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.local.WorkoutSetEntity
import com.example.data.model.ProGymAnalytics
import com.example.data.model.ProgressiveOverloadHint
import com.example.data.model.SessionStatus
import com.example.data.model.SetType
import com.example.data.model.UnitConverter
import com.example.data.model.UnitSystem
import com.example.ui.components.ActivityRing
import com.example.ui.components.BarbellPlateCalculatorSheet
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.ExercisePickerSheet
import com.example.ui.components.KinetiqCard
import com.example.ui.components.KinetiqSquircleLarge
import com.example.ui.components.KinetiqSquircleMedium
import com.example.ui.components.KinetiqSquircleSmall
import com.example.ui.components.MuscleCategoryThumbnail
import com.example.ui.components.RpePickerSheet
import com.example.ui.components.pressScaleClickable
import com.example.ui.icons.KinetiqIcons
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.theme.NumericLargeStyle
import com.example.ui.theme.NumericMediumStyle
import com.example.ui.theme.NumericSmallStyle
import com.example.ui.viewmodel.ExerciseRecord
import com.example.ui.viewmodel.RestTimerState
import com.example.ui.viewmodel.WorkoutCompletionSummary
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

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
    onCancelWorkout: () -> Unit,
    onAddExercises: (List<ExerciseEntity>) -> Unit = { it.forEach(onAddExercise) },
    onCreateCustomExercise: ((ExerciseEntity, (ExerciseEntity) -> Unit) -> Unit)? = null,
    previousPerformanceMap: Map<Long, String> = emptyMap(),
    elapsedSecondsFlow: StateFlow<Long>? = null,
    restTimerFlow: StateFlow<RestTimerState>? = null,
    onUpdateSetType: (WorkoutSetEntity, SetType) -> Unit = { _, _ -> },
    personalRecords: List<ExerciseRecord> = emptyList(),
    overloadSuggestions: Map<Long, ProgressiveOverloadHint> = emptyMap(),
    onUpdateSetRpe: (WorkoutSetEntity, Double?) -> Unit = { _, _ -> },
    onGenerateWarmups: (Long) -> Unit = {},
    onToggleSupersetWithNext: (Long) -> Unit = {},
    onUnlinkSuperset: (Long) -> Unit = {}
) {
    BackHandler { onMinimize() }

    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    val isPaused = session.statusEnum() == SessionStatus.PAUSED

    val activeExercises = remember(sessionExercises) { sessionExercises.filter { !it.isSkipped } }
    val setsBySe = remember(allSets) { allSets.groupBy { it.sessionExerciseId } }
    val totalSets = remember(activeExercises, setsBySe) {
        activeExercises.sumOf { setsBySe[it.id].orEmpty().size }
    }
    val completedSets = remember(activeExercises, setsBySe) {
        activeExercises.sumOf { se -> setsBySe[se.id].orEmpty().count { it.isCompleted } }
    }
    val progress = if (totalSets > 0) completedSets.toFloat() / totalSets else 0f

    val exerciseLibraryMap = remember(exerciseLibrary) { exerciseLibrary.associateBy { it.id } }
    val prBest1RmMap = remember(personalRecords) { personalRecords.associate { it.exerciseId to it.estimated1RmKg } }

    var showCancelConfirm by remember { mutableStateOf(false) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var showExercisePicker by remember { mutableStateOf(false) }
    var replaceTarget by remember { mutableStateOf<SessionExerciseEntity?>(null) }
    var notesTarget by remember { mutableStateOf<SessionExerciseEntity?>(null) }
    var showRestPresetsSheet by remember { mutableStateOf(false) }
    var plateCalcTarget by remember { mutableStateOf<Pair<Double, ((Double) -> Unit)?>?>(null) }
    var formCoachTarget by remember { mutableStateOf<ExerciseEntity?>(null) }
    var rpePickerTarget by remember { mutableStateOf<Pair<WorkoutSetEntity, String>?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Top Focus Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onMinimize,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("live_workout_minimize_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Minimize workout",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Spacer(modifier = Modifier.width(2.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = session.routineName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            LiveElapsedClockText(
                                elapsedSecondsFlow = elapsedSecondsFlow,
                                fallbackSeconds = elapsedSeconds,
                                isPaused = isPaused
                            )
                            Text(
                                text = if (isPaused) "• PAUSED" else "• $completedSets/$totalSets sets",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    letterSpacing = (-0.2).sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(0.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            val firstWeighted = allSets.firstOrNull { (it.weightKg ?: 0.0) > 0.0 }?.weightKg ?: 60.0
                            plateCalcTarget = firstWeighted to null
                        },
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("live_plate_calc_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Calculate,
                            contentDescription = "Open plate calculator",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    LiveRestTimerIconButton(
                        restTimerFlow = restTimerFlow,
                        fallbackTimer = restTimer,
                        onClick = { showRestPresetsSheet = true }
                    )
                    IconButton(
                        onClick = onTogglePause,
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("live_pause_resume_btn")
                    ) {
                        Icon(
                            imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            contentDescription = if (isPaused) "Resume" else "Pause",
                            tint = if (isPaused) extras.accent else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            showFinishDialog = true
                        },
                        shape = KinetiqSquircleSmall,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = extras.accent,
                            contentColor = extras.onAccent
                        ),
                        modifier = Modifier
                            .heightIn(min = 42.dp)
                            .testTag("live_finish_btn")
                    ) {
                        Text("Finish", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }

        // Linear progress indicator
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp),
            color = if (completedSets > 0 && completedSets == totalSets) extras.success else extras.accent,
            trackColor = extras.subtleBorder
        )

        // Body with Floating Non-Intrusive Rest Timer Pill Overlay
        Box(modifier = Modifier.weight(1f)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = 104.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                itemsIndexed(
                    items = sessionExercises,
                    key = { _, it -> it.id },
                    contentType = { _, _ -> "live_exercise_card" }
                ) { index, se ->
                    val sets = remember(se.id, setsBySe) {
                        setsBySe[se.id].orEmpty().sortedBy { it.setNumber }
                    }
                    val prevText = remember(se.exerciseId, previousPerformanceMap) {
                        previousPerformanceMap[se.exerciseId] ?: previousPerformanceLookup(se.exerciseId)
                    }
                    val priorBest1Rm = prBest1RmMap[se.exerciseId]
                    val overloadHint = overloadSuggestions[se.exerciseId]
                    val libraryExercise = exerciseLibraryMap[se.exerciseId]
                    val supersetGroup = se.supersetGroupId
                    val isFirstInSuperset = supersetGroup != null &&
                        (index == 0 || sessionExercises[index - 1].supersetGroupId != supersetGroup)
                    val isLinkedWithNext = index < sessionExercises.lastIndex &&
                        supersetGroup != null &&
                        sessionExercises[index + 1].supersetGroupId == supersetGroup
                    val hasNextExercise = index < sessionExercises.lastIndex

                    LiveExerciseCard(
                        sessionExercise = se,
                        sets = sets,
                        unitSystem = unitSystem,
                        previousPerformance = prevText,
                        overloadHint = overloadHint,
                        priorBest1Rm = priorBest1Rm,
                        isFirstInSuperset = isFirstInSuperset,
                        isLinkedWithNext = isLinkedWithNext,
                        hasNextExercise = hasNextExercise,
                        onToggleSet = { set ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleSetCompleted(set, se.exerciseName, se.restSeconds)
                        },
                        onUpdateSet = onUpdateSetValues,
                        onUpdateSetType = { set, nextType ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onUpdateSetType(set, nextType)
                        },
                        onOpenRpePicker = { set ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            rpePickerTarget = set to se.exerciseName
                        },
                        onApplyPreviousToUncompleted = { prevWeightKg, prevReps ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            sets.filter { !it.isCompleted && it.setTypeEnum() != SetType.WARMUP }.forEach { s ->
                                val targetW = if (se.isBodyweight) null else (prevWeightKg ?: s.weightKg)
                                val targetR = prevReps ?: s.actualReps
                                onUpdateSetValues(s, targetW, targetR)
                            }
                        },
                        onApplyOverloadHint = { hint ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            sets.filter { !it.isCompleted && it.setTypeEnum() != SetType.WARMUP }.forEach { s ->
                                val targetW = if (se.isBodyweight) null else (hint.suggestedWeightKg ?: s.weightKg)
                                onUpdateSetValues(s, targetW, hint.suggestedReps)
                            }
                        },
                        onGenerateWarmups = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onGenerateWarmups(se.id)
                        },
                        onToggleSupersetWithNext = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleSupersetWithNext(se.id)
                        },
                        onUnlinkSuperset = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onUnlinkSuperset(se.id)
                        },
                        onOpenPlateCalc = {
                            val seedWeight = sets.firstOrNull { !it.isCompleted && (it.weightKg ?: 0.0) > 0.0 }?.weightKg
                                ?: sets.firstOrNull { (it.weightKg ?: 0.0) > 0.0 }?.weightKg
                                ?: 60.0
                            plateCalcTarget = seedWeight to { appliedKg ->
                                val targetSets = sets.filter { !it.isCompleted }
                                if (targetSets.isNotEmpty()) {
                                    targetSets.forEach { s -> onUpdateSetValues(s, appliedKg, s.actualReps) }
                                } else {
                                    sets.lastOrNull()?.let { s -> onUpdateSetValues(s, appliedKg, s.actualReps) }
                                }
                            }
                        },
                        onOpenFormCoach = {
                            formCoachTarget = libraryExercise ?: ExerciseEntity(
                                id = se.exerciseId,
                                name = se.exerciseName,
                                muscleGroup = se.muscleGroup,
                                equipment = if (se.isBodyweight) "BODYWEIGHT" else "BARBELL",
                                instructions = "",
                                isBodyweight = se.isBodyweight
                            )
                        },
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
                item(contentType = "live_footer_actions") {
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = {
                            replaceTarget = null
                            showExercisePicker = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("live_add_exercise_btn"),
                        shape = KinetiqSquircleMedium,
                        border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.55f))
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
                            .heightIn(min = 48.dp)
                            .testTag("live_cancel_workout_btn")
                    ) {
                        Text("Cancel Workout", color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            // Floating Non-Intrusive Rest Timer Pill (isolated StateFlow collection)
            LiveRestTimerFloatingHost(
                restTimerFlow = restTimerFlow,
                fallbackTimer = restTimer,
                onAdjust = { delta ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onAdjustRest(delta)
                },
                onTogglePause = onToggleRestPause,
                onSkip = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSkipRest()
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            )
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
        FinishWorkoutDialog(
            completedSets = completedSets,
            totalSets = totalSets,
            initialNotes = session.notes,
            elapsedSecondsFlow = elapsedSecondsFlow,
            fallbackElapsedSeconds = elapsedSeconds,
            onConfirm = { notes ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                showFinishDialog = false
                onFinishWorkout(notes)
            },
            onDismiss = { showFinishDialog = false }
        )
    }

    notesTarget?.let { target ->
        var noteText by remember(target.id) { mutableStateOf(target.notes) }
        AlertDialog(
            onDismissRequest = { notesTarget = null },
            containerColor = extras.cardSurfaceElevated,
            shape = KinetiqSquircleLarge,
            title = { Text("Notes — ${target.exerciseName}") },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Form cues, seat pin, tempo...") },
                    shape = KinetiqSquircleSmall,
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateExerciseNotes(target, noteText)
                        notesTarget = null
                    },
                    shape = KinetiqSquircleSmall,
                    colors = ButtonDefaults.buttonColors(containerColor = extras.accent, contentColor = extras.onAccent)
                ) { Text("Save", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { notesTarget = null }) { Text("Cancel") }
            }
        )
    }

    if (showExercisePicker) {
        val target = replaceTarget
        ExercisePickerSheet(
            title = if (target != null) "Replace ${target.exerciseName}" else "Add Exercises",
            exercises = exerciseLibrary,
            allowMultiSelect = target == null,
            onAddSingle = { ex ->
                if (target != null) onReplaceExercise(target, ex)
                else onAddExercise(ex)
                replaceTarget = null
                showExercisePicker = false
            },
            onAddMultiple = { selected ->
                onAddExercises(selected)
                replaceTarget = null
                showExercisePicker = false
            },
            onCreateCustomExercise = onCreateCustomExercise,
            onDismiss = {
                replaceTarget = null
                showExercisePicker = false
            }
        )
    }

    if (showRestPresetsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showRestPresetsSheet = false },
            containerColor = extras.cardSurface
        ) {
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
                                .clip(KinetiqSquircleSmall)
                                .pressScaleClickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onStartCustomRest(sec)
                                    showRestPresetsSheet = false
                                },
                            shape = KinetiqSquircleSmall,
                            color = extras.accentContainer,
                            border = BorderStroke(0.5.dp, extras.subtleBorder)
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

    plateCalcTarget?.let { (seedWeightKg, applyCallback) ->
        BarbellPlateCalculatorSheet(
            initialWeightKg = seedWeightKg,
            unitSystem = unitSystem,
            onApplyWeightKg = applyCallback,
            onDismiss = { plateCalcTarget = null }
        )
    }

    formCoachTarget?.let { exercise ->
        FormCoachModalSheet(
            exercise = exercise,
            onDismiss = { formCoachTarget = null }
        )
    }

    rpePickerTarget?.let { (targetSet, exName) ->
        RpePickerSheet(
            exerciseName = exName,
            setNumber = targetSet.setNumber,
            currentRpe = targetSet.rpe,
            onSelectRpe = { nextRpe ->
                onUpdateSetRpe(targetSet, nextRpe)
                rpePickerTarget = null
            },
            onDismiss = { rpePickerTarget = null }
        )
    }
    }
}

@Composable
private fun FinishWorkoutDialog(
    completedSets: Int,
    totalSets: Int,
    initialNotes: String,
    elapsedSecondsFlow: StateFlow<Long>?,
    fallbackElapsedSeconds: Long,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    var sessionNotes by remember { mutableStateOf(initialNotes) }
    val liveElapsed = if (elapsedSecondsFlow != null) {
        elapsedSecondsFlow.collectAsStateWithLifecycle().value
    } else {
        fallbackElapsedSeconds
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = extras.cardSurfaceElevated,
        shape = KinetiqSquircleLarge,
        title = { Text("Finish Workout?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "$completedSets of $totalSets sets completed in ${formatElapsed(liveElapsed)}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = sessionNotes,
                    onValueChange = { sessionNotes = it },
                    label = { Text("Session notes (optional)") },
                    maxLines = 3,
                    shape = KinetiqSquircleSmall,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(sessionNotes) },
                shape = KinetiqSquircleSmall,
                colors = ButtonDefaults.buttonColors(
                    containerColor = extras.accent,
                    contentColor = extras.onAccent
                )
            ) {
                Text("Save Workout", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Keep Going", maxLines = 1, softWrap = false) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormCoachModalSheet(
    exercise: ExerciseEntity,
    onDismiss: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val guide = remember(exercise.id, exercise.name) { ExerciseCoachingGuide.forExercise(exercise) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = extras.cardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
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
                    Column {
                        Text(
                            text = exercise.name,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${exercise.muscleEnum().label} • ${exercise.equipmentEnum().label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close form guide")
                }
            }

            Surface(
                shape = KinetiqSquircleSmall,
                color = extras.accentContainer,
                border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.45f))
            ) {
                Text(
                    text = "DIFFICULTY • ${guide.difficulty.uppercase()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = extras.accent,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Text("Step-by-Step Form Cues", style = MaterialTheme.typography.titleMedium)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                guide.steps.forEachIndexed { idx, step ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = KinetiqSquircleSmall,
                        color = extras.cardSurfaceElevated,
                        border = BorderStroke(0.5.dp, extras.subtleBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(extras.accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = NumericSmallStyle,
                                    color = extras.onAccent
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = KinetiqSquircleMedium,
                color = extras.cardSurfaceElevated,
                border = BorderStroke(0.5.dp, extras.fat.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "COMMON MISTAKE TO AVOID",
                        style = MaterialTheme.typography.labelMedium,
                        color = extras.fat
                    )
                    Text(
                        text = guide.commonMistake,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = KinetiqSquircleMedium,
                color = extras.cardSurfaceElevated,
                border = BorderStroke(0.5.dp, extras.success.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "BREATHING & TEMPO",
                        style = MaterialTheme.typography.labelMedium,
                        color = extras.success
                    )
                    Text(
                        text = guide.breathingCue,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveElapsedClockText(
    elapsedSecondsFlow: StateFlow<Long>?,
    fallbackSeconds: Long,
    isPaused: Boolean
) {
    val extras = KinetiqThemeExtras.colors
    val elapsed = if (elapsedSecondsFlow != null) {
        elapsedSecondsFlow.collectAsStateWithLifecycle().value
    } else {
        fallbackSeconds
    }
    Text(
        text = formatElapsed(elapsed),
        style = NumericSmallStyle,
        color = if (isPaused) extras.fat else extras.accent
    )
}

@Composable
private fun LiveRestTimerIconButton(
    restTimerFlow: StateFlow<RestTimerState>?,
    fallbackTimer: RestTimerState,
    onClick: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val timer = if (restTimerFlow != null) {
        restTimerFlow.collectAsStateWithLifecycle().value
    } else {
        fallbackTimer
    }
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(38.dp)
            .testTag("live_rest_timer_btn")
    ) {
        Icon(
            imageVector = KinetiqIcons.RestTimer,
            contentDescription = "Open rest timer",
            tint = if (timer.isActive) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun LiveRestTimerFloatingHost(
    restTimerFlow: StateFlow<RestTimerState>?,
    fallbackTimer: RestTimerState,
    onAdjust: (Int) -> Unit,
    onTogglePause: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val timer = if (restTimerFlow != null) {
        restTimerFlow.collectAsStateWithLifecycle().value
    } else {
        fallbackTimer
    }
    Box(modifier = modifier) {
        androidx.compose.animation.AnimatedVisibility(
            visible = timer.isActive,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            FloatingRestTimerPill(
                state = timer,
                onAdjust = onAdjust,
                onTogglePause = onTogglePause,
                onSkip = onSkip
            )
        }
    }
}

@Composable
private fun FloatingRestTimerPill(
    state: RestTimerState,
    onAdjust: (Int) -> Unit,
    onTogglePause: () -> Unit,
    onSkip: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val progress = if (state.totalSeconds > 0) state.remainingSeconds.toFloat() / state.totalSeconds else 0f

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = KinetiqSquircleLarge,
        color = extras.cardSurfaceElevated,
        border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                ActivityRing(
                    progress = progress,
                    color = extras.accent,
                    strokeWidth = 4.dp,
                    size = 46.dp
                ) {
                    Text(
                        text = "${state.remainingSeconds}s",
                        style = NumericSmallStyle,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (state.isPaused) "REST PAUSED" else "REST TIMER",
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
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RestAdjustPill("+15s") { onAdjust(15) }
                IconButton(
                    onClick = onTogglePause,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = if (state.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = "Pause rest timer",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(KinetiqSquircleSmall)
                        .pressScaleClickable(scaleDown = 0.94f, onClick = onSkip),
                    shape = KinetiqSquircleSmall,
                    color = extras.cardSurface,
                    border = BorderStroke(0.5.dp, extras.subtleBorder)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Skip",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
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
            .heightIn(min = 44.dp)
            .clip(KinetiqSquircleSmall)
            .pressScaleClickable(scaleDown = 0.94f, onClick = onClick),
        shape = KinetiqSquircleSmall,
        color = extras.accentContainer,
        border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.4f))
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text, style = NumericSmallStyle, color = extras.accent)
        }
    }
}

private data class ParsedPreviousSet(
    val weightHint: String?,
    val repsHint: String?
)

private fun parsePreviousPerformance(previous: String?): ParsedPreviousSet {
    if (previous.isNullOrBlank()) return ParsedPreviousSet(null, null)
    if (previous.contains("×")) {
        val parts = previous.split("×")
        val weightToken = parts.getOrNull(0)?.trim()?.split(" ")?.firstOrNull()
        val repsToken = parts.getOrNull(1)?.trim()?.split(" ")?.firstOrNull()
        return ParsedPreviousSet(weightHint = weightToken, repsHint = repsToken)
    }
    val repsOnly = previous.trim().split(" ").firstOrNull()?.takeIf { it.all(Char::isDigit) }
    return ParsedPreviousSet(weightHint = null, repsHint = repsOnly)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LiveExerciseCard(
    sessionExercise: SessionExerciseEntity,
    sets: List<WorkoutSetEntity>,
    unitSystem: UnitSystem,
    previousPerformance: String?,
    overloadHint: ProgressiveOverloadHint?,
    priorBest1Rm: Double?,
    isFirstInSuperset: Boolean,
    isLinkedWithNext: Boolean,
    hasNextExercise: Boolean,
    onToggleSet: (WorkoutSetEntity) -> Unit,
    onUpdateSet: (WorkoutSetEntity, Double?, Int) -> Unit,
    onUpdateSetType: (WorkoutSetEntity, SetType) -> Unit,
    onOpenRpePicker: (WorkoutSetEntity) -> Unit,
    onApplyPreviousToUncompleted: (Double?, Int?) -> Unit,
    onApplyOverloadHint: (ProgressiveOverloadHint) -> Unit,
    onGenerateWarmups: () -> Unit,
    onToggleSupersetWithNext: () -> Unit,
    onUnlinkSuperset: () -> Unit,
    onOpenPlateCalc: () -> Unit,
    onOpenFormCoach: () -> Unit,
    onAddSet: () -> Unit,
    onDeleteSet: (Long) -> Unit,
    onReplace: () -> Unit,
    onToggleSkip: () -> Unit,
    onEditNotes: () -> Unit,
    onRemove: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    var menuExpanded by remember { mutableStateOf(false) }
    val allDone = sets.isNotEmpty() && sets.all { it.isCompleted }
    val parsedPrev = remember(previousPerformance) { parsePreviousPerformance(previousPerformance) }
    val hasUncompleted = remember(sets) { sets.any { !it.isCompleted } }
    val supersetGroup = sessionExercise.supersetGroupId
    val supersetColor = when (supersetGroup) {
        "A" -> extras.accent
        "B" -> extras.hydration
        "C" -> extras.protein
        "D" -> extras.success
        null -> extras.subtleBorder
        else -> extras.accent
    }

    val summaryText = remember(sets, unitSystem, sessionExercise.isBodyweight) {
        val targetReps = sets.firstOrNull()?.targetReps ?: 10
        val topWeight = sets.mapNotNull { it.weightKg }.maxOrNull()
        if (!sessionExercise.isBodyweight && topWeight != null && topWeight > 0.0) {
            "${sets.size}\u00A0×\u00A0$targetReps • ${UnitConverter.formatWeight(topWeight, unitSystem)}"
        } else {
            "${sets.size}\u00A0×\u00A0$targetReps"
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (isFirstInSuperset && supersetGroup != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(start = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Link,
                    contentDescription = null,
                    tint = supersetColor,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "SUPERSET $supersetGroup  •  ALTERNATE SETS, REST AFTER ROUND",
                    style = MaterialTheme.typography.labelSmall,
                    color = supersetColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            if (supersetGroup != null) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(supersetColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }

            KinetiqCard(
                modifier = Modifier.weight(1f),
                borderColor = when {
                    allDone -> extras.success.copy(alpha = 0.45f)
                    supersetGroup != null -> supersetColor.copy(alpha = 0.4f)
                    else -> null
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        MuscleCategoryThumbnail(
                            muscleGroup = sessionExercise.muscleEnum(),
                            size = 40.dp,
                            cornerRadius = 11.dp,
                            isCompleted = allDone
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            if (supersetGroup != null) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = supersetColor.copy(alpha = 0.18f),
                                    border = BorderStroke(0.5.dp, supersetColor.copy(alpha = 0.55f))
                                ) {
                                    Text(
                                        text = "SS $supersetGroup",
                                        style = NumericSmallStyle,
                                        color = supersetColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                            }
                            Text(
                                text = sessionExercise.exerciseName,
                                style = MaterialTheme.typography.titleMedium,
                                textDecoration = if (sessionExercise.isSkipped) TextDecoration.LineThrough else TextDecoration.None,
                                color = if (sessionExercise.isSkipped) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!sessionExercise.isBodyweight && !sessionExercise.isSkipped) {
                            IconButton(
                                onClick = onOpenPlateCalc,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Calculate,
                                    contentDescription = "Plate calculator",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenFormCoach,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = "Form coach",
                                tint = extras.accent,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Box {
                            IconButton(
                                onClick = { menuExpanded = true },
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(Icons.Rounded.MoreVert, contentDescription = "Exercise options")
                            }
                            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                                if (!sessionExercise.isBodyweight && !sessionExercise.isSkipped) {
                                    DropdownMenuItem(
                                        text = { Text("Generate Warm-Up Sets") },
                                        leadingIcon = { Icon(Icons.Rounded.Whatshot, null, tint = extras.hydration) },
                                        onClick = { menuExpanded = false; onGenerateWarmups() }
                                    )
                                }
                                if (hasNextExercise) {
                                    DropdownMenuItem(
                                        text = { Text(if (isLinkedWithNext) "Unlink Superset with Next" else "Link Superset with Next") },
                                        leadingIcon = {
                                            Icon(
                                                if (isLinkedWithNext) Icons.Rounded.LinkOff else Icons.Rounded.Link,
                                                null,
                                                tint = extras.accent
                                            )
                                        },
                                        onClick = { menuExpanded = false; onToggleSupersetWithNext() }
                                    )
                                }
                                if (supersetGroup != null && !isLinkedWithNext) {
                                    DropdownMenuItem(
                                        text = { Text("Remove from Superset $supersetGroup") },
                                        leadingIcon = { Icon(Icons.Rounded.LinkOff, null) },
                                        onClick = { menuExpanded = false; onUnlinkSuperset() }
                                    )
                                }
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
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (sessionExercise.isSkipped) {
                        "Skipped"
                    } else {
                        "${sets.count { it.isCompleted }}/${sets.size} done • $summaryText"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (allDone) extras.success else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (previousPerformance != null || overloadHint != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (previousPerformance != null) {
                            Surface(
                                modifier = Modifier
                                    .clip(KinetiqSquircleSmall)
                                    .then(
                                        if (hasUncompleted) {
                                            Modifier.pressScaleClickable(scaleDown = 0.96f) {
                                                val prevKg = parsedPrev.weightHint?.toDoubleOrNull()?.let {
                                                    UnitConverter.toKg(it, unitSystem)
                                                }
                                                val prevReps = parsedPrev.repsHint?.toIntOrNull()
                                                onApplyPreviousToUncompleted(prevKg, prevReps)
                                            }
                                        } else Modifier
                                    ),
                                shape = KinetiqSquircleSmall,
                                color = if (hasUncompleted) extras.accentContainer else extras.cardSurfaceElevated,
                                border = BorderStroke(
                                    0.5.dp,
                                    if (hasUncompleted) extras.accent.copy(alpha = 0.35f) else extras.subtleBorder
                                )
                            ) {
                                Text(
                                    text = if (hasUncompleted) "Fill Prev: $previousPerformance" else "Prev: $previousPerformance",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (hasUncompleted) extras.accent else extras.textTertiary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        if (overloadHint != null && hasUncompleted) {
                            Surface(
                                modifier = Modifier
                                    .clip(KinetiqSquircleSmall)
                                    .pressScaleClickable(scaleDown = 0.96f) {
                                        onApplyOverloadHint(overloadHint)
                                    }
                                    .testTag("overload_chip_${sessionExercise.id}"),
                                shape = KinetiqSquircleSmall,
                                color = extras.successContainer,
                                border = BorderStroke(0.5.dp, extras.success.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.TrendingUp,
                                        contentDescription = "Progressive overload suggestion",
                                        tint = extras.success,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = overloadHint.chipLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = extras.success,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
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
                    val showDeleteSlot = sets.size > 1
                    // Column headers aligned with LiveSetRow slots
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "SET",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(30.dp),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            if (!sessionExercise.isBodyweight) unitSystem.weightUnit.uppercase() else "TYPE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1.25f),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            "REPS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(0.95f),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            "RPE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(40.dp),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            "DONE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(46.dp),
                            textAlign = TextAlign.Center
                        )
                        if (showDeleteSlot) {
                            Spacer(modifier = Modifier.width(28.dp))
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        sets.forEach { set ->
                            LiveSetRow(
                                set = set,
                                isBodyweight = sessionExercise.isBodyweight,
                                unitSystem = unitSystem,
                                weightGhostPlaceholder = parsedPrev.weightHint ?: "0",
                                repsGhostPlaceholder = parsedPrev.repsHint ?: "${set.targetReps}",
                                priorBest1Rm = priorBest1Rm,
                                canDelete = sets.size > 1,
                                reserveDeleteSlot = showDeleteSlot,
                                onToggle = { onToggleSet(set) },
                                onCycleSetType = {
                                    val next = when (set.setTypeEnum()) {
                                        SetType.WORKING -> SetType.WARMUP
                                        SetType.WARMUP -> SetType.DROP
                                        SetType.DROP -> SetType.FAILURE
                                        SetType.FAILURE -> SetType.WORKING
                                    }
                                    onUpdateSetType(set, next)
                                },
                                onOpenRpePicker = { onOpenRpePicker(set) },
                                onUpdate = { w, r -> onUpdateSet(set, w, r) },
                                onDelete = { onDeleteSet(set.id) }
                            )
                        }
                    }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!sessionExercise.isBodyweight && hasUncompleted) {
                    val stepDisplay = if (unitSystem == UnitSystem.METRIC) 2.5 else 5.0
                    val stepLabel = if (unitSystem == UnitSystem.METRIC) "2.5" else "5"
                    val nextUncompleted = sets.firstOrNull { !it.isCompleted }
                    if (nextUncompleted != null) {
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(KinetiqSquircleSmall)
                                .pressScaleClickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val curDisplay = UnitConverter.displayWeightValue(nextUncompleted.weightKg ?: 0.0, unitSystem)
                                    val nextDisplay = (curDisplay - stepDisplay).coerceAtLeast(0.0)
                                    onUpdateSet(nextUncompleted, UnitConverter.toKg(nextDisplay, unitSystem), nextUncompleted.actualReps)
                                },
                            shape = KinetiqSquircleSmall,
                            color = extras.cardSurfaceElevated,
                            border = BorderStroke(0.5.dp, extras.subtleBorder)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("-$stepLabel", style = NumericSmallStyle, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(KinetiqSquircleSmall)
                                .pressScaleClickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val curDisplay = UnitConverter.displayWeightValue(nextUncompleted.weightKg ?: 0.0, unitSystem)
                                    val nextDisplay = curDisplay + stepDisplay
                                    onUpdateSet(nextUncompleted, UnitConverter.toKg(nextDisplay, unitSystem), nextUncompleted.actualReps)
                                },
                            shape = KinetiqSquircleSmall,
                            color = extras.cardSurfaceElevated,
                            border = BorderStroke(0.5.dp, extras.subtleBorder)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("+$stepLabel", style = NumericSmallStyle, color = extras.accent)
                            }
                        }
                    }
                }
                TextButton(
                    onClick = onAddSet,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = extras.accent)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Set", color = extras.accent, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
            }
        }
    }
}

@Composable
private fun LiveSetRow(
    set: WorkoutSetEntity,
    isBodyweight: Boolean,
    unitSystem: UnitSystem,
    weightGhostPlaceholder: String,
    repsGhostPlaceholder: String,
    priorBest1Rm: Double?,
    canDelete: Boolean,
    reserveDeleteSlot: Boolean,
    onToggle: () -> Unit,
    onCycleSetType: () -> Unit,
    onOpenRpePicker: () -> Unit,
    onUpdate: (Double?, Int) -> Unit,
    onDelete: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val setType = set.setTypeEnum()
    val isLivePr = remember(set.isCompleted, set.weightKg, set.actualReps, setType, priorBest1Rm) {
        if (!set.isCompleted || setType == SetType.WARMUP || priorBest1Rm == null || priorBest1Rm <= 0.0) {
            false
        } else {
            val wt = set.weightKg ?: 0.0
            val epley = if (wt > 0.0) wt * (1.0 + set.actualReps / 30.0) else set.actualReps.toDouble()
            epley > priorBest1Rm && set.actualReps > 0
        }
    }
    val formatWeight = { kg: Double? ->
        kg?.let {
            val v = UnitConverter.displayWeightValue(it, unitSystem)
            if (v % 1.0 == 0.0) v.toInt().toString() else String.format(Locale.US, "%.1f", v)
        } ?: ""
    }

    var weightFocused by remember { mutableStateOf(false) }
    var repsFocused by remember { mutableStateOf(false) }
    var weightText by remember(set.id, unitSystem) { mutableStateOf(formatWeight(set.weightKg)) }
    var repsText by remember(set.id) { mutableStateOf(if (set.actualReps == 0) "" else set.actualReps.toString()) }

    LaunchedEffect(set.weightKg, unitSystem, weightFocused) {
        if (!weightFocused) {
            val formatted = formatWeight(set.weightKg)
            if (weightText != formatted) weightText = formatted
        }
    }

    LaunchedEffect(set.actualReps, repsFocused) {
        if (!repsFocused) {
            val formatted = if (set.actualReps == 0) "" else set.actualReps.toString()
            if (repsText != formatted) repsText = formatted
        }
    }

    val rowBg by animateColorAsState(
        targetValue = if (set.isCompleted) extras.successContainer else extras.cardSurfaceElevated,
        label = "set_row_bg"
    )
    val checkScale by animateFloatAsState(
        targetValue = if (set.isCompleted) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "set_check_scale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(KinetiqSquircleMedium)
            .background(rowBg)
            .border(
                0.5.dp,
                if (set.isCompleted) extras.success.copy(alpha = 0.4f) else extras.subtleBorder,
                KinetiqSquircleMedium
            )
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        val badgeLabel = when (setType) {
            SetType.WORKING -> "${set.setNumber}"
            SetType.WARMUP -> "W"
            SetType.DROP -> "D"
            SetType.FAILURE -> "F"
        }
        val badgeBg = when {
            set.isCompleted -> extras.success
            setType == SetType.WARMUP -> extras.hydrationContainer
            setType == SetType.DROP -> extras.fat.copy(alpha = 0.22f)
            setType == SetType.FAILURE -> MaterialTheme.colorScheme.error.copy(alpha = 0.22f)
            else -> extras.cardSurface
        }
        val badgeFg = when {
            set.isCompleted -> Color.Black
            setType == SetType.WARMUP -> extras.hydration
            setType == SetType.DROP -> extras.fat
            setType == SetType.FAILURE -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        }
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(badgeBg)
                .border(0.5.dp, extras.subtleBorder, CircleShape)
                .clickable(onClick = onCycleSetType)
                .testTag("set_type_${set.id}"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = badgeLabel,
                style = NumericSmallStyle,
                color = badgeFg
            )
        }

        if (isLivePr) {
            Surface(
                shape = KinetiqSquircleSmall,
                color = extras.accentContainer,
                border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.6f))
            ) {
                Text(
                    text = "PR",
                    style = MaterialTheme.typography.labelSmall,
                    color = extras.accent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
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
                onFocusChanged = { weightFocused = it },
                placeholder = weightGhostPlaceholder,
                isDecimal = true,
                modifier = Modifier.weight(1.25f)
            )
        } else {
            Box(
                modifier = Modifier
                    .weight(1.25f)
                    .height(44.dp)
                    .clip(KinetiqSquircleSmall)
                    .background(extras.cardSurface)
                    .border(0.5.dp, extras.subtleBorder, KinetiqSquircleSmall),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "BW",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
                } else if (raw.isEmpty()) {
                    val kg = weightText.toDoubleOrNull()?.let { UnitConverter.toKg(it, unitSystem) }
                    onUpdate(if (isBodyweight) null else kg, 0)
                }
            },
            onFocusChanged = { repsFocused = it },
            placeholder = repsGhostPlaceholder,
            isDecimal = false,
            modifier = Modifier.weight(0.95f)
        )

        // Compact RPE pill button
        val rpeVal = set.rpe
        val rpeTint = when {
            rpeVal == null -> MaterialTheme.colorScheme.onSurfaceVariant
            rpeVal <= 7.5 -> extras.success
            rpeVal <= 8.5 -> extras.accent
            else -> extras.fat
        }
        Box(
            modifier = Modifier
                .width(40.dp)
                .heightIn(min = 44.dp)
                .clip(KinetiqSquircleSmall)
                .background(if (rpeVal != null) rpeTint.copy(alpha = 0.16f) else extras.cardSurface)
                .border(
                    0.5.dp,
                    if (rpeVal != null) rpeTint.copy(alpha = 0.55f) else extras.subtleBorder,
                    KinetiqSquircleSmall
                )
                .clickable(onClick = onOpenRpePicker)
                .testTag("set_rpe_${set.id}"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = rpeVal?.let { ProGymAnalytics.formatRpe(it) } ?: "—",
                style = NumericSmallStyle,
                color = rpeTint,
                fontWeight = if (rpeVal != null) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1
            )
        }

        Box(
            modifier = Modifier
                .width(46.dp)
                .heightIn(min = 46.dp)
                .scale(checkScale)
                .clip(KinetiqSquircleSmall)
                .background(if (set.isCompleted) extras.success else extras.cardSurface)
                .border(
                    0.5.dp,
                    if (set.isCompleted) extras.success else extras.subtleBorder,
                    KinetiqSquircleSmall
                )
                .clickable(onClick = onToggle)
                .testTag("set_done_${set.id}"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Mark set completed",
                tint = if (set.isCompleted) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(21.dp)
            )
        }

        if (reserveDeleteSlot) {
            if (canDelete && !set.isCompleted) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Delete set",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(28.dp))
            }
        }
    }
}

@Composable
private fun CompactNumberInput(
    value: String,
    onValueChange: (String) -> Unit,
    onFocusChanged: (Boolean) -> Unit,
    placeholder: String,
    isDecimal: Boolean,
    modifier: Modifier = Modifier
) {
    val extras = KinetiqThemeExtras.colors
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(KinetiqSquircleSmall)
            .background(extras.cardSurface)
            .border(0.5.dp, extras.subtleBorder, KinetiqSquircleSmall)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                style = NumericMediumStyle.copy(fontSize = 15.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                maxLines = 1
            )
        }
        BasicTextField(
            value = value,
            onValueChange = { next ->
                val allowed = if (isDecimal) {
                    buildString {
                        var seenDot = false
                        for (ch in next) {
                            if (ch.isDigit()) append(ch)
                            else if (ch == '.' && !seenDot) {
                                seenDot = true
                                append(ch)
                            }
                        }
                    }
                } else {
                    next.filter { it.isDigit() }
                }
                if (allowed.length <= 6) onValueChange(allowed)
            },
            singleLine = true,
            textStyle = NumericMediumStyle.copy(
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            ),
            cursorBrush = SolidColor(extras.accent),
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isDecimal) KeyboardType.Decimal else KeyboardType.Number
            ),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { onFocusChanged(it.isFocused) }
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
    val haptics = LocalHapticFeedback.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = extras.cardSurfaceElevated,
        shape = KinetiqSquircleLarge,
        icon = {
            Surface(
                modifier = Modifier.size(88.dp),
                shape = KinetiqSquircleLarge,
                color = Color.Black,
                border = BorderStroke(0.5.dp, extras.subtleBorder)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.visual_workout_complete),
                    contentDescription = "Workout complete",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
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
                    SummaryStat("STREAK", "${summary.streakDays}d")
                }
                if (summary.newPrCount > 0) {
                    Surface(
                        shape = KinetiqSquircleSmall,
                        color = extras.accentContainer,
                        border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${summary.newPrCount} New Personal Record${if (summary.newPrCount > 1) "s" else ""} Set",
                                style = MaterialTheme.typography.labelLarge,
                                color = extras.accent
                            )
                            if (summary.brokenPrExercises.isNotEmpty()) {
                                Text(
                                    text = summary.brokenPrExercises.joinToString(" • "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
                OutlinedButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val prLine = if (summary.brokenPrExercises.isNotEmpty()) {
                            "\nNew PRs: ${summary.brokenPrExercises.joinToString(", ")}"
                        } else if (summary.newPrCount > 0) {
                            "\nNew PRs: ${summary.newPrCount}"
                        } else ""
                        val text = "Kinetiq • ${summary.routineName}\n" +
                            "Duration: ${formatElapsed(summary.durationSeconds)} | Sets: ${summary.setsCompleted} | " +
                            "Volume: ${UnitConverter.formatWeight(summary.totalVolumeKg, unitSystem)} | Streak: ${summary.streakDays}d$prLine"
                        clipboard.setText(AnnotatedString(text))
                        copied = true
                    },
                    shape = KinetiqSquircleSmall,
                    border = BorderStroke(0.5.dp, extras.subtleBorder),
                    modifier = Modifier.heightIn(min = 44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = extras.accent
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (copied) "Summary Copied" else "Copy Summary",
                        style = MaterialTheme.typography.labelLarge,
                        color = extras.accent
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = KinetiqSquircleMedium,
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
        Text(value, style = NumericMediumStyle, color = MaterialTheme.colorScheme.onSurface)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
