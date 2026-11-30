package com.example

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.database.KinetiqDatabase
import com.example.core.datastore.UserPreferencesDataStore
import com.example.core.designsystem.component.KinetiqBottomNavBar
import com.example.core.designsystem.theme.KinetiqDesignTheme
import com.example.core.model.MuscleGroup
import com.example.core.model.ThemePolarity
import com.example.core.model.TrackingMode
import com.example.core.model.UnitSystem
import com.example.di.AppContainer
import com.example.domain.WeeklyCadenceSummary
import com.example.feature.home.HomeExercisePreviewItem
import com.example.feature.home.HomeRoute
import com.example.feature.home.HomeScreen
import com.example.feature.home.HomeUiState
import com.example.feature.home.TodayWorkoutCardModel
import com.example.feature.onboarding.OnboardingRoute
import com.example.navigation.KinetiqAppShell
import com.example.navigation.KinetiqRoutes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Stage2UiAndErgonomicsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var dsScope: CoroutineScope
    private lateinit var testDb: KinetiqDatabase
    private lateinit var container: AppContainer

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        dsScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val dsFile = tempFolder.newFile("stage2_prefs_${System.nanoTime()}.preferences_pb").apply { delete() }
        val testDs = UserPreferencesDataStore(
            PreferenceDataStoreFactory.create(scope = dsScope, produceFile = { dsFile })
        )
        testDb = Room.inMemoryDatabaseBuilder(context, KinetiqDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        container = AppContainer(context, databaseOverride = testDb, dataStoreOverride = testDs)
    }

    @After
    fun tearDown() {
        testDb.close()
        dsScope.cancel()
    }

    private fun waitUntilIdleAnd(timeoutMs: Long = 5000L, condition: () -> Boolean) {
        composeRule.waitUntil(timeoutMs) {
            ShadowLooper.idleMainLooper()
            condition()
        }
    }

    @Test
    fun `cold launch with onboarding incomplete renders onboarding without home flash`() {
        composeRule.setContent {
            KinetiqAppShell(appContainer = container)
        }
        waitUntilIdleAnd {
            composeRule.onAllNodesWithTag("onboarding_screen").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("onboarding_screen").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("home_screen").fetchSemanticsNodes().size)
    }

    @Test
    fun `onboarding skip and 3-step completion both persist to DataStore cleanly`() {
        runBlocking(Dispatchers.IO) { container.seedInitializer.ensureSeeded() }
        composeRule.setContent {
            KinetiqDesignTheme(polarity = ThemePolarity.DARK) {
                OnboardingRoute(appContainer = container, onOpenDesignKit = {})
            }
        }
        waitUntilIdleAnd {
            composeRule.onAllNodesWithTag("onboarding_skip_btn").fetchSemanticsNodes().isNotEmpty()
        }

        // Verify 1-tap Skip marks DataStore onboarding complete
        composeRule.onNodeWithTag("onboarding_skip_btn").performClick()
        waitUntilIdleAnd {
            runBlocking(Dispatchers.IO) { container.preferencesRepository.currentPreferences().hasCompletedOnboarding }
        }
        assertTrue(runBlocking(Dispatchers.IO) { container.preferencesRepository.currentPreferences().hasCompletedOnboarding })

        // Reset flag and verify full 3-step flow including Light polarity, 6 days/wk & Launch
        runBlocking(Dispatchers.IO) { container.preferencesRepository.setHasCompletedOnboarding(false) }
        ShadowLooper.idleMainLooper()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_next_btn").assertIsEnabled()
        composeRule.onNodeWithTag("onboarding_identity_list").performScrollToNode(hasTestTag("onboarding_unit_imperial"))
        composeRule.onNodeWithTag("onboarding_unit_imperial").performClick()
        composeRule.onNodeWithTag("onboarding_identity_list").performScrollToNode(hasTestTag("onboarding_theme_light"))
        composeRule.onNodeWithTag("onboarding_theme_light").performClick()
        composeRule.onNodeWithTag("onboarding_next_btn").performClick()

        waitUntilIdleAnd {
            composeRule.onAllNodesWithTag("onboarding_training_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("onboarding_training_list").performScrollToNode(hasTestTag("onboarding_days_6"))
        composeRule.onNodeWithTag("onboarding_days_6").performClick()
        composeRule.onNodeWithTag("onboarding_next_btn").performClick()

        waitUntilIdleAnd {
            composeRule.onAllNodesWithTag("onboarding_complete_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("onboarding_complete_btn").performClick()
        waitUntilIdleAnd {
            runBlocking(Dispatchers.IO) { container.preferencesRepository.currentPreferences().hasCompletedOnboarding }
        }
        val finalPrefs = runBlocking(Dispatchers.IO) { container.preferencesRepository.currentPreferences() }
        assertTrue(finalPrefs.hasCompletedOnboarding)
        assertEquals(ThemePolarity.LIGHT, finalPrefs.themePolarity)
        assertEquals(UnitSystem.IMPERIAL, finalPrefs.unitSystem)
    }

    @Test
    fun `home start button satisfies 56dp height and launches workout in 1 tap`() {
        runBlocking(Dispatchers.IO) {
            container.seedInitializer.ensureSeeded()
            container.routineRepository.applyProgramTemplate("full_body_3d", activate = true)
            // Assign workout cleanly to every day so Home displays a scheduled workout regardless of weekday.
            val plan = container.routineRepository.plansFlow.first().first { it.isActive }
            val routine = container.routineRepository.routinesFlow.first().first { it.planId == plan.id }
            (1..7).forEach { dow -> container.routineRepository.assignRoutineToDay(plan.id, dow, routine.id) }
        }

        var overlayOpened = false
        composeRule.setContent {
            KinetiqDesignTheme(polarity = ThemePolarity.DARK) {
                HomeRoute(
                    appContainer = container,
                    onLiveWorkoutOpened = { overlayOpened = true },
                    onNavigateToWorkouts = {},
                    onNavigateToNutrition = {},
                    onNavigateToProgress = {},
                    onOpenDesignKit = {},
                    onShowMessage = {}
                )
            }
        }

        waitUntilIdleAnd {
            composeRule.onAllNodesWithTag("home_start_workout_button").fetchSemanticsNodes().isNotEmpty()
        }
        val startBtn = composeRule.onNodeWithTag("home_start_workout_button")
        startBtn.assertIsDisplayed()
        startBtn.assertIsEnabled()
        startBtn.assertHeightIsAtLeast(56.dp)
        composeRule.onNodeWithTag("home_water_250").assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithTag("home_water_500").assertHeightIsAtLeast(48.dp)

        startBtn.performClick()
        waitUntilIdleAnd {
            overlayOpened && runBlocking(Dispatchers.IO) { container.database.workoutSessionDao().getActiveSessionOnce() != null }
        }
        val activeSession = runBlocking(Dispatchers.IO) { container.database.workoutSessionDao().getActiveSessionOnce() }
        assertNotNull("Expected active session created by 1-tap Start", activeSession)
        assertTrue(overlayOpened)
    }

    @Test
    fun `imperial units update home water chips to oz and nav bar items meet 48dp touch bounds`() {
        var loggedWaterMl = 0
        val imperialState = HomeUiState(
            isLoading = false,
            unitSystem = UnitSystem.IMPERIAL,
            hasAnyRoutine = false
        )

        composeRule.setContent {
            KinetiqDesignTheme(polarity = ThemePolarity.LIGHT) {
                Column {
                    HomeScreen(
                        uiState = imperialState,
                        onSelectDow = {},
                        onStartRoutine = {},
                        onResumeActive = {},
                        onQuickWorkout = {},
                        onRepeatLast = {},
                        onLogWater = { loggedWaterMl = it },
                        onNavigateToWorkouts = {},
                        onNavigateToNutrition = {},
                        onNavigateToProgress = {},
                        onOpenDesignKit = {},
                        modifier = Modifier.weight(1f)
                    )
                    KinetiqBottomNavBar(
                        destinations = KinetiqRoutes.TopDestinations,
                        selectedRoute = KinetiqRoutes.HOME,
                        onSelect = {}
                    )
                }
            }
        }

        composeRule.onNodeWithText("+8 oz").assertIsDisplayed()
        composeRule.onNodeWithText("+16 oz").assertIsDisplayed()
        composeRule.onNodeWithTag("home_water_250").performClick()
        assertEquals(237, loggedWaterMl)

        KinetiqRoutes.TopDestinations.forEach { dest ->
            composeRule.onNodeWithTag("nav_${dest.route}")
                .assertWidthIsAtLeast(48.dp)
                .assertHeightIsAtLeast(48.dp)
        }
    }
}
