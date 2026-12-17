package com.example.util

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.provider.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.data.preferences.AppPrefStore
import com.example.data.preferences.AppPreferencesManager

/**
 * Sesli not veya uyku takibi başladığında telefonu otomatik Sessiz Moda alır,
 * kayıt duraklatıldığında/bittiğinde kullanıcının önceki zil moduna (Normal/Titreşim/Sessiz) geri döndürür.
 */
object SilentModeManager {
    private var loaded = false

    var autoSilentEnabled by mutableStateOf(true)
        private set
    var isSilentSessionActive by mutableStateOf(false)
        private set
    var hasPromptedPermission by mutableStateOf(false)
        private set

    fun ensureLoaded(context: Context) {
        if (loaded) return
        val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        autoSilentEnabled = prefs.getBoolean("auto_silent_on_record", true)
        isSilentSessionActive = prefs.getBoolean("silent_mode_snapshot_active", false)
        hasPromptedPermission = prefs.getBoolean("silent_mode_permission_prompted", false)
        loaded = true
    }

    fun setAutoSilentEnabled(context: Context, enabled: Boolean) {
        ensureLoaded(context)
        autoSilentEnabled = enabled
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit()
            .putBoolean("auto_silent_on_record", enabled)
            .apply()
        if (!enabled && isSilentSessionActive) {
            restorePreviousModeIfActive(context)
        }
    }

    fun markPermissionPrompted(context: Context) {
        ensureLoaded(context)
        hasPromptedPermission = true
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit()
            .putBoolean("silent_mode_permission_prompted", true)
            .apply()
    }

    fun hasPolicyAccess(context: Context): Boolean {
        return try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.isNotificationPolicyAccessGranted
        } catch (_: Exception) {
            false
        }
    }

    fun openPolicySettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
            } catch (_: Exception) {}
        }
    }

    fun enterSilentModeIfAllowed(context: Context): Boolean {
        ensureLoaded(context)
        if (!autoSilentEnabled || !hasPolicyAccess(context)) return false

        return try {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            val alreadySnapshot = prefs.getBoolean("silent_mode_snapshot_active", false)
            if (!alreadySnapshot) {
                prefs.edit()
                    .putBoolean("silent_mode_snapshot_active", true)
                    .putInt("silent_mode_prev_ringer", am.ringerMode)
                    .apply()
            }
            if (am.ringerMode != AudioManager.RINGER_MODE_SILENT) {
                am.ringerMode = AudioManager.RINGER_MODE_SILENT
            }
            isSilentSessionActive = true
            true
        } catch (_: Exception) {
            false
        }
    }

    fun restorePreviousModeIfActive(context: Context) {
        ensureLoaded(context)
        val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        val wasActive = prefs.getBoolean("silent_mode_snapshot_active", false)
        if (!wasActive) {
            isSilentSessionActive = false
            return
        }

        val prevRinger = prefs.getInt("silent_mode_prev_ringer", AudioManager.RINGER_MODE_NORMAL)
        prefs.edit()
            .putBoolean("silent_mode_snapshot_active", false)
            .apply()
        isSilentSessionActive = false

        if (!hasPolicyAccess(context)) return
        try {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            if (am.ringerMode != prevRinger) {
                am.ringerMode = prevRinger
            }
        } catch (_: Exception) {}
    }
}
