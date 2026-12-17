# Navigasyon Barı Dinamik Zemin & İkon Kontrast Sistemi — Entegrasyon Reçetesi

Bu doküman, saydam (`Tam Cam`, `Buzlu Cam`, `Koyu Buzlu`) ve koyu (`Koyu`) navigasyon barı modlarında bar arkasındaki canlı kart/kapak rengine göre **ikonların, spot ışığı konisinin, üst göstergenin ve cam kenarlığın** otomatik olarak açık/koyu tona dönüşmesini sağlayan sistemin **birebir** kodlarını içerir.

> **Nasıl Çalışır?**
> 1. `MainActivity` (ve `CategoryDetailScreen`) aktif Full Tuval kartının veya kapak görselinin alt zemin rengini komşu kartla `lerp` ederek anlık `bottomNavBackdropColor` olarak hesaplar.
> 2. `AppBottomNavigationBar`, barın kendi alfa değerini `compositeOver(containerColor, backdropColor)` ile bu zeminle harmanlar ve ortaya çıkan gerçek yüzeyin parlaklığını (`luminance`) + tema rengiyle WCAG kontrastını (`contrastRatio`) ölçer.
> 3. Mat Beyaz (`mat_acik`) zeminde seçili tema rengini korur; saydam/koyu modlarda tema renginin kontrastı `3.0f` altındaysa `animateColorAsState` ile koyu zeminde net beyaza (`Color.White`), açık zeminde koyu renge (`OnSurfaceLight`) yumuşakça geçer.

---

## 1. Yüzey Stili Enum Tanımı (`OverlaySurfaceStyle`)
**Dosya:** `ui/quickaccess/QuickAccessModuleState.kt` (veya ortak enum dosyası)

```kotlin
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
```

---

## 2. `AppBottomNavigationBar.kt` (Birebir Tam Dosya)
**Dosya:** `ui/components/AppBottomNavigationBar.kt`

```kotlin
package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import com.example.ui.theme.OnSurfaceLight
import com.example.ui.theme.PureWhite

val LocalBottomNavOverlayHeight = compositionLocalOf { 0.dp }

internal data class NavBarResolvedColors(
    val containerColor: Color,
    val borderStroke: BorderStroke?,
    val shadowElevation: Dp,
    val iconAndBeamColor: Color,
    val isDarkContainer: Boolean
)

internal fun compositeOver(foreground: Color, background: Color): Color {
    val fgAlpha = foreground.alpha.coerceIn(0f, 1f)
    val invAlpha = 1f - fgAlpha
    return Color(
        red = foreground.red * fgAlpha + background.red * invAlpha,
        green = foreground.green * fgAlpha + background.green * invAlpha,
        blue = foreground.blue * fgAlpha + background.blue * invAlpha,
        alpha = 1f
    )
}

internal fun contrastRatio(c1: Color, c2: Color): Float {
    val l1 = c1.luminance()
    val l2 = c2.luminance()
    val lighter = maxOf(l1, l2)
    val darker = minOf(l1, l2)
    return (lighter + 0.05f) / (darker + 0.05f)
}

internal fun resolveNavBarSurfaceStyle(barColorId: String): OverlaySurfaceStyle {
    return OverlaySurfaceStyle.entries.firstOrNull { it.key == barColorId }
        ?: OverlaySurfaceStyle.MATTE_LIGHT
}

internal fun resolveNavBarColors(
    themeColor: Color,
    barColorId: String,
    isFloating: Boolean,
    backdropColor: Color = PureWhite
): NavBarResolvedColors {
    val surfaceStyle = resolveNavBarSurfaceStyle(barColorId)
    val containerColor = when (surfaceStyle) {
        OverlaySurfaceStyle.MATTE_LIGHT -> NavBackgroundWhite
        OverlaySurfaceStyle.FROSTED_LIGHT -> Color.White.copy(alpha = 0.38f)
        OverlaySurfaceStyle.FULL_GLASS -> Color(0xFF0F172A).copy(alpha = 0.30f)
        OverlaySurfaceStyle.FROSTED_DARK -> Color(0xFF0F172A).copy(alpha = 0.82f)
        OverlaySurfaceStyle.MATTE_DARK -> Color(0xFF121214)
    }

    // Saydam bar modlarında (Buzlu Açık / Tam Cam / Buzlu Koyu) arkadaki gerçek zeminle harmanlanan
    // bileşik yüzey parlaklığını hesapla; mat modlarda alpha 1.0 olduğu için doğrudan containerColor alınır.
    val effectiveSurface = compositeOver(containerColor, backdropColor)
    val effectiveLuminance = effectiveSurface.luminance()
    val isDarkSurface = effectiveLuminance < 0.36f

    val borderStroke = when (surfaceStyle) {
        OverlaySurfaceStyle.MATTE_LIGHT -> if (isFloating) BorderStroke(1.dp, Color(0xFFE2E8F0)) else null
        OverlaySurfaceStyle.FROSTED_LIGHT -> BorderStroke(
            1.dp,
            if (isDarkSurface) Color.White.copy(alpha = 0.55f) else Color(0xFF0F172A).copy(alpha = 0.14f)
        )
        OverlaySurfaceStyle.FULL_GLASS -> BorderStroke(
            1.dp,
            if (isDarkSurface) Color.White.copy(alpha = 0.52f) else Color(0xFF0F172A).copy(alpha = 0.18f)
        )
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

    // Dinamik kontrast:
    // - Mat Beyaz zeminde kullanıcının seçtiği tema rengini koru (yalnızca beyaza yakın tonlarda koyuya çek).
    // - Saydam veya koyu zeminlerde tema renginin arka planla kontrastı yetersizse
    //   koyu zeminde net beyaza (Color.White), açık zeminde net koyu renge (OnSurfaceLight) geç.
    val themeContrast = contrastRatio(themeColor, effectiveSurface)
    val iconAndBeamColor = when (surfaceStyle) {
        OverlaySurfaceStyle.MATTE_LIGHT -> {
            if (themeContrast < 1.25f) OnSurfaceLight else themeColor
        }
        OverlaySurfaceStyle.FROSTED_LIGHT,
        OverlaySurfaceStyle.FULL_GLASS,
        OverlaySurfaceStyle.FROSTED_DARK,
        OverlaySurfaceStyle.MATTE_DARK -> {
            if (themeContrast >= 3.0f) {
                themeColor
            } else if (isDarkSurface) {
                Color.White
            } else {
                OnSurfaceLight
            }
        }
    }

    return NavBarResolvedColors(
        containerColor = containerColor,
        borderStroke = borderStroke,
        shadowElevation = shadowElevation,
        iconAndBeamColor = iconAndBeamColor,
        isDarkContainer = isDarkSurface
    )
}

@Composable
fun AppBottomNavigationBar(
    currentDestination: AppDestination,
    onDestinationSelected: (AppDestination) -> Unit,
    onSearchClick: () -> Unit = {},
    activeColor: Color = MaterialTheme.colorScheme.primary,
    backdropColor: Color = PureWhite,
    modifier: Modifier = Modifier,
    isPreview: Boolean = false
) {
    val visibleDestinations = AppDestination.entries.filter { destination ->
        when (destination) {
            AppDestination.HOME -> ElementVisibilityManager.showNavHome
            AppDestination.RECORDS -> ElementVisibilityManager.showNavRecords
            AppDestination.MEMORIZATION -> ElementVisibilityManager.showNavMemorization
            AppDestination.STATS -> ElementVisibilityManager.showNavStats
            AppDestination.HATIM -> false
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
        isFloating = isFloating,
        backdropColor = backdropColor
    )
    val animatedIconAndBeamColor by animateColorAsState(
        targetValue = resolvedColors.iconAndBeamColor,
        animationSpec = tween(durationMillis = 220),
        label = "navBarDynamicIconColor"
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
                                    0.0f to animatedIconAndBeamColor.copy(alpha = topAlpha),
                                    0.55f to animatedIconAndBeamColor.copy(alpha = midAlpha),
                                    1.0f to Color.Transparent
                                ),
                                startY = coneTopY,
                                endY = size.height
                            )
                        )
                    }

                    if (showTopIndicator) {
                        drawRoundRect(
                            color = animatedIconAndBeamColor,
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
                    // Bir düğme seçildiğinde diğer ikonlar asla soluklaşmaz (%100 net dinamik renk)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(
                                    bounded = false,
                                    radius = rippleRadius,
                                    color = animatedIconAndBeamColor.copy(alpha = 0.25f)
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
                            tint = animatedIconAndBeamColor,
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

## 3. `MainActivity.kt` — Canlı Alt Zemin Rengini (`bottomNavBackdropColor`) Hesaplama ve İletme
**Dosya:** `MainActivity.kt`

Full Tuval kartları kaydırılırken komşu kart rengiyle `lerp` yapılır; kartta kapak görseli varsa koyu karartma katmanı nedeniyle `Color(0xFF18202C)` zemin kabul edilir ve değer anlık olarak `AppBottomNavigationBar(..., backdropColor = bottomNavBackdropColor)` parametresine verilir:

```kotlin
var isCategoryDetailFullTuval by remember { mutableStateOf(false) }
var categoryDetailBackdropColor by remember { mutableStateOf<Color?>(null) }

val bottomNavOverlayHeight = if (effectiveBottomBarVisible) {
    ElementVisibilityManager.navBarHeightDp.dp +
        if (ElementVisibilityManager.navBarShape == "floating") 8.dp else 0.dp
} else {
    0.dp
}

val currentHomePageIdx = homePagerState.currentPage.coerceIn(0, (filteredHomeCards.size - 1).coerceAtLeast(0))
val currentHomeCardColor = getCardBackgroundColor(
    index = currentHomePageIdx,
    isMixedColors = isMixedColors,
    cardColorId = selectedCardColorId
)
val currentHomeCardNum = filteredHomeCards.getOrNull(currentHomePageIdx)
val currentHomeHasCover = ElementVisibilityManager.showCustomCoverImages &&
    currentHomeCardNum != null &&
    ZikirDataStore.getData(currentHomeCardNum).coverImageUri != null
val effectiveHomePageColor = if (currentHomeHasCover) Color(0xFF18202C) else currentHomeCardColor

val homePageOffset = homePagerState.currentPageOffsetFraction
val neighborHomeIdx = if (homePageOffset >= 0f) {
    (currentHomePageIdx + 1).coerceAtMost((filteredHomeCards.size - 1).coerceAtLeast(0))
} else {
    (currentHomePageIdx - 1).coerceAtLeast(0)
}
val neighborHomeCardNum = filteredHomeCards.getOrNull(neighborHomeIdx)
val neighborHomeHasCover = ElementVisibilityManager.showCustomCoverImages &&
    neighborHomeCardNum != null &&
    ZikirDataStore.getData(neighborHomeCardNum).coverImageUri != null
val neighborHomeColor = if (neighborHomeHasCover) {
    Color(0xFF18202C)
} else {
    getCardBackgroundColor(
        index = neighborHomeIdx,
        isMixedColors = isMixedColors,
        cardColorId = selectedCardColorId
    )
}

val interpolatedHomeBackdropColor = androidx.compose.ui.graphics.lerp(
    effectiveHomePageColor,
    neighborHomeColor,
    kotlin.math.abs(homePageOffset).coerceIn(0f, 1f)
)

val bottomNavBackdropColor = when {
    isHomeEdgeToEdge -> interpolatedHomeBackdropColor
    isInCategoryDetail && isCategoryDetailFullTuval && categoryDetailBackdropColor != null ->
        categoryDetailBackdropColor!!
    else -> com.example.ui.theme.PureWhite
}

// Kök Box içinde:
CompositionLocalProvider(
    com.example.ui.components.LocalBottomNavOverlayHeight provides bottomNavOverlayHeight
) {
    // Sayfa içerikleri...
}

// Alt Navigasyon Barı çağrısı:
AppBottomNavigationBar(
    currentDestination = currentDestination,
    activeColor = currentThemeColor,
    backdropColor = bottomNavBackdropColor,
    onDestinationSelected = { /* ... */ },
    onSearchClick = { /* ... */ }
)
```

---

## 4. `CategoryDetailScreen.kt` — Alt Kategori Full Tuval Zemin Rengi İletimi
**Dosya:** `CategoryDetailScreen.kt`

Kayıtlarım / Ezberlerim / Kategori içi Full Tuval sayfalarında da dinamik dönüşüm çalışması için composable imzasına `onFullTuvalBackdropColorChange: (Color?) -> Unit = {}` eklenir:

```kotlin
val currentCatPageIndex = pagerState.currentPage.coerceIn(0, (filteredZikirs.size - 1).coerceAtLeast(0))
val currentCatCardColor = getCardBackgroundColor(
    index = currentCatPageIndex,
    isMixedColors = isMixedColors,
    cardColorId = cardColorId
)
val currentCatZikir = filteredZikirs.getOrNull(currentCatPageIndex)
val currentCatHasCover = ElementVisibilityManager.showCustomCoverImages && currentCatZikir?.coverImageUri != null
val effectiveCatPageColor = if (currentCatHasCover) Color(0xFF18202C) else currentCatCardColor

val catPageOffset = pagerState.currentPageOffsetFraction
val catNeighborIndex = if (catPageOffset >= 0f) {
    (currentCatPageIndex + 1).coerceAtMost((filteredZikirs.size - 1).coerceAtLeast(0))
} else {
    (currentCatPageIndex - 1).coerceAtLeast(0)
}
val neighborCatZikir = filteredZikirs.getOrNull(catNeighborIndex)
val neighborCatHasCover = ElementVisibilityManager.showCustomCoverImages && neighborCatZikir?.coverImageUri != null
val neighborCatColor = if (neighborCatHasCover) {
    Color(0xFF18202C)
} else {
    getCardBackgroundColor(
        index = catNeighborIndex,
        isMixedColors = isMixedColors,
        cardColorId = cardColorId
    )
}
val interpolatedCatBackdropColor = androidx.compose.ui.graphics.lerp(
    effectiveCatPageColor,
    neighborCatColor,
    kotlin.math.abs(catPageOffset).coerceIn(0f, 1f)
)

LaunchedEffect(reportFullTuvalEdgeToEdge, interpolatedCatBackdropColor) {
    onFullTuvalBackdropColorChange(if (reportFullTuvalEdgeToEdge) interpolatedCatBackdropColor else null)
}
```

`MainActivity.kt` içinden `CategoryDetailScreen` çağrılırken:
```kotlin
onFullTuvalActiveChange = { isCategoryDetailFullTuval = it },
onFullTuvalBackdropColorChange = { categoryDetailBackdropColor = it }
```

---

## 5. `NavBarSettingsSection.kt` — Ayarlar Ekranı Canlı Önizlemede Açık/Koyu Zemin Testi & 5 Yüzey Stili
**Dosya:** `ui/screens/NavBarSettingsSection.kt`

Ayarlar > Navigasyon Barı sayfasındaki **Canlı Önizleme** kutusu hem açık hem koyu zemindeki dinamik ikon dönüşümünü anlık test edebilmek için **Açık Zemin / Koyu Zemin** düğmesini içerir:

```kotlin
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

// Canlı Önizleme Başlık Satırı Sağ Tarafı (Açık Zemin / Koyu Zemin Düğmesi):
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

// Canlı Önizleme Kutusu:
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
```

> **Not:** `NavBarItemsToggleStrip` bileşenine de `backdropColor = previewBackdropColor` parametresi iletilerek 6 sekme göster/gizle önizleme şeridinin de zemin rengine göre dinamik uyum sağlaması garantilenir.
