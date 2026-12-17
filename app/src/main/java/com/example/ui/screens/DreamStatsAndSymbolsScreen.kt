package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dream.ChartDataPoint
import com.example.dream.DreamStatsEngine
import com.example.dream.DreamStatsSnapshot
import com.example.dream.DreamSymbolRepository
import com.example.dream.SymbolTrendSummary
import com.example.dream.TrendDirection
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VarelaFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun DreamStatsAndSymbolsScreen(
    themeColor: Color,
    searchQuery: String = "",
    listState: LazyListState = rememberLazyListState(),
    onScrollStateChange: (Boolean) -> Unit = {},
    onQuickSearchExample: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repository = remember(context) { DreamSymbolRepository.getInstance(context) }
    val allSymbols by repository.symbolsState.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()

    var activeSection by rememberSaveable { mutableStateOf("analytics") } // "analytics" or "symbols"
    var chartRange by rememberSaveable { mutableStateOf("weekly") } // "weekly" or "monthly"
    var selectedSymbolFilterId by rememberSaveable { mutableStateOf<String?>(null) }
    var detailSymbolId by rememberSaveable { mutableStateOf<String?>(null) }

    val symbolsListState = rememberLazyListState()

    // If user starts typing in the top search bar while on İstatistik, automatically reveal İşaret Veritabanı matches
    LaunchedEffect(searchQuery) {
        if (searchQuery.isNotBlank() && activeSection == "analytics") {
            activeSection = "symbols"
        }
    }

    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val topBarEstimatedHeight = statusBarHeight + 56.dp

    val isScrolledAwayFromTop by remember(listState) {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }

    LaunchedEffect(isScrolledAwayFromTop, activeSection) {
        if (activeSection == "analytics") {
            onScrollStateChange(isScrolledAwayFromTop)
        }
    }

    // Capture a lightweight immutable snapshot of recorded dreams on the Compose snapshot thread,
    // then run all text normalization & Turkish stem matching off the main thread.
    val sourceSnapshot = DreamStatsEngine.captureSourceSnapshot()

    var baseStatsSnapshot by remember {
        mutableStateOf(
            DreamStatsSnapshot(
                entries = emptyList(),
                totalDreamEntries = sourceSnapshot.coreEntries.size + sourceSnapshot.customEntries.size,
                totalSymbolHits = 0,
                personalMeaningSymbolCount = 0,
                topSymbol = null,
                risingSymbols = emptyList(),
                allTrackedSymbols = emptyList(),
                weeklySeries = DreamStatsEngine.buildWeeklySeries(emptyList()),
                monthlySeries = DreamStatsEngine.buildMonthlySeries(emptyList())
            )
        )
    }

    LaunchedEffect(allSymbols, sourceSnapshot) {
        val computed = withContext(Dispatchers.Default) {
            DreamStatsEngine.computeStatsFromSnapshot(
                sourceSnapshot = sourceSnapshot,
                symbols = allSymbols,
                selectedSymbolId = null
            )
        }
        baseStatsSnapshot = computed
    }

    // Recomputing only the chart series when tapping a filter chip is instantaneous (no re-scanning of texts)
    val activeSeries = remember(baseStatsSnapshot.entries, chartRange, selectedSymbolFilterId) {
        if (chartRange == "monthly") {
            DreamStatsEngine.buildMonthlySeries(baseStatsSnapshot.entries, selectedSymbolFilterId)
        } else {
            DreamStatsEngine.buildWeeklySeries(baseStatsSnapshot.entries, selectedSymbolFilterId)
        }
    }

    val trackedSymbolsUnique = remember(baseStatsSnapshot.allTrackedSymbols) {
        baseStatsSnapshot.allTrackedSymbols.distinctBy { it.symbol.id }
    }

    val statsSnapshot = baseStatsSnapshot

    val activeDetailSymbol = remember(allSymbols, detailSymbolId) {
        detailSymbolId?.let { id -> allSymbols.firstOrNull { it.id == id } }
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
            onDismiss = { detailSymbolId = null }
        )
    }

    if (activeSection == "symbols") {
        DreamSymbolBrowserScreen(
            themeColor = themeColor,
            searchQuery = searchQuery,
            listState = symbolsListState,
            onScrollStateChange = onScrollStateChange,
            onQuickSearchExample = onQuickSearchExample,
            topHeaderContent = {
                StatsModeSwitcher(
                    activeSection = activeSection,
                    onSelectSection = { activeSection = it },
                    themeColor = themeColor
                )
            },
            modifier = modifier
        )
        return
    }

    val selectedSummary = remember(trackedSymbolsUnique, selectedSymbolFilterId) {
        trackedSymbolsUnique.firstOrNull { it.symbol.id == selectedSymbolFilterId }
    }

    val bottomNavInset = com.example.ui.components.LocalBottomNavOverlayHeight.current
    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .filterBackground()
            .testTag("dream_stats_screen"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = topBarEstimatedHeight + 8.dp,
            bottom = 48.dp + bottomNavInset
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "stats_mode_switcher") {
            StatsModeSwitcher(
                activeSection = activeSection,
                onSelectSection = { activeSection = it },
                themeColor = themeColor
            )
        }

        // KPI Summary Grid
        item(key = "kpi_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatsKpiCard(
                        title = "Not Kaydı",
                        value = "${statsSnapshot.totalDreamEntries}",
                        subtitle = "Takvim & Özel Gün",
                        themeColor = themeColor,
                        modifier = Modifier.weight(1f)
                    )
                    StatsKpiCard(
                        title = "Tespit Edilen İşaret",
                        value = "${statsSnapshot.totalSymbolHits}",
                        subtitle = "${statsSnapshot.allTrackedSymbols.size} farklı sembol",
                        themeColor = themeColor,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatsKpiCard(
                        title = "En Yoğun İşaret",
                        value = statsSnapshot.topSymbol?.symbol?.name ?: "—",
                        subtitle = statsSnapshot.topSymbol?.let { "${it.totalCount} kez görüldü" } ?: "Kayıt bekleniyor",
                        themeColor = themeColor,
                        modifier = Modifier.weight(1f)
                    )
                    StatsKpiCard(
                        title = "Kişisel Anlamlı",
                        value = "${statsSnapshot.personalMeaningSymbolCount}",
                        subtitle = "Sana özel işaret",
                        themeColor = themeColor,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Interactive Trend Chart Card
        item(key = "trend_chart_card") {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, themeColor.copy(alpha = 0.22f)),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dream_stats_chart_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "İşaret Yükseliş / İniş Grafiği",
                                style = TextStyle(
                                    fontFamily = VarelaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color(0xFF0F172A)
                                )
                            )
                            Text(
                                text = selectedSummary?.symbol?.name?.let { "$it yoğunluğu" }
                                    ?: "Tüm kayıtlı ifadelerin yoğunluğu",
                                style = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontSize = 12.5.sp,
                                    color = Color(0xFF64748B)
                                )
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            RangeChip(
                                label = "7 Gün",
                                selected = chartRange == "weekly",
                                themeColor = themeColor,
                                onClick = { chartRange = "weekly" },
                                testTag = "stats_range_weekly"
                            )
                            RangeChip(
                                label = "12 Ay",
                                selected = chartRange == "monthly",
                                themeColor = themeColor,
                                onClick = { chartRange = "monthly" },
                                testTag = "stats_range_monthly"
                            )
                        }
                    }

                    // Filter chips by tracked symbols
                    if (trackedSymbolsUnique.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            item(key = "all_symbols_chip") {
                                val isSelected = selectedSymbolFilterId == null
                                Surface(
                                    onClick = { selectedSymbolFilterId = null },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (isSelected) themeColor else Color(0xFFF1F5F9),
                                    modifier = Modifier.testTag("stats_symbol_chip_all")
                                ) {
                                    Text(
                                        text = "Tümü",
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) PureWhite else Color(0xFF334155)
                                        ),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            items(trackedSymbolsUnique.take(12), key = { it.symbol.id }) { summary ->
                                val isSelected = selectedSymbolFilterId == summary.symbol.id
                                Surface(
                                    onClick = {
                                        selectedSymbolFilterId = if (isSelected) null else summary.symbol.id
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (isSelected) themeColor else Color(0xFFF1F5F9),
                                    modifier = Modifier.testTag("stats_symbol_chip_${summary.symbol.id}")
                                ) {
                                    Text(
                                        text = "${summary.symbol.name} (${summary.totalCount})",
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) PureWhite else Color(0xFF334155)
                                        ),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    DreamTrendLineChart(
                        points = activeSeries,
                        themeColor = themeColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .testTag("dream_stats_chart")
                    )

                    val insightMessage = remember(statsSnapshot, selectedSummary) {
                        when {
                            statsSnapshot.totalDreamEntries == 0 ->
                                "Ana sayfadaki günlük takvim kartlarına notlarını yazdıkça öne çıkan kavramların yükseliş ve iniş eğrileri burada oluşur."
                            selectedSummary != null && selectedSummary.direction == TrendDirection.RISING ->
                                "${selectedSummary.symbol.name} ifadesi son 7 günde ${selectedSummary.recent7DaysCount} kez görülerek yükselişe geçti." +
                                    (selectedSummary.symbol.personalMeaning.takeIf { it.isNotBlank() }?.let { " Kişisel anlamın: $it" } ?: "")
                            selectedSummary != null ->
                                "${selectedSummary.symbol.name} ifadesi toplam ${selectedSummary.totalCount} notta tespit edildi."
                            statsSnapshot.risingSymbols.isNotEmpty() -> {
                                val topRising = statsSnapshot.risingSymbols.first()
                                "Bu hafta öne çıkan kavram: ${topRising.symbol.name} (${topRising.recent7DaysCount} kez)."
                            }
                            else ->
                                "${statsSnapshot.totalDreamEntries} not kaydın analiz edildi."
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = themeColor.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = themeColor,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                            )
                            Text(
                                text = insightMessage,
                                style = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp,
                                    color = Color(0xFF1E293B)
                                )
                            )
                        }
                    }
                }
            }
        }

        // Section heading for detected symbols
        item(key = "detected_symbols_heading") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Yoğunlaşan İşaretler",
                    style = TextStyle(
                        fontFamily = VarelaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = themeColor
                    )
                )
                Surface(
                    onClick = { activeSection = "symbols" },
                    shape = RoundedCornerShape(999.dp),
                    color = themeColor.copy(alpha = 0.10f)
                ) {
                    Text(
                        text = "${allSymbols.size} İşareti Keşfet",
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeColor
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        if (trackedSymbolsUnique.isEmpty()) {
            item(key = "empty_stats_symbols") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dream_stats_empty_state")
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
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(themeColor.copy(alpha = 0.10f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NightsStay,
                                contentDescription = null,
                                tint = themeColor,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Text(
                            text = "Henüz kayıtlı ifade verisi yok",
                            style = TextStyle(
                                fontFamily = VarelaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFF0F172A)
                            ),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Takvim günlerinden birine tıklayıp günlük notunu yazdığında öne çıkan kavramların zaman içindeki dağılımı burada izlenebilir.",
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = Color(0xFF64748B)
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(trackedSymbolsUnique, key = { it.symbol.id }) { summary ->
                SymbolTrendCard(
                    summary = summary,
                    themeColor = themeColor,
                    onClick = { detailSymbolId = summary.symbol.id }
                )
            }
        }
    }
}

@Composable
private fun StatsModeSwitcher(
    activeSection: String,
    onSelectSection: (String) -> Unit,
    themeColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val analyticsSelected = activeSection == "analytics"
        Surface(
            onClick = { onSelectSection("analytics") },
            shape = RoundedCornerShape(14.dp),
            color = if (analyticsSelected) themeColor else PureWhite,
            border = BorderStroke(1.dp, if (analyticsSelected) themeColor else Color(0xFFE2E8F0)),
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .testTag("stats_tab_analytics")
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.BarChart,
                    contentDescription = null,
                    tint = if (analyticsSelected) PureWhite else Color(0xFF475569),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "İstatistik & Grafik",
                    style = TextStyle(
                        fontFamily = LocalTurkishFontFamily.current,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (analyticsSelected) PureWhite else Color(0xFF334155)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        val symbolsSelected = activeSection == "symbols"
        Surface(
            onClick = { onSelectSection("symbols") },
            shape = RoundedCornerShape(14.dp),
            color = if (symbolsSelected) themeColor else PureWhite,
            border = BorderStroke(1.dp, if (symbolsSelected) themeColor else Color(0xFFE2E8F0)),
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .testTag("stats_tab_symbols")
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Bookmark,
                    contentDescription = null,
                    tint = if (symbolsSelected) PureWhite else Color(0xFF475569),
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "İşaret Veritabanı",
                    style = TextStyle(
                        fontFamily = LocalTurkishFontFamily.current,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (symbolsSelected) PureWhite else Color(0xFF334155)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun StatsKpiCard(
    title: String,
    value: String,
    subtitle: String,
    themeColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, themeColor.copy(alpha = 0.16f)),
        shadowElevation = 1.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = LocalTurkishFontFamily.current,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF64748B)
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = TextStyle(
                    fontFamily = VarelaFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeColor
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = TextStyle(
                    fontFamily = LocalTurkishFontFamily.current,
                    fontSize = 11.5.sp,
                    color = Color(0xFF475569)
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RangeChip(
    label: String,
    selected: Boolean,
    themeColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) themeColor else Color(0xFFF1F5F9),
        modifier = Modifier.testTag(testTag)
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = LocalTurkishFontFamily.current,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) PureWhite else Color(0xFF334155)
            ),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun DreamTrendLineChart(
    points: List<ChartDataPoint>,
    themeColor: Color,
    modifier: Modifier = Modifier
) {
    val maxCount = remember(points) { (points.maxOfOrNull { it.count } ?: 0).coerceAtLeast(1) }

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 14.dp)
            ) {
                val width = size.width
                val height = size.height
                if (points.isEmpty() || width <= 0f || height <= 0f) return@Canvas

                // Subtle horizontal reference grid lines
                val gridColor = Color(0xFFE2E8F0)
                for (step in 0..2) {
                    val y = height * (step / 2f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val coords = points.mapIndexed { idx, point ->
                    val x = if (points.size == 1) width / 2f else (idx.toFloat() / (points.size - 1)) * width
                    val ratio = point.count.toFloat() / maxCount.toFloat()
                    val y = height - (ratio * height)
                    Offset(x, y)
                }

                // Fill gradient area under curve
                if (coords.size >= 2) {
                    val fillPath = Path().apply {
                        moveTo(coords.first().x, height)
                        coords.forEach { pt -> lineTo(pt.x, pt.y) }
                        lineTo(coords.last().x, height)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                themeColor.copy(alpha = 0.28f),
                                themeColor.copy(alpha = 0.02f)
                            )
                        )
                    )

                    val strokePath = Path().apply {
                        moveTo(coords.first().x, coords.first().y)
                        for (i in 1 until coords.size) {
                            val prev = coords[i - 1]
                            val curr = coords[i]
                            val midX = (prev.x + curr.x) / 2f
                            cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                        }
                    }
                    drawPath(
                        path = strokePath,
                        color = themeColor,
                        style = Stroke(
                            width = 3.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }

                // Data nodes
                coords.forEachIndexed { idx, pt ->
                    val isPeak = points[idx].count > 0
                    drawCircle(
                        color = themeColor,
                        radius = if (isPeak) 5.dp.toPx() else 3.dp.toPx(),
                        center = pt
                    )
                    if (isPeak) {
                        drawCircle(
                            color = PureWhite,
                            radius = 2.2.dp.toPx(),
                            center = pt
                        )
                    }
                }
            }
        }

        // X-axis labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val step = if (points.size > 8) 2 else 1
            points.forEachIndexed { index, pt ->
                if (index % step == 0 || index == points.lastIndex) {
                    Text(
                        text = if (pt.count > 0) "${pt.label}\n(${pt.count})" else pt.label,
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            fontWeight = if (pt.count > 0) FontWeight.Bold else FontWeight.Normal,
                            color = if (pt.count > 0) themeColor else Color(0xFF64748B)
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun SymbolTrendCard(
    summary: SymbolTrendSummary,
    themeColor: Color,
    onClick: () -> Unit
) {
    val (trendLabel, trendColor, trendIcon) = when (summary.direction) {
        TrendDirection.RISING -> Triple("Yükselişte", Color(0xFF059669), Icons.AutoMirrored.Filled.TrendingUp)
        TrendDirection.FALLING -> Triple("Azaldı", Color(0xFF2563EB), Icons.AutoMirrored.Filled.TrendingDown)
        TrendDirection.STABLE -> Triple("Sabit", Color(0xFF64748B), Icons.Filled.Remove)
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stats_trend_card_${summary.symbol.id}")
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = summary.symbol.name,
                        style = TextStyle(
                            fontFamily = VarelaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color(0xFF0F172A)
                        )
                    )
                    Text(
                        text = "Son 7 gün: ${summary.recent7DaysCount} · Bu ay: ${summary.currentMonthCount} · Toplam: ${summary.totalCount}",
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = trendColor.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = trendIcon,
                            contentDescription = trendLabel,
                            tint = trendColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = trendLabel,
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = trendColor
                            )
                        )
                    }
                }
            }

            if (summary.symbol.personalMeaning.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = themeColor.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Benim İçin Anlamı: ${summary.symbol.personalMeaning}",
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontSize = 12.5.sp,
                            color = Color(0xFF0F172A)
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
