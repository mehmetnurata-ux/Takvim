package com.example.ui.quickaccess

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.MenuOpen
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.ExposurePlus1
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.filled.Visibility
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
    const val SIDE_TOP_TODAY_HIZB_ID = "side_top_today_hizb"
    const val SIDE_TOP_HATIM_ID = "side_top_hatim"
    const val SIDE_TOP_AMOLED_ID = "side_top_amoled"

    const val SIDE_MODE_DAILY_ID = "side_mode_daily"
    const val SIDE_MODE_WEEKLY_ID = "side_mode_weekly"
    const val SIDE_MODE_MONTHLY_ID = "side_mode_monthly"
    const val SIDE_MODE_YEARLY_ID = "side_mode_yearly"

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

    fun buildSideMenuTopActionItems(): List<SideMenuItem> = listOf(
        SideMenuItem(
            id = SIDE_TOP_RESUME_ID,
            title = "Kaldığın Yerden Devam Et",
            icon = Icons.Default.PlayArrow
        ),
        SideMenuItem(
            id = SIDE_TOP_AMOLED_ID,
            title = "AMOLED Sayaç",
            icon = Icons.Default.Fullscreen
        )
    )

    @Suppress("UNUSED_PARAMETER")
    fun buildSideMenuItems(
        activeCardNumber: Int? = null,
        activeCalendarMode: HomeCalendarMode = HomeCalendarMode.DAILY
    ): List<SideMenuItem> = listOf(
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
        )
    )

    fun buildAllSideMenuSettingItems(
        activeCardNumber: Int? = null,
        activeCalendarMode: HomeCalendarMode = HomeCalendarMode.DAILY
    ): List<SideMenuItem> {
        return buildSideMenuTopActionItems() + buildSideMenuItems(activeCardNumber, activeCalendarMode)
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
        isMiniCounterActive: Boolean = false,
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
                title = "Aylık Notlar",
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
                id = "qa_in_reader_search",
                title = "Bölüm İçi Arama",
                category = "Okuma & Görünüm",
                icon = Icons.Default.FindInPage,
                isEnabled = isReaderOpen,
                isActive = false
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
                id = "qa_mini_counter",
                title = "Tekrar Sayacı",
                category = "Okuma & Görünüm",
                icon = Icons.Default.ExposurePlus1,
                isEnabled = isReaderOpen,
                isActive = isMiniCounterActive
            ),
            QuickAccessItem(
                id = "qa_amoled_counter",
                title = "AMOLED Sayaç",
                category = "Okuma & Görünüm",
                icon = Icons.Default.Fullscreen,
                isEnabled = true,
                isActive = false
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
