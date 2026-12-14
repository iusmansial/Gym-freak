package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.data.local.ExerciseEntity
import com.example.data.model.Equipment
import com.example.data.model.MuscleGroup
import com.example.ui.icons.KinetiqIcons
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.theme.NumericSmallStyle

/**
 * Coarse muscle-group filter tabs used across the Exercise Picker and Library.
 */
enum class ExercisePickerMuscleFilter(val label: String) {
    ALL("All"),
    CHEST("Chest"),
    BACK("Back"),
    LEGS("Legs"),
    SHOULDERS("Shoulders"),
    ARMS("Arms"),
    CORE("Core"),
    CARDIO("Cardio");

    fun matches(group: MuscleGroup): Boolean = when (this) {
        ALL -> true
        CHEST -> group == MuscleGroup.CHEST
        BACK -> group == MuscleGroup.BACK
        LEGS -> group == MuscleGroup.QUADRICEPS ||
            group == MuscleGroup.HAMSTRINGS ||
            group == MuscleGroup.GLUTES ||
            group == MuscleGroup.CALVES
        SHOULDERS -> group == MuscleGroup.SHOULDERS
        ARMS -> group == MuscleGroup.BICEPS ||
            group == MuscleGroup.TRICEPS ||
            group == MuscleGroup.FOREARMS
        CORE -> group == MuscleGroup.CORE
        CARDIO -> group == MuscleGroup.CARDIO
    }
}

/**
 * Filters and sorts exercises with recently used / frequent items prioritized first,
 * followed by favorites and alphabetical order.
 */
fun filterAndSortExercises(
    exercises: List<ExerciseEntity>,
    query: String,
    muscleFilter: ExercisePickerMuscleFilter,
    equipmentFilter: Equipment?,
    favoritesOnly: Boolean = false
): List<ExerciseEntity> {
    return exercises.filter { ex ->
        val matchesQuery = query.isBlank() ||
            ex.name.contains(query, ignoreCase = true) ||
            ex.muscleEnum().label.contains(query, ignoreCase = true) ||
            ex.equipmentEnum().label.contains(query, ignoreCase = true)
        val matchesMuscle = muscleFilter.matches(ex.muscleEnum())
        val matchesEquipment = equipmentFilter == null || ex.equipmentEnum() == equipmentFilter
        val matchesFav = !favoritesOnly || ex.isFavorite
        matchesQuery && matchesMuscle && matchesEquipment && matchesFav
    }.sortedWith(
        compareByDescending<ExerciseEntity> { it.usageCount > 0 || it.lastUsedAtMillis > 0L }
            .thenByDescending { it.lastUsedAtMillis }
            .thenByDescending { it.usageCount }
            .thenByDescending { it.isFavorite }
            .thenBy { it.name.lowercase() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExercisePickerSheet(
    title: String = "Add Exercises",
    exercises: List<ExerciseEntity>,
    allowMultiSelect: Boolean = true,
    onAddSingle: (ExerciseEntity) -> Unit,
    onAddMultiple: (List<ExerciseEntity>) -> Unit = { list -> list.forEach(onAddSingle) },
    onCreateCustomExercise: ((ExerciseEntity, (ExerciseEntity) -> Unit) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var query by remember { mutableStateOf("") }
    var selectedMuscle by remember { mutableStateOf(ExercisePickerMuscleFilter.ALL) }
    var selectedEquipment by remember { mutableStateOf<Equipment?>(null) }
    var showEquipmentRow by remember { mutableStateOf(false) }
    var showCustomSheet by remember { mutableStateOf(false) }
    var previewExercise by remember { mutableStateOf<ExerciseEntity?>(null) }
    val selectedIds = remember { mutableStateListOf<Long>() }
    val pendingCreatedById = remember { mutableStateMapOf<Long, ExerciseEntity>() }

    val filtered = remember(exercises, query, selectedMuscle, selectedEquipment) {
        filterAndSortExercises(
            exercises = exercises,
            query = query,
            muscleFilter = selectedMuscle,
            equipmentFilter = selectedEquipment
        )
    }

    val selectedExercises = remember(exercises, selectedIds.toList(), pendingCreatedById.size) {
        val byId = buildMap {
            putAll(pendingCreatedById)
            exercises.forEach { put(it.id, it) }
        }
        selectedIds.mapNotNull { byId[it] }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extras.cardSurface,
        dragHandle = null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .heightIn(max = 660.dp)
                .navigationBarsPadding()
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (allowMultiSelect) {
                                "Tap + for 1-tap add, or select multiple"
                            } else {
                                "Tap an exercise to swap"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onCreateCustomExercise != null) {
                            Surface(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(KinetiqSquircleSmall)
                                    .pressScaleClickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        showCustomSheet = true
                                    }
                                    .testTag("picker_custom_exercise_btn"),
                                shape = KinetiqSquircleSmall,
                                color = extras.accentContainer,
                                border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = extras.accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Custom",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = extras.accent
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close exercise picker",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Pinned Instant Search + Equipment Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = {
                            Text(
                                text = "Search ${exercises.size} exercises...",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingIcon = if (query.isNotEmpty()) {
                            {
                                IconButton(
                                    onClick = { query = "" },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear search",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        } else null,
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = extras.cardSurfaceElevated,
                            unfocusedContainerColor = extras.cardSurfaceElevated,
                            focusedBorderColor = extras.accent,
                            unfocusedBorderColor = extras.subtleBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("picker_search_input")
                    )

                    val equipActive = selectedEquipment != null || showEquipmentRow
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(KinetiqSquircleSmall)
                            .pressScaleClickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showEquipmentRow = !showEquipmentRow
                            }
                            .testTag("picker_equipment_toggle"),
                        shape = KinetiqSquircleSmall,
                        color = if (equipActive) extras.accentContainer else extras.cardSurfaceElevated,
                        border = BorderStroke(
                            0.5.dp,
                            if (equipActive) extras.accent.copy(alpha = 0.5f) else extras.subtleBorder
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Filter by equipment",
                                tint = if (equipActive) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Single-row horizontal Muscle Group filter chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExercisePickerMuscleFilter.entries.forEach { filter ->
                        val isSelected = selectedMuscle == filter
                        PickerFilterChip(
                            label = filter.label,
                            selected = isSelected,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedMuscle = if (isSelected && filter != ExercisePickerMuscleFilter.ALL) {
                                    ExercisePickerMuscleFilter.ALL
                                } else {
                                    filter
                                }
                            }
                        )
                    }
                }

                // Compact optional Equipment filter row
                AnimatedVisibility(visible = showEquipmentRow || selectedEquipment != null) {
                    val equipmentChoices = remember {
                        listOf(null to "All") + Equipment.entries.map { it to it.label }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(start = 20.dp, end = 20.dp, top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        equipmentChoices.forEach { (eq, label) ->
                            val isSelected = selectedEquipment == eq
                            PickerFilterChip(
                                label = label,
                                selected = isSelected,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedEquipment = if (isSelected && eq != null) null else eq
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Exercise List
                if (filtered.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        EmptyStateCard(
                            icon = KinetiqIcons.FullBody,
                            title = "No matching exercises",
                            subtitle = "Adjust filters or create a custom exercise directly.",
                            actionLabel = if (onCreateCustomExercise != null) "Create Custom Exercise" else null,
                            onAction = if (onCreateCustomExercise != null) {
                                { showCustomSheet = true }
                            } else null
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f, fill = false),
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 4.dp,
                            bottom = if (allowMultiSelect && selectedIds.isNotEmpty()) 96.dp else 24.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = filtered,
                            key = { it.id },
                            contentType = { "exercise_row" }
                        ) { ex ->
                            val isSelected = selectedIds.contains(ex.id)
                            val badgeLabel = when {
                                ex.usageCount >= 3 -> "Frequent"
                                ex.lastUsedAtMillis > 0L || ex.usageCount > 0 -> "Recent"
                                ex.isFavorite -> "Favorite"
                                else -> null
                            }

                            ExercisePickerRow(
                                exercise = ex,
                                isSelected = isSelected,
                                allowMultiSelect = allowMultiSelect,
                                badgeLabel = badgeLabel,
                                onRowClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (allowMultiSelect) {
                                        if (isSelected) selectedIds.remove(ex.id)
                                        else selectedIds.add(ex.id)
                                    } else {
                                        onAddSingle(ex)
                                    }
                                },
                                onQuickAdd = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onAddSingle(ex)
                                },
                                onPreview = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    previewExercise = ex
                                }
                            )
                        }
                    }
                }
            }

            // Floating Multi-Select Action Pill
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = allowMultiSelect && selectedIds.isNotEmpty(),
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onAddMultiple(selectedExercises)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("picker_add_selected_btn"),
                    shape = KinetiqSquircleMedium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extras.accent,
                        contentColor = extras.onAccent
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    val count = selectedExercises.size
                    Text(
                        text = if (count == 1) "Add 1 Exercise" else "Add $count Exercises",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            }
        }
    }

    if (showCustomSheet && onCreateCustomExercise != null) {
        CreateCustomExerciseSheet(
            onCreate = { newEntity ->
                onCreateCustomExercise(newEntity) { created ->
                    showCustomSheet = false
                    if (allowMultiSelect) {
                        pendingCreatedById[created.id] = created
                        if (!selectedIds.contains(created.id)) {
                            selectedIds.add(created.id)
                        }
                    } else {
                        onAddSingle(created)
                    }
                }
            },
            onDismiss = { showCustomSheet = false }
        )
    }

    previewExercise?.let { ex ->
        ExerciseGuideSheet(
            exercise = ex,
            onDismiss = { previewExercise = null }
        )
    }
}

@Composable
private fun PickerFilterChip(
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
private fun ExercisePickerRow(
    exercise: ExerciseEntity,
    isSelected: Boolean,
    allowMultiSelect: Boolean,
    badgeLabel: String?,
    onRowClick: () -> Unit,
    onQuickAdd: () -> Unit,
    onPreview: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(KinetiqSquircleMedium)
            .pressScaleClickable(scaleDown = 0.985f, onClick = onRowClick),
        shape = KinetiqSquircleMedium,
        color = if (isSelected) extras.accentContainer else extras.cardSurfaceElevated,
        border = BorderStroke(
            0.5.dp,
            if (isSelected) extras.accent.copy(alpha = 0.65f) else extras.subtleBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (allowMultiSelect) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) extras.accent else Color.Transparent)
                        .border(
                            width = if (isSelected) 0.dp else 1.5.dp,
                            color = if (isSelected) extras.accent else MaterialTheme.colorScheme.outline,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = extras.onAccent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
            }

            MuscleCategoryThumbnail(
                muscleGroup = exercise.muscleEnum(),
                size = 44.dp,
                cornerRadius = 12.dp,
                isCompleted = isSelected
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (badgeLabel == "Favorite") {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Favorite",
                            tint = extras.accent,
                            modifier = Modifier.size(14.dp)
                        )
                    } else if (badgeLabel != null) {
                        Surface(
                            shape = KinetiqSquircleSmall,
                            color = extras.cardSurface,
                            border = BorderStroke(0.5.dp, extras.subtleBorder)
                        ) {
                            Text(
                                text = badgeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (badgeLabel == "Recent" || badgeLabel == "Frequent") {
                                    extras.accent
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${exercise.muscleEnum().label} • ${exercise.equipmentEnum().label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Text(
                        text = "${exercise.defaultSets}×${exercise.defaultReps}",
                        style = NumericSmallStyle,
                        color = extras.textTertiary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(KinetiqSquircleSmall)
                    .pressScaleClickable(scaleDown = 0.92f, onClick = onPreview)
                    .testTag("picker_preview_${exercise.id}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayCircleOutline,
                    contentDescription = "Preview ${exercise.name} animation",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (allowMultiSelect) {
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(KinetiqSquircleSmall)
                        .background(extras.cardSurface)
                        .border(0.5.dp, extras.subtleBorder, KinetiqSquircleSmall)
                        .pressScaleClickable(scaleDown = 0.92f, onClick = onQuickAdd)
                        .testTag("picker_quick_add_${exercise.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add ${exercise.name}",
                        tint = extras.accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateCustomExerciseSheet(
    onCreate: (ExerciseEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf(false) }
    var selectedMuscle by remember { mutableStateOf(MuscleGroup.CHEST) }
    var selectedEquipment by remember { mutableStateOf(Equipment.DUMBBELL) }
    var setsText by remember { mutableStateOf("3") }
    var repsText by remember { mutableStateOf("10") }
    var restText by remember { mutableStateOf("90") }
    var isBodyweight by remember { mutableStateOf(false) }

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
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Create Custom Exercise",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = false
                },
                label = { Text("Exercise Name") },
                placeholder = { Text("e.g., Incline Cable Fly") },
                isError = nameError,
                supportingText = if (nameError) {
                    { Text("Enter an exercise name") }
                } else null,
                singleLine = true,
                shape = KinetiqSquircleSmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_exercise_name_input")
            )

            Text(
                text = "MUSCLE GROUP",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MuscleGroup.entries.forEach { mg ->
                    PickerFilterChip(
                        label = mg.label,
                        selected = selectedMuscle == mg,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedMuscle = mg
                        }
                    )
                }
            }

            Text(
                text = "EQUIPMENT",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Equipment.entries.forEach { eq ->
                    PickerFilterChip(
                        label = eq.label,
                        selected = selectedEquipment == eq,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedEquipment = eq
                            isBodyweight = (eq == Equipment.BODYWEIGHT)
                        }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = setsText,
                    onValueChange = { setsText = it.filter { c -> c.isDigit() }.take(2) },
                    label = { Text("Sets") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = NumericSmallStyle,
                    shape = KinetiqSquircleSmall,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = repsText,
                    onValueChange = { repsText = it.filter { c -> c.isDigit() }.take(3) },
                    label = { Text("Reps") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = NumericSmallStyle,
                    shape = KinetiqSquircleSmall,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = restText,
                    onValueChange = { restText = it.filter { c -> c.isDigit() }.take(3) },
                    label = { Text("Rest (s)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = NumericSmallStyle,
                    shape = KinetiqSquircleSmall,
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clip(KinetiqSquircleSmall)
                    .clickable { isBodyweight = !isBodyweight },
                shape = KinetiqSquircleSmall,
                color = extras.cardSurfaceElevated,
                border = BorderStroke(0.5.dp, extras.subtleBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Bodyweight movement",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Switch(
                        checked = isBodyweight,
                        onCheckedChange = { isBodyweight = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = extras.onAccent,
                            checkedTrackColor = extras.accent
                        )
                    )
                }
            }

            Button(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isEmpty()) {
                        nameError = true
                        return@Button
                    }
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onCreate(
                        ExerciseEntity(
                            name = trimmed,
                            muscleGroup = selectedMuscle.name,
                            equipment = selectedEquipment.name,
                            instructions = "",
                            defaultSets = setsText.toIntOrNull()?.coerceIn(1, 20) ?: 3,
                            defaultReps = repsText.toIntOrNull()?.coerceIn(1, 200) ?: 10,
                            defaultWeightKg = if (isBodyweight) null else 20.0,
                            defaultRestSeconds = restText.toIntOrNull()?.coerceIn(0, 600) ?: 90,
                            isBodyweight = isBodyweight,
                            isCustom = true,
                            lastUsedAtMillis = System.currentTimeMillis(),
                            usageCount = 1
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("custom_exercise_create_btn"),
                shape = KinetiqSquircleMedium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = extras.accent,
                    contentColor = extras.onAccent
                )
            ) {
                Text(
                    text = "Create & Select",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
