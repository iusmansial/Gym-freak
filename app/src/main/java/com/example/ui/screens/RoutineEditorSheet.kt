package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LinkOff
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.Locale
import com.example.data.local.ExerciseEntity
import com.example.data.local.RoutineExerciseEntity
import com.example.data.local.WorkoutRoutineEntity
import com.example.data.model.ProGymAnalytics
import com.example.data.model.UnitConverter
import com.example.data.model.UnitSystem
import com.example.data.repository.RoutineExerciseInput
import com.example.ui.components.ExerciseGuideSheet
import com.example.ui.components.ExercisePickerSheet
import com.example.ui.components.KinetiqSquircleMedium
import com.example.ui.components.KinetiqSquircleSmall
import com.example.ui.components.MuscleCategoryThumbnail
import com.example.ui.components.pressScaleClickable
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.theme.NumericSmallStyle

private data class DraftRoutineExercise(
    val uid: Int,
    val exercise: ExerciseEntity,
    val sets: Int,
    val reps: Int,
    val weightKg: Double?,
    val restSeconds: Int,
    val supersetGroupId: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineEditorSheet(
    editingRoutine: WorkoutRoutineEntity?,
    existingRoutineExercises: List<RoutineExerciseEntity>,
    exerciseLibrary: List<ExerciseEntity>,
    unitSystem: UnitSystem,
    onSave: (name: String, focusTag: String, notes: String, items: List<RoutineExerciseInput>) -> Unit,
    onDismiss: () -> Unit,
    onCreateCustomExercise: ((ExerciseEntity, (ExerciseEntity) -> Unit) -> Unit)? = null
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val exMap = remember(exerciseLibrary) { exerciseLibrary.associateBy { it.id } }

    var name by remember { mutableStateOf(editingRoutine?.name ?: "") }
    var focusTag by remember { mutableStateOf(editingRoutine?.focusTag ?: "Strength") }
    val notes by remember { mutableStateOf(editingRoutine?.notes ?: "") }
    var nameError by remember { mutableStateOf(false) }

    var nextUid by remember { mutableIntStateOf(1000) }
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
                        restSeconds = re.restSeconds,
                        supersetGroupId = re.supersetGroupId
                    )
                )
            }
        }
    }

    fun normalizeDraftSupersets() {
        val normalized = ProGymAnalytics.normalizeSupersetGroups(draftItems.map { it.supersetGroupId })
        for (i in draftItems.indices) {
            if (draftItems[i].supersetGroupId != normalized[i]) {
                draftItems[i] = draftItems[i].copy(supersetGroupId = normalized[i])
            }
        }
    }

    fun toggleLinkWithNext(index: Int) {
        if (index < 0 || index >= draftItems.lastIndex) return
        val cur = draftItems[index]
        val next = draftItems[index + 1]
        if (cur.supersetGroupId != null && cur.supersetGroupId == next.supersetGroupId) {
            val oldGroup = cur.supersetGroupId
            val splitTag = "SPLIT_${System.nanoTime()}"
            for (k in (index + 1) until draftItems.size) {
                if (draftItems[k].supersetGroupId == oldGroup) {
                    draftItems[k] = draftItems[k].copy(supersetGroupId = splitTag)
                } else break
            }
        } else {
            val sharedTag = cur.supersetGroupId ?: next.supersetGroupId ?: "TMP_${System.nanoTime()}"
            val oldNextGroup = next.supersetGroupId
            draftItems[index] = cur.copy(supersetGroupId = sharedTag)
            if (oldNextGroup != null && oldNextGroup != sharedTag) {
                for (k in (index + 1) until draftItems.size) {
                    if (draftItems[k].supersetGroupId == oldNextGroup) {
                        draftItems[k] = draftItems[k].copy(supersetGroupId = sharedTag)
                    } else break
                }
            } else {
                draftItems[index + 1] = next.copy(supersetGroupId = sharedTag)
            }
        }
        normalizeDraftSupersets()
    }

    var showPicker by remember { mutableStateOf(false) }
    var previewExercise by remember { mutableStateOf<ExerciseEntity?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extras.cardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .navigationBarsPadding()
                .imePadding()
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
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close editor")
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = true),
                contentPadding = PaddingValues(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "routine_meta_fields", contentType = "routine_meta") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                            shape = KinetiqSquircleSmall,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("routine_name_input")
                        )

                        OutlinedTextField(
                            value = focusTag,
                            onValueChange = { focusTag = it },
                            label = { Text("Focus / Split Tag (e.g., Chest • Triceps)") },
                            singleLine = true,
                            shape = KinetiqSquircleSmall,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Exercises (${draftItems.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            OutlinedButton(
                                onClick = { showPicker = true },
                                shape = KinetiqSquircleSmall,
                                border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.6f)),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("routine_add_exercise_btn")
                            ) {
                                Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp), tint = extras.accent)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Exercise", color = extras.accent)
                            }
                        }
                    }
                }

                if (draftItems.isEmpty()) {
                    item(key = "routine_empty_state", contentType = "routine_empty") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = KinetiqSquircleMedium,
                            color = extras.cardSurfaceElevated,
                            border = BorderStroke(0.5.dp, extras.subtleBorder)
                        ) {
                            Text(
                                text = "No exercises added yet. Tap \"Add Exercise\" to build your routine.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    itemsIndexed(draftItems, key = { _, item -> item.uid }) { index, item ->
                        val ssColor = when (item.supersetGroupId) {
                            "A" -> extras.accent
                            "B" -> extras.hydration
                            "C" -> extras.protein
                            "D" -> extras.success
                            null -> extras.subtleBorder
                            else -> extras.accent
                        }
                        val isLinkedWithNext = index < draftItems.lastIndex &&
                            item.supersetGroupId != null &&
                            item.supersetGroupId == draftItems[index + 1].supersetGroupId

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = KinetiqSquircleMedium,
                                color = extras.cardSurfaceElevated,
                                border = BorderStroke(
                                    if (item.supersetGroupId != null) 1.dp else 0.5.dp,
                                    if (item.supersetGroupId != null) ssColor.copy(alpha = 0.5f) else extras.subtleBorder
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(
                                            if (item.supersetGroupId != null) {
                                                Modifier
                                                    .drawBehind {
                                                        drawRect(
                                                            color = ssColor,
                                                            size = Size(4.dp.toPx(), size.height)
                                                        )
                                                    }
                                                    .padding(start = 4.dp)
                                            } else Modifier
                                        )
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(KinetiqSquircleSmall)
                                                    .pressScaleClickable(scaleDown = 0.985f) {
                                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        previewExercise = item.exercise
                                                    }
                                            ) {
                                                MuscleCategoryThumbnail(
                                                    muscleGroup = item.exercise.muscleEnum(),
                                                    size = 38.dp,
                                                    cornerRadius = 10.dp
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        if (item.supersetGroupId != null) {
                                                            Surface(
                                                                shape = RoundedCornerShape(6.dp),
                                                                color = ssColor.copy(alpha = 0.18f),
                                                                border = BorderStroke(0.5.dp, ssColor.copy(alpha = 0.5f))
                                                            ) {
                                                                Text(
                                                                    text = "SS ${item.supersetGroupId}",
                                                                    style = NumericSmallStyle,
                                                                    color = ssColor,
                                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                                )
                                                            }
                                                        }
                                                        Text(
                                                            text = item.exercise.name,
                                                            style = MaterialTheme.typography.titleSmall,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    Text(
                                                        text = "${item.exercise.muscleEnum().label} • ${item.exercise.equipmentEnum().label}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(
                                                    onClick = {
                                                        val idx = draftItems.indexOfFirst { it.uid == item.uid }
                                                        if (idx > 0) {
                                                            val moved = draftItems.removeAt(idx)
                                                            draftItems.add(idx - 1, moved)
                                                            normalizeDraftSupersets()
                                                        }
                                                    },
                                                    enabled = index > 0,
                                                    modifier = Modifier.size(40.dp)
                                                ) {
                                                    Icon(Icons.Rounded.ArrowUpward, "Move up", modifier = Modifier.size(18.dp))
                                                }
                                                IconButton(
                                                    onClick = {
                                                        val idx = draftItems.indexOfFirst { it.uid == item.uid }
                                                        if (idx in 0 until draftItems.lastIndex) {
                                                            val moved = draftItems.removeAt(idx)
                                                            draftItems.add(idx + 1, moved)
                                                            normalizeDraftSupersets()
                                                        }
                                                    },
                                                    enabled = index < draftItems.lastIndex,
                                                    modifier = Modifier.size(40.dp)
                                                ) {
                                                    Icon(Icons.Rounded.ArrowDownward, "Move down", modifier = Modifier.size(18.dp))
                                                }
                                                IconButton(
                                                    onClick = {
                                                        val idx = draftItems.indexOfFirst { it.uid == item.uid }
                                                        if (idx >= 0) {
                                                            draftItems.removeAt(idx)
                                                            normalizeDraftSupersets()
                                                        }
                                                    },
                                                    modifier = Modifier.size(40.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.DeleteOutline,
                                                        "Remove",
                                                        tint = MaterialTheme.colorScheme.error,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            TinyIntField(
                                                fieldKey = "${item.uid}_sets",
                                                label = "Sets",
                                                value = item.sets,
                                                onChange = { v ->
                                                    val idx = draftItems.indexOfFirst { it.uid == item.uid }
                                                    if (idx >= 0) draftItems[idx] = draftItems[idx].copy(sets = v)
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                            TinyIntField(
                                                fieldKey = "${item.uid}_reps",
                                                label = "Reps",
                                                value = item.reps,
                                                onChange = { v ->
                                                    val idx = draftItems.indexOfFirst { it.uid == item.uid }
                                                    if (idx >= 0) draftItems[idx] = draftItems[idx].copy(reps = v)
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (!item.exercise.isBodyweight) {
                                                val displayVal = item.weightKg?.let {
                                                    UnitConverter.displayWeightValue(it, unitSystem)
                                                }
                                                TinyDecimalField(
                                                    fieldKey = "${item.uid}_wt_$unitSystem",
                                                    label = unitSystem.weightUnit,
                                                    value = displayVal,
                                                    onChange = { v ->
                                                        val kg = if (v == null || v <= 0.0) null else UnitConverter.toKg(v, unitSystem)
                                                        val idx = draftItems.indexOfFirst { it.uid == item.uid }
                                                        if (idx >= 0) draftItems[idx] = draftItems[idx].copy(weightKg = kg)
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            TinyIntField(
                                                fieldKey = "${item.uid}_rest",
                                                label = "Rest",
                                                value = item.restSeconds,
                                                onChange = { v ->
                                                    val idx = draftItems.indexOfFirst { it.uid == item.uid }
                                                    if (idx >= 0) draftItems[idx] = draftItems[idx].copy(restSeconds = v)
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }

                            if (index < draftItems.lastIndex) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Surface(
                                        modifier = Modifier
                                            .heightIn(min = 36.dp)
                                            .clip(KinetiqSquircleSmall)
                                            .pressScaleClickable(scaleDown = 0.96f) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                val idx = draftItems.indexOfFirst { it.uid == item.uid }
                                                if (idx >= 0) toggleLinkWithNext(idx)
                                            }
                                            .testTag("routine_superset_link_$index"),
                                        shape = KinetiqSquircleSmall,
                                        color = if (isLinkedWithNext) ssColor.copy(alpha = 0.14f) else extras.cardSurface,
                                        border = BorderStroke(
                                            0.5.dp,
                                            if (isLinkedWithNext) ssColor.copy(alpha = 0.55f) else extras.subtleBorder
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isLinkedWithNext) Icons.Rounded.LinkOff else Icons.Rounded.Link,
                                                contentDescription = if (isLinkedWithNext) "Unlink superset" else "Link superset",
                                                tint = if (isLinkedWithNext) ssColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = if (isLinkedWithNext) "Superset ${item.supersetGroupId} • Unlink" else "Link Superset",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isLinkedWithNext) ssColor else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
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
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    val normalizedGroups = ProGymAnalytics.normalizeSupersetGroups(draftItems.map { it.supersetGroupId })
                    onSave(
                        name,
                        focusTag,
                        notes,
                        draftItems.mapIndexed { idx, it ->
                            RoutineExerciseInput(
                                exerciseId = it.exercise.id,
                                targetSets = it.sets.coerceIn(1, 20),
                                targetReps = it.reps.coerceIn(1, 200),
                                targetWeightKg = if (it.exercise.isBodyweight) null else it.weightKg,
                                restSeconds = it.restSeconds.coerceIn(0, 600),
                                supersetGroupId = normalizedGroups[idx]
                            )
                        }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("routine_save_btn"),
                shape = KinetiqSquircleMedium,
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
        ExercisePickerSheet(
            title = "Add Exercises",
            exercises = exerciseLibrary,
            allowMultiSelect = true,
            onAddSingle = { ex ->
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
            onAddMultiple = { selected ->
                selected.forEach { ex ->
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
                }
                showPicker = false
            },
            onCreateCustomExercise = onCreateCustomExercise,
            onDismiss = { showPicker = false }
        )
    }

    previewExercise?.let { ex ->
        ExerciseGuideSheet(
            exercise = ex,
            unitSystem = unitSystem,
            onDismiss = { previewExercise = null }
        )
    }
}

@Composable
private fun TinyIntField(
    fieldKey: Any,
    label: String,
    value: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    var text by remember(fieldKey) { mutableStateOf(if (value == 0) "" else value.toString()) }

    LaunchedEffect(value, isFocused) {
        if (!isFocused) {
            val expected = if (value == 0) "" else value.toString()
            if (text != expected) text = expected
        }
    }

    OutlinedTextField(
        value = text,
        onValueChange = { raw ->
            val digits = raw.filter { it.isDigit() }.take(3)
            text = digits
            onChange(digits.toIntOrNull() ?: 0)
        },
        label = { Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        textStyle = NumericSmallStyle,
        shape = KinetiqSquircleSmall,
        modifier = modifier.onFocusChanged { isFocused = it.isFocused }
    )
}

private fun formatRoutineWeight(value: Double?): String {
    if (value == null || value <= 0.0) return ""
    return if (value % 1.0 == 0.0) value.toInt().toString()
    else String.format(Locale.US, "%.1f", value)
}

@Composable
private fun TinyDecimalField(
    fieldKey: Any,
    label: String,
    value: Double?,
    onChange: (Double?) -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    var text by remember(fieldKey) { mutableStateOf(formatRoutineWeight(value)) }

    LaunchedEffect(value, isFocused) {
        if (!isFocused) {
            val expected = formatRoutineWeight(value)
            if (text != expected) text = expected
        }
    }

    OutlinedTextField(
        value = text,
        onValueChange = { raw ->
            val sanitized = UnitConverter.sanitizeDecimalInput(raw, maxLength = 6)
            text = sanitized
            onChange(sanitized.toDoubleOrNull())
        },
        label = { Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        textStyle = NumericSmallStyle,
        shape = KinetiqSquircleSmall,
        modifier = modifier.onFocusChanged { isFocused = it.isFocused }
    )
}
