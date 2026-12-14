package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.DietPlanDayEntity
import com.example.data.local.FoodItemEntity
import com.example.data.local.SavedMealEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.FoodCategory
import com.example.data.model.MealType
import com.example.data.model.UnitConverter
import com.example.data.model.UnitSystem
import com.example.data.repository.MacroEstimate
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.KinetiqSquircleLarge
import com.example.ui.components.KinetiqSquircleMedium
import com.example.ui.components.KinetiqSquircleSmall
import com.example.ui.components.SegmentedPillBar
import com.example.ui.components.pressScaleClickable
import com.example.ui.icons.KinetiqIcons
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.theme.NumericMediumStyle
import com.example.ui.theme.NumericSmallStyle
import kotlin.math.roundToInt

private fun sanitizeDecimalInput(raw: String, maxLength: Int = 6): String =
    UnitConverter.sanitizeDecimalInput(raw, maxLength)

private fun sanitizeIntInput(raw: String, maxLength: Int = 5): String {
    val sb = StringBuilder(raw.length.coerceAtMost(maxLength))
    for (ch in raw) {
        if (sb.length >= maxLength) break
        val d = Character.digit(ch, 10)
        if (d in 0..9) sb.append(('0'.code + d).toChar())
    }
    return sb.toString()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFoodBottomSheet(
    mealType: MealType,
    foods: List<FoodItemEntity>,
    savedMeals: List<SavedMealEntity>,
    onLogFood: (FoodItemEntity, Double) -> Unit,
    onLogSavedMeal: (SavedMealEntity) -> Unit,
    onToggleFoodFavorite: (Long, Boolean) -> Unit,
    onOpenCreateCustomFood: () -> Unit,
    onDismiss: () -> Unit,
    initialTab: Int = 0,
    onQuickAddCalories: (label: String, calories: Int, proteinG: Double, carbsG: Double, fatG: Double) -> Unit = { _, _, _, _, _ -> }
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var sourceTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<FoodCategory?>(null) }
    var expandedFoodId by remember { mutableStateOf<Long?>(null) }
    var expandedQtyText by remember { mutableStateOf("1") }
    val sessionLoggedCounts = remember { mutableStateMapOf<Long, Int>() }

    // Quick kcal state
    var quickCaloriesText by remember { mutableStateOf("") }
    var quickLabel by remember { mutableStateOf("") }
    var quickProteinText by remember { mutableStateOf("") }
    var quickCarbsText by remember { mutableStateOf("") }
    var quickFatText by remember { mutableStateOf("") }

    val filteredFoods = remember(foods, search, selectedCategory) {
        val trimmed = search.trim()
        foods.filter { f ->
            val matchQuery = trimmed.isEmpty() || f.name.contains(trimmed, ignoreCase = true)
            val matchCat = selectedCategory == null || f.categoryEnum() == selectedCategory
            matchQuery && matchCat
        }.sortedWith(
            compareByDescending<FoodItemEntity> { it.isFavorite }
                .thenByDescending { it.usageCount }
                .thenByDescending { it.lastUsedAtMillis }
                .thenBy { it.name.lowercase() }
        )
    }

    val sortedSavedMeals = remember(savedMeals) {
        savedMeals.sortedWith(
            compareByDescending<SavedMealEntity> { it.isFavorite }
                .thenByDescending { it.usageCount }
                .thenByDescending { it.lastUsedAtMillis }
                .thenBy { it.name.lowercase() }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extras.cardSurface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Add to ${mealType.label}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (sessionLoggedCounts.isNotEmpty()) {
                        val totalQuickLogged = sessionLoggedCounts.values.sum()
                        Text(
                            text = "$totalQuickLogged item${if (totalQuickLogged > 1) "s" else ""} logged",
                            style = NumericSmallStyle,
                            color = extras.success
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TextButton(
                        onClick = onOpenCreateCustomFood,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp), tint = extras.accent)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Custom", color = extras.accent, fontWeight = FontWeight.SemiBold)
                    }
                    Surface(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .clip(KinetiqSquircleSmall)
                            .pressScaleClickable { onDismiss() },
                        shape = KinetiqSquircleSmall,
                        color = extras.cardSurfaceElevated,
                        border = BorderStroke(0.5.dp, extras.subtleBorder)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Done",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            SegmentedPillBar(
                options = listOf("Foods", "Saved Meals", "Quick kcal"),
                selectedIndex = sourceTab,
                onSelect = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    sourceTab = it
                },
                testTagPrefix = "add_food_source"
            )

            when (sourceTab) {
                0 -> {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = {
                            Text(
                                "Search ${foods.size} foods...",
                                color = extras.textMuted
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, null, tint = extras.textMuted)
                        },
                        trailingIcon = {
                            if (search.isNotEmpty()) {
                                IconButton(
                                    onClick = { search = "" },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = extras.textMuted)
                                }
                            }
                        },
                        singleLine = true,
                        shape = KinetiqSquircleMedium,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = extras.cardSurfaceElevated,
                            unfocusedContainerColor = extras.cardSurfaceElevated,
                            focusedBorderColor = extras.accent,
                            unfocusedBorderColor = extras.subtleBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FoodFilterPill(
                            label = "All",
                            selected = selectedCategory == null,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedCategory = null
                            }
                        )
                        FoodCategory.entries.forEach { cat ->
                            FoodFilterPill(
                                label = cat.label,
                                selected = selectedCategory == cat,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedCategory = if (selectedCategory == cat) null else cat
                                }
                            )
                        }
                    }

                    if (filteredFoods.isEmpty()) {
                        EmptyStateCard(
                            icon = KinetiqIcons.Nutrition,
                            title = "No Matching Foods",
                            subtitle = "Try another keyword or create a custom food entry.",
                            actionLabel = "Create Custom Food",
                            onAction = onOpenCreateCustomFood
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .heightIn(max = 480.dp),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filteredFoods, key = { it.id }) { food ->
                                val isExpanded = expandedFoodId == food.id
                                val loggedCount = sessionLoggedCounts[food.id] ?: 0
                                val borderCol = when {
                                    isExpanded -> extras.accent.copy(alpha = 0.55f)
                                    loggedCount > 0 -> extras.success.copy(alpha = 0.45f)
                                    else -> extras.subtleBorder
                                }

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(KinetiqSquircleMedium)
                                        .clickable {
                                            if (isExpanded) {
                                                expandedFoodId = null
                                            } else {
                                                expandedFoodId = food.id
                                                expandedQtyText = "1"
                                            }
                                        },
                                    shape = KinetiqSquircleMedium,
                                    color = extras.cardSurfaceElevated,
                                    border = BorderStroke(0.5.dp, borderCol)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = food.name,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                    if (food.usageCount > 0) {
                                                        Surface(
                                                            shape = RoundedCornerShape(6.dp),
                                                            color = extras.cardSurface,
                                                            border = BorderStroke(0.5.dp, extras.subtleBorder)
                                                        ) {
                                                            Text(
                                                                text = "Frequent",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = extras.textMuted,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = "${food.servingLabel} • P ${food.proteinG.toInt()}g • C ${food.carbsG.toInt()}g • F ${food.fatG.toInt()}g",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = extras.textMuted,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(8.dp))

                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = "${food.calories} kcal",
                                                    style = NumericSmallStyle,
                                                    color = extras.calories
                                                )
                                                if (loggedCount > 0) {
                                                    Text(
                                                        text = "+$loggedCount logged",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = extras.success
                                                    )
                                                }
                                            }

                                            IconButton(
                                                onClick = {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    onToggleFoodFavorite(food.id, food.isFavorite)
                                                },
                                                modifier = Modifier.size(40.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (food.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                    contentDescription = "Favorite food",
                                                    tint = if (food.isFavorite) extras.accent else extras.textMuted,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }

                                            // 1-tap + quick-log button (48.dp hit target)
                                            Surface(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .clip(KinetiqSquircleSmall)
                                                    .pressScaleClickable(scaleDown = 0.92f) {
                                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        onLogFood(food, 1.0)
                                                        sessionLoggedCounts[food.id] = (sessionLoggedCounts[food.id] ?: 0) + 1
                                                    }
                                                    .testTag("quick_log_food_${food.id}"),
                                                shape = KinetiqSquircleSmall,
                                                color = if (loggedCount > 0) extras.successContainer else extras.accentContainer,
                                                border = BorderStroke(
                                                    0.5.dp,
                                                    if (loggedCount > 0) extras.success.copy(alpha = 0.5f) else extras.accent.copy(alpha = 0.45f)
                                                )
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = if (loggedCount > 0) Icons.Rounded.Check else Icons.Rounded.Add,
                                                        contentDescription = "Quick log 1 serving of ${food.name}",
                                                        tint = if (loggedCount > 0) extras.success else extras.accent,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                        }

                                        AnimatedVisibility(
                                            visible = isExpanded,
                                            enter = expandVertically() + fadeIn(),
                                            exit = shrinkVertically() + fadeOut()
                                        ) {
                                            val qty = expandedQtyText.toDoubleOrNull()?.coerceIn(0.1, 30.0) ?: 1.0
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 10.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    listOf("0.5", "1", "1.5", "2").forEach { preset ->
                                                        val selected = expandedQtyText == preset
                                                        Surface(
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .height(40.dp)
                                                                .clip(KinetiqSquircleSmall)
                                                                .pressScaleClickable {
                                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                    expandedQtyText = preset
                                                                },
                                                            shape = KinetiqSquircleSmall,
                                                            color = if (selected) extras.accentContainer else extras.cardSurface,
                                                            border = BorderStroke(
                                                                0.5.dp,
                                                                if (selected) extras.accent else extras.subtleBorder
                                                            )
                                                        ) {
                                                            Box(contentAlignment = Alignment.Center) {
                                                                Text(
                                                                    text = "${preset}×",
                                                                    style = NumericSmallStyle,
                                                                    color = if (selected) extras.accent else MaterialTheme.colorScheme.onSurface
                                                                )
                                                            }
                                                        }
                                                    }
                                                }

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    OutlinedTextField(
                                                        value = expandedQtyText,
                                                        onValueChange = { expandedQtyText = sanitizeDecimalInput(it, 5) },
                                                        label = { Text("Servings") },
                                                        textStyle = NumericSmallStyle,
                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                        singleLine = true,
                                                        shape = KinetiqSquircleSmall,
                                                        modifier = Modifier.width(108.dp)
                                                    )
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = "${(food.calories * qty).roundToInt()} kcal",
                                                            style = NumericMediumStyle,
                                                            color = extras.calories
                                                        )
                                                        Text(
                                                            text = "P ${(food.proteinG * qty).roundToInt()}g • C ${(food.carbsG * qty).roundToInt()}g • F ${(food.fatG * qty).roundToInt()}g",
                                                            style = NumericSmallStyle,
                                                            color = extras.textMuted
                                                        )
                                                    }
                                                    Button(
                                                        onClick = {
                                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            onLogFood(food, qty)
                                                            sessionLoggedCounts[food.id] = (sessionLoggedCounts[food.id] ?: 0) + 1
                                                            expandedFoodId = null
                                                        },
                                                        modifier = Modifier.height(48.dp),
                                                        shape = KinetiqSquircleSmall,
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = extras.accent,
                                                            contentColor = extras.onAccent
                                                        )
                                                    ) {
                                                        Text("Log", fontWeight = FontWeight.Bold)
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

                1 -> {
                    if (sortedSavedMeals.isEmpty()) {
                        EmptyStateCard(
                            icon = KinetiqIcons.Nutrition,
                            title = "No Saved Meals",
                            subtitle = "Create recipes in the Recipes tab for instant 1-tap logging."
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .heightIn(max = 480.dp),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(sortedSavedMeals, key = { it.id }) { meal ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(KinetiqSquircleMedium)
                                        .pressScaleClickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onLogSavedMeal(meal)
                                            onDismiss()
                                        },
                                    shape = KinetiqSquircleMedium,
                                    color = extras.cardSurfaceElevated,
                                    border = BorderStroke(0.5.dp, extras.subtleBorder)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = meal.name,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                if (meal.usageCount > 0) {
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = extras.accentContainer
                                                    ) {
                                                        Text(
                                                            text = "${meal.usageCount}×",
                                                            style = NumericSmallStyle,
                                                            color = extras.accent,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            if (meal.ingredientsSummary.isNotBlank()) {
                                                Text(
                                                    text = meal.ingredientsSummary,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = extras.textMuted,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "${meal.totalCalories} kcal • P ${meal.totalProteinG.toInt()}g • C ${meal.totalCarbsG.toInt()}g • F ${meal.totalFatG.toInt()}g",
                                                style = NumericSmallStyle,
                                                color = extras.calories
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Surface(
                                            modifier = Modifier.size(48.dp),
                                            shape = KinetiqSquircleSmall,
                                            color = extras.accentContainer,
                                            border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.45f))
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Add,
                                                    contentDescription = "Log ${meal.name}",
                                                    tint = extras.accent,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    val calVal = quickCaloriesText.toIntOrNull() ?: 0
                    val canLog = calVal > 0

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "QUICK PRESETS",
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.textMuted
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(150, 300, 500).forEach { preset ->
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(KinetiqSquircleSmall)
                                        .pressScaleClickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val current = quickCaloriesText.toIntOrNull() ?: 0
                                            quickCaloriesText = (current + preset).coerceAtMost(9999).toString()
                                        },
                                    shape = KinetiqSquircleSmall,
                                    color = extras.cardSurfaceElevated,
                                    border = BorderStroke(0.5.dp, extras.subtleBorder)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "+$preset kcal",
                                            style = NumericSmallStyle,
                                            color = extras.accent
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = quickCaloriesText,
                            onValueChange = { quickCaloriesText = sanitizeIntInput(it, 4) },
                            label = { Text("Calories (kcal) *") },
                            placeholder = { Text("e.g. 420") },
                            textStyle = NumericMediumStyle,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            trailingIcon = {
                                if (quickCaloriesText.isNotEmpty()) {
                                    IconButton(onClick = { quickCaloriesText = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear calories")
                                    }
                                }
                            },
                            shape = KinetiqSquircleMedium,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = extras.cardSurfaceElevated,
                                unfocusedContainerColor = extras.cardSurfaceElevated,
                                focusedBorderColor = extras.accent,
                                unfocusedBorderColor = extras.subtleBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = quickLabel,
                            onValueChange = { quickLabel = it },
                            label = { Text("Label (optional)") },
                            placeholder = { Text("Quick Entry") },
                            singleLine = true,
                            shape = KinetiqSquircleMedium,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = extras.cardSurfaceElevated,
                                unfocusedContainerColor = extras.cardSurfaceElevated,
                                focusedBorderColor = extras.accent,
                                unfocusedBorderColor = extras.subtleBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = quickProteinText,
                                onValueChange = { quickProteinText = sanitizeDecimalInput(it, 5) },
                                label = {
                                    Text(
                                        text = "Protein (g)",
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                textStyle = NumericSmallStyle,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                shape = KinetiqSquircleSmall,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = quickCarbsText,
                                onValueChange = { quickCarbsText = sanitizeDecimalInput(it, 5) },
                                label = {
                                    Text(
                                        text = "Carbs (g)",
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                textStyle = NumericSmallStyle,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                shape = KinetiqSquircleSmall,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = quickFatText,
                                onValueChange = { quickFatText = sanitizeDecimalInput(it, 5) },
                                label = {
                                    Text(
                                        text = "Fat (g)",
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                textStyle = NumericSmallStyle,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                shape = KinetiqSquircleSmall,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onQuickAddCalories(
                                    quickLabel.trim().ifBlank { "Quick Entry" },
                                    calVal,
                                    quickProteinText.toDoubleOrNull() ?: 0.0,
                                    quickCarbsText.toDoubleOrNull() ?: 0.0,
                                    quickFatText.toDoubleOrNull() ?: 0.0
                                )
                                onDismiss()
                            },
                            enabled = canLog,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = KinetiqSquircleMedium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extras.accent,
                                contentColor = extras.onAccent,
                                disabledContainerColor = extras.cardSurfaceElevated,
                                disabledContentColor = extras.textMuted
                            )
                        ) {
                            Text(
                                text = if (canLog) "Log $calVal kcal to ${mealType.label}" else "Log Calories",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FoodFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    Surface(
        modifier = Modifier
            .defaultMinSize(minHeight = 38.dp)
            .clip(KinetiqSquircleSmall)
            .pressScaleClickable(scaleDown = 0.96f, onClick = onClick),
        shape = KinetiqSquircleSmall,
        color = if (selected) extras.accentContainer else extras.cardSurfaceElevated,
        border = BorderStroke(0.5.dp, if (selected) extras.accent else extras.subtleBorder)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
fun CustomFoodDialog(
    onSave: (FoodItemEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    var name by remember { mutableStateOf("") }
    var serving by remember { mutableStateOf("100 g") }
    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(FoodCategory.MEAL) }

    val canSave = name.isNotBlank() && (calories.toIntOrNull() ?: -1) >= 0 && calories.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = extras.cardSurfaceElevated,
        shape = KinetiqSquircleLarge,
        title = { Text("Create Custom Food", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Food Name") },
                    singleLine = true,
                    shape = KinetiqSquircleSmall,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = serving,
                    onValueChange = { serving = it },
                    label = { Text("Serving Size (e.g., 1 bowl, 100 g)") },
                    singleLine = true,
                    shape = KinetiqSquircleSmall,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FoodCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                category = cat
                            },
                            label = { Text(cat.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = extras.accentContainer,
                                selectedLabelColor = extras.accent
                            )
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = calories,
                        onValueChange = { calories = sanitizeIntInput(it, 5) },
                        label = { Text("kcal") },
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = protein,
                        onValueChange = { protein = sanitizeDecimalInput(it, 5) },
                        label = { Text("Prot (g)") },
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = carbs,
                        onValueChange = { carbs = sanitizeDecimalInput(it, 5) },
                        label = { Text("Carbs (g)") },
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = sanitizeDecimalInput(it, 5) },
                        label = { Text("Fat (g)") },
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val calVal = calories.toIntOrNull() ?: 0
                    if (name.isNotBlank() && calVal >= 0) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSave(
                            FoodItemEntity(
                                name = name.trim(),
                                category = category.name,
                                servingLabel = serving.trim().ifBlank { "1 serving" },
                                calories = calVal,
                                proteinG = protein.toDoubleOrNull() ?: 0.0,
                                carbsG = carbs.toDoubleOrNull() ?: 0.0,
                                fatG = fat.toDoubleOrNull() ?: 0.0,
                                isCustom = true
                            )
                        )
                    }
                },
                enabled = canSave,
                shape = KinetiqSquircleSmall,
                colors = ButtonDefaults.buttonColors(
                    containerColor = extras.accent,
                    contentColor = extras.onAccent
                )
            ) { Text("Save Food", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun CreateRecipeDialog(
    onSave: (SavedMealEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    var name by remember { mutableStateOf("") }
    var mealType by remember { mutableStateOf(MealType.LUNCH) }
    var ingredients by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = extras.cardSurfaceElevated,
        shape = KinetiqSquircleLarge,
        title = { Text("Save Meal / Recipe", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Meal / Recipe Name") },
                    singleLine = true,
                    shape = KinetiqSquircleSmall,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MealType.entries.forEach { mt ->
                        FilterChip(
                            selected = mealType == mt,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                mealType = mt
                            },
                            label = { Text(mt.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = extras.accentContainer,
                                selectedLabelColor = extras.accent
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = ingredients,
                    onValueChange = { ingredients = it },
                    label = { Text("Ingredients (e.g., 150g chicken, 200g rice)") },
                    maxLines = 2,
                    shape = KinetiqSquircleSmall,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = calories,
                        onValueChange = { calories = sanitizeIntInput(it, 5) },
                        label = { Text("kcal") },
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = protein,
                        onValueChange = { protein = sanitizeDecimalInput(it, 5) },
                        label = { Text("Prot (g)") },
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = carbs,
                        onValueChange = { carbs = sanitizeDecimalInput(it, 5) },
                        label = { Text("Carbs (g)") },
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = sanitizeDecimalInput(it, 5) },
                        label = { Text("Fat (g)") },
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSave(
                            SavedMealEntity(
                                name = name.trim(),
                                mealType = mealType.name,
                                ingredientsSummary = ingredients.trim(),
                                totalCalories = calories.toIntOrNull() ?: 0,
                                totalProteinG = protein.toDoubleOrNull() ?: 0.0,
                                totalCarbsG = carbs.toDoubleOrNull() ?: 0.0,
                                totalFatG = fat.toDoubleOrNull() ?: 0.0
                            )
                        )
                    }
                },
                enabled = name.isNotBlank(),
                shape = KinetiqSquircleSmall,
                colors = ButtonDefaults.buttonColors(
                    containerColor = extras.accent,
                    contentColor = extras.onAccent
                )
            ) { Text("Save Recipe", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun NutritionTargetsDialog(
    profile: UserProfileEntity,
    recommended: MacroEstimate,
    onSave: (calories: Int, protein: Int, carbs: Int, fat: Int, waterMl: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    val unitSystem = profile.unitEnum()
    val isMetric = unitSystem == UnitSystem.METRIC
    var cals by remember { mutableStateOf(profile.dailyCalorieTarget.toString()) }
    var prot by remember { mutableStateOf(profile.proteinTargetG.toString()) }
    var carbs by remember { mutableStateOf(profile.carbsTargetG.toString()) }
    var fat by remember { mutableStateOf(profile.fatTargetG.toString()) }
    var water by remember(unitSystem, profile.waterTargetMl) {
        val displayVal = if (isMetric) profile.waterTargetMl else (profile.waterTargetMl * UnitConverter.ML_TO_OZ).roundToInt()
        mutableStateOf(displayVal.toString())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = extras.cardSurfaceElevated,
        shape = KinetiqSquircleLarge,
        title = { Text("Daily Nutrition Targets", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = KinetiqSquircleSmall,
                    color = extras.accentContainer,
                    border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Estimated for ${profile.goalEnum().label}",
                                style = MaterialTheme.typography.labelMedium,
                                color = extras.accent
                            )
                            Text(
                                text = "${recommended.calories} kcal • P${recommended.proteinG}g C${recommended.carbsG}g F${recommended.fatG}g",
                                style = NumericSmallStyle,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        TextButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                cals = recommended.calories.toString()
                                prot = recommended.proteinG.toString()
                                carbs = recommended.carbsG.toString()
                                fat = recommended.fatG.toString()
                            },
                            modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                        ) {
                            Text("Apply", color = extras.accent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                OutlinedTextField(
                    value = cals,
                    onValueChange = { cals = sanitizeIntInput(it, 4) },
                    label = { Text("Daily Calories (kcal)") },
                    textStyle = NumericSmallStyle,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = KinetiqSquircleSmall,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = prot,
                        onValueChange = { prot = sanitizeIntInput(it, 4) },
                        label = { Text("Protein (g)") },
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = carbs,
                        onValueChange = { carbs = sanitizeIntInput(it, 4) },
                        label = { Text("Carbs (g)") },
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = sanitizeIntInput(it, 4) },
                        label = { Text("Fat (g)") },
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = water,
                    onValueChange = { water = sanitizeIntInput(it, 4) },
                    label = { Text("Daily Water Goal (${unitSystem.volumeUnit})") },
                    textStyle = NumericSmallStyle,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = KinetiqSquircleSmall,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = stringResource(R.string.disclaimer_nutrition),
                    style = MaterialTheme.typography.bodySmall,
                    color = extras.textMuted
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    val resolvedWaterMl = water.toIntOrNull()?.let { rawVal ->
                        if (isMetric) rawVal else (rawVal / UnitConverter.ML_TO_OZ).roundToInt()
                    }?.coerceIn(500, 8000) ?: profile.waterTargetMl
                    onSave(
                        cals.toIntOrNull()?.coerceIn(1000, 8000) ?: profile.dailyCalorieTarget,
                        prot.toIntOrNull()?.coerceIn(30, 500) ?: profile.proteinTargetG,
                        carbs.toIntOrNull()?.coerceIn(20, 900) ?: profile.carbsTargetG,
                        fat.toIntOrNull()?.coerceIn(20, 300) ?: profile.fatTargetG,
                        resolvedWaterMl
                    )
                },
                shape = KinetiqSquircleSmall,
                colors = ButtonDefaults.buttonColors(
                    containerColor = extras.accent,
                    contentColor = extras.onAccent
                ),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("save_nutrition_targets_btn")
            ) { Text("Save Targets", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun EditDietPlanMealDialog(
    dayOfWeek: Int,
    mealType: MealType,
    existing: DietPlanDayEntity?,
    savedMeals: List<SavedMealEntity>,
    onSave: (DietPlanDayEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    var title by remember { mutableStateOf(existing?.mealTitle ?: "") }
    var ingredients by remember { mutableStateOf(existing?.ingredientsSummary ?: "") }
    var calories by remember { mutableStateOf((existing?.calories ?: 450).toString()) }
    var protein by remember { mutableStateOf((existing?.proteinG?.toInt() ?: 35).toString()) }
    var carbs by remember { mutableStateOf((existing?.carbsG?.toInt() ?: 45).toString()) }
    var fat by remember { mutableStateOf((existing?.fatG?.toInt() ?: 14).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = extras.cardSurfaceElevated,
        shape = KinetiqSquircleLarge,
        title = { Text("Plan ${mealType.label}", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (savedMeals.isNotEmpty()) {
                    Text("Quick-fill from Saved Meals", style = MaterialTheme.typography.labelMedium, color = extras.accent)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        savedMeals.forEach { sm ->
                            FilterChip(
                                selected = title == sm.name,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    title = sm.name
                                    ingredients = sm.ingredientsSummary
                                    calories = sm.totalCalories.toString()
                                    protein = sm.totalProteinG.toInt().toString()
                                    carbs = sm.totalCarbsG.toInt().toString()
                                    fat = sm.totalFatG.toInt().toString()
                                },
                                label = { Text(sm.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = extras.accentContainer,
                                    selectedLabelColor = extras.accent
                                )
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Meal Name") },
                    singleLine = true,
                    shape = KinetiqSquircleSmall,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ingredients,
                    onValueChange = { ingredients = it },
                    label = { Text("Ingredients") },
                    maxLines = 2,
                    shape = KinetiqSquircleSmall,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = calories,
                        onValueChange = { calories = sanitizeIntInput(it, 5) },
                        label = { Text("kcal") },
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = protein,
                        onValueChange = { protein = sanitizeDecimalInput(it, 5) },
                        label = { Text("P(g)") },
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = carbs,
                        onValueChange = { carbs = sanitizeDecimalInput(it, 5) },
                        label = { Text("C(g)") },
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = sanitizeDecimalInput(it, 5) },
                        label = { Text("F(g)") },
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSave(
                            DietPlanDayEntity(
                                id = "${dayOfWeek}_${mealType.name}",
                                dayOfWeek = dayOfWeek,
                                mealType = mealType.name,
                                mealTitle = title.trim(),
                                ingredientsSummary = ingredients.trim(),
                                calories = calories.toIntOrNull() ?: 0,
                                proteinG = protein.toDoubleOrNull() ?: 0.0,
                                carbsG = carbs.toDoubleOrNull() ?: 0.0,
                                fatG = fat.toDoubleOrNull() ?: 0.0
                            )
                        )
                    }
                },
                enabled = title.isNotBlank(),
                shape = KinetiqSquircleSmall,
                colors = ButtonDefaults.buttonColors(
                    containerColor = extras.accent,
                    contentColor = extras.onAccent
                )
            ) { Text("Save Meal", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
