# Kinetiq (Gym Freak) — Engineering & Product Implementation Roadmap (v3.0)

**Document Owner:** Principal Product Designer (`@product-lead`)  
**Target Architecture & Design Alignment:** [AUDIT.md](file:///home/usman/workspace/my%20work/apps/gym-freak/docs/AUDIT.md) • [PRD.md](file:///home/usman/workspace/my%20work/apps/gym-freak/docs/PRD.md) • [DESIGN_SYSTEM.md](file:///home/usman/workspace/my%20work/apps/gym-freak/docs/DESIGN_SYSTEM.md) • [ARCHITECTURE.md](file:///home/usman/workspace/my%20work/apps/gym-freak/docs/ARCHITECTURE.md) • [AGENTS.md](file:///home/usman/workspace/my%20work/apps/gym-freak/AGENTS.md)

---

## Global Engineering Constraints (Apply to Every Stage)
1. **Package Root:** `com.example.*` (`app/src/main/java/com/example/...`), preserving `namespace = "com.example"`, `applicationId = "com.aistudio.kinetiq.vxrmkp"`, and `com.example.MainActivity`.
2. **Hard File Ceiling:** Every `.kt` source file under `app/src/main/java/` MUST remain `<= 250` lines. Split oversized screens, dialogs, seed catalogs, and repositories into cohesive single-responsibility files.
3. **Design System Discipline:** Dual-Polarity **Obsidian Dark** + **Warm Paper Light** + `SYSTEM` only, with single primary accent **Signal Orange** (`#FF4D00` dark / `#D63B00` light), `0.dp` elevation shadows, `1.dp` hairline borders, `fontFeatureSettings = "tnum"` on all numeric telemetry, `>=48.dp` interactive targets (`56.dp` for `GymSetRow` and primary gym CTAs), and lower-40% thumb-zone placement.
4. **Data Durability:** Zero destructive Room fallbacks; `exportSchema = true` with committed schema JSONs; `MigrationTestHelper` coverage for every DB bump; `db.withTransaction` on all multi-table mutations/restores; `Locale.US` formatting for storage/units.

---

## Stage 1: Architectural Foundation, DataStore/Room Migration Layer & Precision Design System UI Kit

- **Goal:** Establish the modular `com.example.*` package boundaries, manual `AppContainer` DI, `Room v4 -> v5` + `UserPreferencesDataStore` migration layer, static-weight typography with `tnum`, Dual-Polarity color tokens, and reusable `core/designsystem` primitives—unlocking all downstream feature work with zero theme/data debt.
- **Dependencies:** None (foundational stage). Blocks Stages 2–8.

### Deliverables
- [x] **Build & Config Cleanup (`app/build.gradle.kts`, `gradle/libs.versions.toml`, `AndroidManifest.xml`, `res/values/`, `res/values-night/`):**
  - Remove unused plugins/commented Firebase/Retrofit/CameraX bloat where safe, fix `RedundantLabel` in `AndroidManifest.xml`, purge unused tokens (`volt_lime`, unused strings) in `colors.xml` / `strings.xml`, and split `themes.xml` (`#F6F5F0` `@color/paper_canvas`) + `res/values-night/themes.xml` (`#000000` `@color/obsidian_canvas`) to eliminate dark launch flashes in Light Mode.
  - Configure KSP Room schema export (`ksp { arg("room.schemaLocation", "$projectDir/schemas") }`) and set `exportSchema = true` in `KinetiqDatabase`.
- [x] **Package Scaffolding & Manual DI (`KinetiqApplication.kt`, `di/`):**
  - Add `KinetiqApplication.kt` holding lazy `AppContainer` (`di/AppContainer.kt`, `<= 250` lines) wiring `KinetiqDatabase`, `UserPreferencesDataStore`, `PhotoVaultManager`, `Backup` exporters/importers, pure domain engines, and focused repositories.
  - Create `di/ViewModelFactories.kt` (`<= 250` lines) eliminating `AndroidViewModel` singleton coupling.
- [x] **Core Model & Common Utilities (`core/model/`, `core/common/`):**
  - Split `FitnessEnums.kt` into `core/model/{TrainingEnums,ProfileEnums,NutritionEnums,PreferenceEnums,DomainModels}.kt` (each `<= 250` lines): add `TrackingMode` (`WEIGHT_REPS`, `BODYWEIGHT_REPS`, `DURATION_SECONDS`, `DISTANCE_TIME`); retire multi-theme sprawl by mapping legacy `OBSIDIAN_VOLT`/`CARBON_EMBER`/`ARCTIC_MINT`/`MIDNIGHT_COBALT` to `DARK`, `LIGHT`, or `SYSTEM` in `ThemeMode.fromStored(...)`.
  - Create `core/common/{DateUtils,UnitConverter,HapticController}.kt` (each `<= 250` lines): fix all 6 `DefaultLocale` lint warnings in `UnitConverter` using `Locale.US`, and wire the 5 canonical cues (`SetComplete`, `PrBroken`, `RestTimerFinished`, `StepperIncrement`, `ValidationReject`).
- [x] **DataStore & Atomic Migration (`core/datastore/`):**
  - `core/datastore/{UserPreferencesKeys,UserPreferencesDataStore,PreferencesRepository,RoomToDataStoreMigrator}.kt` (each `<= 250` lines): store `themeMode`, `unitSystem`, `hasCompletedOnboarding`, `defaultRestSeconds`, `restTimerVibrate`, `restTimerSound`, `keepScreenOn`, `restTimerEndEpochMs`, `restTimerTotalSec`, `restTimerPausedRemainingSec`, `restTimerIsPaused`, `restTimerLabel`, `roomPrefsMigrated` and execute one-time atomic copy of v4 `user_profile` preferences on upgrade.
- [x] **Room v4 -> v5 Schema, Split DAOs & Seed Externalization (`core/database/`):**
  - Decompose `Entities.kt` (`328` lines) into `core/database/entity/{ProfileEntities,ExerciseEntities,WorkoutPlanEntities,WorkoutSessionEntities,NutritionEntities,ProgressEntities}.kt` (each `<= 150` lines).
  - Add v5 schema upgrades: `exercises.trackingMode` (`WEIGHT_REPS` default + backfill for bodyweight/seconds/cardio rows), `routine_exercises.supersetGroupId: String?`, `session_exercises.supersetGroupId: String?`, `workout_sessions.pausedAtEpochMs: Long?`, `workout_sessions.accumulatedPausedSeconds: Long`, `workout_sets.durationSeconds: Int?`, `workout_sets.rpe: Float?`, and composite indices `(exerciseId, sessionId)` on `session_exercises` + `(dateIso, mealType)` on `meal_logs`.
  - Decompose `Daos.kt` (`318` lines) into `core/database/dao/{UserProfileDao,ExerciseDao,WorkoutPlanDao,WorkoutSessionDao,NutritionDao,BodyProgressDao}.kt` with date-windowed & session-scoped `Flow` queries (replacing unbounded full-table `SELECT *` flows).
  - Create `core/database/migration/KinetiqMigrations.kt` (`<= 250` lines) housing `MIGRATION_1_2` through `MIGRATION_4_5`.
  - Move `SeedData.kt` (`1,305` lines) out of Kotlin code into `app/src/main/assets/seed/{exercises,foods,programs,saved_meals,diet_plan}.json` + `core/database/seed/{SeedAssetLoader,SeedDatabaseInitializer}.kt` (each `<= 250` lines) loaded lazily inside `db.withTransaction`.
  - Split `FitnessRepository.kt` (`952` lines) into `core/database/repository/{WorkoutRepository,RoutineRepository,ExerciseRepository,NutritionRepository,ProgressRepository,ProfileRepository}.kt` (each `<= 250` lines).
- [x] **Precision Typography, Dual-Polarity Colors & Design System Kit (`core/designsystem/`):**
  - Replace single-TTF multi-weight mappings in `Type.kt` (`KinetiqType.kt`) with static 400/500/600/700 font files for `Plus Jakarta Sans`, `Inter`, and `JetBrains Mono`, implementing the 10-style scale (`DisplayHero`, `HeadlineSection`, `TitleCard`, `BodyPrimary`, `BodySecondary`, `LabelMicro`, `MetricHero`, `MetricRow`, `TimerDisplay`, `KeypadDigit`, plus `MetricMicro`) with mandatory `fontFeatureSettings = "tnum"`.
  - Implement `core/designsystem/theme/{KinetiqColors,KinetiqTheme,KinetiqSpacing,KinetiqShapes,KinetiqHaptics}.kt` (each `<= 250` lines) enforcing **Obsidian Dark** (`#000000`/`#0A0A0B`), **Warm Paper Light** (`#F6F5F0`), and **Signal Orange** (`#FF4D00`/`#D63B00`), deleting all purple/cyan/rainbow tokens, `KinetiqHeroCard`, and radial glow blobs.
  - Implement `core/designsystem/component/` primitives (each `<= 250` lines): `KinetiqSurfaceCard`, `KinetiqPrimaryButton`, `KinetiqSecondaryButton`, `KinetiqBottomNavBar` (docked hairline bar, `0.dp` shadow), `KinetiqModalSheet`, `ActivityRings`, `MacroProgressBar`, `InlineMetricTile`, `EmptyStateView`, `MuscleCategoryThumbnail` (Dark Emblem Frame for dual-polarity consistency), `ConfirmActionDialog`, and `core/ui/Charts.kt` (`<= 250` lines), plus `core/designsystem/icon/{WorkoutIcons,MetricIcons,KinetiqIcons}.kt` (`1.75.dp` uniform stroke).

### Verification Criteria
- `./gradlew testDebugUnitTest` passes with `UnitConverter` `Locale.US` tests, `ThemeMode` backward-compatibility tests, and `RoomToDataStoreMigrator` tests.
- `MigrationTestHelper` verifies full `v1 -> v2 -> v3 -> v4 -> v5` migration integrity (including `TrackingMode` default, `supersetGroupId` nullability, `durationSeconds`/`rpe` columns, and new composite indices) with zero data loss.
- `./gradlew lintDebug` reports **0 errors** and **0 `DefaultLocale` warnings**.
- File LOC check confirms every `.kt` file touched in Stage 1 is `<= 250` lines.

---

## Stage 2: Core Navigation Shell, Glanceable Home Hub & Streamlined Onboarding

- **Goal:** Eliminate the `KinetiqApp.kt` prop-drilling hub and cold-start Home->Onboarding flash; deliver the docked hairline navigation bar, sub-3-second WHOOP-style glanceable Home Hub with compassionate rest-day recovery framing, and a 3-step skippable Onboarding flow.
- **Dependencies:** Stage 1 (`AppContainer`, `UserPreferencesDataStore`, `core/designsystem`, `RoutineRepository`, `WorkoutRepository`, `NutritionRepository`).

### Deliverables
- [x] **Navigation Shell & Zero-Flash Boot (`navigation/`, `MainActivity.kt`):**
  - Refactor `KinetiqApp.kt` (`532` lines) into `navigation/{KinetiqRoutes,KinetiqNavHost,KinetiqAppShell}.kt` (each `<= 250` lines), removing all 17 root `StateFlow` collectors and screen prop drilling.
  - Replace the floating `10.dp` shadow capsule bottom bar with docked `KinetiqBottomNavBar` (`1.dp` top hairline divider, `>=48.dp` nav items).
  - Gate initial route via synchronous/splash-held `DataStore` `hasCompletedOnboarding` check so first-time users land cleanly on Onboarding without a Home flash.
- [x] **Glanceable Home Hub (`feature/home/`):**
  - Replace monolithic `HomeScreen.kt` (`1,126` lines) with `feature/home/{HomeRoute,HomeScreen,HomeViewModel,HomeUiState,WeekCadenceStrip,TodayWorkoutHeroCard,HomeActivitySummaryCard,HomeNutritionCard,HomeHydrationStrip}.kt` (each `<= 250` lines).
  - Implement `HomeViewModel` consuming date-bounded SQL queries for today's nutrition/water, active plan schedule, active session, and 7-day cadence.
  - Implement **Compassionate Streak Engine** (`core/common/PrCalculator.kt` / `domain/WeeklyCadenceUseCase.kt`, `<= 150` lines) respecting scheduled Rest Days in `WeeklyScheduleEntity` so planned rest does not break user streaks.
  - Position primary `"Start <Routine>"` (`56.dp` `KinetiqPrimaryButton`) and unit-aware quick water chips (`+250 ml` / `+500 ml` in Metric, `+8 oz` / `+16 oz` in Imperial) inside the lower 40% thumb zone.
- [x] **3-Step Streamlined Onboarding (`feature/onboarding/`):**
  - Replace `OnboardingScreen.kt` (`1,771` lines) and its duplicated theme swatch map with `feature/onboarding/{OnboardingRoute,OnboardingScreen,OnboardingViewModel,OnboardingIdentityStep,OnboardingTrainingStep,OnboardingPlanStep}.kt` (each `<= 250` lines).
  - Support `2–6` days/week selection, live Mifflin-St Jeor target preview (`core/common/MacroEngine.kt`), polarity picker (`Obsidian Dark`, `Warm Paper Light`, `System`), `PrivacyPolicySheet` access, and 1-tap `Skip`.

### Verification Criteria
- Unit tests verify `WeeklyCadenceUseCase` preserves streaks across scheduled rest days and `MacroEngine` clamping.
- Compose UI tests verify: (a) cold launch with `hasCompletedOnboarding = false` shows Step 1 without Home flash; (b) 3-step completion + 1-tap Skip persist to `UserPreferencesDataStore`; (c) Home `"Start Workout"` button is `>=56.dp` tall and launches an active workout in **1 tap**; (d) Imperial unit toggle updates Home water chips to `oz`.
- All files under `navigation/`, `feature/home/`, and `feature/onboarding/` are `<= 250` lines.

---

## Stage 3: Active Workout Logger (Crown Jewel — Thumb-Zone Row, Persisted Rest Timer, Keep-Screen-On, PR Engine)

- **Goal:** Deliver a best-in-class, zero-friction, one-handed Active Workout Logger featuring per-set `LAST` ghosting, prescriptive target cues, `DURATION_SECONDS` / `DISTANCE_TIME` set support, superset rails, optional minimal RPE, `NumericQuickBar`, persisted `RestTimerEngine`, `FLAG_KEEP_SCREEN_ON`, real-time multi-PR detection, and routine-divergence template updates on finish.
- **Dependencies:** Stage 1 (`core/designsystem`, Room v5, `DataStore`), Stage 2 (`navigation/`).

### Deliverables
- [ ] **Common & Domain Engines (`core/common/`, `domain/`):**
  - `domain/PreviousSetLookupUseCase.kt` (`<= 200` lines): queries last completed non-skipped session by `(exerciseId, setNumber)` + calculates 1-line Target Cue (`+1 rep` or `+2.5 kg`/`+5 lb`).
  - `core/common/PrCalculator.kt` (`<= 200` lines): real-time detection of Weight PR, Rep PR, Estimated 1RM PR (Epley, excluding `WARMUP`), Hold/Distance PR, and Session Volume PR.
  - `core/common/RestTimerEngine.kt` (`<= 220` lines): epoch-based countdown (`restTimerEndEpochMs` persisted in `UserPreferencesDataStore`), `-15s`/`+15s`/Pause/Skip, surviving process kill and device reboot; triggers `RestTimerFinished` via `HapticController` + `RestTimerNotificationHelper`.
  - `core/common/PlateCalculator.kt` (`<= 120` lines), `domain/StartWorkoutUseCase.kt` (`<= 180` lines), and `domain/FinishWorkoutUseCase.kt` (`<= 200` lines, handling warmup exclusion, PR summary, and routine-divergence check).
- [ ] **Decomposed Live Workout Feature (`feature/workout/`, `core/designsystem/component/`, `core/ui/`):**
  - Implement `core/designsystem/component/{GymSetRow,RestTimerBar,NumericQuickBar}.kt` (each `<= 250` lines) and `core/ui/{BarbellPlateCalculatorSheet,PlateStackVisual}.kt`.
  - Replace `LiveWorkoutScreen.kt` (`1,736` lines) with `feature/workout/{LiveWorkoutRoute,LiveWorkoutScreen,LiveWorkoutViewModel,LiveWorkoutUiState,LiveWorkoutHeader,LiveExerciseCard,FormCoachSheet,WorkoutFinishSheet,WorkoutCompletionDialog,RestTimerNotificationHelper}.kt` (each `<= 250` lines).
  - **Thumb-Zone Ergonomics:** Move `Finish` (`56.dp`) and `+ Add Exercises` (`48.dp`) out of the top header into the lower-40% action dock; dock `NumericQuickBar` (`-2.5/+2.5`, `-1/+1`, `Copy Last`, `RPE`, `Next Set`) and `RestTimerBar` (`-15s`, `+15s`, `Pause`, `Skip`, all `>=48.dp`) at the bottom.
  - **`GymSetRow` (`>=56.dp` height):** `SET` (`48.dp` tap wrapper around `W/WU/D/F` badge) | `LAST` (`80 × 8` `tnum`) | `KG/LB` | `REPS` or `MM:SS TIME` | `DONE` (`56.dp × 48.dp+`). Support inline hold timer for `DURATION_SECONDS`.
  - **Superset Pairing & Mid-Workout Swap:** 2-tap `"Pair as Superset"` / `"Swap Exercise"` in exercise menu; `2.dp` Signal Orange pairing rail (`A1`/`A2`) auto-advancing before rest timer.
  - **Finish Flow Fix & Template Update:** Display live `elapsedSeconds` inside `WorkoutFinishSheet` (fixing the `00:00` bug); prompt `"Update '<Routine>' Template?"` when `FinishWorkoutUseCase` detects routine divergence.
  - **Keep Screen On:** Bind `Window.addFlags(FLAG_KEEP_SCREEN_ON)` via `DisposableEffect` controlled by `UserPreferencesDataStore.keepScreenOn`.

### Verification Criteria
- Unit tests (`PrCalculatorTest`, `RestTimerEngineTest`, `PreviousSetLookupTest`, `RoutineDivergenceTest`) pass 100% including process-death epoch recovery simulation (`clockMillis` advancing while timer persisted).
- Compose UI tests verify: (a) 1-tap set check-off auto-starts `RestTimerBar` and fires `SetComplete` haptic; (b) `DURATION_SECONDS` exercise (`Forearm Plank (Seconds)`) renders `MM:SS` time input rather than `"reps"`; (c) `WorkoutFinishSheet` displays actual non-zero elapsed duration; (d) all interactive controls (`GymSetRow` inputs, set-type wrapper, delete, `-15s/+15s/Skip`, `Finish`) have measured touch bounds `>=48.dp`.
- All files under `domain/` and `feature/workout/` are `<= 250` lines.

---

## Stage 4: Exercise Library, Instant Multi-Select Picker & Routine/Split Builder

- **Goal:** Decompose the 1,833-line `WorkoutsScreen.kt`, 929-line `ExercisePickerSheet.kt`, and 459-line `RoutineEditorSheet.kt` into focused `<250`-line modules with lower-40% thumb-reachable search/filters, `TrackingMode`-aware custom exercise creation, and effortless routine/schedule editing.
- **Dependencies:** Stage 1 (`core/designsystem`, `RoutineRepository`, `ExerciseDao`), Stage 2 (`navigation/`).

### Deliverables
- [ ] **Instant Multi-Select Exercise Picker (`core/ui/picker/`):**
  - Refactor `ExercisePickerSheet.kt` (`929` lines) into `core/ui/picker/{ExerciseFilterEngine,ExercisePickerSheet,ExercisePickerRow,CreateCustomExerciseSheet}.kt` (each `<= 250` lines).
  - Pin search bar, muscle/equipment filter chips (`>=48.dp`), and sticky `"Add X Exercises"` (`56.dp`) in the lower 40% thumb zone; keep `Frequent`/`Recent` prioritized first.
  - Allow selecting `TrackingMode` (`Weight & Reps`, `Bodyweight Reps`, `Duration (Seconds)`, `Distance & Time`) when creating custom exercises.
- [ ] **Exercise Library & Coaching View (`feature/library/`, `domain/`):**
  - Split Library tab + `ExerciseCoachingGuide.kt` into `domain/CoachingGuideProvider.kt` and `feature/library/{LibraryTab,ExerciseDetailSheet,CustomExerciseDialog,LibraryViewModel}.kt` (each `<= 250` lines).
  - Include intentional empty search state with 1-tap `"Reset Filters"` & `"Create Custom Exercise"`.
- [ ] **Routines, Programs & Weekly Schedule (`feature/routines/`):**
  - Replace monolithic `WorkoutsScreen.kt` (`1,833` lines) and `RoutineEditorSheet.kt` (`459` lines) with `feature/routines/{WorkoutsHubScreen,RoutinesViewModel,ScheduleTab,RoutinesTab,HistoryTab,RoutineEditorSheet,RoutineExerciseDraftRow,ProgramTemplatesSheet,PlanDialogs}.kt` (each `<= 250` lines).
  - Fix `<48.dp` move/delete buttons in `RoutineEditorSheet` and expose superset pairing + `Duration` target inputs when `trackingMode == DURATION_SECONDS`.
  - Add 1-tap `"Start Workout"` / `"Repeat Session"` and empty history CTA.

### Verification Criteria
- Unit tests verify `TrackingMode` persistence on custom exercises, `ExerciseFilterEngine` recent/frequent priority, and superset pairing preservation when saving/duplicating routines.
- Compose UI tests verify multi-select `"Add X Exercises"` flow, `ExerciseDetailSheet` coaching cues, and `>=48.dp` touch bounds on `RoutineEditorSheet` reorder/delete controls.
- All files under `core/ui/picker/`, `feature/library/`, and `feature/routines/` are `<= 250` lines.

---

## Stage 5: Frictionless Nutrition, Macros & Hydration Tracker

- **Goal:** Decompose the 1,098-line `NutritionScreen.kt` and 1,414-line `NutritionDialogs.kt` into `<250`-line feature files; introduce a lower-40% Quick-Log dock enabling 1-tap water/saved-meal and `<=2`-tap food logging; fix all hardcoded colors and `<48.dp` targets; support unit-aware water increments (`ml` vs `oz`).
- **Dependencies:** Stage 1 (`core/designsystem`, `NutritionRepository`, `MacroEngine`), Stage 2 (`navigation/`).

### Deliverables
- [ ] **Nutrition Feature Refactor (`feature/nutrition/`):**
  - Split `NutritionScreen.kt` and `NutritionDialogs.kt` into `feature/nutrition/{NutritionRoute,NutritionScreen,NutritionViewModel,DailyLogTab,CalorieMacroHeroCard,MealBlockCard,HydrationCard,DietPlannerTab,RecipesTab,AddFoodSheet,AddFoodFoodsTab,QuickCaloriesTab,CustomFoodDialog,CreateRecipeDialog,NutritionTargetsDialog,EditDietPlanDialog}.kt` (each `<= 250` lines).
  - Remove hardcoded `OverTargetAmberRed = Color(0xFFFF4D00)` (`NutritionScreen.kt:98`) and route through `KinetiqTheme.colors.destructive` / `warning`.
- [ ] **Thumb-Zone Quick-Log Dock & Unit-Aware Hydration:**
  - Add lower-40% sticky Quick-Log bar on Daily Log (`Quick kcal`, `+ Food`, unit-aware `+250 ml / +8 oz`).
  - Place search field, category pills, and `Done` (`>=48.dp`) at the bottom of `AddFoodSheet`; upgrade food favorite icons, serving multiplier pills (`0.5×`, `1×`, `1.5×`, `2×`), meal-row delete buttons, and Diet Planner day pills to `>=48.dp` hit targets.
  - Display intentional Empty States for 0 meals logged today, 0 saved recipes, and 0 matching food search results with 1-tap CTAs.

### Verification Criteria
- Unit tests verify `MacroEngine`, serving quantity scaling (`0.5×–30×`), `Locale.US` decimal sanitization, and `ml`/`oz` water conversion parity.
- Compose UI tests verify `<=2`-tap food quick-log, 1-tap Saved Meal log, `>=48.dp` touch targets across all chips/icon buttons, and zero `0xFF...` hardcoded colors inside `feature/nutrition/`.
- All files under `feature/nutrition/` are `<= 250` lines.

---

## Stage 6: Progressive Overload Analytics, Muscle Balance & Body Progress

- **Goal:** Upgrade Progress from generic summary charts to actionable hypertrophy/strength intelligence—7-day Hard Sets per Muscle Group vs. `10–20` optimal set landmarks, consecutive overload trend deltas, Weight/Rep/1RM/Volume PR breakdown, and resilient private progress photo management.
- **Dependencies:** Stage 1 (`core/designsystem`, `ProgressRepository`), Stage 3 (`PrCalculator`), Stage 2 (`navigation/`).

### Deliverables
- [ ] **Actionable Volume & Overload Domain (`domain/`):**
  - `domain/WeeklyMuscleVolumeUseCase.kt` (`<= 180` lines): aggregates rolling 7-day completed working sets (`SetType != WARMUP`) by muscle category against `MEV = 10` and `MAV = 20` benchmarks, producing specific 1-line training balance recommendations.
  - `domain/OverloadTrendUseCase.kt` (`<= 180` lines): computes per-exercise multi-session e1RM/volume trend deltas (`+X% over last 4 sessions`) and flags plateaus.
- [ ] **Decomposed Progress Feature (`feature/progress/`):**
  - Replace `ProgressScreen.kt` (`1,005` lines) with `feature/progress/{ProgressRoute,ProgressScreen,ProgressViewModel,OverviewTab,WeeklyMuscleBalanceCard,BodyPhotosTab,StrengthTab,BodyCheckInDialog}.kt` (each `<= 250` lines).
  - Fix `<48.dp` Weekly/Monthly timeframe pills; display Weight PR, Rep PR, e1RM PR, Hold PR, and Session Volume PR history cleanly.
  - Harden `BodyPhotosTab` against missing/unreadable local photo files (`PhotoVaultManager`) with a graceful `"Photo unavailable — Re-attach"` fallback instead of silently hiding entries.

### Verification Criteria
- Unit tests verify `WeeklyMuscleVolumeUseCase` excludes `WARMUP` sets and classifies `<10`, `10–20`, and `>20` weekly set bands accurately; `OverloadTrendUseCase` computes positive/flat deltas deterministically.
- Compose UI tests verify Overview/Body/Strength tab empty states with 1-tap CTAs and safe rendering when a `photoPath` points to a deleted file.
- All files under `feature/progress/` are `<= 250` lines.

---

## Stage 7: Offline Hardening, Backup/CSV Export, Process-Death Recovery & Settings/Legal

- **Goal:** Guarantee zero data loss on backup restore, add human-readable CSV exports for workouts and nutrition, eliminate duplicated theme swatch code in Profile/Settings, implement `PhotoVaultManager` orphan cleanup, and finalize Google Play privacy/Data Safety parity.
- **Dependencies:** Stage 1 (`Room v5`, `UserPreferencesDataStore`), Stages 3–6 (all entities finalized).

### Deliverables
- [ ] **Atomic Backup, CSV Export & Photo Vault (`core/backup/`):**
  - Split `BackupManager.kt` (`655` lines) into `core/backup/{JsonBackupExporter,JsonBackupImporter,CsvExporter,PhotoVaultManager}.kt` (each `<= 250` lines).
  - Wrap `JsonBackupImporter` in `db.withTransaction { ... }` with full pre-validation before table clears so malformed/corrupt JSON leaves the existing DB 100% untouched. Support `schemaVersion = 4` export and backward-compatible `v1/v2/v3` import; match/preserve existing local `photoPath` links where check-in timestamps match.
  - Implement `CsvExporter` for `kinetiq_workouts_YYYYMMDD.csv` and `kinetiq_nutrition_YYYYMMDD.csv` via Storage Access Framework.
  - Implement `PhotoVaultManager` orphan cleanup on entry deletion / reset.
  - Configure `app/src/main/res/xml/backup_rules.xml` and `data_extraction_rules.xml` properly (removing Android Studio `TODO` templates) matching offline security intent.
- [ ] **Decomposed Profile, Settings & Legal (`feature/settings/`):**
  - Replace `ProfileScreen.kt` (`1,219` lines) and `PrivacyPolicySheet.kt` (`432` lines) with `feature/settings/{SettingsRoute,ProfileSettingsScreen,ProfileSettingsViewModel,AthleteProfileCard,MacroGoalsCard,AppearanceUnitsCard,TimerPreferencesCard,BackupRestoreSection,EditProfileDialog,PrivacyPolicySheet,PrivacyPolicyContent}.kt` (each `<= 250` lines).
  - Expose `"Keep Screen On During Workouts"` (`keepScreenOn`) toggle, `"Export CSV (Workouts)"`, `"Export CSV (Nutrition)"`, `"Export JSON"`, `"Import JSON"`, and simplified 3-mode polarity selector (`Obsidian Dark`, `Warm Paper Light`, `System`).
  - Finalize `PRIVACY_POLICY.md` and `PrivacyPolicySheet` (replace placeholder `[Developer or Studio Name]` & `[https://...]` tokens at lines 82 & 84 with production publisher info and verify 1:1 Play Data Safety alignment).

### Verification Criteria
- `JsonBackupImporter` tests prove corrupt/truncated JSON throws a typed error **without deleting a single existing row**; valid `v1`, `v2`, `v3`, and `v4` JSONs restore atomically inside a transaction.
- `CsvExporter` unit tests validate RFC-4180 escaping (commas/quotes in exercise or food names) and `Locale.US` numeric formatting for both workout and nutrition CSVs.
- All files under `core/backup/` and `feature/settings/` are `<= 250` lines.

---

## Stage 8: Automated Testing (Unit, Migration, Compose UI), Baseline Profile, Lint/R8 & Play Store Release Readiness

- **Goal:** Establish a comprehensive 4-tier automated verification gate, generate a Compose Baseline Profile for `<500ms` cold launch, validate R8 release shrinking on real device/emulator, and ship a Play Store–ready `.aab` release with zero errors and verified ergonomics.
- **Dependencies:** Stages 1–7 complete.

### Deliverables
- [ ] **Tier 1 & 2 — JVM Domain & Migration Tests (`app/src/test/`):**
  - Full unit test suites for `RestTimerEngine`, `PrCalculator`, `MacroEngine`, `PlateCalculator`, `PreviousSetLookupUseCase`, `WeeklyMuscleVolumeUseCase`, `StartWorkoutUseCase`, `FinishWorkoutUseCase` (routine divergence), `JsonBackupImporter`, and `CsvExporter`.
  - Complete Room `MigrationTestHelper` matrix covering `v1 -> v2 -> v3 -> v4 -> v5` + `RoomToDataStoreMigrator` Robolectric tests.
- [ ] **Tier 3 — Compose UI & Accessibility Tests (`app/src/androidTest/` & Robolectric UI):**
  - Replace stub `ExampleInstrumentedTest.kt` with real end-to-end UI tests covering:
    1. First-launch 3-step Onboarding + Skip persistence.
    2. 1-tap Workout Start -> 1-tap Set Complete -> persisted Rest Timer -> Finish -> Completion Summary.
    3. Exercise Picker multi-select -> Custom Duration Exercise creation -> `MM:SS` logging.
    4. Nutrition 1-tap Saved Meal + <=2-tap Food quick-log + Imperial/Metric water toggle.
    5. Corrupt JSON import safety + CSV export trigger.
  - Automated accessibility assertion helper verifying `>=48.dp` touch bounds and `contentDescription` coverage on key controls in both **Obsidian Dark** and **Warm Paper Light** modes.
- [ ] **Tier 4 — Baseline Profile, Lint/R8 & Release Gate:**
  - Generate `baseline-prof.txt` covering Cold Launch -> Home -> Live Workout scroll & set completion paths.
  - Run static LOC guard verifying zero `.kt` files under `app/src/main/java/` exceed `250` lines and zero `Color(0x...)` literals exist in `feature/` screens.
  - Audit `app/proguard-rules.pro`, `versionCode`, `versionName = "3.0.0"`, `bundleRelease` (`.aab`), and physical-device smoke run (install release APK/AAB, verify `<500ms` cold start, `FLAG_KEEP_SCREEN_ON`, process-death timer recovery via `adb shell am kill`, and both Dark/Light contrast).

### Verification Criteria
- Full Gradle verification command passes with 0 failures and 0 lint errors:
  ```bash
  ANDROID_HOME=/home/usman/android-sdk ./gradlew testDebugUnitTest lintDebug assembleDebug minifyReleaseWithR8 bundleRelease --no-configuration-cache
  ```
- `./gradlew connectedDebugAndroidTest` passes all Compose UI + Accessibility + Migration tests on API 26–35 emulator/device.
- Automated LOC & anti-slop script passes (`max_loc <= 250` under `app/src/main/java/`, zero purple/cyan hex leaks, zero `DefaultLocale` warnings).
- Physical hardware smoke verification confirms `<500ms` cold start, `FLAG_KEEP_SCREEN_ON` active during live workout, and Rest Timer survival across OS process kill.
