package com.example.dream

import com.example.ui.screens.CategoryDataStore
import com.example.ui.screens.CategoryItem
import com.example.ui.screens.CustomZikir
import com.example.ui.screens.ZikirData
import com.example.ui.screens.ZikirDataStore
import com.example.util.SearchEngine
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

enum class TrendDirection {
    RISING,
    FALLING,
    STABLE
}

data class DreamEntryRecord(
    val sourceId: String,
    val date: LocalDate,
    val title: String,
    val fullText: String,
    val matchedSymbols: List<DreamSymbol>
)

data class SymbolTrendSummary(
    val symbol: DreamSymbol,
    val totalCount: Int,
    val recent7DaysCount: Int,
    val previous7DaysCount: Int,
    val currentMonthCount: Int,
    val direction: TrendDirection,
    val lastSeenDate: LocalDate?
)

data class ChartDataPoint(
    val label: String,
    val count: Int,
    val date: LocalDate
)

data class DreamStatsSnapshot(
    val entries: List<DreamEntryRecord>,
    val totalDreamEntries: Int,
    val totalSymbolHits: Int,
    val personalMeaningSymbolCount: Int,
    val topSymbol: SymbolTrendSummary?,
    val risingSymbols: List<SymbolTrendSummary>,
    val allTrackedSymbols: List<SymbolTrendSummary>,
    val weeklySeries: List<ChartDataPoint>,
    val monthlySeries: List<ChartDataPoint>
)

data class DreamSourceCustomEntry(
    val categoryName: String,
    val zikir: CustomZikir
)

data class DreamSourceSnapshot(
    val coreEntries: List<Pair<Int, ZikirData>>,
    val customEntries: List<DreamSourceCustomEntry>,
    val seededYear: Int
)

object DreamStatsEngine {

    private val shortMonths = listOf(
        "Oca", "Şub", "Mar", "Nis", "May", "Haz",
        "Tem", "Ağu", "Eyl", "Eki", "Kas", "Ara"
    )

    private fun normalize(text: String?): String = SearchEngine.normalizeTurkish(text)

    private data class SymbolMatcher(
        val symbol: DreamSymbol,
        val normName: String,
        val nameWords: List<String>,
        val singleWordAliases: List<String>,
        val phraseAliases: List<String>
    )

    private data class CachedMatchers(
        val signature: Int,
        val size: Int,
        val matchers: List<SymbolMatcher>
    )

    @Volatile
    private var cachedMatchers: CachedMatchers? = null

    private fun getOrBuildMatchers(symbols: List<DreamSymbol>): List<SymbolMatcher> {
        var sig = symbols.size
        for (sym in symbols) {
            sig = 31 * sig + sym.id.hashCode()
            sig = 31 * sig + sym.name.hashCode()
            sig = 31 * sig + sym.aliases.hashCode()
            sig = 31 * sig + sym.personalMeaning.hashCode()
            sig = 31 * sig + (if (sym.isFavorite) 1 else 0)
        }
        val existing = cachedMatchers
        if (existing != null && existing.signature == sig && existing.size == symbols.size) {
            return existing.matchers
        }
        val built = symbols.map { sym ->
            val normName = normalize(sym.name)
            val nameWords = normName.split(' ').filter { it.length >= 2 }
            val normAliases = sym.aliases.map { normalize(it) }.filter { it.length >= 3 }
            SymbolMatcher(
                symbol = sym,
                normName = normName,
                nameWords = nameWords,
                singleWordAliases = normAliases.filter { !it.contains(' ') },
                phraseAliases = normAliases.filter { it.contains(' ') }
            )
        }
        cachedMatchers = CachedMatchers(signature = sig, size = symbols.size, matchers = built)
        return built
    }

    /**
     * Captures a thread-safe, immutable snapshot of recorded dreams from Compose state stores.
     * Call on the main/snapshot thread before passing to Dispatchers.Default.
     */
    fun captureSourceSnapshot(): DreamSourceSnapshot {
        val coreEntries = ArrayList<Pair<Int, ZikirData>>()
        for ((cardNum, data) in ZikirDataStore.zikirDataMap) {
            if (DreamCalendarManager.hasRecordedDream(data)) {
                coreEntries.add(cardNum to data)
            }
        }

        val customEntries = ArrayList<DreamSourceCustomEntry>()
        val visitedCategoryIds = HashSet<String>()
        val seenZikirIds = HashSet<String>()

        fun walkCategories(categories: List<CategoryItem>) {
            for (cat in categories) {
                if (!visitedCategoryIds.add(cat.id)) continue
                for (zikir in cat.zikirs) {
                    if (!seenZikirIds.add(zikir.id)) continue
                    if (zikir.id.startsWith("core_esma_")) {
                        // Skip empty pre-seeded calendar day cards inside month categories
                        if (!DreamCalendarManager.hasRecordedDream(zikir)) continue
                    }
                    customEntries.add(DreamSourceCustomEntry(categoryName = cat.name, zikir = zikir))
                }
                if (cat.subCategories.isNotEmpty()) {
                    walkCategories(cat.subCategories)
                }
            }
        }
        walkCategories(CategoryDataStore.recordsCategories)
        walkCategories(CategoryDataStore.memorizationCategories)

        return DreamSourceSnapshot(
            coreEntries = coreEntries,
            customEntries = customEntries,
            seededYear = DreamCalendarManager.seededYear
        )
    }

    /**
     * Extracts dream symbols mentioned in a user's dream journal text using
     * Turkish stem/suffix normalization and exact word/phrase matching.
     */
    fun extractSymbolsFromDreamText(
        dreamText: String,
        symbols: List<DreamSymbol>
    ): List<DreamSymbol> {
        if (dreamText.isBlank() || symbols.isEmpty()) return emptyList()
        return extractSymbolsWithMatchers(dreamText, getOrBuildMatchers(symbols))
    }

    private fun extractSymbolsWithMatchers(
        dreamText: String,
        matchers: List<SymbolMatcher>
    ): List<DreamSymbol> {
        val normText = normalize(dreamText)
        if (normText.isBlank()) return emptyList()

        val tokens = normText.split(' ').filter { it.length >= 2 }
        val allStems = HashSet<String>(tokens.size * 3)
        for (token in tokens) {
            allStems.add(token)
            if (token.length >= 3) {
                allStems.addAll(DreamSymbolSearchEngine.generateTurkishStemCandidates(token))
            }
        }

        val paddedText = " $normText "
        val matched = ArrayList<DreamSymbol>()

        for (matcher in matchers) {
            val nameWords = matcher.nameWords
            val nameMatched = when {
                nameWords.size == 1 -> {
                    val w = nameWords.first()
                    w.length >= 3 && allStems.contains(w)
                }
                nameWords.size > 1 -> {
                    paddedText.contains(" ${matcher.normName} ") ||
                        nameWords.all { w -> w.length >= 2 && allStems.contains(w) }
                }
                else -> false
            }

            val aliasMatched = if (!nameMatched) {
                matcher.singleWordAliases.any { alias -> allStems.contains(alias) } ||
                    matcher.phraseAliases.any { phrase -> paddedText.contains(" $phrase ") }
            } else {
                false
            }

            if (nameMatched || aliasMatched) {
                matched.add(matcher.symbol)
            }
        }

        return matched
    }

    private fun resolveDateFromCategoryNameOrTimestamp(
        categoryName: String,
        createdAtMillis: Long,
        fallbackYear: Int
    ): LocalDate {
        val monthIdx = DreamCalendarManager.turkishMonths.indexOfFirst {
            it.equals(categoryName.trim(), ignoreCase = true)
        }
        val tsDate = try {
            Instant.ofEpochMilli(createdAtMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        } catch (_: Exception) {
            LocalDate.now()
        }
        return if (monthIdx in 0..11) {
            try {
                val targetMonth = monthIdx + 1
                val safeYear = fallbackYear.coerceIn(1970, 2100)
                val day = tsDate.dayOfMonth.coerceIn(1, LocalDate.of(safeYear, targetMonth, 1).lengthOfMonth())
                LocalDate.of(safeYear, targetMonth, day)
            } catch (_: Exception) {
                tsDate
            }
        } else {
            tsDate
        }
    }

    fun collectDreamEntries(
        symbols: List<DreamSymbol>,
        referenceDate: LocalDate = LocalDate.now()
    ): List<DreamEntryRecord> {
        return collectDreamEntriesFromSnapshot(
            snapshot = captureSourceSnapshot(),
            symbols = symbols,
            referenceDate = referenceDate
        )
    }

    fun collectDreamEntriesFromSnapshot(
        snapshot: DreamSourceSnapshot,
        symbols: List<DreamSymbol>,
        referenceDate: LocalDate = LocalDate.now()
    ): List<DreamEntryRecord> {
        if (snapshot.coreEntries.isEmpty() && snapshot.customEntries.isEmpty()) {
            return emptyList()
        }

        val matchers = getOrBuildMatchers(symbols)
        val records = ArrayList<DreamEntryRecord>(snapshot.coreEntries.size + snapshot.customEntries.size)
        val seenCoreCards = HashSet<Int>(snapshot.coreEntries.size * 2 + 1)

        // 1. Calendar day cards in ZikirDataStore (only those with actual dream content)
        for ((cardNum, data) in snapshot.coreEntries) {
            if (!DreamCalendarManager.hasRecordedDream(data)) continue
            val meta = DreamCalendarManager.getCardMeta(cardNum, snapshot.seededYear, referenceDate)
            val date = meta?.date ?: referenceDate
            val customTitlePart = data.title?.takeIf {
                it.isNotBlank() && it != meta?.displayTitle
            }.orEmpty()
            val bodyText = listOf(
                customTitlePart,
                data.turkishTranslation,
                data.virtuesAndSecrets,
                data.userNote,
                data.arabicReading2
            ).filter { it.isNotBlank() }.joinToString(" ")

            val matched = extractSymbolsWithMatchers(bodyText, matchers)
            seenCoreCards.add(cardNum)
            records.add(
                DreamEntryRecord(
                    sourceId = "core_card_$cardNum",
                    date = date,
                    title = data.title?.ifBlank { meta?.displayTitle ?: "$cardNum. Gün" } ?: (meta?.displayTitle ?: "$cardNum. Gün"),
                    fullText = bodyText,
                    matchedSymbols = matched
                )
            )
        }

        // 2. Custom entries stored inside Kayıtlar / Ezberler categories
        val seenCustomIds = HashSet<String>(snapshot.customEntries.size * 2 + 1)
        for (item in snapshot.customEntries) {
            val zikir = item.zikir
            if (!seenCustomIds.add(zikir.id)) continue
            val linkedCoreCard = if (zikir.id.startsWith("core_esma_")) {
                zikir.id.removePrefix("core_esma_").toIntOrNull()
            } else null

            if (linkedCoreCard != null) {
                if (seenCoreCards.contains(linkedCoreCard) || !DreamCalendarManager.hasRecordedDream(zikir)) {
                    continue
                }
            }

            val meta = linkedCoreCard?.let { c ->
                DreamCalendarManager.getCardMeta(c, snapshot.seededYear, referenceDate)
            }
            val customTitlePart = if (linkedCoreCard != null) {
                zikir.title.takeIf { it.isNotBlank() && it != meta?.displayTitle }.orEmpty()
            } else {
                zikir.title
            }

            val bodyText = listOf(
                customTitlePart,
                if (linkedCoreCard != null) "" else zikir.cardSubtitle,
                zikir.turkishTranslation,
                zikir.virtuesAndSecrets,
                zikir.userNote,
                zikir.arabicReading2
            ).filter { it.isNotBlank() }.joinToString(" ")

            if (bodyText.isBlank()) continue
            val linkedDate = meta?.date
                ?: resolveDateFromCategoryNameOrTimestamp(item.categoryName, zikir.createdAt, referenceDate.year)

            val matched = extractSymbolsWithMatchers(bodyText, matchers)
            records.add(
                DreamEntryRecord(
                    sourceId = zikir.id,
                    date = linkedDate,
                    title = zikir.title.ifBlank { item.categoryName },
                    fullText = bodyText,
                    matchedSymbols = matched
                )
            )
        }

        return records.sortedByDescending { it.date }
    }

    fun buildWeeklySeries(
        entries: List<DreamEntryRecord>,
        symbolId: String? = null,
        referenceDate: LocalDate = LocalDate.now()
    ): List<ChartDataPoint> {
        val countsByDate = HashMap<LocalDate, Int>()
        for (entry in entries) {
            val hitCount = if (symbolId == null) {
                if (entry.matchedSymbols.isNotEmpty()) entry.matchedSymbols.size else 1
            } else {
                if (entry.matchedSymbols.any { it.id == symbolId }) 1 else 0
            }
            if (hitCount > 0) {
                countsByDate[entry.date] = (countsByDate[entry.date] ?: 0) + hitCount
            }
        }

        return (6 downTo 0).map { daysAgo ->
            val d = referenceDate.minusDays(daysAgo.toLong())
            val label = "${d.dayOfMonth} ${shortMonths[d.monthValue - 1]}"
            ChartDataPoint(
                label = label,
                count = countsByDate[d] ?: 0,
                date = d
            )
        }
    }

    fun buildMonthlySeries(
        entries: List<DreamEntryRecord>,
        symbolId: String? = null,
        year: Int = LocalDate.now().year
    ): List<ChartDataPoint> {
        val countsByMonth = IntArray(13)
        for (entry in entries) {
            if (entry.date.year != year) continue
            val hitCount = if (symbolId == null) {
                if (entry.matchedSymbols.isNotEmpty()) entry.matchedSymbols.size else 1
            } else {
                if (entry.matchedSymbols.any { it.id == symbolId }) 1 else 0
            }
            if (hitCount > 0) {
                countsByMonth[entry.date.monthValue] += hitCount
            }
        }

        return (1..12).map { month ->
            ChartDataPoint(
                label = shortMonths[month - 1],
                count = countsByMonth[month],
                date = LocalDate.of(year.coerceIn(1970, 2100), month, 1)
            )
        }
    }

    fun computeStats(
        symbols: List<DreamSymbol>,
        referenceDate: LocalDate = LocalDate.now(),
        selectedSymbolId: String? = null
    ): DreamStatsSnapshot {
        return computeStatsFromSnapshot(
            sourceSnapshot = captureSourceSnapshot(),
            symbols = symbols,
            referenceDate = referenceDate,
            selectedSymbolId = selectedSymbolId
        )
    }

    fun computeStatsFromSnapshot(
        sourceSnapshot: DreamSourceSnapshot,
        symbols: List<DreamSymbol>,
        referenceDate: LocalDate = LocalDate.now(),
        selectedSymbolId: String? = null
    ): DreamStatsSnapshot {
        val entries = collectDreamEntriesFromSnapshot(sourceSnapshot, symbols, referenceDate)
        val recentStart = referenceDate.minusDays(6)
        val prevStart = referenceDate.minusDays(13)
        val prevEnd = referenceDate.minusDays(7)

        val statsMap = LinkedHashMap<String, MutableList<LocalDate>>()
        val symbolById = HashMap<String, DreamSymbol>()

        for (entry in entries) {
            for (sym in entry.matchedSymbols) {
                symbolById[sym.id] = sym
                statsMap.getOrPut(sym.id) { ArrayList() }.add(entry.date)
            }
        }

        val summaries = statsMap.mapNotNull { (id, dates) ->
            val sym = symbolById[id] ?: return@mapNotNull null
            val recent7 = dates.count { !it.isBefore(recentStart) && !it.isAfter(referenceDate) }
            val prev7 = dates.count { !it.isBefore(prevStart) && !it.isAfter(prevEnd) }
            val monthCount = dates.count { it.year == referenceDate.year && it.monthValue == referenceDate.monthValue }
            val direction = when {
                recent7 > prev7 -> TrendDirection.RISING
                recent7 < prev7 -> TrendDirection.FALLING
                else -> TrendDirection.STABLE
            }
            SymbolTrendSummary(
                symbol = sym,
                totalCount = dates.size,
                recent7DaysCount = recent7,
                previous7DaysCount = prev7,
                currentMonthCount = monthCount,
                direction = direction,
                lastSeenDate = dates.maxOrNull()
            )
        }.sortedWith(
            compareByDescending<SymbolTrendSummary> { it.recent7DaysCount - it.previous7DaysCount }
                .thenByDescending { it.totalCount }
                .thenBy { it.symbol.name }
        )

        val topSymbol = summaries.maxByOrNull { it.totalCount }
        val risingSymbols = summaries.filter { it.direction == TrendDirection.RISING || it.recent7DaysCount > 0 }
        val totalHits = entries.sumOf { it.matchedSymbols.size }
        val personalCount = symbols.count { it.personalMeaning.isNotBlank() || it.isCustom }

        return DreamStatsSnapshot(
            entries = entries,
            totalDreamEntries = entries.size,
            totalSymbolHits = totalHits,
            personalMeaningSymbolCount = personalCount,
            topSymbol = topSymbol,
            risingSymbols = risingSymbols,
            allTrackedSymbols = summaries,
            weeklySeries = buildWeeklySeries(entries, selectedSymbolId, referenceDate),
            monthlySeries = buildMonthlySeries(entries, selectedSymbolId, referenceDate.year)
        )
    }
}
