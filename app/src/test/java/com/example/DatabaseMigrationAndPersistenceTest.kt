package com.example

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.backup.BackupManager
import com.example.data.local.BodyProgressEntity
import com.example.data.local.ExerciseEntity
import com.example.data.local.KinetiqDatabase
import com.example.data.local.UserProfileEntity
import com.example.data.local.WorkoutSetEntity
import com.example.data.model.Equipment
import com.example.data.model.EquipmentAccess
import com.example.data.model.ExperienceLevel
import com.example.data.model.MealType
import com.example.data.model.MuscleGroup
import com.example.data.model.SessionStatus
import com.example.data.model.SetType
import com.example.data.repository.FitnessRepository
import com.example.data.repository.RoutineExerciseInput
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DatabaseMigrationAndPersistenceTest {

    private lateinit var context: Context
    private lateinit var db: KinetiqDatabase
    private lateinit var repository: FitnessRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, KinetiqDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = FitnessRepository(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `migration 1 to 5 preserves existing data adds onboarding setType rpe superset columns and creates v3 indices`() {
        val dbName = "kinetiq_migration_test.db"
        context.deleteDatabase(dbName)

        // Create a genuine v1 SQLite database using SupportSQLiteOpenHelper
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `user_profile` (
                                `id` INTEGER NOT NULL,
                                `name` TEXT NOT NULL,
                                `age` INTEGER NOT NULL,
                                `isMale` INTEGER NOT NULL,
                                `heightCm` REAL NOT NULL,
                                `currentWeightKg` REAL NOT NULL,
                                `goal` TEXT NOT NULL,
                                `activityLevel` TEXT NOT NULL,
                                `unitSystem` TEXT NOT NULL,
                                `themeMode` TEXT NOT NULL,
                                `restTimerVibrate` INTEGER NOT NULL,
                                `restTimerSound` INTEGER NOT NULL,
                                `workoutRemindersEnabled` INTEGER NOT NULL,
                                `defaultRestSeconds` INTEGER NOT NULL,
                                `dailyCalorieTarget` INTEGER NOT NULL,
                                `proteinTargetG` INTEGER NOT NULL,
                                `carbsTargetG` INTEGER NOT NULL,
                                `fatTargetG` INTEGER NOT NULL,
                                `waterTargetMl` INTEGER NOT NULL,
                                PRIMARY KEY(`id`)
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `exercises` (
                                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `name` TEXT NOT NULL,
                                `muscleGroup` TEXT NOT NULL,
                                `equipment` TEXT NOT NULL,
                                `instructions` TEXT NOT NULL,
                                `defaultSets` INTEGER NOT NULL,
                                `defaultReps` INTEGER NOT NULL,
                                `defaultWeightKg` REAL,
                                `defaultRestSeconds` INTEGER NOT NULL,
                                `isBodyweight` INTEGER NOT NULL,
                                `isFavorite` INTEGER NOT NULL,
                                `isCustom` INTEGER NOT NULL,
                                `notes` TEXT NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `training_plans` (
                                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `name` TEXT NOT NULL,
                                `description` TEXT NOT NULL,
                                `isActive` INTEGER NOT NULL,
                                `createdAtMillis` INTEGER NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `workout_routines` (
                                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `planId` INTEGER NOT NULL,
                                `name` TEXT NOT NULL,
                                `focusTag` TEXT NOT NULL,
                                `notes` TEXT NOT NULL,
                                `createdAtMillis` INTEGER NOT NULL,
                                FOREIGN KEY(`planId`) REFERENCES `training_plans`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                            )
                            """.trimIndent()
                        )
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_workout_routines_planId` ON `workout_routines` (`planId`)")
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `routine_exercises` (
                                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `routineId` INTEGER NOT NULL,
                                `exerciseId` INTEGER NOT NULL,
                                `orderIndex` INTEGER NOT NULL,
                                `targetSets` INTEGER NOT NULL,
                                `targetReps` INTEGER NOT NULL,
                                `targetWeightKg` REAL,
                                `restSeconds` INTEGER NOT NULL,
                                `notes` TEXT NOT NULL,
                                FOREIGN KEY(`routineId`) REFERENCES `workout_routines`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                                FOREIGN KEY(`exerciseId`) REFERENCES `exercises`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                            )
                            """.trimIndent()
                        )
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_routine_exercises_routineId` ON `routine_exercises` (`routineId`)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_routine_exercises_exerciseId` ON `routine_exercises` (`exerciseId`)")
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `weekly_schedule` (
                                `id` TEXT NOT NULL,
                                `planId` INTEGER NOT NULL,
                                `dayOfWeek` INTEGER NOT NULL,
                                `routineId` INTEGER,
                                PRIMARY KEY(`id`),
                                FOREIGN KEY(`planId`) REFERENCES `training_plans`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                                FOREIGN KEY(`routineId`) REFERENCES `workout_routines`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_weekly_schedule_planId` ON `weekly_schedule` (`planId`)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_weekly_schedule_routineId` ON `weekly_schedule` (`routineId`)")
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `workout_sessions` (
                                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `routineId` INTEGER,
                                `routineName` TEXT NOT NULL,
                                `dateIso` TEXT NOT NULL,
                                `startTimeMillis` INTEGER NOT NULL,
                                `endTimeMillis` INTEGER,
                                `durationSeconds` INTEGER NOT NULL,
                                `status` TEXT NOT NULL,
                                `totalSetsCompleted` INTEGER NOT NULL,
                                `totalVolumeKg` REAL NOT NULL,
                                `notes` TEXT NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `session_exercises` (
                                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `sessionId` INTEGER NOT NULL,
                                `exerciseId` INTEGER NOT NULL,
                                `exerciseName` TEXT NOT NULL,
                                `muscleGroup` TEXT NOT NULL,
                                `isBodyweight` INTEGER NOT NULL,
                                `orderIndex` INTEGER NOT NULL,
                                `restSeconds` INTEGER NOT NULL,
                                `isSkipped` INTEGER NOT NULL,
                                `notes` TEXT NOT NULL,
                                FOREIGN KEY(`sessionId`) REFERENCES `workout_sessions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                            )
                            """.trimIndent()
                        )
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_session_exercises_sessionId` ON `session_exercises` (`sessionId`)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_session_exercises_exerciseId` ON `session_exercises` (`exerciseId`)")
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `workout_sets` (
                                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `sessionExerciseId` INTEGER NOT NULL,
                                `setNumber` INTEGER NOT NULL,
                                `targetReps` INTEGER NOT NULL,
                                `actualReps` INTEGER NOT NULL,
                                `weightKg` REAL,
                                `isCompleted` INTEGER NOT NULL,
                                `completedAtMillis` INTEGER,
                                FOREIGN KEY(`sessionExerciseId`) REFERENCES `session_exercises`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                            )
                            """.trimIndent()
                        )
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_workout_sets_sessionExerciseId` ON `workout_sets` (`sessionExerciseId`)")
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `food_items` (
                                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `name` TEXT NOT NULL,
                                `category` TEXT NOT NULL,
                                `servingLabel` TEXT NOT NULL,
                                `calories` INTEGER NOT NULL,
                                `proteinG` REAL NOT NULL,
                                `carbsG` REAL NOT NULL,
                                `fatG` REAL NOT NULL,
                                `isCustom` INTEGER NOT NULL,
                                `isFavorite` INTEGER NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `meal_logs` (
                                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `dateIso` TEXT NOT NULL,
                                `mealType` TEXT NOT NULL,
                                `foodName` TEXT NOT NULL,
                                `servingLabel` TEXT NOT NULL,
                                `quantity` REAL NOT NULL,
                                `calories` INTEGER NOT NULL,
                                `proteinG` REAL NOT NULL,
                                `carbsG` REAL NOT NULL,
                                `fatG` REAL NOT NULL,
                                `loggedAtMillis` INTEGER NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_meal_logs_dateIso` ON `meal_logs` (`dateIso`)")
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `saved_meals` (
                                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `name` TEXT NOT NULL,
                                `mealType` TEXT NOT NULL,
                                `description` TEXT NOT NULL,
                                `totalCalories` INTEGER NOT NULL,
                                `totalProteinG` REAL NOT NULL,
                                `totalCarbsG` REAL NOT NULL,
                                `totalFatG` REAL NOT NULL,
                                `ingredientsSummary` TEXT NOT NULL,
                                `isFavorite` INTEGER NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `diet_plan_days` (
                                `id` TEXT NOT NULL,
                                `dayOfWeek` INTEGER NOT NULL,
                                `mealType` TEXT NOT NULL,
                                `mealTitle` TEXT NOT NULL,
                                `ingredientsSummary` TEXT NOT NULL,
                                `calories` INTEGER NOT NULL,
                                `proteinG` REAL NOT NULL,
                                `carbsG` REAL NOT NULL,
                                `fatG` REAL NOT NULL,
                                PRIMARY KEY(`id`)
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `water_logs` (
                                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `dateIso` TEXT NOT NULL,
                                `amountMl` INTEGER NOT NULL,
                                `timestampMillis` INTEGER NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_water_logs_dateIso` ON `water_logs` (`dateIso`)")
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `body_progress` (
                                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `dateIso` TEXT NOT NULL,
                                `weightKg` REAL,
                                `bodyFatPct` REAL,
                                `chestCm` REAL,
                                `waistCm` REAL,
                                `armCm` REAL,
                                `legCm` REAL,
                                `notes` TEXT NOT NULL,
                                `photoPath` TEXT,
                                `recordedAtMillis` INTEGER NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_body_progress_dateIso` ON `body_progress` (`dateIso`)")

                        // Insert sample v1 data
                        db.execSQL(
                            "INSERT INTO user_profile VALUES (1, 'Usman', 29, 1, 180.0, 81.5, 'BUILD_MUSCLE', 'ACTIVE', 'METRIC', 'DARK', 1, 1, 0, 90, 2800, 175, 310, 85, 3000)"
                        )
                        db.execSQL(
                            "INSERT INTO exercises (id, name, muscleGroup, equipment, instructions, defaultSets, defaultReps, defaultWeightKg, defaultRestSeconds, isBodyweight, isFavorite, isCustom, notes) " +
                                "VALUES (10, 'Legacy Bench', 'CHEST', 'BARBELL', 'Press smoothly', 4, 8, 85.0, 120, 0, 1, 1, 'v1 note')"
                        )
                        db.execSQL(
                            "INSERT INTO training_plans (id, name, description, isActive, createdAtMillis) VALUES (1, 'v1 Plan', 'Desc', 1, 1000)"
                        )
                        db.execSQL(
                            "INSERT INTO workout_routines (id, planId, name, focusTag, notes, createdAtMillis) VALUES (1, 1, 'v1 Upper', 'Chest • Back', 'Keep tight', 1000)"
                        )
                        db.execSQL(
                            "INSERT INTO food_items (id, name, category, servingLabel, calories, proteinG, carbsG, fatG, isCustom, isFavorite) " +
                                "VALUES (20, 'v1 Chicken Bowl', 'MEAL', '1 bowl', 540, 48.0, 52.0, 14.0, 1, 1)"
                        )
                        db.execSQL(
                            "INSERT INTO saved_meals (id, name, mealType, description, totalCalories, totalProteinG, totalCarbsG, totalFatG, ingredientsSummary, isFavorite) " +
                                "VALUES (30, 'v1 Oats', 'BREAKFAST', 'Morning oats', 480, 35.0, 62.0, 11.0, 'Oats + whey', 1)"
                        )
                        db.execSQL(
                            "INSERT INTO meal_logs (id, dateIso, mealType, foodName, servingLabel, quantity, calories, proteinG, carbsG, fatG, loggedAtMillis) " +
                                "VALUES (40, '2026-11-20', 'LUNCH', 'v1 Chicken Bowl', '1 bowl', 1.0, 540, 48.0, 52.0, 14.0, 2000)"
                        )
                        db.execSQL(
                            "INSERT INTO workout_sessions (id, routineId, routineName, dateIso, startTimeMillis, endTimeMillis, durationSeconds, status, totalSetsCompleted, totalVolumeKg, notes) " +
                                "VALUES (100, 1, 'v1 Upper', '2026-11-20', 1000, 2000, 1000, 'COMPLETED', 1, 800.0, 'v1 session')"
                        )
                        db.execSQL(
                            "INSERT INTO session_exercises (id, sessionId, exerciseId, exerciseName, muscleGroup, isBodyweight, orderIndex, restSeconds, isSkipped, notes) " +
                                "VALUES (200, 100, 10, 'Legacy Bench', 'CHEST', 0, 0, 120, 0, '')"
                        )
                        db.execSQL(
                            "INSERT INTO workout_sets (id, sessionExerciseId, setNumber, targetReps, actualReps, weightKg, isCompleted, completedAtMillis) " +
                                "VALUES (300, 200, 1, 8, 8, 100.0, 1, 1500)"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
                })
                .build()
        )

        val v1Db = helper.writableDatabase
        assertEquals(1, v1Db.version)
        v1Db.close()
        helper.close()

        // Open the v1 DB through Room v5 with MIGRATION_1_2 .. MIGRATION_4_5
        val migratedRoomDb = Room.databaseBuilder(context, KinetiqDatabase::class.java, dbName)
            .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
            .addMigrations(
                KinetiqDatabase.MIGRATION_1_2,
                KinetiqDatabase.MIGRATION_2_3,
                KinetiqDatabase.MIGRATION_3_4,
                KinetiqDatabase.MIGRATION_4_5
            )
            .allowMainThreadQueries()
            .build()

        runBlocking {
            val rawDb = migratedRoomDb.openHelper.writableDatabase
            assertEquals(5, rawDb.version)

            val exerciseIndices = mutableSetOf<String>()
            rawDb.query("PRAGMA index_list('exercises')").use { c ->
                val nameCol = c.getColumnIndexOrThrow("name")
                while (c.moveToNext()) {
                    exerciseIndices += c.getString(nameCol)
                }
            }
            assertTrue(exerciseIndices.contains("index_exercises_muscleGroup"))

            val sessionIndices = mutableSetOf<String>()
            rawDb.query("PRAGMA index_list('workout_sessions')").use { c ->
                val nameCol = c.getColumnIndexOrThrow("name")
                while (c.moveToNext()) {
                    sessionIndices += c.getString(nameCol)
                }
            }
            assertTrue(sessionIndices.contains("index_workout_sessions_dateIso"))
            assertTrue(sessionIndices.contains("index_workout_sessions_status_startTimeMillis"))

            val profile = migratedRoomDb.userProfileDao().getProfileOnce()
            assertNotNull(profile)
            assertEquals("Usman", profile!!.name)
            assertEquals(2800, profile.dailyCalorieTarget)
            assertTrue(profile.hasCompletedOnboarding)
            assertEquals(ExperienceLevel.INTERMEDIATE.name, profile.experienceLevel)
            assertEquals(EquipmentAccess.FULL_GYM.name, profile.equipmentAccess)

            val migratedSets = migratedRoomDb.workoutSessionDao().getSetsForExerciseOnce(200L)
            assertEquals(1, migratedSets.size)
            assertEquals(SetType.WORKING.name, migratedSets.first().setType)
            assertEquals(100.0, migratedSets.first().weightKg!!, 0.001)
            assertNull(migratedSets.first().rpe)

            val migratedSessionEx = migratedRoomDb.workoutSessionDao().getSessionExercisesOnce(100L)
            assertEquals(1, migratedSessionEx.size)
            assertNull(migratedSessionEx.first().supersetGroupId)

            val ex = migratedRoomDb.exerciseDao().getById(10L)
            assertNotNull(ex)
            assertEquals("Legacy Bench", ex!!.name)
            assertEquals(85.0, ex.defaultWeightKg!!, 0.001)
            assertEquals(0L, ex.lastUsedAtMillis)
            assertEquals(0, ex.usageCount)

            val routines = migratedRoomDb.workoutPlanDao().getAllRoutinesOnce()
            assertEquals(1, routines.size)
            assertEquals("v1 Upper", routines.first().name)

            val foods = migratedRoomDb.nutritionDao().getFoodsOnce()
            assertEquals(1, foods.size)
            assertEquals("v1 Chicken Bowl", foods.first().name)
            assertEquals(0, foods.first().usageCount)

            val savedMeals = migratedRoomDb.nutritionDao().getSavedMealsOnce()
            assertEquals(1, savedMeals.size)
            assertEquals("v1 Oats", savedMeals.first().name)
            assertEquals(0, savedMeals.first().usageCount)

            val mealLogs = migratedRoomDb.nutritionDao().getAllMealLogsOnce()
            assertEquals(1, mealLogs.size)
            assertEquals(540, mealLogs.first().calories)
        }

        migratedRoomDb.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun `fresh database exposes clean empty states before seeding and after deletions`() = runBlocking {
        assertTrue(db.exerciseDao().getAllOnce().isEmpty())
        assertTrue(db.workoutPlanDao().getAllRoutinesOnce().isEmpty())
        assertTrue(db.nutritionDao().getSavedMealsOnce().isEmpty())
        assertNull(db.workoutSessionDao().getActiveSessionOnce())
        assertEquals("Athlete", repository.profileFlow.first().name)

        repository.ensureSeeded()
        val routines = db.workoutPlanDao().getAllRoutinesOnce()
        assertTrue(routines.isNotEmpty())
        routines.forEach { repository.deleteRoutine(it.id) }
        assertTrue(db.workoutPlanDao().getAllRoutinesOnce().isEmpty())

        val savedMeals = db.nutritionDao().getSavedMealsOnce()
        assertTrue(savedMeals.isNotEmpty())
        savedMeals.forEach { repository.deleteSavedMeal(it) }
        assertTrue(db.nutritionDao().getSavedMealsOnce().isEmpty())
    }

    @Test
    fun `seed routine scheduling live workout multi-add usage count and finish flow`() = runBlocking {
        repository.ensureSeeded()

        val plans = db.workoutPlanDao().getPlansOnce()
        val exercises = db.exerciseDao().getAllOnce()
        assertTrue(exercises.size >= 110)
        assertTrue(plans.size >= 2)
        assertTrue(db.workoutPlanDao().getAllRoutinesOnce().size >= 7)
        assertTrue(db.nutritionDao().getFoodsOnce().size >= 40)
        assertTrue(db.nutritionDao().getSavedMealsOnce().size >= 5)
        assertNotNull(db.userProfileDao().getProfileOnce())

        val activePlan = plans.first { it.isActive }
        val bench = exercises.first { it.name == "Barbell Bench Press" }
        val squat = exercises.first { it.name == "Barbell Back Squat" }
        val deadlift = exercises.first { it.name == "Conventional Barbell Deadlift" }

        val routineId = repository.saveRoutine(
            routineId = null,
            planId = activePlan.id,
            name = "QA Power Day",
            focusTag = "Chest • Legs",
            notes = "Test routine",
            exercises = listOf(
                RoutineExerciseInput(bench.id, targetSets = 2, targetReps = 5, targetWeightKg = 80.0, restSeconds = 90)
            )
        )
        assertEquals(1, db.exerciseDao().getById(bench.id)!!.usageCount)

        repository.assignRoutineToDay(activePlan.id, dayOfWeek = 4, routineId = routineId)
        val schedule = db.workoutPlanDao().getAllSchedulesOnce().first { it.planId == activePlan.id && it.dayOfWeek == 4 }
        assertEquals(routineId, schedule.routineId)

        val sessionId = repository.startWorkoutFromRoutine(routineId)
        assertNotNull(sessionId)
        val activeSession = db.workoutSessionDao().getActiveSessionOnce()!!
        assertEquals(SessionStatus.ACTIVE.name, activeSession.status)
        assertEquals(2, db.exerciseDao().getById(bench.id)!!.usageCount)

        // Multi-add 2 exercises to the active session and verify usageCount increments
        repository.addExercisesToActiveSession(sessionId!!, listOf(squat, deadlift))
        val sessionExercises = db.workoutSessionDao().getSessionExercisesOnce(sessionId)
        assertEquals(3, sessionExercises.size)
        assertEquals(1, db.exerciseDao().getById(squat.id)!!.usageCount)
        assertEquals(1, db.exerciseDao().getById(deadlift.id)!!.usageCount)
        assertTrue(db.exerciseDao().getById(squat.id)!!.lastUsedAtMillis > 0L)

        // Toggle 2 bench sets completed: 80kg x 5 reps each => 800kg volume
        val benchSe = sessionExercises.first { it.exerciseId == bench.id }
        val benchSets = db.workoutSessionDao().getSetsForExerciseOnce(benchSe.id)
        assertEquals(2, benchSets.size)
        benchSets.forEach { s ->
            repository.updateWorkoutSet(s.copy(isCompleted = true, completedAtMillis = 123456L))
        }

        val completed = repository.finishSession(activeSession, elapsedSeconds = 1845L, notes = "Strong session")
        assertEquals(SessionStatus.COMPLETED.name, completed.status)
        assertEquals(2, completed.totalSetsCompleted)
        assertEquals(800.0, completed.totalVolumeKg, 0.001)
        assertEquals(1845L, completed.durationSeconds)
        assertNull(db.workoutSessionDao().getActiveSessionOnce())
    }

    @Test
    fun `saveCustomExerciseAndReturn persists exercise and returns valid id`() = runBlocking {
        val custom = ExerciseEntity(
            name = "Cable Bayesian Curl",
            muscleGroup = MuscleGroup.BICEPS.name,
            equipment = Equipment.CABLE.name,
            instructions = "Step forward and curl with elbow behind torso.",
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 10.0,
            isCustom = true
        )
        val id = repository.saveCustomExerciseAndReturn(custom)
        assertTrue(id > 0L)
        val loaded = db.exerciseDao().getById(id)
        assertNotNull(loaded)
        assertEquals("Cable Bayesian Curl", loaded!!.name)
        assertTrue(loaded.isCustom)
    }

    @Test
    fun `nutrition logging profile targets and backup v3 roundtrip plus v1 import compatibility`() = runBlocking {
        repository.ensureSeeded()
        val today = "2026-11-26"

        val food = db.nutritionDao().getFoodsOnce().first { it.name.contains("Chicken Breast") }
        repository.logFood(today, MealType.LUNCH, food, quantity = 1.5)
        val updatedFood = db.nutritionDao().getFoodsOnce().first { it.id == food.id }
        assertEquals(1, updatedFood.usageCount)
        assertTrue(updatedFood.lastUsedAtMillis > 0L)

        repository.quickAddCalories(today, MealType.SNACK, label = "Post-workout shake", calories = 180, proteinG = 30.0, carbsG = 5.0, fatG = 2.0)

        val savedMeal = db.nutritionDao().getSavedMealsOnce().first()
        repository.logSavedMeal(today, MealType.BREAKFAST, savedMeal)
        val updatedMeal = db.nutritionDao().getSavedMealsOnce().first { it.id == savedMeal.id }
        assertEquals(1, updatedMeal.usageCount)

        val logs = db.nutritionDao().getAllMealLogsOnce().filter { it.dateIso == today }
        assertEquals(3, logs.size)

        repository.updateProfile(
            UserProfileEntity(
                id = 1,
                name = "QA Athlete",
                dailyCalorieTarget = 2650,
                proteinTargetG = 190,
                carbsTargetG = 275,
                fatTargetG = 80
            )
        )
        val savedProfile = db.userProfileDao().getProfileOnce()!!
        assertEquals("QA Athlete", savedProfile.name)
        assertEquals(2650, savedProfile.dailyCalorieTarget)
        assertEquals(190, savedProfile.proteinTargetG)

        // Export v4 JSON and re-import into DB
        val backupManager = BackupManager(context, db)
        val exportedJson = backupManager.exportToJson()
        val parsedExport = JSONObject(exportedJson)
        assertEquals(5, parsedExport.getInt("schemaVersion"))

        db.nutritionDao().clearMealLogs()
        assertTrue(db.nutritionDao().getAllMealLogsOnce().isEmpty())

        backupManager.importFromJson(exportedJson)
        assertEquals("QA Athlete", db.userProfileDao().getProfileOnce()!!.name)
        assertEquals(3, db.nutritionDao().getAllMealLogsOnce().size)
        assertEquals(1, db.nutritionDao().getFoodsOnce().first { it.name == food.name }.usageCount)

        // Verify v1 backup JSON (without lastUsedAtMillis / usageCount) imports cleanly
        val v1Json = JSONObject().apply {
            put("app", "Kinetiq")
            put("schemaVersion", 1)
            put("profile", JSONObject().apply {
                put("name", "Legacy User")
                put("dailyCalorieTarget", 2100)
            })
            put("exercises", JSONArray().apply {
                put(JSONObject().apply {
                    put("id", 501)
                    put("name", "v1 Pushup")
                    put("muscleGroup", MuscleGroup.CHEST.name)
                    put("equipment", Equipment.BODYWEIGHT.name)
                    put("isBodyweight", true)
                })
            })
            put("foods", JSONArray().apply {
                put(JSONObject().apply {
                    put("id", 601)
                    put("name", "v1 Rice")
                    put("calories", 200)
                })
            })
            put("savedMeals", JSONArray().apply {
                put(JSONObject().apply {
                    put("id", 701)
                    put("name", "v1 Meal")
                    put("totalCalories", 450)
                })
            })
        }.toString()

        backupManager.importFromJson(v1Json)
        assertEquals("Legacy User", db.userProfileDao().getProfileOnce()!!.name)
        assertEquals(2100, db.userProfileDao().getProfileOnce()!!.dailyCalorieTarget)
        val importedEx = db.exerciseDao().getById(501L)!!
        assertEquals(0L, importedEx.lastUsedAtMillis)
        assertEquals(0, importedEx.usageCount)
        val importedFood = db.nutritionDao().getFoodsOnce().first()
        assertEquals(0L, importedFood.lastUsedAtMillis)
        assertEquals(0, importedFood.usageCount)
        val importedMeal = db.nutritionDao().getSavedMealsOnce().first()
        assertEquals(0L, importedMeal.lastUsedAtMillis)
        assertEquals(0, importedMeal.usageCount)
    }

    @Test
    fun `ensureSeeded incrementally inserts missing starter exercises without overwriting existing or custom ones`() = runBlocking {
        db.userProfileDao().upsert(UserProfileEntity(id = 1, name = "Existing Athlete"))
        val existingStarterId = db.exerciseDao().insert(
            ExerciseEntity(
                name = "Barbell Bench Press",
                muscleGroup = MuscleGroup.CHEST.name,
                equipment = Equipment.BARBELL.name,
                instructions = "Custom user note kept",
                defaultSets = 5,
                defaultReps = 5,
                defaultWeightKg = 100.0,
                lastUsedAtMillis = 99999L,
                usageCount = 12
            )
        )
        val customId = db.exerciseDao().insert(
            ExerciseEntity(
                name = "Custom Landmine Jammer Press",
                muscleGroup = MuscleGroup.SHOULDERS.name,
                equipment = Equipment.BARBELL.name,
                instructions = "Drive explosively from shoulder.",
                isCustom = true
            )
        )

        repository.ensureSeeded()

        val allExercises = db.exerciseDao().getAllOnce()
        assertTrue(allExercises.size >= 111)

        val keptStarter = db.exerciseDao().getById(existingStarterId)!!
        assertEquals(12, keptStarter.usageCount)
        assertEquals(99999L, keptStarter.lastUsedAtMillis)
        assertEquals(100.0, keptStarter.defaultWeightKg!!, 0.001)
        assertEquals(1, allExercises.count { it.name.equals("Barbell Bench Press", ignoreCase = true) })

        val keptCustom = db.exerciseDao().getById(customId)!!
        assertEquals("Custom Landmine Jammer Press", keptCustom.name)
        assertTrue(keptCustom.isCustom)
    }

    @Test
    fun `completeOnboarding activates chosen program template and marks onboarding complete`() = runBlocking {
        repository.ensureSeeded()
        val initialProfile = db.userProfileDao().getProfileOnce()!!
        assertTrue(!initialProfile.hasCompletedOnboarding)

        repository.completeOnboarding(
            profile = initialProfile.copy(
                name = "Sam",
                experienceLevel = ExperienceLevel.ADVANCED.name,
                equipmentAccess = EquipmentAccess.FULL_GYM.name
            ),
            templateId = "upper_lower_4d"
        )

        val updatedProfile = db.userProfileDao().getProfileOnce()!!
        assertTrue(updatedProfile.hasCompletedOnboarding)
        assertEquals("Sam", updatedProfile.name)
        assertEquals(ExperienceLevel.ADVANCED.name, updatedProfile.experienceLevel)

        val activePlan = db.workoutPlanDao().getPlansOnce().first { it.isActive }
        assertEquals("Upper / Lower Strength (4-Day)", activePlan.name)
        val planRoutines = db.workoutPlanDao().getAllRoutinesOnce().filter { it.planId == activePlan.id }
        assertEquals(4, planRoutines.size)
        val scheduledDays = db.workoutPlanDao().getAllSchedulesOnce().filter { it.planId == activePlan.id && it.routineId != null }
        assertEquals(4, scheduledDays.size)
    }

    @Test
    fun `finishSession excludes warmup sets repeatSession clones setTypes and backup v3 preserves them`() = runBlocking {
        repository.ensureSeeded()
        val bench = db.exerciseDao().getAllOnce().first { it.name == "Barbell Bench Press" }

        val sessionId = repository.startQuickEmptyWorkout("Upper Test")
        repository.addExerciseToActiveSession(sessionId, bench)
        val se = db.workoutSessionDao().getSessionExercisesOnce(sessionId).first()
        val sets = db.workoutSessionDao().getSetsForExerciseOnce(se.id)
        assertEquals(3, sets.size)

        // Set 1 = WARMUP (40x10 = 400kg, must be excluded from working sets/volume)
        // Set 2 = WORKING (80x8 = 640kg)
        // Set 3 = DROP (60x10 = 600kg)
        repository.updateWorkoutSet(sets[0].copy(weightKg = 40.0, actualReps = 10, isCompleted = true, setType = SetType.WARMUP.name))
        repository.updateWorkoutSet(sets[1].copy(weightKg = 80.0, actualReps = 8, isCompleted = true, setType = SetType.WORKING.name))
        repository.updateWorkoutSet(sets[2].copy(weightKg = 60.0, actualReps = 10, isCompleted = true, setType = SetType.DROP.name))

        val active = db.workoutSessionDao().getActiveSessionOnce()!!
        val completed = repository.finishSession(active, elapsedSeconds = 1200L, notes = "Warmup excluded")
        assertEquals(2, completed.totalSetsCompleted)
        assertEquals(1240.0, completed.totalVolumeKg, 0.001)

        // Backup v3 round-trip preserves setType & onboarding metadata
        repository.updateProfile(
            db.userProfileDao().getProfileOnce()!!.copy(
                hasCompletedOnboarding = true,
                experienceLevel = ExperienceLevel.ADVANCED.name,
                equipmentAccess = EquipmentAccess.DUMBBELLS_HOME.name
            )
        )
        val backupManager = BackupManager(context, db)
        val json = backupManager.exportToJson()
        assertEquals(5, JSONObject(json).getInt("schemaVersion"))

        db.workoutSessionDao().clearAllSessions()
        backupManager.importFromJson(json)

        val restoredProfile = db.userProfileDao().getProfileOnce()!!
        assertTrue(restoredProfile.hasCompletedOnboarding)
        assertEquals(ExperienceLevel.ADVANCED.name, restoredProfile.experienceLevel)
        assertEquals(EquipmentAccess.DUMBBELLS_HOME.name, restoredProfile.equipmentAccess)

        val restoredSets = db.workoutSessionDao().getAllSetsOnce().sortedBy { it.setNumber }
        assertEquals(listOf(SetType.WARMUP.name, SetType.WORKING.name, SetType.DROP.name), restoredSets.map { it.setType })

        // Repeat session clones exercises & setTypes as incomplete sets and increments usageCount
        val beforeUsage = db.exerciseDao().getById(bench.id)!!.usageCount
        val repeatedId = repository.repeatSession(completed.id)
        assertNotNull(repeatedId)
        assertEquals(beforeUsage + 1, db.exerciseDao().getById(bench.id)!!.usageCount)

        val repeatedSe = db.workoutSessionDao().getSessionExercisesOnce(repeatedId!!).first()
        val repeatedSets = db.workoutSessionDao().getSetsForExerciseOnce(repeatedSe.id).sortedBy { it.setNumber }
        assertEquals(listOf(SetType.WARMUP.name, SetType.WORKING.name, SetType.DROP.name), repeatedSets.map { it.setType })
        assertTrue(repeatedSets.all { !it.isCompleted })
        assertEquals(listOf(40.0, 80.0, 60.0), repeatedSets.map { it.weightKg })
    }

    @Test
    fun `pro gym supersets rpe warmup generator and backup v4 roundtrip persist cleanly`() = runBlocking {
        repository.ensureSeeded()
        val activePlan = db.workoutPlanDao().getPlansOnce().first { it.isActive }
        val exercises = db.exerciseDao().getAllOnce()
        val bench = exercises.first { it.name == "Barbell Bench Press" }
        val row = exercises.first { it.muscleEnum() == MuscleGroup.BACK && !it.isBodyweight }
        val curl = exercises.first { it.muscleEnum() == MuscleGroup.BICEPS && !it.isBodyweight }

        // Save routine with linked superset (Bench + Row) and solo Curl
        val routineId = repository.saveRoutine(
            routineId = null,
            planId = activePlan.id,
            name = "Antagonist Upper",
            focusTag = "Chest • Back",
            notes = "Superset A",
            exercises = listOf(
                RoutineExerciseInput(bench.id, targetSets = 3, targetReps = 8, targetWeightKg = 100.0, restSeconds = 90, supersetGroupId = "X"),
                RoutineExerciseInput(row.id, targetSets = 3, targetReps = 10, targetWeightKg = 80.0, restSeconds = 90, supersetGroupId = "X"),
                RoutineExerciseInput(curl.id, targetSets = 3, targetReps = 12, targetWeightKg = 30.0, restSeconds = 60, supersetGroupId = "SOLO")
            )
        )

        val savedRoutineExercises = db.workoutPlanDao().getRoutineExercisesOnce(routineId).sortedBy { it.orderIndex }
        assertEquals(listOf("A", "A", null), savedRoutineExercises.map { it.supersetGroupId })

        // Start session from routine and verify superset tags carry over
        val sessionId = repository.startWorkoutFromRoutine(routineId)!!
        val sessionExercises = db.workoutSessionDao().getSessionExercisesOnce(sessionId).sortedBy { it.orderIndex }
        assertEquals(listOf("A", "A", null), sessionExercises.map { it.supersetGroupId })

        // Generate warm-up sets for Bench (100 kg working load -> 3 warmup sets prepended)
        val benchSe = sessionExercises[0]
        val addedWarmups = repository.generateWarmupSetsForExercise(benchSe.id, com.example.data.model.UnitSystem.METRIC)
        assertEquals(3, addedWarmups)
        val benchSets = db.workoutSessionDao().getSetsForExerciseOnce(benchSe.id).sortedBy { it.setNumber }
        assertEquals(6, benchSets.size)
        assertEquals(
            listOf(SetType.WARMUP.name, SetType.WARMUP.name, SetType.WARMUP.name, SetType.WORKING.name, SetType.WORKING.name, SetType.WORKING.name),
            benchSets.map { it.setType }
        )
        // Running generator a second time replaces warmups cleanly without duplicating sets
        assertEquals(3, repository.generateWarmupSetsForExercise(benchSe.id, com.example.data.model.UnitSystem.METRIC))
        val refreshedBenchSets = db.workoutSessionDao().getSetsForExerciseOnce(benchSe.id).sortedBy { it.setNumber }
        assertEquals(6, refreshedBenchSets.size)

        // Log RPE on a working set and finish session
        repository.updateWorkoutSet(refreshedBenchSets[3].copy(isCompleted = true, rpe = 8.5, completedAtMillis = 5000L))
        val active = db.workoutSessionDao().getActiveSessionOnce()!!
        val completed = repository.finishSession(active, elapsedSeconds = 900L, notes = "RPE logged")

        // Export v4 backup and restore -> verify rpe and supersetGroupId survive roundtrip
        val backupManager = BackupManager(context, db)
        val v4Json = backupManager.exportToJson()
        assertEquals(5, JSONObject(v4Json).getInt("schemaVersion"))

        db.workoutSessionDao().clearAllSessions()
        backupManager.importFromJson(v4Json)

        val restoredRoutineEx = db.workoutPlanDao().getRoutineExercisesOnce(routineId).sortedBy { it.orderIndex }
        assertEquals(listOf("A", "A", null), restoredRoutineEx.map { it.supersetGroupId })

        val restoredSessionEx = db.workoutSessionDao().getSessionExercisesOnce(completed.id).sortedBy { it.orderIndex }
        assertEquals(listOf("A", "A", null), restoredSessionEx.map { it.supersetGroupId })
        val restoredBenchSets = db.workoutSessionDao().getSetsForExerciseOnce(restoredSessionEx[0].id).sortedBy { it.setNumber }
        assertEquals(8.5, restoredBenchSets[3].rpe!!, 0.001)

        // Repeat session preserves supersetGroupId while resetting RPE & completion
        val repeatedSessionId = repository.repeatSession(completed.id)!!
        val repeatedEx = db.workoutSessionDao().getSessionExercisesOnce(repeatedSessionId).sortedBy { it.orderIndex }
        assertEquals(listOf("A", "A", null), repeatedEx.map { it.supersetGroupId })
        val repeatedSets = db.workoutSessionDao().getSetsForExerciseOnce(repeatedEx[0].id)
        assertTrue(repeatedSets.all { !it.isCompleted && it.rpe == null })

        // Live toggleSupersetWithNext unlinks A from Bench+Row
        repository.toggleSessionSupersetWithNext(repeatedSessionId, repeatedEx[0].id)
        val afterUnlink = db.workoutSessionDao().getSessionExercisesOnce(repeatedSessionId).sortedBy { it.orderIndex }
        assertEquals(listOf(null, null, null), afterUnlink.map { it.supersetGroupId })

        // Re-link Row + Curl live
        repository.toggleSessionSupersetWithNext(repeatedSessionId, afterUnlink[1].id)
        val afterRelink = db.workoutSessionDao().getSessionExercisesOnce(repeatedSessionId).sortedBy { it.orderIndex }
        assertEquals(listOf(null, "A", "A"), afterRelink.map { it.supersetGroupId })
    }

    @Test
    fun `corrupt backup import rolls back atomically preserving existing data and photos`() = runBlocking {
        repository.ensureSeeded()
        db.userProfileDao().upsert(UserProfileEntity(name = "Hamza", hasCompletedOnboarding = true))
        val baselineExercisesCount = db.exerciseDao().getAllOnce().size
        val baselinePlansCount = db.workoutPlanDao().getPlansOnce().size
        assertTrue(baselineExercisesCount > 0)
        assertTrue(baselinePlansCount > 0)

        val photosDir = File(context.filesDir, "progress_photos").apply { mkdirs() }
        val keepPhoto = File(photosDir, "keep_on_failure.jpg").apply { writeText("photo-bytes") }
        try {
            val backupManager = BackupManager(context, db)
            val corruptJson = """
                {
                  "app": "Kinetiq",
                  "schemaVersion": 4,
                  "trainingPlans": [{"id": 99, "name": "Temp"}],
                  "workoutRoutines": [{"id": 99, "planId": 99}]
                }
            """.trimIndent()

            var thrown = false
            try {
                backupManager.importFromJson(corruptJson)
            } catch (_: Exception) {
                thrown = true
            }
            assertTrue(thrown)
            assertEquals("Hamza", db.userProfileDao().getProfileOnce()?.name)
            assertEquals(baselineExercisesCount, db.exerciseDao().getAllOnce().size)
            assertEquals(baselinePlansCount, db.workoutPlanDao().getPlansOnce().size)
            assertTrue(keepPhoto.exists())
        } finally {
            keepPhoto.delete()
        }
    }

    @Test
    fun `deleteBodyProgress and valid backup import clean up orphaned progress photos cleanly`() = runBlocking {
        repository.ensureSeeded()
        val photosDir = File(context.filesDir, "progress_photos").apply { mkdirs() }
        val sharedPhoto = File(photosDir, "shared_checkin.jpg").apply { writeText("shared") }
        val orphanPhoto = File(photosDir, "orphan_checkin.jpg").apply { writeText("orphan") }
        val backupManager = BackupManager(context, db)
        try {
            val sharedId1 = db.bodyProgressDao().insert(
                BodyProgressEntity(dateIso = "2026-12-01", weightKg = 80.0, photoPath = sharedPhoto.absolutePath)
            )
            db.bodyProgressDao().insert(
                BodyProgressEntity(dateIso = "2026-12-02", weightKg = 79.8, photoPath = sharedPhoto.absolutePath)
            )
            val orphanId = db.bodyProgressDao().insert(
                BodyProgressEntity(dateIso = "2026-12-03", weightKg = 79.5, photoPath = orphanPhoto.absolutePath)
            )

            // Deleting one shared check-in keeps the photo referenced by the second check-in
            val removedSharedPath = repository.deleteBodyProgress(sharedId1)
            backupManager.deleteLocalPhotoIfUnused(removedSharedPath)
            assertTrue(sharedPhoto.exists())

            // Deleting the sole check-in removes its unreferenced photo file from disk
            val removedOrphanPath = repository.deleteBodyProgress(orphanId)
            backupManager.deleteLocalPhotoIfUnused(removedOrphanPath)
            assertFalse(orphanPhoto.exists())

            // Valid backup restore wipes local photo cache after successful import
            val validJson = backupManager.exportToJson()
            backupManager.importFromJson(validJson)
            assertFalse(sharedPhoto.exists())
        } finally {
            backupManager.deleteAllLocalPhotos()
        }
    }

    @Test
    fun `column level set updates preserve weight reps rpe and set type independently`() = runBlocking {
        repository.ensureSeeded()
        val firstRoutine = db.workoutPlanDao().getAllRoutinesOnce().first()
        val sessionId = repository.startWorkoutFromRoutine(firstRoutine.id)!!
        val firstExercise = db.workoutSessionDao().getSessionExercisesOnce(sessionId).first()
        val initialSet = db.workoutSessionDao().getSetsForExerciseOnce(firstExercise.id).first()

        repository.updateSetValues(initialSet.id, weightKg = 92.5, actualReps = 11)
        repository.updateSetType(initialSet.id, SetType.DROP)
        repository.updateSetRpe(initialSet.id, 9.0)
        repository.updateSetCompletion(initialSet.id, isCompleted = true, completedAtMillis = 123456L)

        val updated = db.workoutSessionDao().getSetsForExerciseOnce(firstExercise.id).first { it.id == initialSet.id }
        assertEquals(92.5, updated.weightKg!!, 0.001)
        assertEquals(11, updated.actualReps)
        assertEquals(SetType.DROP.name, updated.setType)
        assertEquals(9.0, updated.rpe!!, 0.001)
        assertTrue(updated.isCompleted)
        assertEquals(123456L, updated.completedAtMillis)
    }

    @Test
    fun `persistActiveSessionDuration does not resurrect completed or paused sessions`() = runBlocking {
        repository.ensureSeeded()
        val sessionId = repository.startQuickEmptyWorkout()
        val activeSession = db.workoutSessionDao().getAllSessionsOnce().first { it.id == sessionId }
        repository.setSessionPaused(activeSession, paused = true, elapsedSeconds = 45L)
        repository.persistActiveSessionDuration(activeSession, 999L)
        val pausedSession = db.workoutSessionDao().getAllSessionsOnce().first { it.id == sessionId }
        assertEquals(SessionStatus.PAUSED.name, pausedSession.status)
        assertEquals(45L, pausedSession.durationSeconds)

        repository.finishSession(pausedSession, elapsedSeconds = 120L, notes = "Done")
        repository.persistActiveSessionDuration(pausedSession, 5000L)
        val completedSession = db.workoutSessionDao().getAllSessionsOnce().first { it.id == sessionId }
        assertEquals(SessionStatus.COMPLETED.name, completedSession.status)
        assertEquals(120L, completedSession.durationSeconds)
    }

    @Test
    fun `backup rejects header-only truncated json without wiping existing database and exports schemaVersion 5`() = runBlocking {
        repository.ensureSeeded()
        val backupManager = BackupManager(context, db)
        val exported = JSONObject(backupManager.exportToJson())
        assertEquals(5, exported.getInt("schemaVersion"))

        val beforeExercises = db.exerciseDao().getAllOnce().size
        var threw = false
        try {
            backupManager.importFromJson("""{"app":"Kinetiq","schemaVersion":5}""")
        } catch (_: IllegalArgumentException) {
            threw = true
        }
        assertTrue(threw)
        assertEquals(beforeExercises, db.exerciseDao().getAllOnce().size)
    }

    @Test
    fun `removing and adding session exercises keeps unique orderIndex and merges adjacent supersets cleanly`() = runBlocking {
        repository.ensureSeeded()
        val exercises = db.exerciseDao().getAllOnce().take(5)
        val sessionId = repository.startQuickEmptyWorkout()
        repository.addExercisesToActiveSession(sessionId, exercises.take(4))

        val initial = db.workoutSessionDao().getSessionExercisesOnce(sessionId)
        assertEquals(4, initial.size)

        // Link (0,1) into SS A and (2,3) into SS B, then link (1,2) to merge all 4 into SS A
        repository.toggleSessionSupersetWithNext(sessionId, initial[0].id)
        repository.toggleSessionSupersetWithNext(sessionId, initial[2].id)
        repository.toggleSessionSupersetWithNext(sessionId, initial[1].id)
        val merged = db.workoutSessionDao().getSessionExercisesOnce(sessionId)
        assertEquals(listOf("A", "A", "A", "A"), merged.map { it.supersetGroupId })

        // Remove middle exercise and append another; orderIndex must remain strictly increasing
        repository.removeSessionExercise(merged[1].id)
        repository.addExercisesToActiveSession(sessionId, listOf(exercises[4]))
        val afterAdd = db.workoutSessionDao().getSessionExercisesOnce(sessionId)
        val indices = afterAdd.map { it.orderIndex }
        assertEquals(indices.distinct().size, indices.size)
        assertEquals(indices.sorted(), indices)
    }

    @Test
    fun `backdated weigh-in preserves newer profile weight and guarded mutations return false on invalid ops`() = runBlocking {
        repository.ensureSeeded()
        repository.addBodyProgress(BodyProgressEntity(dateIso = "2026-12-10", weightKg = 78.5))
        assertEquals(78.5, db.userProfileDao().getProfileOnce()!!.currentWeightKg, 0.001)

        // Logging an older weigh-in must not overwrite the newer currentWeightKg
        repository.addBodyProgress(BodyProgressEntity(dateIso = "2026-11-01", weightKg = 84.0))
        assertEquals(78.5, db.userProfileDao().getProfileOnce()!!.currentWeightKg, 0.001)

        // Guarded return values
        val allPlans = db.workoutPlanDao().getPlansOnce()
        allPlans.drop(1).forEach { assertTrue(repository.deleteTrainingPlan(it.id)) }
        val onlyPlan = db.workoutPlanDao().getPlansOnce().single()
        assertFalse(repository.deleteTrainingPlan(onlyPlan.id))
        assertFalse(repository.quickAddCalories("2026-12-10", MealType.SNACK, "Zero", 0, 0.0, 0.0, 0.0))
        assertFalse(repository.logWater("2026-12-10", 0))
    }
}
