package com.example.ui.screens

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import androidx.room.withTransaction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import com.example.data.database.AppDatabase
import com.example.data.entity.CategoryEntity
import com.example.data.entity.CustomZikirEntity

data class CustomZikir(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val cardSubtitle: String = "",
    val customNumber: String? = null,
    val arabicReading1: String = "",
    val arabicReading2: String = "",
    val turkishTranslation: String = "",
    val virtuesAndSecrets: String = "",
    val coverImageUri: String? = null,
    val coverImageUri169: String? = null,
    val visualNoteImageUris: List<String> = emptyList(),
    val userNote: String = "",
    val selectedArabicTextColor: String = "#334155",
    val createdAt: Long = System.currentTimeMillis()
)

data class CategoryItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val type: String, // "records" or "memorization"
    val coverImageUri: String? = null,
    val coverImageUri169: String? = null,
    val innerTitle: String? = null,
    val subCategories: MutableList<CategoryItem> = mutableListOf(),
    val zikirs: MutableList<CustomZikir> = mutableListOf()
)

object CategoryDataStore {
    private var appContext: Context? = null
    val recordsCategories = mutableStateListOf<CategoryItem>()
    val memorizationCategories = mutableStateListOf<CategoryItem>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val dbMutex = Mutex()

    internal fun seedExtraVirdsIfNeeded(
        context: Context,
        recordList: MutableList<CategoryItem>
    ): Boolean = false

    fun isProtectedCategory(category: CategoryItem): Boolean = false

    fun isProtectedCategoryId(categoryId: String): Boolean = false

    fun init(context: Context) {
        appContext = context.applicationContext
        loadFromDb(context)
    }

    fun getCategories(type: String): MutableList<CategoryItem> {
        return if (type == "records") recordsCategories else memorizationCategories
    }

    fun addCategory(type: String, name: String, coverImageUri: String? = null, coverImageUri169: String? = null, innerTitle: String? = null): CategoryItem {
        val newCategory = CategoryItem(
            name = name.trim(),
            type = type,
            coverImageUri = coverImageUri,
            coverImageUri169 = coverImageUri169,
            innerTitle = innerTitle?.trim()?.ifBlank { null }
        )
        if (type == "records") {
            recordsCategories.add(newCategory)
        } else {
            memorizationCategories.add(newCategory)
        }
        appContext?.let { saveToDb(it) }
        return newCategory
    }

    fun addSubCategory(type: String, parentCategoryId: String, name: String, coverImageUri: String? = null, coverImageUri169: String? = null, innerTitle: String? = null): CategoryItem? {
        val list = if (type == "records") recordsCategories else memorizationCategories
        val newSubCategory = CategoryItem(
            name = name.trim(),
            type = type,
            coverImageUri = coverImageUri,
            coverImageUri169 = coverImageUri169,
            innerTitle = innerTitle?.trim()?.ifBlank { null }
        )
        fun findAndAddSub(cats: MutableList<CategoryItem>): Boolean {
            for (i in cats.indices) {
                val cat = cats[i]
                if (cat.id == parentCategoryId) {
                    val subList = cat.subCategories.toMutableList()
                    subList.add(newSubCategory)
                    cats[i] = cat.copy(subCategories = subList)
                    return true
                }
                val subList = cat.subCategories.toMutableList()
                if (findAndAddSub(subList)) {
                    cats[i] = cat.copy(subCategories = subList)
                    return true
                }
            }
            return false
        }
        if (findAndAddSub(list)) {
            appContext?.let { saveToDb(it) }
            return newSubCategory
        }
        return null
    }

    fun updateCategory(type: String, categoryId: String, name: String, coverImageUri: String? = null, coverImageUri169: String? = null, innerTitle: String? = null) {
        val list = if (type == "records") recordsCategories else memorizationCategories
        fun findAndUpdate(cats: MutableList<CategoryItem>): Boolean {
            for (i in cats.indices) {
                val cat = cats[i]
                if (cat.id == categoryId) {
                    cats[i] = cat.copy(name = name.trim(), coverImageUri = coverImageUri, coverImageUri169 = coverImageUri169, innerTitle = innerTitle?.trim()?.ifBlank { null })
                    return true
                }
                val subList = cat.subCategories.toMutableList()
                if (findAndUpdate(subList)) {
                    cats[i] = cat.copy(subCategories = subList)
                    return true
                }
            }
            return false
        }
        if (findAndUpdate(list)) {
            appContext?.let { saveToDb(it) }
        }
    }

    fun findCategoryById(type: String, categoryId: String): CategoryItem? {
        val list = if (type == "records") recordsCategories else memorizationCategories
        fun searchRecursive(cats: List<CategoryItem>): CategoryItem? {
            for (cat in cats) {
                if (cat.id == categoryId) return cat
                val found = searchRecursive(cat.subCategories)
                if (found != null) return found
            }
            return null
        }
        return searchRecursive(list)
    }

    fun moveCategory(type: String, fromIndex: Int, toIndex: Int, saveImmediately: Boolean = false) {
        val list = if (type == "records") recordsCategories else memorizationCategories
        if (fromIndex in list.indices && toIndex in list.indices && fromIndex != toIndex) {
            val item = list.removeAt(fromIndex)
            list.add(toIndex, item)
            if (saveImmediately) {
                appContext?.let { saveToDb(it) }
            }
        }
    }

    fun moveSubCategory(type: String, parentCategoryId: String, fromIndex: Int, toIndex: Int, saveImmediately: Boolean = false) {
        val list = if (type == "records") recordsCategories else memorizationCategories
        fun findAndMove(cats: MutableList<CategoryItem>): Boolean {
            for (i in cats.indices) {
                val cat = cats[i]
                if (cat.id == parentCategoryId) {
                    val subList = cat.subCategories.toMutableList()
                    if (fromIndex in subList.indices && toIndex in subList.indices && fromIndex != toIndex) {
                        val item = subList.removeAt(fromIndex)
                        subList.add(toIndex, item)
                        cats[i] = cat.copy(subCategories = subList)
                        return true
                    }
                }
                val innerSubList = cat.subCategories.toMutableList()
                if (findAndMove(innerSubList)) {
                    cats[i] = cat.copy(subCategories = innerSubList)
                    return true
                }
            }
            return false
        }
        if (findAndMove(list)) {
            if (saveImmediately) {
                appContext?.let { saveToDb(it) }
            }
        }
    }

    fun deleteCategory(type: String, categoryId: String) {
        if (isProtectedCategoryId(categoryId)) {
            return
        }
        val list = if (type == "records") recordsCategories else memorizationCategories
        fun findAndDelete(cats: MutableList<CategoryItem>): Boolean {
            for (i in cats.indices) {
                if (cats[i].id == categoryId) {
                    cats.removeAt(i)
                    return true
                }
                val subList = cats[i].subCategories.toMutableList()
                if (findAndDelete(subList)) {
                    cats[i] = cats[i].copy(subCategories = subList)
                    return true
                }
            }
            return false
        }
        if (findAndDelete(list)) {
            appContext?.let { saveToDb(it) }
        }
    }

    fun addZikirToCategory(type: String, categoryId: String, zikir: CustomZikir) {
        val list = if (type == "records") recordsCategories else memorizationCategories
        fun findAndAdd(cats: MutableList<CategoryItem>): Boolean {
            for (i in cats.indices) {
                val cat = cats[i]
                if (cat.id == categoryId) {
                    val latestZikir = findZikirAcrossAll(zikir.id, zikir.title) ?: zikir
                    val updatedZikirs = cat.zikirs.toMutableList().apply { add(latestZikir) }
                    cats[i] = cat.copy(zikirs = updatedZikirs)
                    return true
                }
                val subList = cat.subCategories.toMutableList()
                if (findAndAdd(subList)) {
                    cats[i] = cat.copy(subCategories = subList)
                    return true
                }
            }
            return false
        }
        if (findAndAdd(list)) {
            appContext?.let { saveToDb(it) }
        }
    }

    fun findZikirAcrossAll(id: String, title: String? = null): CustomZikir? {
        fun searchIn(cats: List<CategoryItem>): CustomZikir? {
            for (cat in cats) {
                val found = cat.zikirs.find {
                    it.id == id ||
                    (it.id.startsWith("bedir_ehli") && id.startsWith("bedir_ehli")) ||
                    (it.id.startsWith("core_esma_") && id.startsWith("core_esma_") && it.id == id) ||
                    (title != null && title.isNotBlank() && it.title.equals(title, ignoreCase = true))
                }
                if (found != null) return found
                val inSubs = searchIn(cat.subCategories)
                if (inSubs != null) return inSubs
            }
            return null
        }
        val fromCats = searchIn(recordsCategories) ?: searchIn(memorizationCategories)
        if (fromCats != null) return fromCats

        // If not found in categories, check if it matches one of the active Home/Calendar day cards
        val maxCard = ZikirDataStore.getMaxCardNumber()
        val cardNum = if (id.startsWith("core_esma_")) {
            id.removePrefix("core_esma_").toIntOrNull()
        } else {
            (1..maxCard).find { num ->
                val data = ZikirDataStore.getData(num)
                data.title?.equals(title, ignoreCase = true) == true
            }
        }
        if (cardNum != null && cardNum in 1..maxCard) {
            val zData = ZikirDataStore.getData(cardNum)
            val color = appContext?.let { ctx ->
                com.example.data.preferences.AppPreferencesManager.getString(
                    ctx,
                    "zikir_arabic_color_$cardNum",
                    "#334155",
                    com.example.data.preferences.AppPrefStore.MAIN
                )
            } ?: "#334155"
            return CustomZikir(
                id = "core_esma_$cardNum",
                title = zData.title ?: "${cardNum}. Bölüm",
                cardSubtitle = zData.cardSubtitle ?: "",
                customNumber = String.format("%02d", cardNum),
                arabicReading1 = zData.arabicReading1,
                arabicReading2 = zData.arabicReading2,
                turkishTranslation = zData.turkishTranslation,
                virtuesAndSecrets = zData.virtuesAndSecrets,
                userNote = zData.userNote,
                coverImageUri = zData.coverImageUri,
                coverImageUri169 = zData.coverImageUri169,
                visualNoteImageUris = zData.visualNoteImageUris,
                selectedArabicTextColor = color
            )
        }
        return null
    }

    fun syncCoreEsmaToAllCategories(cardNumber: Int, data: ZikirData, selectedArabicTextColor: String? = null) {
        val prefs = appContext?.let { ctx ->
            com.example.data.preferences.AppPreferencesManager.prefs(
                ctx,
                com.example.data.preferences.AppPrefStore.MAIN
            )
        }
        val color = selectedArabicTextColor ?: prefs?.getString("zikir_arabic_color_$cardNumber", "#334155") ?: "#334155"
        val customNum = prefs?.getString("zikir_custom_number_$cardNumber", null) ?: String.format("%02d", cardNumber)

        val customZikir = CustomZikir(
            id = "core_esma_$cardNumber",
            title = data.title ?: "${cardNumber}. Bölüm",
            cardSubtitle = data.cardSubtitle ?: "",
            customNumber = customNum,
            arabicReading1 = data.arabicReading1,
            arabicReading2 = data.arabicReading2,
            turkishTranslation = data.turkishTranslation,
            virtuesAndSecrets = data.virtuesAndSecrets,
            userNote = data.userNote,
            coverImageUri = data.coverImageUri,
            coverImageUri169 = data.coverImageUri169,
            visualNoteImageUris = data.visualNoteImageUris,
            selectedArabicTextColor = color
        )
        updateZikirAcrossAllCategories(customZikir, syncToCoreEsma = false)
    }

    fun updateZikirAcrossAllCategories(zikir: CustomZikir, syncToCoreEsma: Boolean = true) {
        var anyModified = false
        fun updateInCats(cats: MutableList<CategoryItem>) {
            for (i in cats.indices) {
                val cat = cats[i]
                var catZikirsChanged = false
                val newZikirs = cat.zikirs.map { existing ->
                    val isCoreEsma = zikir.id.startsWith("core_esma_")
                    val isExistingCoreEsma = existing.id.startsWith("core_esma_")
                    val isMatch = existing.id == zikir.id ||
                        (!isCoreEsma && !isExistingCoreEsma && existing.title.isNotBlank() && existing.title.equals(zikir.title, ignoreCase = true))
                    if (isMatch) {
                        catZikirsChanged = true
                        zikir.copy(
                            id = existing.id,
                            customNumber = zikir.customNumber ?: existing.customNumber
                        )
                    } else {
                        existing
                    }
                }.toMutableList()

                val subList = cat.subCategories.toMutableList()
                updateInCats(subList)

                if (catZikirsChanged || subList != cat.subCategories) {
                    cats[i] = cat.copy(zikirs = newZikirs, subCategories = subList)
                    anyModified = true
                }
            }
        }

        updateInCats(recordsCategories)
        updateInCats(memorizationCategories)

        if (syncToCoreEsma) {
            val maxCard = ZikirDataStore.getMaxCardNumber()
            val cardNum = if (zikir.id.startsWith("core_esma_")) {
                zikir.id.removePrefix("core_esma_").toIntOrNull()
            } else {
                (1..maxCard).find { num ->
                    val data = ZikirDataStore.getData(num)
                    !data.title.isNullOrBlank() && data.title.equals(zikir.title, ignoreCase = true)
                }
            }
            if (cardNum != null && cardNum in 1..maxCard) {
                val current = ZikirDataStore.getData(cardNum)
                val updated = current.copy(
                    title = zikir.title.ifBlank { current.title },
                    cardSubtitle = zikir.cardSubtitle.ifBlank { current.cardSubtitle },
                    arabicReading1 = zikir.arabicReading1,
                    arabicReading2 = zikir.arabicReading2,
                    turkishTranslation = zikir.turkishTranslation,
                    virtuesAndSecrets = zikir.virtuesAndSecrets,
                    userNote = zikir.userNote,
                    coverImageUri = zikir.coverImageUri,
                    coverImageUri169 = zikir.coverImageUri169,
                    visualNoteImageUris = zikir.visualNoteImageUris
                )
                ZikirDataStore.setAllData(cardNum, updated)
                appContext?.let { ctx ->
                    saveZikirUserData(ctx, cardNum, updated)
                    if (zikir.selectedArabicTextColor.isNotBlank()) {
                        com.example.data.preferences.AppPreferencesManager.putString(
                            ctx,
                            "zikir_arabic_color_$cardNum",
                            zikir.selectedArabicTextColor,
                            com.example.data.preferences.AppPrefStore.MAIN
                        )
                    }
                    if (!zikir.customNumber.isNullOrBlank()) {
                        com.example.data.preferences.AppPreferencesManager.putString(
                            ctx,
                            "zikir_custom_number_$cardNum",
                            zikir.customNumber,
                            com.example.data.preferences.AppPrefStore.MAIN
                        )
                    }
                }
            }
        }

        if (anyModified) {
            appContext?.let { saveToDb(it) }
        }
    }

    fun syncMasterZikirToAllCategories(masterZikir: CustomZikir) {
        var anyModified = false
        fun updateInCats(cats: MutableList<CategoryItem>) {
            for (i in cats.indices) {
                val cat = cats[i]
                var catZikirsChanged = false
                val newZikirs = cat.zikirs.map { existing ->
                    val isMatch = existing.id == masterZikir.id ||
                        (existing.id.startsWith("bedir_ehli") && masterZikir.id.startsWith("bedir_ehli")) ||
                        (existing.title.isNotBlank() && existing.title.equals(masterZikir.title, ignoreCase = true))
                    if (isMatch) {
                        val hasMasterChange = existing.title != masterZikir.title ||
                            existing.cardSubtitle != masterZikir.cardSubtitle ||
                            existing.arabicReading1 != masterZikir.arabicReading1 ||
                            existing.arabicReading2 != masterZikir.arabicReading2 ||
                            existing.turkishTranslation != masterZikir.turkishTranslation ||
                            existing.virtuesAndSecrets != masterZikir.virtuesAndSecrets
                        if (hasMasterChange) {
                            catZikirsChanged = true
                            existing.copy(
                                title = masterZikir.title,
                                cardSubtitle = masterZikir.cardSubtitle,
                                arabicReading1 = masterZikir.arabicReading1,
                                arabicReading2 = masterZikir.arabicReading2,
                                turkishTranslation = masterZikir.turkishTranslation,
                                virtuesAndSecrets = masterZikir.virtuesAndSecrets,
                                userNote = existing.userNote,
                                visualNoteImageUris = existing.visualNoteImageUris,
                                selectedArabicTextColor = existing.selectedArabicTextColor,
                                coverImageUri = existing.coverImageUri ?: masterZikir.coverImageUri,
                                coverImageUri169 = existing.coverImageUri169 ?: masterZikir.coverImageUri169
                            )
                        } else {
                            existing
                        }
                    } else {
                        existing
                    }
                }.toMutableList()

                val subList = cat.subCategories.toMutableList()
                updateInCats(subList)

                if (catZikirsChanged || subList != cat.subCategories) {
                    cats[i] = cat.copy(zikirs = newZikirs, subCategories = subList)
                    anyModified = true
                }
            }
        }

        updateInCats(recordsCategories)
        updateInCats(memorizationCategories)

        if (anyModified) {
            appContext?.let { saveToDb(it) }
        }
    }

    fun updateZikirInCategory(type: String, categoryId: String, zikir: CustomZikir) {
        updateZikirAcrossAllCategories(zikir)
    }

    fun deleteZikirFromCategory(type: String, categoryId: String, zikirId: String) {
        val list = if (type == "records") recordsCategories else memorizationCategories
        fun findAndDelete(cats: MutableList<CategoryItem>): Boolean {
            for (i in cats.indices) {
                val cat = cats[i]
                if (cat.id == categoryId) {
                    val updatedZikirs = cat.zikirs.toMutableList().apply { removeAll { it.id == zikirId } }
                    cats[i] = cat.copy(zikirs = updatedZikirs)
                    return true
                }
                val subList = cat.subCategories.toMutableList()
                if (findAndDelete(subList)) {
                    cats[i] = cat.copy(subCategories = subList)
                    return true
                }
            }
            return false
        }
        if (findAndDelete(list)) {
            appContext?.let { saveToDb(it) }
        }
    }

    fun getContainingCategoryIds(zikirId: String, zikirTitle: String? = null): Set<String> {
        val result = mutableSetOf<String>()
        fun search(cats: List<CategoryItem>) {
            for (cat in cats) {
                if (cat.zikirs.any { it.id == zikirId || (zikirTitle != null && zikirTitle.isNotBlank() && it.title.equals(zikirTitle, ignoreCase = true)) }) {
                    result.add(cat.id)
                }
                search(cat.subCategories)
            }
        }
        search(recordsCategories)
        search(memorizationCategories)
        return result
    }

    fun isZikirInCategory(categoryId: String, zikirId: String, zikirTitle: String? = null): Boolean {
        fun search(cats: List<CategoryItem>): Boolean {
            for (cat in cats) {
                if (cat.id == categoryId) {
                    return cat.zikirs.any { it.id == zikirId || (zikirTitle != null && zikirTitle.isNotBlank() && it.title.equals(zikirTitle, ignoreCase = true)) }
                }
                if (search(cat.subCategories)) return true
            }
            return false
        }
        return search(recordsCategories) || search(memorizationCategories)
    }

    fun toggleZikirInCategory(type: String, categoryId: String, zikir: CustomZikir): Boolean {
        val list = if (type == "records") recordsCategories else memorizationCategories
        var added = false
        fun findAndToggle(cats: MutableList<CategoryItem>): Boolean {
            for (i in cats.indices) {
                val cat = cats[i]
                if (cat.id == categoryId) {
                    val updatedZikirs = cat.zikirs.toMutableList()
                    val existingIndex = updatedZikirs.indexOfFirst { 
                        it.id == zikir.id || (zikir.title.isNotBlank() && it.title.equals(zikir.title, ignoreCase = true))
                    }
                    if (existingIndex != -1) {
                        updatedZikirs.removeAt(existingIndex)
                        added = false
                    } else {
                        val latestZikir = findZikirAcrossAll(zikir.id, zikir.title) ?: zikir
                        updatedZikirs.add(latestZikir)
                        added = true
                    }
                    cats[i] = cat.copy(zikirs = updatedZikirs)
                    return true
                }
                val subList = cat.subCategories.toMutableList()
                if (findAndToggle(subList)) {
                    cats[i] = cat.copy(subCategories = subList)
                    return true
                }
            }
            return false
        }
        if (findAndToggle(list)) {
            appContext?.let { saveToDb(it) }
        }
        return added
    }

    fun insertOrUpdateZikirInCategory(type: String, categoryId: String, zikir: CustomZikir, index: Int? = null) {
        val list = if (type == "records") recordsCategories else memorizationCategories
        fun findAndInsert(cats: MutableList<CategoryItem>): Boolean {
            for (i in cats.indices) {
                val cat = cats[i]
                if (cat.id == categoryId) {
                    val updatedZikirs = cat.zikirs.toMutableList()
                    updatedZikirs.removeAll { it.id == zikir.id || (zikir.title.isNotBlank() && it.title.equals(zikir.title, ignoreCase = true)) }
                    if (index != null && index >= 0 && index <= updatedZikirs.size) {
                        updatedZikirs.add(index, zikir)
                    } else {
                        updatedZikirs.add(zikir)
                    }
                    cats[i] = cat.copy(zikirs = updatedZikirs)
                    return true
                }
                val subList = cat.subCategories.toMutableList()
                if (findAndInsert(subList)) {
                    cats[i] = cat.copy(subCategories = subList)
                    return true
                }
            }
            return false
        }
        if (findAndInsert(list)) {
            updateZikirAcrossAllCategories(zikir)
        }
    }

    fun moveZikir(type: String, categoryId: String, fromIndex: Int, toIndex: Int, saveImmediately: Boolean = true) {
        val list = if (type == "records") recordsCategories else memorizationCategories
        fun findAndMove(cats: MutableList<CategoryItem>): Boolean {
            for (i in cats.indices) {
                val cat = cats[i]
                if (cat.id == categoryId) {
                    val updatedZikirs = cat.zikirs.toMutableList()
                    if (fromIndex in updatedZikirs.indices && toIndex in updatedZikirs.indices && fromIndex != toIndex) {
                        val item = updatedZikirs.removeAt(fromIndex)
                        updatedZikirs.add(toIndex, item)
                        cats[i] = cat.copy(zikirs = updatedZikirs)
                        return true
                    }
                }
                val subList = cat.subCategories.toMutableList()
                if (findAndMove(subList)) {
                    cats[i] = cat.copy(subCategories = subList)
                    return true
                }
            }
            return false
        }
        if (findAndMove(list)) {
            if (saveImmediately) {
                appContext?.let { saveToDb(it) }
            }
        }
    }

    fun loadFromDb(context: Context) {
        appContext = context.applicationContext
        scope.launch {
            dbMutex.withLock {
                try {
                    val prefs = com.example.data.preferences.AppPreferencesManager.prefs(
                        context,
                        com.example.data.preferences.AppPrefStore.MAIN
                    )

                val backupRecordsJson = prefs.getString("records_categories_persistent_backup", null)
                    ?: prefs.getString("records_categories_json", null)
                val backupMemorizationJson = prefs.getString("memorization_categories_persistent_backup", null)
                    ?: prefs.getString("memorization_categories_json", null)

                val backupRecords = mutableListOf<CategoryItem>()
                val backupMemorizations = mutableListOf<CategoryItem>()

                if (!backupRecordsJson.isNullOrEmpty()) {
                    try {
                        val array = JSONArray(backupRecordsJson)
                        for (i in 0 until array.length()) {
                            backupRecords.add(categoryItemFromJson(array.getJSONObject(i)))
                        }
                    } catch (e: Exception) { e.printStackTrace() }
                }

                if (!backupMemorizationJson.isNullOrEmpty()) {
                    try {
                        val array = JSONArray(backupMemorizationJson)
                        for (i in 0 until array.length()) {
                            backupMemorizations.add(categoryItemFromJson(array.getJSONObject(i)))
                        }
                    } catch (e: Exception) { e.printStackTrace() }
                }

                val db = AppDatabase.getDatabase(context)
                val dbCategories = db.categoryDao().getAllCategories().sortedBy { it.orderIndex }
                val dbZikirs = db.customZikirDao().getAllCustomZikirs()

                val recordList = mutableListOf<CategoryItem>()
                val memorizationList = mutableListOf<CategoryItem>()

                if (dbCategories.isNotEmpty()) {
                    val entityMap = mutableMapOf<String, CategoryItem>()
                    dbCategories.forEach { catEntity ->
                        val catZikirs = dbZikirs.filter { it.categoryId == catEntity.id }
                            .map { zEntity ->
                                val uris = if (zEntity.visualNoteImageUris.isNotEmpty()) zEntity.visualNoteImageUris.split(",") else emptyList()
                                CustomZikir(
                                    id = zEntity.id,
                                    title = zEntity.title,
                                    cardSubtitle = zEntity.cardSubtitle,
                                    customNumber = zEntity.customNumber,
                                    arabicReading1 = zEntity.arabicReading1,
                                    arabicReading2 = zEntity.arabicReading2,
                                    turkishTranslation = zEntity.turkishTranslation,
                                    virtuesAndSecrets = zEntity.virtuesAndSecrets,
                                    coverImageUri = zEntity.coverImageUri,
                                    coverImageUri169 = zEntity.coverImageUri169,
                                    visualNoteImageUris = uris,
                                    userNote = zEntity.userNote,
                                    selectedArabicTextColor = zEntity.selectedArabicTextColor,
                                    createdAt = zEntity.createdAt
                                )
                            }.toMutableList()

                        val item = CategoryItem(
                            id = catEntity.id,
                            name = catEntity.name,
                            type = catEntity.type,
                            coverImageUri = catEntity.coverImageUri,
                            coverImageUri169 = catEntity.coverImageUri169,
                            innerTitle = catEntity.innerTitle,
                            subCategories = mutableListOf(),
                            zikirs = catZikirs
                        )
                        entityMap[catEntity.id] = item
                    }

                    // Reconstruct hierarchy
                    dbCategories.forEach { catEntity ->
                        val item = entityMap[catEntity.id] ?: return@forEach
                        if (catEntity.parentCategoryId.isNullOrBlank()) {
                            if (catEntity.type == "records") {
                                recordList.add(item)
                            } else {
                                memorizationList.add(item)
                            }
                        } else {
                            val parent = entityMap[catEntity.parentCategoryId]
                            if (parent != null && parent.subCategories.none { it.id == item.id }) {
                                parent.subCategories.add(item)
                            }
                        }
                    }
                }

                // Merge backup categories if DB was empty
                if (recordList.isEmpty() && backupRecords.isNotEmpty()) {
                    recordList.addAll(backupRecords)
                }
                if (memorizationList.isEmpty() && backupMemorizations.isNotEmpty()) {
                    memorizationList.addAll(backupMemorizations)
                }

                val seededDefaults = com.example.dream.DreamCalendarManager.seedDefaultCategoriesInto(
                    context = context,
                    recordsTarget = recordList,
                    memorizationTarget = memorizationList
                )

                val restoredFromBackup = (dbCategories.isEmpty() && (recordList.isNotEmpty() || memorizationList.isNotEmpty()))
                val seededExtraVirds = seedExtraVirdsIfNeeded(context, recordList)
                val zikirSnapshots = withContext(Dispatchers.Main) {
                    ZikirDataStore.getAllCardNumbers().map { cardNum ->
                        cardNum to ZikirDataStore.getData(cardNum)
                    }
                }
                val masterSynced = syncMasterZikirsAcrossAllLists(
                    masterCategories = recordList,
                    targetLists = listOf(recordList, memorizationList),
                    masterCardSnapshots = zikirSnapshots
                )

                withContext(Dispatchers.Main) {
                    if (recordsCategories != recordList) {
                        recordsCategories.clear()
                        recordsCategories.addAll(recordList)
                    }
                    if (memorizationCategories != memorizationList) {
                        memorizationCategories.clear()
                        memorizationCategories.addAll(memorizationList)
                    }
                    if (restoredFromBackup || masterSynced || seededExtraVirds || seededDefaults) {
                        saveToDb(context)
                    }
                }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun syncMasterZikirsAcrossAllLists(
        masterCategories: List<CategoryItem>,
        targetLists: List<MutableList<CategoryItem>>,
        masterCardSnapshots: List<Pair<Int, ZikirData>>? = null
    ): Boolean {
        if (targetLists.all { it.isEmpty() }) return false
        val masterZikirs = mutableListOf<CustomZikir>()

        // Include active home/calendar cards if present
        val snapshots = masterCardSnapshots ?: ZikirDataStore.getAllCardNumbers().map { it to ZikirDataStore.getData(it) }
        for ((cardNum, zData) in snapshots) {
            val dayNumText = com.example.dream.DreamCalendarManager.getCardMeta(cardNum)?.dayOfMonth?.let {
                String.format("%02d", it)
            } ?: String.format("%02d", cardNum)
            masterZikirs.add(
                CustomZikir(
                    id = "core_esma_$cardNum",
                    title = zData.title ?: "$cardNum. Bölüm",
                    cardSubtitle = zData.cardSubtitle ?: "",
                    customNumber = dayNumText,
                    arabicReading1 = zData.arabicReading1,
                    arabicReading2 = zData.arabicReading2,
                    turkishTranslation = zData.turkishTranslation,
                    virtuesAndSecrets = zData.virtuesAndSecrets,
                    coverImageUri = zData.coverImageUri,
                    coverImageUri169 = zData.coverImageUri169
                )
            )
        }

        if (masterZikirs.isEmpty()) return false
        var anyModified = false

        fun updateInCatList(cats: MutableList<CategoryItem>) {
            for (i in cats.indices) {
                val cat = cats[i]
                var catChanged = false
                val updatedZikirs = cat.zikirs.map { rawZikir ->
                    val exZikir = rawZikir
                    val masterMatch = masterZikirs.find { master ->
                        master.id == exZikir.id ||
                        (master.id.startsWith("core_esma_") && exZikir.id.startsWith("core_esma_") && master.id == exZikir.id) ||
                        (master.title.isNotBlank() && master.title.equals(exZikir.title, ignoreCase = true))
                    }
                    if (masterMatch != null) {
                        val hasMasterChange = exZikir.title != masterMatch.title ||
                            exZikir.cardSubtitle != masterMatch.cardSubtitle ||
                            exZikir.arabicReading1 != masterMatch.arabicReading1 ||
                            exZikir.arabicReading2 != masterMatch.arabicReading2 ||
                            exZikir.turkishTranslation != masterMatch.turkishTranslation ||
                            exZikir.virtuesAndSecrets != masterMatch.virtuesAndSecrets

                        if (hasMasterChange) {
                            catChanged = true
                            exZikir.copy(
                                title = masterMatch.title,
                                cardSubtitle = masterMatch.cardSubtitle,
                                arabicReading1 = masterMatch.arabicReading1,
                                arabicReading2 = masterMatch.arabicReading2,
                                turkishTranslation = masterMatch.turkishTranslation,
                                virtuesAndSecrets = masterMatch.virtuesAndSecrets,
                                userNote = exZikir.userNote,
                                visualNoteImageUris = exZikir.visualNoteImageUris,
                                selectedArabicTextColor = exZikir.selectedArabicTextColor,
                                coverImageUri = exZikir.coverImageUri ?: masterMatch.coverImageUri,
                                coverImageUri169 = exZikir.coverImageUri169 ?: masterMatch.coverImageUri169
                            )
                        } else {
                            exZikir
                        }
                    } else {
                        exZikir
                    }
                }.toMutableList()

                val subList = cat.subCategories.toMutableList()
                updateInCatList(subList)

                if (catChanged || subList != cat.subCategories) {
                    anyModified = true
                    cats[i] = cat.copy(zikirs = updatedZikirs, subCategories = subList)
                }
            }
        }

        for (list in targetLists) {
            updateInCatList(list)
        }
        return anyModified
    }

    fun saveToDb(context: Context) {
        val currentRecords = recordsCategories.toList()
        val currentMemorizations = memorizationCategories.toList()
        val allCategories = currentRecords + currentMemorizations

        try {
            val prefs = com.example.data.preferences.AppPreferencesManager.prefs(
                context,
                com.example.data.preferences.AppPrefStore.MAIN
            )
            val rArr = JSONArray()
            currentRecords.forEach { rArr.put(categoryItemToJson(it)) }
            val mArr = JSONArray()
            currentMemorizations.forEach { mArr.put(categoryItemToJson(it)) }
            prefs.edit()
                .putString("records_categories_persistent_backup", rArr.toString())
                .putString("memorization_categories_persistent_backup", mArr.toString())
                .apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        scope.launch {
            dbMutex.withLock {
                try {
                    val db = AppDatabase.getDatabase(context)
                    val catEntities = mutableListOf<CategoryEntity>()
                    val zikirEntities = mutableListOf<CustomZikirEntity>()

                    fun processCategory(category: CategoryItem, parentId: String?, order: Int) {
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
                        category.zikirs.forEach { zikir ->
                            zikirEntities.add(
                                CustomZikirEntity(
                                    id = zikir.id,
                                    categoryId = category.id,
                                    title = zikir.title,
                                    cardSubtitle = zikir.cardSubtitle,
                                    customNumber = zikir.customNumber,
                                    arabicReading1 = zikir.arabicReading1,
                                    arabicReading2 = zikir.arabicReading2,
                                    turkishTranslation = zikir.turkishTranslation,
                                    virtuesAndSecrets = zikir.virtuesAndSecrets,
                                    coverImageUri = zikir.coverImageUri,
                                    coverImageUri169 = zikir.coverImageUri169,
                                    visualNoteImageUris = zikir.visualNoteImageUris.joinToString(","),
                                    userNote = zikir.userNote,
                                    selectedArabicTextColor = zikir.selectedArabicTextColor,
                                    createdAt = zikir.createdAt
                                )
                            )
                        }
                        category.subCategories.forEachIndexed { sIdx, sub ->
                            processCategory(sub, category.id, sIdx)
                        }
                    }

                    allCategories.forEachIndexed { catIdx, cat ->
                        processCategory(cat, null, catIdx)
                    }

                    db.withTransaction {
                        db.categoryDao().deleteAllCategories()
                        db.customZikirDao().deleteAllCustomZikirs()
                        db.categoryDao().insertAllCategories(catEntities)
                        db.customZikirDao().insertAllCustomZikirs(zikirEntities)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun saveToPrefs(context: Context) {
        // Keep this method for backward compatibility / legacy code blocks
        saveToDb(context)
    }

    fun loadFromPrefs(context: Context) {
        // Keep this method for backward compatibility / legacy code blocks
        loadFromDb(context)
    }

    fun categoryItemToJson(cat: CategoryItem): JSONObject {
        val obj = JSONObject()
        obj.put("id", cat.id)
        obj.put("name", cat.name)
        obj.put("type", cat.type)
        if (cat.coverImageUri != null) obj.put("coverImageUri", cat.coverImageUri)
        if (cat.coverImageUri169 != null) obj.put("coverImageUri169", cat.coverImageUri169)
        if (!cat.innerTitle.isNullOrBlank()) obj.put("innerTitle", cat.innerTitle)
        
        val subArr = JSONArray()
        cat.subCategories.forEach { sub ->
            subArr.put(categoryItemToJson(sub))
        }
        obj.put("subCategories", subArr)

        val zArr = JSONArray()
        cat.zikirs.forEach { z ->
            val zObj = JSONObject()
            zObj.put("id", z.id)
            zObj.put("title", z.title)
            zObj.put("cardSubtitle", z.cardSubtitle)
            if (!z.customNumber.isNullOrBlank()) zObj.put("customNumber", z.customNumber)
            zObj.put("arabicReading1", z.arabicReading1)
            zObj.put("arabicReading2", z.arabicReading2)
            zObj.put("turkishTranslation", z.turkishTranslation)
            zObj.put("virtuesAndSecrets", z.virtuesAndSecrets)
            zObj.put("userNote", z.userNote)
            if (z.coverImageUri != null) zObj.put("coverImageUri", z.coverImageUri)
            if (z.coverImageUri169 != null) zObj.put("coverImageUri169", z.coverImageUri169)
            val imgArr = JSONArray()
            z.visualNoteImageUris.forEach { imgArr.put(it) }
            zObj.put("visualNoteImageUris", imgArr)
            zObj.put("selectedArabicTextColor", z.selectedArabicTextColor)
            zObj.put("createdAt", z.createdAt)
            zArr.put(zObj)
        }
        obj.put("zikirs", zArr)
        return obj
    }

    fun categoryItemFromJson(obj: JSONObject): CategoryItem {
        val subCatsList = mutableListOf<CategoryItem>()
        val subArr = when {
            obj.has("subCategories") -> obj.optJSONArray("subCategories")
            obj.has("sub_categories") -> obj.optJSONArray("sub_categories")
            else -> null
        }
        if (subArr != null) {
            for (i in 0 until subArr.length()) {
                val sObj = subArr.optJSONObject(i) ?: continue
                subCatsList.add(categoryItemFromJson(sObj))
            }
        }

        val zikirsList = mutableListOf<CustomZikir>()
        
        val zArr = when {
            obj.has("zikirs") -> obj.optJSONArray("zikirs")
            obj.has("zikirList") -> obj.optJSONArray("zikirList")
            obj.has("items") -> obj.optJSONArray("items")
            else -> null
        }
        
        if (zArr != null) {
            for (i in 0 until zArr.length()) {
                val zObj = zArr.optJSONObject(i) ?: continue
                val imgList = mutableListOf<String>()
                
                val imgArr = when {
                    zObj.has("visualNoteImageUris") -> zObj.optJSONArray("visualNoteImageUris")
                    zObj.has("visual_notes") -> zObj.optJSONArray("visual_notes")
                    zObj.has("images") -> zObj.optJSONArray("images")
                    else -> null
                }
                if (imgArr != null) {
                    for (j in 0 until imgArr.length()) {
                        imgList.add(imgArr.optString(j, ""))
                    }
                } else if (zObj.has("visual_notes_str")) {
                    val s = zObj.optString("visual_notes_str", "")
                    if (s.isNotEmpty()) imgList.addAll(s.split(","))
                }

                val titleVal = when {
                    zObj.has("title") -> zObj.optString("title", "")
                    zObj.has("name") -> zObj.optString("name", "")
                    else -> ""
                }

                val cardSubVal = when {
                    zObj.has("cardSubtitle") -> zObj.optString("cardSubtitle", "")
                    zObj.has("card_subtitle") -> zObj.optString("card_subtitle", "")
                    else -> ""
                }

                val customNo = when {
                    zObj.has("customNumber") -> zObj.optString("customNumber", "")
                    zObj.has("custom_number") -> zObj.optString("custom_number", "")
                    zObj.has("number") -> zObj.optString("number", "")
                    else -> ""
                }

                val ar1Val = when {
                    zObj.has("arabicReading1") -> zObj.optString("arabicReading1", "")
                    zObj.has("arabic_reading_1") -> zObj.optString("arabic_reading_1", "")
                    zObj.has("ar1") -> zObj.optString("ar1", "")
                    zObj.has("arabic") -> zObj.optString("arabic", "")
                    else -> ""
                }

                val ar2Val = when {
                    zObj.has("arabicReading2") -> zObj.optString("arabicReading2", "")
                    zObj.has("arabic_reading_2") -> zObj.optString("arabic_reading_2", "")
                    zObj.has("ar2") -> zObj.optString("ar2", "")
                    else -> ""
                }

                val trVal = when {
                    zObj.has("turkishTranslation") -> zObj.optString("turkishTranslation", "")
                    zObj.has("turkish_translation") -> zObj.optString("turkish_translation", "")
                    zObj.has("tr") -> zObj.optString("tr", "")
                    zObj.has("meaning") -> zObj.optString("meaning", "")
                    zObj.has("meal") -> zObj.optString("meal", "")
                    else -> ""
                }

                val virtuesVal = when {
                    zObj.has("virtuesAndSecrets") -> zObj.optString("virtuesAndSecrets", "")
                    zObj.has("virtues_and_secrets") -> zObj.optString("virtues_and_secrets", "")
                    zObj.has("virtues") -> zObj.optString("virtues", "")
                    zObj.has("fazilet") -> zObj.optString("fazilet", "")
                    else -> ""
                }

                val noteVal = when {
                    zObj.has("userNote") -> zObj.optString("userNote", "")
                    zObj.has("user_note") -> zObj.optString("user_note", "")
                    zObj.has("note") -> zObj.optString("note", "")
                    else -> ""
                }

                val coverVal = when {
                    zObj.has("coverImageUri") -> zObj.optString("coverImageUri", null)
                    zObj.has("cover_image_uri") -> zObj.optString("cover_image_uri", null)
                    zObj.has("coverImage") -> zObj.optString("coverImage", null)
                    else -> null
                }

                val cover169Val = when {
                    zObj.has("coverImageUri169") -> zObj.optString("coverImageUri169", null)
                    zObj.has("cover_image_uri_169") -> zObj.optString("cover_image_uri_169", null)
                    zObj.has("coverImage169") -> zObj.optString("coverImage169", null)
                    else -> null
                }

                val textColorVal = when {
                    zObj.has("selectedArabicTextColor") -> zObj.optString("selectedArabicTextColor", "#334155")
                    zObj.has("arabic_color") -> zObj.optString("arabic_color", "#334155")
                    else -> "#334155"
                }

                zikirsList.add(
                    CustomZikir(
                        id = zObj.optString("id", UUID.randomUUID().toString()),
                        title = titleVal,
                        cardSubtitle = cardSubVal,
                        customNumber = customNo.takeIf { it.isNotBlank() },
                        arabicReading1 = ar1Val,
                        arabicReading2 = ar2Val,
                        turkishTranslation = trVal,
                        virtuesAndSecrets = virtuesVal,
                        userNote = noteVal,
                        coverImageUri = coverVal,
                        coverImageUri169 = cover169Val,
                        visualNoteImageUris = imgList.filter { it.isNotBlank() },
                        selectedArabicTextColor = textColorVal,
                        createdAt = zObj.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
        }

        val catName = when {
            obj.has("name") -> obj.optString("name", "Kategori")
            obj.has("title") -> obj.optString("title", "Kategori")
            else -> "Kategori"
        }

        val catType = when {
            obj.has("type") -> obj.optString("type", "records")
            else -> "records"
        }

        val catCover = when {
            obj.has("coverImageUri") -> obj.optString("coverImageUri", null)
            obj.has("cover_image_uri") -> obj.optString("cover_image_uri", null)
            else -> null
        }

        val catCover169 = when {
            obj.has("coverImageUri169") -> obj.optString("coverImageUri169", null)
            obj.has("cover_image_uri_169") -> obj.optString("cover_image_uri_169", null)
            else -> null
        }

        val catInnerTitle = when {
            obj.has("innerTitle") -> obj.optString("innerTitle", null).takeIf { !it.isNullOrBlank() }
            obj.has("inner_title") -> obj.optString("inner_title", null).takeIf { !it.isNullOrBlank() }
            else -> null
        }

        return CategoryItem(
            id = obj.optString("id", UUID.randomUUID().toString()),
            name = catName,
            type = catType,
            coverImageUri = catCover,
            coverImageUri169 = catCover169,
            innerTitle = catInnerTitle,
            subCategories = subCatsList,
            zikirs = zikirsList
        )
    }
}
