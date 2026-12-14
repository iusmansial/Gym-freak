package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ads.KinetiqAdManager
import com.example.ads.KinetiqNativeAdCard
import com.example.data.local.DietPlanDayEntity
import com.example.data.local.FoodItemEntity
import com.example.data.local.MealLogEntity
import com.example.data.local.SavedMealEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WaterLogEntity
import com.example.data.model.MealType
import com.example.data.model.UnitConverter
import com.example.data.model.UnitSystem
import com.example.data.repository.FitnessRepository
import com.example.data.repository.MacroEstimate
import com.example.ui.components.ActivityRing
import com.example.ui.components.ChartPoint
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.KinetiqCard
import com.example.ui.components.KinetiqHeroCard
import com.example.ui.components.KinetiqSquircleMedium
import com.example.ui.components.KinetiqSquircleSmall
import com.example.ui.components.LocalBottomBarClearance
import com.example.ui.components.MacroProgressBar
import com.example.ui.components.RoundedBarChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedPillBar
import com.example.ui.components.pressScaleClickable
import com.example.ui.icons.KinetiqIcons
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.theme.NumericLargeStyle
import com.example.ui.theme.NumericMediumStyle
import com.example.ui.theme.NumericSmallStyle
import com.example.ui.theme.findActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

private val OverTargetAmberRed = Color(0xFFFF4D00)

@Composable
fun NutritionScreen(
    profile: UserProfileEntity,
    selectedDateIso: String,
    foods: List<FoodItemEntity>,
    mealLogs: List<MealLogEntity>,
    savedMeals: List<SavedMealEntity>,
    dietPlanDays: List<DietPlanDayEntity>,
    waterLogs: List<WaterLogEntity>,
    recommendedTargets: MacroEstimate,
    onSelectDate: (String) -> Unit,
    onLogFood: (MealType, FoodItemEntity, Double) -> Unit,
    onLogSavedMeal: (MealType, SavedMealEntity) -> Unit,
    onDeleteMealLog: (Long) -> Unit,
    onAddCustomFood: (FoodItemEntity) -> Unit,
    onToggleFoodFavorite: (Long, Boolean) -> Unit,
    onSaveRecipe: (SavedMealEntity) -> Unit,
    onDeleteRecipe: (SavedMealEntity) -> Unit,
    onSaveDietPlanEntry: (DietPlanDayEntity) -> Unit,
    onCopyDietDayToLog: (Int) -> Unit,
    onLogWater: (Int, String) -> Unit,
    onSaveTargets: (Int, Int, Int, Int, Int) -> Unit,
    onQuickAddCalories: (MealType, String, Int, Double, Double, Double) -> Unit = { _, _, _, _, _, _ -> },
    todayIso: String = FitnessRepository.todayIso()
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val bottomClearance = LocalBottomBarClearance.current
    val unitSystem = profile.unitEnum()
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedDietDay by remember { mutableIntStateOf(FitnessRepository.todayDayOfWeekMon1()) }

    var addFoodMealTarget by remember { mutableStateOf<MealType?>(null) }
    var addFoodInitialTab by remember { mutableIntStateOf(0) }
    var showCustomFoodDialog by remember { mutableStateOf(false) }
    var showCreateRecipeDialog by remember { mutableStateOf(false) }
    var showTargetsDialog by remember { mutableStateOf(false) }
    var editDietSlot by remember { mutableStateOf<Pair<Int, MealType>?>(null) }

    val dayMeals = remember(mealLogs, selectedDateIso) {
        mealLogs.filter { it.dateIso == selectedDateIso }
    }
    val dayCalories = remember(dayMeals) { dayMeals.sumOf { it.calories } }
    val dayProtein = remember(dayMeals) { dayMeals.sumOf { it.proteinG } }
    val dayCarbs = remember(dayMeals) { dayMeals.sumOf { it.carbsG } }
    val dayFat = remember(dayMeals) { dayMeals.sumOf { it.fatG } }
    val dayWaterMl = remember(waterLogs, selectedDateIso) {
        waterLogs.filter { it.dateIso == selectedDateIso }.sumOf { it.amountMl }
    }

    val sortedSavedMeals = remember(savedMeals) {
        savedMeals.sortedWith(
            compareByDescending<SavedMealEntity> { it.usageCount }
                .thenByDescending { it.lastUsedAtMillis }
                .thenByDescending { it.isFavorite }
                .thenBy { it.name.lowercase() }
        )
    }

    // Last 7 days calorie & hydration history
    val last7Days = remember(todayIso) {
        val fmtIso = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val fmtShort = SimpleDateFormat("EEE", Locale.US)
        (6 downTo 0).map { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
            fmtIso.format(cal.time) to fmtShort.format(cal.time).take(2)
        }
    }
    val calorieHistoryBars = remember(mealLogs, last7Days) {
        val caloriesByDay = HashMap<String, Int>(mealLogs.size)
        mealLogs.forEach { m -> caloriesByDay[m.dateIso] = (caloriesByDay[m.dateIso] ?: 0) + m.calories }
        last7Days.map { (iso, label) -> ChartPoint(label, (caloriesByDay[iso] ?: 0).toFloat()) }
    }
    val hydrationHistoryBars = remember(waterLogs, last7Days) {
        val waterByDay = HashMap<String, Int>(waterLogs.size)
        waterLogs.forEach { w -> waterByDay[w.dateIso] = (waterByDay[w.dateIso] ?: 0) + w.amountMl }
        last7Days.map { (iso, label) -> ChartPoint(label, (waterByDay[iso] ?: 0).toFloat()) }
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
                text = "Nutrition",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            IconButton(
                onClick = { showTargetsDialog = true },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("nutrition_targets_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Edit nutrition targets",
                    tint = extras.accent
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        SegmentedPillBar(
            options = listOf("Daily Log", "Diet Planner", "Recipes"),
            selectedIndex = selectedTab,
            onSelect = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                selectedTab = it
            },
            testTagPrefix = "nutrition_tab"
        )

        Spacer(modifier = Modifier.height(14.dp))

        when (selectedTab) {
            0 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp + bottomClearance),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Date Navigator
                item(key = "date_strip", contentType = "date_strip") {
                    DateStripSelector(
                        selectedDateIso = selectedDateIso,
                        todayIso = todayIso,
                        onShiftDays = { delta ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                            val parsed = runCatching { fmt.parse(selectedDateIso) }.getOrNull()
                            val cal = Calendar.getInstance().apply {
                                if (parsed != null) time = parsed
                                add(Calendar.DAY_OF_YEAR, delta)
                            }
                            onSelectDate(fmt.format(cal.time))
                        }
                    )
                }

                // Unified Daily Dashboard Hero Card
                item(key = "nutrition_hero", contentType = "nutrition_hero") {
                    val targetCals = profile.dailyCalorieTarget.coerceAtLeast(1)
                    val remainingCals = profile.dailyCalorieTarget - dayCalories
                    val isOver = dayCalories > profile.dailyCalorieTarget
                    val isTargetHit = !isOver && dayCalories >= (targetCals * 0.92f).toInt()
                    val gaugeColor = when {
                        isOver -> OverTargetAmberRed
                        isTargetHit -> extras.success
                        else -> extras.calories
                    }
                    val calRatio = dayCalories.toFloat() / targetCals.toFloat()

                    KinetiqHeroCard(
                        modifier = Modifier.fillMaxWidth(),
                        glowColor = extras.calories
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "DAILY CALORIES",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = gaugeColor
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isOver) "${abs(remainingCals)}" else "$remainingCals",
                                    style = NumericLargeStyle,
                                    color = if (isOver) OverTargetAmberRed else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isOver) "kcal over target" else "kcal remaining",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isOver) OverTargetAmberRed else extras.textMuted
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "CONSUMED",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = extras.textMuted
                                        )
                                        Text(
                                            text = "$dayCalories kcal",
                                            style = NumericSmallStyle,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "TARGET",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = extras.textMuted
                                        )
                                        Text(
                                            text = "${profile.dailyCalorieTarget} kcal",
                                            style = NumericSmallStyle,
                                            color = extras.textMuted
                                        )
                                    }
                                }
                            }

                            CalorieGaugeArc(
                                progress = calRatio,
                                activeColor = gaugeColor,
                                size = 110.dp
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${(calRatio * 100).toInt()}%",
                                        style = NumericMediumStyle,
                                        color = gaugeColor
                                    )
                                    Text(
                                        text = if (isOver) "OVER" else if (isTargetHit) "HIT" else "GOAL",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = extras.textMuted
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MacroProgressBar("PROTEIN", dayProtein, profile.proteinTargetG, extras.protein, Modifier.weight(1f))
                            MacroProgressBar("CARBS", dayCarbs, profile.carbsTargetG, extras.carbs, Modifier.weight(1f))
                            MacroProgressBar("FAT", dayFat, profile.fatTargetG, extras.fat, Modifier.weight(1f))
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        val macroSplit = remember(dayProtein, dayCarbs, dayFat) {
                            val pCal = dayProtein * 4.0
                            val cCal = dayCarbs * 4.0
                            val fCal = dayFat * 9.0
                            val totalMacroCal = pCal + cCal + fCal
                            if (totalMacroCal <= 0.0) {
                                Triple(0, 0, 0)
                            } else {
                                val pPct = ((pCal / totalMacroCal) * 100.0).toInt()
                                val cPct = ((cCal / totalMacroCal) * 100.0).toInt()
                                val fPct = (100 - pPct - cPct).coerceAtLeast(0)
                                Triple(pPct, cPct, fPct)
                            }
                        }
                        val proteinRemaining = (profile.proteinTargetG - dayProtein).toInt().coerceAtLeast(0)
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = KinetiqSquircleSmall,
                            color = extras.cardSurfaceElevated,
                            border = BorderStroke(0.5.dp, extras.subtleBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "P ${macroSplit.first}% • C ${macroSplit.second}% • F ${macroSplit.third}%",
                                    style = NumericSmallStyle,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (proteinRemaining == 0) {
                                        "Protein goal reached"
                                    } else {
                                        "${proteinRemaining}g P to goal"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (proteinRemaining == 0) extras.success else extras.protein,
                                    maxLines = 1,
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }
                }

                // Saved & Frequent Meals 1-Tap Strip
                if (sortedSavedMeals.isNotEmpty()) {
                    item(key = "saved_meals_strip", contentType = "saved_meals_strip") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SectionHeader(
                                title = "Saved & Frequent Meals",
                                subtitle = "1-tap log to meal slot"
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(
                                    items = sortedSavedMeals,
                                    key = { it.id },
                                    contentType = { "saved_meal_chip" }
                                ) { meal ->
                                    Surface(
                                        modifier = Modifier
                                            .width(196.dp)
                                            .clip(KinetiqSquircleMedium)
                                            .pressScaleClickable {
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onLogSavedMeal(meal.mealTypeEnum(), meal)
                                            },
                                        shape = KinetiqSquircleMedium,
                                        color = extras.cardSurface,
                                        border = BorderStroke(0.5.dp, extras.subtleBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = meal.mealTypeEnum().label.uppercase(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = extras.accent
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = meal.name,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "${meal.totalCalories} kcal • ${meal.totalProteinG.toInt()}g P",
                                                    style = NumericSmallStyle,
                                                    color = extras.textMuted,
                                                    maxLines = 1
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Surface(
                                                modifier = Modifier.size(48.dp),
                                                shape = KinetiqSquircleSmall,
                                                color = extras.accentContainer,
                                                border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.4f))
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Add,
                                                        contentDescription = "Quick log ${meal.name}",
                                                        tint = extras.accent,
                                                        modifier = Modifier.size(18.dp)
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

                // Categorized Meal Blocks (Breakfast, Lunch, Dinner, Snacks)
                items(
                    items = MealType.entries,
                    key = { it.name },
                    contentType = { "meal_block" }
                ) { mealType ->
                    val itemsForMeal = remember(dayMeals, mealType) {
                        dayMeals.filter { it.mealTypeEnum() == mealType }
                    }
                    val mealCals = remember(itemsForMeal) { itemsForMeal.sumOf { it.calories } }
                    KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(mealType.label, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                                Text(
                                    text = if (itemsForMeal.isEmpty()) "0 items" else "$mealCals kcal • ${itemsForMeal.size} item${if (itemsForMeal.size > 1) "s" else ""}",
                                    style = NumericSmallStyle,
                                    color = if (itemsForMeal.isEmpty()) extras.textMuted else extras.calories,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(KinetiqSquircleSmall)
                                        .pressScaleClickable(scaleDown = 0.95f) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            addFoodInitialTab = 2
                                            addFoodMealTarget = mealType
                                        }
                                        .testTag("quick_kcal_${mealType.name.lowercase()}"),
                                    shape = KinetiqSquircleSmall,
                                    color = extras.cardSurfaceElevated,
                                    border = BorderStroke(0.5.dp, extras.subtleBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bolt,
                                            contentDescription = null,
                                            tint = extras.fat,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "Quick kcal",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }

                                Surface(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(KinetiqSquircleSmall)
                                        .pressScaleClickable(scaleDown = 0.95f) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            addFoodInitialTab = 0
                                            addFoodMealTarget = mealType
                                        }
                                        .testTag("add_meal_${mealType.name.lowercase()}"),
                                    shape = KinetiqSquircleSmall,
                                    color = extras.accentContainer,
                                    border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.4f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.Add, null, tint = extras.accent, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("Food", style = MaterialTheme.typography.labelLarge, color = extras.accent, maxLines = 1, softWrap = false)
                                    }
                                }
                            }
                        }

                        if (itemsForMeal.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                itemsForMeal.forEach { entry ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            val qtyPrefix = if (entry.quantity == 1.0) "" else "${entry.quantity}× "
                                            Text(
                                                text = "$qtyPrefix${entry.foodName}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "P ${entry.proteinG.toInt()}g • C ${entry.carbsG.toInt()}g • F ${entry.fatG.toInt()}g",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = extras.textMuted
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "${entry.calories} kcal",
                                                style = NumericSmallStyle,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            IconButton(
                                                onClick = {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    onDeleteMealLog(entry.id)
                                                },
                                                modifier = Modifier.size(40.dp)
                                            ) {
                                                Icon(
                                                    Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Remove logged item",
                                                    tint = extras.textMuted,
                                                    modifier = Modifier.size(17.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Hydration Tracker Card + 7-Day History
                item(key = "hydration_card", contentType = "hydration_card") {
                    KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("HYDRATION", style = MaterialTheme.typography.labelMedium, color = extras.hydration)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = UnitConverter.formatWater(dayWaterMl, unitSystem),
                                    style = NumericLargeStyle,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Target ${UnitConverter.formatWater(profile.waterTargetMl, unitSystem)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extras.textMuted
                                )
                            }
                            val waterRatio = if (profile.waterTargetMl > 0) dayWaterMl.toFloat() / profile.waterTargetMl else 0f
                            ActivityRing(
                                progress = waterRatio,
                                color = if (waterRatio >= 1f) extras.success else extras.hydration,
                                strokeWidth = 7.dp,
                                size = 66.dp
                            ) {
                                Icon(
                                    imageVector = KinetiqIcons.Water,
                                    contentDescription = "Hydration",
                                    tint = if (waterRatio >= 1f) extras.success else extras.hydration,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val waterOptions = if (unitSystem == UnitSystem.METRIC) {
                                listOf(
                                    Triple(200, "+200ml", "water_add_200"),
                                    Triple(250, "+250ml", "water_add_250"),
                                    Triple(500, "+500ml", "water_add_500"),
                                    Triple(750, "+750ml", "water_add_750")
                                )
                            } else {
                                listOf(
                                    Triple(237, "+8 oz", "water_add_200"),
                                    Triple(355, "+12 oz", "water_add_250"),
                                    Triple(473, "+16 oz", "water_add_500"),
                                    Triple(710, "+24 oz", "water_add_750")
                                )
                            }
                            waterOptions.forEach { (ml, label, tag) ->
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(KinetiqSquircleSmall)
                                        .pressScaleClickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onLogWater(ml, selectedDateIso)
                                        }
                                        .testTag(tag),
                                    shape = KinetiqSquircleSmall,
                                    color = extras.hydrationContainer,
                                    border = BorderStroke(0.5.dp, extras.subtleBorder)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(label, style = NumericSmallStyle, color = extras.hydration)
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "7-Day Hydration History",
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.textMuted
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        RoundedBarChart(
                            bars = hydrationHistoryBars,
                            barColor = extras.hydration,
                            targetValue = profile.waterTargetMl.toFloat(),
                            height = 96.dp
                        )
                    }
                }

                // Weekly Calorie History
                item(key = "calorie_chart", contentType = "calorie_chart") {
                    KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                        Text("7-Day Calorie Intake", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(10.dp))
                        RoundedBarChart(
                            bars = calorieHistoryBars,
                            barColor = extras.calories,
                            targetValue = profile.dailyCalorieTarget.toFloat(),
                            height = 104.dp
                        )
                    }
                }
            }

            // Tab 1: Weekly Diet Planner
            1 -> {
                val plannedMealsForDay = remember(dietPlanDays, selectedDietDay) {
                    dietPlanDays.filter { it.dayOfWeek == selectedDietDay }
                }
                val plannedCals = remember(plannedMealsForDay) { plannedMealsForDay.sumOf { it.calories } }
                val plannedP = remember(plannedMealsForDay) { plannedMealsForDay.sumOf { it.proteinG }.toInt() }
                val plannedC = remember(plannedMealsForDay) { plannedMealsForDay.sumOf { it.carbsG }.toInt() }
                val plannedF = remember(plannedMealsForDay) { plannedMealsForDay.sumOf { it.fatG }.toInt() }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp + bottomClearance),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "diet_day_header", contentType = "diet_day_header") {
                        KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                (1..7).forEach { dow ->
                                    val isSel = dow == selectedDietDay
                                    Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .sizeIn(maxWidth = 40.dp, maxHeight = 40.dp)
                                                .aspectRatio(1f)
                                                .clip(CircleShape)
                                                .background(if (isSel) extras.accent else extras.cardSurfaceElevated)
                                                .clickable {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    selectedDietDay = dow
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = FitnessRepository.dayNameShort(dow).take(2),
                                                style = MaterialTheme.typography.labelMedium,
                                                maxLines = 1,
                                                softWrap = false,
                                                color = if (isSel) extras.onAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(FitnessRepository.dayNameFull(selectedDietDay), style = MaterialTheme.typography.titleLarge)
                                    Text(
                                        text = "$plannedCals kcal • P\u00A0${plannedP}g • C\u00A0${plannedC}g • F\u00A0${plannedF}g",
                                        style = NumericSmallStyle,
                                        color = extras.accent
                                    )
                                }
                                Button(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onCopyDietDayToLog(selectedDietDay)
                                        activity?.let { KinetiqAdManager.showTransitionInterstitialIfReady(it) }
                                    },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                    shape = KinetiqSquircleSmall,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = extras.accent,
                                        contentColor = extras.onAccent
                                    )
                                ) {
                                    Text("Log Day", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    items(
                        items = MealType.entries,
                        key = { it.name },
                        contentType = { "diet_slot" }
                    ) { mealType ->
                        val slot = remember(plannedMealsForDay, mealType) {
                            plannedMealsForDay.firstOrNull { it.mealTypeEnum() == mealType }
                        }
                        KinetiqCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { editDietSlot = selectedDietDay to mealType }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(mealType.label.uppercase(), style = MaterialTheme.typography.labelMedium, color = extras.accent)
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit planned meal", tint = extras.textMuted, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            if (slot != null) {
                                Text(slot.mealTitle, style = MaterialTheme.typography.titleMedium)
                                if (slot.ingredientsSummary.isNotBlank()) {
                                    Text(slot.ingredientsSummary, style = MaterialTheme.typography.bodySmall, color = extras.textMuted)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "${slot.calories} kcal • P\u00A0${slot.proteinG.toInt()}g • C\u00A0${slot.carbsG.toInt()}g • F\u00A0${slot.fatG.toInt()}g",
                                    style = NumericSmallStyle,
                                    color = extras.calories
                                )
                            } else {
                                Text(
                                    "Tap to plan ${mealType.label.lowercase()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extras.textMuted
                                )
                            }
                        }
                    }

                    item(key = "diet_disclaimer", contentType = "diet_disclaimer") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = KinetiqSquircleMedium,
                            color = extras.cardSurfaceElevated,
                            border = BorderStroke(0.5.dp, extras.subtleBorder)
                        ) {
                            Text(
                                text = stringResource(R.string.disclaimer_nutrition),
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.textMuted,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            }

            // Tab 2: Saved Meals & Custom Recipes
            2 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp + bottomClearance),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "recipes_actions", contentType = "recipes_actions") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { showCreateRecipeDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = KinetiqSquircleMedium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extras.accent,
                                contentColor = extras.onAccent
                            )
                        ) {
                            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("New Recipe", fontWeight = FontWeight.Bold)
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(KinetiqSquircleMedium)
                                .pressScaleClickable { showCustomFoodDialog = true },
                            shape = KinetiqSquircleMedium,
                            color = extras.cardSurfaceElevated,
                            border = BorderStroke(0.5.dp, extras.subtleBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("+ Custom Food", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                if (sortedSavedMeals.isEmpty()) {
                    item(key = "recipes_empty", contentType = "recipes_empty") {
                        EmptyStateCard(
                            icon = KinetiqIcons.Nutrition,
                            title = "No Saved Recipes Yet",
                            subtitle = "Save favorite meals and custom recipes for one-tap logging."
                        )
                    }
                } else {
                    items(
                        items = sortedSavedMeals,
                        key = { it.id },
                        contentType = { "recipe_card" }
                    ) { meal ->
                        KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = meal.mealTypeEnum().label.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extras.accent
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    TextButton(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onLogSavedMeal(meal.mealTypeEnum(), meal)
                                        },
                                        modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                                    ) {
                                        Text("Log", color = extras.accent, fontWeight = FontWeight.Bold)
                                    }
                                    IconButton(
                                        onClick = { onDeleteRecipe(meal) },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(Icons.Rounded.DeleteOutline, "Delete recipe", tint = extras.textMuted, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Text(
                                text = meal.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            if (meal.ingredientsSummary.isNotBlank()) {
                                Text(meal.ingredientsSummary, style = MaterialTheme.typography.bodySmall, color = extras.textMuted)
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                            Text(
                                "${meal.totalCalories} kcal • P\u00A0${meal.totalProteinG.toInt()}g • C\u00A0${meal.totalCarbsG.toInt()}g • F\u00A0${meal.totalFatG.toInt()}g",
                                style = NumericSmallStyle,
                                color = extras.calories
                            )
                        }
                    }
                }
                item(key = "recipes_native_ad", contentType = "recipes_native_ad") {
                    KinetiqNativeAdCard()
                }
            }
        }
    }

    addFoodMealTarget?.let { mt ->
        AddFoodBottomSheet(
            mealType = mt,
            foods = foods,
            savedMeals = savedMeals,
            onLogFood = { food, qty -> onLogFood(mt, food, qty) },
            onLogSavedMeal = { meal -> onLogSavedMeal(mt, meal) },
            onToggleFoodFavorite = onToggleFoodFavorite,
            onOpenCreateCustomFood = { showCustomFoodDialog = true },
            onDismiss = { addFoodMealTarget = null },
            initialTab = addFoodInitialTab,
            onQuickAddCalories = { label, cals, p, c, f ->
                onQuickAddCalories(mt, label, cals, p, c, f)
            }
        )
    }

    if (showCustomFoodDialog) {
        CustomFoodDialog(
            onSave = { food ->
                onAddCustomFood(food)
                showCustomFoodDialog = false
            },
            onDismiss = { showCustomFoodDialog = false }
        )
    }

    if (showCreateRecipeDialog) {
        CreateRecipeDialog(
            onSave = { recipe ->
                onSaveRecipe(recipe)
                showCreateRecipeDialog = false
            },
            onDismiss = { showCreateRecipeDialog = false }
        )
    }

    if (showTargetsDialog) {
        NutritionTargetsDialog(
            profile = profile,
            recommended = recommendedTargets,
            onSave = { c, p, cb, f, w ->
                onSaveTargets(c, p, cb, f, w)
                showTargetsDialog = false
            },
            onDismiss = { showTargetsDialog = false }
        )
    }

    editDietSlot?.let { (dow, mt) ->
        val existing = dietPlanDays.firstOrNull { it.dayOfWeek == dow && it.mealTypeEnum() == mt }
        EditDietPlanMealDialog(
            dayOfWeek = dow,
            mealType = mt,
            existing = existing,
            savedMeals = savedMeals,
            onSave = { entry ->
                onSaveDietPlanEntry(entry)
                editDietSlot = null
            },
            onDismiss = { editDietSlot = null }
        )
    }
}

@Composable
private fun CalorieGaugeArc(
    progress: Float,
    activeColor: Color,
    size: Dp = 110.dp,
    strokeWidth: Dp = 10.dp,
    centerContent: @Composable () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "calorie_gauge_arc"
    )
    val trackColor = activeColor.copy(alpha = 0.14f)

    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = trackColor,
                startAngle = 150f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animatedProgress > 0f) {
                drawArc(
                    color = activeColor,
                    startAngle = 150f,
                    sweepAngle = animatedProgress * 240f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        centerContent()
    }
}

@Composable
private fun DateStripSelector(
    selectedDateIso: String,
    todayIso: String,
    onShiftDays: (Int) -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val isToday = selectedDateIso == todayIso
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = KinetiqSquircleMedium,
        color = extras.cardSurface,
        border = BorderStroke(0.5.dp, extras.subtleBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { onShiftDays(-1) },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous day")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (isToday) "Today" else selectedDateIso,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isToday) extras.accent else MaterialTheme.colorScheme.onSurface
                )
                if (isToday) {
                    Text(selectedDateIso, style = NumericSmallStyle, color = extras.textMuted)
                }
            }
            IconButton(
                onClick = { onShiftDays(1) },
                enabled = !isToday,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next day")
            }
        }
    }
}
