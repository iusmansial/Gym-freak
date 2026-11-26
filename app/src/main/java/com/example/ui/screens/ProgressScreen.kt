package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.BodyProgressEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.model.MuscleGroup
import com.example.data.model.UnitConverter
import com.example.data.model.UnitSystem
import com.example.data.repository.FitnessRepository
import com.example.ui.components.ChartPoint
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.KinetiqCard
import com.example.ui.components.MuscleIconBadge
import com.example.ui.components.RoundedBarChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedPillBar
import com.example.ui.components.SmoothLineChart
import com.example.ui.icons.KinetiqIcons
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.theme.NumericLargeStyle
import com.example.ui.theme.NumericMediumStyle
import com.example.ui.theme.NumericSmallStyle
import com.example.ui.viewmodel.ExerciseRecord
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun ProgressScreen(
    profile: UserProfileEntity,
    completedSessions: List<WorkoutSessionEntity>,
    bodyProgress: List<BodyProgressEntity>,
    personalRecords: List<ExerciseRecord>,
    onAddBodyProgress: (BodyProgressEntity, Uri?) -> Unit,
    onDeleteBodyProgress: (Long) -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val unitSystem = profile.unitEnum()
    var selectedTab by remember { mutableIntStateOf(0) }
    var timeframeIdx by remember { mutableIntStateOf(0) } // 0 = Weekly, 1 = Monthly
    var showLogEntryDialog by remember { mutableStateOf(false) }

    val totalWorkouts = completedSessions.size
    val totalSets = completedSessions.sumOf { it.totalSetsCompleted }
    val totalVolumeKg = completedSessions.sumOf { it.totalVolumeKg }

    val cutoffIso = remember(timeframeIdx) {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, if (timeframeIdx == 0) -7 else -30)
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    val filteredWeights = remember(bodyProgress, cutoffIso, unitSystem) {
        bodyProgress
            .filter { it.weightKg != null && it.dateIso >= cutoffIso }
            .sortedBy { it.dateIso }
            .map {
                ChartPoint(
                    label = it.dateIso.takeLast(5),
                    value = UnitConverter.displayWeightValue(it.weightKg!!, unitSystem).toFloat()
                )
            }
    }

    val volumeBars = remember(completedSessions, timeframeIdx, unitSystem) {
        val fmtIso = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        if (timeframeIdx == 0) {
            val fmtShort = SimpleDateFormat("EEE", Locale.getDefault())
            (6 downTo 0).map { offset ->
                val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
                val iso = fmtIso.format(cal.time)
                val vol = completedSessions.filter { it.dateIso == iso }.sumOf { it.totalVolumeKg }
                ChartPoint(fmtShort.format(cal.time).take(2), UnitConverter.displayWeightValue(vol, unitSystem).toFloat())
            }
        } else {
            // Last 4 weeks
            (3 downTo 0).map { weekOffset ->
                val startCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -(weekOffset + 1) * 7 + 1) }
                val endCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -weekOffset * 7) }
                val startIso = fmtIso.format(startCal.time)
                val endIso = fmtIso.format(endCal.time)
                val vol = completedSessions
                    .filter { it.dateIso in startIso..endIso }
                    .sumOf { it.totalVolumeKg }
                ChartPoint("W${4 - weekOffset}", UnitConverter.displayWeightValue(vol, unitSystem).toFloat())
            }
        }
    }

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
                text = "Progress",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showLogEntryDialog = true }
                    .testTag("progress_log_body_btn"),
                shape = RoundedCornerShape(12.dp),
                color = extras.accentContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Add, null, tint = extras.accent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Check-in", style = MaterialTheme.typography.labelLarge, color = extras.accent)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        SegmentedPillBar(
            options = listOf("Overview", "Body & Photos", "Strength"),
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it },
            testTagPrefix = "progress_tab"
        )

        Spacer(modifier = Modifier.height(14.dp))

        when (selectedTab) {
            // TAB 0: OVERVIEW
            0 -> LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatMiniCard("Workouts", "$totalWorkouts", extras.accent, Modifier.weight(1f))
                        StatMiniCard("Sets Done", "$totalSets", extras.hydration, Modifier.weight(1f))
                        StatMiniCard("Total PRs", "${personalRecords.size}", extras.protein, Modifier.weight(1f))
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = timeframeIdx == 0,
                            onClick = { timeframeIdx = 0 },
                            label = { Text("Weekly") }
                        )
                        FilterChip(
                            selected = timeframeIdx == 1,
                            onClick = { timeframeIdx = 1 },
                            label = { Text("Monthly") }
                        )
                    }
                }

                // Body Weight Chart
                item {
                    KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Body Weight", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Current: ${UnitConverter.formatWeight(profile.currentWeightKg, unitSystem)}",
                                    style = NumericSmallStyle,
                                    color = extras.accent
                                )
                            }
                            TextButton(onClick = { showLogEntryDialog = true }) {
                                Text("+ Weigh-in", color = extras.accent)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        if (filteredWeights.isEmpty()) {
                            Text(
                                text = "Log your first weigh-in to start visualizing your real body weight trend.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            SmoothLineChart(
                                points = filteredWeights,
                                lineColor = extras.accent,
                                unitSuffix = " ${unitSystem.weightUnit}"
                            )
                        }
                    }
                }

                // Training Volume Chart
                item {
                    KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (timeframeIdx == 0) "7-Day Training Volume" else "4-Week Training Volume",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Lifetime Volume: ${UnitConverter.formatWeight(totalVolumeKg, unitSystem)}",
                            style = NumericSmallStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        if (completedSessions.isEmpty()) {
                            Text(
                                text = "Complete workouts in the Live Tracker to chart your training volume.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            RoundedBarChart(
                                bars = volumeBars,
                                barColor = extras.protein,
                                height = 130.dp
                            )
                        }
                    }
                }
            }

            // TAB 1: BODY MEASUREMENTS & LOCAL PHOTOS
            1 -> {
                val latest = bodyProgress.firstOrNull()
                val photos = bodyProgress.filter { !it.photoPath.isNullOrBlank() && File(it.photoPath!!).exists() }

                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Latest Measurements", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MeasurementTile(
                                    label = "Weight",
                                    value = UnitConverter.formatWeight(latest?.weightKg ?: profile.currentWeightKg, unitSystem),
                                    modifier = Modifier.weight(1f)
                                )
                                MeasurementTile(
                                    label = "Height",
                                    value = UnitConverter.formatLength(profile.heightCm, unitSystem),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MeasurementTile(
                                    label = "Chest",
                                    value = latest?.chestCm?.let { UnitConverter.formatLength(it, unitSystem) } ?: "—",
                                    modifier = Modifier.weight(1f)
                                )
                                MeasurementTile(
                                    label = "Waist",
                                    value = latest?.waistCm?.let { UnitConverter.formatLength(it, unitSystem) } ?: "—",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MeasurementTile(
                                    label = "Arm",
                                    value = latest?.armCm?.let { UnitConverter.formatLength(it, unitSystem) } ?: "—",
                                    modifier = Modifier.weight(1f)
                                )
                                MeasurementTile(
                                    label = "Leg",
                                    value = latest?.legCm?.let { UnitConverter.formatLength(it, unitSystem) } ?: "—",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Private On-Device Progress Photos
                    item {
                        SectionHeader(
                            title = "Progress Photos",
                            subtitle = stringResource(R.string.privacy_photos_note)
                        )
                    }

                    if (photos.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = KinetiqIcons.Progress,
                                title = "Private Local Photo Timeline",
                                subtitle = "Attach an optional progress photo during a body check-in. Photos stay strictly on this device.",
                                actionLabel = "Add Check-in & Photo",
                                onAction = { showLogEntryDialog = true }
                            )
                        }
                    } else {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                photos.forEach { entry ->
                                    Surface(
                                        modifier = Modifier.width(140.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        color = extras.cardSurface,
                                        border = BorderStroke(1.dp, extras.subtleBorder)
                                    ) {
                                        Column {
                                            AsyncImage(
                                                model = File(entry.photoPath!!),
                                                contentDescription = "Progress photo ${entry.dateIso}",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .aspectRatio(0.85f)
                                                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                            )
                                            Column(modifier = Modifier.padding(8.dp)) {
                                                Text(entry.dateIso, style = NumericSmallStyle, color = extras.accent)
                                                entry.weightKg?.let {
                                                    Text(UnitConverter.formatWeight(it, unitSystem), style = MaterialTheme.typography.labelSmall)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Check-in History
                    if (bodyProgress.isNotEmpty()) {
                        item {
                            SectionHeader(title = "Check-in History")
                        }
                        items(bodyProgress, key = { it.id }) { entry ->
                            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(entry.dateIso, style = MaterialTheme.typography.labelSmall, color = extras.accent)
                                        val weightTxt = entry.weightKg?.let { UnitConverter.formatWeight(it, unitSystem) } ?: "Measurements logged"
                                        Text(weightTxt, style = MaterialTheme.typography.titleMedium)
                                    }
                                    IconButton(onClick = { onDeleteBodyProgress(entry.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, "Delete entry", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                val parts = buildList {
                                    entry.chestCm?.let { add("Chest ${UnitConverter.formatLength(it, unitSystem)}") }
                                    entry.waistCm?.let { add("Waist ${UnitConverter.formatLength(it, unitSystem)}") }
                                    entry.armCm?.let { add("Arm ${UnitConverter.formatLength(it, unitSystem)}") }
                                    entry.legCm?.let { add("Leg ${UnitConverter.formatLength(it, unitSystem)}") }
                                }
                                if (parts.isNotEmpty()) {
                                    Text(parts.joinToString(" • "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (entry.notes.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(entry.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            // TAB 2: STRENGTH PROGRESSION & PERSONAL RECORDS
            2 -> {
                var selectedPrId by remember(personalRecords) {
                    mutableStateOf(personalRecords.firstOrNull()?.exerciseId)
                }
                val selectedRecord = personalRecords.firstOrNull { it.exerciseId == selectedPrId } ?: personalRecords.firstOrNull()

                if (personalRecords.isEmpty()) {
                    EmptyStateCard(
                        icon = KinetiqIcons.Weight,
                        title = "No Personal Records Yet",
                        subtitle = "Complete sets in your Live Workouts to automatically track estimated 1RM and strength progression."
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (selectedRecord != null) {
                            item {
                                KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                                    Text("STRENGTH PROGRESSION", style = MaterialTheme.typography.labelMedium, color = extras.accent)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        personalRecords.take(8).forEach { rec ->
                                            FilterChip(
                                                selected = rec.exerciseId == selectedRecord.exerciseId,
                                                onClick = { selectedPrId = rec.exerciseId },
                                                label = { Text(rec.exerciseName) }
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    val chartPts = selectedRecord.historyPoints.map { (date, valKg) ->
                                        val displayVal = if (selectedRecord.bestWeightKg > 0.0) {
                                            UnitConverter.displayWeightValue(valKg, unitSystem).toFloat()
                                        } else {
                                            valKg.toFloat()
                                        }
                                        ChartPoint(date.takeLast(5), displayVal)
                                    }
                                    SmoothLineChart(
                                        points = chartPts,
                                        lineColor = extras.accent,
                                        unitSuffix = if (selectedRecord.bestWeightKg > 0.0) " ${unitSystem.weightUnit}" else " reps"
                                    )
                                }
                            }
                        }

                        item {
                            SectionHeader(title = "Personal Records", subtitle = "Best recorded performance per lift")
                        }

                        items(personalRecords, key = { it.exerciseId }) { rec ->
                            val mg = runCatching { MuscleGroup.valueOf(rec.muscleGroup) }.getOrDefault(MuscleGroup.FULL_BODY)
                            KinetiqCard(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { selectedPrId = rec.exerciseId }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        MuscleIconBadge(muscleGroup = mg, size = 38.dp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(rec.exerciseName, style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                "${rec.totalCompletedSets} sets • ${rec.bestDateIso}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        val best = if (rec.bestWeightKg > 0.0) {
                                            "${UnitConverter.formatWeight(rec.bestWeightKg, unitSystem)} × ${rec.bestReps}"
                                        } else {
                                            "${rec.bestReps} reps"
                                        }
                                        Text(best, style = NumericSmallStyle, color = extras.accent)
                                        if (rec.bestWeightKg > 0.0) {
                                            Text(
                                                "Est 1RM ${UnitConverter.formatWeight(rec.estimated1RmKg, unitSystem)}",
                                                style = MaterialTheme.typography.labelSmall,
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
        }
    }

    if (showLogEntryDialog) {
        LogBodyCheckInDialog(
            unitSystem = unitSystem,
            onSave = { entity, uri ->
                onAddBodyProgress(entity, uri)
                showLogEntryDialog = false
            },
            onDismiss = { showLogEntryDialog = false }
        )
    }
}

@Composable
private fun StatMiniCard(label: String, value: String, accentColor: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    KinetiqCard(modifier = modifier) {
        Text(value, style = NumericLargeStyle, color = accentColor)
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MeasurementTile(label: String, value: String, modifier: Modifier = Modifier) {
    val extras = KinetiqThemeExtras.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = extras.cardSurfaceElevated
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, style = NumericMediumStyle, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun LogBodyCheckInDialog(
    unitSystem: UnitSystem,
    onSave: (BodyProgressEntity, Uri?) -> Unit,
    onDismiss: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    var weight by remember { mutableStateOf("") }
    var chest by remember { mutableStateOf("") }
    var waist by remember { mutableStateOf("") }
    var arm by remember { mutableStateOf("") }
    var leg by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var pickedPhotoUri by remember { mutableStateOf<Uri?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pickedPhotoUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Body Progress Check-in") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Weight (${unitSystem.weightUnit})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = chest,
                        onValueChange = { chest = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Chest (${unitSystem.lengthUnit})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = waist,
                        onValueChange = { waist = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Waist (${unitSystem.lengthUnit})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = arm,
                        onValueChange = { arm = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Arm (${unitSystem.lengthUnit})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = leg,
                        onValueChange = { leg = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Leg (${unitSystem.lengthUnit})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (pickedPhotoUri != null) "Photo Attached (Tap to Change)" else "Attach Local Progress Photo")
                }
                Text(
                    text = stringResource(R.string.privacy_photos_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val wKg = weight.toDoubleOrNull()?.let { UnitConverter.toKg(it, unitSystem) }
                    val cCm = chest.toDoubleOrNull()?.let { UnitConverter.toCm(it, unitSystem) }
                    val wstCm = waist.toDoubleOrNull()?.let { UnitConverter.toCm(it, unitSystem) }
                    val aCm = arm.toDoubleOrNull()?.let { UnitConverter.toCm(it, unitSystem) }
                    val lCm = leg.toDoubleOrNull()?.let { UnitConverter.toCm(it, unitSystem) }
                    if (wKg != null || cCm != null || wstCm != null || aCm != null || lCm != null || pickedPhotoUri != null) {
                        onSave(
                            BodyProgressEntity(
                                dateIso = FitnessRepository.todayIso(),
                                weightKg = wKg,
                                chestCm = cCm,
                                waistCm = wstCm,
                                armCm = aCm,
                                legCm = lCm,
                                notes = notes.trim()
                            ),
                            pickedPhotoUri
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = extras.accent, contentColor = extras.onAccent)
            ) { Text("Save Check-in", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
