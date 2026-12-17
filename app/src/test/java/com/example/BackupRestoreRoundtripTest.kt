package com.example

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.example.ui.screens.BackupArchiveHelper
import com.example.ui.screens.BackupRestoreManager
import com.example.ui.screens.RestoreScope
import com.example.ui.screens.ZikirDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BackupRestoreRoundtripTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        ZikirDataStore.zikirDataMap.clear()
        Dispatchers.resetMain()
    }

    @Test
    fun `zip export inspect and restore roundtrip succeeds with sha256 verified`() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            ZikirDataStore.zikirDataMap.clear()
            kotlinx.coroutines.withContext(Dispatchers.IO) {
                com.example.data.database.AppDatabase.getDatabase(context).clearAllTables()
            }
            ZikirDataStore.setAllData(
                1,
                com.example.ui.screens.ZikirData(
                    title = "Örnek Bölüm",
                    arabicReading1 = "Örnek Metin 1",
                    arabicReading2 = "Örnek Metin 2",
                    turkishTranslation = "Örnek Açıklama",
                    virtuesAndSecrets = "",
                    userNote = "Test Notu"
                )
            )
            val prefs = context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE)
            prefs.edit()
                .putString("selectedThemeColorId", "emerald")
                .putString("zikir_note_1", "Test Notu")
                .commit()

            val exportFile = File(context.cacheDir, "test_export_roundtrip.zip")
            if (exportFile.exists()) exportFile.delete()
            val exportUri = Uri.fromFile(exportFile)

            val exportProgressSteps = mutableListOf<Float>()
            val exportResult = BackupRestoreManager.exportBackupToUri(
                context = context,
                uri = exportUri,
                onProgress = { p, _ -> exportProgressSteps.add(p) }
            )

            assertTrue("Exported zip must be non-empty", exportFile.exists() && exportFile.length() > 0L)
            assertTrue("Export result byteSize must be > 0", exportResult.byteSize > 0L)
            assertEquals(1.0f, exportProgressSteps.last(), 0.001f)

            val summaryBefore = BackupRestoreManager.getDeviceDataSummary(context)
            assertTrue("customNotesCount should include test note", summaryBefore.customNotesCount >= 1)
            assertTrue("settingsCount should include customized theme setting", summaryBefore.settingsCount >= 1)

            // Mutate prefs & store to confirm restore actually restores original values
            ZikirDataStore.setAllData(
                1,
                com.example.ui.screens.ZikirData(
                    title = "Örnek Bölüm",
                    userNote = ""
                )
            )
            prefs.edit()
                .putString("selectedThemeColorId", "slate")
                .putString("zikir_note_1", "")
                .commit()

            val preview = BackupRestoreManager.inspectBackupUri(context, exportUri)
            try {
                assertEquals("ZIP", preview.format)
                assertTrue("SHA-256 integrity must verify true", preview.checksumValid == true)
                assertTrue("Preview totalSizeBytes must be > 0", preview.totalSizeBytes > 0L)
                assertEquals(summaryBefore.customNotesCount, preview.customNotesCount)
                assertEquals(summaryBefore.visualNotesCount, preview.visualNotesCount)
                assertEquals(summaryBefore.coverImagesCount, preview.coverImagesCount)
                assertEquals(summaryBefore.notificationsCount, preview.notificationsCount)
                assertEquals(summaryBefore.settingsCount, preview.settingsCount)

                BackupRestoreManager.executeRestore(
                    context = context,
                    preview = preview,
                    scope = RestoreScope()
                )
            } finally {
                preview.cleanup()
            }

            assertEquals("emerald", prefs.getString("selectedThemeColorId", null))
            assertEquals("Test Notu", ZikirDataStore.getData(1).userNote)

            exportFile.delete()
        }
    }

    @Test
    fun `inspectBackupUri throws clear error on zero byte file`() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val emptyFile = File(context.cacheDir, "empty_backup.zip")
            emptyFile.writeBytes(ByteArray(0))

            try {
                BackupRestoreManager.inspectBackupUri(context, Uri.fromFile(emptyFile))
                fail("Expected IllegalArgumentException for empty backup file")
            } catch (e: IllegalArgumentException) {
                assertTrue(
                    "Error message should explain 0-byte file: ${e.message}",
                    e.message?.contains("boş (0 bayt)") == true
                )
            } finally {
                emptyFile.delete()
            }
        }
    }

    @Test
    fun `auto backup snapshot roundtrip and delete works`() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val snapshot = BackupRestoreManager.saveAutoBackupSnapshot(context)
            assertTrue(snapshot != null && snapshot.sizeBytes > 0L)

            val entries = BackupRestoreManager.getAutoBackups(context)
            assertFalse(entries.isEmpty())

            val preview = BackupRestoreManager.inspectBackupFile(context, File(snapshot!!.filePath))
            try {
                assertEquals("ZIP", preview.format)
                assertTrue(preview.checksumValid == true)
            } finally {
                preview.cleanup()
            }

            assertTrue(BackupRestoreManager.deleteAutoBackup(snapshot.filePath))
        }
    }

    @Test
    fun `zip stream check rejects non zip bytes`() {
        val plainJson = "{\"version\":3}".toByteArray()
        assertFalse(BackupArchiveHelper.isZipStreamHeader(plainJson, plainJson.size))
    }

    @Test
    fun `zip export and restore preserves Benim Notum typography and vertical offsets`() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val prefs = context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE)
            com.example.ui.components.saveNotePageFontSizePx(context, 52)
            com.example.ui.components.saveNotePageNormalVerticalOffsetDp(context, "1", 18)
            com.example.ui.components.saveNotePageFullVerticalOffsetDp(context, "1", -12)
            com.example.ui.components.saveNotePageLineSpacingOffset(context, "1", 6)
            com.example.ui.components.saveNotePageLetterSpacingOffset(context, "1", 1.0f)
            com.example.ui.screens.ElementVisibilityManager.updateGlobalNotesNormalOffset(context, 10)
            com.example.ui.screens.ElementVisibilityManager.updateGlobalNotesFullOffset(context, -8)
            com.example.ui.screens.ElementVisibilityManager.updateGlobalNotesLineSpacing(context, 4)
            com.example.ui.screens.ElementVisibilityManager.updateGlobalNotesLetterSpacing(context, 0.5f)

            val exportFile = File(context.cacheDir, "test_note_settings_roundtrip.zip")
            if (exportFile.exists()) exportFile.delete()
            val exportUri = Uri.fromFile(exportFile)

            BackupRestoreManager.exportBackupToUri(context = context, uri = exportUri)

            // Mutate / wipe note settings before restoring
            prefs.edit()
                .remove("reader_font_size_px_notes")
                .remove("reader_normal_text_vertical_offset_dp_1_notes")
                .remove("reader_full_text_vertical_offset_dp_1_notes")
                .remove("reader_line_spacing_offset_1_notes")
                .remove("reader_letter_spacing_offset_1_notes")
                .remove("reader_global_normal_text_vertical_offset_dp_notes")
                .remove("reader_global_full_text_vertical_offset_dp_notes")
                .remove("reader_global_line_spacing_offset_notes")
                .remove("reader_global_letter_spacing_offset_notes")
                .commit()
            com.example.ui.screens.ElementVisibilityManager.load(context)

            val preview = BackupRestoreManager.inspectBackupUri(context, exportUri)
            try {
                BackupRestoreManager.executeRestore(
                    context = context,
                    preview = preview,
                    scope = RestoreScope()
                )
            } finally {
                preview.cleanup()
            }

            assertEquals(52, com.example.ui.components.loadNotePageFontSizePx(context))
            assertEquals(18, com.example.ui.components.loadNotePageNormalVerticalOffsetDp(context, "1"))
            assertEquals(-12, com.example.ui.components.loadNotePageFullVerticalOffsetDp(context, "1"))
            assertEquals(6, com.example.ui.components.loadNotePageLineSpacingOffset(context, "1"))
            assertEquals(1.0f, com.example.ui.components.loadNotePageLetterSpacingOffset(context, "1"), 0.001f)
            assertEquals(10, com.example.ui.screens.ElementVisibilityManager.globalNotesNormalOffsetDp)
            assertEquals(-8, com.example.ui.screens.ElementVisibilityManager.globalNotesFullOffsetDp)
            assertEquals(4, com.example.ui.screens.ElementVisibilityManager.globalNotesLineSpacingOffset)
            assertEquals(0.5f, com.example.ui.screens.ElementVisibilityManager.globalNotesLetterSpacingOffset, 0.001f)

            exportFile.delete()
        }
    }
}
