package com.example.ui.screens

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.data.preferences.AppPrefStore
import com.example.data.preferences.AppPreferencesManager
import com.example.ui.components.REFERENCE_PAGINATION_FONT_SIZE_PX
import com.example.ui.components.ReaderContentMode

object ElementVisibilityManager {

    // Okuma Sayfası Kaydırma ve Aralıkları Tüm Sayfalarda Uygulama (Global Mod)
    var applyTextSpacingGlobally by mutableStateOf(false)
    var globalNormalTextVerticalOffsetDp by mutableIntStateOf(0)
    var globalFullTextVerticalOffsetDp by mutableIntStateOf(0)
    var globalArabicLineSpacingOffset by mutableIntStateOf(0)
    var globalArabicLetterSpacingOffset by mutableFloatStateOf(0f)

    private val globalFontSizesByMode = mutableStateMapOf<ReaderContentMode, Int>()
    private val globalNormalOffsetsByMode = mutableStateMapOf<ReaderContentMode, Int>()
    private val globalFullOffsetsByMode = mutableStateMapOf<ReaderContentMode, Int>()
    private val globalLineSpacingsByMode = mutableStateMapOf<ReaderContentMode, Int>()
    private val globalLetterSpacingsByMode = mutableStateMapOf<ReaderContentMode, Float>()

    var globalNotesNormalOffsetDp by mutableIntStateOf(0)
        private set
    var globalNotesFullOffsetDp by mutableIntStateOf(0)
        private set
    var globalNotesLineSpacingOffset by mutableIntStateOf(0)
        private set
    var globalNotesLetterSpacingOffset by mutableFloatStateOf(0f)
        private set

    // Okuma Sayfası Öğeleri
    var showEditButton by mutableStateOf(true)
    var showDeleteButton by mutableStateOf(true)
    var showFilterButton by mutableStateOf(true)
    var showCategoryButton by mutableStateOf(true)
    var showCloseButton by mutableStateOf(true)
    var showAutoScrollButton by mutableStateOf(true)
    var showLineSpacingButton by mutableStateOf(true)
    var showFontSizePill by mutableStateOf(true)
    var showAlignmentPill by mutableStateOf(true)
    var keepScreenOnDuringReading by mutableStateOf(false)
    var showMiniCounter by mutableStateOf(false)

    // Kart Görünümü Öğeleri
    var showCustomCoverImages by mutableStateOf(true)
    var showCardTitle by mutableStateOf(true)
    var show169Text by mutableStateOf(true)
    var show169Counter by mutableStateOf(true)
    var showCardCounter by mutableStateOf(true)
    var showCategoryHeaderCard by mutableStateOf(true)
    var showFullArabicText by mutableStateOf(true)
    var showFullTurkishMeaning by mutableStateOf(true)
    var show169ArabicPronunciation by mutableStateOf(true)
    var show169TurkishMeaning by mutableStateOf(true)
    var showRecordsFab by mutableStateOf(true)
    var showMemorizationFab by mutableStateOf(true)
    var showCardDepthEffect by mutableStateOf(true)


    // Navigasyon Barı Öğeleri
    var showNavHome by mutableStateOf(true)
    var showNavRecords by mutableStateOf(true)
    var showNavMemorization by mutableStateOf(true)
    var showNavStats by mutableStateOf(true)
    var showNavHatim by mutableStateOf(false)
    var showNavSearch by mutableStateOf(true)
    var showNavSettings by mutableStateOf(true)
    var navBarHeightDp by mutableIntStateOf(56)
    var navBarStyle by mutableStateOf("classic")        // "classic" | "spotlight"
    var navBarShape by mutableStateOf("full")           // "full" | "floating"
    var navBarColorId by mutableStateOf(com.example.ui.quickaccess.OverlaySurfaceStyle.MATTE_LIGHT.key)
    var showNavSpotlightBeam by mutableStateOf(false)

    // Metin Seçim Araç Kutusu Modu (style_default, style_icons, style_light, style_text)
    var textToolbarStyle by mutableStateOf("style_default")
    var hideToolbarOnScroll by mutableStateOf(false)

    // Okuma Sayfası Kopyalama / Biçimlendirme Paneli Modu (style_dark_glass, style_compact_pill; style_default gizli)
    var advancedToolbarStyle by mutableStateOf("style_dark_glass")

    // Kategorileri Sürükle ve Bırak Açma/Kapatma
    var enableDragAndDrop by mutableStateOf(true)

    // Kart Saati, Yatay Masaüstü Saati ve Üst Takvim Modu
    var deskClockStyle by mutableStateOf("led_7_segment")
    var deskClockTextColorId by mutableStateOf("auto")
    var deskClockBackgroundTheme by mutableStateOf("siyah")
    var showCardClock by mutableStateOf(true)
    var showDeskClockSeconds by mutableStateOf(true)
    var enableLandscapeDeskClock by mutableStateOf(true)
    var calendarHeaderStyle by mutableStateOf("klasik")
    var cardClockPosition by mutableStateOf("orta")
    var cardClockScale by mutableFloatStateOf(1.0f)
    var showCardSleepBar by mutableStateOf(true)
    var showSleepBarWeekly by mutableStateOf(true)
    var showSleepBarMonthly by mutableStateOf(true)
    var showSleepBarYearly by mutableStateOf(true)
    var sleepBarColorId by mutableStateOf("turuncu")
    var sleepBarCornerRadiusDp by mutableFloatStateOf(16f)
    var sleepBarHeightDp by mutableFloatStateOf(56f)
    var sleepBarHeightWeeklyDp by mutableFloatStateOf(56f)
    var sleepBarHeightMonthlyDp by mutableFloatStateOf(36f)
    var sleepBarHeightYearlyDp by mutableFloatStateOf(36f)
    var sleepBarWidthFraction by mutableFloatStateOf(1.0f)
    var sleepBarAlpha by mutableFloatStateOf(1.0f)
    var showSleepBarLabel by mutableStateOf(true)
    var showCardWeather by mutableStateOf(true)
    var showCardBluetooth by mutableStateOf(true)
    var homeCalendarMode by mutableStateOf(com.example.dream.HomeCalendarMode.DAILY)

    fun load(context: Context) {
        val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        applyTextSpacingGlobally = prefs.getBoolean("reader_apply_spacing_globally", false)
        val legacyGlobalNormal = prefs.getInt("reader_global_normal_text_vertical_offset_dp", 0)
        val legacyGlobalFull = prefs.getInt("reader_global_full_text_vertical_offset_dp", 0)
        val legacyGlobalLine = prefs.getInt("reader_global_arabic_line_spacing_offset", 0)
        val legacyGlobalLetter = prefs.getFloat("reader_global_arabic_letter_spacing_offset", 0f)

        listOf(ReaderContentMode.ARAPCA, ReaderContentMode.OKUNUSU).forEach { mode ->
            if (mode == ReaderContentMode.ARAPCA) {
                val normalKey = "reader_global_normal_text_vertical_offset_dp_${mode.storageKey}"
                val fullKey = "reader_global_full_text_vertical_offset_dp_${mode.storageKey}"
                val lineKey = "reader_global_line_spacing_offset_${mode.storageKey}"
                val letterKey = "reader_global_letter_spacing_offset_${mode.storageKey}"
                val fontKey = "reader_global_font_size_px_${mode.storageKey}"
                val perModeFontKey = "reader_font_size_px_${mode.storageKey}"

                globalNormalOffsetsByMode[mode] = when {
                    prefs.contains(normalKey) -> prefs.getInt(normalKey, 0)
                    else -> legacyGlobalNormal
                }
                globalFullOffsetsByMode[mode] = when {
                    prefs.contains(fullKey) -> prefs.getInt(fullKey, 0)
                    else -> legacyGlobalFull
                }
                globalLineSpacingsByMode[mode] = when {
                    prefs.contains(lineKey) -> prefs.getInt(lineKey, 0)
                    else -> legacyGlobalLine
                }
                globalLetterSpacingsByMode[mode] = when {
                    prefs.contains(letterKey) -> prefs.getFloat(letterKey, 0f)
                    else -> legacyGlobalLetter
                }
                globalFontSizesByMode[mode] = when {
                    prefs.contains(fontKey) -> prefs.getInt(fontKey, REFERENCE_PAGINATION_FONT_SIZE_PX)
                    prefs.contains(perModeFontKey) -> prefs.getInt(perModeFontKey, REFERENCE_PAGINATION_FONT_SIZE_PX)
                    prefs.contains("reader_font_size_px") -> prefs.getInt("reader_font_size_px", REFERENCE_PAGINATION_FONT_SIZE_PX)
                    else -> REFERENCE_PAGINATION_FONT_SIZE_PX
                }
            } else {
                val okunusuKey = ReaderContentMode.OKUNUSU.storageKey
                val anlamKey = ReaderContentMode.ANLAM.storageKey

                val normalOk = "reader_global_normal_text_vertical_offset_dp_$okunusuKey"
                val normalAn = "reader_global_normal_text_vertical_offset_dp_$anlamKey"
                globalNormalOffsetsByMode[mode] = when {
                    prefs.contains(normalOk) -> prefs.getInt(normalOk, 0)
                    prefs.contains(normalAn) -> prefs.getInt(normalAn, 0)
                    else -> 0
                }

                val fullOk = "reader_global_full_text_vertical_offset_dp_$okunusuKey"
                val fullAn = "reader_global_full_text_vertical_offset_dp_$anlamKey"
                globalFullOffsetsByMode[mode] = when {
                    prefs.contains(fullOk) -> prefs.getInt(fullOk, 0)
                    prefs.contains(fullAn) -> prefs.getInt(fullAn, 0)
                    else -> 0
                }

                val lineOk = "reader_global_line_spacing_offset_$okunusuKey"
                val lineAn = "reader_global_line_spacing_offset_$anlamKey"
                globalLineSpacingsByMode[mode] = when {
                    prefs.contains(lineOk) -> prefs.getInt(lineOk, 0)
                    prefs.contains(lineAn) -> prefs.getInt(lineAn, 0)
                    else -> 0
                }

                val letterOk = "reader_global_letter_spacing_offset_$okunusuKey"
                val letterAn = "reader_global_letter_spacing_offset_$anlamKey"
                globalLetterSpacingsByMode[mode] = when {
                    prefs.contains(letterOk) -> prefs.getFloat(letterOk, 0f)
                    prefs.contains(letterAn) -> prefs.getFloat(letterAn, 0f)
                    else -> 0f
                }

                val fontGlobalOk = "reader_global_font_size_px_$okunusuKey"
                val fontGlobalAn = "reader_global_font_size_px_$anlamKey"
                val fontPerModeOk = "reader_font_size_px_$okunusuKey"
                val fontPerModeAn = "reader_font_size_px_$anlamKey"
                globalFontSizesByMode[mode] = when {
                    prefs.contains(fontGlobalOk) -> prefs.getInt(fontGlobalOk, REFERENCE_PAGINATION_FONT_SIZE_PX)
                    prefs.contains(fontGlobalAn) -> prefs.getInt(fontGlobalAn, REFERENCE_PAGINATION_FONT_SIZE_PX)
                    prefs.contains(fontPerModeOk) -> prefs.getInt(fontPerModeOk, REFERENCE_PAGINATION_FONT_SIZE_PX)
                    prefs.contains(fontPerModeAn) -> prefs.getInt(fontPerModeAn, REFERENCE_PAGINATION_FONT_SIZE_PX)
                    prefs.contains("reader_font_size_px") -> prefs.getInt("reader_font_size_px", REFERENCE_PAGINATION_FONT_SIZE_PX)
                    else -> REFERENCE_PAGINATION_FONT_SIZE_PX
                }
            }
        }
        globalNormalTextVerticalOffsetDp = globalNormalOffsetsByMode[ReaderContentMode.ARAPCA] ?: 0
        globalFullTextVerticalOffsetDp = globalFullOffsetsByMode[ReaderContentMode.ARAPCA] ?: 0
        globalArabicLineSpacingOffset = globalLineSpacingsByMode[ReaderContentMode.ARAPCA] ?: 0
        globalArabicLetterSpacingOffset = globalLetterSpacingsByMode[ReaderContentMode.ARAPCA] ?: 0f
        globalNotesNormalOffsetDp = prefs.getInt("reader_global_normal_text_vertical_offset_dp_notes", 0)
        globalNotesFullOffsetDp = prefs.getInt("reader_global_full_text_vertical_offset_dp_notes", 0)
        globalNotesLineSpacingOffset = prefs.getInt("reader_global_line_spacing_offset_notes", 0)
        globalNotesLetterSpacingOffset = prefs.getFloat("reader_global_letter_spacing_offset_notes", 0f)
        textToolbarStyle = prefs.getString("text_toolbar_style", "style_default") ?: "style_default"
        hideToolbarOnScroll = prefs.getBoolean("hide_toolbar_on_scroll", false)
        val rawAdvancedStyle = prefs.getString("advanced_toolbar_style", "style_dark_glass") ?: "style_dark_glass"
        advancedToolbarStyle = if (rawAdvancedStyle == "style_light_modern" || rawAdvancedStyle == "style_default") "style_dark_glass" else rawAdvancedStyle
        enableDragAndDrop = prefs.getBoolean("enable_drag_and_drop", true)
        showEditButton = prefs.getBoolean("reader_show_edit", true)
        showDeleteButton = prefs.getBoolean("reader_show_delete", true)
        showFilterButton = prefs.getBoolean("reader_show_filter", true)
        showCategoryButton = prefs.getBoolean("reader_show_category", true)
        showCloseButton = prefs.getBoolean("reader_show_close", true)
        showAutoScrollButton = prefs.getBoolean("reader_show_auto_scroll", true)
        showLineSpacingButton = prefs.getBoolean("reader_show_line_spacing", true)
        showFontSizePill = prefs.getBoolean("reader_show_font_size", true)
        showAlignmentPill = prefs.getBoolean("reader_show_alignment_pill", true)
        keepScreenOnDuringReading = prefs.getBoolean("reader_keep_screen_on", false)
        showMiniCounter = prefs.getBoolean("reader_show_mini_counter", false)

        showCustomCoverImages = prefs.getBoolean("card_show_custom_cover_images", true)
        showCardTitle = prefs.getBoolean("card_show_title", true)
        show169Text = prefs.getBoolean("card_show_169_text", true)
        show169Counter = prefs.getBoolean("card_show_169_counter", true)
        showCardCounter = prefs.getBoolean("card_show_counter", true)
        showCategoryHeaderCard = prefs.getBoolean("card_show_category_header", true)
        showFullArabicText = prefs.getBoolean("card_show_full_arabic", true)
        showFullTurkishMeaning = prefs.getBoolean("card_show_full_turkish_meaning", true)
        show169ArabicPronunciation = prefs.getBoolean("card_show_169_arabic_pron", true)
        show169TurkishMeaning = prefs.getBoolean("card_show_169_turkish_meaning", true)
        showRecordsFab = prefs.getBoolean("card_show_records_fab", true)
        showMemorizationFab = prefs.getBoolean("card_show_memorization_fab", true)
        showCardDepthEffect = prefs.getBoolean("card_show_depth_effect", true)


        showNavHome = prefs.getBoolean("nav_show_home", true)
        showNavRecords = prefs.getBoolean("nav_show_records", true)
        showNavMemorization = prefs.getBoolean("nav_show_memorization", true)
        showNavStats = prefs.getBoolean("nav_show_stats", true)
        showNavHatim = prefs.getBoolean("nav_show_hatim", false)
        showNavSearch = prefs.getBoolean("nav_show_search", true)
        showNavSettings = prefs.getBoolean("nav_show_settings", true)
        navBarHeightDp = prefs.getInt("nav_bar_height_dp", 56)
        navBarStyle = prefs.getString("nav_bar_style", "classic") ?: "classic"
        navBarShape = prefs.getString("nav_bar_shape", "full") ?: "full"
        val rawNavColor = prefs.getString(
            "nav_bar_color_id",
            com.example.ui.quickaccess.OverlaySurfaceStyle.MATTE_LIGHT.key
        ) ?: com.example.ui.quickaccess.OverlaySurfaceStyle.MATTE_LIGHT.key
        navBarColorId = normalizeNavBarSurfaceKey(rawNavColor)
        showNavSpotlightBeam = prefs.getBoolean("nav_show_spotlight_beam", navBarStyle == "spotlight")

        deskClockStyle = prefs.getString("desk_clock_style", "led_7_segment") ?: "led_7_segment"
        deskClockTextColorId = prefs.getString("desk_clock_text_color_id", "auto") ?: "auto"
        deskClockBackgroundTheme = prefs.getString("desk_clock_background_theme", "siyah") ?: "siyah"
        showCardClock = prefs.getBoolean("card_show_clock", true)
        showDeskClockSeconds = prefs.getBoolean("desk_clock_show_seconds", true)
        enableLandscapeDeskClock = prefs.getBoolean("enable_landscape_desk_clock", true)
        calendarHeaderStyle = prefs.getString("calendar_header_style", "klasik") ?: "klasik"
        cardClockPosition = prefs.getString("card_clock_position", "orta") ?: "orta"
        cardClockScale = prefs.getFloat("card_clock_scale", 1.0f).coerceIn(0.55f, 1.45f)
        showCardSleepBar = prefs.getBoolean("card_show_sleep_bar", true)
        showSleepBarWeekly = prefs.getBoolean("card_show_sleep_bar_weekly", true)
        showSleepBarMonthly = prefs.getBoolean("card_show_sleep_bar_monthly", true)
        showSleepBarYearly = prefs.getBoolean("card_show_sleep_bar_yearly", true)
        sleepBarColorId = prefs.getString("sleep_bar_color_id", "turuncu") ?: "turuncu"
        sleepBarCornerRadiusDp = prefs.getFloat("sleep_bar_corner_radius_dp", 16f).coerceIn(0f, 28f)
        sleepBarHeightDp = prefs.getFloat("sleep_bar_height_dp", 56f).coerceIn(28f, 72f)
        sleepBarHeightWeeklyDp = prefs.getFloat("sleep_bar_height_dp_weekly", 56f).coerceIn(28f, 72f)
        sleepBarHeightMonthlyDp = prefs.getFloat("sleep_bar_height_dp_monthly", 36f).coerceIn(28f, 72f)
        sleepBarHeightYearlyDp = prefs.getFloat("sleep_bar_height_dp_yearly", 36f).coerceIn(28f, 72f)
        sleepBarWidthFraction = prefs.getFloat("sleep_bar_width_fraction", 1.0f).coerceIn(0.60f, 1.0f)
        sleepBarAlpha = prefs.getFloat("sleep_bar_alpha", 1.0f).coerceIn(0.15f, 1.0f)
        showSleepBarLabel = prefs.getBoolean("sleep_bar_show_label", true)
        showCardWeather = prefs.getBoolean("card_show_weather", true)
        showCardBluetooth = prefs.getBoolean("card_show_bluetooth", true)
        homeCalendarMode = com.example.dream.HomeCalendarMode.fromKey(
            prefs.getString("home_calendar_mode", com.example.dream.HomeCalendarMode.DAILY.key)
        )
    }

    fun setEditButtonVisible(context: Context, visible: Boolean) {
        showEditButton = visible
        save(context, "reader_show_edit", visible)
    }

    fun setDeleteButtonVisible(context: Context, visible: Boolean) {
        showDeleteButton = visible
        save(context, "reader_show_delete", visible)
    }

    fun setFilterButtonVisible(context: Context, visible: Boolean) {
        showFilterButton = visible
        save(context, "reader_show_filter", visible)
    }

    fun setCategoryButtonVisible(context: Context, visible: Boolean) {
        showCategoryButton = visible
        save(context, "reader_show_category", visible)
    }

    fun setCloseButtonVisible(context: Context, visible: Boolean) {
        showCloseButton = visible
        save(context, "reader_show_close", visible)
    }

    fun setAutoScrollButtonVisible(context: Context, visible: Boolean) {
        showAutoScrollButton = visible
        save(context, "reader_show_auto_scroll", visible)
    }

    fun setLineSpacingButtonVisible(context: Context, visible: Boolean) {
        showLineSpacingButton = visible
        save(context, "reader_show_line_spacing", visible)
    }

    fun setFontSizePillVisible(context: Context, visible: Boolean) {
        showFontSizePill = visible
        save(context, "reader_show_font_size", visible)
    }

    fun setAlignmentPillVisible(context: Context, visible: Boolean) {
        showAlignmentPill = visible
        save(context, "reader_show_alignment_pill", visible)
    }

    fun updateKeepScreenOnDuringReading(context: Context, enabled: Boolean) {
        keepScreenOnDuringReading = enabled
        save(context, "reader_keep_screen_on", enabled)
    }

    fun updateShowMiniCounter(context: Context, visible: Boolean) {
        showMiniCounter = visible
        save(context, "reader_show_mini_counter", visible)
    }

    fun setCustomCoverImagesVisible(context: Context, visible: Boolean) {
        showCustomCoverImages = visible
        save(context, "card_show_custom_cover_images", visible)
    }

    fun setCardTitleVisible(context: Context, visible: Boolean) {
        showCardTitle = visible
        save(context, "card_show_title", visible)
    }

    fun set169TextVisible(context: Context, visible: Boolean) {
        show169Text = visible
        save(context, "card_show_169_text", visible)
    }

    fun set169CounterVisible(context: Context, visible: Boolean) {
        show169Counter = visible
        save(context, "card_show_169_counter", visible)
    }

    fun setCardCounterVisible(context: Context, visible: Boolean) {
        showCardCounter = visible
        save(context, "card_show_counter", visible)
    }

    fun setCategoryHeaderCardVisible(context: Context, visible: Boolean) {
        showCategoryHeaderCard = visible
        save(context, "card_show_category_header", visible)
    }

    fun setFullArabicTextVisible(context: Context, visible: Boolean) {
        showFullArabicText = visible
        save(context, "card_show_full_arabic", visible)
    }

    fun setFullTurkishMeaningVisible(context: Context, visible: Boolean) {
        showFullTurkishMeaning = visible
        save(context, "card_show_full_turkish_meaning", visible)
    }

    fun set169ArabicPronunciationVisible(context: Context, visible: Boolean) {
        show169ArabicPronunciation = visible
        save(context, "card_show_169_arabic_pron", visible)
    }

    fun set169TurkishMeaningVisible(context: Context, visible: Boolean) {
        show169TurkishMeaning = visible
        save(context, "card_show_169_turkish_meaning", visible)
    }

    fun setRecordsFabVisible(context: Context, visible: Boolean) {
        showRecordsFab = visible
        save(context, "card_show_records_fab", visible)
    }

    fun setMemorizationFabVisible(context: Context, visible: Boolean) {
        showMemorizationFab = visible
        save(context, "card_show_memorization_fab", visible)
    }

    fun setCardDepthEffectVisible(context: Context, visible: Boolean) {
        showCardDepthEffect = visible
        save(context, "card_show_depth_effect", visible)
    }

    fun setHomeCalendarMode(context: Context, mode: com.example.dream.HomeCalendarMode) {
        homeCalendarMode = mode
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit().putString("home_calendar_mode", mode.key).apply()
    }



    fun setNavHomeVisible(context: Context, visible: Boolean) {
        showNavHome = visible
        save(context, "nav_show_home", visible)
    }

    fun setNavRecordsVisible(context: Context, visible: Boolean) {
        showNavRecords = visible
        save(context, "nav_show_records", visible)
    }

    fun setNavMemorizationVisible(context: Context, visible: Boolean) {
        showNavMemorization = visible
        save(context, "nav_show_memorization", visible)
    }

    fun setNavStatsVisible(context: Context, visible: Boolean) {
        showNavStats = visible
        save(context, "nav_show_stats", visible)
    }

    fun setNavHatimVisible(context: Context, visible: Boolean) {
        showNavHatim = visible
        save(context, "nav_show_hatim", visible)
    }

    fun setNavSearchVisible(context: Context, visible: Boolean) {
        showNavSearch = visible
        save(context, "nav_show_search", visible)
    }

    fun setNavSettingsVisible(context: Context, visible: Boolean) {
        showNavSettings = visible
        save(context, "nav_show_settings", visible)
    }

    fun setNavBarHeightDp(context: Context, heightDp: Int) {
        navBarHeightDp = heightDp
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit().putInt("nav_bar_height_dp", heightDp).apply()
    }

    fun setNavBarStyle(context: Context, style: String) {
        navBarStyle = style
        val spotlightEnabled = (style == "spotlight")
        showNavSpotlightBeam = spotlightEnabled
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit()
            .putString("nav_bar_style", style)
            .putBoolean("nav_show_spotlight_beam", spotlightEnabled)
            .apply()
    }

    fun setNavSpotlightBeamVisible(context: Context, visible: Boolean) {
        showNavSpotlightBeam = visible
        save(context, "nav_show_spotlight_beam", visible)
    }

    fun setNavBarShape(context: Context, shape: String) {
        navBarShape = shape
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit().putString("nav_bar_shape", shape).apply()
    }

    fun setNavBarColorId(context: Context, colorId: String) {
        val normalized = normalizeNavBarSurfaceKey(colorId)
        navBarColorId = normalized
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit().putString("nav_bar_color_id", normalized).apply()
    }

    fun resetNavBarDefaults(context: Context) {
        val defaultColorKey = com.example.ui.quickaccess.OverlaySurfaceStyle.MATTE_LIGHT.key
        showNavHome = true
        showNavRecords = true
        showNavMemorization = true
        showNavStats = true
        showNavSearch = true
        showNavSettings = true
        navBarHeightDp = 56
        navBarStyle = "classic"
        navBarShape = "full"
        navBarColorId = defaultColorKey
        showNavSpotlightBeam = false
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit()
            .putBoolean("nav_show_home", true)
            .putBoolean("nav_show_records", true)
            .putBoolean("nav_show_memorization", true)
            .putBoolean("nav_show_stats", true)
            .putBoolean("nav_show_search", true)
            .putBoolean("nav_show_settings", true)
            .putInt("nav_bar_height_dp", 56)
            .putString("nav_bar_style", "classic")
            .putString("nav_bar_shape", "full")
            .putString("nav_bar_color_id", defaultColorKey)
            .putBoolean("nav_show_spotlight_beam", false)
            .apply()
    }

    private fun normalizeNavBarSurfaceKey(raw: String): String = when (raw) {
        "white" -> com.example.ui.quickaccess.OverlaySurfaceStyle.MATTE_LIGHT.key
        "black" -> com.example.ui.quickaccess.OverlaySurfaceStyle.MATTE_DARK.key
        "anthracite" -> com.example.ui.quickaccess.OverlaySurfaceStyle.FROSTED_DARK.key
        else -> {
            com.example.ui.quickaccess.OverlaySurfaceStyle.entries
                .firstOrNull { it.key == raw }?.key
                ?: com.example.ui.quickaccess.OverlaySurfaceStyle.MATTE_LIGHT.key
        }
    }

    fun setTextToolbarStyle(context: Context, style: String) {
        textToolbarStyle = style
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit().putString("text_toolbar_style", style).apply()
    }

    fun setAdvancedToolbarStyle(context: Context, style: String) {
        advancedToolbarStyle = style
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit().putString("advanced_toolbar_style", style).apply()
    }

    fun setHideToolbarOnScroll(context: Context, hide: Boolean) {
        hideToolbarOnScroll = hide
        save(context, "hide_toolbar_on_scroll", hide)
    }

    fun setDragAndDropEnabled(context: Context, enabled: Boolean) {
        enableDragAndDrop = enabled
        save(context, "enable_drag_and_drop", enabled)
    }

    fun setDeskClockStyle(context: Context, style: String) {
        deskClockStyle = style
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit().putString("desk_clock_style", style).apply()
    }

    fun setDeskClockTextColorId(context: Context, colorId: String) {
        deskClockTextColorId = colorId
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit().putString("desk_clock_text_color_id", colorId).apply()
    }

    fun setDeskClockBackgroundTheme(context: Context, theme: String) {
        deskClockBackgroundTheme = theme
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit().putString("desk_clock_background_theme", theme).apply()
    }

    fun setCardClockVisible(context: Context, visible: Boolean) {
        showCardClock = visible
        save(context, "card_show_clock", visible)
    }

    fun setDeskClockSecondsVisible(context: Context, visible: Boolean) {
        showDeskClockSeconds = visible
        save(context, "desk_clock_show_seconds", visible)
    }

    fun setLandscapeDeskClockEnabled(context: Context, enabled: Boolean) {
        enableLandscapeDeskClock = enabled
        save(context, "enable_landscape_desk_clock", enabled)
    }

    fun setCalendarHeaderStyle(context: Context, style: String) {
        calendarHeaderStyle = style
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit().putString("calendar_header_style", style).apply()
    }

    fun setCardClockPosition(context: Context, position: String) {
        cardClockPosition = position
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit().putString("card_clock_position", position).apply()
    }

    fun setCardClockScale(context: Context, scale: Float) {
        val clamped = scale.coerceIn(0.55f, 1.45f)
        cardClockScale = clamped
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit().putFloat("card_clock_scale", clamped).apply()
    }

    fun setCardSleepBarVisible(context: Context, visible: Boolean) {
        showCardSleepBar = visible
        save(context, "card_show_sleep_bar", visible)
    }

    fun isSleepBarVisibleForMode(mode: com.example.dream.HomeCalendarMode): Boolean = when (mode) {
        com.example.dream.HomeCalendarMode.DAILY -> showCardSleepBar
        com.example.dream.HomeCalendarMode.WEEKLY -> showSleepBarWeekly
        com.example.dream.HomeCalendarMode.MONTHLY -> showSleepBarMonthly
        com.example.dream.HomeCalendarMode.YEARLY -> showSleepBarYearly
    }

    fun setSleepBarVisibleForMode(
        context: Context,
        mode: com.example.dream.HomeCalendarMode,
        visible: Boolean
    ) {
        when (mode) {
            com.example.dream.HomeCalendarMode.DAILY -> setCardSleepBarVisible(context, visible)
            com.example.dream.HomeCalendarMode.WEEKLY -> {
                showSleepBarWeekly = visible
                save(context, "card_show_sleep_bar_weekly", visible)
            }
            com.example.dream.HomeCalendarMode.MONTHLY -> {
                showSleepBarMonthly = visible
                save(context, "card_show_sleep_bar_monthly", visible)
            }
            com.example.dream.HomeCalendarMode.YEARLY -> {
                showSleepBarYearly = visible
                save(context, "card_show_sleep_bar_yearly", visible)
            }
        }
    }

    fun sleepBarHeightForMode(mode: com.example.dream.HomeCalendarMode): Float = when (mode) {
        com.example.dream.HomeCalendarMode.DAILY -> sleepBarHeightDp
        com.example.dream.HomeCalendarMode.WEEKLY -> sleepBarHeightWeeklyDp
        com.example.dream.HomeCalendarMode.MONTHLY -> sleepBarHeightMonthlyDp
        com.example.dream.HomeCalendarMode.YEARLY -> sleepBarHeightYearlyDp
    }

    fun setSleepBarHeightForMode(
        context: Context,
        mode: com.example.dream.HomeCalendarMode,
        heightDp: Float
    ) {
        val clamped = heightDp.coerceIn(28f, 72f)
        when (mode) {
            com.example.dream.HomeCalendarMode.DAILY -> setSleepBarHeightDp(context, clamped)
            com.example.dream.HomeCalendarMode.WEEKLY -> {
                sleepBarHeightWeeklyDp = clamped
                AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
                    .edit().putFloat("sleep_bar_height_dp_weekly", clamped).apply()
            }
            com.example.dream.HomeCalendarMode.MONTHLY -> {
                sleepBarHeightMonthlyDp = clamped
                AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
                    .edit().putFloat("sleep_bar_height_dp_monthly", clamped).apply()
            }
            com.example.dream.HomeCalendarMode.YEARLY -> {
                sleepBarHeightYearlyDp = clamped
                AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
                    .edit().putFloat("sleep_bar_height_dp_yearly", clamped).apply()
            }
        }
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
        val clamped = heightDp.coerceIn(28f, 72f)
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

    fun resetDeskClockAndSleepBarDefaults(context: Context) {
        deskClockStyle = "led_7_segment"
        deskClockTextColorId = "auto"
        deskClockBackgroundTheme = "siyah"
        showCardClock = true
        showDeskClockSeconds = true
        enableLandscapeDeskClock = true
        cardClockPosition = "orta"
        cardClockScale = 1.0f
        showCardSleepBar = true
        showSleepBarWeekly = true
        showSleepBarMonthly = true
        showSleepBarYearly = true
        sleepBarColorId = "turuncu"
        sleepBarCornerRadiusDp = 16f
        sleepBarHeightDp = 56f
        sleepBarHeightWeeklyDp = 56f
        sleepBarHeightMonthlyDp = 36f
        sleepBarHeightYearlyDp = 36f
        sleepBarWidthFraction = 1.0f
        sleepBarAlpha = 1.0f
        showSleepBarLabel = true
        showCardWeather = true
        showCardBluetooth = true
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
            .putString("desk_clock_style", deskClockStyle)
            .putString("desk_clock_text_color_id", deskClockTextColorId)
            .putString("desk_clock_background_theme", deskClockBackgroundTheme)
            .putBoolean("card_show_clock", showCardClock)
            .putBoolean("desk_clock_show_seconds", showDeskClockSeconds)
            .putBoolean("enable_landscape_desk_clock", enableLandscapeDeskClock)
            .putString("card_clock_position", cardClockPosition)
            .putFloat("card_clock_scale", cardClockScale)
            .putBoolean("card_show_sleep_bar", showCardSleepBar)
            .putBoolean("card_show_sleep_bar_weekly", showSleepBarWeekly)
            .putBoolean("card_show_sleep_bar_monthly", showSleepBarMonthly)
            .putBoolean("card_show_sleep_bar_yearly", showSleepBarYearly)
            .putString("sleep_bar_color_id", sleepBarColorId)
            .putFloat("sleep_bar_corner_radius_dp", sleepBarCornerRadiusDp)
            .putFloat("sleep_bar_height_dp", sleepBarHeightDp)
            .putFloat("sleep_bar_height_dp_weekly", sleepBarHeightWeeklyDp)
            .putFloat("sleep_bar_height_dp_monthly", sleepBarHeightMonthlyDp)
            .putFloat("sleep_bar_height_dp_yearly", sleepBarHeightYearlyDp)
            .putFloat("sleep_bar_width_fraction", sleepBarWidthFraction)
            .putFloat("sleep_bar_alpha", sleepBarAlpha)
            .putBoolean("sleep_bar_show_label", showSleepBarLabel)
            .putBoolean("card_show_weather", showCardWeather)
            .putBoolean("card_show_bluetooth", showCardBluetooth)
            .apply()
    }

    fun resetWeatherDefaults(context: Context) {
        showCardWeather = true
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
            .putBoolean("card_show_weather", showCardWeather)
            .apply()
    }

    fun resetSensorsAndWeatherDefaults(context: Context) {
        showCardWeather = true
        showCardBluetooth = true
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
            .putBoolean("card_show_weather", showCardWeather)
            .putBoolean("card_show_bluetooth", showCardBluetooth)
            .apply()
    }

    fun setCardWeatherVisible(context: Context, visible: Boolean) {
        showCardWeather = visible
        save(context, "card_show_weather", visible)
    }

    fun setCardBluetoothVisible(context: Context, visible: Boolean) {
        showCardBluetooth = visible
        save(context, "card_show_bluetooth", visible)
    }

    fun setApplyTextSpacingGlobally(context: Context, enabled: Boolean) {
        applyTextSpacingGlobally = enabled
        save(context, "reader_apply_spacing_globally", enabled)
        if (enabled) {
            val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            val arKey = ReaderContentMode.ARAPCA.storageKey
            if (!prefs.contains("reader_global_font_size_px_$arKey") && !globalFontSizesByMode.containsKey(ReaderContentMode.ARAPCA)) {
                globalFontSizesByMode[ReaderContentMode.ARAPCA] = when {
                    prefs.contains("reader_font_size_px_$arKey") -> prefs.getInt("reader_font_size_px_$arKey", REFERENCE_PAGINATION_FONT_SIZE_PX)
                    prefs.contains("reader_font_size_px") -> prefs.getInt("reader_font_size_px", REFERENCE_PAGINATION_FONT_SIZE_PX)
                    else -> REFERENCE_PAGINATION_FONT_SIZE_PX
                }
            }
            val okKey = ReaderContentMode.OKUNUSU.storageKey
            val anKey = ReaderContentMode.ANLAM.storageKey
            if (!prefs.contains("reader_global_font_size_px_$okKey") &&
                !prefs.contains("reader_global_font_size_px_$anKey") &&
                !globalFontSizesByMode.containsKey(ReaderContentMode.OKUNUSU)
            ) {
                globalFontSizesByMode[ReaderContentMode.OKUNUSU] = when {
                    prefs.contains("reader_font_size_px_$okKey") -> prefs.getInt("reader_font_size_px_$okKey", REFERENCE_PAGINATION_FONT_SIZE_PX)
                    prefs.contains("reader_font_size_px_$anKey") -> prefs.getInt("reader_font_size_px_$anKey", REFERENCE_PAGINATION_FONT_SIZE_PX)
                    prefs.contains("reader_font_size_px") -> prefs.getInt("reader_font_size_px", REFERENCE_PAGINATION_FONT_SIZE_PX)
                    else -> REFERENCE_PAGINATION_FONT_SIZE_PX
                }
            }
        }
    }

    private fun normalizeMode(mode: ReaderContentMode): ReaderContentMode {
        return when (mode) {
            ReaderContentMode.TUMU, ReaderContentMode.ARAPCA -> ReaderContentMode.ARAPCA
            ReaderContentMode.OKUNUSU, ReaderContentMode.ANLAM -> ReaderContentMode.OKUNUSU
        }
    }

    fun getGlobalFontSizePx(mode: ReaderContentMode): Int {
        return globalFontSizesByMode[normalizeMode(mode)] ?: REFERENCE_PAGINATION_FONT_SIZE_PX
    }

    fun getGlobalNormalOffset(mode: ReaderContentMode): Int {
        return globalNormalOffsetsByMode[normalizeMode(mode)] ?: 0
    }

    fun getGlobalFullOffset(mode: ReaderContentMode): Int {
        return globalFullOffsetsByMode[normalizeMode(mode)] ?: 0
    }

    fun getGlobalLineSpacing(mode: ReaderContentMode): Int {
        return globalLineSpacingsByMode[normalizeMode(mode)] ?: 0
    }

    fun getGlobalLetterSpacing(mode: ReaderContentMode): Float {
        return globalLetterSpacingsByMode[normalizeMode(mode)] ?: 0f
    }

    fun updateGlobalFontSizePx(context: Context, mode: ReaderContentMode, fontSizePx: Int) {
        val safeMode = normalizeMode(mode)
        globalFontSizesByMode[safeMode] = fontSizePx
        val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
        if (safeMode == ReaderContentMode.OKUNUSU) {
            editor.putInt("reader_global_font_size_px_${ReaderContentMode.OKUNUSU.storageKey}", fontSizePx)
            editor.putInt("reader_global_font_size_px_${ReaderContentMode.ANLAM.storageKey}", fontSizePx)
        } else {
            editor.putInt("reader_global_font_size_px_${safeMode.storageKey}", fontSizePx)
        }
        editor.apply()
    }

    fun updateGlobalNormalOffset(context: Context, mode: ReaderContentMode, offset: Int) {
        val safeMode = normalizeMode(mode)
        globalNormalOffsetsByMode[safeMode] = offset
        if (safeMode == ReaderContentMode.ARAPCA) {
            globalNormalTextVerticalOffsetDp = offset
        }
        val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
        if (safeMode == ReaderContentMode.OKUNUSU) {
            editor.putInt("reader_global_normal_text_vertical_offset_dp_${ReaderContentMode.OKUNUSU.storageKey}", offset)
            editor.putInt("reader_global_normal_text_vertical_offset_dp_${ReaderContentMode.ANLAM.storageKey}", offset)
        } else {
            editor.putInt("reader_global_normal_text_vertical_offset_dp_${safeMode.storageKey}", offset)
        }
        editor.apply()
    }

    fun updateGlobalFullOffset(context: Context, mode: ReaderContentMode, offset: Int) {
        val safeMode = normalizeMode(mode)
        globalFullOffsetsByMode[safeMode] = offset
        if (safeMode == ReaderContentMode.ARAPCA) {
            globalFullTextVerticalOffsetDp = offset
        }
        val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
        if (safeMode == ReaderContentMode.OKUNUSU) {
            editor.putInt("reader_global_full_text_vertical_offset_dp_${ReaderContentMode.OKUNUSU.storageKey}", offset)
            editor.putInt("reader_global_full_text_vertical_offset_dp_${ReaderContentMode.ANLAM.storageKey}", offset)
        } else {
            editor.putInt("reader_global_full_text_vertical_offset_dp_${safeMode.storageKey}", offset)
        }
        editor.apply()
    }

    fun updateGlobalLineSpacing(context: Context, mode: ReaderContentMode, offset: Int) {
        val safeMode = normalizeMode(mode)
        globalLineSpacingsByMode[safeMode] = offset
        if (safeMode == ReaderContentMode.ARAPCA) {
            globalArabicLineSpacingOffset = offset
        }
        val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
        if (safeMode == ReaderContentMode.OKUNUSU) {
            editor.putInt("reader_global_line_spacing_offset_${ReaderContentMode.OKUNUSU.storageKey}", offset)
            editor.putInt("reader_global_line_spacing_offset_${ReaderContentMode.ANLAM.storageKey}", offset)
        } else {
            editor.putInt("reader_global_line_spacing_offset_${safeMode.storageKey}", offset)
        }
        editor.apply()
    }

    fun updateGlobalLetterSpacing(context: Context, mode: ReaderContentMode, offset: Float) {
        val safeMode = normalizeMode(mode)
        globalLetterSpacingsByMode[safeMode] = offset
        if (safeMode == ReaderContentMode.ARAPCA) {
            globalArabicLetterSpacingOffset = offset
        }
        val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
        if (safeMode == ReaderContentMode.OKUNUSU) {
            editor.putFloat("reader_global_letter_spacing_offset_${ReaderContentMode.OKUNUSU.storageKey}", offset)
            editor.putFloat("reader_global_letter_spacing_offset_${ReaderContentMode.ANLAM.storageKey}", offset)
        } else {
            editor.putFloat("reader_global_letter_spacing_offset_${safeMode.storageKey}", offset)
        }
        editor.apply()
    }

    fun updateGlobalNormalOffset(context: Context, offset: Int) {
        updateGlobalNormalOffset(context, ReaderContentMode.ARAPCA, offset)
    }

    fun updateGlobalFullOffset(context: Context, offset: Int) {
        updateGlobalFullOffset(context, ReaderContentMode.ARAPCA, offset)
    }

    fun updateGlobalArabicLineSpacing(context: Context, offset: Int) {
        updateGlobalLineSpacing(context, ReaderContentMode.ARAPCA, offset)
    }

    fun updateGlobalArabicLetterSpacing(context: Context, offset: Float) {
        updateGlobalLetterSpacing(context, ReaderContentMode.ARAPCA, offset)
    }

    fun updateGlobalNotesNormalOffset(context: Context, offset: Int) {
        globalNotesNormalOffsetDp = offset
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit().putInt("reader_global_normal_text_vertical_offset_dp_notes", offset).apply()
    }

    fun updateGlobalNotesFullOffset(context: Context, offset: Int) {
        globalNotesFullOffsetDp = offset
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit().putInt("reader_global_full_text_vertical_offset_dp_notes", offset).apply()
    }

    fun updateGlobalNotesLineSpacing(context: Context, offset: Int) {
        globalNotesLineSpacingOffset = offset
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit().putInt("reader_global_line_spacing_offset_notes", offset).apply()
    }

    fun updateGlobalNotesLetterSpacing(context: Context, offset: Float) {
        globalNotesLetterSpacingOffset = offset
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit().putFloat("reader_global_letter_spacing_offset_notes", offset).apply()
    }

    private fun save(context: Context, key: String, value: Boolean) {
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit().putBoolean(key, value).apply()
    }
}
