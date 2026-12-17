package com.example.dream

import com.example.util.SearchEngine
import kotlin.math.abs
import kotlin.math.min

object DreamSymbolSearchEngine {

    private val dreamFillerStopWords = setOf(
        "ruya", "ruyada", "ruyam", "ruyamda", "gordum", "goruyorum", "gormek",
        "vardi", "yoktu", "oldu", "olmus", "gibi", "kadar", "sonra", "once",
        "bir", "iki", "ve", "veya", "ile", "ama", "fakat", "cok", "az",
        "bana", "beni", "benim", "sana", "onu", "onun", "icinde", "ustunde",
        "altinda", "yaninda", "karsimda", "etrafimda", "birden", "aniden", "sanki"
    )

    private val turkishSuffixes = listOf(
        "iyorum", "iyordum", "uyorum", "uyordum", "iyorum", "iyordu", "uyordu",
        "larda", "lerde", "lardan", "lerden", "larim", "lerim", "larin", "lerin",
        "lari", "leri", "lar", "ler",
        "da", "de", "ta", "te", "dan", "den", "tan", "ten",
        "nda", "nde", "ndan", "nden",
        "ya", "ye", "yi", "yu", "yü",
        "na", "ne", "ni", "nu", "nü",
        "im", "um", "in", "un",
        "li", "lu", "siz", "suz", "lik", "luk",
        "ci", "cu", "mak", "mek",
        "di", "du", "ti", "tu", "dim", "dum", "tim", "tum",
        "a", "e", "i", "u"
    ).sortedByDescending { it.length }

    private val stemCache = java.util.concurrent.ConcurrentHashMap<String, List<String>>()

    private data class CachedPreparedSymbol(
        val signature: Int,
        val prepared: PreparedSymbol
    )

    private val preparedSymbolCache = java.util.concurrent.ConcurrentHashMap<String, CachedPreparedSymbol>()

    private fun normalize(text: String?): String = SearchEngine.normalizeTurkish(text)

    /**
     * Generates plausible root/stem candidates for a normalized Turkish token,
     * including consonant-softening reversal (ğ/g -> k, d -> t, c -> ç, b -> p).
     */
    internal fun generateTurkishStemCandidates(normToken: String): List<String> {
        if (normToken.length < 3) return listOf(normToken)
        if (normToken.length > 40) return listOf(normToken)
        stemCache[normToken]?.let { return it }

        val candidates = LinkedHashSet<String>(16)
        candidates.add(normToken)

        fun addWithSofteningReversal(stem: String) {
            if (stem.length < 2) return
            candidates.add(stem)
            when (stem.last()) {
                'g' -> candidates.add(stem.dropLast(1) + 'k')
                'd' -> candidates.add(stem.dropLast(1) + 't')
                'c' -> candidates.add(stem) // normalized 'ç' is already 'c'
                'b' -> candidates.add(stem.dropLast(1) + 'p')
            }
            // Buffer vowel/consonant drop (e.g. "kediyi" -> "kediy" -> "kedi", "yolculuga" -> "yolculuk")
            if (stem.endsWith("y") && stem.length >= 4) {
                candidates.add(stem.dropLast(1))
            }
        }

        // Single pass + second-level strip (e.g. "sigaralarimda" -> "sigaralarim" -> "sigaralar" -> "sigara")
        var frontier = listOf(normToken)
        outer@ for (depth in 0 until 3) {
            val next = mutableListOf<String>()
            for (word in frontier) {
                for (suffix in turkishSuffixes) {
                    if (word.length - suffix.length >= 3 && word.endsWith(suffix)) {
                        val stripped = word.dropLast(suffix.length)
                        if (candidates.add(stripped)) {
                            addWithSofteningReversal(stripped)
                            next.add(stripped)
                            if (candidates.size >= 24) break@outer
                        }
                    }
                }
            }
            if (next.isEmpty()) break
            frontier = next
        }

        val result = candidates.toList()
        if (stemCache.size > 4000) {
            stemCache.clear()
        }
        stemCache[normToken] = result
        return result
    }

    private fun levenshteinDistanceAtMostOne(a: String, b: String): Boolean {
        if (abs(a.length - b.length) > 1) return false
        if (a == b) return true
        val m = a.length
        val n = b.length
        if (m < 4 || n < 4) return false

        var i = 0
        var j = 0
        var edits = 0
        while (i < m && j < n) {
            if (a[i] == b[j]) {
                i++
                j++
            } else {
                edits++
                if (edits > 1) return false
                when {
                    m > n -> i++
                    n > m -> j++
                    else -> {
                        i++
                        j++
                    }
                }
            }
        }
        if (i < m || j < n) edits++
        return edits <= 1
    }

    private data class PreparedSymbol(
        val symbol: DreamSymbol,
        val normName: String,
        val nameWords: List<String>,
        val normAliases: List<String>,
        val aliasWords: List<String>,
        val normPersonal: String,
        val normGeneral: String
    )

    private fun prepare(symbol: DreamSymbol): PreparedSymbol {
        val sig = 31 * (31 * (31 * (31 * symbol.name.hashCode() + symbol.aliases.hashCode()) +
            symbol.personalMeaning.hashCode()) + symbol.generalMeaning.hashCode()) + symbol.categoryId.hashCode()
        val cached = preparedSymbolCache[symbol.id]
        if (cached != null && cached.signature == sig) {
            return if (cached.prepared.symbol == symbol) cached.prepared else cached.prepared.copy(symbol = symbol)
        }

        val normName = normalize(symbol.name)
        val nameWords = normName.split(' ').filter { it.isNotBlank() }
        val normAliases = symbol.aliases.map { normalize(it) }.filter { it.isNotBlank() }
        val aliasWords = normAliases.flatMap { it.split(' ') }.filter { it.isNotBlank() }.distinct()
        val prepared = PreparedSymbol(
            symbol = symbol,
            normName = normName,
            nameWords = nameWords,
            normAliases = normAliases,
            aliasWords = aliasWords,
            normPersonal = normalize(symbol.personalMeaning),
            normGeneral = normalize(symbol.generalMeaning)
        )
        if (preparedSymbolCache.size > 2000) {
            preparedSymbolCache.clear()
        }
        preparedSymbolCache[symbol.id] = CachedPreparedSymbol(sig, prepared)
        return prepared
    }

    fun search(
        query: String,
        symbols: List<DreamSymbol>,
        categoryFilterId: String? = null
    ): List<DreamSymbolMatch> {
        val trimmed = query.trim()
        val scopedSymbols = if (categoryFilterId.isNullOrBlank() || categoryFilterId == "all") {
            symbols
        } else if (categoryFilterId == "favorites") {
            symbols.filter { it.isFavorite }
        } else if (categoryFilterId == "personal") {
            symbols.filter { it.personalMeaning.isNotBlank() || it.isCustom }
        } else {
            symbols.filter { it.categoryId == categoryFilterId }
        }

        if (trimmed.isBlank()) {
            return scopedSymbols.map { sym ->
                DreamSymbolMatch(
                    symbol = sym,
                    score = if (sym.isFavorite) 10.0 else if (sym.personalMeaning.isNotBlank()) 5.0 else 1.0,
                    reason = DreamSymbolMatchReason.EXACT_NAME
                )
            }
        }

        val normQuery = normalize(trimmed)
        if (normQuery.isBlank()) return emptyList()

        val rawTokens = normQuery.split(' ').filter { it.isNotBlank() }
        val meaningfulTokens = rawTokens.filter { it !in dreamFillerStopWords && (it.length >= 2 || it.all { ch -> ch.isDigit() }) }
            .ifEmpty { rawTokens }
        val queryStemSets = meaningfulTokens.associateWith { generateTurkishStemCandidates(it) }
        val isSingleWordQuery = meaningfulTokens.size == 1
        val bigrams = if (meaningfulTokens.size >= 2) {
            (0 until meaningfulTokens.lastIndex).map { "${meaningfulTokens[it]} ${meaningfulTokens[it + 1]}" }
        } else {
            emptyList()
        }

        val results = ArrayList<DreamSymbolMatch>()

        for (sym in scopedSymbols) {
            val prep = prepare(sym)
            var score = 0.0
            var primaryReason: DreamSymbolMatchReason? = null
            val matchedTokenLabels = LinkedHashSet<String>()

            fun markReason(reason: DreamSymbolMatchReason, points: Double) {
                score += points
                if (primaryReason == null || reason.ordinal < primaryReason!!.ordinal) {
                    primaryReason = reason
                }
            }

            // 1. Whole-query exact/prefix/contains checks against Symbol Name
            if (prep.normName == normQuery || (isSingleWordQuery && prep.nameWords.any { it == meaningfulTokens.first() })) {
                markReason(DreamSymbolMatchReason.EXACT_NAME, 1_000_000.0)
            } else if (prep.normName.startsWith(normQuery) || (isSingleWordQuery && prep.nameWords.any { it.startsWith(meaningfulTokens.first()) })) {
                markReason(DreamSymbolMatchReason.PREFIX_OR_ROOT, 750_000.0)
            } else if (normQuery.length >= 3 && prep.normName.contains(normQuery)) {
                markReason(DreamSymbolMatchReason.PREFIX_OR_ROOT, 550_000.0)
            }

            // 2. Whole-query / bigram checks against Aliases
            if (prep.normAliases.any { it == normQuery } || bigrams.any { bg -> prep.normName == bg || prep.normAliases.contains(bg) }) {
                markReason(DreamSymbolMatchReason.ALIAS, 620_000.0)
            } else if (prep.normAliases.any { it.startsWith(normQuery) || (normQuery.length >= 3 && it.contains(normQuery)) }) {
                markReason(DreamSymbolMatchReason.ALIAS, 430_000.0)
            }

            // 3. Per-token stem + root matching (handles "rüyamda sigarayı ve siyah kedi gördüm")
            var tokenMatchCount = 0
            for (token in meaningfulTokens) {
                val stems = queryStemSets[token] ?: listOf(token)
                var matchedThisToken = false

                // Exact stem match on symbol name words
                if (stems.any { stem -> prep.nameWords.any { nw -> nw == stem } }) {
                    val pts = if (isSingleWordQuery) 900_000.0 else 320_000.0
                    markReason(
                        if (isSingleWordQuery) DreamSymbolMatchReason.PREFIX_OR_ROOT else DreamSymbolMatchReason.SENTENCE_TOKEN,
                        pts
                    )
                    matchedTokenLabels.add(sym.name)
                    matchedThisToken = true
                } else if (stems.any { stem -> stem.length >= 3 && prep.nameWords.any { nw -> nw.startsWith(stem) || stem.startsWith(nw) && nw.length >= 3 } }) {
                    markReason(
                        if (isSingleWordQuery) DreamSymbolMatchReason.PREFIX_OR_ROOT else DreamSymbolMatchReason.SENTENCE_TOKEN,
                        240_000.0
                    )
                    matchedTokenLabels.add(sym.name)
                    matchedThisToken = true
                }

                // Alias stem match
                if (!matchedThisToken && stems.any { stem -> prep.aliasWords.any { aw -> aw == stem || (stem.length >= 3 && aw.startsWith(stem)) } }) {
                    markReason(
                        if (isSingleWordQuery) DreamSymbolMatchReason.ALIAS else DreamSymbolMatchReason.SENTENCE_TOKEN,
                        210_000.0
                    )
                    matchedTokenLabels.add(sym.name)
                    matchedThisToken = true
                }

                // Typo tolerance (Levenshtein <= 1) on symbol name & aliases
                if (!matchedThisToken && token.length >= 4) {
                    val fuzzyHit = prep.nameWords.any { nw -> levenshteinDistanceAtMostOne(token, nw) } ||
                        prep.aliasWords.any { aw -> levenshteinDistanceAtMostOne(token, aw) }
                    if (fuzzyHit) {
                        markReason(DreamSymbolMatchReason.FUZZY, 120_000.0)
                        matchedTokenLabels.add(sym.name)
                        matchedThisToken = true
                    }
                }

                if (matchedThisToken) {
                    tokenMatchCount++
                }
            }

            // Bonus if multiple tokens in a sentence matched this symbol (e.g. "kırık ayna")
            if (tokenMatchCount > 1) {
                score += tokenMatchCount * 85_000.0
            }

            // 4. Personal meaning match
            if (prep.normPersonal.isNotBlank()) {
                val personalHit = prep.normPersonal.contains(normQuery) ||
                    meaningfulTokens.any { token ->
                        val stems = queryStemSets[token] ?: listOf(token)
                        stems.any { s -> s.length >= 3 && prep.normPersonal.contains(s) }
                    }
                if (personalHit) {
                    markReason(DreamSymbolMatchReason.PERSONAL_MEANING, 55_000.0)
                }
            }

            // 5. General meaning match (fallback if didn't already match name/alias strongly)
            if (score == 0.0 && normQuery.length >= 3) {
                val generalPhraseHit = prep.normGeneral.contains(normQuery)
                val generalTokenHits = meaningfulTokens.count { token ->
                    val stems = queryStemSets[token] ?: listOf(token)
                    stems.any { s -> s.length >= 4 && prep.normGeneral.contains(s) }
                }
                if (generalPhraseHit) {
                    markReason(DreamSymbolMatchReason.GENERAL_MEANING, 18_000.0)
                } else if (generalTokenHits > 0 && (isSingleWordQuery || generalTokenHits == meaningfulTokens.size)) {
                    markReason(DreamSymbolMatchReason.GENERAL_MEANING, 9_000.0 * generalTokenHits)
                }
            }

            if (score > 0.0 && primaryReason != null) {
                if (sym.personalMeaning.isNotBlank()) score += 1_500.0
                if (sym.isFavorite) score += 900.0
                if (sym.isCustom) score += 400.0

                results.add(
                    DreamSymbolMatch(
                        symbol = sym,
                        score = score,
                        reason = primaryReason!!,
                        matchedTokens = matchedTokenLabels.toList()
                    )
                )
            }
        }

        return results.sortedWith(
            compareByDescending<DreamSymbolMatch> { it.score }
                .thenBy { it.symbol.name }
        )
    }
}
