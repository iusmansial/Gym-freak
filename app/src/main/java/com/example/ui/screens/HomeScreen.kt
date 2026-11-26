package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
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
import com.example.data.model.UnitConverter
import com.example.data.repository.FitnessRepository
import com.example.ui.components.KinetiqCard
import com.example.ui.components.MacroProgressBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.TripleActivityRings
import com.example.ui.icons.KinetiqIcons
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.theme.NumericLargeStyle
import com.example.ui.theme.NumericMediumStyle
import com.example.ui.theme.NumericSmallStyle
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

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
    onNavigateToProgress: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    val unitSystem = profile.unitEnum()
    val todayIso = remember { FitnessRepository.todayIso() }
    val todayDow = remember { FitnessRepository.todayDayOfWeekMon1() }

    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }
    val formattedDate = remember {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())
    }

    val activePlan = plans.firstOrNull { it.isActive } ?: plans.firstOrNull()
    val planSchedules = schedules.filter { it.planId == activePlan?.id }
    val todaySchedule = planSchedules.firstOrNull { it.dayOfWeek == todayDow }
    val todayRoutine = todaySchedule?.routineId?.let { rid -> routines.firstOrNull { it.id == rid } }
    val exerciseMap = remember(exercises) { exercises.associateBy { it.id } }
    val todayRoutineItems = remember(todayRoutine, routineExercises) {
        if (todayRoutine == null) emptyList()
        else routineExercises.filter { it.routineId == todayRoutine.id }.sortedBy { it.orderIndex }
    }

    val completedToday = completedSessions.any { it.dateIso == todayIso }

    // Daily nutrition totals
    val todayMeals = mealLogs.filter { it.dateIso == todayIso }
    val todayCalories = todayMeals.sumOf { it.calories }
    val todayProtein = todayMeals.sumOf { it.proteinG }
    val todayCarbs = todayMeals.sumOf { it.carbsG }
    val todayFat = todayMeals.sumOf { it.fatG }

    // Hydration totals
    val todayWaterMl = waterLogs.filter { it.dateIso == todayIso }.sumOf { it.amountMl }

    // Weekly consistency (Mon..Sun of current week)
    val weekDates = remember {
        val cal = Calendar.getInstance()
        val currentDow = FitnessRepository.todayDayOfWeekMon1()
        cal.add(Calendar.DAY_OF_YEAR, -(currentDow - 1))
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        (1..7).map { dow ->
            val iso = fmt.format(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, 1)
            dow to iso
        }
    }
    val completedDateSet = remember(completedSessions) { completedSessions.map { it.dateIso }.toSet() }
    val scheduledWorkoutsThisWeek = planSchedules.count { it.routineId != null }.coerceAtLeast(1)
    val completedThisWeekCount = weekDates.count { completedDateSet.contains(it.second) }

    val calProgress = if (profile.dailyCalorieTarget > 0) todayCalories.toFloat() / profile.dailyCalorieTarget else 0f
    val waterProgress = if (profile.waterTargetMl > 0) todayWaterMl.toFloat() / profile.waterTargetMl else 0f
    val weekProgress = completedThisWeekCount.toFloat() / scheduledWorkoutsThisWeek.toFloat()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Editorial Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "TODAY  •  ${formattedDate.uppercase()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = extras.accent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$greeting, ${profile.name}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = extras.cardSurfaceElevated,
                    border = BorderStroke(1.dp, extras.subtleBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(extras.success)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Offline",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 2. Active Session Banner (if ongoing)
        if (activeSession != null) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onResumeActiveSession() }
                        .testTag("resume_active_workout_banner"),
                    shape = RoundedCornerShape(20.dp),
                    color = extras.accentContainer,
                    border = BorderStroke(1.dp, extras.accent.copy(alpha = 0.45f))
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
                                text = activeSession.routineName,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Elapsed ${formatElapsed(activeElapsedSeconds)} • Tap to resume",
                                style = NumericSmallStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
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
        }

        // 3. Hero Card: Today's Workout
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = extras.cardSurface,
                border = BorderStroke(1.dp, extras.subtleBorder)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (extras.isDark) {
                        Image(
                            painter = painterResource(id = R.drawable.img_workout_hero),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alpha = 0.34f,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0xB30E1319),
                                            Color(0xEB12161D)
                                        )
                                    )
                                )
                        )
                    }

                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TODAY'S WORKOUT",
                                style = MaterialTheme.typography.labelMedium,
                                color = extras.accent
                            )
                            if (completedToday) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = extras.success.copy(alpha = 0.16f)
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
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        if (todayRoutine != null) {
                            Text(
                                text = todayRoutine.name,
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (todayRoutine.focusTag.isNotBlank()) {
                                Text(
                                    text = todayRoutine.focusTag,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))

                            todayRoutineItems.take(5).forEach { item ->
                                val ex = exerciseMap[item.exerciseId]
                                if (ex != null) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = KinetiqIcons.forMuscleGroup(ex.muscleEnum()),
                                                contentDescription = null,
                                                tint = extras.accent,
                                                modifier = Modifier.size(16.dp)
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
                                        Text(
                                            text = "${item.targetSets} × ${item.targetReps}",
                                            style = NumericSmallStyle,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            if (todayRoutineItems.size > 5) {
                                Text(
                                    text = "+${todayRoutineItems.size - 5} more exercises",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))
                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onStartRoutine(todayRoutine.id)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("home_start_workout_button"),
                                shape = RoundedCornerShape(16.dp),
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
                                    text = if (activeSession != null) "Resume Workout" else if (completedToday) "Train Again" else "Start Workout",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Text(
                                text = "Active Recovery Day",
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Prioritize mobility, sleep, hydration, and hitting your protein target today.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = onQuickStartWorkout,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("home_quick_workout_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = extras.accent,
                                        contentColor = extras.onAccent
                                    )
                                ) {
                                    Text("Quick Session", fontWeight = FontWeight.SemiBold)
                                }
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onNavigateToWorkouts() },
                                    shape = RoundedCornerShape(14.dp),
                                    color = extras.cardSurfaceElevated,
                                    border = BorderStroke(1.dp, extras.subtleBorder)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "View Schedule",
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
        }

        // 4. Daily Activity Rings Summary
        item {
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
                        innerColor = extras.accent,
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
                            color = extras.accent,
                            label = "Weekly Goal",
                            value = "$completedThisWeekCount / $scheduledWorkoutsThisWeek sessions"
                        )
                    }
                }
            }
        }

        // 5. Nutrition Overview Card
        item {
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
                        shape = RoundedCornerShape(12.dp),
                        color = extras.caloriesContainer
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

        // 6. Hydration Quick-Add Strip
        item {
            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(extras.hydrationContainer),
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
                        Column {
                            Text(
                                text = "Hydration",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${UnitConverter.formatWater(todayWaterMl, unitSystem)} of ${UnitConverter.formatWater(profile.waterTargetMl, unitSystem)}",
                                style = NumericSmallStyle,
                                color = extras.hydration
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuickWaterChip(
                            label = "+250ml",
                            testTag = "home_water_250",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onLogWater(250)
                            }
                        )
                        QuickWaterChip(
                            label = "+500ml",
                            testTag = "home_water_500",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onLogWater(500)
                            }
                        )
                    }
                }
            }
        }

        // 7. Weekly Consistency Strip
        item {
            SectionHeader(
                title = "Weekly Consistency",
                subtitle = "$completedThisWeekCount of $scheduledWorkoutsThisWeek workouts completed",
                actionLabel = "Schedule",
                onActionClick = onNavigateToWorkouts
            )
            Spacer(modifier = Modifier.height(10.dp))
            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    weekDates.forEach { (dow, iso) ->
                        val isDone = completedDateSet.contains(iso)
                        val isToday = dow == todayDow
                        val isRest = planSchedules.firstOrNull { it.dayOfWeek == dow }?.routineId == null
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = FitnessRepository.dayNameShort(dow).take(1),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isToday) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isDone -> extras.accent
                                            isToday -> extras.accentContainer
                                            else -> extras.cardSurfaceElevated
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    isDone -> Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Workout done",
                                        tint = extras.onAccent,
                                        modifier = Modifier.size(18.dp)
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
                                            .background(if (isToday) extras.accent else MaterialTheme.colorScheme.outline)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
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
    onClick: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    Surface(
        modifier = Modifier
            .height(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = extras.hydrationContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Add water",
                tint = extras.hydration,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = label,
                style = NumericSmallStyle,
                color = extras.hydration
            )
        }
    }
}

fun formatElapsed(seconds: Long): String {
    val hrs = seconds / 3600
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hrs > 0) {
        String.format("%d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format("%02d:%02d", mins, secs)
    }
}
