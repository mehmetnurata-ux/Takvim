package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.dream.DreamCalendarManager
import com.example.dream.MonthlyCalendarCardMeta
import com.example.dream.WeeklyCalendarCardMeta
import com.example.dream.YearlyCalendarCardMeta
import com.example.ui.screens.ZikirDataStore
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.ui.theme.PureWhite
import com.example.util.AppHaptics
import com.example.util.DayTrackerStorage
import com.example.util.WeatherRepository
import com.example.util.WeatherSnapshot
import java.time.LocalDate
import java.util.Locale

private val periodHtmlRegex = Regex("<[^>]*>")

internal fun extractDayNoteSummary(cardNumber: Int): String {
    val data = ZikirDataStore.getData(cardNumber)
    val raw = when {
        data.userNote.isNotBlank() -> data.userNote
        data.turkishTranslation.isNotBlank() -> data.turkishTranslation
        data.virtuesAndSecrets.isNotBlank() -> data.virtuesAndSecrets
        data.arabicReading2.isNotBlank() -> data.arabicReading2
        else -> ""
    }
    val textSummary = raw.replace(periodHtmlRegex, "").replace(Regex("\\s+"), " ").trim()
    return textSummary.ifEmpty { DayTrackerStorage.buildDaySummaryLabel(cardNumber) }
}

private fun accentTextContrast(accent: Color): Color {
    val lum = 0.299f * accent.red + 0.587f * accent.green + 0.114f * accent.blue
    return if (lum > 0.58f) Color(0xFF111827) else Color.White
}

/**
 * Haftalık Mod (Editoryal & 7 dairesel gün satırı):
 * Sol üstte sayaç renginde hafta numarası + altında HAFTA etiketi,
 * sağ üstte tarih aralığı, kartın tam ortasında 7 dokunmatik gün dairesi,
 * sol altta sayaç renginde yıl ve sağ altta not özeti.
 */
@Composable
fun WeeklyEditorialCardContent(
    weekMeta: WeeklyCalendarCardMeta,
    canPrevWeek: Boolean,
    canNextWeek: Boolean,
    recordedDayNumbers: Set<Int>,
    searchMatchedDayNumbers: Set<Int>?,
    cardBackgroundColor: Color,
    accentColor: Color,
    isLandscape: Boolean,
    onPrevWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onDayClick: (Int) -> Unit,
    showSleepBar: Boolean = true,
    sleepBarHeightDp: Float = 56f,
    sleepBarCornerRadiusDp: Float = 16f,
    sleepBarWidthFraction: Float = 1.0f,
    sleepBarAlpha: Float = 1.0f,
    showSleepBarLabel: Boolean = true,
    showWeather: Boolean = true,
    weatherSnapshot: WeatherSnapshot = WeatherRepository.snapshot,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val isLightCard = cardBackgroundColor.luminance() > 0.58f
    val primaryInk = if (isLightCard) Color(0xFF141414) else Color.White
    val mutedInk = primaryInk.copy(alpha = 0.56f)
    val accentInk = accentTextContrast(accentColor)
    val scrollState = rememberScrollState()

    val weekNoteCount = remember(weekMeta, recordedDayNumbers) {
        weekMeta.days.count { it.cardNumber != null && recordedDayNumbers.contains(it.cardNumber) }
    }
    val today = remember { LocalDate.now() }
    val recordedSlots = remember(weekMeta, recordedDayNumbers) {
        weekMeta.days.filter { it.cardNumber != null && recordedDayNumbers.contains(it.cardNumber) }
    }

    val topHeaderSection: @Composable () -> Unit = {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 1. Üst Bölüm: Sol üstte hafta sayısı & HAFTA, sağ üstte hafta tarih aralığı
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = weekMeta.weekIndex.toString(),
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isLandscape) 50.sp else 74.sp,
                            lineHeight = if (isLandscape) 50.sp else 74.sp,
                            letterSpacing = (-2.5).sp,
                            color = accentColor,
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        modifier = Modifier.testTag("full_kart_period_number_weekly_${weekMeta.weekIndex}")
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "HAFTA",
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontWeight = FontWeight.Medium,
                            fontSize = if (isLandscape) 18.sp else 23.sp,
                            letterSpacing = 1.6.sp,
                            color = primaryInk
                        ),
                        modifier = Modifier.testTag("full_kart_period_label_weekly_${weekMeta.weekIndex}")
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = weekMeta.rangeTitle,
                    style = TextStyle(
                        fontFamily = LocalTurkishFontFamily.current,
                        fontWeight = FontWeight.Medium,
                        fontSize = if (isLandscape) 16.sp else 18.sp,
                        lineHeight = if (isLandscape) 18.sp else 20.sp,
                        color = primaryInk.copy(alpha = 0.85f),
                        textAlign = TextAlign.End,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = if (isLandscape) 4.dp else 6.dp)
                        .testTag("full_kart_period_title_weekly_${weekMeta.weekIndex}")
                )
            }

            if (showSleepBar) {
                Spacer(modifier = Modifier.height(if (isLandscape) 6.dp else 10.dp))
                CardSignatureTrackerBar(
                    sleepBarColor = accentColor,
                    cornerRadiusDp = sleepBarCornerRadiusDp,
                    heightDp = sleepBarHeightDp,
                    widthFraction = sleepBarWidthFraction,
                    alpha = sleepBarAlpha,
                    showLabel = showSleepBarLabel,
                    isLightSurface = isLightCard,
                    compact = isLandscape,
                    targetCardNumber = DreamCalendarManager.todayCardNumber().coerceAtLeast(1)
                )
            }

            // 2. Bar Altı: Sol Altta Hava Durumu, Sağ Altta < > Okları
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (showSleepBar) 4.dp else 2.dp, bottom = if (isLandscape) 6.dp else 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showWeather) {
                    CardWeatherIndicator(
                        weatherSnapshot = weatherSnapshot,
                        textColor = primaryInk,
                        compact = isLandscape,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Row(
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = {
                            AppHaptics.performClick(view, haptic)
                            onPrevWeek()
                        },
                        enabled = canPrevWeek,
                        modifier = Modifier.testTag("weekly_prev_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Önceki Hafta",
                            tint = if (canPrevWeek) primaryInk else primaryInk.copy(alpha = 0.25f),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            AppHaptics.performClick(view, haptic)
                            onNextWeek()
                        },
                        enabled = canNextWeek,
                        modifier = Modifier.testTag("weekly_next_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Sonraki Hafta",
                            tint = if (canNextWeek) primaryInk else primaryInk.copy(alpha = 0.25f),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }

    val circlesRowSection: @Composable () -> Unit = {
        // 3. Yatay 7 Günlük Daire Şeridi (P S Ç P C C P)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            weekMeta.days.forEach { slot ->
                val cardNum = slot.cardNumber
                val isClickable = slot.isInYear && cardNum != null
                val hasNote = cardNum != null && recordedDayNumbers.contains(cardNum)
                val isSearchDimmed = searchMatchedDayNumbers != null &&
                    (cardNum == null || !searchMatchedDayNumbers.contains(cardNum))
                val itemAlpha = when {
                    !slot.isInYear -> 0.30f
                    isSearchDimmed -> 0.38f
                    else -> 1f
                }

                val circleSize = if (isLandscape) 38.dp else 42.dp
                val circleBg = when {
                    slot.isToday -> accentColor
                    hasNote -> Color(0xFFEF4444)
                    !slot.date.isAfter(today) && slot.isInYear -> primaryInk.copy(alpha = if (isLightCard) 0.16f else 0.22f)
                    else -> primaryInk.copy(alpha = if (isLightCard) 0.08f else 0.11f)
                }
                val circleContentColor = when {
                    slot.isToday -> accentInk
                    hasNote -> Color.White
                    else -> primaryInk
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .then(
                            if (isClickable && cardNum != null) {
                                Modifier.clickable {
                                    AppHaptics.performClick(view, haptic)
                                    onDayClick(cardNum)
                                }
                            } else {
                                Modifier
                            }
                        )
                        .padding(vertical = 4.dp)
                        .testTag("weekly_day_row_${slot.date}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(circleSize)
                            .clip(CircleShape)
                            .background(circleBg.copy(alpha = circleBg.alpha * itemAlpha))
                            .then(
                                if (slot.isToday) {
                                    Modifier.border(1.5.dp, primaryInk.copy(alpha = 0.7f), CircleShape)
                                } else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (hasNote && !slot.isToday) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Not Mevcut",
                                tint = Color.White.copy(alpha = itemAlpha),
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text(
                                text = slot.dayOfMonth.toString(),
                                style = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = if (slot.isToday || hasNote) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 14.sp,
                                    color = circleContentColor.copy(alpha = itemAlpha),
                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                ),
                                maxLines = 1
                            )
                        }
                    }

                    Text(
                        text = slot.weekdayShort.first().toString(),
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontWeight = if (slot.isToday) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.5.sp,
                            color = if (slot.isToday) primaryInk else mutedInk.copy(alpha = mutedInk.alpha * itemAlpha)
                        ),
                        maxLines = 1
                    )

                    if (hasNote) {
                        Text(
                            text = "${slot.dayOfMonth}",
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp,
                                color = primaryInk.copy(alpha = 0.65f * itemAlpha)
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }

    val recordedPreviewsSection: @Composable () -> Unit = {
        if (recordedSlots.isNotEmpty() && !isLandscape) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                recordedSlots.take(2).forEach { slot ->
                    val cardNum = slot.cardNumber ?: return@forEach
                    val summary = remember(cardNum, recordedDayNumbers) { extractDayNoteSummary(cardNum) }
                    Surface(
                        onClick = {
                            AppHaptics.performClick(view, haptic)
                            onDayClick(cardNum)
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = primaryInk.copy(alpha = if (isLightCard) 0.06f else 0.12f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${slot.dayOfMonth} ${slot.monthName} · ${slot.weekdayShort}",
                                style = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = primaryInk
                                ),
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = summary.ifEmpty { "Not kayıtlı" },
                                style = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 12.sp,
                                    color = mutedInk
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }
            }
        }
    }

    val bottomYearSection: @Composable () -> Unit = {
        // 4. Sol Altta Yıl (Sayaç Renginde) + Sağ Altta Not Özeti (Ay moduyla birebir)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = weekMeta.year.toString(),
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isLandscape) 34.sp else 50.sp,
                    lineHeight = if (isLandscape) 34.sp else 50.sp,
                    letterSpacing = (-1.5).sp,
                    color = accentColor,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                modifier = Modifier.testTag("full_kart_period_year_weekly_${weekMeta.weekIndex}")
            )
            Text(
                text = "$weekNoteCount NOT KAYDI",
                style = TextStyle(
                    fontFamily = LocalTurkishFontFamily.current,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    letterSpacing = 1.6.sp,
                    color = mutedInk
                ),
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("weekly_calendar_grid_${weekMeta.weekIndex}")
    ) {
        val barReserve = if (showSleepBar) sleepBarHeightDp + (if (isLandscape) 38f else 46f) else 0f
        val needsScroll = maxHeight < (if (isLandscape) (330f + barReserve).dp else (500f + barReserve).dp)
        if (needsScroll) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                topHeaderSection()
                circlesRowSection()
                recordedPreviewsSection()
                bottomYearSection()
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                ) {
                    topHeaderSection()
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                ) {
                    circlesRowSection()
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    recordedPreviewsSection()
                    bottomYearSection()
                }
            }
        }
    }
}

/**
 * Aylık Mod (Dieter Rams İlhamlı Dairesel Takvim):
 * Sol üstte sayaç renginde gün/ay numarası + altında ay adı,
 * sağ üstte Bu Ay / gün bilgisi, ortada 7 sütunlu dairesel nokta matrisi,
 * sol altta sayaç renginde yıl.
 */
@Composable
fun MonthlyEditorialCardContent(
    monthMeta: MonthlyCalendarCardMeta,
    canPrevMonth: Boolean,
    canNextMonth: Boolean,
    recordedDayNumbers: Set<Int>,
    searchMatchedDayNumbers: Set<Int>?,
    cardBackgroundColor: Color,
    accentColor: Color,
    isLandscape: Boolean,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDayClick: (Int) -> Unit,
    showSleepBar: Boolean = true,
    sleepBarHeightDp: Float = 36f,
    sleepBarCornerRadiusDp: Float = 16f,
    sleepBarWidthFraction: Float = 1.0f,
    sleepBarAlpha: Float = 1.0f,
    showSleepBarLabel: Boolean = true,
    showWeather: Boolean = true,
    weatherSnapshot: WeatherSnapshot = WeatherRepository.snapshot,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val isLightCard = cardBackgroundColor.luminance() > 0.58f
    val primaryInk = if (isLightCard) Color(0xFF141414) else Color.White
    val mutedInk = primaryInk.copy(alpha = 0.54f)
    val accentInk = accentTextContrast(accentColor)
    val scrollState = rememberScrollState()

    val today = remember { LocalDate.now() }
    val monthNoteCount = remember(monthMeta, recordedDayNumbers) {
        monthMeta.days.count { recordedDayNumbers.contains(it.cardNumber) }
    }
    val heroNumberText = if (monthMeta.isCurrentMonth) {
        today.dayOfMonth.toString()
    } else {
        String.format(Locale.US, "%02d", monthMeta.monthIndex)
    }
    val rightSideLabel = if (monthMeta.isCurrentMonth) {
        DreamCalendarManager.turkishWeekday(today.dayOfWeek)
    } else {
        "${monthMeta.days.size} gün"
    }

    val totalCells = monthMeta.leadingEmptyDays + monthMeta.days.size
    val rowCount = (totalCells + 6) / 7

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("monthly_calendar_grid_${monthMeta.monthIndex}")
    ) {
        val barReserve = if (showSleepBar) sleepBarHeightDp + (if (isLandscape) 36f else 42f) else 0f
        val needsScroll = maxHeight < (if (isLandscape) (350f + barReserve).dp else (520f + barReserve).dp)
        Column(
            modifier = if (needsScroll) {
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
            } else {
                Modifier.fillMaxSize()
            }
        ) {
            // 1. Dieter Rams Hero Üst Bölüm (Sol üstte numara + ay adı)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = heroNumberText,
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isLandscape) 50.sp else 74.sp,
                            lineHeight = if (isLandscape) 50.sp else 74.sp,
                            letterSpacing = (-2.5).sp,
                            color = accentColor,
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        modifier = Modifier.testTag("full_kart_period_number_monthly_${monthMeta.monthIndex}")
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = monthMeta.monthName.uppercase(Locale("tr")),
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontWeight = FontWeight.Medium,
                            fontSize = if (isLandscape) 18.sp else 23.sp,
                            letterSpacing = 1.6.sp,
                            color = primaryInk
                        ),
                        modifier = Modifier.testTag("full_kart_period_title_monthly_${monthMeta.monthIndex}")
                    )
                }

                Text(
                    text = rightSideLabel,
                    style = TextStyle(
                        fontFamily = LocalTurkishFontFamily.current,
                        fontWeight = FontWeight.Medium,
                        fontSize = if (isLandscape) 16.sp else 18.sp,
                        lineHeight = if (isLandscape) 16.sp else 18.sp,
                        color = primaryInk.copy(alpha = 0.85f),
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    maxLines = 1,
                    modifier = Modifier.padding(top = if (isLandscape) 4.dp else 6.dp)
                )
            }

            if (showSleepBar) {
                Spacer(modifier = Modifier.height(if (isLandscape) 6.dp else 10.dp))
                CardSignatureTrackerBar(
                    sleepBarColor = accentColor,
                    cornerRadiusDp = sleepBarCornerRadiusDp,
                    heightDp = sleepBarHeightDp,
                    widthFraction = sleepBarWidthFraction,
                    alpha = sleepBarAlpha,
                    showLabel = showSleepBarLabel,
                    isLightSurface = isLightCard,
                    compact = isLandscape,
                    targetCardNumber = DreamCalendarManager.todayCardNumber().coerceAtLeast(1)
                )
            }

            // 2. Bar Altı: Sol Altta Hava Durumu, Sağ Altta < > Okları
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (showSleepBar) 4.dp else 2.dp, bottom = if (isLandscape) 6.dp else 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showWeather) {
                    CardWeatherIndicator(
                        weatherSnapshot = weatherSnapshot,
                        textColor = primaryInk,
                        compact = isLandscape,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Row(
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = {
                            AppHaptics.performClick(view, haptic)
                            onPrevMonth()
                        },
                        enabled = canPrevMonth,
                        modifier = Modifier.testTag("monthly_prev_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Önceki Ay",
                            tint = if (canPrevMonth) primaryInk else primaryInk.copy(alpha = 0.25f),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            AppHaptics.performClick(view, haptic)
                            onNextMonth()
                        },
                        enabled = canNextMonth,
                        modifier = Modifier.testTag("monthly_next_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Sonraki Ay",
                            tint = if (canNextMonth) primaryInk else primaryInk.copy(alpha = 0.25f),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // 3. 7 Sütunlu Dairesel Nokta Matrisi (P S Ç P C C P)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                DreamCalendarManager.turkishWeekdaysShort.forEach { dayName ->
                    Text(
                        text = dayName.first().toString(),
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.5.sp,
                            color = mutedInk,
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.weight(1f),
                        maxLines = 1
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(if (isLandscape) 4.dp else 6.dp)
            ) {
                for (rowIdx in 0 until rowCount) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (colIdx in 0 until 7) {
                            val flatIdx = rowIdx * 7 + colIdx
                            val dayIdx = flatIdx - monthMeta.leadingEmptyDays
                            val slot = monthMeta.days.getOrNull(dayIdx)
                            if (slot == null) {
                                Spacer(modifier = Modifier.weight(1f).height(48.dp))
                            } else {
                                val hasNote = recordedDayNumbers.contains(slot.cardNumber)
                                val isPastOrToday = !slot.date.isAfter(today)
                                val isSearchDimmed = searchMatchedDayNumbers != null &&
                                    !searchMatchedDayNumbers.contains(slot.cardNumber)
                                val cellAlpha = if (isSearchDimmed) 0.32f else 1f
                                val circleVisualSize = if (isLandscape) 34.dp else 40.dp

                                val isHollow = !slot.isToday && !hasNote && !isPastOrToday
                                val circleFill = when {
                                    slot.isToday -> accentColor
                                    hasNote -> primaryInk
                                    isPastOrToday -> primaryInk.copy(alpha = if (isLightCard) 0.14f else 0.22f)
                                    else -> Color.Transparent
                                }
                                val circleTextColor = when {
                                    slot.isToday -> accentInk
                                    hasNote -> if (isLightCard) Color.White else Color(0xFF0F172A)
                                    else -> primaryInk.copy(alpha = if (isHollow) 0.58f else 0.90f)
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .heightIn(min = 48.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            AppHaptics.performClick(view, haptic)
                                            onDayClick(slot.cardNumber)
                                        }
                                        .testTag("monthly_day_cell_${monthMeta.monthIndex}_${slot.dayOfMonth}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(circleVisualSize)
                                            .clip(CircleShape)
                                            .background(circleFill.copy(alpha = circleFill.alpha * cellAlpha))
                                            .then(
                                                if (isHollow) {
                                                    Modifier.border(
                                                        width = 1.2.dp,
                                                        color = primaryInk.copy(alpha = 0.28f * cellAlpha),
                                                        shape = CircleShape
                                                    )
                                                } else Modifier
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = slot.dayOfMonth.toString(),
                                            style = TextStyle(
                                                fontFamily = FontFamily.SansSerif,
                                                fontWeight = if (slot.isToday || hasNote) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = if (isLandscape) 12.sp else 13.5.sp,
                                                color = circleTextColor.copy(alpha = circleTextColor.alpha * cellAlpha),
                                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!needsScroll) {
                Spacer(modifier = Modifier.weight(1f))
            } else {
                Spacer(modifier = Modifier.height(14.dp))
            }

            // 4. Sol Altta Yıl (Sayaç Renginde) + Sağ Altta Not Özeti
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = monthMeta.year.toString(),
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isLandscape) 34.sp else 50.sp,
                        lineHeight = if (isLandscape) 34.sp else 50.sp,
                        letterSpacing = (-1.5).sp,
                        color = accentColor,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    modifier = Modifier.testTag("full_kart_period_year_monthly_${monthMeta.monthIndex}")
                )
                Text(
                    text = "$monthNoteCount NOT KAYDI",
                    style = TextStyle(
                        fontFamily = LocalTurkishFontFamily.current,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        letterSpacing = 1.6.sp,
                        color = mutedInk
                    ),
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }
    }
}

/**
 * Yıllık Mod (İsviçre Tipografik 12 Ay Tablosu):
 * Üstte sayaç renginde büyük ortalanmış yıl başlığı + alt yazı,
 * ortada kart içine tam ortalanmış 3x4 (yatayda 4x3) 12 aylık takvim.
 */
@Composable
fun YearlyEditorialCardContent(
    yearMeta: YearlyCalendarCardMeta,
    recordedDayNumbers: Set<Int>,
    searchMatchedDayNumbers: Set<Int>?,
    cardBackgroundColor: Color,
    accentColor: Color,
    isLandscape: Boolean,
    onMonthClick: (MonthlyCalendarCardMeta) -> Unit,
    showSleepBar: Boolean = true,
    sleepBarHeightDp: Float = 36f,
    sleepBarCornerRadiusDp: Float = 16f,
    sleepBarWidthFraction: Float = 1.0f,
    sleepBarAlpha: Float = 1.0f,
    showSleepBarLabel: Boolean = true,
    showWeather: Boolean = true,
    weatherSnapshot: WeatherSnapshot = WeatherRepository.snapshot,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val isLightCard = cardBackgroundColor.luminance() > 0.58f
    val primaryInk = if (isLightCard) Color(0xFF141414) else Color.White
    val mutedInk = primaryInk.copy(alpha = 0.56f)
    val weekendInk = if (isLightCard) Color(0xFFDC3E2B) else Color(0xFFFF8E7A)
    val accentInk = accentTextContrast(accentColor)

    val columns = if (isLandscape) 4 else 3
    val monthRows = remember(yearMeta.months, columns) {
        yearMeta.months.chunked(columns)
    }
    val totalYearNotes = remember(yearMeta, recordedDayNumbers) {
        yearMeta.months.sumOf { m -> m.days.count { recordedDayNumbers.contains(it.cardNumber) } }
    }
    val textMeasurer = rememberTextMeasurer()
    val scrollState = rememberScrollState()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("yearly_calendar_grid_${yearMeta.year}")
    ) {
        val barReserve = (if (showSleepBar) sleepBarHeightDp + (if (isLandscape) 36f else 42f) else 0f) +
            (if (showWeather) 52f else 0f)
        val needsScroll = maxHeight < (if (isLandscape) (330f + barReserve).dp else (510f + barReserve).dp)
        Column(
            modifier = if (needsScroll) {
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
            } else {
                Modifier.fillMaxSize()
            },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Ortalanmış Yıl Başlığı (Sayaç Renginde)
            Text(
                text = yearMeta.year.toString(),
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    fontSize = if (isLandscape) 42.sp else 58.sp,
                    lineHeight = if (isLandscape) 42.sp else 58.sp,
                    letterSpacing = (-1.5).sp,
                    color = accentColor,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                modifier = Modifier.testTag("full_kart_period_number_yearly_${yearMeta.year}")
            )
            Text(
                text = if (totalYearNotes > 0) "YILLIK TAKVİM · $totalYearNotes NOT" else "YILLIK TAKVİM · GÜN SEÇMEK İÇİN AYA DOKUN",
                style = TextStyle(
                    fontFamily = LocalTurkishFontFamily.current,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    letterSpacing = 1.4.sp,
                    color = mutedInk
                ),
                modifier = Modifier
                    .padding(
                        top = 2.dp,
                        bottom = if (showSleepBar) (if (isLandscape) 6.dp else 10.dp) else (if (isLandscape) 8.dp else 14.dp)
                    )
                    .testTag("full_kart_period_title_yearly_${yearMeta.year}")
            )

            if (showSleepBar) {
                CardSignatureTrackerBar(
                    sleepBarColor = accentColor,
                    cornerRadiusDp = sleepBarCornerRadiusDp,
                    heightDp = sleepBarHeightDp,
                    widthFraction = sleepBarWidthFraction,
                    alpha = sleepBarAlpha,
                    showLabel = showSleepBarLabel,
                    isLightSurface = isLightCard,
                    compact = isLandscape,
                    targetCardNumber = DreamCalendarManager.todayCardNumber().coerceAtLeast(1),
                    modifier = Modifier.padding(bottom = if (showWeather) 4.dp else if (isLandscape) 8.dp else 12.dp)
                )
            }

            if (showWeather) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = if (isLandscape) 6.dp else 8.dp),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CardWeatherIndicator(
                        weatherSnapshot = weatherSnapshot,
                        textColor = primaryInk,
                        compact = isLandscape
                    )
                }
            }

            // 2. Kart Alanına Dengeli Yayılan 12 Aylık Çerçevesiz Tipografik Izgara
            Column(
                modifier = if (needsScroll) {
                    Modifier.fillMaxWidth()
                } else {
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                },
                verticalArrangement = Arrangement.spacedBy(if (isLandscape) 8.dp else 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                monthRows.forEach { rowMonths ->
                    Row(
                        modifier = if (needsScroll) {
                            Modifier.fillMaxWidth()
                        } else {
                            Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        },
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowMonths.forEach { monthMeta ->
                            val monthNoteCount = remember(monthMeta.monthIndex, recordedDayNumbers) {
                                monthMeta.days.count { recordedDayNumbers.contains(it.cardNumber) }
                            }
                            val hasSearchHit = remember(monthMeta.monthIndex, searchMatchedDayNumbers) {
                                searchMatchedDayNumbers == null ||
                                    monthMeta.days.any { searchMatchedDayNumbers.contains(it.cardNumber) }
                            }
                            val blockAlpha = if (hasSearchHit) 1f else 0.34f

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .then(if (needsScroll) Modifier else Modifier.fillMaxSize())
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        AppHaptics.performClick(view, haptic)
                                        onMonthClick(monthMeta)
                                    }
                                    .padding(horizontal = 2.dp, vertical = 2.dp)
                                    .testTag("yearly_month_tile_${monthMeta.monthIndex}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = monthMeta.monthName.lowercase(Locale("tr")),
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = if (isLandscape) 11.5.sp else 12.5.sp,
                                            color = (if (monthMeta.isCurrentMonth) accentColor else primaryInk).copy(alpha = blockAlpha)
                                        ),
                                        maxLines = 1
                                    )
                                    if (monthNoteCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(accentColor.copy(alpha = blockAlpha))
                                        )
                                    }
                                }

                                // Hafta günü kısaltmaları (p s ç p c c p)
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    DreamCalendarManager.turkishWeekdaysShort.forEachIndexed { idx, w ->
                                        val isWeekend = idx >= 5
                                        Text(
                                            text = w.first().toString().lowercase(Locale("tr")),
                                            style = TextStyle(
                                                fontFamily = FontFamily.SansSerif,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = if (isLandscape) 7.sp else 7.5.sp,
                                                color = (if (isWeekend) weekendInk else mutedInk).copy(alpha = blockAlpha),
                                                textAlign = TextAlign.Center
                                            ),
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1
                                        )
                                    }
                                }

                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(
                                            if (needsScroll) {
                                                Modifier.height(if (isLandscape) 64.dp else 72.dp)
                                            } else {
                                                Modifier.weight(1f)
                                            }
                                        )
                                ) {
                                    val cellW = size.width / 7f
                                    val cellH = minOf(size.height / 6f, cellW * 1.12f)
                                    monthMeta.days.forEachIndexed { idx, daySlot ->
                                        val flatIdx = monthMeta.leadingEmptyDays + idx
                                        val col = flatIdx % 7
                                        val row = flatIdx / 7
                                        val cx = col * cellW + cellW / 2f
                                        val cy = row * cellH + cellH / 2f
                                        val isWeekend = col >= 5
                                        val hasNote = recordedDayNumbers.contains(daySlot.cardNumber)
                                        val dayDimmed = searchMatchedDayNumbers != null &&
                                            !searchMatchedDayNumbers.contains(daySlot.cardNumber)
                                        val dayAlpha = if (dayDimmed) 0.25f else blockAlpha

                                        if (daySlot.isToday) {
                                            drawCircle(
                                                color = accentColor,
                                                radius = (minOf(cellW, cellH) * 0.44f),
                                                center = Offset(cx, cy)
                                            )
                                        } else if (hasNote) {
                                            drawCircle(
                                                color = primaryInk.copy(alpha = 0.20f * dayAlpha),
                                                radius = (minOf(cellW, cellH) * 0.42f),
                                                center = Offset(cx, cy)
                                            )
                                        }

                                        val textColor = when {
                                            daySlot.isToday -> accentInk
                                            isWeekend -> weekendInk.copy(alpha = dayAlpha)
                                            else -> primaryInk.copy(alpha = 0.90f * dayAlpha)
                                        }
                                        val measured = textMeasurer.measure(
                                            text = daySlot.dayOfMonth.toString(),
                                            style = TextStyle(
                                                fontFamily = FontFamily.SansSerif,
                                                fontWeight = if (daySlot.isToday || hasNote) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = if (isLandscape) 7.2.sp else 8.sp,
                                                color = textColor,
                                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                                            )
                                        )
                                        drawText(
                                            textLayoutResult = measured,
                                            topLeft = Offset(
                                                x = cx - measured.size.width / 2f,
                                                y = cy - measured.size.height / 2f
                                            )
                                        )
                                    }
                                }
                            }
                        }
                        if (rowMonths.size < columns) {
                            repeat(columns - rowMonths.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PeriodDaysQuickPickerDialog(
    title: String,
    subtitle: String,
    monthMeta: MonthlyCalendarCardMeta? = null,
    weekMeta: WeeklyCalendarCardMeta? = null,
    recordedDayNumbers: Set<Int>,
    themeColor: Color,
    accentCounterColor: Color,
    onDismiss: () -> Unit,
    onDayClick: (Int) -> Unit,
    onSwitchToMonthly: ((Int) -> Unit)? = null
) {
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = PureWhite,
            tonalElevation = 0.dp,
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .testTag("period_days_quick_picker_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = themeColor
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitle,
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.Normal,
                                fontSize = 13.sp,
                                color = Color(0xFF64748B)
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("period_picker_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Kapat",
                            tint = themeColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                if (monthMeta != null) {
                    val totalCells = monthMeta.leadingEmptyDays + monthMeta.days.size
                    val rowCount = (totalCells + 6) / 7
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        DreamCalendarManager.turkishWeekdaysShort.forEach { dayName ->
                            Text(
                                text = dayName.uppercase(),
                                style = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = Color(0xFF64748B),
                                    textAlign = TextAlign.Center
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    for (rowIdx in 0 until rowCount) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (colIdx in 0 until 7) {
                                val flatIdx = rowIdx * 7 + colIdx
                                val slot = monthMeta.days.getOrNull(flatIdx - monthMeta.leadingEmptyDays)
                                if (slot == null) {
                                    Spacer(modifier = Modifier.weight(1f).height(48.dp))
                                } else {
                                    val hasNote = recordedDayNumbers.contains(slot.cardNumber)
                                    val cellShape = RoundedCornerShape(10.dp)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .heightIn(min = 48.dp)
                                            .clip(cellShape)
                                            .background(
                                                when {
                                                    slot.isToday -> themeColor
                                                    hasNote -> accentCounterColor.copy(alpha = 0.14f)
                                                    else -> Color(0xFFF8FAFC)
                                                },
                                                cellShape
                                            )
                                            .border(
                                                width = if (slot.isToday || hasNote) 1.2.dp else 0.7.dp,
                                                color = when {
                                                    slot.isToday -> themeColor
                                                    hasNote -> accentCounterColor.copy(alpha = 0.75f)
                                                    else -> Color(0xFFE2E8F0)
                                                },
                                                shape = cellShape
                                            )
                                            .clickable {
                                                AppHaptics.performClick(view, haptic)
                                                onDismiss()
                                                onDayClick(slot.cardNumber)
                                            }
                                            .testTag("picker_month_day_${monthMeta.monthIndex}_${slot.dayOfMonth}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = slot.dayOfMonth.toString(),
                                                style = TextStyle(
                                                    fontFamily = FontFamily.SansSerif,
                                                    fontWeight = if (slot.isToday || hasNote) FontWeight.Bold else FontWeight.Medium,
                                                    fontSize = 14.5.sp,
                                                    color = if (slot.isToday) Color.White else Color(0xFF0F172A),
                                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                                )
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(width = 12.dp, height = 3.5.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            slot.isToday && hasNote -> Color.White
                                                            hasNote -> accentCounterColor
                                                            else -> Color.Transparent
                                                        }
                                                    )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (onSwitchToMonthly != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = {
                                    AppHaptics.performClick(view, haptic)
                                    onDismiss()
                                    onSwitchToMonthly(monthMeta.monthIndex)
                                },
                                modifier = Modifier.testTag("picker_open_monthly_mode_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = themeColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Aylık Görünümde Aç",
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = themeColor
                                    )
                                )
                            }
                        }
                    }
                } else if (weekMeta != null) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        weekMeta.days.forEach { slot ->
                            val cardNum = slot.cardNumber
                            val hasNote = cardNum != null && recordedDayNumbers.contains(cardNum)
                            val canOpen = slot.isInYear && cardNum != null
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    slot.isToday -> themeColor.copy(alpha = 0.12f)
                                    hasNote -> accentCounterColor.copy(alpha = 0.10f)
                                    else -> Color(0xFFF8FAFC)
                                },
                                border = BorderStroke(
                                    width = if (slot.isToday) 1.2.dp else 0.8.dp,
                                    color = if (slot.isToday) themeColor else Color(0xFFE2E8F0)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .then(
                                        if (canOpen && cardNum != null) {
                                            Modifier.clickable {
                                                AppHaptics.performClick(view, haptic)
                                                onDismiss()
                                                onDayClick(cardNum)
                                            }
                                        } else {
                                            Modifier
                                        }
                                    )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${slot.dayOfMonth} ${slot.monthName} · ${slot.weekdayFull}",
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontWeight = if (slot.isToday || hasNote) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 14.sp,
                                            color = if (canOpen) Color(0xFF0F172A) else Color(0xFF94A3B8)
                                        )
                                    )
                                    if (canOpen) {
                                        Icon(
                                            imageVector = if (hasNote) Icons.Default.EditNote else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = "Günü Aç",
                                            tint = if (hasNote) accentCounterColor else themeColor,
                                            modifier = Modifier.size(18.dp)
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
