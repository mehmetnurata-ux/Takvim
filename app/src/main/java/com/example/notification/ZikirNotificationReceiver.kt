package com.example.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import java.util.Calendar

class ZikirNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val isTest = intent.getBooleanExtra("is_test", false)
        val notifId = intent.getStringExtra("notification_id") ?: ""
        val title = intent.getStringExtra("title") ?: "Hatırlatıcı"
        val message = intent.getStringExtra("message") ?: "Hatırlatma vakti geldi."
        val soundMode = intent.getStringExtra("soundMode") ?: "sound"
        val zikirTitle = intent.getStringExtra("notification_zikir_title") ?: intent.getStringExtra("zikir_title")
        val zikirId = intent.getStringExtra("notification_zikir_id") ?: intent.getStringExtra("zikir_id")

        if (!isTest) {
            if (!ZikirReminderManager.isGlobalNotificationsEnabled(context)) return
            if (notifId.isNotEmpty()) {
                val notifications = ZikirReminderManager.getNotifications(context)
                val notification = notifications.find { it.id == notifId }
                if (notification == null || !notification.isEnabled) return

                // Schedule the next occurrence (setExactAndAllowWhileIdle / setAndAllowWhileIdle is one-shot)
                ZikirReminderManager.scheduleAlarm(context, notification, forceNextCycle = true)

                val currentDay = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
                if (notification.days.isNotEmpty() && !notification.days.contains(currentDay)) {
                    return
                }
            }
        }

        val resolvedSoundMode = if (isTest) soundMode else ZikirReminderManager.getGlobalSoundMode(context)
        showNotification(context, title, message, resolvedSoundMode, zikirTitle, zikirId)
    }

    fun showNotification(
        context: Context, 
        title: String, 
        message: String, 
        soundMode: String, 
        zikirTitle: String? = null, 
        zikirId: String? = null
    ) {
        val channelId = "zikir_reminder_channel_${soundMode}_v2"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = when (soundMode) {
                "sound", "sound_vibrate" -> NotificationManager.IMPORTANCE_HIGH
                "vibrate" -> NotificationManager.IMPORTANCE_DEFAULT
                else -> NotificationManager.IMPORTANCE_LOW
            }
            
            val channel = NotificationChannel(
                channelId,
                "Not Hatırlatıcıları ($soundMode)",
                importance
            ).apply {
                description = "Günlük not hatırlatmaları"
                if (soundMode == "silent") {
                    setSound(null, null)
                    enableVibration(false)
                } else if (soundMode == "vibrate") {
                    setSound(null, null)
                    enableVibration(true)
                } else if (soundMode == "sound_vibrate") {
                    enableVibration(true)
                } else {
                    enableVibration(false)
                }
            }
            notificationManager.createNotificationChannel(channel)
        }

        val activityIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            if (zikirTitle != null) {
                putExtra("notification_zikir_title", zikirTitle)
            }
            if (zikirId != null) {
                putExtra("notification_zikir_id", zikirId)
            }
            putExtra("open_notification_target", true)
        }
        
        val reqCode = zikirId?.hashCode() ?: 0
        val pendingIntent = PendingIntent.getActivity(
            context,
            reqCode,
            activityIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            
        if (soundMode == "sound" || soundMode == "vibrate" || soundMode == "sound_vibrate") {
            builder.setDefaults(NotificationCompat.DEFAULT_ALL)
        }

        val notifTagId = ((zikirId ?: title).hashCode() and 0x7FFFFFFF).coerceAtLeast(1)
        notificationManager.notify(notifTagId, builder.build())
    }
}
