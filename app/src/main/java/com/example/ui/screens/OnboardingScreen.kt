package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SeedData
import com.example.data.local.UserProfileEntity
import com.example.data.model.ActivityLevel
import com.example.data.model.EquipmentAccess
import com.example.data.model.ExperienceLevel
import com.example.data.model.FitnessGoal
import com.example.data.model.ThemeMode
import com.example.data.model.UnitConverter
import com.example.data.model.UnitSystem
import com.example.data.repository.MacroEstimate
import com.example.ui.components.KinetiqCard
import com.example.ui.components.KinetiqHeroCard
import com.example.ui.components.KinetiqSquircleLarge
import com.example.ui.components.KinetiqSquircleMedium
import com.example.ui.components.KinetiqSquircleSmall
import com.example.ui.components.pressScaleClickable
import com.example.ui.theme.AlabasterAccent
import com.example.ui.theme.AlabasterCanvas
import com.example.ui.theme.AlabasterElevated
import com.example.ui.theme.AlabasterGreen
import com.example.ui.theme.AlabasterSurface
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.theme.NumericLargeStyle
import com.example.ui.theme.NumericMediumStyle
import com.example.ui.theme.NumericSmallStyle
import com.example.ui.theme.ObsidianVoltAccent
import com.example.ui.theme.ObsidianVoltCanvas
import com.example.ui.theme.ObsidianVoltElevated
import com.example.ui.theme.ObsidianVoltGreen
import com.example.ui.theme.ObsidianVoltSurface
import com.example.ui.theme.PrimaryInkDark
import com.example.ui.theme.PrimaryInkLight
import java.util.Locale
import kotlin.math.roundToInt

private const val TOTAL_STEPS = 4

private data class OnboardingSwatchPalette(
    val canvas: Color,
    val surface: Color,
    val elevated: Color,
    val accent: Color,
    val onAccent: Color,
    val secondary: Color,
    val ink: Color
)

private fun onboardingSwatchFor(mode: ThemeMode, systemDark: Boolean): OnboardingSwatchPalette {
    val resolved = if (mode == ThemeMode.SYSTEM) {
        if (systemDark) ThemeMode.OBSIDIAN_VOLT else ThemeMode.LIGHT
    } else {
        mode
    }
    return when (resolved) {
        ThemeMode.LIGHT -> OnboardingSwatchPalette(
            canvas = AlabasterCanvas,
            surface = AlabasterSurface,
            elevated = AlabasterElevated,
            accent = AlabasterAccent,
            onAccent = Color.White,
            secondary = AlabasterGreen,
            ink = PrimaryInkLight
        )
        ThemeMode.OBSIDIAN_VOLT, ThemeMode.SYSTEM -> OnboardingSwatchPalette(
            canvas = ObsidianVoltCanvas,
            surface = ObsidianVoltSurface,
            elevated = ObsidianVoltElevated,
            accent = ObsidianVoltAccent,
            onAccent = ObsidianVoltCanvas,
            secondary = ObsidianVoltGreen,
            ink = PrimaryInkDark
        )
    }
}

private fun sanitizeDecimal(raw: String, maxLen: Int = 6): String {
    var hasDot = false
    val sb = StringBuilder()
    for (ch in raw) {
        if (ch.isDigit()) {
            sb.append(ch)
        } else if (ch == '.' && !hasDot) {
            hasDot = true
            sb.append(ch)
        }
        if (sb.length >= maxLen) break
    }
    return sb.toString()
}

private fun formatHeightForInput(cm: Double, unitSystem: UnitSystem): String {
    val v = if (unitSystem == UnitSystem.METRIC) cm else cm * UnitConverter.CM_TO_IN
    return if (v % 1.0 == 0.0) v.toInt().toString() else String.format(Locale.US, "%.1f", v)
}

private fun formatWeightForInput(kg: Double, unitSystem: UnitSystem): String {
    val v = UnitConverter.displayWeightValue(kg, unitSystem)
    return if (v % 1.0 == 0.0) v.toInt().toString() else String.format(Locale.US, "%.1f", v)
}

@Composable
fun OnboardingScreen(
    initialProfile: UserProfileEntity,
    onSetThemeMode: (ThemeMode) -> Unit,
    onCalculateTargets: (age: Int, isMale: Boolean, heightCm: Double, weightKg: Double, activity: ActivityLevel, goal: FitnessGoal) -> MacroEstimate,
    onComplete: (updatedProfile: UserProfileEntity, recommendedTemplateId: String?) -> Unit,
    onSkip: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    val systemDark = isSystemInDarkTheme()

    var currentStep by remember { mutableIntStateOf(0) }
    var showPrivacySheet by remember { mutableStateOf(false) }

    // Step 1: Identity, Theme & Units
    var nameInput by remember {
        mutableStateOf(if (initialProfile.name == "Athlete") "" else initialProfile.name)
    }
    var selectedTheme by remember(initialProfile.themeMode) {
        mutableStateOf(initialProfile.themeEnum())
    }
    var unitSystem by remember { mutableStateOf(initialProfile.unitEnum()) }

    // Step 2: Training Goal, Experience, Equipment, Days/Week
    var selectedGoal by remember { mutableStateOf(initialProfile.goalEnum()) }
    var selectedExperience by remember { mutableStateOf(initialProfile.experienceEnum()) }
    var selectedEquipment by remember { mutableStateOf(initialProfile.equipmentAccessEnum()) }
    var daysPerWeek by remember { mutableIntStateOf(4) }

    // Step 3: Body Metrics & Nutrition Plan
    var isMale by remember { mutableStateOf(initialProfile.isMale) }
    var ageText by remember { mutableStateOf(initialProfile.age.toString()) }
    var heightCmCanonical by remember { mutableStateOf(initialProfile.heightCm) }
    var weightKgCanonical by remember { mutableStateOf(initialProfile.currentWeightKg) }
    var heightText by remember(unitSystem) {
        mutableStateOf(formatHeightForInput(heightCmCanonical, unitSystem))
    }
    var weightText by remember(unitSystem) {
        mutableStateOf(formatWeightForInput(weightKgCanonical, unitSystem))
    }
    var selectedActivity by remember { mutableStateOf(initialProfile.activityEnum()) }

    // Step 4: Program Templates
    val templates = remember { SeedData.programTemplates() }
    val recommendedTemplateId = remember(selectedGoal, selectedExperience, selectedEquipment, daysPerWeek) {
        SeedData.recommendTemplateId(selectedGoal, selectedExperience, selectedEquipment, daysPerWeek)
    }
    var manualTemplateId by remember(selectedGoal, selectedExperience, selectedEquipment, daysPerWeek) {
        mutableStateOf<String?>(null)
    }
    val activeTemplateId = manualTemplateId ?: recommendedTemplateId
    val activeTemplate = remember(templates, activeTemplateId) {
        templates.firstOrNull { it.id == activeTemplateId } ?: templates.first()
    }

    val safeAge = ageText.toIntOrNull()?.coerceIn(13, 100) ?: initialProfile.age
    val safeHeightCm = heightCmCanonical.coerceIn(100.0, 250.0)
    val safeWeightKg = weightKgCanonical.coerceIn(30.0, 300.0)

    val liveMacroEstimate = remember(
        safeAge,
        isMale,
        safeHeightCm,
        safeWeightKg,
        selectedActivity,
        selectedGoal
    ) {
        onCalculateTargets(safeAge, isMale, safeHeightCm, safeWeightKg, selectedActivity, selectedGoal)
    }
    val estimatedWaterMl = remember(safeWeightKg) {
        (safeWeightKg * 35.0).roundToInt().coerceIn(1800, 4500)
    }

    BackHandler(enabled = currentStep > 0) {
        currentStep = (currentStep - 1).coerceAtLeast(0)
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("onboarding_screen"),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            OnboardingHeader(
                currentStep = currentStep,
                totalSteps = TOTAL_STEPS,
                onBack = {
                    if (currentStep > 0) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        currentStep--
                    }
                },
                onSkip = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSkip()
                }
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding(),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(0.5.dp, extras.subtleBorder)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    if (currentStep < TOTAL_STEPS - 1) {
                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                currentStep++
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("onboarding_next_btn"),
                            shape = KinetiqSquircleMedium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extras.accent,
                                contentColor = extras.onAccent
                            )
                        ) {
                            Text(
                                text = "Continue",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                val updated = initialProfile.copy(
                                    id = 1,
                                    name = nameInput.trim().ifBlank { "Athlete" },
                                    age = safeAge,
                                    isMale = isMale,
                                    heightCm = safeHeightCm,
                                    currentWeightKg = safeWeightKg,
                                    goal = selectedGoal.name,
                                    activityLevel = selectedActivity.name,
                                    unitSystem = unitSystem.name,
                                    themeMode = selectedTheme.name,
                                    experienceLevel = selectedExperience.name,
                                    equipmentAccess = selectedEquipment.name,
                                    dailyCalorieTarget = liveMacroEstimate.calories,
                                    proteinTargetG = liveMacroEstimate.proteinG,
                                    carbsTargetG = liveMacroEstimate.carbsG,
                                    fatTargetG = liveMacroEstimate.fatG,
                                    waterTargetMl = estimatedWaterMl,
                                    hasCompletedOnboarding = true
                                )
                                onComplete(updated, activeTemplate.id)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("onboarding_complete_btn"),
                            shape = KinetiqSquircleMedium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extras.accent,
                                contentColor = extras.onAccent
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RocketLaunch,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Launch My Plan",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = currentStep,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            transitionSpec = {
                val forward = targetState >= initialState
                (slideInHorizontally(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) { fullWidth -> if (forward) fullWidth / 4 else -fullWidth / 4 } + fadeIn())
                    .togetherWith(
                        slideOutHorizontally { fullWidth -> if (forward) -fullWidth / 4 else fullWidth / 4 } + fadeOut()
                    )
            },
            label = "onboarding_step"
        ) { step ->
            when (step) {
                0 -> OnboardingStepIdentity(
                    nameInput = nameInput,
                    onNameChange = { nameInput = it.take(32) },
                    unitSystem = unitSystem,
                    onSelectUnit = { next ->
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        unitSystem = next
                    },
                    selectedTheme = selectedTheme,
                    systemDark = systemDark,
                    onSelectTheme = { mode ->
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedTheme = mode
                        onSetThemeMode(mode)
                    },
                    onOpenPrivacy = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showPrivacySheet = true
                    }
                )

                1 -> OnboardingStepGoalAndExperience(
                    selectedGoal = selectedGoal,
                    onSelectGoal = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedGoal = it
                    },
                    selectedExperience = selectedExperience,
                    onSelectExperience = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedExperience = it
                    },
                    selectedEquipment = selectedEquipment,
                    onSelectEquipment = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedEquipment = it
                    },
                    daysPerWeek = daysPerWeek,
                    onSelectDays = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        daysPerWeek = it
                    }
                )

                2 -> OnboardingStepBodyAndNutrition(
                    unitSystem = unitSystem,
                    isMale = isMale,
                    onSelectSex = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        isMale = it
                    },
                    ageText = ageText,
                    onAgeChange = { ageText = it.filter { c -> c.isDigit() }.take(3) },
                    heightText = heightText,
                    onHeightChange = { raw ->
                        val sanitized = sanitizeDecimal(raw)
                        heightText = sanitized
                        sanitized.toDoubleOrNull()?.let { parsed ->
                            val cm = UnitConverter.toCm(parsed, unitSystem)
                            if (cm in 80.0..260.0) heightCmCanonical = cm
                        }
                    },
                    weightText = weightText,
                    onWeightChange = { raw ->
                        val sanitized = sanitizeDecimal(raw)
                        weightText = sanitized
                        sanitized.toDoubleOrNull()?.let { parsed ->
                            val kg = UnitConverter.toKg(parsed, unitSystem)
                            if (kg in 25.0..320.0) weightKgCanonical = kg
                        }
                    },
                    selectedActivity = selectedActivity,
                    onSelectActivity = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedActivity = it
                    },
                    estimate = liveMacroEstimate,
                    waterTargetMl = estimatedWaterMl
                )

                else -> OnboardingStepProgramPreview(
                    templates = templates,
                    activeTemplate = activeTemplate,
                    recommendedId = recommendedTemplateId,
                    onSelectTemplate = { id ->
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        manualTemplateId = id
                    }
                )
            }
        }
    }

    if (showPrivacySheet) {
        PrivacyPolicySheet(onDismiss = { showPrivacySheet = false })
    }
}

@Composable
private fun OnboardingHeader(
    currentStep: Int,
    totalSteps: Int,
    onBack: () -> Unit,
    onSkip: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val progressTarget = (currentStep + 1).toFloat() / totalSteps.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "onboarding_progress"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (currentStep > 0) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("onboarding_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Previous step",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                } else {
                    Surface(
                        shape = CircleShape,
                        color = extras.accentContainer,
                        border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "KINETIQ",
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.accent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Text(
                    text = "Step ${currentStep + 1} of $totalSteps",
                    style = NumericSmallStyle,
                    color = extras.textMuted
                )
            }

            TextButton(
                onClick = onSkip,
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("onboarding_skip_btn")
            ) {
                Text(
                    text = "Skip",
                    style = MaterialTheme.typography.labelLarge,
                    color = extras.textMuted
                )
            }
        }

        // Smooth step progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(extras.cardSurfaceElevated)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(extras.accent)
            )
        }
    }
}

@Composable
private fun OnboardingStepIdentity(
    nameInput: String,
    onNameChange: (String) -> Unit,
    unitSystem: UnitSystem,
    onSelectUnit: (UnitSystem) -> Unit,
    selectedTheme: ThemeMode,
    systemDark: Boolean,
    onSelectTheme: (ThemeMode) -> Unit,
    onOpenPrivacy: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "step1_title", contentType = "step_header") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Train on Your Terms",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Set your display name, studio theme, and units. Everything lives privately on your device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extras.textMuted
                )
            }
        }

        item(key = "step1_name_units", contentType = "identity_card") {
            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Athlete Name",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = onNameChange,
                    placeholder = { Text("Athlete") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = KinetiqSquircleSmall,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = extras.accent,
                        unfocusedBorderColor = extras.subtleBorder,
                        focusedContainerColor = extras.cardSurfaceElevated,
                        unfocusedContainerColor = extras.cardSurfaceElevated
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_name_input")
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Measurement Units",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    UnitSystem.entries.forEach { sys ->
                        val selected = unitSystem == sys
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(KinetiqSquircleSmall)
                                .pressScaleClickable(scaleDown = 0.96f) { onSelectUnit(sys) }
                                .testTag("onboarding_unit_${sys.name.lowercase()}"),
                            shape = KinetiqSquircleSmall,
                            color = if (selected) extras.accentContainer else extras.cardSurfaceElevated,
                            border = BorderStroke(0.75.dp, if (selected) extras.accent else extras.subtleBorder)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (sys == UnitSystem.METRIC) "Metric (kg / cm)" else "Imperial (lb / in)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "step1_theme_gallery", contentType = "theme_picker") {
            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Studio Theme",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Tap any palette to preview live",
                            style = MaterialTheme.typography.bodySmall,
                            color = extras.textMuted
                        )
                    }
                    Text(
                        text = selectedTheme.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = extras.accent
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(ThemeMode.OBSIDIAN_VOLT, ThemeMode.LIGHT).forEach { mode ->
                        val preview = remember(mode, systemDark) { onboardingSwatchFor(mode, systemDark) }
                        OnboardingThemeSwatchCard(
                            mode = mode,
                            palette = preview,
                            selected = selectedTheme == mode,
                            onClick = { onSelectTheme(mode) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("onboarding_theme_${mode.name.lowercase()}")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                val systemSelected = selectedTheme == ThemeMode.SYSTEM
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .clip(KinetiqSquircleMedium)
                        .pressScaleClickable(scaleDown = 0.98f) { onSelectTheme(ThemeMode.SYSTEM) }
                        .testTag("onboarding_theme_system"),
                    shape = KinetiqSquircleMedium,
                    color = if (systemSelected) extras.accentContainer else extras.cardSurfaceElevated,
                    border = BorderStroke(
                        width = if (systemSelected) 1.5.dp else 0.75.dp,
                        color = if (systemSelected) extras.accent else extras.subtleBorder
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .size(width = 32.dp, height = 22.dp)
                                    .clip(RoundedCornerShape(7.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .background(ObsidianVoltCanvas)
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .background(AlabasterCanvas)
                                )
                            }
                            Column {
                                Text(
                                    text = ThemeMode.SYSTEM.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (systemSelected) extras.accent else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = ThemeMode.SYSTEM.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extras.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (systemSelected) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(extras.accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "System selected",
                                    tint = extras.onAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "step1_privacy_link", contentType = "privacy_banner") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .clip(KinetiqSquircleLarge)
                    .pressScaleClickable(scaleDown = 0.98f, onClick = onOpenPrivacy)
                    .testTag("onboarding_privacy_btn"),
                shape = KinetiqSquircleLarge,
                color = extras.successContainer,
                border = BorderStroke(0.75.dp, extras.success.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(KinetiqSquircleSmall)
                                .background(extras.success.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = extras.success,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "100% Offline • Privacy Policy",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Zero accounts, zero cloud, zero trackers",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.success
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Open Privacy Policy",
                        tint = extras.success
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingStepGoalAndExperience(
    selectedGoal: FitnessGoal,
    onSelectGoal: (FitnessGoal) -> Unit,
    selectedExperience: ExperienceLevel,
    onSelectExperience: (ExperienceLevel) -> Unit,
    selectedEquipment: EquipmentAccess,
    onSelectEquipment: (EquipmentAccess) -> Unit,
    daysPerWeek: Int,
    onSelectDays: (Int) -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val orderedGoals = remember {
        listOf(
            FitnessGoal.BUILD_MUSCLE,
            FitnessGoal.LOSE_FAT,
            FitnessGoal.RECOMP,
            FitnessGoal.MAINTAIN
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "step2_title", contentType = "step_header") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Your Training Focus",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "We tailor your weekly split and nutrition targets around your goal and setup.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extras.textMuted
                )
            }
        }

        item(key = "step2_goals", contentType = "goal_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Primary Goal",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                orderedGoals.chunked(2).forEach { rowGoals ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowGoals.forEach { goal ->
                            val selected = selectedGoal == goal
                            val sub = when (goal) {
                                FitnessGoal.BUILD_MUSCLE -> "+300 kcal surplus"
                                FitnessGoal.LOSE_FAT -> "-400 kcal fat cut"
                                FitnessGoal.RECOMP -> "-150 kcal lean shift"
                                FitnessGoal.MAINTAIN -> "Maintenance baseline"
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 76.dp)
                                    .clip(KinetiqSquircleMedium)
                                    .pressScaleClickable(scaleDown = 0.96f) { onSelectGoal(goal) }
                                    .testTag("onboarding_goal_${goal.name.lowercase()}"),
                                shape = KinetiqSquircleMedium,
                                color = if (selected) extras.accentContainer else extras.cardSurface,
                                border = BorderStroke(0.75.dp, if (selected) extras.accent else extras.subtleBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = goal.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) extras.accent else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = sub,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = extras.textMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "step2_experience", contentType = "experience_list") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Experience Level",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                ExperienceLevel.entries.forEach { level ->
                    val selected = selectedExperience == level
                    SelectableRowCard(
                        title = level.label,
                        subtitle = level.subtitle,
                        selected = selected,
                        onClick = { onSelectExperience(level) },
                        modifier = Modifier.testTag("onboarding_level_${level.name.lowercase()}")
                    )
                }
            }
        }

        item(key = "step2_equipment", contentType = "equipment_list") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Equipment Access",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                EquipmentAccess.entries.forEach { access ->
                    val selected = selectedEquipment == access
                    SelectableRowCard(
                        title = access.label,
                        subtitle = access.subtitle,
                        selected = selected,
                        onClick = { onSelectEquipment(access) },
                        modifier = Modifier.testTag("onboarding_equipment_${access.name.lowercase()}")
                    )
                }
            }
        }

        item(key = "step2_days", contentType = "days_picker") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Training Days per Week",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(3, 4, 5).forEach { days ->
                        val selected = daysPerWeek == days
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clip(KinetiqSquircleMedium)
                                .pressScaleClickable(scaleDown = 0.96f) { onSelectDays(days) }
                                .testTag("onboarding_days_$days"),
                            shape = KinetiqSquircleMedium,
                            color = if (selected) extras.accentContainer else extras.cardSurface,
                            border = BorderStroke(0.75.dp, if (selected) extras.accent else extras.subtleBorder)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "$days Days",
                                    style = NumericSmallStyle.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) extras.accent else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "per week",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extras.textMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnboardingStepBodyAndNutrition(
    unitSystem: UnitSystem,
    isMale: Boolean,
    onSelectSex: (Boolean) -> Unit,
    ageText: String,
    onAgeChange: (String) -> Unit,
    heightText: String,
    onHeightChange: (String) -> Unit,
    weightText: String,
    onWeightChange: (String) -> Unit,
    selectedActivity: ActivityLevel,
    onSelectActivity: (ActivityLevel) -> Unit,
    estimate: MacroEstimate,
    waterTargetMl: Int
) {
    val extras = KinetiqThemeExtras.colors

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "step3_title", contentType = "step_header") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Body Metrics & Targets",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Your daily calories and macros recalculate live as you adjust your stats.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extras.textMuted
                )
            }
        }

        // Live Calculated Calorie & Macro Preview Hero Card
        item(key = "step3_live_macros", contentType = "macro_preview") {
            KinetiqHeroCard(
                modifier = Modifier.fillMaxWidth(),
                glowColor = extras.calories
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ESTIMATED DAILY PLAN",
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.calories
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${estimate.calories} kcal",
                            style = NumericLargeStyle,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Surface(
                        shape = KinetiqSquircleSmall,
                        color = extras.hydrationContainer,
                        border = BorderStroke(0.5.dp, extras.subtleBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "WATER",
                                style = MaterialTheme.typography.labelSmall,
                                color = extras.hydration
                            )
                            Text(
                                text = UnitConverter.formatWater(waterTargetMl, unitSystem),
                                style = NumericSmallStyle,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MacroPillTile("PROTEIN", "${estimate.proteinG}g", extras.protein, Modifier.weight(1f))
                    MacroPillTile("CARBS", "${estimate.carbsG}g", extras.carbs, Modifier.weight(1f))
                    MacroPillTile("FAT", "${estimate.fatG}g", extras.fat, Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Mifflin-St Jeor estimate for general fitness tracking — editable anytime in Profile & Nutrition.",
                    style = MaterialTheme.typography.labelSmall,
                    color = extras.textMuted
                )
            }
        }

        // Body Metrics Inputs
        item(key = "step3_metrics", contentType = "metrics_card") {
            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Sex (for BMR formula)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(true to "Male", false to "Female").forEach { (maleOpt, label) ->
                        val selected = isMale == maleOpt
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(KinetiqSquircleSmall)
                                .pressScaleClickable(scaleDown = 0.96f) { onSelectSex(maleOpt) },
                            shape = KinetiqSquircleSmall,
                            color = if (selected) extras.accentContainer else extras.cardSurfaceElevated,
                            border = BorderStroke(0.75.dp, if (selected) extras.accent else extras.subtleBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = onAgeChange,
                        label = { Text("Age", maxLines = 1) },
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = heightText,
                        onValueChange = onHeightChange,
                        label = { Text("Ht (${unitSystem.lengthUnit})", maxLines = 1) },
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = onWeightChange,
                        label = { Text("Wt (${unitSystem.weightUnit})", maxLines = 1) },
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Daily Activity Level",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ActivityLevel.entries.forEach { level ->
                        val selected = selectedActivity == level
                        Surface(
                            modifier = Modifier
                                .height(44.dp)
                                .clip(KinetiqSquircleSmall)
                                .pressScaleClickable(scaleDown = 0.96f) { onSelectActivity(level) },
                            shape = KinetiqSquircleSmall,
                            color = if (selected) extras.accentContainer else extras.cardSurfaceElevated,
                            border = BorderStroke(0.75.dp, if (selected) extras.accent else extras.subtleBorder)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = level.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnboardingStepProgramPreview(
    templates: List<SeedData.ProgramTemplate>,
    activeTemplate: SeedData.ProgramTemplate,
    recommendedId: String,
    onSelectTemplate: (String) -> Unit
) {
    val extras = KinetiqThemeExtras.colors

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "step4_title", contentType = "step_header") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Your Launch Program",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Ready on Day 1 — tap any split below if you want a different schedule.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extras.textMuted
                )
            }
        }

        // Active / Recommended Program Preview Hero Card
        item(key = "step4_active_preview", contentType = "program_hero") {
            KinetiqHeroCard(
                modifier = Modifier.fillMaxWidth(),
                glowColor = extras.accent
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = extras.accentContainer,
                        border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = extras.accent,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (activeTemplate.id == recommendedId) "RECOMMENDED FOR YOU" else "SELECTED SPLIT",
                                style = MaterialTheme.typography.labelSmall,
                                color = extras.accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = "${activeTemplate.daysPerWeek} days/wk",
                        style = NumericSmallStyle,
                        color = extras.success
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = activeTemplate.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = activeTemplate.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = extras.textMuted
                )

                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ProgramBadgeChip(activeTemplate.level.label)
                    ProgramBadgeChip(activeTemplate.equipmentAccess.label)
                    ProgramBadgeChip(activeTemplate.targetGoal.label)
                }

                Spacer(modifier = Modifier.height(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    activeTemplate.routines.forEach { routine ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = KinetiqSquircleSmall,
                            color = extras.cardSurfaceElevated,
                            border = BorderStroke(0.5.dp, extras.subtleBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = routine.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = routine.focusTag,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = extras.textMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "${routine.exercises.size} lifts",
                                    style = NumericSmallStyle,
                                    color = extras.accent
                                )
                            }
                        }
                    }
                }
            }
        }

        // Switch among the 5 SeedData templates
        item(key = "step4_switch_header", contentType = "section_label") {
            Text(
                text = "All Program Templates",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(
            items = templates,
            key = { it.id },
            contentType = { "template_choice" }
        ) { template ->
            val selected = template.id == activeTemplate.id
            val isRecommended = template.id == recommendedId
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 64.dp)
                    .clip(KinetiqSquircleMedium)
                    .pressScaleClickable(scaleDown = 0.98f) { onSelectTemplate(template.id) }
                    .testTag("onboarding_template_${template.id}"),
                shape = KinetiqSquircleMedium,
                color = if (selected) extras.accentContainer else extras.cardSurface,
                border = BorderStroke(0.75.dp, if (selected) extras.accent else extras.subtleBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = template.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selected) extras.accent else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (isRecommended) {
                                Surface(
                                    shape = CircleShape,
                                    color = extras.successContainer
                                ) {
                                    Text(
                                        text = "Best Match",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = extras.success,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${template.daysPerWeek} days/wk • ${template.equipmentAccess.label} • ${template.level.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = extras.textMuted
                        )
                    }
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(extras.accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = extras.onAccent,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }

        // Quick 3-bullet How Kinetiq Works guide
        item(key = "step4_how_it_works", contentType = "how_it_works") {
            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "How Kinetiq Works",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))
                HowItWorksBullet(
                    icon = Icons.Rounded.FitnessCenter,
                    tint = extras.accent,
                    title = "1-Tap Live Workouts",
                    body = "Start today's split from Home, log sets with auto rest timers, and celebrate automatic 1RM PRs."
                )
                Spacer(modifier = Modifier.height(10.dp))
                HowItWorksBullet(
                    icon = Icons.Rounded.Restaurant,
                    tint = extras.calories,
                    title = "Frictionless Nutrition",
                    body = "Track calories, protein, carbs, fats, and hydration offline with saved meals and quick-kcal entry."
                )
                Spacer(modifier = Modifier.height(10.dp))
                HowItWorksBullet(
                    icon = Icons.Rounded.Bolt,
                    tint = extras.success,
                    title = "100% Private & Portable",
                    body = "Zero accounts or cloud servers — export or restore your entire training log anytime as JSON."
                )
            }
        }
    }
}

@Composable
private fun OnboardingThemeSwatchCard(
    mode: ThemeMode,
    palette: OnboardingSwatchPalette,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = KinetiqThemeExtras.colors
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 108.dp)
            .clip(KinetiqSquircleMedium)
            .pressScaleClickable(scaleDown = 0.96f, onClick = onClick),
        shape = KinetiqSquircleMedium,
        color = palette.canvas,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 0.75.dp,
            color = if (selected) palette.accent else extras.subtleBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                shape = RoundedCornerShape(10.dp),
                color = palette.surface,
                border = BorderStroke(0.5.dp, palette.ink.copy(alpha = 0.1f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .width(32.dp)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(palette.accent)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .width(18.dp)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(palette.secondary)
                            )
                            Box(
                                modifier = Modifier
                                    .width(12.dp)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(palette.elevated)
                            )
                        }
                    }
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(palette.accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "${mode.label} selected",
                                tint = palette.onAccent,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(palette.elevated)
                        )
                    }
                }
            }
            Column {
                Text(
                    text = mode.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = mode.subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(lineHeight = 14.sp),
                    color = palette.ink.copy(alpha = 0.65f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SelectableRowCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = KinetiqThemeExtras.colors
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clip(KinetiqSquircleMedium)
            .pressScaleClickable(scaleDown = 0.98f, onClick = onClick),
        shape = KinetiqSquircleMedium,
        color = if (selected) extras.accentContainer else extras.cardSurface,
        border = BorderStroke(0.75.dp, if (selected) extras.accent else extras.subtleBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected) extras.accent else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = extras.textMuted
                )
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(extras.accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = extras.onAccent,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MacroPillTile(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val extras = KinetiqThemeExtras.colors
    Surface(
        modifier = modifier,
        shape = KinetiqSquircleSmall,
        color = extras.cardSurfaceElevated,
        border = BorderStroke(0.5.dp, extras.subtleBorder)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = accentColor)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, style = NumericMediumStyle, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun ProgramBadgeChip(text: String) {
    val extras = KinetiqThemeExtras.colors
    Surface(
        shape = KinetiqSquircleSmall,
        color = extras.cardSurfaceElevated,
        border = BorderStroke(0.5.dp, extras.subtleBorder)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = extras.textMuted,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun HowItWorksBullet(
    icon: ImageVector,
    tint: Color,
    title: String,
    body: String
) {
    val extras = KinetiqThemeExtras.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            modifier = Modifier.size(34.dp),
            shape = KinetiqSquircleSmall,
            color = extras.cardSurfaceElevated,
            border = BorderStroke(0.5.dp, extras.subtleBorder)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = extras.textMuted
            )
        }
    }
}
