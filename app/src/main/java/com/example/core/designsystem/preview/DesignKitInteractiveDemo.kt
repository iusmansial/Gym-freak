package com.example.core.designsystem.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.core.designsystem.component.ConfirmActionDialog
import com.example.core.designsystem.component.GymSetHeaderRow
import com.example.core.designsystem.component.GymSetRow
import com.example.core.designsystem.component.KinetiqBottomNavBar
import com.example.core.designsystem.component.KinetiqNavDestination
import com.example.core.designsystem.component.KinetiqSectionHeader
import com.example.core.designsystem.component.KinetiqSurfaceCard
import com.example.core.designsystem.component.NumericQuickBar
import com.example.core.designsystem.component.RestTimerBar
import com.example.core.designsystem.icon.KinetiqIcons
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.model.SetType
import com.example.core.model.TrackingMode

/** Interactive GymSetRow, RestTimerBar, NumericQuickBar & BottomNav specimen for device inspection. */
@Composable
internal fun GymFloorInteractiveSpecimenSection(
    onRequestDeleteConfirm: () -> Unit
) {
    var weight1 by remember { mutableStateOf("80") }
    var reps1 by remember { mutableStateOf("8") }
    var done1 by remember { mutableStateOf(true) }
    var type1 by remember { mutableStateOf(SetType.WORKING) }

    var bwReps by remember { mutableStateOf("14") }
    var bwDone by remember { mutableStateOf(false) }

    var plankSec by remember { mutableStateOf("60") }
    var plankDone by remember { mutableStateOf(false) }

    var timerRemaining by remember { mutableIntStateOf(72) }
    var timerPaused by remember { mutableStateOf(false) }
    var selectedNav by remember { mutableStateOf("home") }
    var deleteRowPrompt by remember { mutableStateOf(false) }

    KinetiqSectionHeader(
        title = "4. Interactive Gym-Floor Primitives",
        subtitle = "Tap LAST to copy, DONE (56dp) for haptic, or long-press row to test safe delete"
    )
    Spacer(modifier = Modifier.height(KinetiqSpacing.Space8))

    KinetiqSurfaceCard(modifier = Modifier.fillMaxWidth(), padding = KinetiqSpacing.Space12) {
        Column(verticalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8)) {
            GymSetHeaderRow(trackingMode = TrackingMode.WEIGHT_REPS, weightUnitLabel = "kg")
            GymSetRow(
                setNumber = 1,
                setType = type1,
                trackingMode = TrackingMode.WEIGHT_REPS,
                lastHint = "77.5×8",
                weightText = weight1,
                repsOrDurationText = reps1,
                isCompleted = done1,
                isPrBroken = true,
                rpeValue = 8.5f,
                isFocusedWeight = true,
                onCycleSetType = {
                    val all = SetType.entries
                    type1 = all[(all.indexOf(type1) + 1) % all.size]
                },
                onCopyLast = {
                    weight1 = "77.5"
                    reps1 = "8"
                },
                onWeightChange = { weight1 = it },
                onRepsOrDurationChange = { reps1 = it },
                onToggleCompleted = { done1 = !done1 },
                onRequestDelete = { deleteRowPrompt = true }
            )

            GymSetRow(
                setNumber = 2,
                setType = SetType.WORKING,
                trackingMode = TrackingMode.BODYWEIGHT_REPS,
                lastHint = "14",
                weightText = "",
                repsOrDurationText = bwReps,
                isCompleted = bwDone,
                onCycleSetType = {},
                onCopyLast = { bwReps = "14" },
                onWeightChange = {},
                onRepsOrDurationChange = { bwReps = it },
                onToggleCompleted = { bwDone = !bwDone },
                onRequestDelete = { deleteRowPrompt = true }
            )

            GymSetRow(
                setNumber = 3,
                setType = SetType.WORKING,
                trackingMode = TrackingMode.DURATION_SECONDS,
                lastHint = "00:60",
                weightText = "",
                repsOrDurationText = plankSec,
                isCompleted = plankDone,
                onCycleSetType = {},
                onCopyLast = { plankSec = "60" },
                onWeightChange = {},
                onRepsOrDurationChange = { plankSec = it },
                onToggleCompleted = { plankDone = !plankDone },
                onRequestDelete = { deleteRowPrompt = true }
            )
        }
    }

    Spacer(modifier = Modifier.height(KinetiqSpacing.Space12))
    NumericQuickBar(
        decrementLabel = "-2.5",
        incrementLabel = "+2.5",
        onDecrement = {
            val cur = weight1.toDoubleOrNull() ?: 80.0
            weight1 = (cur - 2.5).coerceAtLeast(0.0).toString().removeSuffix(".0")
        },
        onIncrement = {
            val cur = weight1.toDoubleOrNull() ?: 80.0
            weight1 = (cur + 2.5).toString().removeSuffix(".0")
        },
        onOpenPlates = onRequestDeleteConfirm,
        onCopyLast = { weight1 = "77.5"; reps1 = "8" },
        onNextSet = { bwDone = true }
    )

    Spacer(modifier = Modifier.height(KinetiqSpacing.Space12))
    RestTimerBar(
        remainingSeconds = timerRemaining,
        totalSeconds = 90,
        exerciseLabel = "Barbell Bench Press",
        isPaused = timerPaused,
        onAdjustSeconds = { delta -> timerRemaining = (timerRemaining + delta).coerceIn(0, 600) },
        onTogglePause = { timerPaused = !timerPaused },
        onSkip = { timerRemaining = 90 }
    )

    Spacer(modifier = Modifier.height(KinetiqSpacing.Space16))
    KinetiqSectionHeader(
        title = "5. Frosted Glass Navigation & Spring Pill",
        subtitle = "78%–86% translucent chrome, top specular rim & 120fps sliding pill"
    )
    Spacer(modifier = Modifier.height(KinetiqSpacing.Space8))
    KinetiqSurfaceCard(modifier = Modifier.fillMaxWidth(), padding = KinetiqSpacing.Space4) {
        KinetiqBottomNavBar(
            destinations = listOf(
                KinetiqNavDestination("home", "Home", KinetiqIcons.Home),
                KinetiqNavDestination("workouts", "Workouts", KinetiqIcons.FullBody),
                KinetiqNavDestination("nutrition", "Nutrition", KinetiqIcons.Nutrition),
                KinetiqNavDestination("progress", "Progress", KinetiqIcons.Progress),
                KinetiqNavDestination("profile", "Profile", KinetiqIcons.Profile)
            ),
            selectedRoute = selectedNav,
            onSelect = { selectedNav = it },
            applyNavigationBarPadding = false
        )
    }

    if (deleteRowPrompt) {
        ConfirmActionDialog(
            title = "Remove Sample Set?",
            message = "Long-press safely gates set deletion behind confirmation instead of placing delete icons beside DONE.",
            confirmLabel = "Delete Set",
            isDestructive = true,
            onConfirm = { deleteRowPrompt = false },
            onDismiss = { deleteRowPrompt = false }
        )
    }
}
