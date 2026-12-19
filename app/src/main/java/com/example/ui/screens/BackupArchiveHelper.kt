package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

internal object BackupArchiveHelper {

    private const val AUTO_BACKUPS_DIR = "auto_backups"
    private const val SHARED_BACKUPS_DIR = "shared_backups"
    private const val MAX_AUTO_BACKUPS = 3
    private const val MAX_ZIP_ENTRY_BYTES = 50L * 1024L * 1024L // 50 MB per entry guard

    fun readableBackupFileName(isZip: Boolean = true): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US)
        val stamp = fmt.format(Date())
        val ext = if (isZip) "zip" else "json"
        return "uygulama_yedek_$stamp.$ext"
    }

    fun formatByteSize(bytes: Long): String {
        if (bytes < 1024L) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return String.format(Locale("tr", "TR"), "%.1f KB", kb)
        val mb = kb / 1024.0
        return String.format(Locale("tr", "TR"), "%.2f MB", mb)
    }

    fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun isZipStreamHeader(header: ByteArray, length: Int): Boolean {
        return length >= 4 &&
            header[0] == 0x50.toByte() &&
            header[1] == 0x4B.toByte() &&
            (header[2] == 0x03.toByte() || header[2] == 0x05.toByte() || header[2] == 0x07.toByte())
    }

    /**
     * Resolves an internal/local URI string to a readable File when available.
     */
    fun resolveLocalFile(uriStr: String?): File? {
        if (uriStr.isNullOrBlank()) return null
        return try {
            val parsed = Uri.parse(uriStr)
            val parsedPath = parsed.path
            when {
                parsed.scheme == "file" && !parsedPath.isNullOrBlank() -> {
                    val f = File(parsedPath)
                    if (f.exists() && f.isFile && f.canRead() && f.length() > 0L) f else null
                }
                uriStr.startsWith("/") -> {
                    val f = File(uriStr)
                    if (f.exists() && f.isFile && f.canRead() && f.length() > 0L) f else null
                }
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Collects a readable media source (File or content:// URI) and returns a portable "media/..." entry key.
     */
    class MediaCollector(private val context: Context) {
        // Original URI string -> "media/media_001.jpg"
        private val uriToArchivePath = linkedMapOf<String, String>()
        // Archive path ("media/media_001.jpg") -> Original URI string
        val archivePathToSourceUri = linkedMapOf<String, String>()
        private val canonicalFileToArchivePath = mutableMapOf<String, String>()
        private var counter = 0

        val mediaCount: Int
            get() = archivePathToSourceUri.size

        fun registerAndRewrite(uriStr: String?): String? {
            if (uriStr.isNullOrBlank()) return uriStr
            uriToArchivePath[uriStr]?.let { return it }

            val localFile = resolveLocalFile(uriStr)
            if (localFile != null) {
                val canonical = localFile.canonicalPath
                canonicalFileToArchivePath[canonical]?.let { existingArchivePath ->
                    uriToArchivePath[uriStr] = existingArchivePath
                    return existingArchivePath
                }
                val ext = localFile.extension.lowercase(Locale.US).ifBlank { "jpg" }
                counter++
                val archivePath = "media/media_${counter.toString().padStart(3, '0')}.$ext"
                canonicalFileToArchivePath[canonical] = archivePath
                uriToArchivePath[uriStr] = archivePath
                archivePathToSourceUri[archivePath] = uriStr
                return archivePath
            }

            if (uriStr.startsWith("content://")) {
                return try {
                    val parsed = Uri.parse(uriStr)
                    context.contentResolver.openInputStream(parsed)?.use { stream ->
                        // Check if readable (at least 1 byte)
                        if (stream.read() != -1) {
                            val mime = context.contentResolver.getType(parsed).orEmpty()
                            val ext = when {
                                mime.contains("png") -> "png"
                                mime.contains("webp") -> "webp"
                                else -> "jpg"
                            }
                            counter++
                            val archivePath = "media/media_${counter.toString().padStart(3, '0')}.$ext"
                            uriToArchivePath[uriStr] = archivePath
                            archivePathToSourceUri[archivePath] = uriStr
                            archivePath
                        } else {
                            uriStr
                        }
                    } ?: uriStr
                } catch (_: Exception) {
                    uriStr
                }
            }

            return uriStr
        }

        fun openSourceStream(sourceUri: String): InputStream? {
            val localFile = resolveLocalFile(sourceUri)
            if (localFile != null) {
                return FileInputStream(localFile)
            }
            if (sourceUri.startsWith("content://")) {
                return try {
                    context.contentResolver.openInputStream(Uri.parse(sourceUri))
                } catch (_: Exception) {
                    null
                }
            }
            return null
        }
    }

    fun writeBackupZipToStream(
        context: Context,
        outputStream: OutputStream,
        jsonString: String,
        collector: MediaCollector,
        appVersionName: String
    ): Long {
        val jsonBytes = jsonString.toByteArray(Charsets.UTF_8)
        val sha256 = sha256Hex(jsonBytes)

        val manifest = JSONObject().apply {
            put("format", "esma_backup_v3")
            put("app_version", appVersionName)
            put("created_at", System.currentTimeMillis())
            put("backup_json_sha256", sha256)
            put("media_count", collector.mediaCount)
        }
        val manifestBytes = manifest.toString(2).toByteArray(Charsets.UTF_8)

        val countingOut = CountingOutputStream(BufferedOutputStream(NonClosingOutputStream(outputStream)))
        ZipOutputStream(countingOut).use { zos ->
            // 1. manifest.json
            zos.putNextEntry(ZipEntry("manifest.json"))
            zos.write(manifestBytes)
            zos.closeEntry()

            // 2. backup.json
            zos.putNextEntry(ZipEntry("backup.json"))
            zos.write(jsonBytes)
            zos.closeEntry()

            // 3. media/
            val buffer = ByteArray(16 * 1024)
            for ((archivePath, sourceUri) in collector.archivePathToSourceUri) {
                val input = collector.openSourceStream(sourceUri) ?: continue
                zos.putNextEntry(ZipEntry(archivePath))
                input.use { stream ->
                    var read: Int
                    while (stream.read(buffer).also { read = it } != -1) {
                        zos.write(buffer, 0, read)
                    }
                }
                zos.closeEntry()
            }
            zos.finish()
        }
        outputStream.flush()
        return countingOut.bytesWritten
    }

    private class NonClosingOutputStream(private val delegate: OutputStream) : OutputStream() {
        override fun write(b: Int) = delegate.write(b)
        override fun write(b: ByteArray, off: Int, len: Int) = delegate.write(b, off, len)
        override fun flush() = delegate.flush()
        override fun close() = delegate.flush()
    }

    data class ExtractedZipArchive(
        val tempDir: File,
        val backupJson: String,
        val hasChecksum: Boolean,
        val checksumValid: Boolean?,
        val appVersionName: String,
        val mediaFilesCount: Int
    )

    fun extractZipArchiveSafely(context: Context, inputFile: File): ExtractedZipArchive {
        val tempDir = File(context.cacheDir, "restore_staging_${UUID.randomUUID()}")
        if (!tempDir.mkdirs() && !tempDir.exists()) {
            throw IllegalStateException("Geçici yedek klasörü oluşturulamadı")
        }
        val canonicalRoot = tempDir.canonicalPath + File.separator
        val buffer = ByteArray(16 * 1024)
        var mediaCount = 0

        try {
            ZipInputStream(BufferedInputStream(FileInputStream(inputFile))).use { zis ->
                var entry: ZipEntry? = zis.nextEntry
                while (entry != null) {
                    val name = entry.name
                    if (!entry.isDirectory) {
                        val outFile = File(tempDir, name)
                        if (!outFile.canonicalPath.startsWith(canonicalRoot)) {
                            throw SecurityException("Güvenlik ihlali: geçersiz arşiv yolu ($name)")
                        }
                        outFile.parentFile?.mkdirs()
                        var entryBytes = 0L
                        FileOutputStream(outFile).use { fos ->
                            var read: Int
                            while (zis.read(buffer).also { read = it } != -1) {
                                entryBytes += read
                                if (entryBytes > MAX_ZIP_ENTRY_BYTES) {
                                    throw IllegalStateException("Yedek içindeki dosya boyutu sınırı aşıyor")
                                }
                                fos.write(buffer, 0, read)
                            }
                        }
                        if (name.startsWith("media/") && outFile.length() > 0L) {
                            mediaCount++
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }

            val backupJsonFile = File(tempDir, "backup.json")
            if (!backupJsonFile.exists()) {
                throw IllegalArgumentException("Arşiv içinde backup.json bulunamadı")
            }
            val backupBytes = backupJsonFile.readBytes()
            val backupJson = String(backupBytes, Charsets.UTF_8)

            val manifestFile = File(tempDir, "manifest.json")
            var hasChecksum = false
            var checksumValid: Boolean? = null
            var appVersion = ""
            if (manifestFile.exists()) {
                try {
                    val mObj = JSONObject(manifestFile.readText(Charsets.UTF_8))
                    appVersion = mObj.optString("app_version", "")
                    val expectedHash = mObj.optString("backup_json_sha256", "")
                    if (expectedHash.isNotBlank()) {
                        hasChecksum = true
                        val actualHash = sha256Hex(backupBytes)
                        checksumValid = expectedHash.equals(actualHash, ignoreCase = true)
                    }
                } catch (_: Exception) {
                }
            }

            return ExtractedZipArchive(
                tempDir = tempDir,
                backupJson = backupJson,
                hasChecksum = hasChecksum,
                checksumValid = checksumValid,
                appVersionName = appVersion,
                mediaFilesCount = mediaCount
            )
        } catch (e: Exception) {
            tempDir.deleteRecursively()
            throw e
        }
    }

    /**
     * Copies extracted media files from staging directory into internal filesDir and returns
     * mapping: "media/media_001.jpg" -> "file:///.../files/visual_note_<UUID>.jpg".
     */
    fun materializeMediaFromStaging(context: Context, stagingDir: File?): Map<String, String> {
        if (stagingDir == null || !stagingDir.exists()) return emptyMap()
        val mediaDir = File(stagingDir, "media")
        if (!mediaDir.exists() || !mediaDir.isDirectory) return emptyMap()

        val result = mutableMapOf<String, String>()
        val files = mediaDir.listFiles() ?: return emptyMap()
        for (src in files) {
            if (!src.isFile || src.length() == 0L) continue
            val ext = src.extension.lowercase(Locale.US).ifBlank { "jpg" }
            val destFile = File(context.filesDir, "visual_note_${UUID.randomUUID()}.$ext")
            src.inputStream().use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            result["media/${src.name}"] = Uri.fromFile(destFile).toString()
        }
        return result
    }

    fun getAutoBackupsDir(context: Context): File {
        val dir = File(context.filesDir, AUTO_BACKUPS_DIR)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun pruneAutoBackups(context: Context, maxKeep: Int = MAX_AUTO_BACKUPS) {
        val dir = getAutoBackupsDir(context)
        val files = dir.listFiles { f -> f.isFile && f.name.endsWith(".zip") }
            ?.sortedByDescending { it.lastModified() }
            ?: return
        if (files.size > maxKeep) {
            files.drop(maxKeep).forEach { file ->
                try {
                    file.delete()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun listAutoBackups(context: Context): List<AutoBackupEntry> {
        val dir = getAutoBackupsDir(context)
        val dateFmt = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("tr", "TR"))
        return dir.listFiles { f -> f.isFile && f.name.endsWith(".zip") }
            ?.sortedByDescending { it.lastModified() }
            ?.map { file ->
                AutoBackupEntry(
                    fileName = file.name,
                    filePath = file.absolutePath,
                    dateStr = dateFmt.format(Date(file.lastModified())),
                    timestamp = file.lastModified(),
                    sizeBytes = file.length()
                )
            } ?: emptyList()
    }

    fun createShareUriForFile(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun getCleanShareTargetFile(context: Context, fileName: String): File {
        val shareDir = File(context.cacheDir, SHARED_BACKUPS_DIR)
        if (!shareDir.exists()) shareDir.mkdirs()
        // Keep only latest 2 temporary share zips to avoid cache bloat
        shareDir.listFiles()?.sortedByDescending { it.lastModified() }?.drop(1)?.forEach {
            try { it.delete() } catch (_: Exception) {}
        }
        return File(shareDir, fileName)
    }

    private class CountingOutputStream(private val delegate: OutputStream) : OutputStream() {
        var bytesWritten: Long = 0L
            private set

        override fun write(b: Int) {
            delegate.write(b)
            bytesWritten++
        }

        override fun write(b: ByteArray, off: Int, len: Int) {
            delegate.write(b, off, len)
            bytesWritten += len
        }

        override fun flush() = delegate.flush()
        override fun close() = delegate.close()
    }
}
