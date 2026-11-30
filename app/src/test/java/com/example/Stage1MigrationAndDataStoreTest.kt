package com.example

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.example.core.backup.CsvExporter
import com.example.core.backup.JsonBackupExporter
import com.example.core.backup.JsonBackupImporter
import com.example.core.backup.PhotoVaultManager
import com.example.core.database.KinetiqDatabase
import com.example.core.database.entity.BodyProgressEntity
import com.example.core.database.entity.ExerciseEntity
import com.example.core.database.entity.MealLogEntity
import com.example.core.database.entity.UserProfileEntity
import com.example.core.database.migration.KinetiqMigrations
import com.example.core.database.repository.ProgressRepository
import com.example.core.datastore.DataStorePreferencesRepository
import com.example.core.datastore.RoomToDataStoreMigrator
import com.example.core.datastore.UserPreferencesDataStore
import com.example.core.model.ThemePolarity
import com.example.core.model.UnitSystem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Stage1MigrationAndDataStoreTest {

    private lateinit var context: Context
    private lateinit var db: KinetiqDatabase
    private lateinit var dsScope: CoroutineScope
    private lateinit var tempDsFile: File

    @get:Rule
    val migrationHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        KinetiqDatabase::class.java
    )

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, KinetiqDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dsScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        tempDsFile = File.createTempFile("kinetiq_test_prefs", ".preferences_pb").apply { delete() }
    }

    @After
    fun tearDown() {
        db.close()
        dsScope.cancel()
        tempDsFile.delete()
    }

    @Test
    fun `migration 4 to 5 validates exported schema backfills trackingMode and adds indices`() {
        val dbName = "kinetiq_schema_v4_to_v5.db"
        migrationHelper.createDatabase(dbName, 4).apply {
            execSQL(
                "INSERT INTO exercises (id, name, muscleGroup, equipment, instructions, defaultSets, defaultReps, defaultWeightKg, defaultRestSeconds, isBodyweight, isFavorite, isCustom, notes, lastUsedAtMillis, usageCount) " +
                    "VALUES (1, 'Forearm Plank (Seconds)', 'CORE', 'BODYWEIGHT', 'Hold brace.', 3, 60, NULL, 60, 1, 0, 0, '', 0, 0)"
            )
            execSQL(
                "INSERT INTO exercises (id, name, muscleGroup, equipment, instructions, defaultSets, defaultReps, defaultWeightKg, defaultRestSeconds, isBodyweight, isFavorite, isCustom, notes, lastUsedAtMillis, usageCount) " +
                    "VALUES (2, 'Zone 2 Treadmill Run (min)', 'CARDIO', 'CARDIO_MACHINE', 'Run steady.', 1, 30, NULL, 60, 1, 0, 0, '', 0, 0)"
            )
            execSQL(
                "INSERT INTO exercises (id, name, muscleGroup, equipment, instructions, defaultSets, defaultReps, defaultWeightKg, defaultRestSeconds, isBodyweight, isFavorite, isCustom, notes, lastUsedAtMillis, usageCount) " +
                    "VALUES (3, 'Push-Ups', 'CHEST', 'BODYWEIGHT', 'Lower chest.', 3, 20, NULL, 60, 1, 1, 0, '', 0, 0)"
            )
            execSQL(
                "INSERT INTO exercises (id, name, muscleGroup, equipment, instructions, defaultSets, defaultReps, defaultWeightKg, defaultRestSeconds, isBodyweight, isFavorite, isCustom, notes, lastUsedAtMillis, usageCount) " +
                    "VALUES (4, 'Barbell Bench Press', 'CHEST', 'BARBELL', 'Press clean.', 3, 10, 60.0, 90, 0, 1, 0, '', 0, 0)"
            )
            close()
        }

        val migratedDb = migrationHelper.runMigrationsAndValidate(
            dbName,
            5,
            true,
            KinetiqMigrations.MIGRATION_4_5
        )

        migratedDb.query("SELECT id, trackingMode FROM exercises ORDER BY id ASC").use { cursor ->
            val modes = mutableMapOf<Long, String>()
            while (cursor.moveToNext()) {
                modes[cursor.getLong(0)] = cursor.getString(1)
            }
            assertEquals("DURATION_SECONDS", modes[1L])
            assertEquals("DISTANCE_TIME", modes[2L])
            assertEquals("BODYWEIGHT_REPS", modes[3L])
            assertEquals("WEIGHT_REPS", modes[4L])
        }
        migratedDb.close()
    }

    @Test
    fun `roomToDataStoreMigrator copies legacy v4 preferences once without clobbering later edits`() = runBlocking {
        db.userProfileDao().upsert(
            UserProfileEntity(
                id = 1,
                name = "Usman",
                unitSystem = UnitSystem.IMPERIAL.name,
                themeMode = "CARBON_EMBER",
                restTimerVibrate = false,
                restTimerSound = true,
                defaultRestSeconds = 120,
                hasCompletedOnboarding = true
            )
        )

        val rawDataStore = PreferenceDataStoreFactory.create(scope = dsScope) { tempDsFile }
        val prefsStore = UserPreferencesDataStore(rawDataStore)
        val migrator = RoomToDataStoreMigrator(db.userProfileDao(), prefsStore)

        migrator.migrateIfNeeded()
        val migrated = prefsStore.current()
        assertTrue(migrated.roomPrefsMigrated)
        assertEquals(ThemePolarity.DARK, migrated.themePolarity)
        assertEquals(UnitSystem.IMPERIAL, migrated.unitSystem)
        assertTrue(migrated.hasCompletedOnboarding)
        assertEquals(120, migrated.defaultRestSeconds)
        assertFalse(migrated.restTimerVibrate)
        assertTrue(migrated.restTimerSound)
        assertTrue(migrated.keepScreenOn)

        // Subsequent user choice must NOT be overwritten if migrator runs again
        prefsStore.setThemePolarity(ThemePolarity.LIGHT)
        migrator.migrateIfNeeded()
        assertEquals(ThemePolarity.LIGHT, prefsStore.current().themePolarity)
    }

    @Test
    fun `corrupt backup import fails before transaction leaving existing rows intact`() = runBlocking {
        db.exerciseDao().insert(
            ExerciseEntity(
                name = "Preserved Bench",
                muscleGroup = "CHEST",
                equipment = "BARBELL",
                instructions = "Must survive bad import."
            )
        )
        val photoVault = PhotoVaultManager(context)
        val importer = JsonBackupImporter(context, db, photoVault)

        val brokenJson = JSONObject().apply {
            put("app", "Kinetiq")
            put("schemaVersion", 4)
            put("exercises", "not-an-array")
        }.toString()

        val result = runCatching { importer.importFromJson(brokenJson) }
        assertTrue(result.isFailure)
        val preserved = db.exerciseDao().getAllOnce()
        assertEquals(1, preserved.size)
        assertEquals("Preserved Bench", preserved.first().name)
    }

    @Test
    fun `photoVault cleanup csv exporter Locale US and json backup v4 photo link roundtrip`() = runBlocking {
        val photoVault = PhotoVaultManager(context)
        photoVault.deleteAllLocalPhotos()
        val fakePhoto = File(photoVault.photosDir(), "progress_stage1_test.jpg").apply { writeText("img") }
        val progressRepo = ProgressRepository(db.bodyProgressDao(), db.userProfileDao(), photoVault)

        val entryId = progressRepo.addBodyProgress(
            BodyProgressEntity(dateIso = "2026-11-30", weightKg = 78.5, photoPath = fakePhoto.absolutePath)
        )

        val exporter = JsonBackupExporter(context, db)
        val json = exporter.exportToJson()
        assertEquals(4, JSONObject(json).getInt("schemaVersion"))

        db.bodyProgressDao().clearAll()
        val rawDataStore = PreferenceDataStoreFactory.create(scope = dsScope) { tempDsFile }
        val prefsRepo = DataStorePreferencesRepository(UserPreferencesDataStore(rawDataStore))
        JsonBackupImporter(context, db, photoVault, prefsRepo).importFromJson(json)

        val restored = db.bodyProgressDao().getAllOnce().first()
        assertEquals(fakePhoto.absolutePath, restored.photoPath)

        progressRepo.deleteBodyProgress(restored.id)
        assertFalse(fakePhoto.exists())
        assertNull(db.bodyProgressDao().getById(entryId))

        // CSV formatting test under comma-decimal Locale.GERMANY
        val prevLocale = Locale.getDefault()
        try {
            Locale.setDefault(Locale.GERMANY)
            db.nutritionDao().insertMealLog(
                MealLogEntity(
                    dateIso = "2026-11-30",
                    mealType = "LUNCH",
                    foodName = "Chicken, Rice \"Bowl\"",
                    servingLabel = "1 bowl",
                    quantity = 1.5,
                    calories = 620,
                    proteinG = 55.5,
                    carbsG = 67.2,
                    fatG = 12.6
                )
            )
            val csv = CsvExporter(db).exportNutritionCsv()
            assertTrue(csv.contains("\"Chicken, Rice \"\"Bowl\"\"\""))
            assertTrue(csv.contains("1.50,620,55.5,67.2,12.6"))
            assertNotNull(csv)
        } finally {
            Locale.setDefault(prevLocale)
        }
    }
}
