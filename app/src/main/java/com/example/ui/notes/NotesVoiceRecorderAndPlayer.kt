package com.example.ui.notes

import android.media.MediaPlayer
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.io.File
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

internal val XiaomiVoicePillBg = Color(0xFFFFF8DF)
internal val XiaomiVoiceAmber = Color(0xFFF59E0B)
internal val XiaomiVoiceAmberLight = Color(0xFFFBBF24)

object NotesAudioPlayer {
    private var mediaPlayer: MediaPlayer? = null
    private var isPrepared: Boolean = false

    var playingBlockId by mutableStateOf<String?>(null)
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var progressFraction by mutableFloatStateOf(0f)
        private set
    var currentPositionMs by mutableIntStateOf(0)
        private set
    var durationMs by mutableIntStateOf(0)
        private set

    fun togglePlay(blockId: String, filePath: String) {
        if (playingBlockId == blockId) {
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
        val file = File(filePath)
        if (!file.exists() || file.length() <= 0L) return
        var created: MediaPlayer? = null
        try {
            val mp = MediaPlayer()
            created = mp
            mp.setOnErrorListener { _, _, _ ->
                stop()
                true
            }
            mp.setOnCompletionListener {
                stop()
            }
            mp.setDataSource(file.absolutePath)
            mp.prepare()
            val total = mp.duration.coerceAtLeast(1)
            mediaPlayer = mp
            isPrepared = true
            playingBlockId = blockId
            isPlaying = true
            durationMs = total
            currentPositionMs = 0
            progressFraction = 0f
            mp.start()
        } catch (_: Exception) {
            if (mediaPlayer == null && created != null) {
                try { created.reset() } catch (_: Exception) {}
                try { created.release() } catch (_: Exception) {}
            }
            stop()
        }
    }

    fun seekToFraction(blockId: String, filePath: String, fraction: Float) {
        val clamped = fraction.coerceIn(0f, 1f)
        if (playingBlockId != blockId || mediaPlayer == null || !isPrepared) {
            togglePlay(blockId, filePath)
        }
        val mp = mediaPlayer ?: return
        if (!isPrepared) return
        try {
            val total = durationMs.coerceAtLeast(1)
            val targetMs = (total * clamped).roundToInt().coerceIn(0, (total - 1).coerceAtLeast(0))
            mp.seekTo(targetMs)
            currentPositionMs = targetMs
            progressFraction = clamped
        } catch (_: Exception) {
            stop()
        }
    }

    fun refreshProgress() {
        val mp = mediaPlayer ?: return
        if (!isPrepared || !isPlaying) return
        try {
            val total = durationMs.coerceAtLeast(1)
            val pos = mp.currentPosition.coerceIn(0, total)
            currentPositionMs = pos
            progressFraction = (pos.toFloat() / total.toFloat()).coerceIn(0f, 1f)
        } catch (_: Exception) {
            stop()
        }
    }

    fun stop() {
        val mp = mediaPlayer
        mediaPlayer = null
        isPrepared = false
        playingBlockId = null
        isPlaying = false
        currentPositionMs = 0
        durationMs = 0
        progressFraction = 0f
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

internal fun formatAudioDurationMmSs(seconds: Long): String {
    val safe = seconds.coerceAtLeast(0L)
    val min = safe / 60L
    val sec = safe % 60L
    return String.format(Locale.US, "%02d:%02d", min, sec)
}

/**
 * Kayıt sırasında satır içi görünen canlı Xiaomi ses kapsülü
 * (Dönen kehribar üçgen-halka + MM:SS + akan ses çubukları).
 */
@Composable
fun NotesRecordingInlineCapsule(
    elapsedSeconds: Long,
    currentAmplitude: Float,
    amplitudeHistory: List<Float>,
    onStopAndSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "xiaomi_rec_badge")
    val spinDeg by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rec_ring_spin"
    )
    val animatedAmp by animateFloatAsState(
        targetValue = currentAmplitude.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 70),
        label = "inline_amp"
    )

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = XiaomiVoicePillBg,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onStopAndSave
            )
            .testTag("notes_recording_inline_capsule")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Dönen halka içinde kehribar mikrofon/üçgen simgesi
            Box(
                modifier = Modifier.size(30.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = size.minDimension * 0.44f
                    rotate(degrees = spinDeg, pivot = Offset(cx, cy)) {
                        drawArc(
                            color = XiaomiVoiceAmber,
                            startAngle = 0f,
                            sweepAngle = 250f,
                            useCenter = false,
                            topLeft = Offset(cx - r, cy - r),
                            size = Size(r * 2f, r * 2f),
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    // Ortadaki yumuşak üçgen dalga noktası
                    val triR = r * 0.45f
                    val triPath = Path().apply {
                        moveTo(cx, cy - triR)
                        lineTo(cx + triR * 0.88f, cy + triR * 0.72f)
                        lineTo(cx - triR * 0.88f, cy + triR * 0.72f)
                        close()
                    }
                    drawPath(
                        path = triPath,
                        color = XiaomiVoiceAmber.copy(alpha = 0.28f)
                    )
                    drawPath(
                        path = triPath,
                        color = XiaomiVoiceAmber,
                        style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }

            Text(
                text = formatAudioDurationMmSs(elapsedSeconds),
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = XiaomiVoiceAmber,
                    fontFeatureSettings = "tnum"
                ),
                modifier = Modifier.testTag("notes_recording_timer")
            )

            // Akan canlı mini barlar (sessizlikte nokta, seste gerçek ses şiddeti kadar yükselir)
            Canvas(
                modifier = Modifier
                    .width(56.dp)
                    .height(22.dp)
            ) {
                val barCount = 8
                val step = size.width / barCount
                val barW = 2.2.dp.toPx()
                val cy = size.height / 2f
                val maxHalfH = size.height * 0.44f
                val minDotHalf = 1.3.dp.toPx()
                for (i in 0 until barCount) {
                    val histIdx = amplitudeHistory.size - barCount + i
                    val sample = if (histIdx >= 0) amplitudeHistory[histIdx] else 0f
                    val liveSample = if (i == barCount - 1) max(sample, animatedAmp) else sample
                    val energy = liveSample.coerceIn(0f, 1f)
                    val halfH = if (energy <= 0.01f) minDotHalf else max(minDotHalf, maxHalfH * energy)
                    val x = step * i + (step - barW) / 2f
                    drawRoundRect(
                        color = XiaomiVoiceAmber,
                        topLeft = Offset(x, cy - halfH),
                        size = Size(barW, halfH * 2f),
                        cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                    )
                }
            }
        }
    }
}

/**
 * Alt barın altında / klavye alanının üzerinde görünen 21 çubuklu simetrik canlı ses dalgası
 * (Sessizlikte hareketsiz noktalara dönüşür, yalnızca ses geldiğinde şiddetine göre ortadan dışa dalgalanır).
 */
@Composable
fun NotesBottomLiveEqualizer(
    currentAmplitude: Float,
    amplitudeHistory: List<Float> = emptyList(),
    modifier: Modifier = Modifier
) {
    val smoothAmp by animateFloatAsState(
        targetValue = currentAmplitude.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 65),
        label = "eq_smooth_amp"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(74.dp)
            .background(Color.White)
            .testTag("notes_recording_bottom_equalizer"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.68f)
                .height(48.dp)
        ) {
            val barCount = 21
            val centerIdx = barCount / 2
            val step = size.width / barCount
            val barW = 2.6.dp.toPx()
            val cy = size.height / 2f
            val maxHalfH = size.height * 0.46f
            val minDotHalf = 1.5.dp.toPx()

            for (i in 0 until barCount) {
                val distSteps = kotlin.math.abs(i - centerIdx)
                val distNorm = distSteps.toFloat() / centerIdx.toFloat()
                val bellEnvelope = (1f - distNorm * 0.52f).coerceIn(0.32f, 1f)
                val histIdx = amplitudeHistory.size - 1 - distSteps
                val rawSample = when {
                    distSteps == 0 -> smoothAmp
                    histIdx >= 0 -> amplitudeHistory[histIdx]
                    else -> 0f
                }.coerceIn(0f, 1f)

                val halfH = if (rawSample <= 0.01f) {
                    minDotHalf
                } else {
                    max(minDotHalf, maxHalfH * rawSample * bellEnvelope)
                }
                val x = step * i + (step - barW) / 2f
                drawRoundRect(
                    color = XiaomiVoiceAmber,
                    topLeft = Offset(x, cy - halfH),
                    size = Size(barW, halfH * 2f),
                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                )
            }
        }
    }
}

/**
 * Kaydedilmiş ses notu oynatma kartı (Xiaomi Notes tarzı):
 * - Yuvarlak krem kapsül (#FFF8DF)
 * - Beyaz daire Play/Pause düğmesi
 * - Kehribar MM:SS zaman (oynatırken kalan/geçen süre güncellenir)
 * - ~35 çubuklu simetrik dalga formu + sürüklenebilir/tıklanabilir alt imleç (scrubber)
 * - Çöp kutusu silme ikonu
 */
@Composable
fun NotesSavedVoiceCard(
    block: NoteBlock.VoiceBlock,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isThisSelected = NotesAudioPlayer.playingBlockId == block.id
    val isThisPlaying = isThisSelected && NotesAudioPlayer.isPlaying
    val progress = if (isThisSelected) NotesAudioPlayer.progressFraction else 0f

    LaunchedEffect(NotesAudioPlayer.isPlaying, NotesAudioPlayer.playingBlockId) {
        while (NotesAudioPlayer.isPlaying && NotesAudioPlayer.playingBlockId == block.id) {
            NotesAudioPlayer.refreshProgress()
            delay(50L)
        }
    }

    val normalizedBars = remember(block.id, block.waveform) {
        buildWaveformDisplayBars(block.waveform, targetCount = 35)
    }

    val displayedSeconds = if (isThisSelected && NotesAudioPlayer.durationMs > 0) {
        ((NotesAudioPlayer.currentPositionMs) / 1000L).coerceIn(0L, block.durationSec)
    } else {
        block.durationSec
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = XiaomiVoicePillBg,
        modifier = modifier
            .fillMaxWidth()
            .testTag("notes_voice_block_${block.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable {
                        NotesAudioPlayer.togglePlay(block.id, block.filePath)
                    }
                    .testTag("notes_voice_play_${block.id}"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isThisPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isThisPlaying) "Duraklat" else "Oynat",
                        tint = XiaomiVoiceAmber,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(2.dp))

            Text(
                text = formatAudioDurationMmSs(displayedSeconds),
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = XiaomiVoiceAmber,
                    fontFeatureSettings = "tnum"
                ),
                modifier = Modifier.width(46.dp)
            )

            Spacer(modifier = Modifier.width(4.dp))

            // 35 çubuklu simetrik ses dalgası + interaktif scrubber
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .pointerInput(block.id, block.filePath) {
                        detectTapGestures { offset ->
                            val frac = (offset.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                            NotesAudioPlayer.seekToFraction(block.id, block.filePath, frac)
                        }
                    }
                    .pointerInput(block.id, block.filePath) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            val frac = (change.position.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                            NotesAudioPlayer.seekToFraction(block.id, block.filePath, frac)
                        }
                    }
                    .testTag("notes_voice_waveform_${block.id}"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val count = normalizedBars.size.coerceAtLeast(1)
                    val step = size.width / count
                    val barW = 2.dp.toPx().coerceAtMost(step * 0.65f)
                    val cy = size.height * 0.44f
                    val maxHalfH = size.height * 0.34f
                    val headX = (progress * size.width).coerceIn(0f, size.width)

                    for (i in 0 until count) {
                        val amp = normalizedBars[i]
                        val halfH = max(1.4.dp.toPx(), maxHalfH * amp)
                        val x = step * i + (step - barW) / 2f
                        val isPassedOrIdle = !isThisSelected || (x + barW * 0.5f) <= headX
                        val barColor = if (isPassedOrIdle) {
                            XiaomiVoiceAmber
                        } else {
                            XiaomiVoiceAmber.copy(alpha = 0.28f)
                        }
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(x, cy - halfH),
                            size = Size(barW, halfH * 2f),
                            cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                        )
                    }

                    // Oynatma veya ilerleme durumunda dikey sarı oynatma çizgisi + alt damla imleci
                    if (isThisSelected) {
                        drawLine(
                            color = XiaomiVoiceAmber,
                            start = Offset(headX, size.height * 0.08f),
                            end = Offset(headX, size.height * 0.80f),
                            strokeWidth = 1.6.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        val tipY = size.height * 0.78f
                        val knobH = 6.dp.toPx()
                        val knobHalfW = 3.5.dp.toPx()
                        val thumbPath = Path().apply {
                            moveTo(headX, tipY)
                            lineTo(headX + knobHalfW, tipY + knobH)
                            lineTo(headX - knobHalfW, tipY + knobH)
                            close()
                        }
                        drawPath(path = thumbPath, color = XiaomiVoiceAmber)
                    }
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable {
                        if (isThisSelected) NotesAudioPlayer.stop()
                        onDelete()
                    }
                    .testTag("notes_voice_delete_${block.id}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Ses Kaydını Sil",
                    tint = XiaomiVoiceAmber,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

private fun buildWaveformDisplayBars(raw: List<Float>, targetCount: Int): List<Float> {
    if (raw.isEmpty()) {
        return List(targetCount) { idx ->
            val phase = idx * 0.45f
            (0.28f + 0.52f * abs(sin(phase))).coerceIn(0.14f, 0.92f)
        }
    }
    if (raw.size == targetCount) return raw
    return List(targetCount) { i ->
        val srcPos = (i.toFloat() / (targetCount - 1).coerceAtLeast(1)) * (raw.size - 1)
        val lo = srcPos.toInt().coerceIn(0, raw.lastIndex)
        val hi = (lo + 1).coerceIn(0, raw.lastIndex)
        val frac = srcPos - lo
        val v = raw[lo] * (1f - frac) + raw[hi] * frac
        v.coerceIn(0f, 1f)
    }
}
