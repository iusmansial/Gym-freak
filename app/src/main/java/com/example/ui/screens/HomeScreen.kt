package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ExerciseEntity
import com.example.data.local.MealLogEntity
import com.example.data.local.RoutineExerciseEntity
import com.example.data.local.TrainingPlanEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WaterLogEntity
import com.example.data.local.WeeklyScheduleEntity
import com.example.data.local.WorkoutRoutineEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.model.MuscleGroup
import com.example.data.model.UnitConverter
import com.example.data.model.UnitSystem
import com.example.data.repository.FitnessRepository
import com.example.ui.components.ExerciseGuideSheet
import com.example.ui.components.KinetiqCard
import com.example.ui.components.KinetiqHeroCard
import com.example.ui.components.KinetiqSquircleLarge
import com.example.ui.components.KinetiqSquircleMedium
import com.example.ui.components.KinetiqSquircleSmall
import com.example.ui.components.LocalBottomBarClearance
import com.example.ui.components.MacroProgressBar
import com.example.ui.components.MuscleCategoryThumbnail
import com.example.ui.components.SectionHeader
import com.example.ui.components.TripleActivityRings
import com.example.ui.components.pressScaleClickable
import com.example.ui.icons.KinetiqIcons
import com.example.ads.KinetiqNativeAdCard
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.theme.NumericLargeStyle
import com.example.ui.theme.NumericSmallStyle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.StateFlow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private data class WeekStripDay(
    val dow: Int,
    val iso: String,
    val dayOfMonth: String
)

@Composable
fun HomeScreen(
    profile: UserProfileEntity,
    plans: List<TrainingPlanEntity>,
    routines: List<WorkoutRoutineEntity>,
    routineExercises: List<RoutineExerciseEntity>,
    exercises: List<ExerciseEntity>,
    schedules: List<WeeklyScheduleEntity>,
    activeSession: WorkoutSessionEntity?,
    activeElapsedSeconds: Long,
    completedSessions: List<WorkoutSessionEntity>,
    mealLogs: List<MealLogEntity>,
    waterLogs: List<WaterLogEntity>,
    onStartRoutine: (Long) -> Unit,
    onResumeActiveSession: () -> Unit,
    onQuickStartWorkout: () -> Unit,
    onLogWater: (Int) -> Unit,
    onNavigateToWorkouts: () -> Unit,
    onNavigateToNutrition: () -> Unit,
    onNavigateToProgress: () -> Unit,
    currentStreakDays: Int = 0,
    elapsedFlow: StateFlow<Long>? = null,
    muscleVolumeThisWeek: Map<MuscleGroup, Int> = emptyMap(),
    lastCompletedSession: WorkoutSessionEntity? = null,
    onRepeatLastWorkout: (Long) -> Unit = {},
    todayIso: String = FitnessRepository.todayIso()
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    val unitSystem = profile.unitEnum()
    val todayDow = remember(todayIso) { FitnessRepository.todayDayOfWeekMon1() }

    var selectedDow by remember(todayIso) { mutableIntStateOf(todayDow) }
    var previewExercise by remember { mutableStateOf<ExerciseEntity?>(null) }

    val greeting = remember(todayIso) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }
    val formattedDate = remember(todayIso) {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())
    }

    val activePlan = remember(plans) { plans.firstOrNull { it.isActive } ?: plans.firstOrNull() }
    val planSchedules = remember(schedules, activePlan) {
        schedules.filter { it.planId == activePlan?.id }
    }
    val selectedSchedule = remember(planSchedules, selectedDow) {
        planSchedules.firstOrNull { it.dayOfWeek == selectedDow }
    }
    val selectedRoutine = remember(selectedSchedule, routines) {
        selectedSchedule?.routineId?.let { rid -> routines.firstOrNull { it.id == rid } }
    }
    val exerciseMap = remember(exercises) { exercises.associateBy { it.id } }
    val selectedRoutineItems = remember(selectedRoutine, routineExercises) {
        if (selectedRoutine == null) emptyList()
        else routineExercises.filter { it.routineId == selectedRoutine.id }.sortedBy { it.orderIndex }
    }

    val completedToday = remember(completedSessions, todayIso) {
        completedSessions.any { it.dateIso == todayIso }
    }

    // Daily nutrition totals
    val todayMeals = remember(mealLogs, todayIso) { mealLogs.filter { it.dateIso == todayIso } }
    val todayCalories = remember(todayMeals) { todayMeals.sumOf { it.calories } }
    val todayProtein = remember(todayMeals) { todayMeals.sumOf { it.proteinG } }
    val todayCarbs = remember(todayMeals) { todayMeals.sumOf { it.carbsG } }
    val todayFat = remember(todayMeals) { todayMeals.sumOf { it.fatG } }

    // Hydration totals
    val todayWaterMl = remember(waterLogs, todayIso) {
        waterLogs.filter { it.dateIso == todayIso }.sumOf { it.amountMl }
    }

    // Weekly consistency (Mon..Sun of current week)
    val weekDays = remember(todayIso) {
        val cal = Calendar.getInstance()
        val currentDow = FitnessRepository.todayDayOfWeekMon1()
        cal.add(Calendar.DAY_OF_YEAR, -(currentDow - 1))
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayFmt = SimpleDateFormat("d", Locale.US)
        (1..7).map { dow ->
            val iso = fmt.format(cal.time)
            val dom = dayFmt.format(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, 1)
            WeekStripDay(dow = dow, iso = iso, dayOfMonth = dom)
        }
    }
    val completedDateSet = remember(completedSessions) { completedSessions.map { it.dateIso }.toSet() }
    val scheduledWorkoutsThisWeek = remember(planSchedules) {
        planSchedules.count { it.routineId != null }.coerceAtLeast(1)
    }
    val completedThisWeekCount = remember(weekDays, completedDateSet) {
        weekDays.count { completedDateSet.contains(it.iso) }
    }

    val calProgress = if (profile.dailyCalorieTarget > 0) todayCalories.toFloat() / profile.dailyCalorieTarget else 0f
    val waterProgress = if (profile.waterTargetMl > 0) todayWaterMl.toFloat() / profile.waterTargetMl else 0f
    val weekProgress = completedThisWeekCount.toFloat() / scheduledWorkoutsThisWeek.toFloat()

    val bottomClearance = LocalBottomBarClearance.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 16.dp,
            bottom = 16.dp + bottomClearance
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Editorial Header + Streak Badge
        item(contentType = "home_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TODAY  •  ${formattedDate.uppercase()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = extras.accent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$greeting, ${profile.name}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentStreakDays > 0) {
                        Surface(
                            shape = CircleShape,
                            color = extras.accentContainer,
                            border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = KinetiqIcons.Calories,
                                    contentDescription = "Streak",
                                    tint = extras.accent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${currentStreakDays}d",
                                    style = NumericSmallStyle,
                                    color = extras.accent
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. 7-Day Horizontal Week Strip
        item(contentType = "home_week_strip") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = KinetiqSquircleLarge,
                color = extras.cardSurface,
                border = BorderStroke(0.5.dp, extras.subtleBorder)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "WEEKLY CADENCE",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$completedThisWeekCount / $scheduledWorkoutsThisWeek completed",
                            style = NumericSmallStyle,
                            color = if (completedThisWeekCount >= scheduledWorkoutsThisWeek) extras.success else extras.accent
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        weekDays.forEach { day ->
                            val isDone = completedDateSet.contains(day.iso)
                            val isToday = day.dow == todayDow
                            val isSelected = day.dow == selectedDow
                            val isRest = planSchedules.firstOrNull { it.dayOfWeek == day.dow }?.routineId == null

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 58.dp)
                                    .clip(KinetiqSquircleSmall)
                                    .background(
                                        if (isSelected) extras.cardSurfaceElevated else Color.Transparent
                                    )
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(0.5.dp, extras.subtleBorder, KinetiqSquircleSmall)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .pressScaleClickable(scaleDown = 0.94f) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedDow = day.dow
                                    }
                                    .padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = FitnessRepository.dayNameShort(day.dow).take(1),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isToday) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isDone -> extras.success
                                                isToday -> extras.accentContainer
                                                else -> extras.cardSurfaceElevated
                                            }
                                        )
                                        .then(
                                            if (isToday && !isDone) {
                                                Modifier.border(1.5.dp, extras.accent, CircleShape)
                                            } else {
                                                Modifier.border(0.5.dp, extras.subtleBorder, CircleShape)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    when {
                                        isDone -> Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Workout done",
                                            tint = Color.Black,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        isRest -> Text(
                                            text = "R",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        else -> Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(if (isToday) extras.accent else extras.textTertiary)
                                        )
                                    }
                                }
                                Text(
                                    text = day.dayOfMonth,
                                    style = NumericSmallStyle,
                                    color = if (isToday) extras.accent else extras.textTertiary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Active Session Banner (if ongoing)
        if (activeSession != null) {
            item(contentType = "home_active_banner") {
                ActiveSessionBanner(
                    routineName = activeSession.routineName,
                    elapsedFlow = elapsedFlow,
                    fallbackElapsedSeconds = activeElapsedSeconds,
                    onResume = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onResumeActiveSession()
                    }
                )
            }
        }

        // 4. Hero Card: Today's (or Selected Day's) Workout — KinetiqHeroCard with subtle ambient corner glow
        item(contentType = "home_hero_card") {
            val isViewingToday = selectedDow == todayDow
            KinetiqHeroCard(
                modifier = Modifier.fillMaxWidth(),
                glowColor = extras.accent
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isViewingToday) {
                                "TODAY'S WORKOUT"
                            } else {
                                "${FitnessRepository.dayNameFull(selectedDow).uppercase()}'S SESSION"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.accent,
                            maxLines = 1
                        )
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            if (!isViewingToday) {
                                Surface(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .pressScaleClickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            selectedDow = todayDow
                                        },
                                    shape = CircleShape,
                                    color = extras.cardSurfaceElevated,
                                    border = BorderStroke(0.5.dp, extras.subtleBorder)
                                ) {
                                    Text(
                                        text = "Today",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = extras.accent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            } else if (completedToday) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = extras.successContainer,
                                    border = BorderStroke(0.5.dp, extras.success.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = KinetiqIcons.WorkoutComplete,
                                            contentDescription = "Completed",
                                            tint = extras.success,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Completed",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = extras.success
                                        )
                                    }
                                }
                            } else if (activePlan != null) {
                                Text(
                                    text = activePlan.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (selectedRoutine != null) {
                        Text(
                            text = selectedRoutine.name,
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (selectedRoutine.focusTag.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = selectedRoutine.focusTag,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        val totalWorkingSets = remember(selectedRoutineItems) {
                            selectedRoutineItems.sumOf { it.targetSets }
                        }
                        val estimatedMinutes = remember(selectedRoutineItems) {
                            val secs = selectedRoutineItems.sumOf { it.targetSets * (45 + it.restSeconds) }
                            (secs / 60).coerceAtLeast(15)
                        }
                        if (totalWorkingSets > 0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = KinetiqSquircleSmall,
                                color = extras.cardSurfaceElevated,
                                border = BorderStroke(0.5.dp, extras.subtleBorder)
                            ) {
                                Text(
                                    text = "~$estimatedMinutes min • $totalWorkingSets sets",
                                    style = NumericSmallStyle,
                                    color = extras.accent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))

                        selectedRoutineItems.take(5).forEach { item ->
                            val ex = exerciseMap[item.exerciseId]
                            if (ex != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(KinetiqSquircleSmall)
                                        .pressScaleClickable(scaleDown = 0.985f) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            previewExercise = ex
                                        }
                                        .padding(vertical = 5.dp, horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        MuscleCategoryThumbnail(
                                            muscleGroup = ex.muscleEnum(),
                                            size = 32.dp,
                                            cornerRadius = 8.dp
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = ex.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            text = "${item.targetSets} × ${item.targetReps}",
                                            style = NumericSmallStyle,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.PlayCircleOutline,
                                            contentDescription = "View ${ex.name} demo",
                                            tint = extras.accent.copy(alpha = 0.8f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (selectedRoutineItems.size > 5) {
                            Text(
                                text = "+${selectedRoutineItems.size - 5} more exercises",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onStartRoutine(selectedRoutine.id)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("home_start_workout_button"),
                            shape = KinetiqSquircleMedium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extras.accent,
                                contentColor = extras.onAccent
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when {
                                    activeSession != null -> "Resume Workout"
                                    isViewingToday && completedToday -> "Train Again"
                                    else -> "Start Workout"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(width = 112.dp, height = 84.dp),
                                shape = KinetiqSquircleMedium,
                                color = Color.Black,
                                border = BorderStroke(0.5.dp, extras.subtleBorder)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.visual_rest_day),
                                    contentDescription = "Active recovery day",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Rest & Recovery",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Prioritize mobility, sleep, hydration, and hitting your protein target.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onQuickStartWorkout()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("home_quick_workout_button"),
                                shape = KinetiqSquircleMedium,
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = extras.accent,
                                    contentColor = extras.onAccent
                                )
                            ) {
                                Text(
                                    text = "Quick Session",
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .clip(KinetiqSquircleMedium)
                                    .pressScaleClickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onNavigateToWorkouts()
                                    },
                                shape = KinetiqSquircleMedium,
                                color = extras.cardSurfaceElevated,
                                border = BorderStroke(0.5.dp, extras.subtleBorder)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "Schedule",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Daily Activity Rings Summary
        item(contentType = "home_activity_rings") {
            KinetiqCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = onNavigateToProgress
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TripleActivityRings(
                        outerProgress = calProgress,
                        middleProgress = waterProgress,
                        innerProgress = weekProgress,
                        outerColor = extras.calories,
                        middleColor = extras.hydration,
                        innerColor = extras.success,
                        size = 108.dp
                    )
                    Spacer(modifier = Modifier.width(18.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RingStatRow(
                            icon = KinetiqIcons.Calories,
                            color = extras.calories,
                            label = "Calories",
                            value = "$todayCalories / ${profile.dailyCalorieTarget} kcal"
                        )
                        RingStatRow(
                            icon = KinetiqIcons.Water,
                            color = extras.hydration,
                            label = "Hydration",
                            value = "${UnitConverter.formatWater(todayWaterMl, unitSystem)} / ${UnitConverter.formatWater(profile.waterTargetMl, unitSystem)}"
                        )
                        RingStatRow(
                            icon = KinetiqIcons.WorkoutComplete,
                            color = extras.success,
                            label = "Weekly Goal",
                            value = "$completedThisWeekCount / $scheduledWorkoutsThisWeek sessions"
                        )
                    }
                }
            }
        }

        // 5b. Weekly Muscle Focus & Quick Repeat Card
        if (muscleVolumeThisWeek.isNotEmpty() || (lastCompletedSession != null && activeSession == null)) {
            item(contentType = "home_muscle_focus") {
                val sortedMuscles = remember(muscleVolumeThisWeek) {
                    muscleVolumeThisWeek.entries
                        .filter { it.value > 0 }
                        .sortedByDescending { it.value }
                }
                KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "WEEKLY MUSCLE FOCUS",
                                style = MaterialTheme.typography.labelMedium,
                                color = extras.accent
                            )
                            Text(
                                text = if (sortedMuscles.isNotEmpty()) {
                                    "${sortedMuscles.sumOf { it.value }} working sets in last 7 days"
                                } else {
                                    "Jump back into your last workout"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onNavigateToProgress()
                            },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("home_muscle_map_btn")
                        ) {
                            Text(
                                text = "Muscle Map",
                                style = MaterialTheme.typography.labelMedium,
                                color = extras.accent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (sortedMuscles.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            sortedMuscles.forEach { (mg, sets) ->
                                Surface(
                                    shape = KinetiqSquircleSmall,
                                    color = extras.cardSurfaceElevated,
                                    border = BorderStroke(0.5.dp, extras.subtleBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        MuscleCategoryThumbnail(
                                            muscleGroup = mg,
                                            size = 22.dp,
                                            cornerRadius = 6.dp
                                        )
                                        Text(
                                            text = mg.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${sets}s",
                                            style = NumericSmallStyle,
                                            color = extras.accent
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (lastCompletedSession != null && activeSession == null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onRepeatLastWorkout(lastCompletedSession.id)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("home_repeat_last_workout_btn"),
                            shape = KinetiqSquircleSmall,
                            border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.5f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = null,
                                tint = extras.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Repeat Last: ${lastCompletedSession.routineName}",
                                style = MaterialTheme.typography.labelLarge,
                                color = extras.accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 6. Nutrition Overview Card
        item(contentType = "home_nutrition_card") {
            SectionHeader(
                title = "Daily Nutrition",
                subtitle = "Macros & energy balance",
                actionLabel = "Log Food",
                onActionClick = onNavigateToNutrition
            )
            Spacer(modifier = Modifier.height(10.dp))
            KinetiqCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = onNavigateToNutrition
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "$todayCalories",
                            style = NumericLargeStyle,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "of ${profile.dailyCalorieTarget} kcal target",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    val remaining = (profile.dailyCalorieTarget - todayCalories).coerceAtLeast(0)
                    Surface(
                        shape = KinetiqSquircleSmall,
                        color = extras.caloriesContainer,
                        border = BorderStroke(0.5.dp, extras.subtleBorder)
                    ) {
                        Text(
                            text = "$remaining kcal left",
                            style = NumericSmallStyle,
                            color = extras.calories,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MacroProgressBar(
                        label = "PROTEIN",
                        currentG = todayProtein,
                        targetG = profile.proteinTargetG,
                        color = extras.protein,
                        modifier = Modifier.weight(1f)
                    )
                    MacroProgressBar(
                        label = "CARBS",
                        currentG = todayCarbs,
                        targetG = profile.carbsTargetG,
                        color = extras.carbs,
                        modifier = Modifier.weight(1f)
                    )
                    MacroProgressBar(
                        label = "FAT",
                        currentG = todayFat,
                        targetG = profile.fatTargetG,
                        color = extras.fat,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 7. Hydration Quick-Add Strip
        item(contentType = "home_hydration_card") {
            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(KinetiqSquircleSmall)
                                .background(extras.hydrationContainer)
                                .border(0.5.dp, extras.subtleBorder, KinetiqSquircleSmall),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = KinetiqIcons.Water,
                                contentDescription = "Water intake",
                                tint = extras.hydration,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Hydration",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Text(
                        text = "${UnitConverter.formatWater(todayWaterMl, unitSystem)} / ${UnitConverter.formatWater(profile.waterTargetMl, unitSystem)}",
                        style = NumericSmallStyle,
                        color = extras.hydration,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val waterSmallMl = if (unitSystem == UnitSystem.METRIC) 250 else 237
                    val waterSmallLabel = if (unitSystem == UnitSystem.METRIC) "250 ml" else "8 oz"
                    val waterLargeMl = if (unitSystem == UnitSystem.METRIC) 500 else 473
                    val waterLargeLabel = if (unitSystem == UnitSystem.METRIC) "500 ml" else "16 oz"
                    QuickWaterChip(
                        label = waterSmallLabel,
                        testTag = "home_water_250",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onLogWater(waterSmallMl)
                        }
                    )
                    QuickWaterChip(
                        label = waterLargeLabel,
                        testTag = "home_water_500",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onLogWater(waterLargeMl)
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Subtle Native Sponsor Card at the very bottom of Home (collapses to 0dp when offline or Ad-Free Pass active)
        item(key = "home_native_ad", contentType = "home_native_ad") {
            KinetiqNativeAdCard(modifier = Modifier.padding(bottom = 12.dp))
        }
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
private fun ActiveSessionBanner(
    routineName: String,
    elapsedFlow: StateFlow<Long>?,
    fallbackElapsedSeconds: Long,
    onResume: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val elapsed = if (elapsedFlow != null) {
        elapsedFlow.collectAsStateWithLifecycle().value
    } else {
        fallbackElapsedSeconds
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(KinetiqSquircleLarge)
            .pressScaleClickable(onClick = onResume)
            .testTag("resume_active_workout_banner"),
        shape = KinetiqSquircleLarge,
        color = extras.accentContainer,
        border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "WORKOUT IN PROGRESS",
                    style = MaterialTheme.typography.labelMedium,
                    color = extras.accent
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = routineName,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Elapsed ${formatElapsed(elapsed)} • Tap to resume",
                    style = NumericSmallStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(extras.accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Resume workout",
                    tint = extras.onAccent
                )
            }
        }
    }
}

@Composable
private fun RingStatRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = color,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = NumericSmallStyle,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun QuickWaterChip(
    label: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = KinetiqThemeExtras.colors
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(KinetiqSquircleSmall)
            .pressScaleClickable(scaleDown = 0.94f, onClick = onClick)
            .testTag(testTag),
        shape = KinetiqSquircleSmall,
        color = extras.hydrationContainer,
        border = BorderStroke(0.5.dp, extras.subtleBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Add water",
                tint = extras.hydration,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = NumericSmallStyle,
                color = extras.hydration,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

fun formatElapsed(seconds: Long): String {
    val hrs = seconds / 3600
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hrs > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format(Locale.US, "%02d:%02d", mins, secs)
    }
}
