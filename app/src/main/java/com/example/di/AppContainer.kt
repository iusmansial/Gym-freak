package com.example.di

import android.content.Context
import com.example.core.backup.CsvExporter
import com.example.core.backup.JsonBackupExporter
import com.example.core.backup.JsonBackupImporter
import com.example.core.backup.PhotoVaultManager
import com.example.core.common.AndroidHapticController
import com.example.core.common.HapticController
import com.example.core.database.KinetiqDatabase
import com.example.core.database.repository.ExerciseRepository
import com.example.core.database.repository.NutritionRepository
import com.example.core.database.repository.ProfileRepository
import com.example.core.database.repository.ProgressRepository
import com.example.core.database.repository.RoutineRepository
import com.example.core.database.repository.WorkoutRepository
import com.example.core.database.seed.SeedDatabaseInitializer
import com.example.core.datastore.DataStorePreferencesRepository
import com.example.core.datastore.PreferencesRepository
import com.example.core.datastore.RoomToDataStoreMigrator
import com.example.core.datastore.UserPreferencesDataStore
import com.example.core.datastore.kinetiqPreferencesDataStore
import kotlinx.coroutines.flow.MutableStateFlow

/** Manual dependency injection container scoped to the Application lifecycle. */
class AppContainer(
    context: Context,
    private val databaseOverride: KinetiqDatabase? = null,
    private val dataStoreOverride: UserPreferencesDataStore? = null
) {
    private val appContext = context.applicationContext

    /** Shared shell flags bridging Stage 2 modular Home/Onboarding with legacy LiveWorkout until Stage 3. */
    val liveWorkoutOverlayVisible = MutableStateFlow(false)
    val designKitPreviewVisible = MutableStateFlow(false)

    val database: KinetiqDatabase by lazy {
        databaseOverride ?: KinetiqDatabase.getInstance(appContext)
    }

    val preferencesDataStore: UserPreferencesDataStore by lazy {
        dataStoreOverride ?: UserPreferencesDataStore(appContext.kinetiqPreferencesDataStore)
    }

    val preferencesRepository: PreferencesRepository by lazy {
        DataStorePreferencesRepository(preferencesDataStore)
    }

    val roomToDataStoreMigrator: RoomToDataStoreMigrator by lazy {
        RoomToDataStoreMigrator(database.userProfileDao(), preferencesDataStore)
    }

    val hapticController: HapticController by lazy {
        AndroidHapticController(appContext)
    }

    val photoVaultManager: PhotoVaultManager by lazy {
        PhotoVaultManager(appContext)
    }

    val seedInitializer: SeedDatabaseInitializer by lazy {
        SeedDatabaseInitializer(appContext, database)
    }

    val profileRepository: ProfileRepository by lazy {
        ProfileRepository(database.userProfileDao())
    }

    val exerciseRepository: ExerciseRepository by lazy {
        ExerciseRepository(database.exerciseDao())
    }

    val routineRepository: RoutineRepository by lazy {
        RoutineRepository(database, appContext)
    }

    val workoutRepository: WorkoutRepository by lazy {
        WorkoutRepository(database)
    }

    val nutritionRepository: NutritionRepository by lazy {
        NutritionRepository(database.nutritionDao())
    }

    val progressRepository: ProgressRepository by lazy {
        ProgressRepository(database.bodyProgressDao(), database.userProfileDao(), photoVaultManager)
    }

    val jsonBackupExporter: JsonBackupExporter by lazy {
        JsonBackupExporter(appContext, database)
    }

    val jsonBackupImporter: JsonBackupImporter by lazy {
        JsonBackupImporter(appContext, database, photoVaultManager, preferencesRepository)
    }

    val csvExporter: CsvExporter by lazy {
        CsvExporter(database)
    }
}
