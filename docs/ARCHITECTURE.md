# Kinetiq — Target Production Architecture (`v3.0`)

**Authoritative Companion Docs:** [AUDIT.md](file:///home/usman/workspace/my%20work/apps/gym-freak/docs/AUDIT.md), `docs/DESIGN_SYSTEM.md`, `docs/PRD.md`, `docs/ROADMAP.md`, `AGENTS.md`

---

## 1. Namespace & Modular Feature-First Package Structure

### 1.1 Namespace Decision: Refactor Under `com.example.*` (Preserving `applicationId`)

All target modules and feature packages live under **`app/src/main/java/com/example/`**, preserving:
- `applicationId = "com.aistudio.kinetiq.vxrmkp"` (Play Store & OS install identity)
- `namespace = "com.example"` (`com.example.R`, `com.example.BuildConfig`)
- `com.example.MainActivity` (exact launcher `ComponentName` in `AndroidManifest.xml`)
- Room database filename `"kinetiq_fitness.db"` and JSON `"app": "Kinetiq"`

**Explicit Justification:**
1. **Upgrade Safety for Existing Users:** Android home-screen shortcuts bind to `com.aistudio.kinetiq.vxrmkp/com.example.MainActivity`. Keeping `com.example.MainActivity` avoids launcher shortcut loss or `<activity-alias>` manifest hacks.
2. **Zero Persistence Coupling:** Room binds to SQLite table/column names (`@Entity(tableName = ...)`) and `BackupManager` binds to explicit JSON field keys—never Kotlin package paths—so moving classes inside `com.example.core.*` and `com.example.feature.*` has zero impact on existing v1–v4 SQLite databases or JSON backups.
3. **Incremental Strangler Migration:** Features can migrate one slice at a time across Stages 1–7 while `DatabaseMigrationAndPersistenceTest`, `FitnessCoreUnitTest`, and `R` imports stay green on every commit.

### 1.2 Target Package Tree (Single-Module Feature-First Layout)

Every `.kt` file under `app/src/main/java/com/example/` obeys a **hard `<= 250`-line ceiling**.

```text
app/src/main/
├── assets/seed/
│   ├── exercises.json                  # 110+ exercises with trackingMode + metadata
│   ├── foods.json                      # 56+ offline foods
│   ├── programs.json                   # 5 structured training splits
│   ├── saved_meals.json                # 5 starter saved meals
│   └── diet_plan.json                  # 28 weekly diet plan entries
└── java/com/example/
    ├── KinetiqApplication.kt           # Holds lazy AppContainer; schedules/cleanups
    ├── MainActivity.kt                 # edge-to-edge + KinetiqAppShell
    ├── di/
    │   ├── AppContainer.kt             # Singleton DB, DataStore, Repositories, Engines
    │   └── ViewModelFactories.kt       # Lightweight typed ViewModelProvider.Factory helpers
    ├── core/
    │   ├── model/                      # Pure Kotlin domain enums & value models (no Android deps)
    │   │   ├── TrainingEnums.kt        # MuscleGroup, Equipment, TrackingMode, SetType, SessionStatus
    │   │   ├── ProfileEnums.kt         # FitnessGoal, ActivityLevel, ExperienceLevel, EquipmentAccess
    │   │   ├── NutritionEnums.kt       # MealType, FoodCategory, MacroEstimate
    │   │   ├── PreferenceEnums.kt      # ThemeMode (DARK/LIGHT/SYSTEM), UnitSystem
    │   │   └── DomainModels.kt         # ExerciseRecord, CoachingGuide, ActiveRestTimer, PreviousSetHint
    │   ├── common/                     # Pure JVM utilities & engines (<250 LOC each)
    │   │   ├── DateUtils.kt            # ThreadLocal Locale.US ISO dates, week strip, midnight check
    │   │   ├── UnitConverter.kt        # Locale.US safe kg/lb, cm/in, ml/oz formatting
    │   │   ├── RestTimerEngine.kt      # Epoch-based remaining/completion calculation
    │   │   ├── PrCalculator.kt         # Epley 1RM, PR detection, streak calculation
    │   │   ├── MacroEngine.kt          # Mifflin-St Jeor BMR/TDEE, macro calorie split %
    │   │   ├── PlateCalculator.kt      # calculatePlatesPerSide() greedy barbell solver
    │   │   └── HapticController.kt     # 5 canonical cues: SetComplete, PrBroken, RestTimerFinished, StepperIncrement, ValidationReject
    │   ├── datastore/
    │   │   ├── UserPreferencesKeys.kt  # DataStore Preferences.Key definitions
    │   │   ├── UserPreferencesDataStore.kt # preferencesDataStore("kinetiq_prefs") Flow & atomic writers
    │   │   ├── PreferencesRepository.kt    # Clean interface + DataStore-backed implementation
    │   │   └── RoomToDataStoreMigrator.kt  # Atomic one-time v4 user_profile -> DataStore migration
    │   ├── database/
    │   │   ├── KinetiqDatabase.kt      # version = 5, exportSchema = true
    │   │   ├── entity/
    │   │   │   ├── ProfileEntities.kt
    │   │   │   ├── ExerciseEntities.kt
    │   │   │   ├── WorkoutPlanEntities.kt
    │   │   │   ├── WorkoutSessionEntities.kt
    │   │   │   ├── NutritionEntities.kt
    │   │   │   └── ProgressEntities.kt
    │   │   ├── dao/
    │   │   │   ├── UserProfileDao.kt
    │   │   │   ├── ExerciseDao.kt
    │   │   │   ├── WorkoutPlanDao.kt
    │   │   │   ├── WorkoutSessionDao.kt    # Scoped/windowed session, set, & LAST-set queries
    │   │   │   ├── NutritionDao.kt         # Date-windowed meal_logs & water_logs queries
    │   │   │   └── BodyProgressDao.kt      # Windowed weight trend & check-in paging
    │   │   ├── migration/
    │   │   │   └── KinetiqMigrations.kt    # MIGRATION_1_2 .. MIGRATION_4_5
    │   │   ├── seed/
    │   │   │   ├── SeedAssetLoader.kt      # Lazy JSON asset parser + cache
    │   │   │   └── SeedDatabaseInitializer.kt # Incremental, onboarding-aware seeder
    │   │   └── repository/
    │   │       ├── WorkoutRepository.kt    # Active session, sets, repeat, finish, divergence check
    │   │       ├── RoutineRepository.kt    # Plans, routines, weekly schedule, apply template
    │   │       ├── ExerciseRepository.kt   # Library, favorites, usage tracking, custom CRUD
    │   │       ├── NutritionRepository.kt  # Scoped logs, saved meals, quick-add, diet plan, water
    │   │       ├── ProgressRepository.kt   # Measurements, PR queries, muscle volume, photos
    │   │       └── ProfileRepository.kt    # Athlete biometrics & macro targets
    │   ├── backup/
    │   │   ├── JsonBackupExporter.kt   # schemaVersion = 4 JSON serializer
    │   │   ├── JsonBackupImporter.kt   # db.withTransaction atomic restore + v1..v4 compat
    │   │   ├── CsvExporter.kt          # Human-readable workout & nutrition CSV exports
    │   │   └── PhotoVaultManager.kt    # filesDir/progress_photos copy, orphan cleanup, wipe
    │   ├── designsystem/
    │   │   ├── theme/                  # KinetiqColors (Obsidian Dark + Warm Paper Light), KinetiqTheme, KinetiqType (multi-weight TTFs + tnum), KinetiqSpacing, KinetiqShapes
    │   │   ├── component/              # KinetiqSurfaceCard, KinetiqPrimaryButton, KinetiqSecondaryButton, KinetiqBottomNavBar, KinetiqModalSheet, GymSetRow, RestTimerBar, NumericQuickBar, ActivityRings, MacroProgressBar, InlineMetricTile, EmptyStateView, MuscleCategoryThumbnail, ConfirmActionDialog
    │   │   └── icon/                   # WorkoutIcons.kt, MetricIcons.kt, KinetiqIcons.kt
    │   └── ui/                         # Domain-aware shared sheets & charts
    │       ├── Charts.kt
    │       ├── BarbellPlateCalculatorSheet.kt
    │       ├── PlateStackVisual.kt
    │       └── picker/
    │           ├── ExerciseFilterEngine.kt
    │           ├── ExercisePickerSheet.kt
    │           ├── ExercisePickerRow.kt
    │           └── CreateCustomExerciseSheet.kt
    ├── domain/
    │   ├── StartWorkoutUseCase.kt
    │   ├── FinishWorkoutUseCase.kt     # Warmup exclusion, PR detection, routine divergence check
    │   ├── BuildProgramUseCase.kt
    │   ├── PreviousSetLookupUseCase.kt # Per-(exerciseId, setNumber) LAST values
    │   ├── WeeklyMuscleVolumeUseCase.kt
    │   └── CoachingGuideProvider.kt    # Structured form cues
    ├── feature/
    │   ├── home/                       # HomeRoute, HomeScreen, HomeViewModel, HomeUiState, WeekCadenceStrip, TodayWorkoutHeroCard, HomeNutritionCard
    │   ├── workout/                    # LiveWorkoutRoute, LiveWorkoutScreen, LiveWorkoutViewModel, LiveWorkoutUiState, LiveExerciseCard, FormCoachSheet, WorkoutCompletionDialog, RestTimerNotificationHelper
    │   ├── routines/                   # WorkoutsHubScreen, ScheduleTab, RoutinesTab, HistoryTab, RoutineEditorSheet, ProgramTemplatesSheet, RoutinesViewModel
    │   ├── library/                    # LibraryTab, ExerciseDetailSheet, CustomExerciseDialog, LibraryViewModel
    │   ├── nutrition/                  # NutritionRoute, NutritionScreen, NutritionViewModel, DailyLogTab, DietPlannerTab, RecipesTab, AddFoodSheet, QuickCaloriesTab, CustomFoodDialog, CreateRecipeDialog, NutritionTargetsDialog, EditDietPlanDialog
    │   ├── progress/                   # ProgressRoute, ProgressScreen, ProgressViewModel, OverviewTab, BodyPhotosTab, StrengthTab, WeeklyMuscleBalanceCard, BodyCheckInDialog
    │   ├── onboarding/                 # OnboardingRoute, OnboardingScreen, OnboardingViewModel, OnboardingIdentityStep, OnboardingTrainingStep, OnboardingPlanStep
    │   └── settings/                   # SettingsRoute, ProfileSettingsScreen, ProfileSettingsViewModel, EditProfileDialog, PrivacyPolicySheet, BackupRestoreSection
    └── navigation/
        ├── KinetiqRoutes.kt
        ├── KinetiqNavHost.kt
        └── KinetiqAppShell.kt          # Minimal shell: collects ONLY themeMode, showOnboarding, activeSession badge
```

---

## 2. Layer Separation, DI & Unidirectional Data Flow (UDF)

### 2.1 Manual `AppContainer` DI vs. Hilt Tradeoff

- **Decision:** Use explicit **`AppContainer` + `ViewModelProvider.Factory`** (`di/AppContainer.kt`, `di/ViewModelFactories.kt`) instead of Dagger/Hilt.
- **Tradeoff Evaluation:**
  - *Single-module Android app with 8 feature ViewModels and 6 repositories:* Hilt introduces annotation-processing build overhead on every clean/incremental Kotlin compile, runtime reflection/generated factories, and additional R8 keep surface, slowing the `<5s` incremental compile feedback loop.
  - *Constructor-injected `AppContainer`:* Exposes interfaces (`WorkoutRepository`, `PreferencesRepository`, etc.) so all ViewModels and UseCases are 100% unit-testable with pure fakes/in-memory implementations while keeping zero codegen overhead beyond Room KSP. Migration to Hilt later remains trivial because dependencies are already constructor-injected.

### 2.2 Unidirectional Data Flow & Eliminating Prop Drilling

```text
[Room SQLite / DataStore]
          │  (date-windowed / session-scoped Flows)
          ▼
[Repositories & Domain UseCases]
          │  (combined & mapped on Dispatchers.Default)
          ▼
[Feature ViewModel] ──► StateFlow<FeatureUiState> (Immutable) + SharedFlow<UiEvent>
          │
          ▼
[FeatureRoute @Composable] ──► Collects ONLY its own UiState via collectAsStateWithLifecycle()
          │
          ▼
[Stateless Feature Screen + core/designsystem Primitives] ──► Dispatches typed Intent/Action
```

- **Eliminating `KinetiqApp` Prop Drilling:** `KinetiqAppShell` collects only `themeMode`, `hasCompletedOnboarding`, `activeSessionSummary` (for the persistent workout resume pill), and `restTimerBannerState`. Each destination (`HomeRoute`, `NutritionRoute`, `ProgressRoute`, `RoutinesRoute`, `SettingsRoute`, `LiveWorkoutRoute`) creates its own scoped `FeatureViewModel` via `viewModel(factory = ...)` and owns its own UI state and snackbar/sheet events.
- **Process-Death Rest Timer & Screen Wake Architecture:**
  - `LiveWorkoutRoute` enables `FLAG_KEEP_SCREEN_ON` (via `DisposableEffect` on `LocalView` / `window` when `uiState.keepScreenOn == true`).
  - `UserPreferencesDataStore` persists `restTimerEndEpochMs`, `restTimerTotalSec`, `restTimerPausedRemainingSec`, `restTimerIsPaused`, and `restTimerLabel`. `RestTimerEngine` computes `remainingSeconds = ceil((endEpochMs - nowMs) / 1000.0)` dynamically on tick and on process recreation—eliminating countdown drift and RAM loss!
  - `RestTimerNotificationHelper` schedules an exact/inexact notification/alarm chime (via `NotificationManager` channel + `WorkManager` / `AlarmManager` fallback when backgrounded) and cleanly releases `ToneGenerator` inside a dedicated audio helper rather than `ViewModel`.
  - Active session elapsed time computes live from `(nowMs - startTimeMillis) / 1000 - accumulatedPausedSeconds` (and freezes at `pausedAtEpochMs` when paused), using new `workout_sessions.pausedAtEpochMs` and `workout_sessions.accumulatedPausedSeconds` columns in `v5`, fixing the `durationSeconds > 0L` rewind bug and eliminating the stale `00:00` finish-dialog bug.

---

## 3. Database, DataStore & Safe Migration Strategy (`v4 -> v5`)

### 3.1 Split: Room (`user_profile`) vs. `UserPreferencesDataStore` (`kinetiq_prefs`)

Moving volatile preferences and process-death timer fields out of the 22-column `user_profile` Room table eliminates read-modify-write `.copy(...)` races and prevents unnecessary SQLite table invalidations on UI settings toggles.

| Store | Fields Owned |
| :--- | :--- |
| **`UserPreferencesDataStore`** (`kinetiq_prefs`) | `themeMode` (`DARK` / `LIGHT` / `SYSTEM`), `unitSystem` (`METRIC` / `IMPERIAL`), `hasCompletedOnboarding` (`Boolean`), `defaultRestSeconds` (`Int`), `restTimerVibrate` (`Boolean`), `restTimerSound` (`Boolean`), `keepScreenOn` (`Boolean`, default `true`), `restTimerEndEpochMs` (`Long`), `restTimerTotalSec` (`Int`), `restTimerPausedRemainingSec` (`Int`), `restTimerIsPaused` (`Boolean`), `restTimerLabel` (`String`), `roomPrefsMigrated` (`Boolean`). |
| **Room `user_profile`** (`ProfileRepository`) | Athlete profile & nutrition goals: `id = 1`, `name`, `age`, `isMale`, `heightCm`, `currentWeightKg`, `goal`, `activityLevel`, `experienceLevel`, `equipmentAccess`, `dailyCalorieTarget`, `proteinTargetG`, `carbsTargetG`, `fatTargetG`, `waterTargetMl` (plus legacy columns retained cleanly on SQLite row for backwards compatibility until table cleanup, ignored by DataStore-backed prefs). |

**Atomic One-Time Upgrade (`RoomToDataStoreMigrator`):**
On app startup before routing (`AppContainer` init), if `roomPrefsMigrated == false`:
1. Read `userProfileDao.getProfileOnce()`.
2. If non-null (existing v1–v4 user): atomically `dataStore.edit { ... }` copying `themeMode = ThemeMode.fromStored(p.themeMode).name` (mapping legacy `OBSIDIAN_VOLT`, `CARBON_EMBER`, `ARCTIC_MINT`, `MIDNIGHT_COBALT` -> `DARK`, `LIGHT` -> `LIGHT`, `SYSTEM` -> `SYSTEM`), `unitSystem`, `hasCompletedOnboarding`, `defaultRestSeconds`, `restTimerVibrate`, `restTimerSound`, and setting `roomPrefsMigrated = true`.
3. If null (brand-new install): set `hasCompletedOnboarding = false`, `themeMode = ThemeMode.DARK.name`, `roomPrefsMigrated = true`.

### 3.2 Room `v4 -> v5` Migration & Schema Export

- Enable schema export in `app/build.gradle.kts`:
  ```kotlin
  ksp {
      arg("room.schemaLocation", "$projectDir/schemas")
      arg("room.incremental", "true")
  }
  ```
- Set `@Database(..., version = 5, exportSchema = true)` in `KinetiqDatabase.kt`. Commit `app/schemas/com.example.core.database.KinetiqDatabase/4.json` & `5.json`. Never enable `fallbackToDestructiveMigration()`.
- **Exact `MIGRATION_4_5` DDL:**
  1. `ALTER TABLE exercises ADD COLUMN trackingMode TEXT NOT NULL DEFAULT 'WEIGHT_REPS'`
  2. Data backfill inside `MIGRATION_4_5` for existing seeded exercises:
     - `UPDATE exercises SET trackingMode = 'BODYWEIGHT_REPS' WHERE isBodyweight = 1`
     - `UPDATE exercises SET trackingMode = 'DURATION_SECONDS' WHERE name LIKE '%(Seconds)%' OR name LIKE '%Hold%'`
     - `UPDATE exercises SET trackingMode = 'DISTANCE_TIME' WHERE equipment = 'CARDIO_MACHINE' OR name LIKE '%(min)%' OR name LIKE '%500m%'`
  3. `ALTER TABLE routine_exercises ADD COLUMN supersetGroupId TEXT DEFAULT NULL`
  4. `ALTER TABLE session_exercises ADD COLUMN supersetGroupId TEXT DEFAULT NULL`
  5. `ALTER TABLE workout_sessions ADD COLUMN pausedAtEpochMs INTEGER DEFAULT NULL`
  6. `ALTER TABLE workout_sessions ADD COLUMN accumulatedPausedSeconds INTEGER NOT NULL DEFAULT 0`
  7. `ALTER TABLE workout_sets ADD COLUMN durationSeconds INTEGER DEFAULT NULL`
  8. `ALTER TABLE workout_sets ADD COLUMN rpe REAL DEFAULT NULL`
  9. Composite indices for fast scoped queries:
     - `CREATE INDEX IF NOT EXISTS index_session_exercises_exerciseId_sessionId ON session_exercises (exerciseId, sessionId)`
     - `CREATE INDEX IF NOT EXISTS index_meal_logs_dateIso_mealType ON meal_logs (dateIso, mealType)`

### 3.3 Replacing Unbounded Full-Table Flows with Scoped SQL Queries

| Legacy Full-Table Query | Target Scoped DAO Query | Impact |
| :--- | :--- | :--- |
| `observeAllSessionExercises()` + `observeAllSets()` | `observeSessionExercises(sessionId)` + `observeSetsForSession(sessionId)` (JOIN on `session_exercises`) | Live workout observes only the active session's ~15–30 sets, not thousands of historical rows. |
| `previousPerformanceMap` combining 3 full tables | `getLatestCompletedSetsForExercises(exerciseIds: List<Long>)` keyed by `(exerciseId, setNumber)` | O(exercises-in-session) indexed lookup for per-set `LAST` ghosting. |
| `observeCompletedSessions()` | `observeRecentCompletedSessions(limit: Int)` + `observeSessionsBetween(startIso, endIso)` + `observeTotalCompletedCount()` | Home/Progress/History load bounded pages & SQL aggregates instead of scanning lifetime history. |
| `observeAllMealLogs()` / `observeAllWaterLogs()` | `observeMealLogsForDate(dateIso)` + `observeDailyCalorieTotalsBetween(startIso, endIso)` + `observeWaterSumForDate(dateIso)` | Typing/logging food only recomputes the selected day + 7-day SQL `SUM(...)` group projections. |
| `observeAll()` on `body_progress` | `observeBodyProgressSince(cutoffIso)` + `observeLatestBodyProgress()` + `observeBodyProgressPaged(limit, offset)` | Weight charts & measurement tiles avoid loading full historical rows + photo paths unnecessarily. |

### 3.4 Transactional Backup, Photo Vault Cleanup & CSV Export

- **`JsonBackupImporter` (`db.withTransaction`):** Parse and validate the entire JSON structure (`app == "Kinetiq"`, required keys, array integrity) **in memory before opening a DB write**, then run all `clear*()` and `insert*()` calls + `PreferencesRepository` updates inside `db.withTransaction { ... }`. If any error occurs, Room rolls back 100% cleanly—zero partial-wipe data loss. Bump backup `schemaVersion = 4` while preserving full `opt*()` backward compatibility with `v1`/`v2`/`v3` backups.
- **`PhotoVaultManager`:** Preserves relative photo filenames (`progress_<uuid>.jpg`) in `BodyProgressEntity` during same-device JSON backup/restore (checking `File(filesDir, "progress_photos/$filename").exists()` on restore so valid local photos aren't orphaned with `photoPath = null`), and deletes the `.jpg` file whenever `ProgressRepository.deleteBodyProgress(entry)` removes a check-in.
- **`CsvExporter`:** Generates RFC-4180 escaped CSV exports via SAF (`CreateDocument("text/csv")`) for **Workout History** (`date,routine,exercise,set_number,set_type,weight_kg,reps,duration_sec,rpe`) and **Nutrition Logs** (`date,meal_type,food_name,serving,qty,calories,protein_g,carbs_g,fat_g`).

---

## 4. Hard `<= 250`-Line Cap & File Decomposition Plan

Every file currently `> 250` LOC maps to cohesive `<= 250`-line target files:

| Legacy File (LOC) | Target Decomposed Files (Each `<= 250` LOC) |
| :--- | :--- |
| `WorkoutsScreen.kt` (1,833) | `WorkoutsHubScreen.kt`, `ScheduleTab.kt`, `RoutinesTab.kt`, `HistoryTab.kt`, `ProgramTemplatesSheet.kt`, `PlanDialogs.kt` + `feature/library/LibraryTab.kt`, `ExerciseDetailSheet.kt`, `CustomExerciseDialog.kt` |
| `OnboardingScreen.kt` (1,771) | `OnboardingScreen.kt`, `OnboardingViewModel.kt`, `OnboardingIdentityStep.kt`, `OnboardingTrainingStep.kt`, `OnboardingPlanStep.kt` (trimmed from 4 steps to <=3 focused steps; duplicated theme swatch map eliminated!) |
| `LiveWorkoutScreen.kt` (1,736) | `LiveWorkoutScreen.kt`, `LiveWorkoutHeader.kt`, `LiveExerciseCard.kt`, `core/designsystem/component/GymSetRow.kt`, `RestTimerBar.kt`, `NumericQuickBar.kt`, `FormCoachSheet.kt`, `WorkoutCompletionDialog.kt` |
| `NutritionDialogs.kt` (1,414) | `AddFoodSheet.kt`, `AddFoodFoodsTab.kt`, `QuickCaloriesTab.kt`, `CustomFoodDialog.kt`, `CreateRecipeDialog.kt`, `NutritionTargetsDialog.kt`, `EditDietPlanDialog.kt` |
| `SeedData.kt` (1,305) | Moved out of Kotlin source into `app/src/main/assets/seed/{exercises,foods,programs,saved_meals,diet_plan}.json` + `SeedAssetLoader.kt` (~140 LOC) + `SeedDatabaseInitializer.kt` (~120 LOC) |
| `ProfileScreen.kt` (1,219) | `ProfileSettingsScreen.kt`, `AthleteProfileCard.kt`, `MacroGoalsCard.kt`, `AppearanceUnitsCard.kt`, `TimerPreferencesCard.kt`, `BackupRestoreSection.kt`, `EditProfileDialog.kt` |
| `HomeScreen.kt` (1,126) | `HomeScreen.kt`, `HomeHeader.kt`, `WeekCadenceStrip.kt`, `TodayWorkoutHeroCard.kt`, `HomeActivitySummaryCard.kt`, `HomeNutritionCard.kt`, `HomeHydrationStrip.kt` |
| `NutritionScreen.kt` (1,098) | `NutritionScreen.kt`, `DailyLogTab.kt`, `CalorieMacroHeroCard.kt`, `MealBlockCard.kt`, `HydrationCard.kt`, `DietPlannerTab.kt`, `RecipesTab.kt` |
| `ProgressScreen.kt` (1,005) | `ProgressScreen.kt`, `OverviewTab.kt`, `WeeklyMuscleBalanceCard.kt`, `BodyPhotosTab.kt`, `StrengthTab.kt`, `BodyCheckInDialog.kt` |
| `FitnessRepository.kt` (952) | Split into 6 single-responsibility repositories under `core/database/repository/`: `WorkoutRepository.kt`, `RoutineRepository.kt`, `ExerciseRepository.kt`, `NutritionRepository.kt`, `ProgressRepository.kt`, `ProfileRepository.kt` + `core/common/DateUtils.kt` |
| `ExercisePickerSheet.kt` (929) | `ExerciseFilterEngine.kt`, `ExercisePickerSheet.kt`, `ExercisePickerRow.kt`, `CreateCustomExerciseSheet.kt` |
| `FitnessViewModel.kt` (893) | Split across 7 focused ViewModels: `HomeViewModel`, `LiveWorkoutViewModel`, `RoutinesViewModel`, `LibraryViewModel`, `NutritionViewModel`, `ProgressViewModel`, `OnboardingViewModel`, `ProfileSettingsViewModel` + pure `domain/` & `core/common/` engines |
| `BackupManager.kt` (655) | `JsonBackupExporter.kt`, `JsonBackupImporter.kt`, `CsvExporter.kt`, `PhotoVaultManager.kt` |
| `CommonComponents.kt` (583) | Individual primitives in `core/designsystem/component/`: `KinetiqSurfaceCard.kt`, `KinetiqButtons.kt`, `ActivityRings.kt`, `MacroProgressBar.kt`, `EmptyStateView.kt`, `ConfirmActionDialog.kt` |
| `KinetiqApp.kt` (532) | `KinetiqRoutes.kt`, `KinetiqNavHost.kt`, `KinetiqAppShell.kt`, `core/designsystem/component/KinetiqBottomNavBar.kt` |
| `BarbellPlateCalculatorSheet.kt` (462) | `core/common/PlateCalculator.kt`, `BarbellPlateCalculatorSheet.kt`, `PlateStackVisual.kt` |
| `RoutineEditorSheet.kt` (459) | `RoutineEditorSheet.kt`, `RoutineExerciseDraftRow.kt` |
| `PrivacyPolicySheet.kt` (432) | `PrivacyPolicySheet.kt`, `PrivacyPolicyContent.kt` |
| `KinetiqIcons.kt` (366) | `WorkoutIcons.kt`, `MetricIcons.kt`, `KinetiqIcons.kt` |
| `Entities.kt` (328) & `Daos.kt` (318) | Split into 6 `core/database/entity/*Entities.kt` and 6 `core/database/dao/*Dao.kt` files |
| `Color.kt` (262) | Consolidated into `KinetiqColors.kt` (~120 LOC) with Dual-Polarity Obsidian Dark + Warm Paper Light tokens |
| `DatabaseMigrationAndPersistenceTest.kt` (778) & `FitnessCoreUnitTest.kt` (459) | Split tests per domain: `MigrationV1ToV5Test.kt`, `WorkoutRepositoryTest.kt`, `NutritionRepositoryTest.kt`, `BackupTransactionTest.kt`, `PrAndStreakTest.kt`, `MacroAndPlateTest.kt`, `RestTimerEngineTest.kt` |

---

## 5. Automated Testing & Verification Strategy (4-Tier Pyramid)

| Tier | Scope & Runner | Mandatory Coverage Targets |
| :--- | :--- | :--- |
| **Tier 1: Pure JVM Domain & Engine Tests** (`app/src/test/`, JUnit 4, <2s) | Zero Android framework dependencies. Tests `core/common/*`, `core/model/*`, `domain/*`, and `ViewModel` state reducers using in-memory repository fakes. | `RestTimerEngine` (epoch math, pause/resume, process-death recomputation), `PrCalculator` (Epley 1RM, warmup exclusion, streak edge cases), `MacroEngine` (Mifflin-St Jeor, split %), `PlateCalculator` (kg/lb, remainder), `UnitConverter` (`Locale.US` across `Locale.GERMANY`/`Locale("tr")`!), `SeedAssetLoader` integrity (110+ exercises, all template refs valid), `StartWorkoutUseCase` / `FinishWorkoutUseCase` (routine divergence detection). |
| **Tier 2: Room Migrations, Transactions & DataStore Tests** (`app/src/test/` under Robolectric + `MigrationTestHelper`) | Verified SQLite schema upgrades using exported `schemas/*.json` + `MigrationTestHelper` + real `PreferenceDataStoreFactory` in `tempDir`. | Full chain `v1 -> v2 -> v3 -> v4 -> v5` preserving all rows, backfilling `trackingMode`, adding `supersetGroupId`/`durationSeconds`/`rpe` and new indices; `RoomToDataStoreMigrator` preserving v4 theme/unit/onboarding flags; `JsonBackupImporter` `withTransaction` rollback on corrupt mid-file JSON; `PhotoVaultManager` deletion cleanup; `CsvExporter` escaping. |
| **Tier 3: Compose UI & Accessibility Instrumented / Robolectric Tests** (`ComposeTestRule`) | Critical user journeys + ergonomic assertions (`SemanticsProperties`, bounds). | **Touch-Target Check:** Assert all primary buttons, `GymSetRow` checkmarks/type badges, `RestTimerBar` pills, `NumericQuickBar` keys, and bottom nav items have height/width `>= 48.dp` (`>= 56.dp` for `GymSetRow`/primary CTAs). **Tabular Numerals Check:** Assert numeric `TextStyle`s have `fontFeatureSettings == "tnum"`. **Critical Flows:** Onboarding (skip + complete), 1-tap Home workout launch -> log set -> auto rest timer -> finish summary duration > 00:00, multi-select Exercise Picker, Food quick-log + Saved Meal 1-tap, Backup JSON import error recovery. |
| **Tier 4: CI / Pre-Merge Verification Gate** | Automated shell verification run before any PR or stage sign-off. | 1. `./gradlew testDebugUnitTest` (100% pass, 0 skipped)<br>2. `./gradlew lintDebug` (**0 errors**, `DefaultLocale = 0`)<br>3. `./gradlew assembleDebug minifyReleaseWithR8` (R8 + resource shrinking clean)<br>4. LOC Gate: `find app/src/main/java -name '*.kt' -exec wc -l {} +` asserts **zero `.kt` files > 250 LOC**<br>5. Baseline Profile generation (`baselineprofile` module or startup macrobenchmark) validating cold launch `< 500ms` & zero dropped frames during live set scrolling. |
