package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.dream.CalendarCardMeta
import com.example.dream.DreamCalendarManager
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.util.AppHaptics
import com.example.util.BluetoothHeadsetStatus
import com.example.util.DayTrackerStorage
import com.example.util.SilentModeManager
import com.example.util.SleepSessionManager
import com.example.util.SleepSessionSegment
import com.example.util.SleepSessionState
import com.example.util.TrackerBarMode
import com.example.util.VoiceNoteRecorderManager
import com.example.util.VoiceRecorderState
import com.example.util.WeatherRepository
import com.example.util.WeatherSnapshot
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SleepStatusHeaderPanel(
    calendarMeta: CalendarCardMeta?,
    filteredHomeCards: List<Int>,
    todayCardNumber: Int,
    onSelectCardNumber: (Int) -> Unit,
    formattedClockText: String,
    clockStyle: DeskClockStyle,
    clockColor: Color,
    showTopClock: Boolean,
    clockAlignment: Alignment,
    clockScale: Float,
    topClockMaxHeight: Dp,
    showSleepBar: Boolean,
    sleepBarColor: Color,
    sleepBarCornerRadiusDp: Float = 16f,
    sleepBarHeightDp: Float = 56f,
    sleepBarWidthFraction: Float = 1.0f,
    sleepBarAlpha: Float = 1.0f,
    showSleepBarLabel: Boolean = true,
    showWeather: Boolean,
    weatherSnapshot: WeatherSnapshot,
    showBluetooth: Boolean,
    bluetoothStatus: BluetoothHeadsetStatus,
    compact: Boolean = false,
    previewForceBluetooth: Boolean = false,
    isLightSurface: Boolean = false,
    onWeatherClick: (() -> Unit)? = null,
    headerLabelOverride: String? = null,
    showJumpTodayOverride: Boolean? = null,
    jumpButtonLabel: String = "Bugün",
    onJumpTodayOverride: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val textPrimary = if (isLightSurface) Color(0xFF0F172A) else Color.White
    val isBtVisible = showBluetooth && (bluetoothStatus.isConnected || previewForceBluetooth)
    val topHeaderLabel = headerLabelOverride ?: calendarMeta?.let { "${it.weekdayName} ${it.dayOfMonth}" }
    val resolvedCardNum = calendarMeta?.cardNumber ?: todayCardNumber

    Box(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp)
        ) {
            if (topHeaderLabel != null) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = topHeaderLabel,
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium,
                            fontSize = if (compact) 12.sp else 14.sp,
                            letterSpacing = 0.3.sp,
                            color = textPrimary.copy(alpha = 0.88f)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("card_top_date_label")
                    )
                }
            }

            if (showTopClock) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_top_clock_box"),
                    contentAlignment = clockAlignment
                ) {
                    DeskClockDisplay(
                        formattedTime = formattedClockText,
                        style = clockStyle,
                        fgPrimary = clockColor,
                        baseFontSize = (38f * clockScale).sp,
                        isExpanded = true,
                        isDeskClock = false,
                        maxClockHeight = topClockMaxHeight,
                        contentAlignment = clockAlignment,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (showSleepBar) {
                CardSignatureTrackerBar(
                    sleepBarColor = sleepBarColor,
                    cornerRadiusDp = sleepBarCornerRadiusDp,
                    heightDp = sleepBarHeightDp,
                    widthFraction = sleepBarWidthFraction,
                    alpha = sleepBarAlpha,
                    showLabel = showSleepBarLabel,
                    isLightSurface = isLightSurface,
                    compact = compact,
                    targetCardNumber = resolvedCardNum
                )
            }

            if (showWeather || isBtVisible) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showWeather) {
                        CardWeatherIndicator(
                            weatherSnapshot = weatherSnapshot,
                            textColor = textPrimary,
                            compact = compact,
                            onWeatherClick = onWeatherClick,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    if (isBtVisible) {
                        Row(
                            modifier = Modifier.testTag("card_bluetooth_indicator"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Headphones,
                                contentDescription = bluetoothStatus.deviceName
                                    ?.let { "Bluetooth Kulaklık Bağlı: $it" }
                                    ?: "Bluetooth Kulaklık Bağlı",
                                tint = textPrimary.copy(alpha = 0.92f),
                                modifier = Modifier.size(if (compact) 16.dp else 19.dp)
                            )
                            Icon(
                                imageVector = Icons.Default.BluetoothConnected,
                                contentDescription = "Bluetooth Bağlı",
                                tint = textPrimary.copy(alpha = 0.92f),
                                modifier = Modifier.size(if (compact) 15.dp else 18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CardWeatherIndicator(
    weatherSnapshot: WeatherSnapshot,
    textColor: Color,
    compact: Boolean = false,
    onWeatherClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val weatherIcon = remember(weatherSnapshot.weatherCode, weatherSnapshot.isDay) {
        WeatherRepository.iconForWmoCode(weatherSnapshot.weatherCode, weatherSnapshot.isDay)
    }

    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = textColor),
                onClick = {
                    AppHaptics.performClick(view, haptic)
                    if (onWeatherClick != null) {
                        onWeatherClick()
                    } else {
                        scope.launch {
                            WeatherRepository.refreshIfNeeded(context, force = true)
                        }
                    }
                }
            )
            .padding(vertical = 2.dp, horizontal = 2.dp)
            .testTag("card_weather_indicator"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        val weatherDisplayText = if (weatherSnapshot.cityLabel.isNotBlank()) {
            "${weatherSnapshot.formattedTemp} / ${weatherSnapshot.cityLabel}"
        } else {
            weatherSnapshot.formattedTemp
        }
        Icon(
            imageVector = weatherIcon,
            contentDescription = weatherSnapshot.conditionLabel,
            tint = textColor.copy(alpha = 0.85f),
            modifier = Modifier.size(if (compact) 15.dp else 18.dp)
        )
        Text(
            text = weatherDisplayText,
            style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Light,
                fontSize = if (compact) 17.sp else 21.sp,
                color = textColor,
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun CardSignatureTrackerBar(
    sleepBarColor: Color,
    cornerRadiusDp: Float = 16f,
    heightDp: Float = 56f,
    widthFraction: Float = 1.0f,
    alpha: Float = 1.0f,
    showLabel: Boolean = true,
    isLightSurface: Boolean = false,
    compact: Boolean = false,
    targetCardNumber: Int = 0,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(Unit) {
        DayTrackerStorage.ensureLoaded(context)
        SleepSessionManager.ensureLoaded(context)
        SilentModeManager.ensureLoaded(context)
    }

    val resolvedCardNum = if (targetCardNumber > 0) targetCardNumber else DreamCalendarManager.todayCardNumber().coerceAtLeast(1)
    val voiceState = VoiceNoteRecorderManager.state
    val sleepState = SleepSessionManager.sessionState
    val activeMode = when {
        voiceState != VoiceRecorderState.IDLE -> TrackerBarMode.VOICE
        sleepState != SleepSessionState.IDLE -> TrackerBarMode.SLEEP
        else -> DayTrackerStorage.activeMode
    }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(sleepState) {
        nowMs = System.currentTimeMillis()
        if (sleepState == SleepSessionState.RUNNING) {
            while (true) {
                delay(1000L)
                nowMs = System.currentTimeMillis()
            }
        }
    }

    LaunchedEffect(voiceState) {
        if (voiceState == VoiceRecorderState.RECORDING) {
            while (true) {
                VoiceNoteRecorderManager.pollFrame()
                delay(75L)
            }
        }
    }

    var showSilentPolicyDialog by remember { mutableStateOf(false) }
    fun maybePromptSilentPolicyIfNeeded() {
        if (SilentModeManager.autoSilentEnabled &&
            !SilentModeManager.hasPolicyAccess(context) &&
            !SilentModeManager.hasPromptedPermission
        ) {
            showSilentPolicyDialog = true
        }
    }

    var pendingAction by remember { mutableStateOf<TrackerBarMode?>(null) }
    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val mode = pendingAction
        pendingAction = null
        when (mode) {
            TrackerBarMode.VOICE -> {
                if (granted) {
                    VoiceNoteRecorderManager.toggleOrStart(
                        context = context,
                        cardNumber = resolvedCardNum,
                        zikirKey = resolvedCardNum.toString()
                    )
                    maybePromptSilentPolicyIfNeeded()
                }
            }
            TrackerBarMode.SLEEP -> {
                // İzin verildiyse ses sensörlü, verilmediyse sıfır pil zaman takibi başlar
                SleepSessionManager.togglePlayPause(context, resolvedCardNum)
                maybePromptSilentPolicyIfNeeded()
            }
            null -> Unit
        }
    }

    fun triggerVoiceToggle() {
        if (sleepState != SleepSessionState.IDLE) return
        val hasAudio = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasAudio || VoiceNoteRecorderManager.state != VoiceRecorderState.IDLE) {
            val isStartingOrResuming = VoiceNoteRecorderManager.state != VoiceRecorderState.RECORDING
            DayTrackerStorage.setActiveMode(context, TrackerBarMode.VOICE)
            VoiceNoteRecorderManager.toggleOrStart(
                context = context,
                cardNumber = resolvedCardNum,
                zikirKey = resolvedCardNum.toString()
            )
            if (isStartingOrResuming) {
                maybePromptSilentPolicyIfNeeded()
            }
        } else {
            pendingAction = TrackerBarMode.VOICE
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun triggerSleepToggle() {
        if (voiceState != VoiceRecorderState.IDLE) return
        DayTrackerStorage.setActiveMode(context, TrackerBarMode.SLEEP)
        val needMic = DayTrackerStorage.sleepSensorEnabled && sleepState == SleepSessionState.IDLE
        val hasAudio = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (!needMic || hasAudio) {
            val isStartingOrResuming = sleepState != SleepSessionState.RUNNING
            SleepSessionManager.togglePlayPause(context, resolvedCardNum)
            if (isStartingOrResuming) {
                maybePromptSilentPolicyIfNeeded()
            }
        } else {
            pendingAction = TrackerBarMode.SLEEP
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val textPrimary = if (isLightSurface) Color(0xFF0F172A) else Color.White
    val effectiveBarAlpha = alpha.coerceIn(0.15f, 1.0f)
    val barLuminance = 0.299f * sleepBarColor.red + 0.587f * sleepBarColor.green + 0.114f * sleepBarColor.blue
    val barInkColor = if (effectiveBarAlpha < 0.52f) {
        if (isLightSurface) Color(0xFF0A0F14) else Color.White
    } else {
        if (barLuminance > 0.45f) Color(0xFF0A0F14) else Color.White
    }
    val effectiveBarColor = sleepBarColor.copy(alpha = effectiveBarAlpha)
    val segments = buildList {
        addAll(SleepSessionManager.recordedSegments)
        SleepSessionManager.activeSegment(nowMs)?.let { add(it) }
    }

    val isSessionBusy = voiceState != VoiceRecorderState.IDLE || sleepState != SleepSessionState.IDLE

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 5.dp)
    ) {
        // Üst Satır: Solda aktif durum + Kaydet/Sıfırla, Sağda [Sesli Not] & [Uyku] kutucukları
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (voiceState != VoiceRecorderState.IDLE) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(
                                if (voiceState == VoiceRecorderState.RECORDING) Color(0xFFEF4444) else Color(0xFFF59E0B)
                            )
                    )
                    Text(
                        text = DayTrackerStorage.formatDurationClock(VoiceNoteRecorderManager.elapsedSeconds),
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 11.sp else 12.sp,
                            color = textPrimary.copy(alpha = 0.90f)
                        ),
                        maxLines = 1
                    )
                    if (SilentModeManager.isSilentSessionActive) {
                        Icon(
                            imageVector = Icons.Default.NotificationsOff,
                            contentDescription = "Sessiz mod açık",
                            tint = textPrimary.copy(alpha = 0.78f),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable {
                                AppHaptics.performClick(view, haptic)
                                VoiceNoteRecorderManager.saveAndFinish(context)
                            }
                            .padding(6.dp)
                            .testTag("voice_bar_save_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Sesli Notu Kaydet",
                            tint = sleepBarColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable {
                                AppHaptics.performClick(view, haptic)
                                VoiceNoteRecorderManager.discard(context)
                            }
                            .padding(6.dp)
                            .testTag("voice_bar_reset_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Ses Kaydını İptal Et",
                            tint = textPrimary.copy(alpha = 0.68f),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            } else if (sleepState != SleepSessionState.IDLE) {
                val snoreCount = SleepSessionManager.pendingSnoreClips.size
                val sleepDuration = DayTrackerStorage.formatDurationClock(SleepSessionManager.currentElapsedSeconds(nowMs))
                val snoreSuffix = when {
                    SleepSessionManager.isSnoreRecordingActive -> " · 🎙"
                    snoreCount > 0 -> " · $snoreCount ses"
                    else -> ""
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Text(
                        text = "$sleepDuration$snoreSuffix",
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 11.sp else 12.sp,
                            color = textPrimary.copy(alpha = 0.90f)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (SilentModeManager.isSilentSessionActive) {
                        Icon(
                            imageVector = Icons.Default.NotificationsOff,
                            contentDescription = "Sessiz mod açık",
                            tint = textPrimary.copy(alpha = 0.78f),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable {
                                AppHaptics.performClick(view, haptic)
                                SleepSessionManager.finishAndSave(context, resolvedCardNum)
                            }
                            .padding(6.dp)
                            .testTag("sleep_bar_save_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Uykuyu Bitir ve Kaydet",
                            tint = sleepBarColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable {
                                AppHaptics.performClick(view, haptic)
                                SleepSessionManager.reset(context)
                            }
                            .padding(6.dp)
                            .testTag("sleep_bar_reset_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Uyku Takibini Sıfırla",
                            tint = textPrimary.copy(alpha = 0.68f),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.width(1.dp))
            }

            // Sağ Üst: [ Sesli Not ] ve [ Uyku ] kutucukları
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val voiceSelected = activeMode == TrackerBarMode.VOICE
                val sleepSelected = activeMode == TrackerBarMode.SLEEP
                val normalizedCornerRatio = cornerRadiusDp.coerceIn(0f, 28f) / 28f
                val maxPillCornerDp = if (compact) 13f else 16f
                val pillShape = RoundedCornerShape((normalizedCornerRatio * maxPillCornerDp).dp)

                // 1. Sesli Not Kutucuğu
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(pillShape)
                        .background(
                            if (voiceSelected) sleepBarColor.copy(alpha = 0.22f) else textPrimary.copy(alpha = 0.08f)
                        )
                        .border(
                            width = 1.dp,
                            color = if (voiceSelected) sleepBarColor.copy(alpha = 0.72f) else textPrimary.copy(alpha = 0.16f),
                            shape = pillShape
                        )
                        .clickable(enabled = sleepState == SleepSessionState.IDLE) {
                            AppHaptics.performClick(view, haptic)
                            if (activeMode == TrackerBarMode.VOICE || voiceState != VoiceRecorderState.IDLE) {
                                triggerVoiceToggle()
                            } else {
                                DayTrackerStorage.setActiveMode(context, TrackerBarMode.VOICE)
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                        .testTag("tracker_mode_voice_pill"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Sesli Not Modu",
                            tint = if (voiceSelected) sleepBarColor else textPrimary.copy(alpha = 0.72f),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "Sesli Not",
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                color = if (voiceSelected) textPrimary else textPrimary.copy(alpha = 0.72f)
                            ),
                            maxLines = 1
                        )
                    }
                }

                // 2. Uyku Takibini Başlat Kutucuğu
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(pillShape)
                        .background(
                            if (sleepSelected) sleepBarColor.copy(alpha = 0.22f) else textPrimary.copy(alpha = 0.08f)
                        )
                        .border(
                            width = 1.dp,
                            color = if (sleepSelected) sleepBarColor.copy(alpha = 0.72f) else textPrimary.copy(alpha = 0.16f),
                            shape = pillShape
                        )
                        .clickable(enabled = voiceState == VoiceRecorderState.IDLE) {
                            AppHaptics.performClick(view, haptic)
                            triggerSleepToggle()
                        }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                        .testTag("tracker_mode_sleep_pill"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bedtime,
                            contentDescription = "Uyku Takibini Başlat",
                            tint = if (sleepSelected) sleepBarColor else textPrimary.copy(alpha = 0.72f),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = if (sleepState == SleepSessionState.RUNNING) "Uyku Açık" else "Uyku",
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                color = if (sleepSelected) textPrimary else textPrimary.copy(alpha = 0.72f)
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Ana Takip / Ses Kayıt Barı (Dokununca aktif modu başlat / duraklat / devam et)
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            SleepCapsuleTimelineBar(
                barColor = effectiveBarColor,
                baseSolidColor = sleepBarColor,
                barAlpha = effectiveBarAlpha,
                cornerRadiusDp = cornerRadiusDp,
                heightDp = heightDp,
                showLabel = showLabel,
                inkColor = barInkColor,
                activeMode = activeMode,
                voiceState = voiceState,
                voiceWaveform = VoiceNoteRecorderManager.amplitudeHistory,
                segments = segments,
                isSleepRunning = sleepState == SleepSessionState.RUNNING,
                isSessionBusy = isSessionBusy,
                compact = compact,
                onBarTap = {
                    AppHaptics.performClick(view, haptic)
                    when (activeMode) {
                        TrackerBarMode.VOICE -> triggerVoiceToggle()
                        TrackerBarMode.SLEEP -> triggerSleepToggle()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth(widthFraction.coerceIn(0.60f, 1.0f))
                    .testTag("sleep_health_capsule_bar")
            )
        }
    }

    if (showSilentPolicyDialog) {
        AlertDialog(
            onDismissRequest = {
                SilentModeManager.markPermissionPrompted(context)
                showSilentPolicyDialog = false
            },
            title = {
                Text(text = "Otomatik Sessiz Mod İzni")
            },
            text = {
                Text(
                    text = "Kayıt veya uyku takibi başladığında telefonun otomatik sessize alınıp bitince eski moduna dönmesi için Rahatsız Etmeyin erişimi gereklidir. İzin vermezseniz kayıt yine devam eder."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        SilentModeManager.markPermissionPrompted(context)
                        showSilentPolicyDialog = false
                        SilentModeManager.openPolicySettings(context)
                    }
                ) {
                    Text("İzin Ver")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        SilentModeManager.markPermissionPrompted(context)
                        showSilentPolicyDialog = false
                    }
                ) {
                    Text("Şimdi Değil")
                }
            }
        )
    }
}

@Composable
private fun SleepCapsuleTimelineBar(
    barColor: Color,
    baseSolidColor: Color,
    barAlpha: Float,
    cornerRadiusDp: Float,
    heightDp: Float,
    showLabel: Boolean,
    inkColor: Color,
    activeMode: TrackerBarMode,
    voiceState: VoiceRecorderState,
    voiceWaveform: List<Float>,
    segments: List<SleepSessionSegment>,
    isSleepRunning: Boolean,
    isSessionBusy: Boolean,
    compact: Boolean,
    onBarTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val barHeight = if (compact) {
        (heightDp * 0.80f).coerceIn(24f, 58f).dp
    } else {
        heightDp.coerceIn(28f, 72f).dp
    }
    val isSlim = barHeight < 40.dp
    val corner = if (compact) {
        (cornerRadiusDp * 0.82f).coerceIn(0f, 24f).dp
    } else {
        cornerRadiusDp.coerceIn(0f, 28f).dp
    }
    val firstStartLabel = segments.firstOrNull()?.startLabel
    val lastEndLabel = segments.lastOrNull()?.endLabel

    Surface(
        onClick = onBarTap,
        shape = RoundedCornerShape(corner),
        color = barColor,
        border = if (barAlpha < 0.85f) {
            BorderStroke(1.dp, baseSolidColor.copy(alpha = (barAlpha + 0.28f).coerceAtMost(0.90f)))
        } else null,
        modifier = modifier
            .height(barHeight)
            .minimumInteractiveComponentSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = if (isSlim) 12.dp else 14.dp,
                    vertical = if (isSlim) 3.dp else 6.dp
                )
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val midY = size.height / 2f
                val tickCount = 48
                val step = if (tickCount > 1) size.width / (tickCount - 1) else size.width

                if (voiceState != VoiceRecorderState.IDLE) {
                    // Xiaomi stili ortada dikey kayıt çizgisi ve merkezden sola akan ses dalgası
                    val halfCount = tickCount / 2
                    val midX = size.width / 2f
                    val maxHalf = (size.height * 0.42f).coerceAtLeast(3.dp.toPx())
                    val minHalf = 1.6.dp.toPx()
                    val activeStroke = if (isSlim) 1.7.dp.toPx() else 2.0.dp.toPx()
                    val waitHalf = (size.height * 0.11f).coerceIn(1.6.dp.toPx(), 3.2.dp.toPx())

                    for (i in 0 until halfCount) {
                        val offsetFromCenter = (halfCount - 1) - i
                        val sampleIdx = voiceWaveform.size - 1 - offsetFromCenter
                        val x = i * step
                        if (sampleIdx >= 0) {
                            val amp = voiceWaveform[sampleIdx]
                            val halfBar = (amp * maxHalf).coerceAtLeast(minHalf)
                            drawLine(
                                color = inkColor.copy(alpha = if (voiceState == VoiceRecorderState.RECORDING) 0.94f else 0.50f),
                                start = Offset(x, midY - halfBar),
                                end = Offset(x, midY + halfBar),
                                strokeWidth = activeStroke,
                                cap = StrokeCap.Round
                            )
                        } else {
                            drawLine(
                                color = inkColor.copy(alpha = 0.16f),
                                start = Offset(x, midY - minHalf),
                                end = Offset(x, midY + minHalf),
                                strokeWidth = 1.1.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    for (i in halfCount until tickCount) {
                        val x = i * step
                        drawLine(
                            color = inkColor.copy(alpha = 0.28f),
                            start = Offset(x, midY - waitHalf),
                            end = Offset(x, midY + waitHalf),
                            strokeWidth = 1.2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    val capRadius = 2.1.dp.toPx()
                    val headColor = inkColor.copy(alpha = 0.72f)
                    drawLine(
                        color = headColor,
                        start = Offset(midX, capRadius),
                        end = Offset(midX, (size.height - capRadius).coerceAtLeast(capRadius)),
                        strokeWidth = 1.3.dp.toPx()
                    )
                    drawCircle(
                        color = headColor,
                        radius = capRadius,
                        center = Offset(midX, capRadius)
                    )
                    drawCircle(
                        color = headColor,
                        radius = capRadius,
                        center = Offset(midX, (size.height - capRadius).coerceAtLeast(capRadius))
                    )
                } else {
                    val tickHeight = (size.height * 0.24f).coerceIn(4.dp.toPx(), 10.dp.toPx())
                    for (i in 0 until tickCount) {
                        val x = i * step
                        drawLine(
                            color = inkColor.copy(alpha = 0.42f),
                            start = Offset(x, midY - tickHeight / 2f),
                            end = Offset(x, midY + tickHeight / 2f),
                            strokeWidth = 1.2.dp.toPx()
                        )
                    }

                    segments.forEach { seg ->
                        val startX = (seg.startFraction.coerceIn(0f, 1f)) * size.width
                        val rawEndX = (seg.endFraction.coerceIn(0f, 1f)) * size.width
                        val endX = maxOf(rawEndX, startX + 8.dp.toPx()).coerceAtMost(size.width)
                        drawLine(
                            color = inkColor,
                            start = Offset(startX, midY),
                            end = Offset(endX, midY),
                            strokeWidth = 3.2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            if (showLabel) {
                when {
                    voiceState != VoiceRecorderState.IDLE -> {
                        Text(
                            text = if (voiceState == VoiceRecorderState.RECORDING) "SES KAYDI · DURAKLAT" else "DURAKLATILDI · DEVAM ET",
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (isSlim) 7.5.sp else 8.5.sp,
                                letterSpacing = 0.5.sp,
                                color = inkColor.copy(alpha = 0.90f)
                            ),
                            modifier = Modifier.align(Alignment.BottomStart)
                        )
                    }
                    activeMode == TrackerBarMode.SLEEP && segments.isNotEmpty() -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopStart),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = firstStartLabel.orEmpty(),
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (isSlim) 8.sp else 9.5.sp,
                                    color = inkColor.copy(alpha = 0.88f)
                                )
                            )
                            if (!lastEndLabel.isNullOrBlank()) {
                                Text(
                                    text = lastEndLabel,
                                    style = TextStyle(
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = if (isSlim) 8.sp else 9.5.sp,
                                        color = inkColor.copy(alpha = 0.88f)
                                    )
                                )
                            }
                        }
                        Text(
                            text = if (isSleepRunning) "UYKU TAKİBİ AKTİF" else "UYKU DURAKLATILDI",
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (isSlim) 7.5.sp else 8.5.sp,
                                letterSpacing = 0.6.sp,
                                color = inkColor.copy(alpha = 0.85f)
                            ),
                            modifier = Modifier.align(Alignment.BottomStart)
                        )
                    }
                    !isSessionBusy -> {
                        val idleHint = if (activeMode == TrackerBarMode.SLEEP) {
                            "UYKU TAKİBİ · BAŞLAT"
                        } else {
                            "SESLİ NOT · KAYDA DOKUN"
                        }
                        Text(
                            text = idleHint,
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (isSlim) 8.sp else 9.sp,
                                letterSpacing = 0.5.sp,
                                color = inkColor.copy(alpha = 0.78f)
                            ),
                            modifier = Modifier.align(Alignment.BottomStart)
                        )
                    }
                }
            }
        }
    }
}
