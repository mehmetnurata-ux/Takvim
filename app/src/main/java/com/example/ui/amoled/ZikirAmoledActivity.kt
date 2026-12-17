package com.example.ui.amoled

import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.launch

enum class AmoledCounterStyle(val id: String) {
    STANDART("standart"),
    KALIN_DIJITAL("kalin_dijital"),
    LED_7_SEGMENT("led_7_segment");

    companion object {
        fun fromId(id: String): AmoledCounterStyle {
            return entries.firstOrNull { it.id == id } ?: LED_7_SEGMENT
        }
    }
}

data class AmoledZikirState(
    val count: Int = 0,
    val feedbackMode: String = FEEDBACK_VIBRATE, // "sound", "silent", "vibrate"
    val styleId: String = AmoledCounterStyle.LED_7_SEGMENT.id,
    val stealthMode: Boolean = false,
    val textColorHex: String = "#FFFFFF",
    val accentColorHex: String = "#FFFFFF"
) {
    companion object {
        const val FEEDBACK_SOUND = "sound"
        const val FEEDBACK_SILENT = "silent"
        const val FEEDBACK_VIBRATE = "vibrate"
    }
}

object AmoledZikirPrefs {
    private const val PREFS_NAME = "amoled_zikir_prefs"
    private const val KEY_COUNT = "amoled_count"
    private const val KEY_FEEDBACK = "amoled_feedback_mode"
    private const val KEY_STYLE = "amoled_style_id"
    private const val KEY_STEALTH = "amoled_stealth_mode"
    private const val KEY_TEXT_COLOR = "amoled_text_color"
    private const val KEY_ACCENT_COLOR = "amoled_accent_color"

    var state by mutableStateOf(AmoledZikirState())
        private set

    fun load(context: Context, counterKey: String = "default"): AmoledZikirState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val loaded = AmoledZikirState(
            count = prefs.getInt("${KEY_COUNT}_$counterKey", 0).coerceAtLeast(0),
            feedbackMode = prefs.getString(KEY_FEEDBACK, AmoledZikirState.FEEDBACK_VIBRATE)
                ?: AmoledZikirState.FEEDBACK_VIBRATE,
            styleId = prefs.getString(KEY_STYLE, AmoledCounterStyle.LED_7_SEGMENT.id)
                ?: AmoledCounterStyle.LED_7_SEGMENT.id,
            stealthMode = prefs.getBoolean(KEY_STEALTH, false),
            textColorHex = prefs.getString(KEY_TEXT_COLOR, "#FFFFFF") ?: "#FFFFFF",
            accentColorHex = prefs.getString(KEY_ACCENT_COLOR, "#FFFFFF") ?: "#FFFFFF"
        )
        state = loaded
        return loaded
    }

    fun increment(context: Context, counterKey: String = "default"): AmoledZikirState {
        val current = state
        val updated = current.copy(count = (current.count + 1).coerceAtMost(999_999))
        state = updated
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt("${KEY_COUNT}_$counterKey", updated.count)
            .apply()
        triggerFeedback(context, updated.feedbackMode)
        return updated
    }

    fun reset(context: Context, counterKey: String = "default"): AmoledZikirState {
        val current = state
        val updated = current.copy(count = 0)
        state = updated
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt("${KEY_COUNT}_$counterKey", 0)
            .apply()
        if (current.feedbackMode == AmoledZikirState.FEEDBACK_VIBRATE) {
            triggerFeedback(context, AmoledZikirState.FEEDBACK_VIBRATE, durationMs = 40L)
        }
        return updated
    }

    fun setFeedbackMode(context: Context, mode: String): AmoledZikirState {
        val valid = when (mode) {
            AmoledZikirState.FEEDBACK_SOUND,
            AmoledZikirState.FEEDBACK_SILENT,
            AmoledZikirState.FEEDBACK_VIBRATE -> mode
            else -> AmoledZikirState.FEEDBACK_VIBRATE
        }
        val updated = state.copy(feedbackMode = valid)
        state = updated
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_FEEDBACK, valid)
            .apply()
        if (valid != AmoledZikirState.FEEDBACK_SILENT) {
            triggerFeedback(context, valid)
        }
        return updated
    }

    fun setStealthMode(context: Context, enabled: Boolean): AmoledZikirState {
        val updated = state.copy(stealthMode = enabled)
        state = updated
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_STEALTH, enabled)
            .apply()
        return updated
    }

    fun applyColorsAndStyle(
        context: Context,
        styleId: String? = null,
        textColorHex: String? = null,
        accentColorHex: String? = null
    ) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        var updated = state
        if (!styleId.isNullOrBlank()) {
            updated = updated.copy(styleId = styleId)
            prefs.putString(KEY_STYLE, styleId)
        }
        if (!textColorHex.isNullOrBlank()) {
            updated = updated.copy(textColorHex = textColorHex)
            prefs.putString(KEY_TEXT_COLOR, textColorHex)
        }
        if (!accentColorHex.isNullOrBlank()) {
            updated = updated.copy(accentColorHex = accentColorHex)
            prefs.putString(KEY_ACCENT_COLOR, accentColorHex)
        }
        state = updated
        prefs.apply()
    }

    fun parseColorSafe(hex: String, fallback: Color): Color {
        return try {
            Color(AndroidColor.parseColor(hex))
        } catch (_: Exception) {
            fallback
        }
    }

    fun triggerFeedback(context: Context, mode: String, durationMs: Long = 22L) {
        when (mode) {
            AmoledZikirState.FEEDBACK_VIBRATE -> {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                        vm?.defaultVibrator?.vibrate(
                            VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            vibrator?.vibrate(
                                VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                            )
                        } else {
                            @Suppress("DEPRECATION")
                            vibrator?.vibrate(durationMs)
                        }
                    }
                } catch (_: Exception) {
                }
            }
            AmoledZikirState.FEEDBACK_SOUND -> {
                try {
                    val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 65)
                    tg.startTone(ToneGenerator.TONE_PROP_BEEP, 35)
                    Handler(Looper.getMainLooper()).postDelayed({
                        try {
                            tg.release()
                        } catch (_: Exception) {
                        }
                    }, 120L)
                } catch (_: Exception) {
                }
            }
            else -> Unit
        }
    }
}

class ZikirAmoledActivity : ComponentActivity() {

    companion object {
        const val EXTRA_COUNTER_KEY = "extra_counter_key"
        const val EXTRA_STYLE_ID = "extra_style_id"
        const val EXTRA_TEXT_COLOR_HEX = "extra_text_color_hex"
        const val EXTRA_ACCENT_COLOR_HEX = "extra_accent_color_hex"

        fun createIntent(
            context: Context,
            counterKey: String = "default",
            styleId: String? = null,
            textColorHex: String? = null,
            accentColorHex: String? = null
        ): Intent {
            return Intent(context, ZikirAmoledActivity::class.java).apply {
                putExtra(EXTRA_COUNTER_KEY, counterKey)
                if (!styleId.isNullOrBlank()) putExtra(EXTRA_STYLE_ID, styleId)
                if (!textColorHex.isNullOrBlank()) putExtra(EXTRA_TEXT_COLOR_HEX, textColorHex)
                if (!accentColorHex.isNullOrBlank()) putExtra(EXTRA_ACCENT_COLOR_HEX, accentColorHex)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.BLACK),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.BLACK)
        )
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        hideSystemBars()

        val counterKey = intent.getStringExtra(EXTRA_COUNTER_KEY) ?: "default"
        val styleId = intent.getStringExtra(EXTRA_STYLE_ID)
        val textColorHex = intent.getStringExtra(EXTRA_TEXT_COLOR_HEX)
        val accentColorHex = intent.getStringExtra(EXTRA_ACCENT_COLOR_HEX)

        setContent {
            ZikirAmoledFullScreenView(
                counterKey = counterKey,
                initialStyleId = styleId,
                initialTextColorHex = textColorHex,
                initialAccentColorHex = accentColorHex,
                onClose = { finish() }
            )
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    private fun hideSystemBars() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}

private class SonarWave(val progress: Animatable<Float, *> = Animatable(0f))

@Composable
fun ZikirAmoledFullScreenView(
    counterKey: String = "default",
    initialStyleId: String? = null,
    initialTextColorHex: String? = null,
    initialAccentColorHex: String? = null,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(counterKey, initialStyleId, initialTextColorHex, initialAccentColorHex) {
        AmoledZikirPrefs.load(context, counterKey)
        AmoledZikirPrefs.applyColorsAndStyle(
            context = context,
            styleId = initialStyleId,
            textColorHex = initialTextColorHex,
            accentColorHex = initialAccentColorHex
        )
    }

    val state = AmoledZikirPrefs.state
    val rawFg = AmoledZikirPrefs.parseColorSafe(state.textColorHex, Color.White)
    val fgColor = if (rawFg.luminance() < 0.06f) Color.White else rawFg
    val rawAccent = AmoledZikirPrefs.parseColorSafe(state.accentColorHex, fgColor)
    val accentColor = if (rawAccent.luminance() < 0.06f) Color.White else rawAccent
    val counterStyle = AmoledCounterStyle.fromId(state.styleId)
    val countText = when (counterStyle) {
        AmoledCounterStyle.LED_7_SEGMENT -> state.count.toString().padStart(4, '0')
        else -> state.count.toString()
    }

    val activeWaves = remember { mutableStateListOf<SonarWave>() }
    var isScreenBlackedOut by remember(state.stealthMode) {
        mutableStateOf(state.stealthMode)
    }

    fun triggerZikirWithSonar() {
        AmoledZikirPrefs.increment(context, counterKey)
        if (!isScreenBlackedOut) {
            val wave = SonarWave()
            activeWaves.add(wave)
            scope.launch {
                wave.progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing)
                )
                activeWaves.remove(wave)
            }
        }
    }

    val cutoutTop = WindowInsets.displayCutout.asPaddingValues().calculateTopPadding()
    val topBarPadding = if (cutoutTop > 0.dp) cutoutTop else 10.dp

    // Tam ekran saf #000000 AMOLED yüzey:
    // Tek dokunuş -> zikir çeker (ekran tamamen karartılmışken bile aktif)
    // Çift dokunuş -> tüm yazı ve düğmeleri gizler / tekrar görünür yapar
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(counterKey) {
                detectTapGestures(
                    onTap = { triggerZikirWithSonar() },
                    onDoubleTap = {
                        val nextHidden = !isScreenBlackedOut
                        isScreenBlackedOut = nextHidden
                        AmoledZikirPrefs.setStealthMode(context, nextHidden)
                    }
                )
            }
            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
            .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
            .padding(start = 24.dp, end = 24.dp, top = topBarPadding, bottom = 20.dp)
            .testTag("zikir_amoled_fullscreen_root")
    ) {
        if (!isScreenBlackedOut) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Üst Bar: Başlık ve Kapat
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "AMOLED Zikirmatik",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = fgColor.copy(alpha = 0.55f)
                        )
                    )

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .testTag("zikir_amoled_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tam Ekrandan Çık",
                            tint = fgColor.copy(alpha = 0.78f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Üst-Orta Alan: Büyük AMOLED Sayaç
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.78f),
                    contentAlignment = Alignment.Center
                ) {
                    when (counterStyle) {
                        AmoledCounterStyle.LED_7_SEGMENT -> {
                            AmoledSevenSegmentDisplay(
                                text = countText,
                                activeColor = fgColor,
                                inactiveColor = fgColor.copy(alpha = 0.08f),
                                modifier = Modifier
                                    .fillMaxWidth(0.86f)
                                    .height(96.dp)
                            )
                        }
                        AmoledCounterStyle.KALIN_DIJITAL -> {
                            Text(
                                text = countText,
                                maxLines = 1,
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 74.sp,
                                    color = fgColor,
                                    letterSpacing = 2.sp,
                                    fontFeatureSettings = "tnum"
                                )
                            )
                        }
                        AmoledCounterStyle.STANDART -> {
                            Text(
                                text = countText,
                                maxLines = 1,
                                style = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Light,
                                    fontSize = 78.sp,
                                    color = fgColor,
                                    letterSpacing = 1.sp,
                                    fontFeatureSettings = "tnum"
                                )
                            )
                        }
                    }
                }

                // Orta-Alt Başparmak Bölgesi: Sonar Dalgalı AMOLED Zikir Düğmesi
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(264.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val baseR = 88.dp.toPx()
                        val maxExpand = 110.dp.toPx()
                        activeWaves.forEach { wave ->
                            val p = wave.progress.value
                            val primaryAlpha = (1f - p).coerceIn(0f, 1f) * 0.72f
                            val primaryRadius = baseR + maxExpand * p
                            drawCircle(
                                color = accentColor.copy(alpha = primaryAlpha),
                                radius = primaryRadius,
                                center = center,
                                style = Stroke(width = (3.2f * (1f - p * 0.55f)).dp.toPx())
                            )

                            val secondaryP = ((p - 0.18f) / 0.82f).coerceIn(0f, 1f)
                            if (secondaryP > 0f) {
                                val secondaryAlpha = (1f - secondaryP).coerceIn(0f, 1f) * 0.40f
                                val secondaryRadius = baseR + maxExpand * 0.85f * secondaryP
                                drawCircle(
                                    color = accentColor.copy(alpha = secondaryAlpha),
                                    radius = secondaryRadius,
                                    center = center,
                                    style = Stroke(width = (1.8f * (1f - secondaryP * 0.5f)).dp.toPx())
                                )
                            }
                        }
                    }

                    // Pil dostu saf siyah içi boş ince halkalı AMOLED Zikir düğmesi
                    Box(
                        modifier = Modifier
                            .size(196.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, accentColor.copy(alpha = 0.35f), CircleShape)
                            .padding(10.dp)
                            .clip(CircleShape)
                            .background(Color.Black)
                            .border(2.5.dp, accentColor, CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = accentColor),
                                onClick = { triggerZikirWithSonar() }
                            )
                            .testTag("zikir_amoled_tap_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "+1",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 46.sp,
                                    color = accentColor
                                )
                            )
                            Text(
                                text = "ZİKİR",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = accentColor.copy(alpha = 0.72f),
                                    letterSpacing = 2.sp
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Alt Bar: Sesli | Sessiz | Titreşim | Sıfırla
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val modes: List<Triple<String, String, ImageVector>> = listOf(
                        Triple(AmoledZikirState.FEEDBACK_SOUND, "Sesli", Icons.AutoMirrored.Filled.VolumeUp),
                        Triple(AmoledZikirState.FEEDBACK_SILENT, "Sessiz", Icons.AutoMirrored.Filled.VolumeOff),
                        Triple(AmoledZikirState.FEEDBACK_VIBRATE, "Titreşim", Icons.Default.Vibration)
                    )
                    modes.forEach { (modeId, label, icon) ->
                        val isSelected = state.feedbackMode == modeId
                        val pillShape = RoundedCornerShape(12.dp)
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(pillShape)
                                .background(Color.Black)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = accentColor),
                                    onClick = { AmoledZikirPrefs.setFeedbackMode(context, modeId) }
                                )
                                .padding(horizontal = 4.dp)
                                .testTag("zikir_amoled_mode_$modeId"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (isSelected) accentColor else fgColor.copy(alpha = 0.45f),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.5.sp,
                                    color = if (isSelected) accentColor else fgColor.copy(alpha = 0.45f)
                                )
                            )
                        }
                    }

                    val resetShape = RoundedCornerShape(12.dp)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(resetShape)
                            .background(Color.Black)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = fgColor),
                                onClick = { AmoledZikirPrefs.reset(context, counterKey) }
                            )
                            .padding(horizontal = 4.dp)
                            .testTag("zikir_amoled_reset_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Sıfırla",
                            tint = fgColor.copy(alpha = 0.72f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Sıfırla",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp,
                                color = fgColor.copy(alpha = 0.72f)
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AmoledSevenSegmentDisplay(
    text: String,
    activeColor: Color,
    inactiveColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val digitCount = text.length.coerceAtLeast(1)
        val totalParts = digitCount + (digitCount - 1) * 0.20f
        val maxDigitWFromW = size.width / totalParts
        val maxDigitWFromH = size.height / 1.72f
        val digitW = minOf(maxDigitWFromW, maxDigitWFromH).coerceAtLeast(8f)
        val digitH = digitW * 1.72f
        val gap = digitW * 0.20f
        val totalW = digitCount * digitW + (digitCount - 1) * gap
        var cursorX = (size.width - totalW) / 2f
        val topY = (size.height - digitH) / 2f

        val t = minOf(digitW * 0.21f, digitH * 0.115f)
        val halfT = t / 2f
        val segGap = t * 0.22f
        val midY = topY + digitH / 2f

        fun drawHoriz(x1: Float, x2: Float, yc: Float, color: Color) {
            val sx = x1 + segGap
            val ex = x2 - segGap
            if (ex <= sx + t) return
            val path = Path().apply {
                moveTo(sx, yc)
                lineTo(sx + halfT, yc - halfT)
                lineTo(ex - halfT, yc - halfT)
                lineTo(ex, yc)
                lineTo(ex - halfT, yc + halfT)
                lineTo(sx + halfT, yc + halfT)
                close()
            }
            drawPath(path, color)
        }

        fun drawVert(xc: Float, y1: Float, y2: Float, color: Color) {
            val sy = y1 + segGap
            val ey = y2 - segGap
            if (ey <= sy + t) return
            val path = Path().apply {
                moveTo(xc, sy)
                lineTo(xc + halfT, sy + halfT)
                lineTo(xc + halfT, ey - halfT)
                lineTo(xc, ey)
                lineTo(xc - halfT, ey - halfT)
                lineTo(xc - halfT, sy + halfT)
                close()
            }
            drawPath(path, color)
        }

        text.forEach { ch ->
            val mask = when (ch) {
                '0' -> 0b0111111
                '1' -> 0b0000110
                '2' -> 0b1011011
                '3' -> 0b1001111
                '4' -> 0b1100110
                '5' -> 0b1101101
                '6' -> 0b1111101
                '7' -> 0b0000111
                '8' -> 0b1111111
                '9' -> 0b1101111
                else -> 0
            }
            fun cFor(bit: Int) = if ((mask and (1 shl bit)) != 0) activeColor else inactiveColor

            drawHoriz(cursorX + halfT, cursorX + digitW - halfT, topY + halfT, cFor(0))
            drawHoriz(cursorX + halfT, cursorX + digitW - halfT, topY + digitH - halfT, cFor(3))
            drawHoriz(cursorX + halfT, cursorX + digitW - halfT, midY, cFor(6))
            drawVert(cursorX + halfT, topY + halfT, midY, cFor(5))
            drawVert(cursorX + digitW - halfT, topY + halfT, midY, cFor(1))
            drawVert(cursorX + halfT, midY, topY + digitH - halfT, cFor(4))
            drawVert(cursorX + digitW - halfT, midY, topY + digitH - halfT, cFor(2))

            cursorX += digitW + gap
        }
    }
}
