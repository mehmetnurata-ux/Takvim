package com.example.ui.quickaccess

import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import kotlin.math.roundToInt

private val TextDark = Color(0xFF0F172A)

@Composable
fun SideMenuSettingsSection(
    allSideMenuItems: List<SideMenuItem>,
    prefsManager: QuickAccessPreferencesManager,
    primaryColor: Color,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val hiddenIds = prefsManager.hiddenSideMenuIds
    val visibleCount = allSideMenuItems.count { !hiddenIds.contains(it.id) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // --- 0. YAN MENÜ GÖSTER/GİZLE ---
        SettingsSwitchRow(
            title = "Yan Menü",
            checked = prefsManager.isSideMenuVisible,
            onCheckedChange = { prefsManager.setSideMenuVisible(context, it) },
            primaryColor = primaryColor,
            testTag = "side_menu_visible_switch"
        )

        // --- 0A. YAN MENÜ TUTAMACI GÖSTER/GİZLE ---
        SettingsSwitchRow(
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
                    color = TextDark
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
                            .height(44.dp)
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
                                color = if (isSelected) Color.White else TextDark
                            )
                        )
                    }
                }
            }
        }

        // --- 0C. KENARDA 5 SN SONRA GİZLE ---
        SettingsSwitchRow(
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
                    color = TextDark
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
                            .height(44.dp)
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
                                color = if (isSelected) Color.White else TextDark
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
                    color = TextDark
                )
            )
            FiveOptionStyleSelectorRow(
                selectedStyle = prefsManager.sideMenuStyle,
                onStyleChange = { prefsManager.setSideMenuStyle(context, it) },
                primaryColor = primaryColor,
                tagPrefix = "side_menu_style"
            )
        }

        // --- 3. YAN MENÜ DÜĞME SETİ ---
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
                            color = TextDark
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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
                                    text = "Tümünü Göster",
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
                    allSideMenuItems.filterNot { it.id.startsWith("side_top_") }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (topItems.isNotEmpty()) {
                        Text(
                            text = "Üst Kısayollar",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = Color(0xFF64748B)
                            )
                        )
                        SideMenuToggleGrid(
                            items = topItems,
                            hiddenIds = hiddenIds,
                            prefsManager = prefsManager,
                            primaryColor = primaryColor
                        )
                        if (sectionItems.isNotEmpty()) {
                            Text(
                                text = "Bölümler",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = Color(0xFF64748B)
                                ),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }

                    if (sectionItems.isNotEmpty()) {
                        SideMenuToggleGrid(
                            items = sectionItems,
                            hiddenIds = hiddenIds,
                            prefsManager = prefsManager,
                            primaryColor = primaryColor
                        )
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
    prefsManager: QuickAccessPreferencesManager,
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
                            .height(48.dp)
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
                                            "Sağ yan menüde en az 1 düğme açık kalmalıdır",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            )
                            .padding(horizontal = 12.dp)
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
                                fontSize = 14.sp,
                                color = if (isVisible) primaryColor else Color(0xFF64748B)
                            ),
                            maxLines = 1,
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

@Composable
fun QuickAccessSettingsSection(
    allQuickActions: List<QuickAccessItem>,
    prefsManager: QuickAccessPreferencesManager,
    primaryColor: Color,
    onOpenActionPicker: (slotIndex: Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val slots = prefsManager.quickActionSlotIds
    val actionsById = remember(allQuickActions) { allQuickActions.associateBy { it.id } }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // --- 1. HIZLI EYLEM SETİ GÖSTER/GİZLE ---
        SettingsSwitchRow(
            title = "Hızlı Eylem Seti",
            checked = prefsManager.isQuickBarVisible,
            onCheckedChange = { prefsManager.setQuickBarVisible(context, it) },
            primaryColor = primaryColor,
            testTag = "qa_visible_switch"
        )

        // --- 2. SET GÖRÜNÜMÜ (5 STİL) ---
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Set Görünümü",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextDark
                )
            )
            FiveOptionStyleSelectorRow(
                selectedStyle = prefsManager.quickBarStyle,
                onStyleChange = { prefsManager.setQuickBarStyle(context, it) },
                primaryColor = primaryColor,
                tagPrefix = "qa_bar_style"
            )
        }

        // --- 3. KÖŞE KAVİSİ (OVAL / KAVİS / DİK) ---
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Köşe Kavisi",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextDark
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickAccessCornerStyle.entries.forEach { corner ->
                    val isSelected = prefsManager.quickBarCornerStyle == corner
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) primaryColor else Color.White)
                            .border(
                                border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable { prefsManager.setQuickBarCornerStyle(context, corner) }
                            .testTag("qa_corner_${corner.key}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = corner.label,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else TextDark
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // --- 3B. OKUMA ARAÇLARI PANEL STİLİ (BÜYÜK BUTON / DETAYLI KART) ---
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Okuma Araçları Panel Stili",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextDark
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ReaderToolsPanelStyle.entries.forEach { panelStyle ->
                    val isSelected = prefsManager.readerToolsPanelStyle == panelStyle
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) primaryColor else Color.White)
                            .border(
                                border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable { prefsManager.setReaderToolsPanelStyle(context, panelStyle) }
                            .testTag("qa_tools_panel_style_${panelStyle.key}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = panelStyle.label,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else TextDark
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // --- 3C. BÜYÜK BUTON KÖŞE KAVİSİ (5 DP / 10 DP / 20 DP) ---
        if (prefsManager.readerToolsPanelStyle == ReaderToolsPanelStyle.ENLARGED_BUTTON) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Büyük Buton Köşe Kavisi",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextDark
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReaderEnlargedCornerStyle.entries.forEach { corner ->
                        val isSelected = prefsManager.readerEnlargedCornerStyle == corner
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) primaryColor else Color.White)
                                .border(
                                    border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .clickable { prefsManager.setReaderEnlargedCornerStyle(context, corner) }
                                .testTag("qa_enlarged_corner_${corner.key}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = corner.label,
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else TextDark
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // --- 4. KENAR MODU ---
        SettingsSwitchRow(
            title = "Kenar Modu",
            checked = prefsManager.quickBarEdgeMode,
            onCheckedChange = { prefsManager.setQuickBarEdgeMode(context, it) },
            primaryColor = primaryColor,
            testTag = "qa_edge_mode_switch"
        )

        // --- 5. KENARDAN AYIRINCA KAPSÜL ---
        SettingsSwitchRow(
            title = "Kenardan Ayırınca Kapsül",
            checked = prefsManager.quickBarCapsuleOnDetach,
            onCheckedChange = { prefsManager.setQuickBarCapsuleOnDetach(context, it) },
            primaryColor = primaryColor,
            testTag = "qa_capsule_switch"
        )

        // --- 6. KENARDA 5 SN SONRA GİZLE ---
        SettingsSwitchRow(
            title = "Kenarda 5 Sn Sonra Gizle",
            checked = prefsManager.quickBarAutoHideOnEdge,
            onCheckedChange = { prefsManager.setQuickBarAutoHideOnEdge(context, it) },
            primaryColor = primaryColor,
            testTag = "qa_autohide_switch"
        )

        // --- 7. SET YERLEŞİM YÖNÜ (YATAY / DİK) ---
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Set Yerleşim Yönü",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextDark
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickAccessOrientation.entries.forEach { orientation ->
                    val isSelected = prefsManager.quickBarOrientation == orientation
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) primaryColor else Color.White)
                            .border(
                                border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable { prefsManager.setQuickBarOrientation(context, orientation) }
                            .testTag("qa_orientation_${orientation.key}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = orientation.label,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else TextDark
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // --- 8. KISAYOLLARI SEÇİN (1..5 SÜRÜKLE-BIRAK & ÖZELLİK SEÇ) ---
        if (allQuickActions.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kısayolları Seçin",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextDark
                        )
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(primaryColor.copy(alpha = 0.10f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${slots.size}/${prefsManager.maxQuickSlots}",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = primaryColor
                            )
                        )
                    }
                }

                var draggingIndex by remember { mutableIntStateOf(-1) }
                var dragOffsetY by remember { mutableFloatStateOf(0f) }
                val rowStepPx = with(density) { 62.dp.toPx() }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    slots.forEachIndexed { index, actionId ->
                        val action = actionsById[actionId] ?: allQuickActions.first()
                        val isDraggingThis = draggingIndex == index
                        val latestIndex by rememberUpdatedState(index)
                        val latestSlotsCount by rememberUpdatedState(slots.size)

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
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = primaryColor),
                                    onClick = { onOpenActionPicker(index) }
                                )
                                .padding(start = 4.dp, end = 6.dp)
                                .testTag("qa_slot_row_$index"),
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
                                                if (currentIdx in 0 until latestSlotsCount) {
                                                    if (dragOffsetY > rowStepPx * 0.55f && currentIdx < latestSlotsCount - 1) {
                                                        prefsManager.moveQuickActionSlot(context, currentIdx, currentIdx + 1)
                                                        draggingIndex = currentIdx + 1
                                                        dragOffsetY -= rowStepPx
                                                    } else if (dragOffsetY < -rowStepPx * 0.55f && currentIdx > 0) {
                                                        prefsManager.moveQuickActionSlot(context, currentIdx, currentIdx - 1)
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
                                    tint = Color(0xFF94A3B8),
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Icon(
                                imageVector = action.icon,
                                contentDescription = action.title,
                                tint = primaryColor,
                                modifier = Modifier.size(20.dp)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = action.title,
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = TextDark
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )

                            if (slots.size > prefsManager.minQuickSlots) {
                                IconButton(
                                    onClick = { prefsManager.removeQuickActionSlot(context, index) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("qa_remove_slot_$index")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Kaldır",
                                        tint = Color(0xFF94A3B8),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Özellik Değiştir",
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                if (slots.size < prefsManager.maxQuickSlots && slots.size < allQuickActions.size) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(primaryColor.copy(alpha = 0.08f))
                            .border(
                                width = 1.dp,
                                color = primaryColor.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = primaryColor),
                                onClick = { onOpenActionPicker(null) }
                            )
                            .testTag("qa_add_slot_button"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Kısayol Ekle",
                            tint = primaryColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Kısayol Ekle (${slots.size}/${prefsManager.maxQuickSlots})",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = primaryColor
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    primaryColor: Color,
    testTag: String
) {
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
                color = TextDark
            ),
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        )
        QuickAccessSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            activeColor = primaryColor,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
fun QuickActionPickerOverlay(
    allQuickActions: List<QuickAccessItem>,
    isAddMode: Boolean,
    currentActionId: String?,
    alreadyAddedIds: List<String>,
    onSelectAction: (String) -> Unit,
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

    val groupedByCategory = remember(allQuickActions) {
        allQuickActions.groupBy { it.category }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .testTag("quick_action_picker_overlay")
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
            groupedByCategory.forEach { (categoryName, categoryActions) ->
                item(key = "header_$categoryName") {
                    Text(
                        text = categoryName,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = themeColor
                        ),
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                    )
                }

                items(
                    items = categoryActions,
                    key = { it.id }
                ) { action ->
                    val isCurrentSlot = !isAddMode && action.id == currentActionId
                    val isAlreadyAdded = !isCurrentSlot && alreadyAddedIds.contains(action.id)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isCurrentSlot) themeColor.copy(alpha = 0.08f) else Color.White)
                            .border(
                                width = 1.dp,
                                color = if (isCurrentSlot) themeColor else Color(0xFFE2E8F0),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable(
                                enabled = !isAlreadyAdded,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = themeColor),
                                onClick = { onSelectAction(action.id) }
                            )
                            .padding(horizontal = 14.dp)
                            .testTag("quick_action_picker_item_${action.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = action.icon,
                            contentDescription = action.title,
                            tint = if (isCurrentSlot) themeColor else Color(0xFF475569),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = action.title,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = if (isCurrentSlot) themeColor else TextDark
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (isCurrentSlot) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Seçili",
                                tint = themeColor,
                                modifier = Modifier.size(20.dp)
                            )
                        } else if (isAlreadyAdded) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Eklendi",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = Color(0xFF94A3B8)
                                )
                            )
                        }
                    }
                }
            }
        }

        QuickAccessPickerTopBar(
            title = if (isAddMode) "Kısayol Ekle" else "Özellik Seç",
            onBack = onBack,
            isScrolling = isScrolledAwayFromTop,
            themeColor = themeColor
        )
    }
}
