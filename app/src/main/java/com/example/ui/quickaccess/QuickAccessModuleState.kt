package com.example.ui.quickaccess

import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.components.ArabicSeparatorManager
import com.example.ui.theme.CoverPalette1Colors
import org.json.JSONArray
import org.json.JSONObject

const val QUICK_ACTION_READER_MODE_SET_ID = "qa_reader_mode_set"
const val QUICK_ACTION_READER_TOOLS_SET_ID = "qa_reader_tools_set"
const val QUICK_ACTION_NOTES_TOOLS_SET_ID = "qa_notes_tools_set"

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

enum class QuickAccessOrientation(val key: String, val label: String) {
    HORIZONTAL("yatay", "Yatay"),
    VERTICAL("dik", "Dik");

    companion object {
        fun fromKey(key: String?): QuickAccessOrientation =
            entries.firstOrNull { it.key == key } ?: VERTICAL
    }
}

enum class QuickAccessCornerStyle(val key: String, val label: String) {
    OVAL("oval", "Oval"),
    ROUNDED("kavis", "Kavis"),
    SHARP("dik", "Dik");

    companion object {
        fun fromKey(key: String?): QuickAccessCornerStyle =
            entries.firstOrNull { it.key == key } ?: OVAL
    }
}

enum class ReaderToolsPanelStyle(val key: String, val label: String) {
    ENLARGED_BUTTON("buton", "Büyük Buton"),
    DETAILED_CARD("kart", "Detaylı Kart");

    companion object {
        fun fromKey(key: String?): ReaderToolsPanelStyle =
            entries.firstOrNull { it.key == key } ?: ENLARGED_BUTTON
    }
}

enum class ReaderEnlargedCornerStyle(val key: String, val label: String, val radiusDp: Int) {
    DP_5("5dp", "5 dp", 5),
    DP_10("10dp", "10 dp", 10),
    DP_20("20dp", "20 dp", 20);

    companion object {
        fun fromKey(key: String?): ReaderEnlargedCornerStyle =
            entries.firstOrNull { it.key == key } ?: DP_20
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
 * Yan menüye kullanıcı tarafından sabitlenen dinamik Takvim & Not öğesi.
 * kind değerleri: "category" (Kategori), "note" (Özel Not), "day" (Takvim Günü)
 */
data class PinnedSideMenuEntry(
    val id: String,
    val kind: String,
    val title: String,
    val subtitle: String = "",
    val targetId: String = "",
    val secondaryId: String = ""
) {
    fun toSideMenuItem(activeSectionId: String? = null): SideMenuItem {
        val itemIcon = when (kind) {
            "category" -> Icons.Default.Folder
            "note" -> Icons.Default.Description
            else -> Icons.Default.CalendarToday
        }
        return SideMenuItem(
            id = id,
            title = title,
            icon = itemIcon,
            isSelected = activeSectionId == id
        )
    }
}

data class QuickAccessItem(
    val id: String,
    val title: String,
    val category: String,
    val icon: ImageVector,
    val isEnabled: Boolean = true,
    val isActive: Boolean = false
)

/**
 * Yan Menü ve Hızlı Erişim Çubuğu için tüm ayarları, sıralamaları, gizlenen düğmeleri,
 * sabitlenen öğeleri ve sürüklenen son X/Y konumlarını SharedPreferences üzerinde kalıcı olarak yönetir.
 */
class QuickAccessPreferencesManager(
    private val prefsName: String = com.example.data.preferences.AppPrefStore.QUICK_ACCESS.fileName,
    val minQuickSlots: Int = 1,
    val maxQuickSlots: Int = 5
) {
    // --- Yan Menü Durumları ---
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
    var defaultHiddenSideMenuIds by mutableStateOf(emptySet<String>())
        private set

    // --- Yüzen Hızlı Erişim Çubuğu Durumları ---
    var isQuickBarVisible by mutableStateOf(true)
        private set
    var quickBarOrientation by mutableStateOf(QuickAccessOrientation.VERTICAL)
        private set
    var quickBarEdgeMode by mutableStateOf(true)
        private set
    var quickBarAutoHideOnEdge by mutableStateOf(true)
        private set
    var quickBarCapsuleOnDetach by mutableStateOf(true)
        private set
    var quickBarBottomDocked by mutableStateOf(false)
        private set
    var quickBarStyle by mutableStateOf(OverlaySurfaceStyle.FROSTED_DARK)
        private set
    var quickBarCornerStyle by mutableStateOf(QuickAccessCornerStyle.OVAL)
        private set
    var readerToolsPanelStyle by mutableStateOf(ReaderToolsPanelStyle.ENLARGED_BUTTON)
        private set
    var readerEnlargedCornerStyle by mutableStateOf(ReaderEnlargedCornerStyle.DP_20)
        private set
    var quickBarPosXFraction by mutableFloatStateOf(0.04f)
        private set
    var quickBarPosYFraction by mutableFloatStateOf(0.05f)
        private set
    var quickActionSlotIds by mutableStateOf(emptyList<String>())
        private set

    private var hasLoaded: Boolean = false
    private var catalogSideMenuIds: List<String> = emptyList()
    private var registeredSideMenuIds: Set<String> = emptySet()
    private var registeredQuickActionIds: Set<String> = emptySet()
    private var defaultQuickSlotIds: List<String> = emptyList()

    val isSideMenuOrderCustom: Boolean
        get() = sideMenuOrder != computeDefaultSideMenuOrder(pinnedSideMenuItems.map { it.id })

    private fun computeDefaultSideMenuOrder(pinnedIds: List<String>): List<String> {
        val baseIds = (catalogSideMenuIds + pinnedIds).distinct()
        val topIds = baseIds.filter { it.startsWith("side_top_") }
        val pinIds = pinnedIds.distinct()
        val secIds = baseIds.filter { it.startsWith("sec_") || it.startsWith("side_mode_") }
        val toolIds = baseIds.filter { it.startsWith("tool_") }
        val setIds = baseIds.filter { it.startsWith("set_") }
        val otherIds = baseIds.filterNot {
            it.startsWith("side_top_") ||
                it.startsWith("pin_") ||
                it.startsWith("sec_") ||
                it.startsWith("side_mode_") ||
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
        allQuickActionIds: List<String>,
        defaultQuickSlots: List<String> = allQuickActionIds.take(maxQuickSlots),
        defaultHiddenSideMenu: Set<String> = emptySet()
    ) {
        val distinctCatalogSideIds = allSideMenuIds.distinct()
        val nextQuickActionIds = allQuickActionIds.toSet()
        val nextDefaultSlots = defaultQuickSlots
            .filter { nextQuickActionIds.contains(it) }
            .distinct()
            .take(maxQuickSlots)
        val nextDefaultHiddenSide = defaultHiddenSideMenu.intersect(distinctCatalogSideIds.toSet())
        if (hasLoaded &&
            catalogSideMenuIds == distinctCatalogSideIds &&
            defaultHiddenSideMenuIds == nextDefaultHiddenSide &&
            registeredQuickActionIds == nextQuickActionIds &&
            defaultQuickSlotIds == nextDefaultSlots
        ) {
            return
        }
        hasLoaded = true
        catalogSideMenuIds = distinctCatalogSideIds
        registeredQuickActionIds = nextQuickActionIds
        defaultQuickSlotIds = nextDefaultSlots
        defaultHiddenSideMenuIds = nextDefaultHiddenSide

        val prefs = com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)

        val loadedPinned = parsePinnedEntries(prefs.getString("side_menu_pinned_json", null))
        pinnedSideMenuItems = loadedPinned

        val nextSideMenuIds = (distinctCatalogSideIds + loadedPinned.map { it.id }).toSet()
        registeredSideMenuIds = nextSideMenuIds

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
                registeredSideMenuIds - nextDefaultHiddenSide
            } else {
                emptySet()
            }

        val newlyAddedDefaults = if (!hasSavedHidden) {
            nextDefaultHiddenSide
        } else {
            (registeredSideMenuIds - knownIds).intersect(nextDefaultHiddenSide)
        }

        val parsedHidden = if (!hasSavedHidden) {
            nextDefaultHiddenSide
        } else {
            prefs.getString("side_menu_hidden_ids", null)
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() && registeredSideMenuIds.contains(it) }
                ?.toSet()
                .orEmpty() + newlyAddedDefaults
        }

        val normalizedHidden = if (registeredSideMenuIds.isNotEmpty() && parsedHidden.size >= registeredSideMenuIds.size) {
            if (nextDefaultHiddenSide.size < registeredSideMenuIds.size) nextDefaultHiddenSide else emptySet()
        } else {
            parsedHidden
        }
        hiddenSideMenuIds = normalizedHidden

        if (nextDefaultHiddenSide.isNotEmpty() && (!hasSavedHidden || knownIds != registeredSideMenuIds)) {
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

        isQuickBarVisible = prefs.getBoolean("qa_visible", true)
        quickBarOrientation = QuickAccessOrientation.fromKey(prefs.getString("qa_orientation", QuickAccessOrientation.VERTICAL.key))
        quickBarEdgeMode = prefs.getBoolean("qa_edge_mode", true)
        quickBarAutoHideOnEdge = prefs.getBoolean("qa_auto_hide", true)
        quickBarCapsuleOnDetach = prefs.getBoolean("qa_capsule_on_detach", true)
        quickBarBottomDocked = prefs.getBoolean("qa_bottom_docked", false)
        quickBarStyle = OverlaySurfaceStyle.fromKey(prefs.getString("qa_style", OverlaySurfaceStyle.FROSTED_DARK.key))
        quickBarCornerStyle = QuickAccessCornerStyle.fromKey(prefs.getString("qa_corner_style", QuickAccessCornerStyle.OVAL.key))
        readerToolsPanelStyle = ReaderToolsPanelStyle.fromKey(
            prefs.getString("qa_reader_tools_panel_style", ReaderToolsPanelStyle.ENLARGED_BUTTON.key)
        )
        readerEnlargedCornerStyle = ReaderEnlargedCornerStyle.fromKey(
            prefs.getString("qa_reader_enlarged_corner_style", ReaderEnlargedCornerStyle.DP_20.key)
        )
        quickBarPosXFraction = prefs.getFloat("qa_pos_x", 0.04f).coerceIn(0f, 1f)
        quickBarPosYFraction = prefs.getFloat("qa_pos_y", 0.05f).coerceIn(0f, 1f)

        val parsedSlots = prefs.getString("qa_slot_ids", null)
            ?.split(",")
            ?.map { rawId ->
                when (val trimmed = rawId.trim()) {
                    "qa_card_16" -> if (registeredQuickActionIds.contains("qa_card_16")) trimmed else "qa_card_14"
                    "qa_card_17" -> if (registeredQuickActionIds.contains("qa_card_17")) trimmed else "qa_card_15"
                    "qa_memorization" -> if (registeredQuickActionIds.contains("qa_memorization")) trimmed else "qa_records"
                    else -> trimmed
                }
            }
            ?.filter { it.isNotEmpty() && registeredQuickActionIds.contains(it) }
            ?.distinct()
            ?.take(maxQuickSlots)
            .orEmpty()
        quickActionSlotIds = if (parsedSlots.size >= minQuickSlots) parsedSlots else defaultQuickSlotIds
    }

    // --- Yan Menü Güncelleyicileri ---

    fun setSideMenuVisible(context: Context, visible: Boolean) {
        isSideMenuVisible = visible
        com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)
            .edit().putBoolean("side_menu_visible", visible).apply()
    }

    fun setSideMenuHandleVisible(context: Context, visible: Boolean) {
        isSideMenuHandleVisible = visible
        com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)
            .edit().putBoolean("side_menu_handle_visible", visible).apply()
    }

    fun setSideMenuOnLeft(context: Context, onLeft: Boolean) {
        isSideMenuOnLeft = onLeft
        com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)
            .edit().putBoolean("side_menu_on_left", onLeft).apply()
    }

    fun setSideMenuAutoHide(context: Context, enabled: Boolean) {
        isSideMenuAutoHide = enabled
        com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)
            .edit().putBoolean("side_menu_auto_hide", enabled).apply()
    }

    fun setSideMenuSize(context: Context, size: SideMenuSize) {
        sideMenuSize = size
        com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)
            .edit().putString("side_menu_size", size.key).apply()
    }

    fun setSideMenuStyle(context: Context, style: OverlaySurfaceStyle) {
        sideMenuStyle = style
        com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)
            .edit().putString("side_menu_style", style.key).apply()
    }

    fun toggleSideMenuButtonVisibility(context: Context, buttonId: String): Boolean {
        if (!registeredSideMenuIds.contains(buttonId)) return false
        val next = hiddenSideMenuIds.toMutableSet()
        if (next.contains(buttonId)) {
            next.remove(buttonId)
        } else {
            val visibleCount = registeredSideMenuIds.count { !next.contains(it) }
            if (visibleCount <= 1) return false // En az 1 düğme görünür kalmalı
            next.add(buttonId)
        }
        hiddenSideMenuIds = next
        com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)
            .edit().putString("side_menu_hidden_ids", next.sorted().joinToString(",")).apply()
        return true
    }

    fun showAllSideMenuButtons(context: Context) {
        hiddenSideMenuIds = emptySet()
        com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)
            .edit().putString("side_menu_hidden_ids", "").apply()
    }

    fun resetSideMenuButtonsToDefault(context: Context) {
        val next = defaultHiddenSideMenuIds.intersect(registeredSideMenuIds)
        hiddenSideMenuIds = next
        com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)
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

        com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)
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

        com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)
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
        com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)
            .edit()
            .putString("side_menu_order", current.joinToString(","))
            .apply()
    }

    fun resetSideMenuOrder(context: Context) {
        val defaultOrder = computeDefaultSideMenuOrder(pinnedSideMenuItems.map { it.id })
        sideMenuOrder = defaultOrder
        com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)
            .edit()
            .putString("side_menu_order", defaultOrder.joinToString(","))
            .apply()
    }

    // --- Hızlı Erişim Çubuğu Güncelleyicileri ---

    fun setQuickBarVisible(context: Context, visible: Boolean) {
        isQuickBarVisible = visible
        com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)
            .edit().putBoolean("qa_visible", visible).apply()
    }

    fun setQuickBarOrientation(context: Context, orientation: QuickAccessOrientation) {
        quickBarOrientation = orientation
        com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)
            .edit().putString("qa_orientation", orientation.key).apply()
    }

    fun setQuickBarEdgeMode(context: Context, enabled: Boolean) {
        quickBarEdgeMode = enabled
        com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)
            .edit().putBoolean("qa_edge_mode", enabled).apply()
    }

    fun setQuickBarAutoHideOnEdge(context: Context, enabled: Boolean) {
        quickBarAutoHideOnEdge = enabled
        com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)
            .edit().putBoolean("qa_auto_hide", enabled).apply()
    }

    fun setQuickBarCapsuleOnDetach(context: Context, enabled: Boolean) {
        quickBarCapsuleOnDetach = enabled
        com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)
            .edit().putBoolean("qa_capsule_on_detach", enabled).apply()
    }

    fun setQuickBarStyle(context: Context, style: OverlaySurfaceStyle) {
        quickBarStyle = style
        com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)
            .edit().putString("qa_style", style.key).apply()
    }

    fun setQuickBarCornerStyle(context: Context, cornerStyle: QuickAccessCornerStyle) {
        quickBarCornerStyle = cornerStyle
        com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)
            .edit().putString("qa_corner_style", cornerStyle.key).apply()
    }

    fun setReaderToolsPanelStyle(context: Context, panelStyle: ReaderToolsPanelStyle) {
        readerToolsPanelStyle = panelStyle
        com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)
            .edit().putString("qa_reader_tools_panel_style", panelStyle.key).apply()
    }

    fun setReaderEnlargedCornerStyle(context: Context, style: ReaderEnlargedCornerStyle) {
        readerEnlargedCornerStyle = style
        com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)
            .edit().putString("qa_reader_enlarged_corner_style", style.key).apply()
    }

    fun setQuickBarPosition(
        context: Context,
        xFraction: Float,
        yFraction: Float,
        bottomDocked: Boolean = quickBarBottomDocked
    ) {
        val safeX = xFraction.coerceIn(0f, 1f)
        val safeY = yFraction.coerceIn(0f, 1f)
        quickBarPosXFraction = safeX
        quickBarPosYFraction = safeY
        quickBarBottomDocked = bottomDocked
        com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)
            .edit()
            .putFloat("qa_pos_x", safeX)
            .putFloat("qa_pos_y", safeY)
            .putBoolean("qa_bottom_docked", bottomDocked)
            .apply()
    }

    private fun saveQuickSlots(context: Context, slots: List<String>) {
        val sanitized = slots
            .filter { registeredQuickActionIds.contains(it) }
            .distinct()
            .take(maxQuickSlots)
            .ifEmpty { defaultQuickSlotIds }
        quickActionSlotIds = sanitized
        com.example.data.preferences.AppPreferencesManager.prefsByName(context, prefsName)
            .edit().putString("qa_slot_ids", sanitized.joinToString(",")).apply()
    }

    fun updateQuickActionSlot(context: Context, index: Int, newActionId: String) {
        if (!registeredQuickActionIds.contains(newActionId)) return
        val current = quickActionSlotIds.toMutableList()
        if (index !in current.indices) return
        if (current.contains(newActionId) && current[index] != newActionId) return
        current[index] = newActionId
        saveQuickSlots(context, current)
    }

    fun addQuickActionSlot(context: Context, actionId: String) {
        if (!registeredQuickActionIds.contains(actionId)) return
        val current = quickActionSlotIds.toMutableList()
        if (current.size >= maxQuickSlots || current.contains(actionId)) return
        current.add(actionId)
        saveQuickSlots(context, current)
    }

    fun removeQuickActionSlot(context: Context, index: Int) {
        val current = quickActionSlotIds.toMutableList()
        if (current.size <= minQuickSlots || index !in current.indices) return
        current.removeAt(index)
        saveQuickSlots(context, current)
    }

    fun moveQuickActionSlot(context: Context, fromIndex: Int, toIndex: Int) {
        val current = quickActionSlotIds.toMutableList()
        if (fromIndex !in current.indices || toIndex !in current.indices || fromIndex == toIndex) return
        val moved = current.removeAt(fromIndex)
        current.add(toIndex, moved)
        saveQuickSlots(context, current)
    }
}
