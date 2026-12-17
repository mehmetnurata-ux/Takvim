package com.example.ui.components

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import java.util.Locale

enum class ZikirCounterStyle(
    val id: String,
    val label: String
) {
    STANDART("standart", "Standart"),
    KALIN_DIJITAL("kalin_dijital", "Kalın Dijital"),
    LED_7_SEGMENT("led_7_segment", "7-Segment");

    companion object {
        fun fromId(id: String): ZikirCounterStyle {
            return entries.firstOrNull { it.id == id } ?: LED_7_SEGMENT
        }

        fun next(currentId: String): ZikirCounterStyle {
            val all = entries
            val idx = all.indexOf(fromId(currentId))
            return all[(idx + 1) % all.size]
        }

        fun previous(currentId: String): ZikirCounterStyle {
            val all = entries
            val idx = all.indexOf(fromId(currentId))
            return all[(idx - 1 + all.size) % all.size]
        }
    }
}

data class ZikirCounterThemePreset(
    val id: String,
    val label: String,
    val bgHex: String,
    val bgAlpha: Float,
    val textHex: String,
    val accentHex: String,
    val borderWidth: Float,
    val borderHex: String,
    val borderAlpha: Float = 1f
)

enum class ZikirCounterSizePreset(
    val id: String,
    val label: String,
    val heightDp: Float,
    val widthFraction: Float,
    val scaleFactor: Float
) {
    KUCUK("kucuk", "Küçük", 86f, 0.78f, 0.60f),
    ORTA("orta", "Orta", 98f, 0.87f, 0.68f),
    BUYUK("buyuk", "Büyük", 110f, 0.96f, 0.75f);

    companion object {
        fun fromId(id: String): ZikirCounterSizePreset {
            return entries.firstOrNull { it.id == id } ?: BUYUK
        }
    }
}

data class ZikirCounterConfig(
    val counterStyleId: String = ZikirCounterStyle.LED_7_SEGMENT.id,
    val shapeId: String = "hafif",
    val cornerRadiusDp: Float = 12f,
    val sizePresetId: String = ZikirCounterSizePreset.BUYUK.id,
    val heightDp: Float = ZikirCounterSizePreset.BUYUK.heightDp,
    val widthFraction: Float = ZikirCounterSizePreset.BUYUK.widthFraction,
    val scaleFactor: Float = ZikirCounterSizePreset.BUYUK.scaleFactor,
    val themePresetId: String = "dark",
    val bgColorHex: String = "#18191B",
    val bgAlpha: Float = 1.0f,
    val textColorHex: String = "#FFFFFF",
    val accentColorHex: String = "#FFFFFF",
    val borderWidthDp: Float = 0f,
    val borderColorHex: String = "#FFFFFF",
    val borderAlpha: Float = 1f,
    val feedbackMode: String = "vibrate", // "sound", "silent", "vibrate"
    val showTitle: Boolean = true,
    val showReset: Boolean = true,
    val showFeedbackBar: Boolean = true,
    val posXFraction: Float = 0.5f,
    val posYFraction: Float = -1f,
    val isPositionLocked: Boolean = false
)

object ZikirCounterPreferences {
    private const val PREFS_NAME = "zikir_reader_counter_prefs"
    private const val PREFIX = "rc_"

    const val FEEDBACK_SOUND = "sound"
    const val FEEDBACK_SILENT = "silent"
    const val FEEDBACK_VIBRATE = "vibrate"

    var config by mutableStateOf(ZikirCounterConfig())
        private set

    private var isLoaded = false

    fun getThemePresets(primaryHex: String): List<ZikirCounterThemePreset> = listOf(
        ZikirCounterThemePreset("dark", "Koyu", "#18191B", 1f, "#FFFFFF", "#FFFFFF", 0f, "#FFFFFF"),
        ZikirCounterThemePreset("theme", "Tema", primaryHex, 1f, "#FFFFFF", "#FFFFFF", 0f, "#FFFFFF"),
        ZikirCounterThemePreset("light", "Açık", "#FFFFFF", 1f, "#0F172A", primaryHex, 1f, "#E2E8F0"),
        ZikirCounterThemePreset("navy", "Gece", "#0A192F", 1f, "#F8FAFC", "#38BDF8", 1f, "#1E3A5F"),
        ZikirCounterThemePreset("emerald", "Zümrüt", "#064E3B", 1f, "#ECFDF5", "#D4AF37", 1f, "#10B981"),
        ZikirCounterThemePreset("glass", "Cam", "#0F172A", 0.30f, "#FFFFFF", "#FFFFFF", 1f, "#FFFFFF", borderAlpha = 0.52f),
        ZikirCounterThemePreset("frosted_dark", "Koyu Buzlu", "#0F172A", 0.82f, "#FFFFFF", "#FFFFFF", 0f, "#FFFFFF")
    )

    fun nextThemePreset(currentId: String, primaryHex: String): ZikirCounterThemePreset {
        val all = getThemePresets(primaryHex)
        val idx = all.indexOfFirst { it.id == currentId }.let { if (it >= 0) it else 0 }
        return all[(idx + 1) % all.size]
    }

    fun previousThemePreset(currentId: String, primaryHex: String): ZikirCounterThemePreset {
        val all = getThemePresets(primaryHex)
        val idx = all.indexOfFirst { it.id == currentId }.let { if (it >= 0) it else 0 }
        return all[(idx - 1 + all.size) % all.size]
    }

    fun load(context: Context): ZikirCounterConfig {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val rawHeight = prefs.getFloat("${PREFIX}height_dp", ZikirCounterSizePreset.BUYUK.heightDp).coerceIn(82f, 196f)
        val rawWidth = prefs.getFloat("${PREFIX}width_fraction", ZikirCounterSizePreset.BUYUK.widthFraction).coerceIn(0.60f, 1.0f)
        val rawScale = prefs.getFloat("${PREFIX}scale_factor", ZikirCounterSizePreset.BUYUK.scaleFactor).coerceIn(0.55f, 1.25f)
        val rawSizeId = prefs.getString("${PREFIX}size_preset_id", ZikirCounterSizePreset.BUYUK.id)
            ?: ZikirCounterSizePreset.BUYUK.id
        val normalizedSizeId = if (rawSizeId == "kucuk" && rawHeight >= 109f) {
            ZikirCounterSizePreset.BUYUK.id
        } else {
            ZikirCounterSizePreset.fromId(rawSizeId).id
        }
        val rawThemePresetId = prefs.getString("${PREFIX}theme_preset_id", "dark") ?: "dark"
        val rawBgAlpha = prefs.getFloat("${PREFIX}bg_alpha", 1.0f).coerceIn(0f, 1f)
        val rawBorderAlpha = prefs.getFloat("${PREFIX}border_alpha", 1.0f).coerceIn(0f, 1f)
        val needsGlassUpgrade = rawThemePresetId == "glass" &&
            (kotlin.math.abs(rawBgAlpha - 0.55f) < 0.01f || kotlin.math.abs(rawBorderAlpha - 1.0f) < 0.01f)
        val loaded = ZikirCounterConfig(
            counterStyleId = prefs.getString("${PREFIX}style_id", ZikirCounterStyle.LED_7_SEGMENT.id)
                ?: ZikirCounterStyle.LED_7_SEGMENT.id,
            shapeId = prefs.getString("${PREFIX}shape_id", "hafif") ?: "hafif",
            cornerRadiusDp = prefs.getFloat("${PREFIX}corner_radius_dp", 12f).coerceIn(0f, 40f),
            sizePresetId = normalizedSizeId,
            heightDp = rawHeight,
            widthFraction = rawWidth,
            scaleFactor = rawScale,
            themePresetId = rawThemePresetId,
            bgColorHex = prefs.getString("${PREFIX}bg_color_hex", "#18191B") ?: "#18191B",
            bgAlpha = if (needsGlassUpgrade) 0.30f else rawBgAlpha,
            textColorHex = prefs.getString("${PREFIX}text_color_hex", "#FFFFFF") ?: "#FFFFFF",
            accentColorHex = prefs.getString("${PREFIX}accent_color_hex", "#FFFFFF") ?: "#FFFFFF",
            borderWidthDp = prefs.getFloat("${PREFIX}border_width_dp", 0f).coerceIn(0f, 4f),
            borderColorHex = prefs.getString("${PREFIX}border_color_hex", "#FFFFFF") ?: "#FFFFFF",
            borderAlpha = if (needsGlassUpgrade) 0.52f else rawBorderAlpha,
            feedbackMode = prefs.getString("${PREFIX}feedback_mode", FEEDBACK_VIBRATE) ?: FEEDBACK_VIBRATE,
            showTitle = prefs.getBoolean("${PREFIX}show_title", true),
            showReset = prefs.getBoolean("${PREFIX}show_reset", true),
            showFeedbackBar = prefs.getBoolean("${PREFIX}show_feedback_bar", true),
            posXFraction = prefs.getFloat("${PREFIX}pos_x_fraction", 0.5f).coerceIn(0f, 1f),
            posYFraction = prefs.getFloat("${PREFIX}pos_y_fraction", -1f).let {
                if (it < 0f) -1f else it.coerceIn(0f, 1f)
            },
            isPositionLocked = prefs.getBoolean("${PREFIX}is_position_locked", false)
        )
        if (needsGlassUpgrade) {
            save(context, loaded)
        }
        config = loaded
        isLoaded = true
        return loaded
    }

    fun update(context: Context, transform: (ZikirCounterConfig) -> ZikirCounterConfig) {
        val current = if (!isLoaded) load(context) else config
        val updated = transform(current)
        config = updated
        save(context, updated)
    }

    fun applyThemePreset(context: Context, preset: ZikirCounterThemePreset) {
        update(context) {
            it.copy(
                themePresetId = preset.id,
                bgColorHex = preset.bgHex,
                bgAlpha = preset.bgAlpha,
                textColorHex = preset.textHex,
                accentColorHex = preset.accentHex,
                borderWidthDp = preset.borderWidth,
                borderColorHex = preset.borderHex,
                borderAlpha = preset.borderAlpha
            )
        }
    }

    fun applySizePreset(context: Context, preset: ZikirCounterSizePreset) {
        update(context) {
            it.copy(
                sizePresetId = preset.id,
                heightDp = preset.heightDp,
                widthFraction = preset.widthFraction,
                scaleFactor = preset.scaleFactor
            )
        }
    }

    fun setPosition(context: Context, xFraction: Float, yFraction: Float) {
        update(context) {
            it.copy(
                posXFraction = xFraction.coerceIn(0f, 1f),
                posYFraction = yFraction.coerceIn(0f, 1f)
            )
        }
    }

    fun setPositionLocked(context: Context, locked: Boolean) {
        update(context) {
            if (locked) {
                it.copy(
                    isPositionLocked = true,
                    posXFraction = 0.5f,
                    posYFraction = -1f
                )
            } else {
                it.copy(isPositionLocked = false)
            }
        }
    }

    fun setFeedbackMode(context: Context, mode: String) {
        val valid = when (mode) {
            FEEDBACK_SOUND, FEEDBACK_SILENT, FEEDBACK_VIBRATE -> mode
            else -> FEEDBACK_VIBRATE
        }
        update(context) { it.copy(feedbackMode = valid) }
        if (valid != FEEDBACK_SILENT) {
            triggerFeedback(context, valid)
        }
    }

    fun resetSettingsToDefault(context: Context) {
        val defaults = ZikirCounterConfig()
        config = defaults
        save(context, defaults)
    }

    fun loadCount(context: Context, counterKey: String): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt("count_$counterKey", 0).coerceAtLeast(0)
    }

    fun saveCount(context: Context, counterKey: String, count: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt("count_$counterKey", count.coerceAtLeast(0)).apply()
    }

    fun triggerFeedback(context: Context, mode: String = config.feedbackMode, durationMs: Long = 22L) {
        when (mode) {
            FEEDBACK_VIBRATE -> {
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
            FEEDBACK_SOUND -> {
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

    private fun save(context: Context, c: ZikirCounterConfig) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString("${PREFIX}style_id", c.counterStyleId)
            .putString("${PREFIX}shape_id", c.shapeId)
            .putFloat("${PREFIX}corner_radius_dp", c.cornerRadiusDp)
            .putString("${PREFIX}size_preset_id", c.sizePresetId)
            .putFloat("${PREFIX}height_dp", c.heightDp)
            .putFloat("${PREFIX}width_fraction", c.widthFraction)
            .putFloat("${PREFIX}scale_factor", c.scaleFactor)
            .putString("${PREFIX}theme_preset_id", c.themePresetId)
            .putString("${PREFIX}bg_color_hex", c.bgColorHex)
            .putFloat("${PREFIX}bg_alpha", c.bgAlpha)
            .putString("${PREFIX}text_color_hex", c.textColorHex)
            .putString("${PREFIX}accent_color_hex", c.accentColorHex)
            .putFloat("${PREFIX}border_width_dp", c.borderWidthDp)
            .putString("${PREFIX}border_color_hex", c.borderColorHex)
            .putFloat("${PREFIX}border_alpha", c.borderAlpha)
            .putString("${PREFIX}feedback_mode", c.feedbackMode)
            .putBoolean("${PREFIX}show_title", c.showTitle)
            .putBoolean("${PREFIX}show_reset", c.showReset)
            .putBoolean("${PREFIX}show_feedback_bar", c.showFeedbackBar)
            .putFloat("${PREFIX}pos_x_fraction", c.posXFraction)
            .putFloat("${PREFIX}pos_y_fraction", c.posYFraction)
            .putBoolean("${PREFIX}is_position_locked", c.isPositionLocked)
            .apply()
    }

    fun resolveAmoledColors(config: ZikirCounterConfig, primaryHex: String): Pair<String, String> {
        fun readableHexOnBlack(hex: String, fallback: String = "#FFFFFF"): String {
            val parsed = parseColorSafe(hex, Color.White)
            return if (parsed.luminance() >= 0.06f) hex else fallback
        }

        return when (config.themePresetId) {
            "theme" -> {
                val safeTheme = readableHexOnBlack(primaryHex)
                safeTheme to safeTheme
            }
            "light" -> {
                "#FFFFFF" to readableHexOnBlack(config.accentColorHex)
            }
            else -> {
                val safeText = readableHexOnBlack(config.textColorHex)
                val safeAccent = readableHexOnBlack(config.accentColorHex, fallback = safeText)
                safeText to safeAccent
            }
        }
    }

    fun parseColorSafe(hex: String, fallback: Color): Color {
        return try {
            val cleaned = if (hex.startsWith("#")) hex else "#$hex"
            Color(android.graphics.Color.parseColor(cleaned))
        } catch (_: Exception) {
            fallback
        }
    }

    fun toHex(color: Color): String {
        val r = (color.red * 255).toInt().coerceIn(0, 255)
        val g = (color.green * 255).toInt().coerceIn(0, 255)
        val b = (color.blue * 255).toInt().coerceIn(0, 255)
        return String.format(Locale.US, "#%02X%02X%02X", r, g, b)
    }
}
