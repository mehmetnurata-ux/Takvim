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
import java.io.File

enum class VoiceRecorderState {
    IDLE,
    RECORDING,
    PAUSED
}

object VoiceNoteRecorderManager {
    private const val MAX_WAVE_BARS = 24

    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startedAtMs: Long = 0L
    private var accumulatedActiveMs: Long = 0L
    private var segmentResumeMs: Long = 0L

    var state by mutableStateOf(VoiceRecorderState.IDLE)
        private set
    var elapsedSeconds by mutableLongStateOf(0L)
        private set
    var targetCardNumber by mutableIntStateOf(1)
        private set
    var currentAmplitude by mutableFloatStateOf(0f)
        private set
    val amplitudeHistory = mutableStateListOf<Float>()

    fun toggleOrStart(context: Context, cardNumber: Int) {
        when (state) {
            VoiceRecorderState.IDLE -> startNew(context, cardNumber)
            VoiceRecorderState.RECORDING -> pauseRecording(context)
            VoiceRecorderState.PAUSED -> resumeRecording(context)
        }
    }

    private fun startNew(context: Context, cardNumber: Int) {
        cleanupRecorderOnly()
        val resolvedCard = if (cardNumber > 0) cardNumber else DreamCalendarManager.todayCardNumber()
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
            startedAtMs = System.currentTimeMillis()
            accumulatedActiveMs = 0L
            segmentResumeMs = startedAtMs
            elapsedSeconds = 0L
            currentAmplitude = 0.12f
            amplitudeHistory.clear()
            state = VoiceRecorderState.RECORDING
            SilentModeManager.enterSilentModeIfAllowed(context)
        } catch (_: Exception) {
            try {
                file.delete()
            } catch (_: Exception) {}
            cleanupRecorderOnly()
            SilentModeManager.restorePreviousModeIfActive(context)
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
            currentAmplitude = 0.08f
            state = VoiceRecorderState.PAUSED
            SilentModeManager.restorePreviousModeIfActive(context)
        } catch (_: Exception) {}
    }

    private fun resumeRecording(context: Context) {
        val mr = recorder ?: return
        try {
            mr.resume()
            segmentResumeMs = System.currentTimeMillis()
            state = VoiceRecorderState.RECORDING
            SilentModeManager.enterSilentModeIfAllowed(context)
        } catch (_: Exception) {}
    }

    fun pollFrame() {
        if (state != VoiceRecorderState.RECORDING) return
        val now = System.currentTimeMillis()
        val totalMs = accumulatedActiveMs + if (segmentResumeMs > 0L) (now - segmentResumeMs).coerceAtLeast(0L) else 0L
        elapsedSeconds = (totalMs / 1000L).coerceAtLeast(0L)

        val amp = try {
            recorder?.maxAmplitude ?: 0
        } catch (_: Exception) {
            0
        }
        val normalized = (amp.toFloat() / 16000f).coerceIn(0.08f, 1.0f)
        currentAmplitude = normalized
        if (amplitudeHistory.size >= MAX_WAVE_BARS) {
            amplitudeHistory.removeAt(0)
        }
        amplitudeHistory.add(normalized)
    }

    fun saveAndFinish(context: Context): VoiceNoteEntry? {
        if (state == VoiceRecorderState.IDLE) return null
        val file = outputFile
        val now = System.currentTimeMillis()
        if (state == VoiceRecorderState.RECORDING && segmentResumeMs > 0L) {
            accumulatedActiveMs += (now - segmentResumeMs).coerceAtLeast(0L)
        }
        val durationSec = (accumulatedActiveMs / 1000L).coerceAtLeast(1L)
        val cardNum = targetCardNumber
        val created = if (startedAtMs > 0L) startedAtMs else now

        try {
            recorder?.stop()
        } catch (_: Exception) {}
        cleanupRecorderOnly()
        resetFieldsOnly()
        SilentModeManager.restorePreviousModeIfActive(context)

        return if (file != null && file.exists() && file.length() > 0L) {
            DayTrackerStorage.addVoiceNote(
                context = context,
                cardNumber = cardNum,
                filePath = file.absolutePath,
                createdAtMs = created,
                durationSec = durationSec,
                kind = "voice"
            )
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
        elapsedSeconds = 0L
        currentAmplitude = 0f
        amplitudeHistory.clear()
        state = VoiceRecorderState.IDLE
    }
}
