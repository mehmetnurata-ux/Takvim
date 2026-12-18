package com.example.util

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.dream.DreamCalendarManager
import com.example.ui.notes.NoteBlock
import com.example.ui.notes.NotesDocumentStore
import java.io.File
import kotlin.math.pow

enum class VoiceRecorderState {
    IDLE,
    RECORDING,
    PAUSED
}

data class SavedVoiceRecording(
    val filePath: String,
    val durationSec: Long,
    val createdAtMs: Long,
    val cardNumber: Int,
    val zikirKey: String,
    val waveform: List<Float>
)

object VoiceNoteRecorderManager {
    private const val MAX_WAVE_BARS = 32
    private const val NOISE_GATE_RAW = 750

    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startedAtMs: Long = 0L
    private var accumulatedActiveMs: Long = 0L
    private var segmentResumeMs: Long = 0L
    private var lastPollAtMs: Long = 0L

    var state by mutableStateOf(VoiceRecorderState.IDLE)
        private set
    var elapsedSeconds by mutableLongStateOf(0L)
        private set
    var targetCardNumber by mutableIntStateOf(1)
        private set
    var targetZikirKey by mutableStateOf<String?>(null)
        private set
    var currentAmplitude by mutableFloatStateOf(0f)
        private set
    val amplitudeHistory = mutableStateListOf<Float>()
    private val sessionAmplitudes = mutableListOf<Float>()

    fun matchesTarget(zikirKey: String, resolvedCardNum: Int): Boolean {
        if (state == VoiceRecorderState.IDLE) return false
        val activeKey = targetZikirKey
        if (!activeKey.isNullOrBlank()) {
            if (activeKey == zikirKey) return true
            if (resolvedCardNum > 0 && activeKey == resolvedCardNum.toString()) return true
        }
        return resolvedCardNum > 0 && targetCardNumber == resolvedCardNum
    }

    fun toggleOrStart(context: Context, cardNumber: Int, zikirKey: String? = null) {
        when (state) {
            VoiceRecorderState.IDLE -> startNew(context, cardNumber, zikirKey)
            VoiceRecorderState.RECORDING -> pauseRecording(context)
            VoiceRecorderState.PAUSED -> resumeRecording(context)
        }
    }

    private fun startNew(context: Context, cardNumber: Int, zikirKey: String? = null) {
        cleanupRecorderOnly()
        val resolvedCard = if (cardNumber > 0) cardNumber else DreamCalendarManager.todayCardNumber().coerceAtLeast(1)
        val resolvedKey = zikirKey?.takeIf { it.isNotBlank() } ?: resolvedCard.toString()
        val file = DayTrackerStorage.createAudioFile(context, resolvedCard, "voice", "m4a")
        try {
            @Suppress("DEPRECATION")
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                MediaRecorder()
            }
            mr.setAudioSource(MediaRecorder.AudioSource.MIC)
            mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mr.setAudioEncodingBitRate(64_000)
            mr.setAudioSamplingRate(32_000)
            mr.setOutputFile(file.absolutePath)
            mr.prepare()
            mr.start()

            recorder = mr
            outputFile = file
            targetCardNumber = resolvedCard
            targetZikirKey = resolvedKey
            startedAtMs = System.currentTimeMillis()
            accumulatedActiveMs = 0L
            segmentResumeMs = startedAtMs
            lastPollAtMs = 0L
            elapsedSeconds = 0L
            currentAmplitude = 0f
            amplitudeHistory.clear()
            sessionAmplitudes.clear()
            state = VoiceRecorderState.RECORDING
            SilentModeManager.enterSilentModeIfAllowed(context)
        } catch (_: Exception) {
            try {
                file.delete()
            } catch (_: Exception) {}
            cleanupRecorderOnly()
            SilentModeManager.restorePreviousModeIfActive(context)
            targetZikirKey = null
            state = VoiceRecorderState.IDLE
        }
    }

    private fun pauseRecording(context: Context) {
        val mr = recorder ?: return
        try {
            mr.pause()
            val now = System.currentTimeMillis()
            if (segmentResumeMs > 0L) {
                accumulatedActiveMs += (now - segmentResumeMs).coerceAtLeast(0L)
            }
            segmentResumeMs = 0L
            elapsedSeconds = (accumulatedActiveMs / 1000L).coerceAtLeast(0L)
            currentAmplitude = 0f
            state = VoiceRecorderState.PAUSED
            SilentModeManager.restorePreviousModeIfActive(context)
        } catch (_: Exception) {}
    }

    private fun resumeRecording(context: Context) {
        val mr = recorder ?: return
        try {
            mr.resume()
            segmentResumeMs = System.currentTimeMillis()
            lastPollAtMs = 0L
            state = VoiceRecorderState.RECORDING
            SilentModeManager.enterSilentModeIfAllowed(context)
        } catch (_: Exception) {}
    }

    fun pollFrame() {
        if (state != VoiceRecorderState.RECORDING) return
        val now = System.currentTimeMillis()
        if (now - lastPollAtMs < 55L) return
        lastPollAtMs = now

        val totalMs = accumulatedActiveMs + if (segmentResumeMs > 0L) (now - segmentResumeMs).coerceAtLeast(0L) else 0L
        elapsedSeconds = (totalMs / 1000L).coerceAtLeast(0L)

        val amp = try {
            recorder?.maxAmplitude ?: 0
        } catch (_: Exception) {
            0
        }
        val gated = (amp - NOISE_GATE_RAW).coerceAtLeast(0)
        val normalized = if (gated <= 0) {
            0f
        } else {
            val linear = (gated.toFloat() / 14000f).coerceIn(0f, 1f)
            linear.toDouble().pow(0.72).toFloat().coerceIn(0.06f, 1f)
        }
        currentAmplitude = normalized
        if (amplitudeHistory.size >= MAX_WAVE_BARS) {
            amplitudeHistory.removeAt(0)
        }
        amplitudeHistory.add(normalized)
        sessionAmplitudes.add(normalized)
    }

    fun getDownsampledWaveform(barCount: Int = 35): List<Float> {
        val src = if (sessionAmplitudes.isNotEmpty()) sessionAmplitudes else amplitudeHistory.toList()
        if (src.isEmpty()) return emptyList()
        val count = barCount.coerceAtLeast(1)
        if (src.size == count) return src.toList()
        return List(count) { i ->
            val pos = (i.toFloat() / (count - 1).coerceAtLeast(1)) * (src.size - 1)
            val lo = pos.toInt().coerceIn(0, src.lastIndex)
            val hi = (lo + 1).coerceIn(0, src.lastIndex)
            val frac = pos - lo
            (src[lo] * (1f - frac) + src[hi] * frac).coerceIn(0f, 1f)
        }
    }

    fun saveAndFinish(
        context: Context,
        saveDirectlyToNotesDoc: Boolean = true
    ): SavedVoiceRecording? {
        if (state == VoiceRecorderState.IDLE) return null
        val file = outputFile
        val now = System.currentTimeMillis()
        if (state == VoiceRecorderState.RECORDING && segmentResumeMs > 0L) {
            accumulatedActiveMs += (now - segmentResumeMs).coerceAtLeast(0L)
        }
        val durationSec = (accumulatedActiveMs / 1000L).coerceAtLeast(1L)
        val cardNum = targetCardNumber
        val zikirKey = targetZikirKey?.takeIf { it.isNotBlank() } ?: cardNum.toString()
        val created = if (startedAtMs > 0L) startedAtMs else now
        val wave = getDownsampledWaveform(35)

        try {
            recorder?.stop()
        } catch (_: Exception) {}
        cleanupRecorderOnly()
        resetFieldsOnly()
        SilentModeManager.restorePreviousModeIfActive(context)

        return if (file != null && file.exists() && file.length() > 0L) {
            val saved = SavedVoiceRecording(
                filePath = file.absolutePath,
                durationSec = durationSec,
                createdAtMs = created,
                cardNumber = cardNum,
                zikirKey = zikirKey,
                waveform = wave
            )
            if (saveDirectlyToNotesDoc) {
                NotesDocumentStore.appendVoiceBlock(
                    context = context,
                    zikirKey = zikirKey,
                    voiceBlock = NoteBlock.VoiceBlock(
                        filePath = saved.filePath,
                        durationSec = saved.durationSec,
                        waveform = saved.waveform,
                        createdAtMs = saved.createdAtMs
                    )
                )
                DayTrackerStorage.notifyExternalRecordsChanged()
            }
            saved
        } else {
            try {
                file?.delete()
            } catch (_: Exception) {}
            null
        }
    }

    fun discard(context: Context? = null) {
        val file = outputFile
        try {
            recorder?.stop()
        } catch (_: Exception) {}
        cleanupRecorderOnly()
        try {
            file?.delete()
        } catch (_: Exception) {}
        resetFieldsOnly()
        if (context != null) {
            SilentModeManager.restorePreviousModeIfActive(context)
        }
    }

    private fun cleanupRecorderOnly() {
        try {
            recorder?.reset()
        } catch (_: Exception) {}
        try {
            recorder?.release()
        } catch (_: Exception) {}
        recorder = null
    }

    private fun resetFieldsOnly() {
        outputFile = null
        startedAtMs = 0L
        accumulatedActiveMs = 0L
        segmentResumeMs = 0L
        lastPollAtMs = 0L
        elapsedSeconds = 0L
        currentAmplitude = 0f
        targetZikirKey = null
        amplitudeHistory.clear()
        sessionAmplitudes.clear()
        state = VoiceRecorderState.IDLE
    }
}
