package com.example.ui.screens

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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserProfileEntity
import com.example.data.model.ActivityLevel
import com.example.data.model.EquipmentAccess
import com.example.data.model.ExperienceLevel
import com.example.data.model.FitnessGoal
import com.example.data.model.ThemeMode
import com.example.data.model.UnitConverter
import com.example.data.model.UnitSystem
import com.example.data.repository.MacroEstimate
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.KinetiqCard
import com.example.ui.components.KinetiqSquircleLarge
import com.example.ui.components.KinetiqSquircleMedium
import com.example.ui.components.KinetiqSquircleSmall
import com.example.ui.components.SectionHeader
import com.example.ui.components.pressScaleClickable
import com.example.ui.theme.AlabasterAccent
import com.example.ui.theme.AlabasterCanvas
import com.example.ui.theme.AlabasterElevated
import com.example.ui.theme.AlabasterGreen
import com.example.ui.theme.AlabasterSurface
import com.example.ui.theme.ArcticMintAccent
import com.example.ui.theme.ArcticMintCanvas
import com.example.ui.theme.ArcticMintElevated
import com.example.ui.theme.ArcticMintSurface
import com.example.ui.theme.CarbonEmberAccent
import com.example.ui.theme.CarbonEmberCanvas
import com.example.ui.theme.CarbonEmberElevated
import com.example.ui.theme.CarbonEmberGreen
import com.example.ui.theme.CarbonEmberSurface
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.theme.MidnightCobaltAccent
import com.example.ui.theme.MidnightCobaltCanvas
import com.example.ui.theme.MidnightCobaltElevated
import com.example.ui.theme.MidnightCobaltGreen
import com.example.ui.theme.MidnightCobaltSurface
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
        ThemeMode.OBSIDIAN_VOLT -> ThemeSwatchPreview(
            canvas = ObsidianVoltCanvas,
            surface = ObsidianVoltSurface,
            elevated = ObsidianVoltElevated,
            accent = ObsidianVoltAccent,
            secondary = ObsidianVoltGreen,
            ink = PrimaryInkDark
        )
        ThemeMode.CARBON_EMBER -> ThemeSwatchPreview(
            canvas = CarbonEmberCanvas,
            surface = CarbonEmberSurface,
            elevated = CarbonEmberElevated,
            accent = CarbonEmberAccent,
            secondary = CarbonEmberGreen,
            ink = PrimaryInkDark
        )
        ThemeMode.ARCTIC_MINT -> ThemeSwatchPreview(
            canvas = ArcticMintCanvas,
            surface = ArcticMintSurface,
            elevated = ArcticMintElevated,
            accent = ArcticMintAccent,
            secondary = ArcticMintAccent,
            ink = PrimaryInkDark
        )
        ThemeMode.MIDNIGHT_COBALT -> ThemeSwatchPreview(
            canvas = MidnightCobaltCanvas,
            surface = MidnightCobaltSurface,
            elevated = MidnightCobaltElevated,
            accent = MidnightCobaltAccent,
            secondary = MidnightCobaltGreen,
            ink = PrimaryInkDark
        )
        ThemeMode.LIGHT -> ThemeSwatchPreview(
            canvas = AlabasterCanvas,
            surface = AlabasterSurface,
            elevated = AlabasterElevated,
            accent = AlabasterAccent,
            secondary = AlabasterGreen,
            ink = PrimaryInkLight
        )
        ThemeMode.SYSTEM -> ThemeSwatchPreview(
            canvas = ObsidianVoltCanvas,
            surface = ObsidianVoltSurface,
            elevated = ObsidianVoltElevated,
            accent = ObsidianVoltAccent,
            secondary = ObsidianVoltGreen,
            ink = PrimaryInkDark
        )
    }
}

private fun calculateBmrTdeeEstimate(profile: UserProfileEntity): MacroEstimate {
    val bmr = (10.0 * profile.currentWeightKg) +
        (6.25 * profile.heightCm) -
        (5.0 * profile.age) +
        if (profile.isMale) 5.0 else -161.0
    val tdee = bmr * profile.activityEnum().multiplier
    val calories = (tdee + profile.goalEnum().calorieDelta).coerceIn(1300.0, 5000.0).roundToInt()
    val proteinG = (profile.currentWeightKg * 2.0).roundToInt().coerceIn(70, 300)
    val fatG = ((calories * 0.27) / 9.0).roundToInt().coerceIn(40, 150)
    val remainingCalories = (calories - (proteinG * 4) - (fatG * 9)).coerceAtLeast(120)
    val carbsG = (remainingCalories / 4.0).roundToInt()
    return MacroEstimate(calories, proteinG, carbsG, fatG)
}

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
    onOpenDesignKit: () -> Unit = {}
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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "profile_header", contentType = "profile_header") {
            Text(
                text = "Profile & Settings",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Athlete Identity Card
        item(key = "profile_identity", contentType = "profile_identity") {
            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Surface(
                            modifier = Modifier.size(54.dp),
                            shape = CircleShape,
                            color = extras.accentContainer,
                            border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.35f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = profile.name.take(2).uppercase(),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = extras.accent
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(profile.name, style = MaterialTheme.typography.headlineSmall)
                            Text(
                                "${profile.goalEnum().label} • $totalWorkouts sessions",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.textMuted
                            )
                        }
                    }
                    TextButton(
                        onClick = { showEditProfileDialog = true },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("profile_edit_btn")
                    ) {
                        Text("Edit", color = extras.accent, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ProfileMetric("AGE", "${profile.age} yrs")
                    ProfileMetric("HEIGHT", UnitConverter.formatLength(profile.heightCm, unitSystem))
                    ProfileMetric("WEIGHT", UnitConverter.formatWeight(profile.currentWeightKg, unitSystem))
                    ProfileMetric("ACTIVITY", profile.activityEnum().label.split(" ").first())
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = KinetiqSquircleSmall,
                        color = extras.cardSurfaceElevated,
                        border = BorderStroke(0.5.dp, extras.subtleBorder)
                    ) {
                        Text(
                            text = profile.experienceEnum().label,
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        shape = KinetiqSquircleSmall,
                        color = extras.cardSurfaceElevated,
                        border = BorderStroke(0.5.dp, extras.subtleBorder)
                    ) {
                        Text(
                            text = profile.equipmentAccessEnum().label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Editable Daily Calorie & Macro Goals Card
        item(key = "profile_goals", contentType = "profile_goals") {
            SectionHeader(
                title = "Daily Calorie & Macro Goals",
                subtitle = "Offline targets used across Home & Nutrition"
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
                            text = "DAILY TARGET",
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
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "HYDRATION",
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.hydration
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = UnitConverter.formatWater(profile.waterTargetMl, unitSystem),
                            style = NumericMediumStyle,
                            color = extras.hydration
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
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

        // Pinterest-Style Visual Theme Gallery & Units
        item(key = "profile_appearance", contentType = "profile_appearance") {
            SectionHeader(
                title = "Appearance & Units",
                subtitle = "Curated studio palettes"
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

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = ThemeMode.entries,
                        key = { it.name },
                        contentType = { "theme_swatch" }
                    ) { mode ->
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
                            modifier = Modifier.testTag("theme_${mode.name.lowercase()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("Preferred Units", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    UnitSystem.entries.forEach { sys ->
                        val selected = unitSystem == sys
                        SelectableOptionTile(
                            label = if (sys == UnitSystem.METRIC) "Metric (kg / cm)" else "Imperial (lb / in)",
                            selected = selected,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSetUnitSystem(sys)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("unit_${sys.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // Workout & Rest Timer Preferences
        item(key = "profile_workout_prefs", contentType = "profile_workout_prefs") {
            SectionHeader(title = "Workout & Timer Preferences")
            Spacer(modifier = Modifier.height(8.dp))
            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                Text("Default Rest Timer", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(45, 60, 90, 120, 180).forEach { sec ->
                        val selected = profile.defaultRestSeconds == sec
                        Surface(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 56.dp, minHeight = 48.dp)
                                .clip(KinetiqSquircleSmall)
                                .pressScaleClickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onUpdateProfile(profile.copy(defaultRestSeconds = sec))
                                },
                            shape = KinetiqSquircleSmall,
                            color = if (selected) extras.accentContainer else extras.cardSurfaceElevated,
                            border = BorderStroke(0.5.dp, if (selected) extras.accent else extras.subtleBorder)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${sec}s",
                                    style = NumericSmallStyle,
                                    color = if (selected) extras.accent else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                PreferenceToggleRow(
                    title = "Rest Timer Vibration",
                    subtitle = "Haptic pulse when rest countdown ends",
                    checked = profile.restTimerVibrate,
                    onCheckedChange = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onUpdateProfile(profile.copy(restTimerVibrate = it))
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                PreferenceToggleRow(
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

        // Local Data Ownership & JSON Backup
        item(key = "profile_backup", contentType = "profile_backup") {
            SectionHeader(
                title = "Data Ownership & Backup",
                subtitle = stringResource(R.string.offline_badge)
            )
            Spacer(modifier = Modifier.height(8.dp))
            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "All workouts, routines, food logs, measurements, and photos are stored exclusively on your device. Export a JSON snapshot anytime to back up or move your data.",
                    style = MaterialTheme.typography.bodySmall,
                    color = extras.textMuted
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val stamp = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
                            exportLauncher.launch("kinetiq_backup_$stamp.json")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("profile_export_json_btn"),
                        shape = KinetiqSquircleMedium,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = extras.accent,
                            contentColor = extras.onAccent
                        )
                    ) {
                        Icon(Icons.Rounded.Download, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export JSON", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            importLauncher.launch(arrayOf("application/json", "*/*"))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("profile_import_json_btn"),
                        shape = KinetiqSquircleMedium,
                        border = BorderStroke(0.5.dp, extras.subtleBorder)
                    ) {
                        Icon(Icons.Rounded.Upload, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Import JSON")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                TextButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("profile_reset_data_btn")
                ) {
                    Icon(Icons.Rounded.RestartAlt, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reset Application Data", color = MaterialTheme.colorScheme.error)
                }
            }
        }

        // Privacy, Legal & Setup Card
        item(key = "profile_privacy_setup", contentType = "profile_privacy_setup") {
            SectionHeader(
                title = "Privacy, Legal & Setup",
                subtitle = "Zero telemetry • Transparent local storage"
            )
            Spacer(modifier = Modifier.height(8.dp))
            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = CircleShape,
                    color = extras.successContainer,
                    border = BorderStroke(0.5.dp, extras.success.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = extras.success,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "100% On-Device • Zero Cloud • Zero Ads/Trackers",
                            style = MaterialTheme.typography.labelSmall,
                            color = extras.success,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Kinetiq never requests INTERNET permission or transmits your training, nutrition, or body data.",
                    style = MaterialTheme.typography.bodySmall,
                    color = extras.textMuted
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showPrivacyPolicy = true
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("profile_privacy_policy_btn"),
                        shape = KinetiqSquircleMedium,
                        border = BorderStroke(0.5.dp, extras.subtleBorder)
                    ) {
                        Icon(Icons.Rounded.Lock, null, tint = extras.success, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Privacy Policy", maxLines = 1)
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(KinetiqSquircleMedium)
                            .pressScaleClickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onReopenOnboarding()
                            }
                            .testTag("profile_rerun_onboarding_btn"),
                        shape = KinetiqSquircleMedium,
                        color = extras.accentContainer,
                        border = BorderStroke(0.5.dp, extras.accent.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Tune, null, tint = extras.accent, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Setup Wizard",
                                style = MaterialTheme.typography.labelLarge,
                                color = extras.accent,
                                maxLines = 1
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenDesignKit()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("profile_design_kit_btn"),
                    shape = KinetiqSquircleMedium,
                    border = BorderStroke(1.dp, extras.accent)
                ) {
                    Text(
                        text = "Open v3 Design Kit Preview",
                        style = MaterialTheme.typography.labelLarge,
                        color = extras.accent
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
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

    if (pendingImportUri != null) {
        ConfirmActionDialog(
            title = "Restore Backup?",
            message = "Importing this JSON backup will replace your current workouts, routines, meals, and body logs with the backup file contents.",
            confirmLabel = "Restore Data",
            onConfirm = {
                onImportBackup(pendingImportUri!!)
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
            .width(142.dp)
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
                                tint = if (mode == ThemeMode.LIGHT || mode == ThemeMode.CARBON_EMBER || mode == ThemeMode.MIDNIGHT_COBALT) {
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
                    style = MaterialTheme.typography.labelSmall,
                    color = preview.ink.copy(alpha = 0.65f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SelectableOptionTile(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = KinetiqThemeExtras.colors
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(KinetiqSquircleSmall)
            .pressScaleClickable(scaleDown = 0.96f, onClick = onClick),
        shape = KinetiqSquircleSmall,
        color = if (selected) extras.accentContainer else extras.cardSurfaceElevated,
        border = BorderStroke(0.5.dp, if (selected) extras.accent else extras.subtleBorder)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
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
            Text(label, style = MaterialTheme.typography.labelSmall, color = accentColor)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, style = NumericMediumStyle, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun ProfileMetric(label: String, value: String) {
    val extras = KinetiqThemeExtras.colors
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = extras.textMuted)
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, style = NumericSmallStyle, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun PreferenceToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = extras.textMuted)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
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
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = height,
                        onValueChange = { height = it.filter { c -> c.isDigit() || c == '.' }.take(6) },
                        label = { Text("Height (${unitSystem.lengthUnit})") },
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = weight,
                        onValueChange = { weight = it.filter { c -> c.isDigit() || c == '.' }.take(6) },
                        label = { Text("Weight (${unitSystem.weightUnit})") },
                        textStyle = NumericSmallStyle,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = KinetiqSquircleSmall,
                        modifier = Modifier.weight(1f)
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
                onClick = {
                    val hCm = height.toDoubleOrNull()?.let { UnitConverter.toCm(it, unitSystem) } ?: profile.heightCm
                    val wKg = weight.toDoubleOrNull()?.let { UnitConverter.toKg(it, unitSystem) } ?: profile.currentWeightKg
                    onSave(
                        profile.copy(
                            name = name.trim().ifBlank { "Athlete" },
                            age = age.toIntOrNull()?.coerceIn(13, 100) ?: profile.age,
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
