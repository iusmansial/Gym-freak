# Kinetiq (Gym Freak) — Product Requirements Document (v3.0)

**Document Owner:** Principal Product Designer (`@product-lead`)  
**Target Release:** v3.0.0 (`applicationId = "com.aistudio.kinetiq.vxrmkp"`, package root `com.example.*`)  
**Cross-Document Alignment:** [AUDIT.md](file:///home/usman/workspace/my%20work/apps/gym-freak/docs/AUDIT.md) • [DESIGN_SYSTEM.md](file:///home/usman/workspace/my%20work/apps/gym-freak/docs/DESIGN_SYSTEM.md) • [ARCHITECTURE.md](file:///home/usman/workspace/my%20work/apps/gym-freak/docs/ARCHITECTURE.md) • [ROADMAP.md](file:///home/usman/workspace/my%20work/apps/gym-freak/docs/ROADMAP.md) • [AGENTS.md](file:///home/usman/workspace/my%20work/apps/gym-freak/AGENTS.md)

---

## 1. Product Vision & Target Persona (Gym-Floor Psychology)

### 1.1 Product Vision
Kinetiq v3.0 transforms the existing 100% offline Android workout and nutrition tracker (`v2.1.0`) into a category-leading, million-install-caliber training instrument. Instead of competing on bloated social feeds or cloud AI gimmicks, Kinetiq wins on **hardware-grade speed, zero-friction gym-floor ergonomics, prescriptive progressive overload, and complete user data sovereignty**.

### 1.2 Primary Persona & Physical Context ("Gym-Floor Reality")
- **Target Athlete:** Dedicated strength, hypertrophy, and body-recomposition lifters (Beginner to Advanced, 3–6 days/week, commercial gym, home dumbbell setup, or calisthenics) who track training and macros consistently and refuse cloud accounts, subscriptions, or ad trackers.
- **Physical & Environmental Constraints:**
  1. **Elevated Heart Rate (130–175 BPM) & Cognitive Load:** Between heavy squats or drop sets, working memory is degraded. Users cannot parse multi-tab dashboards, dense forms, or ambiguous labels.
  2. **One-Handed Hold & Sweaty/Chalky Hands:** One hand is frequently holding a water bottle, dumbbell, or cable attachment. Any interactive control above the lower 40% of the screen or smaller than `48.dp` causes mis-taps and frustration.
  3. **Glare & Lighting Extremes:** Commercial gyms mix harsh overhead LEDs with dim lifting platforms. Both **Obsidian Dark** (`#000000`/`#0A0A0B`) and **Warm Paper Light** (`#F6F5F0`) must maintain crisp WCAG AA contrast using one high-visibility **Signal Orange** (`#FF4D00` dark / `#D63B00` light) accent.
  4. **Zero Patience for Latency or Lost State:** Cold start must clear `<500ms`; returning from background camera/music apps or surviving OS process death must never wipe an active workout clock or rest timer.

### 1.3 Benchmark UX Principles Applied
- **Hevy / Strong:** Tabular inline previous-session ghosting (`LAST` e.g. `80 × 8`) directly inside each set row, one-handed checkmarks in natural thumb reach, and contextual set-type menus (`W`, `WU`, `D`, `F`) without cluttering the base grid.
- **MacroFactor:** Prescriptive progressive overload cues (clear next-session rep/load targets based on prior working sets and optional RPE/RIR effort) paired with effortless calorie/macro quick-logging.
- **WHOOP:** Sub-3-second glanceability on Home via restrained atomic gauges and scannable readiness/cadence strips rather than a long noisy widget feed.
- **Gentler Streak:** Compassionate streak and recovery framing—scheduled Rest Days and intentional recovery windows preserve training momentum rather than resetting streaks punitively.

### 1.4 Current Friction vs. Target v3.0 Experience

| Core Flow | Verified Current Friction (`v2.1.0` Code Evidence) | Target v3.0 Experience |
| :--- | :--- | :--- |
| **Cold Start & Initial Frame** | `KinetiqApp.kt` collects 17 full-table `StateFlow`s simultaneously; `showOnboarding` initializes `false` (`FitnessViewModel.kt:98-100`) causing a brief Home flash before `ensureSeeded()` flips to onboarding; `SeedData.kt` (1,305 lines) compiles static lists into DEX. | `<500ms` cold launch; `UserPreferencesDataStore` resolves `hasCompletedOnboarding` and theme polarity synchronously before first nav frame; date-windowed/session-scoped SQL queries replace 17 full-table collectors. |
| **Theme & Visual Clarity** | 5-theme preset sprawl (`OBSIDIAN_VOLT`, `CARBON_EMBER`, `ARCTIC_MINT`, `MIDNIGHT_COBALT`, `LIGHT`) + duplicated swatch maps in `OnboardingScreen.kt` & `ProfileScreen.kt`; `KinetiqHeroCard` radial glow blobs; floating `shadowElevation = 10.dp` nav capsule; broken single-TTF font weights in `Type.kt`. | Strict Dual-Polarity (**Obsidian Dark** + **Warm Paper Light** + `SYSTEM`) with single **Signal Orange** (`#FF4D00` / `#D63B00`) accent, `0.dp` shadows, `1.dp` hairline borders, docked `KinetiqBottomNavBar`, and static 400/500/600/700 font weights with mandatory `tnum`. |
| **Home Glanceability** | `HomeScreen.kt` (1,126 lines) packs 7 vertical sections; `"Start Workout"` sits mid-screen; `QuickWaterChip` hardcodes `"+250ml"`/`"+500ml"` even in Imperial (`oz`); `calculateStreakDays` (`FitnessViewModel.kt:873-891`) breaks streaks on planned rest days. | Sub-3-second atomic Home: Today's Cadence + Compassionate Streak, compact Trio Rings, Today's Workout/Recovery Card with lower-40% thumb CTA, and unit-aware quick actions (`+8 oz` / `+16 oz` in Imperial, `+250 ml` / `+500 ml` in Metric). |
| **Active Workout Ergonomics** | `LiveWorkoutScreen.kt` (1,736 lines) puts `"Finish"` (`live_finish_btn`) at top-right; `LiveSetRow` uses `44.dp` inputs, `34.dp` set badge, `32.dp` delete button, header icons `44.dp`; `Finish` dialog displays hardcoded `00:00` (`KinetiqApp.kt:487` passes `elapsedSeconds = 0L`). | **Crown Jewel Logger:** Top bar holds only non-destructive minimize/elapsed/menu; `GymSetRow` is `>=56.dp` tall with `>=48.dp` targets; `NumericQuickBar` (`-2.5/+2.5/Copy Last/RPE/Next`), `RestTimerBar` (`-15s/+15s/Pause/Skip`), and `Finish` live in the lower 40% thumb zone; accurate live elapsed time everywhere. |
| **Previous Performance (`LAST`)** | `previousPerformanceMap` (`FitnessViewModel.kt:271-304`) stores only 1 best-set string per exercise (`"80 kg × 8"`), not per-set-index; `"Fill Prev"` overwrites every uncompleted set with that single peak value. | True per-set-index `(exerciseId, setNumber)` `LAST` column inline inside every `GymSetRow`, smart pre-fill matching set 1/2/3 individually, and subtle Target Cue (`"Hit 9 reps or 82.5 kg"`). |
| **Timed & Cardio Exercises** | `WorkoutSetEntity` only tracks `actualReps`; `SeedData.kt` encodes 7 `(Seconds)` exercises (`Forearm Plank (Seconds)`, `Wall Sit (Seconds)`, etc.) and 5 `(min)` cardio lifts as reps—rendering `"60 reps"` in logs and PRs (`LiveWorkoutScreen.kt:976`, `ProgressScreen.kt:657`). | First-class `TrackingMode` (`WEIGHT_REPS`, `BODYWEIGHT_REPS`, `DURATION_SECONDS`, `DISTANCE_TIME`) on `ExerciseEntity` + `durationSeconds: Int?` on `WorkoutSetEntity`; `GymSetRow` dynamically renders `MM:SS` / `SEC` or `REPS` and PRs track `Best Hold` / `Best Pace`. |
| **Rest Timer & Screen Awake** | `RestTimerState` lives in ViewModel RAM (`delay(1000L)` loop); OS process kill or reboot wipes timer; `MainActivity.kt` never enables `FLAG_KEEP_SCREEN_ON`. | Persisted `restTimerEndEpochMs` + state in `UserPreferencesDataStore` driven by `RestTimerEngine`; survives kill/reboot; optional scheduled completion chime/notification + `FLAG_KEEP_SCREEN_ON` toggle during active workouts. |
| **Exercise Picker** | Search bar and muscle/equipment filters sit at the very top of `ExercisePickerSheet.kt` (929 lines). | Sticky `"Add X Exercises"` CTA, search trigger, and quick-filter bar reachable in lower 40%; `Frequent`/`Recent` pinned at top; `>=48.dp` filter chips. |
| **Nutrition Quick-Log** | `NutritionScreen.kt` (1,098 lines) hardcodes `OverTargetAmberRed = Color(0xFFFF4D00)` and `ml` water buttons; meal delete icons (`40.dp`), food favorite icons (`40.dp`), `Done` button (`40.dp`), serving pills (`40.dp`), and diet day circles (`42.dp`) violate `48.dp` target minimum. | Lower-40% quick-log dock (`+ Food`, `Quick kcal`, `Saved Meal`, unit-aware water); all interactive targets `>=48.dp`; `OverTarget` uses semantic token; 1–2 tap logging from Daily Log or Home. |
| **Onboarding** | 4 steps (`OnboardingScreen.kt`, 1,771 lines) with redundant theme showcase; `daysPerWeek` limited to `3, 4, 5` (`line 1009`). | `<=3` crisp steps (1: Identity, Units & Polarity; 2: Goal, Equipment, `2–6` Days & Body Stats with live BMR/TDEE; 3: Generated Split Preview), skippable in 1 tap. |
| **Backup & Data Safety** | `BackupManager.importFromJson` (`lines 319-327`) wipes all 9 tables *before* validating JSON arrays without `db.withTransaction`; `photoPath = null` drops all progress photo links; no CSV export; `PRIVACY_POLICY.md:82,84` has placeholder brackets. | Atomic `db.withTransaction` import with pre-validation keeping DB intact on corrupt files; CSV export (`workouts.csv`, `nutrition.csv`); `PhotoVaultManager` orphan safety; complete Play Data Safety & Policy parity. |

---

## 2. Zero-Friction Core Loops & Hard Tap-Count SLAs

Every high-frequency gym-floor and daily action MUST obey a strict maximum tap budget measured from the destination root screen:

| Core Loop | Max Tap SLA | Exact Flow & UX Mechanism |
| :--- | :--- | :--- |
| **Start Today's Workout** | **1 tap** (from Home) | Tap `KinetiqPrimaryButton("Start <Routine>")` in Home lower-40% thumb zone -> opens `LiveWorkoutScreen` immediately with smart per-set pre-fill from prior session. |
| **Log a Set Matching Prior Session** | **1 tap** (on active exercise) | `GymSetRow` pre-fills `weightKg` and `actualReps` (or `durationSeconds`) from `(exerciseId, setNumber)` of last completed session. User taps the `56.dp` completion checkmark -> `SetComplete` haptic + auto-starts Rest Timer. |
| **Adjust Weight/Reps + Log** | **<= 2 taps** (no soft-keyboard typing required for incremental changes) | Tap weight/reps cell (focuses `GymSetRow` and reveals `NumericQuickBar` in lower thumb zone) -> tap `-2.5 / +2.5` (or `-5/+5` lb, `-1/+1` rep, `Copy Last`) -> tap checkmark (or `Next Set` advance). |
| **Auto-Trigger & Adjust Rest Timer** | **0 taps** to start; **1 tap** to adjust | Checking off any non-final working/drop/failure set starts `RestTimerBar` automatically using exercise `restSeconds`. 1 tap on `-15s`, `+15s`, `Pause`, or `Skip` (`>=48.dp` targets). |
| **Quick-Log Food / Saved Meal / Water** | **1 tap** (Water / Frequent Saved Meal); **<= 2 taps** (Food search) | 1 tap on unit-aware water chip (`+250 ml` / `+8 oz`) or pinned `Saved & Frequent Meals` card; 2 taps via Nutrition lower-40% `Quick Log` dock -> `+` button on frequent/recent food. |
| **Add Exercises Mid-Workout** | **<= 3 taps** (multi-select) | Tap `+ Add Exercises` -> tap multiple exercise rows (`Frequent`/`Recent` on top) -> tap sticky `"Add X Exercises"` pill in lower thumb zone. |

### 2.1 Essential Missing Gym-Floor Capabilities (Zero-Bloat Integration)
1. **First-Class `TrackingMode` (Timed & Distance Sets):**
   - `ExerciseEntity.trackingMode` (`WEIGHT_REPS`, `BODYWEIGHT_REPS`, `DURATION_SECONDS`, `DISTANCE_TIME`) and `WorkoutSetEntity.durationSeconds: Int?`.
   - When `DURATION_SECONDS` is active (e.g., `Forearm Plank`, `Wall Sit`, `Hollow Body Hold`, `Dead Hang`, `Assault Air Bike Sprints`, `Jump Rope`), `GymSetRow` replaces `"REPS"` with `"TIME"` (`MM:SS` formatted via `tnum`) and displays an inline compact **Hold Stopwatch** (`Play/Stop` inside `NumericQuickBar`) or `+/- 10s` steppers—ending the `"60 reps"` workaround.
   - When `DISTANCE_TIME` is active (e.g., `Zone 2 Treadmill Run`, `Rowing Ergometer`), `GymSetRow` tracks minutes/seconds or distance cleanly without fake `"reps"` math.
2. **Superset Grouping (`supersetGroupId`):**
   - Accessible via exercise overflow menu (`"Pair as Superset"` -> select adjacent exercise, or `"Unlink Superset"`) in both `RoutineEditorSheet` and `LiveWorkoutScreen`.
   - Visual treatment: paired exercises share a clean `2.dp` vertical **Signal Orange** accent rail along their left edge with `A1` / `A2` micro tags (`LabelMicro`).
   - Smart flow: completing a set in `A1` scrolls/focuses `A2` without interrupting with a rest timer; completing the paired set in `A2` automatically triggers the rest timer.
3. **Mid-Workout Exercise Swap (`Swap Exercise`):**
   - Tapping `"Replace / Swap"` in the exercise card menu opens `ExercisePickerSheet` in single-select mode, pre-filtering to the same `MuscleGroup` with a 1-tap toggle to clear filter. Preserves set slot count when compatible and populates `LAST` from the replacement exercise's history.
4. **Optional Minimal RPE / RIR Tag:**
   - **Zero clutter by default:** `GymSetRow` never renders an extra column or dropdown on the resting grid.
   - When a set row is active/focused (or user taps the set badge -> `"Log RPE / RIR"`), `NumericQuickBar` offers an unobtrusive horizontal pill strip (`@7`, `@8`, `@8.5`, `@9`, `@9.5`, `@10` or `RIR 3..0` per user preference). Saved to `WorkoutSetEntity.rpe: Float?`, rendered as a compact `6.dp` muted tag beside the reps cell only when set.
5. **Session Notes & `"Update Routine Template?"` Prompt on Finish:**
   - Collapsible 1-line `"Add session note..."` inside the Finish confirmation sheet (with accurate live session elapsed duration—fixing the `00:00` bug in `KinetiqApp.kt:487`!).
   - `FinishWorkoutUseCase` compares finished `SessionExerciseEntity`/`WorkoutSetEntity` structure against the source `RoutineExerciseEntity` rows. **Only if exercises were added, removed, reordered, swapped, or working set counts/loads changed**, the Finish confirmation sheet offers a single non-blocking toggle/action: `"Update '<Routine Name>' template with today's changes?"` (`Update Routine` / `Keep Log Only`).

---

## 3. Progressive Overload & Actionable Feedback

### 3.1 Inline `LAST` Column & Smart Pre-Fill
- Every `GymSetRow` renders a 5-column tactical grid: **`SET` | `LAST` | `KG / LB` | `REPS / TIME` | `DONE`**.
- `PreviousSetLookupUseCase` queries the most recent **completed, non-skipped** session containing that `exerciseId` and matches sets **by `setNumber` index** (e.g., Set 1 `LAST` = `80 × 8`, Set 2 `LAST` = `80 × 7`, Set 3 `LAST` = `75 × 8`), excluding `SetType.WARMUP` from working progression targets unless the current set is also `WARMUP`.
- Uncompleted sets in a newly started workout pre-fill their ghost/default values from the exact corresponding `setNumber` of the last session so matching prior performance takes **1 tap** on the checkmark.

### 3.2 Prescriptive Target Cue (MacroFactor-Inspired)
- Directly beneath the exercise title in `LiveWorkoutScreen`, display at most **one restrained Target Cue line** in secondary ink (`BodySecondary` + `tnum`) when prior data exists:
  - Example (double progression): `"Target: 80 kg × 9 (beat last 80 × 8)"` or `"Ready to progress: try 82.5 kg × 8"`.
  - Rule engine (`PreviousSetLookupUseCase` / `ProgressionCueEngine`): if all working sets in last session met or exceeded `targetReps` (and average RPE `< 9.0` if recorded), suggest `+2.5 kg` / `+5 lb`; otherwise suggest `+1 rep` on the first working set. Never nag or flash if the user lifts differently.

### 3.3 Real-Time Multi-Category PR Detection (`PrCalculator`)
- Evaluates every completed **non-warmup** set (`SetType != WARMUP`) in real time against historical `ExerciseRecord` baselines:
  1. **Weight PR:** Highest completed weight for `actualReps >= 1` (`WEIGHT_REPS`).
  2. **Rep PR:** Most reps completed at `>= weightKg` (or bodyweight max reps).
  3. **Estimated 1RM PR:** Highest Epley `weightKg * (1 + reps / 30.0)` (`WEIGHT_REPS`).
  4. **Hold / Distance PR:** Longest `durationSeconds` (`DURATION_SECONDS`) or highest distance/pace (`DISTANCE_TIME`).
  5. **Session Volume PR:** Evaluated at session finish when total working volume for an exercise or routine sets an all-time high.
- **Feedback:** Immediately displays a crisp **Milestone Gold** (`KinetiqTheme.colors.milestone` — `#E5A93C` dark / `#A6700A` light inside `milestoneContainer`) pill (`1RM PR`, `WT PR`, `REP PR`, `HOLD PR`) inside the set row + fires `KinetiqHapticEvent.PrBroken` (`2-pulse` confirmation), without blocking input or popping a modal mid-set.

### 3.4 Actionable Analytics & Compassionate Streak Framing
- **7-Day Hard Sets per Muscle Group (`WeeklyMuscleVolumeUseCase`):**
  - Counts completed **non-warmup** working sets over the rolling last 7 days per major muscle category (`Chest`, `Back`, `Legs`, `Shoulders`, `Arms`, `Core`, `Cardio`).
  - Plots each bar against evidence-based hypertrophy volume landmarks: **`10–20` optimal weekly hard sets** (with subtle `10` min-effective and `20` max-adaptive hairline markers on the track, replacing arbitrary `>= 8` green thresholds in `ProgressScreen.kt:768`).
  - Displays one specific, actionable insight card (e.g., `"Legs at 6/10 sets this week — 4 more working sets hit optimal volume"`).
- **Consecutive Overload Progression Indicator:**
  - Inside Strength Progression (`ProgressScreen` Tab 2), shows a concise **Overload Trend** delta badge (e.g., `"+5.0 kg (+6.4%) e1RM • Last 4 sessions"`) and highlights lifts trending upward vs. plateaued (`0% over 3+ sessions`).
- **Compassionate Streak & Recovery Framing (Gentler Streak-Inspired):**
  - Replace punitive day-by-day streak breakage (`FitnessViewModel.calculateStreakDays`) with **Weekly Cadence Consistency + Rest-Aware Streak**:
    - Scheduled **Rest Days** in `WeeklyScheduleEntity` (plus 1 flexible recovery buffer day per week) **bridge** the active streak instead of resetting it to `0d`.
    - On Rest Days, `HomeScreen` renders `visual_rest_day.webp` framed in a clean `1.dp` hairline card with calm recovery guidance (`"Planned Recovery — Mobility, Hydration & Protein Target"`), keeping `"Start Quick Session"` as a subtle secondary action rather than pressuring the user to break recovery.

---

## 4. Thumb-Zone Ergonomics (Lower 40% Rule)

On modern `6.1"–6.8"` Android devices held one-handed, the natural thumb arc spans the **lower 40% of the viewport**. Kinetiq v3.0 separates every screen into:
- **Upper 60% (Read / Glance Zone):** Status telemetry, headers, history cards, scrollable rows, charts.
- **Lower 40% (Action / Thumb Zone):** Primary CTAs, interactive numeric steppers, active rest timer controls, sticky multi-select commit buttons, search input triggers, and bottom navigation.

**Mandatory Target Audit:** All interactive hit targets MUST be `>= 48.dp × 48.dp`; gym-floor primary CTAs and `GymSetRow` containers MUST be `>= 56.dp` tall. Specifically, v3.0 eliminates every `<48.dp` violation verified in `v2.1.0` (`LiveSetRow` `44.dp` inputs / `34.dp` set badge / `32.dp` delete icon / `44.dp` header buttons / `44.dp` rest pill buttons, `SegmentedPillBar` `40.dp`, `RoutineEditorSheet` `40.dp` row buttons, `NutritionScreen` `40.dp` delete/timeframe pills / `42.dp` day circles, `NutritionDialogs` `40.dp` favorite/Done/qty pills).

### 4.1 Home (`HomeScreen`) Zone Map
```text
+--------------------------------------------------+
| [UPPER 60% — GLANCEABLE TELEMETRY]               |
| TODAY • MON, NOV 30           [5w Cadence] [100%]|
| Good morning, Usman            (Rest-Aware Streak)|
| +----------------------------------------------+ |
| | M  T  W  T  F  S  S  (7-Day Cadence Strip)   | |
| +----------------------------------------------+ |
| +----------------------------------------------+ |
| | [Rings]  Cal 1,420/2,400 • H2O 1.8/2.8L • 3/4| |
| +----------------------------------------------+ |
| +----------------------------------------------+ |
| | TODAY'S SPLIT • Push Day  (~45m • 15 sets)   | |
| | Bench 3×10  • Incline DB 3×10  • OHP 3×10    | |
| +----------------------------------------------+ |
|--------------------------------------------------| <-- ~60% Ergonomic Horizon
| [LOWER 40% — THUMB-ZONE ACTIONS]                 |
| +----------------------------------------------+ |
| | Macro & Hydration Quick-Bar (+250ml / +500ml)| |
| +----------------------------------------------+ |
| +----------------------------------------------+ |
| |   ▶  START PUSH DAY (56.dp Signal Orange)    | |
| +----------------------------------------------+ |
| +----------------------------------------------+ |
| | [Home] [Workouts] [Nutrition] [Progress] [Me]| | <-- Docked KinetiqBottomNavBar
+--------------------------------------------------+
```

### 4.2 Active Workout (`LiveWorkoutScreen`) Zone Map
```text
+--------------------------------------------------+
| [UPPER 60% — NON-DESTRUCTIVE STATUS & SET CARDS] |
| [v] Push Day  24:18 • 6/15 sets    [Plates] [...] |
| ------------------------------------------------ | <-- 3.dp Progress Hairline
| +----------------------------------------------+ |
| | Barbell Bench Press          [Coach] [Menu]  | |
| | Target: 80 kg × 9 (beat last 80 × 8)         | |
| | SET |   LAST   |   KG   |  REPS  |   DONE    | |
| |  1  | 80 × 8   | [ 80 ] | [  8 ] |  [ ✓ ]    | | <-- 56.dp GymSetRow
| |  2  | 80 × 8   | [ 80 ] | [  8 ] |  [   ]    | |
| |  3  | 75 × 8   | [ 75 ] | [  8 ] |  [   ]    | |
| | [+ Add Set (48.dp)]                          | |
| +----------------------------------------------+ |
|--------------------------------------------------| <-- ~60% Ergonomic Horizon
| [LOWER 40% — GYM-FLOOR THUMB DOCK]               |
| +----------------------------------------------+ |
| | NumericQuickBar (when set field focused):    | |
| | [-2.5] [+2.5] [Copy Last] [RPE] [✓ Next Set] | | <-- >=48.dp each
| +----------------------------------------------+ |
| +----------------------------------------------+ |
| | RestTimerBar (persisted, >=48.dp controls):  | |
| | (o) 01:12  Bench   [-15s] [+15s] [||] [Skip] | |
| +----------------------------------------------+ |
| | [+ Add Exercises (48.dp)] [Finish Workout 56dp]|
+--------------------------------------------------+
```
*Note:* Moving `"Finish"` (`56.dp`) and `"+ Add Exercises"` (`48.dp`) into the sticky/docked lower-40% action bar eliminates top-right reaching and accidental single-tap top-edge exits.

### 4.3 Exercise Picker (`ExercisePickerSheet`) Zone Map
```text
+--------------------------------------------------+
| [UPPER 60% — SCROLLABLE FILTERED RESULTS]        |
| Add Exercises                         [+Custom][X]|
| +----------------------------------------------+ |
| | [✓] [Thumb] Barbell Bench Press   [Frequent] | | <-- >=64.dp row
| |             Chest • Barbell • 3×10    [ + ]  | | <-- 48.dp 1-tap add
| +----------------------------------------------+ |
| | [ ] [Thumb] Incline Dumbbell Press [Recent]  | |
| |             Chest • Dumbbell • 3×10   [ + ]  | |
| +----------------------------------------------+ |
|--------------------------------------------------| <-- ~60% Ergonomic Horizon
| [LOWER 40% — THUMB-ZONE SEARCH, FILTERS & COMMIT]|
| [All] [Chest] [Back] [Legs] [Shoulders] [Arms]   | <-- >=48.dp filter chips
| +------------------------------------+ +-------+ |
| | [Search] Search 110 exercises...   | | Gear  | | <-- 48.dp search & equip toggle
| +------------------------------------+ +-------+ |
| +----------------------------------------------+ |
| |     +  ADD 2 EXERCISES (56.dp Primary CTA)   | | <-- Sticky bottom commit pill
| +----------------------------------------------+ |
+--------------------------------------------------+
```

### 4.4 Nutrition Quick-Log (`NutritionScreen` & `AddFoodSheet`) Zone Map
```text
+--------------------------------------------------+
| [UPPER 60% — CALORIE ARC, MACROS & MEAL LOGS]    |
| Nutrition          [< Today 2026-11-30 >] [Tune] |
| +----------------------------------------------+ |
| | 1,050 kcal remaining       (240° Gauge Arc)  | |
| | P [====] 112/160g  C [===] 145/260g  F [==]  | |
| +----------------------------------------------+ |
| | Breakfast (547 kcal)  • Lunch (620 kcal)     | |
| | Dinner (0 kcal)       • Snacks (290 kcal)    | |
| +----------------------------------------------+ |
|--------------------------------------------------| <-- ~60% Ergonomic Horizon
| [LOWER 40% — THUMB-ZONE QUICK LOG DOCK]          |
| Saved Strip: [Oats 547 +] [Chicken Bowl 620 +]   | <-- 1-tap Saved Meal log
| +-------------+ +-------------+ +--------------+ |
| | Quick kcal  | | + Log Food  | | +250/+500 ml | | <-- >=48.dp quick dock
| +-------------+ +-------------+ +--------------+ |
| [Home] [Workouts] [Nutrition] [Progress] [Profile]
+--------------------------------------------------+
```
Inside `AddFoodSheet`, the search bar, category chips, and `"Done"` (`>=48.dp`) live at the bottom of the sheet above the IME/nav bar so thumb search and 1-tap `+` logging never force top-of-sheet stretches.

---

## 5. Offline-First, Sub-Second Launch & Process-Death Durability

### 5.1 Cold Start `< 500ms` Budget
1. **Zero Blocking Startup I/O on Main Thread:** `MainActivity.onCreate` resolves theme polarity immediately (`ThemeMode` from fast `UserPreferencesDataStore` snapshot / Android `SplashScreen` exit condition) so users never see a Dark->Light or Home->Onboarding flicker.
2. **Scoped Reactive Queries (Kill the 17-Flow God ViewModel):** Replace `KinetiqApp.kt:103-124` collecting 17 unbounded `SELECT *` flows with per-feature ViewModels collecting SQL-bounded projections (e.g., Home queries *only* today's nutrition totals, active plan schedule, active session, and 7-day cadence counts; Live Workout queries *only* `sessionId` exercises/sets + `PreviousSetLookup` for those `exerciseId`s).
3. **Lazy Externalized Seeding:** Move `SeedData.kt` (1,305 lines) out of Kotlin code bloat into structured `assets/seed/` JSON or split domain modules seeded asynchronously in a single `db.withTransaction` on first launch without blocking UI composition.

### 5.2 Process-Death & Reboot Durability
1. **Active Workout State:** `WorkoutSessionEntity`, `SessionExerciseEntity`, and `WorkoutSetEntity` are flushed immediately to Room WAL SQLite on every set edit, checkmark toggle, or swap. Elapsed active duration recovers deterministically via `startTimeMillis`, `pausedAtEpochMs`, and `accumulatedPausedSeconds` even if killed mid-workout.
2. **Persisted Rest Timer (`RestTimerEngine` + `DataStore`):**
   - Persist `restTimerEndEpochMs`, `restTimerTotalSec`, `restTimerPausedRemainingSec`, `restTimerIsPaused`, and `restTimerLabel` in `UserPreferencesDataStore`.
   - `RestTimerEngine` derives remaining seconds from `ceil((restTimerEndEpochMs - clockMillis) / 1000.0)` so backgrounding, screen lock, or OS process termination never freezes or loses the countdown.
   - **Background Completion Alert:** When a rest timer is active and the app moves to background, schedule a local lightweight notification/alarm (`RestTimerNotificationHelper` via `NotificationManager` + `AlarmManager`/`WorkManager` fallback) and fire `KinetiqHapticEvent.RestTimerFinished` vibration/chime via a dedicated audio/notification helper (moved out of `FitnessViewModel`!). Request `POST_NOTIFICATIONS` on Android 13+ only contextually when the user enables background rest alerts; degrade gracefully to in-app haptic/chime if denied. Preserve zero `INTERNET` permission.

### 5.3 `FLAG_KEEP_SCREEN_ON` Preference
- Add `keepScreenOn: Boolean = true` to `UserPreferencesDataStore`.
- When `LiveWorkoutScreen` is visible and `keepScreenOn == true`, apply `window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)` via `DisposableEffect`, clearing the flag immediately on minimize, finish, or cancel so battery drain never leaks outside active workouts. Expose quick toggle in Live Workout overflow menu and Settings.

---

## 6. Non-Intrusive Monetization Policy (Zero Flow Interruption)

### 6.1 Current App Baseline
- Verified in `app/build.gradle.kts`, `AndroidManifest.xml`, and `PRIVACY_POLICY.md`: Kinetiq `v2.1.0` is **100% offline, 100% free, zero ads, zero IAP, zero analytics/crash SDKs, and zero `INTERNET` permission**.

### 6.2 Binding Rules for Any Future Ethical Monetization ("Kinetiq Pro")
If a future v3.x release introduces an optional one-time **Pro Pack** (or supporter unlock), engineering and product MUST enforce these non-negotiable boundaries:
1. **Sacred Zero-Interruption Zones:** NEVER display interstitials, banner ads, promo popups, rating nags, or paywall gates during:
   - Onboarding
   - Active Workouts (`LiveWorkoutScreen`)
   - Rest Timer countdowns
   - Food / Hydration Quick-Logs
   - Backup Export / Restore
2. **Core Forever Free & Offline:** 100% of workout logging, routine creation, 110+ exercise library, barbell plate calculator, coaching guides, macro/hydration tracking, PR detection, and full JSON/CSV data export MUST remain free, offline, and unthrottled forever.
3. **Clean Pro Feature Isolation:** Any future Pro value MUST live strictly in additive power-user capabilities (e.g., multi-week periodization mesocycle planner, unlimited saved custom meal-prep blocks, encrypted local/LAN multi-device file transfer) gated behind a clean `EntitlementProvider` interface inside `Profile/Settings` or dedicated Pro cards—never breaking existing free flows.
4. **Strict GDPR & Google Play Data Safety Parity:** Zero third-party ad networks, zero behavioral tracking SDKs, zero silent telemetry. Before any Play Store release or billing addition, `PRIVACY_POLICY.md` (currently containing `[Developer or Studio Name]` and `[https://your-username...]` placeholders at lines 82 & 84) MUST be finalized and published at a live HTTPS URL matching Play Console Data Safety disclosures 1:1.

---

## 7. Complete State Coverage Matrix

### 7.1 Streamlined Onboarding (`<= 3` Steps, Skippable)
- **Step 1 — Identity, Units & Polarity (`<= 2` inputs + 2 toggles):** Optional Athlete Alias (`"Athlete"` fallback), Preferred Units (`Metric` / `Imperial`), Theme Polarity (`Obsidian Dark` / `Warm Paper Light` / `System`), and `"100% Offline • Zero Cloud"` Privacy Policy link.
- **Step 2 — Goal, Training Setup & Body Metrics:** Primary Goal (`Build Muscle`, `Lose Fat`, `Body Recomp`, `Maintain`), Experience (`Beginner`, `Intermediate`, `Advanced`), Equipment Access (`Full Gym`, `Home Dumbbells`, `Bodyweight`), Weekly Frequency (`2–6 days/wk`), plus Sex, Age, Height, Weight, Activity Level with live Mifflin-St Jeor Calorie/Macro/Water preview.
- **Step 3 — Launch Program Preview:** Recommended split highlighted (`Best Match`), interactive weekday/routine summary, 1-tap switcher across templates, and `"Launch My Plan"` CTA.
- **Skip Behavior:** Tapping `"Skip"` at any step sets `hasCompletedOnboarding = true` in `DataStore`, retains default/selected theme and units, ensures default starter plan is active, and lands on Home cleanly in 1 tap.

### 7.2 Intentional Empty States Matrix (Every Screen Offers a 1-Tap Action)

| Surface / Tab | Empty Condition | Empty State Copy & Icon | 1-Tap Primary Action |
| :--- | :--- | :--- | :--- |
| **Home — Rest / Unscheduled Day** | No routine scheduled for today (`selectedRoutine == null`) | `"Recovery Day"` + `visual_rest_day.webp` + compassionate cadence subtitle | `"Quick Session"` (or `"Assign Workout"` if no plan active) |
| **Workouts — Schedule Tab** | 0 training plans (`plans.isEmpty()`) | `"No Training Plans Yet"` — Activate a structured split or build your own | `"Browse Starter Programs"` |
| **Workouts — Routines Tab** | 0 routines in active plan | `"No Routines Yet"` — Create reusable splits for 1-tap gym starts | `"Create Routine"` (secondary `"Browse Programs"`) |
| **Workouts — History Tab** | 0 completed sessions | `"No Completed Sessions Yet"` — Finish your first session to unlock history & PRs | `"Start Quick Workout"` |
| **Exercise Library / Picker** | 0 matches for search/muscle/gear filter | `"No Matching Exercises"` — Clear filters or add a custom movement | `"Reset Filters"` / `"Create Custom Exercise"` |
| **Live Workout (Quick Start)** | 0 exercises in active quick session | `"Ready to Train"` — Add your first lift or superset to begin tracking | `"Add Exercises"` |
| **Nutrition — Daily Log** | 0 meals logged on selected date | `"Nothing Logged Yet Today"` — Tap to log from foods, saved meals, or quick kcal | `"Quick Log Meal"` |
| **Nutrition — Saved Meals / Recipes** | 0 saved recipes | `"No Saved Recipes Yet"` — Bundle staple meals for 1-tap logging | `"Create Recipe"` |
| **Progress — Overview (Weight / Volume)** | 0 weigh-ins or 0 completed sessions | `"Start Your Trendline"` — One weigh-in or session unlocks weekly analytics | `"Log Weigh-in"` / `"Start Workout"` |
| **Progress — Body & Photos** | 0 check-ins or 0 attached photos | `"Private Local Photo Timeline"` — Stored strictly in app-private storage | `"Add Check-in & Photo"` |
| **Progress — Strength PRs** | 0 completed working sets | `"No Personal Records Yet"` — Log working sets to track Weight, Rep & 1RM PRs | `"Start Workout"` |

### 7.3 Loading & Async States
- **Rule:** Never show blocking full-screen loading spinners on cold launch or tab switches.
- **Database / Aggregation Transitions:** Use deterministic `UiState.Loading` -> `UiState.Ready` per feature ViewModel so initial Room emissions never briefly flash an Empty State (`"No Workouts Yet"`) before data arrives.
- **Long Operations (JSON/CSV Export & Import, Photo Copy):** Show inline non-blocking progress state inside the invoking Settings/Check-in button (`isBusy = true`, disabled double-tap) + clear snackbar result upon completion.

### 7.4 Error Recovery Matrix

| Failure Scenario | Verified Current Risk | Required v3.0 Recovery Behavior |
| :--- | :--- | :--- |
| **Corrupt / Wrong-App JSON Import** | `BackupManager.importFromJson` clears all 9 tables *before* validating child arrays (`BackupManager.kt:319-327`), risking total data wipe on malformed JSON. | Pre-parse and validate schema version, required fields, and array integrity **in memory first**; wrap all table clears + inserts inside `db.withTransaction { ... }` so any failure rolls back 100% atomically, preserving existing user data + firing `ValidationReject` haptic + clear error message. |
| **Revoked / Deleted Photo File** | `ProgressScreen.kt:366` silently drops entries where `!File(photoPath).exists()`; `BackupManager` resets `photoPath = null` on JSON import. | Keep body measurement row intact; if `photoPath != null` and file is missing on disk, show graceful muted placeholder frame (`"Local photo missing — Tap to re-attach"`) rather than breaking UI or discarding measurements. |
| **Invalid Numeric Input / Locale Comma** | `UnitConverter` uses default locale (`lint-results-debug.txt:1-18`); malformed decimals or out-of-range inputs can produce weird UI display. | Force `Locale.US` formatting for storage/unit strings; sanitize `.` / `,` inputs cleanly; clamp ranges deterministically (`weight 0..600 kg`, `reps 0..999`, `duration 0..86400 s`, `rpe 5.0..10.0`, `calories 0..9999 kcal`). |
| **SAF Export / Import Permission Error** | Stream failure surfaces generic exception message. | Catch `SecurityException`/`IOException`, leave existing DB untouched, and present human-readable action (`"Could not read file — please re-select via file picker"`). |

### 7.5 Data Ownership, Backup & Export
- **Full JSON Snapshot (`schemaVersion = 4`):** Exports and restores profile/preferences, exercises (including `trackingMode`, usage counts, custom notes), plans, routines (including `supersetGroupId`), schedules, sessions, sets (including `setType`, `durationSeconds`, `rpe`), foods, meal logs, saved meals, diet plan days, water logs, and body measurements. Maintains backward compatibility with `v1`, `v2`, and `v3` backup JSONs.
- **Human-Readable CSV Export:**
  - `kinetiq_workouts_YYYYMMDD.csv`: `date_iso, routine_name, exercise_name, muscle_group, tracking_mode, superset_group, set_number, set_type, weight_kg, reps, duration_sec, rpe, volume_kg, session_notes`.
  - `kinetiq_nutrition_YYYYMMDD.csv`: `date_iso, meal_type, food_name, serving_label, quantity, calories_kcal, protein_g, carbs_g, fat_g`.
- **1-Click Data Safety & Privacy Parity:** Profile & Settings displays `"100% On-Device • Zero Cloud • Zero Ads/Trackers"` with direct links to `PrivacyPolicySheet`, JSON/CSV exports, and confirmed destructive reset (`Reset Application Data`, wiping Room + `filesDir/progress_photos` + resetting `UserPreferencesDataStore`).
