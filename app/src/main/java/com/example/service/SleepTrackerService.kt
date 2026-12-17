package com.example.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.dream.DreamCalendarManager
import com.example.util.DayTrackerStorage
import com.example.util.SleepSessionManager
import com.example.util.SleepSessionState
import com.example.util.VoiceNoteEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import kotlin.math.sqrt

/**
 * Pil dostu uyku & horlama ses algılama servisi:
 * - 8kHz Mono 16-bit PCM ile yalnızca bellek içinde RMS (ses şiddeti) ölçer.
 * - Sessiz anlarda diske yazmaz (%0 gereksiz I/O).
 * - Eşik aşıldığında (horlama / gece konuşması) otomatik .wav klibi açar,
 *   sessizlik ~2.5 saniye sürünce veya 30 saniye dolunca klibi kapatıp kaydeder.
 */
class SleepTrackerService : Service() {

    companion object {
        const val ACTION_START = "com.example.action.SLEEP_TRACKER_START"
        const val ACTION_STOP = "com.example.action.SLEEP_TRACKER_STOP"

        private const val CHANNEL_ID = "sleep_tracker_channel"
        private const val NOTIFICATION_ID = 4401

        private const val SAMPLE_RATE = 8000
        private const val CHUNK_SAMPLES = 2000 // 250ms pencere
        private const val SNORE_RMS_THRESHOLD = 1150.0
        private const val TRIGGER_CONSECUTIVE_CHUNKS = 2 // 0.5s sürekli ses -> kaydı aç
        private const val SILENCE_CHUNKS_TO_CLOSE = 10   // 2.5s sessizlik -> klibi kapat
        private const val MAX_CLIP_CHUNKS = 120          // 30s azami tek klip süresi
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var monitorJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            SleepSessionManager.finishAndSave(applicationContext)
            stopSelf()
            return START_NOT_STICKY
        }

        ensureNotificationChannel()
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        if (monitorJob == null || monitorJob?.isActive != true) {
            startMonitoringLoop()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        monitorJob?.cancel()
        SleepSessionManager.updateLiveAudioMetrics(
            monitorRunning = false,
            ambientLevel = 0f,
            snoreCapturing = false
        )
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startMonitoringLoop() {
        val hasAudio = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasAudio) {
            stopSelf()
            return
        }

        monitorJob = serviceScope.launch {
            val minBufBytes = AudioRecord.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(CHUNK_SAMPLES * 4)

            val audioRecord = try {
                AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    minBufBytes
                )
            } catch (_: Exception) {
                null
            }

            if (audioRecord == null || audioRecord.state != AudioRecord.STATE_INITIALIZED) {
                try { audioRecord?.release() } catch (_: Exception) {}
                stopSelf()
                return@launch
            }

            val pcmShort = ShortArray(CHUNK_SAMPLES)
            var activeFile: File? = null
            var activeStream: BufferedOutputStream? = null
            var activeDataBytes = 0L
            var clipStartedAtMs = 0L
            var activeChunks = 0
            var loudStreak = 0
            var quietStreak = 0
            var previousChunkBytes: ByteArray? = null

            fun finalizeCurrentClip() {
                val file = activeFile
                val stream = activeStream
                val dataBytes = activeDataBytes
                val startedAt = clipStartedAtMs
                activeFile = null
                activeStream = null
                activeDataBytes = 0L
                activeChunks = 0
                quietStreak = 0

                if (stream != null) {
                    try {
                        stream.flush()
                        stream.close()
                    } catch (_: Exception) {}
                }
                if (file != null && file.exists()) {
                    val durationSec = (dataBytes / (SAMPLE_RATE * 2L)).coerceAtLeast(1L)
                    if (dataBytes >= SAMPLE_RATE * 2L) { // En az 1 saniyelik gerçek ses
                        patchWavHeader(file, dataBytes)
                        val timeFmt = DateTimeFormatter.ofPattern("HH:mm", Locale.US)
                        val timeLabel = Instant.ofEpochMilli(startedAt)
                            .atZone(ZoneId.systemDefault())
                            .format(timeFmt)
                        val cardNum = SleepSessionManager.targetCardNumber.takeIf { it > 0 }
                            ?: DreamCalendarManager.todayCardNumber().coerceAtLeast(1)
                        val clip = VoiceNoteEntry(
                            id = UUID.randomUUID().toString(),
                            cardNumber = cardNum,
                            filePath = file.absolutePath,
                            createdAtMs = startedAt,
                            durationSec = durationSec,
                            timeLabel = timeLabel,
                            kind = "snore"
                        )
                        SleepSessionManager.appendCapturedSnoreClip(applicationContext, clip)
                    } else {
                        try { file.delete() } catch (_: Exception) {}
                    }
                }
            }

            try {
                audioRecord.startRecording()
                while (isActive) {
                    val readSamples = audioRecord.read(pcmShort, 0, CHUNK_SAMPLES)
                    if (readSamples <= 0) continue

                    val sessionState = SleepSessionManager.sessionState
                    if (sessionState != SleepSessionState.RUNNING || !DayTrackerStorage.sleepSensorEnabled) {
                        if (activeStream != null) {
                            finalizeCurrentClip()
                        }
                        SleepSessionManager.updateLiveAudioMetrics(
                            monitorRunning = sessionState == SleepSessionState.RUNNING,
                            ambientLevel = 0f,
                            snoreCapturing = false
                        )
                        continue
                    }

                    var sumSq = 0.0
                    for (i in 0 until readSamples) {
                        val s = pcmShort[i].toDouble()
                        sumSq += s * s
                    }
                    val rms = sqrt(sumSq / readSamples.toDouble())
                    val level = (rms / 4500.0).toFloat().coerceIn(0f, 1f)
                    val isLoud = rms >= SNORE_RMS_THRESHOLD

                    val chunkBytes = shortsToLittleEndianBytes(pcmShort, readSamples)

                    if (activeStream == null) {
                        if (isLoud) {
                            loudStreak++
                            if (loudStreak >= TRIGGER_CONSECUTIVE_CHUNKS) {
                                val cardNum = SleepSessionManager.targetCardNumber.takeIf { it > 0 }
                                    ?: DreamCalendarManager.todayCardNumber().coerceAtLeast(1)
                                val file = DayTrackerStorage.createAudioFile(
                                    applicationContext,
                                    cardNum,
                                    "snore",
                                    "wav"
                                )
                                try {
                                    val bos = BufferedOutputStream(FileOutputStream(file))
                                    bos.write(ByteArray(44)) // WAV header placeholder
                                    previousChunkBytes?.let { prev ->
                                        bos.write(prev)
                                        activeDataBytes += prev.size
                                    }
                                    bos.write(chunkBytes)
                                    activeDataBytes += chunkBytes.size
                                    activeFile = file
                                    activeStream = bos
                                    clipStartedAtMs = System.currentTimeMillis()
                                    activeChunks = 1
                                    quietStreak = 0
                                    loudStreak = 0
                                } catch (_: Exception) {
                                    try { file.delete() } catch (_: Exception) {}
                                }
                            }
                        } else {
                            loudStreak = 0
                        }
                        previousChunkBytes = chunkBytes
                    } else {
                        try {
                            activeStream?.write(chunkBytes)
                            activeDataBytes += chunkBytes.size
                            activeChunks++
                        } catch (_: Exception) {
                            finalizeCurrentClip()
                        }

                        if (isLoud) {
                            quietStreak = 0
                        } else {
                            quietStreak++
                        }

                        if (quietStreak >= SILENCE_CHUNKS_TO_CLOSE || activeChunks >= MAX_CLIP_CHUNKS) {
                            finalizeCurrentClip()
                        }
                    }

                    SleepSessionManager.updateLiveAudioMetrics(
                        monitorRunning = true,
                        ambientLevel = level,
                        snoreCapturing = activeStream != null
                    )
                }
            } catch (_: Exception) {
            } finally {
                if (activeStream != null) {
                    finalizeCurrentClip()
                }
                try { audioRecord.stop() } catch (_: Exception) {}
                try { audioRecord.release() } catch (_: Exception) {}
            }
        }
    }

    private fun shortsToLittleEndianBytes(samples: ShortArray, count: Int): ByteArray {
        val out = ByteArray(count * 2)
        for (i in 0 until count) {
            val v = samples[i].toInt()
            out[i * 2] = (v and 0xFF).toByte()
            out[i * 2 + 1] = ((v ushr 8) and 0xFF).toByte()
        }
        return out
    }

    private fun patchWavHeader(file: File, pcmDataBytes: Long) {
        val totalAudioLen = pcmDataBytes
        val totalDataLen = totalAudioLen + 36L
        val byteRate = (SAMPLE_RATE * 16 * 1 / 8).toLong()
        val header = ByteArray(44)
        // RIFF
        header[0] = 'R'.code.toByte(); header[1] = 'I'.code.toByte(); header[2] = 'F'.code.toByte(); header[3] = 'F'.code.toByte()
        writeIntLE(header, 4, totalDataLen.toInt())
        header[8] = 'W'.code.toByte(); header[9] = 'A'.code.toByte(); header[10] = 'V'.code.toByte(); header[11] = 'E'.code.toByte()
        // fmt
        header[12] = 'f'.code.toByte(); header[13] = 'm'.code.toByte(); header[14] = 't'.code.toByte(); header[15] = ' '.code.toByte()
        writeIntLE(header, 16, 16) // PCM chunk size
        writeShortLE(header, 20, 1) // PCM format
        writeShortLE(header, 22, 1) // Mono
        writeIntLE(header, 24, SAMPLE_RATE)
        writeIntLE(header, 28, byteRate.toInt())
        writeShortLE(header, 32, 2) // block align
        writeShortLE(header, 34, 16) // bits per sample
        // data
        header[36] = 'd'.code.toByte(); header[37] = 'a'.code.toByte(); header[38] = 't'.code.toByte(); header[39] = 'a'.code.toByte()
        writeIntLE(header, 40, totalAudioLen.toInt())

        try {
            RandomAccessFile(file, "rw").use { raf ->
                raf.seek(0L)
                raf.write(header)
            }
        } catch (_: Exception) {}
    }

    private fun writeIntLE(buf: ByteArray, offset: Int, value: Int) {
        buf[offset] = (value and 0xFF).toByte()
        buf[offset + 1] = ((value ushr 8) and 0xFF).toByte()
        buf[offset + 2] = ((value ushr 16) and 0xFF).toByte()
        buf[offset + 3] = ((value ushr 24) and 0xFF).toByte()
    }

    private fun writeShortLE(buf: ByteArray, offset: Int, value: Int) {
        buf[offset] = (value and 0xFF).toByte()
        buf[offset + 1] = ((value ushr 8) and 0xFF).toByte()
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                val ch = NotificationChannel(
                    CHANNEL_ID,
                    "Uyku & Horlama Takibi",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Uyku takibi sırasında sessiz horlama/ses sensörü durumu"
                    setShowBadge(false)
                }
                nm.createNotificationChannel(ch)
            }
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, SleepTrackerService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Uyku & Horlama Takibi Aktif")
            .setContentText("Yalnızca horlama veya ses algılandığında kısa klip alınır")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(openIntent)
            .addAction(0, "Bitir & Kaydet", stopIntent)
            .build()
    }
}
