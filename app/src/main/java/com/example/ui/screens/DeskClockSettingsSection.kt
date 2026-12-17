package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dream.DreamCalendarManager
import com.example.dream.HomeCalendarMode
import com.example.ui.components.AppSwitch
import com.example.ui.components.CardSignatureTrackerBar
import com.example.ui.components.CardWeatherIndicator
import com.example.ui.components.DeskClockDisplay
import com.example.ui.components.DeskClockMiniPreview
import com.example.ui.components.DeskClockStyle
import com.example.ui.components.SleepStatusHeaderPanel
import com.example.ui.components.SnapSlider
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.ui.theme.OnSurfaceLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StudioColorPickerPanel
import com.example.ui.theme.colorToHex6
import com.example.util.ClockColorPalettes
import com.example.util.SilentModeManager
import com.example.util.SleepSessionManager
import com.example.util.WeatherRepository
import com.example.util.rememberBluetoothHeadsetStatus
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
internal fun DeskClockAndTrackerLivePreviewBox(
    primaryColor: Color,
    btStatus: com.example.util.BluetoothHeadsetStatus,
    previewForceBluetooth: Boolean,
    previewCalendarMode: HomeCalendarMode = HomeCalendarMode.DAILY,
    previewTarget: CardAppearanceTarget = CardAppearanceTarget.HOME,
    testTag: String = "desk_clock_live_preview",
    modifier: Modifier = Modifier
) {
    val profile = ElementVisibilityManager.profileForTarget(previewTarget)
    val isHomeOrAllTarget = previewTarget == CardAppearanceTarget.ALL || previewTarget == CardAppearanceTarget.HOME
    val hasCalendarModes = isHomeOrAllTarget
    val effectiveCalendarMode = if (hasCalendarModes) previewCalendarMode else HomeCalendarMode.DAILY
    val activeStyle = DeskClockStyle.fromId(profile.deskClockStyle)
    val selectedColorId = profile.deskClockTextColorId
    val sleepColorId = profile.sleepBarColorId
    val isWhiteBg = profile.deskClockBackgroundTheme == "beyaz"
    val showSeconds = profile.showDeskClockSeconds
    val cardClockPosition = profile.cardClockPosition
    val cardClockScale = profile.cardClockScale.coerceIn(0.55f, 1.45f)
    val sleepBarCornerRadiusDp = profile.sleepBarCornerRadiusDp
    val sleepBarHeightDp = if (hasCalendarModes) {
        ElementVisibilityManager.sleepBarHeightForMode(effectiveCalendarMode)
    } else {
        profile.sleepBarHeightDp
    }
    val showPreviewSleepBar = if (hasCalendarModes) {
        ElementVisibilityManager.isSleepBarVisibleForMode(effectiveCalendarMode)
    } else {
        profile.showCardSleepBar
    }
    val sleepBarWidthFraction = profile.sleepBarWidthFraction
    val sleepBarAlpha = profile.sleepBarAlpha
    val previewClockAlignment = when (cardClockPosition) {
        "sol" -> Alignment.CenterStart
        "sag", "sag_alt" -> Alignment.CenterEnd
        else -> Alignment.Center
    }
    val previewCalendarMeta = remember {
        val todayNum = DreamCalendarManager.todayCardNumber()
        DreamCalendarManager.getCardMeta(todayNum, today = LocalDate.now())
    }

    var previewTime by remember(showSeconds) {
        val pattern = if (showSeconds) "HH:mm:ss" else "HH:mm"
        mutableStateOf(LocalTime.now().format(DateTimeFormatter.ofPattern(pattern, Locale.US)))
    }
    LaunchedEffect(showSeconds) {
        val formatter = DateTimeFormatter.ofPattern(if (showSeconds) "HH:mm:ss" else "HH:mm", Locale.US)
        while (true) {
            val now = LocalTime.now()
            previewTime = now.format(formatter)
            val waitMs = if (showSeconds) {
                (1000L - (now.nano / 1_000_000L)).coerceIn(100L, 1000L)
            } else {
                ((60 - now.second) * 1000L - (now.nano / 1_000_000L)).coerceIn(500L, 60_000L)
            }
            delay(waitMs)
        }
    }

    val previewBgBrush = if (isWhiteBg) {
        Brush.verticalGradient(listOf(Color.White, Color(0xFFF8FAFC)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFF0E1726), Color(0xFF090D16)))
    }
    val customClockColor = ClockColorPalettes.resolveColorOrNull(selectedColorId)
    val previewFg = remember(selectedColorId, customClockColor, isWhiteBg) {
        if (isWhiteBg) {
            if (customClockColor != null && selectedColorId != "pt_dark_1" && customClockColor != Color.White) {
                customClockColor
            } else {
                Color(0xFF111111)
            }
        } else {
            if (customClockColor != null && selectedColorId != "pt_dark_2" && customClockColor != Color.Black) {
                customClockColor
            } else {
                Color.White
            }
        }
    }
    val previewSleepBarColor = remember(sleepColorId, primaryColor) {
        SleepSessionManager.resolveBarColor(sleepColorId, primaryColor)
    }

    val previewTextInk = if (isWhiteBg) Color(0xFF141414) else Color.White
    val todayDate = remember { LocalDate.now() }
    val previewCardNumber = previewCalendarMeta?.cardNumber ?: DreamCalendarManager.todayCardNumber().coerceAtLeast(1)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(324.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(previewBgBrush)
            .border(
                width = 1.dp,
                color = if (isWhiteBg) Color(0xFFE2E8F0) else primaryColor.copy(alpha = 0.28f),
                shape = RoundedCornerShape(18.dp)
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalArrangement = if (effectiveCalendarMode == HomeCalendarMode.DAILY) {
            Arrangement.SpaceBetween
        } else {
            Arrangement.Top
        }
    ) {
        when (effectiveCalendarMode) {
            HomeCalendarMode.DAILY -> {
                val targetHeaderOverride = if (previewTarget == CardAppearanceTarget.RECORDS) {
                    "Özel Notlar"
                } else {
                    null
                }
                SleepStatusHeaderPanel(
                    calendarMeta = if (hasCalendarModes) previewCalendarMeta else null,
                    filteredHomeCards = emptyList(),
                    todayCardNumber = previewCardNumber,
                    onSelectCardNumber = {},
                    formattedClockText = previewTime,
                    clockStyle = activeStyle,
                    clockColor = previewFg,
                    showTopClock = profile.showCardClock && cardClockPosition != "sag_alt",
                    clockAlignment = previewClockAlignment,
                    clockScale = cardClockScale,
                    topClockMaxHeight = (54f * cardClockScale).coerceIn(24f, 84f).dp,
                    showSleepBar = showPreviewSleepBar,
                    sleepBarColor = previewSleepBarColor,
                    sleepBarCornerRadiusDp = sleepBarCornerRadiusDp,
                    sleepBarHeightDp = sleepBarHeightDp,
                    sleepBarWidthFraction = sleepBarWidthFraction,
                    sleepBarAlpha = sleepBarAlpha,
                    showSleepBarLabel = profile.showSleepBarLabel,
                    showWeather = profile.showCardWeather,
                    weatherSnapshot = WeatherRepository.snapshot,
                    showBluetooth = profile.showCardBluetooth,
                    bluetoothStatus = btStatus,
                    compact = false,
                    previewForceBluetooth = previewForceBluetooth,
                    isLightSurface = isWhiteBg,
                    headerLabelOverride = targetHeaderOverride,
                    modifier = Modifier.fillMaxWidth()
                )

                if (profile.showCardClock && cardClockPosition == "sag_alt") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        DeskClockDisplay(
                            formattedTime = previewTime,
                            style = activeStyle,
                            fgPrimary = previewFg,
                            baseFontSize = (32f * cardClockScale).sp,
                            isExpanded = true,
                            isDeskClock = false,
                            maxClockHeight = (44f * cardClockScale).coerceIn(22f, 64f).dp,
                            contentAlignment = Alignment.CenterEnd,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            HomeCalendarMode.WEEKLY -> {
                val weekMeta = remember(todayDate) {
                    val weeks = DreamCalendarManager.buildWeeklyCards(todayDate.year, todayDate)
                    weeks.firstOrNull { it.isCurrentWeek } ?: weeks.firstOrNull()
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = (weekMeta?.weekIndex ?: 1).toString(),
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 54.sp,
                                lineHeight = 54.sp,
                                letterSpacing = (-2).sp,
                                color = previewSleepBarColor,
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "HAFTA",
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.Medium,
                                fontSize = 18.sp,
                                letterSpacing = 1.6.sp,
                                color = previewTextInk
                            )
                        )
                    }
                    Text(
                        text = weekMeta?.rangeTitle.orEmpty(),
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                            lineHeight = 18.sp,
                            color = previewTextInk.copy(alpha = 0.85f),
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                if (showPreviewSleepBar) {
                    Spacer(modifier = Modifier.height(8.dp))
                    CardSignatureTrackerBar(
                        sleepBarColor = previewSleepBarColor,
                        cornerRadiusDp = sleepBarCornerRadiusDp,
                        heightDp = sleepBarHeightDp,
                        widthFraction = sleepBarWidthFraction,
                        alpha = sleepBarAlpha,
                        showLabel = profile.showSleepBarLabel,
                        isLightSurface = isWhiteBg,
                        compact = false,
                        targetCardNumber = previewCardNumber
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (profile.showCardWeather) {
                        CardWeatherIndicator(
                            weatherSnapshot = WeatherRepository.snapshot,
                            textColor = previewTextInk,
                            compact = false,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(onClick = {}) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Önceki Hafta",
                                tint = previewTextInk,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(onClick = {}) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Sonraki Hafta",
                                tint = previewTextInk,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            HomeCalendarMode.MONTHLY -> {
                val monthMeta = remember(todayDate) {
                    val months = DreamCalendarManager.buildMonthlyCards(todayDate.year, todayDate)
                    months.firstOrNull { it.isCurrentMonth } ?: months.firstOrNull()
                }
                val heroNum = if (monthMeta?.isCurrentMonth != false) {
                    todayDate.dayOfMonth.toString()
                } else {
                    String.format(Locale.US, "%02d", monthMeta.monthIndex)
                }
                val monthNameUpper = (monthMeta?.monthName ?: "").uppercase(Locale("tr"))
                val rightLabel = DreamCalendarManager.turkishWeekday(todayDate.dayOfWeek)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = heroNum,
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 54.sp,
                                lineHeight = 54.sp,
                                letterSpacing = (-2).sp,
                                color = previewSleepBarColor,
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = monthNameUpper,
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.Medium,
                                fontSize = 18.sp,
                                letterSpacing = 1.6.sp,
                                color = previewTextInk
                            )
                        )
                    }
                    Text(
                        text = rightLabel,
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                            lineHeight = 18.sp,
                            color = previewTextInk.copy(alpha = 0.85f),
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        maxLines = 1,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                if (showPreviewSleepBar) {
                    Spacer(modifier = Modifier.height(8.dp))
                    CardSignatureTrackerBar(
                        sleepBarColor = previewSleepBarColor,
                        cornerRadiusDp = sleepBarCornerRadiusDp,
                        heightDp = sleepBarHeightDp,
                        widthFraction = sleepBarWidthFraction,
                        alpha = sleepBarAlpha,
                        showLabel = profile.showSleepBarLabel,
                        isLightSurface = isWhiteBg,
                        compact = false,
                        targetCardNumber = previewCardNumber
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (profile.showCardWeather) {
                        CardWeatherIndicator(
                            weatherSnapshot = WeatherRepository.snapshot,
                            textColor = previewTextInk,
                            compact = false,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(onClick = {}) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Önceki Ay",
                                tint = previewTextInk,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(onClick = {}) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Sonraki Ay",
                                tint = previewTextInk,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            HomeCalendarMode.YEARLY -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = todayDate.year.toString(),
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Black,
                            fontSize = 50.sp,
                            lineHeight = 50.sp,
                            letterSpacing = (-1.5).sp,
                            color = previewSleepBarColor,
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        )
                    )
                    Text(
                        text = "YILLIK TAKVİM",
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.sp,
                            letterSpacing = 1.4.sp,
                            color = previewTextInk.copy(alpha = 0.56f)
                        ),
                        modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
                    )

                    if (showPreviewSleepBar) {
                        CardSignatureTrackerBar(
                            sleepBarColor = previewSleepBarColor,
                            cornerRadiusDp = sleepBarCornerRadiusDp,
                            heightDp = sleepBarHeightDp,
                            widthFraction = sleepBarWidthFraction,
                            alpha = sleepBarAlpha,
                            showLabel = profile.showSleepBarLabel,
                            isLightSurface = isWhiteBg,
                            compact = false,
                            targetCardNumber = previewCardNumber
                        )
                    }

                    if (profile.showCardWeather) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CardWeatherIndicator(
                                weatherSnapshot = WeatherRepository.snapshot,
                                textColor = previewTextInk,
                                compact = false,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun DeskClockSettingsContent(
    primaryColor: Color
) {
    val context = LocalContext.current
    val btStatus = rememberBluetoothHeadsetStatus()
    LaunchedEffect(Unit) {
        WeatherRepository.ensureLoaded(context)
        WeatherRepository.refreshIfNeeded(context)
        SleepSessionManager.ensureLoaded(context)
        SilentModeManager.ensureLoaded(context)
    }
    var selectedTarget by remember { mutableStateOf(CardAppearanceTarget.ALL) }
    val activeProfile = ElementVisibilityManager.profileForTarget(selectedTarget)
    val hasCalendarModes = selectedTarget != CardAppearanceTarget.RECORDS
    val availableCalendarModes = remember(hasCalendarModes) {
        if (hasCalendarModes) HomeCalendarMode.entries else emptyList()
    }
    val selectedColorId = activeProfile.deskClockTextColorId
    val sleepColorId = activeProfile.sleepBarColorId
    val isWhiteBg = activeProfile.deskClockBackgroundTheme == "beyaz"
    val cardClockPosition = activeProfile.cardClockPosition
    val cardClockScale = activeProfile.cardClockScale.coerceIn(0.55f, 1.45f)
    val sleepBarCornerRadiusDp = activeProfile.sleepBarCornerRadiusDp
    val sleepBarWidthFraction = activeProfile.sleepBarWidthFraction
    val sleepBarAlpha = activeProfile.sleepBarAlpha
    var selectedTab by remember { mutableStateOf("clock") }
    var selectedClockSubTab by remember { mutableStateOf("style") }
    var selectedClockStyleSection by remember { mutableStateOf("style") }
    var selectedSleepSubTab by remember { mutableStateOf("style") }
    var selectedSleepStyleSection by remember { mutableStateOf("corner") }
    var selectedBarMode by remember { mutableStateOf(ElementVisibilityManager.homeCalendarMode) }
    val effectiveSelectedBarMode = selectedBarMode
    var previewForceBluetooth by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    var hasDndPolicyAccess by remember { mutableStateOf(SilentModeManager.hasPolicyAccess(context)) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasDndPolicyAccess = SilentModeManager.hasPolicyAccess(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val customClockColor = ClockColorPalettes.resolveColorOrNull(selectedColorId)
    val previewFg = remember(selectedColorId, customClockColor, isWhiteBg) {
        if (isWhiteBg) {
            if (customClockColor != null && selectedColorId != "pt_dark_1" && customClockColor != Color.White) {
                customClockColor
            } else {
                Color(0xFF111111)
            }
        } else {
            if (customClockColor != null && selectedColorId != "pt_dark_2" && customClockColor != Color.Black) {
                customClockColor
            } else {
                Color.White
            }
        }
    }
    val previewSleepBarColor = remember(sleepColorId, primaryColor) {
        SleepSessionManager.resolveBarColor(sleepColorId, primaryColor)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Önizleme Başlık Satırı: Önizleme | BT Test | Sıfırla
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Önizleme",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier.testTag("subheading_desk_clock_preview")
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val pillShape = RoundedCornerShape(8.dp)
                val actionRed = Color(0xFFDC2626)
                Row(
                    modifier = Modifier
                        .clip(pillShape)
                        .background(if (previewForceBluetooth) actionRed else actionRed.copy(alpha = 0.14f))
                        .border(
                            width = 1.dp,
                            color = actionRed,
                            shape = pillShape
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = if (previewForceBluetooth) PureWhite else actionRed),
                            onClick = { previewForceBluetooth = !previewForceBluetooth }
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("desk_clock_bt_preview_toggle_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Headphones,
                        contentDescription = "Bluetooth Testi",
                        tint = if (previewForceBluetooth) PureWhite else actionRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "BT Test",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = if (previewForceBluetooth) PureWhite else actionRed
                        ),
                        maxLines = 1
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(pillShape)
                        .background(actionRed)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = PureWhite),
                            onClick = {
                                ElementVisibilityManager.resetDeskClockAndSleepBarDefaults(context, selectedTarget)
                                previewForceBluetooth = false
                            }
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("desk_clock_reset_defaults_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Varsayılanlara Sıfırla",
                        tint = PureWhite,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Sıfırla",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = PureWhite
                        ),
                        maxLines = 1
                    )
                }
            }
        }

        // Sabit Yükseklikli Canlı Kart Üstü Önizleme Kutusu (Hava Durumu sayfasıyla 1:1 ortak)
        DeskClockAndTrackerLivePreviewBox(
            primaryColor = primaryColor,
            btStatus = btStatus,
            previewForceBluetooth = previewForceBluetooth,
            previewCalendarMode = if (selectedTab == "sleep" && hasCalendarModes) effectiveSelectedBarMode else HomeCalendarMode.DAILY,
            previewTarget = selectedTarget,
            testTag = "desk_clock_live_preview"
        )

        // Üst Sekmeler (3 Satır):
        // 1. Masaüstü Saati | Takip Barı
        // 2. Hepsi | Ana Sayfa | Özel Notlar
        // 3. Stil | Renk
        val mainTabs = listOf(
            "clock" to "Masaüstü Saati",
            "sleep" to "Takip Barı"
        )
        val activeSubTab = if (selectedTab == "clock") selectedClockSubTab else selectedSleepSubTab
        val subTabs = listOf(
            "style" to "Stil",
            "color" to "Renk"
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("desk_clock_main_tabs"),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                mainTabs.forEach { (tabId, label) ->
                    val isSelected = selectedTab == tabId
                    val chipShape = RoundedCornerShape(6.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(40.dp)
                            .clip(chipShape)
                            .background(if (isSelected) primaryColor else PureWhite)
                            .border(
                                border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                                shape = chipShape
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = if (isSelected) PureWhite else primaryColor),
                                onClick = { selectedTab = tabId }
                            )
                            .padding(horizontal = 8.dp)
                            .testTag("desk_clock_tab_$tabId"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) PureWhite else OnSurfaceLight
                            ),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Hedef Sayfa Seçici: Hepsi | Ana Sayfa | Özel Notlar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("desk_clock_target_tabs"),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CardAppearanceTarget.entries.forEach { target ->
                    val isSelected = selectedTarget == target
                    val chipShape = RoundedCornerShape(6.dp)
                    val targetWeight = when (target) {
                        CardAppearanceTarget.ALL -> 0.8f
                        CardAppearanceTarget.HOME -> 1.0f
                        CardAppearanceTarget.RECORDS -> 1.05f
                    }
                    Box(
                        modifier = Modifier
                            .weight(targetWeight)
                            .minimumInteractiveComponentSize()
                            .height(40.dp)
                            .clip(chipShape)
                            .background(if (isSelected) primaryColor else PureWhite)
                            .border(
                                border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                                shape = chipShape
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = if (isSelected) PureWhite else primaryColor),
                                onClick = { selectedTarget = target }
                            )
                            .padding(horizontal = 4.dp)
                            .testTag("desk_clock_target_${target.key}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = target.label,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 11.5.sp,
                                letterSpacing = (-0.2).sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) PureWhite else OnSurfaceLight
                            ),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("desk_clock_sub_tabs"),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                subTabs.forEach { (subId, label) ->
                    val isSelected = activeSubTab == subId
                    val subShape = RoundedCornerShape(6.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(40.dp)
                            .clip(subShape)
                            .background(if (isSelected) primaryColor else PureWhite)
                            .border(
                                border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                                shape = subShape
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = if (isSelected) PureWhite else primaryColor),
                                onClick = {
                                    if (selectedTab == "clock") {
                                        selectedClockSubTab = subId
                                    } else {
                                        selectedSleepSubTab = subId
                                    }
                                }
                            )
                            .padding(horizontal = 8.dp)
                            .testTag("desk_clock_subtab_${selectedTab}_$subId"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) PureWhite else OnSurfaceLight
                            ),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        if (selectedTab == "clock") {
            // ================= SEKME 1: MASAÜSTÜ SAATİ =================
            if (selectedClockSubTab == "color") {
                // Saat Yazı Rengi (8 Palet Modülü)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Saat Yazı Rengi",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = OnSurfaceLight
                        ),
                        modifier = Modifier.testTag("subheading_desk_clock_colors")
                    )

                    val isAutoSelected = selectedColorId == "auto" ||
                        ClockColorPalettes.resolveColorOrNull(selectedColorId) == null
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val autoShape = RoundedCornerShape(6.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(autoShape)
                                .background(if (isAutoSelected) primaryColor else PureWhite)
                                .border(
                                    width = 1.dp,
                                    color = if (isAutoSelected) primaryColor else Color(0xFFE2E8F0),
                                    shape = autoShape
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = if (isAutoSelected) PureWhite else primaryColor),
                                    onClick = {
                                        ElementVisibilityManager.setDeskClockTextColorId(context, "auto", selectedTarget)
                                    }
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("desk_clock_color_auto_box"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Otomatik (Zemine Göre)",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isAutoSelected) PureWhite else OnSurfaceLight
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Text(
                                text = ClockColorPalettes.colorLabel(selectedColorId),
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color(0xFF475569)
                                ),
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    StudioColorPickerPanel(
                        selectedColor = previewFg,
                        onColorSelected = { pickedColor ->
                            ElementVisibilityManager.setDeskClockTextColorId(context, colorToHex6(pickedColor), selectedTarget)
                        },
                        themeColor = primaryColor,
                        palettes = ClockColorPalettes.deskAndSleepPalettes,
                        showPaletteName = true,
                        showHexAndRgbInputs = true,
                        includeTransparentOptions = false
                    )
                }
            } else {
                val clockStyleSections = listOf(
                    "style" to "Saat Stili",
                    "position" to "Konum",
                    "size" to "Boyut",
                    "background" to "Zemin",
                    "options" to "Seçenekler"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("desk_clock_style_section_tabs"),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    clockStyleSections.forEach { (sectionId, label) ->
                        val isSelected = selectedClockStyleSection == sectionId
                        val chipShape = RoundedCornerShape(6.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .height(40.dp)
                                .clip(chipShape)
                                .background(if (isSelected) primaryColor else PureWhite)
                                .border(
                                    border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                                    shape = chipShape
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = if (isSelected) PureWhite else primaryColor),
                                    onClick = { selectedClockStyleSection = sectionId }
                                )
                                .padding(horizontal = 2.dp)
                                .testTag("desk_clock_style_tab_$sectionId"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontSize = 10.sp,
                                    letterSpacing = (-0.25).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) PureWhite else OnSurfaceLight
                                ),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                HorizontalDivider(color = primaryColor.copy(alpha = 0.10f), thickness = 1.dp)

                when (selectedClockStyleSection) {
                    "style" -> {
                        // 1. Saat Görünüm Stili (4 Görünüm - Tek sıra kompakt önizleme)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Saat Görünüm Stili",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = OnSurfaceLight
                                ),
                                modifier = Modifier.testTag("subheading_desk_clock_style")
                            )
                            DeskClockStyleSelectorGrid(
                                selectedStyleId = activeProfile.deskClockStyle,
                                onStyleChange = { styleId ->
                                    ElementVisibilityManager.setDeskClockStyle(context, styleId, selectedTarget)
                                },
                                primaryColor = primaryColor
                            )
                        }
                    }

                    "position" -> {
                        // 2. Kart Saati Konumu (Sol | Orta | Sağ | Sağ Alt)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Kart Saati Konumu",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = OnSurfaceLight
                                ),
                                modifier = Modifier.testTag("subheading_desk_clock_position")
                            )
                            DeskClockPositionSelectorRow(
                                selectedPosition = cardClockPosition,
                                onPositionChange = { pos ->
                                    ElementVisibilityManager.setCardClockPosition(context, pos, selectedTarget)
                                },
                                primaryColor = primaryColor
                            )
                        }
                    }

                    "size" -> {
                        // 3. Kart Saati Boyutu
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Kart Saati Boyutu",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = OnSurfaceLight
                                    ),
                                    modifier = Modifier.testTag("subheading_desk_clock_size")
                                )
                                Text(
                                    text = "%${(cardClockScale * 100f).roundToInt()}",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = primaryColor
                                    ),
                                    modifier = Modifier.testTag("desk_clock_size_value")
                                )
                            }
                            DeskClockSizePresetRow(
                                currentScale = cardClockScale,
                                onScaleSelected = { scale ->
                                    ElementVisibilityManager.setCardClockScale(context, scale, selectedTarget)
                                },
                                primaryColor = primaryColor
                            )
                            SnapSlider(
                                value = cardClockScale,
                                onValueChange = { scale ->
                                    ElementVisibilityManager.setCardClockScale(context, scale, selectedTarget)
                                },
                                valueRange = 0.55f..1.45f,
                                snapPoint = 1.0f,
                                thumbColor = primaryColor,
                                activeTrackColor = primaryColor,
                                modifier = Modifier
                                    .height(24.dp)
                                    .testTag("desk_clock_size_slider")
                            )
                        }
                    }

                    "background" -> {
                        // 4. Yatay Masa Saati Zemini
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Yatay Masa Saati Zemini",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = OnSurfaceLight
                                ),
                                modifier = Modifier.testTag("subheading_desk_clock_background")
                            )
                            DeskClockBackgroundSelectorRow(
                                selectedTheme = activeProfile.deskClockBackgroundTheme,
                                onThemeChange = { themeId ->
                                    ElementVisibilityManager.setDeskClockBackgroundTheme(context, themeId, selectedTarget)
                                },
                                primaryColor = primaryColor
                            )
                        }
                    }

                    else -> {
                        // 5. Saat Anahtarları
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            DeskClockToggleRow(
                                title = "Kart Üzerinde Canlı Saat",
                                checked = activeProfile.showCardClock,
                                onCheckedChange = { ElementVisibilityManager.setCardClockVisible(context, it, selectedTarget) },
                                primaryColor = primaryColor,
                                tag = "desk_clock_show_card_clock_switch"
                            )
                            DeskClockToggleRow(
                                title = "Saniyeyi Göster",
                                checked = activeProfile.showDeskClockSeconds,
                                onCheckedChange = { ElementVisibilityManager.setDeskClockSecondsVisible(context, it, selectedTarget) },
                                primaryColor = primaryColor,
                                tag = "desk_clock_show_seconds_switch"
                            )
                            if (selectedTarget == CardAppearanceTarget.ALL || selectedTarget == CardAppearanceTarget.HOME) {
                                DeskClockToggleRow(
                                    title = "Yatayda Masaüstü Saati",
                                    checked = ElementVisibilityManager.enableLandscapeDeskClock,
                                    onCheckedChange = { ElementVisibilityManager.setLandscapeDeskClockEnabled(context, it) },
                                    primaryColor = primaryColor,
                                    tag = "desk_clock_enable_landscape_switch"
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // ================= SEKME 2: TAKİP BARI =================
            if (selectedSleepSubTab == "color") {
                // Takip Barı Rengi (8 Palet Modülü)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Takip Barı Rengi",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = OnSurfaceLight
                        ),
                        modifier = Modifier.testTag("subheading_sleep_bar_color")
                    )

                    val isDefaultOrange = sleepColorId == "turuncu" ||
                        sleepColorId.equals("#FF6B35", ignoreCase = true)
                    val isThemeColor = sleepColorId == "tema"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val quickSleepPresets = listOf(
                            Triple("turuncu", "Varsayılan Turuncu", isDefaultOrange),
                            Triple("tema", "Uygulama Teması", isThemeColor)
                        )
                        quickSleepPresets.forEach { (presetId, presetLabel, active) ->
                            val chipShape = RoundedCornerShape(6.dp)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .height(40.dp)
                                    .clip(chipShape)
                                    .background(if (active) primaryColor else PureWhite)
                                    .border(
                                        width = 1.dp,
                                        color = if (active) primaryColor else Color(0xFFE2E8F0),
                                        shape = chipShape
                                    )
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = ripple(color = if (active) PureWhite else primaryColor),
                                        onClick = {
                                            ElementVisibilityManager.setSleepBarColorId(context, presetId, selectedTarget)
                                        }
                                    )
                                    .padding(horizontal = 10.dp)
                                    .testTag("sleep_bar_color_$presetId"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = presetLabel,
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (active) PureWhite else OnSurfaceLight
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    StudioColorPickerPanel(
                        selectedColor = previewSleepBarColor,
                        onColorSelected = { pickedColor ->
                            ElementVisibilityManager.setSleepBarColorId(context, colorToHex6(pickedColor), selectedTarget)
                        },
                        themeColor = primaryColor,
                        palettes = ClockColorPalettes.deskAndSleepPalettes,
                        showPaletteName = true,
                        showHexAndRgbInputs = true,
                        includeTransparentOptions = false
                    )
                }
            } else {
                val activeModeBarHeightDp = if (hasCalendarModes) {
                    ElementVisibilityManager.sleepBarHeightForMode(effectiveSelectedBarMode)
                } else {
                    activeProfile.sleepBarHeightDp
                }
                // Üstte: Kartta Takip Barı (Hepsi & Ana Sayfa'da mod düğmeleri, Özel Notlar'da aç/kapa anahtarı)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (hasCalendarModes) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Kartta Takip Barı",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = OnSurfaceLight
                                ),
                                modifier = Modifier.testTag("subheading_sleep_bar_visibility")
                            )
                            Text(
                                text = "Seçili olanlarda görünür",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = primaryColor
                                )
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            availableCalendarModes.forEach { mode ->
                                val isVisible = ElementVisibilityManager.isSleepBarVisibleForMode(mode)
                                val chipShape = RoundedCornerShape(6.dp)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .height(40.dp)
                                        .clip(chipShape)
                                        .background(if (isVisible) primaryColor else PureWhite)
                                        .border(
                                            border = BorderStroke(1.dp, if (isVisible) primaryColor else Color(0xFFE2E8F0)),
                                            shape = chipShape
                                        )
                                        .clickable {
                                            ElementVisibilityManager.setSleepBarVisibleForMode(context, mode, !isVisible, selectedTarget)
                                            selectedBarMode = mode
                                        }
                                        .padding(horizontal = 4.dp)
                                        .testTag("sleep_bar_visible_btn_${mode.key}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = mode.label,
                                        style = TextStyle(
                                            fontFamily = FontFamily.Default,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isVisible) Color.White else OnSurfaceLight
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    } else {
                        DeskClockToggleRow(
                            title = "Kartta Takip Barı (${selectedTarget.label})",
                            checked = activeProfile.showCardSleepBar,
                            onCheckedChange = {
                                ElementVisibilityManager.setCardSleepBarVisible(context, it, selectedTarget)
                            },
                            primaryColor = primaryColor,
                            tag = "sleep_bar_target_visible_switch"
                        )
                    }
                }

                HorizontalDivider(color = primaryColor.copy(alpha = 0.10f), thickness = 1.dp)

                val sleepStyleSections = listOf(
                    "corner" to "Köşe Kavisi",
                    "size" to "Bar Boyutu",
                    "opacity" to "Opaklık",
                    "options" to "Seçenekler"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sleep_bar_style_section_tabs"),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    sleepStyleSections.forEach { (sectionId, label) ->
                        val isSelected = selectedSleepStyleSection == sectionId
                        val chipShape = RoundedCornerShape(6.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .height(40.dp)
                                .clip(chipShape)
                                .background(if (isSelected) primaryColor else PureWhite)
                                .border(
                                    border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                                    shape = chipShape
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = if (isSelected) PureWhite else primaryColor),
                                    onClick = { selectedSleepStyleSection = sectionId }
                                )
                                .padding(horizontal = 4.dp)
                                .testTag("sleep_bar_style_tab_$sectionId"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontSize = 11.sp,
                                    letterSpacing = (-0.2).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) PureWhite else OnSurfaceLight
                                ),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                HorizontalDivider(color = primaryColor.copy(alpha = 0.10f), thickness = 1.dp)

                when (selectedSleepStyleSection) {
                    "corner" -> {
                        // 2. Köşe Kavisi (4 Hazır Ayar + Slider)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Köşe Kavisi",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = OnSurfaceLight
                                    ),
                                    modifier = Modifier.testTag("subheading_sleep_bar_corner")
                                )
                                Text(
                                    text = "${sleepBarCornerRadiusDp.roundToInt()} dp",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = primaryColor
                                    ),
                                    modifier = Modifier.testTag("sleep_bar_corner_value")
                                )
                            }

                            val sleepCornerPresets = listOf(
                                0f to "Kare",
                                8f to "Hafif",
                                16f to "Yuvarlak",
                                28f to "Kapsül"
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                sleepCornerPresets.forEach { (presetRadius, label) ->
                                    val isSelected = abs(sleepBarCornerRadiusDp - presetRadius) < 1.5f
                                    val chipShape = RoundedCornerShape(6.dp)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .height(40.dp)
                                            .clip(chipShape)
                                            .background(if (isSelected) primaryColor else PureWhite)
                                            .border(
                                                border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                                                shape = chipShape
                                            )
                                            .clickable {
                                                ElementVisibilityManager.setSleepBarCornerRadiusDp(context, presetRadius, selectedTarget)
                                            }
                                            .padding(horizontal = 6.dp)
                                            .testTag("sleep_bar_corner_preset_${presetRadius.toInt()}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = TextStyle(
                                                fontFamily = FontFamily.Default,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color.White else OnSurfaceLight
                                            )
                                        )
                                    }
                                }
                            }

                            SnapSlider(
                                value = sleepBarCornerRadiusDp,
                                onValueChange = { ElementVisibilityManager.setSleepBarCornerRadiusDp(context, it, selectedTarget) },
                                valueRange = 0f..28f,
                                snapPoint = 16f,
                                thumbColor = primaryColor,
                                activeTrackColor = primaryColor,
                                modifier = Modifier
                                    .height(24.dp)
                                    .testTag("sleep_bar_corner_slider")
                            )
                        }
                    }

                    "size" -> {
                        // 3. Bar Boyutu (Moda Göre İncelik + Genişlik)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (hasCalendarModes) {
                                        "Bar Boyutu (${effectiveSelectedBarMode.label})"
                                    } else {
                                        "Bar Boyutu (${selectedTarget.label})"
                                    },
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = OnSurfaceLight
                                    ),
                                    modifier = Modifier.testTag("subheading_sleep_bar_size")
                                )
                                Text(
                                    text = "${activeModeBarHeightDp.roundToInt()} dp",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = primaryColor
                                    ),
                                    modifier = Modifier.testTag("sleep_bar_height_value")
                                )
                            }

                            if (hasCalendarModes) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    availableCalendarModes.forEach { mode ->
                                        val isSelected = effectiveSelectedBarMode == mode
                                        val chipShape = RoundedCornerShape(6.dp)
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .height(40.dp)
                                                .clip(chipShape)
                                                .background(if (isSelected) primaryColor else PureWhite)
                                                .border(
                                                    border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                                                    shape = chipShape
                                                )
                                                .clickable { selectedBarMode = mode }
                                                .padding(horizontal = 4.dp)
                                                .testTag("sleep_bar_mode_${mode.key}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = mode.label,
                                                style = TextStyle(
                                                    fontFamily = FontFamily.Default,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) Color.White else OnSurfaceLight
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            val heightPresets = listOf(
                                Triple("ince", "İnce", 34f),
                                Triple("orta", "Orta", 56f),
                                Triple("genis", "Geniş", 68f)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                heightPresets.forEach { (id, label, heightVal) ->
                                    val isSelected = abs(activeModeBarHeightDp - heightVal) < 2.5f
                                    val chipShape = RoundedCornerShape(6.dp)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .height(40.dp)
                                            .clip(chipShape)
                                            .background(if (isSelected) primaryColor else PureWhite)
                                            .border(
                                                border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                                                shape = chipShape
                                            )
                                            .clickable {
                                                if (hasCalendarModes) {
                                                    ElementVisibilityManager.setSleepBarHeightForMode(context, effectiveSelectedBarMode, heightVal, selectedTarget)
                                                } else {
                                                    ElementVisibilityManager.setSleepBarHeightDp(context, heightVal, selectedTarget)
                                                }
                                            }
                                            .padding(horizontal = 6.dp)
                                            .testTag("sleep_bar_size_$id"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            style = TextStyle(
                                                fontFamily = FontFamily.Default,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color.White else OnSurfaceLight
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            SnapSlider(
                                value = activeModeBarHeightDp,
                                onValueChange = {
                                    if (hasCalendarModes) {
                                        ElementVisibilityManager.setSleepBarHeightForMode(context, effectiveSelectedBarMode, it, selectedTarget)
                                    } else {
                                        ElementVisibilityManager.setSleepBarHeightDp(context, it, selectedTarget)
                                    }
                                },
                                valueRange = 28f..72f,
                                snapPoint = if (hasCalendarModes && (effectiveSelectedBarMode == HomeCalendarMode.MONTHLY || effectiveSelectedBarMode == HomeCalendarMode.YEARLY)) 36f else 56f,
                                thumbColor = primaryColor,
                                activeTrackColor = primaryColor,
                                modifier = Modifier
                                    .height(24.dp)
                                    .testTag("sleep_bar_height_slider")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Bar Genişliği",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = OnSurfaceLight
                                    ),
                                    modifier = Modifier.testTag("subheading_sleep_bar_width")
                                )
                                Text(
                                    text = "%${(sleepBarWidthFraction * 100f).roundToInt()}",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = primaryColor
                                    ),
                                    modifier = Modifier.testTag("sleep_bar_width_value")
                                )
                            }
                            SnapSlider(
                                value = sleepBarWidthFraction,
                                onValueChange = { ElementVisibilityManager.setSleepBarWidthFraction(context, it, selectedTarget) },
                                valueRange = 0.60f..1.0f,
                                snapPoint = 1.0f,
                                thumbColor = primaryColor,
                                activeTrackColor = primaryColor,
                                modifier = Modifier
                                    .height(24.dp)
                                    .testTag("sleep_bar_width_slider")
                            )
                        }
                    }

                    "opacity" -> {
                        // 4. Bar Opaklığı
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Bar Opaklığı",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = OnSurfaceLight
                                    ),
                                    modifier = Modifier.testTag("subheading_sleep_bar_opacity")
                                )
                                Text(
                                    text = "%${(sleepBarAlpha * 100f).roundToInt()}",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = primaryColor
                                    ),
                                    modifier = Modifier.testTag("sleep_bar_opacity_value")
                                )
                            }
                            SnapSlider(
                                value = sleepBarAlpha,
                                onValueChange = { ElementVisibilityManager.setSleepBarAlpha(context, it, selectedTarget) },
                                valueRange = 0.15f..1.0f,
                                snapPoint = 1.0f,
                                thumbColor = primaryColor,
                                activeTrackColor = primaryColor,
                                modifier = Modifier
                                    .height(24.dp)
                                    .testTag("sleep_bar_opacity_slider")
                            )
                        }
                    }

                    else -> {
                        // 5. Takip Barı Metni, Uyku Ses Sensörü, Otomatik Sessiz Mod ve Bluetooth Anahtarları
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            DeskClockToggleRow(
                                title = "Uyku Modunda Ses Sensörü (Horlama Yakala)",
                                checked = com.example.util.DayTrackerStorage.sleepSensorEnabled,
                                onCheckedChange = { com.example.util.DayTrackerStorage.setSleepSensorEnabled(context, it) },
                                primaryColor = primaryColor,
                                tag = "sleep_audio_sensor_switch"
                            )
                            DeskClockToggleRow(
                                title = "Kayıt ve Uykuda Otomatik Sessiz Mod",
                                checked = SilentModeManager.autoSilentEnabled,
                                onCheckedChange = { enabled ->
                                    SilentModeManager.setAutoSilentEnabled(context, enabled)
                                    if (enabled && !SilentModeManager.hasPolicyAccess(context)) {
                                        SilentModeManager.openPolicySettings(context)
                                    }
                                },
                                primaryColor = primaryColor,
                                tag = "auto_silent_on_record_switch"
                            )
                            if (SilentModeManager.autoSilentEnabled && !hasDndPolicyAccess) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(primaryColor.copy(alpha = 0.08f))
                                        .border(1.dp, primaryColor.copy(alpha = 0.24f), RoundedCornerShape(10.dp))
                                        .clickable { SilentModeManager.openPolicySettings(context) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                        .testTag("auto_silent_permission_banner"),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Otomatik sessize alma için Rahatsız Etmeyin izni gerekli",
                                        style = TextStyle(
                                            fontFamily = FontFamily.Default,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.5.sp,
                                            color = OnSurfaceLight.copy(alpha = 0.85f)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 8.dp)
                                    )
                                    Text(
                                        text = "İzin Ver",
                                        style = TextStyle(
                                            fontFamily = FontFamily.Default,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            color = primaryColor
                                        )
                                    )
                                }
                            }
                            DeskClockToggleRow(
                                title = "Takip Barı İç Metni",
                                checked = activeProfile.showSleepBarLabel,
                                onCheckedChange = { ElementVisibilityManager.setSleepBarLabelVisible(context, it, selectedTarget) },
                                primaryColor = primaryColor,
                                tag = "desk_clock_show_sleep_label_switch"
                            )
                            DeskClockToggleRow(
                                title = "Kartta Bluetooth Kulaklık Göstergesi",
                                checked = activeProfile.showCardBluetooth,
                                onCheckedChange = { ElementVisibilityManager.setCardBluetoothVisible(context, it, selectedTarget) },
                                primaryColor = primaryColor,
                                tag = "desk_clock_show_bluetooth_switch"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun DeskClockToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    primaryColor: Color,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { onCheckedChange(!checked) }
            )
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = OnSurfaceLight
            ),
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        )
        AppSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            activeColor = primaryColor,
            modifier = Modifier.testTag(tag)
        )
    }
}

@Composable
private fun DeskClockBackgroundSelectorRow(
    selectedTheme: String,
    onThemeChange: (String) -> Unit,
    primaryColor: Color
) {
    val options = listOf(
        "siyah" to "Siyah (AMOLED)",
        "beyaz" to "Beyaz"
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        options.forEach { (themeId, label) ->
            val isSelected = selectedTheme == themeId
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) primaryColor else PureWhite)
                    .border(
                        border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .clickable { onThemeChange(themeId) }
                    .padding(vertical = 12.dp)
                    .testTag("desk_clock_bg_$themeId"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(if (themeId == "siyah") Color.Black else Color.White)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) Color.White.copy(alpha = 0.7f) else Color(0xFFCBD5E1),
                                shape = CircleShape
                            )
                    )
                    Text(
                        text = label,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else OnSurfaceLight
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun DeskClockStyleSelectorGrid(
    selectedStyleId: String,
    onStyleChange: (String) -> Unit,
    primaryColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        DeskClockStyle.entries.forEach { clockStyle ->
            val isSelected = selectedStyleId == clockStyle.id
            val borderColor = if (isSelected) primaryColor else Color(0xFFE2E8F0)
            val bgColor = if (isSelected) primaryColor else PureWhite
            val itemShape = RoundedCornerShape(8.dp)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(itemShape)
                    .background(bgColor)
                    .border(1.dp, borderColor, itemShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = if (isSelected) PureWhite else primaryColor),
                        onClick = { onStyleChange(clockStyle.id) }
                    )
                    .padding(horizontal = 4.dp, vertical = 9.dp)
                    .testTag("desk_clock_style_${clockStyle.id}"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                DeskClockMiniPreview(
                    style = clockStyle,
                    primaryColor = primaryColor,
                    isSelected = isSelected,
                    compact = true
                )
                Text(
                    text = clockStyle.label,
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 10.5.sp,
                        letterSpacing = (-0.2).sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) PureWhite else OnSurfaceLight
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DeskClockPositionSelectorRow(
    selectedPosition: String,
    onPositionChange: (String) -> Unit,
    primaryColor: Color
) {
    val options = listOf(
        "sol" to "Sol",
        "orta" to "Orta",
        "sag" to "Sağ",
        "sag_alt" to "Sağ Alt"
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (posId, label) ->
            val isSelected = selectedPosition == posId
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) primaryColor else PureWhite)
                    .border(
                        border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .clickable { onPositionChange(posId) }
                    .padding(vertical = 11.dp)
                    .testTag("desk_clock_position_$posId"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else OnSurfaceLight
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DeskClockSizePresetRow(
    currentScale: Float,
    onScaleSelected: (Float) -> Unit,
    primaryColor: Color
) {
    val presets = listOf(
        Triple("kucuk", "Küçük", 0.70f),
        Triple("orta", "Orta", 1.00f),
        Triple("buyuk", "Büyük", 1.30f)
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        presets.forEach { (id, label, scaleVal) ->
            val isSelected = abs(currentScale - scaleVal) < 0.04f
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) primaryColor else PureWhite)
                    .border(
                        border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .clickable { onScaleSelected(scaleVal) }
                    .padding(vertical = 10.dp)
                    .testTag("desk_clock_size_$id"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else OnSurfaceLight
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}


