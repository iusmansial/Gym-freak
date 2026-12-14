package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ads.KinetiqAdManager
import com.example.data.local.BodyProgressEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.model.MuscleGroup
import com.example.data.model.MuscleRecoveryStatus
import com.example.data.model.UnitConverter
import com.example.data.model.UnitSystem
import com.example.data.repository.FitnessRepository
import com.example.ui.components.ChartPoint
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InteractiveMuscleMapCard
import com.example.ui.components.KinetiqCard
import com.example.ui.components.KinetiqHeroCard
import com.example.ui.components.KinetiqSquircleLarge
import com.example.ui.components.KinetiqSquircleMedium
import com.example.ui.components.KinetiqSquircleSmall
import com.example.ui.components.LocalBottomBarClearance
import com.example.ui.components.MuscleCategoryThumbnail
import com.example.ui.components.RoundedBarChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedPillBar
import com.example.ui.components.SmoothLineChart
import com.example.ui.components.pressScaleClickable
import com.example.ui.icons.KinetiqIcons
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.theme.NumericLargeStyle
import com.example.ui.theme.NumericMediumStyle
import com.example.ui.theme.NumericSmallStyle
import com.example.ui.theme.findActivity
import com.example.ui.viewmodel.ExerciseRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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
    onDeleteBodyProgress: (Long) -> Unit,
    muscleVolumeThisWeek: Map<MuscleGroup, Int> = emptyMap(),
    muscleRecoveryMap: Map<MuscleGroup, MuscleRecoveryStatus> = emptyMap(),
    onShowMessage: (String) -> Unit = {},
    todayIso: String = FitnessRepository.todayIso()
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val bottomClearance = LocalBottomBarClearance.current
    val unitSystem = profile.unitEnum()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var timeframeIdx by rememberSaveable { mutableIntStateOf(0) } // 0 = Weekly, 1 = Monthly
    var showLogEntryDialog by rememberSaveable { mutableStateOf(false) }
    var deleteCheckInTarget by remember { mutableStateOf<BodyProgressEntity?>(null) }

    // Hoisted & saveable body check-in state + photo picker so rotation/process-recreation
    // while the system Photo Picker is open never drops the picked photo or typed values.
    var checkInWeight by rememberSaveable { mutableStateOf("") }
    var checkInChest by rememberSaveable { mutableStateOf("") }
    var checkInWaist by rememberSaveable { mutableStateOf("") }
    var checkInArm by rememberSaveable { mutableStateOf("") }
    var checkInLeg by rememberSaveable { mutableStateOf("") }
    var checkInNotes by rememberSaveable { mutableStateOf("") }
    var pickedPhotoUriString by rememberSaveable { mutableStateOf<String?>(null) }

    fun resetCheckInForm() {
        checkInWeight = ""
        checkInChest = ""
        checkInWaist = ""
        checkInArm = ""
        checkInLeg = ""
        checkInNotes = ""
        pickedPhotoUriString = null
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedPhotoUriString = uri.toString()
            showLogEntryDialog = true
        }
    }

    val totalWorkouts = remember(completedSessions) { completedSessions.size }
    val totalSets = remember(completedSessions) { completedSessions.sumOf { it.totalSetsCompleted } }
    val totalVolumeKg = remember(completedSessions) { completedSessions.sumOf { it.totalVolumeKg } }

    val baseCal = remember(todayIso) {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        Calendar.getInstance().apply {
            runCatching { fmt.parse(todayIso) }.getOrNull()?.let { parsed ->
                time = parsed
            }
        }
    }

    val cutoffIso = remember(timeframeIdx, todayIso) {
        val cal = (baseCal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, if (timeframeIdx == 0) -7 else -30)
        }
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    val filteredWeights = remember(bodyProgress, cutoffIso, todayIso, unitSystem) {
        bodyProgress
            .filter { it.weightKg != null && it.dateIso >= cutoffIso && it.dateIso <= todayIso }
            .sortedBy { it.dateIso }
            .mapNotNull { entry ->
                val weightKg = entry.weightKg ?: return@mapNotNull null
                ChartPoint(
                    label = entry.dateIso.takeLast(5),
                    value = UnitConverter.displayWeightValue(weightKg, unitSystem).toFloat()
                )
            }
    }

    val volumeBars = remember(completedSessions, timeframeIdx, unitSystem, todayIso) {
        val fmtIso = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        if (timeframeIdx == 0) {
            val fmtShort = SimpleDateFormat("EEE", Locale.US)
            (6 downTo 0).map { offset ->
                val cal = (baseCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -offset) }
                val iso = fmtIso.format(cal.time)
                val vol = completedSessions.filter { it.dateIso == iso }.sumOf { it.totalVolumeKg }
                ChartPoint(fmtShort.format(cal.time).take(2), UnitConverter.displayWeightValue(vol, unitSystem).toFloat())
            }
        } else {
            (3 downTo 0).map { weekOffset ->
                val startCal = (baseCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -(weekOffset + 1) * 7 + 1) }
                val endCal = (baseCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -weekOffset * 7) }
                val startIso = fmtIso.format(startCal.time)
                val endIso = fmtIso.format(endCal.time)
                val vol = completedSessions
                    .filter { it.dateIso in startIso..endIso }
                    .sumOf { it.totalVolumeKg }
                ChartPoint("W${4 - weekOffset}", UnitConverter.displayWeightValue(vol, unitSystem).toFloat())
            }
        }
    }

    val overviewListState = rememberLazyListState()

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
                    .defaultMinSize(minHeight = 44.dp)
                    .clip(KinetiqSquircleSmall)
                    .pressScaleClickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showLogEntryDialog = true
                    }
                    .testTag("progress_log_body_btn"),
                shape = KinetiqSquircleSmall,
                color = extras.accentContainer,
                border = BorderStroke(0.75.dp, extras.accent.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Add, null, tint = extras.accent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "Check-in",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = extras.accent
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        SegmentedPillBar(
            options = listOf("Overview", "Body & Photos", "Strength"),
            selectedIndex = selectedTab,
            onSelect = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                selectedTab = it
            },
            testTagPrefix = "progress_tab"
        )

        Spacer(modifier = Modifier.height(14.dp))

        when (selectedTab) {
            // TAB 0: OVERVIEW
            0 -> LazyColumn(
                state = overviewListState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp + bottomClearance),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "overview_kpis", contentType = "overview_kpis") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatMiniCard("Workouts", "$totalWorkouts", extras.accent, Modifier.weight(1f))
                        StatMiniCard("Sets Done", "$totalSets", extras.hydration, Modifier.weight(1f))
                        StatMiniCard("Total PRs", "${personalRecords.size}", extras.success, Modifier.weight(1f))
                    }
                }

                item(key = "overview_timeframe", contentType = "overview_timeframe") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PERFORMANCE TRENDS",
                            style = MaterialTheme.typography.labelMedium,
                            letterSpacing = 1.0.sp,
                            color = extras.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = KinetiqSquircleSmall,
                            color = extras.cardSurface,
                            border = BorderStroke(0.5.dp, extras.subtleBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(3.dp),
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                listOf("Weekly", "Monthly").forEachIndexed { idx, label ->
                                    val selected = timeframeIdx == idx
                                    Surface(
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 32.dp)
                                            .clip(KinetiqSquircleSmall)
                                            .pressScaleClickable(scaleDown = 0.96f) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                timeframeIdx = idx
                                            },
                                        shape = KinetiqSquircleSmall,
                                        color = if (selected) extras.accentContainer else Color.Transparent,
                                        border = if (selected) BorderStroke(0.75.dp, extras.accent.copy(alpha = 0.7f)) else null
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) extras.accent else extras.textMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Body Weight Featured Hero Card
                item(key = "body_weight_hero", contentType = "body_weight_hero") {
                    KinetiqHeroCard(
                        modifier = Modifier.fillMaxWidth(),
                        glowColor = extras.accent
                    ) {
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
                            TextButton(
                                onClick = { showLogEntryDialog = true },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("+ Weigh-in", color = extras.accent, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        if (filteredWeights.isEmpty()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = KinetiqSquircleSmall,
                                color = extras.cardSurfaceElevated,
                                border = BorderStroke(0.5.dp, extras.subtleBorder)
                            ) {
                                Text(
                                    text = "Log your first weigh-in to start visualizing your body weight trend.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extras.textMuted,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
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
                item(key = "volume_chart", contentType = "volume_chart") {
                    KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (timeframeIdx == 0) "7-Day Training Volume" else "4-Week Training Volume",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Lifetime Volume: ${UnitConverter.formatWeight(totalVolumeKg, unitSystem)}",
                            style = NumericSmallStyle,
                            color = extras.textMuted
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        if (completedSessions.isEmpty()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = KinetiqSquircleSmall,
                                color = extras.cardSurfaceElevated,
                                border = BorderStroke(0.5.dp, extras.subtleBorder)
                            ) {
                                Text(
                                    text = "Complete workouts in the Live Tracker to chart your training volume.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extras.textMuted,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        } else {
                            RoundedBarChart(
                                bars = volumeBars,
                                barColor = extras.success,
                                height = 130.dp
                            )
                        }
                    }
                }

                // Interactive Front/Back Anatomical Muscle Map (Volume & Recovery)
                item(key = "interactive_muscle_map", contentType = "interactive_muscle_map") {
                    InteractiveMuscleMapCard(
                        muscleRecoveryMap = muscleRecoveryMap,
                        personalRecords = personalRecords,
                        unitSystem = unitSystem
                    )
                }

                // Weekly Muscle Balance Card
                item(key = "muscle_balance_card", contentType = "muscle_balance_card") {
                    WeeklyMuscleBalanceCard(muscleVolumeThisWeek = muscleVolumeThisWeek)
                }
            }

            // TAB 1: BODY MEASUREMENTS & LOCAL PHOTOS
            1 -> {
                val latest = remember(bodyProgress) { bodyProgress.firstOrNull() }
                val photos by produceState(initialValue = emptyList<BodyProgressEntity>(), key1 = bodyProgress) {
                    value = withContext(Dispatchers.IO) {
                        bodyProgress.filter { entry ->
                            val path = entry.photoPath
                            !path.isNullOrBlank() && runCatching { File(path).exists() }.getOrDefault(false)
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp + bottomClearance),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "measurements_card", contentType = "measurements_card") {
                        KinetiqHeroCard(
                            modifier = Modifier.fillMaxWidth(),
                            glowColor = extras.hydration
                        ) {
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
                    item(key = "photos_header", contentType = "section_header") {
                        SectionHeader(
                            title = "Progress Photos",
                            subtitle = stringResource(R.string.privacy_photos_note)
                        )
                    }

                    if (photos.isEmpty()) {
                        item(key = "photos_empty", contentType = "empty_state") {
                            EmptyStateCard(
                                icon = KinetiqIcons.Progress,
                                title = "Private Local Photo Timeline",
                                subtitle = "Attach an optional progress photo during a body check-in. Photos stay strictly on this device.",
                                actionLabel = "Add Check-in & Photo",
                                onAction = { showLogEntryDialog = true }
                            )
                        }
                    } else {
                        item(key = "photos_strip", contentType = "photos_strip") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                photos.forEach { entry ->
                                    val photoPath = entry.photoPath ?: return@forEach
                                    Surface(
                                        modifier = Modifier.width(140.dp),
                                        shape = KinetiqSquircleMedium,
                                        color = extras.cardSurface,
                                        border = BorderStroke(0.5.dp, extras.subtleBorder)
                                    ) {
                                        Column {
                                            AsyncImage(
                                                model = File(photoPath),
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
                    if (bodyProgress.isEmpty()) {
                        item(key = "checkins_empty", contentType = "empty_state") {
                            EmptyStateCard(
                                icon = KinetiqIcons.Weight,
                                title = "No Check-ins Logged",
                                subtitle = "Record body weight and tape measurements to track body composition changes.",
                                actionLabel = "Log First Check-in",
                                onAction = { showLogEntryDialog = true }
                            )
                        }
                    } else {
                        item(key = "checkins_header", contentType = "section_header") {
                            SectionHeader(title = "Check-in History")
                        }
                        items(
                            items = bodyProgress,
                            key = { it.id },
                            contentType = { "checkin_row" }
                        ) { entry ->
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
                                    IconButton(
                                        onClick = { deleteCheckInTarget = entry },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.DeleteOutline, "Delete entry", tint = extras.textMuted)
                                    }
                                }
                                val parts = buildList {
                                    entry.chestCm?.let { add("Chest ${UnitConverter.formatLength(it, unitSystem)}") }
                                    entry.waistCm?.let { add("Waist ${UnitConverter.formatLength(it, unitSystem)}") }
                                    entry.armCm?.let { add("Arm ${UnitConverter.formatLength(it, unitSystem)}") }
                                    entry.legCm?.let { add("Leg ${UnitConverter.formatLength(it, unitSystem)}") }
                                }
                                if (parts.isNotEmpty()) {
                                    Text(parts.joinToString(" • "), style = MaterialTheme.typography.bodySmall, color = extras.textMuted)
                                }
                                if (entry.notes.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(entry.notes, style = MaterialTheme.typography.bodySmall, color = extras.textMuted)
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
                val selectedRecord = remember(personalRecords, selectedPrId) {
                    personalRecords.firstOrNull { it.exerciseId == selectedPrId } ?: personalRecords.firstOrNull()
                }

                if (personalRecords.isEmpty()) {
                    EmptyStateCard(
                        icon = KinetiqIcons.Weight,
                        title = "No Personal Records Yet",
                        subtitle = "Complete sets in your Live Workouts to automatically track estimated 1RM and strength progression."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp + bottomClearance),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (selectedRecord != null) {
                            item(key = "strength_hero", contentType = "strength_hero") {
                                KinetiqHeroCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    glowColor = extras.accent
                                ) {
                                    Text("STRENGTH PROGRESSION", style = MaterialTheme.typography.labelMedium, color = extras.accent)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        personalRecords.take(8).forEach { rec ->
                                            FilterChip(
                                                selected = rec.exerciseId == selectedRecord.exerciseId,
                                                onClick = {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    selectedPrId = rec.exerciseId
                                                },
                                                label = { Text(rec.exerciseName) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = extras.accentContainer,
                                                    selectedLabelColor = extras.accent
                                                )
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    val chartPts = remember(selectedRecord, unitSystem) {
                                        selectedRecord.historyPoints.map { (date, valKg) ->
                                            val displayVal = if (selectedRecord.bestWeightKg > 0.0) {
                                                UnitConverter.displayWeightValue(valKg, unitSystem).toFloat()
                                            } else {
                                                valKg.toFloat()
                                            }
                                            ChartPoint(date.takeLast(5), displayVal)
                                        }
                                    }
                                    SmoothLineChart(
                                        points = chartPts,
                                        lineColor = extras.accent,
                                        unitSuffix = if (selectedRecord.bestWeightKg > 0.0) " ${unitSystem.weightUnit}" else " reps"
                                    )
                                }
                            }
                        }

                        item(key = "pr_header", contentType = "section_header") {
                            SectionHeader(title = "Personal Records", subtitle = "Best recorded performance per lift")
                        }

                        items(
                            items = personalRecords,
                            key = { it.exerciseId },
                            contentType = { "pr_row" }
                        ) { rec ->
                            val mg = runCatching { MuscleGroup.valueOf(rec.muscleGroup) }.getOrDefault(MuscleGroup.FULL_BODY)
                            val isSelected = selectedRecord?.exerciseId == rec.exerciseId
                            KinetiqCard(
                                modifier = Modifier.fillMaxWidth(),
                                borderColor = if (isSelected) extras.accent.copy(alpha = 0.5f) else null,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedPrId = rec.exerciseId
                                }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        MuscleCategoryThumbnail(
                                            muscleGroup = mg,
                                            size = 42.dp,
                                            cornerRadius = 12.dp,
                                            isCompleted = isSelected
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(rec.exerciseName, style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                "${rec.totalCompletedSets} sets • ${rec.bestDateIso}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = extras.textMuted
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
                                                color = extras.success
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
            todayIso = todayIso,
            weight = checkInWeight,
            onWeightChange = { checkInWeight = it },
            chest = checkInChest,
            onChestChange = { checkInChest = it },
            waist = checkInWaist,
            onWaistChange = { checkInWaist = it },
            arm = checkInArm,
            onArmChange = { checkInArm = it },
            leg = checkInLeg,
            onLegChange = { checkInLeg = it },
            notes = checkInNotes,
            onNotesChange = { checkInNotes = it },
            pickedPhotoUri = pickedPhotoUriString?.let { runCatching { Uri.parse(it) }.getOrNull() },
            onLaunchPhotoPicker = {
                KinetiqAdManager.suppressNextAppOpen()
                runCatching {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }.onFailure {
                    onShowMessage("No photo picker available on this device")
                }
            },
            onSave = { entity, uri ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onAddBodyProgress(entity, uri)
                resetCheckInForm()
                showLogEntryDialog = false
                activity?.let { KinetiqAdManager.showTransitionInterstitialIfReady(it) }
            },
            onDismiss = {
                resetCheckInForm()
                showLogEntryDialog = false
            }
        )
    }

    deleteCheckInTarget?.let { target ->
        ConfirmActionDialog(
            title = "Delete Check-in?",
            message = "Remove body check-in from ${target.dateIso}${if (!target.photoPath.isNullOrBlank()) " and its local photo" else ""}?",
            confirmLabel = "Delete",
            isDestructive = true,
            onConfirm = {
                onDeleteBodyProgress(target.id)
                deleteCheckInTarget = null
            },
            onDismiss = { deleteCheckInTarget = null }
        )
    }
}

@Composable
private fun WeeklyMuscleBalanceCard(
    muscleVolumeThisWeek: Map<MuscleGroup, Int>
) {
    val extras = KinetiqThemeExtras.colors
    val groupedRows = remember(muscleVolumeThisWeek) {
        val chest = muscleVolumeThisWeek[MuscleGroup.CHEST] ?: 0
        val back = muscleVolumeThisWeek[MuscleGroup.BACK] ?: 0
        val legs = (muscleVolumeThisWeek[MuscleGroup.QUADRICEPS] ?: 0) +
            (muscleVolumeThisWeek[MuscleGroup.HAMSTRINGS] ?: 0) +
            (muscleVolumeThisWeek[MuscleGroup.GLUTES] ?: 0) +
            (muscleVolumeThisWeek[MuscleGroup.CALVES] ?: 0)
        val shoulders = muscleVolumeThisWeek[MuscleGroup.SHOULDERS] ?: 0
        val arms = (muscleVolumeThisWeek[MuscleGroup.BICEPS] ?: 0) +
            (muscleVolumeThisWeek[MuscleGroup.TRICEPS] ?: 0) +
            (muscleVolumeThisWeek[MuscleGroup.FOREARMS] ?: 0)
        val core = muscleVolumeThisWeek[MuscleGroup.CORE] ?: 0
        val cardio = muscleVolumeThisWeek[MuscleGroup.CARDIO] ?: 0
        listOf(
            "Chest" to chest,
            "Back" to back,
            "Legs" to legs,
            "Shoulders" to shoulders,
            "Arms" to arms,
            "Core" to core,
            "Cardio" to cardio
        )
    }
    val totalSets = remember(groupedRows) { groupedRows.sumOf { it.second } }
    val scaleMax = remember(groupedRows) { maxOf(10, groupedRows.maxOfOrNull { it.second } ?: 0) }
    val zeroGroups = remember(groupedRows) { groupedRows.filter { it.second == 0 }.map { it.first } }

    KinetiqCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "WEEKLY MUSCLE BALANCE",
                    style = MaterialTheme.typography.labelMedium,
                    letterSpacing = 1.0.sp,
                    color = extras.accent,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Working sets completed (last 7 days)",
                    style = MaterialTheme.typography.bodySmall,
                    color = extras.textMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = KinetiqSquircleSmall,
                color = extras.cardSurfaceElevated,
                border = BorderStroke(0.5.dp, extras.subtleBorder)
            ) {
                Text(
                    text = "$totalSets sets",
                    style = NumericSmallStyle,
                    color = extras.accent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            groupedRows.forEach { (groupName, sets) ->
                val targetRatio = (sets.toFloat() / scaleMax.toFloat()).coerceIn(0f, 1f)
                val animatedRatio by animateFloatAsState(
                    targetValue = targetRatio,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "muscle_bar_$groupName"
                )
                val barColor = when {
                    sets >= 8 -> extras.success
                    sets > 0 -> extras.accent
                    else -> extras.textTertiary
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = groupName,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (sets > 0) MaterialTheme.colorScheme.onSurface else extras.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (sets == 0) "0 sets • Needs focus" else "$sets sets",
                            style = NumericSmallStyle,
                            color = if (sets == 0) extras.textMuted else barColor,
                            maxLines = 1
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(extras.cardSurfaceElevated)
                    ) {
                        if (animatedRatio > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animatedRatio)
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(barColor.copy(alpha = 0.72f), barColor)
                                        )
                                    )
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = KinetiqSquircleSmall,
            color = extras.cardSurfaceElevated,
            border = BorderStroke(0.5.dp, extras.subtleBorder)
        ) {
            val tipText = when {
                totalSets == 0 -> "Complete workouts this week to track muscle balance and spot undertrained groups."
                zeroGroups.isEmpty() -> "Balanced week — every major movement pattern has recorded working sets."
                else -> "Balance tip: Add sets for ${zeroGroups.take(3).joinToString(", ")}${if (zeroGroups.size > 3) "..." else ""} to round out your week."
            }
            Text(
                text = tipText,
                style = MaterialTheme.typography.bodySmall,
                color = extras.textMuted,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Composable
private fun StatMiniCard(label: String, value: String, accentColor: Color, modifier: Modifier = Modifier) {
    val extras = KinetiqThemeExtras.colors
    val borderBrush = Brush.verticalGradient(listOf(extras.cardRimTop, extras.cardRimBottom))
    Surface(
        modifier = modifier,
        shape = KinetiqSquircleMedium,
        color = extras.cardSurface,
        border = BorderStroke(0.75.dp, borderBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = if (extras.isDark) 0.08f else 0.06f),
                            Color.Transparent
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 13.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(22.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = NumericLargeStyle,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = extras.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MeasurementTile(label: String, value: String, modifier: Modifier = Modifier) {
    val extras = KinetiqThemeExtras.colors
    Surface(
        modifier = modifier,
        shape = KinetiqSquircleMedium,
        color = extras.cardSurfaceElevated,
        border = BorderStroke(0.5.dp, extras.subtleBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = extras.textMuted)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, style = NumericMediumStyle, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun LogBodyCheckInDialog(
    unitSystem: UnitSystem,
    todayIso: String,
    weight: String,
    onWeightChange: (String) -> Unit,
    chest: String,
    onChestChange: (String) -> Unit,
    waist: String,
    onWaistChange: (String) -> Unit,
    arm: String,
    onArmChange: (String) -> Unit,
    leg: String,
    onLegChange: (String) -> Unit,
    notes: String,
    onNotesChange: (String) -> Unit,
    pickedPhotoUri: Uri?,
    onLaunchPhotoPicker: () -> Unit,
    onSave: (BodyProgressEntity, Uri?) -> Unit,
    onDismiss: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val parsedWeightKg = weight.toDoubleOrNull()?.takeIf { it > 0.0 }?.let { UnitConverter.toKg(it, unitSystem) }
    val parsedChestCm = chest.toDoubleOrNull()?.takeIf { it > 0.0 }?.let { UnitConverter.toCm(it, unitSystem) }
    val parsedWaistCm = waist.toDoubleOrNull()?.takeIf { it > 0.0 }?.let { UnitConverter.toCm(it, unitSystem) }
    val parsedArmCm = arm.toDoubleOrNull()?.takeIf { it > 0.0 }?.let { UnitConverter.toCm(it, unitSystem) }
    val parsedLegCm = leg.toDoubleOrNull()?.takeIf { it > 0.0 }?.let { UnitConverter.toCm(it, unitSystem) }
    val canSave = parsedWeightKg != null || parsedChestCm != null || parsedWaistCm != null ||
        parsedArmCm != null || parsedLegCm != null || pickedPhotoUri != null

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = extras.cardSurfaceElevated,
        shape = KinetiqSquircleLarge,
        title = { Text("Body Progress Check-in", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = weight,
                    onValueChange = { onWeightChange(UnitConverter.sanitizeDecimalInput(it, maxLength = 6)) },
                    label = { Text("Weight (${unitSystem.weightUnit})") },
                    textStyle = NumericSmallStyle,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = KinetiqSquircleSmall,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = chest,
                        onValueChange = { onChestChange(UnitConverter.sanitizeDecimalInput(it, maxLength = 6)) },
                        label = { Text("Chest (${unitSystem.lengthUnit})") },
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = waist,
                        onValueChange = { onWaistChange(UnitConverter.sanitizeDecimalInput(it, maxLength = 6)) },
                        label = { Text("Waist (${unitSystem.lengthUnit})") },
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = arm,
                        onValueChange = { onArmChange(UnitConverter.sanitizeDecimalInput(it, maxLength = 6)) },
                        label = { Text("Arm (${unitSystem.lengthUnit})") },
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = leg,
                        onValueChange = { onLegChange(UnitConverter.sanitizeDecimalInput(it, maxLength = 6)) },
                        label = { Text("Leg (${unitSystem.lengthUnit})") },
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = onNotesChange,
                    label = { Text("Notes (optional)") },
                    singleLine = true,
                    shape = KinetiqSquircleSmall,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = onLaunchPhotoPicker,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = KinetiqSquircleSmall,
                    border = BorderStroke(0.5.dp, extras.subtleBorder)
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (pickedPhotoUri != null) "Photo Attached (Tap to Change)" else "Attach Local Progress Photo")
                }
                Text(
                    text = stringResource(R.string.privacy_photos_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = extras.textMuted
                )
            }
        },
        confirmButton = {
            Button(
                enabled = canSave,
                onClick = {
                    if (canSave) {
                        onSave(
                            BodyProgressEntity(
                                dateIso = todayIso,
                                weightKg = parsedWeightKg,
                                chestCm = parsedChestCm,
                                waistCm = parsedWaistCm,
                                armCm = parsedArmCm,
                                legCm = parsedLegCm,
                                notes = notes.trim()
                            ),
                            pickedPhotoUri
                        )
                    }
                },
                shape = KinetiqSquircleSmall,
                colors = ButtonDefaults.buttonColors(containerColor = extras.accent, contentColor = extras.onAccent)
            ) { Text("Save Check-in", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
