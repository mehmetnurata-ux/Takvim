package com.example.ui.quickaccess

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.MenuOpen
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SpaceDashboard
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Widgets
import com.example.dream.HomeCalendarMode

object DelailulQuickAccessCatalog {

    val defaultQuickSlotIds = listOf(
        QUICK_ACTION_READER_TOOLS_SET_ID,
        QUICK_ACTION_READER_MODE_SET_ID,
        "qa_home",
        "qa_eye_filter",
        "qa_settings"
    )

    const val SIDE_TOP_RESUME_ID = "side_top_resume"
    const val SIDE_TOP_TODAY_ID = "side_top_today"
    const val SIDE_TOP_NEW_CATEGORY_ID = "side_top_new_category"
    const val SIDE_TOP_HOME_ID = "side_top_home"
    const val SIDE_TOP_RECORDS_ID = "side_top_records"

    const val SIDE_TOP_TODAY_HIZB_ID = "side_top_today_hizb"
    const val SIDE_TOP_HATIM_ID = "side_top_hatim"

    const val SIDE_MODE_DAILY_ID = "side_mode_daily"
    const val SIDE_MODE_WEEKLY_ID = "side_mode_weekly"
    const val SIDE_MODE_MONTHLY_ID = "side_mode_monthly"
    const val SIDE_MODE_YEARLY_ID = "side_mode_yearly"

    // İlk kurulumda menü kalabalık görünmesin diye varsayılan gizli tutulan ileri düğmeler.
    // Kullanıcı Ayarlar > Yan Menü bölümünden dilediğini tek dokunuşla açabilir.
    val defaultHiddenSideMenuIds: Set<String> = setOf(
        SIDE_TOP_NEW_CATEGORY_ID,
        "sec_stats",
        "sec_hatim",
        "tool_search",
        "tool_eye_filter",
        "tool_view_mode",
        "tool_keep_screen_on",
        "set_themes_appearance",
        "set_fonts",
        "set_page_card_appearance",
        "set_desk_clock",
        "set_weather",
        "set_widgets",
        "set_side_menu",
        "set_quick_access",
        "set_nav_bar",
        "set_copy_module",
        "set_reminders",
        "set_backup",
        "set_about"
    )

    fun cardSideMenuId(cardNumber: Int): String = "card_$cardNumber"

    fun parseCardNumberFromSideMenuId(id: String): Int? {
        if (!id.startsWith("card_")) return null
        return id.removePrefix("card_").toIntOrNull()
    }

    fun parseCalendarModeFromSideMenuId(id: String): HomeCalendarMode? = when (id) {
        SIDE_MODE_DAILY_ID -> HomeCalendarMode.DAILY
        SIDE_MODE_WEEKLY_ID -> HomeCalendarMode.WEEKLY
        SIDE_MODE_MONTHLY_ID -> HomeCalendarMode.MONTHLY
        SIDE_MODE_YEARLY_ID -> HomeCalendarMode.YEARLY
        else -> null
    }

    fun buildSideMenuTopActionItems(
        activeSectionId: String? = null,
        resumeTitle: String = "Kaldığın Yerden Devam Et"
    ): List<SideMenuItem> = listOf(
        SideMenuItem(
            id = SIDE_TOP_RESUME_ID,
            title = resumeTitle,
            icon = Icons.Default.PlayArrow
        ),
        SideMenuItem(
            id = SIDE_TOP_TODAY_ID,
            title = "Bugüne Git",
            icon = Icons.Default.Today
        ),
        SideMenuItem(
            id = SIDE_TOP_HOME_ID,
            title = "Takvim",
            icon = Icons.Default.Home,
            isSelected = activeSectionId == SIDE_TOP_HOME_ID
        ),
        SideMenuItem(
            id = SIDE_TOP_RECORDS_ID,
            title = "Özel Notlar",
            icon = Icons.Default.Bookmark,
            isSelected = activeSectionId == SIDE_TOP_RECORDS_ID
        ),
        SideMenuItem(
            id = SIDE_TOP_NEW_CATEGORY_ID,
            title = "Kategori Ekle",
            icon = Icons.Default.AddCircleOutline
        )
    )

    @Suppress("UNUSED_PARAMETER")
    fun buildSideMenuItems(
        activeCardNumber: Int? = null,
        activeCalendarMode: HomeCalendarMode = HomeCalendarMode.DAILY,
        activeSectionId: String? = null,
        isEyeFilterActive: Boolean = false,
        is169ViewMode: Boolean = false,
        isKeepScreenOn: Boolean = false
    ): List<SideMenuItem> = listOf(
        // --- Bölümler (side_mode_* / sec_*) ---
        SideMenuItem(
            id = SIDE_MODE_DAILY_ID,
            title = "Günlük",
            icon = Icons.Default.Today,
            isSelected = activeCalendarMode == HomeCalendarMode.DAILY
        ),
        SideMenuItem(
            id = SIDE_MODE_WEEKLY_ID,
            title = "Haftalık",
            icon = Icons.Default.DateRange,
            isSelected = activeCalendarMode == HomeCalendarMode.WEEKLY
        ),
        SideMenuItem(
            id = SIDE_MODE_MONTHLY_ID,
            title = "Aylık",
            icon = Icons.Default.CalendarMonth,
            isSelected = activeCalendarMode == HomeCalendarMode.MONTHLY
        ),
        SideMenuItem(
            id = SIDE_MODE_YEARLY_ID,
            title = "Yıllık",
            icon = Icons.Default.CalendarToday,
            isSelected = activeCalendarMode == HomeCalendarMode.YEARLY
        ),
        SideMenuItem(
            id = "sec_stats",
            title = "Takvim Özeti",
            icon = Icons.Default.BarChart,
            isSelected = activeSectionId == "sec_stats"
        ),
        SideMenuItem(
            id = "sec_hatim",
            title = "Gün Takibi",
            icon = Icons.Default.CheckCircle,
            isSelected = activeSectionId == "sec_hatim"
        ),
        SideMenuItem(
            id = "sec_settings",
            title = "Ayarlar",
            icon = Icons.Default.Settings,
            isSelected = activeSectionId == "sec_settings"
        ),

        // --- Hızlı Araçlar (tool_*) ---
        SideMenuItem(
            id = "tool_search",
            title = "Arama",
            icon = Icons.Default.Search
        ),
        SideMenuItem(
            id = "tool_eye_filter",
            title = "Göz Koruma Filtresi",
            icon = Icons.Default.Visibility,
            isSelected = isEyeFilterActive
        ),
        SideMenuItem(
            id = "tool_view_mode",
            title = "Kart Görünümü",
            icon = Icons.Default.ViewCarousel,
            isSelected = is169ViewMode
        ),
        SideMenuItem(
            id = "tool_keep_screen_on",
            title = "Ekranı Açık Tut",
            icon = Icons.Default.LightMode,
            isSelected = isKeepScreenOn
        ),
        SideMenuItem(
            id = "tool_note_voice",
            title = "Ses Kaydı",
            icon = Icons.Default.GraphicEq
        ),
        SideMenuItem(
            id = "tool_note_image",
            title = "Görsel & Kapak Ekle",
            icon = Icons.Default.AddPhotoAlternate
        ),
        SideMenuItem(
            id = "tool_note_draw",
            title = "Çizim / Kalem",
            icon = Icons.Default.Draw
        ),
        SideMenuItem(
            id = "tool_note_checklist",
            title = "Liste / Madde",
            icon = Icons.Default.CheckBox
        ),
        SideMenuItem(
            id = "tool_note_format",
            title = "Metin Biçimlendirme",
            icon = Icons.Default.TextFields
        ),
        SideMenuItem(
            id = "tool_note_add_heading",
            title = "Başlık Ekle",
            icon = Icons.Default.Title
        ),
        SideMenuItem(
            id = "tool_note_add_text",
            title = "Not Satırı Ekle",
            icon = Icons.Default.EditNote
        ),

        // --- Ayar Sayfaları Doğrudan Geçiş (set_*) ---
        SideMenuItem(
            id = "set_themes_appearance",
            title = "Temalar",
            icon = Icons.Default.Palette,
            isSelected = activeSectionId == "set_themes_appearance"
        ),
        SideMenuItem(
            id = "set_fonts",
            title = "Yazı Tipleri",
            icon = Icons.Default.FormatSize,
            isSelected = activeSectionId == "set_fonts"
        ),
        SideMenuItem(
            id = "set_page_card_appearance",
            title = "Sayfa ve Kart Görünümü",
            icon = Icons.Default.DisplaySettings,
            isSelected = activeSectionId == "set_page_card_appearance"
        ),
        SideMenuItem(
            id = "set_desk_clock",
            title = "Masaüstü Saati",
            icon = Icons.Default.AccessTime,
            isSelected = activeSectionId == "set_desk_clock"
        ),
        SideMenuItem(
            id = "set_weather",
            title = "Hava Durumu",
            icon = Icons.Default.WbSunny,
            isSelected = activeSectionId == "set_weather"
        ),
        SideMenuItem(
            id = "set_widgets",
            title = "Widget Stüdyosu",
            icon = Icons.Default.Widgets,
            isSelected = activeSectionId == "set_widgets"
        ),
        SideMenuItem(
            id = "set_side_menu",
            title = "Yan Menü",
            icon = Icons.AutoMirrored.Filled.MenuOpen,
            isSelected = activeSectionId == "set_side_menu"
        ),
        SideMenuItem(
            id = "set_quick_access",
            title = "Hızlı Eylem Seti",
            icon = Icons.Default.DashboardCustomize,
            isSelected = activeSectionId == "set_quick_access"
        ),
        SideMenuItem(
            id = "set_nav_bar",
            title = "Navigasyon Barı",
            icon = Icons.Default.SpaceDashboard,
            isSelected = activeSectionId == "set_nav_bar"
        ),
        SideMenuItem(
            id = "set_copy_module",
            title = "Kopyalama Modülü",
            icon = Icons.Default.ContentCopy,
            isSelected = activeSectionId == "set_copy_module"
        ),
        SideMenuItem(
            id = "set_reminders",
            title = "Bildirimler",
            icon = Icons.Default.Notifications,
            isSelected = activeSectionId == "set_reminders"
        ),
        SideMenuItem(
            id = "set_backup",
            title = "Yedekleme",
            icon = Icons.Default.Backup,
            isSelected = activeSectionId == "set_backup"
        ),
        SideMenuItem(
            id = "set_about",
            title = "Hakkında",
            icon = Icons.Default.Info,
            isSelected = activeSectionId == "set_about"
        )
    )

    fun buildAllSideMenuSettingItems(
        activeCardNumber: Int? = null,
        activeCalendarMode: HomeCalendarMode = HomeCalendarMode.DAILY,
        activeSectionId: String? = null,
        isEyeFilterActive: Boolean = false,
        is169ViewMode: Boolean = false,
        isKeepScreenOn: Boolean = false
    ): List<SideMenuItem> {
        return buildSideMenuTopActionItems(activeSectionId = activeSectionId) + buildSideMenuItems(
            activeCardNumber = activeCardNumber,
            activeCalendarMode = activeCalendarMode,
            activeSectionId = activeSectionId,
            isEyeFilterActive = isEyeFilterActive,
            is169ViewMode = is169ViewMode,
            isKeepScreenOn = isKeepScreenOn
        )
    }

    fun buildQuickActions(
        isHomeActive: Boolean = false,
        isRecordsActive: Boolean = false,
        isHatimActive: Boolean = false,
        isSearchActive: Boolean = false,
        isSettingsActive: Boolean = false,
        isSideMenuExpanded: Boolean = false,
        isEyeFilterActive: Boolean = false,
        is169ViewMode: Boolean = false,
        isReaderOpen: Boolean = false,
        isReaderToolsActive: Boolean = false,
        isKeepScreenOn: Boolean = false,
        activeCardNumber: Int? = null,
        activeSettingCategoryId: String? = null
    ): List<QuickAccessItem> {
        return listOf(
            QuickAccessItem(
                id = "qa_home",
                title = "Ana Sayfa",
                category = "Gezinme",
                icon = Icons.Default.Home,
                isActive = isHomeActive
            ),
            QuickAccessItem(
                id = "qa_resume_reading",
                title = "Kaldığın Yerden Devam Et",
                category = "Gezinme",
                icon = Icons.Default.PlayArrow,
                isActive = false
            ),
            QuickAccessItem(
                id = "qa_records",
                title = "Özel Notlar",
                category = "Gezinme",
                icon = Icons.Default.Bookmark,
                isActive = isRecordsActive
            ),
            QuickAccessItem(
                id = "qa_search",
                title = "Arama",
                category = "Gezinme",
                icon = Icons.Default.Search,
                isActive = isSearchActive
            ),
            QuickAccessItem(
                id = "qa_settings",
                title = "Ayarlar",
                category = "Gezinme",
                icon = Icons.Default.Settings,
                isActive = isSettingsActive
            ),
            QuickAccessItem(
                id = QUICK_ACTION_READER_MODE_SET_ID,
                title = "Ar · Tr · An Okuma Modu Seti",
                category = "Okuma & Görünüm",
                icon = Icons.AutoMirrored.Filled.MenuBook,
                isActive = false
            ),
            QuickAccessItem(
                id = QUICK_ACTION_READER_TOOLS_SET_ID,
                title = "Okuma Araçları Seti",
                category = "Okuma & Görünüm",
                icon = Icons.Default.DisplaySettings,
                isEnabled = isReaderOpen,
                isActive = isReaderToolsActive
            ),
            QuickAccessItem(
                id = QUICK_ACTION_NOTES_TOOLS_SET_ID,
                title = "Not Araçları Seti",
                category = "Notlarım",
                icon = Icons.Default.EditNote,
                isEnabled = true,
                isActive = isReaderOpen
            ),
            QuickAccessItem(
                id = "qa_note_voice",
                title = "Ses Kaydı",
                category = "Notlarım",
                icon = Icons.Default.GraphicEq
            ),
            QuickAccessItem(
                id = "qa_note_image",
                title = "Görsel & Kapak",
                category = "Notlarım",
                icon = Icons.Default.AddPhotoAlternate
            ),
            QuickAccessItem(
                id = "qa_note_draw",
                title = "Çizim / Kalem",
                category = "Notlarım",
                icon = Icons.Default.Draw
            ),
            QuickAccessItem(
                id = "qa_note_checklist",
                title = "Liste / Madde",
                category = "Notlarım",
                icon = Icons.Default.CheckBox
            ),
            QuickAccessItem(
                id = "qa_note_format",
                title = "Metin Biçim",
                category = "Notlarım",
                icon = Icons.Default.TextFields
            ),
            QuickAccessItem(
                id = "qa_side_menu",
                title = "Yan Menüyü Aç / Kapat",
                category = "Okuma & Görünüm",
                icon = Icons.AutoMirrored.Filled.MenuOpen,
                isActive = isSideMenuExpanded
            ),
            QuickAccessItem(
                id = "qa_eye_filter",
                title = "Göz Koruma Filtresi",
                category = "Okuma & Görünüm",
                icon = Icons.Default.Visibility,
                isActive = isEyeFilterActive
            ),
            QuickAccessItem(
                id = "qa_keep_screen_on",
                title = "Ekranı Açık Tut",
                category = "Okuma & Görünüm",
                icon = Icons.Default.LightMode,
                isActive = isKeepScreenOn
            ),
            QuickAccessItem(
                id = "qa_view_mode",
                title = "Kart Görünümü (Full / 16:9)",
                category = "Okuma & Görünüm",
                icon = Icons.Default.ViewCarousel,
                isActive = is169ViewMode
            ),
            QuickAccessItem(
                id = "qa_side_menu_settings",
                title = "Yan Menü Ayarları",
                category = "Araçlar",
                icon = Icons.AutoMirrored.Filled.MenuOpen,
                isActive = activeSettingCategoryId == "side_menu"
            ),
            QuickAccessItem(
                id = "qa_quick_settings",
                title = "Hızlı Eylem Seti Ayarları",
                category = "Araçlar",
                icon = Icons.Default.Tune,
                isActive = activeSettingCategoryId == "quick_access"
            ),
            QuickAccessItem(
                id = "qa_reminders",
                title = "Bildirimler",
                category = "Araçlar",
                icon = Icons.Default.Notifications,
                isActive = activeSettingCategoryId == "reminders"
            ),
            QuickAccessItem(
                id = "qa_backup",
                title = "Yedekleme",
                category = "Araçlar",
                icon = Icons.Default.Backup,
                isActive = activeSettingCategoryId == "backup"
            )
        )
    }
}
