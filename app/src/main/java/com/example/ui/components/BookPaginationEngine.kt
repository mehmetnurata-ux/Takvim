package com.example.ui.components

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.preferences.AppPrefStore
import com.example.data.preferences.AppPreferencesManager
import com.example.ui.screens.VirtueBlock
import com.example.ui.screens.extractCleanHeadingText
import com.example.ui.screens.getCachedProcessedArabicHtml
import com.example.ui.screens.getCachedProcessedParagraphHtml
import com.example.ui.screens.isPredominantlyArabic
import com.example.ui.screens.isStandaloneBesmeleText
import com.example.ui.screens.normalizeVirtuesHtml
import com.example.ui.screens.parseVirtuesAndSecrets
import com.example.ui.screens.splitArabicSegmentByBesmele
import com.example.ui.screens.stripArabicHeadingColorTags
import com.example.ui.screens.stripTags

const val DEFAULT_ARABIC_PAGE_LINE_CAPACITY = 20
const val DEFAULT_TURKISH_PAGE_LINE_CAPACITY = 20
const val REFERENCE_PAGINATION_FONT_SIZE_PX = 44

var readerProgressRevision by mutableIntStateOf(0)
    private set

fun bumpReaderProgressRevision() {
    readerProgressRevision++
}

const val READING_BOOKMARK_ID_PREFIX = "reading_bookmark|"
val READING_BOOKMARK_HIGHLIGHT_COLOR = Color(0x38DC2626)

data class ReadingBookmarkInfo(
    val id: String,
    val zikirKey: String,
    val mode: ReaderContentMode,
    val verseId: String,
    val start: Int,
    val end: Int
)

fun isReadingBookmarkAnnotationId(id: String?): Boolean {
    return id?.startsWith(READING_BOOKMARK_ID_PREFIX) == true
}

fun buildReadingBookmarkId(zikirKey: String, mode: ReaderContentMode): String {
    return "$READING_BOOKMARK_ID_PREFIX$zikirKey|${mode.storageKey}"
}

fun parseReadingBookmarkInfo(
    id: String,
    verseId: String,
    start: Int,
    end: Int
): ReadingBookmarkInfo? {
    if (!id.startsWith(READING_BOOKMARK_ID_PREFIX)) return null
    val payload = id.removePrefix(READING_BOOKMARK_ID_PREFIX)
    val sepIdx = payload.lastIndexOf('|')
    if (sepIdx <= 0 || sepIdx >= payload.length - 1) return null
    val zikirKey = payload.substring(0, sepIdx)
    val modeKey = payload.substring(sepIdx + 1)
    return ReadingBookmarkInfo(
        id = id,
        zikirKey = zikirKey,
        mode = ReaderContentMode.fromKey(modeKey),
        verseId = verseId,
        start = start,
        end = end
    )
}

fun findReadingBookmarkForZikir(
    zikirKey: String,
    annotations: List<UserAnnotation> = globalUserAnnotations
): ReadingBookmarkInfo? {
    if (zikirKey.isBlank()) return null
    return annotations.firstNotNullOfOrNull { ann ->
        val info = parseReadingBookmarkInfo(ann.id, ann.verseId, ann.start, ann.end)
        if (info != null && info.zikirKey == zikirKey) info else null
    }
}

fun extractZikirKeyFromVerseId(verseId: String?): String? {
    if (verseId.isNullOrBlank() || !verseId.startsWith("esma_")) return null
    val rest = verseId.removePrefix("esma_")
    val markers = listOf("_arabic1_", "_arabic2_", "_turkish_", "_virtue_")
    val idx = markers.mapNotNull { marker ->
        rest.indexOf(marker).takeIf { it > 0 }
    }.minOrNull() ?: return null
    return rest.substring(0, idx)
}

enum class ReaderContentMode(val storageKey: String, val label: String, val shortLabel: String) {
    ARAPCA("arapca", "Arapça", "Ar"),
    OKUNUSU("okunusu", "Okunuşu", "Tr"),
    ANLAM("anlam", "Anlam", "An"),
    TUMU("tumu", "Tümü", "Tümü");

    companion object {
        fun fromKey(key: String?): ReaderContentMode {
            return entries.find { it.storageKey == key && it != TUMU } ?: ARAPCA
        }
    }
}

data class ReaderProgressSnapshot(
    val mode: ReaderContentMode,
    val currentPage: Int,
    val totalPages: Int,
    val hasVisited: Boolean,
    val hasWordBookmark: Boolean = false
)

data class LastReadSession(
    val zikirKey: String,
    val title: String,
    val cardNumber: Int?,
    val customZikirId: String?,
    val mode: ReaderContentMode,
    val currentPage: Int,
    val totalPages: Int,
    val timestamp: Long
)

enum class PassageKind {
    ARABIC1,
    ARABIC2,
    TURKISH,
    VIRTUE_HEADING,
    VIRTUE_ARABIC,
    VIRTUE_TRANSLIT,
    VIRTUE_TRANSLATION,
    VIRTUE_PARAGRAPH,
    VIRTUE_BIBLIOGRAPHY
}

data class ReaderPassageBlock(
    val id: String,
    val verseId: String,
    val baseVerseId: String = verseId,
    val kind: PassageKind,
    val displayHtml: String,
    val topSpacingDp: Int = 0,
    val bottomSpacingDp: Int = 0,
    val sourceOrderIndex: Int = 0,
    val isArabic: Boolean = false,
    val isBesmele: Boolean = false,
    val isArabicHeading: Boolean = false,
    val isSectionHeading: Boolean = false,
    val precomputedAnnotatedString: AnnotatedString? = null
)

data class BookReaderPage(
    val pageIndex: Int,
    val blocks: List<ReaderPassageBlock>,
    val requiresVerticalScroll: Boolean = false,
    val includeNotesFooter: Boolean = false,
    val isNotesOnlyPage: Boolean = false
)

data class ReaderStyleConfig(
    val arabicFontFamily: FontFamily,
    val turkishFontFamily: FontFamily,
    val fontSizePx: Int,
    val effectiveArabicLineSpacingOffset: Int,
    val effectiveArabicLetterSpacingOffset: Float,
    val arabicTextColor: Color,
    val transliterationTextColor: Color,
    val translationTextColor: Color,
    val paragraphTextColor: Color,
    val arabic1Align: String,
    val arabic2Align: String,
    val turkishAlign: String,
    val virtuesTrAlign: String,
    val virtuesArAlign: String,
    val separatorStyle: String?,
    val separatorSize: String?,
    val separatorColorId: String?,
    val themeColor: Color = Color(0xFF1E293B)
)

private const val KEY_PREFERRED_CONTENT_MODE = "reader_preferred_content_mode"

private fun normalizePersistentMode(mode: ReaderContentMode): ReaderContentMode {
    return if (mode == ReaderContentMode.TUMU) ReaderContentMode.ARAPCA else mode
}

fun hasPreferredReaderContentMode(context: Context): Boolean {
    val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
    return !prefs.getString(KEY_PREFERRED_CONTENT_MODE, null).isNullOrBlank()
}

fun loadPreferredReaderContentMode(context: Context, fallbackZikirKey: String? = null): ReaderContentMode {
    val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
    val globalSaved = prefs.getString(KEY_PREFERRED_CONTENT_MODE, null)
    if (!globalSaved.isNullOrBlank()) {
        return ReaderContentMode.fromKey(globalSaved)
    }
    if (!fallbackZikirKey.isNullOrBlank()) {
        return loadReaderContentMode(context, fallbackZikirKey)
    }
    return ReaderContentMode.ARAPCA
}

fun loadReaderContentMode(context: Context, zikirKey: String): ReaderContentMode {
    val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
    return ReaderContentMode.fromKey(prefs.getString("reader_content_mode_$zikirKey", ReaderContentMode.ARAPCA.storageKey))
}

fun saveReaderContentMode(
    context: Context,
    zikirKey: String,
    mode: ReaderContentMode,
    updateGlobalPreference: Boolean = true
) {
    val safeMode = normalizePersistentMode(mode)
    val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        .edit()
        .putString("reader_content_mode_$zikirKey", safeMode.storageKey)
    if (updateGlobalPreference) {
        editor.putString(KEY_PREFERRED_CONTENT_MODE, safeMode.storageKey)
    }
    editor.apply()
    readerProgressRevision++
}

fun loadReaderFontSizePx(context: Context, mode: ReaderContentMode): Int {
    val safeMode = normalizePersistentMode(mode)
    val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
    val perModeKey = "reader_font_size_px_${safeMode.storageKey}"
    return if (prefs.contains(perModeKey)) {
        prefs.getInt(perModeKey, REFERENCE_PAGINATION_FONT_SIZE_PX)
    } else {
        prefs.getInt("reader_font_size_px", REFERENCE_PAGINATION_FONT_SIZE_PX)
    }
}

fun saveReaderFontSizePx(context: Context, mode: ReaderContentMode, fontSizePx: Int) {
    val safeMode = normalizePersistentMode(mode)
    AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        .edit()
        .putInt("reader_font_size_px_${safeMode.storageKey}", fontSizePx)
        .apply()
}

fun loadReaderNormalVerticalOffsetDp(context: Context, zikirKey: String, mode: ReaderContentMode): Int {
    val safeMode = normalizePersistentMode(mode)
    val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
    val perModeKey = "reader_normal_text_vertical_offset_dp_${zikirKey}_${safeMode.storageKey}"
    return when {
        prefs.contains(perModeKey) -> prefs.getInt(perModeKey, 0)
        safeMode == ReaderContentMode.ARAPCA -> prefs.getInt("reader_normal_text_vertical_offset_dp_$zikirKey", 0)
        else -> 0
    }
}

fun saveReaderNormalVerticalOffsetDp(context: Context, zikirKey: String, mode: ReaderContentMode, offsetDp: Int) {
    val safeMode = normalizePersistentMode(mode)
    AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        .edit()
        .putInt("reader_normal_text_vertical_offset_dp_${zikirKey}_${safeMode.storageKey}", offsetDp)
        .apply()
}

fun loadReaderFullVerticalOffsetDp(context: Context, zikirKey: String, mode: ReaderContentMode): Int {
    val safeMode = normalizePersistentMode(mode)
    val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
    val perModeKey = "reader_full_text_vertical_offset_dp_${zikirKey}_${safeMode.storageKey}"
    return when {
        prefs.contains(perModeKey) -> prefs.getInt(perModeKey, 0)
        safeMode == ReaderContentMode.ARAPCA -> prefs.getInt("reader_full_text_vertical_offset_dp_$zikirKey", 0)
        else -> 0
    }
}

fun saveReaderFullVerticalOffsetDp(context: Context, zikirKey: String, mode: ReaderContentMode, offsetDp: Int) {
    val safeMode = normalizePersistentMode(mode)
    AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        .edit()
        .putInt("reader_full_text_vertical_offset_dp_${zikirKey}_${safeMode.storageKey}", offsetDp)
        .apply()
}

fun loadReaderLineSpacingOffset(context: Context, zikirKey: String, mode: ReaderContentMode): Int {
    val safeMode = normalizePersistentMode(mode)
    val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
    val perModeKey = "reader_line_spacing_offset_${zikirKey}_${safeMode.storageKey}"
    return when {
        prefs.contains(perModeKey) -> prefs.getInt(perModeKey, 0)
        safeMode == ReaderContentMode.ARAPCA -> prefs.getInt("reader_arabic_line_spacing_offset_$zikirKey", 0)
        else -> 0
    }
}

fun saveReaderLineSpacingOffset(context: Context, zikirKey: String, mode: ReaderContentMode, spacingOffset: Int) {
    val safeMode = normalizePersistentMode(mode)
    AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        .edit()
        .putInt("reader_line_spacing_offset_${zikirKey}_${safeMode.storageKey}", spacingOffset)
        .apply()
}

fun loadReaderLetterSpacingOffset(context: Context, zikirKey: String, mode: ReaderContentMode): Float {
    val safeMode = normalizePersistentMode(mode)
    val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
    val perModeKey = "reader_letter_spacing_offset_${zikirKey}_${safeMode.storageKey}"
    return when {
        prefs.contains(perModeKey) -> prefs.getFloat(perModeKey, 0f)
        safeMode == ReaderContentMode.ARAPCA -> prefs.getFloat("reader_arabic_letter_spacing_offset_$zikirKey", 0f)
        else -> 0f
    }
}

fun saveReaderLetterSpacingOffset(context: Context, zikirKey: String, mode: ReaderContentMode, letterSpacingOffset: Float) {
    val safeMode = normalizePersistentMode(mode)
    AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        .edit()
        .putFloat("reader_letter_spacing_offset_${zikirKey}_${safeMode.storageKey}", letterSpacingOffset)
        .apply()
}

private const val NOTES_PAGE_SCOPE_KEY = "notes"

fun loadNotePageFontSizePx(context: Context): Int {
    val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
    return prefs.getInt("reader_font_size_px_$NOTES_PAGE_SCOPE_KEY", REFERENCE_PAGINATION_FONT_SIZE_PX)
}

fun saveNotePageFontSizePx(context: Context, fontSizePx: Int) {
    AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        .edit()
        .putInt("reader_font_size_px_$NOTES_PAGE_SCOPE_KEY", fontSizePx)
        .apply()
}

fun loadNotePageNormalVerticalOffsetDp(context: Context, zikirKey: String): Int {
    val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
    return prefs.getInt("reader_normal_text_vertical_offset_dp_${zikirKey}_$NOTES_PAGE_SCOPE_KEY", 0)
}

fun saveNotePageNormalVerticalOffsetDp(context: Context, zikirKey: String, offsetDp: Int) {
    AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        .edit()
        .putInt("reader_normal_text_vertical_offset_dp_${zikirKey}_$NOTES_PAGE_SCOPE_KEY", offsetDp)
        .apply()
}

fun loadNotePageFullVerticalOffsetDp(context: Context, zikirKey: String): Int {
    val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
    return prefs.getInt("reader_full_text_vertical_offset_dp_${zikirKey}_$NOTES_PAGE_SCOPE_KEY", 0)
}

fun saveNotePageFullVerticalOffsetDp(context: Context, zikirKey: String, offsetDp: Int) {
    AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        .edit()
        .putInt("reader_full_text_vertical_offset_dp_${zikirKey}_$NOTES_PAGE_SCOPE_KEY", offsetDp)
        .apply()
}

fun loadNotePageLineSpacingOffset(context: Context, zikirKey: String): Int {
    val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
    return prefs.getInt("reader_line_spacing_offset_${zikirKey}_$NOTES_PAGE_SCOPE_KEY", 0)
}

fun saveNotePageLineSpacingOffset(context: Context, zikirKey: String, spacingOffset: Int) {
    AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        .edit()
        .putInt("reader_line_spacing_offset_${zikirKey}_$NOTES_PAGE_SCOPE_KEY", spacingOffset)
        .apply()
}

fun loadNotePageLetterSpacingOffset(context: Context, zikirKey: String): Float {
    val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
    return prefs.getFloat("reader_letter_spacing_offset_${zikirKey}_$NOTES_PAGE_SCOPE_KEY", 0f)
}

fun saveNotePageLetterSpacingOffset(context: Context, zikirKey: String, letterSpacingOffset: Float) {
    AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        .edit()
        .putFloat("reader_letter_spacing_offset_${zikirKey}_$NOTES_PAGE_SCOPE_KEY", letterSpacingOffset)
        .apply()
}

/**
 * Aktif okuma ekranı (`ReaderScreenCore`) ile yüzen hızlı erişim çubuğundaki
 * Ar / Tr / An mod düğmesi seti arasındaki canlı mod durumunu senkronize eder.
 */
object ActiveReaderModeController {
    var isReaderOpen by androidx.compose.runtime.mutableStateOf(false)
        private set
    var activeZikirKey by androidx.compose.runtime.mutableStateOf<String?>(null)
        private set
    var currentMode by androidx.compose.runtime.mutableStateOf(ReaderContentMode.ARAPCA)
        private set
    var availableModes by androidx.compose.runtime.mutableStateOf(
        listOf(ReaderContentMode.ARAPCA, ReaderContentMode.OKUNUSU, ReaderContentMode.ANLAM)
    )
        private set
    private var selectModeHandler: ((ReaderContentMode) -> Unit)? = null

    fun attach(
        zikirKey: String,
        mode: ReaderContentMode,
        available: List<ReaderContentMode>,
        onSelectMode: (ReaderContentMode) -> Unit
    ) {
        isReaderOpen = true
        activeZikirKey = zikirKey
        currentMode = mode
        availableModes = available
        selectModeHandler = onSelectMode
    }

    fun detach(zikirKey: String) {
        if (activeZikirKey == zikirKey) {
            isReaderOpen = false
            activeZikirKey = null
            selectModeHandler = null
        }
    }

    fun requestModeChange(mode: ReaderContentMode) {
        if (!isReaderOpen) return
        if (!availableModes.contains(mode)) return
        selectModeHandler?.invoke(mode)
    }
}

enum class ReaderToolKind(val key: String, val label: String, val shortLabel: String) {
    CATEGORY("category", "Kategoriye Ekle", "Kategori"),
    FONT_SIZE("font_size", "Yazı Boyutu", "Yazı"),
    LETTER_SPACING("letter_spacing", "Harf Arası", "Harf"),
    LINE_SPACING("line_spacing", "Satır Aralığı", "Satır"),
    VERTICAL_OFFSET("vertical_offset", "Dikey Kaydırma", "Dikey"),
    KEEP_SCREEN_ON("keep_screen_on", "Ekranı Açık Tut", "Ekran"),
    MINI_COUNTER("mini_counter", "Tekrar Sayacı", "Sayaç")
}

/**
 * Aktif okuma ekranı (`ReaderScreenCore`) ile yüzen hızlı erişim çubuğundaki
 * 5'li okuma araçları (Kategori, Yazı Boyutu, Harf Arası, Satır Aralığı, Dikey Kaydırma)
 * arasındaki canlı durum ve kontrol köprüsünü yönetir.
 */
object ActiveReaderToolsController {
    var isReaderOpen by mutableStateOf(false)
        private set
    var activeZikirKey by mutableStateOf<String?>(null)
        private set
    var fontSizePx by mutableIntStateOf(REFERENCE_PAGINATION_FONT_SIZE_PX)
        private set
    var letterSpacingOffset by mutableFloatStateOf(0f)
        private set
    var lineSpacingOffset by mutableIntStateOf(0)
        private set
    var verticalOffsetDp by mutableIntStateOf(0)
        private set
    var keepScreenOn by mutableStateOf(false)
        private set
    var showMiniCounter by mutableStateOf(false)
        private set

    var isToolsFlyoutOpen by mutableStateOf(false)
    var activeAdjustmentTool by mutableStateOf<ReaderToolKind?>(null)

    private var openCategoryHandler: (() -> Unit)? = null
    private var openSearchHandler: (() -> Unit)? = null
    private var toggleKeepScreenOnHandler: (() -> Unit)? = null
    private var toggleMiniCounterHandler: (() -> Unit)? = null
    private var changeFontSizeHandler: ((Int) -> Unit)? = null
    private var resetFontSizeHandler: (() -> Unit)? = null
    private var changeLetterSpacingHandler: ((Float) -> Unit)? = null
    private var resetLetterSpacingHandler: (() -> Unit)? = null
    private var changeLineSpacingHandler: ((Int) -> Unit)? = null
    private var resetLineSpacingHandler: (() -> Unit)? = null
    private var changeVerticalOffsetHandler: ((Int) -> Unit)? = null
    private var resetVerticalOffsetHandler: (() -> Unit)? = null

    fun attach(
        zikirKey: String,
        fontSizePx: Int,
        letterSpacingOffset: Float,
        lineSpacingOffset: Int,
        verticalOffsetDp: Int,
        onOpenCategory: () -> Unit,
        onChangeFontSize: (Int) -> Unit,
        onResetFontSize: () -> Unit,
        onChangeLetterSpacing: (Float) -> Unit,
        onResetLetterSpacing: () -> Unit,
        onChangeLineSpacing: (Int) -> Unit,
        onResetLineSpacing: () -> Unit,
        onChangeVerticalOffset: (Int) -> Unit,
        onResetVerticalOffset: () -> Unit,
        onOpenSearch: (() -> Unit)? = null,
        keepScreenOn: Boolean = false,
        showMiniCounter: Boolean = false,
        onToggleKeepScreenOn: (() -> Unit)? = null,
        onToggleMiniCounter: (() -> Unit)? = null
    ) {
        isReaderOpen = true
        activeZikirKey = zikirKey
        this.fontSizePx = fontSizePx
        this.letterSpacingOffset = letterSpacingOffset
        this.lineSpacingOffset = lineSpacingOffset
        this.verticalOffsetDp = verticalOffsetDp
        this.keepScreenOn = keepScreenOn
        this.showMiniCounter = showMiniCounter
        openCategoryHandler = onOpenCategory
        openSearchHandler = onOpenSearch
        toggleKeepScreenOnHandler = onToggleKeepScreenOn
        toggleMiniCounterHandler = onToggleMiniCounter
        changeFontSizeHandler = onChangeFontSize
        resetFontSizeHandler = onResetFontSize
        changeLetterSpacingHandler = onChangeLetterSpacing
        resetLetterSpacingHandler = onResetLetterSpacing
        changeLineSpacingHandler = onChangeLineSpacing
        resetLineSpacingHandler = onResetLineSpacing
        changeVerticalOffsetHandler = onChangeVerticalOffset
        resetVerticalOffsetHandler = onResetVerticalOffset
    }

    fun detach(zikirKey: String) {
        if (activeZikirKey == zikirKey) {
            isReaderOpen = false
            activeZikirKey = null
            keepScreenOn = false
            showMiniCounter = false
            isToolsFlyoutOpen = false
            activeAdjustmentTool = null
            openCategoryHandler = null
            openSearchHandler = null
            toggleKeepScreenOnHandler = null
            toggleMiniCounterHandler = null
            changeFontSizeHandler = null
            resetFontSizeHandler = null
            changeLetterSpacingHandler = null
            resetLetterSpacingHandler = null
            changeLineSpacingHandler = null
            resetLineSpacingHandler = null
            changeVerticalOffsetHandler = null
            resetVerticalOffsetHandler = null
        }
    }

    fun requestInReaderSearch() {
        if (!isReaderOpen) return
        closeOverlays()
        openSearchHandler?.invoke()
    }

    fun closeOverlays() {
        isToolsFlyoutOpen = false
        activeAdjustmentTool = null
    }

    fun toggleFlyout() {
        if (!isReaderOpen) return
        if (activeAdjustmentTool != null) {
            activeAdjustmentTool = null
            isToolsFlyoutOpen = true
        } else {
            isToolsFlyoutOpen = !isToolsFlyoutOpen
        }
    }

    fun selectTool(tool: ReaderToolKind) {
        if (!isReaderOpen) return
        isToolsFlyoutOpen = false
        when (tool) {
            ReaderToolKind.CATEGORY -> {
                activeAdjustmentTool = null
                openCategoryHandler?.invoke()
            }
            ReaderToolKind.KEEP_SCREEN_ON -> {
                activeAdjustmentTool = null
                toggleKeepScreenOnHandler?.invoke()
            }
            ReaderToolKind.MINI_COUNTER -> {
                activeAdjustmentTool = null
                toggleMiniCounterHandler?.invoke()
            }
            else -> {
                activeAdjustmentTool = tool
            }
        }
    }

    fun changeFontSize(delta: Int) {
        if (!isReaderOpen) return
        changeFontSizeHandler?.invoke(delta)
    }

    fun resetFontSize() {
        if (!isReaderOpen) return
        resetFontSizeHandler?.invoke()
    }

    fun changeLetterSpacing(delta: Float) {
        if (!isReaderOpen) return
        changeLetterSpacingHandler?.invoke(delta)
    }

    fun resetLetterSpacing() {
        if (!isReaderOpen) return
        resetLetterSpacingHandler?.invoke()
    }

    fun changeLineSpacing(delta: Int) {
        if (!isReaderOpen) return
        changeLineSpacingHandler?.invoke(delta)
    }

    fun resetLineSpacing() {
        if (!isReaderOpen) return
        resetLineSpacingHandler?.invoke()
    }

    fun changeVerticalOffset(delta: Int) {
        if (!isReaderOpen) return
        changeVerticalOffsetHandler?.invoke(delta)
    }

    fun resetVerticalOffset() {
        if (!isReaderOpen) return
        resetVerticalOffsetHandler?.invoke()
    }
}

fun loadReaderLastPage(context: Context, zikirKey: String, mode: ReaderContentMode): Int {
    val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
    return prefs.getInt("reader_last_page_${zikirKey}_${mode.storageKey}", 0).coerceAtLeast(0)
}

fun saveReaderLastPage(context: Context, zikirKey: String, mode: ReaderContentMode, pageIndex: Int, totalPages: Int = 1) {
    val safePage = pageIndex.coerceAtLeast(0)
    val safeTotal = totalPages.coerceAtLeast(1)
    val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
    val editor = prefs.edit()
        .putInt("reader_last_page_${zikirKey}_${mode.storageKey}", safePage)
        .putInt("reader_total_pages_${zikirKey}_${mode.storageKey}", safeTotal)
        .putBoolean("reader_has_visited_$zikirKey", true)
    if (prefs.getString("last_read_zikir_key", null) == zikirKey) {
        editor
            .putString("last_read_mode", mode.storageKey)
            .putInt("last_read_page", safePage)
            .putInt("last_read_total_pages", safeTotal)
            .putLong("last_read_timestamp", System.currentTimeMillis())
    }
    editor.apply()
    readerProgressRevision++
}

fun saveLastReadSession(
    context: Context,
    zikirKey: String,
    title: String,
    cardNumber: Int?,
    customZikirId: String?,
    mode: ReaderContentMode,
    currentPage: Int,
    totalPages: Int
) {
    val safePage = currentPage.coerceAtLeast(0)
    val safeTotal = totalPages.coerceAtLeast(1)
    AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        .edit()
        .putString("last_read_zikir_key", zikirKey)
        .putString("last_read_title", title)
        .putInt("last_read_card_number", cardNumber ?: -1)
        .putString("last_read_custom_zikir_id", customZikirId ?: "")
        .putString("last_read_mode", mode.storageKey)
        .putInt("last_read_page", safePage)
        .putInt("last_read_total_pages", safeTotal)
        .putLong("last_read_timestamp", System.currentTimeMillis())
        .apply()
    readerProgressRevision++
}

fun loadLastReadSession(context: Context): LastReadSession? {
    val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
    val zikirKey = prefs.getString("last_read_zikir_key", null)?.takeIf { it.isNotBlank() } ?: return null
    val title = prefs.getString("last_read_title", null)?.takeIf { it.isNotBlank() } ?: return null
    val cardNumRaw = prefs.getInt("last_read_card_number", -1)
    val cardNumber = if (cardNumRaw > 0) cardNumRaw else null
    val customZikirId = prefs.getString("last_read_custom_zikir_id", null)?.takeIf { it.isNotBlank() }
    if (cardNumber == null && customZikirId == null) return null
    val mode = ReaderContentMode.fromKey(prefs.getString("last_read_mode", ReaderContentMode.ARAPCA.storageKey))
    val totalPages = prefs.getInt("last_read_total_pages", 1).coerceAtLeast(1)
    val currentPage = prefs.getInt("last_read_page", 0).coerceIn(0, totalPages - 1)
    val timestamp = prefs.getLong("last_read_timestamp", 0L)
    return LastReadSession(
        zikirKey = zikirKey,
        title = title,
        cardNumber = cardNumber,
        customZikirId = customZikirId,
        mode = mode,
        currentPage = currentPage,
        totalPages = totalPages,
        timestamp = timestamp
    )
}

fun saveReadingBookmarkMeta(
    context: Context,
    zikirKey: String,
    mode: ReaderContentMode,
    pageIndex: Int,
    totalPages: Int
) {
    val safePage = pageIndex.coerceAtLeast(0)
    val safeTotal = totalPages.coerceAtLeast(1)
    AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        .edit()
        .putBoolean("reading_bookmark_active_$zikirKey", true)
        .putString("reading_bookmark_mode_$zikirKey", mode.storageKey)
        .putInt("reading_bookmark_page_$zikirKey", safePage)
        .putInt("reading_bookmark_total_pages_$zikirKey", safeTotal)
        .putBoolean("reader_has_visited_$zikirKey", true)
        .apply()
    readerProgressRevision++
}

fun clearReadingBookmarkMeta(context: Context, zikirKey: String) {
    AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        .edit()
        .remove("reading_bookmark_active_$zikirKey")
        .remove("reading_bookmark_mode_$zikirKey")
        .remove("reading_bookmark_page_$zikirKey")
        .remove("reading_bookmark_total_pages_$zikirKey")
        .apply()
    readerProgressRevision++
}

fun loadReaderProgressSnapshot(context: Context, zikirKey: String): ReaderProgressSnapshot {
    val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
    val liveBookmark = findReadingBookmarkForZikir(zikirKey)
    val hasBookmarkPref = prefs.getBoolean("reading_bookmark_active_$zikirKey", false)
    if (liveBookmark != null || (!UserAnnotationStore.hasLoadedOnce && hasBookmarkPref)) {
        val bmMode = liveBookmark?.mode ?: ReaderContentMode.fromKey(
            prefs.getString("reading_bookmark_mode_$zikirKey", loadReaderContentMode(context, zikirKey).storageKey)
        )
        val fallbackTotal = prefs.getInt("reader_total_pages_${zikirKey}_${bmMode.storageKey}", 1).coerceAtLeast(1)
        val bmTotal = prefs.getInt("reading_bookmark_total_pages_$zikirKey", fallbackTotal).coerceAtLeast(1)
        val fallbackPage = prefs.getInt("reader_last_page_${zikirKey}_${bmMode.storageKey}", 0).coerceAtLeast(0)
        val bmPage = prefs.getInt("reading_bookmark_page_$zikirKey", fallbackPage).coerceIn(0, bmTotal - 1)
        return ReaderProgressSnapshot(
            mode = bmMode,
            currentPage = bmPage,
            totalPages = bmTotal,
            hasVisited = true,
            hasWordBookmark = true
        )
    }

    val mode = loadReaderContentMode(context, zikirKey)
    val hasVisited = prefs.getBoolean("reader_has_visited_$zikirKey", false)
    val currentPage = prefs.getInt("reader_last_page_${zikirKey}_${mode.storageKey}", 0).coerceAtLeast(0)
    val totalPages = prefs.getInt("reader_total_pages_${zikirKey}_${mode.storageKey}", 1).coerceAtLeast(1)
    return ReaderProgressSnapshot(
        mode = mode,
        currentPage = currentPage.coerceAtMost(totalPages - 1),
        totalPages = totalPages,
        hasVisited = hasVisited,
        hasWordBookmark = false
    )
}

private val PARAGRAPH_SPLIT_REGEX = Regex("(?:\\r?\\n\\s*){2,}|(?:<br\\s*/?>\\s*){2,}", RegexOption.IGNORE_CASE)

private fun splitParagraphBlocks(raw: String): List<String> {
    if (raw.isBlank()) return emptyList()
    return raw.split(PARAGRAPH_SPLIT_REGEX)
        .map { it.trim() }
        .filter { it.isNotEmpty() }
}

private val LEADING_BOLD_WITH_BODY_REGEX = Regex(
    "^\\s*(?:<p[^>]*>\\s*)?<b>(.*?)</b>\\s*(?:<br\\s*/?>|\\r?\\n)+\\s*([\\s\\S]+?)\\s*(?:</p>\\s*)?$",
    RegexOption.IGNORE_CASE
)
private val STANDALONE_BOLD_HEADING_REGEX = Regex(
    "^\\s*(?:<p[^>]*>\\s*)?<b>(.*?)</b>\\s*(?:<br\\s*/?>|\\r?\\n)*\\s*(?:</p>\\s*)?$",
    RegexOption.IGNORE_CASE
)
private val LIST_NUMBER_PREFIX_REGEX = Regex("^\\s*\\d+(?:\\s*[–\\-]\\s*\\d+)?\\s*[.)](?:\\s|$)")

private fun isValidSectionHeadingText(innerHtml: String): Boolean {
    val plain = innerHtml
        .replace(HTML_TAG_STRIP_REGEX, "")
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")
        .trim()
    if (plain.isEmpty() || plain.length > 120) return false
    if (LIST_NUMBER_PREFIX_REGEX.containsMatchIn(plain)) return false
    if (plain.startsWith("(") && plain.endsWith(")")) return false
    if (plain.endsWith(":")) return false
    return true
}

internal data class SplitSectionHeadingResult(
    val headingHtml: String,
    val bodyHtml: String?
)

internal fun splitLeadingSectionHeading(rawHtml: String): SplitSectionHeadingResult? {
    val trimmed = rawHtml.trim()
    if (trimmed.isEmpty()) return null

    val withBodyMatch = LEADING_BOLD_WITH_BODY_REGEX.matchEntire(trimmed)
    if (withBodyMatch != null) {
        val headingInner = withBodyMatch.groupValues[1].trim()
        val body = withBodyMatch.groupValues[2].trim()
        if (body.isNotEmpty() && isValidSectionHeadingText(headingInner)) {
            val cleanInner = stripArabicHeadingColorTags(headingInner).trim()
            return SplitSectionHeadingResult(
                headingHtml = "<b>$cleanInner</b>",
                bodyHtml = body
            )
        }
    }

    val standaloneMatch = STANDALONE_BOLD_HEADING_REGEX.matchEntire(trimmed)
    if (standaloneMatch != null) {
        val headingInner = standaloneMatch.groupValues[1].trim()
        if (isValidSectionHeadingText(headingInner)) {
            val cleanInner = stripArabicHeadingColorTags(headingInner).trim()
            return SplitSectionHeadingResult(
                headingHtml = "<b>$cleanInner</b>",
                bodyHtml = null
            )
        }
    }

    return null
}

fun extractReaderPassages(
    zikirKey: String,
    arabicReading1: String,
    arabicReading2: String,
    turkishTranslation: String,
    virtuesAndSecrets: String
): List<ReaderPassageBlock> {
    val result = mutableListOf<ReaderPassageBlock>()

    val cleanedVirtues = normalizeVirtuesHtml(virtuesAndSecrets)
    val virtuesBlocks = if (cleanedVirtues.isNotEmpty()) parseVirtuesAndSecrets(cleanedVirtues) else emptyList()
    val firstArabicVirtueHtml = virtuesBlocks.firstNotNullOfOrNull { block ->
        when (block) {
            is VirtueBlock.Arabic -> block.html
            is VirtueBlock.Paragraph -> if (isPredominantlyArabic(block.html)) block.html else null
            else -> null
        }
    }
    val virtuesStartsWithArabicBesmele = firstArabicVirtueHtml != null &&
        ArabicSeparatorManager.containsBesmele(firstArabicVirtueHtml)

    val arabic1RawParagraphs = splitParagraphBlocks(arabicReading1)
    val arabic1Paragraphs = arabic1RawParagraphs.flatMap { para ->
        val split = splitArabicSegmentByBesmele(para)
        if (split.isNotEmpty()) split else listOf(para.replace("\r\n", "\n").replace("\n", "<br>"))
    }
    val arabic1IsRedundantDefaultBesmele = virtuesStartsWithArabicBesmele &&
        arabic1Paragraphs.isNotEmpty() &&
        arabic1Paragraphs.all { isStandaloneBesmeleText(it) }

    if (!arabic1IsRedundantDefaultBesmele) {
        arabic1Paragraphs.forEachIndexed { idx, para ->
            val paraWithBreaks = para.replace("\r\n", "\n").replace("\n", "<br>")
            val isHeading = ArabicSeparatorManager.isArabicSectionHeading(paraWithBreaks)
            val sourceForHtml = if (isHeading) stripArabicHeadingColorTags(paraWithBreaks) else paraWithBreaks
            val verse = "esma_${zikirKey}_arabic1_$idx"
            result.add(
                ReaderPassageBlock(
                    id = "arabic1_$idx",
                    verseId = verse,
                    baseVerseId = verse,
                    kind = PassageKind.ARABIC1,
                    displayHtml = getCachedProcessedArabicHtml(sourceForHtml),
                    sourceOrderIndex = idx,
                    isArabic = true,
                    isBesmele = !isHeading && isStandaloneBesmeleText(paraWithBreaks),
                    isArabicHeading = isHeading
                )
            )
        }
    }

    val arabic2Paragraphs = splitParagraphBlocks(arabicReading2)
    arabic2Paragraphs.forEachIndexed { idx, para ->
        val split = splitLeadingSectionHeading(para)
        if (split != null) {
            if (split.bodyHtml != null) {
                val headingVerse = "esma_${zikirKey}_arabic2_${idx}_heading"
                result.add(
                    ReaderPassageBlock(
                        id = "arabic2_${idx}_heading",
                        verseId = headingVerse,
                        baseVerseId = headingVerse,
                        kind = PassageKind.ARABIC2,
                        displayHtml = split.headingHtml,
                        sourceOrderIndex = idx,
                        isArabic = false,
                        isSectionHeading = true
                    )
                )
                val verse = "esma_${zikirKey}_arabic2_$idx"
                result.add(
                    ReaderPassageBlock(
                        id = "arabic2_$idx",
                        verseId = verse,
                        baseVerseId = verse,
                        kind = PassageKind.ARABIC2,
                        displayHtml = split.bodyHtml,
                        sourceOrderIndex = idx,
                        isArabic = false
                    )
                )
            } else {
                val verse = "esma_${zikirKey}_arabic2_$idx"
                result.add(
                    ReaderPassageBlock(
                        id = "arabic2_$idx",
                        verseId = verse,
                        baseVerseId = verse,
                        kind = PassageKind.ARABIC2,
                        displayHtml = split.headingHtml,
                        sourceOrderIndex = idx,
                        isArabic = false,
                        isSectionHeading = true
                    )
                )
            }
        } else {
            val verse = "esma_${zikirKey}_arabic2_$idx"
            result.add(
                ReaderPassageBlock(
                    id = "arabic2_$idx",
                    verseId = verse,
                    baseVerseId = verse,
                    kind = PassageKind.ARABIC2,
                    displayHtml = para,
                    sourceOrderIndex = idx,
                    isArabic = false
                )
            )
        }
    }

    val turkishParagraphs = splitParagraphBlocks(turkishTranslation)
    turkishParagraphs.forEachIndexed { idx, para ->
        val split = splitLeadingSectionHeading(para)
        if (split != null) {
            if (split.bodyHtml != null) {
                val headingVerse = "esma_${zikirKey}_turkish_${idx}_heading"
                result.add(
                    ReaderPassageBlock(
                        id = "turkish_${idx}_heading",
                        verseId = headingVerse,
                        baseVerseId = headingVerse,
                        kind = PassageKind.TURKISH,
                        displayHtml = split.headingHtml,
                        sourceOrderIndex = idx,
                        isArabic = false,
                        isSectionHeading = true
                    )
                )
                val verse = "esma_${zikirKey}_turkish_$idx"
                result.add(
                    ReaderPassageBlock(
                        id = "turkish_$idx",
                        verseId = verse,
                        baseVerseId = verse,
                        kind = PassageKind.TURKISH,
                        displayHtml = split.bodyHtml,
                        sourceOrderIndex = idx,
                        isArabic = false
                    )
                )
            } else {
                val verse = "esma_${zikirKey}_turkish_$idx"
                result.add(
                    ReaderPassageBlock(
                        id = "turkish_$idx",
                        verseId = verse,
                        baseVerseId = verse,
                        kind = PassageKind.TURKISH,
                        displayHtml = split.headingHtml,
                        sourceOrderIndex = idx,
                        isArabic = false,
                        isSectionHeading = true
                    )
                )
            }
        } else {
            val verse = "esma_${zikirKey}_turkish_$idx"
            result.add(
                ReaderPassageBlock(
                    id = "turkish_$idx",
                    verseId = verse,
                    baseVerseId = verse,
                    kind = PassageKind.TURKISH,
                    displayHtml = para,
                    sourceOrderIndex = idx,
                    isArabic = false
                )
            )
        }
    }

    var order = maxOf(arabic1Paragraphs.size, arabic2Paragraphs.size, turkishParagraphs.size)

    if (virtuesBlocks.isNotEmpty()) {
        virtuesBlocks.forEachIndexed { index, block ->
            if (block is VirtueBlock.Divider) return@forEachIndexed
            val currentIsArabic = block is VirtueBlock.Arabic ||
                (block is VirtueBlock.Paragraph && isPredominantlyArabic(block.html))

            when (block) {
                is VirtueBlock.Heading -> {
                    val cleanHeadingText = extractCleanHeadingText(block.html).uppercase(java.util.Locale("tr"))
                    val verse = "esma_${zikirKey}_virtue_heading_$index"
                    result.add(
                        ReaderPassageBlock(
                            id = "virtue_heading_$index",
                            verseId = verse,
                            baseVerseId = verse,
                            kind = PassageKind.VIRTUE_HEADING,
                            displayHtml = "<b><font color=\"#E53935\">$cleanHeadingText</font></b>",
                            sourceOrderIndex = order++,
                            isArabic = false
                        )
                    )
                }
                is VirtueBlock.Arabic -> {
                    val isHeading = ArabicSeparatorManager.isArabicSectionHeading(block.html)
                    val sourceForHtml = if (isHeading) stripArabicHeadingColorTags(block.html) else block.html
                    val verse = "esma_${zikirKey}_virtue_arabic_$index"
                    result.add(
                        ReaderPassageBlock(
                            id = "virtue_arabic_$index",
                            verseId = verse,
                            baseVerseId = verse,
                            kind = PassageKind.VIRTUE_ARABIC,
                            displayHtml = getCachedProcessedArabicHtml(sourceForHtml),
                            sourceOrderIndex = order++,
                            isArabic = true,
                            isBesmele = !isHeading && isStandaloneBesmeleText(block.html),
                            isArabicHeading = isHeading
                        )
                    )
                }
                is VirtueBlock.Transliteration -> {
                    val split = splitLeadingSectionHeading(block.html)
                    if (split != null) {
                        if (split.bodyHtml != null) {
                            val headingVerse = "esma_${zikirKey}_virtue_translit_${index}_heading"
                            result.add(
                                ReaderPassageBlock(
                                    id = "virtue_translit_${index}_heading",
                                    verseId = headingVerse,
                                    baseVerseId = headingVerse,
                                    kind = PassageKind.VIRTUE_TRANSLIT,
                                    displayHtml = split.headingHtml,
                                    sourceOrderIndex = order++,
                                    isArabic = false,
                                    isSectionHeading = true
                                )
                            )
                            val bodyClean = stripTags(split.bodyHtml).trim()
                            if (bodyClean.isNotEmpty()) {
                                val verse = "esma_${zikirKey}_virtue_translit_$index"
                                result.add(
                                    ReaderPassageBlock(
                                        id = "virtue_translit_$index",
                                        verseId = verse,
                                        baseVerseId = verse,
                                        kind = PassageKind.VIRTUE_TRANSLIT,
                                        displayHtml = bodyClean,
                                        sourceOrderIndex = order++,
                                        isArabic = false
                                    )
                                )
                            }
                        } else {
                            val verse = "esma_${zikirKey}_virtue_translit_$index"
                            result.add(
                                ReaderPassageBlock(
                                    id = "virtue_translit_$index",
                                    verseId = verse,
                                    baseVerseId = verse,
                                    kind = PassageKind.VIRTUE_TRANSLIT,
                                    displayHtml = split.headingHtml,
                                    sourceOrderIndex = order++,
                                    isArabic = false,
                                    isSectionHeading = true
                                )
                            )
                        }
                    } else {
                        val verse = "esma_${zikirKey}_virtue_translit_$index"
                        result.add(
                            ReaderPassageBlock(
                                id = "virtue_translit_$index",
                                verseId = verse,
                                baseVerseId = verse,
                                kind = PassageKind.VIRTUE_TRANSLIT,
                                displayHtml = stripTags(block.html).trim(),
                                sourceOrderIndex = order++,
                                isArabic = false
                            )
                        )
                    }
                }
                is VirtueBlock.Translation -> {
                    val verse = "esma_${zikirKey}_virtue_translation_$index"
                    result.add(
                        ReaderPassageBlock(
                            id = "virtue_translation_$index",
                            verseId = verse,
                            baseVerseId = verse,
                            kind = PassageKind.VIRTUE_TRANSLATION,
                            displayHtml = "<b>${stripTags(block.html).trim()}</b>",
                            sourceOrderIndex = order++,
                            isArabic = false
                        )
                    )
                }
                is VirtueBlock.Paragraph -> {
                    val isArabicHeadingBlock = currentIsArabic && ArabicSeparatorManager.isArabicSectionHeading(block.html)
                    if (currentIsArabic) {
                        val verse = "esma_${zikirKey}_virtue_paragraph_$index"
                        result.add(
                            ReaderPassageBlock(
                                id = "virtue_paragraph_$index",
                                verseId = verse,
                                baseVerseId = verse,
                                kind = PassageKind.VIRTUE_PARAGRAPH,
                                displayHtml = if (isArabicHeadingBlock) {
                                    getCachedProcessedArabicHtml(stripArabicHeadingColorTags(block.html))
                                } else {
                                    getCachedProcessedParagraphHtml(block.html)
                                },
                                sourceOrderIndex = order++,
                                isArabic = true,
                                isBesmele = !isArabicHeadingBlock && isStandaloneBesmeleText(block.html),
                                isArabicHeading = isArabicHeadingBlock
                            )
                        )
                    } else {
                        val split = splitLeadingSectionHeading(block.html)
                        if (split != null) {
                            if (split.bodyHtml != null) {
                                val headingVerse = "esma_${zikirKey}_virtue_paragraph_${index}_heading"
                                result.add(
                                    ReaderPassageBlock(
                                        id = "virtue_paragraph_${index}_heading",
                                        verseId = headingVerse,
                                        baseVerseId = headingVerse,
                                        kind = PassageKind.VIRTUE_PARAGRAPH,
                                        displayHtml = split.headingHtml,
                                        sourceOrderIndex = order++,
                                        isArabic = false,
                                        isSectionHeading = true
                                    )
                                )
                                val processedBody = getCachedProcessedParagraphHtml(split.bodyHtml)
                                if (processedBody.isNotBlank()) {
                                    val verse = "esma_${zikirKey}_virtue_paragraph_$index"
                                    result.add(
                                        ReaderPassageBlock(
                                            id = "virtue_paragraph_$index",
                                            verseId = verse,
                                            baseVerseId = verse,
                                            kind = PassageKind.VIRTUE_PARAGRAPH,
                                            displayHtml = processedBody,
                                            sourceOrderIndex = order++,
                                            isArabic = false
                                        )
                                    )
                                }
                            } else {
                                val verse = "esma_${zikirKey}_virtue_paragraph_$index"
                                result.add(
                                    ReaderPassageBlock(
                                        id = "virtue_paragraph_$index",
                                        verseId = verse,
                                        baseVerseId = verse,
                                        kind = PassageKind.VIRTUE_PARAGRAPH,
                                        displayHtml = split.headingHtml,
                                        sourceOrderIndex = order++,
                                        isArabic = false,
                                        isSectionHeading = true
                                    )
                                )
                            }
                        } else {
                            val verse = "esma_${zikirKey}_virtue_paragraph_$index"
                            result.add(
                                ReaderPassageBlock(
                                    id = "virtue_paragraph_$index",
                                    verseId = verse,
                                    baseVerseId = verse,
                                    kind = PassageKind.VIRTUE_PARAGRAPH,
                                    displayHtml = getCachedProcessedParagraphHtml(block.html),
                                    sourceOrderIndex = order++,
                                    isArabic = false
                                )
                            )
                        }
                    }
                }
                is VirtueBlock.Bibliography -> {
                    val verse = "esma_${zikirKey}_virtue_bib_$index"
                    result.add(
                        ReaderPassageBlock(
                            id = "virtue_bib_$index",
                            verseId = verse,
                            baseVerseId = verse,
                            kind = PassageKind.VIRTUE_BIBLIOGRAPHY,
                            displayHtml = getCachedProcessedParagraphHtml(block.html),
                            sourceOrderIndex = order++,
                            isArabic = false
                        )
                    )
                }
                VirtueBlock.Divider -> Unit
            }
        }
    }

    return recomputeContextualSpacing(deduplicateConsecutiveBesmeles(result))
}

private val HTML_TAG_STRIP_REGEX = Regex("<[^>]*>")
private val NON_LETTER_STRIP_REGEX = Regex("[^\\p{L}]")

private fun isStandaloneTranslitBesmele(raw: String): Boolean {
    val plain = raw.replace(HTML_TAG_STRIP_REGEX, "")
        .lowercase(java.util.Locale("tr"))
        .replace(NON_LETTER_STRIP_REGEX, "")
        .replace("â", "a")
        .replace("î", "i")
        .replace("û", "u")
    return plain == "bismillahirrahmanirrahim"
}

private fun isStandaloneTurkishBesmele(raw: String): Boolean {
    val plain = raw.replace(HTML_TAG_STRIP_REGEX, "")
        .lowercase(java.util.Locale("tr"))
        .replace(NON_LETTER_STRIP_REGEX, "")
        .replace("â", "a")
        .replace("î", "i")
        .replace("û", "u")
        .replace("ı", "i")
    return plain == "rahmanverahimolanallahinadiyla" ||
        plain == "rahmanverahimolanallahinismiyle" ||
        plain == "rahmanverahimolanallahinadiylabaslarim"
}

private fun deduplicateConsecutiveBesmeles(blocks: List<ReaderPassageBlock>): List<ReaderPassageBlock> {
    if (blocks.size < 2) return blocks
    val filtered = ArrayList<ReaderPassageBlock>(blocks.size)
    for (block in blocks) {
        val prev = filtered.lastOrNull()
        val duplicateArabicBesmele = prev != null && prev.isBesmele && block.isBesmele
        val duplicateTranslitBesmele = prev != null &&
            (prev.kind == PassageKind.ARABIC2 || prev.kind == PassageKind.VIRTUE_TRANSLIT) &&
            (block.kind == PassageKind.ARABIC2 || block.kind == PassageKind.VIRTUE_TRANSLIT) &&
            isStandaloneTranslitBesmele(prev.displayHtml) &&
            isStandaloneTranslitBesmele(block.displayHtml)
        val duplicateTurkishBesmele = prev != null &&
            !prev.isArabic && !block.isArabic &&
            (prev.kind == PassageKind.TURKISH || prev.kind == PassageKind.VIRTUE_TRANSLATION || prev.kind == PassageKind.VIRTUE_PARAGRAPH) &&
            (block.kind == PassageKind.TURKISH || block.kind == PassageKind.VIRTUE_TRANSLATION || block.kind == PassageKind.VIRTUE_PARAGRAPH) &&
            isStandaloneTurkishBesmele(prev.displayHtml) &&
            isStandaloneTurkishBesmele(block.displayHtml)
        if (duplicateArabicBesmele || duplicateTranslitBesmele || duplicateTurkishBesmele) {
            continue
        }
        filtered.add(block)
    }
    return filtered
}

private fun recomputeContextualSpacing(blocks: List<ReaderPassageBlock>): List<ReaderPassageBlock> {
    if (blocks.isEmpty()) return emptyList()
    return blocks.mapIndexed { idx, block ->
        val prev = blocks.getOrNull(idx - 1)
        val next = blocks.getOrNull(idx + 1)

        val topDp = when {
            idx == 0 -> 0
            block.isBesmele && prev != null && prev.isArabic -> 8
            block.isSectionHeading -> 6
            block.kind == PassageKind.TURKISH && prev?.kind == PassageKind.ARABIC2 -> 6
            else -> 0
        }

        val bottomDp = when {
            next == null -> 0
            block.isSectionHeading -> 4
            block.kind == PassageKind.VIRTUE_HEADING -> if (next.isArabic) 8 else 4
            block.isBesmele -> 8
            block.isArabic -> if (next.isBesmele) 6 else 8
            next.isSectionHeading -> 14
            block.kind == PassageKind.ARABIC2 || block.kind == PassageKind.VIRTUE_TRANSLIT -> {
                if (next.kind == PassageKind.TURKISH || next.kind == PassageKind.VIRTUE_TRANSLATION) 18 else 14
            }
            next.kind == PassageKind.VIRTUE_HEADING -> 21
            next.isArabic -> 12
            else -> 21
        }

        block.copy(topSpacingDp = topDp, bottomSpacingDp = bottomDp)
    }
}

private val REDUNDANT_TAB_HEADINGS = setOf(
    "İFTİTÂHU DELÂİLİ'L-HAYRÂT (BAŞLANGIÇ)",
    "İFTİTÂHU DELÂİLİ'L-HAYRÂT",
    "OKUNUŞU",
    "OKUNUSU",
    "OKUNUŞU (TRANSLİTERASYON)",
    "TÜRKÇE ANLAMI",
    "TURKCE ANLAMI",
    "ANLAMI",
    "MEÂLİ",
    "MEALI",
    "ARAPÇA",
    "ARAPCA",
    "ARAPÇA METİN",
    "ARAPCA METIN"
)

fun filterPassagesForMode(
    passages: List<ReaderPassageBlock>,
    mode: ReaderContentMode
): List<ReaderPassageBlock> {
    if (mode == ReaderContentMode.TUMU) return recomputeContextualSpacing(passages)

    fun matchesContent(block: ReaderPassageBlock): Boolean = when (mode) {
        ReaderContentMode.TUMU -> true
        ReaderContentMode.ARAPCA -> block.kind == PassageKind.ARABIC1 ||
            block.kind == PassageKind.VIRTUE_ARABIC ||
            (block.kind == PassageKind.VIRTUE_PARAGRAPH && block.isArabic)
        ReaderContentMode.OKUNUSU -> block.kind == PassageKind.ARABIC2 ||
            block.kind == PassageKind.VIRTUE_TRANSLIT
        ReaderContentMode.ANLAM -> block.kind == PassageKind.TURKISH ||
            block.kind == PassageKind.VIRTUE_TRANSLATION ||
            (block.kind == PassageKind.VIRTUE_PARAGRAPH && !block.isArabic) ||
            block.kind == PassageKind.VIRTUE_BIBLIOGRAPHY
    }

    // Include headings only if non-redundant and followed by matching content before the next heading
    val kept = mutableListOf<ReaderPassageBlock>()
    for (i in passages.indices) {
        val block = passages[i]
        if (block.kind == PassageKind.VIRTUE_HEADING) {
            val headingUpper = extractCleanHeadingText(block.displayHtml)
                .uppercase(java.util.Locale("tr"))
            if (REDUNDANT_TAB_HEADINGS.contains(headingUpper)) continue
            var hasBodyInSection = false
            for (j in (i + 1) until passages.size) {
                if (passages[j].kind == PassageKind.VIRTUE_HEADING) break
                if (matchesContent(passages[j])) {
                    hasBodyInSection = true
                    break
                }
            }
            if (hasBodyInSection) {
                kept.add(block)
            }
        } else if (matchesContent(block)) {
            kept.add(block)
        }
    }
    return recomputeContextualSpacing(deduplicateConsecutiveBesmeles(kept))
}

fun resolveArabicHeadingColor(themeColor: Color, fallbackColor: Color): Color {
    if (themeColor == Color.Unspecified) return fallbackColor
    if (ColorContrastHelper.calculateContrastRatio(themeColor, Color.White) >= 4.0f) {
        return themeColor
    }
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(themeColor.toArgb(), hsv)
    var step = 0
    while (step < 12 && hsv[2] > 0.18f) {
        hsv[2] = (hsv[2] * 0.86f).coerceAtLeast(0.18f)
        val candidate = Color(android.graphics.Color.HSVToColor(hsv))
        if (ColorContrastHelper.calculateContrastRatio(candidate, Color.White) >= 4.5f) {
            return candidate
        }
        step++
    }
    return Color(android.graphics.Color.HSVToColor(hsv))
}

fun buildBlockTextStyle(block: ReaderPassageBlock, config: ReaderStyleConfig): TextStyle {
    val nonArabicLetterSpacing = if (config.effectiveArabicLetterSpacingOffset != 0f) {
        config.effectiveArabicLetterSpacingOffset.sp
    } else {
        TextUnit.Unspecified
    }
    val minTurkishLineHeight = config.fontSizePx * 0.40f
    return when (block.kind) {
        PassageKind.ARABIC1 -> TextStyle(
            fontFamily = config.arabicFontFamily,
            fontWeight = if (block.isArabicHeading) FontWeight.Normal else FontWeight.Light,
            fontSize = (config.fontSizePx * 0.95f).sp,
            lineHeight = ((config.fontSizePx * 1.35f) + config.effectiveArabicLineSpacingOffset).coerceAtLeast(0f).sp,
            letterSpacing = config.effectiveArabicLetterSpacingOffset.sp,
            textAlign = if (block.isBesmele || block.isArabicHeading) TextAlign.Center else getArabicTextAlign(config.arabic1Align),
            textDirection = TextDirection.Rtl,
            color = if (block.isArabicHeading) resolveArabicHeadingColor(config.themeColor, config.arabicTextColor) else config.arabicTextColor
        )
        PassageKind.ARABIC2 -> TextStyle(
            fontFamily = config.turkishFontFamily,
            fontWeight = if (block.isSectionHeading) FontWeight.Bold else FontWeight.Normal,
            fontSize = (config.fontSizePx * if (block.isSectionHeading) 0.46f else 0.48f).sp,
            lineHeight = ((config.fontSizePx * 0.63f) + config.effectiveArabicLineSpacingOffset).coerceAtLeast(minTurkishLineHeight).sp,
            letterSpacing = nonArabicLetterSpacing,
            textAlign = if (block.isSectionHeading) TextAlign.Center else getTurkishTextAlign(config.arabic2Align),
            color = if (block.isSectionHeading) resolveArabicHeadingColor(config.themeColor, config.transliterationTextColor) else config.transliterationTextColor
        )
        PassageKind.TURKISH -> TextStyle(
            fontFamily = config.turkishFontFamily,
            fontWeight = if (block.isSectionHeading) FontWeight.Bold else FontWeight.Normal,
            fontSize = (config.fontSizePx * if (block.isSectionHeading) 0.46f else 0.45f).sp,
            lineHeight = ((config.fontSizePx * if (block.isSectionHeading) 0.63f else 0.6174f) + config.effectiveArabicLineSpacingOffset).coerceAtLeast(minTurkishLineHeight).sp,
            letterSpacing = nonArabicLetterSpacing,
            textAlign = if (block.isSectionHeading) TextAlign.Center else getTurkishTextAlign(config.turkishAlign),
            color = if (block.isSectionHeading) resolveArabicHeadingColor(config.themeColor, config.translationTextColor) else config.translationTextColor
        )
        PassageKind.VIRTUE_HEADING -> TextStyle(
            fontFamily = config.turkishFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (config.fontSizePx * 0.4158f).sp,
            lineHeight = ((config.fontSizePx * 0.5859f) + config.effectiveArabicLineSpacingOffset).coerceAtLeast(minTurkishLineHeight).sp,
            letterSpacing = nonArabicLetterSpacing,
            textAlign = getTurkishTextAlign(config.virtuesTrAlign)
        )
        PassageKind.VIRTUE_ARABIC -> TextStyle(
            fontFamily = config.arabicFontFamily,
            fontWeight = if (block.isArabicHeading) FontWeight.Normal else FontWeight.Light,
            fontSize = (config.fontSizePx * 0.95f).sp,
            lineHeight = ((config.fontSizePx * 1.35f) + config.effectiveArabicLineSpacingOffset).coerceAtLeast(0f).sp,
            letterSpacing = config.effectiveArabicLetterSpacingOffset.sp,
            textAlign = if (block.isBesmele || block.isArabicHeading) TextAlign.Center else getArabicTextAlign(config.virtuesArAlign),
            textDirection = TextDirection.Rtl,
            color = if (block.isArabicHeading) resolveArabicHeadingColor(config.themeColor, config.arabicTextColor) else config.arabicTextColor
        )
        PassageKind.VIRTUE_TRANSLIT -> TextStyle(
            fontFamily = config.turkishFontFamily,
            fontSize = (config.fontSizePx * if (block.isSectionHeading) 0.46f else 0.45f).sp,
            lineHeight = ((config.fontSizePx * if (block.isSectionHeading) 0.63f else 0.6174f) + config.effectiveArabicLineSpacingOffset).coerceAtLeast(minTurkishLineHeight).sp,
            letterSpacing = nonArabicLetterSpacing,
            fontWeight = if (block.isSectionHeading) FontWeight.Bold else FontWeight.Normal,
            textAlign = if (block.isSectionHeading) TextAlign.Center else getTurkishTextAlign(config.virtuesTrAlign),
            color = if (block.isSectionHeading) resolveArabicHeadingColor(config.themeColor, config.transliterationTextColor) else config.transliterationTextColor
        )
        PassageKind.VIRTUE_TRANSLATION -> TextStyle(
            fontFamily = config.turkishFontFamily,
            fontSize = (config.fontSizePx * if (block.isSectionHeading) 0.46f else 0.45f).sp,
            lineHeight = ((config.fontSizePx * if (block.isSectionHeading) 0.63f else 0.6174f) + config.effectiveArabicLineSpacingOffset).coerceAtLeast(minTurkishLineHeight).sp,
            letterSpacing = nonArabicLetterSpacing,
            fontWeight = FontWeight.Bold,
            textAlign = if (block.isSectionHeading) TextAlign.Center else getTurkishTextAlign(config.virtuesTrAlign),
            color = if (block.isSectionHeading) resolveArabicHeadingColor(config.themeColor, config.translationTextColor) else config.translationTextColor
        )
        PassageKind.VIRTUE_PARAGRAPH -> TextStyle(
            fontFamily = config.turkishFontFamily,
            fontWeight = if (block.isSectionHeading) FontWeight.Bold else FontWeight.Normal,
            fontSize = (config.fontSizePx * if (block.isSectionHeading) 0.46f else 0.42f).sp,
            lineHeight = ((config.fontSizePx * if (block.isSectionHeading) 0.63f else 0.5997f) + config.effectiveArabicLineSpacingOffset).coerceAtLeast(minTurkishLineHeight).sp,
            letterSpacing = nonArabicLetterSpacing,
            textAlign = if (block.isSectionHeading) TextAlign.Center else getTurkishTextAlign(config.virtuesTrAlign),
            color = if (block.isSectionHeading) resolveArabicHeadingColor(config.themeColor, config.paragraphTextColor) else config.paragraphTextColor
        )
        PassageKind.VIRTUE_BIBLIOGRAPHY -> TextStyle(
            fontFamily = config.turkishFontFamily,
            fontSize = (config.fontSizePx * 0.42f).sp,
            fontWeight = FontWeight.Normal,
            lineHeight = ((config.fontSizePx * 0.525f) + config.effectiveArabicLineSpacingOffset).coerceAtLeast(minTurkishLineHeight).sp,
            letterSpacing = nonArabicLetterSpacing,
            textAlign = getTurkishTextAlign(config.virtuesTrAlign),
            color = config.paragraphTextColor.copy(alpha = 0.85f)
        )
    }
}

private data class QueuedPassageItem(
    val block: ReaderPassageBlock,
    val annotated: AnnotatedString,
    val measuredHeightPx: Float,
    val lineCount: Int = 1
)

fun computeTargetPageLineCapacity(
    isArabicPage: Boolean,
    @Suppress("UNUSED_PARAMETER") fontSizePx: Int = 44,
    @Suppress("UNUSED_PARAMETER") effectiveArabicLineSpacingOffset: Int = 0
): Int {
    return if (isArabicPage) {
        DEFAULT_ARABIC_PAGE_LINE_CAPACITY
    } else {
        DEFAULT_TURKISH_PAGE_LINE_CAPACITY
    }
}

fun paginateReaderPassages(
    passages: List<ReaderPassageBlock>,
    textMeasurer: TextMeasurer,
    maxWidthPx: Int,
    maxHeightPx: Int,
    density: Density,
    styleConfig: ReaderStyleConfig,
    estimatedNotesFooterHeightPx: Int,
    includeNotes: Boolean = true,
    allowTrailingNotesPage: Boolean = true,
    alwaysTrailingNotesPage: Boolean = false
): List<BookReaderPage> {
    if (maxWidthPx <= 0 || maxHeightPx <= 0) {
        if (alwaysTrailingNotesPage && includeNotes && passages.isNotEmpty()) {
            return listOf(
                BookReaderPage(
                    pageIndex = 0,
                    blocks = passages,
                    requiresVerticalScroll = true,
                    includeNotesFooter = false,
                    isNotesOnlyPage = false
                ),
                BookReaderPage(
                    pageIndex = 1,
                    blocks = emptyList(),
                    requiresVerticalScroll = true,
                    includeNotesFooter = true,
                    isNotesOnlyPage = true
                )
            )
        }
        return listOf(
            BookReaderPage(
                pageIndex = 0,
                blocks = passages,
                requiresVerticalScroll = passages.isNotEmpty(),
                includeNotesFooter = includeNotes,
                isNotesOnlyPage = passages.isEmpty() && includeNotes
            )
        )
    }

    if (passages.isEmpty()) {
        return listOf(
            BookReaderPage(
                pageIndex = 0,
                blocks = emptyList(),
                requiresVerticalScroll = true,
                includeNotesFooter = includeNotes,
                isNotesOnlyPage = includeNotes
            )
        )
    }

    val itemGapPx = with(density) { 4.dp.toPx() }
    val safetyBufferPx = with(density) { 8.dp.toPx() }
    val usableHeightPx = (maxHeightPx - safetyBufferPx).coerceAtLeast(120f)
    val constraints = Constraints(maxWidth = maxWidthPx)

    // Paginate strictly against canonical reference typography & spacing so changing font size,
    // line spacing, or letter spacing reflows text inside each fixed page without altering total page count.
    val paginationStyleConfig = styleConfig.copy(
        fontSizePx = REFERENCE_PAGINATION_FONT_SIZE_PX,
        effectiveArabicLineSpacingOffset = 0,
        effectiveArabicLetterSpacingOffset = 0f
    )

    val arabicLineCapacity = computeTargetPageLineCapacity(
        isArabicPage = true,
        fontSizePx = paginationStyleConfig.fontSizePx,
        effectiveArabicLineSpacingOffset = paginationStyleConfig.effectiveArabicLineSpacingOffset
    )
    val turkishLineCapacity = computeTargetPageLineCapacity(
        isArabicPage = false,
        fontSizePx = paginationStyleConfig.fontSizePx
    )

    val workQueue = ArrayDeque<QueuedPassageItem>()
    for (block in passages) {
        val useArabicSeparators = (block.kind == PassageKind.ARABIC1 ||
            block.kind == PassageKind.VIRTUE_ARABIC ||
            block.kind == PassageKind.VIRTUE_PARAGRAPH ||
            block.kind == PassageKind.VIRTUE_BIBLIOGRAPHY) && !block.isArabicHeading && !block.isSectionHeading && !block.isBesmele

        val annotated = parseHtmlToAnnotatedString(
            html = block.displayHtml,
            overrideStyle = if (useArabicSeparators) styleConfig.separatorStyle else null,
            overrideSize = if (useArabicSeparators) styleConfig.separatorSize else null,
            overrideColorId = if (useArabicSeparators) styleConfig.separatorColorId else null
        )
        if (annotated.isEmpty()) continue
        workQueue.addLast(
            QueuedPassageItem(
                block = block.copy(precomputedAnnotatedString = annotated),
                annotated = annotated,
                measuredHeightPx = -1f,
                lineCount = 1
            )
        )
    }

    if (workQueue.isEmpty()) {
        return listOf(
            BookReaderPage(
                pageIndex = 0,
                blocks = emptyList(),
                requiresVerticalScroll = true,
                includeNotesFooter = includeNotes,
                isNotesOnlyPage = includeNotes
            )
        )
    }

    val pages = mutableListOf<BookReaderPage>()
    val currentPageItems = mutableListOf<QueuedPassageItem>()
    var currentHeightPx = 0f
    var currentPageLineCount = 0
    var splitCounter = 0

    fun flushCurrentPage(forceVerticalScroll: Boolean = false) {
        if (currentPageItems.isEmpty()) return
        val normalized = currentPageItems.mapIndexed { idx, item ->
            when {
                idx == 0 && idx == currentPageItems.lastIndex ->
                    item.block.copy(topSpacingDp = 0, bottomSpacingDp = 0, precomputedAnnotatedString = item.annotated)
                idx == 0 ->
                    item.block.copy(topSpacingDp = 0, precomputedAnnotatedString = item.annotated)
                idx == currentPageItems.lastIndex ->
                    item.block.copy(bottomSpacingDp = 0, precomputedAnnotatedString = item.annotated)
                else ->
                    item.block.copy(precomputedAnnotatedString = item.annotated)
            }
        }
        pages.add(
            BookReaderPage(
                pageIndex = pages.size,
                blocks = normalized,
                requiresVerticalScroll = forceVerticalScroll || currentHeightPx > usableHeightPx
            )
        )
        currentPageItems.clear()
        currentHeightPx = 0f
        currentPageLineCount = 0
    }

    fun recomputeCurrentMetrics() {
        var h = 0f
        var lines = 0
        currentPageItems.forEachIndexed { idx, item ->
            val gap = if (idx == 0) 0f else itemGapPx
            val top = if (idx == 0) 0f else with(density) { item.block.topSpacingDp.dp.toPx() }
            val bot = with(density) { item.block.bottomSpacingDp.dp.toPx() }
            h += gap + top + item.measuredHeightPx + bot
            lines += item.lineCount
        }
        currentHeightPx = h
        currentPageLineCount = lines
    }

    fun pullOrphanGlueBackToQueue() {
        // Keep trailing Besmele, ArabicHeading, SectionHeading and/or VirtueHeading attached to the body block starting the next page
        var pulled = false
        while (currentPageItems.size > 1) {
            val last = currentPageItems.last()
            if (last.block.isBesmele || last.block.isArabicHeading || last.block.isSectionHeading || last.block.kind == PassageKind.VIRTUE_HEADING) {
                currentPageItems.removeAt(currentPageItems.lastIndex)
                workQueue.addFirst(last)
                pulled = true
            } else {
                break
            }
        }
        if (pulled) {
            recomputeCurrentMetrics()
        }
    }

    val headingDividerExtraPx = with(density) { 17.dp.toPx() }

    while (workQueue.isNotEmpty()) {
        val item = workQueue.removeFirst()
        val block = item.block
        val annotated = item.annotated
        if (annotated.isEmpty()) continue

        val style = buildBlockTextStyle(block, paginationStyleConfig)
        val layoutResult = textMeasurer.measure(
            text = annotated,
            style = style,
            constraints = constraints
        )
        val measuredTextHeight = layoutResult.size.height.toFloat() + if (block.isArabicHeading || block.isSectionHeading) headingDividerExtraPx else 0f
        val blockLineCount = layoutResult.lineCount.coerceAtLeast(1)

        val pageLineCapacity = if (block.isArabic || currentPageItems.any { it.block.isArabic }) {
            arabicLineCapacity
        } else {
            turkishLineCapacity
        }
        val remainingLineCapacity = (pageLineCapacity - currentPageLineCount).coerceAtLeast(0)

        val effectiveTopDp = if (currentPageItems.isEmpty()) 0 else block.topSpacingDp
        val effectiveTopPx = with(density) { effectiveTopDp.dp.toPx() }
        val bottomPx = with(density) { block.bottomSpacingDp.dp.toPx() }
        val gapPx = if (currentPageItems.isEmpty()) 0f else itemGapPx
        val heightWithBottomPx = gapPx + effectiveTopPx + measuredTextHeight + bottomPx

        val isGlueBlock = block.kind == PassageKind.VIRTUE_HEADING || block.isBesmele || block.isArabicHeading || block.isSectionHeading

        // 1. Paginate strictly by line capacity (pages scroll vertically when taller than viewport)
        if (blockLineCount <= remainingLineCapacity) {
            // Keep Besmele / Heading attached to at least 1 following body line
            if (isGlueBlock && workQueue.isNotEmpty() && currentPageItems.isNotEmpty()) {
                val linesLeftAfterGlue = remainingLineCapacity - blockLineCount
                if (linesLeftAfterGlue < 1) {
                    workQueue.addFirst(item)
                    pullOrphanGlueBackToQueue()
                    flushCurrentPage()
                    continue
                }
            }
            val addedItem = QueuedPassageItem(
                block = block.copy(topSpacingDp = effectiveTopDp, precomputedAnnotatedString = annotated),
                annotated = annotated,
                measuredHeightPx = measuredTextHeight,
                lineCount = blockLineCount
            )
            currentPageItems.add(addedItem)
            currentHeightPx += heightWithBottomPx
            currentPageLineCount += blockLineCount
            continue
        }

        // 2. Exceeds remaining line capacity -> split cleanly at exact line boundary!
        val fitLines = remainingLineCapacity
        val canSplitHere = !isGlueBlock &&
            layoutResult.lineCount > 1 &&
            fitLines in 1 until layoutResult.lineCount &&
            (currentPageItems.isEmpty() || fitLines >= 2)

        if (canSplitHere) {
            // Avoid leaving a lonely 1-line widow at the top of the next page when 3+ lines fit here
            val adjustedFitLines = if ((layoutResult.lineCount - fitLines) == 1 && fitLines >= 3) {
                fitLines - 1
            } else {
                fitLines
            }
            val prefixEnd = layoutResult.getLineEnd(adjustedFitLines - 1, visibleEnd = true)
                .coerceIn(1, annotated.length)
            var nextStart = layoutResult.getLineStart(adjustedFitLines).coerceIn(0, annotated.length)
            while (nextStart < annotated.length && annotated.text[nextStart].isWhitespace()) {
                nextStart++
            }
            if (nextStart <= 0) {
                nextStart = prefixEnd
            }

            if (prefixEnd in 1..annotated.length && nextStart in 1 until annotated.length) {
                val prefixAnnotated = annotated.subSequence(0, prefixEnd)
                val prefixLayout = textMeasurer.measure(
                    text = prefixAnnotated,
                    style = style,
                    constraints = constraints
                )
                val prefixHeight = prefixLayout.size.height.toFloat()
                currentPageItems.add(
                    QueuedPassageItem(
                        block = block.copy(
                            topSpacingDp = effectiveTopDp,
                            bottomSpacingDp = 0,
                            precomputedAnnotatedString = prefixAnnotated
                        ),
                        annotated = prefixAnnotated,
                        measuredHeightPx = prefixHeight,
                        lineCount = prefixLayout.lineCount.coerceAtLeast(1)
                    )
                )
                currentHeightPx += gapPx + effectiveTopPx + prefixHeight
                flushCurrentPage()

                splitCounter++
                val remAnnotated = annotated.subSequence(nextStart, annotated.length)
                workQueue.addFirst(
                    QueuedPassageItem(
                        block = block.copy(
                            id = "${block.id}_part_$splitCounter",
                            verseId = "${block.baseVerseId}_part_$splitCounter",
                            topSpacingDp = 0,
                            precomputedAnnotatedString = remAnnotated
                        ),
                        annotated = remAnnotated,
                        measuredHeightPx = -1f,
                        lineCount = 1
                    )
                )
                continue
            }
        }

        // 3. Cannot split cleanly on the current page (e.g. only 1 line slot left or glue block) -> start next page
        if (currentPageItems.isNotEmpty()) {
            workQueue.addFirst(item)
            pullOrphanGlueBackToQueue()
            flushCurrentPage()
        } else {
            // Single un-splittable block (1 line or glue)
            pages.add(
                BookReaderPage(
                    pageIndex = pages.size,
                    blocks = listOf(block.copy(topSpacingDp = 0, bottomSpacingDp = 0, precomputedAnnotatedString = annotated)),
                    requiresVerticalScroll = measuredTextHeight > usableHeightPx
                )
            )
        }
    }

    // Flush any remaining items & attach BENİM NOTUM footer cleanly
    if (alwaysTrailingNotesPage) {
        flushCurrentPage()
        if (includeNotes) {
            pages.add(
                BookReaderPage(
                    pageIndex = pages.size,
                    blocks = emptyList(),
                    requiresVerticalScroll = true,
                    includeNotesFooter = true,
                    isNotesOnlyPage = true
                )
            )
        }
    } else if (currentPageItems.isNotEmpty()) {
        val fitsNotesInline = includeNotes && estimatedNotesFooterHeightPx > 0 &&
            (currentHeightPx + itemGapPx + estimatedNotesFooterHeightPx) <= usableHeightPx

        if (fitsNotesInline) {
            val normalized = currentPageItems.mapIndexed { idx, item ->
                when {
                    idx == 0 -> item.block.copy(topSpacingDp = 0, precomputedAnnotatedString = item.annotated)
                    else -> item.block.copy(precomputedAnnotatedString = item.annotated)
                }
            }
            pages.add(
                BookReaderPage(
                    pageIndex = pages.size,
                    blocks = normalized,
                    requiresVerticalScroll = false,
                    includeNotesFooter = true
                )
            )
        } else if (includeNotes && !allowTrailingNotesPage) {
            val normalized = currentPageItems.mapIndexed { idx, item ->
                when {
                    idx == 0 -> item.block.copy(topSpacingDp = 0, precomputedAnnotatedString = item.annotated)
                    else -> item.block.copy(precomputedAnnotatedString = item.annotated)
                }
            }
            pages.add(
                BookReaderPage(
                    pageIndex = pages.size,
                    blocks = normalized,
                    requiresVerticalScroll = true,
                    includeNotesFooter = true
                )
            )
        } else {
            flushCurrentPage()
            if (includeNotes) {
                pages.add(
                    BookReaderPage(
                        pageIndex = pages.size,
                        blocks = emptyList(),
                        requiresVerticalScroll = true,
                        includeNotesFooter = true,
                        isNotesOnlyPage = true
                    )
                )
            }
        }
    } else if (pages.isNotEmpty() && includeNotes) {
        if (!allowTrailingNotesPage) {
            val lastIdx = pages.lastIndex
            pages[lastIdx] = pages[lastIdx].copy(
                requiresVerticalScroll = true,
                includeNotesFooter = true
            )
        } else {
            pages.add(
                BookReaderPage(
                    pageIndex = pages.size,
                    blocks = emptyList(),
                    requiresVerticalScroll = true,
                    includeNotesFooter = true,
                    isNotesOnlyPage = true
                )
            )
        }
    }

    return pages.mapIndexed { idx, page ->
        page.copy(pageIndex = idx)
    }
}

fun findPageForAnchorBlock(
    pages: List<BookReaderPage>,
    anchorSourceOrderIndex: Int,
    anchorVerseId: String?
): Int {
    if (pages.isEmpty()) return 0
    if (!anchorVerseId.isNullOrEmpty()) {
        val exactIdx = pages.indexOfFirst { page ->
            page.blocks.any { it.baseVerseId == anchorVerseId || it.verseId == anchorVerseId }
        }
        if (exactIdx != -1) return exactIdx
    }
    val nearestIdx = pages.indexOfFirst { page ->
        page.blocks.any { it.sourceOrderIndex >= anchorSourceOrderIndex }
    }
    if (nearestIdx != -1) return nearestIdx
    return 0
}

private val PART_SUFFIX_REGEX = Regex("_part_\\d+$")

fun findPageIndexForBookmark(
    pages: List<BookReaderPage>,
    bookmark: ReadingBookmarkInfo
): Int {
    if (pages.isEmpty()) return -1
    val exactIdx = pages.indexOfFirst { page ->
        page.blocks.any { it.verseId == bookmark.verseId }
    }
    if (exactIdx != -1) return exactIdx

    val baseId = bookmark.verseId.replace(PART_SUFFIX_REGEX, "")
    val baseIdx = pages.indexOfFirst { page ->
        page.blocks.any { it.baseVerseId == baseId || it.verseId == baseId }
    }
    return baseIdx
}
