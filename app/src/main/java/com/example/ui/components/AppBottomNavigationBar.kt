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
