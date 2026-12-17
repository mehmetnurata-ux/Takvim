package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AppBottomNavigationBar
import com.example.ui.components.AppSwitch
import com.example.ui.components.resolveNavBarColors
import com.example.ui.navigation.AppDestination
import com.example.ui.quickaccess.OverlaySurfaceStyle
import com.example.ui.theme.OnSurfaceLight
import com.example.ui.theme.PureWhite

private data class NavSurfaceSwatch(
    val style: OverlaySurfaceStyle,
    val swatchColor: Color,
    val innerBorderColor: Color?
)

@Composable
fun NavBarSettingsContent(
    primaryColor: Color,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var previewDestination by remember { mutableStateOf(AppDestination.HOME) }

    // Yan Menü ve Hızlı Eylem Seti ile birebir uyumlu 5 yüzey rengi
    val surfaceSwatches = remember {
        listOf(
            NavSurfaceSwatch(
                style = OverlaySurfaceStyle.MATTE_LIGHT,
                swatchColor = Color.White,
                innerBorderColor = Color(0xFFCBD5E1)
            ),
            NavSurfaceSwatch(
                style = OverlaySurfaceStyle.FROSTED_LIGHT,
                swatchColor = Color(0xFFE2E8F0),
                innerBorderColor = Color(0xFF94A3B8).copy(alpha = 0.45f)
            ),
            NavSurfaceSwatch(
                style = OverlaySurfaceStyle.FULL_GLASS,
                swatchColor = Color(0xFF0F172A).copy(alpha = 0.30f),
                innerBorderColor = Color.White.copy(alpha = 0.65f)
            ),
            NavSurfaceSwatch(
                style = OverlaySurfaceStyle.FROSTED_DARK,
                swatchColor = Color(0xFF0F172A).copy(alpha = 0.82f),
                innerBorderColor = null
            ),
            NavSurfaceSwatch(
                style = OverlaySurfaceStyle.MATTE_DARK,
                swatchColor = Color(0xFF121214),
                innerBorderColor = null
            )
        )
    }

    val defaultDarkBackdrop = ElementVisibilityManager.navBarColorId == OverlaySurfaceStyle.FROSTED_LIGHT.key ||
        ElementVisibilityManager.navBarColorId == OverlaySurfaceStyle.FULL_GLASS.key ||
        ElementVisibilityManager.navBarColorId == OverlaySurfaceStyle.FROSTED_DARK.key
    var previewOnDarkBackdrop by remember(ElementVisibilityManager.navBarColorId) {
        mutableStateOf(defaultDarkBackdrop)
    }

    val previewBackdropColor = remember(primaryColor, previewOnDarkBackdrop) {
        if (previewOnDarkBackdrop) {
            lerp(Color(0xFF0F172A), primaryColor, 0.22f)
        } else {
            Color(0xFFF1F5F9)
        }
    }

    val previewBackdropBrush = remember(primaryColor, previewOnDarkBackdrop) {
        if (previewOnDarkBackdrop) {
            Brush.horizontalGradient(
                colors = listOf(
                    lerp(Color(0xFF0F172A), primaryColor, 0.20f),
                    lerp(Color(0xFF1E293B), primaryColor, 0.28f),
                    lerp(Color(0xFF0B131E), primaryColor, 0.16f)
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFF8FAFC),
                    Color(0xFFE2E8F0)
                )
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Sabit Yükseklikli Canlı Önizleme + Varsayılan Sıfırlama
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Canlı Önizleme",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = OnSurfaceLight
                    )
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (previewOnDarkBackdrop) Color(0xFF1E293B) else Color(0xFFE2E8F0)
                            )
                            .clickable { previewOnDarkBackdrop = !previewOnDarkBackdrop }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("nav_bar_preview_backdrop_toggle"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (previewOnDarkBackdrop) "Koyu Zemin" else "Açık Zemin",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = if (previewOnDarkBackdrop) Color.White else OnSurfaceLight
                            )
                        )
                    }
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(6.dp))
                            .background(primaryColor.copy(alpha = 0.08f))
                            .clickable {
                                ElementVisibilityManager.resetNavBarDefaults(context)
                                previewDestination = AppDestination.HOME
                                Toast.makeText(context, "Navigasyon barı varsayılana sıfırlandı", Toast.LENGTH_SHORT).show()
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("nav_bar_settings_reset_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Varsayılana Sıfırla",
                            tint = primaryColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Varsayılan",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = primaryColor
                            )
                        )
                    }
                }
            }

            // Mod/yerleşim değişimlerinde sayfadaki öğelerin kaymaması için yükseklik sabitlendi (96.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(previewBackdropBrush)
                    .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(14.dp))
                    .padding(horizontal = 8.dp)
                    .testTag("nav_bar_preview_container"),
                contentAlignment = Alignment.Center
            ) {
                AppBottomNavigationBar(
                    currentDestination = previewDestination,
                    onDestinationSelected = { previewDestination = it },
                    activeColor = primaryColor,
                    backdropColor = previewBackdropColor,
                    isPreview = true
                )
            }
        }

        // 2. Görünüm Stili (Klasik vs Işık Huzmeli / Spotlight) + İkon Spot Işığı Anahtarı
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Navigasyon Barı Stili",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier.testTag("subheading_nav_bar_style")
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NavOptionPill(
                    label = "Klasik Görünüm",
                    isSelected = ElementVisibilityManager.navBarStyle == "classic",
                    primaryColor = primaryColor,
                    onClick = { ElementVisibilityManager.setNavBarStyle(context, "classic") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nav_bar_style_classic")
                )
                NavOptionPill(
                    label = "Işık Huzmeli",
                    isSelected = ElementVisibilityManager.navBarStyle == "spotlight",
                    primaryColor = primaryColor,
                    onClick = { ElementVisibilityManager.setNavBarStyle(context, "spotlight") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nav_bar_style_spotlight")
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "İkon Spot Işığı",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = OnSurfaceLight
                    ),
                    modifier = Modifier.testTag("subheading_nav_bar_spotlight_toggle")
                )
                AppSwitch(
                    checked = ElementVisibilityManager.showNavSpotlightBeam,
                    onCheckedChange = { enabled ->
                        ElementVisibilityManager.setNavSpotlightBeamVisible(context, enabled)
                    },
                    activeColor = primaryColor,
                    modifier = Modifier.testTag("nav_bar_spotlight_switch")
                )
            }
        }

        // 3. Bar Yerleşimi (Tam Genişlik vs Yüzen Kapsül)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Bar Yerleşimi",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier.testTag("subheading_nav_bar_shape")
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NavOptionPill(
                    label = "Tam Genişlik",
                    isSelected = ElementVisibilityManager.navBarShape == "full",
                    primaryColor = primaryColor,
                    onClick = { ElementVisibilityManager.setNavBarShape(context, "full") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nav_bar_shape_full")
                )
                NavOptionPill(
                    label = "Yüzen Kapsül",
                    isSelected = ElementVisibilityManager.navBarShape == "floating",
                    primaryColor = primaryColor,
                    onClick = { ElementVisibilityManager.setNavBarShape(context, "floating") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nav_bar_shape_floating")
                )
            }
        }

        // 4. Navigasyon Barı Modları (Yükseklik)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Navigasyon Barı Modları",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier.testTag("subheading_nav_bar_modes")
            )
            NavBarModeSelectorRow(
                selectedHeightDp = ElementVisibilityManager.navBarHeightDp,
                onHeightChange = { heightDp ->
                    ElementVisibilityManager.setNavBarHeightDp(context, heightDp)
                },
                primaryColor = primaryColor,
                tagPrefix = "nav_bar_mode"
            )
        }

        HorizontalDivider(thickness = 1.dp, color = Color(0xFFE2E8F0))

        // 5. Bar Rengi (Yan Bar / Hızlı Eylem Seti ile uyumlu 5 yüzey rengi - Temalar paletindeki gibi küp tasarım)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Bar Rengi",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier.testTag("subheading_nav_bar_bg_colors")
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("nav_bar_color_cube_row"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                surfaceSwatches.forEach { swatch ->
                    val isSelected = ElementVisibilityManager.navBarColorId == swatch.style.key
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 3.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = primaryColor),
                                onClick = { ElementVisibilityManager.setNavBarColorId(context, swatch.style.key) }
                            )
                            .testTag("nav_bar_bg_${swatch.style.key}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) primaryColor else Color.Transparent,
                                    shape = RoundedCornerShape(5.dp)
                                )
                                .padding(3.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(swatch.swatchColor)
                                .let { mod ->
                                    if (swatch.innerBorderColor != null) {
                                        mod.border(0.8.dp, swatch.innerBorderColor, RoundedCornerShape(5.dp))
                                    } else {
                                        mod
                                    }
                                }
                        )
                        Text(
                            text = swatch.style.label,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 10.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) primaryColor else Color(0xFF475569)
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = Color(0xFFE2E8F0))

        // 6. Görünür Öğeler (6 Sekme) — Boşluksuz ve etiketsiz birebir bar önizlemesi görünümünde göster/gizle çubuğu
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Navigasyon Barı Öğeleri",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier.testTag("subheading_navigasyon_bari_ogeleri")
            )

            val toggleItems = listOf(
                NavToggleSlotItem(
                    destination = AppDestination.HOME,
                    title = "Ana Sayfa",
                    icon = Icons.Default.Home,
                    isVisible = ElementVisibilityManager.showNavHome,
                    testTag = "nav_toggle_card_home",
                    onToggle = { ElementVisibilityManager.setNavHomeVisible(context, !ElementVisibilityManager.showNavHome) }
                ),
                NavToggleSlotItem(
                    destination = AppDestination.RECORDS,
                    title = "Aylık Notlar",
                    icon = Icons.Default.Bookmark,
                    isVisible = ElementVisibilityManager.showNavRecords,
                    testTag = "nav_toggle_card_records",
                    onToggle = { ElementVisibilityManager.setNavRecordsVisible(context, !ElementVisibilityManager.showNavRecords) }
                ),
                NavToggleSlotItem(
                    destination = AppDestination.MEMORIZATION,
                    title = "Özel Notlar",
                    icon = Icons.Default.AutoAwesome,
                    isVisible = ElementVisibilityManager.showNavMemorization,
                    testTag = "nav_toggle_card_memorization",
                    onToggle = { ElementVisibilityManager.setNavMemorizationVisible(context, !ElementVisibilityManager.showNavMemorization) }
                ),
                NavToggleSlotItem(
                    destination = AppDestination.STATS,
                    title = "İstatistik",
                    icon = Icons.Default.BarChart,
                    isVisible = ElementVisibilityManager.showNavStats,
                    testTag = "nav_toggle_card_stats",
                    onToggle = { ElementVisibilityManager.setNavStatsVisible(context, !ElementVisibilityManager.showNavStats) }
                ),
                NavToggleSlotItem(
                    destination = AppDestination.SEARCH,
                    title = "Arama",
                    icon = Icons.Default.Search,
                    isVisible = ElementVisibilityManager.showNavSearch,
                    testTag = "nav_toggle_card_search",
                    onToggle = { ElementVisibilityManager.setNavSearchVisible(context, !ElementVisibilityManager.showNavSearch) }
                ),
                NavToggleSlotItem(
                    destination = AppDestination.SETTINGS,
                    title = "Ayarlar",
                    icon = Icons.Default.Settings,
                    isVisible = ElementVisibilityManager.showNavSettings,
                    testTag = "nav_toggle_card_settings",
                    onToggle = { ElementVisibilityManager.setNavSettingsVisible(context, !ElementVisibilityManager.showNavSettings) }
                )
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .height(96.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(previewBackdropBrush)
                    .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(14.dp))
                    .padding(horizontal = 8.dp)
                    .testTag("nav_bar_items_toggle_bar_container"),
                contentAlignment = Alignment.Center
            ) {
                NavBarItemsToggleStrip(
                    items = toggleItems,
                    highlightedDestination = previewDestination,
                    primaryColor = primaryColor,
                    backdropColor = previewBackdropColor
                )
            }
        }
    }
}

private data class NavToggleSlotItem(
    val destination: AppDestination,
    val title: String,
    val icon: ImageVector,
    val isVisible: Boolean,
    val testTag: String,
    val onToggle: () -> Unit
)

@Composable
private fun NavBarItemsToggleStrip(
    items: List<NavToggleSlotItem>,
    highlightedDestination: AppDestination,
    primaryColor: Color,
    backdropColor: Color
) {
    val barHeight = ElementVisibilityManager.navBarHeightDp.dp
    val iconSize = when (ElementVisibilityManager.navBarHeightDp) {
        46 -> 20.dp
        50 -> 22.dp
        else -> 24.dp
    }
    val isFloating = ElementVisibilityManager.navBarShape == "floating"
    val showTopIndicator = ElementVisibilityManager.navBarStyle == "spotlight"
    val showSpotlightCone = ElementVisibilityManager.showNavSpotlightBeam
    val resolvedColors = resolveNavBarColors(
        themeColor = primaryColor,
        barColorId = ElementVisibilityManager.navBarColorId,
        isFloating = isFloating,
        backdropColor = backdropColor
    )

    val activeHighlightDest = items.firstOrNull { it.destination == highlightedDestination && it.isVisible }?.destination
        ?: items.firstOrNull { it.isVisible }?.destination

    val outerModifier = if (isFloating) {
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp)
    } else {
        Modifier.fillMaxWidth()
    }

    Surface(
        modifier = outerModifier.height(barHeight),
        color = resolvedColors.containerColor,
        shape = if (isFloating) RoundedCornerShape(18.dp) else RectangleShape,
        border = resolvedColors.borderStroke,
        shadowElevation = resolvedColors.shadowElevation
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val isSlotHighlighted = item.isVisible && item.destination == activeHighlightDest
                val hiddenBackdropTint = if (resolvedColors.isDarkContainer) {
                    Color.Black.copy(alpha = 0.28f)
                } else {
                    Color(0xFF64748B).copy(alpha = 0.16f)
                }
                val iconTint = if (item.isVisible) {
                    resolvedColors.iconAndBeamColor
                } else {
                    resolvedColors.iconAndBeamColor.copy(alpha = 0.26f)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .let { mod ->
                            if (!item.isVisible) mod.background(hiddenBackdropTint) else mod
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(
                                bounded = false,
                                radius = 22.dp,
                                color = resolvedColors.iconAndBeamColor.copy(alpha = 0.25f)
                            ),
                            onClick = item.onToggle
                        )
                        .testTag(item.testTag),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSlotHighlighted && (showTopIndicator || showSpotlightCone)) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val centerX = size.width / 2f
                            val indicatorWidth = (size.width * 0.42f).coerceIn(24.dp.toPx(), 42.dp.toPx())
                            val indicatorHeight = 3.dp.toPx()
                            val coneTopY = if (showTopIndicator) indicatorHeight else 0f
                            val topBeamHalf = indicatorWidth * 0.48f
                            val bottomBeamHalf = (size.width * 0.40f).coerceIn(topBeamHalf + 6.dp.toPx(), 44.dp.toPx())

                            if (showSpotlightCone) {
                                val conePath = Path().apply {
                                    moveTo(centerX - topBeamHalf, coneTopY)
                                    lineTo(centerX + topBeamHalf, coneTopY)
                                    lineTo(centerX + bottomBeamHalf, size.height)
                                    lineTo(centerX - bottomBeamHalf, size.height)
                                    close()
                                }
                                val topAlpha = if (resolvedColors.isDarkContainer) 0.34f else 0.24f
                                val midAlpha = if (resolvedColors.isDarkContainer) 0.11f else 0.08f
                                drawPath(
                                    path = conePath,
                                    brush = Brush.verticalGradient(
                                        colorStops = arrayOf(
                                            0.0f to resolvedColors.iconAndBeamColor.copy(alpha = topAlpha),
                                            0.55f to resolvedColors.iconAndBeamColor.copy(alpha = midAlpha),
                                            1.0f to Color.Transparent
                                        ),
                                        startY = coneTopY,
                                        endY = size.height
                                    )
                                )
                            }

                            if (showTopIndicator) {
                                drawRoundRect(
                                    color = resolvedColors.iconAndBeamColor,
                                    topLeft = Offset(centerX - indicatorWidth / 2f, 0f),
                                    size = Size(indicatorWidth, indicatorHeight),
                                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                                )
                            }
                        }
                    }

                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = iconTint,
                        modifier = Modifier.size(iconSize)
                    )

                    if (!item.isVisible) {
                        Canvas(modifier = Modifier.size(iconSize + 6.dp)) {
                            val pad = 3.dp.toPx()
                            drawLine(
                                color = resolvedColors.iconAndBeamColor.copy(alpha = 0.52f),
                                start = Offset(pad, size.height - pad),
                                end = Offset(size.width - pad, pad),
                                strokeWidth = 1.6.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavOptionPill(
    label: String,
    isSelected: Boolean,
    primaryColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) primaryColor else PureWhite)
            .border(
                border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = if (isSelected) Color.White else primaryColor),
                onClick = onClick
            )
            .padding(vertical = 12.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else OnSurfaceLight
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
