# Full Tuval Modu — Diğer Uygulama İçin Entegrasyon Reçetesi (Güncel)

Bu doküman, mevcut **Full Tuval (`"canvas"`)** mimarisinin — **üstteki Besmele + Uyku/Zikir Kapsül Barı + BT kulaklık göstergesi**, **sol alttaki kalın sayaç numarası (`64.sp`) + altındaki kalın büyük harf başlık (`14.sp`)** ve **kapsül bar ile sol alt sayının ortak renk entegresi (`sleepBarColor`)** dahil — diğer uygulamaya birebir entegre edilmesi için hazırlanmıştır.

> **Bu Güncellemedeki Kapsam:**
> - **Saat YOK:** `DeskClockDisplay` yerine üst panelde **Besmele** (`"بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ"`) yer alır.
> - **Hava Durumu YOK:** `WeatherRepository` ve konum/sıcaklık satırları dahil edilmemiştir.
> - **Uyku / Durum Kapsül Barı VAR:** `SleepSessionManager` + `SleepStatusHeaderPanel` (kapsül zaman çizgisi barı, Play/Pause/Sıfırla ve süre rozeti) eksiksiz dahildir.
> - **Ortak Renk Entegresi (`sleepBarColor`) VAR:** Hem üstteki kapsül barı hem **sol alttaki kalın sayı** aynı `sleepBarColor` kaynağından beslenir (varsayılan `#FF6B35` Turuncu veya `"tema"` / hex renk).
> - **Bluetooth Kulaklık Takibi VAR:** Kulaklık bağlıyken gerçek zamanlı `AudioDeviceCallback` göstergesi dahildir.

---

## 1. Renk Sabiti & Görünürlük Yöneticisi Alanları
**Dosya:** `ui/theme/Color.kt` ve `ui/screens/ElementVisibilityManager.kt`

`Color.kt` içine varsayılan bar & sol alt sayı rengini ekleyin:
```kotlin
val CardCounterOrange = Color(0xFFFF6B35)
```

`ElementVisibilityManager.kt` içinde şu state, `load` ve setter'ların bulunduğundan emin olun (sol alt sayı, başlık ve bar görünürlüğü varsayılan `true` olmalıdır):
```kotlin
var showCardCounter by mutableStateOf(true)
var showCardTitle by mutableStateOf(true)
var showFullArabicText by mutableStateOf(true)
var showFullTurkishMeaning by mutableStateOf(true)
var showCustomCoverImages by mutableStateOf(true)
var showCardDepthEffect by mutableStateOf(true)

// Uyku / Durum Barı & Ortak Renk Ayarları
var showCardSleepBar by mutableStateOf(true)
var sleepBarColorId by mutableStateOf("turuncu")
var sleepBarCornerRadiusDp by mutableFloatStateOf(16f)
var sleepBarHeightDp by mutableFloatStateOf(56f)
var sleepBarWidthFraction by mutableFloatStateOf(1.0f)
var sleepBarAlpha by mutableFloatStateOf(1.0f)
var showSleepBarLabel by mutableStateOf(true)
var showCardBluetooth by mutableStateOf(true)

// load(context) içine ekleyin:
showCardCounter = prefs.getBoolean("card_show_counter", true)
showCardTitle = prefs.getBoolean("card_show_title", true)
showCardSleepBar = prefs.getBoolean("card_show_sleep_bar", true)
sleepBarColorId = prefs.getString("sleep_bar_color_id", "turuncu") ?: "turuncu"
sleepBarCornerRadiusDp = prefs.getFloat("sleep_bar_corner_radius_dp", 16f).coerceIn(0f, 28f)
sleepBarHeightDp = prefs.getFloat("sleep_bar_height_dp", 56f).coerceIn(36f, 72f)
sleepBarWidthFraction = prefs.getFloat("sleep_bar_width_fraction", 1.0f).coerceIn(0.60f, 1.0f)
sleepBarAlpha = prefs.getFloat("sleep_bar_alpha", 1.0f).coerceIn(0.15f, 1.0f)
showSleepBarLabel = prefs.getBoolean("sleep_bar_show_label", true)
showCardBluetooth = prefs.getBoolean("card_show_bluetooth", true)

// Setter'lar:
fun setCardSleepBarVisible(context: Context, visible: Boolean) {
    showCardSleepBar = visible
    save(context, "card_show_sleep_bar", visible)
}

fun setSleepBarColorId(context: Context, colorId: String) {
    sleepBarColorId = colorId
    AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        .edit().putString("sleep_bar_color_id", colorId).apply()
}

fun setSleepBarCornerRadiusDp(context: Context, radiusDp: Float) {
    val clamped = radiusDp.coerceIn(0f, 28f)
    sleepBarCornerRadiusDp = clamped
    AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        .edit().putFloat("sleep_bar_corner_radius_dp", clamped).apply()
}

fun setSleepBarHeightDp(context: Context, heightDp: Float) {
    val clamped = heightDp.coerceIn(36f, 72f)
    sleepBarHeightDp = clamped
    AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        .edit().putFloat("sleep_bar_height_dp", clamped).apply()
}

fun setSleepBarWidthFraction(context: Context, widthFraction: Float) {
    val clamped = widthFraction.coerceIn(0.60f, 1.0f)
    sleepBarWidthFraction = clamped
    AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        .edit().putFloat("sleep_bar_width_fraction", clamped).apply()
}

fun setSleepBarAlpha(context: Context, alpha: Float) {
    val clamped = alpha.coerceIn(0.15f, 1.0f)
    sleepBarAlpha = clamped
    AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        .edit().putFloat("sleep_bar_alpha", clamped).apply()
}

fun setSleepBarLabelVisible(context: Context, visible: Boolean) {
    showSleepBarLabel = visible
    save(context, "sleep_bar_show_label", visible)
}
```

---

## 2. Kart Modu Seçicisine `"canvas"` (Full Tuval) Ekleme
**Dosya:** `SettingAppearanceSection.kt` (`CardModeSelectorRow`)

```kotlin
@Composable
internal fun CardModeSelectorRow(
    selectedMode: String,
    onModeChange: (String) -> Unit,
    primaryColor: Color,
    tagPrefix: String
) {
    val modes = listOf(
        Triple("16_9", "16:9 Modu", "${tagPrefix}_mode_16_9"),
        Triple("full", "Full Mod", "${tagPrefix}_mode_full"),
        Triple("canvas", "Full Tuval", "${tagPrefix}_mode_canvas")
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        modes.forEach { (modeId, label, tag) ->
            val isSelected = selectedMode == modeId
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) primaryColor else PureWhite)
                    .border(
                        border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .clickable { onModeChange(modeId) }
                    .padding(vertical = 12.dp, horizontal = 4.dp)
                    .testTag(tag),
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
}
```

---

## 3. Ana Çatı: Kenardan Kenara (Edge-to-Edge) Full Tuval Yönetimi
**Dosya:** `MainActivity.kt`

`Scaffold` yerine katmanlı `Box` yapısı kullanılır. Full Tuval etkinken üst bar gizlenir (`showTopBar = false`), alt gezinme çubuğu kartın üzerine şeffaf biner (`nonHomeBottomInset = 0.dp`, `canvasBottomOverlayPadding = navBarHeightDp.dp`) ve durum çubuğu ikonları aktif kartın parlaklığına göre otomatik açık/koyu olur.

```kotlin
// 1. Mod bayrakları
val effectiveHomeCardViewMode = if (isLandscape && homeCardViewMode == "16_9") "full" else homeCardViewMode
val isHomeCanvasMode = effectiveHomeCardViewMode == "canvas"

var isCanvasSearchBarOpen by remember { mutableStateOf(false) }
LaunchedEffect(isHomeCanvasMode) {
    if (!isHomeCanvasMode && isCanvasSearchBarOpen) {
        isCanvasSearchBarOpen = false
    }
}

val isSearchActive = (debouncedSearchQuery.isNotBlank() ||
    (searchQuery.isNotBlank() && unifiedSearchResults.isNotEmpty())) &&
    currentDestination != AppDestination.SETTINGS

val isHomeFullTuval = currentDestination == AppDestination.HOME &&
    isHomeCanvasMode &&
    filteredHomeCards.isNotEmpty() &&
    !isSubPageOpen &&
    !isSearchActive &&
    !isCanvasSearchBarOpen

val isHomeEdgeToEdge = currentDestination == AppDestination.HOME &&
    isHomeCanvasMode &&
    filteredHomeCards.isNotEmpty() &&
    !isSubPageOpen &&
    !isSearchActive

val showTopBar = !isSubPageOpen && !isHomeFullTuval
val nonHomeBottomInset = 0.dp // Alt gezinme çubuğu her ekranda şeffaf overlay olarak altta duruyorsa 0.dp
val canvasBottomOverlayPadding = if (isBottomBarVisible) ElementVisibilityManager.navBarHeightDp.dp else 0.dp

// 2. Durum çubuğu (saat/pil/wifi) ikon rengini aktif kart rengine göre otomatik ayarla
val homeActivityView = LocalView.current
val currentHomePageIdx = homePagerState.currentPage.coerceIn(0, (filteredHomeCards.size - 1).coerceAtLeast(0))
val currentHomeCardColor = getCardBackgroundColor(
    index = currentHomePageIdx,
    isMixedColors = isMixedColors,
    cardColorId = selectedCardColorId
)
DisposableEffect(isHomeFullTuval, currentHomeCardColor) {
    if (isHomeFullTuval) {
        val window = (context as? Activity)?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, homeActivityView)
            controller.isAppearanceLightStatusBars = currentHomeCardColor.luminance() > 0.60f
        }
    }
    onDispose {}
}

// 3. Alt bar / Hızlı erişim arama tıklandığında tuval üstünde arama barını aç
onSearchClick = {
    if (currentDestination == AppDestination.SETTINGS) {
        currentDestination = AppDestination.HOME
    }
    if (isHomeCanvasMode && currentDestination == AppDestination.HOME) {
        isCanvasSearchBarOpen = true
    }
    shouldFocusSearch = true
}

// 4. Hızlı görünüm geçişi ("qa_view_mode")
"qa_view_mode" -> {
    val nextMode = when (homeCardViewMode) {
        "full" -> "16_9"
        "16_9" -> "canvas"
        else -> "full"
    }
    onHomeCardViewModeChange(nextMode)
}
```

> **Katmanlı Kök Yerleşim:**
> ```kotlin
> Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
>     Box(modifier = Modifier.fillMaxSize().padding(bottom = nonHomeBottomInset)) {
>         HomeScreen(
>             pagerState = homePagerState,
>             cardViewMode = effectiveHomeCardViewMode,
>             bottomOverlayPadding = if (isHomeEdgeToEdge) canvasBottomOverlayPadding else 0.dp,
>             // ...
>         )
>     }
>     // TopBar (if (showTopBar) AppTopBar(...))
>     // BottomBar (Alignment.BottomCenter)
> }
> ```

---

## 4. Uyku / Durum Barı Oturum & Ortak Renk Yöneticisi
**Yeni Dosya:** `util/SleepSessionManager.kt`

Hem **kapsül barını** hem **sol alttaki kalın sayıyı** aynı renkte (`resolveBarColor`) tutan çekirdek modüldür. Varsayılan renk `"turuncu"` (`#FF6B35`) olup `"tema"` seçilirse doğrudan uygulamanın tema rengine bağlanır.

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

    fun ensureLoaded(context: Context) {
        if (loaded) return
        val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        sessionState = SleepSessionState.fromId(prefs.getString("sleep_session_state", "idle") ?: "idle")
        sessionStartEpochMs = prefs.getLong("sleep_session_start_ms", 0L)
        lastResumeEpochMs = prefs.getLong("sleep_session_resume_ms", 0L)
        accumulatedSeconds = prefs.getLong("sleep_session_accumulated_sec", 0L)
        recordedSegments = parseSegments(prefs.getString("sleep_session_segments_json", "[]") ?: "[]")
        loaded = true
    }

    fun togglePlayPause(context: Context, nowMs: Long = System.currentTimeMillis()) {
        ensureLoaded(context)
        when (sessionState) {
            SleepSessionState.IDLE -> {
                sessionStartEpochMs = nowMs
                lastResumeEpochMs = nowMs
                accumulatedSeconds = 0L
                recordedSegments = emptyList()
                sessionState = SleepSessionState.RUNNING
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
            }
            SleepSessionState.PAUSED -> {
                if (sessionStartEpochMs <= 0L) sessionStartEpochMs = nowMs
                lastResumeEpochMs = nowMs
                sessionState = SleepSessionState.RUNNING
            }
        }
        persist(context)
    }

    fun reset(context: Context) {
        sessionState = SleepSessionState.IDLE
        sessionStartEpochMs = 0L
        lastResumeEpochMs = 0L
        accumulatedSeconds = 0L
        recordedSegments = emptyList()
        persist(context)
    }

    fun currentElapsedSeconds(nowMs: Long = System.currentTimeMillis()): Long {
        val activeSec = if (sessionState == SleepSessionState.RUNNING && lastResumeEpochMs > 0L) {
            ((nowMs - lastResumeEpochMs) / 1000L).coerceAtLeast(0L)
        } else 0L
        return (accumulatedSeconds + activeSec).coerceAtLeast(0L)
    }

    fun formattedDurationBadge(nowMs: Long = System.currentTimeMillis()): String {
        val totalSec = currentElapsedSeconds(nowMs)
        if (sessionState == SleepSessionState.IDLE && totalSec == 0L) return "HAZIR"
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

    // HEM UYKU BARI HEM SOL ALTTAKİ KALIN SAYI BU FONKSİYONDAN BESLENİR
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
            .putString("sleep_session_state", sessionState.id)
            .putLong("sleep_session_start_ms", sessionStartEpochMs)
            .putLong("sleep_session_resume_ms", lastResumeEpochMs)
            .putLong("sleep_session_accumulated_sec", accumulatedSeconds)
            .putString("sleep_session_segments_json", arr.toString())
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
}
```

---

## 5. Bluetooth Kulaklık Algılama Modülü
**Yeni Dosya:** `util/BluetoothHeadsetMonitor.kt`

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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            (type == AudioDeviceInfo.TYPE_BLE_HEADSET || type == AudioDeviceInfo.TYPE_BLE_SPEAKER)
        ) {
            return true
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            type == AudioDeviceInfo.TYPE_BLE_BROADCAST
        ) {
            return true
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

## 6. Kart Üstü Paneli: Besmele + Uyku Kapsül Barı + BT Kulaklık
**Yeni Dosya:** `ui/components/SleepStatusHeaderPanel.kt`

Buradaki `SleepStatusHeaderPanel` bileşeninin **saat ve hava durumu çıkarılmış**, yerine **Besmele** konmuş, **Uyku Sağlığı Kapsül Barı (`SleepCapsuleTimelineBar`)** ve **BT kulaklık göstergesi** birebir korunan halidir.

```kotlin
package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalArabicFontFamily
import com.example.util.*
import kotlinx.coroutines.delay

@Composable
fun SleepStatusHeaderPanel(
    showBesmele: Boolean = true,
    besmeleText: String = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ",
    showSleepBar: Boolean,
    sleepBarColor: Color,
    sleepBarCornerRadiusDp: Float = 16f,
    sleepBarHeightDp: Float = 56f,
    sleepBarWidthFraction: Float = 1.0f,
    sleepBarAlpha: Float = 1.0f,
    showSleepBarLabel: Boolean = true,
    showBluetooth: Boolean,
    bluetoothStatus: BluetoothHeadsetStatus,
    compact: Boolean = false,
    previewForceBluetooth: Boolean = false,
    isLightSurface: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current

    val sessionState = SleepSessionManager.sessionState
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(sessionState) {
        nowMs = System.currentTimeMillis()
        if (sessionState == SleepSessionState.RUNNING) {
            while (true) {
                delay(1000L)
                nowMs = System.currentTimeMillis()
            }
        }
    }

    val textPrimary = if (isLightSurface) Color(0xFF0F172A) else Color.White
    val effectiveBarAlpha = sleepBarAlpha.coerceIn(0.15f, 1.0f)
    val barLuminance = 0.299f * sleepBarColor.red + 0.587f * sleepBarColor.green + 0.114f * sleepBarColor.blue
    val barInkColor = if (effectiveBarAlpha < 0.52f) {
        if (isLightSurface) Color(0xFF0A0F14) else Color.White
    } else {
        if (barLuminance > 0.45f) Color(0xFF0A0F14) else Color.White
    }
    val effectiveBarColor = sleepBarColor.copy(alpha = effectiveBarAlpha)
    val isBtVisible = showBluetooth && (bluetoothStatus.isConnected || previewForceBluetooth)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp)
    ) {
        // 1. Saat yerine Besmele satırı
        if (showBesmele) {
            Text(
                text = besmeleText,
                style = TextStyle(
                    fontFamily = LocalArabicFontFamily.current,
                    fontWeight = FontWeight.Light,
                    fontSize = if (compact) 28.sp else 36.sp,
                    lineHeight = if (compact) 38.sp else 50.sp,
                    color = textPrimary,
                    textAlign = TextAlign.Center,
                    textDirection = TextDirection.Rtl
                ),
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_top_besmele")
            )
        }

        // 2. Uyku Sağlığı / Durum Kapsül Barı (Play/Pause + Süre Rozeti + Cetvel Çizgili Kapsül)
        if (showSleepBar) {
            val statusLabel = when (sessionState) {
                SleepSessionState.RUNNING -> "Uyku · Aktif"
                SleepSessionState.PAUSED -> "Uyku · Duraklatıldı"
                SleepSessionState.IDLE -> "Uyku"
            }
            val durationText = SleepSessionManager.formattedDurationBadge(nowMs)
            val segments = buildList {
                addAll(SleepSessionManager.recordedSegments)
                SleepSessionManager.activeSegment(nowMs)?.let { add(it) }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = statusLabel,
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Medium,
                                fontSize = if (compact) 11.sp else 12.sp,
                                color = textPrimary.copy(alpha = 0.85f)
                            ),
                            maxLines = 1
                        )
                        if (sessionState != SleepSessionState.IDLE) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        AppHaptics.performClick(view, haptic)
                                        SleepSessionManager.reset(context)
                                    }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                    .testTag("sleep_bar_reset_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Sıfırla",
                                    tint = textPrimary.copy(alpha = 0.65f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            onClick = {
                                AppHaptics.performClick(view, haptic)
                                SleepSessionManager.togglePlayPause(context)
                            },
                            shape = CircleShape,
                            color = sleepBarColor.copy(alpha = 0.24f),
                            border = BorderStroke(1.dp, sleepBarColor.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .size(if (compact) 28.dp else 32.dp)
                                .testTag("sleep_bar_play_pause_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (sessionState == SleepSessionState.RUNNING) {
                                        Icons.Default.Pause
                                    } else {
                                        Icons.Default.PlayArrow
                                    },
                                    contentDescription = if (sessionState == SleepSessionState.RUNNING) "Duraklat" else "Başlat",
                                    tint = textPrimary,
                                    modifier = Modifier.size(if (compact) 16.dp else 18.dp)
                                )
                            }
                        }

                        val badgeCorner = if (compact) {
                            (sleepBarCornerRadiusDp * 0.45f).coerceIn(0f, 16f).dp
                        } else {
                            (sleepBarCornerRadiusDp * 0.55f).coerceIn(0f, 18f).dp
                        }
                        Surface(
                            shape = RoundedCornerShape(badgeCorner),
                            color = effectiveBarColor,
                            border = if (effectiveBarAlpha < 0.85f) {
                                BorderStroke(1.dp, sleepBarColor.copy(alpha = (effectiveBarAlpha + 0.28f).coerceAtMost(0.90f)))
                            } else null,
                            modifier = Modifier.testTag("sleep_bar_duration_pill")
                        ) {
                            Text(
                                text = durationText,
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (compact) 10.sp else 11.sp,
                                    color = barInkColor,
                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                ),
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    SleepCapsuleTimelineBar(
                        barColor = effectiveBarColor,
                        baseSolidColor = sleepBarColor,
                        barAlpha = effectiveBarAlpha,
                        cornerRadiusDp = sleepBarCornerRadiusDp,
                        heightDp = sleepBarHeightDp,
                        showLabel = showSleepBarLabel,
                        inkColor = barInkColor,
                        segments = segments,
                        isRunning = sessionState == SleepSessionState.RUNNING,
                        compact = compact,
                        onTogglePlayPause = {
                            AppHaptics.performClick(view, haptic)
                            SleepSessionManager.togglePlayPause(context)
                        },
                        modifier = Modifier
                            .fillMaxWidth(sleepBarWidthFraction.coerceIn(0.60f, 1.0f))
                            .testTag("sleep_health_capsule_bar")
                    )
                }
            }
        }

        // 3. Alt Sağ Bluetooth Kulaklık Göstergesi (Bağlıyken görünür)
        if (isBtVisible) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.testTag("card_bluetooth_indicator"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Headphones,
                        contentDescription = bluetoothStatus.deviceName
                            ?.let { "Bluetooth Kulaklık Bağlı: $it" }
                            ?: "Bluetooth Kulaklık Bağlı",
                        tint = textPrimary.copy(alpha = 0.92f),
                        modifier = Modifier.size(if (compact) 16.dp else 19.dp)
                    )
                    Icon(
                        imageVector = Icons.Default.BluetoothConnected,
                        contentDescription = "Bluetooth Bağlı",
                        tint = textPrimary.copy(alpha = 0.92f),
                        modifier = Modifier.size(if (compact) 15.dp else 18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SleepCapsuleTimelineBar(
    barColor: Color,
    baseSolidColor: Color,
    barAlpha: Float,
    cornerRadiusDp: Float,
    heightDp: Float,
    showLabel: Boolean,
    inkColor: Color,
    segments: List<SleepSessionSegment>,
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
                        text = if (isRunning) "TAKİP AKTİF" else "DURAKLATILDI",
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
                    Text(
                        text = "UYKU TAKİBİ ALTYAPISI · BAŞLAT",
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            letterSpacing = 0.5.sp,
                            color = inkColor.copy(alpha = 0.78f)
                        ),
                        modifier = Modifier.align(Alignment.BottomStart)
                    )
                }
            }
        }
    }
}
```

---

## 7. Full Tuval Ana Ekran Kartı (Birebir Sol Alt Kalın Sayı + Yazı + Bar Renk Entegresi)
**Dosya:** `HomeScreen.kt` (Full Mod & Full Tuval dalı)

Buradaki kritik nokta:
1. `LaunchedEffect(Unit) { SleepSessionManager.ensureLoaded(homeCtx) }` ile bar durumu yüklenir.
2. `val sleepBarColor = SleepSessionManager.resolveBarColor(ElementVisibilityManager.sleepBarColorId, themeColor)` ile **ortak renk** hesaplanır.
3. Hem `SleepStatusHeaderPanel(..., sleepBarColor = sleepBarColor)` hem **sol alttaki kalın sayı (`color = sleepBarColor`)** aynı rengi kullanır!
4. `style_1` yerleşiminde üst panel (`Alignment.TopCenter`) yukarıdadır; sol alttaki kalın sayı (`64.sp`, SansSerif Bold, `letterSpacing = (-1.5).sp`) ve altındaki kalın büyük harf yazı (`14.sp`, `ExtraBold`, `letterSpacing = 1.1.sp`, `Color.White`) en altta (`Alignment.BottomCenter`) yer alır.

```kotlin
val homeCtx = LocalContext.current
val btStatus = rememberBluetoothHeadsetStatus()
LaunchedEffect(Unit) {
    SleepSessionManager.ensureLoaded(homeCtx)
}

val statusBarTopDp = WindowInsets.statusBars.union(WindowInsets.displayCutout).asPaddingValues().calculateTopPadding()
val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
val topBarEstimatedHeight = statusBarHeight + 56.dp

val configuration = LocalConfiguration.current
val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
val activeCardViewMode = if (isLandscape && cardViewMode == "16_9") "full" else cardViewMode
val activeFullCardStyle = if (isLandscape) "style_1" else fullCardStyle
val isCanvasMode = activeCardViewMode == "canvas"

// ORTAK RENK KAYNAĞI (Uyku barı + Sol alt kalın sayı)
val showCardSleepBar = ElementVisibilityManager.showCardSleepBar
val sleepBarColor = SleepSessionManager.resolveBarColor(ElementVisibilityManager.sleepBarColorId, themeColor)
val sleepBarCornerRadiusDp = ElementVisibilityManager.sleepBarCornerRadiusDp
val sleepBarHeightDp = ElementVisibilityManager.sleepBarHeightDp
val sleepBarWidthFraction = ElementVisibilityManager.sleepBarWidthFraction
val sleepBarAlpha = ElementVisibilityManager.sleepBarAlpha
val showSleepBarLabel = ElementVisibilityManager.showSleepBarLabel
val showCardBluetooth = ElementVisibilityManager.showCardBluetooth

VerticalPager(
    state = pagerState,
    beyondViewportPageCount = 1,
    key = { page -> filteredHomeCards.getOrNull(page) ?: page },
    modifier = modifier
        .fillMaxSize()
        .nestedScroll(homeNestedScrollConnection)
        .filterBackground()
        .testTag("full_kart_vertical_pager"),
    contentPadding = if (isCanvasMode) {
        PaddingValues(0.dp)
    } else {
        PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = topBarEstimatedHeight + 4.dp,
            bottom = 12.dp + bottomOverlayPadding
        )
    },
    pageSpacing = if (isCanvasMode) 0.dp else 16.dp
) { page ->
    if (page >= filteredHomeCards.size) return@VerticalPager
    val cardNumber = filteredHomeCards[page]
    val cardAccentColor = getCardBackgroundColor(
        index = page,
        isMixedColors = isMixedColors,
        cardColorId = cardColorId
    )
    val zikirData = ZikirDataStore.getData(cardNumber)
    val customTitle = zikirData.title
    val rawTitle = customTitle.takeIf { !it.isNullOrBlank() }
        ?: "${ZikirDataStore.getTurkishOrdinal(cardNumber)} Bölüm"
    val displayTitle = remember(rawTitle) { rawTitle.replace(htmlRegex, "").trim() }

    Card(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onCardClick(cardNumber) }
            .testTag("full_kart_card_$cardNumber"),
        shape = if (isCanvasMode) RectangleShape else RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardAccentColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isCanvasMode) 0.dp else 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(cardAccentColor)
        ) {
            val hasFullCover = ElementVisibilityManager.showCustomCoverImages &&
                !zikirData.coverImageUri.isNullOrBlank()
            if (hasFullCover) {
                AsyncImage(
                    model = zikirData.coverImageUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            CardVisualDepthOverlay(
                hasCoverImage = hasFullCover,
                cornerRadius = if (isCanvasMode) 0.dp else 24.dp
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = if (isCanvasMode) statusBarTopDp + 12.dp else 18.dp,
                        bottom = if (isCanvasMode) 24.dp + bottomOverlayPadding else 22.dp
                    )
            ) {
                val context = LocalContext.current
                val zikirKey = cardNumber.toString()
                val rawSubtitle = if (!zikirData.cardSubtitle.isNullOrBlank()) {
                    zikirData.cardSubtitle!!
                } else {
                    zikirData.turkishTranslation
                }
                val cleanTurkish = remember(rawSubtitle) { rawSubtitle.replace(htmlRegex, "").trim() }
                val progressRev = readerProgressRevision
                val cardProgress = remember(zikirKey, progressRev) {
                    loadReaderProgressSnapshot(context, zikirKey)
                }
                val showResumeBadge = cardProgress.hasWordBookmark
                val showCardStatusBadge = isTodayHizb || isHatimDone

                val besmeleText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ"
                val showBesmeleOnCover = ElementVisibilityManager.showFullArabicText
                val showTitleOnCover = ElementVisibilityManager.showCardTitle && displayTitle.isNotEmpty()
                val hasTurkishSummary = cleanTurkish.isNotEmpty() && ElementVisibilityManager.showFullTurkishMeaning
                val hasStatusHeaderPanel = showBesmeleOnCover || showCardSleepBar || (showCardBluetooth && btStatus.isConnected)
                val hasCoverPreviewContent = hasStatusHeaderPanel || showTitleOnCover || hasTurkishSummary

                if (activeFullCardStyle == "style_1") {
                    // ================= GÖRÜNÜM 1: Üstte Besmele + Uyku Barı, Sol Altta Kalın Sayı + Altında Yazı =================
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 2.dp, vertical = 2.dp)
                    ) {
                        if (hasCoverPreviewContent) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.TopCenter)
                                    .padding(
                                        top = 0.dp,
                                        bottom = if (isLandscape) 44.dp else 82.dp
                                    ),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (hasStatusHeaderPanel) {
                                    SleepStatusHeaderPanel(
                                        showBesmele = showBesmeleOnCover,
                                        besmeleText = besmeleText,
                                        showSleepBar = showCardSleepBar,
                                        sleepBarColor = sleepBarColor,
                                        sleepBarCornerRadiusDp = sleepBarCornerRadiusDp,
                                        sleepBarHeightDp = sleepBarHeightDp,
                                        sleepBarWidthFraction = sleepBarWidthFraction,
                                        sleepBarAlpha = sleepBarAlpha,
                                        showSleepBarLabel = showSleepBarLabel,
                                        showBluetooth = showCardBluetooth,
                                        bluetoothStatus = btStatus,
                                        compact = isLandscape,
                                        modifier = Modifier.testTag("full_kart_status_panel_$cardNumber")
                                    )
                                    if (showTitleOnCover || hasTurkishSummary) {
                                        Spacer(modifier = Modifier.height(if (isLandscape) 6.dp else 10.dp))
                                    }
                                }

                                if (showTitleOnCover) {
                                    Text(
                                        text = displayTitle,
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = if (isLandscape) 18.sp else 22.sp,
                                            lineHeight = if (isLandscape) 24.sp else 28.sp,
                                            color = Color.White,
                                            textAlign = TextAlign.Center
                                        ),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 6.dp)
                                            .testTag("full_kart_cover_title_$cardNumber")
                                    )
                                }

                                if (hasTurkishSummary) {
                                    if (showTitleOnCover) {
                                        Spacer(modifier = Modifier.height(if (isLandscape) 4.dp else 8.dp))
                                    }
                                    Text(
                                        text = cleanTurkish,
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontWeight = FontWeight.Normal,
                                            fontSize = if (isLandscape) 14.sp else 16.5.sp,
                                            lineHeight = if (isLandscape) 20.sp else 23.sp,
                                            color = Color.White.copy(alpha = 0.90f),
                                            textAlign = TextAlign.Center
                                        ),
                                        maxLines = if (isLandscape) 2 else 3,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp)
                                            .testTag("full_kart_turkish_$cardNumber")
                                    )
                                }

                                if (showCardStatusBadge) {
                                    Spacer(modifier = Modifier.height(if (isLandscape) 8.dp else 14.dp))
                                    HomeCardStatusBadge(
                                        isTodayHizb = isTodayHizb,
                                        isHatimCompleted = isHatimDone,
                                        compact = isLandscape,
                                        fullWidth = true,
                                        todayLabel = "Bugünün Hizbi",
                                        completedLabel = "Hatimde Okundu",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("full_kart_status_$cardNumber")
                                    )
                                }
                            }
                        }

                        // SOL ALT KALIN SAYI + ALTINDAKİ KALIN BÜYÜK HARF YAZI (Bar ile aynı renk)
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 2.dp, vertical = 2.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            val showBottomCounter = ElementVisibilityManager.showCardCounter
                            if (showBottomCounter || showResumeBadge) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (showBottomCounter) Arrangement.SpaceBetween else Arrangement.End,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    if (showBottomCounter) {
                                        Text(
                                            text = cardNumber.toString(),
                                            style = TextStyle(
                                                fontFamily = FontFamily.SansSerif,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = if (isLandscape) 46.sp else 64.sp,
                                                lineHeight = if (isLandscape) 46.sp else 64.sp,
                                                letterSpacing = (-1.5).sp,
                                                color = sleepBarColor, // <- UYKU BARI İLE BİREBİR AYNI RENK
                                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                                            ),
                                            modifier = Modifier
                                                .padding(bottom = 2.dp)
                                                .testTag("full_kart_number_$cardNumber")
                                        )
                                    }
                                    if (showResumeBadge) {
                                        CardResumeButton(
                                            progress = cardProgress,
                                            onClick = { onResumeBadgeClick(cardNumber, cardProgress) },
                                            modifier = Modifier
                                                .padding(bottom = 4.dp)
                                                .testTag("full_kart_resume_$cardNumber")
                                        )
                                    }
                                }
                            }
                            if (ElementVisibilityManager.showCardTitle) {
                                val bottomLabel = if (hasCoverPreviewContent) {
                                    displayTitle.uppercase()
                                } else {
                                    "${ZikirDataStore.getTurkishOrdinal(cardNumber).uppercase()} BÖLÜM"
                                }
                                Text(
                                    text = bottomLabel,
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        letterSpacing = 1.1.sp,
                                        color = Color.White
                                    ),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 3.dp)
                                        .testTag("full_kart_title_$cardNumber")
                                )
                            }
                        }
                    }
                } else {
                    // ================= GÖRÜNÜM 2: Editoryal Kapak (Üstte Kalın Sayı & Yazı, Ortada Besmele + Uyku Barı) =================
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 2.dp, vertical = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = if (showResumeBadge) 46.dp else 0.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.Start
                            ) {
                                if (ElementVisibilityManager.showCardCounter) {
                                    Text(
                                        text = cardNumber.toString(),
                                        style = TextStyle(
                                            fontFamily = FontFamily.SansSerif,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 64.sp,
                                            lineHeight = 64.sp,
                                            letterSpacing = (-1.5).sp,
                                            color = sleepBarColor, // <- UYKU BARI İLE BİREBİR AYNI RENK
                                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                                        ),
                                        modifier = Modifier.testTag("full_kart_number_$cardNumber")
                                    )
                                }
                                if (ElementVisibilityManager.showCardTitle) {
                                    Text(
                                        text = displayTitle.uppercase(),
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.5.sp,
                                            letterSpacing = 1.1.sp,
                                            color = Color.White
                                        ),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            if (hasStatusHeaderPanel) {
                                SleepStatusHeaderPanel(
                                    showBesmele = showBesmeleOnCover,
                                    besmeleText = besmeleText,
                                    showSleepBar = showCardSleepBar,
                                    sleepBarColor = sleepBarColor,
                                    sleepBarCornerRadiusDp = sleepBarCornerRadiusDp,
                                    sleepBarHeightDp = sleepBarHeightDp,
                                    sleepBarWidthFraction = sleepBarWidthFraction,
                                    sleepBarAlpha = sleepBarAlpha,
                                    showSleepBarLabel = showSleepBarLabel,
                                    showBluetooth = showCardBluetooth,
                                    bluetoothStatus = btStatus,
                                    compact = isLandscape,
                                    modifier = Modifier
                                        .padding(vertical = 4.dp)
                                        .testTag("full_kart_status_panel_$cardNumber")
                                )
                            }

                            Spacer(modifier = Modifier.weight(1f))

                            if (hasTurkishSummary) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .height(60.dp)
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
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Text(
                                        text = cleanTurkish,
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontWeight = FontWeight.Normal,
                                            fontSize = 18.sp,
                                            lineHeight = 26.sp,
                                            color = Color.White.copy(alpha = 0.94f),
                                            textAlign = TextAlign.Start
                                        ),
                                        maxLines = 4,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("full_kart_turkish_$cardNumber")
                                    )
                                }
                            }
                        }

                        if (showResumeBadge) {
                            CardResumeButton(
                                progress = cardProgress,
                                onClick = { onResumeBadgeClick(cardNumber, cardProgress) },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .testTag("full_kart_resume_$cardNumber")
                            )
                        }
                        if (showCardStatusBadge) {
                            HomeCardStatusBadge(
                                isTodayHizb = isTodayHizb,
                                isHatimCompleted = isHatimDone,
                                compact = isLandscape,
                                todayLabel = "Bugünün Hizbi",
                                completedLabel = "Hatimde Okundu",
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .testTag("full_kart_status_$cardNumber")
                            )
                        }
                    }
                }
            }
        }
    }
}
```

---

## 8. `CardVisualDepthOverlay` (Tam Tuval Derinlik Efekti)
**Dosya:** `HomeScreen.kt` (veya ortak bileşen)

```kotlin
@Composable
fun CardVisualDepthOverlay(
    hasCoverImage: Boolean,
    cornerRadius: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    if (!ElementVisibilityManager.showCardDepthEffect) return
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
                    Modifier.border(1.dp, Color.White.copy(alpha = 0.16f), shape)
                } else Modifier
            )
    )
}
```

---

## 9. Mıknatıslı Özel Ayar Çubuğu (`SnapSlider`)
**Yeni/Ortak Dosya:** `ui/components/SnapSlider.kt`

Diğer uygulamada ayar çubuklarının buradakiyle birebir aynı kalınlık, mıknatıslı snap noktası ve beyaz kenarlıklı topuz (thumb) görüntüsüne sahip olması için bu bileşeni birebir ekleyin:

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

---

## 10. 8'li Renk Paleti Sistemi (`StudioPalettes`, `StudioColorPickerPanel`, `ClockColorPalettes`)
Eğer diğer uygulamada henüz 8'li stüdyo renk paleti yoksa aşağıdaki 3 dosyayı birebir ekleyin/güncelleyin.

### 10.1. `ui/theme/StudioPalettes.kt` (8 Palet + 1..8 Seçici Küpler + 2x10 Renk Küpleri)
```kotlin
package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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

### 10.2. `ui/theme/StudioColorPickerPanel.kt` (8'li Palet + HEX + R/G/B Paneli)
```kotlin
package com.example.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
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

### 10.3. `util/ClockColorPalettes.kt` (Bar & Tema İçin 8 Palet Kombinasyonu)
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
            CardCounterOrange, // #FF6B35 - Varsayılan Turuncu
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

---

## 11. Ayarlar Ekranı: Canlı Önizleme + 8'li Renk Paleti + 4 Köşe Kavisi Düğmesi + Ayar Çubukları
**Yeni/Ortak Dosya:** `ui/screens/SleepBarSettingsSection.kt`

Aşağıdaki kod buradaki **Ayarlar > Uyku Barı** ekranının **birebir** kopyasıdır:
- Üstte **Önizleme** başlığı + **BT Test** ve **Sıfırla** kırmızı hap düğmeleri
- Sabit yükseklikli koyu önizleme kutusu (`SleepStatusHeaderPanel` içinde Besmele + Uyku Barı + BT)
- **Stil | Renk** alt sekmeleri (gri tepsi içinde aktif sekme tema rengi)
- **Renk sekmesinde:** `Varsayılan Turuncu` & `Uygulama Teması` hızlı seçicileri + **8'li `StudioColorPickerPanel`** (`ClockColorPalettes.deskAndSleepPalettes`)
- **Stil sekmesinde:**
  - **Köşe Kavisi:** `Kare (0)`, `Hafif (8)`, `Yuvarlak (16)`, `Kapsül (28)` **4 hazır düğme** + `SnapSlider` (`0..28f`, snap `16f`)
  - **Bar Boyutu:** `İnce (42)`, `Orta (56)`, `Geniş (68)` **3 hazır düğme** + Yükseklik `SnapSlider` (`36..72f`, snap `56f`) + **Bar Genişliği** `SnapSlider` (`0.60..1.0f`, snap `1.0f`)
  - **Bar Opaklığı:** `SnapSlider` (`0.15..1.0f`, snap `1.0f`)
  - **Anahtarlar:** `Kartta Uyku Barı` ve `Uyku Barı İç Metni` `AppSwitch` satırları

```kotlin
package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AppSwitch
import com.example.ui.components.SleepStatusHeaderPanel
import com.example.ui.components.SnapSlider
import com.example.ui.theme.OnSurfaceLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StudioColorPickerPanel
import com.example.ui.theme.colorToHex6
import com.example.util.ClockColorPalettes
import com.example.util.SleepSessionManager
import com.example.util.rememberBluetoothHeadsetStatus
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
internal fun SleepBarSettingsContent(
    primaryColor: Color
) {
    val context = LocalContext.current
    val btStatus = rememberBluetoothHeadsetStatus()
    LaunchedEffect(Unit) {
        SleepSessionManager.ensureLoaded(context)
    }

    val sleepColorId = ElementVisibilityManager.sleepBarColorId
    val sleepBarCornerRadiusDp = ElementVisibilityManager.sleepBarCornerRadiusDp
    val sleepBarHeightDp = ElementVisibilityManager.sleepBarHeightDp
    val sleepBarWidthFraction = ElementVisibilityManager.sleepBarWidthFraction
    val sleepBarAlpha = ElementVisibilityManager.sleepBarAlpha

    var selectedSleepSubTab by remember { mutableStateOf("style") }
    var previewForceBluetooth by remember { mutableStateOf(false) }

    val previewBgBrush = Brush.verticalGradient(listOf(Color(0xFF0E1726), Color(0xFF090D16)))
    val previewSleepBarColor = remember(sleepColorId, primaryColor) {
        SleepSessionManager.resolveBarColor(sleepColorId, primaryColor)
    }

    Column(
        modifier = Modifier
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
                modifier = Modifier.testTag("subheading_sleep_bar_preview")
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
                        .background(if (previewForceBluetooth) actionRed else actionRed.copy(alpha = 0.14f))
                        .border(width = 1.dp, color = actionRed, shape = pillShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = if (previewForceBluetooth) PureWhite else actionRed),
                            onClick = { previewForceBluetooth = !previewForceBluetooth }
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("sleep_bar_bt_preview_toggle_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Headphones,
                        contentDescription = "Bluetooth Testi",
                        tint = if (previewForceBluetooth) PureWhite else actionRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "BT Test",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = if (previewForceBluetooth) PureWhite else actionRed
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
                                ElementVisibilityManager.setSleepBarColorId(context, "turuncu")
                                ElementVisibilityManager.setSleepBarCornerRadiusDp(context, 16f)
                                ElementVisibilityManager.setSleepBarHeightDp(context, 56f)
                                ElementVisibilityManager.setSleepBarWidthFraction(context, 1.0f)
                                ElementVisibilityManager.setSleepBarAlpha(context, 1.0f)
                                ElementVisibilityManager.setCardSleepBarVisible(context, true)
                                ElementVisibilityManager.setSleepBarLabelVisible(context, true)
                                previewForceBluetooth = false
                            }
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("sleep_bar_reset_defaults_btn"),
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

        // 2. Canlı Önizleme Kutusu (Besmele + Uyku Barı + Sol Alt Sayı Önizlemesi)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(276.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(previewBgBrush)
                .border(1.dp, primaryColor.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("sleep_bar_live_preview"),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            SleepStatusHeaderPanel(
                showBesmele = true,
                showSleepBar = ElementVisibilityManager.showCardSleepBar,
                sleepBarColor = previewSleepBarColor,
                sleepBarCornerRadiusDp = sleepBarCornerRadiusDp,
                sleepBarHeightDp = sleepBarHeightDp,
                sleepBarWidthFraction = sleepBarWidthFraction,
                sleepBarAlpha = sleepBarAlpha,
                showSleepBarLabel = ElementVisibilityManager.showSleepBarLabel,
                showBluetooth = ElementVisibilityManager.showCardBluetooth,
                bluetoothStatus = btStatus,
                compact = false,
                previewForceBluetooth = previewForceBluetooth,
                isLightSurface = false,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "1",
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 48.sp,
                    lineHeight = 48.sp,
                    letterSpacing = (-1.5).sp,
                    color = previewSleepBarColor
                )
            )
        }

        // 3. Alt Sekmeler: Stil | Renk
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
                .testTag("sleep_bar_sub_tabs"),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            subTabs.forEach { (subId, label, icon) ->
                val isSelected = selectedSleepSubTab == subId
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
                            onClick = { selectedSleepSubTab = subId }
                        )
                        .padding(vertical = 9.dp)
                        .testTag("sleep_bar_subtab_$subId"),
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

        if (selectedSleepSubTab == "color") {
            // ================= RENK SEKMESİ (8'Lİ RENK PALETİ) =================
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Uyku Barı & Sayaç Rengi",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = OnSurfaceLight
                    ),
                    modifier = Modifier.testTag("subheading_sleep_bar_color")
                )

                val isDefaultOrange = sleepColorId == "turuncu" ||
                    sleepColorId.equals("#FF6B35", ignoreCase = true)
                val isThemeColor = sleepColorId == "tema"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val quickSleepPresets = listOf(
                        Triple("turuncu", "Varsayılan Turuncu", isDefaultOrange),
                        Triple("tema", "Uygulama Teması", isThemeColor)
                    )
                    quickSleepPresets.forEach { (presetId, presetLabel, active) ->
                        val chipShape = RoundedCornerShape(6.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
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
                                    onClick = {
                                        ElementVisibilityManager.setSleepBarColorId(context, presetId)
                                    }
                                )
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                                .testTag("sleep_bar_color_$presetId"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = presetLabel,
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

                StudioColorPickerPanel(
                    selectedColor = previewSleepBarColor,
                    onColorSelected = { pickedColor ->
                        ElementVisibilityManager.setSleepBarColorId(context, colorToHex6(pickedColor))
                    },
                    themeColor = primaryColor,
                    palettes = ClockColorPalettes.deskAndSleepPalettes,
                    showPaletteName = true,
                    showHexAndRgbInputs = true,
                    includeTransparentOptions = false
                )
            }
        } else {
            // ================= STİL SEKMESİ (4 KÖŞE DÜĞMESİ + SNAP SLIDER ÇUBUKLARI) =================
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
                        modifier = Modifier.testTag("subheading_sleep_bar_corner")
                    )
                    Text(
                        text = "${sleepBarCornerRadiusDp.roundToInt()} dp",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = primaryColor
                        ),
                        modifier = Modifier.testTag("sleep_bar_corner_value")
                    )
                }

                val sleepCornerPresets = listOf(
                    0f to "Kare",
                    8f to "Hafif",
                    16f to "Yuvarlak",
                    28f to "Kapsül"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    sleepCornerPresets.forEach { (presetRadius, label) ->
                        val isSelected = abs(sleepBarCornerRadiusDp - presetRadius) < 1.5f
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
                                    ElementVisibilityManager.setSleepBarCornerRadiusDp(context, presetRadius)
                                }
                                .padding(horizontal = 6.dp, vertical = 10.dp)
                                .testTag("sleep_bar_corner_preset_${presetRadius.toInt()}"),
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
                    value = sleepBarCornerRadiusDp,
                    onValueChange = { ElementVisibilityManager.setSleepBarCornerRadiusDp(context, it) },
                    valueRange = 0f..28f,
                    snapPoint = 16f,
                    thumbColor = primaryColor,
                    activeTrackColor = primaryColor,
                    modifier = Modifier
                        .height(24.dp)
                        .testTag("sleep_bar_corner_slider")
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
                        modifier = Modifier.testTag("subheading_sleep_bar_size")
                    )
                    Text(
                        text = "${sleepBarHeightDp.roundToInt()} dp",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = primaryColor
                        ),
                        modifier = Modifier.testTag("sleep_bar_height_value")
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
                        val isSelected = abs(sleepBarHeightDp - heightVal) < 2.5f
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
                                    ElementVisibilityManager.setSleepBarHeightDp(context, heightVal)
                                }
                                .padding(vertical = 10.dp)
                                .testTag("sleep_bar_size_$id"),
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
                    value = sleepBarHeightDp,
                    onValueChange = { ElementVisibilityManager.setSleepBarHeightDp(context, it) },
                    valueRange = 36f..72f,
                    snapPoint = 56f,
                    thumbColor = primaryColor,
                    activeTrackColor = primaryColor,
                    modifier = Modifier
                        .height(24.dp)
                        .testTag("sleep_bar_height_slider")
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
                        modifier = Modifier.testTag("subheading_sleep_bar_width")
                    )
                    Text(
                        text = "%${(sleepBarWidthFraction * 100f).roundToInt()}",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = primaryColor
                        ),
                        modifier = Modifier.testTag("sleep_bar_width_value")
                    )
                }
                SnapSlider(
                    value = sleepBarWidthFraction,
                    onValueChange = { ElementVisibilityManager.setSleepBarWidthFraction(context, it) },
                    valueRange = 0.60f..1.0f,
                    snapPoint = 1.0f,
                    thumbColor = primaryColor,
                    activeTrackColor = primaryColor,
                    modifier = Modifier
                        .height(24.dp)
                        .testTag("sleep_bar_width_slider")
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
                        modifier = Modifier.testTag("subheading_sleep_bar_opacity")
                    )
                    Text(
                        text = "%${(sleepBarAlpha * 100f).roundToInt()}",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = primaryColor
                        ),
                        modifier = Modifier.testTag("sleep_bar_opacity_value")
                    )
                }
                SnapSlider(
                    value = sleepBarAlpha,
                    onValueChange = { ElementVisibilityManager.setSleepBarAlpha(context, it) },
                    valueRange = 0.15f..1.0f,
                    snapPoint = 1.0f,
                    thumbColor = primaryColor,
                    activeTrackColor = primaryColor,
                    modifier = Modifier
                        .height(24.dp)
                        .testTag("sleep_bar_opacity_slider")
                )
            }

            HorizontalDivider(color = primaryColor.copy(alpha = 0.10f), thickness = 1.dp)

            // 4. Uyku Barı Anahtarları
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SleepBarToggleRow(
                    title = "Kartta Uyku Barı",
                    checked = ElementVisibilityManager.showCardSleepBar,
                    onCheckedChange = { ElementVisibilityManager.setCardSleepBarVisible(context, it) },
                    primaryColor = primaryColor,
                    tag = "sleep_bar_show_switch"
                )
                SleepBarToggleRow(
                    title = "Uyku Barı İç Metni",
                    checked = ElementVisibilityManager.showSleepBarLabel,
                    onCheckedChange = { ElementVisibilityManager.setSleepBarLabelVisible(context, it) },
                    primaryColor = primaryColor,
                    tag = "sleep_bar_show_label_switch"
                )
            }
        }
    }
}

@Composable
private fun SleepBarToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    primaryColor: Color,
    tag: String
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
            modifier = Modifier.testTag(tag)
        )
    }
}
```

---

## 12. Özet Kontrol Listesi (Diğer Projedeki Ajan İçin)
1. `Color.kt` içine `CardCounterOrange = Color(0xFFFF6B35)` ekle.
2. `ElementVisibilityManager.kt` içine `showCardCounter`, `showCardTitle`, `showCardSleepBar`, `sleepBarColorId`, `sleepBarCornerRadiusDp`, `sleepBarHeightDp`, `sleepBarWidthFraction`, `sleepBarAlpha`, `showSleepBarLabel`, `showCardBluetooth` alanlarını ve `load`/setter metotlarını ekle.
3. `ui/components/SnapSlider.kt` dosyasını birebir ekle (ayar çubuklarının buradaki görünümü için).
4. `ui/theme/StudioPalettes.kt`, `ui/theme/StudioColorPickerPanel.kt` ve `util/ClockColorPalettes.kt` dosyalarını birebir ekle (**8'li renk paleti** + HEX/RGB seçici için).
5. `util/SleepSessionManager.kt` dosyasını oluştur (`resolveBarColor` hem barı hem sol alt sayıyı boyar).
6. `ui/components/SleepStatusHeaderPanel.kt` dosyasını oluştur (**Saat ve Hava Durumu olmadan** Besmele + Uyku Kapsül Barı + BT Kulaklık içerir).
7. `ui/screens/SleepBarSettingsSection.kt` bileşenini Ayarlar'a bağla (Canlı Önizleme + Stil/Renk sekmeleri + **4 Köşe Kavisi Düğmesi** + **3 Boyut Düğmesi** + `SnapSlider` çubukları + 8'li Renk Paleti).
8. `HomeScreen.kt` içinde `sleepBarColor = SleepSessionManager.resolveBarColor(ElementVisibilityManager.sleepBarColorId, themeColor)` tanımla, üstte `SleepStatusHeaderPanel` ve altta `Alignment.BottomCenter` içinde `color = sleepBarColor` kullanan `64.sp` kalın sayı + altındaki `14.sp` ExtraBold büyük harf yazıyı bağla.
