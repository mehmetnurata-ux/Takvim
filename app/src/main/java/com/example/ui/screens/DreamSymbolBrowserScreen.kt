package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dream.DreamSymbol
import com.example.dream.DreamSymbolCategory
import com.example.dream.DreamSymbolMatch
import com.example.dream.DreamSymbolMatchReason
import com.example.dream.DreamSymbolRepository
import com.example.dream.DreamSymbolSearchEngine
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VarelaFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun DreamSymbolBrowserScreen(
    themeColor: Color,
    searchQuery: String = "",
    listState: LazyListState = rememberLazyListState(),
    onScrollStateChange: (Boolean) -> Unit = {},
    onQuickSearchExample: ((String) -> Unit)? = null,
    topHeaderContent: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repository = remember(context) { DreamSymbolRepository.getInstance(context) }
    val allSymbols by repository.symbolsState.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()

    var selectedFilterId by rememberSaveable { mutableStateOf("all") }
    var selectedSymbolId by rememberSaveable { mutableStateOf<String?>(null) }
    var isAddDialogOpen by rememberSaveable { mutableStateOf(false) }
    var addDialogInitialName by rememberSaveable { mutableStateOf("") }
    var editingSymbolId by rememberSaveable { mutableStateOf<String?>(null) }

    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val topBarEstimatedHeight = statusBarHeight + 56.dp

    val isScrolledAwayFromTop by remember(listState) {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }

    LaunchedEffect(isScrolledAwayFromTop) {
        onScrollStateChange(isScrolledAwayFromTop)
    }

    val personalCount = remember(allSymbols) {
        allSymbols.count { it.personalMeaning.isNotBlank() || it.isCustom }
    }
    val favoriteCount = remember(allSymbols) {
        allSymbols.count { it.isFavorite }
    }

    var matchedSymbols by remember {
        mutableStateOf(
            DreamSymbolSearchEngine.search(
                query = searchQuery,
                symbols = allSymbols,
                categoryFilterId = selectedFilterId
            ).distinctBy { it.symbol.id }
        )
    }
    var hasCompletedInitialSearch by remember { mutableStateOf(false) }

    LaunchedEffect(allSymbols, searchQuery, selectedFilterId) {
        if (!hasCompletedInitialSearch) {
            hasCompletedInitialSearch = true
            return@LaunchedEffect
        }
        if (searchQuery.isNotBlank()) {
            delay(40)
        }
        val computed = withContext(Dispatchers.Default) {
            DreamSymbolSearchEngine.search(
                query = searchQuery,
                symbols = allSymbols,
                categoryFilterId = selectedFilterId
            ).distinctBy { it.symbol.id }
        }
        matchedSymbols = computed
    }

    val activeDetailSymbol = remember(allSymbols, selectedSymbolId) {
        selectedSymbolId?.let { id -> allSymbols.firstOrNull { it.id == id } }
    }
    val activeEditingSymbol = remember(allSymbols, editingSymbolId) {
        editingSymbolId?.let { id -> allSymbols.firstOrNull { it.id == id } }
    }

    if (activeDetailSymbol != null) {
        DreamSymbolDetailDialog(
            symbol = activeDetailSymbol,
            themeColor = themeColor,
            onToggleFavorite = { sym ->
                coroutineScope.launch { repository.toggleFavorite(sym) }
            },
            onSavePersonalMeaning = { sym, meaning ->
                coroutineScope.launch { repository.savePersonalMeaning(sym, meaning) }
            },
            onEditCustomSymbol = if (activeDetailSymbol.isCustom) {
                { sym ->
                    selectedSymbolId = null
                    editingSymbolId = sym.id
                    isAddDialogOpen = true
                }
            } else null,
            onDeleteCustomSymbol = if (activeDetailSymbol.isCustom) {
                { sym ->
                    coroutineScope.launch { repository.deleteCustomSymbol(sym.id) }
                    selectedSymbolId = null
                }
            } else null,
            onDismiss = { selectedSymbolId = null }
        )
    }

    if (isAddDialogOpen) {
        AddOrEditDreamSymbolDialog(
            initialName = if (activeEditingSymbol == null) addDialogInitialName else "",
            editingSymbol = activeEditingSymbol,
            themeColor = themeColor,
            onSave = { name, catId, aliases, general, personal ->
                coroutineScope.launch {
                    if (activeEditingSymbol != null) {
                        repository.updateCustomSymbol(
                            symbol = activeEditingSymbol,
                            name = name,
                            categoryId = catId,
                            aliases = aliases,
                            generalMeaning = general,
                            personalMeaning = personal
                        )
                    } else {
                        val created = repository.addCustomSymbol(
                            name = name,
                            categoryId = catId,
                            aliases = aliases,
                            generalMeaning = general,
                            personalMeaning = personal
                        )
                        selectedSymbolId = created.id
                    }
                    isAddDialogOpen = false
                    editingSymbolId = null
                    addDialogInitialName = ""
                }
            },
            onDismiss = {
                isAddDialogOpen = false
                editingSymbolId = null
                addDialogInitialName = ""
            }
        )
    }

    val bottomNavInset = com.example.ui.components.LocalBottomNavOverlayHeight.current
    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .filterBackground()
            .testTag("dream_symbol_browser_list"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = topBarEstimatedHeight + 8.dp,
            bottom = 48.dp + bottomNavInset
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (topHeaderContent != null) {
            item(key = "top_embedded_header") {
                topHeaderContent()
            }
        }

        // Hero Summary Card
        item(key = "hero_banner") {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, themeColor.copy(alpha = 0.18f)),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dream_symbol_hero_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    themeColor.copy(alpha = 0.14f),
                                    themeColor.copy(alpha = 0.04f),
                                    PureWhite
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(themeColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.NightsStay,
                                    contentDescription = "Takvim & Not",
                                    tint = PureWhite,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "İşaret Veritabanı",
                                    style = TextStyle(
                                        fontFamily = VarelaFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = Color(0xFF0F172A)
                                    )
                                )
                                Text(
                                    text = "${allSymbols.size} işaret · $personalCount kişisel not · $favoriteCount favori",
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontSize = 13.sp,
                                        color = Color(0xFF475569)
                                    )
                                )
                            }
                        }

                        Text(
                            text = "Aramak istediğin bir kelimeyi veya cümleyi yukarıdaki arama kutusuna yaz; kayıtların genel bakışını gör ve kendine özel notunu kaydet.",
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = Color(0xFF334155)
                            )
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    editingSymbolId = null
                                    addDialogInitialName = searchQuery.trim()
                                    isAddDialogOpen = true
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = themeColor,
                                    contentColor = PureWhite
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("dream_add_symbol_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Yeni İşaret Ekle",
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                )
                            }

                            if (onQuickSearchExample != null && searchQuery.isBlank()) {
                                Surface(
                                    onClick = { onQuickSearchExample("sigara") },
                                    shape = RoundedCornerShape(12.dp),
                                    color = themeColor.copy(alpha = 0.09f),
                                    border = BorderStroke(1.dp, themeColor.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("dream_quick_try_btn")
                                ) {
                                    Text(
                                        text = "Örnek: Sigara",
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.5.sp,
                                            color = themeColor
                                        ),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Category Filter Chips
        item(key = "category_chips") {
            val filterOptions = remember(allSymbols.size, favoriteCount, personalCount) {
                buildList {
                    add(Triple("all", "Tümü (${allSymbols.size})", themeColor))
                    add(Triple("personal", "Kişisel ($personalCount)", themeColor))
                    add(Triple("favorites", "Favori ($favoriteCount)", Color(0xFFD97706)))
                    DreamSymbolCategory.entries.forEach { cat ->
                        add(Triple(cat.id, cat.shortTitle, cat.accentColor))
                    }
                }
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dream_symbol_category_chips")
            ) {
                items(filterOptions, key = { it.first }) { (id, label, chipColor) ->
                    val isSelected = selectedFilterId == id
                    Surface(
                        onClick = { selectedFilterId = id },
                        shape = RoundedCornerShape(999.dp),
                        color = if (isSelected) chipColor else PureWhite,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) chipColor else Color(0xFFE2E8F0)
                        ),
                        modifier = Modifier.testTag("dream_filter_chip_$id")
                    ) {
                        Text(
                            text = label,
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontSize = 12.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) PureWhite else Color(0xFF334155)
                            ),
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        if (matchedSymbols.isEmpty()) {
            item(key = "empty_symbols") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dream_symbol_empty_state")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(themeColor.copy(alpha = 0.10f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = themeColor,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Text(
                            text = "Bu filtrede işaret bulunamadı",
                            style = TextStyle(
                                fontFamily = VarelaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFF0F172A)
                            ),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (selectedFilterId == "personal") {
                                "Henüz kendi kişisel anlamını eklediğin bir işaret yok. Herhangi bir işarete tıklayıp \"Benim İçin Anlamı\" bölümüne not düşebilirsin."
                            } else {
                                "Aradığın işareti kendi veritabanına ekleyebilir veya farklı bir kategori seçebilirsin."
                            },
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = Color(0xFF64748B)
                            ),
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = {
                                editingSymbolId = null
                                addDialogInitialName = searchQuery.trim()
                                isAddDialogOpen = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = themeColor,
                                contentColor = PureWhite
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Yeni İşaret Olarak Ekle", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            items(
                items = matchedSymbols,
                key = { it.symbol.id },
                contentType = { "dream_symbol_card" }
            ) { match ->
                DreamSymbolListCard(
                    match = match,
                    showMatchBadge = searchQuery.isNotBlank(),
                    themeColor = themeColor,
                    onClick = { selectedSymbolId = match.symbol.id },
                    onToggleFavorite = {
                        coroutineScope.launch { repository.toggleFavorite(match.symbol) }
                    }
                )
            }
        }
    }
}

@Composable
fun DreamSymbolListCard(
    match: DreamSymbolMatch,
    showMatchBadge: Boolean,
    themeColor: Color,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val symbol = match.symbol
    val category = symbol.category

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(
            width = 1.dp,
            color = if (symbol.personalMeaning.isNotBlank()) {
                themeColor.copy(alpha = 0.35f)
            } else {
                Color(0xFFE2E8F0)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("dream_symbol_card_${symbol.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(category.accentColor.copy(alpha = 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = category.title,
                        tint = category.accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = symbol.name,
                        style = TextStyle(
                            fontFamily = VarelaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color(0xFF0F172A)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = category.shortTitle,
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = category.accentColor
                            )
                        )
                        if (showMatchBadge && match.reason != DreamSymbolMatchReason.GENERAL_MEANING) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = themeColor.copy(alpha = 0.11f)
                            ) {
                                Text(
                                    text = match.reason.label,
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = themeColor
                                    ),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (symbol.isCustom) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0xFFEEF2FF)
                            ) {
                                Text(
                                    text = "Senin Eklediğin",
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF4F46E5)
                                    ),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dream_symbol_fav_${symbol.id}")
                ) {
                    Icon(
                        imageVector = if (symbol.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = if (symbol.isFavorite) "Favorilerden çıkar" else "Favorilere ekle",
                        tint = if (symbol.isFavorite) Color(0xFFF59E0B) else Color(0xFF94A3B8)
                    )
                }
            }

            if (symbol.personalMeaning.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = themeColor.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = themeColor,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(14.dp)
                        )
                        Text(
                            text = "Kişisel Anlamın: ${symbol.personalMeaning}",
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF0F172A)
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Text(
                text = symbol.generalMeaning,
                style = TextStyle(
                    fontFamily = LocalTurkishFontFamily.current,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = Color(0xFF475569)
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (symbol.aliases.isNotEmpty()) {
                Text(
                    text = "İlişkili: ${symbol.aliases.take(5).joinToString(", ")}",
                    style = TextStyle(
                        fontFamily = LocalTurkishFontFamily.current,
                        fontSize = 11.5.sp,
                        color = Color(0xFF64748B)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
