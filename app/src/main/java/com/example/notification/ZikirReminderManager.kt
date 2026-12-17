package com.example.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.UUID
import com.example.data.preferences.AppPrefStore
import com.example.data.preferences.AppPreferencesManager

data class ZikirNotification(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val hour: Int,
    val minute: Int,
    val days: List<Int> = listOf(
        Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY,
        Calendar.THURSDAY, Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY
    ),
    val isEnabled: Boolean = true,
    val soundMode: String = "sound", // "sound", "vibrate", "sound_vibrate", "silent"
    val label: String = "Her gün",
    val soundName: String = "Tüm bildirim sesleri",
    val vibrate: Boolean = true,
    val deleteAfter: Boolean = false,
    val scheduleType: String = "" // "daily", "every_3h", or "" (auto-resolved by id)
) {
    fun isDailySchedule(): Boolean {
        return id == ZikirReminderManager.DAILY_HATIM_REMINDER_ID ||
            id == ZikirReminderManager.LEGACY_GLOBAL_REMINDER_ID ||
            scheduleType == ZikirReminderManager.SCHEDULE_DAILY
    }
}

object ZikirReminderManager {

    const val DAILY_HATIM_REMINDER_ID = "DAILY_HATIM_REMINDER"
    const val LEGACY_GLOBAL_REMINDER_ID = "GLOBAL_REMINDER"
    const val SCHEDULE_DAILY = "daily"
    const val SCHEDULE_EVERY_3H = "every_3h"

    private const val KEY_NOTIFICATIONS = "notifications"
    private const val KEY_GLOBAL_ENABLED = "global_notifications_enabled"
    private const val KEY_GLOBAL_SOUND = "global_sound"
    private const val KEY_GLOBAL_VIBRATE = "global_vibrate"
    private const val KEY_GLOBAL_SOUND_NAME = "global_sound_name"
    private const val KEY_GLOBAL_SOUND_MODE = "global_sound_mode"

    fun getNotifications(context: Context): List<ZikirNotification> {
        val prefs = AppPreferencesManager.prefs(context, AppPrefStore.NOTIFICATIONS)
        val jsonStr = prefs.getString(KEY_NOTIFICATIONS, null) ?: return emptyList()
        val list = mutableListOf<ZikirNotification>()
        try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val id = obj.getString("id")
                if (id == LEGACY_GLOBAL_REMINDER_ID) continue
                val daysArr = obj.getJSONArray("days")
                val daysList = mutableListOf<Int>()
                for (j in 0 until daysArr.length()) {
                    daysList.add(daysArr.getInt(j))
                }
                list.add(
                    ZikirNotification(
                        id = id,
                        title = obj.getString("title"),
                        hour = obj.getInt("hour"),
                        minute = obj.getInt("minute"),
                        days = daysList,
                        isEnabled = obj.getBoolean("isEnabled"),
                        soundMode = obj.optString("soundMode", "sound"),
                        label = obj.optString("label", "Her gün"),
                        soundName = obj.optString("soundName", "Tüm bildirim sesleri"),
                        vibrate = obj.optBoolean("vibrate", true),
                        deleteAfter = obj.optBoolean("deleteAfter", false),
                        scheduleType = obj.optString("scheduleType", "")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun getDailyHatimReminder(context: Context): ZikirNotification {
        val saved = getNotifications(context).find { it.id == DAILY_HATIM_REMINDER_ID }
        val globalMode = getGlobalSoundMode(context)
        return saved?.copy(scheduleType = SCHEDULE_DAILY) ?: ZikirNotification(
            id = DAILY_HATIM_REMINDER_ID,
            title = "Günlük Hatırlatıcı",
            hour = 9,
            minute = 0,
            isEnabled = false,
            soundMode = globalMode,
            scheduleType = SCHEDULE_DAILY
        )
    }

    fun getPageReminders(context: Context): List<ZikirNotification> {
        return getNotifications(context).filter {
            it.id != DAILY_HATIM_REMINDER_ID && it.id != LEGACY_GLOBAL_REMINDER_ID
        }
    }

    fun setAllNotifications(context: Context, notifications: List<ZikirNotification>) {
        val previousNotifications = getNotifications(context)
        val filtered = notifications.filter { it.id != LEGACY_GLOBAL_REMINDER_ID }
        val newIds = filtered.map { it.id }.toSet()
        previousNotifications.forEach { old ->
            if (old.id !in newIds) {
                cancelAlarm(context, old.id)
            }
        }
        cancelAlarm(context, LEGACY_GLOBAL_REMINDER_ID)

        val prefs = AppPreferencesManager.prefs(context, AppPrefStore.NOTIFICATIONS)
        val array = JSONArray()
        for (n in filtered) {
            val obj = JSONObject()
            obj.put("id", n.id)
            obj.put("title", n.title)
            obj.put("hour", n.hour)
            obj.put("minute", n.minute)
            val daysArr = JSONArray()
            n.days.forEach { daysArr.put(it) }
            obj.put("days", daysArr)
            obj.put("isEnabled", n.isEnabled)
            obj.put("soundMode", n.soundMode)
            obj.put("label", n.label)
            obj.put("soundName", n.soundName)
            obj.put("vibrate", n.vibrate)
            obj.put("deleteAfter", n.deleteAfter)
            obj.put("scheduleType", n.scheduleType)
            array.put(obj)
        }
        prefs.edit().putString(KEY_NOTIFICATIONS, array.toString()).commit()

        // Reschedule all
        rescheduleAll(context)
    }

    fun saveNotification(context: Context, notification: ZikirNotification) {
        if (notification.id == LEGACY_GLOBAL_REMINDER_ID) {
            cancelAlarm(context, LEGACY_GLOBAL_REMINDER_ID)
            return
        }
        val list = getNotifications(context).toMutableList()
        val index = list.indexOfFirst { it.id == notification.id }
        if (index != -1) {
            list[index] = notification
        } else {
            list.add(notification)
        }
        setAllNotifications(context, list)
    }

    fun deleteNotification(context: Context, id: String) {
        val list = getNotifications(context).toMutableList()
        list.removeAll { it.id == id }
        setAllNotifications(context, list)
        cancelAlarm(context, id)
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        return try {
            alarmManager.canScheduleExactAlarms()
        } catch (_: Exception) {
            false
        }
    }

    fun openExactAlarmSettings(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
            data = Uri.parse("package:${context.packageName}")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            runCatching { context.startActivity(fallback) }
        }
    }

    fun rescheduleAll(context: Context) {
        cancelAlarm(context, LEGACY_GLOBAL_REMINDER_ID)
        val notifications = getNotifications(context)
        val globalEnabled = isGlobalNotificationsEnabled(context)
        for (n in notifications) {
            if (globalEnabled && n.isEnabled) {
                scheduleAlarm(context, n)
            } else {
                cancelAlarm(context, n.id)
            }
        }
    }

    internal fun computeNextDailyTriggerMillis(
        hour: Int,
        minute: Int,
        days: List<Int>,
        nowMillis: Long = System.currentTimeMillis(),
        forceNextCycle: Boolean = false
    ): Long {
        val minTriggerMillis = if (forceNextCycle) nowMillis + 65_000L else nowMillis
        val calendar = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            if (timeInMillis <= minTriggerMillis) {
                add(Calendar.DATE, 1)
            }
        }

        if (days.isNotEmpty()) {
            var guard = 0
            while (!days.contains(calendar.get(Calendar.DAY_OF_WEEK)) && guard < 7) {
                calendar.add(Calendar.DATE, 1)
                guard++
            }
        }
        return calendar.timeInMillis
    }

    fun scheduleAlarm(
        context: Context,
        notification: ZikirNotification,
        forceNextCycle: Boolean = false
    ) {
        if (!isGlobalNotificationsEnabled(context) || !notification.isEnabled || notification.id == LEGACY_GLOBAL_REMINDER_ID) {
            cancelAlarm(context, notification.id)
            return
        }
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val isDailyHatim = notification.id == DAILY_HATIM_REMINDER_ID
        val isDailySchedule = notification.isDailySchedule()
        val effectiveSoundMode = getGlobalSoundMode(context)
        val intent = Intent(context, ZikirNotificationReceiver::class.java).apply {
            setPackage(context.packageName)
            putExtra("notification_id", notification.id)
            when {
                isDailyHatim -> {
                    putExtra("title", notification.title.ifBlank { "Günlük Hatırlatıcı" })
                    putExtra("message", "Günlük hatırlatma vakti geldi.")
                    putExtra("notification_zikir_title", notification.title.ifBlank { "Günlük Hatırlatıcı" })
                    putExtra("notification_zikir_id", notification.id)
                    putExtra("open_notification_target", true)
                }
                else -> {
                    putExtra("title", "Hatırlatıcı")
                    putExtra("message", "${notification.title} hatırlatma vakti geldi.")
                    putExtra("notification_zikir_title", notification.title)
                    putExtra("notification_zikir_id", notification.id)
                    putExtra("open_notification_target", true)
                }
            }
            putExtra("soundMode", effectiveSoundMode)
        }
        val reqCode = notification.id.hashCode()
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerAtMillis = if (isDailySchedule) {
            computeNextDailyTriggerMillis(
                hour = notification.hour,
                minute = notification.minute,
                days = notification.days,
                forceNextCycle = forceNextCycle
            )
        } else {
            // Interval page reminder: triggers every 3 hours (3 * 3600 * 1000)
            System.currentTimeMillis() + 3 * 60 * 60 * 1000L
        }

        scheduleSingleDozeSafeAlarm(context, alarmManager, triggerAtMillis, pendingIntent)
    }

    private fun scheduleSingleDozeSafeAlarm(
        context: Context,
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ) {
        val canExact = canScheduleExactAlarms(context)
        if (canExact) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                }
                return
            } catch (_: SecurityException) {
                // Fall back to Doze-allowed inexact alarm below
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } else {
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    private fun cancelAlarm(context: Context, id: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ZikirNotificationReceiver::class.java).apply {
            setPackage(context.packageName)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    fun sendTestNotification(
        context: Context,
        soundMode: String = getGlobalSoundMode(context),
        title: String = "Test Bildirimi",
        message: String = "Bildirimleriniz sorunsuz çalışıyor."
    ) {
        val intent = Intent(context, ZikirNotificationReceiver::class.java).apply {
            setPackage(context.packageName)
            putExtra("is_test", true)
            putExtra("title", title)
            putExtra("message", message)
            putExtra("soundMode", soundMode)
            putExtra("notification_zikir_title", title)
            putExtra("open_notification_target", true)
        }
        context.sendBroadcast(intent)
    }

    // Helper methods for global settings
    fun getSelectedSoundName(context: Context): String {
        return AppPreferencesManager.getString(
            context,
            KEY_GLOBAL_SOUND_NAME,
            "Tüm bildirim sesleri",
            AppPrefStore.NOTIFICATIONS
        ) ?: "Tüm bildirim sesleri"
    }

    fun isVibrationEnabled(context: Context): Boolean {
        return AppPreferencesManager.getBoolean(context, KEY_GLOBAL_VIBRATE, true, AppPrefStore.NOTIFICATIONS)
    }

    fun isSoundEnabled(context: Context): Boolean {
        return AppPreferencesManager.getBoolean(context, KEY_GLOBAL_SOUND, true, AppPrefStore.NOTIFICATIONS)
    }

    fun isGlobalNotificationsEnabled(context: Context): Boolean {
        return AppPreferencesManager.getBoolean(
            context,
            KEY_GLOBAL_ENABLED,
            false,
            AppPrefStore.NOTIFICATIONS
        )
    }

    fun getGlobalSoundMode(context: Context): String {
        val prefs = AppPreferencesManager.prefs(context, AppPrefStore.NOTIFICATIONS)
        val stored = prefs.getString(KEY_GLOBAL_SOUND_MODE, null)
        if (stored == "sound" || stored == "vibrate" || stored == "sound_vibrate" || stored == "silent") {
            return stored
        }
        val hasSoundPref = prefs.contains(KEY_GLOBAL_SOUND)
        val hasVibratePref = prefs.contains(KEY_GLOBAL_VIBRATE)
        if (!hasSoundPref && !hasVibratePref) {
            return "sound"
        }
        val s = isSoundEnabled(context)
        val v = isVibrationEnabled(context)
        return when {
            s && v -> "sound_vibrate"
            s -> "sound"
            v -> "vibrate"
            else -> "silent"
        }
    }

    fun setGlobalNotificationsEnabled(context: Context, enabled: Boolean) {
        AppPreferencesManager.edit(context, AppPrefStore.NOTIFICATIONS, commit = true) {
            putBoolean(KEY_GLOBAL_ENABLED, enabled)
        }
        rescheduleAll(context)
    }

    fun setGlobalSoundMode(context: Context, soundMode: String) {
        val normalized = when (soundMode) {
            "sound", "vibrate", "sound_vibrate", "silent" -> soundMode
            else -> "sound"
        }
        val s = normalized == "sound" || normalized == "sound_vibrate"
        val v = normalized == "vibrate" || normalized == "sound_vibrate"
        AppPreferencesManager.edit(context, AppPrefStore.NOTIFICATIONS, commit = true) {
            putString(KEY_GLOBAL_SOUND_MODE, normalized)
            putBoolean(KEY_GLOBAL_SOUND, s)
            putBoolean(KEY_GLOBAL_VIBRATE, v)
        }
        val current = getNotifications(context)
        if (current.isNotEmpty()) {
            val synced = current.map { it.copy(soundMode = normalized) }
            setAllNotifications(context, synced)
        }
    }

    fun setGlobalSettings(
        context: Context,
        notificationsEnabled: Boolean,
        soundEnabled: Boolean,
        vibrateEnabled: Boolean,
        soundName: String
    ) {
        val derivedMode = when {
            soundEnabled && vibrateEnabled -> "sound_vibrate"
            soundEnabled -> "sound"
            vibrateEnabled -> "vibrate"
            else -> "silent"
        }
        AppPreferencesManager.edit(context, AppPrefStore.NOTIFICATIONS, commit = true) {
            putBoolean(KEY_GLOBAL_ENABLED, notificationsEnabled)
            putBoolean(KEY_GLOBAL_SOUND, soundEnabled)
            putBoolean(KEY_GLOBAL_VIBRATE, vibrateEnabled)
            putString(KEY_GLOBAL_SOUND_MODE, derivedMode)
            putString(KEY_GLOBAL_SOUND_NAME, soundName)
        }
        rescheduleAll(context)
    }
}
