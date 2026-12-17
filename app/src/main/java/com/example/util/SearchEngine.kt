package com.example.util

import com.example.ui.screens.CategoryDataStore
import com.example.ui.screens.CategoryItem
import com.example.ui.screens.CustomZikir
import com.example.ui.screens.UnifiedSearchResult
import com.example.ui.screens.VirtueBlock
import com.example.ui.screens.ZikirData
import com.example.ui.screens.ZikirDataStore
import com.example.ui.screens.extractCleanHeadingText
import com.example.ui.screens.isPredominantlyArabic
import com.example.ui.screens.normalizeVirtuesHtml
import com.example.ui.screens.parseVirtuesAndSecrets
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

object SearchEngine {

    private val htmlRegex = Regex("<[^>]*>")
    private val whitespaceRegex = Regex("\\s+")
    private val arabicDiacriticsRegex = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")

    private data class ReadingLayers(
        val contentSignature: Int,
        val normDefaultTitle: String,
        val normCardSubtitle: String,
        val normHeadings: String,
        val normArabic: String,
        val plainArabicNoHarakat: String,
        val normOkunusu: String,
        val normAnlam: String,
        val normBibliography: String
    )

    private data class CustomZikirCachedEntry(
        val contentSignature: Int,
        val layers: ReadingLayers,
        val normNote: String,
        val normCustomNum: String
    )

    private val coreEsmaCache = ConcurrentHashMap<Int, ReadingLayers>()
    private val customZikirCache = ConcurrentHashMap<String, CustomZikirCachedEntry>()

    /**
     * Normalizes text for case-insensitive and diacritic-insensitive Turkish search.
     * Converts characters: ç->c, ğ->g, ı/i/İ/I/î->i, ö->o, ş->s, ü/û->u, â->a
     * Also converts Eastern/Extended Arabic-Indic digits (٠..٩, ۰..۹) to ASCII digits (0..9)
     * so numbered items such as ﴿٥﴾ are searchable via "5".
     * Strips HTML tags and punctuation, leaving letters, numbers, and single spaces.
     */
    fun normalizeTurkish(text: String?): String {
        if (text.isNullOrBlank()) return ""
        val cleanHtml = if (text.contains('<')) text.replace(htmlRegex, " ") else text
        val lower = cleanHtml.lowercase(Locale("tr", "TR"))
        val sb = StringBuilder(lower.length)
        var lastWasSpace = false
        for (i in 0 until lower.length) {
            val ch = lower[i]
            val mapped = when (ch) {
                'ç' -> 'c'
                'ğ' -> 'g'
                'ı', 'i', 'İ', 'I', 'î', 'í', 'ì' -> 'i'
                'ö' -> 'o'
                'ş' -> 's'
                'ü', 'û', 'ú', 'ù' -> 'u'
                'â', 'á', 'à' -> 'a'
                in '\u0660'..'\u0669' -> ('0'.code + (ch.code - 0x0660)).toChar()
                in '\u06F0'..'\u06F9' -> ('0'.code + (ch.code - 0x06F0)).toChar()
                in '0'..'9', in 'a'..'z' -> ch
                else -> ' '
            }
            if (mapped == ' ') {
                if (!lastWasSpace && sb.isNotEmpty()) {
                    sb.append(' ')
                    lastWasSpace = true
                }
            } else {
                sb.append(mapped)
                lastWasSpace = false
            }
        }
        return sb.toString().trimEnd()
    }

    private fun normalizeArabicForSearch(text: String?): String {
        if (text.isNullOrBlank()) return ""
        val noHtml = if (text.contains('<')) text.replace(htmlRegex, " ") else text
        val noHarakat = noHtml.replace(arabicDiacriticsRegex, "")
        val sb = StringBuilder(noHarakat.length)
        for (ch in noHarakat) {
            val mapped = when (ch) {
                'أ', 'إ', 'آ', 'ٱ' -> 'ا'
                'ى' -> 'ي'
                'ة' -> 'ه'
                'ؤ' -> 'و'
                'ئ' -> 'ي'
                in '\u0660'..'\u0669' -> ('0'.code + (ch.code - 0x0660)).toChar()
                in '\u06F0'..'\u06F9' -> ('0'.code + (ch.code - 0x06F0)).toChar()
                else -> ch
            }
            sb.append(mapped)
        }
        return sb.toString().replace(whitespaceRegex, " ").trim()
    }

    private fun containsArabicScript(text: String): Boolean {
        return text.any { ch -> ch in '\u0600'..'\u06FF' || ch in '\u0750'..'\u077F' }
    }

    // Optional number/ordinal keyword map (empty in clean template)
    private val numberMap: Map<Int, List<String>> = emptyMap()

    /**
     * Attempts to resolve the query to a specific section number (1..maxCardNumber).
     */
    fun parseTargetNumber(query: String): Int? {
        val norm = normalizeTurkish(query)
        if (norm.isBlank()) return null

        // 1. Direct digit matching (e.g. "5", "05", "5.", "#5", "bolum 5")
        val digitsOnly = norm.filter { it.isDigit() }
        if (digitsOnly.isNotEmpty()) {
            val num = digitsOnly.toIntOrNull()
            if (num != null && num in 1..maxOf(ZikirDataStore.getMaxCardNumber(), 999)) {
                if (norm == digitsOnly ||
                    norm == "$digitsOnly." ||
                    norm.startsWith("$digitsOnly ") ||
                    norm.endsWith(" $digitsOnly") ||
                    norm.contains("bolum $digitsOnly") ||
                    norm.contains("$digitsOnly bolum") ||
                    norm.contains("$digitsOnly inci") ||
                    norm.contains("$digitsOnly ci") ||
                    norm.contains("$digitsOnly nci") ||
                    norm.contains("$digitsOnly uncu") ||
                    norm.contains("$digitsOnly cu")
                ) {
                    return num
                }
            }
        }

        // 2. Clean common query words to extract the number word
        val cleanQuery = norm
            .replace("bolum", "")
            .replace("zikir", "")
            .replace("sayi", "")
            .replace("kart", "")
            .replace("inci", "")
            .replace("nci", "")
            .replace("uncu", "")
            .trim()

        // 3. Direct match against dictionary
        for ((num, phrases) in numberMap.entries.sortedByDescending { it.key }) {
            if (phrases.any { normalizeTurkish(it) == cleanQuery || normalizeTurkish(it) == norm }) {
                return num
            }
        }

        // 4. Token match against dictionary
        val words = norm.split(" ").filter { it.isNotBlank() }
        for ((num, phrases) in numberMap.entries.sortedByDescending { it.key }) {
            if (phrases.any { phrase ->
                    val normPhrase = normalizeTurkish(phrase)
                    val phraseWords = normPhrase.split(" ")
                    if (phraseWords.size == 1) {
                        words.contains(normPhrase)
                    } else {
                        norm.contains(normPhrase)
                    }
                }) {
                return num
            }
        }

        return null
    }

    private fun extractReadingLayers(
        title: String,
        cardSubtitle: String,
        arabicReading1: String,
        arabicReading2: String,
        turkishTranslation: String,
        virtuesAndSecrets: String,
        signature: Int
    ): ReadingLayers {
        val headingsSb = StringBuilder()
        val arabicSb = StringBuilder()
        val rawArabicSb = StringBuilder()
        val okunusuSb = StringBuilder()
        val anlamSb = StringBuilder()
        val bibSb = StringBuilder()

        if (arabicReading1.isNotBlank()) {
            rawArabicSb.append(arabicReading1).append(' ')
            arabicSb.append(normalizeTurkish(arabicReading1)).append(' ')
        }
        if (arabicReading2.isNotBlank()) {
            okunusuSb.append(normalizeTurkish(arabicReading2)).append(' ')
        }
        if (turkishTranslation.isNotBlank()) {
            anlamSb.append(normalizeTurkish(turkishTranslation)).append(' ')
        }

        val cleanedVirtues = normalizeVirtuesHtml(virtuesAndSecrets)
        if (cleanedVirtues.isNotEmpty()) {
            val blocks = parseVirtuesAndSecrets(cleanedVirtues)
            for (block in blocks) {
                when (block) {
                    is VirtueBlock.Heading -> {
                        val h = extractCleanHeadingText(block.html)
                        if (h.isNotBlank()) headingsSb.append(normalizeTurkish(h)).append(' ')
                    }
                    is VirtueBlock.Arabic -> {
                        rawArabicSb.append(block.html).append(' ')
                        arabicSb.append(normalizeTurkish(block.html)).append(' ')
                    }
                    is VirtueBlock.Transliteration -> {
                        okunusuSb.append(normalizeTurkish(block.html)).append(' ')
                    }
                    is VirtueBlock.Translation -> {
                        anlamSb.append(normalizeTurkish(block.html)).append(' ')
                    }
                    is VirtueBlock.Paragraph -> {
                        if (isPredominantlyArabic(block.html)) {
                            rawArabicSb.append(block.html).append(' ')
                            arabicSb.append(normalizeTurkish(block.html)).append(' ')
                        } else {
                            anlamSb.append(normalizeTurkish(block.html)).append(' ')
                        }
                    }
                    is VirtueBlock.Bibliography -> {
                        bibSb.append(normalizeTurkish(block.html)).append(' ')
                    }
                    VirtueBlock.Divider -> Unit
                }
            }
        }

        return ReadingLayers(
            contentSignature = signature,
            normDefaultTitle = normalizeTurkish(title),
            normCardSubtitle = normalizeTurkish(cardSubtitle),
            normHeadings = headingsSb.toString().trim(),
            normArabic = arabicSb.toString().trim(),
            plainArabicNoHarakat = normalizeArabicForSearch(rawArabicSb.toString()),
            normOkunusu = okunusuSb.toString().trim(),
            normAnlam = anlamSb.toString().trim(),
            normBibliography = bibSb.toString().trim()
        )
    }

    private fun isExactWordMatch(text: String, query: String): Boolean {
        if (text.isBlank() || query.isBlank()) return false
        val words = text.split(' ')
        return words.any { it == query }
    }

    private fun isStartsWithWord(text: String, query: String): Boolean {
        if (text.isBlank() || query.isBlank()) return false
        val words = text.split(' ')
        return words.any { it.startsWith(query) }
    }

    private fun tokenMatches(text: String, token: String): Boolean {
        if (text.isBlank() || token.isBlank()) return false
        return if (token.all { it.isDigit() } || token.length < 3) {
            isExactWordMatch(text, token)
        } else {
            text.contains(token)
        }
    }

    /**
     * Scores a normalized text tier safely without numeric substring pollution.
     * For pure digit queries (e.g. "5", "05"), only exact word / canonical numeric matches
     * (like "5." -> "5", "(5)", "﴿٥﴾" -> "5") match so "15", "25", "50" never falsely match "5".
     */
    private fun scoreField(
        fieldText: String,
        normQuery: String,
        canonicalDigitQuery: String?,
        isDigitOnlyQuery: Boolean,
        queryTokens: List<String>,
        exactWeight: Double,
        startsWithWeight: Double,
        exactWordWeight: Double,
        wordStartsWeight: Double,
        containsWeight: Double,
        tokenWeight: Double
    ): Double {
        if (fieldText.isBlank() || normQuery.isBlank()) return 0.0

        if (isDigitOnlyQuery) {
            if (fieldText == normQuery || (canonicalDigitQuery != null && fieldText == canonicalDigitQuery)) {
                return exactWeight
            }
            if (isExactWordMatch(fieldText, normQuery) ||
                (canonicalDigitQuery != null && isExactWordMatch(fieldText, canonicalDigitQuery))
            ) {
                return exactWordWeight
            }
            return 0.0
        }

        if (fieldText == normQuery) return exactWeight
        if (fieldText.startsWith(normQuery)) return startsWithWeight
        if (isExactWordMatch(fieldText, normQuery)) return exactWordWeight
        if (isStartsWithWord(fieldText, normQuery)) return wordStartsWeight
        if (normQuery.length >= 3 && fieldText.contains(normQuery)) return containsWeight
        if (queryTokens.isNotEmpty()) {
            val matched = queryTokens.count { tokenMatches(fieldText, it) }
            if (matched == queryTokens.size && queryTokens.size > 1) {
                return tokenWeight
            }
            if (matched > 0) {
                return (tokenWeight * 0.55) * (matched.toDouble() / queryTokens.size.toDouble())
            }
        }
        return 0.0
    }

    private fun scoreReadingLayers(
        layers: ReadingLayers,
        normNote: String,
        rawQuery: String,
        normQuery: String,
        canonicalDigitQuery: String?,
        isDigitOnlyQuery: Boolean,
        queryTokens: List<String>
    ): Double {
        var score = 0.0

        // Tier 3: Kart Alt Başlığı (400_000 .. 600_000)
        score += scoreField(
            fieldText = layers.normCardSubtitle,
            normQuery = normQuery,
            canonicalDigitQuery = canonicalDigitQuery,
            isDigitOnlyQuery = isDigitOnlyQuery,
            queryTokens = queryTokens,
            exactWeight = 600_000.0,
            startsWithWeight = 560_000.0,
            exactWordWeight = 520_000.0,
            wordStartsWeight = 480_000.0,
            containsWeight = 440_000.0,
            tokenWeight = 410_000.0
        )

        // Okuma Sayfası Önem Sırası (toplamları < 380_000, her katman altındakilerin toplamını matematiksel olarak geçer):
        // 1) Bölüm İçi Alt Başlıklar (180_000 .. 240_000)
        score += scoreField(
            fieldText = layers.normHeadings,
            normQuery = normQuery,
            canonicalDigitQuery = canonicalDigitQuery,
            isDigitOnlyQuery = isDigitOnlyQuery,
            queryTokens = queryTokens,
            exactWeight = 240_000.0,
            startsWithWeight = 225_000.0,
            exactWordWeight = 215_000.0,
            wordStartsWeight = 200_000.0,
            containsWeight = 190_000.0,
            tokenWeight = 180_000.0
        )

        // 2) Okuma Sayfası: Arapça Metin (70_000 .. 90_000)
        var arabicScore = scoreField(
            fieldText = layers.normArabic,
            normQuery = normQuery,
            canonicalDigitQuery = canonicalDigitQuery,
            isDigitOnlyQuery = isDigitOnlyQuery,
            queryTokens = queryTokens,
            exactWeight = 90_000.0,
            startsWithWeight = 85_000.0,
            exactWordWeight = 82_000.0,
            wordStartsWeight = 78_000.0,
            containsWeight = 74_000.0,
            tokenWeight = 70_000.0
        )
        if (containsArabicScript(rawQuery) && layers.plainArabicNoHarakat.isNotBlank()) {
            val normArabicQuery = normalizeArabicForSearch(rawQuery)
            if (normArabicQuery.isNotBlank()) {
                if (layers.plainArabicNoHarakat == normArabicQuery) {
                    arabicScore = maxOf(arabicScore, 90_000.0)
                } else if (isExactWordMatch(layers.plainArabicNoHarakat, normArabicQuery)) {
                    arabicScore = maxOf(arabicScore, 85_000.0)
                } else if (layers.plainArabicNoHarakat.contains(normArabicQuery)) {
                    arabicScore = maxOf(arabicScore, 78_000.0)
                }
            }
        }
        score += arabicScore

        // 3) Okuma Sayfası: Okunuşu / Transliterasyon (25_000 .. 38_000)
        score += scoreField(
            fieldText = layers.normOkunusu,
            normQuery = normQuery,
            canonicalDigitQuery = canonicalDigitQuery,
            isDigitOnlyQuery = isDigitOnlyQuery,
            queryTokens = queryTokens,
            exactWeight = 38_000.0,
            startsWithWeight = 35_000.0,
            exactWordWeight = 33_000.0,
            wordStartsWeight = 30_000.0,
            containsWeight = 27_500.0,
            tokenWeight = 25_000.0
        )

        // 4) Okuma Sayfası: Anlamı / Türkçe Meâl (6_000 .. 16_000)
        score += scoreField(
            fieldText = layers.normAnlam,
            normQuery = normQuery,
            canonicalDigitQuery = canonicalDigitQuery,
            isDigitOnlyQuery = isDigitOnlyQuery,
            queryTokens = queryTokens,
            exactWeight = 16_000.0,
            startsWithWeight = 14_500.0,
            exactWordWeight = 13_000.0,
            wordStartsWeight = 10_500.0,
            containsWeight = 8_000.0,
            tokenWeight = 6_000.0
        )

        // 5) Okuma Sayfası: Kişisel Notlar (1_000 .. 3_500)
        score += scoreField(
            fieldText = normNote,
            normQuery = normQuery,
            canonicalDigitQuery = canonicalDigitQuery,
            isDigitOnlyQuery = isDigitOnlyQuery,
            queryTokens = queryTokens,
            exactWeight = 3_500.0,
            startsWithWeight = 3_100.0,
            exactWordWeight = 2_700.0,
            wordStartsWeight = 2_200.0,
            containsWeight = 1_600.0,
            tokenWeight = 1_000.0
        )

        // 6) Okuma Sayfası: Kaynakça / Dipnot (120 .. 600)
        score += scoreField(
            fieldText = layers.normBibliography,
            normQuery = normQuery,
            canonicalDigitQuery = canonicalDigitQuery,
            isDigitOnlyQuery = isDigitOnlyQuery,
            queryTokens = queryTokens,
            exactWeight = 600.0,
            startsWithWeight = 520.0,
            exactWordWeight = 450.0,
            wordStartsWeight = 350.0,
            containsWeight = 240.0,
            tokenWeight = 120.0
        )

        return score
    }

    private fun getOrComputeCoreLayers(number: Int, data: ZikirData): ReadingLayers {
        val defaultTitle = data.title ?: "Bölüm $number"
        val subtitle = data.cardSubtitle ?: ""
        val sig = arrayOf(
            defaultTitle,
            subtitle,
            data.arabicReading1,
            data.arabicReading2,
            data.turkishTranslation,
            data.virtuesAndSecrets
        ).contentHashCode()

        val existing = coreEsmaCache[number]
        if (existing != null && existing.contentSignature == sig) {
            return existing
        }
        val computed = extractReadingLayers(
            title = defaultTitle,
            cardSubtitle = subtitle,
            arabicReading1 = data.arabicReading1,
            arabicReading2 = data.arabicReading2,
            turkishTranslation = data.turkishTranslation,
            virtuesAndSecrets = data.virtuesAndSecrets,
            signature = sig
        )
        coreEsmaCache[number] = computed
        return computed
    }

    private fun getOrComputeCustomEntry(zikir: CustomZikir): CustomZikirCachedEntry {
        val sig = arrayOf(
            zikir.title,
            zikir.cardSubtitle,
            zikir.arabicReading1,
            zikir.arabicReading2,
            zikir.turkishTranslation,
            zikir.virtuesAndSecrets,
            zikir.userNote,
            zikir.customNumber ?: ""
        ).contentHashCode()

        val existing = customZikirCache[zikir.id]
        if (existing != null && existing.contentSignature == sig) {
            return existing
        }
        val layers = extractReadingLayers(
            title = zikir.title,
            cardSubtitle = zikir.cardSubtitle,
            arabicReading1 = zikir.arabicReading1,
            arabicReading2 = zikir.arabicReading2,
            turkishTranslation = zikir.turkishTranslation,
            virtuesAndSecrets = zikir.virtuesAndSecrets,
            signature = sig
        )
        val computed = CustomZikirCachedEntry(
            contentSignature = sig,
            layers = layers,
            normNote = normalizeTurkish(zikir.userNote),
            normCustomNum = normalizeTurkish(zikir.customNumber)
        )
        customZikirCache[zikir.id] = computed
        return computed
    }

    /**
     * Calculates a relevance score for a Core Esma.
     */
    fun calculateCoreEsmaScore(
        number: Int,
        data: ZikirData,
        rawQuery: String,
        normQuery: String,
        targetNumber: Int?
    ): Double {
        if (normQuery.isBlank() && !containsArabicScript(rawQuery)) return 0.0

        var score = 0.0
        val isDigitOnlyQuery = normQuery.isNotEmpty() && normQuery.all { it.isDigit() }
        val canonicalDigitQuery = if (isDigitOnlyQuery) normQuery.toIntOrNull()?.toString() else null
        val effectiveTargetNumber = targetNumber ?: canonicalDigitQuery?.toIntOrNull()

        // Tier 1: Kart Numarası Tam Eşleşmesi (en üstte)
        if (effectiveTargetNumber != null && effectiveTargetNumber == number) {
            score += 10_000_000.0
        }

        val layers = getOrComputeCoreLayers(number, data)
        val customTitle = ZikirDataStore.getTitle(number)
        val normCustomTitle = normalizeTurkish(customTitle)
        val normNote = normalizeTurkish(data.userNote)
        val queryTokens = normQuery.split(" ").filter { token ->
            token.length >= 2 || token.all { it.isDigit() }
        }

        // Tier 2: Kart Başlığı (1_000_000 .. 2_000_000)
        val defaultTitleScore = scoreField(
            fieldText = layers.normDefaultTitle,
            normQuery = normQuery,
            canonicalDigitQuery = canonicalDigitQuery,
            isDigitOnlyQuery = isDigitOnlyQuery,
            queryTokens = queryTokens,
            exactWeight = 2_000_000.0,
            startsWithWeight = 1_650_000.0,
            exactWordWeight = 1_450_000.0,
            wordStartsWeight = 1_250_000.0,
            containsWeight = 1_100_000.0,
            tokenWeight = 1_000_000.0
        )
        val customTitleScore = scoreField(
            fieldText = normCustomTitle,
            normQuery = normQuery,
            canonicalDigitQuery = canonicalDigitQuery,
            isDigitOnlyQuery = isDigitOnlyQuery,
            queryTokens = queryTokens,
            exactWeight = 2_000_000.0,
            startsWithWeight = 1_650_000.0,
            exactWordWeight = 1_450_000.0,
            wordStartsWeight = 1_250_000.0,
            containsWeight = 1_100_000.0,
            tokenWeight = 1_000_000.0
        )
        score += maxOf(defaultTitleScore, customTitleScore)

        // Tier 3..8: Alt başlık + Okuma Sayfası Önem Sırası
        score += scoreReadingLayers(
            layers = layers,
            normNote = normNote,
            rawQuery = rawQuery,
            normQuery = normQuery,
            canonicalDigitQuery = canonicalDigitQuery,
            isDigitOnlyQuery = isDigitOnlyQuery,
            queryTokens = queryTokens
        )

        return score
    }

    /**
     * Calculates a relevance score for a Custom Zikir in Records or Memorization.
     */
    fun calculateCustomZikirScore(
        zikir: CustomZikir,
        rawQuery: String,
        normQuery: String,
        targetNumber: Int?,
        indexInParent: Int = -1
    ): Double {
        if (normQuery.isBlank() && !containsArabicScript(rawQuery)) return 0.0

        var score = 0.0
        val entry = getOrComputeCustomEntry(zikir)
        val isDigitOnlyQuery = normQuery.isNotEmpty() && normQuery.all { it.isDigit() }
        val canonicalDigitQuery = if (isDigitOnlyQuery) normQuery.toIntOrNull()?.toString() else null
        val effectiveTargetNumber = targetNumber ?: canonicalDigitQuery?.toIntOrNull()

        // Tier 1: Kart Numarası Tam Eşleşmesi (05 numaralı özel kartlar da hemen en üstte yer alır)
        val customNumInt = zikir.customNumber?.trim()?.toIntOrNull()
        val hasExplicitCustomNumberMatch = !zikir.customNumber.isNullOrBlank() && (
            entry.normCustomNum == normQuery ||
                (canonicalDigitQuery != null && entry.normCustomNum == canonicalDigitQuery) ||
                (effectiveTargetNumber != null && customNumInt == effectiveTargetNumber)
            )
        if (hasExplicitCustomNumberMatch) {
            score += 9_500_000.0
        }

        val queryTokens = normQuery.split(" ").filter { token ->
            token.length >= 2 || token.all { it.isDigit() }
        }

        // Tier 2: Kart Başlığı (1_000_000 .. 2_000_000)
        score += scoreField(
            fieldText = entry.layers.normDefaultTitle,
            normQuery = normQuery,
            canonicalDigitQuery = canonicalDigitQuery,
            isDigitOnlyQuery = isDigitOnlyQuery,
            queryTokens = queryTokens,
            exactWeight = 2_000_000.0,
            startsWithWeight = 1_650_000.0,
            exactWordWeight = 1_450_000.0,
            wordStartsWeight = 1_250_000.0,
            containsWeight = 1_100_000.0,
            tokenWeight = 1_000_000.0
        )

        // Tier 3..8: Alt başlık + Okuma Sayfası Önem Sırası
        score += scoreReadingLayers(
            layers = entry.layers,
            normNote = entry.normNote,
            rawQuery = rawQuery,
            normQuery = normQuery,
            canonicalDigitQuery = canonicalDigitQuery,
            isDigitOnlyQuery = isDigitOnlyQuery,
            queryTokens = queryTokens
        )

        return score
    }

    private data class ScoredResult(
        val result: UnifiedSearchResult,
        val score: Double,
        val secondaryOrder: Int
    )

    /**
     * Executes a unified search across all Core Esmas, Records, and Memorization zikirs,
     * returning all matches sorted strictly by importance order:
     * 1) Exact card number matches (e.g. all "05" cards first — Core 05, then Custom 05)
     * 2) Card Title & Card Subtitle
     * 3) Reading Page Importance Order: Section Headings -> Arabic -> Okunuşu -> Anlam -> User Note -> Bibliography
     */
    fun searchAll(query: String): List<UnifiedSearchResult> {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return emptyList()

        val normQuery = normalizeTurkish(trimmed)
        val targetNumber = parseTargetNumber(trimmed)

        val scoredList = mutableListOf<ScoredResult>()

        // 1. Core Home Cards
        for (number in ZikirDataStore.getAllCardNumbers()) {
            val data = ZikirDataStore.getData(number)
            val score = calculateCoreEsmaScore(number, data, trimmed, normQuery, targetNumber)
            if (score > 0.0) {
                scoredList.add(ScoredResult(UnifiedSearchResult.CoreEsma(number), score, number))
            }
        }

        // Helper to recursively collect custom zikirs for search
        fun collectZikirs(type: String, category: CategoryItem, baseOrder: Int) {
            category.zikirs.forEachIndexed { zikirIdx, zikir ->
                val linkedCoreCard = if (zikir.id.startsWith("core_esma_")) {
                    zikir.id.removePrefix("core_esma_").toIntOrNull()
                } else null
                if (linkedCoreCard != null && ZikirDataStore.zikirDataMap.containsKey(linkedCoreCard)) {
                    return@forEachIndexed
                }
                val score = calculateCustomZikirScore(zikir, trimmed, normQuery, targetNumber, zikirIdx)
                if (score > 0.0) {
                    val order = baseOrder + zikirIdx
                    scoredList.add(
                        ScoredResult(
                            UnifiedSearchResult.CustomZikirResult(type, category, zikir),
                            score,
                            order
                        )
                    )
                }
            }
            category.subCategories.forEachIndexed { subIdx, subCat ->
                collectZikirs(type, subCat, baseOrder + (subIdx + 1) * 100)
            }
        }

        // 2. Records Categories & Zikirs
        CategoryDataStore.recordsCategories.forEachIndexed { catIdx, category ->
            collectZikirs("records", category, 1000 + catIdx * 1000)
        }

        // 3. Memorization Categories & Zikirs
        CategoryDataStore.memorizationCategories.forEachIndexed { catIdx, category ->
            collectZikirs("memorization", category, 5000 + catIdx * 1000)
        }

        return scoredList
            .sortedWith(
                compareByDescending<ScoredResult> { it.score }
                    .thenBy { if (it.result is UnifiedSearchResult.CoreEsma) 0 else 1 }
                    .thenBy { it.secondaryOrder }
            )
            .map { it.result }
    }

    /**
     * Executes a prioritized search within a category (including all its subcategories),
     * sorted by descending importance score (card number -> title -> subtitle -> reading page importance).
     */
    fun searchCategory(
        query: String,
        categoryType: String,
        category: CategoryItem
    ): List<UnifiedSearchResult> {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return emptyList()

        val normQuery = normalizeTurkish(trimmed)
        val targetNumber = parseTargetNumber(trimmed)

        val scoredList = mutableListOf<ScoredResult>()

        // 1. Core Esmas
        for (number in ZikirDataStore.getAllCardNumbers()) {
            val data = ZikirDataStore.getData(number)
            val score = calculateCoreEsmaScore(number, data, trimmed, normQuery, targetNumber)
            if (score > 0.0) {
                scoredList.add(ScoredResult(UnifiedSearchResult.CoreEsma(number), score, number))
            }
        }

        // 2. Custom Zikirs in this category and all its subcategories
        fun collectZikirs(cat: CategoryItem, baseOrder: Int) {
            cat.zikirs.forEachIndexed { zikirIdx, zikir ->
                val score = calculateCustomZikirScore(zikir, trimmed, normQuery, targetNumber, zikirIdx)
                if (score > 0.0) {
                    val order = baseOrder + zikirIdx
                    scoredList.add(
                        ScoredResult(
                            UnifiedSearchResult.CustomZikirResult(categoryType, cat, zikir),
                            score,
                            order
                        )
                    )
                }
            }
            cat.subCategories.forEachIndexed { subIdx, subCat ->
                collectZikirs(subCat, baseOrder + (subIdx + 1) * 100)
            }
        }

        collectZikirs(category, 1000)

        return scoredList
            .sortedWith(
                compareByDescending<ScoredResult> { it.score }
                    .thenBy { if (it.result is UnifiedSearchResult.CoreEsma) 0 else 1 }
                    .thenBy { it.secondaryOrder }
            )
            .map { it.result }
    }

    /**
     * Returns the list of Core Esma card numbers sorted by search relevance / reading importance.
     * When query is blank, returns the natural order.
     */
    fun searchCoreEsmas(query: String): List<Int> {
        val trimmed = query.trim()
        val allNumbers = ZikirDataStore.getAllCardNumbers()
        if (trimmed.isBlank()) return allNumbers

        val normQuery = normalizeTurkish(trimmed)
        val targetNumber = parseTargetNumber(trimmed)

        val scored = mutableListOf<Pair<Int, Double>>()
        for (number in allNumbers) {
            val data = ZikirDataStore.getData(number)
            val score = calculateCoreEsmaScore(number, data, trimmed, normQuery, targetNumber)
            if (score > 0.0) {
                scored.add(Pair(number, score))
            }
        }

        return scored
            .sortedWith(compareByDescending<Pair<Int, Double>> { it.second }.thenBy { it.first })
            .map { it.first }
    }
}
