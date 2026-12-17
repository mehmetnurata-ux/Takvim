package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.database.AppDatabase
import com.example.data.preferences.AppPrefStore
import com.example.data.preferences.AppPreferencesManager
import com.example.ui.screens.CustomZikir
import com.example.ui.screens.CustomZikirReaderScreen
import com.example.ui.screens.ReaderScreen
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ArchitectureGroup4RobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun roomMigrationFromLegacyV1PreservesUserAnnotationsAndZikirDataWithoutDestruction() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "test_migration_v1_${System.nanoTime()}.db"
        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()
        if (dbFile.exists()) dbFile.delete()

        // Create a pre-populated v1 SQLite database missing newer tables and newer columns
        val legacyHelper = object : SQLiteOpenHelper(context, dbName, null, 1) {
            override fun onCreate(db: SQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `user_annotations` (
                        `id` TEXT NOT NULL PRIMARY KEY,
                        `verseId` TEXT NOT NULL,
                        `start` INTEGER NOT NULL,
                        `end` INTEGER NOT NULL,
                        `isBold` INTEGER NOT NULL,
                        `isItalic` INTEGER NOT NULL,
                        `isUnderline` INTEGER NOT NULL,
                        `colorHex` TEXT,
                        `note` TEXT
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `zikir_user_data` (
                        `cardNumber` INTEGER NOT NULL PRIMARY KEY,
                        `arabicReading1` TEXT NOT NULL,
                        `arabicReading2` TEXT NOT NULL,
                        `turkishTranslation` TEXT NOT NULL,
                        `virtuesAndSecrets` TEXT NOT NULL,
                        `userNote` TEXT NOT NULL,
                        `visualNoteImageUris` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `user_annotations` (`id`, `verseId`, `start`, `end`, `isBold`, `isItalic`, `isUnderline`, `colorHex`, `note`)
                    VALUES ('ann_1', 'verse_1', 0, 12, 1, 0, 0, '#D97706', 'Korunan not')
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `zikir_user_data` (`cardNumber`, `arabicReading1`, `arabicReading2`, `turkishTranslation`, `virtuesAndSecrets`, `userNote`, `visualNoteImageUris`)
                    VALUES (5, 'Arapca 1', 'Arapca 2', 'Turkce Meal', 'Fazilet', 'Kisisel zikir notum', '')
                    """.trimIndent()
                )
            }

            override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
        }
        legacyHelper.writableDatabase.close()

        val roomDb = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(*AppDatabase.ALL_MIGRATIONS)
            .allowMainThreadQueries()
            .build()

        try {
            val annotations = roomDb.userAnnotationDao().getAll()
            assertEquals(1, annotations.size)
            assertEquals("Korunan not", annotations.first().note)

            val allZikirData = roomDb.zikirUserDataDao().getAll()
            val zikirData = allZikirData.firstOrNull { it.cardNumber == 5 }
            assertNotNull(zikirData)
            assertEquals("Kisisel zikir notum", zikirData?.userNote)
            assertEquals(null, zikirData?.cardSubtitle)

            // Verify v6 tables were created and are writable
            val categories = roomDb.categoryDao().getAllCategories()
            assertTrue(categories.isEmpty())
            val customZikirs = roomDb.customZikirDao().getAllCustomZikirs()
            assertTrue(customZikirs.isEmpty())
        } finally {
            roomDb.close()
            File(dbFile.absolutePath).delete()
        }
    }

    @Test
    fun roomMigrationFromLegacyV3PreservesCategoriesAndCustomZikirs() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "test_migration_v3_${System.nanoTime()}.db"
        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()
        if (dbFile.exists()) dbFile.delete()

        // Build legacy v3 schema directly with missing v4-v6 columns
        val v3Db = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        try {
            v3Db.execSQL("PRAGMA user_version = 3")
            v3Db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `user_annotations` (
                    `id` TEXT NOT NULL PRIMARY KEY,
                    `verseId` TEXT NOT NULL,
                    `start` INTEGER NOT NULL,
                    `end` INTEGER NOT NULL,
                    `isBold` INTEGER NOT NULL,
                    `isItalic` INTEGER NOT NULL,
                    `isUnderline` INTEGER NOT NULL,
                    `colorHex` TEXT,
                    `note` TEXT
                )
                """.trimIndent()
            )
            v3Db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `zikir_user_data` (
                    `cardNumber` INTEGER NOT NULL PRIMARY KEY,
                    `title` TEXT,
                    `arabicReading1` TEXT NOT NULL,
                    `arabicReading2` TEXT NOT NULL,
                    `turkishTranslation` TEXT NOT NULL,
                    `virtuesAndSecrets` TEXT NOT NULL,
                    `userNote` TEXT NOT NULL,
                    `coverImageUri` TEXT,
                    `visualNoteImageUris` TEXT NOT NULL
                )
                """.trimIndent()
            )
            v3Db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `categories` (
                    `id` TEXT NOT NULL PRIMARY KEY,
                    `name` TEXT NOT NULL,
                    `type` TEXT NOT NULL,
                    `coverImageUri` TEXT
                )
                """.trimIndent()
            )
            v3Db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `custom_zikirs` (
                    `id` TEXT NOT NULL PRIMARY KEY,
                    `categoryId` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `arabicReading1` TEXT NOT NULL,
                    `arabicReading2` TEXT NOT NULL,
                    `turkishTranslation` TEXT NOT NULL,
                    `virtuesAndSecrets` TEXT NOT NULL,
                    `coverImageUri` TEXT,
                    `visualNoteImageUris` TEXT NOT NULL,
                    `userNote` TEXT NOT NULL,
                    `createdAt` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            v3Db.execSQL(
                "INSERT INTO `categories` (`id`, `name`, `type`, `coverImageUri`) VALUES ('cat_v3', 'Sabah Evradi', 'records', NULL)"
            )
            v3Db.execSQL(
                """
                INSERT INTO `custom_zikirs` (`id`, `categoryId`, `title`, `arabicReading1`, `arabicReading2`, `turkishTranslation`, `virtuesAndSecrets`, `coverImageUri`, `visualNoteImageUris`, `userNote`, `createdAt`)
                VALUES ('zikir_v3', 'cat_v3', 'Ozel Salavat', 'اللهم صل', 'Allahumme salli', 'Anlami', 'Fazileti', NULL, '', 'Ozel not', 1700000000)
                """.trimIndent()
            )
        } finally {
            v3Db.close()
        }

        val roomDb = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(*AppDatabase.ALL_MIGRATIONS)
            .allowMainThreadQueries()
            .build()

        try {
            val cats = roomDb.categoryDao().getAllCategories()
            assertEquals(1, cats.size)
            assertEquals("Sabah Evradi", cats.first().name)
            assertEquals(0, cats.first().orderIndex)

            val zikirs = roomDb.customZikirDao().getAllCustomZikirs()
            assertEquals(1, zikirs.size)
            assertEquals("Ozel Salavat", zikirs.first().title)
            assertEquals("", zikirs.first().cardSubtitle)
            assertEquals("#1E293B", zikirs.first().selectedArabicTextColor)
            assertEquals("Ozel not", zikirs.first().userNote)
        } finally {
            roomDb.close()
            dbFile.delete()
        }
    }

    @Test
    fun appPreferencesManagerRoutesAllStoresAndPersistsValues() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        assertEquals("app_main_prefs", AppPrefStore.MAIN.fileName)
        assertEquals("app_quick_access_prefs", AppPrefStore.QUICK_ACCESS.fileName)
        assertEquals("zikir_notifications_prefs", AppPrefStore.NOTIFICATIONS.fileName)
        assertEquals("reading_filter_prefs", AppPrefStore.READING_FILTER.fileName)
        assertEquals("user_annotations_store", AppPrefStore.USER_ANNOTATIONS.fileName)

        AppPreferencesManager.edit(context, AppPrefStore.MAIN, commit = true) {
            putString("group4_pref_str", "merkezi_yonetim")
            putInt("group4_pref_int", 42)
            putBoolean("group4_pref_bool", true)
        }

        assertEquals(
            "merkezi_yonetim",
            AppPreferencesManager.getString(context, "group4_pref_str", "", AppPrefStore.MAIN)
        )
        assertEquals(
            42,
            AppPreferencesManager.getInt(context, "group4_pref_int", 0, AppPrefStore.MAIN)
        )
        assertEquals(
            true,
            AppPreferencesManager.getBoolean(context, "group4_pref_bool", false, AppPrefStore.MAIN)
        )
    }

    @Test
    fun mainReaderAndCustomZikirReaderBothUseUnifiedReaderScreenCore() {
        val sampleZikir = CustomZikir(
            id = "group4_reader_zikir",
            title = "Birleşik Çekirdek Zikri",
            arabicReading1 = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            arabicReading2 = "Bismillahirrahmanirrahim",
            turkishTranslation = "Rahman ve Rahim olan Allah'ın adıyla",
            virtuesAndSecrets = "Örnek fazilet metni"
        )

        composeTestRule.setContent {
            CustomZikirReaderScreen(
                zikir = sampleZikir,
                themeColor = Color(0xFF0F766E),
                onEditZikir = {},
                onDeleteZikir = {},
                onBack = {}
            )
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("reader_scroll_container").assertIsDisplayed()
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun mainReaderScreenRendersCardThroughUnifiedReaderScreenCore() {
        com.example.ui.screens.ZikirDataStore.setAllData(
            1,
            com.example.ui.screens.ZikirData(
                title = "Örnek Bölüm",
                arabicReading1 = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                arabicReading2 = "Bismillahirrahmanirrahim",
                turkishTranslation = "Örnek metin",
                virtuesAndSecrets = "Örnek açıklama"
            )
        )
        try {
            composeTestRule.setContent {
                ReaderScreen(
                    cardNumber = 1,
                    themeColor = Color(0xFF0F766E),
                    onBack = {}
                )
            }
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("reader_scroll_container").assertIsDisplayed()
        } finally {
            com.example.ui.screens.ZikirDataStore.zikirDataMap.clear()
        }
    }
}
