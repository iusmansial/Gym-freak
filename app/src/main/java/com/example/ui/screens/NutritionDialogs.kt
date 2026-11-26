package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.DietPlanDayEntity
import com.example.data.local.FoodItemEntity
import com.example.data.local.SavedMealEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.FoodCategory
import com.example.data.model.MealType
import com.example.data.repository.MacroEstimate
import com.example.ui.components.SegmentedPillBar
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.theme.NumericSmallStyle
import kotlin.math.roundToInt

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
    onDismiss: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var sourceTab by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<FoodCategory?>(null) }
    var selectedFoodForQty by remember { mutableStateOf<FoodItemEntity?>(null) }

    val filteredFoods = remember(foods, search, selectedCategory) {
        foods.filter { f ->
            val matchQuery = search.isBlank() || f.name.contains(search, ignoreCase = true)
            val matchCat = selectedCategory == null || f.categoryEnum() == selectedCategory
            matchQuery && matchCat
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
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
                Text("Add to ${mealType.label}", style = MaterialTheme.typography.headlineSmall)
                TextButton(onClick = onOpenCreateCustomFood) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp), tint = extras.accent)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Custom Food", color = extras.accent)
                }
            }

            SegmentedPillBar(
                options = listOf("Food Database", "Saved Meals"),
                selectedIndex = sourceTab,
                onSelect = { sourceTab = it },
                testTagPrefix = "add_food_source"
            )

            if (sourceTab == 0) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search ${foods.size} offline foods...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All") }
                    )
                    FoodCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text(cat.label) }
                        )
                    }
                }
                LazyColumn(
                    modifier = Modifier.height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredFoods, key = { it.id }) { food ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedFoodForQty = food },
                            shape = RoundedCornerShape(14.dp),
                            color = extras.cardSurfaceElevated,
                            border = BorderStroke(1.dp, extras.subtleBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(food.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${food.servingLabel} • P ${food.proteinG.toInt()}g • C ${food.carbsG.toInt()}g • F ${food.fatG.toInt()}g",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    "${food.calories} kcal",
                                    style = NumericSmallStyle,
                                    color = extras.calories
                                )
                                IconButton(
                                    onClick = { onToggleFoodFavorite(food.id, food.isFavorite) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = if (food.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "Favorite food",
                                        tint = if (food.isFavorite) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(savedMeals, key = { it.id }) { meal ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onLogSavedMeal(meal)
                                    onDismiss()
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = extras.cardSurfaceElevated
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(meal.name, style = MaterialTheme.typography.titleMedium)
                                    Text("${meal.totalCalories} kcal", style = NumericSmallStyle, color = extras.calories)
                                }
                                if (meal.ingredientsSummary.isNotBlank()) {
                                    Text(
                                        meal.ingredientsSummary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "P ${meal.totalProteinG.toInt()}g • C ${meal.totalCarbsG.toInt()}g • F ${meal.totalFatG.toInt()}g",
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

    if (selectedFoodForQty != null) {
        val food = selectedFoodForQty!!
        var qtyText by remember(food.id) { mutableStateOf("1") }
        val qty = qtyText.toDoubleOrNull()?.coerceIn(0.1, 30.0) ?: 1.0

        AlertDialog(
            onDismissRequest = { selectedFoodForQty = null },
            title = { Text(food.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "1 serving = ${food.servingLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { raw -> qtyText = raw.filter { it.isDigit() || it == '.' }.take(5) },
                        label = { Text("Servings") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("0.5", "1", "1.5", "2").forEach { preset ->
                            FilterChip(
                                selected = qtyText == preset,
                                onClick = { qtyText = preset },
                                label = { Text("${preset}×") }
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = extras.cardSurfaceElevated
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                "${(food.calories * qty).roundToInt()} kcal",
                                style = MaterialTheme.typography.titleMedium,
                                color = extras.calories
                            )
                            Text(
                                "Protein ${(food.proteinG * qty).roundToInt()}g • Carbs ${(food.carbsG * qty).roundToInt()}g • Fat ${(food.fatG * qty).roundToInt()}g",
                                style = NumericSmallStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onLogFood(food, qty)
                        selectedFoodForQty = null
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = extras.accent, contentColor = extras.onAccent)
                ) { Text("Log Food", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { selectedFoodForQty = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun CustomFoodDialog(
    onSave: (FoodItemEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    var name by remember { mutableStateOf("") }
    var serving by remember { mutableStateOf("100 g") }
    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(FoodCategory.MEAL) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Custom Food") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Food Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = serving,
                    onValueChange = { serving = it },
                    label = { Text("Serving Size (e.g., 1 bowl, 100 g)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FoodCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = calories,
                        onValueChange = { calories = it.filter { c -> c.isDigit() } },
                        label = { Text("kcal") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = protein,
                        onValueChange = { protein = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Prot(g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = carbs,
                        onValueChange = { carbs = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Carbs(g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Fat(g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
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
                colors = ButtonDefaults.buttonColors(containerColor = extras.accent, contentColor = extras.onAccent)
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
    var name by remember { mutableStateOf("") }
    var mealType by remember { mutableStateOf(MealType.LUNCH) }
    var ingredients by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Save Meal / Recipe") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Meal / Recipe Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MealType.entries.forEach { mt ->
                        FilterChip(
                            selected = mealType == mt,
                            onClick = { mealType = mt },
                            label = { Text(mt.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = ingredients,
                    onValueChange = { ingredients = it },
                    label = { Text("Ingredients (e.g., 150g chicken, 200g rice)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = calories,
                        onValueChange = { calories = it.filter { c -> c.isDigit() } },
                        label = { Text("kcal") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = protein,
                        onValueChange = { protein = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Prot(g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = carbs,
                        onValueChange = { carbs = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Carbs(g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Fat(g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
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
                colors = ButtonDefaults.buttonColors(containerColor = extras.accent, contentColor = extras.onAccent)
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
    var cals by remember { mutableStateOf(profile.dailyCalorieTarget.toString()) }
    var prot by remember { mutableStateOf(profile.proteinTargetG.toString()) }
    var carbs by remember { mutableStateOf(profile.carbsTargetG.toString()) }
    var fat by remember { mutableStateOf(profile.fatTargetG.toString()) }
    var water by remember { mutableStateOf(profile.waterTargetMl.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Daily Nutrition Targets") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = extras.accentContainer
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Estimated for ${profile.goalEnum().label}", style = MaterialTheme.typography.labelMedium, color = extras.accent)
                            Text(
                                "${recommended.calories} kcal • P${recommended.proteinG}g C${recommended.carbsG}g F${recommended.fatG}g",
                                style = NumericSmallStyle
                            )
                        }
                        TextButton(onClick = {
                            cals = recommended.calories.toString()
                            prot = recommended.proteinG.toString()
                            carbs = recommended.carbsG.toString()
                            fat = recommended.fatG.toString()
                        }) {
                            Text("Apply", color = extras.accent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                OutlinedTextField(
                    value = cals,
                    onValueChange = { cals = it.filter { c -> c.isDigit() } },
                    label = { Text("Daily Calories (kcal)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = prot,
                        onValueChange = { prot = it.filter { c -> c.isDigit() } },
                        label = { Text("Protein (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = carbs,
                        onValueChange = { carbs = it.filter { c -> c.isDigit() } },
                        label = { Text("Carbs (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = it.filter { c -> c.isDigit() } },
                        label = { Text("Fat (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = water,
                    onValueChange = { water = it.filter { c -> c.isDigit() } },
                    label = { Text("Daily Water Goal (ml)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = stringResource(R.string.disclaimer_nutrition),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        cals.toIntOrNull()?.coerceIn(1000, 8000) ?: profile.dailyCalorieTarget,
                        prot.toIntOrNull()?.coerceIn(30, 500) ?: profile.proteinTargetG,
                        carbs.toIntOrNull()?.coerceIn(20, 900) ?: profile.carbsTargetG,
                        fat.toIntOrNull()?.coerceIn(20, 300) ?: profile.fatTargetG,
                        water.toIntOrNull()?.coerceIn(500, 8000) ?: profile.waterTargetMl
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = extras.accent, contentColor = extras.onAccent),
                modifier = Modifier.testTag("save_nutrition_targets_btn")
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
    var title by remember { mutableStateOf(existing?.mealTitle ?: "") }
    var ingredients by remember { mutableStateOf(existing?.ingredientsSummary ?: "") }
    var calories by remember { mutableStateOf((existing?.calories ?: 450).toString()) }
    var protein by remember { mutableStateOf((existing?.proteinG?.toInt() ?: 35).toString()) }
    var carbs by remember { mutableStateOf((existing?.carbsG?.toInt() ?: 45).toString()) }
    var fat by remember { mutableStateOf((existing?.fatG?.toInt() ?: 14).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Plan ${mealType.label}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                    title = sm.name
                                    ingredients = sm.ingredientsSummary
                                    calories = sm.totalCalories.toString()
                                    protein = sm.totalProteinG.toInt().toString()
                                    carbs = sm.totalCarbsG.toInt().toString()
                                    fat = sm.totalFatG.toInt().toString()
                                },
                                label = { Text(sm.name) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Meal Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ingredients,
                    onValueChange = { ingredients = it },
                    label = { Text("Ingredients") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = calories,
                        onValueChange = { calories = it.filter { c -> c.isDigit() } },
                        label = { Text("kcal") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = protein,
                        onValueChange = { protein = it.filter { c -> c.isDigit() } },
                        label = { Text("P(g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = carbs,
                        onValueChange = { carbs = it.filter { c -> c.isDigit() } },
                        label = { Text("C(g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = it.filter { c -> c.isDigit() } },
                        label = { Text("F(g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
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
                colors = ButtonDefaults.buttonColors(containerColor = extras.accent, contentColor = extras.onAccent)
            ) { Text("Save Meal", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
