package com.example.widget

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.data.preferences.AppPreferencesManager

enum class GregorianWidgetStyle(val id: String, val label: String) {
    KLASIK("klasik", "Takvim Yaprağı"),
    AY_ISIGI("ay_isigi", "Hilâl & Takvim"),
    MINIMAL("minimal", "Sade");

    companion object {
        fun fromId(id: String): GregorianWidgetStyle =
            entries.firstOrNull { it.id == id } ?: AY_ISIGI
    }
}

data class GregorianWidgetConfig(
    val styleId: String = "ay_isigi",
    val showMoon: Boolean = true,
    val showMoonPhaseName: Boolean = true,
    val showYearDay: Boolean = true,
    val showWeekday: Boolean = true,
    val showDreamStatus: Boolean = true,
    val showWeekStrip: Boolean = true,
    val showLightDepth: Boolean = true,
    val cornerRadiusDp: Float = 22f,
    val scaleFactor: Float = 1.0f,
    val widgetHeightDp: Float = 166f,
    val widgetWidthFraction: Float = 0.96f,
    val bgColorHex: String = "#0A192F",
    val bgAlpha: Float = 1.0f,
    val textColorHex: String = "#FFFFFF",
    val accentColorHex: String = "#FF6B35",
    val borderColorHex: String = "#1E3A5F",
    val borderWidthDp: Float = 1.0f,
    val borderGlowStyleId: String = "none"
)

object GregorianWidgetPreferencesManager {
    private const val PREF_NAME = "gregorian_widget_prefs"

    private const val KEY_STYLE = "style_id"
    private const val KEY_SHOW_MOON = "show_moon"
    private const val KEY_SHOW_MOON_PHASE_NAME = "show_moon_phase_name"
    private const val KEY_SHOW_YEAR_DAY = "show_year_day"
    private const val KEY_SHOW_WEEKDAY = "show_weekday"
    private const val KEY_SHOW_DREAM_STATUS = "show_dream_status"
    private const val KEY_SHOW_WEEK_STRIP = "show_week_strip"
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

    var configState by mutableStateOf(GregorianWidgetConfig())
        private set

    private var isLoaded = false

    private fun prefs(context: Context): SharedPreferences =
        AppPreferencesManager.prefsByName(context, PREF_NAME)

    fun load(context: Context): GregorianWidgetConfig {
        val p = prefs(context)
        val loaded = GregorianWidgetConfig(
            styleId = p.getString(KEY_STYLE, "ay_isigi") ?: "ay_isigi",
            showMoon = p.getBoolean(KEY_SHOW_MOON, true),
            showMoonPhaseName = p.getBoolean(KEY_SHOW_MOON_PHASE_NAME, true),
            showYearDay = p.getBoolean(KEY_SHOW_YEAR_DAY, true),
            showWeekday = p.getBoolean(KEY_SHOW_WEEKDAY, true),
            showDreamStatus = p.getBoolean(KEY_SHOW_DREAM_STATUS, true),
            showWeekStrip = p.getBoolean(KEY_SHOW_WEEK_STRIP, true),
            showLightDepth = p.getBoolean(KEY_SHOW_LIGHT_DEPTH, true),
            cornerRadiusDp = p.getFloat(KEY_CORNER_RADIUS, 22f).coerceIn(0f, 36f),
            scaleFactor = p.getFloat(KEY_SCALE_FACTOR, 1.0f).coerceIn(0.75f, 1.25f),
            widgetHeightDp = p.getFloat(KEY_WIDGET_HEIGHT, 166f).coerceIn(110f, 204f),
            widgetWidthFraction = p.getFloat(KEY_WIDGET_WIDTH, 0.96f).coerceIn(0.60f, 1.0f),
            bgColorHex = p.getString(KEY_BG_COLOR, "#0A192F") ?: "#0A192F",
            bgAlpha = p.getFloat(KEY_BG_ALPHA, 1.0f).coerceIn(0f, 1f),
            textColorHex = p.getString(KEY_TEXT_COLOR, "#FFFFFF") ?: "#FFFFFF",
            accentColorHex = p.getString(KEY_ACCENT_COLOR, "#FF6B35") ?: "#FF6B35",
            borderColorHex = p.getString(KEY_BORDER_COLOR, "#1E3A5F") ?: "#1E3A5F",
            borderWidthDp = p.getFloat(KEY_BORDER_WIDTH, 1.0f).coerceIn(0f, 4f),
            borderGlowStyleId = p.getString(KEY_BORDER_GLOW, "none") ?: "none"
        )
        configState = loaded
        isLoaded = true
        return loaded
    }

    fun getConfig(context: Context): GregorianWidgetConfig {
        return if (isLoaded) configState else load(context)
    }

    fun update(context: Context, transform: (GregorianWidgetConfig) -> GregorianWidgetConfig) {
        val current = getConfig(context)
        val updated = transform(current)
        configState = updated
        isLoaded = true
        saveToPrefs(context, updated)
        GregorianCalendarWidgetProvider.updateAllWidgets(context.applicationContext)
    }

    fun reset(context: Context) {
        val defaults = GregorianWidgetConfig()
        configState = defaults
        isLoaded = true
        saveToPrefs(context, defaults)
        GregorianCalendarWidgetProvider.updateAllWidgets(context.applicationContext)
    }

    private fun saveToPrefs(context: Context, c: GregorianWidgetConfig) {
        prefs(context).edit()
            .putString(KEY_STYLE, c.styleId)
            .putBoolean(KEY_SHOW_MOON, c.showMoon)
            .putBoolean(KEY_SHOW_MOON_PHASE_NAME, c.showMoonPhaseName)
            .putBoolean(KEY_SHOW_YEAR_DAY, c.showYearDay)
            .putBoolean(KEY_SHOW_WEEKDAY, c.showWeekday)
            .putBoolean(KEY_SHOW_DREAM_STATUS, c.showDreamStatus)
            .putBoolean(KEY_SHOW_WEEK_STRIP, c.showWeekStrip)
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

    fun parseColorSafe(hex: String, fallback: Color): Color =
        ClockWidgetPreferencesManager.parseColorSafe(hex, fallback)

    fun parseAndroidColorSafe(hex: String, fallback: Int): Int =
        ClockWidgetPreferencesManager.parseAndroidColorSafe(hex, fallback)

    fun toHex(color: Color): String = ClockWidgetPreferencesManager.toHex(color)
}
