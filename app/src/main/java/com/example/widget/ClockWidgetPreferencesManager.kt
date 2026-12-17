package com.example.widget

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.data.preferences.AppPreferencesManager

data class ClockWidgetConfig(
    val clockStyleId: String = "led_7_segment",
    val showDate: Boolean = true,
    val showYearDay: Boolean = true,
    val showDreamStatus: Boolean = true,
    val showSeconds: Boolean = true,
    val showProgressBar: Boolean = true,
    val showLightDepth: Boolean = true,
    val cornerRadiusDp: Float = 22f,
    val scaleFactor: Float = 1.0f,
    val widgetHeightDp: Float = 160f,
    val widgetWidthFraction: Float = 0.96f,
    val bgColorHex: String = "#18191B",
    val bgAlpha: Float = 1.0f,
    val textColorHex: String = "#FFFFFF",
    val accentColorHex: String = "#FF6B35",
    val borderColorHex: String = "#FFFFFF",
    val borderWidthDp: Float = 0f,
    val borderGlowStyleId: String = "none"
)

object ClockWidgetPreferencesManager {
    private const val PREF_NAME = "clock_widget_prefs"

    private const val KEY_CLOCK_STYLE = "clock_style_id"
    private const val KEY_SHOW_DATE = "show_date"
    private const val KEY_SHOW_YEAR_DAY = "show_year_day"
    private const val KEY_SHOW_DREAM_STATUS = "show_dream_status"
    private const val KEY_SHOW_SECONDS = "show_seconds"
    private const val KEY_SHOW_PROGRESS_BAR = "show_progress_bar"
    private const val KEY_SHOW_LIGHT_DEPTH = "show_light_depth"
    private const val KEY_CORNER_RADIUS = "corner_radius_dp"
    private const val KEY_SCALE_FACTOR = "scale_factor"
    private const val KEY_WIDGET_HEIGHT = "widget_height_dp"
    private const val KEY_WIDGET_WIDTH = "widget_width_fraction"
    private const val KEY_BG_COLOR = "bg_color_hex"
    private const val KEY_BG_ALPHA = "bg_alpha"
    private const val KEY_TEXT_COLOR = "text_color_hex"
    private const val KEY_ACCENT_COLOR = "accent_color_hex"
    private const val KEY_BORDER_COLOR = "border_color_hex"
    private const val KEY_BORDER_WIDTH = "border_width_dp"
    private const val KEY_BORDER_GLOW = "border_glow_style_id"

    var configState by mutableStateOf(ClockWidgetConfig())
        private set

    private var isLoaded = false

    private fun prefs(context: Context): SharedPreferences =
        AppPreferencesManager.prefsByName(context, PREF_NAME)

    fun load(context: Context): ClockWidgetConfig {
        val p = prefs(context)
        val loaded = ClockWidgetConfig(
            clockStyleId = p.getString(KEY_CLOCK_STYLE, "led_7_segment") ?: "led_7_segment",
            showDate = p.getBoolean(KEY_SHOW_DATE, true),
            showYearDay = p.getBoolean(KEY_SHOW_YEAR_DAY, true),
            showDreamStatus = p.getBoolean(KEY_SHOW_DREAM_STATUS, true),
            showSeconds = p.getBoolean(KEY_SHOW_SECONDS, true),
            showProgressBar = p.getBoolean(KEY_SHOW_PROGRESS_BAR, true),
            showLightDepth = p.getBoolean(KEY_SHOW_LIGHT_DEPTH, true),
            cornerRadiusDp = p.getFloat(KEY_CORNER_RADIUS, 22f).coerceIn(0f, 36f),
            scaleFactor = p.getFloat(KEY_SCALE_FACTOR, 1.0f).coerceIn(0.75f, 1.25f),
            widgetHeightDp = p.getFloat(KEY_WIDGET_HEIGHT, 160f).coerceIn(110f, 196f),
            widgetWidthFraction = p.getFloat(KEY_WIDGET_WIDTH, 0.96f).coerceIn(0.60f, 1.0f),
            bgColorHex = p.getString(KEY_BG_COLOR, "#18191B") ?: "#18191B",
            bgAlpha = p.getFloat(KEY_BG_ALPHA, 1.0f).coerceIn(0f, 1f),
            textColorHex = p.getString(KEY_TEXT_COLOR, "#FFFFFF") ?: "#FFFFFF",
            accentColorHex = p.getString(KEY_ACCENT_COLOR, "#FF6B35") ?: "#FF6B35",
            borderColorHex = p.getString(KEY_BORDER_COLOR, "#FFFFFF") ?: "#FFFFFF",
            borderWidthDp = p.getFloat(KEY_BORDER_WIDTH, 0f).coerceIn(0f, 4f),
            borderGlowStyleId = p.getString(KEY_BORDER_GLOW, "none") ?: "none"
        )
        configState = loaded
        isLoaded = true
        return loaded
    }

    fun getConfig(context: Context): ClockWidgetConfig {
        return if (isLoaded) configState else load(context)
    }

    fun update(context: Context, transform: (ClockWidgetConfig) -> ClockWidgetConfig) {
        val current = getConfig(context)
        val updated = transform(current)
        configState = updated
        isLoaded = true
        saveToPrefs(context, updated)
        ClockDeskWidgetProvider.updateAllWidgets(context.applicationContext)
    }

    fun reset(context: Context) {
        val defaults = ClockWidgetConfig()
        configState = defaults
        isLoaded = true
        saveToPrefs(context, defaults)
        ClockDeskWidgetProvider.updateAllWidgets(context.applicationContext)
    }

    private fun saveToPrefs(context: Context, c: ClockWidgetConfig) {
        prefs(context).edit()
            .putString(KEY_CLOCK_STYLE, c.clockStyleId)
            .putBoolean(KEY_SHOW_DATE, c.showDate)
            .putBoolean(KEY_SHOW_YEAR_DAY, c.showYearDay)
            .putBoolean(KEY_SHOW_DREAM_STATUS, c.showDreamStatus)
            .putBoolean(KEY_SHOW_SECONDS, c.showSeconds)
            .putBoolean(KEY_SHOW_PROGRESS_BAR, c.showProgressBar)
            .putBoolean(KEY_SHOW_LIGHT_DEPTH, c.showLightDepth)
            .putFloat(KEY_CORNER_RADIUS, c.cornerRadiusDp)
            .putFloat(KEY_SCALE_FACTOR, c.scaleFactor)
            .putFloat(KEY_WIDGET_HEIGHT, c.widgetHeightDp)
            .putFloat(KEY_WIDGET_WIDTH, c.widgetWidthFraction)
            .putString(KEY_BG_COLOR, c.bgColorHex)
            .putFloat(KEY_BG_ALPHA, c.bgAlpha)
            .putString(KEY_TEXT_COLOR, c.textColorHex)
            .putString(KEY_ACCENT_COLOR, c.accentColorHex)
            .putString(KEY_BORDER_COLOR, c.borderColorHex)
            .putFloat(KEY_BORDER_WIDTH, c.borderWidthDp)
            .putString(KEY_BORDER_GLOW, c.borderGlowStyleId)
            .apply()
    }

    fun parseColorSafe(hex: String, fallback: Color): Color {
        return try {
            val cleaned = if (hex.startsWith("#")) hex else "#$hex"
            Color(android.graphics.Color.parseColor(cleaned))
        } catch (_: Exception) {
            fallback
        }
    }

    fun parseAndroidColorSafe(hex: String, fallback: Int): Int {
        return try {
            val cleaned = if (hex.startsWith("#")) hex else "#$hex"
            android.graphics.Color.parseColor(cleaned)
        } catch (_: Exception) {
            fallback
        }
    }

    fun toHex(color: Color): String {
        val r = (color.red * 255).toInt().coerceIn(0, 255)
        val g = (color.green * 255).toInt().coerceIn(0, 255)
        val b = (color.blue * 255).toInt().coerceIn(0, 255)
        return String.format("#%02X%02X%02X", r, g, b)
    }
}
