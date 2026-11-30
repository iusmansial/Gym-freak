# AGENTS.md — Kinetiq Engineering Constitution

**Application:** Kinetiq (Gym Freak) — 100% Offline Android Fitness, Workout & Nutrition App  
**Package / Identity:** `applicationId = "com.aistudio.kinetiq.vxrmkp"`, `namespace = "com.example"`, root package `com.example.*`, `MainActivity` = `com.example.MainActivity`, `minSdk = 24`, `targetSdk = 36`, `compileSdk = 36.1`.

Every agent or contributor modifying this repository **MUST** obey all rules below without exception.

---

## 1. Documentation Index (Read Before Editing)

| Document | Scope & Authority |
| :--- | :--- |
| [docs/AUDIT.md](docs/AUDIT.md) | Current stack, exact LOC audit, performance/migration/UI critique |
| [docs/PRD.md](docs/PRD.md) | Product requirements (`v3.0`), tap budgets, lower-40% thumb-zone wireframes, offline & monetization policy |
| [docs/DESIGN_SYSTEM.md](docs/DESIGN_SYSTEM.md) | Dual-Polarity palette (**Obsidian Dark** + **Warm Paper Light** + **Signal Orange**), type scale (`tnum`), haptics, `core/designsystem` components |
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | Target `com.example.*` package tree, `AppContainer` DI, Room `v4 -> v5` + `DataStore` split, file decomposition plan |
| [docs/ROADMAP.md](docs/ROADMAP.md) | 8 vertical implementation stages and concrete stage verification criteria |
| [PRIVACY_POLICY.md](PRIVACY_POLICY.md) | Offline privacy guarantees (zero `INTERNET`, zero telemetry/ads, local storage) |

---

## 2. Strict Architecture & Data Rules

1. **Hard `<= 250`-Line File Ceiling:**
   - Every `.kt` production source file under `app/src/main/java/` MUST remain `<= 250` lines.
   - Split screens into tab/card/dialog files, split repositories/DAOs/entities by domain, and store catalog seeds under `app/src/main/assets/seed/*.json` rather than monolithic `.kt` lists.
2. **Feature-First Package Boundaries (`com.example.*`):**
   - `di/`: `AppContainer` & `ViewModelProvider.Factory` (manual constructor DI; do not add Hilt).
   - `core/model/`: Pure Kotlin enums (`TrackingMode`, `SetType`, `ThemeMode`, etc.) and domain models.
   - `core/common/`: Pure JVM utilities (`DateUtils`, `UnitConverter`, `RestTimerEngine`, `PrCalculator`, `MacroEngine`, `PlateCalculator`, `HapticController`).
   - `core/datastore/`: `UserPreferencesDataStore` (`kinetiq_prefs`) + `RoomToDataStoreMigrator`.
   - `core/database/`: `KinetiqDatabase` (`version = 5`, `exportSchema = true`), split `entity/`, `dao/`, `migration/`, `seed/`, `repository/`.
   - `core/backup/`: `JsonBackupExporter`, `JsonBackupImporter`, `CsvExporter`, `PhotoVaultManager`.
   - `core/designsystem/`: `theme/`, `component/`, `icon/` (`<= 250` lines/file).
   - `core/ui/`: Domain-aware shared sheets & charts (`Charts`, `BarbellPlateCalculatorSheet`, `picker/*`).
   - `domain/`: Pure business use cases (`StartWorkoutUseCase`, `FinishWorkoutUseCase`, `PreviousSetLookupUseCase`, `WeeklyMuscleVolumeUseCase`, `RoutineDivergenceUseCase`, `CoachingGuideProvider`).
   - `feature/{home,workout,routines,library,nutrition,progress,onboarding,settings}/` and `navigation/`.
   - **Isolation:** Feature packages NEVER depend directly on sibling feature packages or import Room DAOs directly; cross-screen navigation flows strictly through `navigation/`.
3. **Unidirectional Data Flow (UDF) & Performance:**
   - Each `*Route` collects ONLY its scoped feature `ViewModel` `StateFlow<*UiState>` via `collectAsStateWithLifecycle()`. Do NOT reintroduce root `KinetiqApp` prop drilling or collect 1-second timers above leaf clock/timer composables.
   - Replace full-table `SELECT *` reactive queries with date-windowed, session-scoped, and indexed SQL projections.
   - Move heavy aggregations (`PrCalculator`, `PreviousSetLookupUseCase`, `WeeklyMuscleVolumeUseCase`) off the main thread onto `Dispatchers.Default` or indexed SQL queries; never allocate `SimpleDateFormat` or run unfiltered scans inside `@Composable` bodies.
4. **Room (`exportSchema = true`) + DataStore Durability:**
   - Configure KSP `room.schemaLocation` (`"$projectDir/schemas"`) and commit schema JSONs (`exportSchema = true`).
   - **NEVER** call `fallbackToDestructiveMigration()` or `fallbackToDestructiveMigration(true)`. Every schema bump requires an explicit `Migration(old, new)` + `MigrationTestHelper` verification across the full `v1 -> v5` chain.
   - Store preferences (`themeMode`, `unitSystem`, `hasCompletedOnboarding`, `keepScreenOn`, rest timer defaults) and persisted rest timer state (`restTimerEndEpochMs`, `restTimerTotalSec`, `restTimerPausedRemainingSec`, `restTimerIsPaused`, `restTimerLabel`) in `UserPreferencesDataStore`, migrated atomically from `user_profile` via `RoomToDataStoreMigrator`.
5. **Transactional Backups & Locale Safety:**
   - `JsonBackupImporter` MUST validate the full JSON payload in memory before touching SQLite, then run all clears/inserts inside `db.withTransaction { ... }` while preserving local `filesDir/progress_photos` links via `PhotoVaultManager`.
   - Always specify `Locale.US` (or `Locale.ROOT` for ASCII enum keys) in `String.format(...)`, `SimpleDateFormat`, `lowercase()`, and CSV/JSON serialization. Zero `DefaultLocale` lint warnings allowed.
6. **Offline & Privacy Invariant:**
   - **NEVER** add `android.permission.INTERNET`, ads, analytics SDKs, or cloud telemetry. Keep `android:allowBackup` XML rules explicitly scoped or disabled in sync with `PRIVACY_POLICY.md`.

---

## 3. Strict UI & Design System Rules

1. **Anti-"AI Slop" & Tactile Obsidian Glass Guardrails:**
   - **NO** multi-theme rainbow preset sprawl (`OBSIDIAN_VOLT`, `CARBON_EMBER`, `ARCTIC_MINT`, `MIDNIGHT_COBALT` and duplicated swatch maps in screens are banned).
   - **NO** purple, blue, or cyan neon accents/gradients (`#A78BFA`, `#4D8BFF`, `#38BDF8`, `#2AF5A8`, `#D4FF00`).
   - **NO** loud radial neon blobs, muddy grey frosted overlays, drop shadows (`shadowElevation` MUST be `0.dp`, `tonalElevation` MUST be `0.dp`), emoji icons in UI, or unstyled Material 3 tonal pills/`FilterChip` defaults.
   - **Tactile Obsidian Glass Depth:** Surfaces use subtle vertical glass fills (`surfaceTop..surfaceBottom`) + `1.dp` specular light-rim brushes (`specularTop..specularBottom`), `accentTop -> accentBottom` CTA sheen, restrained `8%–12%` top-radial atmospheric wash behind Home/Onboarding headers, and `78%–86%` frosted bottom chrome (`KinetiqBottomNavBar`, `HomeThumbDock`) with zero per-frame allocations or animated blur radii.
2. **Dual-Polarity + Single Accent + Destructive Separation:**
   - Support strictly **Obsidian Dark** (`#000000`/`#0A0A0B` canvas, `#1B1C22 -> #111216` glass surface, `#23252C -> #17181E` elevated, `1.dp` specular rim + `#27272C` hairline, `#F5F5F7` / `#8E8E95` ink), **Warm Paper Light** (`#F6F5F0` canvas, `#FFFFFF -> #F7F6F2` card, `#F5F3EC -> #ECEAE2` elevated, `#DEDCD3` hairline + paper glint, `#141416` / `#63636A` ink), and **System** (`DARK` / `LIGHT` / `SYSTEM`).
   - Use **Signal Orange** (`#FF4D00` Dark / `#FF5E14 -> #E03E00` CTA sheen with `onAccent = #0A0A0B`; `#D63B00` Light / `#E54500 -> #C23200` with `onAccent = #FFFFFF` and `onAccentContainer = #B83200`) as the sole primary accent.
   - Keep **Destructive / Error** unmistakably separated (`#F43F5E` Crimson Rose Dark / `#BE123C` Deep Crimson Light — `28°+` hue separation from Signal Orange); resting destructive triggers MUST use outlined `1.dp` styling or swipe/long-press + explicit `ConfirmActionDialog` (never solid orange-adjacent fills in resting UI, never adjacent to `DONE` checkmarks).
   - **ZERO** hardcoded `Color(0x...)`, `Color.Black`, or `Color.White` inside `feature/*` screens — read all colors from `KinetiqTheme.colors`. Keep `PlatePalette` inside `core/designsystem/theme/`.
   - Keep `res/values/themes.xml` (`#F6F5F0`) and `res/values-night/themes.xml` (`#000000`) aligned to prevent cold-start flashes.
3. **Athletic Editorial Typography & Tabular Numerals (`tnum`):**
   - Bundle explicit static weight TTFs: `DM Sans` (`400`, `500`, `600`, `700`) for UI & tight headlines (`-0.03em`), `Barlow Semi Condensed` (`600`, `700`) for athletic hero metrics, and `IBM Plex Mono` (`500`, `600`) for timers & precision telemetry.
   - **MANDATORY `fontFeatureSettings = "tnum"`** on every timer, rep/weight cell, calorie/macro count, date index, and chart axis style.
4. **Assets & Dual-Polarity Framing:**
   - All vector icons in `KinetiqIcons` use `24.dp` canonical viewport and `1.75.dp` uniform stroke weight.
   - Frame `muscle_*.webp` inside a machined Dark Emblem Frame (`#141416` + `1.dp` `borderHairline` / `success` border); never stick raw `#000000` RGB WebP cards directly onto Warm Paper Light surfaces.
5. **Gym-Floor Ergonomics, Haptics & Screen Durability:**
   - Every interactive hit target MUST be `>= 48.dp × 48.dp`; `GymSetRow` and primary gym-floor CTAs MUST be `>= 56.dp` tall.
   - Anchor primary actions (`Start Workout`, `Finish`, `+ Add Exercises`, `RestTimerBar`, `NumericQuickBar`, `ExercisePicker` commit CTA, Nutrition quick-log dock) in the **lower 40% thumb zone**.
   - Dispatch only the 5 canonical cues (`SetComplete`, `PrBroken`, `RestTimerFinished`, `StepperIncrement`, `ValidationReject`) via `HapticController` / `LocalKinetiqHaptics`.
   - Maintain `FLAG_KEEP_SCREEN_ON` (`keepScreenOn` preference) and epoch-persisted rest timers during active workout sessions.
   - Preserve existing `testTag(...)` strings unless updating the corresponding test suite in the same change.

---

## 4. Mandatory Verification Gate (Before Claiming Done)

Run and pass **all** checks below after your final edit before reporting completion (use `./gradlew` once wrapper script is generated, or the environment's Gradle `9.3.1` binary matching `gradle/wrapper/gradle-wrapper.properties` with `ANDROID_HOME=/home/usman/android-sdk`):

1. **Unit & Migration Tests (100% pass, 0 skipped):**
   ```bash
   ANDROID_HOME=/home/usman/android-sdk ./gradlew testDebugUnitTest --no-configuration-cache
   ```
   *(Must include `MigrationTestHelper` / schema-exported migration checks whenever any Room `@Entity`, `@Database`, or `Migration` changes.)*
2. **Android Lint (0 Errors, 0 `DefaultLocale` warnings):**
   ```bash
   ANDROID_HOME=/home/usman/android-sdk ./gradlew lintDebug --no-configuration-cache
   ```
3. **Debug APK & Release R8 Verification:**
   ```bash
   ANDROID_HOME=/home/usman/android-sdk ./gradlew assembleDebug minifyReleaseWithR8 --no-configuration-cache
   ```
4. **Hard `<= 250`-Line File Ceiling Check:**
   ```bash
   find app/src/main/java -name '*.kt' -exec wc -l {} + | awk '$1 > 250 && $2 != "total"'
   ```
   *(Every newly created or refactored production `.kt` file MUST be `<= 250` lines.)*
