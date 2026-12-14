package com.example.ui.screens

import android.app.Activity
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ads.KinetiqAdManager
import com.example.data.local.UserProfileEntity
import com.example.data.model.ActivityLevel
import com.example.data.model.EquipmentAccess
import com.example.data.model.ExperienceLevel
import com.example.data.model.FitnessGoal
import com.example.data.model.ThemeMode
import com.example.data.model.UnitConverter
import com.example.data.model.UnitSystem
import com.example.data.repository.FitnessRepository
import com.example.data.repository.MacroEstimate
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.KinetiqCard
import com.example.ui.components.KinetiqSquircleLarge
import com.example.ui.components.KinetiqSquircleMedium
import com.example.ui.components.KinetiqSquircleSmall
import com.example.ui.components.LocalBottomBarClearance
import com.example.ui.components.SectionHeader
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
import com.example.ui.theme.findActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private data class ThemeSwatchPreview(
    val canvas: Color,
    val surface: Color,
    val elevated: Color,
    val accent: Color,
    val secondary: Color,
    val ink: Color
)

private fun swatchPreviewFor(mode: ThemeMode, systemDark: Boolean): ThemeSwatchPreview {
    val resolved = if (mode == ThemeMode.SYSTEM) {
        if (systemDark) ThemeMode.OBSIDIAN_VOLT else ThemeMode.LIGHT
    } else {
        mode
    }
    return when (resolved) {
        ThemeMode.LIGHT -> ThemeSwatchPreview(
            canvas = AlabasterCanvas,
            surface = AlabasterSurface,
            elevated = AlabasterElevated,
            accent = AlabasterAccent,
            secondary = AlabasterGreen,
            ink = PrimaryInkLight
        )
        ThemeMode.OBSIDIAN_VOLT, ThemeMode.SYSTEM -> ThemeSwatchPreview(
            canvas = ObsidianVoltCanvas,
            surface = ObsidianVoltSurface,
            elevated = ObsidianVoltElevated,
            accent = ObsidianVoltAccent,
            secondary = ObsidianVoltGreen,
            ink = PrimaryInkDark
        )
    }
}

private fun calculateBmrTdeeEstimate(profile: UserProfileEntity): MacroEstimate =
    FitnessRepository.calculateRecommendedTargets(
        age = profile.age,
        isMale = profile.isMale,
        heightCm = profile.heightCm,
        weightKg = profile.currentWeightKg,
        activityLevel = profile.activityEnum(),
        goal = profile.goalEnum()
    )

@Composable
fun ProfileScreen(
    profile: UserProfileEntity,
    totalWorkouts: Int,
    onUpdateProfile: (UserProfileEntity) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetUnitSystem: (UnitSystem) -> Unit,
    onExportBackup: (Uri) -> Unit,
    onImportBackup: (Uri) -> Unit,
    onResetData: () -> Unit,
    onReopenOnboarding: () -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    val unitSystem = profile.unitEnum()
    val systemDark = isSystemInDarkTheme()
    val activeTheme = profile.themeEnum()

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showEditGoalsDialog by remember { mutableStateOf(false) }
    var showPrivacyPolicy by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) onExportBackup(uri)
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) pendingImportUri = uri
    }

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
        item(key = "profile_header", contentType = "profile_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Profile & Settings",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Training identity, preferences & local backup",
                        style = MaterialTheme.typography.bodySmall,
                        color = extras.textMuted
                    )
                }
            }
        }

        // Athlete Identity Card
        item(key = "profile_identity", contentType = "profile_identity") {
            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            modifier = Modifier.size(56.dp),
                            shape = CircleShape,
                            color = extras.accentContainer,
                            border = BorderStroke(1.dp, extras.accent.copy(alpha = 0.42f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = profile.name.take(2).uppercase(),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = extras.accent
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = profile.name,
                                style = MaterialTheme.typography.headlineSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${profile.goalEnum().label} • $totalWorkouts workouts",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.textMuted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .clip(CircleShape)
                            .pressScaleClickable { showEditProfileDialog = true }
                            .testTag("profile_edit_btn"),
                        shape = CircleShape,
                        color = extras.cardSurfaceElevated,
                        border = BorderStroke(0.5.dp, extras.subtleBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit profile",
                                tint = extras.accent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Edit",
                                style = MaterialTheme.typography.labelLarge,
                                color = extras.accent
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                val activityLabel = when (profile.activityEnum()) {
                    ActivityLevel.SEDENTARY -> "Sedentary"
                    ActivityLevel.LIGHT -> "Lightly Active"
                    ActivityLevel.MODERATE -> "Moderate"
                    ActivityLevel.ACTIVE -> "Very Active"
                    ActivityLevel.ATHLETE -> "Athlete"
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProfileStatBox("AGE", "${profile.age} yrs", Modifier.weight(1f))
                        ProfileStatBox("HEIGHT", UnitConverter.formatLength(profile.heightCm, unitSystem), Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProfileStatBox("WEIGHT", UnitConverter.formatWeight(profile.currentWeightKg, unitSystem), Modifier.weight(1f))
                        ProfileStatBox("ACTIVITY", activityLabel, Modifier.weight(1f))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = KinetiqSquircleSmall,
                        color = extras.accentContainer.copy(alpha = 0.72f),
                        border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("LEVEL", style = MaterialTheme.typography.labelSmall, color = extras.textMuted)
                            Text(
                                text = profile.experienceEnum().label,
                                style = MaterialTheme.typography.labelMedium,
                                color = extras.accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = KinetiqSquircleSmall,
                        color = extras.cardSurfaceElevated,
                        border = BorderStroke(0.5.dp, extras.subtleBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("SETUP", style = MaterialTheme.typography.labelSmall, color = extras.textMuted)
                            Text(
                                text = profile.equipmentAccessEnum().label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Daily Calorie & Macro Goals Card
        item(key = "profile_goals", contentType = "profile_goals") {
            SectionHeader(
                title = "Daily Targets",
                subtitle = "Used across Home telemetry & Nutrition logs"
            )
            Spacer(modifier = Modifier.height(8.dp))
            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "DAILY ENERGY",
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.calories
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${profile.dailyCalorieTarget} kcal",
                            style = NumericLargeStyle,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Surface(
                        shape = KinetiqSquircleSmall,
                        color = extras.hydrationContainer,
                        border = BorderStroke(0.5.dp, extras.hydration.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "HYDRATION",
                                style = MaterialTheme.typography.labelSmall,
                                color = extras.hydration
                            )
                            Text(
                                text = UnitConverter.formatWater(profile.waterTargetMl, unitSystem),
                                style = NumericMediumStyle,
                                color = extras.hydration
                            )
                        }
                    }
                }

                val proteinKcal = (profile.proteinTargetG * 4).coerceAtLeast(1)
                val carbsKcal = (profile.carbsTargetG * 4).coerceAtLeast(1)
                val fatKcal = (profile.fatTargetG * 9).coerceAtLeast(1)
                val totalMacroKcal = (proteinKcal + carbsKcal + fatKcal).toFloat().coerceAtLeast(1f)

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight((proteinKcal / totalMacroKcal).coerceAtLeast(0.05f))
                            .fillMaxHeight()
                            .background(extras.protein, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .weight((carbsKcal / totalMacroKcal).coerceAtLeast(0.05f))
                            .fillMaxHeight()
                            .background(extras.carbs, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .weight((fatKcal / totalMacroKcal).coerceAtLeast(0.05f))
                            .fillMaxHeight()
                            .background(extras.fat, CircleShape)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GoalMacroTile("PROTEIN", "${profile.proteinTargetG}g", extras.protein, Modifier.weight(1f))
                    GoalMacroTile("CARBS", "${profile.carbsTargetG}g", extras.carbs, Modifier.weight(1f))
                    GoalMacroTile("FAT", "${profile.fatTargetG}g", extras.fat, Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { showEditGoalsDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("profile_edit_goals_btn"),
                        shape = KinetiqSquircleMedium,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = extras.accent,
                            contentColor = extras.onAccent
                        )
                    ) {
                        Text("Edit Goals", fontWeight = FontWeight.Bold)
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(KinetiqSquircleMedium)
                            .pressScaleClickable {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                val est = calculateBmrTdeeEstimate(profile)
                                val waterEst = (profile.currentWeightKg * 35.0).roundToInt().coerceIn(1800, 4500)
                                onUpdateProfile(
                                    profile.copy(
                                        dailyCalorieTarget = est.calories,
                                        proteinTargetG = est.proteinG,
                                        carbsTargetG = est.carbsG,
                                        fatTargetG = est.fatG,
                                        waterTargetMl = waterEst
                                    )
                                )
                            }
                            .testTag("profile_auto_calc_goals_btn"),
                        shape = KinetiqSquircleMedium,
                        color = extras.cardSurfaceElevated,
                        border = BorderStroke(0.5.dp, extras.subtleBorder)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = extras.accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Auto-Calc",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Studio Appearance
        item(key = "profile_appearance", contentType = "profile_appearance") {
            SectionHeader(
                title = "Appearance",
                subtitle = "Studio palette & system integration"
            )
            Spacer(modifier = Modifier.height(8.dp))
            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Studio Theme", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = activeTheme.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = extras.accent
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(ThemeMode.OBSIDIAN_VOLT, ThemeMode.LIGHT).forEach { mode ->
                        val selected = activeTheme == mode
                        val preview = remember(mode, systemDark) { swatchPreviewFor(mode, systemDark) }
                        ThemeSwatchCard(
                            mode = mode,
                            preview = preview,
                            selected = selected,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSetThemeMode(mode)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("theme_${mode.name.lowercase()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                val systemSelected = activeTheme == ThemeMode.SYSTEM
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .clip(KinetiqSquircleMedium)
                        .pressScaleClickable(scaleDown = 0.98f) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSetThemeMode(ThemeMode.SYSTEM)
                        }
                        .testTag("theme_system"),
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
                                    .size(width = 34.dp, height = 24.dp)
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

        // Units & Training Preferences (Grouped Card)
        item(key = "profile_workout_prefs", contentType = "profile_workout_prefs") {
            SectionHeader(
                title = "Units & Training",
                subtitle = "Measurements, rest countdown & feedback"
            )
            Spacer(modifier = Modifier.height(8.dp))
            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                Text("Measurement Units", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = KinetiqSquircleMedium,
                    color = extras.cardSurfaceElevated,
                    border = BorderStroke(0.5.dp, extras.subtleBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        UnitSystem.entries.forEach { sys ->
                            val selected = unitSystem == sys
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(KinetiqSquircleSmall)
                                    .pressScaleClickable(scaleDown = 0.97f) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSetUnitSystem(sys)
                                    }
                                    .testTag("unit_${sys.name.lowercase()}"),
                                shape = KinetiqSquircleSmall,
                                color = if (selected) extras.accent else Color.Transparent
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (sys == UnitSystem.METRIC) "Metric (kg / cm)" else "Imperial (lb / in)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) extras.onAccent else extras.textMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(thickness = 0.5.dp, color = extras.subtleBorder)
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Default Rest Timer", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "${profile.defaultRestSeconds}s",
                        style = NumericSmallStyle,
                        color = extras.accent
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(45, 60, 90, 120, 180).forEach { sec ->
                        val selected = profile.defaultRestSeconds == sec
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp)
                                .clip(KinetiqSquircleSmall)
                                .pressScaleClickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onUpdateProfile(profile.copy(defaultRestSeconds = sec))
                                },
                            shape = KinetiqSquircleSmall,
                            color = if (selected) extras.accentContainer else extras.cardSurfaceElevated,
                            border = BorderStroke(
                                width = if (selected) 1.dp else 0.5.dp,
                                color = if (selected) extras.accent else extras.subtleBorder
                            )
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 11.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${sec}s",
                                    style = NumericSmallStyle,
                                    color = if (selected) extras.accent else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(thickness = 0.5.dp, color = extras.subtleBorder)
                Spacer(modifier = Modifier.height(6.dp))

                PreferenceToggleRow(
                    icon = Icons.Rounded.Vibration,
                    iconTint = extras.accent,
                    iconBg = extras.accentContainer,
                    title = "Rest Timer Vibration",
                    subtitle = "Haptic pulse when timer ends",
                    checked = profile.restTimerVibrate,
                    onCheckedChange = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onUpdateProfile(profile.copy(restTimerVibrate = it))
                    }
                )
                HorizontalDivider(thickness = 0.5.dp, color = extras.subtleBorder)
                PreferenceToggleRow(
                    icon = Icons.Rounded.NotificationsActive,
                    iconTint = extras.hydration,
                    iconBg = extras.hydrationContainer,
                    title = "Rest Timer Sound Cue",
                    subtitle = "Subtle audio chime at zero",
                    checked = profile.restTimerSound,
                    onCheckedChange = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onUpdateProfile(profile.copy(restTimerSound = it))
                    }
                )
            }
        }

        // Data, Privacy & Setup (Grouped Action Rows)
        item(key = "profile_backup", contentType = "profile_backup") {
            val context = LocalContext.current
            val activity = remember(context) { context.findActivity() }
            val adFreeUntilMs by KinetiqAdManager.adFreeUntilMsFlow.collectAsStateWithLifecycle()
            val privacyOptionsRequired by KinetiqAdManager.isPrivacyOptionsRequired.collectAsStateWithLifecycle()
            var showExportAdPrompt by remember { mutableStateOf(false) }
            var isLoadingRewardedPass by remember { mutableStateOf(false) }

            val nowMs = System.currentTimeMillis()
            val isAdFreeActive = KinetiqAdManager.isAdFreePassActiveForTimestamp(adFreeUntilMs, nowMs)
            val remainingAdFreeHours = if (isAdFreeActive) {
                (((adFreeUntilMs - nowMs) + 3_599_999L) / 3_600_000L).coerceAtLeast(1L)
            } else {
                0L
            }

            fun launchBackupExport() {
                val stamp = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
                KinetiqAdManager.suppressNextAppOpen()
                runCatching {
                    exportLauncher.launch("kinetiq_backup_$stamp.json")
                }.onFailure {
                    onShowMessage("No file manager available to save backup")
                }
            }

            SectionHeader(
                title = "Data, Privacy & Setup",
                subtitle = if (isAdFreeActive) "Local-first storage • Ad-Free Pass Active" else "Local-first device storage • Ad-supported"
            )
            Spacer(modifier = Modifier.height(8.dp))
            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                SettingsActionRow(
                    icon = Icons.Rounded.Download,
                    iconTint = extras.accent,
                    iconBg = extras.accentContainer,
                    title = "Export Backup (JSON)",
                    subtitle = "Save logs & meals locally",
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (!isAdFreeActive && KinetiqAdManager.isRewardedAdReady() && activity != null) {
                            showExportAdPrompt = true
                        } else {
                            if (!isAdFreeActive) KinetiqAdManager.preloadRewardedAd(context)
                            launchBackupExport()
                        }
                    },
                    modifier = Modifier.testTag("profile_export_json_btn")
                )
                HorizontalDivider(thickness = 0.5.dp, color = extras.subtleBorder)
                SettingsActionRow(
                    icon = Icons.Rounded.Upload,
                    iconTint = MaterialTheme.colorScheme.onSurface,
                    iconBg = extras.cardSurfaceElevated,
                    title = "Import Backup (JSON)",
                    subtitle = "Restore from a JSON snapshot",
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        KinetiqAdManager.suppressNextAppOpen()
                        runCatching {
                            importLauncher.launch(arrayOf("application/json", "*/*"))
                        }.onFailure {
                            onShowMessage("No file picker available on this device")
                        }
                    },
                    modifier = Modifier.testTag("profile_import_json_btn")
                )
                HorizontalDivider(thickness = 0.5.dp, color = extras.subtleBorder)
                SettingsActionRow(
                    icon = Icons.Rounded.AutoAwesome,
                    iconTint = if (isAdFreeActive) extras.success else extras.accent,
                    iconBg = if (isAdFreeActive) extras.successContainer else extras.accentContainer,
                    title = when {
                        isLoadingRewardedPass -> "Loading Short Video Ad..."
                        isAdFreeActive -> "Ad-Free Pass Active (${remainingAdFreeHours}h left)"
                        else -> "Unlock 24h Ad-Free Pass"
                    },
                    subtitle = if (isAdFreeActive) {
                        "Watch 1 short video to extend ad-free by +24h"
                    } else {
                        "Watch 1 short video for 24 hours without ads"
                    },
                    onClick = {
                        if (isLoadingRewardedPass) return@SettingsActionRow
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val act = activity
                        if (act != null && (KinetiqAdManager.isRewardedAdReady() || KinetiqAdManager.isOnline(context))) {
                            isLoadingRewardedPass = true
                            KinetiqAdManager.loadAndShowRewardedAd(act) { earned ->
                                isLoadingRewardedPass = false
                                if (earned) {
                                    KinetiqAdManager.grantAdFreePass(context)
                                    onShowMessage("24-hour Ad-Free Pass unlocked! Thank you for supporting Kinetiq.")
                                } else {
                                    onShowMessage("Short ad couldn't complete — try again anytime")
                                }
                            }
                        } else {
                            onShowMessage("Connect to the internet to unlock a 24h Ad-Free Pass")
                        }
                    },
                    modifier = Modifier.testTag("profile_support_ad_btn")
                )
                if (privacyOptionsRequired && activity != null) {
                    HorizontalDivider(thickness = 0.5.dp, color = extras.subtleBorder)
                    SettingsActionRow(
                        icon = Icons.Rounded.Tune,
                        iconTint = extras.hydration,
                        iconBg = extras.hydrationContainer,
                        title = "Ad Privacy Preferences",
                        subtitle = "Manage EEA/UK ad consent choices",
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            KinetiqAdManager.showPrivacyOptionsForm(activity)
                        },
                        modifier = Modifier.testTag("profile_ad_privacy_btn")
                    )
                }
                HorizontalDivider(thickness = 0.5.dp, color = extras.subtleBorder)
                SettingsActionRow(
                    icon = Icons.Rounded.Tune,
                    iconTint = extras.accent,
                    iconBg = extras.accentContainer,
                    title = "Setup Wizard",
                    subtitle = "Update goal, split & starter plan",
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onReopenOnboarding()
                    },
                    modifier = Modifier.testTag("profile_rerun_onboarding_btn")
                )
                HorizontalDivider(thickness = 0.5.dp, color = extras.subtleBorder)
                SettingsActionRow(
                    icon = Icons.Rounded.VerifiedUser,
                    iconTint = extras.success,
                    iconBg = extras.successContainer,
                    title = "Privacy Policy & Local Vault",
                    subtitle = "Local-first data • Ad-supported",
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showPrivacyPolicy = true
                    },
                    modifier = Modifier.testTag("profile_privacy_policy_btn")
                )
            }

            if (showExportAdPrompt) {
                AlertDialog(
                    onDismissRequest = { showExportAdPrompt = false },
                    containerColor = extras.cardSurfaceElevated,
                    shape = KinetiqSquircleLarge,
                    title = { Text("Export JSON Backup", style = MaterialTheme.typography.titleLarge) },
                    text = {
                        Text(
                            text = "Watch a short video ad to support Kinetiq before exporting your backup, or continue directly anytime.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extras.textMuted
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showExportAdPrompt = false
                                val act = activity
                                if (act != null && KinetiqAdManager.isRewardedAdReady()) {
                                    KinetiqAdManager.showRewardedAd(act) {
                                        launchBackupExport()
                                    }
                                } else {
                                    launchBackupExport()
                                }
                            },
                            shape = KinetiqSquircleSmall,
                            colors = ButtonDefaults.buttonColors(containerColor = extras.accent, contentColor = extras.onAccent)
                        ) { Text("Watch Short Ad & Export", fontWeight = FontWeight.Bold) }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showExportAdPrompt = false
                                launchBackupExport()
                            }
                        ) { Text("Continue Without Ad") }
                    }
                )
            }
        }

        // Danger Zone & Studio Version Footer
        item(key = "profile_privacy_setup", contentType = "profile_privacy_setup") {
            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                SettingsActionRow(
                    icon = Icons.Rounded.DeleteOutline,
                    iconTint = MaterialTheme.colorScheme.error,
                    iconBg = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                    title = "Reset Application Data",
                    titleColor = MaterialTheme.colorScheme.error,
                    subtitle = "Clear logs & restore defaults",
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        showResetConfirm = true
                    },
                    modifier = Modifier.testTag("profile_reset_data_btn")
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "KINETIQ STUDIO  •  v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp),
                    color = extras.textTertiary,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showPrivacyPolicy) {
        PrivacyPolicySheet(onDismiss = { showPrivacyPolicy = false })
    }

    if (showEditProfileDialog) {
        EditProfileDialog(
            profile = profile,
            onSave = { updated ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onUpdateProfile(updated)
                showEditProfileDialog = false
            },
            onDismiss = { showEditProfileDialog = false }
        )
    }

    if (showEditGoalsDialog) {
        val recommended = remember(profile) { calculateBmrTdeeEstimate(profile) }
        NutritionTargetsDialog(
            profile = profile,
            recommended = recommended,
            onSave = { cals, prot, carbs, fat, water ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onUpdateProfile(
                    profile.copy(
                        dailyCalorieTarget = cals,
                        proteinTargetG = prot,
                        carbsTargetG = carbs,
                        fatTargetG = fat,
                        waterTargetMl = water
                    )
                )
                showEditGoalsDialog = false
            },
            onDismiss = { showEditGoalsDialog = false }
        )
    }

    pendingImportUri?.let { uri ->
        ConfirmActionDialog(
            title = "Restore Backup?",
            message = "Importing this JSON backup will replace your current workouts, routines, meals, and body logs with the backup file contents.",
            confirmLabel = "Restore Data",
            onConfirm = {
                onImportBackup(uri)
                pendingImportUri = null
            },
            onDismiss = { pendingImportUri = null }
        )
    }

    if (showResetConfirm) {
        ConfirmActionDialog(
            title = "Reset All Data?",
            message = "This permanently deletes all workout history, custom routines, nutrition logs, body measurements, and progress photos, restoring starter templates.",
            confirmLabel = "Reset Everything",
            isDestructive = true,
            onConfirm = {
                onResetData()
                showResetConfirm = false
            },
            onDismiss = { showResetConfirm = false }
        )
    }
}

@Composable
private fun ThemeSwatchCard(
    mode: ThemeMode,
    preview: ThemeSwatchPreview,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = KinetiqThemeExtras.colors
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 114.dp)
            .clip(KinetiqSquircleMedium)
            .pressScaleClickable(scaleDown = 0.96f, onClick = onClick),
        shape = KinetiqSquircleMedium,
        color = preview.canvas,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 0.75.dp,
            color = if (selected) preview.accent else extras.subtleBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Mini editorial UI preview chip
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp),
                shape = RoundedCornerShape(10.dp),
                color = preview.surface,
                border = BorderStroke(0.5.dp, preview.ink.copy(alpha = 0.1f))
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
                                .width(34.dp)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(preview.accent)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .width(20.dp)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(preview.secondary)
                            )
                            Box(
                                modifier = Modifier
                                    .width(14.dp)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(preview.elevated)
                            )
                        }
                    }
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(preview.accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "${mode.label} selected",
                                tint = if (mode == ThemeMode.LIGHT) {
                                    Color.White
                                } else {
                                    preview.canvas
                                },
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(preview.elevated)
                        )
                    }
                }
            }

            Column {
                Text(
                    text = mode.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = preview.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = mode.subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(lineHeight = 14.sp),
                    color = preview.ink.copy(alpha = 0.65f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ProfileStatBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val extras = KinetiqThemeExtras.colors
    Surface(
        modifier = modifier,
        shape = KinetiqSquircleSmall,
        color = extras.cardSurfaceElevated,
        border = BorderStroke(0.5.dp, extras.subtleBorder)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = extras.textMuted)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = NumericSmallStyle,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun GoalMacroTile(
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Text(label, style = MaterialTheme.typography.labelSmall, color = extras.textMuted)
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(value, style = NumericMediumStyle, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    titleColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val extras = KinetiqThemeExtras.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clip(KinetiqSquircleSmall)
            .pressScaleClickable(scaleDown = 0.985f, onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = titleColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = extras.textMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = extras.textTertiary,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun PreferenceToggleRow(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = extras.textMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = extras.onAccent,
                checkedTrackColor = extras.accent,
                uncheckedThumbColor = extras.textMuted,
                uncheckedTrackColor = extras.cardSurfaceElevated,
                uncheckedBorderColor = extras.subtleBorder
            )
        )
    }
}

@Composable
private fun EditProfileDialog(
    profile: UserProfileEntity,
    onSave: (UserProfileEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val unitSystem = profile.unitEnum()
    var name by remember { mutableStateOf(profile.name) }
    var age by remember { mutableStateOf(profile.age.toString()) }
    var isMale by remember { mutableStateOf(profile.isMale) }
    var height by remember {
        mutableStateOf(
            String.format(Locale.US, "%.1f", if (unitSystem == UnitSystem.METRIC) profile.heightCm else profile.heightCm * UnitConverter.CM_TO_IN)
        )
    }
    var weight by remember {
        mutableStateOf(
            String.format(Locale.US, "%.1f", UnitConverter.displayWeightValue(profile.currentWeightKg, unitSystem))
        )
    }
    var goal by remember { mutableStateOf(profile.goalEnum()) }
    var activity by remember { mutableStateOf(profile.activityEnum()) }
    var experience by remember { mutableStateOf(profile.experienceEnum()) }
    var equipmentAccess by remember { mutableStateOf(profile.equipmentAccessEnum()) }

    val parsedAge = age.toIntOrNull()
    val parsedHeightCm = height.toDoubleOrNull()?.let { UnitConverter.toCm(it, unitSystem) }
    val parsedWeightKg = weight.toDoubleOrNull()?.let { UnitConverter.toKg(it, unitSystem) }
    val ageValid = parsedAge != null && parsedAge in 13..100
    val heightValid = parsedHeightCm != null && parsedHeightCm in 100.0..250.0
    val weightValid = parsedWeightKg != null && parsedWeightKg in 30.0..300.0
    val isFormValid = ageValid && heightValid && weightValid

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = extras.cardSurfaceElevated,
        shape = KinetiqSquircleLarge,
        title = { Text("Edit Athlete Profile", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    shape = KinetiqSquircleSmall,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isMale,
                        onClick = { isMale = true },
                        label = { Text("Male") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = extras.accentContainer,
                            selectedLabelColor = extras.accent
                        )
                    )
                    FilterChip(
                        selected = !isMale,
                        onClick = { isMale = false },
                        label = { Text("Female") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = extras.accentContainer,
                            selectedLabelColor = extras.accent
                        )
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("Age") },
                        isError = !ageValid,
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = height,
                        onValueChange = { height = UnitConverter.sanitizeDecimalInput(it, maxLength = 6) },
                        label = { Text("Height (${unitSystem.lengthUnit})") },
                        isError = !heightValid,
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = weight,
                        onValueChange = { weight = UnitConverter.sanitizeDecimalInput(it, maxLength = 6) },
                        label = { Text("Weight (${unitSystem.weightUnit})") },
                        isError = !weightValid,
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (!isFormValid) {
                    Text(
                        text = "Enter valid age (13–100), height, and weight to save.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Text("Fitness Goal", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FitnessGoal.entries.forEach { g ->
                        FilterChip(
                            selected = goal == g,
                            onClick = { goal = g },
                            label = { Text(g.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = extras.accentContainer,
                                selectedLabelColor = extras.accent
                            )
                        )
                    }
                }
                Text("Activity Level", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ActivityLevel.entries.forEach { a ->
                        FilterChip(
                            selected = activity == a,
                            onClick = { activity = a },
                            label = { Text(a.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = extras.accentContainer,
                                selectedLabelColor = extras.accent
                            )
                        )
                    }
                }
                Text("Experience Level", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ExperienceLevel.entries.forEach { exp ->
                        FilterChip(
                            selected = experience == exp,
                            onClick = { experience = exp },
                            label = { Text(exp.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = extras.accentContainer,
                                selectedLabelColor = extras.accent
                            )
                        )
                    }
                }
                Text("Equipment Access", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EquipmentAccess.entries.forEach { eq ->
                        FilterChip(
                            selected = equipmentAccess == eq,
                            onClick = { equipmentAccess = eq },
                            label = { Text(eq.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = extras.accentContainer,
                                selectedLabelColor = extras.accent
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = isFormValid,
                onClick = {
                    if (!isFormValid) return@Button
                    val hCm = parsedHeightCm ?: profile.heightCm
                    val wKg = parsedWeightKg ?: profile.currentWeightKg
                    onSave(
                        profile.copy(
                            name = name.trim().ifBlank { "Athlete" },
                            age = parsedAge ?: profile.age,
                            isMale = isMale,
                            heightCm = hCm.coerceIn(100.0, 250.0),
                            currentWeightKg = wKg.coerceIn(30.0, 300.0),
                            goal = goal.name,
                            activityLevel = activity.name,
                            experienceLevel = experience.name,
                            equipmentAccess = equipmentAccess.name
                        )
                    )
                },
                shape = KinetiqSquircleSmall,
                colors = ButtonDefaults.buttonColors(containerColor = extras.accent, contentColor = extras.onAccent)
            ) { Text("Save Profile", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
