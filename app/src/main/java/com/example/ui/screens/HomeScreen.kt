package com.example.ui.screens

import android.content.Context
import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Velocity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import com.example.dream.DreamCalendarManager
import com.example.dream.HomeCalendarMode
import com.example.dream.MonthlyCalendarCardMeta
import com.example.dream.WeeklyCalendarCardMeta
import com.example.dream.YearlyCalendarCardMeta
import com.example.ui.components.CardGlassHorizontalDivider
import com.example.ui.components.DeskClockDisplay
import com.example.ui.components.DeskClockStyle
import com.example.ui.components.MonthlyEditorialCardContent
import com.example.ui.components.PeriodDaysQuickPickerDialog
import com.example.ui.components.SleepStatusHeaderPanel
import com.example.ui.components.WeeklyEditorialCardContent
import com.example.ui.components.YearlyEditorialCardContent
import com.example.util.ClockColorPalettes
import com.example.util.SleepSessionManager
import com.example.util.WeatherRepository
import com.example.util.rememberBluetoothHeadsetStatus
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.ui.theme.PureWhite
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.ui.components.HtmlText
import com.example.ui.components.cleanCardArabicText
import com.example.ui.components.ArabicSeparatorManager
import com.example.ui.screens.filterBackground

private val htmlRegex = Regex("<[^>]*>")

@Composable
fun CardResumeButton(
    progress: com.example.ui.components.ReaderProgressSnapshot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val view = androidx.compose.ui.platform.LocalView.current
    val shape = RoundedCornerShape(if (compact) 11.dp else 14.dp)
    Surface(
        onClick = {
            com.example.util.AppHaptics.performClick(view, haptic)
            onClick()
        },
        shape = shape,
        color = Color(0xFFDC2626),
        contentColor = Color.White,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
        shadowElevation = 4.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 11.dp else 14.dp,
                vertical = if (compact) 6.dp else 9.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = if (progress.hasWordBookmark) {
                    Icons.Default.Bookmark
                } else {
                    Icons.Default.PlayArrow
                },
                contentDescription = "Kaldığın Yerden Aç",
                tint = Color.White,
                modifier = Modifier.size(if (compact) 13.dp else 15.dp)
            )
            Text(
                text = "${progress.mode.label} · s. ${progress.currentPage + 1}/${progress.totalPages}",
                style = TextStyle(
                    fontFamily = LocalTurkishFontFamily.current,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 11.sp else 12.5.sp,
                    color = Color.White
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun CardVisualDepthOverlay(
    hasCoverImage: Boolean,
    cornerRadius: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    if (!ElementVisibilityManager.showCardDepthEffect) return
    val shape = if (cornerRadius > 0.dp) RoundedCornerShape(cornerRadius) else RoundedCornerShape(0.dp)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = if (hasCoverImage) {
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.24f),
                        0.42f to Color.Black.copy(alpha = 0.14f),
                        1.0f to Color.Black.copy(alpha = 0.58f)
                    )
                } else {
                    Brush.verticalGradient(
                        0.0f to Color.White.copy(alpha = 0.08f),
                        0.38f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.24f)
                    )
                }
            )
            .then(
                if (cornerRadius > 0.dp) {
                    Modifier.border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.16f),
                        shape = shape
                    )
                } else {
                    Modifier
                }
            )
    )
}

@Composable
fun HomeCardStatusBadge(
    isTodayHizb: Boolean,
    isHatimCompleted: Boolean,
    compact: Boolean = false,
    fullWidth: Boolean = false,
    todayLabel: String = "Bugünün Hizbi",
    completedLabel: String = "Hatimde Okundu",
    modifier: Modifier = Modifier
) {
    if (!isTodayHizb && !isHatimCompleted) return
    val label = when {
        isTodayHizb && isHatimCompleted -> "$todayLabel · $completedLabel"
        isTodayHizb -> todayLabel
        else -> completedLabel
    }
    val containerColor = if (isTodayHizb) {
        Color(0xFFF59E0B).copy(alpha = 0.92f)
    } else {
        Color.White.copy(alpha = 0.20f)
    }
    val borderColor = if (isTodayHizb) {
        Color.White.copy(alpha = 0.55f)
    } else {
        Color.White.copy(alpha = 0.38f)
    }
    val contentColor = if (isTodayHizb) Color(0xFF0F172A) else Color.White
    val icon = if (isHatimCompleted && !isTodayHizb) Icons.Default.CheckCircle else Icons.Default.Today

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = if (fullWidth) {
            modifier
                .fillMaxWidth()
                .height(if (compact) 42.dp else 50.dp)
        } else {
            modifier
        }
    ) {
        Row(
            modifier = Modifier
                .then(if (fullWidth) Modifier.fillMaxSize() else Modifier)
                .padding(
                    horizontal = if (fullWidth) 16.dp else if (compact) 8.dp else 10.dp,
                    vertical = if (fullWidth) {
                        if (compact) 6.dp else 8.dp
                    } else {
                        if (compact) 4.dp else 5.dp
                    }
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (fullWidth) Arrangement.Center else Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(if (fullWidth) if (compact) 14.dp else 18.dp else if (compact) 11.dp else 13.dp)
            )
            if (fullWidth) {
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = LocalTurkishFontFamily.current,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (fullWidth) if (compact) 12.sp else 14.sp else if (compact) 10.sp else 11.sp,
                    letterSpacing = 0.3.sp,
                    color = contentColor
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * HomeScreen (Ana Ekran)
 * Hem dikey dairesel tam boy kart (Full Mod) hem de 16:9 oranında dikey liste (16:9 Modu) destekler.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    pagerState: PagerState,
    listState: LazyListState = rememberLazyListState(),
    filteredHomeCards: List<Int> = ZikirDataStore.getAllCardNumbers(),
    cardColorId: String = "blue",
    isMixedColors: Boolean = false,
    cardViewMode: String = "full",
    fullCardStyle: String = "style_1",
    themeColor: Color = MaterialTheme.colorScheme.primary,
    searchQuery: String = "",
    bottomOverlayPadding: Dp = 0.dp,
    onQuickSearchExample: ((String) -> Unit)? = null,
    onScrollStateChange: (Boolean) -> Unit = {},
    onCardClick: (Int) -> Unit = {},
    onResumeBadgeClick: (Int, com.example.ui.components.ReaderProgressSnapshot) -> Unit = { cardNum, _ -> onCardClick(cardNum) },
    calendarMode: HomeCalendarMode = HomeCalendarMode.DAILY,
    weeklyCards: List<WeeklyCalendarCardMeta> = emptyList(),
    monthlyCards: List<MonthlyCalendarCardMeta> = emptyList(),
    yearlyCard: YearlyCalendarCardMeta? = null,
    onSwitchCalendarMode: (HomeCalendarMode, Int?) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val statusBarTopDp = WindowInsets.statusBars.union(WindowInsets.displayCutout).asPaddingValues().calculateTopPadding()
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val topBarEstimatedHeight = statusBarHeight + 56.dp

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val activeCardViewMode = if (isLandscape && cardViewMode == "16_9") "full" else cardViewMode
    val activeFullCardStyle = if (isLandscape) "style_1" else fullCardStyle
    val isCanvasMode = activeCardViewMode == "canvas"
    val todayHizbCardNumber = remember {
        if (ZikirDataStore.CORE_CARD_COUNT > 0) DailyVirdHatimManager.getTodayHizb().cardNumber else -1
    }
    val todayCalendarCardNumber = remember(filteredHomeCards.size) {
        DreamCalendarManager.todayCardNumberIfActive()
    }
    val completedHizbCards = if (ZikirDataStore.CORE_CARD_COUNT > 0) {
        DailyVirdHatimManager.completedHizbCards
    } else {
        emptySet()
    }
    val activePageCount = when (calendarMode) {
        HomeCalendarMode.DAILY -> filteredHomeCards.size
        HomeCalendarMode.WEEKLY -> weeklyCards.size
        HomeCalendarMode.MONTHLY -> monthlyCards.size
        HomeCalendarMode.YEARLY -> if (yearlyCard != null) 1 else 0
    }

    if (activePageCount == 0) {
        LaunchedEffect(Unit) {
            onScrollStateChange(false)
        }
        Box(
            modifier = modifier
                .fillMaxSize()
                .filterBackground()
                .testTag("home_empty_state")
        )
        return
    }

    val recordedDayNumbers by remember {
        derivedStateOf {
            @Suppress("UNUSED_VARIABLE")
            val version = com.example.util.DayTrackerStorage.recordsVersion
            val textKeys = ZikirDataStore.zikirDataMap
                .filterValues { DreamCalendarManager.hasRecordedDream(it) }
                .keys
            val voiceKeys = com.example.util.DayTrackerStorage.voiceNotesByCard.keys
            val sleepKeys = com.example.util.DayTrackerStorage.sleepRecordsByCard.keys
            (textKeys + voiceKeys + sleepKeys).toSet()
        }
    }
    val searchMatchedDayNumbers = remember(searchQuery, filteredHomeCards) {
        if (searchQuery.isBlank()) null else filteredHomeCards.toSet()
    }
    val currentWeekIdx = remember(weeklyCards) {
        if (weeklyCards.isNotEmpty()) DreamCalendarManager.currentWeekPageIndex(weeklyCards) else 0
    }
    val currentMonthIdx = remember(monthlyCards) {
        if (monthlyCards.isNotEmpty()) DreamCalendarManager.currentMonthPageIndex(monthlyCards) else 0
    }
    var quickPickerMonth by remember { mutableStateOf<MonthlyCalendarCardMeta?>(null) }
    var quickPickerWeek by remember { mutableStateOf<WeeklyCalendarCardMeta?>(null) }

    val homeCtx = LocalContext.current
    val btStatus = rememberBluetoothHeadsetStatus()
    LaunchedEffect(Unit) {
        WeatherRepository.ensureLoaded(homeCtx)
        SleepSessionManager.ensureLoaded(homeCtx)
        WeatherRepository.refreshIfNeeded(homeCtx)
    }

    val activeClockStyle = DeskClockStyle.fromId(ElementVisibilityManager.deskClockStyle)
    val showCardClock = ElementVisibilityManager.showCardClock
    val showClockSeconds = ElementVisibilityManager.showDeskClockSeconds
    val cardClockPosition = ElementVisibilityManager.cardClockPosition
    val cardClockScale = ElementVisibilityManager.cardClockScale.coerceIn(0.55f, 1.45f)
    val isBottomRightClock = showCardClock && cardClockPosition == "sag_alt"
    val isTopSlotClock = showCardClock && !isBottomRightClock
    val cardClockAlignment = when (cardClockPosition) {
        "sol" -> Alignment.CenterStart
        "sag", "sag_alt" -> Alignment.CenterEnd
        else -> Alignment.Center
    }
    val topClockMaxHeight = ((if (isLandscape) 42f else 54f) * cardClockScale).coerceIn(24f, 84f).dp
    val bottomRightClockMaxHeight = ((if (isLandscape) 34f else 44f) * cardClockScale).coerceIn(22f, 64f).dp
    val showCardSleepBar = ElementVisibilityManager.isSleepBarVisibleForMode(calendarMode)
    val sleepBarColor = SleepSessionManager.resolveBarColor(ElementVisibilityManager.sleepBarColorId, themeColor)
    val sleepBarCornerRadiusDp = ElementVisibilityManager.sleepBarCornerRadiusDp
    val sleepBarHeightDp = ElementVisibilityManager.sleepBarHeightForMode(calendarMode)
    val sleepBarWidthFraction = ElementVisibilityManager.sleepBarWidthFraction
    val sleepBarAlpha = ElementVisibilityManager.sleepBarAlpha
    val showSleepBarLabel = ElementVisibilityManager.showSleepBarLabel
    val showCardWeather = ElementVisibilityManager.showCardWeather
    val showCardBluetooth = ElementVisibilityManager.showCardBluetooth
    val weatherSnapshot = WeatherRepository.snapshot
    val shouldTickClock = showCardClock && activeCardViewMode != "16_9" && calendarMode == HomeCalendarMode.DAILY
    val cardClockColor = remember(ElementVisibilityManager.deskClockTextColorId) {
        ClockColorPalettes.resolveColorOrNull(ElementVisibilityManager.deskClockTextColorId) ?: Color.White
    }
    var liveClockText by remember(showClockSeconds) {
        val pattern = if (showClockSeconds) "HH:mm:ss" else "HH:mm"
        mutableStateOf(LocalTime.now().format(DateTimeFormatter.ofPattern(pattern, Locale.US)))
    }
    LaunchedEffect(shouldTickClock, showClockSeconds) {
        if (shouldTickClock) {
            val formatter = DateTimeFormatter.ofPattern(
                if (showClockSeconds) "HH:mm:ss" else "HH:mm",
                Locale.US
            )
            while (true) {
                val now = LocalTime.now()
                liveClockText = now.format(formatter)
                val waitMs = if (showClockSeconds) {
                    (1000L - (now.nano / 1_000_000L)).coerceIn(100L, 1000L)
                } else {
                    ((60 - now.second) * 1000L - (now.nano / 1_000_000L)).coerceIn(500L, 60_000L)
                }
                delay(waitMs)
            }
        }
    }

    if (activeCardViewMode == "16_9") {
        // Report scroll state to top bar overlay architecture
        val isScrolledAwayFromTop by remember {
            derivedStateOf {
                listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
            }
        }

        LaunchedEffect(isScrolledAwayFromTop) {
            onScrollStateChange(isScrolledAwayFromTop)
        }

        if (calendarMode == HomeCalendarMode.DAILY) {
            val homeListPrewarmContext = LocalContext.current
            LaunchedEffect(
                listState.firstVisibleItemIndex,
                listState.isScrollInProgress,
                filteredHomeCards,
                ArabicSeparatorManager.separatorUpdateTrigger,
                ArabicSeparatorManager.separatorStyle,
                ArabicSeparatorManager.separatorSize,
                ArabicSeparatorManager.separatorColorId
            ) {
                if (listState.isScrollInProgress) return@LaunchedEffect
                val cardNumber = filteredHomeCards.getOrNull(listState.firstVisibleItemIndex) ?: return@LaunchedEffect
                kotlinx.coroutines.delay(120)
                val data = ZikirDataStore.getData(cardNumber)
                val (overrideStyle, overrideSize, overrideColorId) =
                    ArabicSeparatorManager.getZikirSeparatorOverrides(homeListPrewarmContext, cardNumber.toString())
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                    prewarmReaderContentCache(
                        arabicReading1 = data.arabicReading1,
                        virtuesAndSecrets = data.virtuesAndSecrets,
                        overrideStyle = overrideStyle,
                        overrideSize = overrideSize,
                        overrideColorId = overrideColorId
                    )
                }
            }
        }

        val homeListPrewarmContext = LocalContext.current
        LazyColumn(
            state = listState,
            modifier = modifier
                .fillMaxSize()
                .filterBackground()
                .testTag("home_16_9_list"),
            contentPadding = PaddingValues(
                start = 0.dp,
                end = 0.dp,
                top = topBarEstimatedHeight + 6.dp,
                bottom = 80.dp + bottomOverlayPadding
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (calendarMode != HomeCalendarMode.DAILY) {
                items(
                    count = activePageCount,
                    key = { index ->
                        when (calendarMode) {
                            HomeCalendarMode.WEEKLY -> "169_w_${weeklyCards.getOrNull(index)?.weekIndex ?: index}"
                            HomeCalendarMode.MONTHLY -> "169_m_${monthlyCards.getOrNull(index)?.monthIndex ?: index}"
                            HomeCalendarMode.YEARLY -> "169_y_${yearlyCard?.year ?: index}"
                            else -> index
                        }
                    },
                    contentType = { "home_16_9_period_card" }
                ) { index ->
                    val cardAccentColor = getCardBackgroundColor(
                        index = index,
                        isMixedColors = isMixedColors,
                        cardColorId = cardColorId
                    )
                    val counterLabel: String
                    val titleLabel: String
                    val subtitleLabel: String
                    val isCurrentPeriod: Boolean
                    val periodNoteCount: Int
                    val onPeriodCardClick: () -> Unit

                    when (calendarMode) {
                        HomeCalendarMode.WEEKLY -> {
                            val week = weeklyCards[index]
                            counterLabel = String.format("%02d", week.weekIndex)
                            titleLabel = "${week.weekIndex}. Hafta · ${week.rangeTitle}"
                            periodNoteCount = week.days.count { it.cardNumber != null && recordedDayNumbers.contains(it.cardNumber) }
                            subtitleLabel = "${week.days.count { it.isInYear }} Gün · $periodNoteCount Not"
                            isCurrentPeriod = week.isCurrentWeek
                            onPeriodCardClick = { quickPickerWeek = week }
                        }
                        HomeCalendarMode.MONTHLY -> {
                            val month = monthlyCards[index]
                            counterLabel = String.format("%02d", month.monthIndex)
                            titleLabel = "${month.monthName} ${month.year}"
                            periodNoteCount = month.days.count { recordedDayNumbers.contains(it.cardNumber) }
                            subtitleLabel = "${month.days.size} Gün · $periodNoteCount Not"
                            isCurrentPeriod = month.isCurrentMonth
                            onPeriodCardClick = { quickPickerMonth = month }
                        }
                        else -> {
                            val year = yearlyCard!!
                            counterLabel = year.year.toString()
                            titleLabel = "${year.year} Yılı Takvimi"
                            periodNoteCount = year.months.sumOf { m -> m.days.count { recordedDayNumbers.contains(it.cardNumber) } }
                            subtitleLabel = "12 Ay · $periodNoteCount Not"
                            isCurrentPeriod = true
                            onPeriodCardClick = {
                                quickPickerMonth = year.months.getOrNull(currentMonthIdx) ?: year.months.firstOrNull()
                            }
                        }
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clickable(onClick = onPeriodCardClick)
                            .testTag("home_16_9_period_card_$index"),
                        shape = RoundedCornerShape(0.dp),
                        colors = CardDefaults.cardColors(containerColor = cardAccentColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(cardAccentColor)
                        ) {
                            CardVisualDepthOverlay(hasCoverImage = false, cornerRadius = 0.dp)
                            if (isCurrentPeriod || periodNoteCount > 0) {
                                HomeCardStatusBadge(
                                    isTodayHizb = isCurrentPeriod,
                                    isHatimCompleted = periodNoteCount > 0,
                                    compact = true,
                                    todayLabel = when (calendarMode) {
                                        HomeCalendarMode.WEEKLY -> "Bu Hafta"
                                        HomeCalendarMode.MONTHLY -> "Bu Ay"
                                        else -> "Bu Yıl"
                                    },
                                    completedLabel = "$periodNoteCount Not",
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(10.dp)
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text(
                                    text = counterLabel,
                                    style = TextStyle(
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.ExtraLight,
                                        fontSize = 44.sp,
                                        lineHeight = 44.sp,
                                        letterSpacing = (-1).sp,
                                        color = Color.White
                                    )
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = titleLabel,
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color.White
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = subtitleLabel,
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 11.5.sp,
                                        color = Color.White.copy(alpha = 0.85f)
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            } else {
            items(
                count = filteredHomeCards.size,
                key = { index -> filteredHomeCards[index] },
                contentType = { "home_16_9_card" }
            ) { index ->
                val cardNumber = filteredHomeCards[index]
                val cardAccentColor = getCardBackgroundColor(
                    index = index,
                    isMixedColors = isMixedColors,
                    cardColorId = cardColorId
                )
                val zikirData = ZikirDataStore.getData(cardNumber)
                val customTitle = zikirData.title
                val displayTitle = customTitle.takeIf { !it.isNullOrBlank() } ?: "${ZikirDataStore.getTurkishOrdinal(cardNumber)} Bölüm"

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clickable { onCardClick(cardNumber) }
                        .testTag("home_16_9_card_$cardNumber"),
                    shape = RoundedCornerShape(0.dp),
                    colors = CardDefaults.cardColors(containerColor = cardAccentColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(cardAccentColor)
                    ) {
                        val has169Cover = ElementVisibilityManager.showCustomCoverImages && !zikirData.coverImageUri169.isNullOrBlank()
                        if (has169Cover) {
                            AsyncImage(
                                model = zikirData.coverImageUri169,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        CardVisualDepthOverlay(
                            hasCoverImage = has169Cover,
                            cornerRadius = 0.dp
                        )

                        val calendarMeta = remember(cardNumber) {
                            if (com.example.dream.DreamCalendarManager.isCalendarSeeded) {
                                com.example.dream.DreamCalendarManager.getCardMeta(cardNumber)
                            } else null
                        }

                        val cardProgressRev = com.example.ui.components.readerProgressRevision
                        val cardProgress = remember(cardNumber, cardProgressRev) {
                            com.example.ui.components.loadReaderProgressSnapshot(homeListPrewarmContext, cardNumber.toString())
                        }
                        val showResumePill = cardProgress.hasWordBookmark
                        val short169Subtitle = remember(zikirData.cardSubtitle, zikirData.userNote) {
                            val raw = if (calendarMeta != null && zikirData.userNote.isNotBlank()) {
                                zikirData.userNote
                            } else {
                                zikirData.cardSubtitle
                            }
                            raw?.replace(htmlRegex, "")?.trim().orEmpty()
                        }

                        if (showResumePill) {
                            CardResumeButton(
                                progress = cardProgress,
                                compact = true,
                                onClick = { onResumeBadgeClick(cardNumber, cardProgress) },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(8.dp)
                                    .testTag("home_16_9_resume_$cardNumber")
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
                                    text = String.format("%02d", calendarMeta?.dayOfMonth ?: cardNumber),
                                    style = TextStyle(
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.ExtraLight,
                                        fontSize = 46.sp,
                                        lineHeight = 46.sp,
                                        letterSpacing = (-1).sp,
                                        color = Color.White
                                    ),
                                    modifier = Modifier.testTag("home_16_9_number_$cardNumber")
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
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("home_16_9_text_$cardNumber")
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
    } else {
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

        val homeFullPrewarmContext = LocalContext.current
        LaunchedEffect(
            pagerState.currentPage,
            pagerState.isScrollInProgress,
            filteredHomeCards,
            calendarMode,
            ArabicSeparatorManager.separatorUpdateTrigger,
            ArabicSeparatorManager.separatorStyle,
            ArabicSeparatorManager.separatorSize,
            ArabicSeparatorManager.separatorColorId
        ) {
            if (calendarMode != HomeCalendarMode.DAILY || pagerState.isScrollInProgress) return@LaunchedEffect
            val cardNumber = filteredHomeCards.getOrNull(pagerState.currentPage) ?: return@LaunchedEffect
            kotlinx.coroutines.delay(120)
            val data = ZikirDataStore.getData(cardNumber)
            val (overrideStyle, overrideSize, overrideColorId) =
                ArabicSeparatorManager.getZikirSeparatorOverrides(homeFullPrewarmContext, cardNumber.toString())
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                prewarmReaderContentCache(
                    arabicReading1 = data.arabicReading1,
                    virtuesAndSecrets = data.virtuesAndSecrets,
                    overrideStyle = overrideStyle,
                    overrideSize = overrideSize,
                    overrideColorId = overrideColorId
                )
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

        val homeNestedScrollConnection = remember(pagerState, activePageCount, maxStretchPx) {
            object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {
                override fun onPreScroll(
                    available: androidx.compose.ui.geometry.Offset,
                    source: androidx.compose.ui.input.nestedscroll.NestedScrollSource
                ): androidx.compose.ui.geometry.Offset {
                    val delta = available.y
                    val isSingleCard = activePageCount <= 1
                    val isLastCard = activePageCount > 0 &&
                        pagerState.currentPage == (activePageCount - 1) &&
                        kotlin.math.abs(pagerState.currentPageOffsetFraction) < 0.01f

                    if (source == androidx.compose.ui.input.nestedscroll.NestedScrollSource.Drag) {
                        if (isLastCard && delta < 0f) {
                            if (downStretchOffset > 0f) {
                                springJob?.cancel()
                                springJob = null
                                val newOffset = (downStretchOffset - (-delta) * 0.85f).coerceAtLeast(0f)
                                val consumed = (downStretchOffset - newOffset) / 0.85f
                                downStretchOffset = newOffset
                                return androidx.compose.ui.geometry.Offset(0f, -consumed)
                            }
                            springJob?.cancel()
                            springJob = null
                            val current = upStretchOffset
                            val resistance = (1f - (current / maxStretchPx).coerceIn(0f, 0.85f)) * 0.12f
                            upStretchOffset = (current - delta * resistance).coerceIn(0f, maxStretchPx)
                            return androidx.compose.ui.geometry.Offset(0f, available.y)
                        } else if (delta > 0f && upStretchOffset > 0f) {
                            springJob?.cancel()
                            springJob = null
                            val newOffset = (upStretchOffset - delta * 0.85f).coerceAtLeast(0f)
                            val consumed = (upStretchOffset - newOffset) / 0.85f
                            upStretchOffset = newOffset
                            return androidx.compose.ui.geometry.Offset(0f, consumed)
                        } else if (isSingleCard && delta > 0f) {
                            springJob?.cancel()
                            springJob = null
                            val current = downStretchOffset
                            val resistance = (1f - (current / maxStretchPx).coerceIn(0f, 0.85f)) * 0.12f
                            downStretchOffset = (current + delta * resistance).coerceIn(0f, maxStretchPx)
                            return androidx.compose.ui.geometry.Offset(0f, available.y)
                        } else if (delta < 0f && downStretchOffset > 0f) {
                            springJob?.cancel()
                            springJob = null
                            val newOffset = (downStretchOffset - (-delta) * 0.85f).coerceAtLeast(0f)
                            val consumed = (downStretchOffset - newOffset) / 0.85f
                            downStretchOffset = newOffset
                            return androidx.compose.ui.geometry.Offset(0f, -consumed)
                        }
                    }
                    return androidx.compose.ui.geometry.Offset.Zero
                }

                override suspend fun onPreFling(available: androidx.compose.ui.unit.Velocity): androidx.compose.ui.unit.Velocity {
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
                    val isLastCard = activePageCount > 0 &&
                        pagerState.currentPage == (activePageCount - 1)
                    if (isLastCard && available.y < 0f) {
                        return available
                    }
                    return androidx.compose.ui.unit.Velocity.Zero
                }
            }
        }

        VerticalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            key = { page ->
                when (calendarMode) {
                    HomeCalendarMode.DAILY -> filteredHomeCards.getOrNull(page) ?: page
                    HomeCalendarMode.WEEKLY -> "w_${weeklyCards.getOrNull(page)?.weekIndex ?: page}"
                    HomeCalendarMode.MONTHLY -> "m_${monthlyCards.getOrNull(page)?.monthIndex ?: page}"
                    HomeCalendarMode.YEARLY -> "y_${yearlyCard?.year ?: page}"
                }
            },
            modifier = modifier
                .fillMaxSize()
                .nestedScroll(homeNestedScrollConnection)
                .filterBackground()
                .testTag("full_kart_vertical_pager"),
            contentPadding = if (isCanvasMode) {
                PaddingValues(0.dp)
            } else {
                PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = topBarEstimatedHeight + 4.dp,
                    bottom = 12.dp + bottomOverlayPadding
                )
            },
            pageSpacing = if (isCanvasMode) 0.dp else 16.dp
        ) { page ->
            if (page >= activePageCount) return@VerticalPager
            val cardAccentColor = getCardBackgroundColor(
                index = page,
                isMixedColors = isMixedColors,
                cardColorId = cardColorId
            )

            if (calendarMode != HomeCalendarMode.DAILY) {
                Card(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val lastPageIndex = (activePageCount - 1).coerceAtLeast(0)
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
                        .clickable { onCardClick(todayCalendarCardNumber.coerceAtLeast(1)) }
                        .testTag("full_kart_period_card_${calendarMode.key}_$page"),
                    shape = if (isCanvasMode) RectangleShape else RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = cardAccentColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isCanvasMode) 0.dp else 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(cardAccentColor)
                    ) {
                        CardVisualDepthOverlay(
                            hasCoverImage = false,
                            cornerRadius = if (isCanvasMode) 0.dp else 24.dp
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    start = if (isLandscape) 18.dp else 20.dp,
                                    end = if (isLandscape) 18.dp else 20.dp,
                                    top = if (isCanvasMode) topBarEstimatedHeight + 4.dp else 18.dp,
                                    bottom = if (isCanvasMode) 22.dp + bottomOverlayPadding else 18.dp
                                )
                        ) {
                            val weekMeta = if (calendarMode == HomeCalendarMode.WEEKLY) weeklyCards.getOrNull(page) else null
                            val monthMeta = if (calendarMode == HomeCalendarMode.MONTHLY) monthlyCards.getOrNull(page) else null
                            val yearMeta = if (calendarMode == HomeCalendarMode.YEARLY) yearlyCard else null

                            val scrollToPeriodPage: (Int) -> Unit = { targetPage ->
                                if (targetPage in 0 until activePageCount) {
                                    coroutineScope.launch {
                                        try {
                                            pagerState.animateScrollToPage(targetPage)
                                        } catch (_: Exception) {
                                            pagerState.scrollToPage(targetPage)
                                        }
                                    }
                                }
                            }

                            when {
                                weekMeta != null -> {
                                    WeeklyEditorialCardContent(
                                        weekMeta = weekMeta,
                                        canPrevWeek = page > 0,
                                        canNextWeek = page < weeklyCards.lastIndex,
                                        recordedDayNumbers = recordedDayNumbers,
                                        searchMatchedDayNumbers = searchMatchedDayNumbers,
                                        cardBackgroundColor = cardAccentColor,
                                        accentColor = sleepBarColor,
                                        isLandscape = isLandscape,
                                        onPrevWeek = { scrollToPeriodPage(page - 1) },
                                        onNextWeek = { scrollToPeriodPage(page + 1) },
                                        onDayClick = onCardClick,
                                        showSleepBar = showCardSleepBar,
                                        sleepBarHeightDp = sleepBarHeightDp,
                                        sleepBarCornerRadiusDp = sleepBarCornerRadiusDp,
                                        sleepBarWidthFraction = sleepBarWidthFraction,
                                        sleepBarAlpha = sleepBarAlpha,
                                        showSleepBarLabel = showSleepBarLabel,
                                        showWeather = showCardWeather,
                                        weatherSnapshot = weatherSnapshot
                                    )
                                }
                                monthMeta != null -> {
                                    MonthlyEditorialCardContent(
                                        monthMeta = monthMeta,
                                        canPrevMonth = page > 0,
                                        canNextMonth = page < monthlyCards.lastIndex,
                                        recordedDayNumbers = recordedDayNumbers,
                                        searchMatchedDayNumbers = searchMatchedDayNumbers,
                                        cardBackgroundColor = cardAccentColor,
                                        accentColor = sleepBarColor,
                                        isLandscape = isLandscape,
                                        onPrevMonth = { scrollToPeriodPage(page - 1) },
                                        onNextMonth = { scrollToPeriodPage(page + 1) },
                                        onDayClick = onCardClick,
                                        showSleepBar = showCardSleepBar,
                                        sleepBarHeightDp = sleepBarHeightDp,
                                        sleepBarCornerRadiusDp = sleepBarCornerRadiusDp,
                                        sleepBarWidthFraction = sleepBarWidthFraction,
                                        sleepBarAlpha = sleepBarAlpha,
                                        showSleepBarLabel = showSleepBarLabel,
                                        showWeather = showCardWeather,
                                        weatherSnapshot = weatherSnapshot
                                    )
                                }
                                yearMeta != null -> {
                                    YearlyEditorialCardContent(
                                        yearMeta = yearMeta,
                                        recordedDayNumbers = recordedDayNumbers,
                                        searchMatchedDayNumbers = searchMatchedDayNumbers,
                                        cardBackgroundColor = cardAccentColor,
                                        accentColor = sleepBarColor,
                                        isLandscape = isLandscape,
                                        onMonthClick = { quickPickerMonth = it },
                                        showSleepBar = showCardSleepBar,
                                        sleepBarHeightDp = sleepBarHeightDp,
                                        sleepBarCornerRadiusDp = sleepBarCornerRadiusDp,
                                        sleepBarWidthFraction = sleepBarWidthFraction,
                                        sleepBarAlpha = sleepBarAlpha,
                                        showSleepBarLabel = showSleepBarLabel,
                                        showWeather = showCardWeather,
                                        weatherSnapshot = weatherSnapshot
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
            val cardNumber = filteredHomeCards[page]
            val zikirData = ZikirDataStore.getData(cardNumber)
            val customTitle = zikirData.title
            val rawTitle = customTitle.takeIf { !it.isNullOrBlank() } ?: "${ZikirDataStore.getTurkishOrdinal(cardNumber)} Bölüm"
            val displayTitle = remember(rawTitle) { rawTitle.replace(htmlRegex, "").trim() }

            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val lastPageIndex = (filteredHomeCards.size - 1).coerceAtLeast(0)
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
                    .clickable { onCardClick(cardNumber) }
                    .testTag("full_kart_card_$cardNumber"),
                shape = if (isCanvasMode) RectangleShape else RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = cardAccentColor),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isCanvasMode) 0.dp else 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(cardAccentColor)
                ) {
                    val hasFullCover = ElementVisibilityManager.showCustomCoverImages && !zikirData.coverImageUri.isNullOrBlank()
                    if (hasFullCover) {
                        AsyncImage(
                            model = zikirData.coverImageUri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    CardVisualDepthOverlay(
                        hasCoverImage = hasFullCover,
                        cornerRadius = if (isCanvasMode) 0.dp else 24.dp
                    )

                    val calendarMeta = remember(cardNumber) {
                        if (com.example.dream.DreamCalendarManager.isCalendarSeeded) {
                            com.example.dream.DreamCalendarManager.getCardMeta(cardNumber)
                        } else null
                    }
                    val displayCounterValue = calendarMeta?.dayOfMonth ?: cardNumber

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                start = 16.dp,
                                end = 16.dp,
                                top = if (isCanvasMode) statusBarTopDp + 12.dp else 18.dp,
                                bottom = if (isCanvasMode) 24.dp + bottomOverlayPadding else 22.dp
                            )
                    ) {
                        val context = LocalContext.current
                        val zikirKey = cardNumber.toString()
                        val rawSubtitle = when {
                            calendarMeta != null && zikirData.userNote.isNotBlank() -> zikirData.userNote
                            !zikirData.cardSubtitle.isNullOrBlank() -> zikirData.cardSubtitle!!
                            else -> zikirData.turkishTranslation
                        }
                        val cleanTurkish = remember(rawSubtitle) { rawSubtitle.replace(htmlRegex, "").trim() }
                        val progressRev = com.example.ui.components.readerProgressRevision
                        val cardProgress = remember(zikirKey, progressRev) {
                            com.example.ui.components.loadReaderProgressSnapshot(context, zikirKey)
                        }
                        val showResumeBadge = cardProgress.hasWordBookmark
                        val showCalendarHeader = calendarMeta != null
                        val showTitleOnCover = ElementVisibilityManager.showCardTitle && displayTitle.isNotEmpty()
                        val displayTitleWithoutDay = remember(
                            displayTitle,
                            calendarMeta,
                            ElementVisibilityManager.showCardCounter
                        ) {
                            if (ElementVisibilityManager.showCardCounter && calendarMeta != null) {
                                displayTitle
                                    .replaceFirst(Regex("^0?${calendarMeta.dayOfMonth}[\\s.\\-·]+"), "")
                                    .trim()
                                    .ifEmpty { displayTitle }
                            } else {
                                displayTitle
                            }
                        }
                        val hasTurkishSummary = cleanTurkish.isNotEmpty() && ElementVisibilityManager.showFullTurkishMeaning
                        val isRepeatingCalendarTitle = calendarMeta != null && displayTitle == calendarMeta.displayTitle
                        val isRepeatingCalendarSubtitle = calendarMeta != null && cleanTurkish == calendarMeta.subtitle
                        val showCustomTitleInTopSlot = showTitleOnCover && !(showCardClock && isRepeatingCalendarTitle)
                        val showCustomSummaryInTopSlot = hasTurkishSummary && !(showCardClock && isRepeatingCalendarSubtitle)
                        val hasStatusHeaderPanel = showCalendarHeader || isTopSlotClock || showCardSleepBar || showCardWeather || (showCardBluetooth && btStatus.isConnected)
                        val hasCoverPreviewContent = hasStatusHeaderPanel || showCustomTitleInTopSlot || showCustomSummaryInTopSlot
                        val onCalendarDaySelect: (Int) -> Unit = { targetCard ->
                            val targetPage = filteredHomeCards.indexOf(targetCard)
                            if (targetPage >= 0) {
                                coroutineScope.launch {
                                    try {
                                        pagerState.animateScrollToPage(targetPage)
                                    } catch (_: Exception) {
                                        pagerState.scrollToPage(targetPage)
                                    }
                                }
                            }
                        }

                    if (activeFullCardStyle == "style_1") {
                        // Düzen 1: Üstte Takvim Şeridi, Altında Canlı Saat (konum & boyut ayarlı), Sol Altta Kalın Turuncu Gün Numarası
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 2.dp, vertical = 2.dp)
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
                                    if (hasStatusHeaderPanel) {
                                        SleepStatusHeaderPanel(
                                            calendarMeta = calendarMeta,
                                            filteredHomeCards = filteredHomeCards,
                                            todayCardNumber = todayCalendarCardNumber,
                                            onSelectCardNumber = onCalendarDaySelect,
                                            formattedClockText = liveClockText,
                                            clockStyle = activeClockStyle,
                                            clockColor = cardClockColor,
                                            showTopClock = isTopSlotClock,
                                            clockAlignment = cardClockAlignment,
                                            clockScale = cardClockScale,
                                            topClockMaxHeight = topClockMaxHeight,
                                            showSleepBar = showCardSleepBar,
                                            sleepBarColor = sleepBarColor,
                                            sleepBarCornerRadiusDp = sleepBarCornerRadiusDp,
                                            sleepBarHeightDp = sleepBarHeightDp,
                                            sleepBarWidthFraction = sleepBarWidthFraction,
                                            sleepBarAlpha = sleepBarAlpha,
                                            showSleepBarLabel = showSleepBarLabel,
                                            showWeather = showCardWeather,
                                            weatherSnapshot = weatherSnapshot,
                                            showBluetooth = showCardBluetooth,
                                            bluetoothStatus = btStatus,
                                            compact = isLandscape,
                                            modifier = Modifier.testTag("full_kart_status_panel_$cardNumber")
                                        )
                                        if (showCustomTitleInTopSlot || showCustomSummaryInTopSlot) {
                                            Spacer(modifier = Modifier.height(if (isLandscape) 6.dp else 10.dp))
                                        }
                                    }

                                    if (showCustomTitleInTopSlot) {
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
                                                .testTag("full_kart_cover_title_$cardNumber")
                                        )
                                    }

                                    if (showCustomTitleInTopSlot && showCustomSummaryInTopSlot) {
                                        Spacer(modifier = Modifier.height(cardVerticalSpacing))
                                        CardGlassHorizontalDivider()
                                        Spacer(modifier = Modifier.height(cardVerticalSpacing))
                                    }

                                    if (showCustomSummaryInTopSlot) {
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
                                                .testTag("full_kart_turkish_$cardNumber")
                                        )
                                    }

                                }
                            } else {
                                if (ElementVisibilityManager.showCardTitle) {
                                    // Metin/özet henüz yoksa zarif ortalanmış Bölüm Kapağı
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
                                                .testTag("full_kart_cover_title_$cardNumber")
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
                                    }
                                }
                            }

                            // Alt Kısım: Üst Satırda Numara ve Sağda Kaldığın Yer Rozeti, Alt Satırda Tam Genişlik Bölüm Başlığı
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .padding(horizontal = 2.dp, vertical = 2.dp),
                                horizontalAlignment = Alignment.Start
                            ) {
                                val showBottomCounter = ElementVisibilityManager.showCardCounter
                                if (showBottomCounter || showResumeBadge || isBottomRightClock) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = if (showBottomCounter) Arrangement.SpaceBetween else Arrangement.End,
                                        verticalAlignment = Alignment.Bottom
                                    ) {
                                        if (showBottomCounter) {
                                            Text(
                                                text = displayCounterValue.toString(),
                                                style = TextStyle(
                                                    fontFamily = FontFamily.SansSerif,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = if (isLandscape) 46.sp else 64.sp,
                                                    lineHeight = if (isLandscape) 46.sp else 64.sp,
                                                    letterSpacing = (-1.5).sp,
                                                    color = sleepBarColor,
                                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                                ),
                                                modifier = Modifier
                                                    .padding(bottom = 2.dp)
                                                    .testTag("full_kart_number_$cardNumber")
                                            )
                                        }
                                        if (isBottomRightClock || showResumeBadge) {
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(start = if (showBottomCounter) 10.dp else 0.dp, bottom = 4.dp),
                                                horizontalAlignment = Alignment.End,
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                if (isBottomRightClock) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .testTag("full_kart_clock_$cardNumber"),
                                                        contentAlignment = Alignment.CenterEnd
                                                    ) {
                                                        DeskClockDisplay(
                                                            formattedTime = liveClockText,
                                                            style = activeClockStyle,
                                                            fgPrimary = cardClockColor,
                                                            baseFontSize = (32f * cardClockScale).sp,
                                                            isExpanded = true,
                                                            isDeskClock = false,
                                                            maxClockHeight = bottomRightClockMaxHeight,
                                                            contentAlignment = Alignment.CenterEnd,
                                                            modifier = Modifier.fillMaxWidth()
                                                        )
                                                    }
                                                }
                                                if (showResumeBadge) {
                                                    CardResumeButton(
                                                        progress = cardProgress,
                                                        onClick = { onResumeBadgeClick(cardNumber, cardProgress) },
                                                        modifier = Modifier.testTag("full_kart_resume_$cardNumber")
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                if (ElementVisibilityManager.showCardTitle) {
                                    val bottomLabel = if (hasCoverPreviewContent) {
                                        displayTitleWithoutDay.uppercase()
                                    } else {
                                        "${ZikirDataStore.getTurkishOrdinal(cardNumber).uppercase()} BÖLÜM"
                                    }
                                    Text(
                                        text = bottomLabel,
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            letterSpacing = 1.1.sp,
                                            color = Color.White
                                        ),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 3.dp)
                                            .testTag("full_kart_title_$cardNumber")
                                    )
                                }
                            }
                        }
                    } else {
                        // 2. Görünüm: Modern Editoryal Bölüm Kapağı Düzeni
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 2.dp, vertical = 4.dp)
                        ) {
                            val bottomAccessoryReserve = when {
                                isBottomRightClock && showResumeBadge -> 112.dp
                                isBottomRightClock -> 68.dp
                                showResumeBadge -> 46.dp
                                else -> 0.dp
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(bottom = bottomAccessoryReserve)
                            ) {
                                // 1. Üst Bölüm: Kalın Turuncu Numara & Başlık
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    if (ElementVisibilityManager.showCardCounter) {
                                        Text(
                                            text = displayCounterValue.toString(),
                                            style = TextStyle(
                                                fontFamily = FontFamily.SansSerif,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 64.sp,
                                                lineHeight = 64.sp,
                                                letterSpacing = (-1.5).sp,
                                                color = sleepBarColor,
                                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                                            ),
                                            modifier = Modifier.testTag("full_kart_number_$cardNumber")
                                        )
                                    }
                                    if (ElementVisibilityManager.showCardTitle) {
                                        Text(
                                            text = displayTitleWithoutDay.uppercase(),
                                            style = TextStyle(
                                                fontFamily = LocalTurkishFontFamily.current,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.5.sp,
                                                letterSpacing = 1.1.sp,
                                                color = Color.White
                                            ),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // 2. Orta Bölüm: Tarih, Canlı Saat, Takip Barı, Hava Durumu & Bluetooth
                                if (hasStatusHeaderPanel) {
                                    SleepStatusHeaderPanel(
                                        calendarMeta = calendarMeta,
                                        filteredHomeCards = filteredHomeCards,
                                        todayCardNumber = todayCalendarCardNumber,
                                        onSelectCardNumber = onCalendarDaySelect,
                                        formattedClockText = liveClockText,
                                        clockStyle = activeClockStyle,
                                        clockColor = cardClockColor,
                                        showTopClock = isTopSlotClock,
                                        clockAlignment = cardClockAlignment,
                                        clockScale = cardClockScale,
                                        topClockMaxHeight = topClockMaxHeight,
                                        showSleepBar = showCardSleepBar,
                                        sleepBarColor = sleepBarColor,
                                        sleepBarCornerRadiusDp = sleepBarCornerRadiusDp,
                                        sleepBarHeightDp = sleepBarHeightDp,
                                        sleepBarWidthFraction = sleepBarWidthFraction,
                                        sleepBarAlpha = sleepBarAlpha,
                                        showSleepBarLabel = showSleepBarLabel,
                                        showWeather = showCardWeather,
                                        weatherSnapshot = weatherSnapshot,
                                        showBluetooth = showCardBluetooth,
                                        bluetoothStatus = btStatus,
                                        compact = isLandscape,
                                        modifier = Modifier
                                            .padding(vertical = 4.dp)
                                            .testTag("full_kart_status_panel_$cardNumber")
                                    )
                                }

                                Spacer(modifier = Modifier.weight(0.5f))
                                if (!hasStatusHeaderPanel && !hasTurkishSummary) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CardGlassHorizontalDivider(widthFraction = 0.36f)
                                    }
                                }
                                Spacer(modifier = Modifier.weight(0.5f))

                                // 3. Alt Bölüm: Sol Vurgu Çizgili Kısa Türkçe Özet Bloğu
                                if (showCustomSummaryInTopSlot) {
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
                                                .testTag("full_kart_turkish_$cardNumber")
                                        )
                                    }
                                }
                            }

                            if (isBottomRightClock || showResumeBadge) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.BottomEnd),
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (isBottomRightClock) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("full_kart_clock_$cardNumber"),
                                            contentAlignment = Alignment.CenterEnd
                                        ) {
                                            DeskClockDisplay(
                                                formattedTime = liveClockText,
                                                style = activeClockStyle,
                                                fgPrimary = cardClockColor,
                                                baseFontSize = (32f * cardClockScale).sp,
                                                isExpanded = true,
                                                isDeskClock = false,
                                                maxClockHeight = bottomRightClockMaxHeight,
                                                contentAlignment = Alignment.CenterEnd,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                    if (showResumeBadge) {
                                        CardResumeButton(
                                            progress = cardProgress,
                                            onClick = { onResumeBadgeClick(cardNumber, cardProgress) },
                                            modifier = Modifier.testTag("full_kart_resume_$cardNumber")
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

    val activeMonthPicker = quickPickerMonth
    val activeWeekPicker = quickPickerWeek
    if (activeMonthPicker != null) {
        val monthNoteCount = activeMonthPicker.days.count { recordedDayNumbers.contains(it.cardNumber) }
        PeriodDaysQuickPickerDialog(
            title = "${activeMonthPicker.monthName} ${activeMonthPicker.year}",
            subtitle = "${activeMonthPicker.days.size} Gün · $monthNoteCount Not",
            monthMeta = activeMonthPicker,
            recordedDayNumbers = recordedDayNumbers,
            themeColor = themeColor,
            accentCounterColor = sleepBarColor,
            onDismiss = { quickPickerMonth = null },
            onDayClick = onCardClick,
            onSwitchToMonthly = if (calendarMode == HomeCalendarMode.YEARLY || activeCardViewMode == "16_9") {
                { targetMonthIdx ->
                    onSwitchCalendarMode(HomeCalendarMode.MONTHLY, targetMonthIdx)
                }
            } else null
        )
    } else if (activeWeekPicker != null) {
        val weekNoteCount = activeWeekPicker.days.count { it.cardNumber != null && recordedDayNumbers.contains(it.cardNumber) }
        PeriodDaysQuickPickerDialog(
            title = "${activeWeekPicker.weekIndex}. Hafta",
            subtitle = "${activeWeekPicker.rangeTitle} · $weekNoteCount Not",
            weekMeta = activeWeekPicker,
            recordedDayNumbers = recordedDayNumbers,
            themeColor = themeColor,
            accentCounterColor = sleepBarColor,
            onDismiss = { quickPickerWeek = null },
            onDayClick = onCardClick
        )
    }
}
}
