package com.example.data.backup

import android.content.Context
import android.net.Uri
import com.example.core.backup.CsvExporter
import com.example.core.backup.JsonBackupExporter
import com.example.core.backup.JsonBackupImporter
import com.example.core.backup.PhotoVaultManager
import com.example.core.database.KinetiqDatabase
import com.example.core.datastore.PreferencesRepository

/** Legacy BackupManager facade backed by transactional [JsonBackupImporter] and [PhotoVaultManager]. */
class BackupManager(
    context: Context,
    db: KinetiqDatabase,
    preferencesRepository: PreferencesRepository? = null
) {
    private val photoVault = PhotoVaultManager(context)
    private val exporter = JsonBackupExporter(context, db)
    private val importer = JsonBackupImporter(context, db, photoVault, preferencesRepository)
    private val csvExporter = CsvExporter(db)

    suspend fun exportToJson(): String = exporter.exportToJson()
    suspend fun writeBackupToUri(uri: Uri): Result<Unit> = exporter.writeBackupToUri(uri)
    suspend fun importFromUri(uri: Uri): Result<Unit> = importer.importFromUri(uri)
    suspend fun importFromJson(jsonString: String) = importer.importFromJson(jsonString)
    suspend fun exportWorkoutsCsv(): String = csvExporter.exportWorkoutsCsv()
    suspend fun exportNutritionCsv(): String = csvExporter.exportNutritionCsv()
    suspend fun copyPickedPhotoToInternalStorage(uri: Uri): String? = photoVault.copyPickedPhotoToInternalStorage(uri)
    fun deleteAllLocalPhotos() = photoVault.deleteAllLocalPhotos()
}
