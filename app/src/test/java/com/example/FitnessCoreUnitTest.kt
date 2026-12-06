package com.example

import com.example.data.local.BodyProgressDao
import com.example.data.local.ExerciseCoachingGuide
import com.example.data.local.ExerciseDao
import com.example.data.local.ExerciseEntity
import com.example.data.local.KinetiqDatabase
import com.example.data.local.MealLogEntity
import com.example.data.local.NutritionDao
import com.example.data.local.SeedData
import com.example.data.local.SessionExerciseEntity
import com.example.data.local.UserProfileDao
import com.example.data.local.WorkoutPlanDao
import com.example.data.local.WorkoutSessionDao
import com.example.data.local.WorkoutSessionEntity
import com.example.data.local.WorkoutSetEntity
import com.example.data.model.ActivityLevel
import com.example.data.model.Equipment
import com.example.data.model.EquipmentAccess
import com.example.data.model.ExperienceLevel
import com.example.data.model.FitnessGoal
import com.example.data.model.MuscleGroup
import com.example.data.model.ProGymAnalytics
import com.example.data.model.RecoveryBand
import com.example.data.model.SessionStatus
import com.example.data.model.SetType
import com.example.data.model.ThemeMode
import com.example.data.model.UnitConverter
import com.example.data.model.UnitSystem
import com.example.data.repository.FitnessRepository
import com.example.ui.components.calculatePlatesPerSide
import com.example.ui.viewmodel.FitnessViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Proxy
import java.util.Locale
import kotlin.math.roundToInt

class FitnessCoreUnitTest {

    private fun createRepositoryWithStubDb(): FitnessRepository {
        fun <T> stubDao(iface: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            return Proxy.newProxyInstance(
                iface.classLoader,
                arrayOf(iface)
            ) { _, method, _ ->
                if (Flow::class.java.isAssignableFrom(method.returnType)) {
                    emptyFlow<Any?>()
                } else {
                    null
                }
            } as T
        }

        val fakeDb = object : KinetiqDatabase() {
            override fun userProfileDao(): UserProfileDao = stubDao(UserProfileDao::class.java)
            override fun exerciseDao(): ExerciseDao = stubDao(ExerciseDao::class.java)
            override fun workoutPlanDao(): WorkoutPlanDao = stubDao(WorkoutPlanDao::class.java)
            override fun workoutSessionDao(): WorkoutSessionDao = stubDao(WorkoutSessionDao::class.java)
            override fun nutritionDao(): NutritionDao = stubDao(NutritionDao::class.java)
            override fun bodyProgressDao(): BodyProgressDao = stubDao(BodyProgressDao::class.java)
            override fun clearAllTables() {}
            override fun createInvalidationTracker() =
                throw UnsupportedOperationException("Not used in pure unit test")
        }
        return FitnessRepository(fakeDb)
    }

    // --- Streak Calculation Tests ---

    @Test
    fun `streak is zero when no workouts completed`() {
        assertEquals(0, FitnessViewModel.calculateStreakDays(emptySet(), "2026-11-26"))
    }

    @Test
    fun `streak is one when only today has a completed workout`() {
        val dates = setOf("2026-11-26")
        assertEquals(1, FitnessViewModel.calculateStreakDays(dates, "2026-11-26"))
    }

    @Test
    fun `streak counts consecutive days ending today`() {
        val dates = setOf("2026-11-23", "2026-11-24", "2026-11-25", "2026-11-26")
        assertEquals(4, FitnessViewModel.calculateStreakDays(dates, "2026-11-26"))
    }

    @Test
    fun `streak stays active when last workout was yesterday`() {
        val dates = setOf("2026-11-24", "2026-11-25")
        assertEquals(2, FitnessViewModel.calculateStreakDays(dates, "2026-11-26"))
    }

    @Test
    fun `streak breaks on gap day`() {
        val gapWithToday = setOf("2026-11-22", "2026-11-23", "2026-11-26")
        assertEquals(1, FitnessViewModel.calculateStreakDays(gapWithToday, "2026-11-26"))

        val staleStreak = setOf("2026-11-23", "2026-11-24")
        assertEquals(0, FitnessViewModel.calculateStreakDays(staleStreak, "2026-11-26"))
    }

    @Test
    fun `streak returns zero on invalid date string`() {
        assertEquals(0, FitnessViewModel.calculateStreakDays(setOf("2026-11-26"), "not-a-date"))
    }

    // --- Calorie & Macro Target Calculation Tests ---

    @Test
    fun `recommended targets calculate accurately for male across goals`() {
        val repo = createRepositoryWithStubDb()
        // Male, 28y, 178cm, 76kg, MODERATE (1.55)
        // BMR = 760 + 1112.5 - 140 + 5 = 1737.5; TDEE = 2693.125
        val maintain = repo.calculateRecommendedTargets(
            age = 28,
            isMale = true,
            heightCm = 178.0,
            weightKg = 76.0,
            activityLevel = ActivityLevel.MODERATE,
            goal = FitnessGoal.MAINTAIN
        )
        assertEquals(2693, maintain.calories)
        assertEquals(152, maintain.proteinG) // 76 * 2
        assertEquals(((2693 * 0.27) / 9.0).roundToInt(), maintain.fatG) // 81
        val expectedMaintainCarbs = ((2693 - (152 * 4) - (maintain.fatG * 9)) / 4.0).roundToInt()
        assertEquals(expectedMaintainCarbs, maintain.carbsG)

        val loseFat = repo.calculateRecommendedTargets(
            age = 28,
            isMale = true,
            heightCm = 178.0,
            weightKg = 76.0,
            activityLevel = ActivityLevel.MODERATE,
            goal = FitnessGoal.LOSE_FAT
        )
        assertEquals(2293, loseFat.calories)
        assertEquals(152, loseFat.proteinG)
        assertTrue(loseFat.carbsG < maintain.carbsG)

        val buildMuscle = repo.calculateRecommendedTargets(
            age = 28,
            isMale = true,
            heightCm = 178.0,
            weightKg = 76.0,
            activityLevel = ActivityLevel.MODERATE,
            goal = FitnessGoal.BUILD_MUSCLE
        )
        assertEquals(2993, buildMuscle.calories)
        assertTrue(buildMuscle.carbsG > maintain.carbsG)
    }

    @Test
    fun `recommended targets account for female BMR offset`() {
        val repo = createRepositoryWithStubDb()
        val male = repo.calculateRecommendedTargets(30, true, 170.0, 65.0, ActivityLevel.LIGHT, FitnessGoal.MAINTAIN)
        val female = repo.calculateRecommendedTargets(30, false, 170.0, 65.0, ActivityLevel.LIGHT, FitnessGoal.MAINTAIN)
        // Difference in BMR is 166 kcal * 1.375 = 228.25 kcal
        assertEquals(228, male.calories - female.calories)
    }

    @Test
    fun `recommended targets enforce lower and upper clamping bounds`() {
        val repo = createRepositoryWithStubDb()

        val low = repo.calculateRecommendedTargets(
            age = 75,
            isMale = false,
            heightCm = 140.0,
            weightKg = 30.0,
            activityLevel = ActivityLevel.SEDENTARY,
            goal = FitnessGoal.LOSE_FAT
        )
        assertEquals(1300, low.calories)
        assertEquals(70, low.proteinG)
        assertEquals(40, low.fatG)
        assertTrue(low.carbsG >= 30) // remainingCalories coercedAtLeast(120) / 4 = 30

        val high = repo.calculateRecommendedTargets(
            age = 20,
            isMale = true,
            heightCm = 220.0,
            weightKg = 180.0,
            activityLevel = ActivityLevel.ATHLETE,
            goal = FitnessGoal.BUILD_MUSCLE
        )
        assertEquals(5000, high.calories)
        assertEquals(300, high.proteinG)
        assertEquals(150, high.fatG)
    }

    // --- UnitConverter Tests ---

    @Test
    fun `unit converter formats and converts weight accurately`() {
        assertEquals("80 kg", UnitConverter.formatWeight(80.0, UnitSystem.METRIC))
        assertEquals("82.5 kg", UnitConverter.formatWeight(82.5, UnitSystem.METRIC))
        assertEquals("220.5 lb", UnitConverter.formatWeight(100.0, UnitSystem.IMPERIAL))

        val lb = UnitConverter.displayWeightValue(100.0, UnitSystem.IMPERIAL)
        assertEquals(220.462, lb, 0.001)
        assertEquals(100.0, UnitConverter.toKg(lb, UnitSystem.IMPERIAL), 0.001)
        assertEquals(75.0, UnitConverter.toKg(75.0, UnitSystem.METRIC), 0.0001)
    }

    @Test
    fun `unit converter formats and converts length and water accurately`() {
        assertEquals("178.0 cm", UnitConverter.formatLength(178.0, UnitSystem.METRIC))
        assertEquals("39.4 in", UnitConverter.formatLength(100.0, UnitSystem.IMPERIAL))
        assertEquals(100.0, UnitConverter.toCm(100.0 * UnitConverter.CM_TO_IN, UnitSystem.IMPERIAL), 0.001)

        assertEquals("500 ml", UnitConverter.formatWater(500, UnitSystem.METRIC))
        assertEquals("2.50 L", UnitConverter.formatWater(2500, UnitSystem.METRIC))
        assertEquals("16.9 oz", UnitConverter.formatWater(500, UnitSystem.IMPERIAL))
    }

    // --- Exercise Filtering & Sorting Logic Tests ---

    @Test
    fun `exercise filtering handles arms and legs category grouping equipment and query`() {
        val exercises = SeedData.starterExercises()

        val arms = exercises.filter { it.muscleEnum().iconCategory == "arms" }
        assertTrue(arms.any { it.muscleEnum() == MuscleGroup.BICEPS })
        assertTrue(arms.any { it.muscleEnum() == MuscleGroup.TRICEPS })
        assertTrue(arms.any { it.muscleEnum() == MuscleGroup.FOREARMS })
        assertTrue(arms.none { it.muscleEnum() == MuscleGroup.CHEST })

        val legs = exercises.filter { it.muscleEnum().iconCategory == "legs" }
        assertTrue(legs.any { it.muscleEnum() == MuscleGroup.QUADRICEPS })
        assertTrue(legs.any { it.muscleEnum() == MuscleGroup.HAMSTRINGS })
        assertTrue(legs.any { it.muscleEnum() == MuscleGroup.GLUTES })
        assertTrue(legs.any { it.muscleEnum() == MuscleGroup.CALVES })
        assertTrue(legs.none { it.muscleEnum() == MuscleGroup.BACK })

        val barbellChest = exercises.filter {
            it.muscleEnum() == MuscleGroup.CHEST && it.equipmentEnum() == Equipment.BARBELL
        }
        assertTrue(barbellChest.size >= 3)
        assertTrue(barbellChest.all { it.muscleEnum() == MuscleGroup.CHEST && it.equipmentEnum() == Equipment.BARBELL })
        assertTrue(barbellChest.any { it.name == "Barbell Bench Press" })

        val query = "deadlift"
        val searchMatches = exercises.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.muscleEnum().label.contains(query, ignoreCase = true)
        }
        assertTrue(searchMatches.size >= 2)
        assertTrue(searchMatches.all { it.name.contains(query, ignoreCase = true) || it.muscleEnum().label.contains(query, ignoreCase = true) })
        assertTrue(searchMatches.any { it.name == "Romanian Deadlift" })
        assertTrue(searchMatches.any { it.name == "Conventional Barbell Deadlift" })
    }

    @Test
    fun `exercise sorting prioritizes usageCount then lastUsedAtMillis then favorite then name`() {
        val items = listOf(
            ExerciseEntity(id = 1, name = "Z Press", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.BARBELL.name, instructions = "", usageCount = 0, lastUsedAtMillis = 0L, isFavorite = false),
            ExerciseEntity(id = 2, name = "Arnold Press", muscleGroup = MuscleGroup.SHOULDERS.name, equipment = Equipment.DUMBBELL.name, instructions = "", usageCount = 0, lastUsedAtMillis = 0L, isFavorite = true),
            ExerciseEntity(id = 3, name = "Bench Press", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.BARBELL.name, instructions = "", usageCount = 5, lastUsedAtMillis = 1000L, isFavorite = false),
            ExerciseEntity(id = 4, name = "Squat", muscleGroup = MuscleGroup.QUADRICEPS.name, equipment = Equipment.BARBELL.name, instructions = "", usageCount = 5, lastUsedAtMillis = 2000L, isFavorite = false),
            ExerciseEntity(id = 5, name = "Pull-Up", muscleGroup = MuscleGroup.BACK.name, equipment = Equipment.BODYWEIGHT.name, instructions = "", usageCount = 9, lastUsedAtMillis = 500L, isFavorite = false)
        )

        val sorted = items.sortedWith(
            compareByDescending<ExerciseEntity> { it.usageCount }
                .thenByDescending { it.lastUsedAtMillis }
                .thenByDescending { it.isFavorite }
                .thenBy { it.name }
        )

        assertEquals(listOf("Pull-Up", "Squat", "Bench Press", "Arnold Press", "Z Press"), sorted.map { it.name })
    }

    // --- Volume, 1RM Epley & Nutrition Summation Math Tests ---

    @Test
    fun `epley 1rm and session volume calculations match expected formulas`() {
        val sets = listOf(
            WorkoutSetEntity(sessionExerciseId = 1, setNumber = 1, targetReps = 10, actualReps = 10, weightKg = 60.0, isCompleted = true),
            WorkoutSetEntity(sessionExerciseId = 1, setNumber = 2, targetReps = 8, actualReps = 6, weightKg = 80.0, isCompleted = true),
            WorkoutSetEntity(sessionExerciseId = 1, setNumber = 3, targetReps = 8, actualReps = 8, weightKg = 100.0, isCompleted = false) // incomplete excluded
        )

        val completed = sets.filter { it.isCompleted }
        val totalVolume = completed.sumOf { (it.weightKg ?: 0.0) * it.actualReps }
        assertEquals(1080.0, totalVolume, 0.001) // 600 + 480

        val best1Rm = completed.maxOf { s ->
            val wt = s.weightKg ?: 0.0
            if (wt > 0.0) wt * (1.0 + s.actualReps / 30.0) else s.actualReps.toDouble()
        }
        // Set 1: 60 * (1 + 10/30) = 80.0; Set 2: 80 * (1 + 6/30) = 96.0
        assertEquals(96.0, best1Rm, 0.001)

        // Bodyweight fallback
        val bwSet = WorkoutSetEntity(sessionExerciseId = 2, setNumber = 1, targetReps = 15, actualReps = 18, weightKg = null, isCompleted = true)
        val bwMetric = if ((bwSet.weightKg ?: 0.0) > 0.0) {
            (bwSet.weightKg ?: 0.0) * (1.0 + bwSet.actualReps / 30.0)
        } else {
            bwSet.actualReps.toDouble()
        }
        assertEquals(18.0, bwMetric, 0.001)
    }

    @Test
    fun `calorie and macro summation aggregates daily meal logs accurately`() {
        val logs = listOf(
            MealLogEntity(dateIso = "2026-11-26", foodName = "Oats", servingLabel = "60 g", calories = 233, proteinG = 10.1, carbsG = 39.8, fatG = 4.1),
            MealLogEntity(dateIso = "2026-11-26", foodName = "Chicken", servingLabel = "150 g", calories = 248, proteinG = 46.5, carbsG = 0.0, fatG = 5.4),
            MealLogEntity(dateIso = "2026-11-25", foodName = "Old Log", servingLabel = "1", calories = 500, proteinG = 30.0, carbsG = 50.0, fatG = 10.0)
        )

        val todayLogs = logs.filter { it.dateIso == "2026-11-26" }
        assertEquals(481, todayLogs.sumOf { it.calories })
        assertEquals(56.6, todayLogs.sumOf { it.proteinG }, 0.01)
        assertEquals(39.8, todayLogs.sumOf { it.carbsG }, 0.01)
        assertEquals(9.5, todayLogs.sumOf { it.fatG }, 0.01)
    }

    // --- ThemeMode Compatibility & SeedData 110+ Coverage Tests ---

    @Test
    fun `theme mode fromStored maps legacy DARK curated themes and unknown fallbacks`() {
        assertEquals(ThemeMode.OBSIDIAN_VOLT, ThemeMode.fromStored("DARK"))
        assertEquals(ThemeMode.OBSIDIAN_VOLT, ThemeMode.fromStored("dark"))
        assertEquals(ThemeMode.OBSIDIAN_VOLT, ThemeMode.fromStored("CARBON_EMBER"))
        assertEquals(ThemeMode.OBSIDIAN_VOLT, ThemeMode.fromStored("ARCTIC_MINT"))
        assertEquals(ThemeMode.OBSIDIAN_VOLT, ThemeMode.fromStored("MIDNIGHT_COBALT"))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromStored("LIGHT"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStored("SYSTEM"))
        assertEquals(ThemeMode.OBSIDIAN_VOLT, ThemeMode.fromStored("LEGACY_UNKNOWN"))
        assertEquals(ThemeMode.OBSIDIAN_VOLT, ThemeMode.fromStored(null))
        assertEquals(ThemeMode.OBSIDIAN_VOLT, ThemeMode.fromStored("   "))
    }

    @Test
    fun `starter exercise catalog has 110 plus unique exercises covering all muscles and equipment`() {
        val starter = SeedData.starterExercises()
        assertTrue("Expected at least 110 starter exercises, found ${starter.size}", starter.size >= 110)

        val uniqueNames = starter.map { it.name.trim().lowercase(Locale.US) }.distinct()
        assertEquals("Duplicate starter exercise names found", starter.size, uniqueNames.size)

        val coveredMuscles = starter.map { it.muscleEnum() }.toSet()
        assertEquals(MuscleGroup.entries.toSet(), coveredMuscles)

        val coveredEquipment = starter.map { it.equipmentEnum() }.toSet()
        assertEquals(Equipment.entries.toSet(), coveredEquipment)

        assertTrue(starter.all { it.instructions.isNotBlank() && it.defaultSets >= 1 && it.defaultReps >= 1 })
    }

    // --- Plate Calculator, Program Templates, Coaching Guide & Enum Tests ---

    @Test
    fun `calculatePlatesPerSide computes metric imperial and below-bar loads accurately`() {
        val kgPlates = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)
        assertEquals(
            listOf(25.0 to 1, 15.0 to 1),
            calculatePlatesPerSide(targetWeight = 100.0, barWeight = 20.0, availablePlates = kgPlates)
        )
        assertEquals(
            listOf(20.0 to 1, 2.5 to 1, 1.25 to 1),
            calculatePlatesPerSide(targetWeight = 67.5, barWeight = 20.0, availablePlates = kgPlates)
        )

        val lbPlates = listOf(45.0, 35.0, 25.0, 10.0, 5.0, 2.5)
        assertEquals(
            listOf(45.0 to 2),
            calculatePlatesPerSide(targetWeight = 225.0, barWeight = 45.0, availablePlates = lbPlates)
        )

        assertTrue(calculatePlatesPerSide(20.0, 20.0, kgPlates).isEmpty())
        assertTrue(calculatePlatesPerSide(15.0, 20.0, kgPlates).isEmpty())
    }

    @Test
    fun `program templates and recommendation engine reference valid starter exercises`() {
        val templates = SeedData.programTemplates()
        assertEquals(5, templates.size)
        assertEquals(5, templates.map { it.id }.distinct().size)

        val starterNames = SeedData.starterExercises()
            .map { it.name.trim().lowercase(Locale.US) }
            .toSet()

        templates.forEach { template ->
            assertTrue(template.routines.isNotEmpty())
            template.routines.forEach { routine ->
                assertTrue(routine.exercises.isNotEmpty())
                routine.exercises.forEach { (exerciseName, _, _) ->
                    assertTrue(
                        "Template '${template.id}' references missing exercise '$exerciseName'",
                        starterNames.contains(exerciseName.trim().lowercase(Locale.US))
                    )
                }
            }
        }

        assertEquals(
            "bodyweight_3d",
            SeedData.recommendTemplateId(FitnessGoal.MAINTAIN, ExperienceLevel.INTERMEDIATE, EquipmentAccess.BODYWEIGHT_ONLY, 5)
        )
        assertEquals(
            "dumbbell_home_4d",
            SeedData.recommendTemplateId(FitnessGoal.LOSE_FAT, ExperienceLevel.BEGINNER, EquipmentAccess.DUMBBELLS_HOME, 4)
        )
        assertEquals(
            "ppl_upper_5d",
            SeedData.recommendTemplateId(FitnessGoal.BUILD_MUSCLE, ExperienceLevel.INTERMEDIATE, EquipmentAccess.FULL_GYM, 5)
        )
        assertEquals(
            "upper_lower_4d",
            SeedData.recommendTemplateId(FitnessGoal.RECOMP, ExperienceLevel.INTERMEDIATE, EquipmentAccess.FULL_GYM, 4)
        )
        assertEquals(
            "full_body_3d",
            SeedData.recommendTemplateId(FitnessGoal.MAINTAIN, ExperienceLevel.BEGINNER, EquipmentAccess.FULL_GYM, 3)
        )
    }

    @Test
    fun `exercise coaching guide returns structured cues for key categories and fallback`() {
        val samples = listOf(
            ExerciseEntity(name = "Barbell Bench Press", muscleGroup = MuscleGroup.CHEST.name, equipment = Equipment.BARBELL.name, instructions = "Press smoothly."),
            ExerciseEntity(name = "Barbell Back Squat", muscleGroup = MuscleGroup.QUADRICEPS.name, equipment = Equipment.BARBELL.name, instructions = "Squat deep."),
            ExerciseEntity(name = "Romanian Deadlift", muscleGroup = MuscleGroup.HAMSTRINGS.name, equipment = Equipment.BARBELL.name, instructions = "Hinge hips."),
            ExerciseEntity(name = "Zone 2 Treadmill Run (min)", muscleGroup = MuscleGroup.CARDIO.name, equipment = Equipment.CARDIO_MACHINE.name, instructions = "Steady pace.", isBodyweight = true),
            ExerciseEntity(name = "Standing Calf Raises", muscleGroup = MuscleGroup.CALVES.name, equipment = Equipment.MACHINE.name, instructions = "Full ankle extension.")
        )

        samples.forEach { ex ->
            val guide = ExerciseCoachingGuide.forExercise(ex)
            assertTrue(guide.difficulty.isNotBlank())
            assertEquals(3, guide.steps.size)
            assertTrue(guide.steps.all { it.isNotBlank() })
            assertTrue(guide.commonMistake.isNotBlank())
            assertTrue(guide.breathingCue.isNotBlank())
        }
    }

    @Test
    fun `setType experienceLevel and equipmentAccess fromStored map values and safe defaults`() {
        assertEquals(SetType.WARMUP, SetType.fromStored("warmup"))
        assertEquals(SetType.DROP, SetType.fromStored("DROP"))
        assertEquals(SetType.FAILURE, SetType.fromStored("FAILURE"))
        assertEquals(SetType.WORKING, SetType.fromStored("UNKNOWN"))
        assertEquals(SetType.WORKING, SetType.fromStored(null))

        assertEquals(ExperienceLevel.BEGINNER, ExperienceLevel.fromStored("beginner"))
        assertEquals(ExperienceLevel.ADVANCED, ExperienceLevel.fromStored("ADVANCED"))
        assertEquals(ExperienceLevel.INTERMEDIATE, ExperienceLevel.fromStored("bad_val"))
        assertEquals(ExperienceLevel.INTERMEDIATE, ExperienceLevel.fromStored(null))

        assertEquals(EquipmentAccess.BODYWEIGHT_ONLY, EquipmentAccess.fromStored("bodyweight_only"))
        assertEquals(EquipmentAccess.DUMBBELLS_HOME, EquipmentAccess.fromStored("DUMBBELLS_HOME"))
        assertEquals(EquipmentAccess.FULL_GYM, EquipmentAccess.fromStored("bad_val"))
        assertEquals(EquipmentAccess.FULL_GYM, EquipmentAccess.fromStored(null))
    }

    // --- Pro Gym Tools: RPE/RIR, Progressive Overload, Warm-Ups, Supersets & Muscle Recovery ---

    @Test
    fun `rpe formatting and rir conversions are accurate`() {
        assertEquals("8", ProGymAnalytics.formatRpe(8.0))
        assertEquals("8.5", ProGymAnalytics.formatRpe(8.5))
        assertEquals("10", ProGymAnalytics.formatRpe(12.0))
        assertEquals("6", ProGymAnalytics.formatRpe(4.0))

        assertEquals(2.0, ProGymAnalytics.rirFromRpe(8.0), 0.001)
        assertEquals(1.5, ProGymAnalytics.rirFromRpe(8.5), 0.001)
        assertEquals("2 RIR", ProGymAnalytics.formatRirShort(8.0))
        assertEquals("1.5 RIR", ProGymAnalytics.formatRirShort(8.5))
        assertEquals("0 RIR", ProGymAnalytics.formatRirShort(10.0))
        assertTrue(ProGymAnalytics.rpeEffortCue(8.0).contains("2 reps left"))
    }

    @Test
    fun `computeOverloadHint suggests weight bump at low rpe plus one rep at moderate rpe and hold at max rpe`() {
        val easySets = listOf(
            WorkoutSetEntity(sessionExerciseId = 1, setNumber = 1, targetReps = 8, actualReps = 8, weightKg = 80.0, isCompleted = true, rpe = 7.5),
            WorkoutSetEntity(sessionExerciseId = 1, setNumber = 2, targetReps = 8, actualReps = 8, weightKg = 80.0, isCompleted = true, rpe = 8.0)
        )
        val bumpHint = ProGymAnalytics.computeOverloadHint(easySets, isBodyweight = false, unitSystem = UnitSystem.METRIC)
        assertNotNull(bumpHint)
        assertEquals(82.5, bumpHint!!.suggestedWeightKg!!, 0.01)
        assertEquals(8, bumpHint.suggestedReps)

        val moderateSets = listOf(
            WorkoutSetEntity(sessionExerciseId = 1, setNumber = 1, targetReps = 8, actualReps = 8, weightKg = 80.0, isCompleted = true, rpe = 9.0)
        )
        val repHint = ProGymAnalytics.computeOverloadHint(moderateSets, isBodyweight = false, unitSystem = UnitSystem.METRIC)
        assertNotNull(repHint)
        assertEquals(80.0, repHint!!.suggestedWeightKg!!, 0.01)
        assertEquals(9, repHint.suggestedReps)

        val maxSets = listOf(
            WorkoutSetEntity(sessionExerciseId = 1, setNumber = 1, targetReps = 8, actualReps = 8, weightKg = 80.0, isCompleted = true, rpe = 9.5)
        )
        val holdHint = ProGymAnalytics.computeOverloadHint(maxSets, isBodyweight = false, unitSystem = UnitSystem.METRIC)
        assertNotNull(holdHint)
        assertEquals(80.0, holdHint!!.suggestedWeightKg!!, 0.01)
        assertEquals(8, holdHint.suggestedReps)
        assertTrue(holdHint.chipLabel.startsWith("Hold"))

        val bwSets = listOf(
            WorkoutSetEntity(sessionExerciseId = 2, setNumber = 1, targetReps = 10, actualReps = 10, weightKg = null, isCompleted = true, rpe = 8.0)
        )
        val bwHint = ProGymAnalytics.computeOverloadHint(bwSets, isBodyweight = true, unitSystem = UnitSystem.METRIC)
        assertNotNull(bwHint)
        assertNull(bwHint!!.suggestedWeightKg)
        assertEquals(11, bwHint.suggestedReps)
    }

    @Test
    fun `generateWarmupRamp rounds cleanly for metric and imperial loads`() {
        val heavyKg = ProGymAnalytics.generateWarmupRamp(100.0, UnitSystem.METRIC)
        assertEquals(3, heavyKg.size)
        assertEquals(listOf(50.0, 70.0, 85.0), heavyKg.map { it.weightKg })
        assertEquals(listOf(8, 5, 3), heavyKg.map { it.reps })

        val midKg = ProGymAnalytics.generateWarmupRamp(40.0, UnitSystem.METRIC)
        assertEquals(2, midKg.size)
        assertTrue(midKg.all { it.weightKg < 40.0 })

        val imperial225LbKg = UnitConverter.toKg(225.0, UnitSystem.IMPERIAL)
        val heavyLb = ProGymAnalytics.generateWarmupRamp(imperial225LbKg, UnitSystem.IMPERIAL)
        assertEquals(3, heavyLb.size)
        val displayLbs = heavyLb.map { UnitConverter.displayWeightValue(it.weightKg, UnitSystem.IMPERIAL) }
        assertTrue(displayLbs.all { it % 5.0 < 0.05 || (5.0 - (it % 5.0)) < 0.05 })
        assertTrue(ProGymAnalytics.generateWarmupRamp(0.0, UnitSystem.METRIC).isEmpty())
    }

    @Test
    fun `superset normalization strips orphans assigns sequential letters and finds next round exercise`() {
        val normalized = ProGymAnalytics.normalizeSupersetGroups(listOf("X", "X", "SOLO", null, "Z", "Z", "Z"))
        assertEquals(listOf("A", "A", null, null, "B", "B", "B"), normalized)

        val se1 = SessionExerciseEntity(id = 1, sessionId = 10, exerciseId = 1, exerciseName = "Bench", muscleGroup = MuscleGroup.CHEST.name, isBodyweight = false, orderIndex = 0, restSeconds = 90, supersetGroupId = "A")
        val se2 = SessionExerciseEntity(id = 2, sessionId = 10, exerciseId = 2, exerciseName = "Row", muscleGroup = MuscleGroup.BACK.name, isBodyweight = false, orderIndex = 1, restSeconds = 90, supersetGroupId = "A")
        val se3 = SessionExerciseEntity(id = 3, sessionId = 10, exerciseId = 3, exerciseName = "Curl", muscleGroup = MuscleGroup.BICEPS.name, isBodyweight = false, orderIndex = 2, restSeconds = 60, supersetGroupId = null)

        val setsMap = mapOf(
            1L to listOf(WorkoutSetEntity(id = 11, sessionExerciseId = 1, setNumber = 1, targetReps = 10, actualReps = 10, isCompleted = false)),
            2L to listOf(WorkoutSetEntity(id = 21, sessionExerciseId = 2, setNumber = 1, targetReps = 10, actualReps = 10, isCompleted = false)),
            3L to listOf(WorkoutSetEntity(id = 31, sessionExerciseId = 3, setNumber = 1, targetReps = 12, actualReps = 12, isCompleted = false))
        )

        // Completing se1 set 1 should advance directly to se2 without full rest
        val nextAfterSe1 = ProGymAnalytics.nextSupersetExerciseInRound(listOf(se1, se2, se3), 1L, setsMap)
        assertEquals(2L, nextAfterSe1?.id)

        // Completing se2 (last in superset A) should return null so full rest starts
        val nextAfterSe2 = ProGymAnalytics.nextSupersetExerciseInRound(listOf(se1, se2, se3), 2L, setsMap)
        assertNull(nextAfterSe2)
    }

    @Test
    fun `computeMuscleRecoveryMap computes fatigue recovering and fresh bands excluding warmups`() {
        val now = 1_764_200_000_000L
        val sixHoursAgo = now - 6L * 3_600_000L
        val fortyHoursAgo = now - 40L * 3_600_000L
        val fiveDaysAgo = now - 120L * 3_600_000L

        val sessions = listOf(
            WorkoutSessionEntity(id = 1, routineName = "Push", dateIso = "2026-11-26", startTimeMillis = sixHoursAgo, endTimeMillis = sixHoursAgo, status = SessionStatus.COMPLETED.name),
            WorkoutSessionEntity(id = 2, routineName = "Pull", dateIso = "2026-11-24", startTimeMillis = fortyHoursAgo, endTimeMillis = fortyHoursAgo, status = SessionStatus.COMPLETED.name),
            WorkoutSessionEntity(id = 3, routineName = "Legs", dateIso = "2026-11-21", startTimeMillis = fiveDaysAgo, endTimeMillis = fiveDaysAgo, status = SessionStatus.COMPLETED.name)
        )
        val sesEx = listOf(
            SessionExerciseEntity(id = 10, sessionId = 1, exerciseId = 1, exerciseName = "Bench", muscleGroup = MuscleGroup.CHEST.name, isBodyweight = false, orderIndex = 0, restSeconds = 90),
            SessionExerciseEntity(id = 20, sessionId = 2, exerciseId = 2, exerciseName = "Row", muscleGroup = MuscleGroup.BACK.name, isBodyweight = false, orderIndex = 0, restSeconds = 90),
            SessionExerciseEntity(id = 30, sessionId = 3, exerciseId = 3, exerciseName = "Squat", muscleGroup = MuscleGroup.QUADRICEPS.name, isBodyweight = false, orderIndex = 0, restSeconds = 120)
        )
        val sets = listOf(
            // Chest: 1 warmup (excluded) + 4 heavy working sets @ RPE 9.5 -> Fatigued
            WorkoutSetEntity(id = 1, sessionExerciseId = 10, setNumber = 1, targetReps = 8, actualReps = 8, weightKg = 40.0, isCompleted = true, setType = SetType.WARMUP.name),
            WorkoutSetEntity(id = 2, sessionExerciseId = 10, setNumber = 2, targetReps = 8, actualReps = 8, weightKg = 80.0, isCompleted = true, rpe = 9.5),
            WorkoutSetEntity(id = 3, sessionExerciseId = 10, setNumber = 3, targetReps = 8, actualReps = 8, weightKg = 80.0, isCompleted = true, rpe = 9.5),
            WorkoutSetEntity(id = 4, sessionExerciseId = 10, setNumber = 4, targetReps = 8, actualReps = 8, weightKg = 80.0, isCompleted = true, rpe = 9.5),
            WorkoutSetEntity(id = 5, sessionExerciseId = 10, setNumber = 5, targetReps = 8, actualReps = 8, weightKg = 80.0, isCompleted = true, rpe = 9.5),
            // Back: 40h ago -> Recovering
            WorkoutSetEntity(id = 6, sessionExerciseId = 20, setNumber = 1, targetReps = 10, actualReps = 10, weightKg = 70.0, isCompleted = true, rpe = 8.0),
            WorkoutSetEntity(id = 7, sessionExerciseId = 20, setNumber = 2, targetReps = 10, actualReps = 10, weightKg = 70.0, isCompleted = true, rpe = 8.0),
            // Quads: 120h ago -> Fresh (100%)
            WorkoutSetEntity(id = 8, sessionExerciseId = 30, setNumber = 1, targetReps = 5, actualReps = 5, weightKg = 100.0, isCompleted = true, rpe = 8.0)
        )

        val map = ProGymAnalytics.computeMuscleRecoveryMap(
            completedSessions = sessions,
            sessionExercises = sesEx,
            allSets = sets,
            nowMillis = now,
            weekStartIso = "2026-11-20"
        )

        val chest = map[MuscleGroup.CHEST]!!
        assertEquals(4, chest.weeklyWorkingSets)
        assertEquals(RecoveryBand.FATIGUED, chest.band)
        assertEquals(9.5, chest.averageRpe!!, 0.01)

        val back = map[MuscleGroup.BACK]!!
        assertEquals(2, back.weeklyWorkingSets)
        assertEquals(RecoveryBand.RECOVERING, back.band)

        val quads = map[MuscleGroup.QUADRICEPS]!!
        assertEquals(1, quads.weeklyWorkingSets)
        assertEquals(100, quads.recoveryPercent)
        assertEquals(RecoveryBand.FRESH, quads.band)

        val calves = map[MuscleGroup.CALVES]!!
        assertEquals(0, calves.weeklyWorkingSets)
        assertEquals(100, calves.recoveryPercent)
        assertNull(calves.lastTrainedIso)
    }

    @Test
    fun `unit converter formats dot decimals regardless of default locale`() {
        val previousLocale = Locale.getDefault()
        try {
            Locale.setDefault(Locale.GERMANY)
            assertEquals("82.5 kg", UnitConverter.formatWeight(82.5, UnitSystem.METRIC))
            val imperialWeight = UnitConverter.formatWeight(100.0, UnitSystem.IMPERIAL)
            assertTrue(imperialWeight.endsWith(" lb"))
            assertTrue(imperialWeight.contains('.'))
            assertFalse(imperialWeight.contains(','))

            assertEquals("75.5 cm", UnitConverter.formatLength(75.5, UnitSystem.METRIC))
            val imperialLength = UnitConverter.formatLength(75.5, UnitSystem.IMPERIAL)
            assertTrue(imperialLength.endsWith(" in"))
            assertTrue(imperialLength.contains('.'))
            assertFalse(imperialLength.contains(','))

            assertEquals("2.50 L", UnitConverter.formatWater(2500, UnitSystem.METRIC))
            assertEquals("33.8 oz", UnitConverter.formatWater(1000, UnitSystem.IMPERIAL))
        } finally {
            Locale.setDefault(previousLocale)
        }
    }

    @Test
    fun `nextSupersetExerciseInRound ignores warmup sets when finding next pending partner`() {
        val se1 = SessionExerciseEntity(id = 1, sessionId = 10, exerciseId = 1, exerciseName = "Bench", muscleGroup = MuscleGroup.CHEST.name, isBodyweight = false, orderIndex = 0, restSeconds = 90, supersetGroupId = "A")
        val se2 = SessionExerciseEntity(id = 2, sessionId = 10, exerciseId = 2, exerciseName = "Row", muscleGroup = MuscleGroup.BACK.name, isBodyweight = false, orderIndex = 1, restSeconds = 90, supersetGroupId = "A")
        val se3 = SessionExerciseEntity(id = 3, sessionId = 10, exerciseId = 3, exerciseName = "Fly", muscleGroup = MuscleGroup.CHEST.name, isBodyweight = false, orderIndex = 2, restSeconds = 90, supersetGroupId = "A")
        val ordered = listOf(se1, se2, se3)

        // se2 only has a pending WARMUP left, so completing se1 should skip se2 and go to se3
        val mapSkipWarmup = mapOf(
            1L to listOf(WorkoutSetEntity(id = 11, sessionExerciseId = 1, setNumber = 1, targetReps = 8, actualReps = 8, isCompleted = true, setType = SetType.WORKING.name)),
            2L to listOf(
                WorkoutSetEntity(id = 21, sessionExerciseId = 2, setNumber = 1, targetReps = 10, actualReps = 10, isCompleted = false, setType = SetType.WARMUP.name),
                WorkoutSetEntity(id = 22, sessionExerciseId = 2, setNumber = 2, targetReps = 8, actualReps = 8, isCompleted = true, setType = SetType.WORKING.name)
            ),
            3L to listOf(WorkoutSetEntity(id = 31, sessionExerciseId = 3, setNumber = 1, targetReps = 12, actualReps = 12, isCompleted = false, setType = SetType.WORKING.name))
        )
        assertEquals(3L, ProGymAnalytics.nextSupersetExerciseInRound(ordered, 1L, mapSkipWarmup)?.id)

        // When se3 only has an incomplete WARMUP set left, return null so normal rest applies
        val mapOnlyWarmupAhead = mapOf(
            1L to listOf(WorkoutSetEntity(id = 11, sessionExerciseId = 1, setNumber = 1, targetReps = 8, actualReps = 8, isCompleted = false, setType = SetType.WORKING.name)),
            2L to listOf(WorkoutSetEntity(id = 21, sessionExerciseId = 2, setNumber = 1, targetReps = 10, actualReps = 10, isCompleted = false, setType = SetType.WARMUP.name)),
            3L to listOf(WorkoutSetEntity(id = 31, sessionExerciseId = 3, setNumber = 1, targetReps = 12, actualReps = 12, isCompleted = false, setType = SetType.WARMUP.name))
        )
        assertNull(ProGymAnalytics.nextSupersetExerciseInRound(ordered, 1L, mapOnlyWarmupAhead))
    }
}
