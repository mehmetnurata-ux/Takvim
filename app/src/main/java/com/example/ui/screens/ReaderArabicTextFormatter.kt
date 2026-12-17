package com.example.ui.screens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val arabicCommentRegex = Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL)
private val arabicTokenRegex = Regex("[\\u0620-\\u065F\\u066E-\\u06D3\\u06D5-\\u06DC\\u06DF-\\u06E8\\u06EA-\\u06FF\\u0750-\\u077F\\u08A0-\\u08FF]+")
private val harakatRegex = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]")
private val alifRegex = Regex("[إأٱآ]")
private val ayetParenOpenRegex = Regex("﴿\\s*")
private val ayetParenCloseRegex = Regex("\\s*﴾")
private val besmeleSingleBrRegex = Regex("((?:بِسْمِ\\s*(?:اللّٰهِ|اللَّهِ|اللهِ)\\s*(?:الرَّحْمٰنِ|الرَّحْمَنِ)\\s*(?:الرَّحِيمِ|الرَّحِيْمِ|الرَّح۪يمِ)))\\s*(?:<br\\s*/?>\\s*)+(?=\\S)", RegexOption.IGNORE_CASE)
private val besmeleSingleNlRegex = Regex("((?:بِسْمِ\\s*(?:اللّٰهِ|اللَّهِ|اللهِ)\\s*(?:الرَّحْمٰنِ|الرَّحْمَنِ)\\s*(?:الرَّحِيمِ|الرَّحِيْمِ|الرَّح۪يمِ)))\\s*\\n+(?=\\S)", RegexOption.IGNORE_CASE)
private val arabicCommaGeneralRegex = Regex("\\s*[،,]\\s*")
private val arabicParenNumberRegex = Regex("\\s*[\\(\\[]\\s*([0-9\\u0660-\\u0669]+)\\s*[\\)\\]]\\s*")
private val arabicCommaOnlyRegex = Regex("\\s*،\\s*")
private val commaInsideArabicRegex = Regex("(?<=[\\u0600-\\u06FF])\\s*,\\s*(?=[\\u0600-\\u06FF])")
private val parenNumAfterArabicRegex = Regex("(?<=[\\u0600-\\u06FF])\\s*[\\(\\[]\\s*([0-9\\u0660-\\u0669]+)\\s*[\\)\\]]\\s*")
private val parenArabicDigitsRegex = Regex("\\s*[\\(\\[]\\s*([\\u0660-\\u0669]+)\\s*[\\)\\]]\\s*")
private val enrichStyleColorRegex = Regex("color:\\s*(?:#dc2626|#ef4444|red)", RegexOption.IGNORE_CASE)
private val enrichFontColorRegex = Regex("color=[\"'](?:#dc2626|#ef4444|red)[\"']", RegexOption.IGNORE_CASE)
private val extractHexColorRegex = Regex("""color:\s*(#[0-9a-fA-F]{3,8})""", RegexOption.IGNORE_CASE)
private val extractFontColorRegex = Regex("""color=["'](#[0-9a-fA-F]{3,8})["']""", RegexOption.IGNORE_CASE)
private val separatorBlockReaderRegex = Regex("[﴿❨][\\s\\u0660-\\u06690-9]+[﴾❩]|\\([\\s\\u0660-\\u0669]+\\)|[❁❀✿۞۝﴿﴾]")
private val standaloneBesmeleRegex = Regex(
    "^[«﴿\\s]*(?:بِسْمِ|بسم)\\s*(?:اللّٰهِ|اللَّهِ|اللهِ|الله)\\s*(?:الرَّحْمٰنِ|الرَّحْمَنِ|الرحمن)\\s*(?:الرَّحِيمِ|الرَّحِيْمِ|الرَّح۪يمِ|الرحيم)[»﴾\\.\\s،,!]*$"
)
private val leadingBesmeleLineRegex = Regex(
    "^([«﴿\\s]*(?:بِسْمِ|بسم)\\s*(?:اللّٰهِ|اللَّهِ|اللهِ|الله)\\s*(?:الرَّحْمٰنِ|الرَّحْمَنِ|الرحمن)\\s*(?:الرَّحِيمِ|الرَّحِيْمِ|الرَّح۪يمِ|الرحيم)[»﴾\\.]*)\\s+(.+)$",
    setOf(RegexOption.DOT_MATCHES_ALL)
)
private val singleBrTagRegex = Regex("<br\\s*/?>", RegexOption.IGNORE_CASE)

private val processedArabicHtmlCache = android.util.LruCache<String, String>(400)
private val formattedArabicAnnotatedCache = android.util.LruCache<String, androidx.compose.ui.text.AnnotatedString>(64)

internal fun getCachedProcessedArabicHtml(rawHtml: String): String {
    if (rawHtml.isEmpty()) return rawHtml
    processedArabicHtmlCache.get(rawHtml)?.let { return it }
    val cleanArabic = stripTags(rawHtml).trim()
    val highlighted = formatArabicAllahHighlight(cleanArabic)
    processedArabicHtmlCache.put(rawHtml, highlighted)
    return highlighted
}

internal fun isStandaloneBesmeleText(raw: String): Boolean {
    val plain = stripTags(raw)
        .replace(arabicCommentRegex, "")
        .replace("&nbsp;", " ")
        .trim()
    if (plain.isEmpty() || plain.length > 90) return false
    return standaloneBesmeleRegex.matches(plain) ||
        com.example.ui.components.ArabicSeparatorManager.isPureBesmele(plain)
}

private val headingFontTagRegex = Regex("</?font[^>]*>", RegexOption.IGNORE_CASE)

internal fun stripArabicHeadingColorTags(raw: String): String {
    return stripTags(raw).replace(headingFontTagRegex, "").trim()
}

internal fun splitArabicSegmentByBesmele(rawSegment: String): List<String> {
    if (rawSegment.isBlank()) return emptyList()
    val lines = rawSegment
        .replace("\r\n", "\n")
        .replace(singleBrTagRegex, "\n")
        .split('\n')
        .map { it.trim() }
        .filter { it.isNotEmpty() }

    if (lines.isEmpty()) return emptyList()

    val result = mutableListOf<String>()
    val buffer = mutableListOf<String>()

    fun flushBuffer() {
        if (buffer.isNotEmpty()) {
            result.add(buffer.joinToString("<br/>"))
            buffer.clear()
        }
    }

    fun appendBesmeleSafely(besmeleLine: String) {
        flushBuffer()
        if (result.isEmpty() || !isStandaloneBesmeleText(result.last())) {
            result.add(besmeleLine)
        }
    }

    for (line in lines) {
        val plain = stripTags(line).trim()
        if (isStandaloneBesmeleText(plain)) {
            appendBesmeleSafely(line)
        } else if (com.example.ui.components.ArabicSeparatorManager.isArabicSectionHeading(plain)) {
            flushBuffer()
            result.add(line)
        } else {
            var remaining = plain
            var splitAnyLeading = false
            while (true) {
                val inlineMatch = leadingBesmeleLineRegex.matchEntire(remaining)
                if (inlineMatch != null && !inlineMatch.groupValues[2].trimStart().startsWith("۞") && inlineMatch.groupValues[2].length >= 4) {
                    appendBesmeleSafely(inlineMatch.groupValues[1].trim())
                    remaining = inlineMatch.groupValues[2].trim()
                    splitAnyLeading = true
                    if (isStandaloneBesmeleText(remaining)) {
                        appendBesmeleSafely(remaining)
                        remaining = ""
                        break
                    }
                } else {
                    break
                }
            }
            if (splitAnyLeading) {
                if (remaining.isNotEmpty()) {
                    buffer.add(remaining)
                }
            } else {
                buffer.add(line)
            }
        }
    }
    flushBuffer()
    return result
}

fun formatArabicCardText(text: String, colorHex: String = "#FFFFFF"): String {
    if (text.isEmpty()) return text

    val isArabic = isPredominantlyArabic(text)
    val sanitizedText = if (isArabic) {
        text.replace("\u200F", "").replace("«", "").replace("»", "").trim()
    } else {
        text.replace("\u200F", "").trim()
    }
    val normalizedText = if (sanitizedText.contains('﴿') && sanitizedText.contains('﴾')) {
        val firstOpen = sanitizedText.indexOf('﴿')
        val firstClose = sanitizedText.indexOf('﴾')
        val ordered = if (firstClose < firstOpen) {
            sanitizedText.replace('﴿', '\uE000').replace('﴾', '﴿').replace('\uE000', '﴾')
        } else {
            sanitizedText
        }
        ordered.replace(ayetParenOpenRegex, "\u200F﴿   ").replace(ayetParenCloseRegex, "   ﴾\u200F")
    } else {
        sanitizedText
    }
    return if (isArabic) {
        normalizedText.replace(arabicCommaGeneralRegex, " ، ")
            .replace(arabicParenNumberRegex, " ❨$1❩ ")
    } else {
        normalizedText.replace(arabicCommaOnlyRegex, " ، ")
            .replace(commaInsideArabicRegex, " ، ")
            .replace(parenNumAfterArabicRegex, " ❨$1❩ ")
            .replace(parenArabicDigitsRegex, " ❨$1❩ ")
    }
}

fun formatArabicToAnnotatedString(
    text: String,
    baseFontSize: androidx.compose.ui.unit.TextUnit,
    baseColor: Color = Color.White,
    themeColor: Color? = null,
    backgroundColor: Color? = null,
    allahColorHex: String? = null,
    overrideStyle: String? = null,
    overrideSize: String? = null,
    overrideColorId: String? = null
): androidx.compose.ui.text.AnnotatedString {
    if (text.isBlank()) return androidx.compose.ui.text.buildAnnotatedString { }

    val cacheKey = if (text.length <= 512) {
        buildString {
            append(text)
            append('|').append(baseFontSize.value)
            append('|').append(baseColor.value)
            append('|').append(themeColor?.value ?: 0UL)
            append('|').append(backgroundColor?.value ?: 0UL)
            append('|').append(allahColorHex ?: "")
            append('|').append(overrideStyle ?: "")
            append('|').append(overrideSize ?: "")
            append('|').append(overrideColorId ?: "")
            append('|').append(com.example.ui.components.ArabicSeparatorManager.separatorUpdateTrigger)
            append('|').append(com.example.ui.components.ArabicSeparatorManager.separatorStyle)
            append('|').append(com.example.ui.components.ArabicSeparatorManager.separatorSize)
            append('|').append(com.example.ui.components.ArabicSeparatorManager.separatorColorId)
        }
    } else null
    if (cacheKey != null) {
        formattedArabicAnnotatedCache.get(cacheKey)?.let { return it }
    }

    val effectiveAllahColorHex = allahColorHex ?: com.example.ui.components.ColorContrastHelper.getAdaptiveAllahColorHex(backgroundColor, baseColor)
    val normalized = com.example.ui.components.normalizeArabicTypography(text)
    val withSeparators = com.example.ui.components.ArabicSeparatorManager.formatSeparators(
        normalized,
        themeColor,
        overrideStyle = overrideStyle,
        overrideSize = overrideSize,
        overrideColorId = overrideColorId
    )
    val withAllah = formatArabicAllahHighlight(withSeparators, effectiveAllahColorHex)
    val htmlFormatted = withAllah
        .replace("<vasil>", "<sub style=\"font-size: 50%;\"><small>")
        .replace("</vasil>", "</small></sub>")

    val spanned = androidx.core.text.HtmlCompat.fromHtml(htmlFormatted, androidx.core.text.HtmlCompat.FROM_HTML_MODE_COMPACT)
    val plainString = spanned.toString()

    val activeColorId = if (overrideColorId != null && overrideColorId != "default_val") overrideColorId else com.example.ui.components.ArabicSeparatorManager.separatorColorId
    val sepColor = if (activeColorId == com.example.ui.components.ArabicSeparatorManager.COLOR_TEXT) {
        baseColor
    } else {
        val sepColorHex = com.example.ui.components.ArabicSeparatorManager.resolveColorHex(themeColor, overrideColorId = overrideColorId)
        val rawSepColor = try { Color(android.graphics.Color.parseColor(sepColorHex)) } catch (_: Exception) { Color(0xFFFBBF24) }
        com.example.ui.components.ColorContrastHelper.getAdaptiveSeparatorColor(rawSepColor, backgroundColor, baseColor)
    }
    val sepEmSize = com.example.ui.components.ArabicSeparatorManager.getSeparatorEmSize(overrideSize)

    val built = androidx.compose.ui.text.buildAnnotatedString {
        append(plainString)

        val spans = spanned.getSpans(0, spanned.length, Any::class.java)
        for (span in spans) {
            val start = spanned.getSpanStart(span)
            val end = spanned.getSpanEnd(span)
            if (start < 0 || end > plainString.length || start >= end) continue

            when (span) {
                is android.text.style.ForegroundColorSpan -> {
                    addStyle(
                        androidx.compose.ui.text.SpanStyle(
                            color = Color(span.foregroundColor)
                        ),
                        start,
                        end
                    )
                }
                is android.text.style.RelativeSizeSpan -> {
                    addStyle(androidx.compose.ui.text.SpanStyle(fontSize = (span.sizeChange * baseFontSize.value).sp), start, end)
                }
                is android.text.style.AbsoluteSizeSpan -> {
                    addStyle(androidx.compose.ui.text.SpanStyle(fontSize = span.size.sp), start, end)
                }
                is android.text.style.SubscriptSpan -> {
                    addStyle(
                        androidx.compose.ui.text.SpanStyle(
                            fontSize = (baseFontSize.value * 0.52f).sp,
                            baselineShift = androidx.compose.ui.text.style.BaselineShift(-0.10f)
                        ),
                        start,
                        end
                    )
                }
                is android.text.style.SuperscriptSpan -> {
                    addStyle(
                        androidx.compose.ui.text.SpanStyle(
                            fontSize = (baseFontSize.value * 0.55f).sp,
                            baselineShift = androidx.compose.ui.text.style.BaselineShift(0.25f)
                        ),
                        start,
                        end
                    )
                }
                is android.text.style.StyleSpan -> {
                    if (span.style == android.graphics.Typeface.BOLD) {
                        addStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold), start, end)
                    }
                    if (span.style == android.graphics.Typeface.ITALIC) {
                        addStyle(androidx.compose.ui.text.SpanStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic), start, end)
                    }
                }
            }
        }

        val honorificColor = try { Color(android.graphics.Color.parseColor(effectiveAllahColorHex)) } catch (_: Exception) { Color(0xFFFF3B30) }
        val honorificStyle = androidx.compose.ui.text.SpanStyle(
            color = honorificColor,
            fontSize = (baseFontSize.value * 0.68f).sp,
            baselineShift = androidx.compose.ui.text.style.BaselineShift(0.05f),
            fontFamily = androidx.compose.ui.text.font.FontFamily.Default
        )
        for (i in plainString.indices) {
            val ch = plainString[i]
            if (ch == 'ﷻ' || ch == 'ﷺ') {
                addStyle(honorificStyle, i, i + 1)
            }
        }

        separatorBlockReaderRegex.findAll(plainString).forEach { match ->
            val start = match.range.first
            val end = match.range.last + 1
            addStyle(
                androidx.compose.ui.text.SpanStyle(
                    color = sepColor,
                    fontSize = (baseFontSize.value * sepEmSize).sp
                ),
                start,
                end
            )
        }
    }
    if (cacheKey != null) {
        formattedArabicAnnotatedCache.put(cacheKey, built)
    }
    return built
}

fun formatArabicAllahHighlight(text: String, colorHex: String = "#FF3B30"): String {
    if (text.isEmpty()) return text

    val isArabic = isPredominantlyArabic(text)
    val sanitizedText = if (isArabic) {
        text.replace("\u200F", "").replace("«", "").replace("»", "").trim()
    } else {
        text.replace("\u200F", "").trim()
    }
    val normalizedText = if (sanitizedText.contains('﴿') && sanitizedText.contains('﴾')) {
        val firstOpen = sanitizedText.indexOf('﴿')
        val firstClose = sanitizedText.indexOf('﴾')
        val ordered = if (firstClose < firstOpen) {
            sanitizedText.replace('﴿', '\uE000').replace('﴾', '﴿').replace('\uE000', '﴾')
        } else {
            sanitizedText
        }
        ordered.replace(ayetParenOpenRegex, "\u200F﴿   ").replace(ayetParenCloseRegex, "   ﴾\u200F")
    } else {
        sanitizedText
    }

    val processed = if (isArabic) {
        normalizedText
            .replace(besmeleSingleBrRegex, "$1<br/>")
            .replace(besmeleSingleNlRegex, "$1\n")
            .replace(arabicCommaGeneralRegex, " ، ")
            .replace(arabicParenNumberRegex, " ❨$1❩ ")
    } else {
        normalizedText.replace(arabicCommaOnlyRegex, " ، ")
            .replace(commaInsideArabicRegex, " ، ")
            .replace(parenNumAfterArabicRegex, " ❨$1❩ ")
            .replace(parenArabicDigitsRegex, " ❨$1❩ ")
    }

    val targetPrefixes = listOf("", "و", "ف", "ب", "ت", "ك", "ل", "ا", "وا", "فا", "با", "وب", "فب", "وت", "فت", "اب", "افب")
    val targetBases = listOf("الله", "لله", "اللهم")

    val sb = StringBuilder()
    var idx = 0
    while (idx < processed.length) {
        val tagStart = processed.indexOf('<', idx)
        if (tagStart == -1) {
            val sub = processed.substring(idx)
            sb.append(replaceTokenWithAllahColor(sub, arabicTokenRegex, harakatRegex, alifRegex, targetPrefixes, targetBases, colorHex))
            break
        }
        if (tagStart > idx) {
            val sub = processed.substring(idx, tagStart)
            sb.append(replaceTokenWithAllahColor(sub, arabicTokenRegex, harakatRegex, alifRegex, targetPrefixes, targetBases, colorHex))
        }
        val tagEnd = processed.indexOf('>', tagStart)
        if (tagEnd == -1) {
            sb.append(processed.substring(tagStart))
            break
        }
        sb.append(processed.substring(tagStart, tagEnd + 1))
        idx = tagEnd + 1
    }
    return sb.toString()
}

private fun replaceTokenWithAllahColor(
    sub: String,
    arabicTokenRegex: Regex,
    harakatRegex: Regex,
    alifRegex: Regex,
    targetPrefixes: List<String>,
    targetBases: List<String>,
    colorHex: String
): String {
    return arabicTokenRegex.replace(sub) { matchResult ->
        val token = matchResult.value
        val clean = harakatRegex.replace(token, "")
        val cleanNorm = alifRegex.replace(clean, "ا")

        var isAllah = false
        for (p in targetPrefixes) {
            for (b in targetBases) {
                if (cleanNorm == p + b) {
                    isAllah = true
                    break
                }
            }
            if (isAllah) break
        }

        if (isAllah) {
            "<font color=\"$colorHex\"><b>$token</b></font>"
        } else {
            token
        }
    }
}

fun enrichHtmlWithColorTags(text: String, defaultColor: String = "#E53935"): String {
    if (text.isBlank()) return text
    return text
        .replace(enrichStyleColorRegex, "color: $defaultColor")
        .replace(enrichFontColorRegex, "color=\"$defaultColor\"")
}

fun extractHeadingColor(html: String): String {
    return extractHexColorRegex.find(html)?.groupValues?.get(1)
        ?: extractFontColorRegex.find(html)?.groupValues?.get(1)
        ?: "#E53935"
}
