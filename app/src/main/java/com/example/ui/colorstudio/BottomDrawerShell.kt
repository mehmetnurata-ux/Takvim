package com.example.ui.colorstudio

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class DrawerTabItem(
    val id: String,
    val label: String,
    val weight: Float = 1f
)

/**
 * Bir `Box(Modifier.fillMaxSize())` içinde çağrılmalıdır (BoxScope extension).
 * Aktif sekme null iken kapalıdır; bir sekme id'si verildiğinde alttan GPU ile kayarak açılır.
 */
@Composable
fun BoxScope.BottomDrawerShell(
    activeTabId: String?,
    tabs: List<DrawerTabItem>,
    onSelectTab: (String) -> Unit,
    onClose: () -> Unit,
    themeColor: Color,
    drawerStyle: String = "mat_acik",
    isNavBarVisible: Boolean = false,
    navBarHeightDp: Dp = 54.dp,
    minContentHeight: Dp = 180.dp,
    maxContentHeight: Dp = 265.dp,
    fontFamily: FontFamily = FontFamily.Default,
    onDrawerHeightChanged: (Float) -> Unit = {},
    modifier: Modifier = Modifier,
    content: @Composable (renderedTabId: String, palette: DrawerPalette) -> Unit
) {
    var lastRenderedTab by remember { mutableStateOf<String?>(null) }
    var activeDrawerHeightPx by remember { mutableFloatStateOf(0f) }
    val drawerAnim = remember { Animatable(0f) }

    BackHandler(enabled = activeTabId != null) {
        onClose()
    }

    LaunchedEffect(activeTabId) {
        if (activeTabId != null) {
            lastRenderedTab = activeTabId
            if (drawerAnim.value < 0.01f) {
                withFrameNanos { }
                drawerAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                )
            } else if (drawerAnim.value < 1f) {
                drawerAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
                )
            }
        } else {
            if (lastRenderedTab != null) {
                drawerAnim.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing)
                )
                lastRenderedTab = null
                activeDrawerHeightPx = 0f
                onDrawerHeightChanged(0f)
            }
        }
    }

    val renderedTab = activeTabId ?: lastRenderedTab ?: return
    val palette = remember(drawerStyle, themeColor) { getDrawerPalette(drawerStyle, themeColor) }
    val tamCamHighlightBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.20f),
                Color.White.copy(alpha = 0.05f),
                Color.Transparent
            )
        )
    }

    val systemNavBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val imeBottom = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    val isImeVisible = imeBottom > 0.dp
    // Alt araç çubuğu navigationBarsPadding() + imePadding() kullandığından çekmece tam üstüne oturur.
    val navBarBottomOffset = if (isNavBarVisible) navBarHeightDp + systemNavBarBottom else 0.dp
    val imeWithBarOffset = if (isNavBarVisible && isImeVisible) navBarHeightDp + imeBottom else imeBottom
    val effectiveDrawerBottomOffset = maxOf(navBarBottomOffset, imeWithBarOffset)
    val drawerContentBottomInset = if (isNavBarVisible || isImeVisible) 0.dp else systemNavBarBottom
    val drawerBottomContentPadding = if (isImeVisible) 2.dp else (10.dp + drawerContentBottomInset)

    Box(
        modifier = modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = effectiveDrawerBottomOffset)
            .clipToBounds()
            .padding(top = 24.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    val h = size.height
                    val progress = drawerAnim.value
                    translationY = if (h > 0f) (1f - progress) * h else 10_000f
                    alpha = if (h > 0f && progress > 0f) 1f else 0f
                }
                .onSizeChanged {
                    activeDrawerHeightPx = it.height.toFloat()
                    onDrawerHeightChanged(activeDrawerHeightPx * drawerAnim.value)
                }
                .shadow(palette.drawerShadow, RectangleShape, clip = false)
                .background(palette.drawerBg, RectangleShape)
                .then(
                    if (drawerStyle == "tam_cam") {
                        Modifier.background(tamCamHighlightBrush, RectangleShape)
                    } else {
                        Modifier
                    }
                )
                .drawBehind {
                    val stroke = 1.dp.toPx()
                    drawLine(
                        color = palette.drawerBorder,
                        start = Offset(0f, stroke * 0.5f),
                        end = Offset(size.width, stroke * 0.5f),
                        strokeWidth = stroke
                    )
                }
                .pointerInput(Unit) {
                    detectTapGestures { }
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, top = 8.dp)
            ) {
                // Çekmece Tutamağı (Drag Handle)
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(36.dp)
                        .height(4.dp)
                        .background(palette.dragHandleColor, CircleShape)
                )

                Spacer(modifier = Modifier.height(6.dp))

                DrawerTabRow(
                    renderedTabId = renderedTab,
                    tabs = tabs,
                    palette = palette,
                    onSelectTab = onSelectTab,
                    onClose = onClose,
                    fontFamily = fontFamily
                )

                @OptIn(ExperimentalFoundationApi::class)
                CompositionLocalProvider(
                    LocalDrawerBottomPadding provides drawerBottomContentPadding,
                    LocalOverscrollConfiguration provides null,
                    LocalMinimumInteractiveComponentSize provides 0.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(
                                min = minContentHeight + drawerBottomContentPadding,
                                max = maxContentHeight + drawerBottomContentPadding
                            )
                    ) {
                        content(renderedTab, palette)
                    }
                }
            }
        }
    }
}

@Composable
fun DrawerTabRow(
    renderedTabId: String,
    tabs: List<DrawerTabItem>,
    palette: DrawerPalette,
    onSelectTab: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    fontFamily: FontFamily = FontFamily.Default
) {
    val isSixTabGroup = tabs.size >= 6
    val isFiveTabGroup = tabs.size == 5
    val isCompactWeightedRow = tabs.size in 4..6 || isFiveTabGroup || isSixTabGroup

    val outerSpacing = when {
        isSixTabGroup -> 4.dp
        isFiveTabGroup -> 6.dp
        else -> 8.dp
    }
    val innerSpacing = when {
        isSixTabGroup -> 3.dp
        isFiveTabGroup -> 4.dp
        else -> 6.dp
    }
    val tabHeight = when {
        isSixTabGroup -> 28.dp
        isFiveTabGroup -> 30.dp
        else -> 32.dp
    }
    val tabHorizontalPad = when {
        isSixTabGroup -> 2.dp
        isFiveTabGroup -> 3.dp
        else -> 8.dp
    }
    val tabFontSize = when {
        isSixTabGroup -> 9.sp
        isFiveTabGroup -> 9.5.sp
        else -> 11.sp
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(outerSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .then(if (isCompactWeightedRow) Modifier else Modifier.horizontalScroll(rememberScrollState())),
            horizontalArrangement = Arrangement.spacedBy(innerSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val isSelected = renderedTabId == tab.id
                Surface(
                    onClick = { onSelectTab(tab.id) },
                    shape = RoundedCornerShape(7.dp),
                    color = if (isSelected) palette.selectedBtnBg else palette.neutralBtnBg,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) palette.selectedBtnBorder else palette.neutralBtnBorder
                    ),
                    modifier = Modifier
                        .then(if (isCompactWeightedRow) Modifier.weight(tab.weight) else Modifier)
                        .height(tabHeight)
                        .testTag("drawer_tab_${tab.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(horizontal = tabHorizontalPad),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            fontFamily = fontFamily,
                            fontSize = tabFontSize,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) palette.selectedBtnText else palette.neutralBtnText,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Kapat Butonu (X)
        Surface(
            onClick = onClose,
            shape = RoundedCornerShape(7.dp),
            color = palette.neutralBtnBg,
            border = BorderStroke(1.dp, palette.neutralBtnBorder),
            modifier = Modifier
                .size(tabHeight)
                .testTag("drawer_close_btn")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Kapat",
                    tint = palette.neutralBtnIconTint,
                    modifier = Modifier.size(if (isCompactWeightedRow) 15.dp else 16.dp)
                )
            }
        }
    }
}
