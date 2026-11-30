# Kinetiq Design System Specification

> **Authority:** Binding visual, typographic, ergonomic, and component specification for **Kinetiq** (`com.example.core.designsystem`).  
> **Target Package:** `app/src/main/java/com/example/core/designsystem/` (`theme/`, `component/`, `icon/`)  
> **Aesthetic Direction:** Swiss/Editorial Precision meets Modern Hardware — Braun/Dieter Rams restraint, Teenage Engineering tactile clarity, WHOOP sub-3-second glanceability, and Hevy/Strong gym-floor legibility.  
> **File Size Ceiling:** Every `.kt` file under `core/designsystem/` must remain `<= 250` lines.

---

## 1. Strict Anti-"AI Slop" Guardrails (Explicitly Banned Aesthetics)

All feature screens, components, and resources **MUST NOT** contain any of the following patterns. Each ban maps directly to verified defects audited in the current v2.1.0 codebase (`app/src/main/java/com/example/ui/`).

| Banned Pattern | Verified Current Codebase Violation | Mandatory Replacement |
| :--- | :--- | :--- |
| **Multi-Theme Rainbow Preset Sprawl** | `FitnessEnums.kt:69-84` defines 6 presets (`OBSIDIAN_VOLT`, `CARBON_EMBER`, `ARCTIC_MINT`, `MIDNIGHT_COBALT`, `LIGHT`, `SYSTEM`). `Color.kt:16-78, 133-231` and `Theme.kt:19-137` duplicate 5 palettes. `OnboardingScreen.kt:134-206` (`OnboardingSwatchPalette` / `onboardingSwatchFor`) and `ProfileScreen.kt:122-187` (`ThemeSwatchPreview` / `swatchPreviewFor`) duplicate raw swatch maps inside feature screens. | Retire all 4 dark rainbow presets (`OBSIDIAN_VOLT`, `CARBON_EMBER`, `ARCTIC_MINT`, `MIDNIGHT_COBALT`). Support **strictly 2 polarities + OS follow**: `DARK` (Obsidian Dark), `LIGHT` (Warm Paper Light), and `SYSTEM`. Map legacy stored enum strings (`"OBSIDIAN_VOLT"`, `"CARBON_EMBER"`, `"ARCTIC_MINT"`, `"MIDNIGHT_COBALT"`, `"DARK"`) cleanly to `DARK` in `ThemeMode.fromStored(...)`. |
| **Purple / Blue / Cyan Neon Gradients** | `Color.kt:69` (`MidnightCobaltAccent = #4D8BFF`), `Color.kt:54` (`ArcticMintAccent = #2AF5A8`). | Strictly Signal Orange (`#FF4D00` / `#D63B00`) + subtle monochrome anodized glass (`surfaceTop..surfaceBottom`) and `1.dp` specular light-rim brushes (`White 14% -> 3%` Dark; warm paper hairline Light). |
| **Loud Neon Radial Blobs** | `KinetiqHeroCard` (`CommonComponents.kt:131-178`) paints loud corner halos. | Remove `KinetiqHeroCard`. Use restrained top-radial atmospheric washes (`8%–12%` opacity via cached `kinetiqAmbientWash`) behind Home & Onboarding canvas headers only. |
| **Muddy Card Blurs / Unbounded Shaders** | Uncached or animated per-frame blur shaders washing out text legibility. | Crisp tactile glass surfaces (`#1B1C22 -> #111216` Dark; `#FFFFFF -> #F7F6F2` Light) + frosted translucent bottom chrome (`KinetiqBottomNavBar`, `HomeThumbDock` at `78%–86%` opacity with static API 31+ backing). |
| **Drop Shadows & Floating Pill Chrome** | `KinetiqApp.kt:233-307` floats the bottom bar with `shadowElevation = 10.dp`. | Enforce `0.dp` drop shadows (`shadowElevation = 0.dp`, `tonalElevation = 0.dp`) app-wide. Replace floating capsule nav with a frosted edge-to-edge bar (`KinetiqBottomNavBar`) and GPU-sliding active glass pill. |
| **Emoji Icons in UI** | Any emoji in headings, set tags, empty states, snackbars, or telemetry. | Uniform `1.75.dp` geometric vector icons (`KinetiqIcons`) or tabular text codes (`WU`, `D`, `F`). |
| **Multi-Color Dashboard Noise & Hardcoded Screen Hexes** | `NutritionScreen.kt:98` hardcodes `private val OverTargetAmberRed = Color(0xFFFF4D00)`. `Theme.kt:30,60,67,97,127,150` and `Color.kt:178-179,203-204,228-229` embed literal `Color(0x...)` inside schemes. `LiveWorkoutScreen.kt:1395,1507` and `HomeScreen.kt:372` hardcode `Color.Black` on success icons. `BarbellPlateCalculatorSheet.kt:96-101, 342-408` scatters raw `Color(0x...)` hexes in UI composables. | Zero `Color(0x...)`, `Color.Black`, or `Color.White` inside `feature/*` screens. Every semantic color resolves from `KinetiqTheme.colors`; standard IWF competition plate colors live in `PlatePalette` inside `core/designsystem/theme/`. |
| **Unstyled Material 3 Tonal Pills & Stock Controls** | Unstyled stock `FilterChip` (`ProfileScreen.kt:1071`, `ProgressScreen.kt:578`, `NutritionDialogs.kt:886,1018,1302`), stock `Switch` (`ProfileScreen.kt:1022`), and stock `AlertDialog` defaults (`CommonComponents.kt:553`). | Use `KinetiqChip`, `KinetiqToggle`, `KinetiqSurfaceCard`, and `KinetiqModalSheet` / `KinetiqDialog` bound strictly to `KinetiqColorScheme`. |

---

## 2. Color Token System (Dual-Polarity: Obsidian Dark + Warm Paper Light)

All UI colors live in `KinetiqColorScheme` (`@Immutable data class` exposed via `CompositionLocalProvider(LocalKinetiqColors provides ...)` and accessed as `KinetiqTheme.colors`). Material 3 `ColorScheme` is wired solely for system text-selection handles, ripple contrast, and IME compatibility with `tonalElevation = 0.dp`.

### 2.1 Why Signal Orange Replaces Volt Lime Across Dual Polarities

Electric Volt Lime (`#D4FF00` in v2.0 `colors.xml` / `#C9FF2E` in `ObsidianVoltAccent`) works only on dark backgrounds. On **Warm Paper Light** (`#F6F5F0` canvas / `#FFFFFF` paper card), `#D4FF00` yields a contrast ratio of **`1.06:1`** on `#F6F5F0` and **`1.16:1`** on `#FFFFFF` (`#C9FF2E` yields **`1.07:1`** on `#F4F4F0`) — making progress strokes, chart lines, active tab labels, and outline buttons effectively invisible without wrapping every control in heavy black badges. Even the previous light ember (`AlabasterAccent = #E8431F`) scored **`4.00:1`** against white, failing WCAG 2.1 AA normal text (`4.5:1`).

**Signal Orange** solves both polarities with hardware authority (Braun/Dieter Rams orange indicator dial + Teenage Engineering OP-1 telemetry):
- **Obsidian Dark:** `#FF4D00` achieves **`6.31:1`** on `#000000` OLED canvas and **`5.62:1`** on `#121215` Carbon Surface. Paired with **`#0A0A0B` (`onAccent`)**, primary CTA buttons hit **`5.95:1`** (`#000000` hits `6.31:1`). *(Note: `#FFFFFF` on `#FF4D00` is only **`3.33:1`** and is explicitly forbidden on dark primary buttons, correcting the `3.28:1` white-on-orange defect in legacy `CarbonEmberExtendedColors`.)*
- **Warm Paper Light:** `#D63B00` achieves **`4.68:1`** on `#FFFFFF` Pure Paper cards and **`4.68:1`** with `#FFFFFF` button text (`onAccent`). When small `11sp–13sp` accent text sits directly on `#F6F5F0` canvas or `#FCEEE7` tinted containers, use `onAccentContainer = #B83200` (**`5.51:1`** on `#F6F5F0`, **`5.30:1`** on `#FCEEE7`).

### 2.2 Complete Semantic Token Table (`KinetiqColorScheme`)

| Token Name | Semantic Role | Obsidian Dark (`DARK`) | Warm Paper Light (`LIGHT`) |
| :--- | :--- | :--- | :--- |
| `canvas` | Root screen background | `#000000` (OLED) / `#0A0A0B` (chrome) | `#F6F5F0` (Warm Off-White) |
| `navBar` | Docked bottom nav & top app bar surface | `#0A0A0B` | `#FFFFFF` |
| `surface` | Primary card & sheet surface | `#121215` (Carbon Surface) | `#FFFFFF` (Pure Paper) |
| `surfaceElevated` | Inputs, nested tiles, recessed wells | `#1B1B1F` (Machined Graphite) | `#ECEAE2` (Stone Recessed) |
| `borderHairline` | `1.dp` structural card/divider stroke | `#27272C` | `#DEDCD3` |
| `borderSubtle` | Row separators inside cards | `#1E1E24` | `#E7E5DC` |
| `textPrimary` | Headings, active digits, primary copy | `#F5F5F7` | `#141416` |
| `textSecondary` | Subtitles, metadata, column headers | `#8E8E95` | `#63636A` |
| `textTertiary` | Disabled states, ghost placeholders only | `#55555C` | `#9A9AA2` |
| `accent` | Primary CTA fill, active tab, PR highlight | `#FF4D00` | `#D63B00` |
| `onAccent` | Text/icon directly on solid `accent` fill | `#0A0A0B` | `#FFFFFF` |
| `accentContainer` | Subtle tinted badge / selected chip bg | `#2B1206` | `#FCEEE7` |
| `onAccentContainer` | Small readable text inside `accentContainer` | `#FF4D00` | `#B83200` |
| `success` | Completed set row fill, goal hit, online-free badge | `#28CD56` | `#168A39` |
| `onSuccess` | Checkmark / ink on solid `success` badge | `#000000` | `#FFFFFF` |
| `successContainer` | Completed set row tint, protein badge bg | `#0B2614` | `#E6F5EA` |
| `onSuccessContainer` | Small readable text inside `successContainer` | `#28CD56` | `#116B2C` |
| `milestone` | PR broken badge, e1RM peak indicator | `#E5A93C` | `#A6700A` |
| `milestoneContainer` | PR celebration pill background | `#261D0A` | `#FBF3E0` |
| `onMilestoneContainer` | Small readable text inside `milestoneContainer` | `#E5A93C` | `#8A5B06` |
| `warning` | Drop-set indicator, fat telemetry, caution cues | `#F59E0B` | `#B45309` |
| `warningContainer` | Caution callout background | `#2B1D05` | `#FEF3C7` |
| `destructive` | Delete, cancel session, over-calorie threshold | `#F43F5E` (Crimson Rose, `350°`) | `#BE123C` (Deep Crimson, `345°`) |
| `onDestructive` | Text/icon on solid destructive confirm CTA | `#0A0A0B` | `#FFFFFF` |
| `destructiveContainer` | Destructive confirm / failure-set tag bg | `#2E0D15` | `#FEEBF0` |
| `onDestructiveContainer` | Small readable destructive text inside container | `#FF8095` | `#9F1239` |
| `hydration` | Water intake ring, bars, and quick-add chips | `#7E95AD` (Titanium Steel) | `#475569` (Slate Steel) |
| `hydrationContainer` | Water chip background | `#151E28` | `#E6ECF2` |
| `onHydrationContainer` | Water chip text | `#7E95AD` | `#334155` |
| `surfaceTop` / `surfaceBottom` | Vertical glass card gradient stops | `#1B1C22` → `#111216` | `#FFFFFF` → `#F7F6F2` |
| `specularTop` / `specularBottom` | `1.dp` directional specular light-rim brush | `White 14%` → `White 3%` | `#FFFFFF` → `#D5D2C7` |
| `chromeGlass` / `chromeSpecularTop` | Frosted bottom dock & nav bar fill + top rim | `80% #0D0E12` / `White 14%` | `85% #FAF9F5` / `#DEDCD3` |
| `accentTop` / `accentBottom` | Primary CTA sheen gradient + top inner rim | `#FF5E14` → `#E03E00` | `#E54500` → `#C23200` |
| `ambientAccent` / `ambientSlate` | Top-radial canvas header atmospheric wash | `11% #FF4D00` / `11% #64748B` | `8% #D63B00` / `8% #94A3B8` |

### 2.3 Telemetry, Macro & Destructive Separation Grammar

| Domain Metric | Dark Token | Light Token | Rationale |
| :--- | :--- | :--- | :--- |
| **Calories (Active / Remaining)** | `accent` (`#FF4D00`) | `accent` (`#D63B00`) | Primary energy signal; switches to `destructive` (`#F43F5E` / `#BE123C`) when target exceeded |
| **Protein** | `success` (`#28CD56`) | `success` (`#168A39`) | Positive structural target |
| **Carbohydrates** | `textPrimary` (`#F5F5F7`) | `textPrimary` (`#141416`) | Neutral primary fuel; avoids rainbow bar clutter |
| **Fats** | `warning` (`#F59E0B`) | `warning` (`#B45309`) | Distinct warm telemetry register |
| **Hydration** | `hydration` (`#7E95AD`) | `hydration` (`#475569`) | Cool desaturated titanium steel (never neon cyan `#38BDF8`) |
| **Set Types (`WORKING` / `WU` / `D` / `F`)** | Neutral / `hydration` / `warning` / `destructive` | Same semantic slots | Consistent across `GymSetRow` and `SetTypeBadge` |

**Unmistakable Signal Orange vs. Destructive Separation Rules:**
1. **Hue & Luminance Distance:** Signal Orange (`accent`: `#FF4D00` Dark [`18.1°`] / `#D63B00` Light [`16.5°`]) sits in warm vermilion. Destructive Crimson (`#F43F5E` Dark [`349.7°`] / `#BE123C` Light [`345.3°`]) shifts `28.4°–31.2°` into cool rose/crimson for immediate distinction even in peripheral gym vision.
2. **Surface Grammar (Never Twin Solid Pills):** Positive primary CTAs use solid `accent` fills; resting destructive controls (`Reset Application Data`, `Cancel Workout`, `Delete Routine`) **MUST NOT** render as solid filled pills alongside primary actions—they use **outlined `1.dp` `destructive` border + Trash/Reset icon + explicit destructive verb**. Solid `destructive` fill is reserved exclusively for the final irreversible confirmation button inside `ConfirmActionDialog`.
3. **Ergonomic Isolation:** Destructive delete controls MUST NOT sit adjacent to completion (`DONE`) checkmarks (`GymSetRow` requires swipe-to-delete or long-press contextual menu + `ConfirmActionDialog` rather than an inline `X` beside `DONE`).

### 2.4 Contrast-Ratio Verification Table (WCAG 2.1)

| Foreground / Background Pair | Polarity | Computed Ratio | WCAG Status & Usage Rule |
| :--- | :--- | :---: | :--- |
| `textPrimary` `#F5F5F7` on `canvas` `#000000` | Dark | **19.29:1** | **AAA** — All body, headlines, primary metrics |
| `textPrimary` `#F5F5F7` on `surface` `#121215` | Dark | **17.17:1** | **AAA** — Card titles, set inputs, lists |
| `textSecondary` `#8E8E95` on `surface` `#121215` | Dark | **5.75:1** | **AA** — Subtitles, micro labels, column headers |
| `textSecondary` `#8E8E95` on `surfaceElevated` `#1B1B1F` | Dark | **5.28:1** | **AA** — Elevated controls & chips |
| `textTertiary` `#55555C` on `surface` `#121215` | Dark | **2.53:1** | **Disabled / Decorative Only** — Never for readable labels |
| `accent` `#FF4D00` on `canvas` `#000000` | Dark | **6.31:1** | **AA** — Accent labels, active icons, ring strokes |
| `accent` `#FF4D00` on `surface` `#121215` | Dark | **5.62:1** | **AA** — Text links & telemetry accents on cards |
| `onAccent` `#0A0A0B` on `accent` `#FF4D00` | Dark | **5.95:1** | **AA** — Primary CTA button text (`#FFFFFF` is 3.33:1 — BANNED) |
| `accent` `#FF4D00` on `accentContainer` `#2B1206` | Dark | **5.30:1** | **AA** — Selected filter chips & pills |
| `success` `#28CD56` on `surface` `#121215` | Dark | **8.87:1** | **AAA** — Completion metrics & active goal labels |
| `onSuccess` `#000000` on `success` `#28CD56` | Dark | **9.96:1** | **AAA** — Set checkmark icon & completed badge |
| `milestone` `#E5A93C` on `surface` `#121215` | Dark | **8.97:1** | **AAA** — PR trophy / e1RM tags |
| `warning` `#F59E0B` on `surface` `#121215` | Dark | **8.71:1** | **AAA** — Drop set & fat telemetry |
| `destructive` `#F43F5E` on `surface` `#121215` | Dark | **5.09:1** | **AA** — Crimson error labels (`#FF8095` on `#2E0D15` = **7.41:1**, `#0A0A0B` on `#F43F5E` = **5.39:1** confirm fill) |
| `hydration` `#7E95AD` on `surface` `#121215` | Dark | **6.05:1** | **AA** — Hydration labels & charts |
| `textPrimary` `#141416` on `canvas` `#F6F5F0` | Light | **16.85:1** | **AAA** — Root headings & editorial titles |
| `textPrimary` `#141416` on `surface` `#FFFFFF` | Light | **18.40:1** | **AAA** — Card titles, set digits, primary text |
| `textPrimary` `#141416` on `surfaceElevated` `#ECEAE2` | Light | **15.27:1** | **AAA** — Inputs & stone chips |
| `textSecondary` `#63636A` on `canvas` `#F6F5F0` | Light | **5.46:1** | **AA** — Section subtitles on warm paper |
| `textSecondary` `#63636A` on `surface` `#FFFFFF` | Light | **5.96:1** | **AA** — Metadata, column headers |
| `textSecondary` `#63636A` on `surfaceElevated` `#ECEAE2` | Light | **4.95:1** | **AA** — Secondary text inside stone tiles |
| `textTertiary` `#9A9AA2` on `surface` `#FFFFFF` | Light | **2.79:1** | **Disabled / Decorative Only** — Never for readable labels |
| `accent` `#D63B00` on `surface` `#FFFFFF` | Light | **4.68:1** | **AA** — Accent labels & icons on pure paper cards |
| `onAccent` `#FFFFFF` on `accent` `#D63B00` | Light | **4.68:1** | **AA** — Primary CTA button text |
| `onAccentContainer` `#B83200` on `accentContainer` `#FCEEE7` | Light | **5.30:1** | **AA** — Selected chip/pill text (`5.51:1` on `#F6F5F0`) |
| `success` `#168A39` on `surface` `#FFFFFF` | Light | **4.44:1** | **AA Large/Graphics (`>=3.0:1`)** — Rings, check fills, `18sp+` metrics |
| `onSuccessContainer` `#116B2C` on `successContainer` `#E6F5EA` | Light | **5.88:1** | **AA** — Small body/micro text (`6.64:1` on `#FFFFFF`) |
| `milestone` `#A6700A` on `surface` `#FFFFFF` | Light | **4.25:1** | **AA Large/Graphics (`>=3.0:1`)** — PR icons & badges (`#8A5B06` = **5.31:1** on `#FBF3E0` for small text) |
| `warning` `#B45309` on `surface` `#FFFFFF` | Light | **5.02:1** | **AA** — Warning & fat text (`4.51:1` on `#FEF3C7`; never raw `#F59E0B` on white = `2.15:1`) |
| `destructive` `#BE123C` on `surface` `#FFFFFF` | Light | **6.29:1** | **AA** — Deep Crimson errors (`5.76:1` on `#F6F5F0`, `#9F1239` on `#FEEBF0` = **7.01:1**) |
| `hydration` `#475569` on `surface` `#FFFFFF` | Light | **7.58:1** | **AAA** — Hydration labels (`#334155` on `#E6ECF2` = **8.70:1**) |
| *Legacy Volt Lime `#D4FF00` on `#F6F5F0` / `#FFFFFF`* | *Rejected* | ***1.06:1 / 1.16:1*** | ***FAILS WCAG** — Reason Volt Lime is retired* |

### 2.5 Cold-Start XML & Resource Parity

- Current `app/src/main/res/values/themes.xml` hardcodes `<item name="android:windowBackground">#000000</item>` unconditionally, causing a black flash when launching in Light Mode. Split into:
  - `res/values/themes.xml`: `android:windowBackground = #F6F5F0` (`@color/paper_canvas`)
  - `res/values-night/themes.xml`: `android:windowBackground = #000000` (`@color/obsidian_canvas`)
- Purge unused `volt_lime` and legacy tokens from `res/values/colors.xml` (eliminating `UnusedResources` lint warnings).

---

## 3. Typography & Tabular Numerals (`tnum`)

### 3.1 Athletic Editorial Font Stack (Static Offline TTFs)

All font weights resolve to explicit verified static SFNT `.ttf` assets under `app/src/main/res/font/` (`minSdk = 24`, zero runtime font downloads, zero synthetic weight collapse):
- **UI & Headlines (`KinetiqDisplayFontFamily` / `KinetiqBodyFontFamily`):** `dm_sans_400.ttf`, `dm_sans_500.ttf`, `dm_sans_600.ttf`, `dm_sans_700.ttf` (`DM Sans` v17)
- **Athletic Hero Metrics (`KinetiqAthleticFontFamily`):** `barlow_semi_condensed_600.ttf`, `barlow_semi_condensed_700.ttf` (`Barlow Semi Condensed`)
- **Live Timers & Precision Telemetry (`KinetiqMonoFontFamily`):** `ibm_plex_mono_500.ttf`, `ibm_plex_mono_600.ttf` (`IBM Plex Mono`)

### 3.2 Authoritative Type Scale (`KinetiqTypography`)

**Rule:** `fontFeatureSettings = "tnum"` is **MANDATORY** on all numeric, timer, rep, weight, calorie, macro, date-index, and chart-axis styles (`MetricHero`, `AthleticStat`, `MetricRow`, `TimerDisplay`, `KeypadDigit`, `LabelMicro`, `MetricMicro`).

| Token | Role & Usage | Font Family | Weight | Size | Line Height | Tracking | `fontFeatureSettings` |
| :--- | :--- | :--- | :--- | :---: | :---: | :---: | :--- |
| `DisplayHero` | Onboarding hero titles, workout summary title, empty-state display | `DM Sans` | `Bold` (`700`) | `32.sp` | `36.sp` | `-0.03.em` | `null` |
| `HeadlineSection` | Top screen titles (`Home`, `Workouts`, `Nutrition`, `Progress`, `Settings`) | `DM Sans` | `Bold` (`700`) | `24.sp` | `29.sp` | `-0.03.em` | `null` |
| `TitleCard` | Card headers, routine titles, exercise names in `LiveExerciseCard` | `DM Sans` | `SemiBold` (`600`) | `17.sp` | `22.sp` | `-0.03.em` | `null` |
| `BodyPrimary` | Primary sentences, coaching steps, CTA labels | `DM Sans` | `Normal` (`400`) | `15.sp` | `21.sp` | `-0.015.em` | `null` |
| `BodySecondary` | Descriptions, subtitles, muscle/equipment metadata | `DM Sans` | `Medium` (`500`) | `13.sp` | `18.sp` | `-0.01.em` | `"tnum"` |
| `LabelMicro` | Uppercase section kickers (`TODAY`, `SET`, `REPS`, `PROTEIN`) | `DM Sans` | `SemiBold` (`600`) | `11.sp` | `14.sp` | `0.7.sp` | `"tnum"` |
| `MetricHero` | 7-day volume hero, daily calorie balance, completion KPI tiles | `Barlow Semi Condensed` | `Bold` (`700`) | `34.sp` | `36.sp` | `-0.02.em` | `"tnum"` |
| `AthleticStat` | Compact athletic hero callouts and PR delta badges | `Barlow Semi Condensed` | `SemiBold` (`600`) | `22.sp` | `25.sp` | `-0.015.em` | `"tnum"` |
| `MetricRow` | `GymSetRow` weight/reps input values, `LAST` column, macro totals | `IBM Plex Mono` | `SemiBold` (`600`) | `15.sp` | `20.sp` | `-0.2.sp` | `"tnum"` |
| `TimerDisplay` | Live elapsed workout clock, `RestTimerBar` countdown, `mm:ss` duration sets | `IBM Plex Mono` | `SemiBold` (`600`) | `20.sp` | `24.sp` | `-0.3.sp` | `"tnum"` |
| `KeypadDigit` | Plate calculator total weight, `NumericQuickBar` steppers (`+2.5`, `-2.5`) | `IBM Plex Mono` | `SemiBold` (`600`) | `22.sp` | `26.sp` | `-0.3.sp` | `"tnum"` |

*(Also enforce `tnum` on `MetricMicro` — `12.sp / 16.sp`, `IBM Plex Mono`, `Medium (500)`, `fontFeatureSettings = "tnum"` — for chart axis min/max labels, week strip day numbers, and `3 × 10` target badges.)*

---

## 4. Iconography & Custom Asset Standard

### 4.1 Vector Iconography (`core/designsystem/icon/KinetiqIcons.kt`)

- **Canonical Box:** `24.dp` (`viewportWidth = 24f`, `viewportHeight = 24f`), `4.dp` optical trim inside `24.dp` grid (`16.dp`–`18.dp` live bounds).
- **Uniform Stroke Weight:** `1.75f` (`1.75.dp`), `StrokeCap.Round`, `StrokeJoin.Round`, fill `null`. *(Update current `strokeLineWidth = 1.85f` in `KinetiqIcons.kt:35` to `1.75f` for exact alignment.)*
- **Navigation Consistency:** Retire mixed Material Rounded vs Outlined bottom-nav icons (`KinetiqApp.kt:142-146`). Use `1.75.dp` geometric line icons across all 5 destinations (`Home`, `Workouts`, `Nutrition`, `Progress`, `Profile`), communicating active state via `colors.accent` tint + active indicator weight rather than mismatched icon families.
- **Tinting:** Icons always inherit `LocalContentColor` or explicit semantic tokens (`colors.textSecondary` inactive, `colors.accent` active, `colors.success` completed).

### 4.2 Raster Assets (`drawable-nodpi/*.webp`) & Dual-Polarity Treatment

Verified inspection of `app/src/main/res/drawable-nodpi/` shows:
- **8 Muscle Thumbnails (`192×192`, RGB, opaque dark `#000000`–`#080808` background):** `muscle_chest.webp` (3,368 B), `muscle_back.webp` (2,176 B), `muscle_shoulders.webp` (2,202 B), `muscle_arms.webp` (1,906 B), `muscle_legs.webp` (1,546 B), `muscle_core.webp` (2,392 B), `muscle_cardio.webp` (1,482 B), `muscle_full_body.webp` (3,594 B).
- **2 Scene Illustrations (RGB, opaque `#000000`–`#010101` background):** `visual_rest_day.webp` (`360×270`, 2,284 B), `visual_workout_complete.webp` (`288×288`, 5,088 B).
- **1 Adaptive Foreground Emblem (`432×432`, RGBA transparent):** `kinetiq_icon_fg.webp` (9,240 B).

**Polarity Rules (Solving Harsh Black Stickers on Warm Paper Light Mode):**
1. **`MuscleCategoryThumbnail` (`muscle_*.webp`):** Always mount inside a machined **Dark Emblem Frame** (`#141416` obsidian frame fill, `RoundedCornerShape(10.dp)` for `32.dp`–`40.dp` rows and `12.dp` for `44.dp`–`48.dp` headers, `1.dp` border using `colors.borderHairline` (`#27272C` Dark / `#DEDCD3` Light) or `colors.success` when exercise completed). In Light Mode, the recessed dark bezel with warm stone hairline border reads as an intentional hardware medallion rather than a broken cutout.
2. **Rest Day & Completion Visuals (`visual_rest_day.webp`, `visual_workout_complete.webp`):** Do **NOT** render raw `#000000`-baked RGB WebPs on `#FFFFFF` / `#F6F5F0` Warm Paper cards (`HomeScreen.kt:623`, `LiveWorkoutScreen.kt:1614` currently hardcode `Color.Black`). Either:
   - Replace with polarity-aware `KinetiqIcons` geometric line illustrations inside a `colors.surfaceElevated` (`#ECEAE2` / `#1B1B1F`) framed badge (`1.dp` `borderHairline`), **or**
   - Restrict the dark WebP to Dark Mode (`if (colors.isDark)`) and render a crisp vector emblem card on Light Mode (`EmptyStateView` / `RestDayEmblem` / `CompletionEmblem`).

---

## 5. Tactile Feedback, Micro-Animations & Haptics

### 5.1 Motion Physics (`KinetiqMotion`, `core/designsystem/motion/`)

Zero per-frame heap allocations, zero laggy decorative loops. All interactive feedback mutates GPU `graphicsLayer` properties at 120fps.

| Motion Token / Primitive | Spec | Duration / Physics | Applied Interactions |
| :--- | :--- | :--- | :--- |
| `StateSnap` | `tween(160, easing = FastOutSlowInEasing)` | `160ms` | Set row completion tint, nav icon/label tint, chip/tab selection |
| `PanelTransition` | `tween(220, easing = FastOutSlowInEasing)` | `220ms` | Modal sheet expand/collapse, `RestTimerBar` show/hide |
| `PressSpring` / `kinetiqPressable` | `spring(dampingRatio = 0.65f, stiffness = 500f)` | `0.96f` scale | Cards, primary/secondary buttons, chips, set row badges, nav tabs |
| `NavPillSpring` | `spring(dampingRatio = 0.72f, stiffness = 420f)` | GPU `translationX` | Sliding active translucent glass pill in `KinetiqBottomNavBar` |
| `CounterSpring` | `spring(dampingRatio = 0.78f, stiffness = 480f)` | Vertical slide + fade | `KinetiqAnimatedCounter` (`water`, `calories`, `volume`, `streak`, `timer`) |
| `ScreenSlideSpring` | `spring(dampingRatio = 0.84f, stiffness = 440f)` | Directional horizontal slide | `KinetiqNavHost` tab transitions & `OnboardingScreen` steps 1→3 |
| `EntranceSpring` | `spring(dampingRatio = 0.82f, stiffness = 400f)` | `35ms` stagger | Non-blocking `kinetiqStaggeredEntrance` (`12.dp` GPU `translationY` + `alpha`) |
| `GaugeSpring` | `spring(dampingRatio = 0.85f, stiffness = 350f)` | ~`250ms` settle | `ActivityRing`, `TripleActivityRings`, `MacroProgressBar`, chart draw-in |

### 5.2 Haptic Feedback & Vibration Cue Matrix (`KinetiqHapticEvent`)

Feature screens invoke semantic events via `LocalKinetiqHaptics.current.trigger(KinetiqHapticEvent.*)`, provided in `KinetiqTheme` and backed by `core/common/HapticController.kt`. Never instantiate `Vibrator` or `ToneGenerator` inside a ViewModel.

| Event | Trigger Context | Compose `HapticFeedbackType` | Platform `VibrationEffect` Fallback / Audio |
| :--- | :--- | :--- | :--- |
| `SetComplete` | Checking off a set row (`GymSetRow` Done button), finishing workout, saving log | `HapticFeedbackType.Confirm` (API 30+, fallback `HapticFeedbackType.LongPress`) | `VibrationEffect.createPredefined(EFFECT_HEAVY_CLICK)` (API 29+) or `createOneShot(25L, 180)` |
| `PrBroken` | Live set exceeds prior e1RM / weight / rep PR, or workout finishes with PRs | `HapticFeedbackType.Confirm` + dual tactile pulse | `VibrationEffect.createWaveform(longArrayOf(0, 35, 65, 65), intArrayOf(0, 180, 0, 255), -1)` |
| `RestTimerFinished` | Rest timer hits `00:00` (even when screen locked / backgrounded via `RestTimerService`) | N/A (Service-dispatched) | Triple pulse `createWaveform(longArrayOf(0, 140, 90, 140, 90, 200), intArrayOf(0, 220, 0, 220, 0, 255), -1)` + optional `Notification` chime |
| `StepperIncrement` | `-2.5/+2.5`, `-15s/+15s`, SetType badge cycle, tab/filter chip tap | `HapticFeedbackType.TextHandleMove` (API 27+ clock/segment tick) | `VibrationEffect.createPredefined(EFFECT_TICK)` |
| `ValidationReject` | Empty routine name, invalid target save, out-of-bounds input clamp | `HapticFeedbackType.Reject` (API 30+, fallback `LongPress`) | `VibrationEffect.createWaveform(longArrayOf(0, 25, 45, 25), intArrayOf(0, 160, 0, 160), -1)` |

---

## 6. 4dp/8dp Spatial Grid & Component Specifications

### 6.1 Spacing, Borders & Elevation (`KinetiqSpacing`, `KinetiqShapes`)

- **Spacing Scale (`4.dp` / `8.dp` grid):** `Space4 = 4.dp`, `Space8 = 8.dp`, `Space12 = 12.dp`, `Space16 = 16.dp`, `Space20 = 20.dp`, `Space24 = 24.dp`, `Space32 = 32.dp`.
- **Screen Gutters:** `20.dp` horizontal page margin (`16.dp` inside dense `LiveWorkoutScreen` set tables), `16.dp` vertical card gap, `16.dp` internal card padding (`Space16`).
- **Radius & Elevation:**
  - `RadiusControl = 12.dp` (buttons, inputs, set rows, chips, metric tiles)
  - `RadiusCard = 16.dp` (cards, summary containers — replacing inconsistent `18.dp`/`22.dp`/`28.dp` sprawl)
  - `RadiusSheet = 20.dp` (top corners of modal bottom sheets)
  - **Drop Shadows:** `0.dp` globally (`shadowElevation = 0.dp`, `tonalElevation = 0.dp`).
  - **Borders:** `1.dp` solid hairline stroke (`colors.borderHairline` `#27272C` Dark / `#DEDCD3` Light; `colors.accent` on active focus; `colors.success` on completed sets).

### 6.2 Touch Target Mandate & Current Offender Audit

- **Hard Minimum:** `>= 48.dp × 48.dp` touch bounds on every interactive control.
- **Gym-Floor Mandate:** `>= 56.dp` height on primary workout CTAs (`Start Workout`, `Finish`, `Log Set`, `Launch My Plan`) and `GymSetRow`.
- **Verified Sub-`48.dp` Violations to Remediate:**
  - `LiveWorkoutScreen.kt:1515` — Set delete `IconButton`: **`32.dp`** (16.dp below min).
  - `LiveWorkoutScreen.kt:1403` — Set type badge tap box: **`34.dp`** (14.dp below min).
  - `LiveWorkoutScreen.kt:1540` — `CompactNumberInput` height: **`44.dp`** (4.dp below min).
  - `LiveWorkoutScreen.kt:251, 909, 919, 947, 1095, 1107, 1119, 1695` — Top calc button, Rest timer controls, Exercise card action icons, Copy Summary: **`44.dp`**.
  - `CommonComponents.kt:222` — `SegmentedPillBar` item height: **`40.dp`**.
  - `NutritionScreen.kt:593, 728` — Meal log delete `IconButton`: **`40.dp`**; Diet Planner day circles: **`42.dp`**.
  - `NutritionDialogs.kt:213, 412, 473, 817, 1174` — `Done` button, food favorite icon, serving multiplier pills, filter chips, `Apply` button: **`38.dp`–`44.dp`**.
  - `ProgressScreen.kt:243` — Weekly/Monthly chips: **`40.dp`**.
  - `RoutineEditorSheet.kt:274, 286, 292` — Exercise reorder & delete `IconButton`s: **`40.dp`**.

### 6.3 Core Design System Primitives (`core/designsystem/component/`)

#### 1. `KinetiqSurfaceCard`
- **Purpose:** Canonical container replacing `KinetiqCard` and `KinetiqHeroCard`.
- **Spec:** `RoundedCornerShape(16.dp)`, `shadowElevation = 0.dp`, `tonalElevation = 0.dp`, cached vertical glass fill (`surfaceTop..surfaceBottom` or `elevatedTop..elevatedBottom`), `1.dp` specular light-rim brush (`specularTop..specularBottom` over `borderHairline`), internal padding `16.dp` (`Space16`). When `onClick != null`, wraps with `kinetiqPressable(scaleDown = 0.96f)` and enforces `>= 48.dp` height.

#### 2. `KinetiqPrimaryButton` & `KinetiqSecondaryButton`
- **Primary Spec:** Full-width or flex CTA; height `56.dp` on gym/onboarding CTAs (`48.dp` compact dialog actions); `RoundedCornerShape(12.dp)`; vertical sheen gradient (`accentTop -> accentBottom`) + crisp inner top highlight (`accentHighlightRim`); `BodyPrimary` Bold (`15.sp`); `kinetiqPressable(scaleDown = 0.96f)`. Disabled fill `surfaceElevated -> surface`, text `textTertiary`.
- **Secondary Spec:** Height `>= 48.dp` (`52.dp` standard); `RoundedCornerShape(12.dp)`; elevated glass panel (`elevatedTop..elevatedBottom`) + `1.dp` specular rim (or `colors.accent` when highlighted); text `colors.textPrimary` / `colors.onAccentContainer`.

#### 3. `KinetiqBottomNavBar`
- **Purpose:** Replaces the floating `shadowElevation = 10.dp` `RoundedCornerShape(28.dp)` capsule (`KinetiqApp.kt:239-307`).
- **Spec:** Frosted translucent docked bar (`fillMaxWidth()`, `navigationBarsPadding()`, `0.dp` shadow) using `KinetiqFrostedBackdrop` (`chromeGlass` `78%–86%` opacity, API 31+ static subtle refraction backing, crisp `1.dp` top `chromeSpecularTop` hairline) over which scrollable screens glide visibly.
- **Items (5 destinations):** Equal width (`weight(1f)`), minimum `56.dp` height × `>= 48.dp` width. `20.dp` `1.75.dp`-stroke icon + `11.sp` `LabelMicro` label (`maxLines = 1`). Active item features a GPU-translated translucent glass pill (`chromePill` + `chromePillRim` + `2.dp` Signal Orange top jewel indicator) driven by `NavPillSpring`. *(Tablet `>= 680.dp` uses docked `NavigationRail` with `1.dp` `borderHairline` vertical divider.)*

#### 4. `KinetiqModalSheet`
- **Spec:** `ModalBottomSheet` with `RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)`, `tonalElevation = 0.dp`, container `colors.surface`, custom `36.dp × 4.dp` centered pill handle (`colors.borderHairline`, `20.dp` vertical hit wrapper), sticky header (`TitleCard` / `HeadlineSection` + `48.dp × 48.dp` Close button), `navigationBarsPadding()` + `imePadding()`.

#### 5. `GymSetRow`
- **Purpose:** Replaces `LiveSetRow` (`LiveWorkoutScreen.kt:1303-1526`). Built for one-handed, sweaty-hand gym logging in the lower thumb zone.
- **Columns (Header + Row Alignment):** `SET | LAST | KG/LB | REPS | DONE`
  - **Collapsed / Standard State (`minHeight = 56.dp`, `padding = 8.dp` horizontal, `6.dp` vertical, `Space8` column gap, `RoundedCornerShape(12.dp)`, `1.dp` `borderHairline` or `success` when done):**
    1. **`SET` (`48.dp × 48.dp` touch box around `32.dp` visual badge):** Displays `1, 2, 3` (`WORKING`), `W` (`WARMUP`, `hydrationContainer`), `D` (`DROP`, `warningContainer`), `F` (`FAILURE`, `destructiveContainer`). Tapping cycles `SetType` + `StepperIncrement` haptic (or opens contextual row menu on long-press for `SetType / Delete Set`). Never renders a `32.dp` inline `X` button beside `DONE` (eliminates accidental set deletion with sweaty thumbs!).
    2. **`LAST` (`weight(0.95f)`):** Tabular `MetricMicro` (`12.sp`, `tnum`, `textSecondary`) showing per-set-index prior performance (`80×8` or `—`), tappable (`>= 48.dp` height) to 1-tap copy previous values into the row!
    3. **`KG/LB` / `DURATION` (`weight(1f)`, `height = 48.dp`):** Bordered `surfaceElevated` input box (`1.dp` `borderHairline`, `accent` when focused), `MetricRow` (`16.sp` `tnum`, centered), ghost prior placeholder in `textTertiary`. Adapts cleanly to `TrackingMode` (`BW` pill for bodyweight; `mm:ss` for `DURATION_SECONDS`; `km / time` for `DISTANCE_TIME`).
    4. **`REPS` (`weight(1f)`, `height = 48.dp`):** Identical `48.dp` tactile input box (`MetricRow` `16.sp` `tnum`). Hidden/merged into single `TIME` cell for `DURATION_SECONDS`.
    5. **`DONE` (`56.dp × 48.dp` minimum, `56.dp × 56.dp` inside `56.dp+` row):** Right-hand thumb anchor. Unchecked = `surfaceElevated` + `1.dp` `borderHairline`; Checked = solid `colors.success` (`#28CD56` Dark / `#168A39` Light) + `colors.onSuccess` bold checkmark + `SetComplete` haptic + `PressSpring`.
  - **Completed / PR Expanded State:** Row background tints to `colors.successContainer`, border switches to `1.dp` `colors.success`. If the completed working set breaks prior e1RM/weight/rep PR, renders a crisp `PR` tag (`milestoneContainer` + `milestone` `#E5A93C` / `#8A5B06`, `11.sp` bold) and an optional compact `RPE` tag (`@8.5`, hidden unless recorded). When exercises are paired as a superset (`supersetGroupId != null`), render a `2.dp` vertical `colors.accent` rail along the left card edge with `A1`/`A2` `LabelMicro` badges.

#### 6. `RestTimerBar`
- **Purpose:** Replaces `FloatingRestTimerPill` (`LiveWorkoutScreen.kt:848-940`). Anchored cleanly in the **lower 40% thumb zone** (docked directly above navigation/bottom safe area inside `LiveWorkoutScreen`).
- **Spec:** Full-width bar (`padding(horizontal = 16.dp, vertical = 8.dp)`), `RoundedCornerShape(16.dp)`, `colors.surfaceElevated`, `1.dp` `colors.accent` hairline border, `0.dp` shadow, `minHeight = 64.dp`.
- **Layout:** Left = compact `40.dp` `ActivityRing` (`4.dp` stroke) + `TimerDisplay` (`20.sp` `tnum`, e.g., `01:30`) + exercise label (`BodySecondary`). Right = four `>= 48.dp × 48.dp` thumb controls: `-15s`, `Pause/Play`, `+15s`, and `Skip`. Thin `3.dp` bottom linear countdown bar across card edge.

#### 7. `NumericQuickBar`
- **Purpose:** Contextual gym-floor input accessory bar pinned above the software keyboard (`imePadding()`) whenever a weight, rep, or duration input inside `GymSetRow` holds focus.
- **Spec:** `52.dp` height, `colors.navBar`, `1.dp` top & bottom `borderHairline`. Contains horizontally balanced `48.dp`-tall buttons (`KeypadDigit` / `MetricMicro` `tnum`): `Plate` icon (opens `BarbellPlateCalculatorSheet`), `-2.5` / `+2.5` kg (or `-5` / `+5` lb; `-1/+1` when reps focused; `+/- 10s` + inline `Play/Stop` hold stopwatch for `DURATION_SECONDS`), `Copy Last`, collapsible `@RPE` pill selector (`7..10`), and right-aligned primary `Next` (`accent` pill advancing focus or marking set done).

#### 8. `ActivityRing` & `TripleActivityRings`
- **Spec:** Pure flat `Canvas` arcs (`startAngle = -90f`, `StrokeCap.Round`), track at `color.copy(alpha = 0.16f)`, `8.dp` stroke (`ActivityRing`) or `9.dp` stroke with `4.dp` concentric gap (`TripleActivityRings`), `GaugeSpring` (`0.85f` / `350f`), zero glow or blur. Center content strictly uses `tnum` (`MetricHero` or `MetricRow`).

#### 9. `MacroProgressBar`
- **Spec:** Top row: uppercase `LabelMicro` (`PROTEIN`, `CARBS`, `FAT`) left + `MetricMicro` (`142 / 160g`, `tnum`) right. Bottom bar: `6.dp` height, `CircleShape`, `colors.surfaceElevated` track + solid flat fill (`colors.success`, `colors.textPrimary`, `colors.warning`) animated via `GaugeSpring`.

#### 10. `InlineMetricTile`
- **Spec:** Used in Completion Dialog, Progress Measurements, Profile Goals, and Calorie/Macro tiles. `RoundedCornerShape(12.dp)`, `colors.surfaceElevated`, `1.dp` `colors.borderHairline`, `Space12` padding, `LabelMicro` label (`textSecondary` or semantic tint) above `MetricRow` / `MetricHero` value (`tnum`).

#### 11. `EmptyStateView`
- **Purpose:** Replaces `EmptyStateCard` (`CommonComponents.kt:483-541`).
- **Spec:** `KinetiqSurfaceCard` centered column with `Space20` vertical padding, `52.dp` circular `colors.surfaceElevated` badge + `1.dp` `colors.borderHairline` holding a `24.dp` `KinetiqIcons` stroke icon, `TitleCard` heading, `BodySecondary` 1-line guidance (`TextAlign.Center`), and a mandatory 1-tap `KinetiqPrimaryButton` (`>= 48.dp` height) whenever an actionable next step exists (e.g., `"Create Routine"`, `"Browse Programs"`, `"Log First Meal"`, `"Record Check-in"`).

#### 12. `MuscleCategoryThumbnail`
- **Spec:** `32.dp` (compact Home list) to `44.dp`/`48.dp` (Library/Picker/Detail), `RoundedCornerShape(10.dp)` (`<= 38.dp`) or `12.dp` (`>= 40.dp`), `#141416` Dark Emblem Frame fill, `1.dp` `colors.borderHairline` (switches to `colors.success` when `isCompleted = true`), `ContentScale.Crop` rendering `muscle_*.webp`.

---

## 7. Lower-40% Thumb-Zone Ergonomic Rules

1. **Primary Workout Actions:** `Start Workout`, `Finish` / `+ Add Exercise` quick actions, `RestTimerBar`, and `NumericQuickBar` sit within the bottom 40% of viewport height during active sessions and Home launch.
2. **Set Checkmarks (`DONE`):** Anchored on the trailing (right-hand) edge of `GymSetRow` (`>= 56.dp` height × `56.dp` width) for effortless right-thumb logging while gripping a barbell/dumbbell or holding the phone single-handed.
3. **Bottom Sheets (`ExercisePickerSheet`, `AddFoodBottomSheet`, `BarbellPlateCalculatorSheet`):** Sticky multi-select confirm CTA (`"Add X Exercises"`, `"Apply Weight"`, `"Log Calories"`) pins to the bottom edge above `navigationBarsPadding()` + `imePadding()` at `56.dp` height (`Space16` margin).
4. **Top-Bar Restraint:** Top bars hold passive context (`Elapsed Time`, `Title`, `Minimize`, `Settings/Calculator` `48.dp` icon buttons) — never destructive primary actions or narrow `< 48.dp` buttons.
