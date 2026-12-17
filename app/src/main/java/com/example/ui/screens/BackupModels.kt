package com.example.ui.screens

import java.io.File

data class RestoreScope(
    val includePreferences: Boolean = true,
    val includeEsmaCustomizations: Boolean = true,
    val includeCategories: Boolean = true,
    val includeAnnotations: Boolean = true,
    val includeNotifications: Boolean = true
) {
    fun hasAnySelection(): Boolean =
        includePreferences || includeEsmaCustomizations || includeCategories || includeAnnotations || includeNotifications
}

data class BackupPreviewInfo(
    val backupDateStr: String,
    val appVersionName: String,
    val format: String, // "ZIP" or "JSON"
    val coreEsmaNotesCount: Int,
    val addedEsmasCount: Int,
    val recordsCategoriesCount: Int,
    val recordsZikirsCount: Int,
    val memorizationCategoriesCount: Int,
    val memorizationZikirsCount: Int,
    val annotationsCount: Int,
    val notificationsCount: Int,
    val mediaFilesCount: Int,
    val customNotesCount: Int = 0,
    val visualNotesCount: Int = 0,
    val coverImagesCount: Int = 0,
    val settingsCount: Int = 0,
    val checksumValid: Boolean?,
    val hasChecksum: Boolean,
    val totalSizeBytes: Long,
    val rawJson: String,
    val isLegacyArrayFormat: Boolean = false,
    val zipTempDir: File? = null
) {
    fun cleanup() {
        try {
            zipTempDir?.deleteRecursively()
        } catch (_: Exception) {
        }
    }
}

data class BackupExportResult(
    val fileName: String,
    val byteSize: Long,
    val mediaCount: Int,
    val summaryMessage: String
)

data class AutoBackupEntry(
    val fileName: String,
    val filePath: String,
    val dateStr: String,
    val timestamp: Long,
    val sizeBytes: Long
)

data class DeviceDataSummary(
    val lastBackupDate: String,
    val homeEsmaCount: Int,
    val recordsCategoryCount: Int,
    val recordsZikirCount: Int,
    val memorizationCategoryCount: Int,
    val memorizationZikirCount: Int,
    val annotationsCount: Int,
    val notificationsCount: Int,
    val mediaCount: Int,
    val customNotesCount: Int = 0,
    val visualNotesCount: Int = 0,
    val coverImagesCount: Int = 0,
    val settingsCount: Int = 0
)
