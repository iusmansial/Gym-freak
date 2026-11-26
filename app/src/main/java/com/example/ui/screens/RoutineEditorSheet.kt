package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.ExerciseEntity
import com.example.data.local.RoutineExerciseEntity
import com.example.data.local.WorkoutRoutineEntity
import com.example.data.model.UnitConverter
import com.example.data.model.UnitSystem
import com.example.data.repository.RoutineExerciseInput
import com.example.ui.components.MuscleIconBadge
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.theme.NumericSmallStyle

private data class DraftRoutineExercise(
    val uid: Int,
    val exercise: ExerciseEntity,
    val sets: Int,
    val reps: Int,
    val weightKg: Double?,
    val restSeconds: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineEditorSheet(
    editingRoutine: WorkoutRoutineEntity?,
    existingRoutineExercises: List<RoutineExerciseEntity>,
    exerciseLibrary: List<ExerciseEntity>,
    unitSystem: UnitSystem,
    onSave: (name: String, focusTag: String, notes: String, items: List<RoutineExerciseInput>) -> Unit,
    onDismiss: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val exMap = remember(exerciseLibrary) { exerciseLibrary.associateBy { it.id } }

    var name by remember { mutableStateOf(editingRoutine?.name ?: "") }
    var focusTag by remember { mutableStateOf(editingRoutine?.focusTag ?: "Strength") }
    var notes by remember { mutableStateOf(editingRoutine?.notes ?: "") }
    var nameError by remember { mutableStateOf(false) }

    var nextUid by remember { mutableStateOf(1000) }
    val draftItems = remember {
        mutableStateListOf<DraftRoutineExercise>().apply {
            existingRoutineExercises.sortedBy { it.orderIndex }.forEachIndexed { idx, re ->
                val ex = exMap[re.exerciseId] ?: return@forEachIndexed
                add(
                    DraftRoutineExercise(
                        uid = idx + 1,
                        exercise = ex,
                        sets = re.targetSets,
                        reps = re.targetReps,
                        weightKg = re.targetWeightKg,
                        restSeconds = re.restSeconds
                    )
                )
            }
        }
    }

    var showPicker by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (editingRoutine == null) "Create Routine" else "Edit Routine",
                    style = MaterialTheme.typography.headlineSmall
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close editor")
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = false
                },
                label = { Text("Routine Name (e.g., Push Day)") },
                isError = nameError,
                supportingText = if (nameError) {
                    { Text("Please enter a routine name") }
                } else null,
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("routine_name_input")
            )

            OutlinedTextField(
                value = focusTag,
                onValueChange = { focusTag = it },
                label = { Text("Focus / Split Tag (e.g., Chest • Triceps)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Exercises (${draftItems.size})",
                    style = MaterialTheme.typography.titleMedium
                )
                OutlinedButton(
                    onClick = { showPicker = true },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("routine_add_exercise_btn")
                ) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Exercise")
                }
            }

            if (draftItems.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = extras.cardSurfaceElevated
                ) {
                    Text(
                        text = "No exercises added yet. Tap \"Add Exercise\" to build your routine.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 310.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(draftItems, key = { _, item -> item.uid }) { index, item ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = extras.cardSurfaceElevated,
                            border = BorderStroke(1.dp, extras.subtleBorder)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        MuscleIconBadge(muscleGroup = item.exercise.muscleEnum(), size = 32.dp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(item.exercise.name, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                item.exercise.muscleEnum().label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Row {
                                        IconButton(
                                            onClick = {
                                                if (index > 0) {
                                                    val moved = draftItems.removeAt(index)
                                                    draftItems.add(index - 1, moved)
                                                }
                                            },
                                            enabled = index > 0,
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Rounded.ArrowUpward, "Move up", modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(
                                            onClick = {
                                                if (index < draftItems.lastIndex) {
                                                    val moved = draftItems.removeAt(index)
                                                    draftItems.add(index + 1, moved)
                                                }
                                            },
                                            enabled = index < draftItems.lastIndex,
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Rounded.ArrowDownward, "Move down", modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(
                                            onClick = { draftItems.removeAt(index) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Rounded.DeleteOutline, "Remove", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    TinyIntField(
                                        label = "Sets",
                                        value = item.sets,
                                        onChange = { v -> draftItems[index] = item.copy(sets = v) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    TinyIntField(
                                        label = "Reps",
                                        value = item.reps,
                                        onChange = { v -> draftItems[index] = item.copy(reps = v) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (!item.exercise.isBodyweight) {
                                        val displayVal = item.weightKg?.let { UnitConverter.displayWeightValue(it, unitSystem).toInt() } ?: 0
                                        TinyIntField(
                                            label = unitSystem.weightUnit,
                                            value = displayVal,
                                            onChange = { v ->
                                                val kg = if (v <= 0) null else UnitConverter.toKg(v.toDouble(), unitSystem)
                                                draftItems[index] = item.copy(weightKg = kg)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    TinyIntField(
                                        label = "Rest(s)",
                                        value = item.restSeconds,
                                        onChange = { v -> draftItems[index] = item.copy(restSeconds = v) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    if (name.isBlank()) {
                        nameError = true
                        return@Button
                    }
                    onSave(
                        name,
                        focusTag,
                        notes,
                        draftItems.map {
                            RoutineExerciseInput(
                                exerciseId = it.exercise.id,
                                targetSets = it.sets,
                                targetReps = it.reps,
                                targetWeightKg = if (it.exercise.isBodyweight) null else it.weightKg,
                                restSeconds = it.restSeconds
                            )
                        }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("routine_save_btn"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = extras.accent,
                    contentColor = extras.onAccent
                )
            ) {
                Text("Save Routine", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showPicker) {
        var search by remember { mutableStateOf("") }
        val filtered = remember(search, exerciseLibrary) {
            if (search.isBlank()) exerciseLibrary
            else exerciseLibrary.filter {
                it.name.contains(search, ignoreCase = true) ||
                    it.muscleEnum().label.contains(search, ignoreCase = true)
            }
        }
        ModalBottomSheet(onDismissRequest = { showPicker = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Select Exercise", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search name or muscle...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(
                    modifier = Modifier.height(360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { ex ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    draftItems.add(
                                        DraftRoutineExercise(
                                            uid = nextUid++,
                                            exercise = ex,
                                            sets = ex.defaultSets,
                                            reps = ex.defaultReps,
                                            weightKg = ex.defaultWeightKg,
                                            restSeconds = ex.defaultRestSeconds
                                        )
                                    )
                                    showPicker = false
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = extras.cardSurfaceElevated
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MuscleIconBadge(muscleGroup = ex.muscleEnum(), size = 34.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ex.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${ex.muscleEnum().label} • ${ex.equipmentEnum().label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    "${ex.defaultSets}×${ex.defaultReps}",
                                    style = NumericSmallStyle,
                                    color = extras.accent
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
private fun TinyIntField(
    label: String,
    value: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var text by remember(value) { mutableStateOf(if (value == 0) "" else value.toString()) }
    OutlinedTextField(
        value = text,
        onValueChange = { raw ->
            val digits = raw.filter { it.isDigit() }.take(3)
            text = digits
            onChange(digits.toIntOrNull() ?: 0)
        },
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        textStyle = NumericSmallStyle,
        modifier = modifier
    )
}
