package com.example.feature.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.database.seed.SeedAssetLoader
import com.example.di.AppContainer
import com.example.di.ViewModelFactories

/** Entry route collecting only [OnboardingViewModel.uiState]. */
@Composable
fun OnboardingRoute(
    appContainer: AppContainer,
    onOpenDesignKit: () -> Unit
) {
    val context = LocalContext.current
    val templates = remember(context) { SeedAssetLoader.programTemplates(context) }
    val vm: OnboardingViewModel = viewModel(
        factory = ViewModelFactories.create { OnboardingViewModel(appContainer, templates) }
    )
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    OnboardingScreen(
        uiState = uiState,
        onNextStep = vm::nextStep,
        onPreviousStep = vm::previousStep,
        onSkip = vm::skipOnboarding,
        onComplete = vm::completeOnboarding,
        onNameChange = vm::setNameInput,
        onSelectUnit = vm::setUnitSystem,
        onSelectPolarity = vm::setThemePolarity,
        onSelectGoal = vm::setGoal,
        onSelectExperience = vm::setExperience,
        onSelectEquipment = vm::setEquipment,
        onSelectDays = vm::setDaysPerWeek,
        onSelectIsMale = vm::setIsMale,
        onAgeChange = vm::setAgeText,
        onHeightChange = vm::setHeightText,
        onWeightChange = vm::setWeightText,
        onSelectActivity = vm::setActivityLevel,
        onSelectTemplate = vm::selectTemplate,
        onPrivacyVisibleChange = vm::setPrivacySheetVisible,
        onOpenDesignKit = onOpenDesignKit
    )
}
