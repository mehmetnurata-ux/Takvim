package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.notification.ZikirNotification
import com.example.notification.ZikirReminderManager
import com.example.ui.components.AppSwitch
import java.util.Locale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VarelaFontFamily
import com.example.util.AppHaptics

@Composable
fun HatimTrackerScreen(
    themeColor: Color,
    onOpenCard: (Int) -> Unit,
    onDismiss: () -> Unit = {},
    embeddedInMainNav: Boolean = false,
    listState: LazyListState = rememberLazyListState(),
    onScrollStateChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val doHaptic = { AppHaptics.performClick(view, haptic) }

    if (!embeddedInMainNav) {
        BackHandler {
            onDismiss()
        }
    }

    DailyVirdHatimManager.load(context)

    var resumeTick by remember { mutableIntStateOf(0) }
    val screenLifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(screenLifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                resumeTick++
            }
        }
        screenLifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            screenLifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val todayHizb = remember(resumeTick) { DailyVirdHatimManager.getTodayHizb() }
    val completedSet = DailyVirdHatimManager.completedHizbCards
    val completedCount = completedSet.size
    val totalStepCount = DailyVirdHatimManager.weeklyHizbs.size
    val totalHatims = DailyVirdHatimManager.totalHatimCount
    val lastHatimDate = DailyVirdHatimManager.lastHatimDateStr
    val readingSeconds = DailyVirdHatimManager.readingDurationSeconds
    val progressRevision = com.example.ui.components.readerProgressRevision
    val isAllCompleted = completedCount == totalStepCount
    val nextUnreadHizb = remember(completedSet) {
        DailyVirdHatimManager.weeklyHizbs.firstOrNull { !completedSet.contains(it.cardNumber) }
    }
    val hasAnySectionProgress = remember(progressRevision, completedSet, readingSeconds) {
        completedCount > 0 || readingSeconds > 0L || DailyVirdHatimManager.weeklyHizbs.any { hizb ->
            com.example.ui.components.loadReaderProgressSnapshot(context, hizb.cardNumber.toString()).hasVisited
        }
    }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var showResetCountConfirmDialog by remember { mutableStateOf(false) }
    var showCompleteConfirmDialog by remember { mutableStateOf(false) }
    var sectionPendingReset by remember { mutableStateOf<DailyHizbInfo?>(null) }

    val isScrolledAwayFromTop by remember(listState) {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }

    LaunchedEffect(isScrolledAwayFromTop, embeddedInMainNav) {
        if (embeddedInMainNav) {
            onScrollStateChange(isScrolledAwayFromTop)
        } else {
            val window = (context as? Activity)?.window ?: return@LaunchedEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !isScrolledAwayFromTop
        }
    }

    if (!embeddedInMainNav) {
        DisposableEffect(Unit) {
            onDispose {
                val window = (context as? Activity)?.window
                if (window != null) {
                    WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
                }
            }
        }
    }

    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val topBarHeight = 56.dp
    val topBarEstimatedHeight = statusBarHeight + topBarHeight

    val topBarBgColor = if (isScrolledAwayFromTop) Color.Transparent else PureWhite
    val shadowAlpha = if (isScrolledAwayFromTop) 1f else 0f
    val topBarContentColor = if (isScrolledAwayFromTop) Color.White else Color(0xFF0F172A)

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (embeddedInMainNav) {
                    Modifier.filterBackground()
                } else {
                    Modifier.background(PureWhite)
                }
            )
            .testTag("hatim_tracker_screen")
    ) {
        // Scrollable full-page content flowing underneath the overlay top bar (ReaderScreen architecture)
        val bottomNavInset = com.example.ui.components.LocalBottomNavOverlayHeight.current
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .testTag("hatim_tracker_list"),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = topBarEstimatedHeight + 12.dp,
                    bottom = if (embeddedInMainNav) 24.dp + bottomNavInset else navBarBottomPadding + 32.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Book-style centered header section
                item(key = "hatim_page_header") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 0.dp, bottom = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Haftalık Hatim Takibi",
                            style = TextStyle(
                                fontFamily = VarelaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = themeColor
                            ),
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "Başlangıçtan Hatim Duası'na (13. bölüm) kadar Delâilü'l-Hayrât hatim sıranızı takip edin.",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 14.sp,
                                color = Color(0xFF64748B)
                            ),
                            textAlign = TextAlign.Center
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(themeColor.copy(alpha = 0.10f))
                                    .border(1.dp, themeColor.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp)
                                    .testTag("hatim_total_count_badge"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = themeColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = totalHatimLabel(totalHatims),
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        color = themeColor
                                    ),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            if (totalHatims > 0) {
                                val resetRed = Color(0xFFDC2626)
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = ripple(bounded = false, radius = 22.dp, color = resetRed),
                                            onClick = {
                                                doHaptic()
                                                showResetCountConfirmDialog = true
                                            }
                                        )
                                        .testTag("hatim_reset_count_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(resetRed.copy(alpha = 0.10f))
                                            .border(1.dp, resetRed.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.RestartAlt,
                                            contentDescription = "Hatim Sayısını Sıfırla",
                                            tint = resetRed,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Today's Hizb highlight card
                item(key = "hatim_today_card") {
                    val isTodayDone = completedSet.contains(todayHizb.cardNumber)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = themeColor.copy(alpha = 0.08f),
                        border = BorderStroke(1.2.dp, themeColor.copy(alpha = 0.30f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(themeColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Today,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Bugünün Hizbi",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = themeColor
                                    )
                                )
                                Text(
                                    text = "${todayHizb.cardNumber}. ${todayHizb.dayName}",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color(0xFF0F172A)
                                    )
                                )
                                Text(
                                    text = if (isTodayDone) "Bugünkü vird tamamlandı" else "Okumak için dokunun",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontSize = 12.sp,
                                        color = Color(0xFF64748B)
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(themeColor)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = ripple(color = Color.White),
                                        onClick = {
                                            doHaptic()
                                            onOpenCard(todayHizb.cardNumber)
                                        }
                                    )
                                    .padding(horizontal = 16.dp, vertical = 11.dp)
                                    .testTag("hatim_open_today_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isTodayDone) "Tekrar Oku" else "Oku",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color.White
                                    )
                                )
                            }
                        }
                    }
                }

                // Weekly Progress Card
                item(key = "hatim_progress_card") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Hatim İlerlemesi: $completedCount / $totalStepCount",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = Color(0xFF0F172A)
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(themeColor.copy(alpha = 0.12f))
                                        .border(1.dp, themeColor.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                        .testTag("hatim_reading_duration_badge"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = "Okumada Geçen Süre",
                                        tint = themeColor,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = DailyVirdHatimManager.formatReadingDuration(readingSeconds),
                                        style = TextStyle(
                                            fontFamily = FontFamily.Default,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = themeColor
                                        ),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                            LinearProgressIndicator(
                                progress = { completedCount / totalStepCount.toFloat() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp)),
                                color = themeColor,
                                trackColor = themeColor.copy(alpha = 0.14f)
                            )
                            if (totalHatims > 0 && !lastHatimDate.isNullOrBlank()) {
                                Text(
                                    text = "Son tamamlanan hatim: $lastHatimDate",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontSize = 12.sp,
                                        color = Color(0xFF64748B)
                                    ),
                                    modifier = Modifier.testTag("hatim_last_completed_date")
                                )
                            }
                            if (isAllCompleted) {
                                Text(
                                    text = "Tebrikler! Tüm bölümler (1–13) tamamlandı. Hatmi kaydedip yeni tura başlayabilirsiniz.",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontSize = 12.5.sp,
                                        color = themeColor,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            } else if (nextUnreadHizb != null && nextUnreadHizb.cardNumber != todayHizb.cardNumber) {
                                val nextTitle = ZikirDataStore.getTitle(nextUnreadHizb.cardNumber)
                                    ?.takeIf { it.isNotBlank() } ?: nextUnreadHizb.dayName
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 2.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White)
                                        .border(1.dp, themeColor.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Sıradaki: ${nextUnreadHizb.cardNumber}. $nextTitle",
                                        style = TextStyle(
                                            fontFamily = FontFamily.Default,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF334155)
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(themeColor.copy(alpha = 0.12f))
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = ripple(color = themeColor),
                                                onClick = {
                                                    doHaptic()
                                                    onOpenCard(nextUnreadHizb.cardNumber)
                                                }
                                            )
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                            .testTag("hatim_continue_next_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Devam Et",
                                            style = TextStyle(
                                                fontFamily = FontFamily.Default,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = themeColor
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // One-tap Daily Hizib Reminder Card
                item(key = "hatim_daily_reminder_card") {
                    var dailyReminder by remember {
                        mutableStateOf(ZikirReminderManager.getDailyHatimReminder(context))
                    }
                    var globalNotificationsEnabled by remember {
                        mutableStateOf(ZikirReminderManager.isGlobalNotificationsEnabled(context))
                    }
                    var globalSoundMode by remember {
                        mutableStateOf(ZikirReminderManager.getGlobalSoundMode(context))
                    }
                    var hasExactAlarmPermission by remember {
                        mutableStateOf(ZikirReminderManager.canScheduleExactAlarms(context))
                    }
                    val cardLifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
                    DisposableEffect(cardLifecycleOwner) {
                        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                                val updatedPermission = ZikirReminderManager.canScheduleExactAlarms(context)
                                if (updatedPermission != hasExactAlarmPermission) {
                                    hasExactAlarmPermission = updatedPermission
                                    if (updatedPermission) {
                                        ZikirReminderManager.rescheduleAll(context)
                                    }
                                }
                                globalNotificationsEnabled = ZikirReminderManager.isGlobalNotificationsEnabled(context)
                                globalSoundMode = ZikirReminderManager.getGlobalSoundMode(context)
                                dailyReminder = ZikirReminderManager.getDailyHatimReminder(context)
                            }
                        }
                        cardLifecycleOwner.lifecycle.addObserver(observer)
                        onDispose {
                            cardLifecycleOwner.lifecycle.removeObserver(observer)
                        }
                    }

                    fun saveAndEnableReminder(targetHour: Int = dailyReminder.hour, targetMinute: Int = dailyReminder.minute) {
                        val updated = dailyReminder.copy(
                            title = "Günlük Hizib Vakti",
                            hour = targetHour,
                            minute = targetMinute,
                            isEnabled = true,
                            soundMode = ZikirReminderManager.getGlobalSoundMode(context),
                            scheduleType = ZikirReminderManager.SCHEDULE_DAILY
                        )
                        ZikirReminderManager.saveNotification(context, updated)
                        dailyReminder = updated
                        globalSoundMode = ZikirReminderManager.getGlobalSoundMode(context)
                    }

                    val reminderPermissionLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.RequestPermission()
                    ) { isGranted ->
                        if (isGranted) {
                            saveAndEnableReminder()
                            Toast.makeText(
                                context,
                                String.format(
                                    Locale.getDefault(),
                                    "Günlük hizib hatırlatıcısı %02d:%02d için kuruldu",
                                    dailyReminder.hour,
                                    dailyReminder.minute
                                ),
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            Toast.makeText(
                                context,
                                "Bildirim izni verilmediği için hatırlatıcı açılamadı.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    fun toggleDailyReminder(enable: Boolean) {
                        if (enable) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                reminderPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                return
                            }
                            saveAndEnableReminder()
                            Toast.makeText(
                                context,
                                String.format(
                                    Locale.getDefault(),
                                    "Günlük hizib hatırlatıcısı %02d:%02d için kuruldu",
                                    dailyReminder.hour,
                                    dailyReminder.minute
                                ),
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            val updated = dailyReminder.copy(isEnabled = false)
                            ZikirReminderManager.saveNotification(context, updated)
                            dailyReminder = updated
                        }
                    }

                    var showDigitalTimePicker by remember { mutableStateOf(false) }

                    val formattedTime = String.format(Locale.getDefault(), "%02d:%02d", dailyReminder.hour, dailyReminder.minute)

                    if (showDigitalTimePicker) {
                        com.example.ui.components.DigitalTimePickerDialog(
                            initialHour = dailyReminder.hour,
                            initialMinute = dailyReminder.minute,
                            themeColor = themeColor,
                            onDismiss = { showDigitalTimePicker = false },
                            onConfirm = { selectedHour, selectedMinute ->
                                showDigitalTimePicker = false
                                if (dailyReminder.isEnabled) {
                                    saveAndEnableReminder(selectedHour, selectedMinute)
                                    Toast.makeText(
                                        context,
                                        String.format(
                                            Locale.getDefault(),
                                            "Günlük hizib hatırlatıcısı %02d:%02d için güncellendi",
                                            selectedHour,
                                            selectedMinute
                                        ),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    dailyReminder = dailyReminder.copy(
                                        hour = selectedHour,
                                        minute = selectedMinute
                                    )
                                }
                            }
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (dailyReminder.isEnabled) themeColor.copy(alpha = 0.06f) else Color(0xFFF8FAFC),
                        border = BorderStroke(
                            1.dp,
                            if (dailyReminder.isEnabled) themeColor.copy(alpha = 0.35f) else Color(0xFFE2E8F0)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hatim_daily_reminder_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (dailyReminder.isEnabled) themeColor else themeColor.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (dailyReminder.isEnabled) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                                        contentDescription = "Günlük Hizib Hatırlatıcısı",
                                        tint = if (dailyReminder.isEnabled) Color.White else themeColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Günlük Hizib Hatırlatıcısı",
                                        style = TextStyle(
                                            fontFamily = FontFamily.Default,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = Color(0xFF0F172A)
                                        )
                                    )
                                    Text(
                                        text = when {
                                            !dailyReminder.isEnabled -> "Her gün belirlediğiniz saatte hatırlatma alın"
                                            !globalNotificationsEnabled -> "Her gün $formattedTime • Tüm bildirimler Ayarlar'dan kapalı"
                                            else -> "Her gün $formattedTime • ${com.example.ui.components.formatSoundModeLabel(globalSoundMode)}"
                                        },
                                        style = TextStyle(
                                            fontFamily = FontFamily.Default,
                                            fontSize = 12.sp,
                                            color = if (dailyReminder.isEnabled && globalNotificationsEnabled) themeColor else Color(0xFF64748B)
                                        )
                                    )
                                }
                                if (dailyReminder.isEnabled) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    AppSwitch(
                                        checked = true,
                                        onCheckedChange = { checked ->
                                            doHaptic()
                                            toggleDailyReminder(checked)
                                        },
                                        activeColor = themeColor,
                                        modifier = Modifier.testTag("hatim_daily_reminder_toggle_btn")
                                    )
                                }
                            }

                            if (dailyReminder.isEnabled) {
                                if (!globalNotificationsEnabled) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0xFFFFFBEB))
                                            .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(12.dp))
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Tüm bildirimler Ayarlar > Bildirimler bölümünden kapalı.",
                                            style = TextStyle(
                                                fontFamily = FontFamily.Default,
                                                fontSize = 12.sp,
                                                color = Color(0xFF92400E)
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFFD97706))
                                                .clickable(
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = ripple(color = Color.White),
                                                    onClick = {
                                                        doHaptic()
                                                        ZikirReminderManager.setGlobalNotificationsEnabled(context, true)
                                                        globalNotificationsEnabled = true
                                                    }
                                                )
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                                .testTag("hatim_enable_global_notifications_btn"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Aç",
                                                style = TextStyle(
                                                    fontFamily = FontFamily.Default,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White)
                                            .border(1.dp, themeColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = ripple(color = themeColor),
                                                onClick = {
                                                    doHaptic()
                                                    showDigitalTimePicker = true
                                                }
                                            )
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                            .testTag("hatim_daily_reminder_time_btn"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Schedule,
                                                contentDescription = "Hatırlatma Saati",
                                                tint = themeColor,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Hatırlatma Saati",
                                                style = TextStyle(
                                                    fontFamily = FontFamily.Default,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = Color(0xFF334155)
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = formattedTime,
                                            style = TextStyle(
                                                fontFamily = FontFamily.Default,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = themeColor
                                            )
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White)
                                            .border(1.dp, themeColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = ripple(color = themeColor),
                                                onClick = {
                                                    doHaptic()
                                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                                    ) {
                                                        reminderPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                    } else {
                                                        ZikirReminderManager.sendTestNotification(
                                                            context = context,
                                                            soundMode = globalSoundMode,
                                                            title = "Günlük Hizib Vakti",
                                                            message = "Bugünün Delâilü'l-Hayrât hizbini okumak için dokunun."
                                                        )
                                                    }
                                                }
                                            )
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                            .testTag("hatim_daily_reminder_test_btn"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Test",
                                            style = TextStyle(
                                                fontFamily = FontFamily.Default,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = themeColor
                                            )
                                        )
                                    }
                                }

                                com.example.ui.components.NotificationSoundModeSelector(
                                    soundMode = globalSoundMode,
                                    themeColor = themeColor,
                                    onSoundModeChange = { nextMode ->
                                        ZikirReminderManager.setGlobalSoundMode(context, nextMode)
                                        globalSoundMode = ZikirReminderManager.getGlobalSoundMode(context)
                                        dailyReminder = ZikirReminderManager.getDailyHatimReminder(context)
                                    },
                                    soundTag = "hatim_reminder_sound_sound",
                                    vibrateTag = "hatim_reminder_sound_vibrate",
                                    silentTag = "hatim_reminder_sound_silent"
                                )

                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !hasExactAlarmPermission) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0xFFFFFBEB))
                                            .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(12.dp))
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Tam dakikasında bildirim için alarm izni gereklidir.",
                                            style = TextStyle(
                                                fontFamily = FontFamily.Default,
                                                fontSize = 12.sp,
                                                color = Color(0xFF92400E)
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFFD97706))
                                                .clickable(
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = ripple(color = Color.White),
                                                    onClick = {
                                                        doHaptic()
                                                        ZikirReminderManager.openExactAlarmSettings(context)
                                                    }
                                                )
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                                .testTag("hatim_exact_alarm_permission_btn"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "İzin Ver",
                                                style = TextStyle(
                                                    fontFamily = FontFamily.Default,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            )
                                        }
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(themeColor)
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = ripple(color = Color.White),
                                                onClick = {
                                                    doHaptic()
                                                    toggleDailyReminder(true)
                                                }
                                            )
                                            .padding(horizontal = 14.dp, vertical = 11.dp)
                                            .testTag("hatim_daily_reminder_toggle_btn"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Günlük Hizib Hatırlatıcısı Kur ($formattedTime)",
                                            style = TextStyle(
                                                fontFamily = FontFamily.Default,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.5.sp,
                                                color = Color.White
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White)
                                            .border(1.dp, themeColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = ripple(color = themeColor),
                                                onClick = {
                                                    doHaptic()
                                                    showDigitalTimePicker = true
                                                }
                                            )
                                            .padding(horizontal = 12.dp, vertical = 11.dp)
                                            .testTag("hatim_daily_reminder_time_btn"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Schedule,
                                            contentDescription = "Saat Seç",
                                            tint = themeColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Subheading for daily checklist (15.sp Bold Rule)
                item(key = "hatim_days_heading") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Hatim Bölümleri",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color(0xFF0F172A)
                            )
                        )
                        Text(
                            text = "Daireye dokunarak işaretleyin",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 12.sp,
                                color = Color(0xFF64748B)
                            )
                        )
                    }
                }

                // 13 Hatim Sections Checklist (completion only via section-end button; card painted by section reading progress)
                items(
                    items = DailyVirdHatimManager.weeklyHizbs,
                    key = { it.cardNumber }
                ) { hizb ->
                    val isDone = completedSet.contains(hizb.cardNumber)
                    val isToday = hizb.cardNumber == todayHizb.cardNumber
                    val title = ZikirDataStore.getTitle(hizb.cardNumber)?.takeIf { it.isNotBlank() } ?: hizb.dayName
                    val progressSnapshot = remember(hizb.cardNumber, progressRevision) {
                        com.example.ui.components.loadReaderProgressSnapshot(context, hizb.cardNumber.toString())
                    }
                    val sectionProgress = remember(progressSnapshot) {
                        if (!progressSnapshot.hasVisited) {
                            0f
                        } else {
                            ((progressSnapshot.currentPage + 1).toFloat() /
                                progressSnapshot.totalPages.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                        }
                    }
                    val sectionPercent = (sectionProgress * 100f).toInt().coerceIn(0, 100)
                    val sectionStatusText = when {
                        progressSnapshot.hasVisited && isDone ->
                            "Tamamlandı • %$sectionPercent (${progressSnapshot.currentPage + 1}/${progressSnapshot.totalPages})"
                        progressSnapshot.hasVisited ->
                            "Okunuyor • %$sectionPercent (${progressSnapshot.currentPage + 1}/${progressSnapshot.totalPages})"
                        isDone -> "Tamamlandı"
                        else -> "Henüz okunmadı"
                    }

                    @OptIn(ExperimentalFoundationApi::class)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFF8FAFC))
                            .drawBehind {
                                val trackHeightPx = 3.dp.toPx()
                                drawRect(
                                    color = themeColor.copy(alpha = 0.08f),
                                    topLeft = Offset(0f, size.height - trackHeightPx),
                                    size = Size(size.width, trackHeightPx)
                                )
                                if (sectionProgress > 0f) {
                                    val fillWidth = (size.width * sectionProgress).coerceIn(0f, size.width)
                                    drawRect(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(
                                                themeColor.copy(alpha = if (isDone) 0.22f else 0.17f),
                                                themeColor.copy(alpha = if (isDone) 0.14f else 0.10f)
                                            ),
                                            startX = 0f,
                                            endX = fillWidth.coerceAtLeast(1f)
                                        ),
                                        size = Size(width = fillWidth, height = size.height)
                                    )
                                    drawRect(
                                        color = themeColor.copy(alpha = 0.75f),
                                        topLeft = Offset(0f, size.height - trackHeightPx),
                                        size = Size(fillWidth, trackHeightPx)
                                    )
                                    if (sectionProgress < 0.995f && fillWidth > 2f) {
                                        drawLine(
                                            color = themeColor.copy(alpha = 0.38f),
                                            start = Offset(fillWidth, 0f),
                                            end = Offset(fillWidth, size.height),
                                            strokeWidth = 2.dp.toPx()
                                        )
                                    }
                                }
                            }
                            .border(
                                width = if (isToday) 1.5.dp else 1.dp,
                                color = when {
                                    isToday -> themeColor
                                    isDone -> themeColor.copy(alpha = 0.45f)
                                    sectionProgress > 0f -> themeColor.copy(alpha = 0.28f)
                                    else -> Color(0xFFE2E8F0)
                                },
                                shape = RoundedCornerShape(14.dp)
                            )
                            .combinedClickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = themeColor),
                                onClick = {
                                    doHaptic()
                                    onOpenCard(hizb.cardNumber)
                                },
                                onLongClick = if (isDone || progressSnapshot.hasVisited) {
                                    {
                                        doHaptic()
                                        sectionPendingReset = hizb
                                    }
                                } else {
                                    null
                                }
                            )
                            .padding(start = 4.dp, end = 14.dp, top = 6.dp, bottom = 6.dp)
                            .testTag("hatim_section_card_${hizb.cardNumber}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(bounded = false, radius = 24.dp, color = themeColor),
                                    onClick = {
                                        doHaptic()
                                        DailyVirdHatimManager.toggleHizbCompleted(context, hizb.cardNumber)
                                    }
                                )
                                .testTag("hatim_section_toggle_${hizb.cardNumber}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(if (isDone) themeColor else Color.White)
                                    .border(
                                        width = 1.8.dp,
                                        color = if (isDone) themeColor else Color(0xFFCBD5E1),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isDone) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Okundu işaretini kaldır",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${hizb.cardNumber}. $title",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = Color(0xFF0F172A)
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (isToday) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(themeColor.copy(alpha = 0.14f))
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Bugün",
                                            style = TextStyle(
                                                fontFamily = FontFamily.Default,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = themeColor
                                            )
                                        )
                                    }
                                }
                            }
                            Text(
                                text = sectionStatusText,
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontSize = 12.sp,
                                    color = if (isDone || progressSnapshot.hasVisited) themeColor else Color(0xFF64748B)
                                )
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        if (isDone || progressSnapshot.hasVisited) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFFEF2F2))
                                    .border(1.dp, Color(0xFFFECACA), RoundedCornerShape(10.dp))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = ripple(color = Color(0xFFDC2626)),
                                        onClick = {
                                            doHaptic()
                                            sectionPendingReset = hizb
                                        }
                                    )
                                    .testTag("hatim_section_reset_${hizb.cardNumber}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RestartAlt,
                                    contentDescription = "Bölümü Sıfırla",
                                    tint = Color(0xFFDC2626),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .border(1.dp, themeColor.copy(alpha = 0.40f), RoundedCornerShape(10.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = themeColor),
                                    onClick = {
                                        doHaptic()
                                        onOpenCard(hizb.cardNumber)
                                    }
                                )
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .testTag("hatim_open_${hizb.cardNumber}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Aç",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = themeColor
                                )
                            )
                        }
                    }
                }

                // Bottom actions
                if (isAllCompleted || hasAnySectionProgress) {
                    item(key = "hatim_bottom_actions") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HorizontalDivider(thickness = 0.5.dp, color = Color.Black.copy(alpha = 0.08f))

                            if (isAllCompleted) {
                                Button(
                                    onClick = {
                                        doHaptic()
                                        showCompleteConfirmDialog = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("hatim_complete_and_open_duasi")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Hatmi Tamamla ve Yeni Hatme Başla",
                                        style = TextStyle(
                                            fontFamily = FontFamily.Default,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = Color.White
                                        )
                                    )
                                }
                            }

                            if (hasAnySectionProgress) {
                                val resetRed = Color(0xFFDC2626)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(color = resetRed, shape = RoundedCornerShape(14.dp))
                                        .border(
                                            border = BorderStroke(1.dp, resetRed),
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = ripple(color = Color.White),
                                            onClick = {
                                                doHaptic()
                                                showResetConfirmDialog = true
                                            }
                                        )
                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                        .testTag("hatim_reset_week_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.RestartAlt,
                                            contentDescription = "Sıfırla",
                                            tint = Color.White
                                        )
                                        Text(
                                            text = "Hatim İlerlemesini Sıfırla",
                                            style = TextStyle(
                                                fontFamily = FontFamily.Default,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = Color.White
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (!embeddedInMainNav) {
            // ReaderScreen-matching Overlay Top Bar (only when shown standalone)
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(topBarEstimatedHeight)
                    .background(topBarBgColor)
                    .zIndex(50f)
            ) {
            if (shadowAlpha > 0.001f) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer { alpha = shadowAlpha }
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.55f),
                                    Color.Black.copy(alpha = 0.38f),
                                    Color.Black.copy(alpha = 0.20f),
                                    Color.Black.copy(alpha = 0.06f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(topBarHeight)
            ) {
                val isCompactWidth = maxWidth < 380.dp
                val horizontalPadding = if (!isCompactWidth) 16.dp else 12.dp

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = horizontalPadding),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "HAFTALIK HATİM TAKİBİ",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = topBarContentColor
                        ),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hatim_top_bar_title")
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    doHaptic()
                                    onDismiss()
                                }
                            )
                            .testTag("hatim_screen_close"),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(Color(0xFFDC2626)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Kapat",
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }
        }

        if (showCompleteConfirmDialog) {
            com.example.ui.components.AppConfirmationDialog(
                title = "Hatmi Tamamla",
                message = "Elhamdülillâh! Tüm 13 bölümü tamamladınız. Hatim sayacınız artırılıp yeni hatim turu başlatılsın mı?",
                confirmText = "TAMAMLA",
                dismissText = "İPTAL",
                isDestructive = false,
                themeColor = themeColor,
                onConfirm = {
                    showCompleteConfirmDialog = false
                    DailyVirdHatimManager.completeWeeklyHatimAndReset(context)
                    Toast.makeText(
                        context,
                        "Elhamdülillâh! ${DailyVirdHatimManager.totalHatimCount}. hatim kaydedildi, yeni tura başlandı.",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onDismiss = {
                    showCompleteConfirmDialog = false
                }
            )
        }

        sectionPendingReset?.let { targetSection ->
            val targetTitle = ZikirDataStore.getTitle(targetSection.cardNumber)
                ?.takeIf { it.isNotBlank() } ?: targetSection.dayName
            com.example.ui.components.AppConfirmationDialog(
                title = "Bölüm İlerlemesini Sıfırla",
                message = "${targetSection.cardNumber}. $targetTitle bölümünün okundu işareti ve sayfa ilerlemesi sıfırlansın mı?",
                confirmText = "SIFIRLA",
                dismissText = "İPTAL",
                isDestructive = true,
                themeColor = themeColor,
                onConfirm = {
                    sectionPendingReset = null
                    DailyVirdHatimManager.resetSingleHizb(context, targetSection.cardNumber)
                    Toast.makeText(
                        context,
                        "${targetSection.cardNumber}. $targetTitle sıfırlandı.",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onDismiss = {
                    sectionPendingReset = null
                }
            )
        }

        if (showResetConfirmDialog) {
            com.example.ui.components.AppConfirmationDialog(
                title = "Hatim İlerlemesini Sıfırla",
                message = "Tamamlanan tüm hizb işaretleri, bölüm okuma sayfaları ve okumada geçen süre sıfırlanacak. Emin misiniz?",
                confirmText = "SIFIRLA",
                dismissText = "İPTAL",
                isDestructive = true,
                themeColor = themeColor,
                onConfirm = {
                    showResetConfirmDialog = false
                    DailyVirdHatimManager.resetCurrentWeek(context)
                    Toast.makeText(
                        context,
                        "Hatim ilerlemesi ve bölüm okuma durumları sıfırlandı.",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onDismiss = {
                    showResetConfirmDialog = false
                }
            )
        }

        if (showResetCountConfirmDialog) {
            com.example.ui.components.AppConfirmationDialog(
                title = "Hatim Sayısını Sıfırla",
                message = "Tamamlanan hatim sayacınız ($totalHatims Hatim) ve son hatim tarihi sıfırlanacak. Mevcut bölüm ilerlemeniz etkilenmez. Emin misiniz?",
                confirmText = "SIFIRLA",
                dismissText = "İPTAL",
                isDestructive = true,
                themeColor = themeColor,
                onConfirm = {
                    showResetCountConfirmDialog = false
                    DailyVirdHatimManager.resetTotalHatimCount(context)
                    Toast.makeText(
                        context,
                        "Tamamlanan hatim sayısı sıfırlandı.",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onDismiss = {
                    showResetCountConfirmDialog = false
                }
            )
        }
    }
}

private fun totalHatimLabel(count: Int): String = "$count Hatim"
