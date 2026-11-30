package com.example.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.common.KinetiqHapticEvent
import com.example.core.designsystem.component.KinetiqPrimaryButton
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme
import com.example.core.designsystem.theme.LocalKinetiqHaptics

@Composable
internal fun OnboardingTopBar(
    currentStep: Int,
    totalSteps: Int,
    onPreviousStep: () -> Unit,
    onOpenDesignKit: () -> Unit,
    onSkip: () -> Unit
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography
    val haptics = LocalKinetiqHaptics.current

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = KinetiqSpacing.Space12, vertical = KinetiqSpacing.Space8),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (currentStep > 0) {
                IconButton(
                    onClick = {
                        haptics.trigger(KinetiqHapticEvent.StepperIncrement)
                        onPreviousStep()
                    },
                    modifier = Modifier
                        .defaultMinSize(minWidth = KinetiqSpacing.MinTouchTarget, minHeight = KinetiqSpacing.MinTouchTarget)
                        .testTag("onboarding_back_btn")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = colors.textPrimary)
                }
            } else {
                Spacer(modifier = Modifier.width(KinetiqSpacing.MinTouchTarget))
            }

            Text(
                text = "STEP ${currentStep + 1} OF $totalSteps",
                style = type.labelMicro,
                color = colors.textSecondary
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = onOpenDesignKit,
                    modifier = Modifier
                        .defaultMinSize(minWidth = KinetiqSpacing.MinTouchTarget, minHeight = KinetiqSpacing.MinTouchTarget)
                        .testTag("onboarding_design_kit_btn")
                ) {
                    Text("UI Kit", style = type.bodySecondary, color = colors.onAccentContainer)
                }
                TextButton(
                    onClick = {
                        haptics.trigger(KinetiqHapticEvent.StepperIncrement)
                        onSkip()
                    },
                    modifier = Modifier
                        .defaultMinSize(minWidth = KinetiqSpacing.MinTouchTarget, minHeight = KinetiqSpacing.MinTouchTarget)
                        .testTag("onboarding_skip_btn")
                ) {
                    Text("Skip", style = type.bodySecondary, color = colors.textSecondary)
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = KinetiqSpacing.ScreenHorizontal, vertical = KinetiqSpacing.Space4),
            horizontalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space8)
        ) {
            repeat(totalSteps) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (index <= currentStep) colors.accent else colors.surfaceElevated)
                )
            }
        }
    }
}

@Composable
internal fun OnboardingBottomBar(
    currentStep: Int,
    totalSteps: Int,
    isSaving: Boolean,
    onNextStep: () -> Unit,
    onComplete: () -> Unit
) {
    val colors = KinetiqTheme.colors
    val haptics = LocalKinetiqHaptics.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding(),
        color = colors.navBar,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = KinetiqSpacing.HairlineWidth, color = colors.borderHairline)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = KinetiqSpacing.ScreenHorizontal, vertical = KinetiqSpacing.Space12)
            ) {
                if (currentStep < totalSteps - 1) {
                    KinetiqPrimaryButton(
                        text = "Continue",
                        onClick = {
                            haptics.trigger(KinetiqHapticEvent.StepperIncrement)
                            onNextStep()
                        },
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_next_btn")
                    )
                } else {
                    KinetiqPrimaryButton(
                        text = if (isSaving) "Preparing Plan..." else "Launch My Plan",
                        onClick = {
                            haptics.trigger(KinetiqHapticEvent.SetComplete)
                            onComplete()
                        },
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_complete_btn")
                    )
                }
            }
        }
    }
}
