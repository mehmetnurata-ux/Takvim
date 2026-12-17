package com.example.dream

import android.content.Context
import com.example.data.dao.DreamSymbolDao
import com.example.data.database.AppDatabase
import com.example.data.entity.DreamSymbolOverrideEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.UUID

class DreamSymbolRepository(
    private val dao: DreamSymbolDao
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val allSymbolsFlow: Flow<List<DreamSymbol>> = dao.observeAll()
        .map { overrides ->
            mergeCatalogWithOverrides(overrides)
        }
        .catch {
            emit(DreamSymbolCatalog.builtInSymbols)
        }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()

    val symbolsState: StateFlow<List<DreamSymbol>> = allSymbolsFlow.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = DreamSymbolCatalog.builtInSymbols
    )

    internal fun mergeCatalogWithOverrides(overrides: List<DreamSymbolOverrideEntity>): List<DreamSymbol> {
        val overrideById = overrides.associateBy { it.id }
        val builtInIds = HashSet<String>(DreamSymbolCatalog.builtInSymbols.size)

        val mergedBuiltIns = DreamSymbolCatalog.builtInSymbols.map { base ->
            builtInIds.add(base.id)
            val ov = overrideById[base.id]
            if (ov == null) {
                base
            } else {
                base.copy(
                    aliases = if (ov.aliasesCsv.isBlank()) base.aliases else parseAliases(ov.aliasesCsv),
                    personalMeaning = ov.personalMeaning,
                    isFavorite = ov.isFavorite,
                    updatedAt = ov.updatedAt
                )
            }
        }

        val customSymbols = overrides
            .filter { it.isCustom && it.id !in builtInIds }
            .sortedByDescending { it.updatedAt }
            .map { entity ->
                DreamSymbol(
                    id = entity.id,
                    name = entity.name,
                    categoryId = entity.categoryId,
                    aliases = parseAliases(entity.aliasesCsv),
                    generalMeaning = entity.generalMeaning,
                    reflectionQuestion = entity.reflectionQuestion.ifBlank {
                        "Bu kayıt günlük hayatında hangi bağlamda öne çıktı?"
                    },
                    personalMeaning = entity.personalMeaning,
                    isCustom = true,
                    isFavorite = entity.isFavorite,
                    updatedAt = entity.updatedAt
                )
            }

        return customSymbols + mergedBuiltIns
    }

    suspend fun savePersonalMeaning(
        symbol: DreamSymbol,
        personalMeaning: String,
        aliases: List<String> = symbol.aliases
    ) {
        val trimmedPersonal = personalMeaning.trim()
        val now = System.currentTimeMillis()
        dao.upsert(
            DreamSymbolOverrideEntity(
                id = symbol.id,
                name = symbol.name,
                categoryId = symbol.categoryId,
                aliasesCsv = aliases.joinToString(", "),
                generalMeaning = symbol.generalMeaning,
                reflectionQuestion = symbol.reflectionQuestion,
                personalMeaning = trimmedPersonal,
                isCustom = symbol.isCustom,
                isFavorite = symbol.isFavorite,
                updatedAt = now
            )
        )
    }

    suspend fun toggleFavorite(symbol: DreamSymbol) {
        val now = System.currentTimeMillis()
        dao.upsert(
            DreamSymbolOverrideEntity(
                id = symbol.id,
                name = symbol.name,
                categoryId = symbol.categoryId,
                aliasesCsv = symbol.aliases.joinToString(", "),
                generalMeaning = symbol.generalMeaning,
                reflectionQuestion = symbol.reflectionQuestion,
                personalMeaning = symbol.personalMeaning,
                isCustom = symbol.isCustom,
                isFavorite = !symbol.isFavorite,
                updatedAt = now
            )
        )
    }

    suspend fun addCustomSymbol(
        name: String,
        categoryId: String,
        aliases: List<String>,
        generalMeaning: String,
        personalMeaning: String,
        isFavorite: Boolean = true
    ): DreamSymbol {
        val cleanName = name.trim()
        val now = System.currentTimeMillis()
        val id = "custom_sym_${UUID.randomUUID()}"
        val cleanGeneral = generalMeaning.trim().ifBlank {
            "Kullanıcı tarafından eklenen kişisel kayıt."
        }
        val cleanPersonal = personalMeaning.trim()
        val entity = DreamSymbolOverrideEntity(
            id = id,
            name = cleanName,
            categoryId = categoryId,
            aliasesCsv = aliases.map { it.trim() }.filter { it.isNotBlank() }.distinct().joinToString(", "),
            generalMeaning = cleanGeneral,
            reflectionQuestion = "Bu işaret günlük hayatında senin için hangi durumu hatırlatıyor?",
            personalMeaning = cleanPersonal,
            isCustom = true,
            isFavorite = isFavorite,
            updatedAt = now
        )
        dao.upsert(entity)
        return DreamSymbol(
            id = id,
            name = cleanName,
            categoryId = categoryId,
            aliases = parseAliases(entity.aliasesCsv),
            generalMeaning = cleanGeneral,
            reflectionQuestion = entity.reflectionQuestion,
            personalMeaning = cleanPersonal,
            isCustom = true,
            isFavorite = isFavorite,
            updatedAt = now
        )
    }

    suspend fun updateCustomSymbol(
        symbol: DreamSymbol,
        name: String,
        categoryId: String,
        aliases: List<String>,
        generalMeaning: String,
        personalMeaning: String
    ) {
        val now = System.currentTimeMillis()
        dao.upsert(
            DreamSymbolOverrideEntity(
                id = symbol.id,
                name = name.trim(),
                categoryId = categoryId,
                aliasesCsv = aliases.map { it.trim() }.filter { it.isNotBlank() }.distinct().joinToString(", "),
                generalMeaning = generalMeaning.trim().ifBlank { symbol.generalMeaning },
                reflectionQuestion = symbol.reflectionQuestion,
                personalMeaning = personalMeaning.trim(),
                isCustom = symbol.isCustom,
                isFavorite = symbol.isFavorite,
                updatedAt = now
            )
        )
    }

    suspend fun deleteCustomSymbol(symbolId: String) {
        dao.deleteById(symbolId)
    }

    private fun parseAliases(csv: String): List<String> {
        return csv.split(',')
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
    }

    companion object {
        @Volatile
        private var INSTANCE: DreamSymbolRepository? = null

        fun getInstance(context: Context): DreamSymbolRepository {
            return INSTANCE ?: synchronized(this) {
                val db = AppDatabase.getDatabase(context)
                DreamSymbolRepository(db.dreamSymbolDao()).also { INSTANCE = it }
            }
        }
    }
}
