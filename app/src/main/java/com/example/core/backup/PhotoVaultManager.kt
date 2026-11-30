package com.example.core.backup

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/**
 * Manages app-private progress check-in photos under `filesDir/progress_photos`.
 * Resolves relative filenames safely on restore and prevents orphaned `.jpg` leaks.
 */
class PhotoVaultManager(private val context: Context) {

    fun photosDir(): File = File(context.filesDir, "progress_photos").apply { mkdirs() }

    suspend fun copyPickedPhotoToInternalStorage(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dest = File(photosDir(), "progress_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            } ?: return@runCatching null
            dest.absolutePath
        }.getOrNull()
    }

    fun resolveExistingPhotoPath(photoFileName: String?): String? {
        if (photoFileName.isNullOrBlank()) return null
        val sanitized = File(photoFileName).name
        if (sanitized != photoFileName || sanitized.contains("..")) return null
        val candidate = File(photosDir(), sanitized)
        return candidate.absolutePath.takeIf { candidate.exists() && candidate.isFile }
    }

    fun deletePhotoIfExists(photoPath: String?) {
        if (photoPath.isNullOrBlank()) return
        runCatching {
            val file = File(photoPath)
            if (file.exists() && file.parentFile?.canonicalPath == photosDir().canonicalPath) {
                file.delete()
            }
        }
    }

    fun deleteAllLocalPhotos() {
        val dir = File(context.filesDir, "progress_photos")
        if (dir.exists()) {
            dir.deleteRecursively()
        }
    }
}
