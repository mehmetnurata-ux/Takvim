# Takip Barı ve Sensörler — Tam Kaynak Kodları (Entegrasyon Paketi)

Bu doküman; **Takip Barı**, **Bluetooth Kulaklık Sensörü**, **Bölüm Bazlı Kapsam Yönetimi (`Tümü` / `Ana Sayfa` / `Kayıtlar` / `Ezberler`)**, **Bağımsız Bar & Sayaç Renklendirme (`Tümü` / `Bar` / `Sayaç`)**, **Canlı Önizleme** ve **Kart Entegrasyonları** için gereken tüm kaynak kodları eksiksiz içerir.

> **Notlar:**
> - `BluetoothHeadsetMonitor` Android'in standart `AudioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)` API'sini kullandığı için ekstra runtime Bluetooth izni gerektirmez.
> - İkonlar için `androidx.compose.material:material-icons-extended` bağımlılığı gerekir (`Headphones`, `BluetoothConnected`, `Sensors`, `Tune`, `Palette`, `Refresh`).
> - Uygulama açılışında `MainActivity.onCreate` içinde `ElementVisibilityManager.load(this)` çağrıldığından emin olun.

---

## 1. Bluetooth Kulaklık Sensörü

**Dosya:** `app/src/main/java/com/example/util/BluetoothHeadsetMonitor.kt`

```kotlin
package com.example.util

import android.content.Context
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

data class BluetoothHeadsetStatus(
    val isConnected: Boolean = false,
    val deviceName: String? = null
)

object BluetoothHeadsetMonitor {
    fun currentStatus(context: Context): BluetoothHeadsetStatus {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            ?: return BluetoothHeadsetStatus()
        val outputs = try {
            audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        } catch (_: Exception) {
            emptyArray()
        }
        val btDevice = outputs.firstOrNull { isBluetoothAudioOutput(it.type) }
        return if (btDevice != null) {
            val label = btDevice.productName?.toString()?.trim()?.takeIf { it.isNotEmpty() }
            BluetoothHeadsetStatus(isConnected = true, deviceName = label)
        } else {
            BluetoothHeadsetStatus(isConnected = false, deviceName = null)
        }
    }

    private fun isBluetoothAudioOutput(type: Int): Boolean {
        if (type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP || type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO) {
            return true
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (type == AudioDeviceInfo.TYPE_BLE_HEADSET || type == AudioDeviceInfo.TYPE_BLE_SPEAKER) {
                return true
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (type == AudioDeviceInfo.TYPE_BLE_BROADCAST) {
                return true
            }
        }
        return false
    }
}

@Composable
fun rememberBluetoothHeadsetStatus(): BluetoothHeadsetStatus {
    val context = LocalContext.current
    var status by remember(context) {
        mutableStateOf(BluetoothHeadsetMonitor.currentStatus(context))
    }

    DisposableEffect(context) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val callback = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
                status = BluetoothHeadsetMonitor.currentStatus(context)
            }

            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
                status = BluetoothHeadsetMonitor.currentStatus(context)
            }
        }
        status = BluetoothHeadsetMonitor.currentStatus(context)
        audioManager?.registerAudioDeviceCallback(callback, Handler(Looper.getMainLooper()))
        onDispose {
            audioManager?.unregisterAudioDeviceCallback(callback)
        }
    }
    return status
}
```

---

## 2. Takip Barı Oturum ve Zamanlayıcı Yöneticisi

**Dosya:** `app/src/main/java/com/example/util/TrackerSessionManager.kt`

```kotlin
package com.example.util

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.data.preferences.AppPrefStore
import com.example.data.preferences.AppPreferencesManager
import com.example.ui.theme.CardCounterOrange
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class TrackerSessionState(val id: String) {
    IDLE("idle"),
    RUNNING("running"),
    PAUSED("paused");

    companion object {
        fun fromId(id: String): TrackerSessionState =
            entries.firstOrNull { it.id == id } ?: IDLE
    }
}

data class TrackerSessionSegment(
    val startFraction: Float,
    val endFraction: Float,
    val startLabel: String,
    val endLabel: String
)

object TrackerSessionManager {
    private const val TARGET_TRACKER_SECONDS = 8L * 3600L
    private var loaded = false

    var sessionState by mutableStateOf(TrackerSessionState.IDLE)
        private set
    var sessionStartEpochMs by mutableLongStateOf(0L)
        private set
    var lastResumeEpochMs by mutableLongStateOf(0L)
        private set
    var accumulatedSeconds by mutableLongStateOf(0L)
        private set
    var recordedSegments by mutableStateOf<List<TrackerSessionSegment>>(emptyList())
        private set

    fun ensureLoaded(context: Context) {
        if (loaded) return
        val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        sessionState = TrackerSessionState.fromId(
            prefs.getString("tracker_session_state", "idle") ?: "idle"
        )
        sessionStartEpochMs = prefs.getLong("tracker_session_start_ms", 0L)
        lastResumeEpochMs = prefs.getLong("tracker_session_resume_ms", 0L)
        accumulatedSeconds = prefs.getLong("tracker_session_accumulated_sec", 0L)
        recordedSegments = parseSegments(
            prefs.getString("tracker_session_segments_json", "[]") ?: "[]"
        )
        loaded = true
    }

    fun togglePlayPause(context: Context, nowMs: Long = System.currentTimeMillis()) {
        ensureLoaded(context)
        when (sessionState) {
            TrackerSessionState.IDLE -> {
                sessionStartEpochMs = nowMs
                lastResumeEpochMs = nowMs
                accumulatedSeconds = 0L
                recordedSegments = emptyList()
                sessionState = TrackerSessionState.RUNNING
            }
            TrackerSessionState.RUNNING -> {
                val activeDeltaSec = if (lastResumeEpochMs > 0L) {
                    ((nowMs - lastResumeEpochMs) / 1000L).coerceAtLeast(0L)
                } else 0L
                val segStartSec = accumulatedSeconds
                val segEndSec = accumulatedSeconds + activeDeltaSec
                val startFrac = (segStartSec.toFloat() / TARGET_TRACKER_SECONDS.toFloat()).coerceIn(0f, 1f)
                val endFrac = (segEndSec.toFloat() / TARGET_TRACKER_SECONDS.toFloat()).coerceIn(startFrac, 1f)
                val newSeg = TrackerSessionSegment(
                    startFraction = startFrac,
                    endFraction = endFrac,
                    startLabel = formatClockTime(lastResumeEpochMs.takeIf { it > 0L } ?: nowMs),
                    endLabel = formatClockTime(nowMs)
                )
                accumulatedSeconds = segEndSec
                lastResumeEpochMs = 0L
                recordedSegments = recordedSegments + newSeg
                sessionState = TrackerSessionState.PAUSED
            }
            TrackerSessionState.PAUSED -> {
                if (sessionStartEpochMs <= 0L) sessionStartEpochMs = nowMs
                lastResumeEpochMs = nowMs
                sessionState = TrackerSessionState.RUNNING
            }
        }
        persist(context)
    }

    fun reset(context: Context) {
        sessionState = TrackerSessionState.IDLE
        sessionStartEpochMs = 0L
        lastResumeEpochMs = 0L
        accumulatedSeconds = 0L
        recordedSegments = emptyList()
        persist(context)
    }

    fun currentElapsedSeconds(nowMs: Long = System.currentTimeMillis()): Long {
        val activeSec = if (sessionState == TrackerSessionState.RUNNING && lastResumeEpochMs > 0L) {
            ((nowMs - lastResumeEpochMs) / 1000L).coerceAtLeast(0L)
        } else 0L
        return (accumulatedSeconds + activeSec).coerceAtLeast(0L)
    }

    fun formattedDurationBadge(nowMs: Long = System.currentTimeMillis()): String {
        val totalSec = currentElapsedSeconds(nowMs)
        if (sessionState == TrackerSessionState.IDLE && totalSec == 0L) return "HAZIR"
        val hours = totalSec / 3600L
        val mins = (totalSec % 3600L) / 60L
        return if (hours > 0) {
            "${hours}S ${String.format(Locale.US, "%02d", mins)}D"
        } else {
            val secs = totalSec % 60L
            if (mins > 0) "${mins}D ${String.format(Locale.US, "%02d", secs)}SN" else "${secs}SN"
        }
    }

    fun activeSegment(nowMs: Long = System.currentTimeMillis()): TrackerSessionSegment? {
        if (sessionState != TrackerSessionState.RUNNING || lastResumeEpochMs <= 0L) return null
        val startFrac = (accumulatedSeconds.toFloat() / TARGET_TRACKER_SECONDS.toFloat()).coerceIn(0f, 1f)
        val totalSec = currentElapsedSeconds(nowMs)
        val endFrac = (totalSec.toFloat() / TARGET_TRACKER_SECONDS.toFloat()).coerceIn(startFrac, 1f)
        return TrackerSessionSegment(
            startFraction = startFrac,
            endFraction = endFrac,
            startLabel = formatClockTime(lastResumeEpochMs),
            endLabel = formatClockTime(nowMs)
        )
    }

    // Hem Takip Barı hem sol alttaki kalın sayaç numarası bu fonksiyondan beslenir.
    fun resolveBarColor(colorId: String, themeColor: Color): Color = when {
        colorId == "tema" -> themeColor
        colorId == "safir" -> Color(0xFF3B82F6)
        colorId == "zumrut" -> Color(0xFF10B981)
        colorId == "mor" -> Color(0xFF8B5CF6)
        colorId == "mercan" -> Color(0xFFEF4444)
        colorId == "altin" -> Color(0xFFF59E0B)
        colorId.startsWith("#") -> try {
            Color(android.graphics.Color.parseColor(colorId))
        } catch (_: Exception) {
            CardCounterOrange
        }
        else -> CardCounterOrange
    }

    fun currentClockLabel(nowMs: Long = System.currentTimeMillis()): String = formatClockTime(nowMs)

    private fun formatClockTime(epochMs: Long): String {
        val formatter = DateTimeFormatter.ofPattern("HH:mm", Locale.US)
        return Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()).format(formatter)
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
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
            .putString("tracker_session_state", sessionState.id)
            .putLong("tracker_session_start_ms", sessionStartEpochMs)
            .putLong("tracker_session_resume_ms", lastResumeEpochMs)
            .putLong("tracker_session_accumulated_sec", accumulatedSeconds)
            .putString("tracker_session_segments_json", arr.toString())
            .apply()
    }

    private fun parseSegments(raw: String): List<TrackerSessionSegment> {
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        TrackerSessionSegment(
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
}
```

---

## 3. Takip Barı & Bluetooth Kart Göstergesi UI Bileşeni

**Dosya:** `app/src/main/java/com/example/ui/components/TrackerStatusHeaderPanel.kt`

```kotlin
package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.util.AppHaptics
import com.example.util.BluetoothHeadsetStatus
import com.example.util.TrackerSessionManager
import com.example.util.TrackerSessionSegment
import com.example.util.TrackerSessionState
import kotlinx.coroutines.delay

@Composable
fun CardBluetoothIndicator(
    bluetoothStatus: BluetoothHeadsetStatus,
    visible: Boolean = true,
    compact: Boolean = false,
    previewForceBluetooth: Boolean = false,
    isLightSurface: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (!visible || (!bluetoothStatus.isConnected && !previewForceBluetooth)) return
    val textPrimary = if (isLightSurface) Color(0xFF0F172A) else Color.White
    Row(
        modifier = modifier.testTag("card_bluetooth_indicator"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Headphones,
            contentDescription = bluetoothStatus.deviceName
                ?.let { "Bluetooth Kulaklık Bağlı: $it" }
                ?: "Bluetooth Kulaklık Bağlı",
            tint = textPrimary.copy(alpha = 0.92f),
            modifier = Modifier.size(if (compact) 16.dp else 18.dp)
        )
        Icon(
            imageVector = Icons.Default.BluetoothConnected,
            contentDescription = "Bluetooth Bağlı",
            tint = textPrimary.copy(alpha = 0.92f),
            modifier = Modifier.size(if (compact) 15.dp else 17.dp)
        )
        val btLabel = bluetoothStatus.deviceName?.takeIf { it.isNotBlank() }
            ?: if (previewForceBluetooth) "BT Hazır" else null
        if (!btLabel.isNullOrBlank()) {
            Text(
                text = btLabel,
                style = TextStyle(
                    fontFamily = LocalTurkishFontFamily.current,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (compact) 10.sp else 11.sp,
                    color = textPrimary.copy(alpha = 0.92f)
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TrackerStatusHeaderPanel(
    showTrackerBar: Boolean,
    trackerBarColor: Color,
    trackerBarCornerRadiusDp: Float = 16f,
    trackerBarHeightDp: Float = 56f,
    trackerBarWidthFraction: Float = 1.0f,
    trackerBarAlpha: Float = 1.0f,
    showTrackerBarLabel: Boolean = true,
    showBluetooth: Boolean = false,
    bluetoothStatus: BluetoothHeadsetStatus = BluetoothHeadsetStatus(),
    compact: Boolean = false,
    previewForceBluetooth: Boolean = false,
    isLightSurface: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current

    val sessionState = TrackerSessionManager.sessionState
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(sessionState) {
        nowMs = System.currentTimeMillis()
        if (sessionState == TrackerSessionState.RUNNING) {
            while (true) {
                delay(1000L)
                nowMs = System.currentTimeMillis()
            }
        }
    }

    val effectiveBarAlpha = trackerBarAlpha.coerceIn(0.15f, 1.0f)
    val barLuminance = 0.299f * trackerBarColor.red + 0.587f * trackerBarColor.green + 0.114f * trackerBarColor.blue
    val barInkColor = if (effectiveBarAlpha < 0.52f) {
        if (isLightSurface) Color(0xFF0A0F14) else Color.White
    } else {
        if (barLuminance > 0.45f) Color(0xFF0A0F14) else Color.White
    }
    val effectiveBarColor = trackerBarColor.copy(alpha = effectiveBarAlpha)
    val isBtVisible = showBluetooth && (bluetoothStatus.isConnected || previewForceBluetooth)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp)
    ) {
        if (showTrackerBar) {
            val segments = buildList {
                addAll(TrackerSessionManager.recordedSegments)
                TrackerSessionManager.activeSegment(nowMs)?.let { add(it) }
            }

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TrackerCapsuleTimelineBar(
                    barColor = effectiveBarColor,
                    baseSolidColor = trackerBarColor,
                    barAlpha = effectiveBarAlpha,
                    cornerRadiusDp = trackerBarCornerRadiusDp,
                    heightDp = trackerBarHeightDp,
                    showLabel = showTrackerBarLabel,
                    inkColor = barInkColor,
                    segments = segments,
                    idleClockLabel = TrackerSessionManager.currentClockLabel(nowMs),
                    isRunning = sessionState == TrackerSessionState.RUNNING,
                    compact = compact,
                    onTogglePlayPause = {
                        AppHaptics.performClick(view, haptic)
                        TrackerSessionManager.togglePlayPause(context)
                    },
                    modifier = Modifier
                        .fillMaxWidth(trackerBarWidthFraction.coerceIn(0.60f, 1.0f))
                        .testTag("tracker_capsule_bar")
                )
            }
        }

        if (isBtVisible) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CardBluetoothIndicator(
                    bluetoothStatus = bluetoothStatus,
                    visible = true,
                    compact = compact,
                    previewForceBluetooth = previewForceBluetooth,
                    isLightSurface = isLightSurface
                )
            }
        }
    }
}

@Composable
private fun TrackerCapsuleTimelineBar(
    barColor: Color,
    baseSolidColor: Color,
    barAlpha: Float,
    cornerRadiusDp: Float,
    heightDp: Float,
    showLabel: Boolean,
    inkColor: Color,
    segments: List<TrackerSessionSegment>,
    idleClockLabel: String,
    isRunning: Boolean,
    compact: Boolean,
    onTogglePlayPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val barHeight = if (compact) {
        (heightDp * 0.80f).coerceIn(32f, 58f).dp
    } else {
        heightDp.coerceIn(36f, 72f).dp
    }
    val corner = if (compact) {
        (cornerRadiusDp * 0.82f).coerceIn(0f, 24f).dp
    } else {
        cornerRadiusDp.coerceIn(0f, 28f).dp
    }
    val firstStartLabel = segments.firstOrNull()?.startLabel
    val lastEndLabel = segments.lastOrNull()?.endLabel

    Surface(
        onClick = onTogglePlayPause,
        shape = RoundedCornerShape(corner),
        color = barColor,
        border = if (barAlpha < 0.85f) {
            BorderStroke(1.dp, baseSolidColor.copy(alpha = (barAlpha + 0.28f).coerceAtMost(0.90f)))
        } else null,
        modifier = modifier
            .height(barHeight)
            .minimumInteractiveComponentSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val midY = size.height / 2f
                val tickCount = 48
                val tickHeight = (size.height * 0.22f).coerceIn(5.dp.toPx(), 10.dp.toPx())
                val step = if (tickCount > 1) size.width / (tickCount - 1) else size.width

                for (i in 0 until tickCount) {
                    val x = i * step
                    drawLine(
                        color = inkColor.copy(alpha = 0.42f),
                        start = Offset(x, midY - tickHeight / 2f),
                        end = Offset(x, midY + tickHeight / 2f),
                        strokeWidth = 1.2.dp.toPx()
                    )
                }

                segments.forEach { seg ->
                    val startX = (seg.startFraction.coerceIn(0f, 1f)) * size.width
                    val rawEndX = (seg.endFraction.coerceIn(0f, 1f)) * size.width
                    val endX = maxOf(rawEndX, startX + 8.dp.toPx()).coerceAtMost(size.width)
                    drawLine(
                        color = inkColor,
                        start = Offset(startX, midY),
                        end = Offset(endX, midY),
                        strokeWidth = 3.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            if (showLabel) {
                if (segments.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopStart),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = firstStartLabel.orEmpty(),
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp,
                                color = inkColor.copy(alpha = 0.88f)
                            )
                        )
                        if (!lastEndLabel.isNullOrBlank()) {
                            Text(
                                text = lastEndLabel,
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp,
                                    color = inkColor.copy(alpha = 0.88f)
                                )
                            )
                        }
                    }
                    Text(
                        text = if (isRunning) "AKTİF" else "DURAKLATILDI",
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.5.sp,
                            letterSpacing = 0.6.sp,
                            color = inkColor.copy(alpha = 0.85f)
                        ),
                        modifier = Modifier.align(Alignment.BottomStart)
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopStart),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = idleClockLabel,
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp,
                                color = inkColor.copy(alpha = 0.82f)
                            )
                        )
                        Text(
                            text = "00:00",
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp,
                                color = inkColor.copy(alpha = 0.82f)
                            )
                        )
                    }
                }
            }
        }
    }
}
```

---

## 4. Kart Ayırıcı Çizgi & Editoryal Şerit Bileşenleri

**Dosya:** `app/src/main/java/com/example/ui/components/CardVisualDepthOverlay.kt`

```kotlin
package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun CardVisualDepthOverlay(
    hasCoverImage: Boolean,
    cornerRadius: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    val shape = if (cornerRadius > 0.dp) RoundedCornerShape(cornerRadius) else RoundedCornerShape(0.dp)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = if (hasCoverImage) {
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.24f),
                        0.42f to Color.Black.copy(alpha = 0.14f),
                        1.0f to Color.Black.copy(alpha = 0.58f)
                    )
                } else {
                    Brush.verticalGradient(
                        0.0f to Color.White.copy(alpha = 0.08f),
                        0.38f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.24f)
                    )
                }
            )
            .then(
                if (cornerRadius > 0.dp) {
                    Modifier.border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.16f),
                        shape = shape
                    )
                } else {
                    Modifier
                }
            )
    )
}

@Composable
fun CardGlassHorizontalDivider(
    widthFraction: Float = 0.55f,
    alpha: Float = 0.45f,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth(widthFraction)
            .height(1.dp)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = alpha),
                        Color.White.copy(alpha = alpha),
                        Color.Transparent
                    )
                )
            )
    )
}

@Composable
fun CardEditorialVerticalAccent(
    height: Dp = 60.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(3.dp)
            .height(height)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.75f),
                        Color.White.copy(alpha = 0.20f)
                    )
                ),
                shape = RoundedCornerShape(2.dp)
            )
    )
}
```

---

## 5. Takip Barı ve Sensörler Ayar Ekranı (Tam Dosya)

**Dosya:** `app/src/main/java/com/example/ui/screens/TrackerBarSettingsSection.kt`

```kotlin
package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AppSwitch
import com.example.ui.components.CardBluetoothIndicator
import com.example.ui.components.CardGlassHorizontalDivider
import com.example.ui.components.SnapSlider
import com.example.ui.components.TrackerStatusHeaderPanel
import com.example.ui.theme.LocalArabicFontFamily
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.ui.theme.OnSurfaceLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StudioColorPickerPanel
import com.example.ui.theme.colorToHex6
import com.example.util.ClockColorPalettes
import com.example.util.TrackerSessionManager
import com.example.util.rememberBluetoothHeadsetStatus
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun TrackerBarSettingsContent(
    primaryColor: Color,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val btStatus = rememberBluetoothHeadsetStatus()

    LaunchedEffect(Unit) {
        TrackerSessionManager.ensureLoaded(context)
    }

    var selectedScope by remember { mutableStateOf(TrackerBarScope.ALL.id) }
    val selectedScopeEnum = TrackerBarScope.entries.firstOrNull { it.id == selectedScope } ?: TrackerBarScope.ALL
    val activeConfig = ElementVisibilityManager.getTrackerConfig(selectedScope)

    val trackerColorId = activeConfig.trackerBarColorId
    val counterColorId = activeConfig.counterColorId
    val trackerBarCornerRadiusDp = activeConfig.trackerBarCornerRadiusDp
    val trackerBarHeightDp = activeConfig.trackerBarHeightDp
    val trackerBarWidthFraction = activeConfig.trackerBarWidthFraction
    val trackerBarAlpha = activeConfig.trackerBarAlpha
    val isBarSelected = activeConfig.cardSeparatorMode == "bar"
    val showTrackerBarLabel = activeConfig.showTrackerBarLabel
    val showCardBluetooth = activeConfig.showCardBluetooth

    var selectedSubTab by remember { mutableStateOf("style") }
    var selectedColorTarget by remember { mutableStateOf("all") } // "all" | "bar" | "counter"
    var previewForceBluetooth by remember { mutableStateOf(false) }

    val previewBgBrush = Brush.verticalGradient(listOf(Color(0xFF0E1726), Color(0xFF090D16)))
    val previewBarColor = remember(trackerColorId, primaryColor) {
        TrackerSessionManager.resolveBarColor(trackerColorId, primaryColor)
    }
    val previewCounterColor = remember(counterColorId, primaryColor) {
        TrackerSessionManager.resolveBarColor(counterColorId, primaryColor)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Önizleme Başlık Satırı: Önizleme | BT Test | Sıfırla
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Önizleme",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier.testTag("subheading_tracker_bar_preview")
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val pillShape = RoundedCornerShape(8.dp)
                val actionRed = Color(0xFFDC2626)
                Row(
                    modifier = Modifier
                        .clip(pillShape)
                        .background(actionRed)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = PureWhite),
                            onClick = { previewForceBluetooth = !previewForceBluetooth }
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("tracker_bar_bt_preview_toggle_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Headphones,
                        contentDescription = "Bluetooth Testi",
                        tint = PureWhite,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "BT Test",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = PureWhite
                        ),
                        maxLines = 1
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(pillShape)
                        .background(actionRed)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = PureWhite),
                            onClick = {
                                ElementVisibilityManager.resetTrackerBarDefaults(context, selectedScope)
                                previewForceBluetooth = false
                                val toastMsg = if (selectedScope == TrackerBarScope.ALL.id) {
                                    "Tüm bölümler için takip barı ve sensör ayarları sıfırlandı"
                                } else {
                                    "${selectedScopeEnum.label} takip barı ve sensör ayarları sıfırlandı"
                                }
                                Toast.makeText(
                                    context,
                                    toastMsg,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("tracker_bar_reset_defaults_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Varsayılanlara Sıfırla",
                        tint = PureWhite,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Sıfırla",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = PureWhite
                        ),
                        maxLines = 1
                    )
                }
            }
        }

        // 2. Canlı Önizleme Kutusu (Sağ Üst BT + Arapça + Ayırıcı Çizgi / Takip Barı + Türkçe + Sol Alt Kalın Sayı)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(276.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(previewBgBrush)
                .border(1.dp, primaryColor.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("tracker_bar_preview_box"),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (showCardBluetooth && (btStatus.isConnected || previewForceBluetooth)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        CardBluetoothIndicator(
                            bluetoothStatus = btStatus,
                            visible = true,
                            compact = true,
                            previewForceBluetooth = previewForceBluetooth
                        )
                    }
                }

                Text(
                    text = "يَا رَحْمٰنُ",
                    style = TextStyle(
                        fontFamily = LocalArabicFontFamily.current,
                        fontWeight = FontWeight.Light,
                        fontSize = 28.sp,
                        lineHeight = 36.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        textDirection = TextDirection.Rtl
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (isBarSelected) {
                    TrackerStatusHeaderPanel(
                        showTrackerBar = true,
                        trackerBarColor = previewBarColor,
                        trackerBarCornerRadiusDp = trackerBarCornerRadiusDp,
                        trackerBarHeightDp = trackerBarHeightDp,
                        trackerBarWidthFraction = trackerBarWidthFraction,
                        trackerBarAlpha = trackerBarAlpha,
                        showTrackerBarLabel = showTrackerBarLabel,
                        showBluetooth = false,
                        bluetoothStatus = btStatus,
                        compact = true
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CardGlassHorizontalDivider()
                    }
                }

                Text(
                    text = "Bütün mahlûkata merhamet eden",
                    style = TextStyle(
                        fontFamily = LocalTurkishFontFamily.current,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = Color.White.copy(alpha = 0.92f),
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "1",
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 44.sp,
                        lineHeight = 44.sp,
                        letterSpacing = (-1.5).sp,
                        color = previewCounterColor,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    )
                )
                val previewLabel = when (selectedScopeEnum) {
                    TrackerBarScope.ALL -> "BİRİNCİ ESMÂ · TÜMÜ"
                    TrackerBarScope.HOME -> "BİRİNCİ ESMÂ · ANA SAYFA"
                    TrackerBarScope.RECORDS -> "KAYIT KARTI · KAYITLAR"
                    TrackerBarScope.MEMORIZATION -> "EZBER KARTI · EZBERLER"
                }
                Text(
                    text = previewLabel,
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        letterSpacing = 1.0.sp,
                        color = Color.White
                    )
                )
            }
        }

        // 2.5 Bölüm Kapsamı Seçici: Tümü | Ana Sayfa | Kayıtlar | Ezberler (Önizlemenin altında)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Bölüm Seçimi",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier.testTag("subheading_tracker_bar_scope")
            )

            val scopeTrayShape = RoundedCornerShape(8.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(scopeTrayShape)
                    .background(Color(0xFFF1F5F9))
                    .border(BorderStroke(1.dp, Color(0xFFE2E8F0)), scopeTrayShape)
                    .padding(4.dp)
                    .testTag("tracker_bar_scope_selector"),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TrackerBarScope.entries.forEach { scopeItem ->
                    val isScopeSelected = selectedScope == scopeItem.id
                    val btnShape = RoundedCornerShape(6.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(btnShape)
                            .background(if (isScopeSelected) primaryColor else PureWhite)
                            .border(
                                border = BorderStroke(
                                    1.dp,
                                    if (isScopeSelected) primaryColor else Color(0xFFE2E8F0)
                                ),
                                shape = btnShape
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = if (isScopeSelected) PureWhite else primaryColor),
                                onClick = { selectedScope = scopeItem.id }
                            )
                            .padding(horizontal = 4.dp, vertical = 10.dp)
                            .testTag("tracker_bar_scope_${scopeItem.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = scopeItem.label,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isScopeSelected) PureWhite else OnSurfaceLight
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 3. Arapça ve Türkçe Arası Seçimi (Ayırıcı Çizgi / Takip Barı)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Arapça ve Türkçe Arası",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier.testTag("subheading_card_separator_mode")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val options = listOf(
                    Triple("divider", "Ayırıcı Çizgi", !isBarSelected),
                    Triple("bar", "Takip Barı", isBarSelected)
                )
                options.forEach { (modeId, label, selected) ->
                    val chipShape = RoundedCornerShape(6.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(chipShape)
                            .background(if (selected) primaryColor else PureWhite)
                            .border(
                                border = BorderStroke(1.dp, if (selected) primaryColor else Color(0xFFE2E8F0)),
                                shape = chipShape
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = if (selected) PureWhite else primaryColor),
                                onClick = { ElementVisibilityManager.setCardSeparatorMode(context, modeId, selectedScope) }
                            )
                            .padding(vertical = 11.dp, horizontal = 8.dp)
                            .testTag("card_separator_mode_$modeId"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) PureWhite else OnSurfaceLight
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 4. Alt Sekmeler: Stil | Renk
        val subTabs = listOf(
            Triple("style", "Stil", Icons.Default.Tune),
            Triple("color", "Renk", Icons.Default.Palette)
        )
        val trayShape = RoundedCornerShape(8.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(trayShape)
                .background(Color(0xFFF1F5F9))
                .border(BorderStroke(1.dp, Color(0xFFE2E8F0)), trayShape)
                .padding(4.dp)
                .testTag("tracker_bar_sub_tabs"),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            subTabs.forEach { (subId, label, icon) ->
                val isSelected = selectedSubTab == subId
                val subShape = RoundedCornerShape(6.dp)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(subShape)
                        .background(if (isSelected) primaryColor else PureWhite)
                        .border(
                            border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                            shape = subShape
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = if (isSelected) PureWhite else primaryColor),
                            onClick = { selectedSubTab = subId }
                        )
                        .padding(vertical = 9.dp)
                        .testTag("tracker_bar_subtab_$subId"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isSelected) PureWhite else primaryColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = label,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) PureWhite else OnSurfaceLight
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (selectedSubTab == "color") {
            // ================= RENK SEKMESİ (TÜMÜ / BAR / SAYAÇ + 8'Lİ STÜDYO RENK PALETİ) =================
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Takip Barı & Sayaç Rengi",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = OnSurfaceLight
                    ),
                    modifier = Modifier.testTag("subheading_tracker_bar_color")
                )

                val colorTargets = listOf(
                    "all" to "Tümü",
                    "bar" to "Bar",
                    "counter" to "Sayaç"
                )
                val targetTrayShape = RoundedCornerShape(8.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(targetTrayShape)
                        .background(Color(0xFFF1F5F9))
                        .border(BorderStroke(1.dp, Color(0xFFE2E8F0)), targetTrayShape)
                        .padding(4.dp)
                        .testTag("tracker_bar_color_target_selector"),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    colorTargets.forEach { (targetId, targetLabel) ->
                        val active = selectedColorTarget == targetId
                        val chipShape = RoundedCornerShape(6.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(chipShape)
                                .background(if (active) primaryColor else PureWhite)
                                .border(
                                    width = 1.dp,
                                    color = if (active) primaryColor else Color(0xFFE2E8F0),
                                    shape = chipShape
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = if (active) PureWhite else primaryColor),
                                    onClick = { selectedColorTarget = targetId }
                                )
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                                .testTag("tracker_bar_color_target_$targetId"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = targetLabel,
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (active) PureWhite else OnSurfaceLight
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                val activePickerColor = if (selectedColorTarget == "counter") {
                    previewCounterColor
                } else {
                    previewBarColor
                }

                StudioColorPickerPanel(
                    selectedColor = activePickerColor,
                    onColorSelected = { pickedColor ->
                        val hex = colorToHex6(pickedColor)
                        when (selectedColorTarget) {
                            "bar" -> ElementVisibilityManager.setTrackerBarColorId(context, hex, selectedScope)
                            "counter" -> ElementVisibilityManager.setTrackerCounterColorId(context, hex, selectedScope)
                            else -> ElementVisibilityManager.setTrackerBarAndCounterColorId(context, hex, selectedScope)
                        }
                    },
                    themeColor = primaryColor,
                    palettes = ClockColorPalettes.deskAndSleepPalettes,
                    showPaletteName = true,
                    showHexAndRgbInputs = true,
                    includeTransparentOptions = false
                )
            }
        } else {
            // ================= STİL SEKMESİ (4 KÖŞE DÜĞMESİ + 3 BOYUT DÜĞMESİ + SNAP SLIDER) =================
            // 1. Köşe Kavisi (4 Hazır Düğme: Kare | Hafif | Yuvarlak | Kapsül + SnapSlider)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Köşe Kavisi",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = OnSurfaceLight
                        ),
                        modifier = Modifier.testTag("subheading_tracker_bar_corner")
                    )
                    Text(
                        text = "${trackerBarCornerRadiusDp.roundToInt()} dp",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = primaryColor
                        ),
                        modifier = Modifier.testTag("tracker_bar_corner_value")
                    )
                }

                val cornerPresets = listOf(
                    0f to "Kare",
                    8f to "Hafif",
                    16f to "Yuvarlak",
                    28f to "Kapsül"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    cornerPresets.forEach { (presetRadius, label) ->
                        val isSelected = abs(trackerBarCornerRadiusDp - presetRadius) < 1.5f
                        val chipShape = RoundedCornerShape(6.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(chipShape)
                                .background(if (isSelected) primaryColor else PureWhite)
                                .border(
                                    border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                                    shape = chipShape
                                )
                                .clickable {
                                    ElementVisibilityManager.setTrackerBarCornerRadiusDp(context, presetRadius, selectedScope)
                                }
                                .padding(horizontal = 6.dp, vertical = 10.dp)
                                .testTag("tracker_bar_corner_preset_${presetRadius.toInt()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else OnSurfaceLight
                                )
                            )
                        }
                    }
                }

                SnapSlider(
                    value = trackerBarCornerRadiusDp,
                    onValueChange = { ElementVisibilityManager.setTrackerBarCornerRadiusDp(context, it, selectedScope) },
                    valueRange = 0f..28f,
                    snapPoint = 16f,
                    thumbColor = primaryColor,
                    activeTrackColor = primaryColor,
                    modifier = Modifier
                        .height(24.dp)
                        .testTag("tracker_bar_corner_slider")
                )
            }

            HorizontalDivider(color = primaryColor.copy(alpha = 0.10f), thickness = 1.dp)

            // 2. Bar Boyutu (3 Hazır Düğme: İnce | Orta | Geniş + Yükseklik & Genişlik SnapSlider)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Bar Boyutu",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = OnSurfaceLight
                        ),
                        modifier = Modifier.testTag("subheading_tracker_bar_size")
                    )
                    Text(
                        text = "${trackerBarHeightDp.roundToInt()} dp",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = primaryColor
                        ),
                        modifier = Modifier.testTag("tracker_bar_height_value")
                    )
                }

                val heightPresets = listOf(
                    Triple("ince", "İnce", 42f),
                    Triple("orta", "Orta", 56f),
                    Triple("genis", "Geniş", 68f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    heightPresets.forEach { (id, label, heightVal) ->
                        val isSelected = abs(trackerBarHeightDp - heightVal) < 2.5f
                        val chipShape = RoundedCornerShape(6.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(chipShape)
                                .background(if (isSelected) primaryColor else PureWhite)
                                .border(
                                    border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                                    shape = chipShape
                                )
                                .clickable {
                                    ElementVisibilityManager.setTrackerBarHeightDp(context, heightVal, selectedScope)
                                }
                                .padding(vertical = 10.dp)
                                .testTag("tracker_bar_size_$id"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else OnSurfaceLight
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                SnapSlider(
                    value = trackerBarHeightDp,
                    onValueChange = { ElementVisibilityManager.setTrackerBarHeightDp(context, it, selectedScope) },
                    valueRange = 36f..72f,
                    snapPoint = 56f,
                    thumbColor = primaryColor,
                    activeTrackColor = primaryColor,
                    modifier = Modifier
                        .height(24.dp)
                        .testTag("tracker_bar_height_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Bar Genişliği",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = OnSurfaceLight
                        ),
                        modifier = Modifier.testTag("subheading_tracker_bar_width")
                    )
                    Text(
                        text = "%${(trackerBarWidthFraction * 100f).roundToInt()}",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = primaryColor
                        ),
                        modifier = Modifier.testTag("tracker_bar_width_value")
                    )
                }
                SnapSlider(
                    value = trackerBarWidthFraction,
                    onValueChange = { ElementVisibilityManager.setTrackerBarWidthFraction(context, it, selectedScope) },
                    valueRange = 0.60f..1.0f,
                    snapPoint = 1.0f,
                    thumbColor = primaryColor,
                    activeTrackColor = primaryColor,
                    modifier = Modifier
                        .height(24.dp)
                        .testTag("tracker_bar_width_slider")
                )
            }

            HorizontalDivider(color = primaryColor.copy(alpha = 0.10f), thickness = 1.dp)

            // 3. Bar Opaklığı
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Bar Opaklığı",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = OnSurfaceLight
                        ),
                        modifier = Modifier.testTag("subheading_tracker_bar_opacity")
                    )
                    Text(
                        text = "%${(trackerBarAlpha * 100f).roundToInt()}",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = primaryColor
                        ),
                        modifier = Modifier.testTag("tracker_bar_opacity_value")
                    )
                }
                SnapSlider(
                    value = trackerBarAlpha,
                    onValueChange = { ElementVisibilityManager.setTrackerBarAlpha(context, it, selectedScope) },
                    valueRange = 0.15f..1.0f,
                    snapPoint = 1.0f,
                    thumbColor = primaryColor,
                    activeTrackColor = primaryColor,
                    modifier = Modifier
                        .height(24.dp)
                        .testTag("tracker_bar_alpha_slider")
                )
            }

            HorizontalDivider(color = primaryColor.copy(alpha = 0.10f), thickness = 1.dp)

            // 4. Bar İçi Etiket Anahtarı
            TrackerToggleRow(
                title = "Bar İçi Zaman Etiketini Göster",
                checked = showTrackerBarLabel,
                primaryColor = primaryColor,
                onCheckedChange = {
                    ElementVisibilityManager.setTrackerBarLabelVisible(context, it, selectedScope)
                },
                testTag = "tracker_bar_label_switch"
            )
        }

        HorizontalDivider(thickness = 1.dp, color = Color(0xFFE2E8F0))

        // 5. Sensörler ve Kulaklık
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Sensörler ve Kulaklık",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier.testTag("subheading_sensors_headset")
            )

            TrackerToggleRow(
                title = "Kartlarda Bluetooth Kulaklık Göstergesi",
                checked = showCardBluetooth,
                primaryColor = primaryColor,
                onCheckedChange = {
                    ElementVisibilityManager.setCardBluetoothVisible(context, it, selectedScope)
                },
                testTag = "tracker_sensor_bluetooth_switch"
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (btStatus.isConnected && showCardBluetooth) {
                                    primaryColor.copy(alpha = 0.12f)
                                } else {
                                    Color(0xFFF1F5F9)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (btStatus.isConnected) {
                                Icons.Default.BluetoothConnected
                            } else {
                                Icons.Default.Headphones
                            },
                            contentDescription = "Bluetooth Kulaklık Durumu",
                            tint = if (btStatus.isConnected && showCardBluetooth) {
                                primaryColor
                            } else {
                                Color(0xFF64748B)
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (btStatus.isConnected) {
                                btStatus.deviceName?.takeIf { it.isNotBlank() } ?: "Bluetooth Kulaklık Bağlı"
                            } else {
                                "Bluetooth Kulaklık Bağlı Değil"
                            },
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = OnSurfaceLight
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = when {
                                !showCardBluetooth ->
                                    "Kulaklık göstergesi ayardan kapalı"
                                btStatus.isConnected ->
                                    "Ses çıkışı algılandı · Kart üstü kulaklık rozeti aktif"
                                else ->
                                    "Kulaklık bağlandığında kartlarda otomatik görünür"
                            },
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 12.sp,
                                color = Color(0xFF64748B)
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackerToggleRow(
    title: String,
    checked: Boolean,
    primaryColor: Color,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { onCheckedChange(!checked) }
            )
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = OnSurfaceLight
            ),
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        )
        AppSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            activeColor = primaryColor,
            modifier = Modifier.testTag(testTag)
        )
    }
}
```

---

## 6. Durum & Tercih Yönetimi (`ElementVisibilityManager.kt` İlgili Tam Bölümler)

**Dosya:** `app/src/main/java/com/example/ui/screens/ElementVisibilityManager.kt`

```kotlin
enum class TrackerBarScope(val id: String, val label: String) {
    ALL("all", "Tümü"),
    HOME("home", "Ana Sayfa"),
    RECORDS("records", "Kayıtlar"),
    MEMORIZATION("memorization", "Ezberler")
}

data class TrackerBarSectionConfig(
    val cardSeparatorMode: String = "bar",
    val trackerBarColorId: String = "turuncu",
    val counterColorId: String = "turuncu",
    val trackerBarCornerRadiusDp: Float = 16f,
    val trackerBarHeightDp: Float = 56f,
    val trackerBarWidthFraction: Float = 1.0f,
    val trackerBarAlpha: Float = 1.0f,
    val showTrackerBarLabel: Boolean = true,
    val showCardBluetooth: Boolean = true
)
```

`ElementVisibilityManager` nesnesi içindeki state alanları ve metotlar:

```kotlin
    var showCardBluetooth by mutableStateOf(true)

    // Takip Barı & Ortak Renk Ayarları (Tümü / Ana Sayfa / Kayıtlar / Ezberler)
    var trackerConfigAll by mutableStateOf(TrackerBarSectionConfig())
    var trackerConfigHome by mutableStateOf(TrackerBarSectionConfig())
    var trackerConfigRecords by mutableStateOf(TrackerBarSectionConfig())
    var trackerConfigMemorization by mutableStateOf(TrackerBarSectionConfig())

    var cardSeparatorMode by mutableStateOf("bar")      // "bar" | "divider"
    var showCardTrackerBar by mutableStateOf(true)
    var trackerBarColorId by mutableStateOf("turuncu")
    var counterColorId by mutableStateOf("turuncu")
    var trackerBarCornerRadiusDp by mutableFloatStateOf(16f)
    var trackerBarHeightDp by mutableFloatStateOf(56f)
    var trackerBarWidthFraction by mutableFloatStateOf(1.0f)
    var trackerBarAlpha by mutableFloatStateOf(1.0f)
    var showTrackerBarLabel by mutableStateOf(true)

    fun getTrackerConfig(scope: String): TrackerBarSectionConfig = when (scope) {
        TrackerBarScope.HOME.id -> trackerConfigHome
        TrackerBarScope.RECORDS.id -> trackerConfigRecords
        TrackerBarScope.MEMORIZATION.id -> trackerConfigMemorization
        else -> trackerConfigAll
    }

    private fun syncLegacyTrackerFields(cfg: TrackerBarSectionConfig) {
        cardSeparatorMode = cfg.cardSeparatorMode
        showCardTrackerBar = (cfg.cardSeparatorMode == "bar")
        trackerBarColorId = cfg.trackerBarColorId
        counterColorId = cfg.counterColorId
        trackerBarCornerRadiusDp = cfg.trackerBarCornerRadiusDp
        trackerBarHeightDp = cfg.trackerBarHeightDp
        trackerBarWidthFraction = cfg.trackerBarWidthFraction
        trackerBarAlpha = cfg.trackerBarAlpha
        showTrackerBarLabel = cfg.showTrackerBarLabel
        showCardBluetooth = cfg.showCardBluetooth
    }
```

`load(context: Context)` içindeki okuma bloğu:

```kotlin
        val rawSeparatorMode = prefs.getString("card_separator_mode", "bar") ?: "bar"
        val loadedBarColor = prefs.getString("tracker_bar_color_id", "turuncu") ?: "turuncu"
        val loadedCounterColor = prefs.getString("tracker_counter_color_id", loadedBarColor) ?: loadedBarColor
        val loadedAll = TrackerBarSectionConfig(
            cardSeparatorMode = if (rawSeparatorMode == "divider") "divider" else "bar",
            trackerBarColorId = loadedBarColor,
            counterColorId = loadedCounterColor,
            trackerBarCornerRadiusDp = prefs.getFloat("tracker_bar_corner_radius_dp", 16f).coerceIn(0f, 28f),
            trackerBarHeightDp = prefs.getFloat("tracker_bar_height_dp", 56f).coerceIn(36f, 72f),
            trackerBarWidthFraction = prefs.getFloat("tracker_bar_width_fraction", 1.0f).coerceIn(0.60f, 1.0f),
            trackerBarAlpha = prefs.getFloat("tracker_bar_alpha", 1.0f).coerceIn(0.15f, 1.0f),
            showTrackerBarLabel = prefs.getBoolean("tracker_bar_show_label", true),
            showCardBluetooth = prefs.getBoolean("card_show_bluetooth", true)
        )
        trackerConfigAll = loadedAll
        syncLegacyTrackerFields(loadedAll)
        trackerConfigHome = loadSectionTrackerConfig(prefs, TrackerBarScope.HOME.id, loadedAll)
        trackerConfigRecords = loadSectionTrackerConfig(prefs, TrackerBarScope.RECORDS.id, loadedAll)
        trackerConfigMemorization = loadSectionTrackerConfig(prefs, TrackerBarScope.MEMORIZATION.id, loadedAll)
```

Kapsam bazlı okuma, yazma ve setter metotları:

```kotlin
    private fun loadSectionTrackerConfig(
        prefs: android.content.SharedPreferences,
        sectionId: String,
        fallback: TrackerBarSectionConfig
    ): TrackerBarSectionConfig {
        val prefix = "tracker_${sectionId}_"
        val rawSep = prefs.getString("${prefix}separator_mode", fallback.cardSeparatorMode) ?: fallback.cardSeparatorMode
        val hasCustomBarColor = prefs.contains("${prefix}color_id")
        val secBarColor = prefs.getString("${prefix}color_id", fallback.trackerBarColorId) ?: fallback.trackerBarColorId
        val secCounterFallback = if (hasCustomBarColor) secBarColor else fallback.counterColorId
        val secCounterColor = prefs.getString("${prefix}counter_color_id", secCounterFallback) ?: secCounterFallback
        return TrackerBarSectionConfig(
            cardSeparatorMode = if (rawSep == "divider") "divider" else "bar",
            trackerBarColorId = secBarColor,
            counterColorId = secCounterColor,
            trackerBarCornerRadiusDp = prefs.getFloat("${prefix}corner_radius_dp", fallback.trackerBarCornerRadiusDp).coerceIn(0f, 28f),
            trackerBarHeightDp = prefs.getFloat("${prefix}height_dp", fallback.trackerBarHeightDp).coerceIn(36f, 72f),
            trackerBarWidthFraction = prefs.getFloat("${prefix}width_fraction", fallback.trackerBarWidthFraction).coerceIn(0.60f, 1.0f),
            trackerBarAlpha = prefs.getFloat("${prefix}alpha", fallback.trackerBarAlpha).coerceIn(0.15f, 1.0f),
            showTrackerBarLabel = prefs.getBoolean("${prefix}show_label", fallback.showTrackerBarLabel),
            showCardBluetooth = prefs.getBoolean("${prefix}show_bluetooth", fallback.showCardBluetooth)
        )
    }

    private fun saveSectionTrackerToEditor(
        editor: android.content.SharedPreferences.Editor,
        sectionId: String,
        cfg: TrackerBarSectionConfig
    ) {
        val prefix = "tracker_${sectionId}_"
        editor
            .putString("${prefix}separator_mode", cfg.cardSeparatorMode)
            .putString("${prefix}color_id", cfg.trackerBarColorId)
            .putString("${prefix}counter_color_id", cfg.counterColorId)
            .putFloat("${prefix}corner_radius_dp", cfg.trackerBarCornerRadiusDp)
            .putFloat("${prefix}height_dp", cfg.trackerBarHeightDp)
            .putFloat("${prefix}width_fraction", cfg.trackerBarWidthFraction)
            .putFloat("${prefix}alpha", cfg.trackerBarAlpha)
            .putBoolean("${prefix}show_label", cfg.showTrackerBarLabel)
            .putBoolean("${prefix}show_bluetooth", cfg.showCardBluetooth)
    }

    private fun saveLegacyTrackerToEditor(
        editor: android.content.SharedPreferences.Editor,
        cfg: TrackerBarSectionConfig
    ) {
        editor
            .putString("card_separator_mode", cfg.cardSeparatorMode)
            .putBoolean("card_show_tracker_bar", cfg.cardSeparatorMode == "bar")
            .putString("tracker_bar_color_id", cfg.trackerBarColorId)
            .putString("tracker_counter_color_id", cfg.counterColorId)
            .putFloat("tracker_bar_corner_radius_dp", cfg.trackerBarCornerRadiusDp)
            .putFloat("tracker_bar_height_dp", cfg.trackerBarHeightDp)
            .putFloat("tracker_bar_width_fraction", cfg.trackerBarWidthFraction)
            .putFloat("tracker_bar_alpha", cfg.trackerBarAlpha)
            .putBoolean("tracker_bar_show_label", cfg.showTrackerBarLabel)
            .putBoolean("card_show_bluetooth", cfg.showCardBluetooth)
    }

    private fun updateTrackerConfig(
        context: Context,
        scope: String,
        transform: (TrackerBarSectionConfig) -> TrackerBarSectionConfig
    ) {
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        when (scope) {
            TrackerBarScope.HOME.id -> {
                val updated = transform(trackerConfigHome)
                trackerConfigHome = updated
                saveSectionTrackerToEditor(editor, TrackerBarScope.HOME.id, updated)
            }
            TrackerBarScope.RECORDS.id -> {
                val updated = transform(trackerConfigRecords)
                trackerConfigRecords = updated
                saveSectionTrackerToEditor(editor, TrackerBarScope.RECORDS.id, updated)
            }
            TrackerBarScope.MEMORIZATION.id -> {
                val updated = transform(trackerConfigMemorization)
                trackerConfigMemorization = updated
                saveSectionTrackerToEditor(editor, TrackerBarScope.MEMORIZATION.id, updated)
            }
            else -> {
                val updatedAll = transform(trackerConfigAll)
                val updatedHome = transform(trackerConfigHome)
                val updatedRecords = transform(trackerConfigRecords)
                val updatedMem = transform(trackerConfigMemorization)
                trackerConfigAll = updatedAll
                trackerConfigHome = updatedHome
                trackerConfigRecords = updatedRecords
                trackerConfigMemorization = updatedMem
                syncLegacyTrackerFields(updatedAll)
                saveLegacyTrackerToEditor(editor, updatedAll)
                saveSectionTrackerToEditor(editor, TrackerBarScope.HOME.id, updatedHome)
                saveSectionTrackerToEditor(editor, TrackerBarScope.RECORDS.id, updatedRecords)
                saveSectionTrackerToEditor(editor, TrackerBarScope.MEMORIZATION.id, updatedMem)
            }
        }
        editor.apply()
    }

    fun setCardBluetoothVisible(
        context: Context,
        visible: Boolean,
        scope: String = TrackerBarScope.ALL.id
    ) {
        updateTrackerConfig(context, scope) { it.copy(showCardBluetooth = visible) }
    }

    fun setCardSeparatorMode(
        context: Context,
        mode: String,
        scope: String = TrackerBarScope.ALL.id
    ) {
        val normalized = if (mode == "divider") "divider" else "bar"
        updateTrackerConfig(context, scope) { it.copy(cardSeparatorMode = normalized) }
    }

    fun setCardTrackerBarVisible(
        context: Context,
        visible: Boolean,
        scope: String = TrackerBarScope.ALL.id
    ) {
        val normalized = if (visible) "bar" else "divider"
        updateTrackerConfig(context, scope) { it.copy(cardSeparatorMode = normalized) }
    }

    fun setTrackerBarColorId(
        context: Context,
        colorId: String,
        scope: String = TrackerBarScope.ALL.id
    ) {
        updateTrackerConfig(context, scope) { it.copy(trackerBarColorId = colorId) }
    }

    fun setTrackerCounterColorId(
        context: Context,
        colorId: String,
        scope: String = TrackerBarScope.ALL.id
    ) {
        updateTrackerConfig(context, scope) { it.copy(counterColorId = colorId) }
    }

    fun setTrackerBarAndCounterColorId(
        context: Context,
        colorId: String,
        scope: String = TrackerBarScope.ALL.id
    ) {
        updateTrackerConfig(context, scope) {
            it.copy(trackerBarColorId = colorId, counterColorId = colorId)
        }
    }

    fun setTrackerBarCornerRadiusDp(
        context: Context,
        radiusDp: Float,
        scope: String = TrackerBarScope.ALL.id
    ) {
        val clamped = radiusDp.coerceIn(0f, 28f)
        updateTrackerConfig(context, scope) { it.copy(trackerBarCornerRadiusDp = clamped) }
    }

    fun setTrackerBarHeightDp(
        context: Context,
        heightDp: Float,
        scope: String = TrackerBarScope.ALL.id
    ) {
        val clamped = heightDp.coerceIn(36f, 72f)
        updateTrackerConfig(context, scope) { it.copy(trackerBarHeightDp = clamped) }
    }

    fun setTrackerBarWidthFraction(
        context: Context,
        widthFraction: Float,
        scope: String = TrackerBarScope.ALL.id
    ) {
        val clamped = widthFraction.coerceIn(0.60f, 1.0f)
        updateTrackerConfig(context, scope) { it.copy(trackerBarWidthFraction = clamped) }
    }

    fun setTrackerBarAlpha(
        context: Context,
        alpha: Float,
        scope: String = TrackerBarScope.ALL.id
    ) {
        val clamped = alpha.coerceIn(0.15f, 1.0f)
        updateTrackerConfig(context, scope) { it.copy(trackerBarAlpha = clamped) }
    }

    fun setTrackerBarLabelVisible(
        context: Context,
        visible: Boolean,
        scope: String = TrackerBarScope.ALL.id
    ) {
        updateTrackerConfig(context, scope) { it.copy(showTrackerBarLabel = visible) }
    }

    fun resetTrackerBarDefaults(
        context: Context,
        scope: String = TrackerBarScope.ALL.id
    ) {
        updateTrackerConfig(context, scope) { TrackerBarSectionConfig() }
    }
```

---

## 7. Ayarlar Menüsü ve Detay Sayfası Bağlantısı

### A) `SettingsScreen.kt` (Kategori Tanımı)
```kotlin
    SettingCategory(
        id = "tracking_bar_sensors",
        title = "Takip Barı ve Sensörler",
        icon = Icons.Filled.Sensors
    ),
```

### B) `SettingDetailScreen.kt` (Alt Sayfa Yönlendirmesi)
```kotlin
                "tracking_bar_sensors" -> {
                    item {
                        TrackerBarSettingsContent(
                            primaryColor = primaryColor
                        )
                    }
                }
```

### C) `MainActivity.kt` (`onCreate` içinde yükleme)
```kotlin
com.example.ui.screens.ElementVisibilityManager.load(this)
```

---

## 8. Kart Ekranları Entegrasyonu (`HomeScreen.kt` ve `CategoryScreens.kt`)

### A) `HomeScreen.kt` (Ana Sayfa Full Kart / Full Tuval)

Üst bağlama (VerticalPager öncesinde):
```kotlin
        val homeCtx = LocalContext.current
        LaunchedEffect(Unit) {
            TrackerSessionManager.ensureLoaded(homeCtx)
        }
        val btStatus = rememberBluetoothHeadsetStatus()
        val themeColor = MaterialTheme.colorScheme.primary
        val homeTrackerConfig = ElementVisibilityManager.getTrackerConfig(TrackerBarScope.HOME.id)
        val isBarSeparatorMode = homeTrackerConfig.cardSeparatorMode == "bar"
        val trackerBarColor = TrackerSessionManager.resolveBarColor(
            homeTrackerConfig.trackerBarColorId,
            themeColor
        )
        val cardCounterColor = TrackerSessionManager.resolveBarColor(
            homeTrackerConfig.counterColorId,
            themeColor
        )
        val trackerBarCornerRadiusDp = homeTrackerConfig.trackerBarCornerRadiusDp
        val trackerBarHeightDp = homeTrackerConfig.trackerBarHeightDp
        val trackerBarWidthFraction = homeTrackerConfig.trackerBarWidthFraction
        val trackerBarAlpha = homeTrackerConfig.trackerBarAlpha
        val showTrackerBarLabel = homeTrackerConfig.showTrackerBarLabel
        val showCardBluetooth = homeTrackerConfig.showCardBluetooth
```

**1. Görünüm (`activeFullCardStyle == "style_1"`) içinde:**
- Sağ üst Bluetooth göstergesi:
```kotlin
val showTopBt = showCardBluetooth && btStatus.isConnected
if (showTopBt) {
    CardBluetoothIndicator(
        bluetoothStatus = btStatus,
        visible = true,
        compact = isLandscape,
        modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(end = 2.dp, top = 2.dp)
    )
}
```
- Arapça ve Türkçe arası:
```kotlin
if (isBarSeparatorMode) {
    if (hasArabicText) {
        Spacer(modifier = Modifier.height(cardVerticalSpacing))
    }
    TrackerStatusHeaderPanel(
        showTrackerBar = true,
        trackerBarColor = trackerBarColor,
        trackerBarCornerRadiusDp = trackerBarCornerRadiusDp,
        trackerBarHeightDp = trackerBarHeightDp,
        trackerBarWidthFraction = trackerBarWidthFraction,
        trackerBarAlpha = trackerBarAlpha,
        showTrackerBarLabel = showTrackerBarLabel,
        showBluetooth = false,
        bluetoothStatus = btStatus,
        compact = isLandscape,
        modifier = Modifier.testTag("full_kart_status_panel_$cardNumber")
    )
    if (hasTurkishText) {
        Spacer(modifier = Modifier.height(cardVerticalSpacing))
    }
} else if (hasArabicText && hasTurkishText) {
    Spacer(modifier = Modifier.height(cardVerticalSpacing))
    CardGlassHorizontalDivider()
    Spacer(modifier = Modifier.height(cardVerticalSpacing))
}
```
- Sol alt sayaç numarası rengi: `color = cardCounterColor`

**2. Görünüm (`else` - Editoryal Düzen) içinde:**
- Sağ üst BT göstergesi:
```kotlin
if (showCardBluetooth && btStatus.isConnected) {
    CardBluetoothIndicator(
        bluetoothStatus = btStatus,
        visible = true,
        compact = isLandscape,
        modifier = Modifier.padding(top = 4.dp)
    )
}
```
- Sol üst sayaç numarası rengi: `color = cardCounterColor`
- Arapça ve Türkçe arası:
```kotlin
if (isBarSeparatorMode) {
    Spacer(modifier = Modifier.height(10.dp))
    TrackerStatusHeaderPanel(
        showTrackerBar = true,
        trackerBarColor = trackerBarColor,
        trackerBarCornerRadiusDp = trackerBarCornerRadiusDp,
        trackerBarHeightDp = trackerBarHeightDp,
        trackerBarWidthFraction = trackerBarWidthFraction,
        trackerBarAlpha = trackerBarAlpha,
        showTrackerBarLabel = showTrackerBarLabel,
        showBluetooth = false,
        bluetoothStatus = btStatus,
        compact = isLandscape,
        modifier = Modifier
            .padding(vertical = 2.dp)
            .testTag("full_kart_status_panel_$cardNumber")
    )
    Spacer(modifier = Modifier.weight(1f))
} else {
    Spacer(modifier = Modifier.weight(0.5f))
    if (cleanArabic.text.isNotEmpty() && ElementVisibilityManager.showFullArabicText &&
        cleanTurkish.isNotEmpty() && ElementVisibilityManager.showFullTurkishMeaning
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            CardGlassHorizontalDivider()
        }
    }
    Spacer(modifier = Modifier.weight(0.5f))
}
```

### B) `CategoryScreens.kt` (Kayıtlarım ve Ezberlerim Full Kart / Full Tuval)

`VerticalPager` öncesinde kapsam seçimi ve renk çözümü:
```kotlin
                val catTrackerCtx = LocalContext.current
                LaunchedEffect(Unit) {
                    com.example.util.TrackerSessionManager.ensureLoaded(catTrackerCtx)
                }
                val btStatus = com.example.util.rememberBluetoothHeadsetStatus()
                val trackerScope = if (categoryType == "memorization") {
                    TrackerBarScope.MEMORIZATION.id
                } else {
                    TrackerBarScope.RECORDS.id
                }
                val catTrackerConfig = ElementVisibilityManager.getTrackerConfig(trackerScope)
                val isBarSeparatorMode = catTrackerConfig.cardSeparatorMode == "bar"
                val trackerBarColor = com.example.util.TrackerSessionManager.resolveBarColor(
                    catTrackerConfig.trackerBarColorId,
                    themeColor
                )
                val cardCounterColor = com.example.util.TrackerSessionManager.resolveBarColor(
                    catTrackerConfig.counterColorId,
                    themeColor
                )
                val trackerBarCornerRadiusDp = catTrackerConfig.trackerBarCornerRadiusDp
                val trackerBarHeightDp = catTrackerConfig.trackerBarHeightDp
                val trackerBarWidthFraction = catTrackerConfig.trackerBarWidthFraction
                val trackerBarAlpha = catTrackerConfig.trackerBarAlpha
                val showTrackerBarLabel = catTrackerConfig.showTrackerBarLabel
                val showCardBluetooth = catTrackerConfig.showCardBluetooth
```
`style_1` ve `style_2` içinde `HomeScreen.kt` ile birebir aynı şekilde `CardBluetoothIndicator`, `TrackerStatusHeaderPanel`, `CardGlassHorizontalDivider` ve `color = cardCounterColor` kullanılır.

---

## 9. Yardımcı Bileşenler ve Renk Paletleri (Diğer Projede Yoksa Ekleyin)

### 9.1 `app/src/main/java/com/example/util/ClockColorPalettes.kt`
```kotlin
package com.example.util

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CardCounterOrange
import com.example.ui.theme.HighlightPalette2Colors
import com.example.ui.theme.StudioPalette
import com.example.ui.theme.StudioPalettes

object ClockColorPalettes {
    val deskAndSleepPalette1 = StudioPalette(
        id = 1,
        name = "Bar & Vurgu",
        colors = listOf(
            Color(0xFFFFFFFF),
            Color(0xFF000000),
            Color(0xFFF6CE3E),
            Color(0xFFFF4E36),
            Color(0xFF3B82F6),
            Color(0xFF10B981),
            CardCounterOrange,
            Color(0xFF8B5CF6),
            Color(0xFFEF4444),
            Color(0xFFF59E0B),
            HighlightPalette2Colors[0],
            HighlightPalette2Colors[1],
            HighlightPalette2Colors[2],
            HighlightPalette2Colors[3],
            HighlightPalette2Colors[4],
            HighlightPalette2Colors[5],
            HighlightPalette2Colors[6],
            Color(0xFF0284C7),
            Color(0xFF06B6D4),
            Color(0xFF64748B)
        )
    )

    val deskAndSleepPalettes: List<StudioPalette> = listOf(
        deskAndSleepPalette1,
        StudioPalettes.Palette2,
        StudioPalettes.Palette3,
        StudioPalettes.Palette4,
        StudioPalettes.Palette5,
        StudioPalettes.Palette6,
        StudioPalettes.Palette7,
        StudioPalettes.Palette8
    )
}
```

### 9.2 `app/src/main/java/com/example/ui/theme/StudioColorPickerPanel.kt`
```kotlin
package com.example.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StudioColorPickerPanel(
    selectedColor: Color,
    onColorSelected: (Color) -> Unit,
    themeColor: Color,
    modifier: Modifier = Modifier,
    palettes: List<StudioPalette> = StudioPalettes.allPalettes,
    initialPaletteIndex: Int = 0,
    showPaletteName: Boolean = true,
    showHexAndRgbInputs: Boolean = true,
    includeTransparentOptions: Boolean = true,
    paletteCubeSize: Dp = 22.dp,
    colorCubeHeight: Dp = 28.dp,
    labelColor: Color = Color(0xFF64748B),
    inputTextColor: Color = Color(0xFF0F172A),
    inputContainerColor: Color = Color(0xFFF8FAFC),
    neutralBg: Color = Color(0xFFF1F5F9),
    neutralBorder: Color = Color(0xFFCBD5E1),
    neutralText: Color = Color(0xFF334155),
    fontFamily: FontFamily = FontFamily.Default
) {
    val effectivePalettes = palettes.ifEmpty { StudioPalettes.allPalettes }
    var selectedPaletteIndex by remember(effectivePalettes) {
        mutableIntStateOf(initialPaletteIndex.coerceIn(0, effectivePalettes.lastIndex))
    }
    val currentPalette = effectivePalettes.getOrNull(selectedPaletteIndex) ?: effectivePalettes.first()

    var hexInputText by remember { mutableStateOf(colorToHex6(selectedColor)) }
    LaunchedEffect(selectedColor) { hexInputText = colorToHex6(selectedColor) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (showPaletteName) Arrangement.SpaceBetween else Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showPaletteName) {
                Text(
                    text = currentPalette.name,
                    fontFamily = fontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = labelColor
                )
            }
            PaletteSelectorCubes(
                selectedPalette = selectedPaletteIndex,
                onPaletteSelected = { selectedPaletteIndex = it },
                themeColor = themeColor,
                paletteCount = effectivePalettes.size,
                cubeSize = paletteCubeSize,
                fontFamily = fontFamily,
                unselectedBg = neutralBg,
                unselectedBorder = neutralBorder,
                unselectedText = neutralText
            )
        }

        StudioColorCubes(
            palette = currentPalette.colors,
            selectedColor = selectedColor,
            onColorSelected = onColorSelected,
            themeColor = themeColor,
            cubeHeight = colorCubeHeight,
            includeTransparentOptions = includeTransparentOptions
        )

        if (showHexAndRgbInputs) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompactHexInputBox(
                    value = hexInputText,
                    activeColorPreview = selectedColor,
                    themeColor = themeColor,
                    onValueChange = { newHex ->
                        hexInputText = newHex
                        val clean = newHex.trim().removePrefix("#")
                        if (clean.length == 6 || clean.length == 8) {
                            parseHexColorOrNull("#$clean")?.let(onColorSelected)
                        }
                    },
                    onApply = { parseHexColorOrNull(hexInputText)?.let(onColorSelected) },
                    labelColor = labelColor,
                    textColor = inputTextColor,
                    containerColor = inputContainerColor,
                    swatchBorderColor = neutralBorder,
                    fontFamily = fontFamily,
                    modifier = Modifier.weight(1.35f)
                )

                CompactRgbChannelBox(
                    channelName = "R",
                    value = (selectedColor.red * 255f).toInt().coerceIn(0, 255),
                    accentColor = Color(0xFFEF4444),
                    onValueChange = { r ->
                        onColorSelected(Color(r / 255f, selectedColor.green, selectedColor.blue, selectedColor.alpha))
                    },
                    textColor = inputTextColor,
                    containerColor = inputContainerColor,
                    fontFamily = fontFamily,
                    modifier = Modifier.weight(0.85f)
                )
                CompactRgbChannelBox(
                    channelName = "G",
                    value = (selectedColor.green * 255f).toInt().coerceIn(0, 255),
                    accentColor = Color(0xFF22C55E),
                    onValueChange = { g ->
                        onColorSelected(Color(selectedColor.red, g / 255f, selectedColor.blue, selectedColor.alpha))
                    },
                    textColor = inputTextColor,
                    containerColor = inputContainerColor,
                    fontFamily = fontFamily,
                    modifier = Modifier.weight(0.85f)
                )
                CompactRgbChannelBox(
                    channelName = "B",
                    value = (selectedColor.blue * 255f).toInt().coerceIn(0, 255),
                    accentColor = Color(0xFF3B82F6),
                    onValueChange = { b ->
                        onColorSelected(Color(selectedColor.red, selectedColor.green, b / 255f, selectedColor.alpha))
                    },
                    textColor = inputTextColor,
                    containerColor = inputContainerColor,
                    fontFamily = fontFamily,
                    modifier = Modifier.weight(0.85f)
                )
            }
        }
    }
}

@Composable
private fun CompactHexInputBox(
    value: String,
    activeColorPreview: Color,
    themeColor: Color,
    onValueChange: (String) -> Unit,
    onApply: () -> Unit,
    labelColor: Color,
    textColor: Color,
    containerColor: Color,
    swatchBorderColor: Color,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("HEX:", fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = labelColor)
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(activeColorPreview)
                    .border(1.dp, swatchBorderColor, CircleShape)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(containerColor)
                    .border(1.dp, themeColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    cursorBrush = SolidColor(themeColor),
                    textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = textColor),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    modifier = Modifier.fillMaxWidth().testTag("studio_hex_input")
                )
            }
            Surface(
                onClick = onApply,
                shape = RoundedCornerShape(8.dp),
                color = themeColor,
                shadowElevation = 1.dp,
                modifier = Modifier.height(32.dp).testTag("studio_hex_apply_btn")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                    Text("Uygula", fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun CompactRgbChannelBox(
    channelName: String,
    value: Int,
    accentColor: Color,
    onValueChange: (Int) -> Unit,
    textColor: Color,
    containerColor: Color,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier
) {
    var textValue by remember(value) { mutableStateOf(value.toString()) }
    Column(modifier = modifier) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text(channelName, fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = accentColor)
        }
        Spacer(modifier = Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(containerColor)
                .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            BasicTextField(
                value = textValue,
                onValueChange = { newStr ->
                    val filtered = newStr.filter { it.isDigit() }.take(3)
                    textValue = filtered
                    filtered.toIntOrNull()?.let { onValueChange(it.coerceIn(0, 255)) }
                },
                singleLine = true,
                cursorBrush = SolidColor(accentColor),
                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center, color = textColor),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth().testTag("studio_rgb_$channelName")
            )
        }
    }
}

fun colorToHex6(color: Color): String {
    val argb = color.toArgb()
    return String.format("#%06X", 0xFFFFFF and argb)
}

fun parseHexColorOrNull(raw: String): Color? {
    val clean = raw.trim().removePrefix("#")
    if (clean.length != 6 && clean.length != 8) return null
    return try {
        Color(android.graphics.Color.parseColor("#$clean"))
    } catch (_: Exception) {
        null
    }
}
```

### 9.3 `app/src/main/java/com/example/ui/theme/StudioPalettes.kt`
```kotlin
package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

data class StudioPalette(
    val id: Int,
    val name: String,
    val colors: List<Color>
)

object StudioPalettes {
    val Palette1 = StudioPalette(
        id = 1,
        name = "Klasik",
        colors = listOf(
            Color(0xFFFFFFFF), Color(0xFF000000), Color(0xFF008751), Color(0xFFD32F2F), Color(0xFFFFD700),
            Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF64748B), Color(0xFFD2D6D7), Color(0xFF0284C7),
            Color(0xFF38BDF8), Color(0xFF06B6D4), Color(0xFF10B981), Color(0xFF84CC16), Color(0xFFEAB308),
            Color(0xFFF97316), Color(0xFFEF4444), Color(0x00FFFFFF), Color(0x0DFFFFFF), Color(0x40FFFFFF)
        )
    )

    val Palette2 = StudioPalette(
        id = 2,
        name = "Canlı & Vurgu",
        colors = listOf(
            Color(0xFF0A192F), Color(0xFF59057B), Color(0xFFAB0E86), Color(0xFFBB2253), Color(0xFFE63946),
            Color(0xFFE01171), Color(0xFFFF007F), Color(0xFF008751), Color(0xFFD32F2F), Color(0xFFFFD500),
            Color(0xFFD4AF37), Color(0xFFFFB300), Color(0xFFE5B869), Color(0xFFC4F226), Color(0xFF00E5FF),
            Color(0xFF0077B6), Color(0xFF8B5CF6), Color(0xFFFF2A85), Color(0xFFFF4E36), Color(0xFFFF6D00)
        )
    )

    val Palette3 = StudioPalette(
        id = 3,
        name = "Pastel & Doğa",
        colors = listOf(
            Color(0xFFE65100), Color(0xFFE9C46A), Color(0xFFB85042), Color(0xFF7986CB), Color(0xFFBA68C8),
            Color(0xFFFF8A80), Color(0xFFFFD180), Color(0xFF6D597A), Color(0xFF8B9D83), Color(0xFFB5C99A),
            Color(0xFF8B3A6C), Color(0xFFC77D9E), Color(0xFF5D7A9E), Color(0xFF8BA4BE), Color(0xFF78909C),
            Color(0xFFC86432), Color(0xFFE8985E), Color(0xFF795548), Color(0xFFA1887F), Color(0xFFD7CCC8)
        )
    )

    val Palette4 = StudioPalette(
        id = 4,
        name = "Açık & Zemin",
        colors = listOf(
            Color(0xFFFFFFFF), Color(0xFFF5E6CA), Color(0xFFBAE6FD), Color(0xFFA7F3D0), Color(0xFFFECDD3),
            Color(0xFFFDE68A), Color(0xFFDDD6FE), Color(0xFFC7D2FE), Color(0xFFCBD5E1), Color(0xFFD9F99D),
            Color(0xFF14B8A6), Color(0xFF0284C7), Color(0xFFEAB308), Color(0xFFF43F5E), Color(0xFFA855F7),
            Color(0xFFFB923C), Color(0xFF22C55E), Color(0xFFD6DFE8), Color(0xFFE0FAFF), Color(0xFFF3E5F5)
        )
    )

    val Palette5 = StudioPalette(
        id = 5,
        name = "Metal & Antrasit",
        colors = listOf(
            Color(0xFF121212), Color(0xFF1E293B), Color(0xFF334155), Color(0xFF475569), Color(0xFF64748B),
            Color(0xFF94A3B8), Color(0xFF1E1B4B), Color(0xFF311B92), Color(0xFF0F172A), Color(0xFF1E3A8A),
            Color(0xFF4C0519), Color(0xFF881337), Color(0xFFBE123C), Color(0xFF064E3B), Color(0xFF047857),
            Color(0xFF155E75), Color(0xFF0E7490), Color(0xFF232B32), Color(0xFF343B42), Color(0xFF1B1D22)
        )
    )

    val Palette6 = StudioPalette(
        id = 6,
        name = "Vurgu & Neon",
        colors = listOf(
            Color(0xFFFDFF00), Color(0xFFFF5F00), Color(0xFFB026FF), Color(0xFFFF3CAC), Color(0xFFFF0055),
            Color(0xFF00E5FF), Color(0xFFA8FF35), Color(0xFFF44336), Color(0xFFFFC107), Color(0xFF00897B),
            Color(0xFFFF9800), Color(0xFF4CAF50), Color(0xFF6574C4), Color(0xFFE91E63), Color(0xFFFFE500),
            Color(0xFF00E676), Color(0xFF7C4DFF), Color(0xFFFF1744), Color(0xFF18FFFF), Color(0xFFFFC400)
        )
    )

    val Palette7 = StudioPalette(
        id = 7,
        name = "Sosyal & Özel",
        colors = listOf(
            Color(0xFF075E55), Color(0xFF26D367), Color(0xFF128C7F), Color(0xFFECE5DD), Color(0xFF742092),
            Color(0xFFCA58BA), Color(0xFFFFB703), Color(0xFF1878F3), Color(0xFF0088CC), Color(0xFFE1306C),
            Color(0xFF833AB4), Color(0xFFFF7C4F), Color(0xFF9D1242), Color(0xFFC74459), Color(0xFF00F2FE),
            Color(0xFFFF0050), Color(0xFF79CE67), Color(0xFF4167B2), Color(0xFF5890FF), Color(0xFFC2DD6C)
        )
    )

    val Palette8 = StudioPalette(
        id = 8,
        name = "Doğa & Mars",
        colors = listOf(
            Color(0xFF2E1C14), Color(0xFF5C3D2E), Color(0xFF8D5B4C), Color(0xFFD4A373), Color(0xFF051923),
            Color(0xFF005F73), Color(0xFF0A9396), Color(0xFF94D2BD), Color(0xFF2D6A4F), Color(0xFF52B788),
            Color(0xFF370617), Color(0xFF9D0208), Color(0xFFD00000), Color(0xFFDC2F02), Color(0xFFE85D04),
            Color(0xFFF48C06), Color(0xFF591C49), Color(0xFF6A040F), Color(0xFF2B0927), Color(0xFF3D1308)
        )
    )

    val allPalettes = listOf(
        Palette1, Palette2, Palette3, Palette4,
        Palette5, Palette6, Palette7, Palette8
    )
}

@Composable
fun PaletteSelectorCubes(
    selectedPalette: Int,
    onPaletteSelected: (Int) -> Unit,
    themeColor: Color,
    modifier: Modifier = Modifier,
    paletteCount: Int = StudioPalettes.allPalettes.size,
    cubeSize: Dp = 26.dp,
    fontFamily: FontFamily = FontFamily.Default,
    unselectedBg: Color = Color(0xFFF1F5F9),
    unselectedBorder: Color = Color(0xFFCBD5E1),
    unselectedText: Color = Color(0xFF334155)
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (index in 0 until paletteCount) {
            val isSelected = selectedPalette == index
            Box(
                modifier = Modifier
                    .size(cubeSize)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) themeColor else unselectedBg)
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) themeColor else unselectedBorder,
                        shape = RoundedCornerShape(6.dp)
                    )
                    .clickable { onPaletteSelected(index) }
                    .testTag("studio_palette_cube_$index"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${index + 1}",
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (cubeSize < 22.dp) 9.sp else 12.sp,
                    color = if (isSelected) Color.White else unselectedText
                )
            }
        }
    }
}

@Composable
fun StudioColorCubes(
    palette: List<Color>,
    selectedColor: Color?,
    onColorSelected: (Color) -> Unit,
    themeColor: Color,
    modifier: Modifier = Modifier,
    cubeHeight: Dp = 28.dp,
    shapeRadius: Dp = 6.dp,
    includeTransparentOptions: Boolean = true
) {
    val displayColors = if (includeTransparentOptions) palette else palette.filter { it.alpha >= 0.9f }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        displayColors.take(20).chunked(10).forEachIndexed { rowIdx, rowColors ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                rowColors.forEachIndexed { colIdx, col ->
                    val globalIdx = rowIdx * 10 + colIdx
                    val isGlass = col.alpha < 0.9f
                    val isSel = selectedColor != null &&
                        abs(col.red - selectedColor.red) < 0.02f &&
                        abs(col.green - selectedColor.green) < 0.02f &&
                        abs(col.blue - selectedColor.blue) < 0.02f &&
                        abs(col.alpha - selectedColor.alpha) < 0.04f
                    val darkness = 1 - (0.299 * col.red + 0.587 * col.green + 0.114 * col.blue)
                    val isDark = darkness >= 0.5

                    Surface(
                        onClick = { onColorSelected(col) },
                        shape = RoundedCornerShape(shapeRadius),
                        color = if (isGlass) Color(0xFF1E293B) else col,
                        border = BorderStroke(
                            width = if (isSel) 2.5.dp else 1.dp,
                            color = if (isSel) themeColor else if (isGlass) Color(0xFF38BDF8) else Color(0xFFCBD5E1)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(cubeHeight)
                            .shadow(if (isSel) 2.dp else 0.dp, RoundedCornerShape(shapeRadius))
                            .testTag("studio_color_cube_$globalIdx")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(col),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isGlass) {
                                Text("✦", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            if (isSel) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Seçili",
                                    tint = if (!isGlass && !isDark) Color(0xFF0F172A) else Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
```

### 9.4 `app/src/main/java/com/example/ui/components/SnapSlider.kt`
```kotlin
package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import kotlin.math.abs

@Composable
fun SnapSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    snapPoint: Float? = null,
    snapThresholdFraction: Float = 0.035f,
    thumbColor: Color,
    activeTrackColor: Color,
    inactiveTrackColor: Color = activeTrackColor.copy(alpha = 0.18f),
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val start = valueRange.start
    val end = valueRange.endInclusive
    val span = (end - start).coerceAtLeast(0.0001f)
    var wasSnapped by remember { mutableFloatStateOf(Float.NaN) }

    fun mapOffsetToValue(xPx: Float, widthPx: Float, thumbRadiusPx: Float): Float {
        val usableWidth = (widthPx - thumbRadiusPx * 2f).coerceAtLeast(1f)
        val fraction = ((xPx - thumbRadiusPx) / usableWidth).coerceIn(0f, 1f)
        var raw = start + fraction * span
        if (snapPoint != null && snapPoint in start..end) {
            val snapFraction = (snapPoint - start) / span
            if (abs(fraction - snapFraction) <= snapThresholdFraction) {
                raw = snapPoint
                if (wasSnapped != snapPoint) {
                    wasSnapped = snapPoint
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            } else {
                wasSnapped = Float.NaN
            }
        }
        return raw.coerceIn(start, end)
    }

    val density = LocalDensity.current
    val thumbRadiusPx = with(density) { 9.dp.toPx() }
    val trackHeightPx = with(density) { 4.dp.toPx() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp),
        contentAlignment = Alignment.Center
    ) {
        val fraction = ((value - start) / span).coerceIn(0f, 1f)

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .pointerInput(start, end, snapPoint) {
                    detectTapGestures { offset ->
                        currentOnValueChange(mapOffsetToValue(offset.x, size.width.toFloat(), thumbRadiusPx))
                    }
                }
                .pointerInput(start, end, snapPoint) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            currentOnValueChange(mapOffsetToValue(offset.x, size.width.toFloat(), thumbRadiusPx))
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            currentOnValueChange(mapOffsetToValue(change.position.x, size.width.toFloat(), thumbRadiusPx))
                        }
                    )
                }
        ) {
            val usableW = (size.width - thumbRadiusPx * 2f).coerceAtLeast(1f)
            val centerY = size.height / 2f
            val thumbX = thumbRadiusPx + usableW * fraction

            drawRoundRect(
                color = inactiveTrackColor,
                topLeft = Offset(thumbRadiusPx, centerY - trackHeightPx / 2f),
                size = Size(usableW, trackHeightPx),
                cornerRadius = CornerRadius(trackHeightPx / 2f, trackHeightPx / 2f)
            )
            drawRoundRect(
                color = activeTrackColor,
                topLeft = Offset(thumbRadiusPx, centerY - trackHeightPx / 2f),
                size = Size((thumbX - thumbRadiusPx).coerceAtLeast(0f), trackHeightPx),
                cornerRadius = CornerRadius(trackHeightPx / 2f, trackHeightPx / 2f)
            )

            if (snapPoint != null && snapPoint in start..end) {
                val snapF = ((snapPoint - start) / span).coerceIn(0f, 1f)
                val snapX = thumbRadiusPx + usableW * snapF
                drawCircle(
                    color = thumbColor.copy(alpha = 0.55f),
                    radius = trackHeightPx * 0.72f,
                    center = Offset(snapX, centerY)
                )
            }

            drawCircle(
                color = Color.White,
                radius = thumbRadiusPx + 1.5f,
                center = Offset(thumbX, centerY)
            )
            drawCircle(
                color = thumbColor,
                radius = thumbRadiusPx,
                center = Offset(thumbX, centerY)
            )
        }
    }
}
```

### 9.5 `app/src/main/java/com/example/ui/components/AppSwitch.kt`
```kotlin
package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

@Composable
fun AppSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    inactiveTrackColor: Color = Color(0xFFE2E4EB),
    thumbColor: Color = Color.White,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }

    val trackColor by animateColorAsState(
        targetValue = if (checked) activeColor else inactiveTrackColor,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "switchTrackColor"
    )

    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.1.dp else 0.dp,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "switchThumbOffset"
    )

    Box(
        modifier = modifier
            .size(width = 54.dp, height = 48.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = { onCheckedChange(!checked) }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 50.dp, height = 28.dp)
                .clip(CircleShape)
                .background(trackColor),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.5.dp)
                    .offset { IntOffset(thumbOffset.roundToPx(), 0) }
                    .size(20.9.dp)
                    .clip(CircleShape)
                    .background(thumbColor)
            )
        }
    }
}
```

### 9.6 `app/src/main/java/com/example/util/AppHaptics.kt`
```kotlin
package com.example.util

import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

object AppHaptics {
    fun performClick(view: View?, haptic: HapticFeedback? = null) {
        try {
            if (view != null) {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            } else {
                haptic?.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        } catch (_: Exception) {}
    }

    fun performTick(view: View?, haptic: HapticFeedback? = null) {
        try {
            if (view != null) {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            } else {
                haptic?.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        } catch (_: Exception) {}
    }

    fun performLongPress(view: View?, haptic: HapticFeedback? = null) {
        try {
            if (view != null) {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            } else {
                haptic?.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        } catch (_: Exception) {}
    }
}
```

### 9.7 `Color.kt` Sabitleri (Diğer Projede Eksikse)
```kotlin
val CardCounterOrange = Color(0xFFFF6B35)

val HighlightPalette2Colors = listOf(
    Color(0xFFFDFF00), // 1. Lemon Glacier (#FDFF00)
    Color(0xFFFF5F00), // 2. Neon Turuncu (#FF5F00)
    Color(0xFFB026FF), // 3. Neon Mor (#B026FF)
    Color(0xFFFF3CAC), // 4. Elektrik Fuşya (#FF3CAC)
    Color(0xFFEC185D), // 5. Parlak Pembe (#EC185D)
    Color(0xFF00E5FF), // 6. Canlı Siyan (#00E5FF)
    Color(0xFFA8FF35)  // 7. Parlak Lime (#A8FF35)
)
```
