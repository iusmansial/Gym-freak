# Kinetiq (Gym Freak) — Technical & Product Audit (`v2.1.0`)

**Baseline Commit:** `56285a6` (`versionCode = 3`, `versionName = "2.1.0"`)  
**Repository:** `/home/usman/workspace/my work/apps/gym-freak`  
**Audit Scope:** Full static inspection of Gradle/SDK configuration, AndroidManifest/resources, all 35 Kotlin source & test files (`22,124` LOC: `30` main files = `20,828` LOC, `4` unit test files = `1,274` LOC, `1` instrumented test stub = `22` LOC), Room schema v4, Lint report (`lint-results-debug.txt`), and unit test report (`testDebugUnitTest`).

---

## 1. Current Stack & Architecture

### 1.1 Build, SDK & Dependency Matrix

| Layer / Tool | Current Configuration | Source of Truth |
| :--- | :--- | :--- |
| **Application ID / Namespace** | `applicationId = "com.aistudio.kinetiq.vxrmkp"`, `namespace = "com.example"` | `app/build.gradle.kts:12-16` |
| **Android SDKs** | `compileSdk = 36` (`minorApiLevel = 1`), `minSdk = 24`, `targetSdk = 36` | `app/build.gradle.kts:13-18` |
| **Version / JVM** | `versionCode = 3`, `versionName = "2.1.0"`, Java `11` | `app/build.gradle.kts:19-20, 60-61` |
| **Gradle & AGP** | Gradle `9.3.1`, AGP `9.1.1`, `foojay-resolver-convention` `1.0.0` | `gradle-wrapper.properties:3`, `libs.versions.toml:2`, `settings.gradle.kts:15` |
| **Kotlin & KSP** | Kotlin `2.4.21` (`kotlin.compose`), KSP `2.3.5` | `libs.versions.toml:11, 13`, `build.gradle.kts:4-5` |
| **Jetpack Compose** | Compose BOM `2024.09.00` (Material3, UI, Graphics, Tooling, Icons Core + Extended) | `libs.versions.toml:12`, `app/build.gradle.kts:87, 95-100` |
| **Navigation & Lifecycle** | `navigation-compose:2.8.9`, `lifecycle-*:2.8.7`, `activity-compose:1.10.1`, `core-ktx:1.18.0` | `libs.versions.toml:3, 7-10, 14` |
| **Persistence** | Room `2.7.0` (`room-runtime`, `room-ktx`, `room-compiler` via KSP), `datastore-preferences:1.1.7` (**unused**) | `libs.versions.toml:15-17, 36`, `app/build.gradle.kts:102, 107-108, 143` |
| **Async & Media** | `kotlinx-coroutines-{android,core}:1.10.2`, `coil-compose:2.7.0` | `libs.versions.toml:21, 24-25` |
| **Testing** | `junit:4.13.2`, `robolectric:4.16.1`, `kotlinx-coroutines-test:1.10.2`, `androidx.test:core:1.6.1`, `runner:1.6.2`, `ext.junit:1.3.0`, `espresso-core:3.7.0`, Compose UI Test | `libs.versions.toml:4-6, 18-20, 37`, `app/build.gradle.kts:130-141` |
| **Release Shrinking** | `isMinifyEnabled = true`, `isShrinkResources = true`, `isCrunchPngs = false` | `app/build.gradle.kts:44-48` |

### 1.2 Unused Template Plugins, Commented Dependencies & Stale Metadata

- **Active unused Gradle plugins:** `build.gradle.kts:6-7` and `app/build.gradle.kts:7-8, 76-82` apply `com.google.android.libraries.mapsplatform.secrets-gradle-plugin` (`2.0.1`) and `com.google.gms.google-services` (`4.5.0`) with `MissingGoogleServicesStrategy.WARN` and `gradle.properties:28` `googleServices.missing.passthrough=true`. Neither plugin powers any feature in the codebase.
- **16 commented-out dependencies + 21 unused catalog entries:** `app/build.gradle.kts:88-129, 144` and `gradle/libs.versions.toml:22-35, 38-42, 72-96` retain template declarations for Firebase (`firebase-bom:35.1.0`, `firebase-ai`, `firebase-firestore`, `firebase-auth`, `firebase-appcheck-*`), Retrofit/Moshi/OkHttp (`2.12.0`/`1.15.2`/`4.10.0`), CameraX (`1.5.0`), Accompanist Permissions (`0.37.3`), Play Services Location (`21.3.0`), and Credential Manager (`1.5.0`).
- **Compiled unused dependency:** `androidx.datastore:datastore-preferences:1.1.7` (`app/build.gradle.kts:102`) is bundled in the APK/AAB with zero usages anywhere in `app/src/`.
- **Contradictory template artifacts:** `.env.example` documents `GEMINI_API_KEY` and `metadata.json:5` declares `"majorCapabilities": ["MAJOR_CAPABILITY_SERVER_SIDE_GEMINI_API"]`, even though `AndroidManifest.xml` omits `INTERNET` and `PRIVACY_POLICY.md` guarantees 100% offline local operation.

### 1.3 Current Package Tree (`app/src/main/java/com/example/`)

```text
com.example
├── MainActivity.kt                              (17 LOC)
├── data/
│   ├── backup/BackupManager.kt                  (655 LOC)
│   ├── local/
│   │   ├── Daos.kt                              (318 LOC — 6 DAOs in one file)
│   │   ├── Entities.kt                          (328 LOC — 15 Room entities in one file)
│   │   ├── ExerciseCoachingGuide.kt             (175 LOC)
│   │   ├── KinetiqDatabase.kt                   (85 LOC — version 4, exportSchema = false)
│   │   └── SeedData.kt                          (1,305 LOC — 110 exercises, 56 foods, 5 meals, 28 diet rows, 5 templates)
│   ├── model/FitnessEnums.kt                    (170 LOC — 11 enums + UnitConverter)
│   └── repository/FitnessRepository.kt          (952 LOC — single monolithic repository)
└── ui/
    ├── components/
    │   ├── BarbellPlateCalculatorSheet.kt       (462 LOC)
    │   ├── Charts.kt                            (250 LOC)
    │   ├── CommonComponents.kt                  (583 LOC)
    │   ├── ExercisePickerSheet.kt               (929 LOC)
    │   └── KinetiqAssetThumbnails.kt            (67 LOC)
    ├── icons/KinetiqIcons.kt                    (366 LOC)
    ├── navigation/KinetiqApp.kt                 (532 LOC)
    ├── screens/
    │   ├── HomeScreen.kt                        (1,126 LOC)
    │   ├── LiveWorkoutScreen.kt                 (1,736 LOC)
    │   ├── NutritionDialogs.kt                  (1,414 LOC)
    │   ├── NutritionScreen.kt                   (1,098 LOC)
    │   ├── OnboardingScreen.kt                  (1,771 LOC)
    │   ├── PrivacyPolicySheet.kt                (432 LOC)
    │   ├── ProfileScreen.kt                     (1,219 LOC)
    │   ├── ProgressScreen.kt                    (1,005 LOC)
    │   ├── RoutineEditorSheet.kt                (459 LOC)
    │   └── WorkoutsScreen.kt                    (1,833 LOC)
    ├── theme/
    │   ├── Color.kt                             (262 LOC)
    │   ├── Theme.kt                             (232 LOC)
    │   └── Type.kt                              (154 LOC)
    └── viewmodel/FitnessViewModel.kt            (893 LOC)
```

### 1.4 Current Runtime Data Flow & Coupling Topology

1. **Entry & Root Composition:** `MainActivity.onCreate()` (`MainActivity.kt:10-16`) enables edge-to-edge and mounts `KinetiqApp()`.
2. **Zero DI / Concrete Instantiation:** `KinetiqApp` (`KinetiqApp.kt:102`) obtains a single `FitnessViewModel` (`AndroidViewModel`), which directly instantiates `KinetiqDatabase.getInstance(application)`, `FitnessRepository(db)`, and `BackupManager(application, db)` (`FitnessViewModel.kt:91-93`). No dependency container, repository interfaces, or use-case boundaries exist.
3. **Full-Table Flow Collection & Prop Drilling:** `KinetiqApp.kt:103-128` collects **22 `StateFlow`s** at the root of the UI tree, including unbounded full-table Room emissions (`allSessionExercises`, `allWorkoutSets`, `completedSessions`, `mealLogs`, `waterLogs`, `bodyProgress`), and prop-drills raw Room entities plus callback lambdas into `HomeScreen` (23 params), `WorkoutsScreen` (27 params), `NutritionScreen` (21 params), and `LiveWorkoutScreen` (33 params).
4. **Synchronous Cold-Start Seeding:** `FitnessViewModel.init` (`FitnessViewModel.kt:311-313`) invokes `repository.ensureSeeded()`, which scans `exerciseDao.getAllOnce()` against all 110 `SeedData.starterExercises()` on every launch and eagerly populates 2 training plans, 7 routines, ~34 routine exercises, 14 weekly schedules, 56 foods, 5 saved meals, and 28 diet plan days on first boot before onboarding completes (`FitnessRepository.kt:80-270`).

---

## 2. Feature Inventory

| Domain | Works Solidly Today | Half-Built / Incomplete | Gym-Floor & Daily UX Friction |
| :--- | :--- | :--- | :--- |
| **Workouts, Plans, Routines & Library** | Multi-plan support, 7-day `WeeklyScheduleEntity` assignment, routine create/edit/duplicate/rename/delete (`RoutineEditorSheet`), 110 seeded exercises covering all 13 `MuscleGroup`s and 8 `Equipment` types, `ExerciseCoachingGuide`, history list + `Repeat Workout` (`repeatSession`). | `FitnessRepository.ensureSeeded()` duplicates starter plans vs `SeedData.programTemplates()` (finishing onboarding adds a 3rd plan alongside `"Athletic PPL + Upper"`). `RoutineEditorSheet.kt:96` keeps `notes` read-only with no text input. No superset grouping (`supersetGroupId`). No "Update routine template?" prompt when live sets diverge. | 4-tab `WorkoutsScreen` (`Schedule`, `Routines`, `Library`, `History`) buries routines/history; `Schedule` stacks plan chips + 7-day strip + day card + 7-row full-week list. Timed/cardio exercises (`Forearm Plank (Seconds)`, `Zone 2 Treadmill Run (min)`, `Rowing Ergometer (500m splits)`) store seconds/minutes/meters inside `actualReps` under a `"REPS"` column. |
| **Live Workout, Rest Timer & Gym Tools** | Full-screen workout overlay (`AnimatedVisibility`), multi-select `ExercisePickerSheet` sorted by usage/recency/favorites, inline custom exercise creation, `SetType` cycling (`W`/`WU`/`D`/`F`) excluding `WARMUP` from volume/1RM PRs, `BarbellPlateCalculatorSheet` with `"Apply X kg to Set"`, `FormCoachModalSheet`, `WorkoutCompletionDialog` + clipboard copy. | `RestTimerState` exists only in ViewModel RAM (lost on process kill). `Vibrator`/`ToneGenerator` only fire while process is alive in foreground (no `NotificationChannel`, `AlarmManager`, or foreground service). `previousPerformanceMap` holds only one best-set string per exercise ID rather than per-`(exerciseId, setNumber)` `LAST` values. **Bug:** `LiveWorkoutScreen.kt:466` finish dialog shows hardcoded `00:00` (`elapsedSeconds` param is `0L` from `KinetiqApp.kt:487`). | No `FLAG_KEEP_SCREEN_ON` during active workout. Top bar puts `Finish`, `Pause`, `RestPresets`, and `PlateCalc` at the top edge instead of lower-40% thumb reach. `set_type` badge is `34.dp`, delete set is `32.dp`, weight/reps inputs are `44.dp`, header icons are `44.dp`, `Fill Prev` chip has no min height (~22dp). Typing into `CompactNumberInput` commits a Room `UPDATE` on every keystroke. |
| **Nutrition, Hydration & Diet Planner** | 56 foods, 5 saved meals, 28-slot weekly `StarterDietPlan`, date selector (`< Today >`), Calorie gauge arc, Macro progress bars, `P%/C%/F%` energy split bar, 1-tap Saved Meals strip, `AddFoodBottomSheet` with `+` 1-tap log and inline `0.5x/1x/1.5x/2x` serving drawer, `Quick kcal` tab with `+150/+300/+500` presets, hydration chips (`+200..+750 ml`) + 7-day charts. | `SavedMealEntity.description` is seeded & backed up but never rendered or editable in UI. `DietPlanDayEntity` has no food-search picker (manual entry or saved-meal chips only). `NutritionDao.updateFood` (`Daos.kt:209`) is dead code with no repository or UI path to edit custom foods. | 3 top-level tabs + 3 sub-tabs inside `AddFoodBottomSheet` (`Foods`, `Saved Meals`, `Quick kcal`). `Daily Log` vertically stacks 8 heavy cards. Multiple `<48.dp` targets: meal item delete (`40.dp`), Diet Planner day circles (`42.dp`), `FoodFilterPill` (`38.dp`), serving presets (`40.dp`), `Done` chip (`40.dp`), `Apply` (`44.dp`). Hardcoded `OverTargetAmberRed` outside theme (`NutritionScreen.kt:98`). |
| **Progress, Body Metrics, Photos & PRs** | Overview KPIs (`Workouts`, `Sets Done`, `Total PRs`), `Body Weight` line chart (`SmoothLineChart`), `Training Volume` bar chart (`RoundedBarChart`), `WeeklyMuscleBalanceCard` (7 muscle groups + tips), private photo storage (`filesDir/progress_photos`) via Android Photo Picker, Epley 1RM PR list + per-lift chart. | `BodyProgressEntity.bodyFatPct` is in Room & Backup JSON but has **zero input field or display in `ProgressScreen.kt`**. `deleteBodyProgress` removes only the DB row, leaking `.jpg` files permanently on disk. Strength PR chip strip truncates to `.take(8)` without search. `Monthly` filter only renders `W1..W4` volume and `-30d` weights. | Weekly/Monthly chips are `40.dp` tall. No full-screen photo lightbox or side-by-side photo comparison. Empty `WeeklyMuscleBalanceCard` tip does not offer a 1-tap jump to start/schedule a workout. |
| **Onboarding** | 4-step interactive setup (`Identity` -> `Goal/Experience/Equipment/Days` -> `Body/Live Macros` -> `Program Preview`), live Mifflin-St Jeor target preview, `recommendTemplateId()`, skippable (`Skip`), reopenable from Profile (`Setup Wizard`). | `OnboardingScreen` sets theme immediately on tap (`onSetThemeMode`), while name/units/goals entered in Steps 1–3 are discarded if the user taps `Skip`. `daysPerWeek` selector hardcodes only `3, 4, 5` days/week (ignoring 2-day or 6-day lifters). | **1,771-line** wizard (`TOTAL_STEPS = 4`) creates heavy initial cognitive friction (16+ decisions, 5-theme gallery, body measurements) before the user sees the Home hub. |
| **Backup, Privacy & Settings** | Zero `INTERNET` permission, `PRIVACY_POLICY.md` + `PrivacyPolicySheet` with clipboard copy, SAF JSON export/import (`CreateDocument`/`OpenDocument`), `Reset Application Data` wiping DB + `progress_photos`, default rest presets, vibrate/sound toggles. | `BackupManager.importFromJson` lacks `db.withTransaction`, sets `photoPath = null` on restore, and stamps `schemaVersion = 3` against DB v4. **Zero CSV export**. `UserProfileEntity.workoutRemindersEnabled` is completely unimplemented (no UI switch, no worker/alarm). `strings.xml` nav strings unused (`UnusedResources`). | Multi-theme sprawl (5 themes + `SYSTEM`) with duplicated theme swatch mappers in `OnboardingScreen.kt` and `ProfileScreen.kt` (~140 duplicated LOC). `android:allowBackup="true"` points to untouched `TODO` XML templates. |

---

## 3. Technical Debt & Risks

### 3.1 File Bloat Audit (`> 250` LOC Hard Cap Violation)

Across the repository, **35 `.kt` files total `22,124` lines** (`30` main source files = `20,828` LOC; `4` unit test files = `1,274` LOC; `1` instrumented test stub = `22` LOC). **22 of 30 main files (73%) exceed the 250-line cap**, `Charts.kt` sits on the exact `250`-line boundary, and `2` of `4` unit test files exceed `250` lines (`24 of 35` total `.kt` files exceed `250` lines):

| Rank | File Path | Exact LOC | Overage vs 250 | Primary Responsibilities Tangled Together |
| :---: | :--- | :---: | :---: | :--- |
| 1 | `app/src/main/java/com/example/ui/screens/WorkoutsScreen.kt` | **1,833** | +1,583 (7.3×) | 4 tabs, plan dialogs, day assignment sheet, exercise detail sheet, custom exercise dialog, program templates sheet |
| 2 | `app/src/main/java/com/example/ui/screens/OnboardingScreen.kt` | **1,771** | +1,521 (7.1×) | Duplicated theme swatch palette, 4 wizard steps, header, live macro tiles, program preview, how-it-works guide |
| 3 | `app/src/main/java/com/example/ui/screens/LiveWorkoutScreen.kt` | **1,736** | +1,486 (6.9×) | Top bar, lazy exercise list, floating rest timer, presets sheet, form coach sheet, set rows, number input, completion modal |
| 4 | `app/src/main/java/com/example/ui/screens/NutritionDialogs.kt` | **1,414** | +1,164 (5.7×) | 3-tab `AddFoodBottomSheet`, `CustomFoodDialog`, `CreateRecipeDialog`, `NutritionTargetsDialog`, `EditDietPlanMealDialog` |
| 5 | `app/src/main/java/com/example/data/local/SeedData.kt` | **1,305** | +1,055 (5.2×) | 5 program templates + `recommendTemplateId` + 110 exercises + 56 foods + 5 saved meals + 28 diet plan rows |
| 6 | `app/src/main/java/com/example/ui/screens/ProfileScreen.kt` | **1,219** | +969 (4.9×) | Duplicated theme swatch palette, BMR estimator, athlete card, macro goals card, appearance, timer prefs, backup, privacy, edit dialog |
| 7 | `app/src/main/java/com/example/ui/screens/HomeScreen.kt` | **1,126** | +876 (4.5×) | Editorial header, 7-day cadence strip, active banner, hero workout/rest card, activity rings, muscle focus, macros, hydration |
| 8 | `app/src/main/java/com/example/ui/screens/NutritionScreen.kt` | **1,098** | +848 (4.4×) | Daily log, calorie gauge canvas, macro split bar, saved meals strip, meal blocks, hydration card, 2 charts, diet planner, recipes |
| 9 | `app/src/main/java/com/example/ui/screens/ProgressScreen.kt` | **1,005** | +755 (4.0×) | Overview KPIs/charts, `WeeklyMuscleBalanceCard`, measurements & photos tab, strength PRs tab, `LogBodyCheckInDialog` |
| 10 | `app/src/main/java/com/example/data/repository/FitnessRepository.kt` | **952** | +702 (3.8×) | All 6 DAOs, cold-start seeding, BMR math, plans/routines, live workout engine, templates, nutrition, hydration, body progress, date helpers |
| 11 | `app/src/main/java/com/example/ui/components/ExercisePickerSheet.kt` | **929** | +679 (3.7×) | Filter/sort engine, multi-select modal sheet, filter chips, row cards, inline `CreateCustomExerciseSheet` |
| 12 | `app/src/main/java/com/example/ui/viewmodel/FitnessViewModel.kt` | **893** | +643 (3.6×) | DB/Backup init, 22 flows, PR/streak/volume/prev-perf engines, ticker, `ToneGenerator`/`Vibrator`, all 7 feature action sets |
| 13 | `app/src/test/java/com/example/DatabaseMigrationAndPersistenceTest.kt` | **778** | +528 (3.1×) | Hand-written v1 SQL DDL migration test + repository CRUD + onboarding + backup v1/v3 round-trips |
| 14 | `app/src/main/java/com/example/data/backup/BackupManager.kt` | **655** | +405 (2.6×) | JSON export/import across all 15 tables + SAF stream I/O + internal `progress_photos` file copy/wipe |
| 15 | `app/src/main/java/com/example/ui/components/CommonComponents.kt` | **583** | +333 (2.3×) | Squircle tokens, press modifier, cards, hero glow, segmented bar, rings, macro bars, muscle badges, empty state, confirm dialog |
| 16 | `app/src/main/java/com/example/ui/navigation/KinetiqApp.kt` | **532** | +282 (2.1×) | Root VM collection (22 flows), adaptive rail/floating pill scaffold, `NavHost`, onboarding gate, live workout overlay, completion dialog |
| 17 | `app/src/main/java/com/example/ui/components/BarbellPlateCalculatorSheet.kt` | **462** | +212 (1.8×) | Greedy plate algorithm, hardcoded plate colors, bar selector, steppers, canvas/box sleeve diagram |
| 18 | `app/src/main/java/com/example/ui/screens/RoutineEditorSheet.kt` | **459** | +209 (1.8×) | Routine form, exercise draft list, reorder/edit rows, `TinyIntField`, picker wiring |
| 19 | `app/src/test/java/com/example/FitnessCoreUnitTest.kt` | **459** | +209 (1.8×) | Streak, BMR/TDEE, unit converter, exercise filter/sort, Epley 1RM, nutrition, templates, coaching guide, enums |
| 20 | `app/src/main/java/com/example/ui/screens/PrivacyPolicySheet.kt` | **432** | +182 (1.7×) | Embedded copy string + full-height modal sheet + `PolicySectionCard` |
| 21 | `app/src/main/java/com/example/ui/icons/KinetiqIcons.kt` | **366** | +116 (1.5×) | 17 hand-coded `ImageVector.Builder` paths in one object |
| 22 | `app/src/main/java/com/example/data/local/Entities.kt` | **328** | +78 (1.3×) | All 15 Room `@Entity` data classes |
| 23 | `app/src/main/java/com/example/data/local/Daos.kt` | **318** | +68 (1.3×) | All 6 Room `@Dao` interfaces |
| 24 | `app/src/main/java/com/example/ui/theme/Color.kt` | **262** | +12 (1.05×) | 5 palette token sets + `KinetiqExtendedColors` instances |

*(Files `<= 250` LOC: `Charts.kt` `250`, `Theme.kt` `232`, `ExerciseCoachingGuide.kt` `175`, `FitnessEnums.kt` `170`, `Type.kt` `154`, `KinetiqDatabase.kt` `85`, `KinetiqAssetThumbnails.kt` `67`, `ExampleInstrumentedTest.kt` `22`, `ExampleRobolectricTest.kt` `21`, `MainActivity.kt` `17`, `ExampleUnitTest.kt` `16`.)*

### 3.2 Tight Coupling & God-Object Defects

- **God ViewModel (`FitnessViewModel`, 893 LOC):** Couples persistence construction (`KinetiqDatabase.getInstance`, `FitnessRepository`, `BackupManager`), hardware services (`ToneGenerator`, `Vibrator`/`VibratorManager`), background timer coroutines, 4 analytics pipelines, and 45+ mutation methods across Workouts, Routines, Library, Nutrition, Hydration, Progress, Onboarding, Backup, and Settings. Unit testing `FitnessViewModel` in isolation is impossible without Android `Application` and SQLite.
- **God Repository (`FitnessRepository`, 952 LOC):** Aggregates 6 unrelated DAOs, duplicates BMR math (`calculateRecommendedTargets` is re-implemented privately inside `ProfileScreen.kt:189`!), and hardcodes starter plans/routines (`lines 112–258`) instead of delegating to templates.
- **Root Prop Drilling (`KinetiqApp`, 532 LOC):** Collecting 22 `StateFlow`s at the NavHost parent forces screens to declare giant parameter signatures (21–33 params) and leaks unused legacy fallback params (`activeElapsedSeconds = 0L` at `KinetiqApp.kt:339`, `elapsedSeconds = 0L` + `restTimer = RestTimerState()` + `previousPerformanceLookup` at `KinetiqApp.kt:487-490`).

### 3.3 Performance & Scalability Bottlenecks

1. **Unbounded Full-Table Reactive Queries (`Daos.kt`):**
   - `WorkoutSessionDao.observeCompletedSessions()` (`line 134`), `observeAllSessionExercises()` (`line 155`), `observeAllSets()` (`line 170`), `NutritionDao.observeAllMealLogs()` (`line 221`), `observeAllWaterLogs()` (`line 269`), and `BodyProgressDao.observeAll()` (`line 302`) execute `SELECT *` with no `LIMIT` or date window.
   - Every single keystroke in `LiveSetRow` (`CompactNumberInput.onValueChange`) triggers `repository.updateWorkoutSet` -> Room invalidates `workout_sets` -> re-reads **100% of historical workout sets**, recomputing `personalRecords`, `muscleVolumeThisWeek`, and `previousPerformanceMap` (`FitnessViewModel.kt:165-304`) and re-running `allSets.groupBy { it.sessionExerciseId }` in `LiveWorkoutScreen.kt:174`.
2. **Repeated `SimpleDateFormat` & Date Drift:**
   - `HomeScreen.kt:137, 177-178`, `NutritionScreen.kt:159-160, 233`, `ProgressScreen.kt:126, 142, 144`, and `FitnessViewModel.kt:875` allocate `SimpleDateFormat` instances inside composables or companion loops instead of centralized `java.time` / ThreadLocal formatters.
   - `FitnessViewModel.kt:147` (`_selectedNutritionDate`) and `HomeScreen.kt:123` (`remember { FitnessRepository.todayIso() }`) cache "today" once at creation, going stale if the app stays in memory past midnight.
3. **Read-Modify-Write Race on Monolithic `user_profile`:**
   - Theme changes, unit changes, rest timer toggles, macro edits (`KinetiqApp.kt:424`, `FitnessViewModel.kt:381, 385, 394`), and body weight updates (`FitnessRepository.kt:876-877`) read `profile.value` or `getProfileOnce()` and `.copy(...)` the entire 22-column `UserProfileEntity`, risking silent clobbering across concurrent coroutines.
4. **Unused Dependency Overhead:** `androidx.datastore:datastore-preferences:1.1.7` is compiled (`app/build.gradle.kts:102`) without providing preference isolation.

### 3.4 Process-Death & Workout Durability Risks

| Risk | Verified Code Evidence | User Impact on Gym Floor |
| :--- | :--- | :--- |
| **In-memory-only Rest Timer** | `_restTimer = MutableStateFlow(RestTimerState())` (`FitnessViewModel.kt:156`) has zero persistence in Room or DataStore. | Switching to Spotify/camera or OS low-memory process kill during a 2–3 min rest period destroys the countdown completely with zero alert. |
| **Elapsed Clock Rewind on Kill** | `FitnessViewModel.kt:323-328` checks `if (session.durationSeconds > 0L) session.durationSeconds`, while `persistCounter` only saves every 10s (`line 343`). | If OS kills an active workout at 25:48 (last saved `1540s`), reopening restores `25:40` and drops all time elapsed while backgrounded, plus loses `showLiveWorkout = true` (`line 150`). |
| **Missing `FLAG_KEEP_SCREEN_ON`** | `grep` confirmed **0** occurrences of `KEEP_SCREEN_ON` / `keepScreenOn` in `app/src/main/java/`. | Screen auto-locks between sets on bench/squat racks, forcing wet-finger unlock before logging every set. |
| **Single-Process Hardware Audio/Vibe** | `Vibrator` and `ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)` live inside `FitnessViewModel.kt:692-728` with no `NotificationChannel`, `AlarmManager`, or foreground service. | Zero rest-end notification if app is backgrounded or phone screen is off; `STREAM_NOTIFICATION` does not coordinate audio ducking/focus. |
| **Finish Dialog Always Prints `00:00`** | `LiveWorkoutScreen.kt:466` formats the `elapsedSeconds` parameter, while `KinetiqApp.kt:487` passes hardcoded `elapsedSeconds = 0L` (relying on `elapsedSecondsFlow` only in `LiveElapsedClockText`). | Every "Finish Workout?" modal tells the lifter they completed sets `"in 00:00."` |

### 3.5 Data Migration & Data Loss Risks

1. **`exportSchema = false` (`KinetiqDatabase.kt:29`):** Room does not emit schema JSON files (`schemas/`). `DatabaseMigrationAndPersistenceTest.kt:69-321` must hand-author 250 lines of raw SQLite `CREATE TABLE` DDL to simulate v1, leaving no automated verification that entity annotations match migration DDL across every intermediate version (`v1 -> v2 -> v3 -> v4`).
2. **Non-Transactional Destructive Backup Import (`BackupManager.kt:319-625`):** `importFromJson()` sequentially invokes 9 `clear*()` DAO methods (`clearAllSessions`, `clearAllPlans`, `clearAll`, `clearFoods`, `clearMealLogs`, `clearSavedMeals`, `clearDietPlanDays`, `clearWaterLogs`, `clearAll`) followed by 10+ inserts **without `db.withTransaction { ... }`**. Strict `JSONObject.getString(...)` / `getLong(...)` calls (`lines 364, 389, 404, 438, 454, 474, 535, 577`) throw `JSONException` if any field is malformed, leaving the user's entire database permanently wiped and partially restored.
3. **Photo Data Loss & Disk Leak:**
   - `BackupManager.kt:277-290` omits `photoPath` on export and line `619` hardcodes `photoPath = null` on import, severing links to local check-in photos even when restoring on the same device.
   - `FitnessRepository.deleteBodyProgress(id)` (`line 881`) deletes only the DB row and never deletes the backing `.jpg` under `filesDir/progress_photos`, leaking orphaned files until `resetAllData()`.
   - `BackupManager.kt:39` writes `"schemaVersion": 3` despite `KinetiqDatabase` being at `version = 4`.
4. **Incomplete Android Auto-Backup Rules:** `AndroidManifest.xml:8-10` declares `android:allowBackup="true"` pointing to untouched Android Studio templates (`backup_rules.xml:9-12` commented out; `data_extraction_rules.xml:8-11` `<!-- TODO ... -->`). Allowing OS cloud auto-backup without explicit `<include>`/`<exclude>` rules risks backing up open SQLite WAL files inconsistently and conflicts with the app's strict zero-cloud promise unless users explicitly opt into OS backup or rules explicitly govern `kinetiq_fitness.db` / `progress_photos`.
5. **v4 -> v5 Upgrade Guarantees:** Upgrading existing v2.1.0 (`v4`) installs MUST preserve `applicationId = "com.aistudio.kinetiq.vxrmkp"`, database file `"kinetiq_fitness.db"`, `MIGRATION_1_2`..`MIGRATION_3_4` + deterministic `MIGRATION_4_5` (`exportSchema = true`, zero destructive fallback), and atomically migrate v4 `user_profile` preferences (`themeMode`, `unitSystem`, `hasCompletedOnboarding`, rest settings) into `DataStore` without resetting onboarding or losing any workout, set, PR, routine, nutrition log, measurement, or photo.

### 3.6 Tooling, Lint & Test Gaps

- **Exact Lint Audit (`app/build/reports/lint-results-debug.txt`: `0 errors, 52 warnings`):**
  - `6` × `DefaultLocale` in `FitnessEnums.kt:134, 138, 153, 155, 165, 167` (`UnitConverter` calls `String.format("%.1f", ...)` / `"%.2f"` without `Locale.US` — produces comma decimals `"82,5"` in `de`/`fr`/`es` locales, breaking `.toDoubleOrNull()` parsing!).
  - `1` × `RedundantLabel` in `AndroidManifest.xml:19` (`MainActivity` duplicates `android:label="@string/app_name"`).
  - `2` × `AndroidGradlePluginVersion` (`gradle-wrapper.properties:3` `9.3.1` vs `9.9.2`; `libs.versions.toml:2` AGP `9.1.1` vs `9.5.3`).
  - `23` × `GradleDependency` + `8` × `NewerVersionAvailable` in `gradle/libs.versions.toml` (including unused commented dependencies).
  - `12` × `UnusedResources` (`7` colors in `res/values/colors.xml:3-9`; `5` nav strings in `res/values/strings.xml:3-7` ignored by hardcoded labels in `KinetiqApp.kt:142-146`).
- **Broken Font Weights (`Type.kt:11-30`):** Binary table inspection of `app/src/main/res/font/{inter,jetbrains_mono,plus_jakarta_sans}.ttf` confirms all three are single-weight static TTFs (`has_fvar = False`, `66,592` B / `57,404` B / `29,468` B). `Type.kt` assigns `FontWeight.Normal`, `Medium`, `SemiBold`, and `Bold` to the exact same single TTF resource, flattening typographic weight contrast across the entire app.
- **Test Coverage Gaps:** Unit tests pass (`31/31` in `testDebugUnitTest`: `DatabaseMigrationAndPersistenceTest` 8, `FitnessCoreUnitTest` 21, `ExampleRobolectricTest` 1, `ExampleUnitTest` 1), **but there are `0` ViewModel/state tests, `0` Room `MigrationTestHelper` schema-verified tests, `0` DataStore migration tests, and `0` real Compose UI / accessibility instrumented tests** (`ExampleInstrumentedTest.kt` is a 22-line template stub).

---

## 4. Brutal UI/UX Critique

### 4.1 Multi-Theme Sprawl & Duplicated Swatch Logic
- `ThemeMode` (`FitnessEnums.kt:69-75`) exposes **5 distinct themes** (`OBSIDIAN_VOLT`, `CARBON_EMBER`, `ARCTIC_MINT`, `MIDNIGHT_COBALT`, `LIGHT`) + `SYSTEM`, scattering 4 separate dark surface/ink/accent palettes across `Color.kt:16-231` and `Theme.kt:19-137`. `ARCTIC_MINT` and `MIDNIGHT_COBALT` introduce off-brand mint/indigo/blue accents, and `OBSIDIAN_VOLT` (`#C9FF2E`) fails WCAG ink contrast on light surfaces.
- `OnboardingScreen.kt:134-206` (`OnboardingSwatchPalette` / `onboardingSwatchFor`) and `ProfileScreen.kt:122-187` (`ThemeSwatchPreview` / `swatchPreviewFor`) duplicate nearly identical 70-line theme switch tables outside `ui/theme/`.

### 4.2 Hardcoded Colors & Theme Leaks
- `NutritionScreen.kt:98` hardcodes `private val OverTargetAmberRed = Color(0xFFFF4D00)` outside the theme system.
- `BarbellPlateCalculatorSheet.kt:96-101, 342, 349, 359, 408` hardcodes 10 raw `Color(0x...)` hex values.
- `Theme.kt` (`lines 30, 60, 67, 97, 127, 150`) and `Color.kt` (`lines 178-179, 203-204, 228-229`) inject raw hexes inline inside scheme definitions instead of named palette tokens.
- `KinetiqAssetThumbnails.kt:51, 57`, `HomeScreen.kt:372, 623`, and `LiveWorkoutScreen.kt:1395, 1507, 1614` hardcode `Color.Black` / `Color.White`, causing pure-black image boxes (`visual_rest_day.webp`, `visual_workout_complete.webp`, `muscle_*.webp`) to clash harshly on Light mode.

### 4.3 Ambient Glow Blobs & Floating Navigation Shadow Drift
- `KinetiqHeroCard` (`CommonComponents.kt:156-170`) draws a diffuse `Brush.radialGradient` glow blob in the top-right corner of hero cards across `HomeScreen`, `NutritionScreen`, `ProgressScreen` (3×), and `OnboardingScreen` (2×), adding visual haze rather than crisp hardware contrast.
- `KinetiqApp.kt:233-307` wraps bottom navigation inside a floating capsule (`RoundedCornerShape(28.dp)`, `shadowElevation = 10.dp`, `padding(horizontal = 16.dp, vertical = 10.dp)` with gradient `rimBrush`), wasting ~20dp of vertical viewport and creating floating-card shadow noise against true-black OLED backgrounds.

### 4.4 Broken Typographic Hierarchy & Missing `tnum`
- Because `Type.kt:11-30` binds all 4 `FontWeight` levels to single static TTFs (`has_fvar = False`), `titleMedium` (`SemiBold`), `labelLarge` (`SemiBold`), and `bodyMedium` (`Normal`) render with identical stroke weight.
- While `NumericLargeStyle`, `NumericMediumStyle`, `NumericSmallStyle`, and `labelSmall` set `fontFeatureSettings = "tnum"`, inline numbers embedded in `bodySmall`/`titleSmall`/`labelMedium` strings (`HomeScreen.kt:507`, `WorkoutsScreen.kt:1348`, `LiveWorkoutScreen.kt:1051`) drop `tnum`.

### 4.5 Tap-Target & Gym-Floor Ergonomic Failures (`< 48.dp` Inventory)

| File & Line | Control | Actual Size | Gym-Floor Defect |
| :--- | :--- | :---: | :--- |
| `LiveWorkoutScreen.kt:1515` | Delete set button (`Close`) | `32.dp` | Way below 48dp; fat-finger risk right next to `DONE` button. |
| `LiveWorkoutScreen.kt:1403` | Set-type badge (`W`/`WU`/`D`/`F`) | `34.dp` | Too small for sweaty thumb cycling during sets. |
| `LiveWorkoutScreen.kt:1059-1086` | `Fill Prev` clickable chip | ~`22.dp` height | Unbounded tiny chip (`padding(vertical = 3.dp)`), no `minHeight = 48.dp`. |
| `LiveWorkoutScreen.kt:1455, 1540` | `CompactNumberInput` & `BW` box | `44.dp` height | Tight vertical tap box; opens full OS soft keyboard without a custom quick-increment bar. |
| `LiveWorkoutScreen.kt:251, 909, 919, 947, 1095, 1107, 1119, 1695` | Top PlateCalc, Rest Pill Pause/`+15s`/Skip, Card icons, Copy Summary | `44.dp` | All 8 interactive gym-floor controls miss the 48dp minimum. |
| `HomeScreen.kt:442-459` | `"Today"` quick-return chip | ~`24.dp` height | No `minHeight = 48.dp` on clickable surface. |
| `NutritionDialogs.kt:213, 412, 473, 817, 1174` | `Done` (`40.dp`), Fav (`40.dp`), `0.5x–2x` (`40.dp`), `FoodFilterPill` (`38.dp`), `Apply` (`44.dp`) | `38–44.dp` | Dense sub-48dp targets throughout the most-used food logging sheet. |
| `NutritionScreen.kt:593, 728` | Delete logged food (`40.dp`), Diet Planner day circle (`42.dp`) | `40–42.dp` | Sub-48dp hit targets in daily nutrition flow. |
| `RoutineEditorSheet.kt:274, 286, 292` | Move Up / Move Down / Remove exercise | `40.dp` | Clustered 40dp icon buttons in narrow header row. |
| `CommonComponents.kt:222`, `ProgressScreen.kt:243` | `SegmentedPillBar` items, Weekly/Monthly pills | `40.dp` | Top tab switches across every major screen miss 48dp height. |

Additionally, **thumb-zone ergonomics are inverted**: `LiveWorkoutScreen` places `Finish`, `Pause`, `RestTimer`, and `PlateCalc` in the top-right unreachable zone while `Add Exercise` sits at the bottom of a scrolling list; `LiveSetRow` omits a per-set `LAST` column (`SET | KG | REPS | DONE` only); and `ExercisePickerSheet` pins search at the top above two chip strips.

### 4.6 Cognitive Clutter Summary
- **`WorkoutsScreen` (`1,833` LOC):** 4 top-level segmented tabs + horizontal plan selector + 7-day strip + day detail card + 7-row full-week overview.
- **`NutritionScreen` (`1,098` LOC) + `NutritionDialogs` (`1,414` LOC):** 3 top-level tabs + 8 stacked Daily Log cards + 3-tab modal picker with expandable quantity drawers.
- **`OnboardingScreen` (`1,771` LOC):** 4 full steps requiring theme selection, units, goals, experience, equipment, days/week, sex, age, height, weight, activity level, and program inspection before reaching the app.
