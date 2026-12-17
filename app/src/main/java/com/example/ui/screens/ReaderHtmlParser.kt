package com.example.ui.screens

private val htmlRegex = Regex("<[^>]*>")
private val bibliographyRegex = Regex("(<em>|<i>)\\s*\\(.*?\\)\\s*(</em>|</i>)\\s*(?:</p>)?\\s*$", RegexOption.IGNORE_CASE)
private val commentRegex = Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL)
private val pEndRegex = Regex("</p>", RegexOption.IGNORE_CASE)
private val emTagRegex = Regex("</?(em|i)>", RegexOption.IGNORE_CASE)
private val strongRedRegex = Regex("<strong\\s+style=[\"\'][^\"\']*color:\\s*(?:red|#8b0000|#d32f2f|#a52a2a|#b22222)[^\"\']*[\"\']\\s*>([\\s\\S]*?)</strong>", RegexOption.IGNORE_CASE)
private val bRedRegex = Regex("<b\\s+style=[\"\'][^\"\']*color:\\s*(?:red|#8b0000|#d32f2f|#a52a2a|#b22222)[^\"\']*[\"\']\\s*>([\\s\\S]*?)</b>", RegexOption.IGNORE_CASE)
private val spanRedRegex = Regex("<span\\s+style=[\"\'][^\"\']*color:\\s*(?:red|#8b0000|#d32f2f|#a52a2a|#b22222)[^\"\']*[\"\']\\s*>([\\s\\S]*?)</span>", RegexOption.IGNORE_CASE)
private val ayetHeaderRegex = Regex("(^|<p[^>]*>|<li[^>]*>|<div[^>]*>|<br\\s*/?>)\\s*(?:<(?:b|strong)>)?\\s*([0-9]{1,3}(?:\\s*[\\.\\)]?\\s*(?:[\\-\\–]|ve)\\s*[0-9]{1,3})?\\s*[\\.\\)]?\\s*[aâAÂ]yet(?:ler)?\\s*:?)\\s*(?:</(?:b|strong)>)?\\s*", RegexOption.IGNORE_CASE)
private val strongBulletRegex = Regex("(^|<p[^>]*>|<li[^>]*>|<div[^>]*>|<br\\s*/?>)\\s*<(strong|b)>\\s*(\\([0-9a-zA-Z]+\\)|[0-9]{1,3}[\\.\\)\\-]|[a-zA-Z][\\.\\)\\-]|[ivxIVX]{1,4}[\\.\\)\\-]|[•●▪▫–—\\-\\*])\\s*</\\2>\\s*(?!\\s*(?:[0-9]{3}|[aâAÂ]yet|«))", RegexOption.IGNORE_CASE)
private val plainBulletRegex = Regex("(^|<p[^>]*>|<li[^>]*>|<div[^>]*>|<br\\s*/?>)\\s*(\\([0-9a-zA-Z]+\\)|[0-9]{1,3}[\\.\\)\\-]|[a-zA-Z][\\.\\)\\-]|[ivxIVX]{1,4}[\\.\\)\\-]|[•●▪▫–—\\-\\*])\\s+(?!\\s*(?:[0-9]{3}|[aâAÂ]yet|«))", RegexOption.IGNORE_CASE)
private val whitespaceRegex = Regex("\\s+")
private val ordinalStartRegex = Regex("^\\s*([0-9]{1,2}|[a-zA-Z]|[ivxIVX]{1,4})[\\)\\.\\-]")
private val pStartRegex = Regex("^\\s*<p[^>]*?>")
private val pEndAnchorRegex = Regex("</p>\\s*$")
private val anyPStartRegex = Regex("<p[^>]*?>")
private val divStartRegex = Regex("<div[^>]*?>")
private val listBulletRegex = Regex("^(?:[•●▪▫–—\\-\\*]|\\(?[0-9a-zA-Z]+[\\.\\)\\-]|[ivxIVX]+[\\.\\)\\-])")
private val fontSizeAttrRegex = Regex("font-size\\s*:\\s*([0-9]+)(?:px)?", RegexOption.IGNORE_CASE)
private val brokenAyetRangeRegex = Regex("<b>\\s*<font[^>]*>\\s*([0-9]{1,3}\\-)\\s*</font>\\s*</b>\\s*<b>\\s*([0-9]{1,3}\\.\\s*[aâAÂ]yet(?:ler)?\\s*:?)\\s*</b>", RegexOption.IGNORE_CASE)
private val brokenAyetSingleRegex = Regex("<b>\\s*<font[^>]*>\\s*([0-9]{1,3}\\.?)\\s*</font>\\s*</b>\\s*<b>\\s*([aâAÂ]yet(?:ler)?\\s*:?)\\s*</b>", RegexOption.IGNORE_CASE)
private val listItemSplitRegex = Regex("^(\\s*\\(?[0-9a-zA-Z]+[\\.\\)\\-]\\s*)(.*)$", RegexOption.DOT_MATCHES_ALL)
private val divStartAnchorRegex = Regex("^<div[^>]*>", RegexOption.IGNORE_CASE)
private val divEndAnchorRegex = Regex("</div>$", RegexOption.IGNORE_CASE)
private val pEndAnchorIgnoreCaseRegex = Regex("</p>$", RegexOption.IGNORE_CASE)
private val pOpenAnchorRegex = Regex("^<p[^>]*>", RegexOption.IGNORE_CASE)
private val doubleBreakSplitRegex = Regex("(?:<br\\s*/?>\\s*){2,}|\\n\\s*\\n+")
private val trailingBreaksRegex = Regex("<br\\s*/?>\\s*$", RegexOption.IGNORE_CASE)
private val virtuesBlockPattern = Regex(
    "(<h[1-6][^>]*?>.*?</h[1-6]>|<p[^>]*?>.*?</p>|<hr[^>]*?>|<div[^>]*?direction:\\s*rtl[^>]*?>.*?</div[^>]*?>|<div[^>]*?dir=\"rtl\"[^>]*?>.*?</div[^>]*?>|<div[^>]*?class=\"arabic\"[^>]*?>.*?</div[^>]*?>)",
    setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
)
private val divStylePrefixRegex = Regex("^<div style=\"(?![^\"]*direction\\s*:\\s*rtl)[^\"]*\">", RegexOption.IGNORE_CASE)

private val processedParagraphHtmlCache = android.util.LruCache<String, String>(600)
private val virtuesParseCache = android.util.LruCache<String, List<VirtueBlock>>(80)

internal fun normalizeVirtuesHtml(raw: String): String {
    if (raw.isEmpty()) return ""
    val trimmed = raw.trim()
    val match = divStylePrefixRegex.find(trimmed) ?: return trimmed
    return if (trimmed.endsWith("</div>", ignoreCase = true)) {
        trimmed.substring(match.range.last + 1, trimmed.length - 6).trim()
    } else {
        trimmed
    }
}

internal fun getCachedProcessedParagraphHtml(rawHtml: String): String {
    if (rawHtml.isEmpty()) return rawHtml
    processedParagraphHtmlCache.get(rawHtml)?.let { return it }
    val rawProcessed = formatParagraphHtmlWithBibliography(rawHtml, "#E53935")
        .replace("text-align: center;", "text-align: left;")
        .replace("text-align:center;", "text-align:left;")
    val finalHtml = formatArabicAllahHighlight(stripOuterParagraphTags(rawProcessed))
    processedParagraphHtmlCache.put(rawHtml, finalHtml)
    return finalHtml
}

suspend fun prewarmReaderContentCache(
    arabicReading1: String,
    virtuesAndSecrets: String,
    overrideStyle: String? = null,
    overrideSize: String? = null,
    overrideColorId: String? = null,
    isVirtuesCleaned: Boolean = false
) {
    if (arabicReading1.isNotEmpty()) {
        val h1 = getCachedProcessedArabicHtml(arabicReading1)
        com.example.ui.components.parseHtmlToAnnotatedString(
            html = h1,
            overrideStyle = overrideStyle,
            overrideSize = overrideSize,
            overrideColorId = overrideColorId
        )
    }
    val cleanedVirtues = if (isVirtuesCleaned) virtuesAndSecrets else normalizeVirtuesHtml(virtuesAndSecrets)
    if (cleanedVirtues.isNotEmpty()) {
        val blocks = parseVirtuesAndSecrets(cleanedVirtues)
        for (block in blocks) {
            when (block) {
                is VirtueBlock.Heading -> {
                    val cleanHeading = extractCleanHeadingText(block.html).uppercase(java.util.Locale("tr"))
                    com.example.ui.components.parseHtmlToAnnotatedString("<b><font color=\"#E53935\">$cleanHeading</font></b>")
                }
                is VirtueBlock.Arabic -> {
                    val h = getCachedProcessedArabicHtml(block.html)
                    com.example.ui.components.parseHtmlToAnnotatedString(
                        html = h,
                        overrideStyle = overrideStyle,
                        overrideSize = overrideSize,
                        overrideColorId = overrideColorId
                    )
                }
                is VirtueBlock.Transliteration -> {
                    com.example.ui.components.parseHtmlToAnnotatedString(stripTags(block.html).trim())
                }
                is VirtueBlock.Translation -> {
                    com.example.ui.components.parseHtmlToAnnotatedString("<b>${stripTags(block.html).trim()}</b>")
                }
                is VirtueBlock.Paragraph -> {
                    val finalHtml = getCachedProcessedParagraphHtml(block.html)
                    com.example.ui.components.parseHtmlToAnnotatedString(
                        html = finalHtml,
                        overrideStyle = overrideStyle,
                        overrideSize = overrideSize,
                        overrideColorId = overrideColorId
                    )
                }
                is VirtueBlock.Bibliography -> {
                    val finalHtml = getCachedProcessedParagraphHtml(block.html)
                    com.example.ui.components.parseHtmlToAnnotatedString(
                        html = finalHtml,
                        overrideStyle = overrideStyle,
                        overrideSize = overrideSize,
                        overrideColorId = overrideColorId
                    )
                }
                else -> {}
            }
            kotlinx.coroutines.yield()
        }
    }
}

fun extractFontSize(html: String): Float? {
    val match = fontSizeAttrRegex.find(html)
    return match?.groupValues?.get(1)?.toFloatOrNull()
}

sealed class VirtueBlock {
    data class Paragraph(val html: String, val customFontSize: Float? = null) : VirtueBlock()
    data class Heading(val html: String) : VirtueBlock()
    data class Arabic(val html: String, val customFontSize: Float? = null) : VirtueBlock()
    data class Transliteration(val html: String) : VirtueBlock()
    data class Translation(val html: String) : VirtueBlock()
    data class Bibliography(val html: String) : VirtueBlock()
    object Divider : VirtueBlock()
}

private fun anyNumberedItem(lower: String): Boolean {
    for (i in 1..20) {
        if (lower.contains("$i)") || lower.contains("$i.")) return true
    }
    return false
}

fun isBibliographyBlock(blockText: String): Boolean {
    val trimmed = blockText.trim()
    val lower = trimmed.lowercase()
    val stripped = trimmed.replace(pStartRegex, "").trim().lowercase()

    val isPureBibStart = stripped.startsWith("<small") ||
        stripped.startsWith("<em><small") ||
        stripped.startsWith("<i><small") ||
        stripped.startsWith("<!-- dipnot") ||
        stripped.startsWith("<!-- kaynak") ||
        stripped.startsWith("kaynakça") ||
        stripped.startsWith("kaynaklar:") ||
        stripped.startsWith("kaynak:")

    val isBibStyle = isPureBibStart ||
        (lower.contains("<small") && (lower.contains("#666666") || lower.contains("#64748b") || lower.contains("kaynak") || lower.contains("sühreverdî") || lower.contains("nüsha") || lower.contains("tûnusî") || lower.contains("verak") || lower.contains("sh:") || lower.contains("sh :"))) ||
        lower.contains("<!-- dipnot") ||
        lower.contains("<!-- kaynak") ||
        lower.contains("kaynakça") ||
        lower.contains("kaynak referansları") ||
        lower.contains("kaynaklar:")
    val isItem = lower.contains("<strong") && anyNumberedItem(lower)
    return (isPureBibStart || isBibStyle) && !isItem
}

fun isBlockTextEmpty(html: String): Boolean {
    val noComments = html.replace(commentRegex, "")
    val noTags = noComments.replace(htmlRegex, "").trim()
    val clean = noTags.replace("&nbsp;", "").trim()
    return clean.isEmpty()
}

fun cleanAyetHeaders(html: String): String {
    var result = html.replace(brokenAyetRangeRegex) { "<b>${it.groupValues[1]}${it.groupValues[2]}</b>" }
    result = result.replace(brokenAyetSingleRegex) { "<b>${it.groupValues[1]} ${it.groupValues[2]}</b>" }
    result = result.replace(ayetHeaderRegex) { match ->
        val prefix = match.groupValues[1]
        val text = match.groupValues[2].trim()
        "$prefix<b>$text</b> "
    }
    return result
}

fun formatParagraphHtmlWithBibliography(html: String, highlightColorHex: String = "#E53935"): String {
    val match = bibliographyRegex.find(html)
    var workingHtml = html
    var cleanBibliography: String? = null
    if (match != null) {
        val bibliographyWithTags = match.value
        val mainText = html.substring(0, match.range.first).trim()
        val endsWithP = html.endsWith("</p>", ignoreCase = true)
        cleanBibliography = bibliographyWithTags
            .replace(pEndRegex, "")
            .replace(emTagRegex, "")
            .trim()
        workingHtml = if (endsWithP) "$mainText</p>" else mainText
    }

    var result = cleanAyetHeaders(workingHtml)

    result = result
        .replace(strongRedRegex) { m ->
            val inner = m.groupValues[1]
            val itemMatch = listItemSplitRegex.find(inner)
            if (itemMatch != null && itemMatch.groupValues[2].isNotBlank()) {
                val num = itemMatch.groupValues[1]
                val rest = itemMatch.groupValues[2].trim()
                "<b><font color=\"$highlightColorHex\">$num</font></b> $rest"
            } else {
                "<b><font color=\"$highlightColorHex\">$inner</font></b>"
            }
        }
        .replace(bRedRegex) { m ->
            val inner = m.groupValues[1]
            val itemMatch = listItemSplitRegex.find(inner)
            if (itemMatch != null && itemMatch.groupValues[2].isNotBlank()) {
                val num = itemMatch.groupValues[1]
                val rest = itemMatch.groupValues[2].trim()
                "<b><font color=\"$highlightColorHex\">$num</font></b> $rest"
            } else {
                "<b><font color=\"$highlightColorHex\">$inner</font></b>"
            }
        }
        .replace(spanRedRegex) {
            "<font color=\"$highlightColorHex\">${it.groupValues[1]}</font>"
        }

    result = result
        .replace(strongBulletRegex) {
            val prefix = it.groupValues[1]
            val num = it.groupValues[3]
            "$prefix<b><font color=\"$highlightColorHex\">$num</font></b> "
        }
    result = result
        .replace(plainBulletRegex) {
            "${it.groupValues[1]}<b><font color=\"$highlightColorHex\">${it.groupValues[2]}</font></b> "
        }

    if (cleanBibliography != null) {
        val endsWithP = result.endsWith("</p>", ignoreCase = true)
        val cleanMainText = if (endsWithP) result.substring(0, result.length - 4).trim() else result.trim()
        val cleanMainTextNoItalics = cleanMainText.replace(emTagRegex, "")
        result = if (endsWithP) {
            "$cleanMainTextNoItalics<br/><br/><font color=\"#111111\">$cleanBibliography</font></p>"
        } else {
            "$cleanMainTextNoItalics<br/><br/><font color=\"#111111\">$cleanBibliography</font>"
        }
    } else {
        result = result.replace(emTagRegex, "")
    }

    return result
}

fun extractCleanHeadingText(html: String): String {
    return html
        .replace(commentRegex, "")
        .replace(htmlRegex, "")
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")
        .replace(whitespaceRegex, " ")
        .trim()
}

fun isPredominantlyArabic(html: String): Boolean {
    return com.example.ui.components.ArabicSeparatorManager.isPredominantlyArabic(html)
}

fun isHeadingBlock(html: String): Boolean {
    val lower = html.lowercase().trim()
    if (lower.contains("<!-- dipnot") ||
        lower.contains("<!-- kaynak") ||
        lower.contains("kaynakça") ||
        lower.contains("<small") ||
        isBibliographyBlock(html)) {
        return false
    }

    val clean = extractCleanHeadingText(html)
    if (clean.isEmpty()) return false
    val trimmedHtml = html.trim()
    if (trimmedHtml.startsWith("<li", ignoreCase = true)) return false
    if (trimmedHtml.startsWith("<blockquote", ignoreCase = true)) return false

    if (trimmedHtml.startsWith("<h1", ignoreCase = true) ||
        trimmedHtml.startsWith("<h2", ignoreCase = true) ||
        trimmedHtml.startsWith("<h3", ignoreCase = true) ||
        trimmedHtml.startsWith("<h4", ignoreCase = true) ||
        trimmedHtml.startsWith("<h5", ignoreCase = true) ||
        trimmedHtml.startsWith("<h6", ignoreCase = true)
    ) {
        return clean.length <= 130
    }

    if (clean.length > 110) return false
    if (ordinalStartRegex.containsMatchIn(clean)) return false

    val upper = clean.uppercase(java.util.Locale("tr"))

    if (upper.contains("ERBA‘ÎN-İ İDRÎSİYYE") ||
        upper.contains("ERBA'ÎN-İ İDRÎSİYYE") ||
        upper.contains("ERBAİN-İ İDRİSİYYE") ||
        upper.contains("ERBA'IN-I IDRISIYYE") ||
        upper.contains("ERBAIN-I IDRISIYYE") ||
        upper.contains("HAVÂSSI") ||
        upper.contains("HAVASSI") ||
        upper.contains("HAVÂS VE HİKMET") ||
        upper.contains("HAVAS VE HIKMET") ||
        upper.contains("HAVÂS VE FAZİLET") ||
        upper.contains("HAVAS VE FAZILET") ||
        upper.contains("BAZI HAVÂS") ||
        upper.contains("BÂZI HAVÂS") ||
        upper.contains("MÜCERREBAT") ||
        upper.contains("BESMELE-İ ŞERÎF") ||
        upper.contains("BESMELE-İ ŞERİF")
    ) {
        return true
    }

    if (upper.contains("CÜBBELİ AHMET HOCA") ||
        upper.contains("CUBBELI AHMET HOCA") ||
        upper.contains("BEYT-İ ŞERÎF") ||
        upper.contains("BEYT-İ ŞERİF") ||
        upper.contains("BEYT-I SERIF") ||
        upper.contains("ARAPÇA BEYİTLER") ||
        upper.contains("ARAPCA BEYITLER")
    ) {
        return true
    }
    if (upper.contains("BEYİTLER") || upper.contains("BEYITLER")) {
        if (trimmedHtml.contains("<b>") || trimmedHtml.contains("<strong>") || trimmedHtml.contains("align=\"center\"") || trimmedHtml.contains("align='center'")) {
            return true
        }
    }

    if (clean.length <= 45 && !clean.endsWith(".")) {
        val exactSectionHeadings = setOf(
            "OKUNUŞU", "OKUNUSU", "OKUNUŞU (TRANSLİTERASYON)",
            "TÜRKÇE ANLAMI", "TURKCE ANLAMI", "ANLAMI", "MEÂLİ", "MEALI",
            "ARAPÇA METİN", "ARAPCA METIN", "ARAPÇA",
            "FAZİLETİ VE SIRLARI", "FAZÎLETİ VE SIRLARI", "FAZİLETİ VE OKUMA USÛLÜ"
        )
        if (exactSectionHeadings.contains(upper)) {
            return true
        }
    }

    if ((upper.contains("İSM-İ ŞERÎF") || upper.contains("ISM-İ ŞERÎF") || upper.contains("İSM-İ ŞERİF") || upper.contains("İSMİ ŞERİF")) &&
        clean.length <= 60 &&
        !upper.contains("BU İSM-İ ŞERÎFİ") &&
        !upper.contains("KİMSE") &&
        !upper.contains("KİŞİ") &&
        !upper.contains("OKUYAN")
    ) {
        return true
    }

    return false
}

fun parseVirtuesAndSecrets(html: String): List<VirtueBlock> {
    if (html.isEmpty()) return emptyList()
    virtuesParseCache.get(html)?.let { return it }
    val parsed = parseVirtuesAndSecretsInternal(html)
    virtuesParseCache.put(html, parsed)
    return parsed
}

private fun detectSectionKindFromHeading(headingHtml: String): String? {
    val upper = extractCleanHeadingText(headingHtml).uppercase(java.util.Locale("tr"))
    return when {
        upper.contains("OKUNUŞ") || upper.contains("OKUNUS") ||
            upper.contains("TRANSLİTERASYON") || upper.contains("TRANSLITERASYON") ||
            upper.contains("TELÂFFUZ") || upper.contains("TELAFFUZ") -> "TRANSLIT"
        upper.contains("ANLAM") || upper.contains("MEÂL") ||
            upper.contains("MEAL") || upper.contains("TERCÜME") ||
            upper.contains("TERCUME") -> "TRANSLATION"
        upper.contains("ARAPÇA") || upper.contains("ARAPCA") -> "ARABIC"
        else -> null
    }
}

private fun splitArabicBlockIntoSegments(rawBlockHtml: String, customFontSize: Float?): List<VirtueBlock> {
    val inner = rawBlockHtml
        .replace(divStartAnchorRegex, "")
        .replace(divEndAnchorRegex, "")
        .replace(pOpenAnchorRegex, "")
        .replace(pEndAnchorIgnoreCaseRegex, "")
        .trim()

    val rawParagraphs = inner.split(doubleBreakSplitRegex)
        .map { it.trim() }
        .filter { it.isNotEmpty() && !isBlockTextEmpty(it) }

    val expandedSegments = mutableListOf<String>()
    val sourceChunks = if (rawParagraphs.isNotEmpty()) rawParagraphs else listOf(inner)
    for (chunk in sourceChunks) {
        val splitParts = splitArabicSegmentByBesmele(chunk)
        val partsToAppend = if (splitParts.isNotEmpty()) {
            splitParts
        } else if (!isBlockTextEmpty(chunk)) {
            listOf(chunk)
        } else {
            emptyList()
        }
        for (part in partsToAppend) {
            if (expandedSegments.isNotEmpty() &&
                isStandaloneBesmeleText(expandedSegments.last()) &&
                isStandaloneBesmeleText(part)
            ) {
                continue
            }
            expandedSegments.add(part)
        }
    }

    if (expandedSegments.size > 1) {
        return expandedSegments.map { seg ->
            if (isPredominantlyArabic(seg)) {
                VirtueBlock.Arabic(seg, customFontSize = customFontSize)
            } else {
                VirtueBlock.Paragraph(seg)
            }
        }
    }

    val single = expandedSegments.firstOrNull() ?: inner
    if (!isPredominantlyArabic(single)) {
        return listOf(VirtueBlock.Paragraph(single))
    }

    return listOf(VirtueBlock.Arabic(if (expandedSegments.size == 1 && single != inner) single else rawBlockHtml, customFontSize = customFontSize))
}

private fun parseVirtuesAndSecretsInternal(html: String): List<VirtueBlock> {
    val blocks = mutableListOf<VirtueBlock>()
    val matches = virtuesBlockPattern.findAll(html).toList()
    var currentSectionKind: String? = null

    fun classifyPlainChunk(chunk: String) {
        when {
            isHeadingBlock(chunk) -> {
                blocks.add(VirtueBlock.Heading(chunk))
                currentSectionKind = detectSectionKindFromHeading(chunk)
            }
            isBibliographyBlock(chunk) -> {
                blocks.add(VirtueBlock.Bibliography(chunk))
            }
            isPredominantlyArabic(chunk) -> {
                blocks.addAll(splitArabicBlockIntoSegments(chunk, extractFontSize(chunk)))
            }
            currentSectionKind == "TRANSLIT" -> {
                blocks.add(VirtueBlock.Transliteration(chunk))
            }
            else -> {
                blocks.add(VirtueBlock.Paragraph(chunk))
            }
        }
    }

    if (matches.isEmpty()) {
        val chunks = html.split(doubleBreakSplitRegex)
            .map { it.trim() }
            .filter { it.isNotEmpty() && !isBlockTextEmpty(it) }
        if (chunks.isEmpty() && !isBlockTextEmpty(html)) {
            classifyPlainChunk(html)
        } else {
            chunks.forEach { classifyPlainChunk(it) }
        }
        return blocks
    }

    var lastIndex = 0
    for (match in matches) {
        val matchStart = match.range.first
        val matchEnd = match.range.last + 1

        val textBefore = html.substring(lastIndex, matchStart).trim()
        if (textBefore.isNotEmpty() && textBefore != "<div>" && textBefore != "</div>" && textBefore != "<ul>" && textBefore != "</ul>") {
            val cleanedText = textBefore
                .removePrefix("<div style=\"background-color: #ffffff; color: #000000; padding: 25px; font-family: 'Times New Roman', Times, serif; line-height: 1.6;\">")
                .removeSuffix("</div>")
                .trim()
            if (cleanedText.isNotEmpty() && !isBlockTextEmpty(cleanedText)) {
                val plainChunks = cleanedText.split(doubleBreakSplitRegex)
                    .map { it.trim() }
                    .filter { it.isNotEmpty() && !isBlockTextEmpty(it) }
                if (plainChunks.isEmpty()) classifyPlainChunk(cleanedText)
                else plainChunks.forEach { classifyPlainChunk(it) }
            }
        }

        val blockText = match.value

        when {
            blockText.contains("<hr", ignoreCase = true) -> {
                // Ignore hr dividers to maintain clean spacing
            }
            isHeadingBlock(blockText) -> {
                if (!isBlockTextEmpty(blockText)) {
                    blocks.add(VirtueBlock.Heading(blockText))
                    currentSectionKind = detectSectionKindFromHeading(blockText)
                }
            }
            isPredominantlyArabic(blockText) -> {
                val fontSize = extractFontSize(blockText)
                blocks.addAll(splitArabicBlockIntoSegments(blockText, fontSize))
            }
            isBibliographyBlock(blockText) -> {
                if (!isBlockTextEmpty(blockText)) {
                    blocks.add(VirtueBlock.Bibliography(blockText))
                }
            }
            blockText.contains("<small", ignoreCase = true) -> {
                val smallIndex = blockText.indexOf("<small", ignoreCase = true)
                val partBefore = blockText.substring(0, smallIndex)
                    .replace(trailingBreaksRegex, "")
                    .trim()
                val partAfter = blockText.substring(smallIndex)

                val cleanBefore = if (partBefore.startsWith("<p", ignoreCase = true) && !partBefore.endsWith("</p>", ignoreCase = true)) "$partBefore</p>" else partBefore
                val cleanAfter = if (!partAfter.startsWith("<p", ignoreCase = true)) "<p>$partAfter" else partAfter

                if (!isBlockTextEmpty(cleanBefore)) {
                    if (currentSectionKind == "TRANSLIT") {
                        blocks.add(VirtueBlock.Transliteration(cleanBefore))
                    } else {
                        blocks.add(VirtueBlock.Paragraph(cleanBefore))
                    }
                }
                if (!isBlockTextEmpty(cleanAfter)) {
                    blocks.add(VirtueBlock.Bibliography(cleanAfter))
                }
            }
            blockText.contains("class=\"transliteration\"", ignoreCase = true) ||
                blockText.contains("class='transliteration'", ignoreCase = true) ||
                currentSectionKind == "TRANSLIT" -> {
                if (!isBlockTextEmpty(blockText)) {
                    blocks.add(VirtueBlock.Transliteration(blockText))
                }
            }
            blockText.contains("Tenzih sana") || (blockText.contains("italic", ignoreCase = true) && (blockText.contains("text-align: center", ignoreCase = true) || blockText.contains("font-size: 14px", ignoreCase = true) || blockText.trim().startsWith("<p style=\"font-style: italic", ignoreCase = true))) -> {
                if (!isBlockTextEmpty(blockText)) {
                    blocks.add(VirtueBlock.Translation(blockText))
                }
            }
            else -> {
                if (!isBlockTextEmpty(blockText)) {
                    blocks.add(VirtueBlock.Paragraph(blockText))
                }
            }
        }

        lastIndex = matchEnd
    }

    if (lastIndex < html.length) {
        val textAfter = html.substring(lastIndex).trim()
        if (textAfter.isNotEmpty() && textAfter != "</div>" && textAfter != "</ul>") {
            val cleanedTextAfter = textAfter.removeSuffix("</div>").removeSuffix("</ul>").trim()
            if (cleanedTextAfter.isNotEmpty() && !isBlockTextEmpty(cleanedTextAfter)) {
                val plainChunks = cleanedTextAfter.split(doubleBreakSplitRegex)
                    .map { it.trim() }
                    .filter { it.isNotEmpty() && !isBlockTextEmpty(it) }
                if (plainChunks.isEmpty()) classifyPlainChunk(cleanedTextAfter)
                else plainChunks.forEach { classifyPlainChunk(it) }
            }
        }
    }

    return blocks
}

fun stripOuterParagraphTags(html: String): String {
    return html
        .replace(pStartRegex, "")
        .replace(pEndAnchorRegex, "")
        .trim()
}

fun stripTags(html: String): String {
    return html
        .replace(divStartRegex, "")
        .replace("</div>", "")
        .replace(anyPStartRegex, "")
        .replace("</p>", "")
        .trim()
}

fun isListItemText(html: String): Boolean {
    val trimmed = html.trim()
    if (trimmed.startsWith("<li", ignoreCase = true)) return true
    val plain = stripTags(trimmed).trim()
    if (plain.isEmpty()) return false
    return listBulletRegex.containsMatchIn(plain)
}
