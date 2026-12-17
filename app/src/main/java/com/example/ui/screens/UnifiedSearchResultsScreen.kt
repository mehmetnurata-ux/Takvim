package com.example.ui.screens

import android.content.res.Configuration
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.dream.DreamSymbolMatch
import com.example.dream.DreamSymbolRepository
import com.example.dream.DreamSymbolSearchEngine
import com.example.ui.components.ArabicSeparatorManager
import com.example.ui.components.ReaderProgressSnapshot
import com.example.ui.components.loadReaderProgressSnapshot
import com.example.ui.components.readerProgressRevision
import com.example.ui.theme.LocalArabicFontFamily
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VarelaFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

private val htmlRegex = Regex("<[^>]*>")
private const val CARD_BESMELE_TEXT = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ"

sealed interface UnifiedSearchResult {
    data class CoreEsma(val cardNumber: Int) : UnifiedSearchResult
    data class CustomZikirResult(
        val categoryType: String, // "records" or "memorization"
        val category: CategoryItem,
        val zikir: CustomZikir
    ) : UnifiedSearchResult
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun UnifiedSearchResultsScreen(
    searchResults: List<UnifiedSearchResult>,
    searchQuery: String = "",
    cardViewMode: String,
    fullCardStyle: String,
    cardColorId: String,
    isMixedColors: Boolean,
    themeColor: Color,
    isLoading: Boolean = false,
    onCoreEsmaClick: (Int) -> Unit,
    onCustomZikirClick: (String, CategoryItem, CustomZikir) -> Unit,
    onCoreEsmaResumeClick: (Int, ReaderProgressSnapshot) -> Unit = { cardNum, _ -> onCoreEsmaClick(cardNum) },
    onCustomZikirResumeClick: (String, CategoryItem, CustomZikir, ReaderProgressSnapshot) -> Unit = { type, cat, z, _ ->
        onCustomZikirClick(type, cat, z)
    },
    onSuggestionClick: (String) -> Unit = {},
    onClearSearch: () -> Unit = {},
    onScrollStateChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val topBarEstimatedHeight = statusBarHeight + 56.dp

    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val activeCardViewMode = if (isLandscape) "full" else cardViewMode
    val activeFullCardStyle = if (isLandscape) "style_1" else fullCardStyle

    val dreamRepository = remember(context) { DreamSymbolRepository.getInstance(context) }
    val allDreamSymbols by dreamRepository.symbolsState.collectAsStateWithLifecycle()
    val dreamCoroutineScope = rememberCoroutineScope()
    var selectedDreamSymbolId by rememberSaveable { mutableStateOf<String?>(null) }
    var editingDreamSymbolId by rememberSaveable { mutableStateOf<String?>(null) }
    var isAddDreamSymbolOpen by rememberSaveable { mutableStateOf(false) }
    var addDreamSymbolInitialName by rememberSaveable { mutableStateOf("") }

    val dreamSymbolMatches = remember(searchQuery, allDreamSymbols) {
        if (searchQuery.isBlank()) {
            emptyList()
        } else {
            DreamSymbolSearchEngine.search(searchQuery, allDreamSymbols)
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
                dreamCoroutineScope.launch { dreamRepository.toggleFavorite(sym) }
            },
            onSavePersonalMeaning = { sym, meaning ->
                dreamCoroutineScope.launch { dreamRepository.savePersonalMeaning(sym, meaning) }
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
                    dreamCoroutineScope.launch { dreamRepository.deleteCustomSymbol(sym.id) }
                    selectedDreamSymbolId = null
                }
            } else null,
            onDismiss = { selectedDreamSymbolId = null }
        )
    }

    if (isAddDreamSymbolOpen) {
        AddOrEditDreamSymbolDialog(
            initialName = if (activeDreamEditing == null) addDreamSymbolInitialName else "",
            editingSymbol = activeDreamEditing,
            themeColor = themeColor,
            onSave = { name, catId, aliases, general, personal ->
                dreamCoroutineScope.launch {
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
                    addDreamSymbolInitialName = ""
                }
            },
            onDismiss = {
                isAddDreamSymbolOpen = false
                editingDreamSymbolId = null
                addDreamSymbolInitialName = ""
            }
        )
    }

    val todayHizbCardNumber = remember {
        if (ZikirDataStore.CORE_CARD_COUNT > 0) DailyVirdHatimManager.getTodayHizb().cardNumber else -1
    }
    val completedHizbCards = if (ZikirDataStore.CORE_CARD_COUNT > 0) {
        DailyVirdHatimManager.completedHizbCards
    } else {
        emptySet()
    }

    if (searchResults.isEmpty() && dreamSymbolMatches.isNotEmpty()) {
        val symbolListState = rememberLazyListState()
        val isSymbolListScrolled by remember {
            derivedStateOf {
                symbolListState.firstVisibleItemIndex > 0 || symbolListState.firstVisibleItemScrollOffset > 0
            }
        }
        LaunchedEffect(isSymbolListScrolled) {
            onScrollStateChange(isSymbolListScrolled)
        }

        val bottomNavInset = com.example.ui.components.LocalBottomNavOverlayHeight.current
        LazyColumn(
            state = symbolListState,
            modifier = modifier
                .fillMaxSize()
                .filterBackground()
                .testTag("unified_search_dream_symbols_list"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = topBarEstimatedHeight + 8.dp,
                bottom = 96.dp + bottomNavInset
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "dream_search_summary_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = themeColor.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, themeColor.copy(alpha = 0.22f)),
                        modifier = Modifier.testTag("unified_search_dream_count_pill")
                    ) {
                        Text(
                            text = "${dreamSymbolMatches.size} işaret bulundu",
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = themeColor
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        onClick = {
                            editingDreamSymbolId = null
                            addDreamSymbolInitialName = searchQuery.trim()
                            isAddDreamSymbolOpen = true
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = themeColor,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("unified_search_add_symbol_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Yeni İşaret Ekle",
                                style = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                            )
                        }
                    }
                }
            }
            items(
                items = dreamSymbolMatches,
                key = { "dream_match_${it.symbol.id}" },
                contentType = { "dream_symbol_card" }
            ) { match ->
                DreamSymbolListCard(
                    match = match,
                    showMatchBadge = true,
                    themeColor = themeColor,
                    onClick = { selectedDreamSymbolId = match.symbol.id },
                    onToggleFavorite = {
                        dreamCoroutineScope.launch { dreamRepository.toggleFavorite(match.symbol) }
                    }
                )
            }
        }
        return
    }

    if (searchResults.isEmpty()) {
        LaunchedEffect(Unit) {
            onScrollStateChange(false)
        }
        val bottomNavInset = com.example.ui.components.LocalBottomNavOverlayHeight.current
        Box(
            modifier = modifier
                .fillMaxSize()
                .filterBackground()
                .padding(top = topBarEstimatedHeight, start = 24.dp, end = 24.dp, bottom = 32.dp + bottomNavInset)
                .testTag("unified_search_empty_state"),
            contentAlignment = Alignment.Center
        ) {
            if (!isLoading) {
                val quickSuggestions = emptyList<String>()
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(themeColor.copy(alpha = 0.10f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = themeColor,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Text(
                        text = "Eşleşen sonuç bulunamadı",
                        style = TextStyle(
                            fontFamily = VarelaFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        ),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (searchQuery.isNotBlank()) {
                            "\"${searchQuery.trim()}\" için işaretlerde, kayıtlarda veya notlarda eşleşme bulunamadı."
                        } else {
                            "Aramak istediğiniz kelimeyi yazın."
                        },
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp,
                            color = Color(0xFF64748B)
                        ),
                        textAlign = TextAlign.Center
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    ) {
                        quickSuggestions.forEach { suggestion ->
                            Surface(
                                onClick = { onSuggestionClick(suggestion) },
                                shape = RoundedCornerShape(999.dp),
                                color = themeColor.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, themeColor.copy(alpha = 0.25f)),
                                modifier = Modifier.testTag("unified_search_suggestion_$suggestion")
                            ) {
                                Text(
                                    text = suggestion,
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = themeColor
                                    ),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                    if (searchQuery.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                editingDreamSymbolId = null
                                addDreamSymbolInitialName = searchQuery.trim()
                                isAddDreamSymbolOpen = true
                            },
                            border = BorderStroke(1.dp, themeColor.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("unified_search_add_missing_symbol_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                tint = themeColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "\"${searchQuery.trim().take(24)}\" İşaretini Ekle",
                                style = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = themeColor
                                )
                            )
                        }
                        Surface(
                            onClick = onClearSearch,
                            shape = RoundedCornerShape(12.dp),
                            color = themeColor,
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .testTag("unified_search_clear_btn")
                        ) {
                            Text(
                                text = "Aramayı Temizle",
                                style = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                ),
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }
        return
    }

    if (activeCardViewMode == "16_9") {
        val initialListIndex = remember(searchQuery) {
            SearchNavigationStore.getScrollIndex(searchQuery)
        }
        val initialListOffset = remember(searchQuery) {
            SearchNavigationStore.getScrollOffset(searchQuery)
        }
        val listState = rememberLazyListState(
            initialFirstVisibleItemIndex = initialListIndex,
            initialFirstVisibleItemScrollOffset = initialListOffset
        )
        val isScrolledAwayFromTop by remember {
            derivedStateOf {
                listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 4
            }
        }

        LaunchedEffect(isScrolledAwayFromTop) {
            onScrollStateChange(isScrolledAwayFromTop)
        }

        LaunchedEffect(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset) {
            SearchNavigationStore.saveScrollPosition(
                searchQuery,
                listState.firstVisibleItemIndex,
                listState.firstVisibleItemScrollOffset
            )
        }

        var lastObservedQuery by remember { mutableStateOf(searchQuery.trim()) }
        LaunchedEffect(searchQuery) {
            val trimmed = searchQuery.trim()
            if (trimmed != lastObservedQuery) {
                lastObservedQuery = trimmed
                SearchNavigationStore.onQueryChanged(trimmed)
                if (searchResults.isNotEmpty()) {
                    try {
                        listState.scrollToItem(0, 0)
                    } catch (_: Exception) {
                    }
                }
            }
        }

        val bottomNavInset = com.example.ui.components.LocalBottomNavOverlayHeight.current
        LazyColumn(
            state = listState,
            modifier = modifier
                .fillMaxSize()
                .filterBackground()
                .testTag("unified_search_column_16_9"),
            contentPadding = PaddingValues(
                start = 0.dp,
                end = 0.dp,
                top = topBarEstimatedHeight + 6.dp,
                bottom = 80.dp + bottomNavInset
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "unified_search_summary_header", contentType = "search_summary") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = themeColor.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, themeColor.copy(alpha = 0.22f)),
                        modifier = Modifier.testTag("unified_search_count_pill")
                    ) {
                        Text(
                            text = "${searchResults.size} sonuç bulundu",
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = themeColor
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }
            if (dreamSymbolMatches.isNotEmpty()) {
                item(key = "unified_search_dream_strip", contentType = "dream_symbol_strip") {
                    SearchDreamSymbolStrip(
                        matches = dreamSymbolMatches,
                        themeColor = themeColor,
                        onSymbolClick = { selectedDreamSymbolId = it.symbol.id },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
            items(
                count = searchResults.size,
                key = { index ->
                    when (val res = searchResults[index]) {
                        is UnifiedSearchResult.CoreEsma -> "core_${res.cardNumber}"
                        is UnifiedSearchResult.CustomZikirResult -> "custom_${res.categoryType}_${res.category.id}_${res.zikir.id}"
                    }
                },
                contentType = { index ->
                    when (searchResults[index]) {
                        is UnifiedSearchResult.CoreEsma -> "core_16_9"
                        is UnifiedSearchResult.CustomZikirResult -> "custom_16_9"
                    }
                }
            ) { index ->
                val item = searchResults[index]
                val cardAccentColor = getCardBackgroundColor(
                    index = index,
                    isMixedColors = isMixedColors,
                    cardColorId = cardColorId
                )
                when (item) {
                    is UnifiedSearchResult.CoreEsma -> {
                        val cardNumber = item.cardNumber
                        val zikirData = ZikirDataStore.getData(cardNumber)
                        val customTitle = zikirData.title
                        val rawTitle = customTitle.takeIf { !it.isNullOrBlank() } ?: "${ZikirDataStore.getTurkishOrdinal(cardNumber)} Bölüm"
                        val displayTitle = remember(rawTitle) { rawTitle.replace(htmlRegex, "").trim() }
                        val short169Subtitle = remember(zikirData.cardSubtitle) {
                            zikirData.cardSubtitle?.replace(htmlRegex, "")?.trim().orEmpty()
                        }
                        val isTodayHizb = cardNumber == todayHizbCardNumber
                        val isHatimDone = completedHizbCards.contains(cardNumber)
                        val cardProgressRev = readerProgressRevision
                        val cardProgress = remember(cardNumber, cardProgressRev) {
                            loadReaderProgressSnapshot(context, cardNumber.toString())
                        }
                        val showResumePill = cardProgress.hasWordBookmark

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clickable {
                                    SearchNavigationStore.saveClickedIndex(searchQuery, index)
                                    onCoreEsmaClick(cardNumber)
                                }
                                .testTag("unified_search_core_16_9_$cardNumber"),
                            shape = RoundedCornerShape(0.dp),
                            colors = CardDefaults.cardColors(containerColor = cardAccentColor),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(cardAccentColor)
                            ) {
                                val hasSearchCore169Cover = ElementVisibilityManager.showCustomCoverImages && !zikirData.coverImageUri169.isNullOrBlank()
                                if (hasSearchCore169Cover) {
                                    AsyncImage(
                                        model = zikirData.coverImageUri169,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                CardVisualDepthOverlay(
                                    hasCoverImage = hasSearchCore169Cover,
                                    cornerRadius = 0.dp
                                )

                                if (isTodayHizb || isHatimDone) {
                                    HomeCardStatusBadge(
                                        isTodayHizb = isTodayHizb,
                                        isHatimCompleted = isHatimDone,
                                        compact = true,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(10.dp)
                                            .testTag("unified_search_core_16_9_status_$cardNumber")
                                    )
                                }

                                if (showResumePill) {
                                    CardResumeButton(
                                        progress = cardProgress,
                                        compact = true,
                                        onClick = {
                                            SearchNavigationStore.saveClickedIndex(searchQuery, index)
                                            onCoreEsmaResumeClick(cardNumber, cardProgress)
                                        },
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(8.dp)
                                            .testTag("unified_search_core_16_9_resume_$cardNumber")
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(
                                            start = 10.dp,
                                            end = if (showResumePill) 152.dp else 10.dp,
                                            bottom = 8.dp
                                        ),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    if (ElementVisibilityManager.show169Counter) {
                                        Text(
                                            text = String.format("%02d", cardNumber),
                                            style = TextStyle(
                                                fontFamily = FontFamily.SansSerif,
                                                fontWeight = FontWeight.ExtraLight,
                                                fontSize = 46.sp,
                                                lineHeight = 46.sp,
                                                letterSpacing = (-1).sp,
                                                color = Color.White
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                    }
                                    if (ElementVisibilityManager.show169Text) {
                                        Text(
                                            text = displayTitle,
                                            style = TextStyle(
                                                fontFamily = LocalTurkishFontFamily.current,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = Color.White
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (short169Subtitle.isNotEmpty() && ElementVisibilityManager.show169TurkishMeaning) {
                                        Text(
                                            text = short169Subtitle,
                                            style = TextStyle(
                                                fontFamily = LocalTurkishFontFamily.current,
                                                fontWeight = FontWeight.Normal,
                                                fontSize = 11.sp,
                                                color = Color.White.copy(alpha = 0.85f)
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                    is UnifiedSearchResult.CustomZikirResult -> {
                        val zikir = item.zikir
                        val rawDisplayTitle = if (zikir.title.isNotBlank()) zikir.title else "${index + 1}. Not"
                        val displayTitle = remember(rawDisplayTitle) { rawDisplayTitle.replace(htmlRegex, "").trim() }
                        val customNumText = remember(zikir.customNumber) {
                            zikir.customNumber?.trim()?.toIntOrNull()?.let { String.format("%02d", it) } ?: zikir.customNumber?.trim().orEmpty()
                        }
                        val short169Subtitle = remember(zikir.cardSubtitle) {
                            zikir.cardSubtitle.replace(htmlRegex, "").trim()
                        }
                        val cardProgressRev = readerProgressRevision
                        val cardProgress = remember(zikir.id, cardProgressRev) {
                            loadReaderProgressSnapshot(context, zikir.id)
                        }
                        val showResumePill = cardProgress.hasWordBookmark

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clickable {
                                    SearchNavigationStore.saveClickedIndex(searchQuery, index)
                                    onCustomZikirClick(item.categoryType, item.category, zikir)
                                }
                                .testTag("unified_search_custom_16_9_${zikir.id}"),
                            shape = RoundedCornerShape(0.dp),
                            colors = CardDefaults.cardColors(containerColor = cardAccentColor),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(cardAccentColor)
                            ) {
                                val coverModel = zikir.coverImageUri169 ?: zikir.coverImageUri
                                val hasSearchCustom169Cover = ElementVisibilityManager.showCustomCoverImages && !coverModel.isNullOrBlank()
                                if (hasSearchCustom169Cover) {
                                    AsyncImage(
                                        model = coverModel,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                CardVisualDepthOverlay(
                                    hasCoverImage = hasSearchCustom169Cover,
                                    cornerRadius = 0.dp
                                )
                                SearchSourceBadge(
                                    categoryType = item.categoryType,
                                    categoryName = item.category.name,
                                    compact = true,
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(10.dp)
                                        .testTag("unified_search_source_${zikir.id}")
                                )

                                if (showResumePill) {
                                    CardResumeButton(
                                        progress = cardProgress,
                                        compact = true,
                                        onClick = {
                                            SearchNavigationStore.saveClickedIndex(searchQuery, index)
                                            onCustomZikirResumeClick(item.categoryType, item.category, zikir, cardProgress)
                                        },
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(8.dp)
                                            .testTag("unified_search_custom_16_9_resume_${zikir.id}")
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(
                                            start = 10.dp,
                                            end = if (showResumePill) 152.dp else 10.dp,
                                            bottom = 8.dp
                                        ),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    if (ElementVisibilityManager.show169Counter && customNumText.isNotEmpty()) {
                                        Text(
                                            text = customNumText,
                                            style = TextStyle(
                                                fontFamily = FontFamily.SansSerif,
                                                fontWeight = FontWeight.ExtraLight,
                                                fontSize = 46.sp,
                                                lineHeight = 46.sp,
                                                letterSpacing = (-1).sp,
                                                color = Color.White
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                    }
                                    if (ElementVisibilityManager.show169Text) {
                                        Text(
                                            text = displayTitle,
                                            style = TextStyle(
                                                fontFamily = LocalTurkishFontFamily.current,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = Color.White
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (short169Subtitle.isNotEmpty() && ElementVisibilityManager.show169TurkishMeaning) {
                                        Text(
                                            text = short169Subtitle,
                                            style = TextStyle(
                                                fontFamily = LocalTurkishFontFamily.current,
                                                fontWeight = FontWeight.Normal,
                                                fontSize = 11.sp,
                                                color = Color.White.copy(alpha = 0.85f)
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        val initialPage = remember(searchQuery, searchResults.size) {
            SearchNavigationStore.getPagerPage(searchQuery, searchResults.size)
        }
        val pagerState = rememberPagerState(
            initialPage = initialPage,
            pageCount = { searchResults.size }
        )

        val isPagerScrolling by remember {
            derivedStateOf {
                try {
                    pagerState.isScrollInProgress || abs(pagerState.currentPageOffsetFraction) > 0.005f
                } catch (_: Exception) {
                    false
                }
            }
        }

        LaunchedEffect(isPagerScrolling) {
            onScrollStateChange(isPagerScrolling)
        }

        LaunchedEffect(pagerState.currentPage) {
            SearchNavigationStore.savePagerPage(searchQuery, pagerState.currentPage)
        }

        var lastObservedQuery by remember { mutableStateOf(searchQuery.trim()) }
        LaunchedEffect(searchQuery) {
            val trimmed = searchQuery.trim()
            if (trimmed != lastObservedQuery) {
                lastObservedQuery = trimmed
                SearchNavigationStore.onQueryChanged(trimmed)
                if (searchResults.isNotEmpty()) {
                    try {
                        pagerState.scrollToPage(0)
                    } catch (_: Exception) {
                    }
                }
            }
        }

        val isSingleResult = searchResults.size <= 1
        val density = LocalDensity.current
        val maxStretchPx = remember(density) { with(density) { 16.dp.toPx() } }
        val coroutineScope = rememberCoroutineScope()
        var upStretchOffset by remember { mutableFloatStateOf(0f) }
        var downStretchOffset by remember { mutableFloatStateOf(0f) }
        var springJob by remember { mutableStateOf<Job?>(null) }

        LaunchedEffect(pagerState.currentPage) {
            if (upStretchOffset > 0f || downStretchOffset > 0f) {
                springJob?.cancel()
                springJob = null
                upStretchOffset = 0f
                downStretchOffset = 0f
            }
        }

        LaunchedEffect(pagerState.isScrollInProgress) {
            if (!pagerState.isScrollInProgress && (upStretchOffset > 0f || downStretchOffset > 0f) && springJob == null) {
                springJob = coroutineScope.launch {
                    val startUp = upStretchOffset
                    val startDown = downStretchOffset
                    if (startUp > 0f) {
                        animate(
                            initialValue = startUp,
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        ) { value, _ ->
                            upStretchOffset = value
                        }
                    }
                    if (startDown > 0f) {
                        animate(
                            initialValue = startDown,
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        ) { value, _ ->
                            downStretchOffset = value
                        }
                    }
                    springJob = null
                }
            }
        }

        val searchNestedScrollConnection = remember(pagerState, searchResults.size, isSingleResult, maxStretchPx) {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    val delta = available.y
                    val isLastCard = searchResults.isNotEmpty() &&
                        pagerState.currentPage == (searchResults.size - 1).coerceAtLeast(0) &&
                        abs(pagerState.currentPageOffsetFraction) < 0.01f

                    if (source == NestedScrollSource.Drag) {
                        if (isLastCard && delta < 0f) {
                            if (downStretchOffset > 0f) {
                                springJob?.cancel()
                                springJob = null
                                val newOffset = (downStretchOffset - (-delta) * 0.85f).coerceAtLeast(0f)
                                val consumed = (downStretchOffset - newOffset) / 0.85f
                                downStretchOffset = newOffset
                                return Offset(0f, -consumed)
                            }
                            springJob?.cancel()
                            springJob = null
                            val current = upStretchOffset
                            val resistance = (1f - (current / maxStretchPx).coerceIn(0f, 0.85f)) * 0.12f
                            upStretchOffset = (current - delta * resistance).coerceIn(0f, maxStretchPx)
                            return Offset(0f, available.y)
                        } else if (delta > 0f && upStretchOffset > 0f) {
                            springJob?.cancel()
                            springJob = null
                            val newOffset = (upStretchOffset - delta * 0.85f).coerceAtLeast(0f)
                            val consumed = (upStretchOffset - newOffset) / 0.85f
                            upStretchOffset = newOffset
                            return Offset(0f, consumed)
                        } else if (isSingleResult && delta > 0f) {
                            springJob?.cancel()
                            springJob = null
                            val current = downStretchOffset
                            val resistance = (1f - (current / maxStretchPx).coerceIn(0f, 0.85f)) * 0.12f
                            downStretchOffset = (current + delta * resistance).coerceIn(0f, maxStretchPx)
                            return Offset(0f, available.y)
                        } else if (delta < 0f && downStretchOffset > 0f) {
                            springJob?.cancel()
                            springJob = null
                            val newOffset = (downStretchOffset - (-delta) * 0.85f).coerceAtLeast(0f)
                            val consumed = (downStretchOffset - newOffset) / 0.85f
                            downStretchOffset = newOffset
                            return Offset(0f, -consumed)
                        }
                    }
                    return Offset.Zero
                }

                override suspend fun onPreFling(available: Velocity): Velocity {
                    if (upStretchOffset > 0f || downStretchOffset > 0f) {
                        springJob?.cancel()
                        springJob = coroutineScope.launch {
                            val startUp = upStretchOffset
                            val startDown = downStretchOffset
                            if (startUp > 0f) {
                                animate(
                                    initialValue = startUp,
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    )
                                ) { value, _ ->
                                    upStretchOffset = value
                                }
                            }
                            if (startDown > 0f) {
                                animate(
                                    initialValue = startDown,
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    )
                                ) { value, _ ->
                                    downStretchOffset = value
                                }
                            }
                            springJob = null
                        }
                        return available
                    }
                    val isLastCard = searchResults.isNotEmpty() &&
                        pagerState.currentPage == (searchResults.size - 1).coerceAtLeast(0)
                    if (isLastCard && available.y < 0f) {
                        return available
                    }
                    return Velocity.Zero
                }
            }
        }

        LaunchedEffect(
            pagerState.currentPage,
            pagerState.isScrollInProgress,
            searchResults,
            ArabicSeparatorManager.separatorUpdateTrigger,
            ArabicSeparatorManager.separatorStyle,
            ArabicSeparatorManager.separatorSize,
            ArabicSeparatorManager.separatorColorId
        ) {
            if (pagerState.isScrollInProgress) return@LaunchedEffect
            val item = searchResults.getOrNull(pagerState.currentPage) ?: return@LaunchedEffect
            delay(120)
            val (ar1, virtues, zikirKey) = when (item) {
                is UnifiedSearchResult.CoreEsma -> {
                    val data = ZikirDataStore.getData(item.cardNumber)
                    Triple(data.arabicReading1, data.virtuesAndSecrets, item.cardNumber.toString())
                }
                is UnifiedSearchResult.CustomZikirResult -> {
                    val key = if (item.zikir.id.startsWith("core_esma_")) item.zikir.id.removePrefix("core_esma_") else item.zikir.id
                    Triple(item.zikir.arabicReading1, item.zikir.virtuesAndSecrets, key)
                }
            }
            val (overrideStyle, overrideSize, overrideColorId) =
                ArabicSeparatorManager.getZikirSeparatorOverrides(context, zikirKey)
            withContext(Dispatchers.Default) {
                prewarmReaderContentCache(
                    arabicReading1 = ar1,
                    virtuesAndSecrets = virtues,
                    overrideStyle = overrideStyle,
                    overrideSize = overrideSize,
                    overrideColorId = overrideColorId
                )
            }
        }

        val bottomNavInset = com.example.ui.components.LocalBottomNavOverlayHeight.current
        Box(modifier = modifier.fillMaxSize()) {
            VerticalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                key = { page ->
                    when (val res = searchResults.getOrNull(page)) {
                        is UnifiedSearchResult.CoreEsma -> "core_pager_${res.cardNumber}"
                        is UnifiedSearchResult.CustomZikirResult -> "custom_pager_${res.categoryType}_${res.category.id}_${res.zikir.id}"
                        null -> page
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(searchNestedScrollConnection)
                    .filterBackground()
                    .testTag("unified_search_pager"),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = topBarEstimatedHeight + if (dreamSymbolMatches.isNotEmpty()) 48.dp else 4.dp,
                    bottom = 12.dp + bottomNavInset
                ),
                pageSpacing = 16.dp
            ) { page ->
            if (page >= searchResults.size) return@VerticalPager
            val item = searchResults[page]
            val cardBgColor = getCardBackgroundColor(
                index = page,
                isMixedColors = isMixedColors,
                cardColorId = cardColorId
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val lastPageIndex = (searchResults.size - 1).coerceAtLeast(0)
                        if (upStretchOffset > 0f) {
                            if (page == lastPageIndex && size.height > 0f) {
                                transformOrigin = TransformOrigin(0.5f, 1.0f)
                                scaleY = 1f + (upStretchOffset / size.height)
                            } else if (page < lastPageIndex) {
                                translationY = -upStretchOffset
                            }
                        } else if (downStretchOffset > 0f && page == 0 && size.height > 0f) {
                            transformOrigin = TransformOrigin(0.5f, 0.0f)
                            scaleY = 1f + (downStretchOffset / size.height)
                        }
                    }
            ) {
                val primaryColor = MaterialTheme.colorScheme.primary
                when (item) {
                    is UnifiedSearchResult.CoreEsma -> {
                        val cardNumber = item.cardNumber
                        val zikirData = ZikirDataStore.getData(cardNumber)
                        val customTitle = zikirData.title
                        val rawTitle = customTitle.takeIf { !it.isNullOrBlank() } ?: "${ZikirDataStore.getTurkishOrdinal(cardNumber)} Bölüm"
                        val displayTitle = remember(rawTitle) { rawTitle.replace(htmlRegex, "").trim() }
                        val zikirKey = cardNumber.toString()
                        val (overrideStyle, overrideSize, overrideColorId) = remember(
                            zikirKey,
                            ArabicSeparatorManager.separatorUpdateTrigger,
                            ArabicSeparatorManager.separatorStyle,
                            ArabicSeparatorManager.separatorSize,
                            ArabicSeparatorManager.separatorColorId
                        ) {
                            ArabicSeparatorManager.getZikirSeparatorOverrides(context, zikirKey)
                        }
                        val cardBesmele = remember(
                            isLandscape,
                            ArabicSeparatorManager.separatorStyle,
                            ArabicSeparatorManager.separatorSize,
                            ArabicSeparatorManager.separatorColorId,
                            ArabicSeparatorManager.separatorUpdateTrigger,
                            overrideStyle,
                            overrideSize,
                            overrideColorId,
                            primaryColor,
                            cardBgColor
                        ) {
                            formatArabicToAnnotatedString(
                                text = CARD_BESMELE_TEXT,
                                baseFontSize = if (isLandscape) 34.sp else 44.sp,
                                baseColor = Color.White,
                                themeColor = primaryColor,
                                backgroundColor = cardBgColor,
                                overrideStyle = overrideStyle,
                                overrideSize = overrideSize,
                                overrideColorId = overrideColorId
                            )
                        }
                        val rawSubtitle = if (!zikirData.cardSubtitle.isNullOrBlank()) zikirData.cardSubtitle!! else zikirData.turkishTranslation
                        val cleanTurkish = remember(rawSubtitle) { rawSubtitle.replace(htmlRegex, "").trim() }
                        val progressRev = readerProgressRevision
                        val cardProgress = remember(zikirKey, progressRev) {
                            loadReaderProgressSnapshot(context, zikirKey)
                        }
                        val isTodayHizb = cardNumber == todayHizbCardNumber
                        val isHatimDone = completedHizbCards.contains(cardNumber)
                        val counterText = if (ElementVisibilityManager.showCardCounter) {
                            String.format("%02d", cardNumber)
                        } else {
                            ""
                        }
                        val fallbackBottomLabel = "${ZikirDataStore.getTurkishOrdinal(cardNumber).uppercase()} BÖLÜM"

                        Card(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable {
                                    SearchNavigationStore.saveClickedIndex(searchQuery, page)
                                    onCoreEsmaClick(cardNumber)
                                }
                                .testTag("unified_search_core_full_$cardNumber"),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBgColor),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(cardBgColor)
                            ) {
                                val hasSearchCoreFullCover = ElementVisibilityManager.showCustomCoverImages && !zikirData.coverImageUri.isNullOrBlank()
                                if (hasSearchCoreFullCover) {
                                    AsyncImage(
                                        model = zikirData.coverImageUri,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                CardVisualDepthOverlay(
                                    hasCoverImage = hasSearchCoreFullCover,
                                    cornerRadius = 24.dp
                                )

                                SearchFullCardInnerContent(
                                    activeFullCardStyle = activeFullCardStyle,
                                    isLandscape = isLandscape,
                                    cardBesmele = cardBesmele,
                                    displayTitle = displayTitle,
                                    fallbackBottomLabel = fallbackBottomLabel,
                                    cleanTurkish = cleanTurkish,
                                    counterText = counterText,
                                    showCounter = ElementVisibilityManager.showCardCounter,
                                    showCardTitle = ElementVisibilityManager.showCardTitle,
                                    showBesmele = ElementVisibilityManager.showFullArabicText,
                                    showTurkishMeaning = ElementVisibilityManager.showFullTurkishMeaning,
                                    cardProgress = cardProgress,
                                    showResumeBadge = cardProgress.hasWordBookmark,
                                    onResumeClick = {
                                        SearchNavigationStore.saveClickedIndex(searchQuery, page)
                                        onCoreEsmaResumeClick(cardNumber, cardProgress)
                                    },
                                    isTodayHizb = isTodayHizb,
                                    isHatimDone = isHatimDone,
                                    sourceCategoryType = null,
                                    sourceCategoryName = null,
                                    sourceBadgeTag = null,
                                    arabicTag = "unified_search_core_full_arabic_$cardNumber",
                                    coverTitleTag = "unified_search_core_full_cover_title_$cardNumber",
                                    turkishTag = "unified_search_core_full_turkish_$cardNumber",
                                    numberTag = "unified_search_core_full_number_$cardNumber",
                                    bottomTitleTag = "unified_search_core_full_title_$cardNumber",
                                    statusTag = "unified_search_core_full_status_$cardNumber",
                                    resumeTag = "unified_search_core_full_resume_$cardNumber"
                                )
                            }
                        }
                    }
                    is UnifiedSearchResult.CustomZikirResult -> {
                        val zikir = item.zikir
                        val rawDisplayTitle = if (zikir.title.isNotBlank()) zikir.title else "${page + 1}. Not"
                        val displayTitle = remember(rawDisplayTitle) { rawDisplayTitle.replace(htmlRegex, "").trim() }
                        val zikirKey = zikir.id
                        val (overrideStyle, overrideSize, overrideColorId) = remember(
                            zikirKey,
                            ArabicSeparatorManager.separatorUpdateTrigger,
                            ArabicSeparatorManager.separatorStyle,
                            ArabicSeparatorManager.separatorSize,
                            ArabicSeparatorManager.separatorColorId
                        ) {
                            ArabicSeparatorManager.getZikirSeparatorOverrides(context, zikirKey)
                        }
                        val cardBesmele = remember(
                            isLandscape,
                            ArabicSeparatorManager.separatorStyle,
                            ArabicSeparatorManager.separatorSize,
                            ArabicSeparatorManager.separatorColorId,
                            ArabicSeparatorManager.separatorUpdateTrigger,
                            overrideStyle,
                            overrideSize,
                            overrideColorId,
                            primaryColor,
                            cardBgColor
                        ) {
                            formatArabicToAnnotatedString(
                                text = CARD_BESMELE_TEXT,
                                baseFontSize = if (isLandscape) 34.sp else 44.sp,
                                baseColor = Color.White,
                                themeColor = primaryColor,
                                backgroundColor = cardBgColor,
                                overrideStyle = overrideStyle,
                                overrideSize = overrideSize,
                                overrideColorId = overrideColorId
                            )
                        }
                        val rawSubtitle = if (zikir.cardSubtitle.isNotBlank()) zikir.cardSubtitle else zikir.turkishTranslation
                        val cleanTurkish = remember(rawSubtitle) { rawSubtitle.replace(htmlRegex, "").trim() }
                        val customNumText = remember(zikir.customNumber) {
                            zikir.customNumber?.trim()?.toIntOrNull()?.let { String.format("%02d", it) } ?: zikir.customNumber?.trim().orEmpty()
                        }
                        val effectiveCounterText = if (ElementVisibilityManager.showCardCounter) customNumText else ""
                        val progressRev = readerProgressRevision
                        val cardProgress = remember(zikirKey, progressRev) {
                            loadReaderProgressSnapshot(context, zikirKey)
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable {
                                    SearchNavigationStore.saveClickedIndex(searchQuery, page)
                                    onCustomZikirClick(item.categoryType, item.category, zikir)
                                }
                                .testTag("unified_search_custom_full_${zikir.id}"),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBgColor),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(cardBgColor)
                            ) {
                                val hasSearchCustomFullCover = ElementVisibilityManager.showCustomCoverImages && !zikir.coverImageUri.isNullOrBlank()
                                if (hasSearchCustomFullCover) {
                                    AsyncImage(
                                        model = zikir.coverImageUri,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                CardVisualDepthOverlay(
                                    hasCoverImage = hasSearchCustomFullCover,
                                    cornerRadius = 24.dp
                                )

                                SearchFullCardInnerContent(
                                    activeFullCardStyle = activeFullCardStyle,
                                    isLandscape = isLandscape,
                                    cardBesmele = cardBesmele,
                                    displayTitle = displayTitle,
                                    fallbackBottomLabel = displayTitle.uppercase(),
                                    cleanTurkish = cleanTurkish,
                                    counterText = effectiveCounterText,
                                    showCounter = effectiveCounterText.isNotEmpty(),
                                    showCardTitle = ElementVisibilityManager.showCardTitle,
                                    showBesmele = ElementVisibilityManager.showFullArabicText,
                                    showTurkishMeaning = ElementVisibilityManager.showFullTurkishMeaning,
                                    cardProgress = cardProgress,
                                    showResumeBadge = cardProgress.hasWordBookmark,
                                    onResumeClick = {
                                        SearchNavigationStore.saveClickedIndex(searchQuery, page)
                                        onCustomZikirResumeClick(item.categoryType, item.category, zikir, cardProgress)
                                    },
                                    isTodayHizb = false,
                                    isHatimDone = false,
                                    sourceCategoryType = item.categoryType,
                                    sourceCategoryName = item.category.name,
                                    sourceBadgeTag = "unified_search_source_${zikir.id}",
                                    arabicTag = "unified_search_custom_full_arabic_${zikir.id}",
                                    coverTitleTag = "unified_search_custom_full_cover_title_${zikir.id}",
                                    turkishTag = "unified_search_custom_full_turkish_${zikir.id}",
                                    numberTag = "unified_search_custom_full_number_${zikir.id}",
                                    bottomTitleTag = "unified_search_custom_full_title_${zikir.id}",
                                    statusTag = null,
                                    resumeTag = "unified_search_custom_full_resume_${zikir.id}"
                                )
                            }
                        }
                    }
                }
            }
            }
            if (dreamSymbolMatches.isNotEmpty()) {
                SearchDreamSymbolStrip(
                    matches = dreamSymbolMatches,
                    themeColor = themeColor,
                    onSymbolClick = { selectedDreamSymbolId = it.symbol.id },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = topBarEstimatedHeight + 4.dp, start = 16.dp, end = 16.dp)
                )
            }
        }
    }
}

/**
 * Ana Sayfa (`HomeScreen`) ve Kategori Detay (`CategoryDetailScreen`) tam boy kart düzeniyle
 * birebir aynı üst/orta/alt görsel hiyerarşiyi sunar.
 */
@Composable
private fun SearchFullCardInnerContent(
    activeFullCardStyle: String,
    isLandscape: Boolean,
    cardBesmele: AnnotatedString,
    displayTitle: String,
    fallbackBottomLabel: String,
    cleanTurkish: String,
    counterText: String,
    showCounter: Boolean,
    showCardTitle: Boolean,
    showBesmele: Boolean,
    showTurkishMeaning: Boolean,
    cardProgress: ReaderProgressSnapshot,
    showResumeBadge: Boolean,
    onResumeClick: () -> Unit,
    isTodayHizb: Boolean,
    isHatimDone: Boolean,
    sourceCategoryType: String?,
    sourceCategoryName: String?,
    sourceBadgeTag: String?,
    arabicTag: String,
    coverTitleTag: String,
    turkishTag: String,
    numberTag: String,
    bottomTitleTag: String,
    statusTag: String?,
    resumeTag: String
) {
    val showTitleOnCover = showCardTitle && displayTitle.isNotEmpty()
    val hasTurkishSummary = cleanTurkish.isNotEmpty() && showTurkishMeaning
    val hasCoverPreviewContent = showBesmele || showTitleOnCover || hasTurkishSummary
    val hasSourceBadge = sourceCategoryType != null && sourceBadgeTag != null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        if (activeFullCardStyle == "style_1") {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                val cardVerticalSpacing = if (isLandscape) 8.dp else 12.dp
                if (hasCoverPreviewContent) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(
                                top = 0.dp,
                                bottom = if (isLandscape) 44.dp else 82.dp
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (showBesmele) {
                            Text(
                                text = cardBesmele,
                                style = TextStyle(
                                    fontFamily = LocalArabicFontFamily.current,
                                    fontWeight = FontWeight.Light,
                                    fontSize = if (isLandscape) 30.sp else 40.sp,
                                    lineHeight = if (isLandscape) 42.sp else 56.sp,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    textDirection = TextDirection.Rtl
                                ),
                                softWrap = true,
                                maxLines = 3,
                                overflow = TextOverflow.Clip,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag(arabicTag)
                            )
                        }

                        if (showBesmele && (showTitleOnCover || hasTurkishSummary)) {
                            Spacer(modifier = Modifier.height(cardVerticalSpacing))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.55f)
                                    .height(1.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color.Transparent,
                                                Color.White.copy(alpha = 0.45f),
                                                Color.White.copy(alpha = 0.45f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                            Spacer(modifier = Modifier.height(cardVerticalSpacing))
                        }

                        if (showTitleOnCover) {
                            Text(
                                text = displayTitle,
                                style = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (isLandscape) 18.sp else 22.sp,
                                    lineHeight = if (isLandscape) 24.sp else 28.sp,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp)
                                    .testTag(coverTitleTag)
                            )
                        }

                        if (hasTurkishSummary) {
                            if (showTitleOnCover) {
                                Spacer(modifier = Modifier.height(if (isLandscape) 4.dp else 8.dp))
                            }
                            Text(
                                text = cleanTurkish,
                                style = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = if (isLandscape) 14.sp else 16.5.sp,
                                    lineHeight = if (isLandscape) 20.sp else 23.sp,
                                    color = Color.White.copy(alpha = 0.90f),
                                    textAlign = TextAlign.Center
                                ),
                                maxLines = if (isLandscape) 2 else 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp)
                                    .testTag(turkishTag)
                            )
                        }

                        if (isTodayHizb || isHatimDone) {
                            Spacer(modifier = Modifier.height(if (isLandscape) 8.dp else 14.dp))
                            HomeCardStatusBadge(
                                isTodayHizb = isTodayHizb,
                                isHatimCompleted = isHatimDone,
                                compact = isLandscape,
                                fullWidth = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(if (statusTag != null) Modifier.testTag(statusTag) else Modifier)
                            )
                        }
                    }
                } else {
                    if (showCardTitle) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.Center)
                                .padding(bottom = if (isLandscape) 40.dp else 64.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.32f)
                                    .height(1.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color.Transparent,
                                                Color.White.copy(alpha = 0.50f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                            Text(
                                text = displayTitle,
                                style = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (isLandscape) 22.sp else 26.sp,
                                    lineHeight = if (isLandscape) 28.sp else 34.sp,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                ),
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp)
                                    .testTag(coverTitleTag)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.32f)
                                    .height(1.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color.Transparent,
                                                Color.White.copy(alpha = 0.50f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                            if (isTodayHizb || isHatimDone) {
                                HomeCardStatusBadge(
                                    isTodayHizb = isTodayHizb,
                                    isHatimCompleted = isHatimDone,
                                    compact = isLandscape,
                                    fullWidth = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(if (statusTag != null) Modifier.testTag(statusTag) else Modifier)
                                )
                            }
                        }
                    } else if (isTodayHizb || isHatimDone) {
                        HomeCardStatusBadge(
                            isTodayHizb = isTodayHizb,
                            isHatimCompleted = isHatimDone,
                            compact = isLandscape,
                            fullWidth = true,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .fillMaxWidth()
                                .padding(bottom = if (isLandscape) 40.dp else 64.dp)
                                .then(if (statusTag != null) Modifier.testTag(statusTag) else Modifier)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp, vertical = 2.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    val showCounterItem = showCounter && counterText.isNotEmpty()
                    if (showCounterItem || showResumeBadge || hasSourceBadge) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (showCounterItem) Arrangement.SpaceBetween else Arrangement.End,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            if (showCounterItem) {
                                Text(
                                    text = counterText,
                                    style = TextStyle(
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.ExtraLight,
                                        fontSize = if (isLandscape) 44.sp else 60.sp,
                                        lineHeight = if (isLandscape) 44.sp else 60.sp,
                                        letterSpacing = (-1).sp,
                                        color = Color.White
                                    ),
                                    modifier = Modifier.testTag(numberTag)
                                )
                            }
                            if (showResumeBadge || hasSourceBadge) {
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(start = 8.dp, bottom = 6.dp)
                                ) {
                                    if (hasSourceBadge) {
                                        SearchSourceBadge(
                                            categoryType = sourceCategoryType!!,
                                            categoryName = sourceCategoryName.orEmpty(),
                                            compact = true,
                                            modifier = Modifier.testTag(sourceBadgeTag!!)
                                        )
                                    }
                                    if (showResumeBadge) {
                                        CardResumeButton(
                                            progress = cardProgress,
                                            onClick = onResumeClick,
                                            modifier = Modifier.testTag(resumeTag)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (showCardTitle) {
                        val bottomLabel = if (hasCoverPreviewContent) {
                            displayTitle.uppercase()
                        } else {
                            fallbackBottomLabel
                        }
                        Text(
                            text = bottomLabel,
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                letterSpacing = 1.4.sp,
                                color = Color.White.copy(alpha = 0.90f)
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp)
                                .testTag(bottomTitleTag)
                        )
                    }
                }
            }
        } else {
            // 2. Görünüm: Modern Editoryal Bölüm Kapağı Düzeni
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = if (showResumeBadge) 46.dp else 0.dp)
                ) {
                    // 1. Üst Bölüm: Numara & Başlık
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = if (isTodayHizb || isHatimDone || hasSourceBadge) 136.dp else 0.dp)
                            .offset(y = if (isLandscape) 20.dp else 0.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        if (showCounter && counterText.isNotEmpty()) {
                            Text(
                                text = counterText,
                                style = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.ExtraLight,
                                    fontSize = 60.sp,
                                    lineHeight = 60.sp,
                                    letterSpacing = (-1).sp,
                                    color = Color.White
                                ),
                                modifier = Modifier.testTag(numberTag)
                            )
                        }
                        if (showCardTitle) {
                            Text(
                                text = displayTitle.uppercase(),
                                style = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    letterSpacing = 1.4.sp,
                                    color = Color.White.copy(alpha = 0.92f)
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .padding(top = if (showCounter && counterText.isNotEmpty()) 2.dp else 0.dp)
                                    .testTag(bottomTitleTag)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 2. Orta Bölüm: Besmele-i Şerîfe
                    if (showBesmele) {
                        Text(
                            text = cardBesmele,
                            style = TextStyle(
                                fontFamily = LocalArabicFontFamily.current,
                                fontWeight = FontWeight.Light,
                                fontSize = if (isLandscape) 30.sp else 40.sp,
                                lineHeight = if (isLandscape) 42.sp else 56.sp,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                textDirection = TextDirection.Rtl
                            ),
                            softWrap = true,
                            maxLines = 3,
                            overflow = TextOverflow.Clip,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .testTag(arabicTag)
                        )
                    } else if (!hasTurkishSummary) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.36f)
                                .height(1.dp)
                                .align(Alignment.CenterHorizontally)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color.Transparent,
                                            Color.White.copy(alpha = 0.45f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // 3. Alt Bölüm: Sol Vurgu Çizgili Kısa Türkçe Özet Bloğu
                    if (hasTurkishSummary) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(60.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.White.copy(alpha = 0.75f),
                                                Color.White.copy(alpha = 0.20f)
                                            )
                                        ),
                                        shape = RoundedCornerShape(2.dp)
                                    )
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = cleanTurkish,
                                style = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 18.sp,
                                    lineHeight = 26.sp,
                                    color = Color.White.copy(alpha = 0.94f),
                                    textAlign = TextAlign.Start
                                ),
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag(turkishTag)
                            )
                        }
                    }
                }

                if (showResumeBadge) {
                    CardResumeButton(
                        progress = cardProgress,
                        onClick = onResumeClick,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .testTag(resumeTag)
                    )
                }
                if (isTodayHizb || isHatimDone) {
                    HomeCardStatusBadge(
                        isTodayHizb = isTodayHizb,
                        isHatimCompleted = isHatimDone,
                        compact = isLandscape,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .then(if (statusTag != null) Modifier.testTag(statusTag) else Modifier)
                    )
                } else if (hasSourceBadge) {
                    SearchSourceBadge(
                        categoryType = sourceCategoryType!!,
                        categoryName = sourceCategoryName.orEmpty(),
                        compact = true,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .testTag(sourceBadgeTag!!)
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchSourceBadge(
    categoryType: String,
    categoryName: String,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val typeLabel = if (categoryType == "memorization") "Özel Notlarım" else "Aylık Notlar"
    val fullLabel = if (categoryName.isNotBlank()) "$typeLabel · $categoryName" else typeLabel
    val icon = if (categoryType == "memorization") Icons.Default.AutoAwesome else Icons.Default.Bookmark

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = Color.White.copy(alpha = 0.20f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.36f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 8.dp else 10.dp,
                vertical = if (compact) 4.dp else 5.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = fullLabel,
                tint = Color.White,
                modifier = Modifier.size(if (compact) 11.dp else 12.dp)
            )
            Text(
                text = fullLabel,
                style = TextStyle(
                    fontFamily = LocalTurkishFontFamily.current,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 10.sp else 11.sp,
                    color = Color.White
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SearchDreamSymbolStrip(
    matches: List<DreamSymbolMatch>,
    themeColor: Color,
    onSymbolClick: (DreamSymbolMatch) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .testTag("unified_search_dream_strip"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(matches.take(12), key = { "strip_${it.symbol.id}" }) { match ->
            val symbol = match.symbol
            Surface(
                onClick = { onSymbolClick(match) },
                shape = RoundedCornerShape(999.dp),
                color = PureWhite,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (symbol.personalMeaning.isNotBlank()) themeColor else themeColor.copy(alpha = 0.25f)
                ),
                shadowElevation = 2.dp,
                modifier = Modifier.testTag("unified_search_dream_chip_${symbol.id}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = symbol.category.icon,
                        contentDescription = null,
                        tint = symbol.category.accentColor,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = symbol.name,
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                    )
                }
            }
        }
    }
}
