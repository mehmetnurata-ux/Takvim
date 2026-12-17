package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.MenuOpen
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.SpaceDashboard
import androidx.compose.material.icons.filled.TextFormat
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppThemeColors
import com.example.ui.theme.CoverPalette1Colors
import com.example.ui.theme.CoverPalette2Colors
import com.example.ui.theme.CoverPaletteMetalColors
import com.example.ui.theme.MixedCardColors
import com.example.ui.theme.PureWhite
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.ui.theme.getAppThemeColor

data class SettingCategory(
    val id: String,
    val title: String,
    val icon: ImageVector
)

// Settings categories
val defaultSettingCategories = listOf(
    SettingCategory(
        id = "themes_appearance",
        title = "Temalar",
        icon = Icons.Filled.Palette
    ),
    SettingCategory(
        id = "fonts",
        title = "Yazı Tipleri",
        icon = Icons.Filled.FormatSize
    ),
    SettingCategory(
        id = "page_card_appearance",
        title = "Sayfa ve Kart Görünümü",
        icon = Icons.Filled.Visibility
    ),
    SettingCategory(
        id = "desk_clock",
        title = "Masaüstü Saati",
        icon = Icons.Filled.AccessTime
    ),
    SettingCategory(
        id = "weather",
        title = "Hava Durumu",
        icon = Icons.Filled.WbSunny
    ),
    SettingCategory(
        id = "widgets",
        title = "Widget Stüdyosu",
        icon = Icons.Filled.Widgets
    ),
    SettingCategory(
        id = "side_menu",
        title = "Yan Menü",
        icon = Icons.AutoMirrored.Filled.MenuOpen
    ),
    SettingCategory(
        id = "quick_access",
        title = "Hızlı Eylem Seti",
        icon = Icons.Filled.DashboardCustomize
    ),
    SettingCategory(
        id = "nav_bar",
        title = "Navigasyon Barı",
        icon = Icons.Filled.SpaceDashboard
    ),
    SettingCategory(
        id = "counter_settings",
        title = "Tekrar Sayacı",
        icon = Icons.Filled.TouchApp
    ),
    SettingCategory(
        id = "copy_module",
        title = "Kopyalama Modülü",
        icon = Icons.Filled.ContentCopy
    ),
    SettingCategory(
        id = "reminders",
        title = "Bildirimler",
        icon = Icons.Filled.Notifications
    ),
    SettingCategory(
        id = "backup",
        title = "Yedekleme",
        icon = Icons.Filled.Backup
    ),
    SettingCategory(
        id = "about",
        title = "Hakkında",
        icon = Icons.Filled.Info
    )
)

fun getCardBackgroundColor(
    index: Int,
    isMixedColors: Boolean,
    cardColorId: String
): Color {
    return if (isMixedColors) {
        MixedCardColors[index % MixedCardColors.size]
    } else if (cardColorId == "palette_system") {
        AppThemeColors[index % AppThemeColors.size].color
    } else if (cardColorId == "palette_1") {
        CoverPalette1Colors[index % CoverPalette1Colors.size]
    } else if (cardColorId.startsWith("p1_")) {
        val paletteIdx = cardColorId.removePrefix("p1_").toIntOrNull() ?: 0
        CoverPalette1Colors.getOrElse(paletteIdx) { CoverPalette1Colors[0] }
    } else if (cardColorId == "palette_2" || cardColorId == "palette_5") {
        CoverPalette2Colors[index % CoverPalette2Colors.size]
    } else if (cardColorId.startsWith("p2_")) {
        val paletteIdx = cardColorId.removePrefix("p2_").toIntOrNull() ?: 0
        CoverPalette2Colors.getOrElse(paletteIdx) { CoverPalette2Colors[0] }
    } else if (cardColorId.startsWith("p5_")) {
        val paletteIdx = cardColorId.removePrefix("p5_").toIntOrNull() ?: 0
        CoverPalette2Colors.getOrElse(paletteIdx) { CoverPalette2Colors[0] }
    } else if (cardColorId == "palette_metal" || cardColorId == "palette_3") {
        CoverPaletteMetalColors[index % CoverPaletteMetalColors.size]
    } else if (cardColorId.startsWith("pmetal_")) {
        val paletteIdx = cardColorId.removePrefix("pmetal_").toIntOrNull() ?: 0
        CoverPaletteMetalColors.getOrElse(paletteIdx) { CoverPaletteMetalColors[0] }
    } else if (cardColorId.startsWith("p3_")) {
        val paletteIdx = cardColorId.removePrefix("p3_").toIntOrNull() ?: 0
        CoverPaletteMetalColors.getOrElse(paletteIdx) { CoverPaletteMetalColors[0] }
    } else if (cardColorId == "palette_4" || cardColorId.startsWith("p4_")) {
        CoverPalette1Colors[index % CoverPalette1Colors.size]
    } else if (cardColorId.startsWith("custom_")) {
        val hex = cardColorId.removePrefix("custom_")
        val cleanHex = if (hex.startsWith("#")) hex else "#$hex"
        try {
            Color(android.graphics.Color.parseColor(cleanHex))
        } catch (e: Exception) {
            getAppThemeColor(cardColorId).color
        }
    } else {
        getAppThemeColor(cardColorId).color
    }
}

@Composable
fun SettingsScreen(
    onCategoryClick: (SettingCategory) -> Unit,
    cardColorId: String = "slate",
    isMixedColors: Boolean = false,
    listState: androidx.compose.foundation.lazy.LazyListState = androidx.compose.foundation.lazy.rememberLazyListState(),
    onScrollStateChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val topBarEstimatedHeight = statusBarHeight + 56.dp

    // Non-full-card pages: keep the scroll effect active while scrolled away from top,
    // only return to normal when back at the very top (index 0, offset 0).
    val isScrolledAwayFromTop by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }

    LaunchedEffect(isScrolledAwayFromTop) {
        onScrollStateChange(isScrolledAwayFromTop)
    }

    val bottomNavInset = com.example.ui.components.LocalBottomNavOverlayHeight.current

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .filterBackground()
            .testTag("settings_screen_list"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = topBarEstimatedHeight + 12.dp,
            bottom = 24.dp + bottomNavInset
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        itemsIndexed(defaultSettingCategories, key = { _, item -> item.id }) { index, category ->
            val cardColor = getCardBackgroundColor(
                index = index,
                isMixedColors = isMixedColors,
                cardColorId = cardColorId
            )
            SettingItemCard(
                category = category,
                backgroundColor = cardColor,
                showArrow = false,
                onClick = { onCategoryClick(category) }
            )
        }
    }
}

@Composable
fun SettingItemCard(
    category: SettingCategory,
    backgroundColor: Color,
    showArrow: Boolean = true,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(120.dp)
            .testTag("setting_card_${category.id}")
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = Color.White),
                        onClick = onClick
                    )
                } else Modifier
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            CardVisualDepthOverlay(
                hasCoverImage = false,
                cornerRadius = 20.dp
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icon in rounded container
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = category.title,
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                }

                Spacer(modifier = Modifier.width(18.dp))

                // Title
                Text(
                    text = category.title,
                    style = TextStyle(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("setting_card_title_${category.id}")
                )

                // Arrow forward icon (only shown on the main list)
                if (showArrow) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
