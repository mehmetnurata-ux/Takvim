package com.example.ui.screens

import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.room.withTransaction
import com.example.data.database.AppDatabase
import com.example.data.entity.CategoryEntity
import com.example.data.entity.CustomZikirEntity
import com.example.data.entity.UserAnnotationEntity
import com.example.data.entity.ZikirUserDataEntity
import com.example.notification.ZikirNotification
import com.example.notification.ZikirReminderManager
import com.example.ui.components.ArabicSeparatorManager
import com.example.ui.components.UserAnnotationStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import kotlin.coroutines.resume
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

object BackupRestoreManager {

    private val SYSTEM_PROTECTED_PREF_KEYS = setOf(
        "last_backup_date",
        "last_restore_date",
        "records_categories_json",
        "records_categories_persistent_backup",
        "memorization_categories_json",
        "memorization_categories_persistent_backup"
    )

    private val STRUCTURED_PREF_DEFAULTS: Map<String, Any> = mapOf(
        "selectedThemeColorId" to "slate",
        "selectedCardColorId" to "slate",
        "isMixedColors" to false,
        "selectedArabicFontId" to "arabic_default",
        "selectedTurkishFontId" to "turkish_default",
        "homeCardViewMode" to "full",
        "recordsCardViewMode" to "full",
        "memorizationCardViewMode" to "full",
        "fullCardStyle" to "style_1",
        "selectedHighlightPaletteId" to "h_palette_1",
        "selectedHandleThemeId" to "handle_default",
        "appTitle" to "Takvim & Not"
    )

    private fun getAppVersionName(context: Context): String {
        return try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0"
        } catch (_: Exception) {
            "1.0"
        }
    }

    private fun countCategoriesAndZikirs(categories: List<CategoryItem>): Pair<Int, Int> {
        var catCount = 0
        var zikirCount = 0
        for (cat in categories) {
            catCount++
            zikirCount += cat.zikirs.size
            val (subCats, subZikirs) = countCategoriesAndZikirs(cat.subCategories)
            catCount += subCats
            zikirCount += subZikirs
        }
        return Pair(catCount, zikirCount)
    }

    private fun collectCategoryNoteAndMediaKeys(
        categories: List<CategoryItem>,
        outTextKeys: MutableSet<String>,
        outVisualKeys: MutableSet<String>,
        outCoverKeys: MutableSet<String>
    ) {
        for (cat in categories) {
            listOfNotNull(cat.coverImageUri, cat.coverImageUri169).forEach { uri ->
                val clean = uri.trim()
                if (clean.isNotBlank()) outCoverKeys.add("cover:cat_${cat.id}:$clean")
            }
            for (z in cat.zikirs) {
                val baseKey = when {
                    z.id.startsWith("core_esma_") -> z.id
                    z.id.startsWith("bedir_ehli") -> "bedir_ehli"
                    z.id.isNotBlank() -> z.id
                    else -> "title:${z.title.trim().lowercase()}"
                }
                if (z.userNote.isNotBlank()) {
                    outTextKeys.add("text:$baseKey")
                }
                for (uri in z.visualNoteImageUris) {
                    val cleanUri = uri.trim()
                    if (cleanUri.isNotBlank()) {
                        outVisualKeys.add("visual:$baseKey:$cleanUri")
                    }
                }
                listOfNotNull(z.coverImageUri, z.coverImageUri169).forEach { uri ->
                    val clean = uri.trim()
                    if (clean.isNotBlank()) outCoverKeys.add("cover:$baseKey:$clean")
                }
            }
            collectCategoryNoteAndMediaKeys(cat.subCategories, outTextKeys, outVisualKeys, outCoverKeys)
        }
    }

    private fun isEsmaPrefKey(key: String): Boolean {
        return key.startsWith("zikir_") || key.startsWith("custom_") || key == "saved_max_card_number"
    }

    private fun isFloatPrefKey(key: String): Boolean {
        return key.contains("letter_spacing_offset") ||
            key == "qa_pos_x" ||
            key == "qa_pos_y"
    }

    private fun rewriteCategoryJsonMedia(catObj: JSONObject, transform: (String?) -> String?) {
        if (catObj.has("coverImageUri") && !catObj.isNull("coverImageUri")) {
            val updated = transform(catObj.optString("coverImageUri", ""))
            if (!updated.isNullOrBlank()) catObj.put("coverImageUri", updated)
        }
        if (catObj.has("coverImageUri169") && !catObj.isNull("coverImageUri169")) {
            val updated = transform(catObj.optString("coverImageUri169", ""))
            if (!updated.isNullOrBlank()) catObj.put("coverImageUri169", updated)
        }
        val zArr = catObj.optJSONArray("zikirs")
        if (zArr != null) {
            for (i in 0 until zArr.length()) {
                val zObj = zArr.optJSONObject(i) ?: continue
                if (zObj.has("coverImageUri") && !zObj.isNull("coverImageUri")) {
                    val updated = transform(zObj.optString("coverImageUri", ""))
                    if (!updated.isNullOrBlank()) zObj.put("coverImageUri", updated)
                }
                if (zObj.has("coverImageUri169") && !zObj.isNull("coverImageUri169")) {
                    val updated = transform(zObj.optString("coverImageUri169", ""))
                    if (!updated.isNullOrBlank()) zObj.put("coverImageUri169", updated)
                }
                val imgs = zObj.optJSONArray("visualNoteImageUris")
                if (imgs != null && imgs.length() > 0) {
                    val newImgs = JSONArray()
                    for (j in 0 until imgs.length()) {
                        val u = imgs.optString(j, "")
                        if (u.isNotBlank()) newImgs.put(transform(u) ?: u)
                    }
                    zObj.put("visualNoteImageUris", newImgs)
                }
            }
        }
        val subArr = catObj.optJSONArray("subCategories")
        if (subArr != null) {
            for (i in 0 until subArr.length()) {
                val subObj = subArr.optJSONObject(i) ?: continue
                rewriteCategoryJsonMedia(subObj, transform)
            }
        }
    }

    private fun remapCategoryItemMedia(cat: CategoryItem, remap: (String?) -> String?): CategoryItem {
        return cat.copy(
            coverImageUri = remap(cat.coverImageUri),
            coverImageUri169 = remap(cat.coverImageUri169),
            zikirs = cat.zikirs.map { z ->
                z.copy(
                    coverImageUri = remap(z.coverImageUri),
                    coverImageUri169 = remap(z.coverImageUri169),
                    visualNoteImageUris = z.visualNoteImageUris.mapNotNull { remap(it)?.takeIf { u -> u.isNotBlank() } }
                )
            }.toMutableList(),
            subCategories = cat.subCategories.map { remapCategoryItemMedia(it, remap) }.toMutableList()
        )
    }

    private suspend fun buildBackupJsonInternal(
        context: Context,
        collector: BackupArchiveHelper.MediaCollector?
    ): String {
        val rewriteUri: (String?) -> String? = { uri ->
            if (collector != null) collector.registerAndRewrite(uri) else uri
        }

        val root = JSONObject()
        val now = System.currentTimeMillis()
        val dateFormat = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("tr", "TR"))
        val dateStr = dateFormat.format(Date(now))

        root.put("version", 3)
        root.put("app_name", "Takvim & Not")
        root.put("app_version", getAppVersionName(context))
        root.put("backup_timestamp", now)
        root.put("backup_date_str", dateStr)

        val prefs = com.example.data.preferences.AppPreferencesManager.prefs(
            context,
            com.example.data.preferences.AppPrefStore.MAIN
        )

        // 1. Raw SharedPreferences (excluding large duplicate category blobs and migration version keys)
        val rawPrefsObj = JSONObject()
        for ((key, value) in prefs.all) {
            if (value == null || key in SYSTEM_PROTECTED_PREF_KEYS) continue
            when (value) {
                is Boolean -> rawPrefsObj.put(key, value)
                is Int -> rawPrefsObj.put(key, value)
                is Long -> rawPrefsObj.put(key, value)
                is Float -> rawPrefsObj.put(key, value.toDouble())
                is String -> {
                    val rewritten = when {
                        key.startsWith("zikir_cover_") -> rewriteUri(value) ?: value
                        key.startsWith("zikir_visual_notes_") && value.isNotBlank() ->
                            value.split(",").filter { it.isNotBlank() }.map { rewriteUri(it) ?: it }.joinToString(",")
                        else -> value
                    }
                    rawPrefsObj.put(key, rewritten)
                }
                is Set<*> -> {
                    val setArr = JSONArray()
                    value.forEach { setArr.put(it.toString()) }
                    rawPrefsObj.put(key, setArr)
                }
            }
        }
        root.put("raw_preferences", rawPrefsObj)

        // 2. Structured Preferences
        val prefsObj = JSONObject().apply {
            put("selectedThemeColorId", prefs.getString("selectedThemeColorId", "slate"))
            put("selectedCardColorId", prefs.getString("selectedCardColorId", "slate"))
            put("isMixedColors", prefs.getBoolean("isMixedColors", false))
            put("selectedArabicFontId", prefs.getString("selectedArabicFontId", "arabic_default"))
            put("selectedTurkishFontId", prefs.getString("selectedTurkishFontId", "turkish_default"))
            put("homeCardViewMode", prefs.getString("homeCardViewMode", "full"))
            put("recordsCardViewMode", prefs.getString("recordsCardViewMode", "full"))
            put("memorizationCardViewMode", prefs.getString("memorizationCardViewMode", "full"))
            put("fullCardStyle", prefs.getString("fullCardStyle", "style_1"))
            put("selectedHighlightPaletteId", prefs.getString("selectedHighlightPaletteId", "h_palette_1"))
            put("selectedHandleThemeId", prefs.getString("selectedHandleThemeId", "handle_default"))
            put("appTitle", prefs.getString("appTitle", "Takvim & Not"))
        }
        root.put("preferences", prefsObj)

        val db = AppDatabase.getDatabase(context)
        val dbZikirMap = try {
            db.zikirUserDataDao().getAll().associateBy { it.cardNumber }
        } catch (_: Exception) {
            emptyMap()
        }

        // 3. Core Home Sections Customizations (1..CORE_CARD_COUNT)
        val userNotesArray = JSONArray()
        for (i in 1..ZikirDataStore.CORE_CARD_COUNT) {
            val dbEntry = dbZikirMap[i]
            val data = ZikirDataStore.getData(i)
            val note = dbEntry?.userNote ?: prefs.getString("zikir_note_$i", data.userNote) ?: data.userNote
            val title = dbEntry?.title ?: prefs.getString("zikir_title_$i", data.title) ?: data.title
            val cardSubtitle = dbEntry?.cardSubtitle ?: data.cardSubtitle
            val urisStr = prefs.getString("zikir_visual_notes_$i", "") ?: ""
            val uris = when {
                dbEntry != null -> if (dbEntry.visualNoteImageUris.isNotEmpty()) dbEntry.visualNoteImageUris.split(",").filter { it.isNotBlank() } else emptyList()
                urisStr.isNotEmpty() -> urisStr.split(",").filter { it.isNotBlank() }
                else -> data.visualNoteImageUris
            }
            val coverUri = dbEntry?.coverImageUri
                ?: prefs.getString("zikir_cover_image_$i", null)
                ?: prefs.getString("zikir_cover_uri_$i", data.coverImageUri)
                ?: data.coverImageUri
            val coverUri169 = dbEntry?.coverImageUri169
                ?: prefs.getString("zikir_cover_image_169_$i", null)
                ?: prefs.getString("zikir_cover_uri_169_$i", data.coverImageUri169)
                ?: data.coverImageUri169
            val textColor = prefs.getString("zikir_arabic_color_$i", "#0F172A") ?: "#0F172A"

            if (dbEntry != null || note.isNotEmpty() || (title != null && title != data.title) || uris.isNotEmpty() || coverUri != null || coverUri169 != null || textColor != "#0F172A") {
                val itemObj = JSONObject()
                itemObj.put("card_number", i)
                if (note.isNotEmpty()) itemObj.put("note", note)
                if (title != null) itemObj.put("title", title)
                if (!cardSubtitle.isNullOrBlank()) itemObj.put("cardSubtitle", cardSubtitle)
                if (dbEntry != null) {
                    itemObj.put("arabicReading1", dbEntry.arabicReading1)
                    itemObj.put("arabicReading2", dbEntry.arabicReading2)
                    itemObj.put("turkishTranslation", dbEntry.turkishTranslation)
                    itemObj.put("virtuesAndSecrets", dbEntry.virtuesAndSecrets)
                }
                if (uris.isNotEmpty()) {
                    val urisArray = JSONArray()
                    uris.forEach { urisArray.put(rewriteUri(it) ?: it) }
                    itemObj.put("visual_notes", urisArray)
                }
                if (coverUri != null) itemObj.put("coverImageUri", rewriteUri(coverUri) ?: coverUri)
                if (coverUri169 != null) itemObj.put("coverImageUri169", rewriteUri(coverUri169) ?: coverUri169)
                if (textColor != "#0F172A") itemObj.put("selectedArabicTextColor", textColor)
                userNotesArray.put(itemObj)
            }
        }
        root.put("core_esma_customizations", userNotesArray)

        // 4. Added Sections (>CORE_CARD_COUNT)
        val addedEsmasArray = JSONArray()
        for (i in ZikirDataStore.getAllCardNumbers()) {
            if (i > ZikirDataStore.CORE_CARD_COUNT) {
                val dbEntry = dbZikirMap[i]
                val data = ZikirDataStore.getData(i)
                val esmaObj = JSONObject()
                esmaObj.put("card_number", i)
                val titleVal = dbEntry?.title ?: data.title
                if (titleVal != null) esmaObj.put("title", titleVal)
                val subVal = dbEntry?.cardSubtitle ?: data.cardSubtitle
                if (!subVal.isNullOrBlank()) esmaObj.put("cardSubtitle", subVal)
                esmaObj.put("arabicReading1", dbEntry?.arabicReading1 ?: data.arabicReading1)
                esmaObj.put("arabicReading2", dbEntry?.arabicReading2 ?: data.arabicReading2)
                esmaObj.put("turkishTranslation", dbEntry?.turkishTranslation ?: data.turkishTranslation)
                esmaObj.put("virtuesAndSecrets", dbEntry?.virtuesAndSecrets ?: data.virtuesAndSecrets)
                esmaObj.put("userNote", dbEntry?.userNote ?: data.userNote)
                val coverUri = dbEntry?.coverImageUri ?: data.coverImageUri
                if (coverUri != null) esmaObj.put("coverImageUri", rewriteUri(coverUri) ?: coverUri)
                val coverUri169 = dbEntry?.coverImageUri169 ?: data.coverImageUri169
                if (coverUri169 != null) esmaObj.put("coverImageUri169", rewriteUri(coverUri169) ?: coverUri169)
                val visualUris = if (dbEntry != null) {
                    if (dbEntry.visualNoteImageUris.isNotEmpty()) dbEntry.visualNoteImageUris.split(",").filter { it.isNotBlank() } else emptyList()
                } else {
                    data.visualNoteImageUris
                }
                if (visualUris.isNotEmpty()) {
                    val urisArray = JSONArray()
                    visualUris.forEach { urisArray.put(rewriteUri(it) ?: it) }
                    esmaObj.put("visualNoteImageUris", urisArray)
                }
                val textColor = prefs.getString("zikir_arabic_color_$i", "#0F172A") ?: "#0F172A"
                if (textColor != "#0F172A") {
                    esmaObj.put("selectedArabicTextColor", textColor)
                }
                addedEsmasArray.put(esmaObj)
            }
        }
        root.put("added_esmas", addedEsmasArray)

        // 5. Categories (Records & Memorization)
        if (CategoryDataStore.recordsCategories.isEmpty() && CategoryDataStore.memorizationCategories.isEmpty()) {
            CategoryDataStore.loadFromPrefs(context)
        }
        val recordsSnapshot = CategoryDataStore.recordsCategories.toList()
        val memorizationSnapshot = CategoryDataStore.memorizationCategories.toList()

        val recordsArray = JSONArray()
        recordsSnapshot.forEach { cat ->
            val catObj = CategoryDataStore.categoryItemToJson(cat)
            rewriteCategoryJsonMedia(catObj, rewriteUri)
            recordsArray.put(catObj)
        }
        root.put("records_categories", recordsArray)

        val memorizationArray = JSONArray()
        memorizationSnapshot.forEach { cat ->
            val catObj = CategoryDataStore.categoryItemToJson(cat)
            rewriteCategoryJsonMedia(catObj, rewriteUri)
            memorizationArray.put(catObj)
        }
        root.put("memorization_categories", memorizationArray)

        // 6. Notifications & Global Notification Settings
        try {
            val notifications = ZikirReminderManager.getNotifications(context)
            val notifArray = JSONArray()
            notifications.forEach { notif ->
                val nObj = JSONObject().apply {
                    put("id", notif.id)
                    put("title", notif.title)
                    put("hour", notif.hour)
                    put("minute", notif.minute)
                    val daysArr = JSONArray()
                    notif.days.forEach { daysArr.put(it) }
                    put("days", daysArr)
                    put("isEnabled", notif.isEnabled)
                    put("soundMode", notif.soundMode)
                    put("label", notif.label)
                    put("soundName", notif.soundName)
                    put("vibrate", notif.vibrate)
                    put("deleteAfter", notif.deleteAfter)
                }
                notifArray.put(nObj)
            }
            root.put("notifications", notifArray)

            val notifSettingsObj = JSONObject().apply {
                put("global_notifications_enabled", ZikirReminderManager.isGlobalNotificationsEnabled(context))
                put("global_sound", ZikirReminderManager.isSoundEnabled(context))
                put("global_vibrate", ZikirReminderManager.isVibrationEnabled(context))
                put("global_sound_name", ZikirReminderManager.getSelectedSoundName(context))
            }
            root.put("notification_settings", notifSettingsObj)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 7. Reading Filters
        val filterObj = JSONObject().apply {
            put("filterActive", ReadingFilterManager.isActive(context))
            put("filterIntensity", ReadingFilterManager.getIntensity(context).toDouble())
            put("filterColorIndex", ReadingFilterManager.getColorIndex(context))
        }
        root.put("reading_filters", filterObj)

        // 7b. Note Page ("Benim Notum") Typography & Position Settings
        val notePageSettingsObj = JSONObject().apply {
            if (prefs.contains("reader_font_size_px_notes")) {
                put(
                    "noteFontSizePx",
                    prefs.getInt(
                        "reader_font_size_px_notes",
                        com.example.ui.components.REFERENCE_PAGINATION_FONT_SIZE_PX
                    )
                )
            }
            if (prefs.contains("reader_global_normal_text_vertical_offset_dp_notes")) {
                put(
                    "globalNotesNormalOffsetDp",
                    prefs.getInt("reader_global_normal_text_vertical_offset_dp_notes", 0)
                )
            }
            if (prefs.contains("reader_global_full_text_vertical_offset_dp_notes")) {
                put(
                    "globalNotesFullOffsetDp",
                    prefs.getInt("reader_global_full_text_vertical_offset_dp_notes", 0)
                )
            }
            if (prefs.contains("reader_global_line_spacing_offset_notes")) {
                put(
                    "globalNotesLineSpacingOffset",
                    prefs.getInt("reader_global_line_spacing_offset_notes", 0)
                )
            }
            if (prefs.contains("reader_global_letter_spacing_offset_notes")) {
                put(
                    "globalNotesLetterSpacingOffset",
                    prefs.getFloat("reader_global_letter_spacing_offset_notes", 0f).toDouble()
                )
            }
            val perZikirNotesObj = JSONObject()
            val noteNormalPrefix = "reader_normal_text_vertical_offset_dp_"
            val noteFullPrefix = "reader_full_text_vertical_offset_dp_"
            val noteLinePrefix = "reader_line_spacing_offset_"
            val noteLetterPrefix = "reader_letter_spacing_offset_"
            val noteSuffix = "_notes"
            val zikirKeys = mutableSetOf<String>()
            for (k in prefs.all.keys) {
                if (!k.endsWith(noteSuffix)) continue
                when {
                    k.startsWith(noteNormalPrefix) ->
                        zikirKeys.add(k.removePrefix(noteNormalPrefix).removeSuffix(noteSuffix))
                    k.startsWith(noteFullPrefix) ->
                        zikirKeys.add(k.removePrefix(noteFullPrefix).removeSuffix(noteSuffix))
                    k.startsWith(noteLinePrefix) ->
                        zikirKeys.add(k.removePrefix(noteLinePrefix).removeSuffix(noteSuffix))
                    k.startsWith(noteLetterPrefix) ->
                        zikirKeys.add(k.removePrefix(noteLetterPrefix).removeSuffix(noteSuffix))
                }
            }
            zikirKeys.filter { it.isNotBlank() }.forEach { zKey ->
                val zObj = JSONObject()
                val normalK = "$noteNormalPrefix${zKey}$noteSuffix"
                val fullK = "$noteFullPrefix${zKey}$noteSuffix"
                val lineK = "$noteLinePrefix${zKey}$noteSuffix"
                val letterK = "$noteLetterPrefix${zKey}$noteSuffix"
                if (prefs.contains(normalK)) zObj.put("normalOffsetDp", prefs.getInt(normalK, 0))
                if (prefs.contains(fullK)) zObj.put("fullOffsetDp", prefs.getInt(fullK, 0))
                if (prefs.contains(lineK)) zObj.put("lineSpacingOffset", prefs.getInt(lineK, 0))
                if (prefs.contains(letterK)) {
                    zObj.put("letterSpacingOffset", prefs.getFloat(letterK, 0f).toDouble())
                }
                if (zObj.length() > 0) perZikirNotesObj.put(zKey, zObj)
            }
            if (perZikirNotesObj.length() > 0) {
                put("perZikirOverrides", perZikirNotesObj)
            }
        }
        if (notePageSettingsObj.length() > 0) {
            root.put("note_page_settings", notePageSettingsObj)
        }

        // 8. User Annotations
        try {
            val annotations = db.userAnnotationDao().getAll()
            if (annotations.isNotEmpty()) {
                val annotationsArr = JSONArray()
                annotations.forEach { ann ->
                    val annObj = JSONObject().apply {
                        put("id", ann.id)
                        put("verseId", ann.verseId)
                        put("start", ann.start)
                        put("end", ann.end)
                        put("isBold", ann.isBold)
                        put("isItalic", ann.isItalic)
                        put("isUnderline", ann.isUnderline)
                        if (ann.colorHex != null) put("colorHex", ann.colorHex)
                        if (ann.note != null) put("note", ann.note)
                    }
                    annotationsArr.put(annObj)
                }
                root.put("user_annotations", annotationsArr)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return root.toString(2)
    }

    private fun markBackupSaved(context: Context): String {
        val dateFormat = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("tr", "TR"))
        val dateStr = dateFormat.format(Date())
        com.example.data.preferences.AppPreferencesManager.edit(
            context,
            com.example.data.preferences.AppPrefStore.MAIN,
            commit = true
        ) {
            putString("last_backup_date", dateStr)
        }
        return dateStr
    }

    private suspend fun reportProgress(
        onProgress: (suspend (Float, String) -> Unit)?,
        progress: Float,
        message: String
    ) {
        if (onProgress != null) {
            withContext(Dispatchers.Main) {
                onProgress(progress.coerceIn(0f, 1f), message)
            }
        }
    }

    private fun verifyWrittenUriNonEmpty(context: Context, uri: Uri): Boolean {
        val hasPfdBytes = try {
            context.contentResolver.openFileDescriptor(uri, "r")?.let { pfd ->
                ParcelFileDescriptor.AutoCloseInputStream(pfd).use { input ->
                    val header = ByteArray(4)
                    input.read(header) > 0
                }
            } ?: false
        } catch (_: Exception) {
            false
        }
        if (hasPfdBytes) return true

        val hasStreamBytes = try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                val header = ByteArray(4)
                input.read(header) > 0
            } ?: false
        } catch (_: SecurityException) {
            queryUriSize(context, uri)?.let { it > 0L } ?: true
        } catch (_: Exception) {
            false
        }
        if (hasStreamBytes) return true
        return (queryUriSize(context, uri) ?: 0L) > 0L
    }

    private suspend fun triggerMediaStoreSyncForExportedUri(
        context: Context,
        uri: Uri,
        resolvedName: String
    ) {
        try {
            context.contentResolver.notifyChange(uri, null)
        } catch (_: Exception) {
        }

        val candidatePaths = linkedSetOf<String>()
        try {
            if (uri.scheme == "file" && !uri.path.isNullOrBlank()) {
                candidatePaths.add(uri.path!!)
            } else if (DocumentsContract.isDocumentUri(context, uri)) {
                val docId = DocumentsContract.getDocumentId(uri)
                when (uri.authority) {
                    "com.android.externalstorage.documents" -> {
                        if (docId.startsWith("primary:")) {
                            val rel = docId.removePrefix("primary:")
                            candidatePaths.add(File(Environment.getExternalStorageDirectory(), rel).absolutePath)
                        }
                    }
                    "com.android.providers.downloads.documents" -> {
                        if (docId.startsWith("raw:")) {
                            candidatePaths.add(docId.removePrefix("raw:"))
                        } else if (docId.startsWith("msf:") || docId.all { it.isDigit() }) {
                            val idStr = docId.removePrefix("msf:")
                            try {
                                context.contentResolver.query(
                                    MediaStore.Files.getContentUri("external"),
                                    arrayOf(MediaStore.MediaColumns.DATA),
                                    "${MediaStore.MediaColumns._ID} = ?",
                                    arrayOf(idStr),
                                    null
                                )?.use { cursor ->
                                    if (cursor.moveToFirst()) {
                                        val idx = cursor.getColumnIndex(MediaStore.MediaColumns.DATA)
                                        if (idx >= 0) {
                                            cursor.getString(idx)?.takeIf { it.isNotBlank() }?.let { candidatePaths.add(it) }
                                        }
                                    }
                                }
                            } catch (_: Exception) {
                            }
                        }
                    }
                }
            }
            @Suppress("DEPRECATION")
            val downloadsFile = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                resolvedName
            )
            if (downloadsFile.exists()) {
                candidatePaths.add(downloadsFile.absolutePath)
            }
        } catch (_: Exception) {
        }

        val existingPaths = candidatePaths.filter { path ->
            try { File(path).exists() } catch (_: Exception) { false }
        }.toTypedArray()

        if (existingPaths.isNotEmpty()) {
            withTimeoutOrNull(1000L) {
                suspendCancellableCoroutine { cont ->
                    var remaining = existingPaths.size
                    try {
                        MediaScannerConnection.scanFile(
                            context.applicationContext,
                            existingPaths,
                            Array(existingPaths.size) { "application/zip" }
                        ) { _, _ ->
                            remaining--
                            if (remaining <= 0 && cont.isActive) {
                                cont.resume(Unit)
                            }
                        }
                    } catch (_: Exception) {
                        if (cont.isActive) cont.resume(Unit)
                    }
                }
            }
        }
    }

    private fun queryUriDisplayName(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun queryUriSize(context: Context, uri: Uri): Long? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (idx >= 0 && !cursor.isNull(idx)) cursor.getLong(idx) else null
                } else null
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun exportBackupToUri(
        context: Context,
        uri: Uri,
        fileName: String = BackupArchiveHelper.readableBackupFileName(true),
        onProgress: (suspend (Float, String) -> Unit)? = null
    ): BackupExportResult =
        withContext(Dispatchers.IO) {
            reportProgress(onProgress, 0.15f, "Veriler ve görseller taranıyor...")
            val collector = BackupArchiveHelper.MediaCollector(context)
            val json = buildBackupJsonInternal(context, collector)
            reportProgress(onProgress, 0.50f, "ZIP yedek arşivi oluşturuluyor...")
            val appVersion = getAppVersionName(context)

            val stagingZip = File(context.cacheDir, "export_staging_${UUID.randomUUID()}.zip")
            try {
                FileOutputStream(stagingZip).use { fos ->
                    BackupArchiveHelper.writeBackupZipToStream(context, fos, json, collector, appVersion)
                }
                val byteSize = stagingZip.length()
                if (byteSize <= 0L) {
                    throw IllegalStateException("Yedek arşivi oluşturulamadı (0 bayt)")
                }

                reportProgress(onProgress, 0.78f, "Yedek dosyası hedef konuma yazılıyor...")
                var verified = false
                var lastWriteError: Exception? = null

                fun copyStagingToStreamAndSync(out: java.io.OutputStream) {
                    out.use { target ->
                        FileInputStream(stagingZip).use { input ->
                            input.copyTo(target)
                        }
                        target.flush()
                        if (target is FileOutputStream) {
                            try {
                                target.fd.sync()
                            } catch (_: Exception) {
                            }
                        }
                    }
                }

                // 1. Primary: ParcelFileDescriptor.AutoCloseOutputStream with fsync & single close
                for (mode in listOf("rwt", "wt", "w")) {
                    if (verified) break
                    try {
                        val pfd = context.contentResolver.openFileDescriptor(uri, mode)
                        if (pfd != null) {
                            copyStagingToStreamAndSync(ParcelFileDescriptor.AutoCloseOutputStream(pfd))
                            verified = verifyWrittenUriNonEmpty(context, uri)
                        }
                    } catch (e: Exception) {
                        lastWriteError = e
                    }
                }

                // 2. Fallback: standard openOutputStream ("wt", then default "w")
                if (!verified) {
                    try {
                        context.contentResolver.openOutputStream(uri, "wt")?.let { out ->
                            copyStagingToStreamAndSync(out)
                            verified = verifyWrittenUriNonEmpty(context, uri)
                        }
                    } catch (e: Exception) {
                        lastWriteError = e
                    }
                }

                if (!verified) {
                    try {
                        context.contentResolver.openOutputStream(uri)?.let { out ->
                            copyStagingToStreamAndSync(out)
                            verified = verifyWrittenUriNonEmpty(context, uri)
                        }
                    } catch (e: Exception) {
                        lastWriteError = e
                    }
                }

                if (!verified) {
                    val detail = lastWriteError?.localizedMessage?.let { " ($it)" } ?: ""
                    throw IllegalStateException(
                        "Yedek dosyası hedef konuma yazılamadı veya boş kaydedildi$detail. Lütfen farklı bir klasör seçin veya Cihaz İçi Anlık Yedek kullanın."
                    )
                }

                val resolvedName = queryUriDisplayName(context, uri) ?: fileName
                reportProgress(onProgress, 0.88f, "Sistem dosya dizini güncelleniyor...")
                triggerMediaStoreSyncForExportedUri(context, uri, resolvedName)

                reportProgress(onProgress, 0.94f, "Yedek bilgisi kaydediliyor...")
                markBackupSaved(context)
                reportProgress(onProgress, 1.0f, "Tamamlandı")
                val summary = buildExportSummaryMessage(context, collector.mediaCount, byteSize)
                BackupExportResult(
                    fileName = resolvedName,
                    byteSize = byteSize,
                    mediaCount = collector.mediaCount,
                    summaryMessage = summary
                )
            } finally {
                try { stagingZip.delete() } catch (_: Exception) {}
            }
        }

    suspend fun createShareBackupFile(context: Context): Pair<Uri, BackupExportResult> =
        withContext(Dispatchers.IO) {
            val fileName = BackupArchiveHelper.readableBackupFileName(true)
            val targetFile = BackupArchiveHelper.getCleanShareTargetFile(context, fileName)
            val collector = BackupArchiveHelper.MediaCollector(context)
            val json = buildBackupJsonInternal(context, collector)
            val appVersion = getAppVersionName(context)
            val byteSize = FileOutputStream(targetFile).use { fos ->
                BackupArchiveHelper.writeBackupZipToStream(context, fos, json, collector, appVersion)
            }
            markBackupSaved(context)
            val shareUri = BackupArchiveHelper.createShareUriForFile(context, targetFile)
            val summary = buildExportSummaryMessage(context, collector.mediaCount, byteSize)
            Pair(
                shareUri,
                BackupExportResult(
                    fileName = fileName,
                    byteSize = byteSize,
                    mediaCount = collector.mediaCount,
                    summaryMessage = summary
                )
            )
        }

    suspend fun saveAutoBackupSnapshot(
        context: Context,
        onProgress: (suspend (Float, String) -> Unit)? = null
    ): AutoBackupEntry? =
        withContext(Dispatchers.IO) {
            reportProgress(onProgress, 0.15f, "Veriler ve görseller taranıyor...")
            val fileName = BackupArchiveHelper.readableBackupFileName(true)
            val dir = BackupArchiveHelper.getAutoBackupsDir(context)
            val targetFile = File(dir, "auto_${System.currentTimeMillis()}_$fileName")
            val collector = BackupArchiveHelper.MediaCollector(context)
            val json = buildBackupJsonInternal(context, collector)
            reportProgress(onProgress, 0.60f, "Anlık yedek arşivi yazılıyor...")
            val appVersion = getAppVersionName(context)
            FileOutputStream(targetFile).use { fos ->
                BackupArchiveHelper.writeBackupZipToStream(context, fos, json, collector, appVersion)
            }
            reportProgress(onProgress, 0.90f, "Eski kopyalar düzenleniyor...")
            BackupArchiveHelper.pruneAutoBackups(context, maxKeep = 3)
            reportProgress(onProgress, 1.0f, "Tamamlandı")
            val dateFmt = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("tr", "TR"))
            AutoBackupEntry(
                fileName = targetFile.name,
                filePath = targetFile.absolutePath,
                dateStr = dateFmt.format(Date(targetFile.lastModified())),
                timestamp = targetFile.lastModified(),
                sizeBytes = targetFile.length()
            )
        }

    suspend fun getAutoBackups(context: Context): List<AutoBackupEntry> =
        withContext(Dispatchers.IO) {
            BackupArchiveHelper.listAutoBackups(context)
        }

    suspend fun deleteAutoBackup(filePath: String): Boolean =
        withContext(Dispatchers.IO) {
            try {
                File(filePath).delete()
            } catch (_: Exception) {
                false
            }
        }

    suspend fun getDeviceDataSummary(context: Context): DeviceDataSummary =
        withContext(Dispatchers.IO) {
            if (CategoryDataStore.recordsCategories.isEmpty() && CategoryDataStore.memorizationCategories.isEmpty()) {
                CategoryDataStore.loadFromPrefs(context)
            }
            val (recCats, recZikirs) = countCategoriesAndZikirs(CategoryDataStore.recordsCategories.toList())
            val (memCats, memZikirs) = countCategoriesAndZikirs(CategoryDataStore.memorizationCategories.toList())
            val db = AppDatabase.getDatabase(context)
            val annotationsList = try {
                db.userAnnotationDao().getAll()
            } catch (_: Exception) {
                emptyList()
            }
            val annotationsCount = annotationsList.size
            val annotationNotesCount = annotationsList.count { !it.note.isNullOrBlank() }

            val dbZikirMap = try {
                db.zikirUserDataDao().getAll().associateBy { it.cardNumber }
            } catch (_: Exception) {
                emptyMap()
            }
            val prefs = com.example.data.preferences.AppPreferencesManager.prefs(
                context,
                com.example.data.preferences.AppPrefStore.MAIN
            )
            val textNotedKeys = mutableSetOf<String>()
            val visualNotedKeys = mutableSetOf<String>()
            val coverImageKeys = mutableSetOf<String>()
            for (i in ZikirDataStore.getAllCardNumbers()) {
                val dbEntry = dbZikirMap[i]
                val data = ZikirDataStore.getData(i)
                val note = dbEntry?.userNote
                    ?: prefs.getString("zikir_note_$i", null)
                    ?: data.userNote
                if (note.isNotBlank()) {
                    textNotedKeys.add("text:core_esma_$i")
                }
                val urisStr = prefs.getString("zikir_visual_notes_$i", "") ?: ""
                val visualUris = when {
                    dbEntry != null -> if (dbEntry.visualNoteImageUris.isNotEmpty()) dbEntry.visualNoteImageUris.split(",").filter { it.isNotBlank() } else emptyList()
                    urisStr.isNotEmpty() -> urisStr.split(",").filter { it.isNotBlank() }
                    else -> data.visualNoteImageUris
                }
                for (uri in visualUris) {
                    val cleanUri = uri.trim()
                    if (cleanUri.isNotBlank()) {
                        visualNotedKeys.add("visual:core_esma_$i:$cleanUri")
                    }
                }
                val coverUri = if (i <= ZikirDataStore.CORE_CARD_COUNT) {
                    dbEntry?.coverImageUri
                        ?: prefs.getString("zikir_cover_image_$i", null)
                        ?: prefs.getString("zikir_cover_uri_$i", data.coverImageUri)
                        ?: data.coverImageUri
                } else {
                    dbEntry?.coverImageUri ?: data.coverImageUri
                }
                val coverUri169 = if (i <= ZikirDataStore.CORE_CARD_COUNT) {
                    dbEntry?.coverImageUri169
                        ?: prefs.getString("zikir_cover_image_169_$i", null)
                        ?: prefs.getString("zikir_cover_uri_169_$i", data.coverImageUri169)
                        ?: data.coverImageUri169
                } else {
                    dbEntry?.coverImageUri169 ?: data.coverImageUri169
                }
                listOfNotNull(coverUri, coverUri169).forEach { uri ->
                    val clean = uri.trim()
                    if (clean.isNotBlank()) coverImageKeys.add("cover:core_esma_$i:$clean")
                }
            }
            collectCategoryNoteAndMediaKeys(
                CategoryDataStore.recordsCategories.toList(),
                textNotedKeys,
                visualNotedKeys,
                coverImageKeys
            )
            collectCategoryNoteAndMediaKeys(
                CategoryDataStore.memorizationCategories.toList(),
                textNotedKeys,
                visualNotedKeys,
                coverImageKeys
            )
            val customNotesCount = textNotedKeys.size + annotationNotesCount
            val visualNotesCount = visualNotedKeys.size
            val coverImagesCount = coverImageKeys.size
            val notificationsCount = try {
                ZikirReminderManager.getNotifications(context).size
            } catch (_: Exception) {
                0
            }
            val structuredChangedCount = STRUCTURED_PREF_DEFAULTS.count { (key, defaultVal) ->
                if (!prefs.contains(key)) false
                else when (defaultVal) {
                    is Boolean -> prefs.getBoolean(key, defaultVal) != defaultVal
                    is String -> (prefs.getString(key, defaultVal) ?: defaultVal) != defaultVal
                    else -> false
                }
            }
            val extraRawSettingsCount = prefs.all.keys.count { k ->
                k !in SYSTEM_PROTECTED_PREF_KEYS && !isEsmaPrefKey(k) && k !in STRUCTURED_PREF_DEFAULTS.keys
            }
            var filterChangedCount = 0
            if (ReadingFilterManager.isActive(context)) filterChangedCount++
            if (kotlin.math.abs(ReadingFilterManager.getIntensity(context) - 0.25f) > 0.001f) filterChangedCount++
            if (ReadingFilterManager.getColorIndex(context) != 0) filterChangedCount++

            var notifSettingsChangedCount = 0
            if (ZikirReminderManager.isGlobalNotificationsEnabled(context)) notifSettingsChangedCount++
            if (!ZikirReminderManager.isSoundEnabled(context)) notifSettingsChangedCount++
            if (!ZikirReminderManager.isVibrationEnabled(context)) notifSettingsChangedCount++
            if (ZikirReminderManager.getSelectedSoundName(context) != "Tüm bildirim sesleri") notifSettingsChangedCount++

            val settingsCount =
                structuredChangedCount + extraRawSettingsCount + filterChangedCount + notifSettingsChangedCount

            val collector = BackupArchiveHelper.MediaCollector(context)
            // Collect media count cheaply from in-memory data
            for (i in ZikirDataStore.getAllCardNumbers()) {
                val d = ZikirDataStore.getData(i)
                collector.registerAndRewrite(d.coverImageUri)
                collector.registerAndRewrite(d.coverImageUri169)
                d.visualNoteImageUris.forEach { collector.registerAndRewrite(it) }
            }
            fun scanCatMedia(list: List<CategoryItem>) {
                list.forEach { cat ->
                    collector.registerAndRewrite(cat.coverImageUri)
                    collector.registerAndRewrite(cat.coverImageUri169)
                    cat.zikirs.forEach { z ->
                        collector.registerAndRewrite(z.coverImageUri)
                        collector.registerAndRewrite(z.coverImageUri169)
                        z.visualNoteImageUris.forEach { collector.registerAndRewrite(it) }
                    }
                    scanCatMedia(cat.subCategories)
                }
            }
            scanCatMedia(CategoryDataStore.recordsCategories.toList())
            scanCatMedia(CategoryDataStore.memorizationCategories.toList())

            DeviceDataSummary(
                lastBackupDate = getLastBackupDate(context),
                homeEsmaCount = ZikirDataStore.getAllCardNumbers().size,
                recordsCategoryCount = recCats,
                recordsZikirCount = recZikirs,
                memorizationCategoryCount = memCats,
                memorizationZikirCount = memZikirs,
                annotationsCount = annotationsCount,
                notificationsCount = notificationsCount,
                mediaCount = collector.mediaCount,
                customNotesCount = customNotesCount,
                visualNotesCount = visualNotesCount,
                coverImagesCount = coverImagesCount,
                settingsCount = settingsCount
            )
        }

    private fun cleanRawJsonText(raw: String): String {
        var cleanJson = raw.trim()
        if (cleanJson.startsWith("\uFEFF")) cleanJson = cleanJson.substring(1).trim()
        if (cleanJson.startsWith("```json")) cleanJson = cleanJson.removePrefix("```json").trim()
        if (cleanJson.startsWith("```")) cleanJson = cleanJson.removePrefix("```").trim()
        if (cleanJson.endsWith("```")) cleanJson = cleanJson.removeSuffix("```").trim()
        return cleanJson
    }

    suspend fun inspectBackupFile(
        context: Context,
        file: File,
        onProgress: (suspend (Float, String) -> Unit)? = null
    ): BackupPreviewInfo =
        withContext(Dispatchers.IO) {
            reportProgress(onProgress, 0.30f, "Yedek arşivi açılıyor...")
            val totalSize = file.length()
            val header = ByteArray(4)
            val readLen = FileInputStream(file).use { it.read(header) }
            val result = if (BackupArchiveHelper.isZipStreamHeader(header, readLen)) {
                val extracted = BackupArchiveHelper.extractZipArchiveSafely(context, file)
                reportProgress(onProgress, 0.75f, "SHA-256 bütünlüğü ve içerik doğrulanıyor...")
                parsePreviewFromJson(
                    rawJson = extracted.backupJson,
                    format = "ZIP",
                    checksumValid = extracted.checksumValid,
                    hasChecksum = extracted.hasChecksum,
                    appVersionFromManifest = extracted.appVersionName,
                    mediaFilesCount = extracted.mediaFilesCount,
                    totalSizeBytes = totalSize,
                    zipTempDir = extracted.tempDir
                )
            } else {
                reportProgress(onProgress, 0.75f, "JSON yedek içeriği doğrulanıyor...")
                val text = file.readText(Charsets.UTF_8)
                parsePreviewFromJson(
                    rawJson = text,
                    format = "JSON",
                    checksumValid = null,
                    hasChecksum = false,
                    appVersionFromManifest = "",
                    mediaFilesCount = 0,
                    totalSizeBytes = totalSize,
                    zipTempDir = null
                )
            }
            reportProgress(onProgress, 1.0f, "Ön izleme hazır")
            result
        }

    suspend fun inspectBackupUri(
        context: Context,
        uri: Uri,
        onProgress: (suspend (Float, String) -> Unit)? = null
    ): BackupPreviewInfo =
        withContext(Dispatchers.IO) {
            reportProgress(onProgress, 0.15f, "Seçilen yedek dosyası okunuyor...")
            val tempInput = File(context.cacheDir, "inspect_input_${UUID.randomUUID()}.tmp")
            val displayName = queryUriDisplayName(context, uri)
            val reportedSize = queryUriSize(context, uri)

            try {
                var lastReadError: Exception? = null

                // 1. Primary: openFileDescriptor("r") via ParcelFileDescriptor.AutoCloseInputStream
                // Reads the underlying kernel FD directly, bypassing stale AssetFileDescriptor.length == 0
                try {
                    context.contentResolver.openFileDescriptor(uri, "r")?.let { pfd ->
                        ParcelFileDescriptor.AutoCloseInputStream(pfd).use { input ->
                            FileOutputStream(tempInput).use { fos ->
                                input.copyTo(fos)
                                fos.flush()
                            }
                        }
                    }
                } catch (e: Exception) {
                    lastReadError = e
                }

                // 2. Fallback: openInputStream (single close)
                if (!tempInput.exists() || tempInput.length() == 0L) {
                    if (tempInput.exists()) tempInput.delete()
                    try {
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            FileOutputStream(tempInput).use { fos ->
                                input.copyTo(fos)
                                fos.flush()
                            }
                        }
                    } catch (e: Exception) {
                        lastReadError = e
                    }
                }

                // 3. Fallback: openAssetFileDescriptor("r") via createInputStream (closes AFD once)
                if (!tempInput.exists() || tempInput.length() == 0L) {
                    if (tempInput.exists()) tempInput.delete()
                    try {
                        context.contentResolver.openAssetFileDescriptor(uri, "r")?.let { afd ->
                            afd.createInputStream().use { input ->
                                FileOutputStream(tempInput).use { fos ->
                                    input.copyTo(fos)
                                    fos.flush()
                                }
                            }
                        }
                    } catch (e: Exception) {
                        lastReadError = e
                    }
                }

                if (!tempInput.exists() || tempInput.length() == 0L) {
                    val namePart = if (!displayName.isNullOrBlank()) " ($displayName)" else ""
                    if (lastReadError != null && (reportedSize == null || reportedSize > 0L)) {
                        throw IllegalArgumentException(
                            "Yedek dosyası okunamadı$namePart: ${lastReadError.localizedMessage ?: "Erişim hatası"}"
                        )
                    }
                    throw IllegalArgumentException(
                        "Seçilen yedek dosyası boş (0 bayt)$namePart. Lütfen yeni bir yedek oluşturup tekrar deneyin."
                    )
                }
                inspectBackupFile(context, tempInput, onProgress)
            } finally {
                try { tempInput.delete() } catch (_: Exception) {}
            }
        }

    private fun parsePreviewFromJson(
        rawJson: String,
        format: String,
        checksumValid: Boolean?,
        hasChecksum: Boolean,
        appVersionFromManifest: String,
        mediaFilesCount: Int,
        totalSizeBytes: Long,
        zipTempDir: File?
    ): BackupPreviewInfo {
        val clean = cleanRawJsonText(rawJson)
        if (clean.isBlank()) throw IllegalArgumentException("Yedek içeriği boş")

        if (clean.startsWith("[")) {
            val arr = JSONArray(clean)
            var coreNotes = 0
            var added = 0
            val legacyTextKeys = mutableSetOf<String>()
            val legacyVisualKeys = mutableSetOf<String>()
            val legacyCoverKeys = mutableSetOf<String>()
            val recs = mutableListOf<CategoryItem>()
            val mems = mutableListOf<CategoryItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                if (obj.has("zikirs") || obj.has("zikirList") || obj.has("items") || obj.has("type")) {
                    val cat = CategoryDataStore.categoryItemFromJson(obj)
                    if (cat.type == "memorization") mems.add(cat) else recs.add(cat)
                } else if (obj.has("card_number") || obj.has("cardNumber")) {
                    val c = obj.optInt("card_number", obj.optInt("cardNumber", -1))
                    if (c in 1..ZikirDataStore.CORE_CARD_COUNT) coreNotes++ else if (c > ZikirDataStore.CORE_CARD_COUNT) added++
                    if (c > 0) {
                        if (obj.optString("note", obj.optString("userNote", "")).isNotBlank()) {
                            legacyTextKeys.add("text:core_esma_$c")
                        }
                        val vArr = obj.optJSONArray("visual_notes") ?: obj.optJSONArray("visualNoteImageUris")
                        if (vArr != null) {
                            for (j in 0 until vArr.length()) {
                                val u = vArr.optString(j, "").trim()
                                if (u.isNotBlank()) legacyVisualKeys.add("visual:core_esma_$c:$u")
                            }
                        }
                        listOf("coverImageUri", "coverImageUri169").forEach { key ->
                            val cu = obj.optString(key, "").trim()
                            if (cu.isNotBlank()) legacyCoverKeys.add("cover:core_esma_$c:$cu")
                        }
                    }
                }
            }
            val (rc, rz) = countCategoriesAndZikirs(recs)
            val (mc, mz) = countCategoriesAndZikirs(mems)
            collectCategoryNoteAndMediaKeys(recs, legacyTextKeys, legacyVisualKeys, legacyCoverKeys)
            collectCategoryNoteAndMediaKeys(mems, legacyTextKeys, legacyVisualKeys, legacyCoverKeys)
            return BackupPreviewInfo(
                backupDateStr = "Eski Liste Formatı",
                appVersionName = appVersionFromManifest,
                format = format,
                coreEsmaNotesCount = coreNotes,
                addedEsmasCount = added,
                recordsCategoriesCount = rc,
                recordsZikirsCount = rz,
                memorizationCategoriesCount = mc,
                memorizationZikirsCount = mz,
                annotationsCount = 0,
                notificationsCount = 0,
                mediaFilesCount = mediaFilesCount,
                customNotesCount = legacyTextKeys.size,
                visualNotesCount = legacyVisualKeys.size,
                coverImagesCount = legacyCoverKeys.size,
                settingsCount = 0,
                checksumValid = checksumValid,
                hasChecksum = hasChecksum,
                totalSizeBytes = totalSizeBytes,
                rawJson = clean,
                isLegacyArrayFormat = true,
                zipTempDir = zipTempDir
            )
        }

        val root = JSONObject(clean)
        val dateStr = root.optString("backup_date_str", "Tarih bilgisi yok")
        val appVer = root.optString("app_version", appVersionFromManifest).ifBlank { appVersionFromManifest }

        val textNotedKeys = mutableSetOf<String>()
        val visualNotedKeys = mutableSetOf<String>()
        val coverImageKeys = mutableSetOf<String>()
        var coreNotes = 0
        for (k in listOf("core_esma_customizations", "zikir_user_data", "user_notes", "esma_customizations", "customizations")) {
            if (root.has(k)) {
                val arr = root.optJSONArray(k)
                coreNotes = arr?.length() ?: 0
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val cn = o.optInt("card_number", o.optInt("id", o.optInt("cardNumber", -1)))
                        val noteStr = o.optString("note", o.optString("userNote", ""))
                        if (cn > 0) {
                            if (noteStr.isNotBlank()) {
                                textNotedKeys.add("text:core_esma_$cn")
                            }
                            val vArr = o.optJSONArray("visual_notes") ?: o.optJSONArray("visualNoteImageUris")
                            if (vArr != null) {
                                for (j in 0 until vArr.length()) {
                                    val u = vArr.optString(j, "").trim()
                                    if (u.isNotBlank()) visualNotedKeys.add("visual:core_esma_$cn:$u")
                                }
                            }
                            listOf("coverImageUri", "coverImageUri169").forEach { key ->
                                if (!o.isNull(key)) {
                                    val cu = o.optString(key, "").trim()
                                    if (cu.isNotBlank()) coverImageKeys.add("cover:core_esma_$cn:$cu")
                                }
                            }
                        }
                    }
                }
                break
            }
        }

        var addedEsmas = 0
        for (k in listOf("added_esmas", "esma_data", "custom_esmas", "new_esmas")) {
            if (root.has(k)) {
                val arr = root.optJSONArray(k)
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val cn = o.optInt("card_number", o.optInt("id", o.optInt("cardNumber", -1)))
                        if (cn > ZikirDataStore.CORE_CARD_COUNT) addedEsmas++ else if (cn == ZikirDataStore.CORE_CARD_COUNT) coreNotes++
                        val noteStr = o.optString("userNote", o.optString("user_note", o.optString("note", "")))
                        if (cn > 0) {
                            if (noteStr.isNotBlank()) {
                                textNotedKeys.add("text:core_esma_$cn")
                            }
                            val vArr = o.optJSONArray("visualNoteImageUris") ?: o.optJSONArray("visual_notes")
                            if (vArr != null) {
                                for (j in 0 until vArr.length()) {
                                    val u = vArr.optString(j, "").trim()
                                    if (u.isNotBlank()) visualNotedKeys.add("visual:core_esma_$cn:$u")
                                }
                            }
                            listOf("coverImageUri", "coverImageUri169").forEach { key ->
                                if (!o.isNull(key)) {
                                    val cu = o.optString(key, "").trim()
                                    if (cu.isNotBlank()) coverImageKeys.add("cover:core_esma_$cn:$cu")
                                }
                            }
                        }
                    }
                }
                break
            }
        }

        val recs = mutableListOf<CategoryItem>()
        val recArr = root.optJSONArray("records_categories")
            ?: root.optJSONArray("recordsCategories")
            ?: root.optJSONArray("records")
            ?: root.optJSONArray("kayitlarim")
        if (recArr != null) {
            for (i in 0 until recArr.length()) {
                recArr.optJSONObject(i)?.let { recs.add(CategoryDataStore.categoryItemFromJson(it)) }
            }
        }

        val mems = mutableListOf<CategoryItem>()
        val memArr = root.optJSONArray("memorization_categories")
            ?: root.optJSONArray("memorizationCategories")
            ?: root.optJSONArray("memorization")
            ?: root.optJSONArray("ezberlerim")
        if (memArr != null) {
            for (i in 0 until memArr.length()) {
                memArr.optJSONObject(i)?.let { mems.add(CategoryDataStore.categoryItemFromJson(it)) }
            }
        }
        mems.removeAll { CategoryDataStore.isProtectedCategory(it) }

        val (rc, rz) = countCategoriesAndZikirs(recs)
        val (mc, mz) = countCategoriesAndZikirs(mems)

        val annArr = root.optJSONArray("user_annotations") ?: root.optJSONArray("userAnnotations")
        val annCount = annArr?.length() ?: 0
        var annNotesCount = 0
        if (annArr != null) {
            for (i in 0 until annArr.length()) {
                val annObj = annArr.optJSONObject(i) ?: continue
                if (!annObj.isNull("note") && annObj.optString("note", "").isNotBlank()) {
                    annNotesCount++
                }
            }
        }
        collectCategoryNoteAndMediaKeys(recs, textNotedKeys, visualNotedKeys, coverImageKeys)
        collectCategoryNoteAndMediaKeys(mems, textNotedKeys, visualNotedKeys, coverImageKeys)
        val customNotesCount = textNotedKeys.size + annNotesCount
        val visualNotesCount = visualNotedKeys.size
        val coverImagesCount = coverImageKeys.size
        val notifCount = (root.optJSONArray("notifications") ?: root.optJSONArray("reminders") ?: root.optJSONArray("alarms"))?.length() ?: 0
        val prefsObj = root.optJSONObject("preferences")
        val structuredChangedCount = if (prefsObj != null) {
            STRUCTURED_PREF_DEFAULTS.count { (key, defaultVal) ->
                if (!prefsObj.has(key) || prefsObj.isNull(key)) false
                else when (defaultVal) {
                    is Boolean -> prefsObj.optBoolean(key, defaultVal) != defaultVal
                    is String -> prefsObj.optString(key, defaultVal) != defaultVal
                    else -> false
                }
            }
        } else {
            0
        }
        val rawPrefsObj = root.optJSONObject("raw_preferences")
        var extraRawCount = 0
        if (rawPrefsObj != null) {
            val keys = rawPrefsObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                if (k in SYSTEM_PROTECTED_PREF_KEYS || isEsmaPrefKey(k)) continue
                val defaultVal = STRUCTURED_PREF_DEFAULTS[k]
                if (defaultVal != null) {
                    if (prefsObj == null) {
                        val isChanged = when (defaultVal) {
                            is Boolean -> rawPrefsObj.optBoolean(k, defaultVal) != defaultVal
                            is String -> rawPrefsObj.optString(k, defaultVal) != defaultVal
                            else -> false
                        }
                        if (isChanged) extraRawCount++
                    }
                    continue
                }
                extraRawCount++
            }
        }
        val filterObj = root.optJSONObject("reading_filters") ?: root.optJSONObject("filters") ?: root.optJSONObject("readingFilter")
        var filterChangedCount = 0
        if (filterObj != null) {
            if (filterObj.optBoolean("filterActive", false)) filterChangedCount++
            if (kotlin.math.abs(filterObj.optDouble("filterIntensity", 0.25).toFloat() - 0.25f) > 0.001f) filterChangedCount++
            if (filterObj.optInt("filterColorIndex", 0) != 0) filterChangedCount++
        }
        val notifSettingsObj = root.optJSONObject("notification_settings")
        var notifSettingsChangedCount = 0
        if (notifSettingsObj != null) {
            if (notifSettingsObj.optBoolean("global_notifications_enabled", false)) notifSettingsChangedCount++
            if (!notifSettingsObj.optBoolean("global_sound", true)) notifSettingsChangedCount++
            if (!notifSettingsObj.optBoolean("global_vibrate", true)) notifSettingsChangedCount++
            if (notifSettingsObj.optString("global_sound_name", "Tüm bildirim sesleri") != "Tüm bildirim sesleri") notifSettingsChangedCount++
        }
        val settingsCount =
            structuredChangedCount + extraRawCount + filterChangedCount + notifSettingsChangedCount

        return BackupPreviewInfo(
            backupDateStr = dateStr,
            appVersionName = appVer,
            format = format,
            coreEsmaNotesCount = coreNotes,
            addedEsmasCount = addedEsmas,
            recordsCategoriesCount = rc,
            recordsZikirsCount = rz,
            memorizationCategoriesCount = mc,
            memorizationZikirsCount = mz,
            annotationsCount = annCount,
            notificationsCount = notifCount,
            mediaFilesCount = mediaFilesCount,
            customNotesCount = customNotesCount,
            visualNotesCount = visualNotesCount,
            coverImagesCount = coverImagesCount,
            settingsCount = settingsCount,
            checksumValid = checksumValid,
            hasChecksum = hasChecksum,
            totalSizeBytes = totalSizeBytes,
            rawJson = clean,
            isLegacyArrayFormat = false,
            zipTempDir = zipTempDir
        )
    }

    suspend fun executeRestore(
        context: Context,
        preview: BackupPreviewInfo,
        scope: RestoreScope = RestoreScope(),
        onProgress: (suspend (Float, String) -> Unit)? = null
    ): String = withContext(Dispatchers.IO) {
        if (!scope.hasAnySelection()) {
            throw IllegalArgumentException("Geri yüklenecek en az bir bölüm seçmelisiniz")
        }

        reportProgress(onProgress, 0.15f, "Güvenlik amaçlı geri alma noktası alınıyor...")
        // Create temporary rollback snapshot before modifying anything
        val rollbackFile = File(context.cacheDir, "rollback_${UUID.randomUUID()}.zip")
        var rollbackCreated = false
        try {
            val rollbackCollector = BackupArchiveHelper.MediaCollector(context)
            val rollbackJson = buildBackupJsonInternal(context, rollbackCollector)
            FileOutputStream(rollbackFile).use { fos ->
                BackupArchiveHelper.writeBackupZipToStream(
                    context, fos, rollbackJson, rollbackCollector, getAppVersionName(context)
                )
            }
            rollbackCreated = true
        } catch (_: Exception) {
        }

        try {
            reportProgress(onProgress, 0.45f, "Görseller ve medya dosyaları aktarılıyor...")
            val mediaMap = BackupArchiveHelper.materializeMediaFromStaging(context, preview.zipTempDir)
            reportProgress(onProgress, 0.72f, "Veritabanı ve ayarlar geri yükleniyor...")
            val resultMessage = applyRestoreInternal(
                context = context,
                cleanJson = preview.rawJson,
                scope = scope,
                mediaRemap = mediaMap
            )
            reportProgress(onProgress, 1.0f, "Geri yükleme tamamlandı")
            resultMessage
        } catch (e: Exception) {
            if (rollbackCreated && rollbackFile.exists()) {
                reportProgress(onProgress, 0.85f, "Hata oluştu, eski veriler geri alınıyor...")
                try {
                    val rbPreview = inspectBackupFile(context, rollbackFile)
                    try {
                        val rbMediaMap = BackupArchiveHelper.materializeMediaFromStaging(context, rbPreview.zipTempDir)
                        applyRestoreInternal(context, rbPreview.rawJson, RestoreScope(), rbMediaMap)
                    } finally {
                        rbPreview.cleanup()
                    }
                } catch (_: Exception) {
                }
            }
            throw e
        } finally {
            try { rollbackFile.delete() } catch (_: Exception) {}
            preview.cleanup()
        }
    }

    private suspend fun applyRestoreInternal(
        context: Context,
        cleanJson: String,
        scope: RestoreScope,
        mediaRemap: Map<String, String>
    ): String {
        val remapUri: (String?) -> String? = { uri ->
            when {
                uri.isNullOrBlank() -> null
                mediaRemap.containsKey(uri) -> mediaRemap[uri]
                else -> uri
            }
        }

        var restoredNotesCount = 0
        var restoredAddedEsmasCount = 0
        var restoredNotifsCount = 0
        var restoredAnnotationsCount = 0

        val prefs = com.example.data.preferences.AppPreferencesManager.prefs(
            context,
            com.example.data.preferences.AppPrefStore.MAIN
        )
        val existingAllPrefs = prefs.all
        val editor = prefs.edit()

        // Clean stale keys only for selected scopes while keeping protected system keys untouched
        if (scope.includePreferences) {
            for (k in existingAllPrefs.keys) {
                if (k in SYSTEM_PROTECTED_PREF_KEYS) continue
                if (!scope.includeEsmaCustomizations && isEsmaPrefKey(k)) continue
                editor.remove(k)
            }
        } else if (scope.includeEsmaCustomizations) {
            for (k in existingAllPrefs.keys) {
                if (isEsmaPrefKey(k)) editor.remove(k)
            }
        }

        val loadedRecords = mutableListOf<CategoryItem>()
        val loadedMemorizations = mutableListOf<CategoryItem>()
        val loadedAnnotations = mutableListOf<UserAnnotationEntity>()
        val restoredZikirDataMap = mutableMapOf<Int, ZikirData>()
        var hasCategoriesPayload = false

        if (cleanJson.startsWith("[")) {
            val array = JSONArray(cleanJson)
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                if (obj.has("zikirs") || obj.has("zikirList") || obj.has("items") || obj.has("type")) {
                    if (scope.includeCategories) {
                        hasCategoriesPayload = true
                        val cat = remapCategoryItemMedia(CategoryDataStore.categoryItemFromJson(obj), remapUri)
                        if (cat.type == "memorization") loadedMemorizations.add(cat) else loadedRecords.add(cat)
                    }
                } else if ((obj.has("card_number") || obj.has("cardNumber")) && scope.includeEsmaCustomizations) {
                    val cardNum = obj.optInt("card_number", obj.optInt("cardNumber", -1))
                    if (cardNum in 1..ZikirDataStore.CORE_CARD_COUNT) {
                        val base = ZikirDataStore.getData(cardNum)
                        val note = obj.optString("note", obj.optString("userNote", ""))
                        if (note.isNotEmpty()) editor.putString("zikir_note_$cardNum", note)
                        val title = obj.optString("title", "")
                        if (title.isNotEmpty()) editor.putString("zikir_title_$cardNum", title)
                        restoredZikirDataMap[cardNum] = base.copy(
                            title = title.ifEmpty { base.title },
                            userNote = note.ifEmpty { base.userNote }
                        )
                        restoredNotesCount++
                    } else if (cardNum > ZikirDataStore.CORE_CARD_COUNT) {
                        val base = ZikirDataStore.getData(cardNum)
                        val title = obj.optString("title", "")
                        if (title.isNotEmpty()) editor.putString("zikir_title_$cardNum", title)
                        val ar1 = obj.optString("arabicReading1", obj.optString("arabic_reading_1", ""))
                        if (ar1.isNotEmpty()) {
                            editor.putString("zikir_ar1_$cardNum", ar1)
                            editor.putString("custom_arabic_reading_1_$cardNum", ar1)
                        }
                        val tr = obj.optString("turkishTranslation", obj.optString("turkish_translation", ""))
                        if (tr.isNotEmpty()) {
                            editor.putString("zikir_tr_$cardNum", tr)
                            editor.putString("custom_turkish_translation_$cardNum", tr)
                        }
                        val virtues = obj.optString("virtuesAndSecrets", obj.optString("virtues_and_secrets", ""))
                        if (virtues.isNotEmpty()) {
                            editor.putString("zikir_virtues_$cardNum", virtues)
                            editor.putString("custom_virtues_secrets_$cardNum", virtues)
                        }
                        restoredZikirDataMap[cardNum] = base.copy(
                            title = title.ifEmpty { base.title },
                            arabicReading1 = ar1.ifEmpty { base.arabicReading1 },
                            turkishTranslation = tr.ifEmpty { base.turkishTranslation },
                            virtuesAndSecrets = virtues.ifEmpty { base.virtuesAndSecrets }
                        )
                        restoredAddedEsmasCount++
                    }
                }
            }
        } else {
            val root = JSONObject(cleanJson)

            // 1. Raw SharedPreferences
            if (scope.includePreferences && root.has("raw_preferences")) {
                val rawPrefsObj = root.optJSONObject("raw_preferences")
                if (rawPrefsObj != null) {
                    val keys = rawPrefsObj.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        if (key in SYSTEM_PROTECTED_PREF_KEYS) continue
                        if (!scope.includeEsmaCustomizations && isEsmaPrefKey(key)) continue
                        val value = rawPrefsObj.get(key)
                        when (value) {
                            is Boolean -> editor.putBoolean(key, value)
                            is Int -> if (isFloatPrefKey(key)) editor.putFloat(key, value.toFloat()) else editor.putInt(key, value)
                            is Long -> if (isFloatPrefKey(key)) editor.putFloat(key, value.toFloat()) else editor.putLong(key, value)
                            is Double -> editor.putFloat(key, value.toFloat())
                            is String -> {
                                val remapped = when {
                                    key.startsWith("zikir_cover_") -> remapUri(value) ?: value
                                    key.startsWith("zikir_visual_notes_") && value.isNotBlank() ->
                                        value.split(",").filter { it.isNotBlank() }.mapNotNull { remapUri(it) }.joinToString(",")
                                    else -> value
                                }
                                editor.putString(key, remapped)
                            }
                            is JSONArray -> {
                                val set = mutableSetOf<String>()
                                for (idx in 0 until value.length()) set.add(value.getString(idx))
                                editor.putStringSet(key, set)
                            }
                        }
                    }
                }
            }

            // 2. Structured Preferences
            if (scope.includePreferences && root.has("preferences")) {
                val prefsObj = root.optJSONObject("preferences")
                if (prefsObj != null) {
                    listOf(
                        "selectedThemeColorId", "selectedCardColorId", "selectedArabicFontId",
                        "selectedTurkishFontId", "homeCardViewMode", "recordsCardViewMode",
                        "memorizationCardViewMode", "fullCardStyle", "selectedHighlightPaletteId",
                        "selectedHandleThemeId", "appTitle"
                    ).forEach { k ->
                        if (prefsObj.has(k)) editor.putString(k, prefsObj.getString(k))
                    }
                    if (prefsObj.has("isMixedColors")) editor.putBoolean("isMixedColors", prefsObj.getBoolean("isMixedColors"))
                }
            }

            // 3. Core Home Sections
            if (scope.includeEsmaCustomizations) {
                val coreNotesKeys = listOf("core_esma_customizations", "zikir_user_data", "user_notes", "esma_customizations", "customizations")
                for (k in coreNotesKeys) {
                    if (root.has(k)) {
                        val notesArray = root.optJSONArray(k)
                        if (notesArray != null) {
                            for (i in 0 until notesArray.length()) {
                                val itemObj = notesArray.optJSONObject(i) ?: continue
                                val cardNum = itemObj.optInt("card_number", itemObj.optInt("id", itemObj.optInt("cardNumber", -1)))
                                if (cardNum in 1..ZikirDataStore.CORE_CARD_COUNT) {
                                    val base = restoredZikirDataMap[cardNum] ?: ZikirDataStore.getData(cardNum)
                                    val note = itemObj.optString("note", itemObj.optString("userNote", ""))
                                    if (note.isNotEmpty()) editor.putString("zikir_note_$cardNum", note)
                                    val title = itemObj.optString("title", "")
                                    if (title.isNotEmpty()) editor.putString("zikir_title_$cardNum", title)
                                    val cardSubtitle = itemObj.optString("cardSubtitle", itemObj.optString("card_subtitle", ""))
                                    val ar1 = itemObj.optString("arabicReading1", itemObj.optString("arabic_reading_1", ""))
                                    val ar2 = itemObj.optString("arabicReading2", itemObj.optString("arabic_reading_2", ""))
                                    val tr = itemObj.optString("turkishTranslation", itemObj.optString("turkish_translation", ""))
                                    val virtues = itemObj.optString("virtuesAndSecrets", itemObj.optString("virtues_and_secrets", ""))
                                    val urisArr = itemObj.optJSONArray("visual_notes")
                                        ?: itemObj.optJSONArray("visualNoteImageUris")
                                        ?: itemObj.optJSONArray("images")
                                    val restoredUris = if (urisArr != null) {
                                        val uris = mutableListOf<String>()
                                        for (j in 0 until urisArr.length()) {
                                            val remapped = remapUri(urisArr.getString(j))
                                            if (!remapped.isNullOrBlank()) uris.add(remapped)
                                        }
                                        editor.putString("zikir_visual_notes_$cardNum", uris.joinToString(","))
                                        uris
                                    } else {
                                        emptyList()
                                    }
                                    val cover = remapUri(itemObj.optString("coverImageUri", itemObj.optString("cover_image_uri", itemObj.optString("cover", ""))))
                                    if (!cover.isNullOrBlank()) {
                                        editor.putString("zikir_cover_image_$cardNum", cover)
                                        editor.putString("zikir_cover_uri_$cardNum", cover)
                                    }
                                    val cover169 = remapUri(itemObj.optString("coverImageUri169", itemObj.optString("cover_image_uri_169", itemObj.optString("cover169", ""))))
                                    if (!cover169.isNullOrBlank()) {
                                        editor.putString("zikir_cover_image_169_$cardNum", cover169)
                                        editor.putString("zikir_cover_uri_169_$cardNum", cover169)
                                    }
                                    val textColor = itemObj.optString("selectedArabicTextColor", itemObj.optString("arabic_color", ""))
                                    if (textColor.isNotEmpty()) editor.putString("zikir_arabic_color_$cardNum", textColor)

                                    restoredZikirDataMap[cardNum] = base.copy(
                                        title = title.ifEmpty { base.title },
                                        cardSubtitle = cardSubtitle.ifEmpty { base.cardSubtitle },
                                        arabicReading1 = ar1.ifEmpty { base.arabicReading1 },
                                        arabicReading2 = ar2.ifEmpty { base.arabicReading2 },
                                        turkishTranslation = tr.ifEmpty { base.turkishTranslation },
                                        virtuesAndSecrets = virtues.ifEmpty { base.virtuesAndSecrets },
                                        userNote = note,
                                        coverImageUri = cover,
                                        coverImageUri169 = cover169,
                                        visualNoteImageUris = restoredUris
                                    )
                                    restoredNotesCount++
                                }
                            }
                        }
                        break
                    }
                }

                // 4. Added Sections (>CORE_CARD_COUNT)
                var maxRestoredCard = ZikirDataStore.CORE_CARD_COUNT
                val addedEsmasKeys = listOf("added_esmas", "esma_data", "custom_esmas", "new_esmas")
                for (k in addedEsmasKeys) {
                    if (root.has(k)) {
                        val addedArray = root.optJSONArray(k)
                        if (addedArray != null) {
                            for (i in 0 until addedArray.length()) {
                                val esmaObj = addedArray.optJSONObject(i) ?: continue
                                val cardNum = esmaObj.optInt("card_number", esmaObj.optInt("id", esmaObj.optInt("cardNumber", -1)))
                                if (cardNum > ZikirDataStore.CORE_CARD_COUNT) {
                                    if (cardNum > maxRestoredCard) maxRestoredCard = cardNum
                                    val base = restoredZikirDataMap[cardNum] ?: ZikirDataStore.getData(cardNum)
                                    val title = esmaObj.optString("title", esmaObj.optString("name", ""))
                                    if (title.isNotEmpty()) editor.putString("zikir_title_$cardNum", title)
                                    val cardSubtitle = esmaObj.optString("cardSubtitle", esmaObj.optString("card_subtitle", ""))
                                    val ar1 = esmaObj.optString("arabicReading1", esmaObj.optString("arabic_reading_1", esmaObj.optString("ar1", "")))
                                    if (ar1.isNotEmpty()) {
                                        editor.putString("zikir_ar1_$cardNum", ar1)
                                        editor.putString("custom_arabic_reading_1_$cardNum", ar1)
                                    }
                                    val ar2 = esmaObj.optString("arabicReading2", esmaObj.optString("arabic_reading_2", esmaObj.optString("ar2", "")))
                                    if (ar2.isNotEmpty()) {
                                        editor.putString("zikir_ar2_$cardNum", ar2)
                                        editor.putString("custom_arabic_reading_2_$cardNum", ar2)
                                    }
                                    val tr = esmaObj.optString("turkishTranslation", esmaObj.optString("turkish_translation", esmaObj.optString("tr", esmaObj.optString("meaning", ""))))
                                    if (tr.isNotEmpty()) {
                                        editor.putString("zikir_tr_$cardNum", tr)
                                        editor.putString("custom_turkish_translation_$cardNum", tr)
                                    }
                                    val virtues = esmaObj.optString("virtuesAndSecrets", esmaObj.optString("virtues_and_secrets", esmaObj.optString("virtues", esmaObj.optString("fazilet", ""))))
                                    if (virtues.isNotEmpty()) {
                                        editor.putString("zikir_virtues_$cardNum", virtues)
                                        editor.putString("custom_virtues_secrets_$cardNum", virtues)
                                    }
                                    val note = esmaObj.optString("userNote", esmaObj.optString("user_note", esmaObj.optString("note", "")))
                                    if (note.isNotEmpty()) editor.putString("zikir_note_$cardNum", note)
                                    val cover = remapUri(esmaObj.optString("coverImageUri", esmaObj.optString("cover_image_uri", esmaObj.optString("cover", ""))))
                                    if (!cover.isNullOrBlank()) {
                                        editor.putString("zikir_cover_image_$cardNum", cover)
                                        editor.putString("zikir_cover_uri_$cardNum", cover)
                                    }
                                    val cover169 = remapUri(esmaObj.optString("coverImageUri169", esmaObj.optString("cover_image_uri_169", esmaObj.optString("cover169", ""))))
                                    if (!cover169.isNullOrBlank()) {
                                        editor.putString("zikir_cover_image_169_$cardNum", cover169)
                                        editor.putString("zikir_cover_uri_169_$cardNum", cover169)
                                    }
                                    val urisArr = esmaObj.optJSONArray("visualNoteImageUris")
                                        ?: esmaObj.optJSONArray("visual_notes")
                                        ?: esmaObj.optJSONArray("images")
                                    val restoredUris = if (urisArr != null) {
                                        val uris = mutableListOf<String>()
                                        for (j in 0 until urisArr.length()) {
                                            val remapped = remapUri(urisArr.getString(j))
                                            if (!remapped.isNullOrBlank()) uris.add(remapped)
                                        }
                                        editor.putString("zikir_visual_notes_$cardNum", uris.joinToString(","))
                                        uris
                                    } else {
                                        emptyList()
                                    }
                                    val textColor = esmaObj.optString("selectedArabicTextColor", esmaObj.optString("arabic_color", ""))
                                    if (textColor.isNotEmpty()) editor.putString("zikir_arabic_color_$cardNum", textColor)

                                    restoredZikirDataMap[cardNum] = base.copy(
                                        title = title.ifEmpty { base.title },
                                        cardSubtitle = cardSubtitle.ifEmpty { base.cardSubtitle },
                                        arabicReading1 = ar1.ifEmpty { base.arabicReading1 },
                                        arabicReading2 = ar2.ifEmpty { base.arabicReading2 },
                                        turkishTranslation = tr.ifEmpty { base.turkishTranslation },
                                        virtuesAndSecrets = virtues.ifEmpty { base.virtuesAndSecrets },
                                        userNote = note,
                                        coverImageUri = cover,
                                        coverImageUri169 = cover169,
                                        visualNoteImageUris = restoredUris
                                    )
                                    if (cardNum > ZikirDataStore.CORE_CARD_COUNT) restoredAddedEsmasCount++ else restoredNotesCount++
                                }
                            }
                            editor.putInt("saved_max_card_number", maxRestoredCard)
                        }
                        break
                    }
                }
            }

            // 5. Categories
            if (scope.includeCategories) {
                val recordsJsonArray = root.optJSONArray("records_categories")
                    ?: root.optJSONArray("recordsCategories")
                    ?: root.optJSONArray("records")
                    ?: root.optJSONArray("kayitlarim")
                if (recordsJsonArray != null) {
                    hasCategoriesPayload = true
                    for (i in 0 until recordsJsonArray.length()) {
                        recordsJsonArray.optJSONObject(i)?.let {
                            loadedRecords.add(remapCategoryItemMedia(CategoryDataStore.categoryItemFromJson(it), remapUri))
                        }
                    }
                } else if (root.has("raw_preferences") && root.optJSONObject("raw_preferences")?.has("records_categories_json") == true) {
                    val str = root.optJSONObject("raw_preferences")?.optString("records_categories_json", "") ?: ""
                    if (str.isNotEmpty()) {
                        hasCategoriesPayload = true
                        val arr = JSONArray(str)
                        for (i in 0 until arr.length()) {
                            arr.optJSONObject(i)?.let {
                                loadedRecords.add(remapCategoryItemMedia(CategoryDataStore.categoryItemFromJson(it), remapUri))
                            }
                        }
                    }
                }

                val memorizationJsonArray = root.optJSONArray("memorization_categories")
                    ?: root.optJSONArray("memorizationCategories")
                    ?: root.optJSONArray("memorization")
                    ?: root.optJSONArray("ezberlerim")
                if (memorizationJsonArray != null) {
                    hasCategoriesPayload = true
                    for (i in 0 until memorizationJsonArray.length()) {
                        memorizationJsonArray.optJSONObject(i)?.let {
                            loadedMemorizations.add(remapCategoryItemMedia(CategoryDataStore.categoryItemFromJson(it), remapUri))
                        }
                    }
                } else if (root.has("raw_preferences") && root.optJSONObject("raw_preferences")?.has("memorization_categories_json") == true) {
                    val str = root.optJSONObject("raw_preferences")?.optString("memorization_categories_json", "") ?: ""
                    if (str.isNotEmpty()) {
                        hasCategoriesPayload = true
                        val arr = JSONArray(str)
                        for (i in 0 until arr.length()) {
                            arr.optJSONObject(i)?.let {
                                loadedMemorizations.add(remapCategoryItemMedia(CategoryDataStore.categoryItemFromJson(it), remapUri))
                            }
                        }
                    }
                }
                loadedMemorizations.removeAll { CategoryDataStore.isProtectedCategory(it) }
            }

            // 6. Notifications & Global Settings
            if (scope.includeNotifications) {
                val notifArray = root.optJSONArray("notifications")
                    ?: root.optJSONArray("reminders")
                    ?: root.optJSONArray("alarms")
                if (notifArray != null) {
                    val notifList = mutableListOf<ZikirNotification>()
                    for (i in 0 until notifArray.length()) {
                        val nObj = notifArray.optJSONObject(i) ?: continue
                        val daysList = mutableListOf<Int>()
                        val dArr = nObj.optJSONArray("days")
                        if (dArr != null) {
                            for (j in 0 until dArr.length()) daysList.add(dArr.getInt(j))
                        }
                        notifList.add(
                            ZikirNotification(
                                id = nObj.optString("id", UUID.randomUUID().toString()),
                                title = nObj.optString("title", "Not Hatırlatıcı"),
                                hour = nObj.optInt("hour", 9),
                                minute = nObj.optInt("minute", 0),
                                days = if (daysList.isNotEmpty()) daysList else listOf(1, 2, 3, 4, 5, 6, 7),
                                isEnabled = nObj.optBoolean("isEnabled", true),
                                soundMode = nObj.optString("soundMode", "sound"),
                                label = nObj.optString("label", "Her gün"),
                                soundName = nObj.optString("soundName", "Tüm bildirim sesleri"),
                                vibrate = nObj.optBoolean("vibrate", true),
                                deleteAfter = nObj.optBoolean("deleteAfter", false)
                            )
                        )
                    }
                    ZikirReminderManager.setAllNotifications(context, notifList)
                    restoredNotifsCount = notifList.size
                }
                val notifSettings = root.optJSONObject("notification_settings")
                if (notifSettings != null) {
                    ZikirReminderManager.setGlobalSettings(
                        context = context,
                        notificationsEnabled = notifSettings.optBoolean("global_notifications_enabled", false),
                        soundEnabled = notifSettings.optBoolean("global_sound", true),
                        vibrateEnabled = notifSettings.optBoolean("global_vibrate", true),
                        soundName = notifSettings.optString("global_sound_name", "Tüm bildirim sesleri")
                    )
                }
            }

            // 7. Reading Filters
            if (scope.includePreferences) {
                val fObj = root.optJSONObject("reading_filters")
                    ?: root.optJSONObject("filters")
                    ?: root.optJSONObject("readingFilter")
                if (fObj != null) {
                    if (fObj.has("filterActive")) ReadingFilterManager.setFilterActive(context, fObj.optBoolean("filterActive", false))
                    if (fObj.has("filterIntensity")) ReadingFilterManager.setIntensity(context, fObj.optDouble("filterIntensity", 0.25).toFloat())
                    if (fObj.has("filterColorIndex")) ReadingFilterManager.setColorIndex(context, fObj.optInt("filterColorIndex", 0))
                }

                // 7b. Note Page ("Benim Notum") Typography & Position Settings
                val noteObj = root.optJSONObject("note_page_settings") ?: root.optJSONObject("notePageSettings")
                if (noteObj != null) {
                    if (noteObj.has("noteFontSizePx")) {
                        editor.putInt(
                            "reader_font_size_px_notes",
                            noteObj.optInt(
                                "noteFontSizePx",
                                com.example.ui.components.REFERENCE_PAGINATION_FONT_SIZE_PX
                            )
                        )
                    }
                    if (noteObj.has("globalNotesNormalOffsetDp")) {
                        editor.putInt(
                            "reader_global_normal_text_vertical_offset_dp_notes",
                            noteObj.optInt("globalNotesNormalOffsetDp", 0)
                        )
                    }
                    if (noteObj.has("globalNotesFullOffsetDp")) {
                        editor.putInt(
                            "reader_global_full_text_vertical_offset_dp_notes",
                            noteObj.optInt("globalNotesFullOffsetDp", 0)
                        )
                    }
                    if (noteObj.has("globalNotesLineSpacingOffset")) {
                        editor.putInt(
                            "reader_global_line_spacing_offset_notes",
                            noteObj.optInt("globalNotesLineSpacingOffset", 0)
                        )
                    }
                    if (noteObj.has("globalNotesLetterSpacingOffset")) {
                        editor.putFloat(
                            "reader_global_letter_spacing_offset_notes",
                            noteObj.optDouble("globalNotesLetterSpacingOffset", 0.0).toFloat()
                        )
                    }
                    val perZikirObj = noteObj.optJSONObject("perZikirOverrides")
                    if (perZikirObj != null) {
                        val zKeys = perZikirObj.keys()
                        while (zKeys.hasNext()) {
                            val zKey = zKeys.next()
                            if (zKey.isBlank()) continue
                            val zObj = perZikirObj.optJSONObject(zKey) ?: continue
                            if (zObj.has("normalOffsetDp")) {
                                editor.putInt(
                                    "reader_normal_text_vertical_offset_dp_${zKey}_notes",
                                    zObj.optInt("normalOffsetDp", 0)
                                )
                            }
                            if (zObj.has("fullOffsetDp")) {
                                editor.putInt(
                                    "reader_full_text_vertical_offset_dp_${zKey}_notes",
                                    zObj.optInt("fullOffsetDp", 0)
                                )
                            }
                            if (zObj.has("lineSpacingOffset")) {
                                editor.putInt(
                                    "reader_line_spacing_offset_${zKey}_notes",
                                    zObj.optInt("lineSpacingOffset", 0)
                                )
                            }
                            if (zObj.has("letterSpacingOffset")) {
                                editor.putFloat(
                                    "reader_letter_spacing_offset_${zKey}_notes",
                                    zObj.optDouble("letterSpacingOffset", 0.0).toFloat()
                                )
                            }
                        }
                    }
                }
            }

            // 8. User Annotations
            if (scope.includeAnnotations) {
                val annotationsArr = root.optJSONArray("user_annotations") ?: root.optJSONArray("userAnnotations")
                if (annotationsArr != null) {
                    for (i in 0 until annotationsArr.length()) {
                        val annObj = annotationsArr.optJSONObject(i) ?: continue
                        loadedAnnotations.add(
                            UserAnnotationEntity(
                                id = annObj.getString("id"),
                                verseId = annObj.getString("verseId"),
                                start = annObj.getInt("start"),
                                end = annObj.getInt("end"),
                                isBold = annObj.optBoolean("isBold", false),
                                isItalic = annObj.optBoolean("isItalic", false),
                                isUnderline = annObj.optBoolean("isUnderline", false),
                                colorHex = if (annObj.has("colorHex") && !annObj.isNull("colorHex")) annObj.getString("colorHex") else null,
                                note = if (annObj.has("note") && !annObj.isNull("note")) annObj.getString("note") else null
                            )
                        )
                    }
                }
            }
        }

        if (scope.includeCategories && hasCategoriesPayload) {
            val rArr = JSONArray()
            loadedRecords.forEach { rArr.put(CategoryDataStore.categoryItemToJson(it)) }
            editor.putString("records_categories_json", rArr.toString())
            editor.putString("records_categories_persistent_backup", rArr.toString())

            val mArr = JSONArray()
            loadedMemorizations.forEach { mArr.put(CategoryDataStore.categoryItemToJson(it)) }
            editor.putString("memorization_categories_json", mArr.toString())
            editor.putString("memorization_categories_persistent_backup", mArr.toString())
        }

        val dateFormat = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("tr", "TR"))
        editor.putString("last_restore_date", dateFormat.format(Date()))
        editor.commit()

        // Build Room entities synchronously inside single atomic transaction
        val restoredZikirEntities = if (scope.includeEsmaCustomizations) {
            restoredZikirDataMap.map { (cardNum, data) ->
                ZikirUserDataEntity(
                    cardNumber = cardNum,
                    title = data.title,
                    cardSubtitle = data.cardSubtitle,
                    arabicReading1 = data.arabicReading1,
                    arabicReading2 = data.arabicReading2,
                    turkishTranslation = data.turkishTranslation,
                    virtuesAndSecrets = data.virtuesAndSecrets,
                    userNote = data.userNote,
                    coverImageUri = data.coverImageUri,
                    coverImageUri169 = data.coverImageUri169,
                    visualNoteImageUris = data.visualNoteImageUris.joinToString(",")
                )
            }
        } else {
            emptyList()
        }

        val catEntities = mutableListOf<CategoryEntity>()
        val zikirEntities = mutableListOf<CustomZikirEntity>()
        if (scope.includeCategories && hasCategoriesPayload) {
            fun collectEntities(category: CategoryItem, parentId: String?, order: Int) {
                catEntities.add(
                    CategoryEntity(
                        id = category.id,
                        name = category.name,
                        type = category.type,
                        coverImageUri = category.coverImageUri,
                        coverImageUri169 = category.coverImageUri169,
                        innerTitle = category.innerTitle,
                        orderIndex = order,
                        parentCategoryId = parentId
                    )
                )
                category.zikirs.forEach { z ->
                    zikirEntities.add(
                        CustomZikirEntity(
                            id = z.id,
                            categoryId = category.id,
                            title = z.title,
                            cardSubtitle = z.cardSubtitle,
                            customNumber = z.customNumber,
                            arabicReading1 = z.arabicReading1,
                            arabicReading2 = z.arabicReading2,
                            turkishTranslation = z.turkishTranslation,
                            virtuesAndSecrets = z.virtuesAndSecrets,
                            coverImageUri = z.coverImageUri,
                            coverImageUri169 = z.coverImageUri169,
                            visualNoteImageUris = z.visualNoteImageUris.joinToString(","),
                            userNote = z.userNote,
                            selectedArabicTextColor = z.selectedArabicTextColor,
                            createdAt = z.createdAt
                        )
                    )
                }
                category.subCategories.forEachIndexed { idx, sub ->
                    collectEntities(sub, category.id, idx)
                }
            }
            val combined = loadedRecords.map {
                if (CategoryDataStore.isProtectedCategory(it)) it.copy(type = "records") else it
            } + loadedMemorizations.filter { !CategoryDataStore.isProtectedCategory(it) }
            combined.forEachIndexed { idx, cat -> collectEntities(cat, null, idx) }
        }

        val db = AppDatabase.getDatabase(context)
        db.withTransaction {
            if (scope.includeAnnotations) {
                db.userAnnotationDao().deleteAll()
                if (loadedAnnotations.isNotEmpty()) {
                    db.userAnnotationDao().insertAll(loadedAnnotations)
                    restoredAnnotationsCount = loadedAnnotations.size
                }
            }
            if (scope.includeEsmaCustomizations) {
                db.zikirUserDataDao().deleteAll()
                if (restoredZikirEntities.isNotEmpty()) {
                    db.zikirUserDataDao().insertAll(restoredZikirEntities)
                }
            }
            if (scope.includeCategories && hasCategoriesPayload) {
                db.categoryDao().deleteAllCategories()
                db.customZikirDao().deleteAllCustomZikirs()
                if (catEntities.isNotEmpty()) db.categoryDao().insertAllCategories(catEntities)
                if (zikirEntities.isNotEmpty()) db.customZikirDao().insertAllCustomZikirs(zikirEntities)
            }
        }

        // Update Compose Snapshot states cleanly on Main thread
        withContext(Dispatchers.Main) {
            if (scope.includeEsmaCustomizations) {
                ZikirDataStore.zikirDataMap.keys.filter { it > ZikirDataStore.CORE_CARD_COUNT }.forEach {
                    ZikirDataStore.zikirDataMap.remove(it)
                }
                for (i in 1..ZikirDataStore.CORE_CARD_COUNT) {
                    if (!restoredZikirDataMap.containsKey(i)) {
                        val current = ZikirDataStore.getData(i)
                        ZikirDataStore.setAllData(
                            i,
                            current.copy(
                                userNote = "",
                                coverImageUri = null,
                                coverImageUri169 = null,
                                visualNoteImageUris = emptyList()
                            )
                        )
                    }
                }
                restoredZikirDataMap.forEach { (cardNum, data) ->
                    ZikirDataStore.setAllData(cardNum, data)
                }
            }
            if (scope.includeCategories && hasCategoriesPayload) {
                CategoryDataStore.recordsCategories.clear()
                CategoryDataStore.recordsCategories.addAll(loadedRecords)
                CategoryDataStore.memorizationCategories.clear()
                CategoryDataStore.memorizationCategories.addAll(loadedMemorizations)
            }
            if (scope.includePreferences) {
                ElementVisibilityManager.load(context)
                ArabicSeparatorManager.load(context)
                com.example.ui.components.ZikirCounterPreferences.load(context)
                ReadingFilterManager.init(context, forceReload = true)
                DailyVirdHatimManager.load(context, force = true)
            }
            com.example.ui.components.bumpReaderProgressRevision()
        }
        if (scope.includeAnnotations) {
            UserAnnotationStore.reload(context)
        }

        val (recCats, recZikirs) = countCategoriesAndZikirs(
            if (scope.includeCategories && hasCategoriesPayload) loadedRecords else CategoryDataStore.recordsCategories.toList()
        )
        val (memCats, memZikirs) = countCategoriesAndZikirs(
            if (scope.includeCategories && hasCategoriesPayload) loadedMemorizations else CategoryDataStore.memorizationCategories.toList()
        )
        val combinedRecCats = recCats + memCats
        val combinedRecZikirs = recZikirs + memZikirs
        val homeZikirCount = ZikirDataStore.getAllCardNumbers().size
        val totalCats = 1 + combinedRecCats
        val totalZikirs = homeZikirCount + combinedRecZikirs

        val messageLines = mutableListOf<String>()
        messageLines.add("Yedek başarıyla geri yüklendi!\n")
        messageLines.add("• Ana Sayfa: 1 Kategori ($homeZikirCount Gün)")
        messageLines.add("• Aylık Notlar: $combinedRecCats Kategori ($combinedRecZikirs Not)")
        messageLines.add("• Toplam: $totalCats Kategori ($totalZikirs Not)\n")
        if (restoredNotesCount > 0) messageLines.add("• $restoredNotesCount Özel Not & Başlık")
        if (restoredAddedEsmasCount > 0) messageLines.add("• $restoredAddedEsmasCount Eklenen Bölüm")
        if (restoredAnnotationsCount > 0) messageLines.add("• $restoredAnnotationsCount Metin İşaretlemesi")
        if (restoredNotifsCount > 0) messageLines.add("• $restoredNotifsCount Hatırlatıcı / Alarm")
        if (mediaRemap.isNotEmpty()) messageLines.add("• ${mediaRemap.size} Görsel / Kapak Fotoğrafı")
        if (scope.includePreferences) messageLines.add("• Görünüm ve Uygulama Ayarları")

        return messageLines.joinToString("\n")
    }

    private fun buildExportSummaryMessage(context: Context, mediaCount: Int, byteSize: Long): String {
        val (recCats, recZikirs) = countCategoriesAndZikirs(CategoryDataStore.recordsCategories.toList())
        val (memCats, memZikirs) = countCategoriesAndZikirs(CategoryDataStore.memorizationCategories.toList())
        val combinedRecCats = recCats + memCats
        val combinedRecZikirs = recZikirs + memZikirs
        val homeZikirCount = ZikirDataStore.getAllCardNumbers().size
        val totalCats = 1 + combinedRecCats
        val totalZikirs = homeZikirCount + combinedRecZikirs
        val sizeStr = BackupArchiveHelper.formatByteSize(byteSize)

        val lines = mutableListOf<String>()
        lines.add("Yedek paketi başarıyla oluşturuldu ($sizeStr).\n")
        lines.add("• Ana Sayfa: 1 Kategori ($homeZikirCount Gün)")
        lines.add("• Aylık Notlar: $combinedRecCats Kategori ($combinedRecZikirs Not)")
        lines.add("• Toplam: $totalCats Kategori ($totalZikirs Not)")
        if (mediaCount > 0) lines.add("• $mediaCount Kapak & Görsel Not Fotoğrafı")
        lines.add("• SHA-256 Bütünlük Koruması ve Ayarlar")
        return lines.joinToString("\n")
    }

    // Legacy synchronous compatibility wrappers
    fun createBackupJson(context: Context): String {
        val json = runBlocking(Dispatchers.IO) {
            buildBackupJsonInternal(context, collector = null)
        }
        markBackupSaved(context)
        return json
    }

    fun restoreBackupJson(context: Context, jsonString: String): String {
        return runBlocking(Dispatchers.IO) {
            val preview = parsePreviewFromJson(
                rawJson = jsonString,
                format = "JSON",
                checksumValid = null,
                hasChecksum = false,
                appVersionFromManifest = "",
                mediaFilesCount = 0,
                totalSizeBytes = jsonString.toByteArray(Charsets.UTF_8).size.toLong(),
                zipTempDir = null
            )
            executeRestore(context, preview, RestoreScope())
        }
    }

    fun getBackupSummaryMessage(context: Context): String {
        val (recCats, recZikirs) = countCategoriesAndZikirs(CategoryDataStore.recordsCategories.toList())
        val (memCats, memZikirs) = countCategoriesAndZikirs(CategoryDataStore.memorizationCategories.toList())
        val combinedRecCats = recCats + memCats
        val combinedRecZikirs = recZikirs + memZikirs
        val homeZikirCount = ZikirDataStore.getAllCardNumbers().size
        val totalCats = 1 + combinedRecCats
        val totalZikirs = homeZikirCount + combinedRecZikirs

        return listOf(
            "Yedek cihaza başarıyla kaydedildi!\n",
            "• Ana Sayfa: 1 Kategori ($homeZikirCount Gün)",
            "• Aylık Notlar: $combinedRecCats Kategori ($combinedRecZikirs Not)",
            "• Toplam: $totalCats Kategori ($totalZikirs Not)\n",
            "• Tüm Görünüm ve Uygulama Ayarları"
        ).joinToString("\n")
    }

    fun getLastBackupDate(context: Context): String {
        val prefs = com.example.data.preferences.AppPreferencesManager.prefs(
            context,
            com.example.data.preferences.AppPrefStore.MAIN
        )
        return prefs.getString("last_backup_date", null)
            ?: prefs.getString("last_restore_date", null)
            ?: "Henüz yedek alınmadı"
    }
}
