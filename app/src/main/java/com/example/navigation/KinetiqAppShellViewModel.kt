package com.example.navigation

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.database.entity.WorkoutSessionEntity
import com.example.core.database.repository.WorkoutRepository
import com.example.core.database.seed.SeedDatabaseInitializer
import com.example.core.datastore.PreferencesRepository
import com.example.core.datastore.RoomToDataStoreMigrator
import com.example.core.model.ThemePolarity
import com.example.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class AppShellUiState(
    val isBootReady: Boolean = false,
    val hasCompletedOnboarding: Boolean? = null,
    val themePolarity: ThemePolarity = ThemePolarity.DARK,
    val activeSession: WorkoutSessionEntity? = null,
    val showLiveOverlay: Boolean = false,
    val showDesignKitPreview: Boolean = false
)

/**
 * Minimal root shell ViewModel eliminating the 17-flow root collector bottleneck.
 * Resolves DataStore polarity & onboarding state before rendering Home or Onboarding.
 */
class KinetiqAppShellViewModel(
    preferencesRepository: PreferencesRepository,
    workoutRepository: WorkoutRepository,
    private val seedInitializer: SeedDatabaseInitializer,
    private val roomToDataStoreMigrator: RoomToDataStoreMigrator,
    private val liveOverlayFlow: MutableStateFlow<Boolean>,
    private val designKitFlow: MutableStateFlow<Boolean>
) : ViewModel() {

    constructor(container: AppContainer) : this(
        preferencesRepository = container.preferencesRepository,
        workoutRepository = container.workoutRepository,
        seedInitializer = container.seedInitializer,
        roomToDataStoreMigrator = container.roomToDataStoreMigrator,
        liveOverlayFlow = container.liveWorkoutOverlayVisible,
        designKitFlow = container.designKitPreviewVisible
    )

    private val _isBootReady = MutableStateFlow(false)
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val uiState: StateFlow<AppShellUiState> = combine(
        _isBootReady,
        preferencesRepository.preferencesFlow,
        workoutRepository.activeSessionFlow,
        liveOverlayFlow,
        designKitFlow
    ) { bootReady, prefs, activeSession, showLive, showKit ->
        AppShellUiState(
            isBootReady = bootReady,
            hasCompletedOnboarding = if (bootReady) prefs.hasCompletedOnboarding else null,
            themePolarity = prefs.themePolarity,
            activeSession = activeSession,
            showLiveOverlay = showLive,
            showDesignKitPreview = showKit
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppShellUiState())

    init {
        viewModelScope.launch {
            seedInitializer.ensureSeeded()
            roomToDataStoreMigrator.migrateIfNeeded()
            _isBootReady.value = true
        }
    }

    fun openLiveOverlay() {
        liveOverlayFlow.value = true
    }

    fun openDesignKitPreview() {
        designKitFlow.value = true
    }

    fun closeDesignKitPreview() {
        designKitFlow.value = false
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }
}
