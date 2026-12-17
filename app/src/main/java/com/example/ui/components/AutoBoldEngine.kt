package com.example.ui.components

import java.util.regex.Pattern

object AutoBoldEngine {

    // Pre-sorted by length descending to prioritize longer phrases and prevent sub-string overlapping.
    private val keywords = listOf(
        "Sallâllâhu Aleyhi ve Sellem",
        "Sallallahu Aleyhi ve Sellem",
        "Şihâbüddîn es-Sühreverdî",
        "Peygamber Efendimiz ﷺ",
        "Yûsuf en-Nebhânî (k.s.)",
        "Peygamber Efendimiz",
        "Allâme Yûsuf en-Nebhânî",
        "Radıyallâhu Anha",
        "Radıyallâhu Anh",
        "Radıyallahu anh",
        "Hz. Muhammed (s.a.v.)",
        "Hz. İbrâhîm (a.s.)",
        "Hz. Süleymân (a.s.)",
        "Hz. Ebû Bekir (r.a.)",
        "Hz. Fâtıma (r.anha)",
        "Hz. Âişe (r.anha)",
        "Hz. Yûsuf (a.s.)",
        "Hz. Şu‘ayb (a.s.)",
        "Hz. Osman (r.a.)",
        "Hz. Âdem (a.s.)",
        "Hz. İbrâhîm Sûresi",
        "Hz. İbrâhîm Suresi",
        "Hz. Mûsâ (a.s.)",
        "Hz. Îsâ (a.s.)",
        "Hz. Dâvûd (a.s.)",
        "Hz. Hızır (a.s.)",
        "Âl-i İmrân Sûresi",
        "Âl-i İmrân Suresi",
        "Mücâdele Sûresi",
        "Mücâdele Suresi",
        "Mecmû‘atü’l-Ahzâb",
        "Allâh-u Te‘âlâ",
        "Allâh-u Teâlâ",
        "Allah-u Te‘âlâ",
        "Allah-u Teâlâ",
        "Hz. Muhammed",
        "Rasûlüllâh ﷺ",
        "Resûlullah ﷺ",
        "Rasulullah ﷺ",
        "Resulullah ﷺ",
        "Hz. Ebu Bekir",
        "Hz. Ebû Bekir",
        "Aleyhisselâm",
        "İmâm-ı Gazâlî",
        "İmâm-ı Zerrûk",
        "Bakara Sûresi",
        "Bakara Suresi",
        "Enbiyâ Sûresi",
        "Enbiyâ Suresi",
        "Fussilet Sûresi",
        "Fussilet Suresi",
        "Zâriyât Sûresi",
        "Zâriyât Suresi",
        "İnfitâr Sûresi",
        "İnfitâr Suresi",
        "İnşirâh Sûresi",
        "İnşirâh Suresi",
        "Tekâsür Sûresi",
        "Tekâsür Suresi",
        "Sühreverdî",
        "Efendimiz ﷺ",
        "Rasûlüllâh",
        "Resûlullah",
        "Rasulullah",
        "Resulullah",
        "Hz. İbrâhîm",
        "Hz. İbrahim",
        "Hz. Süleymân",
        "Hz. Süleyman",
        "Hz. Fâtıma",
        "Hz. Fatma",
        "Hz. Âişe",
        "Hz. Aişe",
        "Hz. Yûsuf",
        "Hz. Yusuf",
        "Hz. Şu‘ayb",
        "Hz. Şuayb",
        "Hz. Osman",
        "Hz. Âdem",
        "Hz. Adem",
        "Hz. Mûsâ",
        "Hz. Musa",
        "Hz. Îsâ",
        "Hz. İsa",
        "Hz. Dâvûd",
        "Hz. Davud",
        "Hz. Hızır",
        "Hz. Ömer (r.a.)",
        "Hz. Ali (r.a.)",
        "Hz. Ömer",
        "Hz. Ali",
        "Haşr Sûresi",
        "Haşr Suresi",
        "Hûd Sûresi",
        "Hûd Suresi",
        "Tâhâ Sûresi",
        "Tâhâ Suresi",
        "En'âm Sûresi",
        "En'âm Suresi",
        "İsrâ Sûresi",
        "İsrâ Suresi",
        "Fâtır Sûresi",
        "Fâtır Suresi",
        "Hac Sûresi",
        "Hac Suresi",
        "Şûrâ Sûresi",
        "Şûrâ Suresi",
        "Rahmân Sûresi",
        "Rahmân Suresi",
        "Ahzâb Sûresi",
        "Ahzâb Suresi",
        "Yâsîn Sûresi",
        "Yâsîn Suresi",
        "Bürûc Sûresi",
        "Bürûc Suresi",
        "Lokmân Sûresi",
        "Lokmân Suresi",
        "Zümer Sûresi",
        "Zümer Suresi",
        "Kehf Sûresi",
        "Kehf Suresi",
        "Nûr Sûresi",
        "Nûr Suresi",
        "Cuma Sûresi",
        "Cuma Suresi",
        "Câsiye Sûresi",
        "Câsiye Suresi",
        "Kamer Sûresi",
        "Kamer Suresi",
        "İhlâs Sûresi",
        "İhlâs Suresi",
        "Yûnus Sûresi",
        "Yûnus Suresi",
        "Tevbe Sûresi",
        "Tevbe Suresi",
        "Yûsuf Sûresi",
        "Yûsuf Suresi",
        "Duhâ Sûresi",
        "Duhâ Suresi",
        "Hadîd Sûresi",
        "Hadîd Suresi",
        "Kasas Sûresi",
        "Kasas Suresi",
        "Meryem Sûresi",
        "Meryem Suresi",
        "Nahl Sûresi",
        "Nahl Suresi",
        "Nasr Sûresi",
        "Nasr Suresi",
        "Necm Sûresi",
        "Necm Suresi",
        "Rûm Sûresi",
        "Rûm Suresi",
        "Sad Sûresi",
        "Sad Suresi",
        "Secde Sûresi",
        "Secde Suresi",
        "Tin Suresi",
        "Tûr Sûresi",
        "Tûr Suresi",
        "Vâkıa Sûresi",
        "Vâkıa Suresi",
        "Zuhruf Sûresi",
        "Zuhruf Suresi",
        "Şuarâ Sûresi",
        "Şuarâ Suresi",
        "Cin Sûresi",
        "Cin Suresi",
        "Fîl Sûresi",
        "Fîl Suresi",
        "Tebbet Sûresi",
        "Tebbet Suresi",
        "Talak Suresi",
        "Furkân Sûresi",
        "Furkân Suresi",
        "Efendimiz",
        "Cebrâîl",
        "Cebrail",
        "Cibrîl",
        "Mîkâîl",
        "Mikail",
        "İsrâfîl",
        "Israfil",
        "Azrâîl",
        "Azrail",
        "Rabbimiz",
        "Yaratıcı",
        "Allâh",
        "Allah",
        "Hâlık",
        "Halık",
        "Mevlâ",
        "Mevla",
        "Mâlik",
        "Malik",
        "Rab"
    )

    data class HtmlToken(val isTag: Boolean, val content: String)
    data class MatchRange(val start: Int, val end: Int) {
        fun overlapsWith(other: MatchRange): Boolean {
            return maxOf(this.start, other.start) < minOf(this.end, other.end)
        }
    }

    private val delimiterPattern = Pattern.compile("(?s)(</p>|</div>|<br\\s*/?>)")
    private val stripHtmlRegex = Regex("<[^>]*>")
    private val pagePattern = Pattern.compile("\\b(sh|verak|no|page|sayfa|s)\\b[\\s\\.:]*\\d+", Pattern.CASE_INSENSITIVE)
    private val keywordPatterns: List<Pattern> = keywords.map { kw ->
        val kwPattern = "(?<![a-zA-ZçğıöşüÇĞİÖŞÜâîû])" + Pattern.quote(kw) + "(?![a-zA-ZçğıöşüÇĞİÖŞÜâîû])"
        Pattern.compile(kwPattern, Pattern.CASE_INSENSITIVE)
    }

    /**
     * Process the entire HTML string, splitting it by block-level elements or line breaks.
     * We scan the blocks from the END to the BEGINNING.
     * While in the bibliography area, any block that matches bibliography criteria is bypassed
     * (meaning no auto-bolding is applied to keep bibliography names completely normal/unbolded).
     */
    fun process(html: String): String {
        if (html.isEmpty()) return html

        // Split HTML string by block delimiters: </p>, </div>, <br>, or <br/>
        // Note: Do NOT split on raw newlines (\n) because raw newlines inside HTML paragraphs
        // are standard whitespace and splitting on them breaks sentences across paragraphs!
        val matcher = delimiterPattern.matcher(html)

        val parts = mutableListOf<String>()
        val delimiters = mutableListOf<String>()

        var lastIdx = 0
        while (matcher.find()) {
            parts.add(html.substring(lastIdx, matcher.start()))
            delimiters.add(matcher.group())
            lastIdx = matcher.end()
        }
        parts.add(html.substring(lastIdx))

        val processedParts = Array(parts.size) { "" }
        var inBibliographyArea = true

        for (i in parts.indices.reversed()) {
            val part = parts[i]
            val cleanPart = stripHtml(part).trim()

            if (cleanPart.isEmpty()) {
                processedParts[i] = part // Preserve spacing and tag-only segments without resetting bib area
                continue
            }

            if (inBibliographyArea && isBibliographyBlock(part, cleanPart)) {
                processedParts[i] = part // Skip formatting: keep bibliography completely unbolded!
            } else {
                inBibliographyArea = false
                processedParts[i] = processPartWithTags(part) // Apply auto-bolding to main content
            }
        }

        // Perfect reconstruction
        val sb = StringBuilder()
        for (i in processedParts.indices) {
            sb.append(processedParts[i])
            if (i < delimiters.size) {
                sb.append(delimiters[i])
            }
        }
        return sb.toString()
    }

    private fun stripHtml(text: String): String {
        return text.replace(stripHtmlRegex, "")
    }

    private fun isBibliographyBlock(rawPart: String, text: String): Boolean {
        val rawLower = rawPart.lowercase().trim()
        val textLower = text.lowercase().trim()
        if (textLower.isEmpty()) return false

        // 0. If the block contains <small> or <small style=..., it's a bibliography/reference block!
        if (rawLower.contains("<small") || rawLower.contains("</small>")) {
            return true
        }

        // 1. Explicit Source/Bibliography Headers
        if (textLower.startsWith("kaynak:") || textLower.startsWith("kaynakça:") || textLower.startsWith("hadis kaynağı:") || textLower.contains("kaynaknotu") || textLower.contains("kaynak:")) {
            return true
        }

        // 2. Check for page, folio, or number references (e.g., sh: 2-8, verak: 112, s. 396, sayfa 12, no: 1256)
        val hasPageRef = pagePattern.matcher(textLower).find()

        // 3. Famous bibliography books or library/manuscript keywords
        val hasBibKeywords = textLower.contains("yazma nüsha") ||
                textLower.contains("ayasofya") ||
                textLower.contains("beyazıd devlet") ||
                textLower.contains("bağışlar") ||
                textLower.contains("cevâhiru’l-hams") ||
                textLower.contains("cevahiru'l-hams") ||
                textLower.contains("ravzatü’s-sündüsiyye") ||
                textLower.contains("ravzatu's-sündüsiyye") ||
                textLower.contains("esmâi’l-erba‘în") ||
                textLower.contains("esmâi'l-erba") ||
                textLower.contains("esmâillâhi") ||
                textLower.contains("hilyetü’l-evliyâ") ||
                textLower.contains("hilyetu'l-evliya") ||
                textLower.contains("tahrîcü ihyâ") ||
                textLower.contains("tahricu ihya") ||
                textLower.contains("kavlü’l-bedî") ||
                textLower.contains("kavlu'l-bedi") ||
                textLower.contains("câmiu’s-sağîr") ||
                textLower.contains("camiu's-sağir") ||
                textLower.contains("dürrü’l-mensûr") ||
                textLower.contains("durru'l-mensur") ||
                textLower.contains("es-sünen") ||
                textLower.contains("es-sunen") ||
                textLower.contains("kurbetü ilellâh") ||
                textLower.contains("lâlegül dergisi") ||
                textLower.contains("lalegul dergisi") ||
                textLower.contains("sa‘âdetü’d-dâreyn") ||
                textLower.contains("saadetu'd-dareyn") ||
                textLower.contains("sh:") ||
                textLower.contains("sh.") ||
                textLower.contains("s.")

        // 4. Check if the block is enclosed in parentheses and contains author names or citation
        val isParenthesisBib = text.startsWith("(") && text.endsWith(")") && (
                textLower.contains("şihâbüddîn") ||
                textLower.contains("sühreverdî") ||
                textLower.contains("zerrûk") ||
                textLower.contains("tûnusî") ||
                textLower.contains("hatîrüddîn") ||
                textLower.contains("buhârî") ||
                textLower.contains("müslim") ||
                textLower.contains("tirmizî") ||
                textLower.contains("nesâî") ||
                textLower.contains("süyûtî") ||
                textLower.contains("gazâlî") ||
                textLower.contains("nebhânî") ||
                textLower.contains("nebhanî") ||
                textLower.contains("rakam:") ||
                textLower.contains("bab:") ||
                textLower.contains("sh:")
        )

        // 5. Standalone scholar references indicating bibliography
        val isAuthorRef = (textLower.contains("allâme") || textLower.contains("şihâbüddîn") || textLower.contains("imâm-ı") || textLower.contains("muhammed ibni")) &&
                (textLower.contains("sh:") || textLower.contains("sh.") || textLower.contains("verak:") || textLower.contains("no:") || textLower.contains("sayfa"))

        return hasPageRef || hasBibKeywords || isParenthesisBib || isAuthorRef
    }

    private fun processPartWithTags(part: String): String {
        val tokens = parseHtml(part)
        var inBold = 0
        val sb = StringBuilder()

        for (token in tokens) {
            if (token.isTag) {
                val tag = token.content.lowercase()
                if (tag.startsWith("<b") || tag.startsWith("<strong")) {
                    if (tag.startsWith("</") || tag.contains("/")) {
                        inBold = maxOf(0, inBold - 1)
                    } else {
                        inBold++
                    }
                } else if (tag.startsWith("</b") || tag.startsWith("</strong")) {
                    inBold = maxOf(0, inBold - 1)
                }
                sb.append(token.content)
            } else {
                if (inBold == 0) {
                    sb.append(autoBoldText(token.content))
                } else {
                    sb.append(token.content)
                }
            }
        }
        return sb.toString()
    }

    private fun parseHtml(html: String): List<HtmlToken> {
        val tokens = mutableListOf<HtmlToken>()
        var i = 0
        val len = html.length
        var currentText = StringBuilder()

        while (i < len) {
            if (html[i] == '<') {
                if (currentText.isNotEmpty()) {
                    tokens.add(HtmlToken(false, currentText.toString()))
                    currentText = StringBuilder()
                }
                val tagStart = i
                while (i < len && html[i] != '>') {
                    i++
                }
                if (i < len) {
                    tokens.add(HtmlToken(true, html.substring(tagStart, i + 1)))
                    i++
                } else {
                    tokens.add(HtmlToken(true, html.substring(tagStart)))
                }
            } else {
                currentText.append(html[i])
                i++
            }
        }
        if (currentText.isNotEmpty()) {
            tokens.add(HtmlToken(false, currentText.toString()))
        }
        return tokens
    }

    private fun autoBoldText(text: String): String {
        if (text.isEmpty()) return text

        val allMatches = mutableListOf<MatchRange>()

        // Scan text for all pre-compiled keywords with Turkish word boundary check
        for (pattern in keywordPatterns) {
            val matcher = pattern.matcher(text)
            while (matcher.find()) {
                allMatches.add(MatchRange(matcher.start(), matcher.end()))
            }
        }

        if (allMatches.isEmpty()) return text

        // Filter overlaps prioritizing longer matches
        val acceptedMatches = mutableListOf<MatchRange>()
        val sortedMatches = allMatches.sortedWith(
            compareByDescending<MatchRange> { it.end - it.start }.thenBy { it.start }
        )

        for (m in sortedMatches) {
            if (acceptedMatches.none { it.overlapsWith(m) }) {
                acceptedMatches.add(m)
            }
        }

        // Reconstruct string wrapped in <b>...</b>
        val sb = StringBuilder()
        var lastIdx = 0
        for (m in acceptedMatches.sortedBy { it.start }) {
            if (m.start >= lastIdx) {
                sb.append(text.substring(lastIdx, m.start))
                sb.append("<b>")
                sb.append(text.substring(m.start, m.end))
                sb.append("</b>")
                lastIdx = m.end
            }
        }
        if (lastIdx < text.length) {
            sb.append(text.substring(lastIdx))
        }
        return sb.toString()
    }
}
