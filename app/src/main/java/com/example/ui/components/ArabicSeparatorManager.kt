package com.example.ui.components

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.example.data.preferences.AppPrefStore
import com.example.data.preferences.AppPreferencesManager

/**
 * Arapça Metin Ayırıcı (Âyet & Durak Simgeleri) Yönetim Motoru.
 * Kullanıcının "Sayfa ve Kart Görünümü" ile "Temalar" menüsünden seçtiği:
 * - Ayırıcı Stili (Sade, Çiçek, Âyet Parantezi, Mühr-ü Şerîf, Mushaf Halkası)
 * - Ayırıcı Boyutu (Küçük, Orta, Büyük)
 * - Ayırıcı Rengi (Tema Rengi, Altın Yaldız, Yakut Kırmızısı, Zümrüt Yeşili, Gece Mavisi, Turkuaz, Metin Rengi)
 * parametrelerini tüm uygulamadaki Arapça metinlere dinamik olarak uygular.
 */
object ArabicSeparatorManager {

    private val REGEX_HTML_TAG = Regex("<[^>]*>")
    private val REGEX_HTML_ENTITY = Regex("&[a-zA-Z0-9#]+;")
    private val REGEX_WHITESPACE = Regex("\\s+")
    private val REGEX_PUNCT = Regex("[\\s\\p{Punct}،؛]")
    private val REGEX_HARAKAT_TECVIT = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]")
    private val REGEX_FONT_TAG_SEP = Regex("<font color=\"[^\"]*\">((?:<small>|<big>)*)([❁❀✿۞۝]|﴿[^<]*﴾)((?:</small>|</big>)*)</font>")
    private val REGEX_SPAN_TAG_SEP = Regex("<span style=\"color:[^>]*>([❁❀✿۞۝]|﴿[^<]*﴾)</span>")
    private val REGEX_NUMBERED_PARENS = Regex("[﴿❨]\\s*([0-9\\u0660-\\u0669]+)\\s*[﴾❩]")
    private val REGEX_EMPTY_PARENS = Regex("﴿\\s*﴾")
    private val REGEX_SYMBOL_CHAR = Regex("[❁❀✿۞۝]")
    private val REGEX_ARABIC_BULLET_SEP = Regex("(?<=[\\u0600-\\u06FF\\u064B-\\u065F])\\s*•\\s*(?=[\\u0600-\\u06FF\\u064B-\\u065F])")
    private val REGEX_MULTI_ARABIC_COMMA = Regex("\\s*،(?:\\s*،)+\\s*")
    private val REGEX_ARABIC_COMMA_SPACE = Regex("(?<=[\\u0600-\\u06FF\\u064B-\\u065F>])\\s*،\\s*(?=[\\u0600-\\u06FF\\u064B-\\u065F<])")
    private val REGEX_TRAILING_ARABIC_COMMA = Regex("\\s*،\\s*(?=<br|\\n|$)")
    private val REGEX_ARABIC_COMMA_PUNCT = Regex("\\s*[،؛]\\s*")
    private val REGEX_ARABIC_COMMA_SEP = Regex("(?<=[\\u0600-\\u06FF\\u064B-\\u065F>])\\s*,\\s*(?=(?:<[^>]*>|\\s)*[\\u0600-\\u06FF\\u064B-\\u065F])")
    private val REGEX_BESMELE = Regex("(?:بِسْمِ\\s*(?:اللّٰهِ|اللَّهِ|اللهِ)\\s*(?:الرَّحْمٰنِ|الرَّحْمَنِ)\\s*(?:الرَّحِيمِ|الرَّحِيْمِ|الرَّح۪يمِ))", RegexOption.IGNORE_CASE)
    private val REGEX_LINE_END_PERIOD = Regex("([\\u0600-\\u06FF\\u064B-\\u065F>])\\s*\\.\\s*(?=<br|\\n|»|\"|$)")
    private val REGEX_ENDS_WITH_SEP = Regex("(?:[❁❀✿۞۝﴾\\)]|<font[^>]*>(?:<small>|<big>)*[❁❀✿۞۝﴾\\)](?:</small>|</big>)*</font>)\\s*$")

    // Stil Tanımları
    const val STYLE_DEFAULT = "default"     // Sade (Orijinal Virgül / Doğal Akış - Ekstra simge basılmaz)
    const val STYLE_FLOWER = "flower"       // ❁ Çiçek / Gül Motifi
    const val STYLE_ORNATE = "ornate"       // ﴿ ﴾ Âyet Parantezi (Numaralandırmalı)

    // Boyut Tanımları - Hassas dengelenmiş boyutlar
    const val SIZE_SMALL = "small"   // %85 / 0.85em (Küçük)
    const val SIZE_MEDIUM = "medium" // %90 / 0.90em (Orta - Metinle uyumlu)
    const val SIZE_LARGE = "large"   // %95 / 0.95em (Büyük - Zarif ve dengeli)

    // Renk Paleti Tanımları (7 Renkli Uyumlu Izgara)
    const val COLOR_TEXT = "text"               // 1. Küp: Arapça Yazı Rengi (Yazı ile aynı renk)
    const val COLOR_GOLD = "gold"               // 2. Küp: #FBBF24 (Mushaf Tezhibi Parlak Altın Sarısı)
    const val COLOR_RUBY = "ruby"               // 3. Küp: #FF3B30 (Lafzatullâh Canlı Yakut Kırmızısı)
    const val COLOR_HANDLE_4 = "handle_4"       // 4. Küp: #AB0E86 (Tutamaç 4. Renk Küpü - Magenta)
    const val COLOR_HANDLE_5 = "handle_5"       // 5. Küp: #E01171 (Tutamaç 5. Renk Küpü - Canlı Fuşya)
    const val COLOR_ORANGE = "orange"           // 6. Küp: #FF6D00 (Canlı Turuncu)
    const val COLOR_CORAL = "coral"             // 7. Küp: #FF4E36 (Canlı Mercan Kırmızısı)
    const val COLOR_THEME = "theme"             // Seçili Tema Rengi (Dinamik)

    // 2. Koyu Renk Paleti Tanımları
    const val COLOR_DARK_1 = "dark_1"           // #334155
    const val COLOR_DARK_2 = "dark_2"           // #0A192F
    const val COLOR_DARK_3 = "dark_3"           // #232B32
    const val COLOR_DARK_4 = "dark_4"           // #1A365D
    const val COLOR_DARK_5 = "dark_5"           // #2D3748
    const val COLOR_DARK_6 = "dark_6"           // #0D2342
    const val COLOR_DARK_7 = "dark_7"           // #0A4225

    // Yeşil Tema 3. Küp Sabit Rengi
    const val COLOR_GREEN_3 = "green_3"         // #00C16C

    var separatorStyle by mutableStateOf(STYLE_DEFAULT)
        private set

    var separatorSize by mutableStateOf(SIZE_MEDIUM)
        private set

    var separatorColorId by mutableStateOf(COLOR_DARK_1)
        private set

    var activeThemeColor by mutableStateOf(Color(0xFF38BDF8))

    var separatorUpdateTrigger by mutableIntStateOf(0)
        private set

    fun notifySeparatorUpdated() {
        separatorUpdateTrigger++
        clearHtmlAnnotatedStringCache()
    }

    fun getZikirSeparatorOverrides(context: Context, zikirKey: String): Triple<String, String, String> {
        val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        val style = prefs.getString("zikir_sep_style_$zikirKey", "default_val") ?: "default_val"
        val size = prefs.getString("zikir_sep_size_$zikirKey", "default_val") ?: "default_val"
        val colorId = prefs.getString("zikir_sep_color_id_$zikirKey", "default_val") ?: "default_val"
        return Triple(style, size, colorId)
    }

    fun load(context: Context) {
        val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        val savedStyle = prefs.getString("arabic_separator_style", STYLE_DEFAULT) ?: STYLE_DEFAULT
        separatorStyle = if (savedStyle == "seal" || savedStyle == "halka") STYLE_DEFAULT else savedStyle
        separatorSize = prefs.getString("arabic_separator_size", SIZE_MEDIUM) ?: SIZE_MEDIUM
        separatorColorId = prefs.getString("arabic_separator_color_id", COLOR_DARK_1) ?: COLOR_DARK_1
        notifySeparatorUpdated()
    }

    fun setStyle(context: Context, style: String) {
        separatorStyle = style
        AppPreferencesManager.putString(context, "arabic_separator_style", style, AppPrefStore.MAIN)
        notifySeparatorUpdated()
    }

    fun setSize(context: Context, size: String) {
        separatorSize = size
        AppPreferencesManager.putString(context, "arabic_separator_size", size, AppPrefStore.MAIN)
        notifySeparatorUpdated()
    }

    fun setColorId(context: Context, colorId: String) {
        separatorColorId = colorId
        AppPreferencesManager.putString(context, "arabic_separator_color_id", colorId, AppPrefStore.MAIN)
        notifySeparatorUpdated()
    }

    fun resolveColorHex(
        themeColor: Color? = null,
        arabicTextColorHex: String? = null,
        overrideColorId: String? = null
    ): String {
        val effectiveColor = themeColor ?: activeThemeColor
        val activeColorId = if (overrideColorId != null && overrideColorId != "default_val") overrideColorId else separatorColorId
        return when (activeColorId) {
            COLOR_TEXT -> arabicTextColorHex ?: "#334155"
            COLOR_GOLD -> "#FBBF24"
            COLOR_RUBY -> "#FF3B30"
            COLOR_HANDLE_4 -> "#AB0E86"
            COLOR_HANDLE_5 -> "#E01171"
            COLOR_ORANGE -> "#FF6D00"
            COLOR_CORAL -> "#FF4E36"
            COLOR_DARK_1 -> "#334155"
            COLOR_DARK_2 -> "#0A192F"
            COLOR_DARK_3 -> "#232B32"
            COLOR_DARK_4 -> "#1A365D"
            COLOR_DARK_5 -> "#2D3748"
            COLOR_DARK_6 -> "#0D2342"
            COLOR_DARK_7 -> "#0A4225"
            COLOR_GREEN_3 -> "#00C16C"
            COLOR_THEME -> {
                try {
                    String.format("#%06X", (0xFFFFFF and effectiveColor.toArgb()))
                } catch (_: Exception) {
                    "#38BDF8"
                }
            }
            else -> {
                if (activeColorId.startsWith("#")) activeColorId else (arabicTextColorHex ?: "#334155")
            }
        }
    }

    fun getSeparatorEmSize(overrideSize: String? = null): Float {
        val activeSize = if (overrideSize != null && overrideSize != "default_val") overrideSize else separatorSize
        return when (activeSize) {
            SIZE_SMALL -> 0.85f
            SIZE_LARGE -> 0.95f
            else -> 0.90f
        }
    }

    fun getActiveSeparatorSymbol(overrideStyle: String? = null): String {
        val activeStyle = if (overrideStyle != null && overrideStyle != "default_val") overrideStyle else separatorStyle
        return when (activeStyle) {
            STYLE_DEFAULT -> "،"
            STYLE_ORNATE -> "﴿ ١ ﴾"
            else -> "❁"
        }
    }

    /**
     * Sayıları klasik Mushaf ve Arapça yazı tipine (Doğu Arapça rakamlarına) çevirir:
     * 1 -> ١, 2 -> ٢, 14 -> ١٤ vb.
     */
    fun toArabicDigits(numberStr: String): String {
        return numberStr.map { char ->
            when (char) {
                '0' -> '٠'
                '1' -> '١'
                '2' -> '٢'
                '3' -> '٣'
                '4' -> '٤'
                '5' -> '٥'
                '6' -> '٦'
                '7' -> '٧'
                '8' -> '٨'
                '9' -> '٩'
                else -> char
            }
        }.joinToString("")
    }

    fun normalizeArabicForMatch(text: String): String {
        return text.replace(REGEX_HTML_TAG, "")
            .replace("\u200F", "").replace("\u200E", "")
            .replace("\u0640", "")
            .replace(REGEX_PUNCT, "")
            .replace("«", "").replace("»", "").replace("﴿", "").replace("﴾", "")
            .replace(REGEX_HARAKAT_TECVIT, "") // harakat, dagger alif, tecvid
            .replace("اللّٰه", "الله").replace("ٱللّٰه", "الله").replace("اللَّه", "الله")
            .replace("إ", "ا").replace("أ", "ا").replace("آ", "ا").replace("ٱ", "ا").replace("ى", "ي")
            .replace("ة", "ه")
    }

    fun isPredominantlyArabic(text: String): Boolean {
        val clean = text
            .replace(REGEX_HTML_TAG, "")
            .replace(REGEX_HTML_ENTITY, "")
            .replace(REGEX_WHITESPACE, "")
        if (clean.isEmpty()) return false
        var arabicLetters = 0
        var latinLetters = 0
        for (ch in clean) {
            if (ch in '\u0660'..'\u0669') continue
            val ub = Character.UnicodeBlock.of(ch)
            if (ub == Character.UnicodeBlock.ARABIC ||
                ub == Character.UnicodeBlock.ARABIC_SUPPLEMENT ||
                ub?.toString() == "ARABIC_EXTENDED_A" ||
                ub == Character.UnicodeBlock.ARABIC_PRESENTATION_FORMS_A ||
                ub == Character.UnicodeBlock.ARABIC_PRESENTATION_FORMS_B
            ) {
                if (Character.isLetter(ch)) arabicLetters++
            } else if (ch in 'a'..'z' || ch in 'A'..'Z' || ch in "çğıöşüÇĞİÖŞÜâîûÂÎÛ") {
                latinLetters++
            }
        }
        val totalLetters = arabicLetters + latinLetters
        if (totalLetters == 0) return false
        return (arabicLetters.toFloat() / totalLetters.toFloat()) > 0.45f
    }

    /**
     * Metnin yalnızca Besmele-i Şerîfe olup olmadığını kesin olarak tespit eder.
     * Besmele'ye asla ayırıcı eklenmez.
     */
    fun isPureBesmele(text: String): Boolean {
        if (text.isBlank()) return false
        val norm = normalizeArabicForMatch(text)
        return norm == "بسماللهالرحمنالرحيم" || norm == "بسمالله"
    }

    fun containsBesmele(text: String): Boolean {
        if (text.isBlank()) return false
        val norm = normalizeArabicForMatch(text)
        return norm.contains("بسماللهالرحمنالرحيم")
    }

    private val ARABIC_SECTION_HEADINGS = setOf(
        "افتتاحدلائلالخيرات",
        "اسماءاللهالحسني",
        "اسماءالنبيعليهالصلوهوالسلام",
        "اسماءالنبيعليهالصلاهوالسلام",
        "دعاءبدءدلائلالخيرات",
        "الحزبالاولفييومالاثنين",
        "الحزبالثانيفييومالثلاثاء",
        "الحزبالثالثفييومالاربعاء",
        "الحزبالرابعفييومالخميس",
        "الحزبالخامسفييومالجمعه",
        "الحزبالسادسفييومالسبت",
        "الحزبالسابعفييومالاحد",
        "الحزبالثامنفييومالاثنين",
        "هذاالدعاءيقراعقيبختمدلائلالخيرات",
        "وهذهصلاهابنبشيش",
        "صلاهابنبشيش",
        "وردالامامالنووي"
    )

    fun stripHeadingSeparators(text: String): String {
        if (text.isEmpty()) return text
        return text
            .replace(REGEX_FONT_TAG_SEP, "")
            .replace(REGEX_SPAN_TAG_SEP, "")
            .replace(REGEX_NUMBERED_PARENS, "")
            .replace(REGEX_EMPTY_PARENS, "")
            .replace(REGEX_SYMBOL_CHAR, "")
            .replace(REGEX_ARABIC_BULLET_SEP, " ")
            .replace(REGEX_TRAILING_ARABIC_COMMA, "")
            .trim()
    }

    fun isArabicSectionHeading(text: String): Boolean {
        if (text.isBlank() || text.length > 220) return false
        val stripped = text
            .replace("&nbsp;", " ")
            .replace(REGEX_FONT_TAG_SEP, "")
            .replace(REGEX_SPAN_TAG_SEP, "")
            .replace(REGEX_NUMBERED_PARENS, "")
            .replace(REGEX_EMPTY_PARENS, "")
            .replace(REGEX_SYMBOL_CHAR, "")
        val norm = normalizeArabicForMatch(stripped)
        return norm in ARABIC_SECTION_HEADINGS
    }

    fun is40EsmaName(text: String): Boolean = false

    /**
     * Verilen metin veya HTML içerisindeki tüm ayırıcıları kullanıcının belirlediği
     * stil, boyut ve renk şablonuna göre giydirir.
     * 
     * Kurallar:
     * - "Sade" seçildiğinde metin içindeki tüm önceden gömülü simgeler (çiçek, mühür, halka, parantez)
     *   otomatik olarak temizlenir ve doğal Arapça virgül (،) haline getirilir.
     * - "Parantez" seçildiğinde durak ve virgüllere numaralandırmalı âyet parantezi konur: ﴿ ١ ﴾, ﴿ ٢ ﴾...
     * - "Halka", "Çiçek", "Mühr-ü Şerif" seçildiğinde sade simgeler (numarasız) yerleştirilir.
     * - 40 Esma-i İdrisiyye'de sadece virgül yerinde simge olur, metin sonunda asla simge olmaz.
     * - Besmele'ye asla simge eklenmez.
     */
    fun formatSeparators(
        text: String,
        themeColor: Color? = null,
        isEsmaName: Boolean = false,
        overrideStyle: String? = null,
        overrideSize: String? = null,
        overrideColorId: String? = null
    ): String {
        if (text.isEmpty()) return text
        if (isPureBesmele(text)) return text
        if (isArabicSectionHeading(text)) return stripHeadingSeparators(text)
        if (!isPredominantlyArabic(text)) return text

        val activeStyle = if (overrideStyle != null && overrideStyle != "default_val") overrideStyle else separatorStyle
        val activeSize = if (overrideSize != null && overrideSize != "default_val") overrideSize else separatorSize

        // SADE MODU SEÇİLDİĞİNDE: Tüm sabit simgeleri (çiçek, mühür, halka, parantez) doğal Arapça virgüle çevir ve sonlardaki fazlalıkları temizle
        if (activeStyle == STYLE_DEFAULT) {
            var clean = text
                .replace(REGEX_FONT_TAG_SEP) { it.groupValues[2] }
                .replace(REGEX_SPAN_TAG_SEP) { it.groupValues[1] }

            // 1. Zaten var olan numaralı âyet parantezleri: ﴿١٤﴾ -> (١٤)
            clean = clean.replace(REGEX_NUMBERED_PARENS) { match ->
                val num = toArabicDigits(match.groupValues[1])
                "($num)"
            }

            // 2. Metin içindeki tüm gömülü boş âyet parantezleri (﴿ ﴾): virgüle çevir
            clean = clean.replace(REGEX_EMPTY_PARENS) { "،" }

            // 3. Metin içindeki tüm tekil çiçek, rozet, mühür, halka ve Arapça arası nokta simgeleri: virgüle çevir
            clean = clean.replace(REGEX_SYMBOL_CHAR) { "،" }
            clean = clean.replace(REGEX_ARABIC_BULLET_SEP) { "،" }

            // 4. Mükerrer virgülleri ve boşlukları düzelt (örn: "، ،" -> "،", " ، " -> "، ")
            clean = clean.replace(REGEX_MULTI_ARABIC_COMMA, "، ")
            clean = clean.replace(REGEX_ARABIC_COMMA_SPACE, "، ")

            // 5. Metin sonundaki (veya <br> / satır sonundaki) fazlalık virgülleri temizle
            clean = clean.replace(REGEX_TRAILING_ARABIC_COMMA, "")

            return clean
        }

        val is40Esma = isEsmaName || is40EsmaName(text)

        val colorHex = resolveColorHex(themeColor, overrideColorId = overrideColorId)
        val isSmall = activeSize == SIZE_SMALL
        val isLarge = activeSize == SIZE_LARGE

        fun wrapHtml(symbol: String): String {
            val inner = if (isSmall) {
                "<small>$symbol</small>"
            } else if (isLarge) {
                "<big>$symbol</big>"
            } else {
                symbol
            }
            return "<font color=\"$colorHex\">$inner</font>"
        }

        var verseCounter = 1
        fun getNextSymbolHtml(): String {
            return when (activeStyle) {
                STYLE_ORNATE -> {
                    val num = toArabicDigits(verseCounter.toString())
                    verseCounter++
                    wrapHtml("﴿ $num ﴾")
                }
                else -> wrapHtml("❁")
            }
        }

        // Önceki olası ayırıcı tag'lerini temizle
        var processed = text
            .replace(REGEX_FONT_TAG_SEP) { it.groupValues[2] }
            .replace(REGEX_SPAN_TAG_SEP) { it.groupValues[1] }

        // 1. Zaten var olan numaralı âyet parantezleri: ﴿١٤﴾, ﴿ 14 ﴾, ❨١٤❩, (١٤)
        processed = processed.replace(REGEX_NUMBERED_PARENS) { match ->
            val num = toArabicDigits(match.groupValues[1])
            when (activeStyle) {
                STYLE_ORNATE -> " " + wrapHtml("﴿ $num ﴾") + " "
                STYLE_FLOWER -> " " + wrapHtml("❁") + " " + wrapHtml(num) + " " + wrapHtml("❁") + " "
                else -> " " + wrapHtml("﴿ $num ﴾") + " "
            }
        }

        // 2. Boş parantezler: ﴿ ﴾
        processed = processed.replace(REGEX_EMPTY_PARENS) {
            getNextSymbolHtml()
        }

        // 3. Tekil çiçekler, rozetler ve durak simgeleri: ❁, ❀, ✿, ۞, ۝ ve Arapça arası •
        processed = processed.replace(REGEX_SYMBOL_CHAR) {
            getNextSymbolHtml()
        }
        processed = processed.replace(REGEX_ARABIC_BULLET_SEP) {
            " ${getNextSymbolHtml()} "
        }

        // 4. ARAPÇA VİRGÜL VE DURAKLARI AYIRICI SİMGEYLE DEĞİŞTİRME:
        val hasArabic = processed.any { it in '\u0600'..'\u06FF' }
        if (hasArabic) {
            processed = processed.replace(REGEX_ARABIC_COMMA_PUNCT) {
                " ${getNextSymbolHtml()} "
            }

            // Metin içinde Arapça kelimeler arasında kullanılmış olabilecek standart Latin virgülleri (,):
            processed = processed.replace(REGEX_ARABIC_COMMA_SEP) {
                " ${getNextSymbolHtml()} "
            }

            // SADECE 40 Esmâ dışındaki metinler için satır sonu noktaları ve metin sonu ayırıcı ekleme:
            if (!is40Esma) {
                processed = processed.replace(REGEX_LINE_END_PERIOD) { match ->
                    val fullMatch = match.value
                    if (REGEX_BESMELE.containsMatchIn(fullMatch)) {
                        fullMatch
                    } else {
                        match.groupValues[1] + " " + getNextSymbolHtml() + " "
                    }
                }

                // Eğer metin Besmele veya 40 Esmâ değilse ve sonunda henüz hiçbir ayırıcı yoksa, sonuna ayırıcı ekle
                val cleanEnd = processed.trim().removeSuffix("»").removeSuffix("\"").removeSuffix("”").removeSuffix(".").trim()
                val endsWithSeparator = cleanEnd.endsWith("❁") || cleanEnd.endsWith("۞") ||
                        cleanEnd.endsWith("۝") ||
                        cleanEnd.endsWith("﴾") || cleanEnd.endsWith(")") ||
                        REGEX_ENDS_WITH_SEP.containsMatchIn(cleanEnd)
                if (!endsWithSeparator && !isPureBesmele(cleanEnd)) {
                    val lastChar = cleanEnd.lastOrNull { !it.isWhitespace() && it != '<' && it != '>' }
                    if (lastChar != null && (lastChar in '\u0600'..'\u06FF' || lastChar in '\u064B'..'\u065F')) {
                        processed = "$processed ${getNextSymbolHtml()}"
                    }
                }
            }
        }

        return processed
    }
}
