package com.example.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dream.DreamSymbolMatch
import com.example.dream.DreamSymbolRepository
import com.example.dream.DreamSymbolSearchEngine
import com.example.ui.screens.AddOrEditDreamSymbolDialog
import com.example.ui.screens.DreamSymbolDetailDialog
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.ui.theme.VarelaFontFamily
import kotlinx.coroutines.launch
import java.util.Locale

private val readerSearchHtmlRegex = Regex("<[^>]*>")
private val readerSearchHarakatRegex = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")
private val readerSearchAlifRegex = Regex("[إأٱآ]")
private val readerSearchSpaceRegex = Regex("\\s+")
private val readerSearchPartSuffixRegex = Regex("_part_\\d+$")

internal fun stripHtmlForInReaderSearch(raw: String): String {
    if (raw.isEmpty()) return ""
    return raw.replace(readerSearchHtmlRegex, " ")
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace(readerSearchSpaceRegex, " ")
        .trim()
}

internal fun normalizeForInReaderSearch(raw: String): String {
    val plain = stripHtmlForInReaderSearch(raw)
    if (plain.isEmpty()) return ""
    val arabicCleaned = plain
        .replace(readerSearchHarakatRegex, "")
        .replace(readerSearchAlifRegex, "ا")
        .replace('ة', 'ه')
        .replace('ى', 'ي')
        .replace('ئ', 'ي')
        .replace('ؤ', 'و')
        .lowercase(Locale("tr", "TR"))

    val sb = StringBuilder(arabicCleaned.length)
    var lastWasSpace = false
    for (ch in arabicCleaned) {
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
            else -> ch
        }
        val isWordChar = mapped.isLetterOrDigit()
        if (isWordChar) {
            sb.append(mapped)
            lastWasSpace = false
        } else if (!lastWasSpace && sb.isNotEmpty()) {
            sb.append(' ')
            lastWasSpace = true
        }
    }
    return sb.toString().trim()
}

enum class InReaderSearchCategory(val label: String) {
    ALL("Tümü"),
    ARAPCA("Arapça"),
    OKUNUSU("Okunuşu"),
    ANLAM("Anlam"),
    BENIM_NOTUM("Benim Notum")
}

data class InReaderSearchMatch(
    val targetMode: ReaderContentMode,
    val pageIndex: Int,
    val snippet: String,
    val isArabic: Boolean,
    val category: InReaderSearchCategory = when (targetMode) {
        ReaderContentMode.ARAPCA -> InReaderSearchCategory.ARAPCA
        ReaderContentMode.OKUNUSU -> InReaderSearchCategory.OKUNUSU
        ReaderContentMode.ANLAM -> InReaderSearchCategory.ANLAM
        ReaderContentMode.TUMU -> InReaderSearchCategory.ALL
    },
    val badgeText: String = "${targetMode.label} · s. ${pageIndex + 1}",
    val matchRank: Int = 0
)

private fun inReaderTokenMatches(normText: String, token: String): Boolean {
    if (normText.isBlank() || token.isBlank()) return false
    return if (token.all { it.isDigit() } || token.length < 2) {
        normText.split(' ').any { it == token }
    } else {
        normText.contains(token)
    }
}

private fun evaluateInReaderQueryMatch(normText: String, normQuery: String, queryTokens: List<String>): Int {
    if (normText.isBlank() || normQuery.isBlank()) return 0
    if (normQuery.length == 1 && normQuery[0].isDigit()) {
        return if (normText.split(' ').any { it == normQuery }) 2 else 0
    }
    if (normText.contains(normQuery)) return 2
    if (queryTokens.size > 1 && queryTokens.all { inReaderTokenMatches(normText, it) }) return 1
    return 0
}

private fun findApproximateMatchCharIndex(rawPlain: String, normQuery: String): Int {
    if (rawPlain.isBlank() || normQuery.isBlank()) return 0
    val firstToken = normQuery.split(' ').firstOrNull { it.isNotBlank() } ?: normQuery
    val words = rawPlain.split(' ')
    var cursor = 0
    for (word in words) {
        if (word.isNotBlank()) {
            val normWord = normalizeForInReaderSearch(word)
            if (normWord.contains(firstToken) || (firstToken.length >= 3 && normWord.startsWith(firstToken.take(3)))) {
                return cursor
            }
        }
        cursor += word.length + 1
    }
    return 0
}

internal fun buildCenteredInReaderSnippet(rawPlain: String, normQuery: String, maxLen: Int = 135): String {
    val clean = rawPlain.trim()
    if (clean.length <= maxLen) return clean
    val matchIdx = findApproximateMatchCharIndex(clean, normQuery)
    if (matchIdx <= maxLen / 2) {
        return clean.take(maxLen - 3).trimEnd() + "..."
    }
    var start = (matchIdx - maxLen / 3).coerceAtLeast(0)
    if (start > 0) {
        val nextSpace = clean.indexOf(' ', start)
        if (nextSpace in start until (start + 16).coerceAtMost(clean.length)) {
            start = nextSpace + 1
        }
    }
    val end = (start + maxLen - 6).coerceAtMost(clean.length)
    val core = clean.substring(start, end).trim()
    val prefix = if (start > 0) "..." else ""
    val suffix = if (end < clean.length) "..." else ""
    return "$prefix$core$suffix"
}

internal fun buildInReaderSearchMatches(
    query: String,
    zikirKey: String,
    activeMode: ReaderContentMode,
    pagesByMode: Map<ReaderContentMode, List<BookReaderPage>>,
    allPassages: List<ReaderPassageBlock>,
    userNoteText: String,
    annotations: List<UserAnnotation>,
    maxTotalResults: Int = 100
): List<InReaderSearchMatch> {
    val normQuery = normalizeForInReaderSearch(query)
    val isValidQuery = normQuery.length >= 2 || (normQuery.length == 1 && normQuery[0].isDigit())
    if (!isValidQuery) return emptyList()

    val queryTokens = normQuery.split(' ').filter { it.isNotBlank() }
    val found = mutableListOf<InReaderSearchMatch>()

    val modePriority = listOf(
        activeMode,
        ReaderContentMode.ARAPCA,
        ReaderContentMode.OKUNUSU,
        ReaderContentMode.ANLAM
    ).filter { it != ReaderContentMode.TUMU }.distinct()

    // 1. Bölüm sonundaki "Benim Notum" (userNoteText)
    if (userNoteText.isNotBlank()) {
        val normNote = normalizeForInReaderSearch(userNoteText)
        val rank = evaluateInReaderQueryMatch(normNote, normQuery, queryTokens)
        if (rank > 0) {
            val activePages = pagesByMode[activeMode].orEmpty()
            val notesPageIdx = activePages.indexOfLast { it.includeNotesFooter }
                .takeIf { it >= 0 }
                ?: (activePages.size - 1).coerceAtLeast(0)
            found.add(
                InReaderSearchMatch(
                    targetMode = activeMode,
                    pageIndex = notesPageIdx,
                    snippet = buildCenteredInReaderSnippet(stripHtmlForInReaderSearch(userNoteText), normQuery),
                    isArabic = false,
                    category = InReaderSearchCategory.BENIM_NOTUM,
                    badgeText = "Benim Notum · s. ${notesPageIdx + 1}",
                    matchRank = rank
                )
            )
        }
    }

    // 2. Kısımlardaki kelime / paragraf notları (UserAnnotation.note — Arapça, Okunuşu, Anlam)
    for (ann in annotations) {
        val noteRaw = ann.note?.trim().orEmpty()
        if (noteRaw.isEmpty()) continue
        val baseVerseId = ann.verseId.replace(readerSearchPartSuffixRegex, "")
        val annZikirKey = extractZikirKeyFromVerseId(ann.verseId)
        val belongsToSection = (zikirKey.isNotBlank() && annZikirKey == zikirKey) ||
            allPassages.any { it.verseId == ann.verseId || it.baseVerseId == baseVerseId }
        if (!belongsToSection) continue

        val normAnnNote = normalizeForInReaderSearch(noteRaw)
        val rank = evaluateInReaderQueryMatch(normAnnNote, normQuery, queryTokens)
        if (rank <= 0) continue

        var resolvedMode: ReaderContentMode? = null
        var resolvedPageIdx = 0
        for (candidateMode in modePriority) {
            val modePages = pagesByMode[candidateMode].orEmpty()
            val exactPageIdx = modePages.indexOfFirst { page ->
                page.blocks.any { it.verseId == ann.verseId }
            }
            if (exactPageIdx >= 0) {
                resolvedMode = candidateMode
                resolvedPageIdx = exactPageIdx
                break
            }
            val basePageIdx = modePages.indexOfFirst { page ->
                page.blocks.any { it.baseVerseId == baseVerseId || it.verseId == baseVerseId }
            }
            if (basePageIdx >= 0) {
                resolvedMode = candidateMode
                resolvedPageIdx = basePageIdx
                break
            }
        }
        val finalMode = resolvedMode ?: run {
            val passage = allPassages.firstOrNull { it.verseId == ann.verseId || it.baseVerseId == baseVerseId }
            when (passage?.kind) {
                PassageKind.ARABIC1, PassageKind.VIRTUE_ARABIC -> ReaderContentMode.ARAPCA
                PassageKind.ARABIC2, PassageKind.VIRTUE_TRANSLIT -> ReaderContentMode.OKUNUSU
                PassageKind.TURKISH, PassageKind.VIRTUE_TRANSLATION, PassageKind.VIRTUE_BIBLIOGRAPHY -> ReaderContentMode.ANLAM
                PassageKind.VIRTUE_PARAGRAPH -> if (passage.isArabic) ReaderContentMode.ARAPCA else ReaderContentMode.ANLAM
                else -> activeMode
            }
        }
        found.add(
            InReaderSearchMatch(
                targetMode = finalMode,
                pageIndex = resolvedPageIdx,
                snippet = buildCenteredInReaderSnippet(stripHtmlForInReaderSearch(noteRaw), normQuery),
                isArabic = false,
                category = InReaderSearchCategory.BENIM_NOTUM,
                badgeText = "Notum · ${finalMode.label} · s. ${resolvedPageIdx + 1}",
                matchRank = rank
            )
        )
        if (found.size >= maxTotalResults) break
    }

    // 3. Arapça, Okunuşu ve Anlamı okuma sayfaları
    for (mode in modePriority) {
        if (found.size >= maxTotalResults) break
        val modePages = pagesByMode[mode].orEmpty()
        if (modePages.isEmpty()) continue
        val category = when (mode) {
            ReaderContentMode.ARAPCA -> InReaderSearchCategory.ARAPCA
            ReaderContentMode.OKUNUSU -> InReaderSearchCategory.OKUNUSU
            ReaderContentMode.ANLAM -> InReaderSearchCategory.ANLAM
            ReaderContentMode.TUMU -> InReaderSearchCategory.ALL
        }
        val perPageCount = mutableMapOf<Int, Int>()
        for (page in modePages) {
            for (block in page.blocks) {
                val rawPlain = stripHtmlForInReaderSearch(block.displayHtml)
                if (rawPlain.isBlank()) continue
                val normText = normalizeForInReaderSearch(block.displayHtml)
                val rank = evaluateInReaderQueryMatch(normText, normQuery, queryTokens)
                if (rank > 0) {
                    val count = perPageCount[page.pageIndex] ?: 0
                    if (count < 2) {
                        perPageCount[page.pageIndex] = count + 1
                        found.add(
                            InReaderSearchMatch(
                                targetMode = mode,
                                pageIndex = page.pageIndex,
                                snippet = buildCenteredInReaderSnippet(rawPlain, normQuery),
                                isArabic = block.isArabic,
                                category = category,
                                badgeText = "${mode.label} · s. ${page.pageIndex + 1}",
                                matchRank = rank
                            )
                        )
                    }
                    if (found.size >= maxTotalResults) break
                }
            }
            if (found.size >= maxTotalResults) break
        }
    }

    return found.sortedWith(
        compareByDescending<InReaderSearchMatch> { it.matchRank }
            .thenBy { match ->
                when {
                    match.category == InReaderSearchCategory.BENIM_NOTUM -> 0
                    match.targetMode == activeMode -> 1
                    match.targetMode == ReaderContentMode.ARAPCA -> 2
                    match.targetMode == ReaderContentMode.OKUNUSU -> 3
                    else -> 4
                }
            }
            .thenBy { it.pageIndex }
    )
}

@Composable
fun GoToPageDialog(
    currentPage: Int,
    totalPages: Int,
    themeColor: Color,
    onSelectPage: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val safeTotal = totalPages.coerceAtLeast(1)
    val initialHumanPage = (currentPage + 1).coerceIn(1, safeTotal)

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val portraitWidth = minOf(configuration.screenWidthDp, configuration.screenHeightDp).dp
    val contentWidth = portraitWidth - 8.dp
    val cubeHeight = if (isLandscape) {
        (contentWidth - 42.dp) / 7f
    } else {
        42.dp
    }

    val pageRows = remember(safeTotal) {
        (1..safeTotal).chunked(7)
    }
    val initialRowIndex = remember(initialHumanPage) {
        ((initialHumanPage - 1) / 7).coerceAtLeast(0)
    }
    val gridListState = rememberLazyListState(initialFirstVisibleItemIndex = initialRowIndex)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .testTag("go_to_page_dialog"),
            shape = RoundedCornerShape(22.dp),
            color = Color.White,
            shadowElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = themeColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sayfaya Git",
                        style = TextStyle(
                            fontFamily = VarelaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = themeColor
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(Color(0xFFDC2626))
                            .clickable(onClick = onDismiss)
                            .testTag("go_to_page_close"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Kapat",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Text(
                    text = "Mevcut konum: Sayfa $initialHumanPage / $safeTotal",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = Color(0xFF64748B)
                    ),
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                LazyColumn(
                    state = gridListState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .testTag("go_to_page_grid"),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(pageRows) { rowPages ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (colIdx in 0 until 7) {
                                val pageNum = rowPages.getOrNull(colIdx)
                                if (pageNum != null) {
                                    val isSelected = pageNum == initialHumanPage
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 3.dp)
                                            .height(cubeHeight)
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) themeColor else Color.Transparent,
                                                shape = RoundedCornerShape(5.dp)
                                            )
                                            .padding(3.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(
                                                if (isSelected) themeColor else themeColor.copy(alpha = 0.08f)
                                            )
                                            .border(
                                                width = if (isSelected) 0.dp else 0.8.dp,
                                                color = if (isSelected) Color.Transparent else themeColor.copy(alpha = 0.22f),
                                                shape = RoundedCornerShape(5.dp)
                                            )
                                            .clickable {
                                                onSelectPage(pageNum - 1)
                                                onDismiss()
                                            }
                                            .testTag("go_to_page_cube_$pageNum"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = pageNum.toString(),
                                            style = TextStyle(
                                                fontFamily = FontFamily.Default,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = if (pageNum >= 100) 11.5.sp else 13.sp,
                                                color = if (isSelected) Color.White else Color(0xFF0F172A)
                                            ),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                } else {
                                    Spacer(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 3.dp)
                                            .height(cubeHeight)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InReaderSearchDialog(
    sectionTitle: String,
    pages: List<BookReaderPage>,
    contentMode: ReaderContentMode,
    themeColor: Color,
    onSelectPage: (Int) -> Unit = {},
    onDismiss: () -> Unit,
    zikirKey: String = "",
    allPassages: List<ReaderPassageBlock> = emptyList(),
    hasBeenEdited: Boolean = true,
    styleConfig: ReaderStyleConfig? = null,
    paginationWidthPx: Int = 0,
    paginationHeightPx: Int = 0,
    userNoteText: String = "",
    onSelectSearchResult: ((ReaderContentMode, Int) -> Unit)? = null
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(InReaderSearchCategory.ALL) }
    var showSymbolsOnly by remember(query) { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val dreamRepository = remember(context) { DreamSymbolRepository.getInstance(context) }
    val allDreamSymbols by dreamRepository.symbolsState.collectAsStateWithLifecycle()
    var selectedDreamSymbolId by remember { mutableStateOf<String?>(null) }
    var editingDreamSymbolId by remember { mutableStateOf<String?>(null) }
    var isAddDreamSymbolOpen by remember { mutableStateOf(false) }
    var addDreamInitialName by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {}
    }

    val pagesByMode = remember(
        zikirKey,
        contentMode,
        pages,
        allPassages,
        hasBeenEdited,
        styleConfig,
        paginationWidthPx,
        paginationHeightPx
    ) {
        val result = linkedMapOf<ReaderContentMode, List<BookReaderPage>>()
        result[contentMode] = pages
        val allModes = listOf(
            ReaderContentMode.ARAPCA,
            ReaderContentMode.OKUNUSU,
            ReaderContentMode.ANLAM
        )
        val paginationStyleConfig = styleConfig?.copy(
            fontSizePx = REFERENCE_PAGINATION_FONT_SIZE_PX,
            effectiveArabicLineSpacingOffset = 0,
            effectiveArabicLetterSpacingOffset = 0f
        )
        for (mode in allModes) {
            if (mode == contentMode) continue
            val modePassages = filterPassagesForMode(allPassages, mode)
            if (modePassages.isEmpty()) {
                result[mode] = emptyList()
                continue
            }
            result[mode] = if (paginationStyleConfig != null && hasBeenEdited) {
                paginateReaderPassages(
                    passages = modePassages,
                    textMeasurer = textMeasurer,
                    maxWidthPx = paginationWidthPx,
                    maxHeightPx = paginationHeightPx,
                    density = density,
                    styleConfig = paginationStyleConfig,
                    estimatedNotesFooterHeightPx = 0,
                    includeNotes = true,
                    allowTrailingNotesPage = true,
                    alwaysTrailingNotesPage = true
                )
            } else {
                listOf(
                    BookReaderPage(
                        pageIndex = 0,
                        blocks = modePassages,
                        includeNotesFooter = true,
                        isNotesOnlyPage = false
                    )
                )
            }
        }
        result
    }

    val annotationsSnapshot = globalUserAnnotations.toList()

    val allMatches = remember(query, zikirKey, contentMode, pagesByMode, allPassages, userNoteText, annotationsSnapshot) {
        buildInReaderSearchMatches(
            query = query,
            zikirKey = zikirKey,
            activeMode = contentMode,
            pagesByMode = pagesByMode,
            allPassages = allPassages,
            userNoteText = userNoteText,
            annotations = annotationsSnapshot
        )
    }

    LaunchedEffect(query) {
        selectedCategory = InReaderSearchCategory.ALL
    }

    val filteredMatches = remember(allMatches, selectedCategory) {
        if (selectedCategory == InReaderSearchCategory.ALL) {
            allMatches
        } else {
            allMatches.filter { it.category == selectedCategory }
        }
    }

    val availableCategories = remember(allMatches) {
        if (allMatches.isEmpty()) {
            emptyList()
        } else {
            buildList {
                add(InReaderSearchCategory.ALL to allMatches.size)
                listOf(
                    InReaderSearchCategory.ARAPCA,
                    InReaderSearchCategory.OKUNUSU,
                    InReaderSearchCategory.ANLAM,
                    InReaderSearchCategory.BENIM_NOTUM
                ).forEach { cat ->
                    val count = allMatches.count { it.category == cat }
                    if (count > 0) add(cat to count)
                }
            }
        }
    }

    val symbolMatches = remember(query, allDreamSymbols) {
        if (query.trim().length >= 2) {
            DreamSymbolSearchEngine.search(query, allDreamSymbols)
        } else {
            emptyList()
        }
    }

    val activeDreamDetail = remember(allDreamSymbols, selectedDreamSymbolId) {
        selectedDreamSymbolId?.let { id -> allDreamSymbols.firstOrNull { it.id == id } }
    }
    val activeDreamEditing = remember(allDreamSymbols, editingDreamSymbolId) {
        editingDreamSymbolId?.let { id -> allDreamSymbols.firstOrNull { it.id == id } }
    }

    if (activeDreamDetail != null) {
        DreamSymbolDetailDialog(
            symbol = activeDreamDetail,
            themeColor = themeColor,
            onToggleFavorite = { sym ->
                coroutineScope.launch { dreamRepository.toggleFavorite(sym) }
            },
            onSavePersonalMeaning = { sym, meaning ->
                coroutineScope.launch { dreamRepository.savePersonalMeaning(sym, meaning) }
            },
            onEditCustomSymbol = if (activeDreamDetail.isCustom) {
                { sym ->
                    selectedDreamSymbolId = null
                    editingDreamSymbolId = sym.id
                    isAddDreamSymbolOpen = true
                }
            } else null,
            onDeleteCustomSymbol = if (activeDreamDetail.isCustom) {
                { sym ->
                    coroutineScope.launch { dreamRepository.deleteCustomSymbol(sym.id) }
                    selectedDreamSymbolId = null
                }
            } else null,
            onDismiss = { selectedDreamSymbolId = null }
        )
    }

    if (isAddDreamSymbolOpen) {
        AddOrEditDreamSymbolDialog(
            initialName = if (activeDreamEditing == null) addDreamInitialName else "",
            editingSymbol = activeDreamEditing,
            themeColor = themeColor,
            onSave = { name, catId, aliases, general, personal ->
                coroutineScope.launch {
                    if (activeDreamEditing != null) {
                        dreamRepository.updateCustomSymbol(
                            symbol = activeDreamEditing,
                            name = name,
                            categoryId = catId,
                            aliases = aliases,
                            generalMeaning = general,
                            personalMeaning = personal
                        )
                    } else {
                        val created = dreamRepository.addCustomSymbol(
                            name = name,
                            categoryId = catId,
                            aliases = aliases,
                            generalMeaning = general,
                            personalMeaning = personal
                        )
                        selectedDreamSymbolId = created.id
                    }
                    isAddDreamSymbolOpen = false
                    editingDreamSymbolId = null
                    addDreamInitialName = ""
                }
            },
            onDismiss = {
                isAddDreamSymbolOpen = false
                editingDreamSymbolId = null
                addDreamInitialName = ""
            }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 28.dp)
                .testTag("in_reader_search_dialog"),
            shape = RoundedCornerShape(22.dp),
            color = Color.White,
            shadowElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 260.dp, max = 580.dp)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = themeColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Arama ve İşaret Rehberi",
                            style = TextStyle(
                                fontFamily = VarelaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = themeColor
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$sectionTitle · Metin, Notlar ve Kayıtlı İfadeler",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 12.sp,
                                color = Color(0xFF64748B)
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(Color(0xFFDC2626))
                            .clickable(onClick = onDismiss)
                            .testTag("in_reader_search_close"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Kapat",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text("İşaret, okunuş, anlam veya notlarda ara...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = themeColor
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Temizle",
                                tint = Color(0xFF64748B),
                                modifier = Modifier.clickable { query = "" }
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = themeColor,
                        cursorColor = themeColor
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .testTag("in_reader_search_input")
                )

                val normQuery = normalizeForInReaderSearch(query)
                val isValidQuery = normQuery.length >= 2 || (normQuery.length == 1 && normQuery[0].isDigit())
                when {
                    !isValidQuery -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Metin, not veya kayıtlı ifadelerde aramak için en az 2 karakter yazın.",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontSize = 13.5.sp,
                                    color = Color(0xFF64748B)
                                )
                            )
                        }
                    }
                    allMatches.isEmpty() && symbolMatches.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Bu bölümde ve işaret veritabanında eşleşen sonuç bulunamadı.",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF64748B)
                                )
                            )
                            OutlinedButton(
                                onClick = {
                                    editingDreamSymbolId = null
                                    addDreamInitialName = query.trim()
                                    isAddDreamSymbolOpen = true
                                },
                                border = BorderStroke(1.dp, themeColor.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("in_reader_search_add_symbol_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = null,
                                    tint = themeColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "\"${query.trim().take(24)}\" İşaretini Ekle",
                                    color = themeColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    allMatches.isEmpty() && symbolMatches.isNotEmpty() -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${symbolMatches.size} kayıt bulundu",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = themeColor
                                )
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = themeColor.copy(alpha = 0.10f),
                                modifier = Modifier
                                    .clickable {
                                        editingDreamSymbolId = null
                                        addDreamInitialName = query.trim()
                                        isAddDreamSymbolOpen = true
                                    }
                                    .testTag("in_reader_search_add_symbol_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = null,
                                        tint = themeColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Yeni Ekle",
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = themeColor
                                        )
                                    )
                                }
                            }
                        }
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .testTag("in_reader_symbol_results_list"),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(symbolMatches, key = { "in_reader_sym_${it.symbol.id}" }) { match ->
                                InReaderDreamSymbolMatchCard(
                                    match = match,
                                    themeColor = themeColor,
                                    onClick = { selectedDreamSymbolId = match.symbol.id }
                                )
                            }
                        }
                    }
                    else -> {
                        if (availableCategories.size > 1 || symbolMatches.isNotEmpty()) {
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(availableCategories) { (category, count) ->
                                    val isSelected = !showSymbolsOnly && selectedCategory == category
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (isSelected) themeColor else themeColor.copy(alpha = 0.08f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) themeColor else themeColor.copy(alpha = 0.22f)
                                        ),
                                        modifier = Modifier
                                            .clickable {
                                                showSymbolsOnly = false
                                                selectedCategory = category
                                            }
                                            .testTag("in_reader_search_filter_${category.name.lowercase()}")
                                    ) {
                                        Text(
                                            text = "${category.label} ($count)",
                                            style = TextStyle(
                                                fontFamily = FontFamily.Default,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 12.sp,
                                                color = if (isSelected) Color.White else themeColor
                                            ),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                                if (symbolMatches.isNotEmpty()) {
                                    item(key = "symbols_chip") {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (showSymbolsOnly) themeColor else themeColor.copy(alpha = 0.08f),
                                            border = BorderStroke(
                                                1.dp,
                                                if (showSymbolsOnly) themeColor else themeColor.copy(alpha = 0.22f)
                                            ),
                                            modifier = Modifier
                                                .clickable { showSymbolsOnly = true }
                                                .testTag("in_reader_search_filter_symbols")
                                        ) {
                                            Text(
                                                text = "İşaretler (${symbolMatches.size})",
                                                style = TextStyle(
                                                    fontFamily = FontFamily.Default,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 12.sp,
                                                    color = if (showSymbolsOnly) Color.White else themeColor
                                                ),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (showSymbolsOnly && symbolMatches.isNotEmpty()) {
                            Text(
                                text = "${symbolMatches.size} kayıt bulundu",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = themeColor
                                )
                            )
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f, fill = false)
                                    .testTag("in_reader_symbol_results_list"),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(symbolMatches, key = { "in_reader_sym_tab_${it.symbol.id}" }) { match ->
                                    InReaderDreamSymbolMatchCard(
                                        match = match,
                                        themeColor = themeColor,
                                        onClick = { selectedDreamSymbolId = match.symbol.id }
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "${filteredMatches.size} eşleşme bulundu",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = themeColor
                                )
                            )
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f, fill = false),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(filteredMatches.indices.toList()) { idx ->
                                    val match = filteredMatches[idx]
                                    val baseTag = "in_reader_search_result_${match.targetMode.storageKey}_${match.pageIndex}"
                                    val priorOccurrences = (0 until idx).count { prevIdx ->
                                        val prev = filteredMatches[prevIdx]
                                        prev.targetMode == match.targetMode && prev.pageIndex == match.pageIndex
                                    }
                                    val itemTag = if (priorOccurrences == 0) baseTag else "${baseTag}_$priorOccurrences"

                                    val isNoteBadge = match.category == InReaderSearchCategory.BENIM_NOTUM
                                    val badgeBg = if (isNoteBadge) {
                                        Color(0xFF0F766E).copy(alpha = 0.12f)
                                    } else {
                                        themeColor.copy(alpha = 0.12f)
                                    }
                                    val badgeFg = if (isNoteBadge) Color(0xFF0F766E) else themeColor

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFFF8FAFC),
                                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                if (onSelectSearchResult != null) {
                                                    onSelectSearchResult(match.targetMode, match.pageIndex)
                                                } else {
                                                    onSelectPage(match.pageIndex)
                                                }
                                                onDismiss()
                                            }
                                            .testTag(itemTag)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(badgeBg)
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = match.badgeText,
                                                    style = TextStyle(
                                                        fontFamily = FontFamily.Default,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.5.sp,
                                                        color = badgeFg
                                                    )
                                                )
                                            }
                                            Text(
                                                text = match.snippet,
                                                style = TextStyle(
                                                    fontFamily = FontFamily.Default,
                                                    fontSize = 13.5.sp,
                                                    color = Color(0xFF1E293B),
                                                    textDirection = if (match.isArabic) TextDirection.Rtl else TextDirection.Ltr
                                                ),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InReaderDreamSymbolMatchCard(
    match: DreamSymbolMatch,
    themeColor: Color,
    onClick: () -> Unit
) {
    val symbol = match.symbol
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(
            1.dp,
            if (symbol.personalMeaning.isNotBlank()) themeColor.copy(alpha = 0.35f) else Color(0xFFE2E8F0)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("in_reader_symbol_result_${symbol.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(symbol.category.accentColor.copy(alpha = 0.13f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = symbol.category.shortTitle,
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = symbol.category.accentColor
                        )
                    )
                }
                Text(
                    text = symbol.name,
                    style = TextStyle(
                        fontFamily = VarelaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = Color(0xFF0F172A)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
            if (symbol.personalMeaning.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = themeColor,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Kişisel: ${symbol.personalMeaning}",
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = themeColor
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = symbol.generalMeaning,
                style = TextStyle(
                    fontFamily = LocalTurkishFontFamily.current,
                    fontSize = 12.5.sp,
                    color = Color(0xFF475569)
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
