package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Upload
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserProfileEntity
import com.example.data.model.ActivityLevel
import com.example.data.model.FitnessGoal
import com.example.data.model.ThemeMode
import com.example.data.model.UnitConverter
import com.example.data.model.UnitSystem
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.KinetiqCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.theme.NumericSmallStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileScreen(
    profile: UserProfileEntity,
    totalWorkouts: Int,
    onUpdateProfile: (UserProfileEntity) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetUnitSystem: (UnitSystem) -> Unit,
    onExportBackup: (Uri) -> Unit,
    onImportBackup: (Uri) -> Unit,
    onResetData: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val unitSystem = profile.unitEnum()

    var showEditProfileDialog by remember { mutableStateOf(false) }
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
        item {
            Text(
                text = "Profile & Settings",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Athlete Identity Card
        item {
            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(extras.accentContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = profile.name.take(2).uppercase(),
                                style = MaterialTheme.typography.titleLarge,
                                color = extras.accent
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(profile.name, style = MaterialTheme.typography.headlineSmall)
                            Text(
                                "${profile.goalEnum().label} • $totalWorkouts sessions",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    TextButton(
                        onClick = { showEditProfileDialog = true },
                        modifier = Modifier.testTag("profile_edit_btn")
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
            }
        }

        // Theme & Appearance
        item {
            SectionHeader(title = "Appearance & Units")
            Spacer(modifier = Modifier.height(8.dp))
            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                Text("Theme", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = profile.themeEnum() == mode
                        FilterChip(
                            selected = selected,
                            onClick = { onSetThemeMode(mode) },
                            label = { Text(mode.label.split(" ").first()) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_${mode.name.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = extras.accentContainer,
                                selectedLabelColor = extras.accent
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text("Preferred Units", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    UnitSystem.entries.forEach { sys ->
                        val selected = unitSystem == sys
                        FilterChip(
                            selected = selected,
                            onClick = { onSetUnitSystem(sys) },
                            label = { Text(if (sys == UnitSystem.METRIC) "Metric (kg / cm)" else "Imperial (lb / in)") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("unit_${sys.name.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = extras.accentContainer,
                                selectedLabelColor = extras.accent
                            )
                        )
                    }
                }
            }
        }

        // Workout & Rest Timer Preferences
        item {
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
                        FilterChip(
                            selected = profile.defaultRestSeconds == sec,
                            onClick = { onUpdateProfile(profile.copy(defaultRestSeconds = sec)) },
                            label = { Text("${sec}s") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                PreferenceToggleRow(
                    title = "Rest Timer Vibration",
                    subtitle = "Haptic pulse when rest countdown ends",
                    checked = profile.restTimerVibrate,
                    onCheckedChange = { onUpdateProfile(profile.copy(restTimerVibrate = it)) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                PreferenceToggleRow(
                    title = "Rest Timer Sound Cue",
                    subtitle = "Subtle audio chime at zero",
                    checked = profile.restTimerSound,
                    onCheckedChange = { onUpdateProfile(profile.copy(restTimerSound = it)) }
                )
            }
        }

        // Local Data Ownership & JSON Backup
        item {
            SectionHeader(
                title = "Data Ownership & Backup",
                subtitle = stringResource(R.string.offline_badge)
            )
            Spacer(modifier = Modifier.height(8.dp))
            KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "All workouts, routines, food logs, measurements, and photos are stored exclusively on your device. Export a JSON snapshot anytime to back up or move your data.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val stamp = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
                            exportLauncher.launch("kinetiq_backup_$stamp.json")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("profile_export_json_btn"),
                        shape = RoundedCornerShape(14.dp),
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
                        onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("profile_import_json_btn"),
                        shape = RoundedCornerShape(14.dp)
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
                        .testTag("profile_reset_data_btn")
                ) {
                    Icon(Icons.Rounded.RestartAlt, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reset Application Data", color = MaterialTheme.colorScheme.error)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showEditProfileDialog) {
        EditProfileDialog(
            profile = profile,
            onSave = { updated ->
                onUpdateProfile(updated)
                showEditProfileDialog = false
            },
            onDismiss = { showEditProfileDialog = false }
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
private fun ProfileMetric(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    var height by remember {
        mutableStateOf(
            String.format("%.1f", if (unitSystem == UnitSystem.METRIC) profile.heightCm else profile.heightCm * UnitConverter.CM_TO_IN)
        )
    }
    var weight by remember {
        mutableStateOf(
            String.format("%.1f", UnitConverter.displayWeightValue(profile.currentWeightKg, unitSystem))
        )
    }
    var goal by remember { mutableStateOf(profile.goalEnum()) }
    var activity by remember { mutableStateOf(profile.activityEnum()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Athlete Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it.filter { c -> c.isDigit() } },
                        label = { Text("Age") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = height,
                        onValueChange = { height = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Height (${unitSystem.lengthUnit})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = weight,
                        onValueChange = { weight = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Weight (${unitSystem.weightUnit})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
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
                            label = { Text(g.label) }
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
                            label = { Text(a.label) }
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
                            heightCm = hCm.coerceIn(100.0, 250.0),
                            currentWeightKg = wKg.coerceIn(30.0, 300.0),
                            goal = goal.name,
                            activityLevel = activity.name
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = extras.accent, contentColor = extras.onAccent)
            ) { Text("Save Profile", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
