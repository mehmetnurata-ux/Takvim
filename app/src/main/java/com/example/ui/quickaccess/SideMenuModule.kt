package com.example.ui.quickaccess

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun FloatingSideMenu(
    items: List<SideMenuItem>,
    hiddenItemIds: Set<String>,
    isExpanded: Boolean,
    onExpandChange: (Boolean) -> Unit,
    onItemClick: (SideMenuItem) -> Unit,
    themeColor: Color,
    modifier: Modifier = Modifier,
    headerTitle: String = "Bölümler",
    size: SideMenuSize = SideMenuSize.SMALL,
    style: OverlaySurfaceStyle = OverlaySurfaceStyle.FROSTED_DARK,
    fontFamily: FontFamily = FontFamily.Default,
    collapseOnItemClick: Boolean = true,
    expandedSafePadding: PaddingValues = PaddingValues(top = 64.dp, bottom = 68.dp),
    isOnLeftSide: Boolean = false,
    onSideChange: (Boolean) -> Unit = {},
    showHandle: Boolean = true,
    autoHideOnEdge: Boolean = true,
    pauseAutoHide: Boolean = false,
    autoHideDelayMs: Long = 5_000L,
    preferEdgeStrip: Boolean = false,
    topActions: List<SideMenuItem> = emptyList(),
    onTopActionClick: (SideMenuItem) -> Unit = {},
    customOrderIds: List<String> = emptyList()
) {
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

    BackHandler(enabled = isExpanded) {
        onExpandChange(false)
    }

    var verticalOffsetPx by remember { mutableFloatStateOf(0f) }
    var resolvedIsOnLeft by remember(isOnLeftSide) { mutableStateOf(isOnLeftSide) }
    var isEdgeCollapsed by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }
    var interactionTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(
        isExpanded,
        isDragging,
        showHandle,
        autoHideOnEdge,
        preferEdgeStrip,
        pauseAutoHide,
        autoHideDelayMs,
        interactionTick
    ) {
        if (!showHandle || isExpanded) {
            if (isEdgeCollapsed) isEdgeCollapsed = false
            return@LaunchedEffect
        }
        if (preferEdgeStrip) {
            if (!isDragging && !isEdgeCollapsed) {
                isEdgeCollapsed = true
            }
            return@LaunchedEffect
        }
        if (!autoHideOnEdge) {
            if (isEdgeCollapsed) isEdgeCollapsed = false
            return@LaunchedEffect
        }
        if (!isEdgeCollapsed && !isDragging && !pauseAutoHide) {
            delay(autoHideDelayMs)
            isEdgeCollapsed = true
        }
    }

    val handleSize = when (size) {
        SideMenuSize.MEDIUM -> 52.dp
        SideMenuSize.LARGE -> 58.dp
        SideMenuSize.SMALL -> 46.dp
    }
    val handleIconSize = when (size) {
        SideMenuSize.MEDIUM -> 27.dp
        SideMenuSize.LARGE -> 30.dp
        SideMenuSize.SMALL -> 24.dp
    }
    val panelWidth = when (size) {
        SideMenuSize.MEDIUM -> 160.dp
        SideMenuSize.LARGE -> 184.dp
        SideMenuSize.SMALL -> 138.dp
    }
    val tileHeight = when (size) {
        SideMenuSize.MEDIUM -> 36.dp
        SideMenuSize.LARGE -> 42.dp
        SideMenuSize.SMALL -> 30.dp
    }
    val tileFontSize = when (size) {
        SideMenuSize.MEDIUM -> 14.sp
        SideMenuSize.LARGE -> 15.sp
        SideMenuSize.SMALL -> 13.5.sp
    }
    val tileIconSize = when (size) {
        SideMenuSize.MEDIUM -> 17.dp
        SideMenuSize.LARGE -> 19.dp
        SideMenuSize.SMALL -> 15.5.dp
    }

    val density = LocalDensity.current

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val maxW = with(density) { maxWidth.toPx() }
        val maxH = with(density) { maxHeight.toPx() }

        if (!isExpanded) {
            if (!showHandle) return@BoxWithConstraints
            val handleBg = when (style) {
                OverlaySurfaceStyle.MATTE_DARK -> Color(0xFF141416)
                OverlaySurfaceStyle.MATTE_LIGHT -> Color.White
                OverlaySurfaceStyle.FROSTED_LIGHT -> Color.White.copy(alpha = 0.65f)
                OverlaySurfaceStyle.FULL_GLASS -> Color(0xFF0F172A).copy(alpha = 0.34f)
                OverlaySurfaceStyle.FROSTED_DARK -> Color(0xFF0F172A).copy(alpha = 0.88f)
            }
            val handleBorder = if (style == OverlaySurfaceStyle.FULL_GLASS) {
                BorderStroke(1.dp, Color.White.copy(alpha = 0.65f))
            } else null
            val handleIconColor = when (style) {
                OverlaySurfaceStyle.MATTE_LIGHT, OverlaySurfaceStyle.FROSTED_LIGHT -> Color(0xFF0F172A)
                else -> Color.White
            }

            val edgeMarginY = with(density) { 12.dp.toPx() }

            val handleTouchW = handleSize + 18.dp
            val handleTouchH = handleSize + 30.dp
            val handleTouchWPx = with(density) { handleTouchW.toPx() }
            val handleTouchHPx = with(density) { handleTouchH.toPx() }
            val maxHandleX = (maxW - handleTouchWPx).coerceAtLeast(0f)
            val centerBaseY = ((maxH - handleTouchHPx) / 2f).coerceAtLeast(0f)
            val minHandleY = edgeMarginY.coerceAtMost(centerBaseY)
            val maxHandleY = (maxH - handleTouchHPx - minHandleY).coerceAtLeast(minHandleY)

            val restX = if (resolvedIsOnLeft) 0f else maxHandleX
            val restY = (centerBaseY + verticalOffsetPx).coerceIn(minHandleY, maxHandleY)

            var isHandleDragging by remember { mutableStateOf(false) }
            var dragLiveX by remember { mutableFloatStateOf(restX) }
            var dragLiveY by remember { mutableFloatStateOf(restY) }

            val latestMaxW by rememberUpdatedState(maxW)
            val latestMaxHandleX by rememberUpdatedState(maxHandleX)
            val latestHandleTouchWPx by rememberUpdatedState(handleTouchWPx)
            val latestCenterBaseY by rememberUpdatedState(centerBaseY)
            val latestMinHandleY by rememberUpdatedState(minHandleY)
            val latestMaxHandleY by rememberUpdatedState(maxHandleY)
            val latestRestX by rememberUpdatedState(restX)
            val latestRestY by rememberUpdatedState(restY)
            val latestOnSideChange by rememberUpdatedState(onSideChange)

            // 1. NORMAL DAİRE TUTAMAÇ (ilk 5 saniye veya ayar kapalıyken)
            AnimatedVisibility(
                visible = !preferEdgeStrip && (!autoHideOnEdge || !isEdgeCollapsed),
                enter = fadeIn() + slideInHorizontally { w -> if (resolvedIsOnLeft) -w else w },
                exit = fadeOut() + slideOutHorizontally { w -> if (resolvedIsOnLeft) -w else w },
                modifier = Modifier.offset {
                    val displayX = if (isHandleDragging) dragLiveX else restX
                    val displayY = if (isHandleDragging) dragLiveY else restY
                    IntOffset(displayX.roundToInt(), displayY.roundToInt())
                }
            ) {
                Box(
                    modifier = Modifier
                        .size(width = handleTouchW, height = handleTouchH)
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = {
                                    isDragging = true
                                    isHandleDragging = true
                                    dragLiveX = latestRestX
                                    dragLiveY = latestRestY
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    dragLiveX = (dragLiveX + dragAmount.x).coerceIn(0f, latestMaxHandleX)
                                    dragLiveY = (dragLiveY + dragAmount.y).coerceIn(latestMinHandleY, latestMaxHandleY)
                                },
                                onDragEnd = {
                                    isHandleDragging = false
                                    isDragging = false
                                    val handleCenterX = dragLiveX + latestHandleTouchWPx / 2f
                                    val targetLeft = handleCenterX < latestMaxW / 2f
                                    verticalOffsetPx = dragLiveY - latestCenterBaseY
                                    if (resolvedIsOnLeft != targetLeft) {
                                        resolvedIsOnLeft = targetLeft
                                    }
                                    latestOnSideChange(targetLeft)
                                    interactionTick++
                                },
                                onDragCancel = {
                                    isHandleDragging = false
                                    isDragging = false
                                    interactionTick++
                                }
                            )
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onExpandChange(true) }
                        )
                        .testTag("floating_side_menu_handle"),
                    contentAlignment = if (resolvedIsOnLeft) Alignment.CenterStart else Alignment.CenterEnd
                ) {
                    Surface(
                        onClick = { onExpandChange(true) },
                        shape = CircleShape,
                        color = handleBg,
                        border = handleBorder,
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .padding(
                                start = if (resolvedIsOnLeft) 6.dp else 0.dp,
                                end = if (resolvedIsOnLeft) 0.dp else 6.dp
                            )
                            .size(handleSize)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(
                                    if (style == OverlaySurfaceStyle.FULL_GLASS) {
                                        Modifier.background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color.White.copy(alpha = 0.28f),
                                                    Color.White.copy(alpha = 0.04f)
                                                )
                                            )
                                        )
                                    } else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (resolvedIsOnLeft) {
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight
                                } else {
                                    Icons.AutoMirrored.Filled.KeyboardArrowLeft
                                },
                                contentDescription = headerTitle,
                                tint = handleIconColor,
                                modifier = Modifier.size(handleIconSize)
                            )
                        }
                    }
                }
            }

            // 2. KENAR MODUNDA 5 SN SONRA GÖRÜNEN YAYLI İNCE TUTAMAÇ (Yazıyı kapatmaz)
            val edgeHitW = 52.dp
            val edgeHitH = 88.dp
            val edgeHitWPx = with(density) { edgeHitW.toPx() }
            val edgeHitHPx = with(density) { edgeHitH.toPx() }
            val maxEdgeX = (maxW - edgeHitWPx).coerceAtLeast(0f)
            val edgeCenterBaseY = ((maxH - edgeHitHPx) / 2f).coerceAtLeast(0f)
            val minEdgeY = edgeMarginY.coerceAtMost(edgeCenterBaseY)
            val maxEdgeY = (maxH - edgeHitHPx - minEdgeY).coerceAtLeast(minEdgeY)

            val restEdgeX = if (resolvedIsOnLeft) 0f else maxEdgeX
            val restEdgeY = (edgeCenterBaseY + verticalOffsetPx).coerceIn(minEdgeY, maxEdgeY)

            var isEdgeDragging by remember { mutableStateOf(false) }
            var edgeDragLiveX by remember { mutableFloatStateOf(restEdgeX) }
            var edgeDragLiveY by remember { mutableFloatStateOf(restEdgeY) }

            val latestMaxEdgeX by rememberUpdatedState(maxEdgeX)
            val latestEdgeHitWPx by rememberUpdatedState(edgeHitWPx)
            val latestEdgeCenterBaseY by rememberUpdatedState(edgeCenterBaseY)
            val latestMinEdgeY by rememberUpdatedState(minEdgeY)
            val latestMaxEdgeY by rememberUpdatedState(maxEdgeY)
            val latestRestEdgeX by rememberUpdatedState(restEdgeX)
            val latestRestEdgeY by rememberUpdatedState(restEdgeY)
            val latestOnExpandChange by rememberUpdatedState(onExpandChange)
            val view = LocalView.current
            val haptic = LocalHapticFeedback.current
            val viewConfig = LocalViewConfiguration.current

            AnimatedVisibility(
                visible = (autoHideOnEdge || preferEdgeStrip) && isEdgeCollapsed,
                enter = fadeIn() + slideInHorizontally { w -> if (resolvedIsOnLeft) -w else w },
                exit = fadeOut() + slideOutHorizontally { w -> if (resolvedIsOnLeft) -w else w },
                modifier = Modifier.offset {
                    val displayX = if (isEdgeDragging) edgeDragLiveX else restEdgeX
                    val displayY = if (isEdgeDragging) edgeDragLiveY else restEdgeY
                    IntOffset(displayX.roundToInt(), displayY.roundToInt())
                }
            ) {
                Box(
                    modifier = Modifier
                        .size(width = edgeHitW, height = edgeHitH)
                        .testTag("floating_side_menu_edge_handle")
                        .semantics {
                            onClick(label = headerTitle) {
                                com.example.util.AppHaptics.performClick(view, haptic)
                                latestOnExpandChange(true)
                                true
                            }
                        }
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val downPos = down.position
                                val pointerId = down.id
                                var draggedPastSlop = false

                                while (true) {
                                    val event = awaitPointerEvent()
                                    if (event.changes.count { it.pressed } > 1) {
                                        if (draggedPastSlop) {
                                            isEdgeDragging = false
                                            isDragging = false
                                            interactionTick++
                                        }
                                        break
                                    }
                                    val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                                    if (!change.pressed) {
                                        if (draggedPastSlop) {
                                            isEdgeDragging = false
                                            isDragging = false
                                            val edgeCenterX = edgeDragLiveX + latestEdgeHitWPx / 2f
                                            val targetLeft = edgeCenterX < latestMaxW / 2f
                                            verticalOffsetPx = edgeDragLiveY - latestEdgeCenterBaseY
                                            if (resolvedIsOnLeft != targetLeft) {
                                                resolvedIsOnLeft = targetLeft
                                            }
                                            latestOnSideChange(targetLeft)
                                            isEdgeCollapsed = false
                                            interactionTick++
                                        } else {
                                            com.example.util.AppHaptics.performClick(view, haptic)
                                            latestOnExpandChange(true)
                                        }
                                        change.consume()
                                        break
                                    }

                                    val totalDx = change.position.x - downPos.x
                                    val totalDy = change.position.y - downPos.y
                                    if (!draggedPastSlop && hypot(totalDx, totalDy) > viewConfig.touchSlop) {
                                        draggedPastSlop = true
                                        isDragging = true
                                        isEdgeDragging = true
                                        edgeDragLiveX = latestRestEdgeX
                                        edgeDragLiveY = latestRestEdgeY
                                    }
                                    if (draggedPastSlop) {
                                        val delta = change.positionChange()
                                        change.consume()
                                        edgeDragLiveX = (edgeDragLiveX + delta.x).coerceIn(0f, latestMaxEdgeX)
                                        edgeDragLiveY = (edgeDragLiveY + delta.y).coerceIn(latestMinEdgeY, latestMaxEdgeY)
                                    }
                                }
                            }
                        },
                    contentAlignment = if (resolvedIsOnLeft) Alignment.CenterStart else Alignment.CenterEnd
                ) {
                    Canvas(
                        modifier = Modifier
                            .width(12.dp)
                            .height(56.dp)
                    ) {
                        val w = this.size.width
                        val h = this.size.height
                        val insetTopBottom = 4.dp.toPx()
                        val edgePad = 4.dp.toPx()
                        val lineX = if (resolvedIsOnLeft) edgePad else w - edgePad
                        val start = Offset(lineX, insetTopBottom)
                        val end = Offset(lineX, h - insetTopBottom)

                        drawLine(
                            color = Color.Black.copy(alpha = 0.22f),
                            start = start,
                            end = end,
                            strokeWidth = 5.4.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = themeColor.copy(alpha = 0.94f),
                            start = start,
                            end = end,
                            strokeWidth = 3.8.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color.White.copy(alpha = 0.28f),
                            start = Offset(lineX + if (resolvedIsOnLeft) 0.8.dp.toPx() else -0.8.dp.toPx(), insetTopBottom + 2.dp.toPx()),
                            end = Offset(lineX + if (resolvedIsOnLeft) 0.8.dp.toPx() else -0.8.dp.toPx(), h - insetTopBottom - 2.dp.toPx()),
                            strokeWidth = 1.0.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        } else {
            val containerBg = when (style) {
                OverlaySurfaceStyle.MATTE_DARK -> Color(0xFF121214)
                OverlaySurfaceStyle.MATTE_LIGHT -> Color.White
                OverlaySurfaceStyle.FROSTED_LIGHT -> Color.White.copy(alpha = 0.38f)
                OverlaySurfaceStyle.FULL_GLASS -> Color(0xFF0F172A).copy(alpha = 0.30f)
                OverlaySurfaceStyle.FROSTED_DARK -> Color(0xFF0F172A).copy(alpha = 0.82f)
            }
            val containerBorder = if (style == OverlaySurfaceStyle.FULL_GLASS) {
                BorderStroke(1.dp, Color.White.copy(alpha = 0.52f))
            } else null
            val headerTextColor = when (style) {
                OverlaySurfaceStyle.MATTE_LIGHT, OverlaySurfaceStyle.FROSTED_LIGHT -> Color(0xFF0F172A)
                else -> Color.White
            }

            val edgeAlignment = if (resolvedIsOnLeft) Alignment.CenterStart else Alignment.CenterEnd
            val panelShape = if (resolvedIsOnLeft) {
                RoundedCornerShape(
                    topStart = 0.dp,
                    bottomStart = 0.dp,
                    topEnd = 10.dp,
                    bottomEnd = 10.dp
                )
            } else {
                RoundedCornerShape(
                    topStart = 10.dp,
                    bottomStart = 10.dp,
                    topEnd = 0.dp,
                    bottomEnd = 0.dp
                )
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(expandedSafePadding),
                contentAlignment = edgeAlignment
            ) {
                val maxPanelHeight = maxHeight.coerceAtLeast(120.dp)

                Surface(
                    shape = panelShape,
                    color = containerBg,
                    border = containerBorder,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .width(panelWidth)
                        .heightIn(max = maxPanelHeight)
                        .pointerInput(Unit) {
                            detectTapGestures { /* Arkaya tıklama geçmesini engeller */ }
                        }
                        .testTag("floating_side_menu_panel")
                ) {
                    Column(
                        modifier = Modifier
                            .then(
                                if (style == OverlaySurfaceStyle.FULL_GLASS) {
                                    Modifier.background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.White.copy(alpha = 0.22f),
                                                Color.White.copy(alpha = 0.06f),
                                                Color.White.copy(alpha = 0.12f)
                                            )
                                        )
                                    )
                                } else Modifier
                            )
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 5.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onExpandChange(false) }
                                .padding(horizontal = 4.dp, vertical = 3.dp)
                                .testTag("floating_side_menu_header"),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = headerTitle,
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = headerTextColor
                            )
                        }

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

                        Surface(
                            onClick = { onExpandChange(false) },
                            shape = RoundedCornerShape(8.dp),
                            color = Color.Transparent,
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(tileHeight)
                                .testTag("floating_side_menu_hide_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (resolvedIsOnLeft) {
                                        Icons.AutoMirrored.Filled.KeyboardArrowLeft
                                    } else {
                                        Icons.AutoMirrored.Filled.KeyboardArrowRight
                                    },
                                    contentDescription = "Gizle",
                                    tint = headerTextColor,
                                    modifier = Modifier.size(tileIconSize)
                                )
                                Text(
                                    text = "Gizle",
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = tileFontSize,
                                    color = headerTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SideMenuTile(
    item: SideMenuItem,
    themeColor: Color,
    style: OverlaySurfaceStyle,
    tileHeight: Dp,
    fontSizeSp: TextUnit,
    iconSizeDp: Dp,
    fontFamily: FontFamily,
    onClick: () -> Unit
) {
    val baseTextColor = when (style) {
        OverlaySurfaceStyle.MATTE_DARK -> if (item.isSelected) Color.White else Color(0xFFF4F4F5)
        OverlaySurfaceStyle.MATTE_LIGHT,
        OverlaySurfaceStyle.FROSTED_LIGHT -> if (item.isSelected) themeColor else Color(0xFF0F172A)
        OverlaySurfaceStyle.FULL_GLASS,
        OverlaySurfaceStyle.FROSTED_DARK -> Color.White
    }
    val textColor = if (item.enabled) baseTextColor else baseTextColor.copy(alpha = 0.38f)

    Surface(
        onClick = onClick,
        enabled = item.enabled,
        shape = RoundedCornerShape(8.dp),
        color = when {
            !item.isSelected -> Color.Transparent
            style == OverlaySurfaceStyle.MATTE_LIGHT || style == OverlaySurfaceStyle.FROSTED_LIGHT ->
                themeColor.copy(alpha = 0.14f)
            else -> themeColor.copy(alpha = 0.35f)
        },
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(tileHeight)
            .testTag("side_menu_item_${item.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                tint = textColor,
                modifier = Modifier.size(iconSizeDp)
            )
            Text(
                text = item.title,
                fontFamily = fontFamily,
                fontWeight = if (item.isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = fontSizeSp,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
