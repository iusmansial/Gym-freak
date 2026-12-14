package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.KinetiqCard
import com.example.ui.components.KinetiqSquircleMedium
import com.example.ui.components.KinetiqSquircleSmall
import com.example.ui.theme.KinetiqThemeExtras
import kotlinx.coroutines.delay

private const val KINETIQ_POLICY_COPY_TEXT = """KINETIQ PRIVACY POLICY
Effective Date: November 27, 2026

1. DATA OWNERSHIP & ON-DEVICE STORAGE
Your workouts, meals, measurements, and photos are stored locally on your Android device. There are no user accounts and no personal fitness cloud servers.

2. WHAT IS STORED LOCALLY
- Structured data (profile, workouts, routines, exercises, meal logs, water intake, body measurements) is stored privately inside Room SQLite (kinetiq_fitness.db).
- Optional progress photos are copied into app-private storage (filesDir/progress_photos) and never uploaded or exposed to public galleries.

3. ANDROID PERMISSIONS & ADVERTISING
- VIBRATE: Optional tactile cues when a rest timer finishes.
- INTERNET, ACCESS_NETWORK_STATE, & AD_ID: Used strictly by Google AdMob to load and display optional/non-intrusive ads that keep Kinetiq free. Personal fitness logs and photos are never sent to Kinetiq servers.
- Android Photo Picker: Grants access only to the photo you select, with zero broad storage permissions.
- Storage Access Framework: Used only when you choose Export JSON or Import JSON.

4. BACKUP & DELETION CONTROLS
- Export or import portable JSON backups anytime in Profile & Settings.
- Delete individual logs anytime, or tap Reset Application Data to wipe all local logs and progress photos.
- Uninstalling Kinetiq removes all private database and photo storage.

5. HEALTH & NUTRITION DISCLAIMER
Workout cues and Mifflin-St Jeor calorie/macro estimates are for general informational fitness tracking only and do not constitute medical advice."""

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicySheet(onDismiss: () -> Unit) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(2000L)
            copied = false
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extras.cardSurface,
        dragHandle = null,
        modifier = Modifier.testTag("privacy_policy_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.93f)
                .navigationBarsPadding()
        ) {
            // Top bar with trust badge & 48dp close control
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = extras.cardSurface,
                border = BorderStroke(0.5.dp, extras.subtleBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 12.dp, top = 16.dp, bottom = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = extras.successContainer,
                            border = BorderStroke(0.5.dp, extras.success.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = extras.success,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Local-First Vault • Ad-Supported",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extras.success,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Text(
                            text = "Privacy & Data Safety",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDismiss()
                        },
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("privacy_close_btn")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(extras.cardSurfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close Privacy Policy",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "privacy_ownership", contentType = "policy_card") {
                    PolicySectionCard(
                        icon = Icons.Rounded.Lock,
                        iconTint = extras.success,
                        iconContainer = extras.successContainer,
                        title = "Data Ownership",
                        subtitle = "Effective Date: Nov 27, 2026 • Zero Accounts",
                        bullets = listOf(
                            "Your workouts, meals, measurements, and photos belong strictly to you.",
                            "All training logs, nutrition records, and body measurements stay locally on your device with zero user accounts or cloud servers.",
                            "Personal workout data and progress photos are never uploaded off your device."
                        )
                    )
                }

                item(key = "privacy_local_storage", contentType = "policy_card") {
                    PolicySectionCard(
                        icon = Icons.Rounded.Storage,
                        iconTint = extras.accent,
                        iconContainer = extras.accentContainer,
                        title = "What Is Stored Locally",
                        subtitle = "App-Private Room SQLite & Isolated Photo Vault",
                        bullets = listOf(
                            "Profile & Targets: Name alias, age, biological sex setting, height, weight, goal, equipment access, theme, and macro targets.",
                            "Training Logs: Custom exercises, routines, schedules, workout sessions, sets, reps, weights, and personal records inside local Room SQLite.",
                            "Nutrition & Hydration: Meal logs, custom foods, saved recipes, diet planner entries, and daily water logs.",
                            "Progress Photos: Optional check-in photos are copied into app-private filesDir/progress_photos and stay hidden from public galleries."
                        )
                    )
                }

                item(key = "privacy_permissions", contentType = "policy_card") {
                    PolicySectionCard(
                        icon = Icons.Rounded.Security,
                        iconTint = extras.hydration,
                        iconContainer = extras.hydrationContainer,
                        title = "Permissions Used",
                        subtitle = "Strict Data Minimization",
                        bullets = listOf(
                            "VIBRATE: Used solely for optional haptic vibration cues when the rest timer ends.",
                            "INTERNET, ACCESS_NETWORK_STATE & AD_ID: Used strictly by Google AdMob to load/serve ads that keep Kinetiq free; your personal fitness logs and photos stay strictly on-device.",
                            "Android Photo Picker: Grants one-time read access only to the photo you choose, with zero broad media/storage permissions.",
                            "Storage Access Framework (SAF): Triggered only when you tap Export JSON or Import JSON to save or restore a backup file.",
                            "Zero Camera, Location, Contacts, or Microphone permissions requested."
                        )
                    )
                }

                item(key = "privacy_controls", contentType = "policy_card") {
                    PolicySectionCard(
                        icon = Icons.Rounded.DeleteSweep,
                        iconTint = extras.calories,
                        iconContainer = extras.caloriesContainer,
                        title = "Backup & Deletion Controls",
                        subtitle = "Full Portability & Instant Wipe",
                        bullets = listOf(
                            "Export JSON: Create a portable JSON backup anytime from Profile & Settings (progress photos stay locally on-device).",
                            "Import JSON: Restore any compatible Kinetiq backup snapshot via the file picker.",
                            "Granular Delete: Delete individual sessions, exercises, meals, or body check-ins directly inside each tab.",
                            "Reset or Uninstall: Reset Application Data clears all logs and deletes filesDir/progress_photos; uninstalling removes all local app storage."
                        )
                    )
                }

                item(key = "privacy_disclaimer", contentType = "policy_card") {
                    PolicySectionCard(
                        icon = Icons.Rounded.HealthAndSafety,
                        iconTint = extras.fat,
                        iconContainer = extras.cardSurfaceElevated,
                        title = "Medical & Nutrition Disclaimer",
                        subtitle = "Informational Fitness Use Only",
                        bullets = listOf(
                            "Calorie and macronutrient recommendations are calculated locally using the Mifflin-St Jeor equation as general fitness estimates.",
                            "Kinetiq is not a medical device and does not provide clinical, diagnostic, or medical nutrition advice.",
                            "Consult a qualified physician or registered dietitian before starting any intensive training or nutrition program."
                        )
                    )
                }

                item(key = "privacy_copy_action", contentType = "policy_actions") {
                    KinetiqCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FolderShared,
                                contentDescription = null,
                                tint = extras.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Inspect or Share Policy",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Copy the plain-text summary of Kinetiq's privacy commitments to your clipboard.",
                            style = MaterialTheme.typography.bodySmall,
                            color = extras.textMuted
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    @Suppress("DEPRECATION")
                                    clipboardManager.setText(AnnotatedString(KINETIQ_POLICY_COPY_TEXT))
                                    copied = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("privacy_copy_btn"),
                                shape = KinetiqSquircleMedium,
                                border = BorderStroke(
                                    0.5.dp,
                                    if (copied) extras.success else extras.subtleBorder
                                )
                            ) {
                                Icon(
                                    imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    tint = if (copied) extras.success else extras.accent,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (copied) "Copied!" else "Copy Policy Text",
                                    color = if (copied) extras.success else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onDismiss()
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .defaultMinSize(minWidth = 96.dp),
                                shape = KinetiqSquircleMedium,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = extras.accent,
                                    contentColor = extras.onAccent
                                )
                            ) {
                                Text("Close", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PolicySectionCard(
    icon: ImageVector,
    iconTint: Color,
    iconContainer: Color,
    title: String,
    subtitle: String,
    bullets: List<String>
) {
    val extras = KinetiqThemeExtras.colors
    KinetiqCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = KinetiqSquircleSmall,
                color = iconContainer,
                border = BorderStroke(0.5.dp, extras.subtleBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = extras.textMuted
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            bullets.forEach { bullet ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 7.dp)
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(iconTint)
                    )
                    Text(
                        text = bullet,
                        style = MaterialTheme.typography.bodySmall,
                        color = extras.textMuted,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
