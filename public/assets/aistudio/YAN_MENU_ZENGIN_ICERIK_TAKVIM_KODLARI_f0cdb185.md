# Takvim Uygulaması İçin Zengin Yan Menü (Düğme Kataloğu, Sabitleme, Sıralama ve Ayarlar)

Bu dosya, mevcut Yan Menü (`FloatingSideMenu`) altyapısını **Esma / Zikir / Dua** alanından tamamen arındırıp bir **Takvim & Ajanda** uygulamasına uyarlamak için hazırlanmış tam kod ve entegrasyon paketidir.

---

## 🤖 DİĞER PROJEDEKİ AJANA NOT (Doğrudan Ajana İlet)

> **Ajana Talimat:**
> Bu projede `FloatingSideMenu` bileşeni zaten entegre durumda; mevcut yan menü görünümünü ve konum/sürükleme mekanizmasını bozma. Amacımız yan menüyü **çok daha zengin düğme seçenekleri, kategorize edilmiş ayar ekranı, sürükle-bırak sıralama ve dinamik öğe sabitleme** ile güçlendirmektir.
>
> Lütfen aşağıdaki mimariyi **Takvim uygulamamızın kendi ekranlarına, görünümlerine, takvim/etiket/etkinlik verilerine ve ayar alt sayfalarına** birebir uyarlayarak entegre et:
>
> 1. **5 Gruplu Düğme Kimlik (`id`) Sistemi:**
>    - `side_top_*` → En üstte duran ana aksiyonlar (örn. *Bugüne Git*, *Etkinlik Ekle*, *Ajanda*, *Takvim*)
>    - `pin_*` → Kullanıcının yan menüye dinamik olarak sabitlediği favori takvim, etiket veya önemli etkinlikler (`PinnedSideMenuEntry`)
>    - `sec_*` → Takvim görünümleri ve bölümler (örn. *Aylık*, *Haftalık*, *Günlük*, *Görevler*, *Özel Günler*, *Ayarlar*)
>    - `tool_*` → Tek dokunuşlu araçlar ve aç/kapa anahtarları (`isSelected` aktif vurgusu ve `enabled` durum kontrolü ile — örn. *Etkinlik Ara*, *Tarihe Git*, *Tatilleri Göster*, *Tamamlananları Gizle*, *Kompakt Görünüm*, *Ekranı Açık Tut*)
>    - `set_*` → Ayarlar listesini gezmeden doğrudan ilgili ayar alt sayfasına zıplayan kısayollar (örn. *Temalar*, *Takvim Görünümü*, *Hatırlatıcılar*, *Yan Menü*, *Yedekleme*)
> 2. **Sade Başlangıç + Geniş Katalog (`defaultHiddenSideMenuIds`):**
>    - Yeni eklenen ileri seviye araçlar ve ayar kısayolları varsayılan olarak gizli başlar (`defaultHiddenSideMenuIds`). Kullanıcı isterse **Ayarlar → Yan Menü** ekranından tek dokunuşla açıp kapatabilir, **"Varsayılan"** veya **"Tümünü Aç"** diyebilir.
>    - `side_menu_known_ids` mekanizması sayesinde uygulamaya gelecekte yeni düğme eklediğinde mevcut kullanıcının ayarları bozulmaz; yalnızca yeni eklenen ve varsayılan gizli işaretli düğmeler ilk açılışta gizli kalır.
> 3. **Dinamik Sabitleme (`SideMenuPinPickerOverlay`):**
>    - Kullanıcının Takvim uygulamasındaki gerçek **Takvimlerini, Etiketlerini/Kategorilerini veya Önemli Etkinlik/Geri Sayımlarını** `pinCandidates` olarak bu seçiciye besle ve `pin_*` tıklandığında doğrudan ilgili takvime/etkinliğe odaklanacak şekilde `handleSideMenuClick` içine bağla.
> 4. **Sürükle-Bırak Sıralama (`sideMenuOrder`):**
>    - Açık olan tüm yan menü düğmelerini ve sabitlenmiş öğeleri `SideMenuSettingsSection` içindeki sürükle-bırak listesiyle sıralanabilir yap. `FloatingSideMenu` içinde `customOrderIds` parametresi yoksa aşağıdaki gibi `rankMap` ile sıralama desteğini ekle.
> 5. **Temizlik Kuralı:**
>    - Aşağıdaki kodlar Takvim örneği üzerinden temizlenmiştir; uygulamamızda gerçek karşılığı olmayan bir `tool_*` veya `set_*` varsa bizim mevcut Takvim özelliklerimizle eşleştir veya karşılığı yoksa sahte/boş düğme bırakma (uygulamamızın kendi gerçek özelliklerine göre özelleştir).

---

## 1. Düğme Kataloğu (`AppSideMenuCatalog.kt`)

Takvim uygulamasının tüm yan menü düğmelerini ve varsayılan gizli setini tek merkezde tutar. İkonlar Material Icons standardındadır.

```kotlin
package com.example.ui.quickaccess // Kendi paket adına göre güncelle

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuOpen
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CalendarViewDay
import androidx.compose.material.icons.filled.CalendarViewWeek
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.ViewCompact
import androidx.compose.material.icons.filled.Weekend

object AppSideMenuCatalog {

    // İlk kurulumda menü kalabalık görünmesin diye varsayılan gizli tutulan ileri düğmeler.
    // Kullanıcı Ayarlar > Yan Menü bölümünden dilediğini tek dokunuşla açabilir.
    val defaultHiddenSideMenuIds: Set<String> = setOf(
        "tool_search",
        "tool_jump_date",
        "tool_toggle_holidays",
        "tool_toggle_weekends",
        "tool_hide_completed",
        "tool_compact_view",
        "tool_keep_screen_on",
        "set_themes_appearance",
        "set_calendar_view",
        "set_first_day",
        "set_reminders",
        "set_holidays",
        "set_side_menu",
        "set_backup",
        "set_about"
    )

    // 1) Üst Kısayollar (Menünün tepesindeki ana eylemler)
    fun buildSideMenuTopActionItems(activeSectionId: String? = null): List<SideMenuItem> = listOf(
        SideMenuItem(
            id = "side_top_today",
            title = "Bugüne Git",
            icon = Icons.Default.Today
        ),
        SideMenuItem(
            id = "side_top_new_event",
            title = "Etkinlik Ekle",
            icon = Icons.Default.AddCircleOutline
        ),
        SideMenuItem(
            id = "side_top_calendar",
            title = "Takvim",
            icon = Icons.Default.CalendarMonth,
            isSelected = activeSectionId == "side_top_calendar"
        ),
        SideMenuItem(
            id = "side_top_agenda",
            title = "Ajanda",
            icon = Icons.AutoMirrored.Filled.ViewList,
            isSelected = activeSectionId == "side_top_agenda"
        )
    )

    // 2) Bölümler, Hızlı Araçlar ve Doğrudan Ayar Geçişleri
    fun buildSideMenuItems(
        activeSectionId: String? = null,
        showHolidays: Boolean = true,
        highlightWeekends: Boolean = true,
        hideCompletedTasks: Boolean = false,
        isCompactView: Boolean = false,
        isKeepScreenOn: Boolean = false,
        hasCompletedTasksToggle: Boolean = true
    ): List<SideMenuItem> = listOf(
        // --- Bölümler (sec_*) ---
        SideMenuItem(
            id = "sec_month",
            title = "Aylık Görünüm",
            icon = Icons.Default.CalendarMonth,
            isSelected = activeSectionId == "sec_month"
        ),
        SideMenuItem(
            id = "sec_week",
            title = "Haftalık Görünüm",
            icon = Icons.Default.CalendarViewWeek,
            isSelected = activeSectionId == "sec_week"
        ),
        SideMenuItem(
            id = "sec_day",
            title = "Günlük Görünüm",
            icon = Icons.Default.CalendarViewDay,
            isSelected = activeSectionId == "sec_day"
        ),
        SideMenuItem(
            id = "sec_tasks",
            title = "Görevler",
            icon = Icons.Default.CheckCircleOutline,
            isSelected = activeSectionId == "sec_tasks"
        ),
        SideMenuItem(
            id = "sec_special_days",
            title = "Özel Günler",
            icon = Icons.Default.Celebration,
            isSelected = activeSectionId == "sec_special_days"
        ),
        SideMenuItem(
            id = "sec_countdown",
            title = "Geri Sayımlar",
            icon = Icons.Default.HourglassBottom,
            isSelected = activeSectionId == "sec_countdown"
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
            title = "Etkinlik Ara",
            icon = Icons.Default.Search
        ),
        SideMenuItem(
            id = "tool_jump_date",
            title = "Tarihe Git",
            icon = Icons.Default.DateRange
        ),
        SideMenuItem(
            id = "tool_toggle_holidays",
            title = "Resmî Tatiller",
            icon = Icons.Default.Event,
            isSelected = showHolidays
        ),
        SideMenuItem(
            id = "tool_toggle_weekends",
            title = "Hafta Sonu Vurgusu",
            icon = Icons.Default.Weekend,
            isSelected = highlightWeekends
        ),
        SideMenuItem(
            id = "tool_hide_completed",
            title = "Bitenleri Gizle",
            icon = Icons.Default.FilterList,
            isSelected = hideCompletedTasks,
            enabled = hasCompletedTasksToggle
        ),
        SideMenuItem(
            id = "tool_compact_view",
            title = "Kompakt Mod",
            icon = Icons.Default.ViewCompact,
            isSelected = isCompactView
        ),
        SideMenuItem(
            id = "tool_keep_screen_on",
            title = "Ekranı Açık Tut",
            icon = Icons.Default.LightMode,
            isSelected = isKeepScreenOn
        ),

        // --- Ayar Sayfaları Doğrudan Geçiş (set_*) ---
        SideMenuItem(
            id = "set_themes_appearance",
            title = "Temalar & Görünüm",
            icon = Icons.Default.Palette,
            isSelected = activeSectionId == "set_themes_appearance"
        ),
        SideMenuItem(
            id = "set_calendar_view",
            title = "Takvim Görünümü",
            icon = Icons.Default.DisplaySettings,
            isSelected = activeSectionId == "set_calendar_view"
        ),
        SideMenuItem(
            id = "set_first_day",
            title = "Hafta Başlangıcı",
            icon = Icons.Default.CalendarToday,
            isSelected = activeSectionId == "set_first_day"
        ),
        SideMenuItem(
            id = "set_reminders",
            title = "Hatırlatıcılar",
            icon = Icons.Default.Notifications,
            isSelected = activeSectionId == "set_reminders"
        ),
        SideMenuItem(
            id = "set_holidays",
            title = "Tatiller & Özel Günler",
            icon = Icons.Default.Celebration,
            isSelected = activeSectionId == "set_holidays"
        ),
        SideMenuItem(
            id = "set_side_menu",
            title = "Yan Menü",
            icon = Icons.AutoMirrored.Filled.MenuOpen,
            isSelected = activeSectionId == "set_side_menu"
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
        activeSectionId: String? = null,
        showHolidays: Boolean = true,
        highlightWeekends: Boolean = true,
        hideCompletedTasks: Boolean = false,
        isCompactView: Boolean = false,
        isKeepScreenOn: Boolean = false,
        hasCompletedTasksToggle: Boolean = true
    ): List<SideMenuItem> =
        buildSideMenuTopActionItems(activeSectionId = activeSectionId) + buildSideMenuItems(
            activeSectionId = activeSectionId,
            showHolidays = showHolidays,
            highlightWeekends = highlightWeekends,
            hideCompletedTasks = hideCompletedTasks,
            isCompactView = isCompactView,
            isKeepScreenOn = isKeepScreenOn,
            hasCompletedTasksToggle = hasCompletedTasksToggle
        )
}
```

---

## 2. Veri Modelleri, Durum ve Kalıcılık (`SideMenuState.kt` / Mevcut PreferencesManager Eklentisi)

Burada hem standart düğmeler (`SideMenuItem`), hem de kullanıcının yan menüye sabitleyeceği takvim/etiket/etkinlik öğeleri (`PinnedSideMenuEntry`) ile görünürlük + özel sıralama kalıcılığı yer alır.

```kotlin
package com.example.ui.quickaccess // Kendi paket adına göre güncelle

import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Label
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import org.json.JSONArray
import org.json.JSONObject

enum class OverlaySurfaceStyle(val key: String, val label: String) {
    FROSTED_LIGHT("seffaf_buzlu", "Buzlu Cam"),
    FROSTED_DARK("seffaf_koyu", "Koyu Buzlu"),
    FULL_GLASS("tam_cam", "Tam Cam"),
    MATTE_LIGHT("mat_acik", "Açık"),
    MATTE_DARK("mat_koyu", "Koyu");

    companion object {
        fun fromKey(key: String?): OverlaySurfaceStyle =
            entries.firstOrNull { it.key == key } ?: FROSTED_DARK
    }
}

enum class SideMenuSize(val key: String, val label: String) {
    SMALL("kucuk", "Küçük"),
    MEDIUM("orta", "Orta"),
    LARGE("buyuk", "Büyük");

    companion object {
        fun fromKey(key: String?): SideMenuSize =
            entries.firstOrNull { it.key == key } ?: SMALL
    }
}

data class SideMenuItem(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val isSelected: Boolean = false,
    val enabled: Boolean = true
)

/**
 * Yan menüye kullanıcı tarafından sabitlenen dinamik Takvim öğesi.
 * kind değerleri: "calendar" (Takvim/Grup), "tag" (Etiket/Kategori), "event" (Etkinlik/Özel Gün), "countdown" (Geri Sayım)
 */
data class PinnedSideMenuEntry(
    val id: String,          // Örn: "pin_cal_work", "pin_tag_urgent", "pin_evt_123"
    val kind: String,        // "calendar" | "tag" | "event" | "countdown"
    val title: String,
    val subtitle: String = "",
    val targetId: String = "",     // Takvim / Etiket / Etkinlik ID'si
    val secondaryId: String = ""   // Opsiyonel tarih ISO ("2026-05-19") veya bağlı takvim ID'si
) {
    fun toSideMenuItem(activeSectionId: String? = null): SideMenuItem {
        val itemIcon = when (kind) {
            "calendar" -> Icons.Default.CalendarMonth
            "tag" -> Icons.Default.Label
            "countdown" -> Icons.Default.HourglassBottom
            else -> Icons.Default.Event
        }
        return SideMenuItem(
            id = id,
            title = title,
            icon = itemIcon,
            isSelected = activeSectionId == id
        )
    }
}

class SideMenuPreferencesManager(
    private val prefsName: String = "side_menu_prefs"
) {
    var isSideMenuVisible by mutableStateOf(true)
        private set
    var isSideMenuHandleVisible by mutableStateOf(true)
        private set
    var isSideMenuOnLeft by mutableStateOf(false)
        private set
    var isSideMenuAutoHide by mutableStateOf(true)
        private set
    var sideMenuSize by mutableStateOf(SideMenuSize.SMALL)
        private set
    var sideMenuStyle by mutableStateOf(OverlaySurfaceStyle.FROSTED_DARK)
        private set
    var hiddenSideMenuIds by mutableStateOf(emptySet<String>())
        private set
    var pinnedSideMenuItems by mutableStateOf(emptyList<PinnedSideMenuEntry>())
        private set
    var sideMenuOrder by mutableStateOf(emptyList<String>())
        private set

    private var hasLoaded: Boolean = false
    private var catalogSideMenuIds: List<String> = emptyList()
    private var registeredSideMenuIds: Set<String> = emptySet()
    var defaultHiddenSideMenuIds: Set<String> = emptySet()
        private set

    val isSideMenuOrderCustom: Boolean
        get() = sideMenuOrder != computeDefaultSideMenuOrder(pinnedSideMenuItems.map { it.id })

    private fun computeDefaultSideMenuOrder(pinnedIds: List<String>): List<String> {
        val baseIds = (catalogSideMenuIds + pinnedIds).distinct()
        val topIds = baseIds.filter { it.startsWith("side_top_") }
        val pinIds = pinnedIds.distinct()
        val secIds = baseIds.filter { it.startsWith("sec_") }
        val toolIds = baseIds.filter { it.startsWith("tool_") }
        val setIds = baseIds.filter { it.startsWith("set_") }
        val otherIds = baseIds.filterNot {
            it.startsWith("side_top_") ||
                it.startsWith("pin_") ||
                it.startsWith("sec_") ||
                it.startsWith("tool_") ||
                it.startsWith("set_")
        }
        return (topIds + pinIds + secIds + toolIds + setIds + otherIds).distinct()
    }

    private fun parsePinnedEntries(json: String?): List<PinnedSideMenuEntry> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            val result = mutableListOf<PinnedSideMenuEntry>()
            val seenIds = mutableSetOf<String>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id", "").trim()
                val kind = obj.optString("kind", "").trim()
                val title = obj.optString("title", "").trim()
                if (id.isEmpty() || kind.isEmpty() || title.isEmpty() || !seenIds.add(id)) continue
                result.add(
                    PinnedSideMenuEntry(
                        id = id,
                        kind = kind,
                        title = title,
                        subtitle = obj.optString("subtitle", ""),
                        targetId = obj.optString("targetId", ""),
                        secondaryId = obj.optString("secondaryId", "")
                    )
                )
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun serializePinnedEntries(entries: List<PinnedSideMenuEntry>): String {
        val arr = JSONArray()
        entries.forEach { entry ->
            arr.put(
                JSONObject().apply {
                    put("id", entry.id)
                    put("kind", entry.kind)
                    put("title", entry.title)
                    put("subtitle", entry.subtitle)
                    put("targetId", entry.targetId)
                    put("secondaryId", entry.secondaryId)
                }
            )
        }
        return arr.toString()
    }

    private fun reconcileSideMenuOrder(savedOrder: List<String>, pinnedIds: List<String>): List<String> {
        val defaultOrder = computeDefaultSideMenuOrder(pinnedIds)
        val validSet = defaultOrder.toSet()
        val kept = savedOrder.filter { validSet.contains(it) }.distinct().toMutableList()
        val missing = defaultOrder.filter { !kept.contains(it) }
        kept.addAll(missing)
        return kept
    }

    fun load(
        context: Context,
        allSideMenuIds: List<String>,
        defaultHiddenSideMenu: Set<String> = emptySet()
    ) {
        val distinctCatalogSideIds = allSideMenuIds.distinct()
        if (hasLoaded && catalogSideMenuIds == distinctCatalogSideIds) return
        hasLoaded = true
        catalogSideMenuIds = distinctCatalogSideIds

        val prefs = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val loadedPinned = parsePinnedEntries(prefs.getString("side_menu_pinned_json", null))
        pinnedSideMenuItems = loadedPinned

        val nextSideMenuIds = (distinctCatalogSideIds + loadedPinned.map { it.id }).toSet()
        val nextDefaultHiddenSide = defaultHiddenSideMenu.intersect(distinctCatalogSideIds.toSet())
        registeredSideMenuIds = nextSideMenuIds
        defaultHiddenSideMenuIds = nextDefaultHiddenSide

        isSideMenuVisible = prefs.getBoolean("side_menu_visible", true)
        isSideMenuHandleVisible = prefs.getBoolean("side_menu_handle_visible", true)
        isSideMenuOnLeft = prefs.getBoolean("side_menu_on_left", false)
        isSideMenuAutoHide = prefs.getBoolean("side_menu_auto_hide", true)
        sideMenuSize = SideMenuSize.fromKey(prefs.getString("side_menu_size", SideMenuSize.SMALL.key))
        sideMenuStyle = OverlaySurfaceStyle.fromKey(prefs.getString("side_menu_style", OverlaySurfaceStyle.FROSTED_DARK.key))

        val hasSavedHidden = prefs.contains("side_menu_hidden_ids")
        val knownIds = prefs.getString("side_menu_known_ids", null)
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.toSet()
            ?: if (hasSavedHidden) {
                registeredSideMenuIds - defaultHiddenSideMenuIds
            } else {
                emptySet()
            }

        // Yeni eklenen düğmeler varsa sadece onların varsayılan gizliliğini uygula;
        // kullanıcının eski tercihlerini ezme.
        val newlyAddedDefaults = if (!hasSavedHidden) {
            defaultHiddenSideMenuIds
        } else {
            (registeredSideMenuIds - knownIds).intersect(defaultHiddenSideMenuIds)
        }

        val parsedHidden = if (!hasSavedHidden) {
            defaultHiddenSideMenuIds
        } else {
            prefs.getString("side_menu_hidden_ids", null)
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() && registeredSideMenuIds.contains(it) }
                ?.toSet()
                .orEmpty() + newlyAddedDefaults
        }

        val normalizedHidden = if (registeredSideMenuIds.isNotEmpty() && parsedHidden.size >= registeredSideMenuIds.size) {
            defaultHiddenSideMenuIds.let { defaults ->
                if (defaults.size < registeredSideMenuIds.size) defaults else emptySet()
            }
        } else {
            parsedHidden
        }
        hiddenSideMenuIds = normalizedHidden

        if (!hasSavedHidden || knownIds != registeredSideMenuIds) {
            prefs.edit()
                .putString("side_menu_hidden_ids", normalizedHidden.sorted().joinToString(","))
                .putString("side_menu_known_ids", registeredSideMenuIds.sorted().joinToString(","))
                .apply()
        }

        val savedOrder = prefs.getString("side_menu_order", null)
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            .orEmpty()
        sideMenuOrder = reconcileSideMenuOrder(savedOrder, loadedPinned.map { it.id })
    }

    fun setSideMenuVisible(context: Context, visible: Boolean) {
        isSideMenuVisible = visible
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .edit().putBoolean("side_menu_visible", visible).apply()
    }

    fun setSideMenuHandleVisible(context: Context, visible: Boolean) {
        isSideMenuHandleVisible = visible
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .edit().putBoolean("side_menu_handle_visible", visible).apply()
    }

    fun setSideMenuOnLeft(context: Context, onLeft: Boolean) {
        isSideMenuOnLeft = onLeft
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .edit().putBoolean("side_menu_on_left", onLeft).apply()
    }

    fun setSideMenuAutoHide(context: Context, enabled: Boolean) {
        isSideMenuAutoHide = enabled
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .edit().putBoolean("side_menu_auto_hide", enabled).apply()
    }

    fun setSideMenuSize(context: Context, size: SideMenuSize) {
        sideMenuSize = size
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .edit().putString("side_menu_size", size.key).apply()
    }

    fun setSideMenuStyle(context: Context, style: OverlaySurfaceStyle) {
        sideMenuStyle = style
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .edit().putString("side_menu_style", style.key).apply()
    }

    fun toggleSideMenuButtonVisibility(context: Context, buttonId: String): Boolean {
        if (!registeredSideMenuIds.contains(buttonId)) return false
        val next = hiddenSideMenuIds.toMutableSet()
        if (next.contains(buttonId)) {
            next.remove(buttonId)
        } else {
            val visibleCount = registeredSideMenuIds.count { !next.contains(it) }
            if (visibleCount <= 1) return false // En az 1 düğme açık kalmalı
            next.add(buttonId)
        }
        hiddenSideMenuIds = next
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .edit().putString("side_menu_hidden_ids", next.sorted().joinToString(",")).apply()
        return true
    }

    fun showAllSideMenuButtons(context: Context) {
        hiddenSideMenuIds = emptySet()
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .edit().putString("side_menu_hidden_ids", "").apply()
    }

    fun resetSideMenuButtonsToDefault(context: Context) {
        val next = defaultHiddenSideMenuIds.intersect(registeredSideMenuIds)
        hiddenSideMenuIds = next
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .edit().putString("side_menu_hidden_ids", next.sorted().joinToString(",")).apply()
    }

    fun pinSideMenuEntry(context: Context, entry: PinnedSideMenuEntry): Boolean {
        if (pinnedSideMenuItems.any { it.id == entry.id }) return false
        val nextPinned = pinnedSideMenuItems + entry
        pinnedSideMenuItems = nextPinned

        val nextRegistered = registeredSideMenuIds + entry.id
        registeredSideMenuIds = nextRegistered

        val nextHidden = hiddenSideMenuIds - entry.id
        hiddenSideMenuIds = nextHidden

        val nextOrder = sideMenuOrder.toMutableList()
        if (!nextOrder.contains(entry.id)) {
            val lastPinOrTopIndex = nextOrder.indexOfLast {
                it.startsWith("pin_") || it.startsWith("side_top_")
            }
            if (lastPinOrTopIndex >= 0) {
                nextOrder.add(lastPinOrTopIndex + 1, entry.id)
            } else {
                nextOrder.add(0, entry.id)
            }
        }
        val reconciled = reconcileSideMenuOrder(nextOrder, nextPinned.map { it.id })
        sideMenuOrder = reconciled

        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .edit()
            .putString("side_menu_pinned_json", serializePinnedEntries(nextPinned))
            .putString("side_menu_hidden_ids", nextHidden.sorted().joinToString(","))
            .putString("side_menu_known_ids", nextRegistered.sorted().joinToString(","))
            .putString("side_menu_order", reconciled.joinToString(","))
            .apply()
        return true
    }

    fun unpinSideMenuEntry(context: Context, entryId: String) {
        val nextPinned = pinnedSideMenuItems.filterNot { it.id == entryId }
        if (nextPinned.size == pinnedSideMenuItems.size) return
        pinnedSideMenuItems = nextPinned

        val nextRegistered = registeredSideMenuIds - entryId
        registeredSideMenuIds = nextRegistered

        val nextHidden = hiddenSideMenuIds - entryId
        hiddenSideMenuIds = nextHidden

        val nextOrder = sideMenuOrder.filterNot { it == entryId }
        sideMenuOrder = nextOrder

        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .edit()
            .putString("side_menu_pinned_json", serializePinnedEntries(nextPinned))
            .putString("side_menu_hidden_ids", nextHidden.sorted().joinToString(","))
            .putString("side_menu_known_ids", nextRegistered.sorted().joinToString(","))
            .putString("side_menu_order", nextOrder.joinToString(","))
            .apply()
    }

    fun moveSideMenuItemInOrder(context: Context, movedId: String, targetId: String, moveDown: Boolean) {
        if (movedId == targetId) return
        val current = sideMenuOrder.toMutableList()
        if (!current.contains(movedId) || !current.contains(targetId)) return
        current.remove(movedId)
        val targetIndex = current.indexOf(targetId)
        if (targetIndex == -1) return
        val insertIndex = if (moveDown) targetIndex + 1 else targetIndex
        current.add(insertIndex.coerceIn(0, current.size), movedId)
        sideMenuOrder = current
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .edit()
            .putString("side_menu_order", current.joinToString(","))
            .apply()
    }

    fun resetSideMenuOrder(context: Context) {
        val defaultOrder = computeDefaultSideMenuOrder(pinnedSideMenuItems.map { it.id })
        sideMenuOrder = defaultOrder
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .edit()
            .putString("side_menu_order", defaultOrder.joinToString(","))
            .apply()
    }
}
```

---

## 3. Yan Menü Ayarları, Düğme Seti Seçici, Sürükle-Bırak Sıralama ve Sabitleme Ekranı (`SideMenuSettingsSection.kt`)

Aşağıdaki Compose kodu; görünüm ayarlarını, kategorize edilmiş 2 sütunlu düğme aç/kapa gridini, **"Varsayılan / Tümünü Aç / Aktif Sayacı"** rozetlerini, sürükle-bırak sırasını ve sabitlenecek Takvim öğelerini seçme overlay'ini içerir.

> Not: Mevcut projende `QuickAccessSwitch`, `FiveOptionStyleSelectorRow` ve `QuickAccessPickerTopBar` zaten varsa onları doğrudan kullanabilir veya alttaki yardımcı bileşenleri dahil edebilirsin.

```kotlin
package com.example.ui.quickaccess // Kendi paket adına göre güncelle

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import kotlin.math.roundToInt

private val SideMenuTextDark = Color(0xFF0F172A)

@Composable
fun SideMenuSettingsSection(
    allSideMenuItems: List<SideMenuItem>,
    prefsManager: SideMenuPreferencesManager,
    primaryColor: Color,
    onOpenPinPicker: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val hiddenIds = prefsManager.hiddenSideMenuIds
    val pinnedEntries = prefsManager.pinnedSideMenuItems
    val visibleCount = allSideMenuItems.count { !hiddenIds.contains(it.id) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // --- 0. YAN MENÜ GÖSTER/GİZLE ---
        SideMenuSwitchRow(
            title = "Yan Menü",
            checked = prefsManager.isSideMenuVisible,
            onCheckedChange = { prefsManager.setSideMenuVisible(context, it) },
            primaryColor = primaryColor,
            testTag = "side_menu_visible_switch"
        )

        // --- 0A. YAN MENÜ TUTAMACI GÖSTER/GİZLE ---
        SideMenuSwitchRow(
            title = "Yan Menü Tutamacı",
            checked = prefsManager.isSideMenuHandleVisible,
            onCheckedChange = { prefsManager.setSideMenuHandleVisible(context, it) },
            primaryColor = primaryColor,
            testTag = "side_menu_handle_visible_switch"
        )

        // --- 0B. YAN MENÜ KONUMU (SOL / SAĞ) ---
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Yan Menü Konumu",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = SideMenuTextDark
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(true to "Sol Kenar", false to "Sağ Kenar").forEach { (onLeft, label) ->
                    val isSelected = prefsManager.isSideMenuOnLeft == onLeft
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) primaryColor else Color.White)
                            .border(
                                border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable { prefsManager.setSideMenuOnLeft(context, onLeft) }
                            .testTag(if (onLeft) "side_menu_side_left" else "side_menu_side_right"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else SideMenuTextDark
                            )
                        )
                    }
                }
            }
        }

        // --- 0C. KENARDA 5 SN SONRA GİZLE ---
        SideMenuSwitchRow(
            title = "Kenarda 5 Sn Sonra Gizle",
            checked = prefsManager.isSideMenuAutoHide,
            onCheckedChange = { prefsManager.setSideMenuAutoHide(context, it) },
            primaryColor = primaryColor,
            testTag = "side_menu_autohide_switch"
        )

        // --- 1. YAN MENÜ BOYUTU ---
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Yan Menü Boyutu",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = SideMenuTextDark
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SideMenuSize.entries.forEach { sizeOption ->
                    val isSelected = prefsManager.sideMenuSize == sizeOption
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) primaryColor else Color.White)
                            .border(
                                border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable { prefsManager.setSideMenuSize(context, sizeOption) }
                            .testTag("side_menu_size_${sizeOption.key}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = sizeOption.label,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else SideMenuTextDark
                            )
                        )
                    }
                }
            }
        }

        // --- 2. YAN MENÜ GÖRÜNÜMÜ (5 STİL) ---
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Yan Menü Görünümü",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = SideMenuTextDark
                )
            )
            SideMenuStyleSelectorRow(
                selectedStyle = prefsManager.sideMenuStyle,
                onStyleChange = { prefsManager.setSideMenuStyle(context, it) },
                primaryColor = primaryColor,
                tagPrefix = "side_menu_style"
            )
        }

        // --- 2B. SABİTLENEN TAKVİM / ETİKET / ETKİNLİKLER ---
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sabitlenen Öğeler",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = SideMenuTextDark
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(primaryColor.copy(alpha = 0.10f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("side_menu_pinned_count_badge")
                ) {
                    Text(
                        text = "${pinnedEntries.size}",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = primaryColor
                        )
                    )
                }
            }

            if (pinnedEntries.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF8FAFC))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Sık kullandığınız bir takvimi, etiketi, geri sayımı veya önemli bir etkinliği yan menüye sabitleyerek tek dokunuşla açabilirsiniz.",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = Color(0xFF64748B)
                        )
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    pinnedEntries.forEach { entry ->
                        val entryIcon = when (entry.kind) {
                            "calendar" -> Icons.Default.CalendarMonth
                            "tag" -> Icons.Default.Label
                            "countdown" -> Icons.Default.HourglassBottom
                            else -> Icons.Default.Event
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White)
                                .border(1.dp, primaryColor.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                .padding(start = 12.dp, end = 4.dp)
                                .testTag("side_menu_pinned_row_${entry.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = entryIcon,
                                contentDescription = entry.title,
                                tint = primaryColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.title,
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = SideMenuTextDark
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (entry.subtitle.isNotBlank()) {
                                    Text(
                                        text = entry.subtitle,
                                        style = TextStyle(
                                            fontFamily = FontFamily.Default,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 11.sp,
                                            color = Color(0xFF64748B)
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(
                                onClick = { prefsManager.unpinSideMenuEntry(context, entry.id) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("side_menu_unpin_${entry.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Sabitlemeyi Kaldır",
                                    tint = Color(0xFF94A3B8),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(primaryColor.copy(alpha = 0.08f))
                    .border(1.dp, primaryColor.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = primaryColor),
                        onClick = onOpenPinPicker
                    )
                    .testTag("side_menu_add_pin_button"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.PushPin,
                    contentDescription = "Takvim veya Etkinlik Sabitle",
                    tint = primaryColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Takvim veya Etkinlik Sabitle",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = primaryColor
                    )
                )
            }
        }

        // --- 3. YAN MENÜ DÜĞME SETİ (KATEGORİZE AÇ/KAPA GRID) ---
        if (allSideMenuItems.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Yan Menü Düğme Seti",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = SideMenuTextDark
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (hiddenIds != prefsManager.defaultHiddenSideMenuIds) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.White)
                                    .border(1.dp, primaryColor.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                                    .clickable { prefsManager.resetSideMenuButtonsToDefault(context) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("side_menu_reset_default_button")
                            ) {
                                Text(
                                    text = "Varsayılan",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = primaryColor
                                    )
                                )
                            }
                        }
                        if (hiddenIds.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.White)
                                    .border(1.dp, primaryColor.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                                    .clickable { prefsManager.showAllSideMenuButtons(context) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("side_menu_show_all_button")
                            ) {
                                Text(
                                    text = "Tümünü Aç",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = primaryColor
                                    )
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(primaryColor.copy(alpha = 0.10f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("side_menu_visible_count_badge")
                        ) {
                            Text(
                                text = "$visibleCount/${allSideMenuItems.size}",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = primaryColor
                                )
                            )
                        }
                    }
                }

                val topItems = remember(allSideMenuItems) {
                    allSideMenuItems.filter { it.id.startsWith("side_top_") }
                }
                val sectionItems = remember(allSideMenuItems) {
                    allSideMenuItems.filter { it.id.startsWith("sec_") }
                }
                val toolItems = remember(allSideMenuItems) {
                    allSideMenuItems.filter { it.id.startsWith("tool_") }
                }
                val settingItems = remember(allSideMenuItems) {
                    allSideMenuItems.filter { it.id.startsWith("set_") }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val groups = listOf(
                        "Üst Kısayollar" to topItems,
                        "Bölümler" to sectionItems,
                        "Hızlı Araçlar" to toolItems,
                        "Ayar Sayfaları (Doğrudan Geçiş)" to settingItems
                    ).filter { it.second.isNotEmpty() }

                    groups.forEachIndexed { index, (groupTitle, groupItems) ->
                        Text(
                            text = groupTitle,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = Color(0xFF64748B)
                            ),
                            modifier = if (index > 0) Modifier.padding(top = 4.dp) else Modifier
                        )
                        SideMenuToggleGrid(
                            items = groupItems,
                            hiddenIds = hiddenIds,
                            prefsManager = prefsManager,
                            primaryColor = primaryColor
                        )
                    }
                }
            }

            // --- 4. AKTİF MENÜ SIRALAMASI (SÜRÜKLE-BIRAK) ---
            val orderedVisibleItems = remember(allSideMenuItems, hiddenIds, prefsManager.sideMenuOrder) {
                val visible = allSideMenuItems.filter { !hiddenIds.contains(it.id) }
                val rankMap = prefsManager.sideMenuOrder.withIndex().associate { (idx, id) -> id to idx }
                visible.sortedBy { rankMap[it.id] ?: Int.MAX_VALUE }
            }

            if (orderedVisibleItems.size > 1) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Aktif Menü Sıralaması",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = SideMenuTextDark
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        )
                        if (prefsManager.isSideMenuOrderCustom) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.White)
                                    .border(1.dp, primaryColor.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                                    .clickable { prefsManager.resetSideMenuOrder(context) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("side_menu_reset_order_button")
                            ) {
                                Text(
                                    text = "Sırayı Sıfırla",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = primaryColor
                                    )
                                )
                            }
                        }
                    }

                    Text(
                        text = "Soldaki tutamaçtan basılı tutup sürükleyerek yan menüdeki görünüm sırasını değiştirin.",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    )

                    var draggingIndex by remember { mutableIntStateOf(-1) }
                    var dragOffsetY by remember { mutableFloatStateOf(0f) }
                    val rowStepPx = with(density) { 62.dp.toPx() }
                    val latestOrderedItems by rememberUpdatedState(orderedVisibleItems)

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        orderedVisibleItems.forEachIndexed { index, item ->
                            val isDraggingThis = draggingIndex == index
                            val latestIndex by rememberUpdatedState(index)
                            val groupBadge = when {
                                item.id.startsWith("side_top_") -> "Üst"
                                item.id.startsWith("pin_") -> "Sabit"
                                item.id.startsWith("sec_") -> "Bölüm"
                                item.id.startsWith("tool_") -> "Araç"
                                item.id.startsWith("set_") -> "Ayar"
                                else -> ""
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .zIndex(if (isDraggingThis) 10f else 0f)
                                    .offset { IntOffset(0, if (isDraggingThis) dragOffsetY.roundToInt() else 0) }
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isDraggingThis) primaryColor.copy(alpha = 0.06f) else Color.White)
                                    .border(
                                        width = 1.dp,
                                        color = if (isDraggingThis) primaryColor else Color(0xFFE2E8F0),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(start = 4.dp, end = 12.dp)
                                    .testTag("side_menu_order_row_${item.id}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .pointerInput(Unit) {
                                            detectVerticalDragGestures(
                                                onDragStart = {
                                                    draggingIndex = latestIndex
                                                    dragOffsetY = 0f
                                                },
                                                onVerticalDrag = { change, dragAmount ->
                                                    change.consume()
                                                    dragOffsetY += dragAmount
                                                    val currentIdx = draggingIndex
                                                    val currentList = latestOrderedItems
                                                    if (currentIdx in currentList.indices) {
                                                        if (dragOffsetY > rowStepPx * 0.55f && currentIdx < currentList.size - 1) {
                                                            prefsManager.moveSideMenuItemInOrder(
                                                                context = context,
                                                                movedId = currentList[currentIdx].id,
                                                                targetId = currentList[currentIdx + 1].id,
                                                                moveDown = true
                                                            )
                                                            draggingIndex = currentIdx + 1
                                                            dragOffsetY -= rowStepPx
                                                        } else if (dragOffsetY < -rowStepPx * 0.55f && currentIdx > 0) {
                                                            prefsManager.moveSideMenuItemInOrder(
                                                                context = context,
                                                                movedId = currentList[currentIdx].id,
                                                                targetId = currentList[currentIdx - 1].id,
                                                                moveDown = false
                                                            )
                                                            draggingIndex = currentIdx - 1
                                                            dragOffsetY += rowStepPx
                                                        }
                                                    }
                                                },
                                                onDragEnd = {
                                                    draggingIndex = -1
                                                    dragOffsetY = 0f
                                                },
                                                onDragCancel = {
                                                    draggingIndex = -1
                                                    dragOffsetY = 0f
                                                }
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DragHandle,
                                        contentDescription = "Sırala",
                                        tint = if (isDraggingThis) primaryColor else Color(0xFF94A3B8),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = primaryColor,
                                    modifier = Modifier.size(20.dp)
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Text(
                                    text = item.title,
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = SideMenuTextDark
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )

                                if (groupBadge.isNotEmpty()) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(primaryColor.copy(alpha = 0.08f))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = groupBadge,
                                            style = TextStyle(
                                                fontFamily = FontFamily.Default,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.sp,
                                                color = primaryColor
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SideMenuToggleGrid(
    items: List<SideMenuItem>,
    hiddenIds: Set<String>,
    prefsManager: SideMenuPreferencesManager,
    primaryColor: Color
) {
    val context = LocalContext.current
    val cardShape = RoundedCornerShape(6.dp)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { item ->
                    val isVisible = !hiddenIds.contains(item.id)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(cardShape)
                            .background(if (isVisible) primaryColor.copy(alpha = 0.10f) else Color.White)
                            .border(
                                width = 1.dp,
                                color = if (isVisible) primaryColor else Color(0xFFE2E8F0),
                                shape = cardShape
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = primaryColor),
                                onClick = {
                                    val updated = prefsManager.toggleSideMenuButtonVisibility(context, item.id)
                                    if (!updated) {
                                        Toast.makeText(
                                            context,
                                            "Yan menüde en az 1 düğme açık kalmalıdır",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            )
                            .padding(horizontal = 10.dp)
                            .testTag("side_menu_toggle_${item.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            tint = if (isVisible) primaryColor else Color(0xFF94A3B8),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = item.title,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                lineHeight = 15.sp,
                                color = if (isVisible) primaryColor else Color(0xFF64748B)
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (rowItems.size < 2) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * Takvim uygulamasının kendi Takvimlerini, Etiketlerini ve Önemli Etkinliklerini
 * yan menüye sabitlemek için genel amaçlı seçici ekranı.
 * `candidates` listesini Takvim veri kaynağından doldurup vermen yeterlidir.
 */
@Composable
fun SideMenuPinPickerOverlay(
    candidates: List<PinnedSideMenuEntry>,
    pinnedEntries: List<PinnedSideMenuEntry>,
    onPinEntry: (PinnedSideMenuEntry) -> Unit,
    onUnpinEntry: (String) -> Unit,
    onBack: () -> Unit,
    themeColor: Color,
    bottomPadding: Dp = 32.dp,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val listState = rememberLazyListState()
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val topBarEstimatedHeight = statusBarHeight + 56.dp

    val isScrolledAwayFromTop by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("all") } // "all" | "calendar" | "tag" | "event" | "countdown"

    val pinnedIds = remember(pinnedEntries) { pinnedEntries.map { it.id }.toSet() }

    val filteredCandidates = remember(candidates, selectedFilter, searchQuery) {
        val q = searchQuery.trim().lowercase()
        candidates.filter { entry ->
            val matchesFilter = selectedFilter == "all" || entry.kind == selectedFilter
            val matchesQuery = q.isEmpty() ||
                entry.title.lowercase().contains(q) ||
                entry.subtitle.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .testTag("side_menu_pin_picker_overlay")
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = topBarEstimatedHeight + 12.dp,
                bottom = bottomPadding
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "pin_picker_search") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(themeColor.copy(alpha = 0.06f))
                        .border(1.dp, themeColor.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Ara",
                        tint = themeColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Takvim, etiket veya etkinlik ara...",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontSize = 14.sp,
                                    color = Color(0xFF94A3B8)
                                )
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = SideMenuTextDark
                            ),
                            cursorBrush = SolidColor(themeColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("side_menu_pin_search_input")
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Temizle",
                                tint = themeColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            item(key = "pin_picker_filters") {
                val filterOptions = listOf(
                    "all" to "Tümü",
                    "calendar" to "Takvim",
                    "tag" to "Etiket",
                    "event" to "Etkinlik"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filterOptions.forEach { (key, label) ->
                        val selected = selectedFilter == key
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) themeColor else Color.White)
                                .border(
                                    width = 1.dp,
                                    color = if (selected) themeColor else Color(0xFFE2E8F0),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedFilter = key }
                                .testTag("side_menu_pin_filter_$key"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (selected) Color.White else SideMenuTextDark
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (filteredCandidates.isEmpty()) {
                item(key = "pin_picker_empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Eşleşen öğe bulunamadı.",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 14.sp,
                                color = Color(0xFF94A3B8)
                            )
                        )
                    }
                }
            } else {
                items(
                    items = filteredCandidates,
                    key = { it.id }
                ) { entry ->
                    val isPinned = pinnedIds.contains(entry.id)
                    val icon = when (entry.kind) {
                        "calendar" -> Icons.Default.CalendarMonth
                        "tag" -> Icons.Default.Label
                        "countdown" -> Icons.Default.HourglassBottom
                        else -> Icons.Default.Event
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isPinned) themeColor.copy(alpha = 0.08f) else Color.White)
                            .border(
                                width = 1.dp,
                                color = if (isPinned) themeColor else Color(0xFFE2E8F0),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = themeColor),
                                onClick = {
                                    if (isPinned) onUnpinEntry(entry.id) else onPinEntry(entry)
                                }
                            )
                            .padding(horizontal = 12.dp)
                            .testTag("side_menu_pin_candidate_${entry.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = entry.title,
                            tint = if (isPinned) themeColor else Color(0xFF475569),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.title,
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = if (isPinned) themeColor else SideMenuTextDark
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (entry.subtitle.isNotBlank()) {
                                Text(
                                    text = entry.subtitle,
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B)
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        if (isPinned) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Sabitlendi",
                                tint = themeColor,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(themeColor.copy(alpha = 0.08f))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "Sabitle",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = themeColor
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        SideMenuPickerTopBar(
            title = "Takvim veya Etkinlik Sabitle",
            onBack = onBack,
            isScrolling = isScrolledAwayFromTop,
            themeColor = themeColor
        )
    }
}

// --- Yardımcı Bileşenler (Projende zaten varsa kendi ortak bileşenlerini kullanabilirsin) ---

@Composable
private fun SideMenuSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    primaryColor: Color,
    testTag: String
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) primaryColor else Color(0xFFE2E4EB),
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "switchTrackColor"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.1.dp else 0.dp,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "switchThumbOffset"
    )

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
                color = SideMenuTextDark
            ),
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        )
        Box(
            modifier = Modifier
                .size(width = 54.dp, height = 48.dp)
                .testTag(testTag),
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
                        .background(Color.White)
                )
            }
        }
    }
}

@Composable
private fun SideMenuStyleSelectorRow(
    selectedStyle: OverlaySurfaceStyle,
    onStyleChange: (OverlaySurfaceStyle) -> Unit,
    primaryColor: Color,
    tagPrefix: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OverlaySurfaceStyle.entries.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rowItems.forEach { style ->
                    val isSelected = selectedStyle == style
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) primaryColor else Color.White)
                            .border(
                                border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable { onStyleChange(style) }
                            .testTag("${tagPrefix}_${style.key}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = style.label,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else SideMenuTextDark
                            ),
                            maxLines = 1
                        )
                    }
                }
                if (rowItems.size < 3) {
                    repeat(3 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun SideMenuPickerTopBar(
    title: String,
    onBack: () -> Unit,
    isScrolling: Boolean,
    themeColor: Color
) {
    val context = LocalContext.current
    val view = LocalView.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    DisposableEffect(isScrolling) {
        val window = (context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val targetLight = !isScrolling
        if (controller != null && controller.isAppearanceLightStatusBars != targetLight) {
            controller.isAppearanceLightStatusBars = targetLight
        }
        onDispose {
            if (controller != null && !controller.isAppearanceLightStatusBars) {
                controller.isAppearanceLightStatusBars = true
            }
        }
    }

    val contentColor = if (isScrolling) Color.White else themeColor

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isScrolling) {
                    Modifier.background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.55f),
                                Color.Black.copy(alpha = 0.38f),
                                Color.Black.copy(alpha = 0.20f),
                                Color.Black.copy(alpha = 0.06f),
                                Color.Transparent
                            )
                        )
                    )
                } else {
                    Modifier.background(Color.White)
                }
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                    onBack()
                },
                modifier = Modifier.testTag("side_menu_pin_picker_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Geri",
                    tint = contentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                ),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
```

---

## 4. `FloatingSideMenu` Sıralama Desteği ve `MainActivity` Bağlantısı

### A) `FloatingSideMenu` içinde `topActions` + `customOrderIds` birleştirme mantığı
Eğer Takvim projesindeki `FloatingSideMenu` şu an sadece tek bir `items` listesi alıyorsa, aşağıdaki parametreleri ve sıralama mantığını ekleyerek üst aksiyonlar, sabitlenenler, bölümler, araçlar ve ayar kısayollarının tek listede özel sırayla (`customOrderIds`) akmasını sağlayabilirsin:

```kotlin
// FloatingSideMenu parametrelerine ekle:
topActions: List<SideMenuItem> = emptyList(),
onTopActionClick: (SideMenuItem) -> Unit = {},
customOrderIds: List<String> = emptyList()

// Görünür öğeleri ve özel sıralamayı hesaplama:
val visibleTopActions = remember(topActions, hiddenItemIds) {
    topActions.filter { !hiddenItemIds.contains(it.id) }
}
val visibleItems = remember(items, hiddenItemIds) {
    items.filter { !hiddenItemIds.contains(it.id) }
}
val orderedMenuEntries = remember(visibleTopActions, visibleItems, customOrderIds) {
    val combined = visibleTopActions.map { it to true } + visibleItems.map { it to false }
    if (customOrderIds.isEmpty()) {
        combined
    } else {
        val rankMap = customOrderIds.withIndex().associate { (index, id) -> id to index }
        combined.sortedBy { (item, _) -> rankMap[item.id] ?: Int.MAX_VALUE }
    }
}
if (orderedMenuEntries.isEmpty()) return

// Render ederken:
orderedMenuEntries.forEach { (item, isTopAction) ->
    SideMenuTile(
        item = item,
        themeColor = themeColor,
        style = style,
        tileHeight = tileHeight,
        fontSizeSp = tileFontSize,
        iconSizeDp = tileIconSize,
        fontFamily = fontFamily,
        onClick = {
            if (collapseOnItemClick) onExpandChange(false)
            if (isTopAction) onTopActionClick(item) else onItemClick(item)
        }
    )
}
```

### B) `MainActivity.kt` (veya Ana Ekran) Bağlantı İskeleti

```kotlin
// 1) State ve Prefs Kurulumu
val sideMenuPrefs = remember { SideMenuPreferencesManager() }
var isSideMenuExpanded by remember { mutableStateOf(false) }
var isSideMenuPinPickerOpen by remember { mutableStateOf(false) }

// 2) Sabitlenen Öğeler + Katalog Birleşimi
val pinnedEntries = sideMenuPrefs.pinnedSideMenuItems
val pinnedSideMenuSectionItems = remember(pinnedEntries, activeSectionId) {
    pinnedEntries.map { it.toSideMenuItem(activeSectionId = activeSectionId) }
}

val sideMenuTopItems = remember(activeSectionId) {
    AppSideMenuCatalog.buildSideMenuTopActionItems(activeSectionId = activeSectionId)
}
val sideMenuSectionItems = remember(
    activeSectionId,
    showHolidays,
    highlightWeekends,
    hideCompletedTasks,
    isCompactView,
    isKeepScreenOn,
    pinnedSideMenuSectionItems
) {
    pinnedSideMenuSectionItems + AppSideMenuCatalog.buildSideMenuItems(
        activeSectionId = activeSectionId,
        showHolidays = showHolidays,
        highlightWeekends = highlightWeekends,
        hideCompletedTasks = hideCompletedTasks,
        isCompactView = isCompactView,
        isKeepScreenOn = isKeepScreenOn
    )
}
val allSideMenuSettingItems = remember(sideMenuTopItems, sideMenuSectionItems) {
    sideMenuTopItems + sideMenuSectionItems
}

// 3) İlk Yükleme
LaunchedEffect(Unit) {
    sideMenuPrefs.load(
        context = context,
        allSideMenuIds = AppSideMenuCatalog.buildAllSideMenuSettingItems().map { it.id },
        defaultHiddenSideMenu = AppSideMenuCatalog.defaultHiddenSideMenuIds
    )
}

// 4) Tıklama Yönlendiricisi (Takvim Uygulamasının Kendi Ekranlarına Bağla)
fun handleSideMenuClick(item: SideMenuItem) {
    when {
        // Üst Kısayollar
        item.id == "side_top_today" -> jumpToToday()
        item.id == "side_top_new_event" -> openCreateEventSheet()
        item.id == "side_top_calendar" -> openCalendarView()
        item.id == "side_top_agenda" -> openAgendaView()

        // Bölümler
        item.id == "sec_month" -> switchCalendarMode("month")
        item.id == "sec_week" -> switchCalendarMode("week")
        item.id == "sec_day" -> switchCalendarMode("day")
        item.id == "sec_tasks" -> openTasksScreen()
        item.id == "sec_special_days" -> openSpecialDaysScreen()
        item.id == "sec_countdown" -> openCountdownScreen()
        item.id == "sec_settings" -> openSettingsScreen()

        // Hızlı Araçlar
        item.id == "tool_search" -> openEventSearch()
        item.id == "tool_jump_date" -> openDatePickerDialog()
        item.id == "tool_toggle_holidays" -> toggleShowHolidays()
        item.id == "tool_toggle_weekends" -> toggleHighlightWeekends()
        item.id == "tool_hide_completed" -> toggleHideCompletedTasks()
        item.id == "tool_compact_view" -> toggleCompactView()
        item.id == "tool_keep_screen_on" -> { isKeepScreenOn = !isKeepScreenOn }

        // Doğrudan Ayar Alt Sayfaları
        item.id.startsWith("set_") -> {
            val settingId = item.id.removePrefix("set_")
            openSpecificSettingsSubpage(settingId)
        }

        // Kullanıcının Sabitlediği Takvim / Etiket / Etkinlik
        item.id.startsWith("pin_") -> {
            val entry = sideMenuPrefs.pinnedSideMenuItems.find { it.id == item.id } ?: return
            when (entry.kind) {
                "calendar" -> focusCalendarById(entry.targetId)
                "tag" -> filterByTagId(entry.targetId)
                "countdown" -> openCountdownById(entry.targetId)
                "event" -> openEventDetail(eventId = entry.targetId, dateIso = entry.secondaryId)
            }
        }
    }
}

// 5) FloatingSideMenu + Sabitleme Seçici Overlay Bağlantısı
if (sideMenuPrefs.isSideMenuVisible && !isSideMenuPinPickerOpen) {
    FloatingSideMenu(
        items = sideMenuSectionItems,
        hiddenItemIds = sideMenuPrefs.hiddenSideMenuIds,
        isExpanded = isSideMenuExpanded,
        onExpandChange = { isSideMenuExpanded = it },
        onItemClick = { item -> handleSideMenuClick(item) },
        themeColor = currentThemeColor,
        modifier = Modifier.zIndex(205f),
        headerTitle = "Bölümler",
        size = sideMenuPrefs.sideMenuSize,
        style = sideMenuPrefs.sideMenuStyle,
        isOnLeftSide = sideMenuPrefs.isSideMenuOnLeft,
        onSideChange = { onLeft -> sideMenuPrefs.setSideMenuOnLeft(context, onLeft) },
        showHandle = sideMenuPrefs.isSideMenuHandleVisible,
        autoHideOnEdge = sideMenuPrefs.isSideMenuAutoHide,
        topActions = sideMenuTopItems,
        onTopActionClick = { item -> handleSideMenuClick(item) },
        customOrderIds = sideMenuPrefs.sideMenuOrder
    )
}

if (isSideMenuPinPickerOpen) {
    SideMenuPinPickerOverlay(
        candidates = buildCalendarPinCandidates(), // Takvim, Etiket, Etkinlik listeni buraya ver
        pinnedEntries = sideMenuPrefs.pinnedSideMenuItems,
        onPinEntry = { entry -> sideMenuPrefs.pinSideMenuEntry(context, entry) },
        onUnpinEntry = { entryId -> sideMenuPrefs.unpinSideMenuEntry(context, entryId) },
        onBack = { isSideMenuPinPickerOpen = false },
        themeColor = currentThemeColor,
        modifier = Modifier.zIndex(300f)
    )
}
```
