package com.example.feature.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.core.designsystem.component.kinetiqAmbientWash
import com.example.core.designsystem.motion.KinetiqMotion
import com.example.core.designsystem.theme.KinetiqTheme
import com.example.core.model.ActivityLevel
import com.example.core.model.EquipmentAccess
import com.example.core.model.ExperienceLevel
import com.example.core.model.FitnessGoal
import com.example.core.model.ThemePolarity
import com.example.core.model.UnitSystem
import com.example.navigation.LegacyThemeBridge
import com.example.ui.screens.PrivacyPolicySheet

/**
 * Stateless 3-step Kinetiq v3 Onboarding screen aligned strictly to Dual-Polarity tokens,
 * tabular numerals, `>= 48.dp` header controls, and a `56.dp` thumb-zone CTA dock.
 */
@Composable
fun OnboardingScreen(
    uiState: OnboardingUiState,
    onNextStep: () -> Unit,
    onPreviousStep: () -> Unit,
    onSkip: () -> Unit,
    onComplete: () -> Unit,
    onNameChange: (String) -> Unit,
    onSelectUnit: (UnitSystem) -> Unit,
    onSelectPolarity: (ThemePolarity) -> Unit,
    onSelectGoal: (FitnessGoal) -> Unit,
    onSelectExperience: (ExperienceLevel) -> Unit,
    onSelectEquipment: (EquipmentAccess) -> Unit,
    onSelectDays: (Int) -> Unit,
    onSelectIsMale: (Boolean) -> Unit,
    onAgeChange: (String) -> Unit,
    onHeightChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onSelectActivity: (ActivityLevel) -> Unit,
    onSelectTemplate: (String) -> Unit,
    onPrivacyVisibleChange: (Boolean) -> Unit,
    onOpenDesignKit: () -> Unit
) {
    val colors = KinetiqTheme.colors
    BackHandler(enabled = uiState.currentStep > 0) { onPreviousStep() }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas)
            .testTag("onboarding_screen"),
        containerColor = colors.canvas,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            OnboardingTopBar(
                currentStep = uiState.currentStep,
                totalSteps = uiState.totalSteps,
                onPreviousStep = onPreviousStep,
                onOpenDesignKit = onOpenDesignKit,
                onSkip = onSkip
            )
        },
        bottomBar = {
            OnboardingBottomBar(
                currentStep = uiState.currentStep,
                totalSteps = uiState.totalSteps,
                isSaving = uiState.isSaving,
                onNextStep = onNextStep,
                onComplete = onComplete
            )
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = uiState.currentStep,
            transitionSpec = {
                val forward = targetState >= initialState
                val enter = slideInHorizontally(animationSpec = KinetiqMotion.screenSlideSpring()) {
                    if (forward) it / 6 else -it / 6
                } + fadeIn(animationSpec = KinetiqMotion.stateSnap())
                val exit = slideOutHorizontally(animationSpec = KinetiqMotion.screenSlideSpring()) {
                    if (forward) -it / 6 else it / 6
                } + fadeOut(animationSpec = KinetiqMotion.stateSnap())
                enter togetherWith exit
            },
            label = "onboarding_step",
            modifier = Modifier
                .fillMaxSize()
                .kinetiqAmbientWash(
                    accentTint = colors.ambientAccent,
                    slateTint = colors.ambientSlate,
                    heightFraction = 0.36f
                )
                .padding(innerPadding)
        ) { step ->
            when (step) {
                0 -> OnboardingIdentityStep(
                    uiState = uiState,
                    onNameChange = onNameChange,
                    onSelectUnit = onSelectUnit,
                    onSelectPolarity = onSelectPolarity,
                    onOpenPrivacy = { onPrivacyVisibleChange(true) }
                )
                1 -> OnboardingTrainingStep(
                    uiState = uiState,
                    onSelectGoal = onSelectGoal,
                    onSelectExperience = onSelectExperience,
                    onSelectEquipment = onSelectEquipment,
                    onSelectDays = onSelectDays,
                    onSelectIsMale = onSelectIsMale,
                    onAgeChange = onAgeChange,
                    onHeightChange = onHeightChange,
                    onWeightChange = onWeightChange,
                    onSelectActivity = onSelectActivity
                )
                else -> OnboardingPlanStep(
                    uiState = uiState,
                    onSelectTemplate = onSelectTemplate
                )
            }
        }
    }

    if (uiState.showPrivacySheet) {
        LegacyThemeBridge(polarity = uiState.themePolarity) {
            PrivacyPolicySheet(onDismiss = { onPrivacyVisibleChange(false) })
        }
    }
}
