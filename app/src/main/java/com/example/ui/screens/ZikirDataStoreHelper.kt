package com.example.ui.screens

import android.content.Context
import com.example.data.database.AppDatabase
import com.example.data.entity.ZikirUserDataEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private val zikirDbScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
private val zikirDbMutex = Mutex()

fun loadZikirUserData(context: Context) {
    zikirDbScope.launch {
        zikirDbMutex.withLock {
            try {
                val db = AppDatabase.getDatabase(context)
                val allData = db.zikirUserDataDao().getAll()
                val resolvedUpdates = ArrayList<Pair<Int, ZikirData>>(allData.size)
                allData.forEach { entity ->
                    val defaultCalendar = com.example.dream.DreamCalendarManager.buildDefaultCardData(entity.cardNumber)
                    val zikirData = ZikirData(
                        title = entity.title?.takeIf { it.isNotBlank() } ?: defaultCalendar.title,
                        cardSubtitle = entity.cardSubtitle?.takeIf { it.isNotBlank() } ?: defaultCalendar.cardSubtitle,
                        arabicReading1 = entity.arabicReading1,
                        arabicReading2 = entity.arabicReading2,
                        turkishTranslation = entity.turkishTranslation,
                        virtuesAndSecrets = entity.virtuesAndSecrets,
                        userNote = entity.userNote,
                        coverImageUri = entity.coverImageUri,
                        coverImageUri169 = entity.coverImageUri169,
                        visualNoteImageUris = if (entity.visualNoteImageUris.isEmpty()) {
                            emptyList()
                        } else {
                            entity.visualNoteImageUris.split(",")
                        }
                    )
                    resolvedUpdates.add(entity.cardNumber to zikirData)
                }

                withContext(Dispatchers.Main) {
                    com.example.dream.DreamCalendarManager.ensureYearCardsInitialized()
                    resolvedUpdates.forEach { (cardNum, zikirData) ->
                        ZikirDataStore.zikirDataMap[cardNum] = zikirData
                        if (CategoryDataStore.recordsCategories.isNotEmpty() || CategoryDataStore.memorizationCategories.isNotEmpty()) {
                            CategoryDataStore.syncCoreEsmaToAllCategories(cardNum, zikirData)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

fun saveZikirUserData(context: Context, cardNumber: Int, data: ZikirData) {
    zikirDbScope.launch {
        zikirDbMutex.withLock {
            try {
                val db = AppDatabase.getDatabase(context)
                val entity = ZikirUserDataEntity(
                    cardNumber = cardNumber,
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
                db.zikirUserDataDao().insert(entity)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
