# Navigasyon Barı Modülü — Tam Entegrasyon Kodları (Klasik + Işık Huzmeli + Yüzen Kapsül + 1:1 Ayar Sayfası)

Bu doküman; uygulamadaki yeni **Navigasyon Barı** (`Klasik Görünüm` & `Işık Huzmeli / Spotlight`, bağımsız `İkon Spot Işığı` anahtarı, `Tam Genişlik` & `Yüzen Kapsül` yerleşimi, `56/50/46 dp` modları, Yan Menü uyumlu 5 küp yüzey rengi, boşluksuz/etiketsiz 1:1 göster-gizle şeridi ve beyaz perdesiz şeffaf overlay mimarisi) modülünün tüm kodlarını ve bağlantı noktalarını eksiksiz şekilde içerir.

---

## Dosya Yapısı

1. `app/src/main/java/com/example/ui/screens/ElementVisibilityManager.kt` (Yeni navigasyon barı state alanları, `load`, setter'lar ve `resetNavBarDefaults`)
2. `app/src/main/java/com/example/ui/components/AppBottomNavigationBar.kt` (`LocalBottomNavOverlayHeight`, 5 yüzey stili çözümleyicisi, Spotlight ışık huzmesi + üst çubuk, Yüzen Kapsül formu)
3. `app/src/main/java/com/example/ui/screens/NavBarSettingsSection.kt` (Yeni bağımsız `Ayarlar > Navigasyon Barı` sayfası + sabit `96.dp` canlı önizleme + 1:1 boşluksuz göster/gizle şeridi)
4. **Ayarlar & Ana Ekran Bağlantıları**: `SettingsScreen.kt`, `SettingDetailScreen.kt`, `SettingAppearanceSection.kt`, `SettingFontsAndPageSection.kt`, `MainActivity.kt`
5. **Beyaz Perdesiz Overlay & Kart Boyutu Koruması**: `HomeScreen.kt`, `CategoryDetailScreen.kt`, `UnifiedSearchResultsScreen.kt`, `CategoryScreens.kt`, `HatimTrackerDialog.kt`

---

## 1. `app/src/main/java/com/example/ui/screens/ElementVisibilityManager.kt` (Eklenecek / Güncellenecek Bölümler)

### A) `object ElementVisibilityManager` içine state alanları:
```kotlin
    // Navigasyon Barı Öğeleri
    var showNavHome by mutableStateOf(true)
    var showNavRecords by mutableStateOf(true)
    var showNavHatim by mutableStateOf(true)
    var showNavSearch by mutableStateOf(true)
    var showNavSettings by mutableStateOf(true)
    var navBarHeightDp by mutableIntStateOf(56)
    var navBarStyle by mutableStateOf("classic")        // "classic" | "spotlight"
    var navBarShape by mutableStateOf("full")           // "full" | "floating"
    var navBarColorId by mutableStateOf(com.example.ui.quickaccess.OverlaySurfaceStyle.MATTE_LIGHT.key)
    var showNavSpotlightBeam by mutableStateOf(false)
```

### B) `load(context: Context)` içine:
```kotlin
        showNavHome = prefs.getBoolean("nav_show_home", true)
        showNavRecords = prefs.getBoolean("nav_show_records", true)
        showNavHatim = prefs.getBoolean("nav_show_hatim", true)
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
```

### C) Setter ve Sıfırlama Metotları:
```kotlin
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
        showNavHatim = true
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
            .putBoolean("nav_show_hatim", true)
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
```

---

## 2. `app/src/main/java/com/example/ui/components/AppBottomNavigationBar.kt` (Tam Dosya)

```kotlin
package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.navigation.AppDestination
import com.example.ui.quickaccess.OverlaySurfaceStyle
import com.example.ui.screens.ElementVisibilityManager
import com.example.ui.theme.NavBackgroundWhite

val LocalBottomNavOverlayHeight = compositionLocalOf { 0.dp }

internal data class NavBarResolvedColors(
    val containerColor: Color,
    val borderStroke: BorderStroke?,
    val shadowElevation: Dp,
    val iconAndBeamColor: Color,
    val isDarkContainer: Boolean
)

internal fun resolveNavBarSurfaceStyle(barColorId: String): OverlaySurfaceStyle {
    return OverlaySurfaceStyle.entries.firstOrNull { it.key == barColorId }
        ?: OverlaySurfaceStyle.MATTE_LIGHT
}

internal fun resolveNavBarColors(
    themeColor: Color,
    barColorId: String,
    isFloating: Boolean
): NavBarResolvedColors {
    val surfaceStyle = resolveNavBarSurfaceStyle(barColorId)
    val containerColor = when (surfaceStyle) {
        OverlaySurfaceStyle.MATTE_LIGHT -> NavBackgroundWhite
        OverlaySurfaceStyle.FROSTED_LIGHT -> Color.White.copy(alpha = 0.38f)
        OverlaySurfaceStyle.FULL_GLASS -> Color(0xFF0F172A).copy(alpha = 0.30f)
        OverlaySurfaceStyle.FROSTED_DARK -> Color(0xFF0F172A).copy(alpha = 0.82f)
        OverlaySurfaceStyle.MATTE_DARK -> Color(0xFF121214)
    }
    val borderStroke = when (surfaceStyle) {
        OverlaySurfaceStyle.MATTE_LIGHT -> if (isFloating) BorderStroke(1.dp, Color(0xFFE2E8F0)) else null
        OverlaySurfaceStyle.FROSTED_LIGHT -> BorderStroke(1.dp, Color.White.copy(alpha = 0.65f))
        OverlaySurfaceStyle.FULL_GLASS -> BorderStroke(1.dp, Color.White.copy(alpha = 0.52f))
        OverlaySurfaceStyle.FROSTED_DARK -> BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
        OverlaySurfaceStyle.MATTE_DARK -> BorderStroke(1.dp, Color(0xFF2E2E34))
    }
    val shadowElevation = when (surfaceStyle) {
        OverlaySurfaceStyle.MATTE_LIGHT,
        OverlaySurfaceStyle.MATTE_DARK -> if (isFloating) 8.dp else 4.dp
        OverlaySurfaceStyle.FROSTED_LIGHT,
        OverlaySurfaceStyle.FULL_GLASS,
        OverlaySurfaceStyle.FROSTED_DARK -> 0.dp
    }
    val isDarkContainer = surfaceStyle == OverlaySurfaceStyle.FROSTED_DARK ||
        surfaceStyle == OverlaySurfaceStyle.MATTE_DARK

    // İkonlar ve ışık huzmesi daima uygulama tema rengini kullanır;
    // yalnızca bar koyu + tema çok koyuysa (Antrasit/Navy vb.) görünürlük için beyaza geçer.
    val iconAndBeamColor = if (isDarkContainer && themeColor.luminance() < 0.08f) {
        Color.White
    } else {
        themeColor
    }

    return NavBarResolvedColors(
        containerColor = containerColor,
        borderStroke = borderStroke,
        shadowElevation = shadowElevation,
        iconAndBeamColor = iconAndBeamColor,
        isDarkContainer = isDarkContainer
    )
}

@Composable
fun AppBottomNavigationBar(
    currentDestination: AppDestination,
    onDestinationSelected: (AppDestination) -> Unit,
    onSearchClick: () -> Unit = {},
    activeColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier,
    isPreview: Boolean = false
) {
    val visibleDestinations = AppDestination.entries.filter { destination ->
        when (destination) {
            AppDestination.HOME -> ElementVisibilityManager.showNavHome
            AppDestination.RECORDS -> ElementVisibilityManager.showNavRecords
            AppDestination.HATIM -> ElementVisibilityManager.showNavHatim
            AppDestination.SEARCH -> ElementVisibilityManager.showNavSearch
            AppDestination.SETTINGS -> ElementVisibilityManager.showNavSettings
        }
    }

    if (visibleDestinations.isEmpty()) {
        return
    }

    val barHeight = ElementVisibilityManager.navBarHeightDp.dp
    val iconSize = when (ElementVisibilityManager.navBarHeightDp) {
        46 -> 20.dp
        50 -> 22.dp
        else -> 24.dp
    }
    val rippleRadius = when (ElementVisibilityManager.navBarHeightDp) {
        46 -> 18.dp
        50 -> 21.dp
        else -> 24.dp
    }

    val showTopIndicator = ElementVisibilityManager.navBarStyle == "spotlight"
    val showSpotlightCone = ElementVisibilityManager.showNavSpotlightBeam
    val isFloating = ElementVisibilityManager.navBarShape == "floating"
    val resolvedColors = resolveNavBarColors(
        themeColor = activeColor,
        barColorId = ElementVisibilityManager.navBarColorId,
        isFloating = isFloating
    )

    val activeIndexRaw = visibleDestinations.indexOf(currentDestination)
    val activeIndex = if (activeIndexRaw >= 0) activeIndexRaw else 0
    val animatedSlotIndex by animateFloatAsState(
        targetValue = activeIndex.toFloat(),
        animationSpec = spring(
            dampingRatio = 0.84f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "navSpotlightSlot"
    )

    val outerModifier = if (isFloating) {
        modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp)
    } else {
        modifier.fillMaxWidth()
    }

    Surface(
        modifier = outerModifier
            .height(barHeight)
            .let { if (isPreview) it else it.testTag("bottom_nav_bar") },
        color = resolvedColors.containerColor,
        shape = if (isFloating) RoundedCornerShape(18.dp) else RectangleShape,
        border = resolvedColors.borderStroke,
        shadowElevation = resolvedColors.shadowElevation
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
        ) {
            if ((showTopIndicator || showSpotlightCone) && visibleDestinations.isNotEmpty()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val slotWidth = size.width / visibleDestinations.size.toFloat()
                    val centerX = (animatedSlotIndex + 0.5f) * slotWidth
                    val indicatorWidth = (slotWidth * 0.42f).coerceIn(24.dp.toPx(), 42.dp.toPx())
                    val indicatorHeight = 3.dp.toPx()
                    val coneTopY = if (showTopIndicator) indicatorHeight else 0f
                    val topBeamHalf = indicatorWidth * 0.48f
                    val bottomBeamHalf = (slotWidth * 0.40f).coerceIn(topBeamHalf + 6.dp.toPx(), 44.dp.toPx())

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

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                visibleDestinations.forEach { destination ->
                    // Bir düğme seçildiğinde diğer ikonlar asla soluklaşmaz (%100 net tema rengi)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(
                                    bounded = false,
                                    radius = rippleRadius,
                                    color = resolvedColors.iconAndBeamColor.copy(alpha = 0.25f)
                                ),
                                onClick = {
                                    if (destination == AppDestination.SEARCH && !isPreview) {
                                        onSearchClick()
                                    } else {
                                        onDestinationSelected(destination)
                                    }
                                }
                            )
                            .let { if (isPreview) it else it.testTag(destination.testTag) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = destination.icon,
                            contentDescription = destination.label,
                            tint = resolvedColors.iconAndBeamColor,
                            modifier = Modifier.size(iconSize)
                        )
                    }
                }
            }
        }
    }
}
```

---

## 3. `app/src/main/java/com/example/ui/screens/NavBarSettingsSection.kt` (Yeni Dosya)

```kotlin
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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

    val isDarkPreviewBackdrop = ElementVisibilityManager.navBarColorId == OverlaySurfaceStyle.FROSTED_LIGHT.key ||
        ElementVisibilityManager.navBarColorId == OverlaySurfaceStyle.FULL_GLASS.key ||
        ElementVisibilityManager.navBarColorId == OverlaySurfaceStyle.FROSTED_DARK.key

    val previewBackdropBrush = remember(primaryColor, isDarkPreviewBackdrop) {
        if (isDarkPreviewBackdrop) {
            Brush.horizontalGradient(
                colors = listOf(
                    lerp(Color(0xFF475569), primaryColor, 0.25f),
                    lerp(Color(0xFF64748B), primaryColor, 0.35f),
                    lerp(Color(0xFF334155), primaryColor, 0.20f)
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFCBD5E1).copy(alpha = 0.72f),
                    Color(0xFF94A3B8).copy(alpha = 0.62f)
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
                    modifier = Modifier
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

        // 6. Görünür Öğeler (5 Sekme) — Boşluksuz ve etiketsiz birebir bar önizlemesi görünümünde göster/gizle çubuğu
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
                    title = "Kayıtlar",
                    icon = Icons.Default.Bookmark,
                    isVisible = ElementVisibilityManager.showNavRecords,
                    testTag = "nav_toggle_card_records",
                    onToggle = { ElementVisibilityManager.setNavRecordsVisible(context, !ElementVisibilityManager.showNavRecords) }
                ),
                NavToggleSlotItem(
                    destination = AppDestination.HATIM,
                    title = "Hatim",
                    icon = Icons.Default.CheckCircle,
                    isVisible = ElementVisibilityManager.showNavHatim,
                    testTag = "nav_toggle_card_hatim",
                    onToggle = { ElementVisibilityManager.setNavHatimVisible(context, !ElementVisibilityManager.showNavHatim) }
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
                    primaryColor = primaryColor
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
    primaryColor: Color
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
        isFloating = isFloating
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
```

---

## 4. Ayarlar Sayfası Bağlantıları

### A) `app/src/main/java/com/example/ui/screens/SettingsScreen.kt`
`defaultSettingCategories` içinde `"quick_access"` öğesinin hemen altına ekleyin (`import androidx.compose.material.icons.filled.SpaceDashboard` gerekir):
```kotlin
    SettingCategory(
        id = "nav_bar",
        title = "Navigasyon Barı",
        icon = Icons.Filled.SpaceDashboard
    ),
```

### B) `app/src/main/java/com/example/ui/screens/SettingDetailScreen.kt`
`when (category.id)` içine ekleyin:
```kotlin
                "nav_bar" -> {
                    item {
                        NavBarSettingsContent(
                            primaryColor = primaryColor
                        )
                    }
                }
```

### C) `app/src/main/java/com/example/ui/screens/SettingAppearanceSection.kt`
`NavBarModeSelectorRow` fonksiyonunun `internal fun NavBarModeSelectorRow(...)` görünürlüğünde olduğundan emin olun (aksi halde `NavBarSettingsSection.kt` erişemez).

### D) `app/src/main/java/com/example/ui/screens/SettingFontsAndPageSection.kt`
Önceden burada duran `"Navigasyon Barı Modları"` ve `"Navigasyon Barı Öğeleri"` bölümlerini kaldırın (yeni `NavBarSettingsSection.kt` devraldı).

---

## 5. `MainActivity.kt` & Ekranlarda Beyaz Perdeyi Kaldırma ve Kart Boyutunu Sabitleme

### A) `app/src/main/java/com/example/MainActivity.kt`
1. `bottomNavOverlayHeight` hesaplayın ve `Scaffold` `bottomBar` parametresini + `innerPadding.calculateBottomPadding()` kırpmasını kaldırın:
```kotlin
    val bottomNavOverlayHeight = if (isBottomBarVisible) {
        ElementVisibilityManager.navBarHeightDp.dp +
            if (ElementVisibilityManager.navBarShape == "floating") 8.dp else 0.dp
    } else {
        0.dp
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { _ ->
            androidx.compose.runtime.CompositionLocalProvider(
                com.example.ui.components.LocalBottomNavOverlayHeight provides bottomNavOverlayHeight
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // ... mevcut ekran içeriği (alt padding verilmeden fillMaxSize()) ...
                }
            }
        }

        // ... AppTopBar (zIndex(100f)) ...

        if (isBottomBarVisible) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .zIndex(99f)
            ) {
                AppBottomNavigationBar(
                    currentDestination = currentDestination,
                    activeColor = currentThemeColor,
                    onDestinationSelected = { /* ... */ },
                    onSearchClick = { /* ... */ }
                )
            }
        }
    }
```

### B) Full Kart (`VerticalPager`) Ekranları — Orijinal Boyutu 0 dp Farkla Koruma
Aşağıdaki 3 dosyanın `VerticalPager` bloğunda `bottomNavInset = LocalBottomNavOverlayHeight.current` okuyup `contentPadding.bottom` değerini güncelleyin:
- **`HomeScreen.kt`**:
  `contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = topBarEstimatedHeight + 4.dp, bottom = 12.dp + bottomNavInset)`
- **`CategoryDetailScreen.kt`**:
  `contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = topBarEstimatedHeight + 4.dp, bottom = 12.dp + bottomNavInset)`
- **`UnifiedSearchResultsScreen.kt`**:
  `contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = topBarEstimatedHeight + 4.dp, bottom = 12.dp + bottomNavInset)`

*(Böylece kart yüksekliği birebir eski boyutunda kalır, aşağı sarkmaz; ancak `VerticalPager` tüm ekran boyunda olduğu için kart geçişleri ve sıradaki kart saydam barın arkasından beyaz perde olmadan akar.)*

### C) Listeler ve FAB Alt Boşlukları (`+ LocalBottomNavOverlayHeight.current`)
Aşağıdaki kaydırılabilir listelerde ve FAB'da son öğe/buton alt barın altında kalmasın diye `+ bottomNavInset` ekleyin:
- **`HomeScreen.kt` (16:9 listesi)**: `bottom = 80.dp + bottomNavInset`
- **`UnifiedSearchResultsScreen.kt` (16:9 listesi)**: `bottom = 80.dp + bottomNavInset`
- **`CategoryDetailScreen.kt`**:
  - Alt kategoriler `LazyColumn`: `bottom = 24.dp + bottomNavInset`
  - 16:9 `LazyColumn`: `bottom = 90.dp + bottomNavInset`
  - Boş durum `Column`: `bottom = 80.dp + bottomNavInset`
  - Sağ alt `+` FAB (`add_zikir_fab`): `.padding(end = 24.dp, bottom = 24.dp + bottomNavInset)`
- **`CategoryScreens.kt`**: `CategoryListScreen` `bottom = 24.dp + bottomNavInset`, `AddCategoryScreen` `bottom = 60.dp + bottomNavInset`
- **`HatimTrackerDialog.kt`**: `LazyColumn` embedded alt boşluk `if (embeddedInMainNav) 24.dp + bottomNavInset else navBarBottomPadding + 32.dp`
- **`SettingsScreen.kt` & `SettingDetailScreen.kt`**: `LazyColumn` `contentPadding` `bottom = 24.dp + bottomNavInset`
