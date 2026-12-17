package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.notification.ZikirNotification
import com.example.notification.ZikirReminderManager
import com.example.ui.theme.VarelaFontFamily
import com.example.util.AppHaptics
import java.util.Locale

fun formatSoundModeLabel(soundMode: String): String = when (soundMode) {
    "sound_vibrate" -> "Ses ve Titreşim"
    "sound" -> "Sesli"
    "vibrate" -> "Titreşim"
    else -> "Sessiz"
}

@Composable
fun NotificationSoundModeSelector(
    soundMode: String,
    themeColor: Color,
    onSoundModeChange: (String) -> Unit,
    soundTag: String,
    vibrateTag: String,
    silentTag: String,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current

    val isSoundSelected = soundMode == "sound" || soundMode == "sound_vibrate"
    val isVibrateSelected = soundMode == "vibrate" || soundMode == "sound_vibrate"
    val isSilentSelected = soundMode == "silent"

    fun resolveMode(sound: Boolean, vibrate: Boolean): String = when {
        sound && vibrate -> "sound_vibrate"
        sound -> "sound"
        vibrate -> "vibrate"
        else -> "silent"
    }

    val options = listOf(
        Triple("Ses", isSoundSelected && !isSilentSelected, soundTag),
        Triple("Titreşim", isVibrateSelected && !isSilentSelected, vibrateTag),
        Triple("Sessiz", isSilentSelected, silentTag)
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEachIndexed { index, (label, isSelected, tag) ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) themeColor else Color.White)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) themeColor else themeColor.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = if (isSelected) Color.White else themeColor),
                        onClick = {
                            AppHaptics.performClick(view, haptic)
                            val nextMode = when (index) {
                                0 -> resolveMode(!isSoundSelected, isVibrateSelected)
                                1 -> resolveMode(isSoundSelected, !isVibrateSelected)
                                else -> "silent"
                            }
                            onSoundModeChange(nextMode)
                        }
                    )
                    .padding(vertical = 8.dp)
                    .testTag(tag),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else Color(0xFF475569)
                    ),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
fun GlobalNotificationCard(
    primaryColor: Color
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current

    var globalEnabled by remember {
        mutableStateOf(ZikirReminderManager.isGlobalNotificationsEnabled(context))
    }
    var globalSoundMode by remember {
        mutableStateOf(ZikirReminderManager.getGlobalSoundMode(context))
    }
    var dailyHatim by remember {
        mutableStateOf(ZikirReminderManager.getDailyHatimReminder(context))
    }
    var pageReminders by remember {
        mutableStateOf(ZikirReminderManager.getPageReminders(context))
    }
    var hasExactAlarmPermission by remember {
        mutableStateOf(ZikirReminderManager.canScheduleExactAlarms(context))
    }

    fun refreshAllState() {
        globalEnabled = ZikirReminderManager.isGlobalNotificationsEnabled(context)
        globalSoundMode = ZikirReminderManager.getGlobalSoundMode(context)
        dailyHatim = ZikirReminderManager.getDailyHatimReminder(context)
        pageReminders = ZikirReminderManager.getPageReminders(context)
        hasExactAlarmPermission = ZikirReminderManager.canScheduleExactAlarms(context)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshAllState()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    var showHatimTimePicker by remember { mutableStateOf(false) }
    var editingPageReminder by remember { mutableStateOf<ZikirNotification?>(null) }
    var reminderPendingDelete by remember { mutableStateOf<ZikirNotification?>(null) }
    var showClearAllRemindersDialog by remember { mutableStateOf(false) }

    var pendingPermissionAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            pendingPermissionAction?.invoke()
        } else {
            Toast.makeText(
                context,
                "Bildirim izni verilmediği için hatırlatıcı açılamadı.",
                Toast.LENGTH_SHORT
            ).show()
        }
        pendingPermissionAction = null
    }

    fun runWithNotificationPermission(action: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            pendingPermissionAction = action
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            action()
        }
    }

    if (showHatimTimePicker) {
        DigitalTimePickerDialog(
            initialHour = dailyHatim.hour,
            initialMinute = dailyHatim.minute,
            themeColor = primaryColor,
            onDismiss = { showHatimTimePicker = false },
            onConfirm = { selectedHour, selectedMinute ->
                showHatimTimePicker = false
                val updated = dailyHatim.copy(
                    title = "Günlük Hizib Vakti",
                    hour = selectedHour,
                    minute = selectedMinute,
                    soundMode = ZikirReminderManager.getGlobalSoundMode(context),
                    scheduleType = ZikirReminderManager.SCHEDULE_DAILY
                )
                ZikirReminderManager.saveNotification(context, updated)
                refreshAllState()
                if (updated.isEnabled) {
                    Toast.makeText(
                        context,
                        String.format(
                            Locale.getDefault(),
                            "Günlük hizib hatırlatıcısı %02d:%02d olarak güncellendi",
                            selectedHour,
                            selectedMinute
                        ),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    editingPageReminder?.let { targetReminder ->
        PageReminderConfigDialog(
            title = targetReminder.title,
            existingNotification = targetReminder,
            themeColor = primaryColor,
            globalNotificationsEnabled = globalEnabled,
            onEnableGlobalNotifications = {
                runWithNotificationPermission {
                    ZikirReminderManager.setGlobalNotificationsEnabled(context, true)
                    refreshAllState()
                }
            },
            onSave = { scheduleType, hour, minute ->
                runWithNotificationPermission {
                    val updated = targetReminder.copy(
                        hour = hour,
                        minute = minute,
                        isEnabled = true,
                        soundMode = ZikirReminderManager.getGlobalSoundMode(context),
                        scheduleType = scheduleType
                    )
                    ZikirReminderManager.saveNotification(context, updated)
                    editingPageReminder = null
                    refreshAllState()
                }
            },
            onDisable = {
                ZikirReminderManager.deleteNotification(context, targetReminder.id)
                editingPageReminder = null
                refreshAllState()
            },
            onDismiss = { editingPageReminder = null }
        )
    }

    reminderPendingDelete?.let { targetReminder ->
        AppConfirmationDialog(
            title = "Hatırlatıcıyı Sil",
            message = "\"${targetReminder.title}\" bölümüne ait hatırlatıcı silinsin mi?",
            confirmText = "SİL",
            dismissText = "İPTAL",
            isDestructive = true,
            themeColor = primaryColor,
            onConfirm = {
                reminderPendingDelete = null
                ZikirReminderManager.deleteNotification(context, targetReminder.id)
                refreshAllState()
            },
            onDismiss = { reminderPendingDelete = null }
        )
    }

    if (showClearAllRemindersDialog) {
        AppConfirmationDialog(
            title = "Tüm Hatırlatıcıları Sil",
            message = "Kayıtlı tüm bölüm hatırlatıcıları (${pageReminders.size} adet) kalıcı olarak silinecek. Emin misiniz?",
            confirmText = "SİL",
            dismissText = "İPTAL",
            isDestructive = true,
            themeColor = primaryColor,
            onConfirm = {
                showClearAllRemindersDialog = false
                val keepHatim = ZikirReminderManager.getNotifications(context)
                    .filter { it.id == ZikirReminderManager.DAILY_HATIM_REMINDER_ID }
                ZikirReminderManager.setAllNotifications(context, keepHatim)
                refreshAllState()
            },
            onDismiss = { showClearAllRemindersDialog = false }
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Master Notification Control (Hatim-style Surface)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (globalEnabled) primaryColor.copy(alpha = 0.06f) else Color(0xFFF8FAFC),
            border = BorderStroke(
                1.dp,
                if (globalEnabled) primaryColor.copy(alpha = 0.35f) else Color(0xFFE2E8F0)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("notifications_master_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(
                        animationSpec = tween(
                            durationMillis = 220,
                            easing = FastOutSlowInEasing
                        )
                    )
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
                            .background(if (globalEnabled) primaryColor else primaryColor.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (globalEnabled) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                            contentDescription = null,
                            tint = if (globalEnabled) Color.White else primaryColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tüm Bildirimler",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                        )
                        Text(
                            text = if (globalEnabled) {
                                "Aktif • ${formatSoundModeLabel(globalSoundMode)}"
                            } else {
                                "Duraklatıldı • Hatırlatıcılar korunur"
                            },
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 12.sp,
                                color = if (globalEnabled) primaryColor else Color(0xFF64748B)
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    AppSwitch(
                        checked = globalEnabled,
                        onCheckedChange = { checked ->
                            AppHaptics.performClick(view, haptic)
                            if (checked) {
                                runWithNotificationPermission {
                                    ZikirReminderManager.setGlobalNotificationsEnabled(context, true)
                                    refreshAllState()
                                }
                            } else {
                                ZikirReminderManager.setGlobalNotificationsEnabled(context, false)
                                refreshAllState()
                            }
                        },
                        activeColor = primaryColor,
                        modifier = Modifier.testTag("notifications_master_switch")
                    )
                }

                if (!globalEnabled) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("notifications_paused_banner"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Tüm bildirimler duraklatıldı. Tekrar açtığınızda kurulu hatırlatıcılar kaldığı yerden devam eder.",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 12.sp,
                                color = Color(0xFF475569)
                            )
                        )
                    }
                } else {
                    NotificationSoundModeSelector(
                        soundMode = globalSoundMode,
                        themeColor = primaryColor,
                        onSoundModeChange = { nextMode ->
                            ZikirReminderManager.setGlobalSoundMode(context, nextMode)
                            refreshAllState()
                        },
                        soundTag = "notifications_sound_btn",
                        vibrateTag = "notifications_vibrate_btn",
                        silentTag = "notifications_silent_btn"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .border(1.dp, primaryColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = primaryColor),
                                onClick = {
                                    AppHaptics.performClick(view, haptic)
                                    runWithNotificationPermission {
                                        ZikirReminderManager.sendTestNotification(
                                            context = context,
                                            soundMode = globalSoundMode
                                        )
                                    }
                                }
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("notifications_test_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Test Bildirimi Gönder",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryColor
                            )
                        )
                    }
                }
            }
        }

        // 2. Synced Daily Hatim Reminder Card (hidden when core catalog is empty)
        if (com.example.ui.screens.ZikirDataStore.CORE_CARD_COUNT > 0) {
        val formattedHatimTime = String.format(Locale.getDefault(), "%02d:%02d", dailyHatim.hour, dailyHatim.minute)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (dailyHatim.isEnabled) primaryColor.copy(alpha = 0.06f) else Color(0xFFF8FAFC),
            border = BorderStroke(
                1.dp,
                if (dailyHatim.isEnabled) primaryColor.copy(alpha = 0.35f) else Color(0xFFE2E8F0)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("notifications_hatim_summary_card")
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
                            .background(if (dailyHatim.isEnabled) primaryColor else primaryColor.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (dailyHatim.isEnabled) Color.White else primaryColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Günlük Hizib Hatırlatıcısı",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                        )
                        Text(
                            text = when {
                                !dailyHatim.isEnabled -> "Hatim sekmesiyle senkron • Kapalı"
                                !globalEnabled -> "Her gün $formattedHatimTime • Tüm bildirimler kapalı"
                                else -> "Her gün $formattedHatimTime saatinde hatırlatır"
                            },
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 12.sp,
                                color = if (dailyHatim.isEnabled && globalEnabled) primaryColor else Color(0xFF64748B)
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    AppSwitch(
                        checked = dailyHatim.isEnabled,
                        onCheckedChange = { checked ->
                            AppHaptics.performClick(view, haptic)
                            if (checked) {
                                runWithNotificationPermission {
                                    val updated = dailyHatim.copy(
                                        title = "Günlük Hizib Vakti",
                                        isEnabled = true,
                                        soundMode = ZikirReminderManager.getGlobalSoundMode(context),
                                        scheduleType = ZikirReminderManager.SCHEDULE_DAILY
                                    )
                                    ZikirReminderManager.saveNotification(context, updated)
                                    refreshAllState()
                                }
                            } else {
                                val updated = dailyHatim.copy(isEnabled = false)
                                ZikirReminderManager.saveNotification(context, updated)
                                refreshAllState()
                            }
                        },
                        activeColor = primaryColor,
                        modifier = Modifier.testTag("notifications_hatim_switch")
                    )
                }

                if (dailyHatim.isEnabled) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .border(1.dp, primaryColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = primaryColor),
                                onClick = {
                                    AppHaptics.performClick(view, haptic)
                                    showHatimTimePicker = true
                                }
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("notifications_hatim_time_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = "Hatim Hatırlatma Saati",
                                tint = primaryColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Hatırlatma Saati",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF334155)
                                )
                            )
                        }
                        Text(
                            text = formattedHatimTime,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryColor
                            )
                        )
                    }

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
                                    .clickable {
                                        AppHaptics.performClick(view, haptic)
                                        ZikirReminderManager.openExactAlarmSettings(context)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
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
                }
            }
        }
        }

        // 3. Active Page / Section Reminders Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("notifications_page_reminders_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(primaryColor.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Sayfa ve Bölüm Hatırlatıcıları",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                        )
                        Text(
                            text = if (pageReminders.isEmpty()) {
                                "Okuma sayfasındaki zil ikonundan eklenir"
                            } else {
                                "${pageReminders.count { it.isEnabled }} aktif hatırlatıcı"
                            },
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 12.sp,
                                color = Color(0xFF64748B)
                            )
                        )
                    }
                    if (pageReminders.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFEF2F2))
                                .border(1.dp, Color(0xFFFECACA), RoundedCornerShape(8.dp))
                                .clickable {
                                    AppHaptics.performClick(view, haptic)
                                    showClearAllRemindersDialog = true
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("notifications_clear_page_reminders_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Tümünü Sil",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFDC2626)
                                )
                            )
                        }
                    }
                }

                if (pageReminders.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                            .testTag("notifications_page_reminders_empty")
                    ) {
                        Text(
                            text = "Henüz bölüm hatırlatıcısı yok. Okuma sayfasındaki zil ikonundan günlük veya 3 saatlik hatırlatıcı kurabilirsiniz.",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 12.sp,
                                color = Color(0xFF64748B)
                            )
                        )
                    }
                } else {
                    pageReminders.forEach { reminder ->
                        val scheduleLabel = if (reminder.isDailySchedule()) {
                            String.format(Locale.getDefault(), "Her gün %02d:%02d", reminder.hour, reminder.minute)
                        } else {
                            "3 saatte bir"
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .border(
                                    1.dp,
                                    if (reminder.isEnabled) primaryColor.copy(alpha = 0.30f) else Color(0xFFE2E8F0),
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("page_reminder_row_${reminder.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        AppHaptics.performClick(view, haptic)
                                        editingPageReminder = reminder
                                    }
                            ) {
                                Text(
                                    text = reminder.title,
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF0F172A)
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (reminder.isEnabled) "$scheduleLabel • Düzenle" else "$scheduleLabel • Kapalı",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontSize = 12.sp,
                                        color = if (reminder.isEnabled) primaryColor else Color(0xFF64748B)
                                    )
                                )
                            }

                            AppSwitch(
                                checked = reminder.isEnabled,
                                onCheckedChange = { checked ->
                                    AppHaptics.performClick(view, haptic)
                                    if (checked) {
                                        runWithNotificationPermission {
                                            ZikirReminderManager.saveNotification(
                                                context,
                                                reminder.copy(
                                                    isEnabled = true,
                                                    soundMode = ZikirReminderManager.getGlobalSoundMode(context)
                                                )
                                            )
                                            refreshAllState()
                                        }
                                    } else {
                                        ZikirReminderManager.saveNotification(
                                            context,
                                            reminder.copy(isEnabled = false)
                                        )
                                        refreshAllState()
                                    }
                                },
                                activeColor = primaryColor,
                                modifier = Modifier.testTag("page_reminder_switch_${reminder.id}")
                            )

                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFFEF2F2))
                                    .clickable {
                                        AppHaptics.performClick(view, haptic)
                                        reminderPendingDelete = reminder
                                    }
                                    .testTag("page_reminder_delete_${reminder.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Hatırlatıcıyı Sil",
                                    tint = Color(0xFFDC2626),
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

@Composable
fun PageReminderConfigDialog(
    title: String,
    existingNotification: ZikirNotification?,
    themeColor: Color,
    globalNotificationsEnabled: Boolean,
    onEnableGlobalNotifications: () -> Unit,
    onSave: (scheduleType: String, hour: Int, minute: Int) -> Unit,
    onDisable: () -> Unit,
    onDismiss: () -> Unit
) {
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current

    var selectedScheduleType by remember(existingNotification) {
        mutableStateOf(
            when {
                existingNotification == null -> ZikirReminderManager.SCHEDULE_DAILY
                existingNotification.isDailySchedule() -> ZikirReminderManager.SCHEDULE_DAILY
                else -> ZikirReminderManager.SCHEDULE_EVERY_3H
            }
        )
    }
    var selectedHour by remember(existingNotification) {
        mutableIntStateOf(existingNotification?.hour ?: 9)
    }
    var selectedMinute by remember(existingNotification) {
        mutableIntStateOf(existingNotification?.minute ?: 0)
    }
    var showTimePicker by remember { mutableStateOf(false) }
    var showDisableConfirmDialog by remember { mutableStateOf(false) }

    if (showTimePicker) {
        DigitalTimePickerDialog(
            initialHour = selectedHour,
            initialMinute = selectedMinute,
            themeColor = themeColor,
            onDismiss = { showTimePicker = false },
            onConfirm = { h, m ->
                selectedHour = h
                selectedMinute = m
                showTimePicker = false
            }
        )
    }

    if (showDisableConfirmDialog) {
        AppConfirmationDialog(
            title = "Hatırlatıcıyı Kapat",
            message = "\"$title\" için kurulu hatırlatıcı kaldırılsın mı?",
            confirmText = "SİL",
            dismissText = "İPTAL",
            isDestructive = true,
            themeColor = themeColor,
            onConfirm = {
                showDisableConfirmDialog = false
                onDisable()
            },
            onDismiss = { showDisableConfirmDialog = false }
        )
    }

    val formattedTime = String.format(Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute)
    val isCurrentlyActive = existingNotification?.isEnabled == true

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shadowElevation = 14.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .widthIn(max = 380.dp)
                .testTag("page_reminder_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(themeColor.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isCurrentlyActive) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                            contentDescription = null,
                            tint = themeColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Bölüm Hatırlatıcısı",
                            style = TextStyle(
                                fontFamily = VarelaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFF0F172A)
                            )
                        )
                        Text(
                            text = title,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 12.5.sp,
                                color = Color(0xFF64748B)
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (!globalNotificationsEnabled) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFFFBEB))
                            .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Tüm bildirimler Ayarlar'dan kapalı.",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 12.sp,
                                color = Color(0xFF92400E)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFD97706))
                                .clickable {
                                    AppHaptics.performClick(view, haptic)
                                    onEnableGlobalNotifications()
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("page_reminder_enable_global_btn")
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

                // Mode selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isDaily = selectedScheduleType == ZikirReminderManager.SCHEDULE_DAILY
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isDaily) themeColor else Color(0xFFF8FAFC))
                            .border(
                                1.dp,
                                if (isDaily) themeColor else Color(0xFFE2E8F0),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                AppHaptics.performClick(view, haptic)
                                selectedScheduleType = ZikirReminderManager.SCHEDULE_DAILY
                            }
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                            .testTag("page_reminder_mode_daily"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = if (isDaily) Color.White else themeColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Her Gün",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDaily) Color.White else Color(0xFF334155)
                                )
                            )
                        }
                    }

                    val isEvery3h = selectedScheduleType == ZikirReminderManager.SCHEDULE_EVERY_3H
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isEvery3h) themeColor else Color(0xFFF8FAFC))
                            .border(
                                1.dp,
                                if (isEvery3h) themeColor else Color(0xFFE2E8F0),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                AppHaptics.performClick(view, haptic)
                                selectedScheduleType = ZikirReminderManager.SCHEDULE_EVERY_3H
                            }
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                            .testTag("page_reminder_mode_3h"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Repeat,
                                contentDescription = null,
                                tint = if (isEvery3h) Color.White else themeColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "3 Saatte Bir",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isEvery3h) Color.White else Color(0xFF334155)
                                )
                            )
                        }
                    }
                }

                if (selectedScheduleType == ZikirReminderManager.SCHEDULE_DAILY) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF8FAFC))
                            .border(1.dp, themeColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .clickable {
                                AppHaptics.performClick(view, haptic)
                                showTimePicker = true
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("page_reminder_time_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Hatırlatma Saati",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF334155)
                            )
                        )
                        Text(
                            text = formattedTime,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeColor
                            )
                        )
                    }
                }

                Text(
                    text = "Ses ve titreşim tercihi Ayarlar > Bildirimler üzerinden ortak yönetilir.",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 11.5.sp,
                        color = Color(0xFF64748B)
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isCurrentlyActive) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFEF2F2))
                                .border(1.dp, Color(0xFFFECACA), RoundedCornerShape(12.dp))
                                .clickable {
                                    AppHaptics.performClick(view, haptic)
                                    showDisableConfirmDialog = true
                                }
                                .testTag("page_reminder_disable_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Kapat",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = Color(0xFFDC2626)
                                )
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF1F5F9))
                                .clickable {
                                    AppHaptics.performClick(view, haptic)
                                    onDismiss()
                                }
                                .testTag("page_reminder_cancel_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "İptal",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = Color(0xFF334155)
                                )
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1.3f)
                            .height(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(themeColor)
                            .clickable {
                                AppHaptics.performClick(view, haptic)
                                onSave(selectedScheduleType, selectedHour, selectedMinute)
                            }
                            .testTag("page_reminder_save_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isCurrentlyActive) "Kaydet" else "Hatırlatıcıyı Aç",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = Color.White
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DigitalTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    themeColor: Color,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit
) {
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    var selectedHour by remember(initialHour) { mutableIntStateOf(initialHour.coerceIn(0, 23)) }
    var selectedMinute by remember(initialMinute) { mutableIntStateOf(initialMinute.coerceIn(0, 59)) }

    val formattedTime = String.format(Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute)
    val presets = remember {
        listOf(
            "05:30" to (5 to 30),
            "09:00" to (9 to 0),
            "13:00" to (13 to 0),
            "17:00" to (17 to 0),
            "21:00" to (21 to 0)
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color.White,
            border = BorderStroke(1.dp, themeColor.copy(alpha = 0.22f)),
            shadowElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .widthIn(max = 360.dp)
                .testTag("hatim_digital_time_picker_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header with live digital preview pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(themeColor.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = themeColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Hatırlatma Saati",
                            style = TextStyle(
                                fontFamily = VarelaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color(0xFF0F172A)
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = "Günlük bildirim vakti",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 11.sp,
                                color = Color(0xFF64748B)
                            ),
                            maxLines = 1
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White)
                            .border(1.dp, themeColor.copy(alpha = 0.30f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = formattedTime,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                fontFeatureSettings = "tnum",
                                color = themeColor
                            ),
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.testTag("hatim_time_picker_preview")
                        )
                    }
                }

                // Digital Wheel / Stepper Panel (pure white, no gray background)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, themeColor.copy(alpha = 0.22f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DigitalWheelColumn(
                            label = "SAAT",
                            value = selectedHour,
                            maxExclusive = 24,
                            themeColor = themeColor,
                            tagPrefix = "hatim_time_hour",
                            onValueChange = { next ->
                                AppHaptics.performClick(view, haptic)
                                selectedHour = next
                            }
                        )

                        Text(
                            text = ":",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                                color = themeColor
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                        )

                        DigitalWheelColumn(
                            label = "DAKİKA",
                            value = selectedMinute,
                            maxExclusive = 60,
                            themeColor = themeColor,
                            tagPrefix = "hatim_time_minute",
                            onValueChange = { next ->
                                AppHaptics.performClick(view, haptic)
                                selectedMinute = next
                            }
                        )
                    }
                }

                // Quick time presets
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = "Hızlı Seçim",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp,
                            color = Color(0xFF64748B)
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        presets.forEach { (label, pair) ->
                            val (presetHour, presetMinute) = pair
                            val isSelected = selectedHour == presetHour && selectedMinute == presetMinute
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) themeColor else Color.White)
                                    .border(
                                        1.dp,
                                        if (isSelected) themeColor else themeColor.copy(alpha = 0.22f),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = ripple(color = if (isSelected) Color.White else themeColor),
                                        onClick = {
                                            AppHaptics.performClick(view, haptic)
                                            selectedHour = presetHour
                                            selectedMinute = presetMinute
                                        }
                                    )
                                    .testTag("hatim_time_preset_${label.replace(":", "_")}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        fontFeatureSettings = "tnum",
                                        color = if (isSelected) Color.White else Color(0xFF334155)
                                    ),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                // Action buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .border(1.dp, themeColor.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = themeColor),
                                onClick = {
                                    AppHaptics.performClick(view, haptic)
                                    onDismiss()
                                }
                            )
                            .testTag("hatim_time_picker_cancel"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "İptal",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF334155)
                            )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(themeColor)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = Color.White),
                                onClick = {
                                    AppHaptics.performClick(view, haptic)
                                    onConfirm(selectedHour, selectedMinute)
                                }
                            )
                            .testTag("hatim_time_picker_confirm"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = "Kaydet",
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

@Composable
private fun DigitalWheelColumn(
    label: String,
    value: Int,
    maxExclusive: Int,
    themeColor: Color,
    tagPrefix: String,
    onValueChange: (Int) -> Unit
) {
    val prevValue = (value - 1 + maxExclusive) % maxExclusive
    val nextValue = (value + 1) % maxExclusive
    var dragAccum by remember { mutableFloatStateOf(0f) }
    val currentValue by rememberUpdatedState(value)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp,
                letterSpacing = 1.sp,
                color = Color(0xFF64748B)
            )
        )

        Box(
            modifier = Modifier
                .size(width = 80.dp, height = 32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White)
                .border(1.dp, themeColor.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = themeColor),
                    onClick = { onValueChange((value + 1) % maxExclusive) }
                )
                .testTag("${tagPrefix}_up"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowUp,
                contentDescription = "$label artır",
                tint = themeColor,
                modifier = Modifier.size(19.dp)
            )
        }

        Column(
            modifier = Modifier
                .width(80.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White)
                .border(1.5.dp, themeColor.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .pointerInput(maxExclusive) {
                    detectVerticalDragGestures(
                        onDragEnd = { dragAccum = 0f },
                        onDragCancel = { dragAccum = 0f },
                        onVerticalDrag = { _, dragAmount ->
                            dragAccum += dragAmount
                            val stepThreshold = 34f
                            if (dragAccum <= -stepThreshold) {
                                dragAccum = 0f
                                onValueChange((currentValue + 1) % maxExclusive)
                            } else if (dragAccum >= stepThreshold) {
                                dragAccum = 0f
                                onValueChange((currentValue - 1 + maxExclusive) % maxExclusive)
                            }
                        }
                    )
                }
                .padding(horizontal = 6.dp, vertical = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = String.format(Locale.getDefault(), "%02d", prevValue),
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    fontFeatureSettings = "tnum",
                    color = themeColor.copy(alpha = 0.45f)
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onValueChange(prevValue) }
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White)
                    .border(1.dp, themeColor.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
                    .padding(vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = String.format(Locale.getDefault(), "%02d", value),
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        fontFeatureSettings = "tnum",
                        color = themeColor
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("${tagPrefix}_value")
                )
            }

            Text(
                text = String.format(Locale.getDefault(), "%02d", nextValue),
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    fontFeatureSettings = "tnum",
                    color = themeColor.copy(alpha = 0.45f)
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onValueChange(nextValue) }
            )
        }

        Box(
            modifier = Modifier
                .size(width = 80.dp, height = 32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White)
                .border(1.dp, themeColor.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = themeColor),
                    onClick = { onValueChange((value - 1 + maxExclusive) % maxExclusive) }
                )
                .testTag("${tagPrefix}_down"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "$label azalt",
                tint = themeColor,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}
