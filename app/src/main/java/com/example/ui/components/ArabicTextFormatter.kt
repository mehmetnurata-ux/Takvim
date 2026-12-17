package com.example.ui.components

import android.graphics.Typeface
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.core.text.HtmlCompat
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.AbsoluteSizeSpan
import android.text.style.SuperscriptSpan
import android.text.style.SubscriptSpan
import android.text.style.StyleSpan
import com.example.ui.theme.LocalArabicFontFamily

private val REGEX_BR_TAG = Regex("<br\\s*/?>", RegexOption.IGNORE_CASE)
private val REGEX_P_OPEN_TAG = Regex("<p[^>]*?>", RegexOption.IGNORE_CASE)
private val REGEX_P_CLOSE_TAG = Regex("</p>", RegexOption.IGNORE_CASE)
private val REGEX_HTML_TAG = Regex("<[^>]*>")
private val REGEX_COMMA_SPACE = Regex("\\s*[،,]\\s*")
private val REGEX_PAREN_NUM = Regex("\\s*[\\(\\[]\\s*([0-9\\u0660-\\u0669]+)\\s*[\\)\\]]\\s*")
private val REGEX_BESMELE_GAP = Regex("((?:بِسْمِ\\s*(?:اللّٰهِ|اللَّهِ|اللهِ)\\s*(?:الرَّحْمٰنِ|الرَّحْمَنِ)\\s*(?:الرَّحِيمِ|الرَّحِيْمِ|الرَّح۪يمِ)))(?:\\s*\\n+|\\s{2,})(?=\\S)", RegexOption.IGNORE_CASE)
private val REGEX_MULTI_NEWLINE = Regex("\\n{3,}")

private val REGEX_LAFZATULLAH = Regex("([ٱالِلبفو]\\s*)?للَّ(ه[َُِ]?|هُمَّ)")
private val REGEX_HADHA = Regex("هَـٰذَا|هَٰذَا|هَذَا")
private val REGEX_HADHIHI = Regex("هَـٰذِهِ|هَٰذِهِ|هَذِهِ")
private val REGEX_DHALIKA = Regex("ذَٰلِكَ|ذَـٰلِكَ|ذَلِكَ")
private val REGEX_RAHMAN_1 = Regex("الرَّحْمَـٰن|الرَّحْمَٰن|الرَّحْمَن")
private val REGEX_RAHMAN_2 = Regex("رَّحْمَـٰن|رَّحْمَٰن|رَّحْمَن")
private val REGEX_ILAH = Regex("إِلَـٰه|إِلَٰه|إِلَه")
private val REGEX_ILAHI = Regex("إِلَـٰهِي|إِلَٰهِي|إِلَهِي")
private val REGEX_ILAHANA = Regex("إِلَـٰهَنَا|إِلَٰهَنَا|إِلَهَنَا")
private val REGEX_ULAIKA = Regex("أُولَـٰئِكَ|أُولَٰئِكَ|أُولَئِكَ")
private val REGEX_SUBHANA = Regex("سُبْحَـٰنَ|سُبْحَانَ")
private val REGEX_SAMAWAT = Regex("السَّمَـٰوَٰتِ|السَّمَاوَاتِ")
private val REGEX_KITAB = Regex("كِتَـٰبٌ|كِتَابٌ")
private val REGEX_AL_KITAB = Regex("ٱلْكِتَـٰبِ|الْكِتَابِ")
private val REGEX_LAKIN = Regex("لَـٰكِنْ|لَٰكِنْ|لَكِنْ")
private val REGEX_ALI = Regex("(?<=[\\sوَ]|^)آلِ")

private val REGEX_MAQSURA_SHADDA = Regex("([\\u0621-\\u0648\\u064A\\u0671-\\u06D3])(?:\\u064e\\u0651|\\u0651\\u064e|\\u0651)\\u0649[\\u0670]?(?=[\\s\\.,،\\(\\)\\[\\]❨❩:;»«\\n\\r<>]|$)")
private val REGEX_MAQSURA_FETHA = Regex("([\\u0621-\\u0648\\u064A\\u0671-\\u06D3])\\u064e\\u0649[\\u0670]?(?=[\\s\\.,،\\(\\)\\[\\]❨❩:;»«\\n\\r<>]|$)")
private val REGEX_MAQSURA_DAGGER = Regex("([\\u0621-\\u0648\\u064A\\u0671-\\u06D3])\\u0649\\u0670(?=[\\s\\.,،\\(\\)\\[\\]❨❩:;»«\\n\\r<>]|$)")
private val REGEX_FETHA_BEFORE_MAQSURA = Regex("([\\u0600-\\u06FF])\\u064e(?=\\u0649\\u0670|\\u0649\\u0651\\u0670)")
private val REGEX_VASIL_1 = Regex("\\u064D\\s*([\\u06E8]|نِ|<sub>نِ</sub>|<small>نِ</small>)")
private val REGEX_VASIL_2 = Regex("([\\u064B\\u064C])\\s*([\\u06E8]|نِ)")
private val REGEX_VASIL_3 = Regex("\\u064D\\s+([\\u0627\\u0671]ل)")
private val REGEX_VASIL_4 = Regex("([\\u064B\\u064C])\\s+([\\u0627\\u0671]ل)")

/**
 * Normalizes Arabic text to handle font-specific quirks in Ottoman/Hafız Osman fonts:
 * 1. Tanween + Vasıl Nûnu: converts double kasra to single kasra on preceding letter
 *    and keeps the full atomic "نِ" (nun + kasra) for precision scaling.
 */
fun cleanCardArabicText(rawText: String): String {
    if (rawText.isBlank()) return ""
    var text = rawText
        .replace(REGEX_BR_TAG, "\n")
        .replace(REGEX_P_OPEN_TAG, "")
        .replace(REGEX_P_CLOSE_TAG, "\n")
        .replace(REGEX_HTML_TAG, "")
        .trim()
        .replace(REGEX_COMMA_SPACE, " ، ")
        .replace(REGEX_PAREN_NUM, " ❨$1❩ ")

    // Normalize spacing after Besmele: ensure clean one paragraph gap (\n\n) between Besmele and Arabic text
    text = text.replace(REGEX_BESMELE_GAP, "$1\n\n")
    
    // Collapse any excessive consecutive newlines (3 or more) down to at most one paragraph gap (\n\n)
    text = text.replace(REGEX_MULTI_NEWLINE, "\n\n")
    
    // Trim extra spaces around line breaks while preserving paragraph breaks
    text = text.lines().map { it.trim() }.joinToString("\n").trim()
    
    return normalizeArabicTypography(text)
}

fun normalizeArabicTypography(text: String): String {
    if (text.isEmpty() || !ArabicSeparatorManager.isPredominantlyArabic(text)) return text

    var result = text

    // 1. Convert ALL vertical kasras / dik esre (\u0656) to standard normal kasra (\u0650)
    result = result.replace('\u0656', '\u0650')

    // 2. Universal Lafzatullah Normalization (Ensure Shaddah + Dagger Alif on Allah and Allahumme)
    result = result.replace(REGEX_LAFZATULLAH, "$1للّٰ$2")
        .replace("اللَّه", "اللّٰه")
        .replace("ٱللَّه", "ٱللّٰه")
        .replace("بِاللَّه", "بِاللّٰهِ")
        .replace("لِلَّه", "لِلّٰهِ")
        .replace("اللَّهُمَّ", "اللّٰهُمَّ")
        .replace("اللَّهِ", "اللّٰهِ")
        .replace("اللَّهُ", "اللّٰهُ")
        .replace("اللَّهَ", "اللّٰهَ")

    // 3. Dagger Alif (Dik Fetha) Normalization on Common Quranic & Du'a Words
    result = result.replace(REGEX_HADHA, "هٰذَا")
        .replace(REGEX_HADHIHI, "هٰذِهِ")
        .replace(REGEX_DHALIKA, "ذٰلِكَ")
        .replace(REGEX_RAHMAN_1, "الرَّحْمٰن")
        .replace(REGEX_RAHMAN_2, "رَّحْمٰن")
        .replace(REGEX_ILAH, "إِلٰه")
        .replace(REGEX_ILAHI, "إِلٰهِي")
        .replace(REGEX_ILAHANA, "إِلٰهَنَا")
        .replace(REGEX_ULAIKA, "أُولٰئِكَ")
        .replace(REGEX_SUBHANA, "سُبْحٰنَ")
        .replace(REGEX_SAMAWAT, "السَّمٰوَاتِ")
        .replace(REGEX_KITAB, "كِتٰبٌ")
        .replace(REGEX_AL_KITAB, "ٱلْكِتٰبِ")
        .replace(REGEX_LAKIN, "لٰكِنْ")
        .replace(REGEX_ALI, "اٰلِ")

    // 4. Universal Elif-i Maksûra Normalization (Ottoman / Turkish Quran Calligraphy: Dik Fetha on preceding letter)
    // 4a. Shaddah + fatha or shaddah before maqsura -> Shaddah + Dagger Alif + Maqsura (e.g. صَلّٰى, حَتّٰى)
    result = result.replace(REGEX_MAQSURA_SHADDA, "$1\u0651\u0670\u0649")

    // 4b. Letter with fatha before maqsura (with or without dagger on ya) -> Letter + Dagger Alif + Maqsura (e.g. عَلٰى, إِلٰى, تَعَالٰى)
    result = result.replace(REGEX_MAQSURA_FETHA, "$1\u0670\u0649")

    // 4c. Letter without vowel followed by ىٰ -> Move dagger to letter (e.g. الْحُسْنٰى, مُوسٰى)
    result = result.replace(REGEX_MAQSURA_DAGGER, "$1\u0670\u0649")

    // Specific word safeguards
    result = result.replace("عَلَىٰ", "عَلٰى")
        .replace("عَلىٰ", "عَلٰى")
        .replace("عَلَى", "عَلٰى")
        .replace("وَعَلَىٰ", "وَعَلٰى")
        .replace("وَعَلىٰ", "وَعَلٰى")
        .replace("وَعَلَى", "وَعَلٰى")
        .replace("إِلَىٰ", "إِلٰى")
        .replace("إِلىٰ", "إِلٰى")
        .replace("إِلَى", "إِلٰى")
        .replace("وَإِلَىٰ", "وَإِلٰى")
        .replace("وَإِلىٰ", "وَإِلٰى")
        .replace("وَإِلَى", "وَإِلٰى")
        .replace("حَتَّىٰ", "حَتّٰى")
        .replace("حَتّىٰ", "حَتّٰى")
        .replace("حَتَّى", "حَتّٰى")
        .replace("تَعَالَىٰ", "تَعَالٰى")
        .replace("تَعَالىٰ", "تَعَالٰى")
        .replace("تَعَالَى", "تَعَالٰى")
        .replace("وَصَلَّىٰ", "وَصَلّٰى")
        .replace("وَصَلَّى", "وَصَلّٰى")
        .replace("فَصَلَّىٰ", "فَصَلّٰى")
        .replace("فَصَلَّى", "فَصَلّٰى")
        .replace("صَلَّىٰ", "صَلّٰى")
        .replace("صَلَّى", "صَلّٰى")
        .replace("يَتَوَلَّىٰ", "يَتَوَلّٰى")
        .replace("يَتَوَلَّى", "يَتَوَلّٰى")
        .replace("لِمُوسَىٰ", "لِمُوسٰى")
        .replace("لِمُوسَى", "لِمُوسٰى")
        .replace("مُوسَىٰ", "مُوسٰى")
        .replace("مُوسَى", "مُوسٰى")
        .replace("عِيسَىٰ", "عِيسٰى")
        .replace("عِيسَى", "عِيسٰى")
        .replace("فَأَنّىٰ", "فَأَنّٰى")
        .replace("فَأَنَّىٰ", "فَأَنّٰى")
        .replace("فَأَنَّى", "فَأَنّٰى")
        .replace("أَنّىٰ", "أَنّٰى")
        .replace("أَنَّىٰ", "أَنّٰى")
        .replace("أَنَّى", "أَنّٰى")
        .replace("لِلْحَىِّ", "لِلْحَيِّ")
        .replace("دِينِينَا", "دِينِنَا")

    // 5. Remove regular fetha (\u064e) on letter immediately before ىٰ or ى (e.g. عَلٰى -> عَلٰى)
    // This prevents the double-fetha visual collision in fonts like Amiri!
    result = result.replace(REGEX_FETHA_BEFORE_MAQSURA, "$1")

    // 6. Explicit & Automatic Vasıl Nûnu markers
    result = result.replace(REGEX_VASIL_1, "\u0650 <sub>نِ</sub>")
    result = result.replace(REGEX_VASIL_2, "$1 <sub>نِ</sub>")
    result = result.replace(REGEX_VASIL_3, "\u0650 <sub>نِ</sub> $1")
    result = result.replace(REGEX_VASIL_4, "$1 <sub>نِ</sub> $2")

    // 7. Clean up all duplicate and conflicting diacritics
    result = result.replace("\u064e\u0670", "\u0670")
        .replace("\u0670\u064e", "\u0670")
        .replace("\u064e\u0651\u0670", "\u0651\u0670")
        .replace("\u0651\u064e\u0670", "\u0651\u0670")
        .replace("\u064e\u0670\u0651", "\u0651\u0670")
        .replace("\u0651\u0670\u064e", "\u0651\u0670")
        .replace("\u064f\u064c", "\u064c")
        .replace("\u064c\u064f", "\u064c")
        .replace("\u064e\u064b", "\u064b")
        .replace("\u064b\u064e", "\u064b")
        .replace("\u0650\u064d", "\u064d")
        .replace("\u064d\u0650", "\u064d")
        .replace("\u0640", "")

    return result
}

/**
 * Builds an AnnotatedString from Arabic text with precise typography styling:
 * - Red highlight for Lafzatullâh (Allah, Allahümme, Lillah)
 * - Subscript, scaled Vasıl Nûnu (نِ) that sits neatly beneath the tanween
 * - Proportional numbers and stops
 */
fun buildArabicAnnotatedString(
    text: String,
    baseColor: Color = Color(0xFF1E293B),
    allahColor: Color = Color(0xFF8B0000)
): AnnotatedString {
    if (text.isEmpty()) return buildAnnotatedString { }

    val normalized = normalizeArabicTypography(text)
    val withSeparators = ArabicSeparatorManager.formatSeparators(normalized)
    
    // Replace <vasil> tags with HTML sub small so HtmlCompat handles baseline and size
    val htmlFormatted = withSeparators
        .replace("<vasil>", "<sub style=\"font-size: 50%;\"><small>")
        .replace("</vasil>", "</small></sub>")

    val spanned = HtmlCompat.fromHtml(htmlFormatted, HtmlCompat.FROM_HTML_MODE_COMPACT)
    val plainString = spanned.toString()

    return buildAnnotatedString {
        append(plainString)

        val spans = spanned.getSpans(0, spanned.length, Any::class.java)
        for (span in spans) {
            val start = spanned.getSpanStart(span)
            val end = spanned.getSpanEnd(span)
            if (start < 0 || end > plainString.length || start >= end) continue

            when (span) {
                is ForegroundColorSpan -> {
                    addStyle(SpanStyle(color = Color(span.foregroundColor)), start, end)
                }
                is RelativeSizeSpan -> {
                    addStyle(SpanStyle(fontSize = span.sizeChange.em), start, end)
                }
                is AbsoluteSizeSpan -> {
                    addStyle(SpanStyle(fontSize = span.size.sp), start, end)
                }
                is SubscriptSpan -> {
                    var effectiveEnd = end
                    while (effectiveEnd < plainString.length && plainString[effectiveEnd] in '\u064B'..'\u065F') {
                        effectiveEnd++
                    }
                    addStyle(
                        SpanStyle(
                            fontSize = 0.52.em,
                            baselineShift = BaselineShift(-0.10f)
                        ),
                        start,
                        effectiveEnd
                    )
                }
                is SuperscriptSpan -> {
                    addStyle(
                        SpanStyle(
                            fontSize = 0.55.em,
                            baselineShift = BaselineShift(0.25f)
                        ),
                        start,
                        end
                    )
                }
                is StyleSpan -> {
                    if (span.style == Typeface.BOLD) {
                        addStyle(SpanStyle(fontWeight = FontWeight.Bold), start, end)
                    }
                    if (span.style == Typeface.ITALIC) {
                        addStyle(SpanStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic), start, end)
                    }
                }
            }
        }

        // Style Islamic ligatures ﷻ (U+FDFB) and ﷺ (U+FDFA) inline with Arabic text in vivid red
        val honorificStyle = SpanStyle(
            color = Color(0xFFFF3B30),
            fontSize = 0.68.em,
            baselineShift = BaselineShift(0.05f),
            fontFamily = FontFamily.Default
        )
        for (i in plainString.indices) {
            val ch = plainString[i]
            if (ch == 'ﷻ' || ch == 'ﷺ') {
                addStyle(honorificStyle, i, i + 1)
            }
        }

        // Style Arabic separators (❁, ❀, ✿, ۞, ۝, ﴿, ﴾) with user-selected size and color
        val sepColorHex = ArabicSeparatorManager.resolveColorHex()
        val sepColor = try { Color(android.graphics.Color.parseColor(sepColorHex)) } catch (_: Exception) { Color(0xFF0284C7) }
        val sepEmSize = ArabicSeparatorManager.getSeparatorEmSize()
        val separatorChars = charArrayOf('❁', '❀', '✿', '۞', '۝', '﴿', '﴾')
        for (i in plainString.indices) {
            if (plainString[i] in separatorChars) {
                addStyle(
                    SpanStyle(
                        color = sepColor,
                        fontSize = sepEmSize.em
                    ),
                    i,
                    i + 1
                )
            }
        }
    }
}

/**
 * Custom Compose Text wrapper designed specifically for Arabic typography:
 * Handles font family, RTL direction, line height, letter spacing,
 * and high-precision AnnotatedString formatting for diacritics and ligatures.
 */
@Composable
fun ArabicText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = 24.sp,
    lineHeight: TextUnit = TextUnit.Unspecified,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textAlign: TextAlign = TextAlign.Center,
    fontFamily: FontFamily = LocalArabicFontFamily.current,
    fontWeight: FontWeight = FontWeight.Normal,
    allahColor: Color = Color(0xFF8B0000)
) {
    val annotatedString = remember(text, color, allahColor) {
        buildArabicAnnotatedString(
            text = text,
            baseColor = color,
            allahColor = allahColor
        )
    }

    androidx.compose.material3.Text(
        text = annotatedString,
        modifier = modifier,
        style = TextStyle(
            fontFamily = fontFamily,
            fontWeight = fontWeight,
            fontSize = fontSize,
            lineHeight = if (lineHeight != TextUnit.Unspecified) lineHeight else (fontSize.value * 1.5f).sp,
            letterSpacing = letterSpacing,
            textAlign = textAlign,
            textDirection = TextDirection.Rtl,
            color = color
        )
    )
}
