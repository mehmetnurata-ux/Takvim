package com.example.util

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import com.example.data.preferences.AppPrefStore
import com.example.data.preferences.AppPreferencesManager
import com.example.dream.DreamCalendarManager
import com.example.service.SleepTrackerService
import com.example.ui.theme.CardCounterOrange
import java.io.File
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class SleepSessionState(val id: String) {
    IDLE("idle"),
    RUNNING("running"),
    PAUSED("paused");

    companion object {
        fun fromId(id: String): SleepSessionState =
            entries.firstOrNull { it.id == id } ?: IDLE
    }
}

data class SleepSessionSegment(
    val startFraction: Float,
    val endFraction: Float,
    val startLabel: String,
    val endLabel: String
)

object SleepSessionManager {
    private const val TARGET_SLEEP_SECONDS = 8L * 3600L
    private var loaded = false

    var sessionState by mutableStateOf(SleepSessionState.IDLE)
        private set
    var sessionStartEpochMs by mutableLongStateOf(0L)
        private set
    var lastResumeEpochMs by mutableLongStateOf(0L)
        private set
    var accumulatedSeconds by mutableLongStateOf(0L)
        private set
    var recordedSegments by mutableStateOf<List<SleepSessionSegment>>(emptyList())
        private set
    val pendingSnoreClips = mutableStateListOf<VoiceNoteEntry>()
    var isSnoreRecordingActive by mutableStateOf(false)
        private set
    var isAudioMonitorRunning by mutableStateOf(false)
        private set
    var liveAmbientLevel by mutableFloatStateOf(0f)
        private set
    var targetCardNumber by mutableIntStateOf(0)
        private set

    fun ensureLoaded(context: Context) {
        if (loaded) return
        val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        sessionState = SleepSessionState.fromId(prefs.getString("sleep_session_state", "idle") ?: "idle")
        sessionStartEpochMs = prefs.getLong("sleep_session_start_ms", 0L)
        lastResumeEpochMs = prefs.getLong("sleep_session_resume_ms", 0L)
        accumulatedSeconds = prefs.getLong("sleep_session_accumulated_sec", 0L)
        targetCardNumber = prefs.getInt("sleep_session_target_card", 0)
        recordedSegments = parseSegments(prefs.getString("sleep_session_segments_json", "[]") ?: "[]")
        pendingSnoreClips.clear()
        pendingSnoreClips.addAll(parseSnoreClips(prefs.getString("sleep_session_snore_clips_json", "[]") ?: "[]"))
        loaded = true
    }

    fun togglePlayPause(context: Context, cardNumber: Int = 0, nowMs: Long = System.currentTimeMillis()) {
        ensureLoaded(context)
        when (sessionState) {
            SleepSessionState.IDLE -> {
                sessionStartEpochMs = nowMs
                lastResumeEpochMs = nowMs
                accumulatedSeconds = 0L
                recordedSegments = emptyList()
                pendingSnoreClips.clear()
                targetCardNumber = if (cardNumber > 0) cardNumber else DreamCalendarManager.todayCardNumber()
                sessionState = SleepSessionState.RUNNING
                SilentModeManager.enterSilentModeIfAllowed(context)
                startSensorIfPermitted(context)
            }
            SleepSessionState.RUNNING -> {
                val activeDeltaSec = if (lastResumeEpochMs > 0L) {
                    ((nowMs - lastResumeEpochMs) / 1000L).coerceAtLeast(0L)
                } else 0L
                val segStartSec = accumulatedSeconds
                val segEndSec = accumulatedSeconds + activeDeltaSec
                val startFrac = (segStartSec.toFloat() / TARGET_SLEEP_SECONDS.toFloat()).coerceIn(0f, 1f)
                val endFrac = (segEndSec.toFloat() / TARGET_SLEEP_SECONDS.toFloat()).coerceIn(startFrac, 1f)
                val newSeg = SleepSessionSegment(
                    startFraction = startFrac,
                    endFraction = endFrac,
                    startLabel = formatClockTime(lastResumeEpochMs.takeIf { it > 0L } ?: nowMs),
                    endLabel = formatClockTime(nowMs)
                )
                accumulatedSeconds = segEndSec
                lastResumeEpochMs = 0L
                recordedSegments = recordedSegments + newSeg
                sessionState = SleepSessionState.PAUSED
                isSnoreRecordingActive = false
                liveAmbientLevel = 0f
                SilentModeManager.restorePreviousModeIfActive(context)
            }
            SleepSessionState.PAUSED -> {
                if (sessionStartEpochMs <= 0L) sessionStartEpochMs = nowMs
                if (targetCardNumber <= 0) {
                    targetCardNumber = if (cardNumber > 0) cardNumber else DreamCalendarManager.todayCardNumber()
                }
                lastResumeEpochMs = nowMs
                sessionState = SleepSessionState.RUNNING
                SilentModeManager.enterSilentModeIfAllowed(context)
                startSensorIfPermitted(context)
            }
        }
        persist(context)
    }

    fun startSensorIfPermitted(context: Context) {
        if (!DayTrackerStorage.sleepSensorEnabled) return
        val hasAudio = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasAudio) return

        val intent = Intent(context, SleepTrackerService::class.java).apply {
            action = SleepTrackerService.ACTION_START
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        } catch (_: Exception) {}
    }

    fun stopSensorService(context: Context) {
        isAudioMonitorRunning = false
        isSnoreRecordingActive = false
        liveAmbientLevel = 0f
        try {
            context.stopService(Intent(context, SleepTrackerService::class.java))
        } catch (_: Exception) {}
    }

    fun updateLiveAudioMetrics(monitorRunning: Boolean, ambientLevel: Float, snoreCapturing: Boolean) {
        isAudioMonitorRunning = monitorRunning
        liveAmbientLevel = ambientLevel.coerceIn(0f, 1f)
        isSnoreRecordingActive = snoreCapturing
    }

    fun appendCapturedSnoreClip(context: Context, clip: VoiceNoteEntry) {
        ensureLoaded(context)
        pendingSnoreClips.add(clip)
        persist(context)
    }

    fun finishAndSave(context: Context, fallbackCardNumber: Int = 0): SleepRecordEntry? {
        ensureLoaded(context)
        stopSensorService(context)
        if (sessionState == SleepSessionState.IDLE) return null

        val nowMs = System.currentTimeMillis()
        val totalSec = currentElapsedSeconds(nowMs).coerceAtLeast(1L)
        val startMs = if (sessionStartEpochMs > 0L) sessionStartEpochMs else (nowMs - totalSec * 1000L)
        // Sabah uyanılan gün (bugünün kartı) veya oturum hedefi üzerine yaz
        val todayCard = DreamCalendarManager.todayCardNumber()
        val destinationCard = when {
            todayCard > 0 -> todayCard
            targetCardNumber > 0 -> targetCardNumber
            fallbackCardNumber > 0 -> fallbackCardNumber
            else -> 1
        }
        val clips = pendingSnoreClips.map { it.copy(cardNumber = destinationCard) }

        val saved = DayTrackerStorage.addSleepRecord(
            context = context,
            cardNumber = destinationCard,
            startEpochMs = startMs,
            endEpochMs = nowMs,
            durationSec = totalSec,
            snoreClips = clips
        )

        clearSessionStateOnly(context)
        SilentModeManager.restorePreviousModeIfActive(context)
        return saved
    }

    fun reset(context: Context) {
        stopSensorService(context)
        pendingSnoreClips.forEach { clip ->
            try {
                File(clip.filePath).delete()
            } catch (_: Exception) {}
        }
        clearSessionStateOnly(context)
        SilentModeManager.restorePreviousModeIfActive(context)
    }

    private fun clearSessionStateOnly(context: Context) {
        sessionState = SleepSessionState.IDLE
        sessionStartEpochMs = 0L
        lastResumeEpochMs = 0L
        accumulatedSeconds = 0L
        targetCardNumber = 0
        recordedSegments = emptyList()
        pendingSnoreClips.clear()
        isSnoreRecordingActive = false
        isAudioMonitorRunning = false
        liveAmbientLevel = 0f
        persist(context)
    }

    fun currentElapsedSeconds(nowMs: Long = System.currentTimeMillis()): Long {
        val activeSec = if (sessionState == SleepSessionState.RUNNING && lastResumeEpochMs > 0L) {
            ((nowMs - lastResumeEpochMs) / 1000L).coerceAtLeast(0L)
        } else {
            0L
        }
        return (accumulatedSeconds + activeSec).coerceAtLeast(0L)
    }

    fun formattedDurationBadge(nowMs: Long = System.currentTimeMillis()): String {
        val totalSec = currentElapsedSeconds(nowMs)
        if (sessionState == SleepSessionState.IDLE && totalSec == 0L) {
            return "HAZIR"
        }
        val hours = totalSec / 3600L
        val mins = (totalSec % 3600L) / 60L
        return if (hours > 0) {
            "${hours}S ${String.format(Locale.US, "%02d", mins)}D"
        } else {
            val secs = totalSec % 60L
            if (mins > 0) "${mins}D ${String.format(Locale.US, "%02d", secs)}SN" else "${secs}SN"
        }
    }

    fun activeSegment(nowMs: Long = System.currentTimeMillis()): SleepSessionSegment? {
        if (sessionState != SleepSessionState.RUNNING || lastResumeEpochMs <= 0L) return null
        val startFrac = (accumulatedSeconds.toFloat() / TARGET_SLEEP_SECONDS.toFloat()).coerceIn(0f, 1f)
        val totalSec = currentElapsedSeconds(nowMs)
        val endFrac = (totalSec.toFloat() / TARGET_SLEEP_SECONDS.toFloat()).coerceIn(startFrac, 1f)
        return SleepSessionSegment(
            startFraction = startFrac,
            endFraction = endFrac,
            startLabel = formatClockTime(lastResumeEpochMs),
            endLabel = formatClockTime(nowMs)
        )
    }

    fun resolveBarColor(colorId: String, themeColor: Color): Color = when {
        colorId == "tema" -> themeColor
        colorId == "turuncu" -> CardCounterOrange
        colorId == "safir" -> Color(0xFF3B82F6)
        colorId == "zumrut" -> Color(0xFF10B981)
        colorId == "mor" -> Color(0xFF8B5CF6)
        colorId == "mercan" -> Color(0xFFEF4444)
        colorId == "altin" -> Color(0xFFF59E0B)
        colorId.startsWith("#") -> try {
            Color(android.graphics.Color.parseColor(colorId))
        } catch (_: Exception) {
            Color(0xFFFDFF00)
        }
        else -> Color(0xFFFDFF00)
    }

    val barColorPresets: List<Triple<String, String, Color?>> = listOf(
        Triple("turuncu", "Turuncu", CardCounterOrange),
        Triple("tema", "Tema", null),
        Triple("safir", "Mavi", Color(0xFF3B82F6)),
        Triple("zumrut", "Yeşil", Color(0xFF10B981)),
        Triple("mor", "Mor", Color(0xFF8B5CF6)),
        Triple("mercan", "Mercan", Color(0xFFEF4444))
    )

    private fun formatClockTime(epochMs: Long): String {
        val formatter = DateTimeFormatter.ofPattern("HH:mm", Locale.US)
        return Instant.ofEpochMilli(epochMs)
            .atZone(ZoneId.systemDefault())
            .format(formatter)
    }

    private fun persist(context: Context) {
        val arr = JSONArray()
        recordedSegments.forEach { seg ->
            arr.put(
                JSONObject().apply {
                    put("s", seg.startFraction.toDouble())
                    put("e", seg.endFraction.toDouble())
                    put("sl", seg.startLabel)
                    put("el", seg.endLabel)
                }
            )
        }
        val clipsArr = JSONArray()
        pendingSnoreClips.forEach { clip ->
            clipsArr.put(
                JSONObject().apply {
                    put("id", clip.id)
                    put("c", clip.cardNumber)
                    put("p", clip.filePath)
                    put("t", clip.createdAtMs)
                    put("d", clip.durationSec)
                    put("tl", clip.timeLabel)
                    put("k", clip.kind)
                }
            )
        }
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
            .putString("sleep_session_state", sessionState.id)
            .putLong("sleep_session_start_ms", sessionStartEpochMs)
            .putLong("sleep_session_resume_ms", lastResumeEpochMs)
            .putLong("sleep_session_accumulated_sec", accumulatedSeconds)
            .putInt("sleep_session_target_card", targetCardNumber)
            .putString("sleep_session_segments_json", arr.toString())
            .putString("sleep_session_snore_clips_json", clipsArr.toString())
            .apply()
    }

    private fun parseSegments(raw: String): List<SleepSessionSegment> {
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        SleepSessionSegment(
                            startFraction = obj.optDouble("s", 0.0).toFloat().coerceIn(0f, 1f),
                            endFraction = obj.optDouble("e", 0.0).toFloat().coerceIn(0f, 1f),
                            startLabel = obj.optString("sl", ""),
                            endLabel = obj.optString("el", "")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseSnoreClips(raw: String): List<VoiceNoteEntry> = try {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id", "")
                val path = obj.optString("p", "")
                if (id.isNotBlank() && path.isNotBlank()) {
                    add(
                        VoiceNoteEntry(
                            id = id,
                            cardNumber = obj.optInt("c", 1),
                            filePath = path,
                            createdAtMs = obj.optLong("t", 0L),
                            durationSec = obj.optLong("d", 1L),
                            timeLabel = obj.optString("tl", ""),
                            kind = obj.optString("k", "snore")
                        )
                    )
                }
            }
        }
    } catch (_: Exception) {
        emptyList()
    }
}
