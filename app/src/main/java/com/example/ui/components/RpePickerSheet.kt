package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ProGymAnalytics
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.theme.NumericMediumStyle
import com.example.ui.theme.NumericSmallStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RpePickerSheet(
    exerciseName: String,
    setNumber: Int,
    currentRpe: Double?,
    onSelectRpe: (Double?) -> Unit,
    onDismiss: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = extras.cardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "RATE EFFORT (RPE / RIR)",
                        style = MaterialTheme.typography.labelMedium,
                        color = extras.accent
                    )
                    Text(
                        text = "$exerciseName • Set $setNumber",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close RPE picker")
                }
            }

            if (currentRpe != null) {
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
                        Text(
                            text = "RPE ${ProGymAnalytics.formatRpe(currentRpe)} (${ProGymAnalytics.formatRirShort(currentRpe)})",
                            style = NumericSmallStyle,
                            color = extras.accent
                        )
                        Text(
                            text = ProGymAnalytics.rpeEffortCue(currentRpe),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 3x3 Grid of RPE 6.0 .. 10.0
            ProGymAnalytics.RPE_OPTIONS.chunked(3).forEach { rowValues ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowValues.forEach { value ->
                        val isSelected = currentRpe != null && kotlin.math.abs(currentRpe - value) < 0.05
                        val toneColor = when {
                            value <= 7.5 -> extras.success
                            value <= 8.5 -> extras.accent
                            else -> extras.fat
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 58.dp)
                                .clip(KinetiqSquircleSmall)
                                .pressScaleClickable(scaleDown = 0.95f) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectRpe(value)
                                }
                                .testTag("rpe_option_${ProGymAnalytics.formatRpe(value)}"),
                            shape = KinetiqSquircleSmall,
                            color = if (isSelected) toneColor.copy(alpha = 0.22f) else extras.cardSurfaceElevated,
                            border = BorderStroke(
                                if (isSelected) 1.5.dp else 0.5.dp,
                                if (isSelected) toneColor else extras.subtleBorder
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = ProGymAnalytics.formatRpe(value),
                                    style = NumericMediumStyle,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) toneColor else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = ProGymAnalytics.formatRirShort(value),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) toneColor else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Used locally for smart overload & recovery",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (currentRpe != null) {
                    TextButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectRpe(null)
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Clear RPE", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
