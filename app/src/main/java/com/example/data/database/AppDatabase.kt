package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.CategoryDao
import com.example.data.dao.CustomZikirDao
import com.example.data.dao.DreamSymbolDao
import com.example.data.dao.UserAnnotationDao
import com.example.data.dao.ZikirUserDataDao
import com.example.data.entity.CategoryEntity
import com.example.data.entity.CustomZikirEntity
import com.example.data.entity.DreamSymbolOverrideEntity
import com.example.data.entity.UserAnnotationEntity
import com.example.data.entity.ZikirUserDataEntity

@Database(
    entities = [
        UserAnnotationEntity::class,
        ZikirUserDataEntity::class,
        CategoryEntity::class,
        CustomZikirEntity::class,
        DreamSymbolOverrideEntity::class
    ],
    version = 7,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userAnnotationDao(): UserAnnotationDao
    abstract fun zikirUserDataDao(): ZikirUserDataDao
    abstract fun categoryDao(): CategoryDao
    abstract fun customZikirDao(): CustomZikirDao
    abstract fun dreamSymbolDao(): DreamSymbolDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2: Migration = createIdempotentMigration(1, 2)
        val MIGRATION_2_3: Migration = createIdempotentMigration(2, 3)
        val MIGRATION_3_4: Migration = createIdempotentMigration(3, 4)
        val MIGRATION_4_5: Migration = createIdempotentMigration(4, 5)
        val MIGRATION_5_6: Migration = createIdempotentMigration(5, 6)
        val MIGRATION_6_7: Migration = createIdempotentMigration(6, 7)

        val ALL_MIGRATIONS: Array<Migration> = arrayOf(
            MIGRATION_1_2,
            MIGRATION_2_3,
            MIGRATION_3_4,
            MIGRATION_4_5,
            MIGRATION_5_6,
            MIGRATION_6_7
        )

        private fun createIdempotentMigration(startVersion: Int, endVersion: Int): Migration {
            return object : Migration(startVersion, endVersion) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    ensureSchemaUpToV6(db)
                    ensureSchemaUpToV7(db)
                }
            }
        }

        internal fun ensureSchemaUpToV6(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `user_annotations` (
                    `id` TEXT NOT NULL,
                    `verseId` TEXT NOT NULL,
                    `start` INTEGER NOT NULL,
                    `end` INTEGER NOT NULL,
                    `isBold` INTEGER NOT NULL,
                    `isItalic` INTEGER NOT NULL,
                    `isUnderline` INTEGER NOT NULL,
                    `colorHex` TEXT,
                    `note` TEXT,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `zikir_user_data` (
                    `cardNumber` INTEGER NOT NULL,
                    `title` TEXT,
                    `cardSubtitle` TEXT,
                    `arabicReading1` TEXT NOT NULL,
                    `arabicReading2` TEXT NOT NULL,
                    `turkishTranslation` TEXT NOT NULL,
                    `virtuesAndSecrets` TEXT NOT NULL,
                    `userNote` TEXT NOT NULL,
                    `coverImageUri` TEXT,
                    `coverImageUri169` TEXT,
                    `visualNoteImageUris` TEXT NOT NULL,
                    PRIMARY KEY(`cardNumber`)
                )
                """.trimIndent()
            )
            addColumnIfMissing(db, "zikir_user_data", "title", "TEXT")
            addColumnIfMissing(db, "zikir_user_data", "cardSubtitle", "TEXT")
            addColumnIfMissing(db, "zikir_user_data", "coverImageUri", "TEXT")
            addColumnIfMissing(db, "zikir_user_data", "coverImageUri169", "TEXT")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `categories` (
                    `id` TEXT NOT NULL,
                    `name` TEXT NOT NULL,
                    `type` TEXT NOT NULL,
                    `coverImageUri` TEXT,
                    `coverImageUri169` TEXT,
                    `innerTitle` TEXT,
                    `orderIndex` INTEGER NOT NULL,
                    `parentCategoryId` TEXT,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
            addColumnIfMissing(db, "categories", "coverImageUri", "TEXT")
            addColumnIfMissing(db, "categories", "coverImageUri169", "TEXT")
            addColumnIfMissing(db, "categories", "innerTitle", "TEXT")
            addColumnIfMissing(db, "categories", "orderIndex", "INTEGER NOT NULL DEFAULT 0")
            addColumnIfMissing(db, "categories", "parentCategoryId", "TEXT")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `custom_zikirs` (
                    `id` TEXT NOT NULL,
                    `categoryId` TEXT NOT NULL,
                    `title` TEXT NOT NULL,
                    `cardSubtitle` TEXT NOT NULL,
                    `customNumber` TEXT,
                    `arabicReading1` TEXT NOT NULL,
                    `arabicReading2` TEXT NOT NULL,
                    `turkishTranslation` TEXT NOT NULL,
                    `virtuesAndSecrets` TEXT NOT NULL,
                    `coverImageUri` TEXT,
                    `coverImageUri169` TEXT,
                    `visualNoteImageUris` TEXT NOT NULL,
                    `userNote` TEXT NOT NULL,
                    `selectedArabicTextColor` TEXT NOT NULL,
                    `createdAt` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
            addColumnIfMissing(db, "custom_zikirs", "cardSubtitle", "TEXT NOT NULL DEFAULT ''")
            addColumnIfMissing(db, "custom_zikirs", "customNumber", "TEXT")
            addColumnIfMissing(db, "custom_zikirs", "coverImageUri", "TEXT")
            addColumnIfMissing(db, "custom_zikirs", "coverImageUri169", "TEXT")
            addColumnIfMissing(db, "custom_zikirs", "selectedArabicTextColor", "TEXT NOT NULL DEFAULT '#1E293B'")
        }

        internal fun ensureSchemaUpToV7(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `dream_symbol_overrides` (
                    `id` TEXT NOT NULL,
                    `name` TEXT NOT NULL,
                    `categoryId` TEXT NOT NULL,
                    `aliasesCsv` TEXT NOT NULL,
                    `generalMeaning` TEXT NOT NULL,
                    `reflectionQuestion` TEXT NOT NULL,
                    `personalMeaning` TEXT NOT NULL,
                    `isCustom` INTEGER NOT NULL,
                    `isFavorite` INTEGER NOT NULL,
                    `updatedAt` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
        }

        private fun addColumnIfMissing(
            db: SupportSQLiteDatabase,
            tableName: String,
            columnName: String,
            columnDefinition: String
        ) {
            val existingColumns = mutableSetOf<String>()
            db.query("PRAGMA table_info(`$tableName`)").use { cursor ->
                val nameIndex = cursor.getColumnIndex("name")
                while (cursor.moveToNext()) {
                    if (nameIndex >= 0) {
                        existingColumns.add(cursor.getString(nameIndex))
                    }
                }
            }
            if (columnName !in existingColumns) {
                db.execSQL("ALTER TABLE `$tableName` ADD COLUMN `$columnName` $columnDefinition")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    .addMigrations(*ALL_MIGRATIONS)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

