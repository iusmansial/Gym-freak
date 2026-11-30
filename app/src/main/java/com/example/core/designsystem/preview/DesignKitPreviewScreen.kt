package com.example.core.designsystem.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.common.AndroidHapticController
import com.example.core.designsystem.component.ConfirmActionDialog
import com.example.core.designsystem.component.KinetiqChip
import com.example.core.designsystem.component.kinetiqAmbientWash
import com.example.core.designsystem.theme.KinetiqDesignTheme
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme
import com.example.core.model.ThemePolarity
import kotlinx.coroutines.delay

/**
 * Full-screen interactive Design Kit Preview for physical hardware visual verification in Stage 1.
 * Allows instant Obsidian Dark <-> Warm Paper Light toggling across all v3 tokens and primitives.
 */
@Composable
fun DesignKitPreviewScreen(
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val hapticController = remember(context) { AndroidHapticController(context) }
    var polarity by remember { mutableStateOf(ThemePolarity.DARK) }
    var showDestructiveConfirm by remember { mutableStateOf(false) }
    var liveTickSeconds by remember { mutableLongStateOf(83L) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            liveTickSeconds += 1L
        }
    }

    KinetiqDesignTheme(
        polarity = polarity,
        hapticController = hapticController,
        updateSystemBars = false
    ) {
        val colors = KinetiqTheme.colors
        val type = KinetiqTheme.typography

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.canvas)
                .kinetiqAmbientWash(accentTint = colors.ambientAccent, slateTint = colors.ambientSlate)
                .statusBarsPadding()
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = colors.navBar,
                shadowElevation = 0.dp,
                tonalElevation = 0.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = KinetiqSpacing.Space16, vertical = KinetiqSpacing.Space8),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Kinetiq v3 Design Kit", style = type.titleCard, color = colors.textPrimary)
                            Text(
                                text = if (colors.isDark) "Obsidian Dark • #FF4D00" else "Warm Paper Light • #D63B00",
                                style = type.bodySecondary,
                                color = colors.textSecondary
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            KinetiqChip(
                                label = "Dark",
                                selected = polarity == ThemePolarity.DARK,
                                onClick = { polarity = ThemePolarity.DARK },
                                modifier = Modifier.testTag("design_kit_dark_btn")
                            )
                            KinetiqChip(
                                label = "Light",
                                selected = polarity == ThemePolarity.LIGHT,
                                onClick = { polarity = ThemePolarity.LIGHT },
                                modifier = Modifier.testTag("design_kit_light_btn")
                            )
                            IconButton(
                                onClick = onClose,
                                modifier = Modifier
                                    .size(KinetiqSpacing.MinTouchTarget)
                                    .testTag("design_kit_close_btn")
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close Design Kit", tint = colors.textPrimary)
                            }
                        }
                    }
                    HorizontalDivider(thickness = KinetiqSpacing.HairlineWidth, color = colors.borderHairline)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = KinetiqSpacing.ScreenHorizontal,
                    vertical = KinetiqSpacing.Space16
                ),
                verticalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space20)
            ) {
                item(key = "dk_type") { TypographySpecimenSection(liveTickSeconds) }
                item(key = "dk_colors") {
                    ColorSeparationSpecimenSection(onTriggerDestructiveConfirm = { showDestructiveConfirm = true })
                }
                item(key = "dk_rings_assets") { RingsAndAssetsSpecimenSection() }
                item(key = "dk_gym_floor") {
                    GymFloorInteractiveSpecimenSection(onRequestDeleteConfirm = { showDestructiveConfirm = true })
                }
                item(key = "dk_spacer") { Spacer(modifier = Modifier.height(KinetiqSpacing.Space32)) }
            }
        }

        if (showDestructiveConfirm) {
            ConfirmActionDialog(
                title = "Destructive Action Confirmed",
                message = "Notice Crimson (#F43F5E Dark / #BE123C Light) stays reserved for final confirmation gates—never beside Signal Orange primary buttons or DONE checks.",
                confirmLabel = "Confirm Delete",
                isDestructive = true,
                onConfirm = { showDestructiveConfirm = false },
                onDismiss = { showDestructiveConfirm = false }
            )
        }
    }
}
