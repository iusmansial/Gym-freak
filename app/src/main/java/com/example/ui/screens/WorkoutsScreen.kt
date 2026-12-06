package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ExerciseCoachingGuide
import com.example.data.local.ExerciseEntity
import com.example.data.local.RoutineExerciseEntity
import com.example.data.local.SeedData
import com.example.data.local.SessionExerciseEntity
import com.example.data.local.TrainingPlanEntity
import com.example.data.local.WeeklyScheduleEntity
import com.example.data.local.WorkoutRoutineEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.local.WorkoutSetEntity
import com.example.data.model.Equipment
import com.example.data.model.MuscleGroup
import com.example.data.model.ProGymAnalytics
import com.example.data.model.SetType
import com.example.data.model.UnitConverter
import com.example.data.model.UnitSystem
import com.example.data.repository.FitnessRepository
import com.example.data.repository.RoutineExerciseInput
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ExercisePickerMuscleFilter
import com.example.ui.components.KinetiqCard
import com.example.ui.components.KinetiqSquircleLarge
import com.example.ui.components.KinetiqSquircleMedium
import com.example.ui.components.KinetiqSquircleSmall
import com.example.ui.components.LocalBottomBarClearance
import com.example.ui.components.MuscleCategoryThumbnail
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedPillBar
import com.example.ui.components.filterAndSortExercises
import com.example.ui.components.pressScaleClickable
import com.example.ui.icons.KinetiqIcons
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.theme.NumericSmallStyle
import com.example.ui.viewmodel.ExerciseRecord

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutsScreen(
    plans: List<TrainingPlanEntity>,
    routines: List<WorkoutRoutineEntity>,
    routineExercises: List<RoutineExerciseEntity>,
    schedules: List<WeeklyScheduleEntity>,
    exercises: List<ExerciseEntity>,
    completedSessions: List<WorkoutSessionEntity>,
    allSessionExercises: List<SessionExerciseEntity>,
    allWorkoutSets: List<WorkoutSetEntity>,
    personalRecords: List<ExerciseRecord>,
    unitSystem: UnitSystem,
    onCreatePlan: (String, String) -> Unit,
    onSelectPlan: (Long) -> Unit,
    onDeletePlan: (Long) -> Unit,
    onAssignRoutineToDay: (Long, Int, Long?) -> Unit,
    onSaveRoutine: (Long?, Long, String, String, String, List<RoutineExerciseInput>) -> Unit,
    onRenameRoutine: (Long, String) -> Unit,
    onDuplicateRoutine: (Long) -> Unit,
    onDeleteRoutine: (Long) -> Unit,
    onStartRoutine: (Long) -> Unit,
    onToggleExerciseFavorite: (Long, Boolean) -> Unit,
    onSaveCustomExercise: (ExerciseEntity) -> Unit,
    onUpdateExerciseNotes: (ExerciseEntity, String) -> Unit,
    onDeleteCustomExercise: (Long) -> Unit,
    onDeleteCompletedSession: (Long) -> Unit,
    onCreateCustomExerciseAndSelect: ((ExerciseEntity, (ExerciseEntity) -> Unit) -> Unit)? = null,
    onApplyProgramTemplate: (String) -> Unit = {},
    onRepeatWorkoutSession: (Long) -> Unit = {}
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedDay by remember { mutableIntStateOf(FitnessRepository.todayDayOfWeekMon1()) }

    val activePlan = plans.firstOrNull { it.isActive } ?: plans.firstOrNull()
    val planRoutines = remember(activePlan, routines) {
        if (activePlan == null) emptyList() else routines.filter { it.planId == activePlan.id }
    }
    val planSchedules = remember(activePlan, schedules) {
        if (activePlan == null) emptyList() else schedules.filter { it.planId == activePlan.id }
    }
    val exerciseMap = remember(exercises) { exercises.associateBy { it.id } }

    var editingRoutine by remember { mutableStateOf<WorkoutRoutineEntity?>(null) }
    var showRoutineEditor by remember { mutableStateOf(false) }
    var showNewPlanDialog by remember { mutableStateOf(false) }
    var deletePlanTarget by remember { mutableStateOf<TrainingPlanEntity?>(null) }
    var assignDayTarget by remember { mutableStateOf<Int?>(null) }
    var renameTarget by remember { mutableStateOf<WorkoutRoutineEntity?>(null) }
    var deleteRoutineTarget by remember { mutableStateOf<WorkoutRoutineEntity?>(null) }
    var selectedExerciseDetail by remember { mutableStateOf<ExerciseEntity?>(null) }
    var showCustomExerciseDialog by remember { mutableStateOf(false) }
    var showProgramTemplatesSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Workouts",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Surface(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(KinetiqSquircleSmall)
                    .pressScaleClickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (selectedTab == 2) {
                            showCustomExerciseDialog = true
                        } else {
                            editingRoutine = null
                            showRoutineEditor = true
                        }
                    }
                    .testTag("workouts_primary_add_btn"),
                shape = KinetiqSquircleSmall,
                color = extras.accentContainer,
                border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Add, null, tint = extras.accent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (selectedTab == 2) "Exercise" else "Routine",
                        style = MaterialTheme.typography.labelLarge,
                        color = extras.accent
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        SegmentedPillBar(
            options = listOf("Schedule", "Routines", "Library", "History"),
            selectedIndex = selectedTab,
            onSelect = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                selectedTab = it
            },
            testTagPrefix = "workouts_tab"
        )

        Spacer(modifier = Modifier.height(16.dp))

        when (selectedTab) {
            0 -> WeeklyScheduleTab(
                plans = plans,
                activePlan = activePlan,
                planRoutines = planRoutines,
                planSchedules = planSchedules,
                routineExercises = routineExercises,
                exerciseMap = exerciseMap,
                selectedDay = selectedDay,
                onSelectDay = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    selectedDay = it
                },
                onSelectPlan = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectPlan(it)
                },
                onNewPlan = { showNewPlanDialog = true },
                onBrowsePrograms = { showProgramTemplatesSheet = true },
                onDeletePlan = { plan -> deletePlanTarget = plan },
                onChangeDayAssignment = { assignDayTarget = it },
                onStartRoutine = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onStartRoutine(it)
                },
                onEditRoutine = { r ->
                    editingRoutine = r
                    showRoutineEditor = true
                }
            )
            1 -> RoutinesListTab(
                planRoutines = planRoutines,
                routineExercises = routineExercises,
                exerciseMap = exerciseMap,
                onStartRoutine = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onStartRoutine(it)
                },
                onEditRoutine = { r ->
                    editingRoutine = r
                    showRoutineEditor = true
                },
                onRename = { renameTarget = it },
                onDuplicate = { onDuplicateRoutine(it.id) },
                onDelete = { deleteRoutineTarget = it },
                onCreateRoutine = {
                    editingRoutine = null
                    showRoutineEditor = true
                },
                onBrowsePrograms = { showProgramTemplatesSheet = true }
            )
            2 -> ExerciseLibraryTab(
                exercises = exercises,
                onToggleFavorite = onToggleExerciseFavorite,
                onOpenDetail = { selectedExerciseDetail = it },
                onAddCustom = { showCustomExerciseDialog = true }
            )
            3 -> WorkoutHistoryTab(
                sessions = completedSessions,
                allSessionExercises = allSessionExercises,
                allWorkoutSets = allWorkoutSets,
                unitSystem = unitSystem,
                onRepeatSession = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onRepeatWorkoutSession(it)
                },
                onDeleteSession = onDeleteCompletedSession
            )
        }
    }

    // Routine Editor Sheet
    if (showRoutineEditor && activePlan != null) {
        val currentItems = editingRoutine?.let { r ->
            routineExercises.filter { it.routineId == r.id }
        }.orEmpty()
        RoutineEditorSheet(
            editingRoutine = editingRoutine,
            existingRoutineExercises = currentItems,
            exerciseLibrary = exercises,
            unitSystem = unitSystem,
            onSave = { name, focus, notes, items ->
                onSaveRoutine(editingRoutine?.id, activePlan.id, name, focus, notes, items)
                showRoutineEditor = false
                editingRoutine = null
            },
            onDismiss = {
                showRoutineEditor = false
                editingRoutine = null
            },
            onCreateCustomExercise = onCreateCustomExerciseAndSelect
        )
    }

    // Create Training Plan Dialog
    if (showNewPlanDialog) {
        var planName by remember { mutableStateOf("") }
        var planDesc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewPlanDialog = false },
            containerColor = extras.cardSurfaceElevated,
            shape = KinetiqSquircleLarge,
            title = { Text("New Training Plan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = planName,
                        onValueChange = { planName = it },
                        label = { Text("Plan Name (e.g., Upper / Lower)") },
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = planDesc,
                        onValueChange = { planDesc = it },
                        label = { Text("Description (optional)") },
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (planName.isNotBlank()) {
                            onCreatePlan(planName, planDesc)
                            showNewPlanDialog = false
                        }
                    },
                    shape = KinetiqSquircleSmall,
                    colors = ButtonDefaults.buttonColors(containerColor = extras.accent, contentColor = extras.onAccent)
                ) { Text("Create Plan", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showNewPlanDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Assign Routine to Weekday Sheet
    if (assignDayTarget != null && activePlan != null) {
        assignDayTarget?.let { day ->
            ModalBottomSheet(
                onDismissRequest = { assignDayTarget = null },
                containerColor = extras.cardSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Assign ${FitnessRepository.dayNameFull(day)}",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clip(KinetiqSquircleMedium)
                            .pressScaleClickable {
                                onAssignRoutineToDay(activePlan.id, day, null)
                                assignDayTarget = null
                            },
                        shape = KinetiqSquircleMedium,
                        color = extras.cardSurfaceElevated,
                        border = BorderStroke(0.5.dp, extras.subtleBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Rest & Recovery Day", style = MaterialTheme.typography.titleMedium)
                                Text("No workout scheduled", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    planRoutines.forEach { r ->
                        val count = routineExercises.count { it.routineId == r.id }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .clip(KinetiqSquircleMedium)
                                .pressScaleClickable {
                                    onAssignRoutineToDay(activePlan.id, day, r.id)
                                    assignDayTarget = null
                                },
                            shape = KinetiqSquircleMedium,
                            color = extras.cardSurfaceElevated,
                            border = BorderStroke(0.5.dp, extras.subtleBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(r.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${r.focusTag} • $count exercises",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Delete Training Plan Confirmation
    deletePlanTarget?.let { targetPlan ->
        ConfirmActionDialog(
            title = "Delete \"${targetPlan.name}\"?",
            message = "This removes the training plan along with its scheduled routines.",
            confirmLabel = "Delete Plan",
            isDestructive = true,
            onConfirm = {
                onDeletePlan(targetPlan.id)
                deletePlanTarget = null
            },
            onDismiss = { deletePlanTarget = null }
        )
    }

    // Rename Routine Dialog
    renameTarget?.let { target ->
        var newName by remember(target.id) { mutableStateOf(target.name) }
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            containerColor = extras.cardSurfaceElevated,
            shape = KinetiqSquircleLarge,
            title = { Text("Rename Routine") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Routine Name") },
                    singleLine = true,
                    shape = KinetiqSquircleSmall,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.isNotBlank()) {
                            onRenameRoutine(target.id, newName)
                            renameTarget = null
                        }
                    },
                    shape = KinetiqSquircleSmall,
                    colors = ButtonDefaults.buttonColors(containerColor = extras.accent, contentColor = extras.onAccent)
                ) { Text("Save", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text("Cancel") }
            }
        )
    }

    // Delete Routine Confirmation
    deleteRoutineTarget?.let { target ->
        ConfirmActionDialog(
            title = "Delete \"${target.name}\"?",
            message = "Any scheduled days using this routine will switch to Rest Days.",
            confirmLabel = "Delete",
            isDestructive = true,
            onConfirm = {
                onDeleteRoutine(target.id)
                deleteRoutineTarget = null
            },
            onDismiss = { deleteRoutineTarget = null }
        )
    }

    // Exercise Detail Bottom Sheet
    selectedExerciseDetail?.let { ex ->
        val pr = personalRecords.firstOrNull { it.exerciseId == ex.id }
        val guide = remember(ex.id, ex.name) { ExerciseCoachingGuide.forExercise(ex) }
        var noteText by remember(ex.id) { mutableStateOf(ex.notes) }
        ModalBottomSheet(
            onDismissRequest = { selectedExerciseDetail = null },
            containerColor = extras.cardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        MuscleCategoryThumbnail(
                            muscleGroup = ex.muscleEnum(),
                            size = 48.dp,
                            cornerRadius = 12.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(ex.name, style = MaterialTheme.typography.titleLarge)
                            Text(
                                "${ex.muscleEnum().label} • ${ex.equipmentEnum().label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleExerciseFavorite(ex.id, ex.isFavorite)
                            selectedExerciseDetail = ex.copy(isFavorite = !ex.isFavorite)
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (ex.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (ex.isFavorite) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (pr != null) {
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
                                val bestLabel = if (pr.bestWeightKg > 0.0) {
                                    "${UnitConverter.formatWeight(pr.bestWeightKg, unitSystem)} × ${pr.bestReps}"
                                } else {
                                    "${pr.bestReps} reps"
                                }
                                Text(bestLabel, style = MaterialTheme.typography.titleMedium)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("EST. 1RM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    if (pr.bestWeightKg > 0.0) UnitConverter.formatWeight(pr.estimated1RmKg, unitSystem) else "${pr.bestReps} reps",
                                    style = NumericSmallStyle
                                )
                            }
                        }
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

                Text("Step-by-Step Form Cues", style = MaterialTheme.typography.titleSmall)
                guide.steps.forEachIndexed { idx, step ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(extras.cardSurfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = NumericSmallStyle,
                                color = extras.accent
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = step,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = KinetiqSquircleSmall,
                    color = extras.cardSurfaceElevated,
                    border = BorderStroke(0.5.dp, extras.subtleBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Avoid: ${guide.commonMistake}",
                            style = MaterialTheme.typography.bodySmall,
                            color = extras.fat
                        )
                        Text(
                            text = "Breathing: ${guide.breathingCue}",
                            style = MaterialTheme.typography.bodySmall,
                            color = extras.success
                        )
                    }
                }

                Text(
                    text = "Defaults: ${ex.defaultSets} sets × ${ex.defaultReps} reps • Rest ${ex.defaultRestSeconds}s" +
                        if (ex.isBodyweight) " • Bodyweight" else "",
                    style = NumericSmallStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Personal Exercise Notes") },
                    shape = KinetiqSquircleSmall,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (ex.isCustom) {
                        OutlinedButton(
                            onClick = {
                                onDeleteCustomExercise(ex.id)
                                selectedExerciseDetail = null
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
                            onUpdateExerciseNotes(ex, noteText)
                            selectedExerciseDetail = null
                        },
                        shape = KinetiqSquircleMedium,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = extras.accent, contentColor = extras.onAccent)
                    ) {
                        Text("Save Notes", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Create Custom Exercise Dialog
    if (showCustomExerciseDialog) {
        CustomExerciseDialog(
            onSave = { entity ->
                onSaveCustomExercise(entity)
                showCustomExerciseDialog = false
            },
            onDismiss = { showCustomExerciseDialog = false }
        )
    }

    // Browse Starter Program Templates Sheet
    if (showProgramTemplatesSheet) {
        ProgramTemplatesSheet(
            onActivateTemplate = { templateId ->
                onApplyProgramTemplate(templateId)
                showProgramTemplatesSheet = false
            },
            onDismiss = { showProgramTemplatesSheet = false }
        )
    }
}

@Composable
private fun WeeklyScheduleTab(
    plans: List<TrainingPlanEntity>,
    activePlan: TrainingPlanEntity?,
    planRoutines: List<WorkoutRoutineEntity>,
    planSchedules: List<WeeklyScheduleEntity>,
    routineExercises: List<RoutineExerciseEntity>,
    exerciseMap: Map<Long, ExerciseEntity>,
    selectedDay: Int,
    onSelectDay: (Int) -> Unit,
    onSelectPlan: (Long) -> Unit,
    onNewPlan: () -> Unit,
    onBrowsePrograms: () -> Unit,
    onDeletePlan: (TrainingPlanEntity) -> Unit,
    onChangeDayAssignment: (Int) -> Unit,
    onStartRoutine: (Long) -> Unit,
    onEditRoutine: (WorkoutRoutineEntity) -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    if (plans.isEmpty()) {
        EmptyStateCard(
            icon = KinetiqIcons.FullBody,
            title = "No Training Plans Yet",
            subtitle = "Activate a ready-made starter program or build your own split.",
            actionLabel = "Browse Programs",
            onAction = onBrowsePrograms
        )
        return
    }

    val selectedSchedule = remember(planSchedules, selectedDay) {
        planSchedules.firstOrNull { it.dayOfWeek == selectedDay }
    }
    val assignedRoutine = remember(selectedSchedule, planRoutines) {
        selectedSchedule?.routineId?.let { rid -> planRoutines.firstOrNull { it.id == rid } }
    }
    val assignedItems = remember(assignedRoutine, routineExercises) {
        if (assignedRoutine == null) emptyList()
        else routineExercises.filter { it.routineId == assignedRoutine.id }.sortedBy { it.orderIndex }
    }
    val routineExCounts = remember(routineExercises) {
        routineExercises.groupingBy { it.routineId }.eachCount()
    }

    val bottomClearance = LocalBottomBarClearance.current
    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp + bottomClearance),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Training Plan Switcher Strip
        item(contentType = "plan_switcher") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                plans.forEach { plan ->
                    val isSelected = plan.id == activePlan?.id
                    WorkoutsFilterChip(
                        label = plan.name,
                        selected = isSelected,
                        onClick = { onSelectPlan(plan.id) }
                    )
                }
                WorkoutsFilterChip(
                    label = "+ New Plan",
                    selected = false,
                    onClick = onNewPlan
                )
                WorkoutsFilterChip(
                    label = "Programs",
                    selected = false,
                    onClick = onBrowsePrograms
                )
            }
        }

        // Interactive 7-day Calendar Strip
        item(contentType = "schedule_week_strip") {
            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    (1..7).forEach { dow ->
                        val isSelected = dow == selectedDay
                        val hasWorkout = planSchedules.firstOrNull { it.dayOfWeek == dow }?.routineId != null
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .clip(KinetiqSquircleSmall)
                                .background(if (isSelected) extras.accent else Color.Transparent)
                                .pressScaleClickable(scaleDown = 0.94f) { onSelectDay(dow) }
                                .padding(horizontal = 4.dp, vertical = 10.dp)
                                .testTag("schedule_day_$dow"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = FitnessRepository.dayNameShort(dow),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) extras.onAccent else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isSelected && hasWorkout -> extras.onAccent
                                            hasWorkout -> extras.accent
                                            else -> MaterialTheme.colorScheme.outline
                                        }
                                    )
                            )
                        }
                    }
                }
            }
        }

        // Selected Day Card
        item(contentType = "schedule_day_card") {
            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = FitnessRepository.dayNameFull(selectedDay).uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.accent
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = assignedRoutine?.name ?: "Rest Day",
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                    TextButton(
                        onClick = { onChangeDayAssignment(selectedDay) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("change_day_routine_btn")
                    ) {
                        Text("Change", color = extras.accent, fontWeight = FontWeight.SemiBold)
                    }
                }

                if (assignedRoutine != null) {
                    if (assignedRoutine.focusTag.isNotBlank()) {
                        Text(
                            text = assignedRoutine.focusTag,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    assignedItems.forEach { item ->
                        val ex = exerciseMap[item.exerciseId] ?: return@forEach
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                MuscleCategoryThumbnail(
                                    muscleGroup = ex.muscleEnum(),
                                    size = 38.dp,
                                    cornerRadius = 10.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(ex.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${ex.muscleEnum().label} • Rest ${item.restSeconds}s",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = "${item.targetSets} × ${item.targetReps}",
                                style = NumericSmallStyle,
                                color = extras.accent
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onStartRoutine(assignedRoutine.id) },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("schedule_start_workout_btn"),
                            shape = KinetiqSquircleMedium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extras.accent,
                                contentColor = extras.onAccent
                            )
                        ) {
                            Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Start Workout", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onEditRoutine(assignedRoutine) },
                            modifier = Modifier.height(50.dp),
                            shape = KinetiqSquircleMedium,
                            border = BorderStroke(0.5.dp, extras.subtleBorder)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit routine", modifier = Modifier.size(18.dp))
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Scheduled for active recovery and mobility. Tap \"Change\" above to assign a routine to ${FitnessRepository.dayNameFull(selectedDay)}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Full Week Overview List
        item(contentType = "week_overview_header") {
            SectionHeader(
                title = "Full Week Overview",
                subtitle = activePlan?.description?.ifBlank { "Tap any day to edit its assignment" }
            )
        }
        items(
            items = (1..7).toList(),
            key = { it },
            contentType = { "week_overview_day" }
        ) { dow ->
            val routine = planSchedules.firstOrNull { it.dayOfWeek == dow }?.routineId?.let { rid ->
                planRoutines.firstOrNull { it.id == rid }
            }
            val exCount = routine?.let { routineExCounts[it.id] ?: 0 } ?: 0
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clip(KinetiqSquircleMedium)
                    .pressScaleClickable { onChangeDayAssignment(dow) },
                shape = KinetiqSquircleMedium,
                color = extras.cardSurface,
                border = BorderStroke(
                    0.5.dp,
                    if (dow == selectedDay) extras.accent.copy(alpha = 0.5f) else extras.subtleBorder
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = FitnessRepository.dayNameFull(dow),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(96.dp)
                    )
                    Text(
                        text = routine?.name ?: "Rest",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (routine != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (routine != null) "$exCount ex" else "Recovery",
                        style = NumericSmallStyle,
                        color = if (routine != null) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (plans.size > 1 && activePlan != null) {
            item {
                TextButton(
                    onClick = { onDeletePlan(activePlan) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text("Delete \"${activePlan.name}\" Plan", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun RoutinesListTab(
    planRoutines: List<WorkoutRoutineEntity>,
    routineExercises: List<RoutineExerciseEntity>,
    exerciseMap: Map<Long, ExerciseEntity>,
    onStartRoutine: (Long) -> Unit,
    onEditRoutine: (WorkoutRoutineEntity) -> Unit,
    onRename: (WorkoutRoutineEntity) -> Unit,
    onDuplicate: (WorkoutRoutineEntity) -> Unit,
    onDelete: (WorkoutRoutineEntity) -> Unit,
    onCreateRoutine: () -> Unit,
    onBrowsePrograms: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    if (planRoutines.isEmpty()) {
        EmptyStateCard(
            icon = KinetiqIcons.FullBody,
            title = "No Routines Yet",
            subtitle = "Create reusable workout routines or load a ready-made starter program.",
            actionLabel = "Browse Programs",
            onAction = onBrowsePrograms
        )
        return
    }

    val bottomClearance = LocalBottomBarClearance.current
    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp + bottomClearance),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(contentType = "routines_programs_banner") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clip(KinetiqSquircleMedium)
                    .pressScaleClickable(onClick = onBrowsePrograms)
                    .testTag("routines_browse_programs_btn"),
                shape = KinetiqSquircleMedium,
                color = extras.accentContainer,
                border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Starter Program Templates",
                            style = MaterialTheme.typography.titleSmall,
                            color = extras.accent
                        )
                        Text(
                            text = "Load PPL, Upper/Lower, Full Body, Dumbbell, or Bodyweight splits",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "Browse",
                        style = MaterialTheme.typography.labelLarge,
                        color = extras.accent
                    )
                }
            }
        }
        items(
            items = planRoutines,
            key = { it.id },
            contentType = { "routine_card" }
        ) { routine ->
            val items = remember(routine.id, routineExercises) {
                routineExercises.filter { it.routineId == routine.id }.sortedBy { it.orderIndex }
            }
            var menuExpanded by remember { mutableStateOf(false) }

            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        val supersetCount = remember(items) {
                            items.mapNotNull { it.supersetGroupId }.distinct().size
                        }
                        val ssSuffix = when (supersetCount) {
                            0 -> ""
                            1 -> " • 1 Superset"
                            else -> " • $supersetCount Supersets"
                        }
                        Text(routine.name, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${routine.focusTag} • ${items.size} exercises$ssSuffix",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = "Routine actions")
                        }
                        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                            DropdownMenuItem(
                                text = { Text("Edit Exercises") },
                                leadingIcon = { Icon(Icons.Rounded.Edit, null) },
                                onClick = { menuExpanded = false; onEditRoutine(routine) }
                            )
                            DropdownMenuItem(
                                text = { Text("Rename") },
                                onClick = { menuExpanded = false; onRename(routine) }
                            )
                            DropdownMenuItem(
                                text = { Text("Duplicate") },
                                leadingIcon = { Icon(Icons.Rounded.ContentCopy, null) },
                                onClick = { menuExpanded = false; onDuplicate(routine) }
                            )
                            DropdownMenuItem(
                                text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                                leadingIcon = { Icon(Icons.Rounded.DeleteOutline, null, tint = MaterialTheme.colorScheme.error) },
                                onClick = { menuExpanded = false; onDelete(routine) }
                            )
                        }
                    }
                }

                if (items.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = items.mapNotNull { exerciseMap[it.exerciseId]?.name }.joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onStartRoutine(routine.id) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = KinetiqSquircleSmall,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = extras.accent,
                            contentColor = extras.onAccent
                        )
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Start", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onEditRoutine(routine) },
                        modifier = Modifier.height(48.dp),
                        shape = KinetiqSquircleSmall,
                        border = BorderStroke(0.5.dp, extras.subtleBorder)
                    ) {
                        Text("Edit")
                    }
                }
            }
        }
    }
}

@Composable
private fun ExerciseLibraryTab(
    exercises: List<ExerciseEntity>,
    onToggleFavorite: (Long, Boolean) -> Unit,
    onOpenDetail: (ExerciseEntity) -> Unit,
    onAddCustom: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    var query by remember { mutableStateOf("") }
    var selectedMuscle by remember { mutableStateOf(ExercisePickerMuscleFilter.ALL) }
    var selectedEquipment by remember { mutableStateOf<Equipment?>(null) }
    var favoritesOnly by remember { mutableStateOf(false) }

    val filtered = remember(exercises, query, selectedMuscle, selectedEquipment, favoritesOnly) {
        filterAndSortExercises(
            exercises = exercises,
            query = query,
            muscleFilter = selectedMuscle,
            equipmentFilter = selectedEquipment,
            favoritesOnly = favoritesOnly
        )
    }

    val equipmentChoices = remember {
        listOf(null to "All Gear") + Equipment.entries.map { it to it.label }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search ${exercises.size} exercises...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = if (query.isNotEmpty()) {
                {
                    IconButton(onClick = { query = "" }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search", modifier = Modifier.size(18.dp))
                    }
                }
            } else null,
            singleLine = true,
            shape = KinetiqSquircleMedium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = extras.cardSurface,
                unfocusedContainerColor = extras.cardSurface,
                focusedBorderColor = extras.accent,
                unfocusedBorderColor = extras.subtleBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("exercise_search_input")
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Muscle Group & Favorites Filter Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WorkoutsFilterChip(
                label = "All",
                selected = selectedMuscle == ExercisePickerMuscleFilter.ALL && !favoritesOnly,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    selectedMuscle = ExercisePickerMuscleFilter.ALL
                    favoritesOnly = false
                }
            )
            WorkoutsFilterChip(
                label = "Favorites",
                selected = favoritesOnly,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    favoritesOnly = !favoritesOnly
                }
            )
            ExercisePickerMuscleFilter.entries
                .filter { it != ExercisePickerMuscleFilter.ALL }
                .forEach { mg ->
                    WorkoutsFilterChip(
                        label = mg.label,
                        selected = selectedMuscle == mg,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedMuscle = if (selectedMuscle == mg) ExercisePickerMuscleFilter.ALL else mg
                        }
                    )
                }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Equipment Filter Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            equipmentChoices.forEach { (eq, label) ->
                WorkoutsFilterChip(
                    label = label,
                    selected = selectedEquipment == eq,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedEquipment = if (selectedEquipment == eq && eq != null) null else eq
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filtered.isEmpty()) {
            EmptyStateCard(
                icon = KinetiqIcons.FullBody,
                title = "No matching exercises",
                subtitle = "Try clearing your filter or create your own custom exercise.",
                actionLabel = "Create Custom Exercise",
                onAction = onAddCustom
            )
        } else {
            val bottomClearance = LocalBottomBarClearance.current
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp + bottomClearance),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = filtered,
                    key = { it.id },
                    contentType = { "library_exercise_row" }
                ) { ex ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(KinetiqSquircleMedium)
                            .pressScaleClickable(scaleDown = 0.985f) { onOpenDetail(ex) },
                        shape = KinetiqSquircleMedium,
                        color = extras.cardSurface,
                        border = BorderStroke(0.5.dp, extras.subtleBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MuscleCategoryThumbnail(
                                muscleGroup = ex.muscleEnum(),
                                size = 44.dp,
                                cornerRadius = 12.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ex.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${ex.muscleEnum().label} • ${ex.equipmentEnum().label} • ${ex.defaultSets}×${ex.defaultReps}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleFavorite(ex.id, ex.isFavorite)
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (ex.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Toggle favorite",
                                    tint = if (ex.isFavorite) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkoutsFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(KinetiqSquircleSmall)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = KinetiqSquircleSmall,
            color = if (selected) extras.accentContainer else extras.cardSurfaceElevated,
            border = BorderStroke(
                0.5.dp,
                if (selected) extras.accent.copy(alpha = 0.65f) else extras.subtleBorder
            )
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun WorkoutHistoryTab(
    sessions: List<WorkoutSessionEntity>,
    allSessionExercises: List<SessionExerciseEntity>,
    allWorkoutSets: List<WorkoutSetEntity>,
    unitSystem: UnitSystem,
    onRepeatSession: (Long) -> Unit,
    onDeleteSession: (Long) -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    var deleteTarget by remember { mutableStateOf<WorkoutSessionEntity?>(null) }

    if (sessions.isEmpty()) {
        EmptyStateCard(
            icon = KinetiqIcons.WorkoutComplete,
            title = "No Completed Sessions Yet",
            subtitle = "Finish your first live workout to start building your training log and personal records."
        )
        return
    }

    val exBySession = remember(allSessionExercises) { allSessionExercises.groupBy { it.sessionId } }
    val setsBySe = remember(allWorkoutSets) { allWorkoutSets.groupBy { it.sessionExerciseId } }

    val bottomClearance = LocalBottomBarClearance.current
    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp + bottomClearance),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            items = sessions,
            key = { it.id },
            contentType = { "history_session_card" }
        ) { session ->
            val sesEx = exBySession[session.id].orEmpty().filter { !it.isSkipped }
            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(session.dateIso, style = MaterialTheme.typography.labelSmall, color = extras.accent)
                        Text(session.routineName, style = MaterialTheme.typography.titleLarge)
                    }
                    IconButton(
                        onClick = { deleteTarget = session },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete history entry",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                val sessionRpeAvg = remember(sesEx, setsBySe) {
                    val rpes = sesEx.flatMap { se ->
                        setsBySe[se.id].orEmpty()
                            .filter { it.isCompleted && it.setTypeEnum() != SetType.WARMUP }
                            .mapNotNull { it.rpe }
                    }
                    if (rpes.isNotEmpty()) rpes.average() else null
                }
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(formatElapsed(session.durationSeconds), style = NumericSmallStyle)
                    Text("${session.totalSetsCompleted} sets", style = NumericSmallStyle)
                    Text(UnitConverter.formatWeight(session.totalVolumeKg, unitSystem), style = NumericSmallStyle, color = extras.accent)
                    if (sessionRpeAvg != null) {
                        Text(
                            text = "RPE ${ProGymAnalytics.formatRpe(sessionRpeAvg)}",
                            style = NumericSmallStyle,
                            color = extras.fat
                        )
                    }
                }
                if (sesEx.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    sesEx.take(4).forEach { se ->
                        val doneSets = setsBySe[se.id].orEmpty().filter { it.isCompleted }
                        if (doneSets.isNotEmpty()) {
                            val best = doneSets.maxByOrNull { (it.weightKg ?: 0.0) * 1000 + it.actualReps }
                            val rpeTag = best?.rpe?.let { " @${ProGymAnalytics.formatRpe(it)}" }.orEmpty()
                            val bestStr = if (best?.weightKg != null && best.weightKg > 0.0) {
                                "${UnitConverter.formatWeight(best.weightKg, unitSystem)} × ${best.actualReps}$rpeTag"
                            } else {
                                "${best?.actualReps ?: 0} reps$rpeTag"
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "${doneSets.size}× ${se.exerciseName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(bestStr, style = NumericSmallStyle, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
                if (session.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = session.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { onRepeatSession(session.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("history_repeat_${session.id}"),
                    shape = KinetiqSquircleSmall,
                    border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.5f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = null,
                        tint = extras.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Repeat Workout", color = extras.accent, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    deleteTarget?.let { target ->
        ConfirmActionDialog(
            title = "Delete Workout Log?",
            message = "Remove ${target.routineName} (${target.dateIso}) from your history?",
            confirmLabel = "Delete",
            isDestructive = true,
            onConfirm = {
                onDeleteSession(target.id)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
private fun CustomExerciseDialog(
    onSave: (ExerciseEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    var name by remember { mutableStateOf("") }
    var selectedMuscle by remember { mutableStateOf(MuscleGroup.CHEST) }
    var selectedEquipment by remember { mutableStateOf(Equipment.DUMBBELL) }
    var instructions by remember { mutableStateOf("") }
    var setsText by remember { mutableStateOf("3") }
    var repsText by remember { mutableStateOf("10") }
    var restText by remember { mutableStateOf("90") }
    var isBodyweight by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = extras.cardSurfaceElevated,
        shape = KinetiqSquircleLarge,
        title = { Text("Create Custom Exercise") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Exercise Name") },
                    singleLine = true,
                    shape = KinetiqSquircleSmall,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Muscle Group", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MuscleGroup.entries.forEach { mg ->
                        WorkoutsFilterChip(
                            label = mg.label,
                            selected = selectedMuscle == mg,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedMuscle = mg
                            }
                        )
                    }
                }
                Text("Equipment", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Equipment.entries.forEach { eq ->
                        WorkoutsFilterChip(
                            label = eq.label,
                            selected = selectedEquipment == eq,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedEquipment = eq
                                if (eq == Equipment.BODYWEIGHT) isBodyweight = true
                            }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = setsText,
                        onValueChange = { setsText = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Sets") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = NumericSmallStyle,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = repsText,
                        onValueChange = { repsText = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("Reps") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = NumericSmallStyle,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = restText,
                        onValueChange = { restText = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("Rest(s)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = NumericSmallStyle,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(KinetiqSquircleSmall)
                        .clickable { isBodyweight = !isBodyweight },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = isBodyweight, onCheckedChange = { isBodyweight = it })
                    Text("Bodyweight exercise (no weight required)", style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(
                    value = instructions,
                    onValueChange = { instructions = it },
                    label = { Text("Instructions / Form Cues") },
                    maxLines = 2,
                    shape = KinetiqSquircleSmall,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSave(
                            ExerciseEntity(
                                name = name.trim(),
                                muscleGroup = selectedMuscle.name,
                                equipment = selectedEquipment.name,
                                instructions = instructions.trim(),
                                defaultSets = setsText.toIntOrNull()?.coerceIn(1, 20) ?: 3,
                                defaultReps = repsText.toIntOrNull()?.coerceIn(1, 200) ?: 10,
                                defaultWeightKg = if (isBodyweight) null else 20.0,
                                defaultRestSeconds = restText.toIntOrNull()?.coerceIn(0, 600) ?: 90,
                                isBodyweight = isBodyweight,
                                isCustom = true
                            )
                        )
                    }
                },
                shape = KinetiqSquircleSmall,
                colors = ButtonDefaults.buttonColors(containerColor = extras.accent, contentColor = extras.onAccent)
            ) { Text("Save Exercise", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ProgramTemplatesSheet(
    onActivateTemplate: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val templates = remember { SeedData.programTemplates() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extras.cardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Starter Programs", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "Activate a structured split in 1 tap",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close programs")
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = templates,
                    key = { it.id },
                    contentType = { "program_template_card" }
                ) { tpl ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = KinetiqSquircleMedium,
                        color = extras.cardSurfaceElevated,
                        border = BorderStroke(0.5.dp, extras.subtleBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tpl.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = tpl.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    "${tpl.daysPerWeek}d/wk",
                                    tpl.level.label,
                                    tpl.equipmentAccess.label,
                                    tpl.targetGoal.label
                                ).forEach { tag ->
                                    Surface(
                                        shape = KinetiqSquircleSmall,
                                        color = extras.cardSurface,
                                        border = BorderStroke(0.5.dp, extras.subtleBorder)
                                    ) {
                                        Text(
                                            text = tag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = tpl.routines.joinToString(" • ") { it.name },
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.accent,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onActivateTemplate(tpl.id)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("activate_program_${tpl.id}"),
                                shape = KinetiqSquircleSmall,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = extras.accent,
                                    contentColor = extras.onAccent
                                )
                            ) {
                                Text("Activate Program", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
