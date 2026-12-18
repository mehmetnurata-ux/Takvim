package com.example.util

import android.content.Context
import android.media.MediaPlayer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.data.preferences.AppPrefStore
import com.example.data.preferences.AppPreferencesManager
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

enum class TrackerBarMode(val id: String, val label: String) {
    VOICE("voice", "Sesli Not"),
    SLEEP("sleep", "Uyku");

    companion object {
        fun fromId(id: String?): TrackerBarMode =
            entries.firstOrNull { it.id == id } ?: VOICE
    }
}

data class VoiceNoteEntry(
    val id: String,
    val cardNumber: Int,
    val filePath: String,
    val createdAtMs: Long,
    val durationSec: Long,
    val timeLabel: String,
    val kind: String = "voice" // "voice" | "snore"
)

data class SleepRecordEntry(
    val id: String,
    val cardNumber: Int,
    val startEpochMs: Long,
    val endEpochMs: Long,
    val durationSec: Long,
    val startLabel: String,
    val endLabel: String,
    val dateLabel: String,
    val snoreClips: List<VoiceNoteEntry> = emptyList()
)

object DayTrackerStorage {
    private var loaded = false

    var activeMode by mutableStateOf(TrackerBarMode.VOICE)
        private set
    var sleepSensorEnabled by mutableStateOf(true)
        private set
    var recordsVersion by mutableIntStateOf(0)
        private set

    val voiceNotesByCard = mutableStateMapOf<Int, List<VoiceNoteEntry>>()
    val sleepRecordsByCard = mutableStateMapOf<Int, List<SleepRecordEntry>>()

    fun ensureLoaded(context: Context) {
        if (loaded) return
        val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        activeMode = TrackerBarMode.fromId(prefs.getString("tracker_bar_active_mode", "voice"))
        sleepSensorEnabled = prefs.getBoolean("sleep_audio_sensor_enabled", true)

        val voiceJson = prefs.getString("day_voice_notes_json", "[]") ?: "[]"
        voiceNotesByCard.clear()
        parseVoiceNotes(voiceJson).groupBy { it.cardNumber }.forEach { (cardNum, list) ->
            voiceNotesByCard[cardNum] = list.sortedByDescending { it.createdAtMs }
        }

        val sleepJson = prefs.getString("day_sleep_records_json", "[]") ?: "[]"
        sleepRecordsByCard.clear()
        parseSleepRecords(sleepJson).groupBy { it.cardNumber }.forEach { (cardNum, list) ->
            sleepRecordsByCard[cardNum] = list.sortedByDescending { it.endEpochMs }
        }

        recordsVersion++
        loaded = true
    }

    fun setActiveMode(context: Context, mode: TrackerBarMode) {
        ensureLoaded(context)
        activeMode = mode
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit()
            .putString("tracker_bar_active_mode", mode.id)
            .apply()
    }

    fun setSleepSensorEnabled(context: Context, enabled: Boolean) {
        ensureLoaded(context)
        sleepSensorEnabled = enabled
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit()
            .putBoolean("sleep_audio_sensor_enabled", enabled)
            .apply()
    }

    fun createAudioFile(context: Context, cardNumber: Int, prefix: String, ext: String): File {
        val dir = File(context.filesDir, "tracker_audio").apply { if (!exists()) mkdirs() }
        val stamp = System.currentTimeMillis()
        return File(dir, "${prefix}_day${cardNumber}_$stamp.$ext")
    }

    fun getVoiceNotes(cardNumber: Int): List<VoiceNoteEntry> =
        voiceNotesByCard[cardNumber].orEmpty()

    fun getSleepRecords(cardNumber: Int): List<SleepRecordEntry> =
        sleepRecordsByCard[cardNumber].orEmpty()

    fun hasRecordsForCard(cardNumber: Int): Boolean =
        voiceNotesByCard[cardNumber].orEmpty().isNotEmpty() ||
            sleepRecordsByCard[cardNumber].orEmpty().isNotEmpty() ||
            com.example.ui.notes.NotesDocumentStore.voiceBlockCountForKey(cardNumber.toString()) > 0

    fun notifyExternalRecordsChanged() {
        recordsVersion++
    }

    fun buildDaySummaryLabel(cardNumber: Int): String {
        val legacyPaths = voiceNotesByCard[cardNumber].orEmpty().map { it.filePath }.toSet()
        val notePaths = com.example.ui.notes.NotesDocumentStore.voiceBlockPathsForKey(cardNumber.toString())
        val totalVoices = (legacyPaths + notePaths).size
        val sleeps = getSleepRecords(cardNumber)
        val parts = buildList {
            if (totalVoices > 0) add("$totalVoices sesli not")
            sleeps.firstOrNull()?.let { s ->
                add("Uyku ${formatDurationShort(s.durationSec)}")
            }
        }
        return parts.joinToString(" · ")
    }

    fun addVoiceNote(
        context: Context,
        cardNumber: Int,
        filePath: String,
        createdAtMs: Long,
        durationSec: Long,
        kind: String = "voice"
    ): VoiceNoteEntry {
        ensureLoaded(context)
        val entry = VoiceNoteEntry(
            id = UUID.randomUUID().toString(),
            cardNumber = cardNumber,
            filePath = filePath,
            createdAtMs = createdAtMs,
            durationSec = durationSec.coerceAtLeast(1L),
            timeLabel = formatTime(createdAtMs),
            kind = kind
        )
        val updated = listOf(entry) + voiceNotesByCard[cardNumber].orEmpty()
        voiceNotesByCard[cardNumber] = updated
        persistVoiceNotes(context)
        recordsVersion++
        return entry
    }

    fun removeVoiceNoteByFilePath(context: Context, cardNumber: Int, filePath: String) {
        ensureLoaded(context)
        val current = voiceNotesByCard[cardNumber].orEmpty()
        val matching = current.filter { it.filePath == filePath }
        if (matching.isEmpty()) return
        matching.forEach { target ->
            if (DayTrackerAudioPlayer.playingId == target.id) {
                DayTrackerAudioPlayer.stop()
            }
        }
        val remaining = current.filterNot { it.filePath == filePath }
        if (remaining.isEmpty()) {
            voiceNotesByCard.remove(cardNumber)
        } else {
            voiceNotesByCard[cardNumber] = remaining
        }
        persistVoiceNotes(context)
        recordsVersion++
    }

    fun deleteVoiceNote(context: Context, cardNumber: Int, noteId: String) {
        ensureLoaded(context)
        val current = voiceNotesByCard[cardNumber].orEmpty()
        val target = current.firstOrNull { it.id == noteId } ?: return
        if (DayTrackerAudioPlayer.playingId == noteId) {
            DayTrackerAudioPlayer.stop()
        }
        try {
            File(target.filePath).delete()
        } catch (_: Exception) {}
        val remaining = current.filterNot { it.id == noteId }
        if (remaining.isEmpty()) {
            voiceNotesByCard.remove(cardNumber)
        } else {
            voiceNotesByCard[cardNumber] = remaining
        }
        persistVoiceNotes(context)
        recordsVersion++
    }

    fun addSleepRecord(
        context: Context,
        cardNumber: Int,
        startEpochMs: Long,
        endEpochMs: Long,
        durationSec: Long,
        snoreClips: List<VoiceNoteEntry> = emptyList()
    ): SleepRecordEntry {
        ensureLoaded(context)
        val safeEnd = endEpochMs.coerceAtLeast(startEpochMs)
        val entry = SleepRecordEntry(
            id = UUID.randomUUID().toString(),
            cardNumber = cardNumber,
            startEpochMs = startEpochMs,
            endEpochMs = safeEnd,
            durationSec = durationSec.coerceAtLeast(1L),
            startLabel = formatTime(startEpochMs),
            endLabel = formatTime(safeEnd),
            dateLabel = formatDate(safeEnd),
            snoreClips = snoreClips
        )
        val updated = listOf(entry) + sleepRecordsByCard[cardNumber].orEmpty()
        sleepRecordsByCard[cardNumber] = updated
        persistSleepRecords(context)
        recordsVersion++
        return entry
    }

    fun deleteSleepRecord(context: Context, cardNumber: Int, recordId: String) {
        ensureLoaded(context)
        val current = sleepRecordsByCard[cardNumber].orEmpty()
        val target = current.firstOrNull { it.id == recordId } ?: return
        target.snoreClips.forEach { clip ->
            if (DayTrackerAudioPlayer.playingId == clip.id) {
                DayTrackerAudioPlayer.stop()
            }
            try {
                File(clip.filePath).delete()
            } catch (_: Exception) {}
        }
        val remaining = current.filterNot { it.id == recordId }
        if (remaining.isEmpty()) {
            sleepRecordsByCard.remove(cardNumber)
        } else {
            sleepRecordsByCard[cardNumber] = remaining
        }
        persistSleepRecords(context)
        recordsVersion++
    }

    fun formatDurationClock(totalSec: Long): String {
        val safe = totalSec.coerceAtLeast(0L)
        val hours = safe / 3600L
        val mins = (safe % 3600L) / 60L
        val secs = safe % 60L
        return if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d", mins, secs)
        }
    }

    fun formatDurationShort(totalSec: Long): String {
        val safe = totalSec.coerceAtLeast(0L)
        val hours = safe / 3600L
        val mins = (safe % 3600L) / 60L
        val secs = safe % 60L
        return when {
            hours > 0 -> "${hours}s ${mins}dk"
            mins > 0 -> "${mins}dk ${secs}sn"
            else -> "${secs}sn"
        }
    }

    private fun formatTime(epochMs: Long): String {
        val fmt = DateTimeFormatter.ofPattern("HH:mm", Locale.US)
        return Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()).format(fmt)
    }

    private fun formatDate(epochMs: Long): String {
        val fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.US)
        return Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()).format(fmt)
    }

    private fun persistVoiceNotes(context: Context) {
        val arr = JSONArray()
        voiceNotesByCard.values.flatten().forEach { entry ->
            arr.put(entry.toJson())
        }
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit()
            .putString("day_voice_notes_json", arr.toString())
            .apply()
    }

    private fun persistSleepRecords(context: Context) {
        val arr = JSONArray()
        sleepRecordsByCard.values.flatten().forEach { rec ->
            val clipsArr = JSONArray()
            rec.snoreClips.forEach { clipsArr.put(it.toJson()) }
            arr.put(
                JSONObject().apply {
                    put("id", rec.id)
                    put("c", rec.cardNumber)
                    put("st", rec.startEpochMs)
                    put("en", rec.endEpochMs)
                    put("d", rec.durationSec)
                    put("sl", rec.startLabel)
                    put("el", rec.endLabel)
                    put("dl", rec.dateLabel)
                    put("clips", clipsArr)
                }
            )
        }
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit()
            .putString("day_sleep_records_json", arr.toString())
            .apply()
    }

    private fun VoiceNoteEntry.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("c", cardNumber)
        put("p", filePath)
        put("t", createdAtMs)
        put("d", durationSec)
        put("tl", timeLabel)
        put("k", kind)
    }

    private fun parseVoiceNotes(raw: String): List<VoiceNoteEntry> = try {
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
                            kind = obj.optString("k", "voice")
                        )
                    )
                }
            }
        }
    } catch (_: Exception) {
        emptyList()
    }

    private fun parseSleepRecords(raw: String): List<SleepRecordEntry> = try {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id", "")
                if (id.isNotBlank()) {
                    val clipsRaw = obj.optJSONArray("clips")?.toString() ?: "[]"
                    add(
                        SleepRecordEntry(
                            id = id,
                            cardNumber = obj.optInt("c", 1),
                            startEpochMs = obj.optLong("st", 0L),
                            endEpochMs = obj.optLong("en", 0L),
                            durationSec = obj.optLong("d", 1L),
                            startLabel = obj.optString("sl", ""),
                            endLabel = obj.optString("el", ""),
                            dateLabel = obj.optString("dl", ""),
                            snoreClips = parseVoiceNotes(clipsRaw)
                        )
                    )
                }
            }
        }
    } catch (_: Exception) {
        emptyList()
    }
}

object DayTrackerAudioPlayer {
    private var mediaPlayer: MediaPlayer? = null
    private var isPrepared: Boolean = false

    var playingId by mutableStateOf<String?>(null)
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var progress by mutableFloatStateOf(0f)
        private set
    var currentPosMs by mutableIntStateOf(0)
        private set
    var durationMs by mutableIntStateOf(0)
        private set

    fun togglePlay(entry: VoiceNoteEntry) {
        if (playingId == entry.id) {
            val mp = mediaPlayer
            if (mp == null || !isPrepared) {
                stop()
                return
            }
            try {
                if (isPlaying) {
                    mp.pause()
                    isPlaying = false
                } else {
                    mp.start()
                    isPlaying = true
                }
            } catch (_: Exception) {
                stop()
            }
            return
        }

        stop()
        val file = File(entry.filePath)
        if (!file.exists() || file.length() <= 0L) return

        var created: MediaPlayer? = null
        try {
            val player = MediaPlayer()
            created = player
            player.setOnErrorListener { _, _, _ ->
                stop()
                true
            }
            player.setOnCompletionListener {
                stop()
            }
            player.setDataSource(entry.filePath)
            player.prepare()
            val dur = player.duration.coerceAtLeast(1)
            mediaPlayer = player
            isPrepared = true
            playingId = entry.id
            isPlaying = true
            durationMs = dur
            currentPosMs = 0
            progress = 0f
            player.start()
        } catch (_: Exception) {
            if (mediaPlayer == null && created != null) {
                try { created.reset() } catch (_: Exception) {}
                try { created.release() } catch (_: Exception) {}
            }
            stop()
        }
    }

    fun refreshProgress() {
        val mp = mediaPlayer ?: return
        if (!isPrepared || !isPlaying) return
        try {
            val dur = durationMs.coerceAtLeast(1)
            val cur = mp.currentPosition.coerceIn(0, dur)
            currentPosMs = cur
            progress = (cur.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
        } catch (_: Exception) {
            stop()
        }
    }

    fun stop() {
        val mp = mediaPlayer
        mediaPlayer = null
        isPrepared = false
        playingId = null
        isPlaying = false
        progress = 0f
        currentPosMs = 0
        durationMs = 0
        if (mp != null) {
            try {
                mp.setOnCompletionListener(null)
                mp.setOnErrorListener(null)
            } catch (_: Exception) {}
            try {
                mp.reset()
            } catch (_: Exception) {}
            try {
                mp.release()
            } catch (_: Exception) {}
        }
    }
}
