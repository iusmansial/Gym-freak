package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.DietPlanDayEntity
import com.example.data.local.FoodItemEntity
import com.example.data.local.MealLogEntity
import com.example.data.local.SavedMealEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WaterLogEntity
import com.example.data.model.MealType
import com.example.data.model.UnitConverter
import com.example.data.repository.FitnessRepository
import com.example.data.repository.MacroEstimate
import com.example.ui.components.ActivityRing
import com.example.ui.components.ChartPoint
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.KinetiqCard
import com.example.ui.components.MacroProgressBar
import com.example.ui.components.RoundedBarChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedPillBar
import com.example.ui.icons.KinetiqIcons
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.theme.NumericLargeStyle
import com.example.ui.theme.NumericMediumStyle
import com.example.ui.theme.NumericSmallStyle
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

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
    onSaveTargets: (Int, Int, Int, Int, Int) -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    val unitSystem = profile.unitEnum()
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedDietDay by remember { mutableIntStateOf(FitnessRepository.todayDayOfWeekMon1()) }

    var addFoodMealTarget by remember { mutableStateOf<MealType?>(null) }
    var showCustomFoodDialog by remember { mutableStateOf(false) }
    var showCreateRecipeDialog by remember { mutableStateOf(false) }
    var showTargetsDialog by remember { mutableStateOf(false) }
    var editDietSlot by remember { mutableStateOf<Pair<Int, MealType>?>(null) }

    val dayMeals = remember(mealLogs, selectedDateIso) {
        mealLogs.filter { it.dateIso == selectedDateIso }
    }
    val dayCalories = dayMeals.sumOf { it.calories }
    val dayProtein = dayMeals.sumOf { it.proteinG }
    val dayCarbs = dayMeals.sumOf { it.carbsG }
    val dayFat = dayMeals.sumOf { it.fatG }
    val dayWaterMl = remember(waterLogs, selectedDateIso) {
        waterLogs.filter { it.dateIso == selectedDateIso }.sumOf { it.amountMl }
    }

    // Last 7 days calorie & hydration history
    val last7Days = remember {
        val fmtIso = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val fmtShort = SimpleDateFormat("EEE", Locale.getDefault())
        (6 downTo 0).map { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
            fmtIso.format(cal.time) to fmtShort.format(cal.time).take(2)
        }
    }
    val calorieHistoryBars = remember(mealLogs, last7Days) {
        last7Days.map { (iso, label) ->
            ChartPoint(label, mealLogs.filter { it.dateIso == iso }.sumOf { it.calories }.toFloat())
        }
    }
    val hydrationHistoryBars = remember(waterLogs, last7Days) {
        last7Days.map { (iso, label) ->
            ChartPoint(label, waterLogs.filter { it.dateIso == iso }.sumOf { it.amountMl }.toFloat())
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
                text = "Nutrition",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            IconButton(
                onClick = { showTargetsDialog = true },
                modifier = Modifier.testTag("nutrition_targets_btn")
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
            onSelect = { selectedTab = it },
            testTagPrefix = "nutrition_tab"
        )

        Spacer(modifier = Modifier.height(14.dp))

        when (selectedTab) {
            0 -> LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Date Navigator
                item {
                    DateStripSelector(
                        selectedDateIso = selectedDateIso,
                        onShiftDays = { delta ->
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

                // Daily Calories & Macros Summary Card
                item {
                    KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("DAILY NUTRITION", style = MaterialTheme.typography.labelMedium, color = extras.calories)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$dayCalories / ${profile.dailyCalorieTarget}",
                                    style = NumericLargeStyle,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (dayCalories <= profile.dailyCalorieTarget) {
                                        "${profile.dailyCalorieTarget - dayCalories} kcal remaining"
                                    } else {
                                        "${dayCalories - profile.dailyCalorieTarget} kcal over target"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            val calRatio = if (profile.dailyCalorieTarget > 0) dayCalories.toFloat() / profile.dailyCalorieTarget else 0f
                            ActivityRing(
                                progress = calRatio,
                                color = extras.calories,
                                strokeWidth = 8.dp,
                                size = 76.dp
                            ) {
                                Text(
                                    text = "${(calRatio * 100).toInt()}%",
                                    style = NumericSmallStyle,
                                    color = extras.calories
                                )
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
                    }
                }

                // Meal Sections (Breakfast, Lunch, Dinner, Snacks)
                items(MealType.entries) { mealType ->
                    val itemsForMeal = dayMeals.filter { it.mealTypeEnum() == mealType }
                    val mealCals = itemsForMeal.sumOf { it.calories }
                    KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(mealType.label, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = if (itemsForMeal.isEmpty()) "No items logged" else "$mealCals kcal • ${itemsForMeal.size} item${if (itemsForMeal.size > 1) "s" else ""}",
                                    style = NumericSmallStyle,
                                    color = if (itemsForMeal.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else extras.calories
                                )
                            }
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { addFoodMealTarget = mealType }
                                    .testTag("add_meal_${mealType.name.lowercase()}"),
                                shape = RoundedCornerShape(10.dp),
                                color = extras.accentContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Add, null, tint = extras.accent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Add", style = MaterialTheme.typography.labelLarge, color = extras.accent)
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
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("${entry.calories} kcal", style = NumericSmallStyle)
                                            IconButton(
                                                onClick = { onDeleteMealLog(entry.id) },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Remove logged item",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(16.dp)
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
                item {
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
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            val waterRatio = if (profile.waterTargetMl > 0) dayWaterMl.toFloat() / profile.waterTargetMl else 0f
                            ActivityRing(
                                progress = waterRatio,
                                color = extras.hydration,
                                strokeWidth = 7.dp,
                                size = 66.dp
                            ) {
                                Icon(
                                    imageVector = KinetiqIcons.Water,
                                    contentDescription = "Hydration",
                                    tint = extras.hydration,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(200, 250, 500, 750).forEach { ml ->
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onLogWater(ml, selectedDateIso)
                                        }
                                        .testTag("water_add_$ml"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = extras.hydrationContainer
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("+${ml}ml", style = NumericSmallStyle, color = extras.hydration)
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("7-Day Hydration History", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                item {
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
                val plannedMealsForDay = dietPlanDays.filter { it.dayOfWeek == selectedDietDay }
                val plannedCals = plannedMealsForDay.sumOf { it.calories }
                val plannedP = plannedMealsForDay.sumOf { it.proteinG }.toInt()
                val plannedC = plannedMealsForDay.sumOf { it.carbsG }.toInt()
                val plannedF = plannedMealsForDay.sumOf { it.fatG }.toInt()

                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                (1..7).forEach { dow ->
                                    val isSel = dow == selectedDietDay
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(if (isSel) extras.accent else extras.cardSurfaceElevated)
                                            .clickable { selectedDietDay = dow },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = FitnessRepository.dayNameShort(dow).take(2),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isSel) extras.onAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(FitnessRepository.dayNameFull(selectedDietDay), style = MaterialTheme.typography.titleLarge)
                                    Text(
                                        "$plannedCals kcal • P ${plannedP}g • C ${plannedC}g • F ${plannedF}g",
                                        style = NumericSmallStyle,
                                        color = extras.accent
                                    )
                                }
                                Button(
                                    onClick = { onCopyDietDayToLog(selectedDietDay) },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = extras.accent, contentColor = extras.onAccent)
                                ) {
                                    Text("Log Day", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    items(MealType.entries) { mealType ->
                        val slot = plannedMealsForDay.firstOrNull { it.mealTypeEnum() == mealType }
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
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit planned meal", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            if (slot != null) {
                                Text(slot.mealTitle, style = MaterialTheme.typography.titleMedium)
                                if (slot.ingredientsSummary.isNotBlank()) {
                                    Text(slot.ingredientsSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "${slot.calories} kcal • P ${slot.proteinG.toInt()}g • C ${slot.carbsG.toInt()}g • F ${slot.fatG.toInt()}g",
                                    style = NumericSmallStyle,
                                    color = extras.calories
                                )
                            } else {
                                Text(
                                    "Tap to plan ${mealType.label.lowercase()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = extras.cardSurfaceElevated
                        ) {
                            Text(
                                text = stringResource(R.string.disclaimer_nutrition),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            }

            // Tab 2: Saved Meals & Custom Recipes
            2 -> LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { showCreateRecipeDialog = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = extras.accent, contentColor = extras.onAccent)
                        ) {
                            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("New Recipe", fontWeight = FontWeight.Bold)
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { showCustomFoodDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            color = extras.cardSurfaceElevated,
                            border = BorderStroke(1.dp, extras.subtleBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("+ Custom Food", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                if (savedMeals.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = KinetiqIcons.Nutrition,
                            title = "No Saved Recipes Yet",
                            subtitle = "Save favorite meals and custom recipes for one-tap logging."
                        )
                    }
                } else {
                    items(savedMeals, key = { it.id }) { meal ->
                        KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(meal.mealTypeEnum().label.uppercase(), style = MaterialTheme.typography.labelSmall, color = extras.accent)
                                    Text(meal.name, style = MaterialTheme.typography.titleMedium)
                                }
                                Row {
                                    TextButton(onClick = { onLogSavedMeal(meal.mealTypeEnum(), meal) }) {
                                        Text("Log", color = extras.accent, fontWeight = FontWeight.Bold)
                                    }
                                    IconButton(onClick = { onDeleteRecipe(meal) }) {
                                        Icon(Icons.Rounded.DeleteOutline, "Delete recipe", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            if (meal.ingredientsSummary.isNotBlank()) {
                                Text(meal.ingredientsSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                            Text(
                                "${meal.totalCalories} kcal • P ${meal.totalProteinG.toInt()}g • C ${meal.totalCarbsG.toInt()}g • F ${meal.totalFatG.toInt()}g",
                                style = NumericSmallStyle,
                                color = extras.calories
                            )
                        }
                    }
                }
            }
        }
    }

    if (addFoodMealTarget != null) {
        val mt = addFoodMealTarget!!
        AddFoodBottomSheet(
            mealType = mt,
            foods = foods,
            savedMeals = savedMeals,
            onLogFood = { food, qty -> onLogFood(mt, food, qty) },
            onLogSavedMeal = { meal -> onLogSavedMeal(mt, meal) },
            onToggleFoodFavorite = onToggleFoodFavorite,
            onOpenCreateCustomFood = { showCustomFoodDialog = true },
            onDismiss = { addFoodMealTarget = null }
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

    if (editDietSlot != null) {
        val (dow, mt) = editDietSlot!!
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
private fun DateStripSelector(
    selectedDateIso: String,
    onShiftDays: (Int) -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val isToday = selectedDateIso == FitnessRepository.todayIso()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = extras.cardSurface,
        border = BorderStroke(1.dp, extras.subtleBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { onShiftDays(-1) }) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous day")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (isToday) "Today" else selectedDateIso,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isToday) extras.accent else MaterialTheme.colorScheme.onSurface
                )
                if (isToday) {
                    Text(selectedDateIso, style = NumericSmallStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            IconButton(onClick = { onShiftDays(1) }, enabled = !isToday) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next day")
            }
        }
    }
}
