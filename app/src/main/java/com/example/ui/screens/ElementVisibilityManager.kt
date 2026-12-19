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

enum class CardAppearanceTarget(
    val key: String,
    val label: String
) {
    ALL("all", "Hepsi"),
    HOME("home", "Ana Sayfa"),
    RECORDS("records", "Özel Notlar")
}

class CardAppearanceProfileState(
    initialDeskClockStyle: String = "led_7_segment",
    initialDeskClockTextColorId: String = "auto",
    initialDeskClockBackgroundTheme: String = "siyah",
    initialShowCardClock: Boolean = true,
    initialShowDeskClockSeconds: Boolean = true,
    initialCardClockPosition: String = "sol",
    initialCardClockScale: Float = 1.0f,
    initialShowCardSleepBar: Boolean = true,
    initialSleepBarColorId: String = "#FDFF00",
    initialSleepBarCornerRadiusDp: Float = 16f,
    initialSleepBarHeightDp: Float = 56f,
    initialSleepBarWidthFraction: Float = 1.0f,
    initialSleepBarAlpha: Float = 1.0f,
    initialShowSleepBarLabel: Boolean = true,
    initialShowCardWeather: Boolean = true,
    initialShowCardBluetooth: Boolean = true
) {
    var deskClockStyle by mutableStateOf(initialDeskClockStyle)
    var deskClockTextColorId by mutableStateOf(initialDeskClockTextColorId)
    var deskClockBackgroundTheme by mutableStateOf(initialDeskClockBackgroundTheme)
    var showCardClock by mutableStateOf(initialShowCardClock)
    var showDeskClockSeconds by mutableStateOf(initialShowDeskClockSeconds)
    var cardClockPosition by mutableStateOf(initialCardClockPosition)
    var cardClockScale by mutableFloatStateOf(initialCardClockScale)
    var showCardSleepBar by mutableStateOf(initialShowCardSleepBar)
    var sleepBarColorId by mutableStateOf(initialSleepBarColorId)
    var sleepBarCornerRadiusDp by mutableFloatStateOf(initialSleepBarCornerRadiusDp)
    var sleepBarHeightDp by mutableFloatStateOf(initialSleepBarHeightDp)
    var sleepBarWidthFraction by mutableFloatStateOf(initialSleepBarWidthFraction)
    var sleepBarAlpha by mutableFloatStateOf(initialSleepBarAlpha)
    var showSleepBarLabel by mutableStateOf(initialShowSleepBarLabel)
    var showCardWeather by mutableStateOf(initialShowCardWeather)
    var showCardBluetooth by mutableStateOf(initialShowCardBluetooth)
}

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

    // Okuma Sayfası ve Notlarım Öğeleri
    var showDeleteButton by mutableStateOf(true)
    var showNotificationButton by mutableStateOf(true)
    var showFilterButton by mutableStateOf(true)
    var showCategoryButton by mutableStateOf(true)
    var showCloseButton by mutableStateOf(true)
    var showAutoScrollButton by mutableStateOf(true)
    var showLineSpacingButton by mutableStateOf(true)
    var showFontSizePill by mutableStateOf(true)
    var showAlignmentPill by mutableStateOf(true)
    var keepScreenOnDuringReading by mutableStateOf(false)
    var showNotesBottomBar by mutableStateOf(true)
    var showNotesAddPills by mutableStateOf(true)
    var showNotesBlockControls by mutableStateOf(true)
    var showNotesDotGrid by mutableStateOf(false)
    var notesFloatingCornerStyle by mutableStateOf(com.example.ui.quickaccess.ReaderEnlargedCornerStyle.DP_5)
    var notesSurfaceStyle by mutableStateOf(com.example.ui.quickaccess.OverlaySurfaceStyle.FROSTED_DARK)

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
    var cardClockPosition by mutableStateOf("sol")
    var cardClockScale by mutableFloatStateOf(1.0f)
    var showCardSleepBar by mutableStateOf(true)
    var showSleepBarWeekly by mutableStateOf(true)
    var showSleepBarMonthly by mutableStateOf(true)
    var showSleepBarYearly by mutableStateOf(true)
    var sleepBarColorId by mutableStateOf("#FDFF00")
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

    val homeProfile = CardAppearanceProfileState()
    val recordsProfile = CardAppearanceProfileState()

    fun profileForTarget(target: CardAppearanceTarget): CardAppearanceProfileState = when (target) {
        CardAppearanceTarget.ALL, CardAppearanceTarget.HOME -> homeProfile
        CardAppearanceTarget.RECORDS -> recordsProfile
    }

    fun profileForCategoryType(categoryType: String): CardAppearanceProfileState = recordsProfile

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
        showDeleteButton = prefs.getBoolean("reader_show_delete", true)
        showNotificationButton = prefs.getBoolean("reader_show_notification", true)
        showFilterButton = prefs.getBoolean("reader_show_filter", true)
        showCategoryButton = prefs.getBoolean("reader_show_category", true)
        showCloseButton = prefs.getBoolean("reader_show_close", true)
        showAutoScrollButton = prefs.getBoolean("reader_show_auto_scroll", true)
        showLineSpacingButton = prefs.getBoolean("reader_show_line_spacing", true)
        showFontSizePill = prefs.getBoolean("reader_show_font_size", true)
        showAlignmentPill = prefs.getBoolean("reader_show_alignment_pill", true)
        keepScreenOnDuringReading = prefs.getBoolean("reader_keep_screen_on", false)
        showNotesBottomBar = prefs.getBoolean("notes_show_bottom_bar", true)
        showNotesAddPills = prefs.getBoolean("notes_show_add_pills", true)
        showNotesBlockControls = prefs.getBoolean("notes_show_block_controls", true)
        showNotesDotGrid = prefs.getBoolean("notes_show_dot_grid", false)
        notesFloatingCornerStyle = com.example.ui.quickaccess.ReaderEnlargedCornerStyle.fromKey(
            prefs.getString("notes_floating_corner_style", com.example.ui.quickaccess.ReaderEnlargedCornerStyle.DP_5.key)
        )
        notesSurfaceStyle = com.example.ui.quickaccess.OverlaySurfaceStyle.fromKey(
            prefs.getString("notes_surface_style", com.example.ui.quickaccess.OverlaySurfaceStyle.FROSTED_DARK.key)
        )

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
        cardClockPosition = prefs.getString("card_clock_position", "sol") ?: "sol"
        cardClockScale = prefs.getFloat("card_clock_scale", 1.0f).coerceIn(0.55f, 1.45f)
        showCardSleepBar = prefs.getBoolean("card_show_sleep_bar", true)
        showSleepBarWeekly = prefs.getBoolean("card_show_sleep_bar_weekly", true)
        showSleepBarMonthly = prefs.getBoolean("card_show_sleep_bar_monthly", true)
        showSleepBarYearly = prefs.getBoolean("card_show_sleep_bar_yearly", true)
        sleepBarColorId = prefs.getString("sleep_bar_color_id", "#FDFF00") ?: "#FDFF00"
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

        syncHomeProfileFromFields()
        loadSecondaryProfile(prefs, recordsProfile, prefix = "records_", fallback = homeProfile)
    }

    private fun syncHomeProfileFromFields() {
        homeProfile.deskClockStyle = deskClockStyle
        homeProfile.deskClockTextColorId = deskClockTextColorId
        homeProfile.deskClockBackgroundTheme = deskClockBackgroundTheme
        homeProfile.showCardClock = showCardClock
        homeProfile.showDeskClockSeconds = showDeskClockSeconds
        homeProfile.cardClockPosition = cardClockPosition
        homeProfile.cardClockScale = cardClockScale
        homeProfile.showCardSleepBar = showCardSleepBar
        homeProfile.sleepBarColorId = sleepBarColorId
        homeProfile.sleepBarCornerRadiusDp = sleepBarCornerRadiusDp
        homeProfile.sleepBarHeightDp = sleepBarHeightDp
        homeProfile.sleepBarWidthFraction = sleepBarWidthFraction
        homeProfile.sleepBarAlpha = sleepBarAlpha
        homeProfile.showSleepBarLabel = showSleepBarLabel
        homeProfile.showCardWeather = showCardWeather
        homeProfile.showCardBluetooth = showCardBluetooth
    }

    private fun loadSecondaryProfile(
        prefs: android.content.SharedPreferences,
        profile: CardAppearanceProfileState,
        prefix: String,
        fallback: CardAppearanceProfileState
    ) {
        profile.deskClockStyle = prefs.getString("${prefix}desk_clock_style", fallback.deskClockStyle) ?: fallback.deskClockStyle
        profile.deskClockTextColorId = prefs.getString("${prefix}desk_clock_text_color_id", fallback.deskClockTextColorId) ?: fallback.deskClockTextColorId
        profile.deskClockBackgroundTheme = prefs.getString("${prefix}desk_clock_background_theme", fallback.deskClockBackgroundTheme) ?: fallback.deskClockBackgroundTheme
        profile.showCardClock = prefs.getBoolean("${prefix}card_show_clock", fallback.showCardClock)
        profile.showDeskClockSeconds = prefs.getBoolean("${prefix}desk_clock_show_seconds", fallback.showDeskClockSeconds)
        profile.cardClockPosition = prefs.getString("${prefix}card_clock_position", fallback.cardClockPosition) ?: fallback.cardClockPosition
        profile.cardClockScale = prefs.getFloat("${prefix}card_clock_scale", fallback.cardClockScale).coerceIn(0.55f, 1.45f)
        profile.showCardSleepBar = prefs.getBoolean("${prefix}card_show_sleep_bar", fallback.showCardSleepBar)
        profile.sleepBarColorId = prefs.getString("${prefix}sleep_bar_color_id", fallback.sleepBarColorId) ?: fallback.sleepBarColorId
        profile.sleepBarCornerRadiusDp = prefs.getFloat("${prefix}sleep_bar_corner_radius_dp", fallback.sleepBarCornerRadiusDp).coerceIn(0f, 28f)
        profile.sleepBarHeightDp = prefs.getFloat("${prefix}sleep_bar_height_dp", fallback.sleepBarHeightDp).coerceIn(28f, 72f)
        profile.sleepBarWidthFraction = prefs.getFloat("${prefix}sleep_bar_width_fraction", fallback.sleepBarWidthFraction).coerceIn(0.60f, 1.0f)
        profile.sleepBarAlpha = prefs.getFloat("${prefix}sleep_bar_alpha", fallback.sleepBarAlpha).coerceIn(0.15f, 1.0f)
        profile.showSleepBarLabel = prefs.getBoolean("${prefix}sleep_bar_show_label", fallback.showSleepBarLabel)
        profile.showCardWeather = prefs.getBoolean("${prefix}card_show_weather", fallback.showCardWeather)
        profile.showCardBluetooth = prefs.getBoolean("${prefix}card_show_bluetooth", fallback.showCardBluetooth)
    }

    private fun targetList(target: CardAppearanceTarget): List<CardAppearanceTarget> = when (target) {
        CardAppearanceTarget.ALL -> listOf(
            CardAppearanceTarget.HOME,
            CardAppearanceTarget.RECORDS
        )
        else -> listOf(target)
    }

    private fun prefPrefixFor(target: CardAppearanceTarget): String = when (target) {
        CardAppearanceTarget.ALL, CardAppearanceTarget.HOME -> ""
        CardAppearanceTarget.RECORDS -> "records_"
    }

    fun setDeleteButtonVisible(context: Context, visible: Boolean) {
        showDeleteButton = visible
        save(context, "reader_show_delete", visible)
    }

    fun setNotificationButtonVisible(context: Context, visible: Boolean) {
        showNotificationButton = visible
        save(context, "reader_show_notification", visible)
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

    fun setNotesBottomBarVisible(context: Context, visible: Boolean) {
        showNotesBottomBar = visible
        save(context, "notes_show_bottom_bar", visible)
    }

    fun setNotesAddPillsVisible(context: Context, visible: Boolean) {
        showNotesAddPills = visible
        save(context, "notes_show_add_pills", visible)
    }

    fun setNotesBlockControlsVisible(context: Context, visible: Boolean) {
        showNotesBlockControls = visible
        save(context, "notes_show_block_controls", visible)
    }

    fun setNotesDotGridVisible(context: Context, visible: Boolean) {
        showNotesDotGrid = visible
        save(context, "notes_show_dot_grid", visible)
    }

    fun setNotesFloatingCornerStyle(context: Context, style: com.example.ui.quickaccess.ReaderEnlargedCornerStyle) {
        notesFloatingCornerStyle = style
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit().putString("notes_floating_corner_style", style.key).apply()
    }

    fun setNotesSurfaceStyle(context: Context, style: com.example.ui.quickaccess.OverlaySurfaceStyle) {
        notesSurfaceStyle = style
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
            .edit().putString("notes_surface_style", style.key).apply()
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

    fun setDeskClockStyle(
        context: Context,
        style: String,
        target: CardAppearanceTarget = CardAppearanceTarget.HOME
    ) {
        val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
        targetList(target).forEach { t ->
            if (t == CardAppearanceTarget.HOME) deskClockStyle = style
            profileForTarget(t).deskClockStyle = style
            editor.putString("${prefPrefixFor(t)}desk_clock_style", style)
        }
        editor.apply()
    }

    fun setDeskClockTextColorId(
        context: Context,
        colorId: String,
        target: CardAppearanceTarget = CardAppearanceTarget.HOME
    ) {
        val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
        targetList(target).forEach { t ->
            if (t == CardAppearanceTarget.HOME) deskClockTextColorId = colorId
            profileForTarget(t).deskClockTextColorId = colorId
            editor.putString("${prefPrefixFor(t)}desk_clock_text_color_id", colorId)
        }
        editor.apply()
    }

    fun setDeskClockBackgroundTheme(
        context: Context,
        theme: String,
        target: CardAppearanceTarget = CardAppearanceTarget.HOME
    ) {
        val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
        targetList(target).forEach { t ->
            if (t == CardAppearanceTarget.HOME) deskClockBackgroundTheme = theme
            profileForTarget(t).deskClockBackgroundTheme = theme
            editor.putString("${prefPrefixFor(t)}desk_clock_background_theme", theme)
        }
        editor.apply()
    }

    fun setCardClockVisible(
        context: Context,
        visible: Boolean,
        target: CardAppearanceTarget = CardAppearanceTarget.HOME
    ) {
        val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
        targetList(target).forEach { t ->
            if (t == CardAppearanceTarget.HOME) showCardClock = visible
            profileForTarget(t).showCardClock = visible
            editor.putBoolean("${prefPrefixFor(t)}card_show_clock", visible)
        }
        editor.apply()
    }

    fun setDeskClockSecondsVisible(
        context: Context,
        visible: Boolean,
        target: CardAppearanceTarget = CardAppearanceTarget.HOME
    ) {
        val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
        targetList(target).forEach { t ->
            if (t == CardAppearanceTarget.HOME) showDeskClockSeconds = visible
            profileForTarget(t).showDeskClockSeconds = visible
            editor.putBoolean("${prefPrefixFor(t)}desk_clock_show_seconds", visible)
        }
        editor.apply()
    }

    fun setLandscapeDeskClockEnabled(context: Context, enabled: Boolean) {
        enableLandscapeDeskClock = enabled
        save(context, "enable_landscape_desk_clock", enabled)
    }

    fun setCardClockPosition(
        context: Context,
        position: String,
        target: CardAppearanceTarget = CardAppearanceTarget.HOME
    ) {
        val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
        targetList(target).forEach { t ->
            if (t == CardAppearanceTarget.HOME) cardClockPosition = position
            profileForTarget(t).cardClockPosition = position
            editor.putString("${prefPrefixFor(t)}card_clock_position", position)
        }
        editor.apply()
    }

    fun setCardClockScale(
        context: Context,
        scale: Float,
        target: CardAppearanceTarget = CardAppearanceTarget.HOME
    ) {
        val clamped = scale.coerceIn(0.55f, 1.45f)
        val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
        targetList(target).forEach { t ->
            if (t == CardAppearanceTarget.HOME) cardClockScale = clamped
            profileForTarget(t).cardClockScale = clamped
            editor.putFloat("${prefPrefixFor(t)}card_clock_scale", clamped)
        }
        editor.apply()
    }

    fun setCardSleepBarVisible(
        context: Context,
        visible: Boolean,
        target: CardAppearanceTarget = CardAppearanceTarget.HOME
    ) {
        val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
        targetList(target).forEach { t ->
            if (t == CardAppearanceTarget.HOME) showCardSleepBar = visible
            profileForTarget(t).showCardSleepBar = visible
            editor.putBoolean("${prefPrefixFor(t)}card_show_sleep_bar", visible)
        }
        editor.apply()
    }

    fun isSleepBarVisibleForMode(
        mode: com.example.dream.HomeCalendarMode
    ): Boolean = when (mode) {
        com.example.dream.HomeCalendarMode.DAILY -> homeProfile.showCardSleepBar
        com.example.dream.HomeCalendarMode.WEEKLY -> showSleepBarWeekly
        com.example.dream.HomeCalendarMode.MONTHLY -> showSleepBarMonthly
        com.example.dream.HomeCalendarMode.YEARLY -> showSleepBarYearly
    }

    fun setSleepBarVisibleForMode(
        context: Context,
        mode: com.example.dream.HomeCalendarMode,
        visible: Boolean,
        target: CardAppearanceTarget = CardAppearanceTarget.HOME
    ) {
        val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
        when (mode) {
            com.example.dream.HomeCalendarMode.DAILY -> setCardSleepBarVisible(context, visible, target)
            com.example.dream.HomeCalendarMode.WEEKLY -> {
                if (target == CardAppearanceTarget.ALL || target == CardAppearanceTarget.HOME) {
                    showSleepBarWeekly = visible
                    editor.putBoolean("card_show_sleep_bar_weekly", visible)
                }
                editor.apply()
            }
            com.example.dream.HomeCalendarMode.MONTHLY -> {
                if (target == CardAppearanceTarget.ALL || target == CardAppearanceTarget.HOME) {
                    showSleepBarMonthly = visible
                    editor.putBoolean("card_show_sleep_bar_monthly", visible)
                }
                editor.apply()
            }
            com.example.dream.HomeCalendarMode.YEARLY -> {
                if (target == CardAppearanceTarget.ALL || target == CardAppearanceTarget.HOME) {
                    showSleepBarYearly = visible
                    editor.putBoolean("card_show_sleep_bar_yearly", visible)
                }
                editor.apply()
            }
        }
    }

    fun sleepBarHeightForMode(
        mode: com.example.dream.HomeCalendarMode
    ): Float = when (mode) {
        com.example.dream.HomeCalendarMode.DAILY -> homeProfile.sleepBarHeightDp
        com.example.dream.HomeCalendarMode.WEEKLY -> sleepBarHeightWeeklyDp
        com.example.dream.HomeCalendarMode.MONTHLY -> sleepBarHeightMonthlyDp
        com.example.dream.HomeCalendarMode.YEARLY -> sleepBarHeightYearlyDp
    }

    fun setSleepBarHeightForMode(
        context: Context,
        mode: com.example.dream.HomeCalendarMode,
        heightDp: Float,
        target: CardAppearanceTarget = CardAppearanceTarget.HOME
    ) {
        val clamped = heightDp.coerceIn(28f, 72f)
        val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
        when (mode) {
            com.example.dream.HomeCalendarMode.DAILY -> setSleepBarHeightDp(context, clamped, target)
            com.example.dream.HomeCalendarMode.WEEKLY -> {
                if (target == CardAppearanceTarget.ALL || target == CardAppearanceTarget.HOME) {
                    sleepBarHeightWeeklyDp = clamped
                    editor.putFloat("sleep_bar_height_dp_weekly", clamped)
                }
                if (target == CardAppearanceTarget.ALL) {
                    setSleepBarHeightDp(context, clamped, CardAppearanceTarget.RECORDS)
                }
                editor.apply()
            }
            com.example.dream.HomeCalendarMode.MONTHLY -> {
                if (target == CardAppearanceTarget.ALL || target == CardAppearanceTarget.HOME) {
                    sleepBarHeightMonthlyDp = clamped
                    editor.putFloat("sleep_bar_height_dp_monthly", clamped)
                }
                if (target == CardAppearanceTarget.ALL) {
                    setSleepBarHeightDp(context, clamped, CardAppearanceTarget.RECORDS)
                }
                editor.apply()
            }
            com.example.dream.HomeCalendarMode.YEARLY -> {
                if (target == CardAppearanceTarget.ALL || target == CardAppearanceTarget.HOME) {
                    sleepBarHeightYearlyDp = clamped
                    editor.putFloat("sleep_bar_height_dp_yearly", clamped)
                }
                if (target == CardAppearanceTarget.ALL) {
                    setSleepBarHeightDp(context, clamped, CardAppearanceTarget.RECORDS)
                }
                editor.apply()
            }
        }
    }

    fun setSleepBarColorId(
        context: Context,
        colorId: String,
        target: CardAppearanceTarget = CardAppearanceTarget.HOME
    ) {
        val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
        targetList(target).forEach { t ->
            if (t == CardAppearanceTarget.HOME) sleepBarColorId = colorId
            profileForTarget(t).sleepBarColorId = colorId
            editor.putString("${prefPrefixFor(t)}sleep_bar_color_id", colorId)
        }
        editor.apply()
    }

    fun setSleepBarCornerRadiusDp(
        context: Context,
        radiusDp: Float,
        target: CardAppearanceTarget = CardAppearanceTarget.HOME
    ) {
        val clamped = radiusDp.coerceIn(0f, 28f)
        val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
        targetList(target).forEach { t ->
            if (t == CardAppearanceTarget.HOME) sleepBarCornerRadiusDp = clamped
            profileForTarget(t).sleepBarCornerRadiusDp = clamped
            editor.putFloat("${prefPrefixFor(t)}sleep_bar_corner_radius_dp", clamped)
        }
        editor.apply()
    }

    fun setSleepBarHeightDp(
        context: Context,
        heightDp: Float,
        target: CardAppearanceTarget = CardAppearanceTarget.HOME
    ) {
        val clamped = heightDp.coerceIn(28f, 72f)
        val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
        targetList(target).forEach { t ->
            if (t == CardAppearanceTarget.HOME) sleepBarHeightDp = clamped
            profileForTarget(t).sleepBarHeightDp = clamped
            editor.putFloat("${prefPrefixFor(t)}sleep_bar_height_dp", clamped)
        }
        editor.apply()
    }

    fun setSleepBarWidthFraction(
        context: Context,
        widthFraction: Float,
        target: CardAppearanceTarget = CardAppearanceTarget.HOME
    ) {
        val clamped = widthFraction.coerceIn(0.60f, 1.0f)
        val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
        targetList(target).forEach { t ->
            if (t == CardAppearanceTarget.HOME) sleepBarWidthFraction = clamped
            profileForTarget(t).sleepBarWidthFraction = clamped
            editor.putFloat("${prefPrefixFor(t)}sleep_bar_width_fraction", clamped)
        }
        editor.apply()
    }

    fun setSleepBarAlpha(
        context: Context,
        alpha: Float,
        target: CardAppearanceTarget = CardAppearanceTarget.HOME
    ) {
        val clamped = alpha.coerceIn(0.15f, 1.0f)
        val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
        targetList(target).forEach { t ->
            if (t == CardAppearanceTarget.HOME) sleepBarAlpha = clamped
            profileForTarget(t).sleepBarAlpha = clamped
            editor.putFloat("${prefPrefixFor(t)}sleep_bar_alpha", clamped)
        }
        editor.apply()
    }

    fun setSleepBarLabelVisible(
        context: Context,
        visible: Boolean,
        target: CardAppearanceTarget = CardAppearanceTarget.HOME
    ) {
        val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
        targetList(target).forEach { t ->
            if (t == CardAppearanceTarget.HOME) showSleepBarLabel = visible
            profileForTarget(t).showSleepBarLabel = visible
            editor.putBoolean("${prefPrefixFor(t)}sleep_bar_show_label", visible)
        }
        editor.apply()
    }

    fun resetDeskClockAndSleepBarDefaults(
        context: Context,
        target: CardAppearanceTarget = CardAppearanceTarget.ALL
    ) {
        val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
        targetList(target).forEach { t ->
            val prefix = prefPrefixFor(t)
            val profile = profileForTarget(t)
            profile.deskClockStyle = "led_7_segment"
            profile.deskClockTextColorId = "auto"
            profile.deskClockBackgroundTheme = "siyah"
            profile.showCardClock = true
            profile.showDeskClockSeconds = true
            profile.cardClockPosition = "sol"
            profile.cardClockScale = 1.0f
            profile.showCardSleepBar = true
            profile.sleepBarColorId = "#FDFF00"
            profile.sleepBarCornerRadiusDp = 16f
            profile.sleepBarHeightDp = 56f
            profile.sleepBarWidthFraction = 1.0f
            profile.sleepBarAlpha = 1.0f
            profile.showSleepBarLabel = true
            profile.showCardWeather = true
            profile.showCardBluetooth = true

            editor
                .putString("${prefix}desk_clock_style", profile.deskClockStyle)
                .putString("${prefix}desk_clock_text_color_id", profile.deskClockTextColorId)
                .putString("${prefix}desk_clock_background_theme", profile.deskClockBackgroundTheme)
                .putBoolean("${prefix}card_show_clock", profile.showCardClock)
                .putBoolean("${prefix}desk_clock_show_seconds", profile.showDeskClockSeconds)
                .putString("${prefix}card_clock_position", profile.cardClockPosition)
                .putFloat("${prefix}card_clock_scale", profile.cardClockScale)
                .putBoolean("${prefix}card_show_sleep_bar", profile.showCardSleepBar)
                .putString("${prefix}sleep_bar_color_id", profile.sleepBarColorId)
                .putFloat("${prefix}sleep_bar_corner_radius_dp", profile.sleepBarCornerRadiusDp)
                .putFloat("${prefix}sleep_bar_height_dp", profile.sleepBarHeightDp)
                .putFloat("${prefix}sleep_bar_width_fraction", profile.sleepBarWidthFraction)
                .putFloat("${prefix}sleep_bar_alpha", profile.sleepBarAlpha)
                .putBoolean("${prefix}sleep_bar_show_label", profile.showSleepBarLabel)
                .putBoolean("${prefix}card_show_weather", profile.showCardWeather)
                .putBoolean("${prefix}card_show_bluetooth", profile.showCardBluetooth)

            if (t == CardAppearanceTarget.HOME) {
                deskClockStyle = profile.deskClockStyle
                deskClockTextColorId = profile.deskClockTextColorId
                deskClockBackgroundTheme = profile.deskClockBackgroundTheme
                showCardClock = profile.showCardClock
                showDeskClockSeconds = profile.showDeskClockSeconds
                enableLandscapeDeskClock = true
                cardClockPosition = profile.cardClockPosition
                cardClockScale = profile.cardClockScale
                showCardSleepBar = profile.showCardSleepBar
                showSleepBarWeekly = true
                showSleepBarMonthly = true
                showSleepBarYearly = true
                sleepBarColorId = profile.sleepBarColorId
                sleepBarCornerRadiusDp = profile.sleepBarCornerRadiusDp
                sleepBarHeightDp = profile.sleepBarHeightDp
                sleepBarHeightWeeklyDp = 56f
                sleepBarHeightMonthlyDp = 36f
                sleepBarHeightYearlyDp = 36f
                sleepBarWidthFraction = profile.sleepBarWidthFraction
                sleepBarAlpha = profile.sleepBarAlpha
                showSleepBarLabel = profile.showSleepBarLabel
                showCardWeather = profile.showCardWeather
                showCardBluetooth = profile.showCardBluetooth

                editor
                    .putBoolean("enable_landscape_desk_clock", true)
                    .putBoolean("card_show_sleep_bar_weekly", true)
                    .putBoolean("card_show_sleep_bar_monthly", true)
                    .putBoolean("card_show_sleep_bar_yearly", true)
                    .putFloat("sleep_bar_height_dp_weekly", 56f)
                    .putFloat("sleep_bar_height_dp_monthly", 36f)
                    .putFloat("sleep_bar_height_dp_yearly", 36f)
            }
        }
        editor.apply()
    }

    fun resetWeatherDefaults(context: Context) {
        setCardWeatherVisible(context, true, CardAppearanceTarget.ALL)
    }

    fun resetSensorsAndWeatherDefaults(context: Context) {
        setCardWeatherVisible(context, true, CardAppearanceTarget.ALL)
        setCardBluetoothVisible(context, true, CardAppearanceTarget.ALL)
    }

    fun setCardWeatherVisible(
        context: Context,
        visible: Boolean,
        target: CardAppearanceTarget = CardAppearanceTarget.ALL
    ) {
        val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
        targetList(target).forEach { t ->
            if (t == CardAppearanceTarget.HOME) showCardWeather = visible
            profileForTarget(t).showCardWeather = visible
            editor.putBoolean("${prefPrefixFor(t)}card_show_weather", visible)
        }
        editor.apply()
    }

    fun setCardBluetoothVisible(
        context: Context,
        visible: Boolean,
        target: CardAppearanceTarget = CardAppearanceTarget.HOME
    ) {
        val editor = AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
        targetList(target).forEach { t ->
            if (t == CardAppearanceTarget.HOME) showCardBluetooth = visible
            profileForTarget(t).showCardBluetooth = visible
            editor.putBoolean("${prefPrefixFor(t)}card_show_bluetooth", visible)
        }
        editor.apply()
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
