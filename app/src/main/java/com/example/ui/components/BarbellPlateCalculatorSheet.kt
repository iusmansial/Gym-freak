package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UnitConverter
import com.example.data.model.UnitSystem
import com.example.ui.theme.KinetiqThemeExtras
import com.example.ui.theme.NumericLargeStyle
import com.example.ui.theme.NumericSmallStyle
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Computes greedy per-side plate breakdown for a barbell load.
 * Returns a list of (plateWeight, countPerSide) pairs in descending plate order.
 */
fun calculatePlatesPerSide(
    targetWeight: Double,
    barWeight: Double,
    availablePlates: List<Double>
): List<Pair<Double, Int>> {
    if (targetWeight <= barWeight) return emptyList()
    var remaining = (targetWeight - barWeight) / 2.0
    val sortedPlates = availablePlates.filter { it > 0.0 }.distinct().sortedDescending()
    val result = mutableListOf<Pair<Double, Int>>()
    for (plate in sortedPlates) {
        if (remaining + 1e-4 >= plate) {
            val count = ((remaining + 1e-4) / plate).toInt()
            if (count > 0) {
                result.add(plate to count)
                remaining -= plate * count
            }
        }
    }
    return result
}

private fun formatPlateNumber(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString()
    else if ((value * 10) % 1.0 == 0.0) String.format(Locale.US, "%.1f", value)
    else String.format(Locale.US, "%.2f", value)
}

private fun plateColor(weight: Double, isMetric: Boolean): Color {
    val kgApprox = if (isMetric) weight else weight / UnitConverter.KG_TO_LB
    return when {
        kgApprox >= 24.0 -> Color(0xFFE11D48) // 25 kg / 55 lb Red
        kgApprox >= 19.0 -> Color(0xFF2563EB) // 20 kg / 45 lb Blue
        kgApprox >= 14.0 -> Color(0xFFEAB308) // 15 kg / 35 lb Yellow
        kgApprox >= 9.0 -> Color(0xFF16A34A)  // 10 kg / 25 lb Green
        kgApprox >= 4.5 -> Color(0xFFE5E7EB)  // 5 kg / 10 lb White
        else -> Color(0xFF94A3B8)             // Micro plates Slate
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarbellPlateCalculatorSheet(
    initialWeightKg: Double,
    unitSystem: UnitSystem,
    onApplyWeightKg: ((Double) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val extras = KinetiqThemeExtras.colors
    val haptics = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isMetric = unitSystem == UnitSystem.METRIC
    val unitLabel = unitSystem.weightUnit

    val barOptions = remember(isMetric) {
        if (isMetric) listOf(20.0, 15.0) else listOf(45.0, 35.0)
    }
    val availablePlates = remember(isMetric) {
        if (isMetric) listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)
        else listOf(45.0, 35.0, 25.0, 10.0, 5.0, 2.5)
    }

    var selectedBarWeight by remember(isMetric) { mutableDoubleStateOf(barOptions.first()) }
    val defaultTarget = remember(initialWeightKg, isMetric) {
        if (initialWeightKg > 0.0) {
            val raw = UnitConverter.displayWeightValue(initialWeightKg, unitSystem)
            ((raw * 2.0).roundToInt() / 2.0).coerceAtLeast(barOptions.first())
        } else {
            if (isMetric) 60.0 else 135.0
        }
    }
    var targetWeight by remember(defaultTarget) { mutableDoubleStateOf(defaultTarget) }
    var weightText by remember(defaultTarget) { mutableStateOf(formatPlateNumber(defaultTarget)) }

    val platesPerSide = remember(targetWeight, selectedBarWeight, availablePlates) {
        calculatePlatesPerSide(targetWeight, selectedBarWeight, availablePlates)
    }
    val loadedPerSide = platesPerSide.sumOf { (w, c) -> w * c }
    val actualLoadedTotal = if (targetWeight <= selectedBarWeight) selectedBarWeight else selectedBarWeight + loadedPerSide * 2.0
    val remainder = ((targetWeight - actualLoadedTotal).coerceAtLeast(0.0))

    fun setWeight(next: Double) {
        val clamped = next.coerceIn(0.0, 600.0)
        targetWeight = clamped
        weightText = formatPlateNumber(clamped)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extras.cardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Barbell Plate Calculator",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Plates loaded per side",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close calculator")
                }
            }

            // Bar weight selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "BAR",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                barOptions.forEach { barWt ->
                    val selected = selectedBarWeight == barWt
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(KinetiqSquircleSmall)
                            .pressScaleClickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedBarWeight = barWt
                                if (targetWeight < barWt) setWeight(barWt)
                            },
                        shape = KinetiqSquircleSmall,
                        color = if (selected) extras.accentContainer else extras.cardSurfaceElevated,
                        border = BorderStroke(
                            0.5.dp,
                            if (selected) extras.accent.copy(alpha = 0.65f) else extras.subtleBorder
                        )
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${formatPlateNumber(barWt)} $unitLabel",
                                style = NumericSmallStyle,
                                color = if (selected) extras.accent else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Target weight input + quick steppers
            OutlinedTextField(
                value = weightText,
                onValueChange = { raw ->
                    val filtered = buildString {
                        var seenDot = false
                        for (ch in raw) {
                            if (ch.isDigit()) append(ch)
                            else if (ch == '.' && !seenDot) {
                                seenDot = true
                                append(ch)
                            }
                        }
                    }.take(6)
                    weightText = filtered
                    filtered.toDoubleOrNull()?.let { targetWeight = it.coerceIn(0.0, 600.0) }
                },
                label = { Text("Total Target Weight ($unitLabel)") },
                singleLine = true,
                textStyle = NumericLargeStyle,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = KinetiqSquircleSmall,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = extras.cardSurfaceElevated,
                    unfocusedContainerColor = extras.cardSurfaceElevated,
                    focusedBorderColor = extras.accent,
                    unfocusedBorderColor = extras.subtleBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("plate_calc_target_input")
            )

            val stepValues = remember(isMetric) {
                if (isMetric) listOf(-5.0, -2.5, 2.5, 5.0) else listOf(-10.0, -5.0, 5.0, 10.0)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                stepValues.forEach { delta ->
                    val label = if (delta > 0) "+${formatPlateNumber(delta)}" else formatPlateNumber(delta)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(KinetiqSquircleSmall)
                            .pressScaleClickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                setWeight((targetWeight + delta).coerceAtLeast(selectedBarWeight))
                            },
                        shape = KinetiqSquircleSmall,
                        color = extras.cardSurfaceElevated,
                        border = BorderStroke(0.5.dp, extras.subtleBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = NumericSmallStyle,
                                color = if (delta > 0) extras.accent else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Visual Plate Stack Diagram (per side)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = KinetiqSquircleMedium,
                color = extras.cardSurfaceElevated,
                border = BorderStroke(0.5.dp, extras.subtleBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "EACH SIDE VISUAL",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Loaded: ${formatPlateNumber(actualLoadedTotal)} $unitLabel",
                            style = NumericSmallStyle,
                            color = extras.accent
                        )
                    }

                    // Horizontal sleeve + plates
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(104.dp)
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Barbell shaft collar
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(14.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF71717A))
                        )
                        Box(
                            modifier = Modifier
                                .width(10.dp)
                                .height(46.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color(0xFFA1A1AA))
                        )
                        Spacer(modifier = Modifier.width(3.dp))

                        if (platesPerSide.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .width(120.dp)
                                    .height(12.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF52525B))
                            )
                        } else {
                            platesPerSide.forEach { (plateWt, count) ->
                                val kgApprox = if (isMetric) plateWt else plateWt / UnitConverter.KG_TO_LB
                                val heightDp = when {
                                    kgApprox >= 20.0 -> 96.dp
                                    kgApprox >= 15.0 -> 82.dp
                                    kgApprox >= 10.0 -> 68.dp
                                    kgApprox >= 5.0 -> 54.dp
                                    else -> 42.dp
                                }
                                val widthDp = when {
                                    kgApprox >= 24.0 -> 24.dp
                                    kgApprox >= 19.0 -> 22.dp
                                    kgApprox >= 14.0 -> 20.dp
                                    kgApprox >= 9.0 -> 18.dp
                                    else -> 18.dp
                                }
                                val color = plateColor(plateWt, isMetric)
                                val textColor = if (kgApprox in 4.5..18.9) Color.Black else Color.White

                                repeat(count) {
                                    Box(
                                        modifier = Modifier
                                            .padding(horizontal = 1.5.dp)
                                            .width(widthDp)
                                            .height(heightDp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(color)
                                            .border(0.5.dp, Color.Black.copy(alpha = 0.3f), RoundedCornerShape(4.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = formatPlateNumber(plateWt),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = if (formatPlateNumber(plateWt).length >= 3) 8.5.sp else 10.sp,
                                                letterSpacing = 0.sp
                                            ),
                                            color = textColor,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(3.dp))
                            Box(
                                modifier = Modifier
                                    .width(26.dp)
                                    .height(12.dp)
                                    .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                                    .background(Color(0xFF71717A))
                            )
                        }
                    }

                    // Breakdown text
                    val breakdownText = if (platesPerSide.isEmpty()) {
                        "Bar only (${formatPlateNumber(selectedBarWeight)} $unitLabel)"
                    } else {
                        platesPerSide.joinToString(", ") { (w, c) ->
                            "${formatPlateNumber(w)} $unitLabel × $c"
                        } + " per side"
                    }
                    Text(
                        text = breakdownText,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (remainder > 0.25) {
                        Text(
                            text = "${formatPlateNumber(remainder)} $unitLabel below nearest standard plate increment",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (onApplyWeightKg != null) {
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onApplyWeightKg(UnitConverter.toKg(actualLoadedTotal, unitSystem))
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("plate_calc_apply_btn"),
                    shape = KinetiqSquircleMedium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extras.accent,
                        contentColor = extras.onAccent
                    )
                ) {
                    Text(
                        text = "Apply ${formatPlateNumber(actualLoadedTotal)} $unitLabel to Set",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
