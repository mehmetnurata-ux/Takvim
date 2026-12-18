package com.example.ui.quickaccess

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FormatLineSpacing
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.ui.components.ActiveReaderModeController
import com.example.ui.components.ActiveReaderToolsController
import com.example.ui.components.REFERENCE_PAGINATION_FONT_SIZE_PX
import com.example.ui.components.ReaderContentMode
import com.example.ui.components.ReaderToolKind
import com.example.ui.notes.ActiveNotesToolsController
import com.example.ui.notes.NotesToolKind
import com.example.ui.theme.LocalTurkishFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.hypot
import kotlin.math.roundToInt

private data class QuickAccessPalette(
    val barBg: Color,
    val barBorder: Color,
    val iconTint: Color,
    val disabledIconTint: Color,
    val dividerColor: Color,
    val activeBg: Color,
    val activeIconTint: Color,
    val shadowElevation: Dp
)

private fun buildQuickAccessPalette(
    style: OverlaySurfaceStyle,
    themeColor: Color
): QuickAccessPalette = when (style) {
    OverlaySurfaceStyle.FROSTED_LIGHT -> QuickAccessPalette(
        barBg = Color.White.copy(alpha = 0.38f),
        barBorder = Color.White.copy(alpha = 0.65f),
        iconTint = Color(0xFF0F172A),
        disabledIconTint = Color(0xFF0F172A).copy(alpha = 0.35f),
        dividerColor = Color(0xFF0F172A).copy(alpha = 0.16f),
        activeBg = themeColor.copy(alpha = 0.30f),
        activeIconTint = Color(0xFF0F172A),
        shadowElevation = 0.dp
    )
    OverlaySurfaceStyle.MATTE_LIGHT -> QuickAccessPalette(
        barBg = Color.White,
        barBorder = Color(0xFFE2E8F0),
        iconTint = Color(0xFF0F172A),
        disabledIconTint = Color(0xFF0F172A).copy(alpha = 0.32f),
        dividerColor = Color(0xFFE2E8F0),
        activeBg = themeColor.copy(alpha = 0.18f),
        activeIconTint = themeColor,
        shadowElevation = 0.dp
    )
    OverlaySurfaceStyle.MATTE_DARK -> QuickAccessPalette(
        barBg = Color(0xFF121214),
        barBorder = Color(0xFF2E2E34),
        iconTint = Color(0xFFF4F4F5),
        disabledIconTint = Color(0xFFF4F4F5).copy(alpha = 0.35f),
        dividerColor = Color(0xFF2E2E34),
        activeBg = themeColor.copy(alpha = 0.38f),
        activeIconTint = Color.White,
        shadowElevation = 0.dp
    )
    OverlaySurfaceStyle.FULL_GLASS -> QuickAccessPalette(
        barBg = Color(0xFF0F172A).copy(alpha = 0.34f),
        barBorder = Color.White.copy(alpha = 0.58f),
        iconTint = Color.White,
        disabledIconTint = Color.White.copy(alpha = 0.40f),
        dividerColor = Color.White.copy(alpha = 0.32f),
        activeBg = themeColor.copy(alpha = 0.88f),
        activeIconTint = Color.White,
        shadowElevation = 0.dp
    )
    OverlaySurfaceStyle.FROSTED_DARK -> QuickAccessPalette(
        barBg = Color(0xFF0F172A).copy(alpha = 0.82f),
        barBorder = Color.White.copy(alpha = 0.35f),
        iconTint = Color.White,
        disabledIconTint = Color.White.copy(alpha = 0.35f),
        dividerColor = Color.White.copy(alpha = 0.22f),
        activeBg = themeColor,
        activeIconTint = Color.White,
        shadowElevation = 0.dp
    )
}

private fun iconForReaderTool(tool: ReaderToolKind): ImageVector = when (tool) {
    ReaderToolKind.CATEGORY -> Icons.Default.BookmarkAdd
    ReaderToolKind.FONT_SIZE -> Icons.Default.FormatSize
    ReaderToolKind.LETTER_SPACING -> Icons.Default.SwapHoriz
    ReaderToolKind.LINE_SPACING -> Icons.Default.FormatLineSpacing
    ReaderToolKind.VERTICAL_OFFSET -> Icons.Default.SwapVert
    ReaderToolKind.KEEP_SCREEN_ON -> Icons.Default.LightMode
}

private fun iconForNotesTool(tool: NotesToolKind): ImageVector = when (tool) {
    NotesToolKind.VOICE -> Icons.Default.GraphicEq
    NotesToolKind.IMAGE -> Icons.Default.AddPhotoAlternate
    NotesToolKind.DRAWING -> Icons.Default.Draw
    NotesToolKind.CHECKLIST -> Icons.Default.CheckBox
    NotesToolKind.TEXT_FORMAT -> Icons.Default.TextFields
    NotesToolKind.ADD_HEADING -> Icons.Default.Title
    NotesToolKind.ADD_NOTE -> Icons.Default.EditNote
}

private fun Modifier.verticalUpwardsLayout(): Modifier = this.layout { measurable, constraints ->
    val rotatedConstraints = constraints.copy(
        minWidth = constraints.minHeight,
        maxWidth = constraints.maxHeight,
        minHeight = constraints.minWidth,
        maxHeight = constraints.maxWidth
    )
    val placeable = measurable.measure(rotatedConstraints)
    layout(placeable.height, placeable.width) {
        placeable.placeWithLayer(
            x = -(placeable.width - placeable.height) / 2,
            y = (placeable.width - placeable.height) / 2
        ) {
            rotationZ = -90f
        }
    }
}

@Composable
fun FloatingQuickAccessBar(
    allActions: List<QuickAccessItem>,
    prefsManager: QuickAccessPreferencesManager,
    themeColor: Color,
    onItemClick: (QuickAccessItem) -> Unit,
    modifier: Modifier = Modifier,
    bottomBarHeightDp: Dp = 0.dp,
    bottomDrawerHeightProvider: () -> Float = { 0f },
    pauseAutoHide: Boolean = false,
    autoHideDelayMs: Long = 5_000L
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()

    val actionsById = remember(allActions) { allActions.associateBy { it.id } }
    val activeItems = remember(prefsManager.quickActionSlotIds, actionsById, allActions) {
        prefsManager.quickActionSlotIds.mapNotNull { actionsById[it] }
            .ifEmpty { allActions.take(prefsManager.maxQuickSlots) }
    }
    if (activeItems.isEmpty()) return

    val palette = remember(prefsManager.quickBarStyle, themeColor) {
        buildQuickAccessPalette(prefsManager.quickBarStyle, themeColor)
    }

    val isVerticalSetting = prefsManager.quickBarOrientation == QuickAccessOrientation.VERTICAL
    val isEdgeMode = prefsManager.quickBarEdgeMode
    val isBottomDocked = isEdgeMode && prefsManager.quickBarBottomDocked
    val effectiveIsVertical = isVerticalSetting && !isBottomDocked
    val autoHideOnEdge = prefsManager.quickBarAutoHideOnEdge
    val capsuleOnDetach = prefsManager.quickBarCapsuleOnDetach

    var isEdgeCollapsed by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }
    var interactionTick by remember { mutableIntStateOf(0) }

    val isReaderToolsOpen = ActiveReaderToolsController.isReaderOpen
    val isToolsFlyoutOpen = isReaderToolsOpen && ActiveReaderToolsController.isToolsFlyoutOpen
    val isNotesToolsFlyoutOpen = ActiveNotesToolsController.isToolsFlyoutOpen
    val activeAdjustmentTool = if (isReaderToolsOpen) ActiveReaderToolsController.activeAdjustmentTool else null
    val effectivePauseAutoHide = pauseAutoHide || isToolsFlyoutOpen || isNotesToolsFlyoutOpen || activeAdjustmentTool != null

    LaunchedEffect(
        prefsManager.isQuickBarVisible,
        isEdgeMode,
        effectiveIsVertical,
        autoHideOnEdge,
        isEdgeCollapsed,
        isDragging,
        effectivePauseAutoHide,
        interactionTick
    ) {
        if (!prefsManager.isQuickBarVisible || !isEdgeMode || !effectiveIsVertical || !autoHideOnEdge) {
            if (isEdgeCollapsed) isEdgeCollapsed = false
            return@LaunchedEffect
        }
        if (!isEdgeCollapsed && !isDragging && !effectivePauseAutoHide) {
            delay(autoHideDelayMs)
            isEdgeCollapsed = true
        }
    }

    AnimatedVisibility(
        visible = prefsManager.isQuickBarVisible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier.fillMaxSize()
    ) {
        val invariantStatusTopDp = rememberInvariantStatusBarTopDp()
        val invariantNavBottomDp = rememberInvariantNavigationBarBottomDp()
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val statusBarTopPx = with(density) { invariantStatusTopDp.toPx() }
            val navBarBottomPx = with(density) { invariantNavBottomDp.toPx() }
            val appNavBarPx = with(density) { bottomBarHeightDp.toPx() }
            val baseBottomInsetPx = maxOf(navBarBottomPx, appNavBarPx)

            fun resolveBottomSafeInsetPx(drawerH: Float): Float {
                return if (drawerH > 0f) {
                    maxOf(baseBottomInsetPx, appNavBarPx + drawerH)
                } else {
                    baseBottomInsetPx
                }
            }

            fun resolveBottomDockInsetPx(drawerH: Float): Float {
                return if (drawerH > 0f) {
                    appNavBarPx + drawerH
                } else {
                    appNavBarPx
                }
            }

            val maxW = constraints.maxWidth.toFloat()
            val maxH = constraints.maxHeight.toFloat()

            val buttonSizeDp = 40.dp
            val slotCount = activeItems.size.coerceAtLeast(1)
            val barLengthDp = (activeItems.sumOf { item ->
                if (item.id == QUICK_ACTION_READER_MODE_SET_ID) 88 else 40
            } + (slotCount - 1)).dp
            val horizBarWPx = with(density) { barLengthDp.toPx() }
            val horizBarHPx = with(density) { buttonSizeDp.toPx() }
            val barWPx = if (effectiveIsVertical) horizBarHPx else horizBarWPx
            val barHPx = if (effectiveIsVertical) horizBarWPx else horizBarHPx

            val edgeSideMarginPx = with(density) { 8.dp.toPx() }
            val minXPx = if (isEdgeMode && !isBottomDocked) 0f else edgeSideMarginPx
            val maxXPx = (maxW - barWPx - minXPx).coerceAtLeast(minXPx)
            val availW = (maxXPx - minXPx).coerceAtLeast(1f)

            val topLimitPx = statusBarTopPx + edgeSideMarginPx
            val fullEdgeBottomLimitPx = (maxH - navBarBottomPx - barHPx - edgeSideMarginPx).coerceAtLeast(topLimitPx)
            val fullEdgeAvailH = (fullEdgeBottomLimitPx - topLimitPx).coerceAtLeast(1f)

            val storedXFraction = prefsManager.quickBarPosXFraction
            val storedYFraction = prefsManager.quickBarPosYFraction

            val staticRestingX = when {
                isBottomDocked -> (minXPx + storedXFraction * availW).coerceIn(minXPx, maxXPx)
                isEdgeMode -> if (storedXFraction < 0.5f) 0f else (maxW - barWPx).coerceAtLeast(0f)
                else -> (minXPx + storedXFraction * availW).coerceIn(minXPx, maxXPx)
            }
            val staticRestingY = (topLimitPx + storedYFraction * fullEdgeAvailH).coerceIn(topLimitPx, fullEdgeBottomLimitPx)

            var dragLiveX by remember { mutableFloatStateOf(staticRestingX) }
            var dragLiveY by remember { mutableFloatStateOf(staticRestingY) }

            val animatedX by animateFloatAsState(
                targetValue = if (isDragging) dragLiveX else staticRestingX,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "quick_access_x"
            )
            val animatedStaticY by animateFloatAsState(
                targetValue = if (isDragging) dragLiveY else staticRestingY,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "quick_access_y"
            )
            val bottomDockSnapOffsetY = remember { Animatable(0f) }

            fun resolveLiveBarY(liveDrawerH: Float): Float {
                if (isDragging) return dragLiveY
                return if (isBottomDocked) {
                    val liveDockInset = resolveBottomDockInsetPx(liveDrawerH)
                    val liveDockRestingY = (maxH - liveDockInset - barHPx).coerceAtLeast(topLimitPx)
                    (liveDockRestingY + bottomDockSnapOffsetY.value).coerceAtLeast(topLimitPx)
                } else {
                    val liveBottomInset = resolveBottomSafeInsetPx(liveDrawerH)
                    val liveMaxY = (maxH - liveBottomInset - barHPx - edgeSideMarginPx).coerceAtLeast(topLimitPx)
                    animatedStaticY.coerceIn(topLimitPx, liveMaxY)
                }
            }

            val barX = if (isDragging) dragLiveX else animatedX
            val isOnLeftEdge = (barX + barWPx / 2f) <= (maxW / 2f)

            val dockSnapThresholdPx = with(density) { 52.dp.toPx() }
            val undockSnapThresholdPx = with(density) { 64.dp.toPx() }
            val edgeDetachEpsilonPx = with(density) { 6.dp.toPx() }
            val isTouchingLeftEdge = barX <= edgeDetachEpsilonPx
            val isTouchingRightEdge = (barX + barWPx) >= (maxW - edgeDetachEpsilonPx)
            val isTouchingBottomDock = if (isDragging) {
                val liveDockBottomY = maxH - resolveBottomDockInsetPx(bottomDrawerHeightProvider())
                (liveDockBottomY - (dragLiveY + barHPx)) <= edgeDetachEpsilonPx
            } else false
            val isDetachedFromEdge = capsuleOnDetach && isDragging && !isTouchingLeftEdge && !isTouchingRightEdge && !isTouchingBottomDock

            val latestBarWPx by rememberUpdatedState(barWPx)
            val latestBarHPx by rememberUpdatedState(barHPx)
            val latestHorizBarWPx by rememberUpdatedState(horizBarWPx)
            val latestHorizBarHPx by rememberUpdatedState(horizBarHPx)
            val latestMaxW by rememberUpdatedState(maxW)
            val latestMaxH by rememberUpdatedState(maxH)
            val latestMinXPx by rememberUpdatedState(minXPx)
            val latestMaxXPx by rememberUpdatedState(maxXPx)
            val latestAvailW by rememberUpdatedState(availW)
            val latestEdgeSideMarginPx by rememberUpdatedState(edgeSideMarginPx)
            val latestTopLimitPx by rememberUpdatedState(topLimitPx)
            val latestBaseBottomInsetPx by rememberUpdatedState(baseBottomInsetPx)
            val latestAppNavBarPx by rememberUpdatedState(appNavBarPx)
            val latestFullEdgeAvailH by rememberUpdatedState(fullEdgeAvailH)
            val latestEdgeMode by rememberUpdatedState(isEdgeMode)
            val latestBottomDocked by rememberUpdatedState(isBottomDocked)
            val latestDockThresholdPx by rememberUpdatedState(dockSnapThresholdPx)
            val latestUndockThresholdPx by rememberUpdatedState(undockSnapThresholdPx)
            val latestRestingX by rememberUpdatedState(staticRestingX)
            val latestRestingStaticY by rememberUpdatedState(staticRestingY)
            val latestBottomDrawerHeightProvider by rememberUpdatedState(bottomDrawerHeightProvider)

            fun latestResolveBottomSafeInset(drawerH: Float): Float {
                return if (drawerH > 0f) {
                    maxOf(latestBaseBottomInsetPx, latestAppNavBarPx + drawerH)
                } else {
                    latestBaseBottomInsetPx
                }
            }

            fun latestResolveBottomDockInset(drawerH: Float): Float {
                return if (drawerH > 0f) {
                    latestAppNavBarPx + drawerH
                } else {
                    latestAppNavBarPx
                }
            }

            val isBarVisibleNow = !(isEdgeMode && effectiveIsVertical && autoHideOnEdge && isEdgeCollapsed)
            val toolsSlotIndex = activeItems.indexOfFirst { it.id == QUICK_ACTION_READER_TOOLS_SET_ID }
            val isFlyoutVisibleNow = isToolsFlyoutOpen && toolsSlotIndex >= 0 && !isDragging && isBarVisibleNow
            val notesToolsSlotIndex = activeItems.indexOfFirst { it.id == QUICK_ACTION_NOTES_TOOLS_SET_ID }
            val isNotesFlyoutVisibleNow = isNotesToolsFlyoutOpen && notesToolsSlotIndex >= 0 && !isDragging && isBarVisibleNow

            // 0A. 5'Lİ OKUMA / NOT ARAÇLARI KUTUSU DIŞ TIKLAMA & GERİ TUŞU YAKALAYICI
            if (isFlyoutVisibleNow || isNotesFlyoutVisibleNow) {
                BackHandler {
                    ActiveReaderToolsController.isToolsFlyoutOpen = false
                    ActiveNotesToolsController.isToolsFlyoutOpen = false
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(5f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                ActiveReaderToolsController.isToolsFlyoutOpen = false
                                ActiveNotesToolsController.isToolsFlyoutOpen = false
                            }
                        )
                )
            }

            // 1. AÇIK KISAYOL ÇUBUĞU
            AnimatedVisibility(
                visible = isBarVisibleNow,
                enter = fadeIn() + slideInHorizontally { fullW -> if (isOnLeftEdge) -fullW else fullW },
                exit = fadeOut() + slideOutHorizontally { fullW -> if (isOnLeftEdge) -fullW else fullW },
                modifier = Modifier
                    .zIndex(10f)
                    .offset {
                        IntOffset(barX.roundToInt(), resolveLiveBarY(bottomDrawerHeightProvider()).roundToInt())
                    }
            ) {
                val edgeCornerRadius = when (prefsManager.quickBarCornerStyle) {
                    QuickAccessCornerStyle.SHARP -> 5.dp
                    QuickAccessCornerStyle.ROUNDED -> 10.dp
                    QuickAccessCornerStyle.OVAL -> 20.dp
                }
                val detachedShape = when (prefsManager.quickBarCornerStyle) {
                    QuickAccessCornerStyle.SHARP -> RoundedCornerShape(5.dp)
                    QuickAccessCornerStyle.ROUNDED -> RoundedCornerShape(10.dp)
                    QuickAccessCornerStyle.OVAL -> CircleShape
                }
                val barShape = when {
                    !isEdgeMode || isDetachedFromEdge -> detachedShape
                    isDragging -> when {
                        isTouchingBottomDock -> RoundedCornerShape(topStart = edgeCornerRadius, topEnd = edgeCornerRadius)
                        isTouchingLeftEdge -> RoundedCornerShape(topEnd = edgeCornerRadius, bottomEnd = edgeCornerRadius)
                        isTouchingRightEdge -> RoundedCornerShape(topStart = edgeCornerRadius, bottomStart = edgeCornerRadius)
                        isBottomDocked -> RoundedCornerShape(topStart = edgeCornerRadius, topEnd = edgeCornerRadius)
                        isOnLeftEdge -> RoundedCornerShape(topEnd = edgeCornerRadius, bottomEnd = edgeCornerRadius)
                        else -> RoundedCornerShape(topStart = edgeCornerRadius, bottomStart = edgeCornerRadius)
                    }
                    isBottomDocked -> RoundedCornerShape(topStart = edgeCornerRadius, topEnd = edgeCornerRadius)
                    isOnLeftEdge -> RoundedCornerShape(topEnd = edgeCornerRadius, bottomEnd = edgeCornerRadius)
                    else -> RoundedCornerShape(topStart = edgeCornerRadius, bottomStart = edgeCornerRadius)
                }

                Surface(
                    shape = barShape,
                    color = palette.barBg,
                    border = BorderStroke(1.dp, palette.barBorder),
                    shadowElevation = palette.shadowElevation,
                    modifier = Modifier
                        .testTag("floating_quick_access_bar")
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = {
                                    ActiveReaderToolsController.isToolsFlyoutOpen = false
                                    ActiveNotesToolsController.isToolsFlyoutOpen = false
                                    val liveDrawerH = latestBottomDrawerHeightProvider()
                                    val liveBottomInset = latestResolveBottomSafeInset(liveDrawerH)
                                    val liveDockInset = latestResolveBottomDockInset(liveDrawerH)
                                    val liveStartY = if (latestBottomDocked) {
                                        ((latestMaxH - liveDockInset) - latestBarHPx).coerceAtLeast(latestTopLimitPx)
                                    } else {
                                        val liveMaxY = (latestMaxH - liveBottomInset - latestBarHPx - latestEdgeSideMarginPx)
                                            .coerceAtLeast(latestTopLimitPx)
                                        latestRestingStaticY.coerceIn(latestTopLimitPx, liveMaxY)
                                    }
                                    isDragging = true
                                    dragLiveX = latestRestingX
                                    dragLiveY = liveStartY
                                    interactionTick++
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val liveDrawerH = latestBottomDrawerHeightProvider()
                                    val liveBottomInset = latestResolveBottomSafeInset(liveDrawerH)
                                    val liveDockBottomY = latestMaxH - latestResolveBottomDockInset(liveDrawerH)
                                    val liveBottomLimitPx = (latestMaxH - liveBottomInset - latestBarHPx - latestEdgeSideMarginPx)
                                        .coerceAtLeast(latestTopLimitPx)
                                    val clampedMaxX = (latestMaxW - latestBarWPx).coerceAtLeast(0f)
                                    val minDragX = if (latestEdgeMode) 0f else latestMinXPx
                                    val maxDragX = if (latestEdgeMode) clampedMaxX else latestMaxXPx
                                    val maxDragY = if (latestEdgeMode) {
                                        (liveDockBottomY - latestBarHPx).coerceAtLeast(latestTopLimitPx)
                                    } else {
                                        liveBottomLimitPx
                                    }
                                    dragLiveX = (dragLiveX + dragAmount.x).coerceIn(minDragX, maxDragX)
                                    dragLiveY = (dragLiveY + dragAmount.y).coerceIn(latestTopLimitPx, maxDragY)
                                },
                                onDragEnd = {
                                    isDragging = false
                                    val liveDrawerH = latestBottomDrawerHeightProvider()
                                    val liveDockBottomY = latestMaxH - latestResolveBottomDockInset(liveDrawerH)
                                    if (latestEdgeMode) {
                                        val distBottom = liveDockBottomY - (dragLiveY + latestBarHPx)
                                        val snapThreshold = if (latestBottomDocked) latestUndockThresholdPx else latestDockThresholdPx
                                        if (distBottom <= snapThreshold) {
                                            val dragCenterX = dragLiveX + latestBarWPx / 2f
                                            val horizMinX = latestEdgeSideMarginPx
                                            val horizMaxX = (latestMaxW - latestHorizBarWPx - latestEdgeSideMarginPx).coerceAtLeast(horizMinX)
                                            val horizAvailW = (horizMaxX - horizMinX).coerceAtLeast(1f)
                                            val targetHorizX = (dragCenterX - latestHorizBarWPx / 2f).coerceIn(horizMinX, horizMaxX)
                                            val newXFraction = ((targetHorizX - horizMinX) / horizAvailW).coerceIn(0f, 1f)
                                            val targetDockY = (liveDockBottomY - latestHorizBarHPx).coerceAtLeast(latestTopLimitPx)
                                            val snapOffset = ((dragLiveY + latestBarHPx - latestHorizBarHPx) - targetDockY)
                                                .coerceIn(-latestDockThresholdPx * 2f, 0f)

                                            coroutineScope.launch {
                                                bottomDockSnapOffsetY.snapTo(snapOffset)
                                                bottomDockSnapOffsetY.animateTo(
                                                    targetValue = 0f,
                                                    animationSpec = spring(
                                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                                        stiffness = Spring.StiffnessMedium
                                                    )
                                                )
                                            }
                                            prefsManager.setQuickBarPosition(
                                                context = context,
                                                xFraction = newXFraction,
                                                yFraction = prefsManager.quickBarPosYFraction,
                                                bottomDocked = true
                                            )
                                        } else {
                                            val newXFraction = if (dragLiveX + latestBarWPx / 2f < latestMaxW / 2f) 0f else 1f
                                            val newYFraction = ((dragLiveY - latestTopLimitPx) / latestFullEdgeAvailH).coerceIn(0f, 1f)
                                            prefsManager.setQuickBarPosition(context, newXFraction, newYFraction, bottomDocked = false)
                                        }
                                    } else {
                                        val newXFraction = ((dragLiveX - latestMinXPx) / latestAvailW).coerceIn(0f, 1f)
                                        val newYFraction = ((dragLiveY - latestTopLimitPx) / latestFullEdgeAvailH).coerceIn(0f, 1f)
                                        prefsManager.setQuickBarPosition(context, newXFraction, newYFraction, bottomDocked = false)
                                    }
                                    interactionTick++
                                },
                                onDragCancel = {
                                    isDragging = false
                                    interactionTick++
                                }
                            )
                        }
                ) {
                    if (effectiveIsVertical) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(buttonSizeDp)
                        ) {
                            activeItems.forEachIndexed { idx, item ->
                                if (item.id == QUICK_ACTION_READER_MODE_SET_ID) {
                                    ReaderModeSetSlot(
                                        isVertical = true,
                                        buttonSize = buttonSizeDp,
                                        palette = palette,
                                        onInteraction = { interactionTick++ }
                                    )
                                } else {
                                    QuickAccessSlotButton(
                                        item = item,
                                        buttonSize = buttonSizeDp,
                                        palette = palette,
                                        onClick = {
                                            interactionTick++
                                            when (item.id) {
                                                QUICK_ACTION_READER_TOOLS_SET_ID -> {
                                                    ActiveNotesToolsController.isToolsFlyoutOpen = false
                                                    ActiveReaderToolsController.toggleFlyout()
                                                }
                                                QUICK_ACTION_NOTES_TOOLS_SET_ID -> {
                                                    ActiveReaderToolsController.isToolsFlyoutOpen = false
                                                    ActiveNotesToolsController.isToolsFlyoutOpen = !ActiveNotesToolsController.isToolsFlyoutOpen
                                                }
                                                else -> {
                                                    ActiveReaderToolsController.isToolsFlyoutOpen = false
                                                    ActiveNotesToolsController.isToolsFlyoutOpen = false
                                                }
                                            }
                                            onItemClick(item)
                                        }
                                    )
                                }
                                if (idx < activeItems.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .width(18.dp)
                                            .height(1.dp)
                                            .background(palette.dividerColor)
                                    )
                                }
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.height(buttonSizeDp)
                        ) {
                            activeItems.forEachIndexed { idx, item ->
                                if (item.id == QUICK_ACTION_READER_MODE_SET_ID) {
                                    ReaderModeSetSlot(
                                        isVertical = false,
                                        buttonSize = buttonSizeDp,
                                        palette = palette,
                                        onInteraction = { interactionTick++ }
                                    )
                                } else {
                                    QuickAccessSlotButton(
                                        item = item,
                                        buttonSize = buttonSizeDp,
                                        palette = palette,
                                        onClick = {
                                            interactionTick++
                                            when (item.id) {
                                                QUICK_ACTION_READER_TOOLS_SET_ID -> {
                                                    ActiveNotesToolsController.isToolsFlyoutOpen = false
                                                    ActiveReaderToolsController.toggleFlyout()
                                                }
                                                QUICK_ACTION_NOTES_TOOLS_SET_ID -> {
                                                    ActiveReaderToolsController.isToolsFlyoutOpen = false
                                                    ActiveNotesToolsController.isToolsFlyoutOpen = !ActiveNotesToolsController.isToolsFlyoutOpen
                                                }
                                                else -> {
                                                    ActiveReaderToolsController.isToolsFlyoutOpen = false
                                                    ActiveNotesToolsController.isToolsFlyoutOpen = false
                                                }
                                            }
                                            onItemClick(item)
                                        }
                                    )
                                }
                                if (idx < activeItems.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(18.dp)
                                            .background(palette.dividerColor)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 1B. 5'Lİ OKUMA ARAÇLARI AÇILIR KUTUSU (Dikeyde 172x204dp, Yatay/Altta İse Çubukla Birlikte 90° Yatırılmış 204x172dp ve Yukarı Dik İsimli)
            val flyoutTools = remember { ReaderToolKind.entries }
            val isFlyoutVertical = effectiveIsVertical
            val flyoutRowThicknessDp = 40.dp
            val flyoutLongSideDp = (flyoutTools.size * 40 + (flyoutTools.size - 1)).dp // 204.dp
            val flyoutShortSideDp = 172.dp
            val flyoutWidthDp = if (isFlyoutVertical) flyoutShortSideDp else flyoutLongSideDp
            val flyoutTotalHeightDp = if (isFlyoutVertical) flyoutLongSideDp else flyoutShortSideDp
            val flyoutWPx = with(density) { flyoutWidthDp.toPx() }
            val flyoutHPx = with(density) { flyoutTotalHeightDp.toPx() }
            val flyoutGapPx = with(density) { 8.dp.toPx() }

            AnimatedVisibility(
                visible = isFlyoutVisibleNow,
                enter = fadeIn() + scaleIn(initialScale = 0.92f),
                exit = fadeOut() + scaleOut(targetScale = 0.92f),
                modifier = Modifier
                    .zIndex(15f)
                    .offset {
                        val liveDrawerH = bottomDrawerHeightProvider()
                        val liveBarY = resolveLiveBarY(liveDrawerH)
                        val liveBottomInset = resolveBottomSafeInsetPx(liveDrawerH)
                        val minSafeX = edgeSideMarginPx
                        val maxSafeX = (maxW - flyoutWPx - edgeSideMarginPx).coerceAtLeast(minSafeX)
                        val minSafeY = topLimitPx
                        val maxSafeY = (maxH - liveBottomInset - flyoutHPx - edgeSideMarginPx).coerceAtLeast(minSafeY)

                        val (targetX, targetY) = when {
                            isBottomDocked -> {
                                val x = (barX + (barWPx - flyoutWPx) / 2f).coerceIn(minSafeX, maxSafeX)
                                val y = (liveBarY - flyoutHPx - flyoutGapPx).coerceIn(minSafeY, maxSafeY)
                                x to y
                            }
                            effectiveIsVertical -> {
                                val x = if (isOnLeftEdge) {
                                    (barX + barWPx + flyoutGapPx).coerceIn(minSafeX, maxSafeX)
                                } else {
                                    (barX - flyoutWPx - flyoutGapPx).coerceIn(minSafeX, maxSafeX)
                                }
                                val y = liveBarY.coerceIn(minSafeY, maxSafeY)
                                x to y
                            }
                            else -> {
                                val x = (barX + (barWPx - flyoutWPx) / 2f).coerceIn(minSafeX, maxSafeX)
                                val aboveY = liveBarY - flyoutHPx - flyoutGapPx
                                val y = if (aboveY >= minSafeY) {
                                    aboveY
                                } else {
                                    (liveBarY + barHPx + flyoutGapPx).coerceIn(minSafeY, maxSafeY)
                                }
                                x to y
                            }
                        }
                        IntOffset(targetX.roundToInt(), targetY.roundToInt())
                    }
            ) {
                val flyoutShape = when (prefsManager.quickBarCornerStyle) {
                    QuickAccessCornerStyle.SHARP -> RoundedCornerShape(5.dp)
                    QuickAccessCornerStyle.ROUNDED -> RoundedCornerShape(10.dp)
                    QuickAccessCornerStyle.OVAL -> RoundedCornerShape(20.dp)
                }
                val itemHighlightShape = when (prefsManager.quickBarCornerStyle) {
                    QuickAccessCornerStyle.SHARP -> RoundedCornerShape(4.dp)
                    QuickAccessCornerStyle.ROUNDED -> RoundedCornerShape(8.dp)
                    QuickAccessCornerStyle.OVAL -> RoundedCornerShape(16.dp)
                }
                val maxAllowedFlyoutHeight = with(density) {
                    (maxH - topLimitPx - baseBottomInsetPx - edgeSideMarginPx * 2f)
                        .coerceAtLeast(160f)
                        .toDp()
                }
                Surface(
                    shape = flyoutShape,
                    color = palette.barBg,
                    border = BorderStroke(1.dp, palette.barBorder),
                    shadowElevation = 0.dp,
                    modifier = if (isFlyoutVertical) {
                        Modifier
                            .width(flyoutWidthDp)
                            .heightIn(max = maxAllowedFlyoutHeight)
                            .testTag("qa_reader_tools_flyout")
                    } else {
                        Modifier
                            .width(flyoutWidthDp)
                            .height(flyoutTotalHeightDp)
                            .testTag("qa_reader_tools_flyout")
                    }
                ) {
                    if (isFlyoutVertical) {
                        Column(
                            modifier = Modifier.verticalScroll(rememberScrollState())
                        ) {
                            flyoutTools.forEachIndexed { idx, tool ->
                                val isToolSelected = activeAdjustmentTool == tool ||
                                    (tool == ReaderToolKind.KEEP_SCREEN_ON && ActiveReaderToolsController.keepScreenOn)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(flyoutRowThicknessDp)
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                        .clip(itemHighlightShape)
                                        .background(if (isToolSelected) palette.activeBg else Color.Transparent)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = ripple(color = themeColor),
                                            onClick = {
                                                interactionTick++
                                                ActiveReaderToolsController.selectTool(tool)
                                            }
                                        )
                                        .padding(horizontal = 10.dp)
                                        .testTag("qa_reader_tool_${tool.key}")
                                ) {
                                    Icon(
                                        imageVector = iconForReaderTool(tool),
                                        contentDescription = null,
                                        tint = if (isToolSelected) palette.activeIconTint else palette.iconTint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = tool.label,
                                        style = TextStyle(
                                            fontFamily = FontFamily.Default,
                                            fontSize = 13.5.sp,
                                            fontWeight = if (isToolSelected) FontWeight.Bold else FontWeight.SemiBold,
                                            color = if (isToolSelected) palette.activeIconTint else palette.iconTint
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (idx < flyoutTools.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp)
                                            .height(1.dp)
                                            .background(palette.dividerColor)
                                    )
                                }
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .width(flyoutWidthDp)
                                .height(flyoutTotalHeightDp)
                        ) {
                            flyoutTools.forEachIndexed { idx, tool ->
                                val isToolSelected = activeAdjustmentTool == tool ||
                                    (tool == ReaderToolKind.KEEP_SCREEN_ON && ActiveReaderToolsController.keepScreenOn)
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom,
                                    modifier = Modifier
                                        .width(flyoutRowThicknessDp)
                                        .fillMaxHeight()
                                        .padding(horizontal = 1.dp, vertical = 4.dp)
                                        .clip(itemHighlightShape)
                                        .background(if (isToolSelected) palette.activeBg else Color.Transparent)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = ripple(color = themeColor),
                                            onClick = {
                                                interactionTick++
                                                ActiveReaderToolsController.selectTool(tool)
                                            }
                                        )
                                        .padding(top = 8.dp, bottom = 10.dp)
                                        .testTag("qa_reader_tool_${tool.key}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth(),
                                        contentAlignment = Alignment.BottomCenter
                                    ) {
                                        Text(
                                            text = tool.label,
                                            style = TextStyle(
                                                fontFamily = FontFamily.Default,
                                                fontSize = 13.5.sp,
                                                fontWeight = if (isToolSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                color = if (isToolSelected) palette.activeIconTint else palette.iconTint
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.verticalUpwardsLayout()
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Icon(
                                        imageVector = iconForReaderTool(tool),
                                        contentDescription = null,
                                        tint = if (isToolSelected) palette.activeIconTint else palette.iconTint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                if (idx < flyoutTools.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .fillMaxHeight()
                                            .padding(vertical = 12.dp)
                                            .background(palette.dividerColor)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 1C. NOT ARAÇLARI AÇILIR KUTUSU (Ses, Görsel, Çizim, Liste, Biçim, Başlık Ekle, Not Ekle)
            val notesFlyoutTools = remember { NotesToolKind.entries }
            val notesFlyoutLongSideDp = (notesFlyoutTools.size * 40 + (notesFlyoutTools.size - 1)).dp
            val notesFlyoutWidthDp = if (isFlyoutVertical) flyoutShortSideDp else notesFlyoutLongSideDp
            val notesFlyoutTotalHeightDp = if (isFlyoutVertical) notesFlyoutLongSideDp else flyoutShortSideDp
            val notesFlyoutWPx = with(density) { notesFlyoutWidthDp.toPx() }
            val notesFlyoutHPx = with(density) { notesFlyoutTotalHeightDp.toPx() }

            AnimatedVisibility(
                visible = isNotesFlyoutVisibleNow,
                enter = fadeIn() + scaleIn(initialScale = 0.92f),
                exit = fadeOut() + scaleOut(targetScale = 0.92f),
                modifier = Modifier
                    .zIndex(15f)
                    .offset {
                        val liveDrawerH = bottomDrawerHeightProvider()
                        val liveBarY = resolveLiveBarY(liveDrawerH)
                        val liveBottomInset = resolveBottomSafeInsetPx(liveDrawerH)
                        val minSafeX = edgeSideMarginPx
                        val maxSafeX = (maxW - notesFlyoutWPx - edgeSideMarginPx).coerceAtLeast(minSafeX)
                        val minSafeY = topLimitPx
                        val maxSafeY = (maxH - liveBottomInset - notesFlyoutHPx - edgeSideMarginPx).coerceAtLeast(minSafeY)

                        val (targetX, targetY) = when {
                            isBottomDocked -> {
                                val x = (barX + (barWPx - notesFlyoutWPx) / 2f).coerceIn(minSafeX, maxSafeX)
                                val y = (liveBarY - notesFlyoutHPx - flyoutGapPx).coerceIn(minSafeY, maxSafeY)
                                x to y
                            }
                            effectiveIsVertical -> {
                                val x = if (isOnLeftEdge) {
                                    (barX + barWPx + flyoutGapPx).coerceIn(minSafeX, maxSafeX)
                                } else {
                                    (barX - notesFlyoutWPx - flyoutGapPx).coerceIn(minSafeX, maxSafeX)
                                }
                                val y = liveBarY.coerceIn(minSafeY, maxSafeY)
                                x to y
                            }
                            else -> {
                                val x = (barX + (barWPx - notesFlyoutWPx) / 2f).coerceIn(minSafeX, maxSafeX)
                                val aboveY = liveBarY - notesFlyoutHPx - flyoutGapPx
                                val y = if (aboveY >= minSafeY) {
                                    aboveY
                                } else {
                                    (liveBarY + barHPx + flyoutGapPx).coerceIn(minSafeY, maxSafeY)
                                }
                                x to y
                            }
                        }
                        IntOffset(targetX.roundToInt(), targetY.roundToInt())
                    }
            ) {
                val flyoutShape = when (prefsManager.quickBarCornerStyle) {
                    QuickAccessCornerStyle.SHARP -> RoundedCornerShape(5.dp)
                    QuickAccessCornerStyle.ROUNDED -> RoundedCornerShape(10.dp)
                    QuickAccessCornerStyle.OVAL -> RoundedCornerShape(20.dp)
                }
                val itemHighlightShape = when (prefsManager.quickBarCornerStyle) {
                    QuickAccessCornerStyle.SHARP -> RoundedCornerShape(4.dp)
                    QuickAccessCornerStyle.ROUNDED -> RoundedCornerShape(8.dp)
                    QuickAccessCornerStyle.OVAL -> RoundedCornerShape(16.dp)
                }
                val maxAllowedFlyoutHeight = with(density) {
                    (maxH - topLimitPx - baseBottomInsetPx - edgeSideMarginPx * 2f)
                        .coerceAtLeast(160f)
                        .toDp()
                }
                Surface(
                    shape = flyoutShape,
                    color = palette.barBg,
                    border = BorderStroke(1.dp, palette.barBorder),
                    shadowElevation = 0.dp,
                    modifier = if (isFlyoutVertical) {
                        Modifier
                            .width(notesFlyoutWidthDp)
                            .heightIn(max = maxAllowedFlyoutHeight)
                            .testTag("qa_notes_tools_flyout")
                    } else {
                        Modifier
                            .width(notesFlyoutWidthDp)
                            .height(notesFlyoutTotalHeightDp)
                            .testTag("qa_notes_tools_flyout")
                    }
                ) {
                    if (isFlyoutVertical) {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                            notesFlyoutTools.forEachIndexed { idx, tool ->
                                val isToolSelected = (tool == NotesToolKind.VOICE && ActiveNotesToolsController.isRecordingAudio) ||
                                    (tool == NotesToolKind.TEXT_FORMAT && ActiveNotesToolsController.isFormatBarOpen)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(flyoutRowThicknessDp)
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                        .clip(itemHighlightShape)
                                        .background(if (isToolSelected) palette.activeBg else Color.Transparent)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = ripple(color = themeColor),
                                            onClick = {
                                                interactionTick++
                                                ActiveNotesToolsController.isToolsFlyoutOpen = false
                                                onItemClick(
                                                    QuickAccessItem(
                                                        id = "qa_note_${tool.key}",
                                                        title = tool.label,
                                                        category = "Notlarım",
                                                        icon = iconForNotesTool(tool)
                                                    )
                                                )
                                            }
                                        )
                                        .padding(horizontal = 10.dp)
                                        .testTag("qa_notes_tool_${tool.key}")
                                ) {
                                    Icon(
                                        imageVector = iconForNotesTool(tool),
                                        contentDescription = null,
                                        tint = if (isToolSelected) palette.activeIconTint else palette.iconTint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = tool.label,
                                        style = TextStyle(
                                            fontFamily = FontFamily.Default,
                                            fontSize = 13.5.sp,
                                            fontWeight = if (isToolSelected) FontWeight.Bold else FontWeight.SemiBold,
                                            color = if (isToolSelected) palette.activeIconTint else palette.iconTint
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (idx < notesFlyoutTools.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp)
                                            .height(1.dp)
                                            .background(palette.dividerColor)
                                    )
                                }
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .width(notesFlyoutWidthDp)
                                .height(notesFlyoutTotalHeightDp)
                        ) {
                            notesFlyoutTools.forEachIndexed { idx, tool ->
                                val isToolSelected = (tool == NotesToolKind.VOICE && ActiveNotesToolsController.isRecordingAudio) ||
                                    (tool == NotesToolKind.TEXT_FORMAT && ActiveNotesToolsController.isFormatBarOpen)
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom,
                                    modifier = Modifier
                                        .width(flyoutRowThicknessDp)
                                        .fillMaxHeight()
                                        .padding(horizontal = 1.dp, vertical = 4.dp)
                                        .clip(itemHighlightShape)
                                        .background(if (isToolSelected) palette.activeBg else Color.Transparent)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = ripple(color = themeColor),
                                            onClick = {
                                                interactionTick++
                                                ActiveNotesToolsController.isToolsFlyoutOpen = false
                                                onItemClick(
                                                    QuickAccessItem(
                                                        id = "qa_note_${tool.key}",
                                                        title = tool.label,
                                                        category = "Notlarım",
                                                        icon = iconForNotesTool(tool)
                                                    )
                                                )
                                            }
                                        )
                                        .padding(top = 8.dp, bottom = 10.dp)
                                        .testTag("qa_notes_tool_${tool.key}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth(),
                                        contentAlignment = Alignment.BottomCenter
                                    ) {
                                        Text(
                                            text = tool.label,
                                            style = TextStyle(
                                                fontFamily = FontFamily.Default,
                                                fontSize = 13.5.sp,
                                                fontWeight = if (isToolSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                color = if (isToolSelected) palette.activeIconTint else palette.iconTint
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.verticalUpwardsLayout()
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Icon(
                                        imageVector = iconForNotesTool(tool),
                                        contentDescription = null,
                                        tint = if (isToolSelected) palette.activeIconTint else palette.iconTint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                if (idx < notesFlyoutTools.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .fillMaxHeight()
                                            .padding(vertical = 12.dp)
                                            .background(palette.dividerColor)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. KENAR MODUNDA 5 SN SONRA GÖRÜNEN YAYLI TUTAMAÇ
            val handleHitW = 52.dp
            val handleHitH = 88.dp
            val handleHitWPx = with(density) { handleHitW.toPx() }
            val handleHitHPx = with(density) { handleHitH.toPx() }
            val handleX = if (isOnLeftEdge) 0f else (maxW - handleHitWPx).coerceAtLeast(0f)
            val edgeHandleView = LocalView.current
            val edgeHandleHaptic = LocalHapticFeedback.current
            val edgeHandleViewConfig = LocalViewConfiguration.current

            AnimatedVisibility(
                visible = isEdgeMode && effectiveIsVertical && autoHideOnEdge && isEdgeCollapsed,
                enter = fadeIn() + slideInHorizontally { w -> if (isOnLeftEdge) -w else w },
                exit = fadeOut() + slideOutHorizontally { w -> if (isOnLeftEdge) -w else w },
                modifier = Modifier.offset {
                    val liveDrawerH = bottomDrawerHeightProvider()
                    val liveBottomInset = resolveBottomSafeInsetPx(liveDrawerH)
                    val liveBarY = resolveLiveBarY(liveDrawerH)
                    val handleY = (liveBarY + (barHPx - handleHitHPx) / 2f).coerceIn(
                        topLimitPx,
                        (maxH - liveBottomInset - handleHitHPx).coerceAtLeast(topLimitPx)
                    )
                    IntOffset(handleX.roundToInt(), handleY.roundToInt())
                }
            ) {
                Box(
                    modifier = Modifier
                        .size(width = handleHitW, height = handleHitH)
                        .testTag("floating_quick_access_edge_handle")
                        .semantics {
                            onClick(label = "Hızlı Erişimi Aç") {
                                com.example.util.AppHaptics.performClick(edgeHandleView, edgeHandleHaptic)
                                isEdgeCollapsed = false
                                interactionTick++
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
                                            isDragging = false
                                        }
                                        break
                                    }
                                    val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                                    if (!change.pressed) {
                                        if (draggedPastSlop) {
                                            isDragging = false
                                            val newYFraction = ((dragLiveY - latestTopLimitPx) / latestFullEdgeAvailH).coerceIn(0f, 1f)
                                            val keptXFraction = if (prefsManager.quickBarPosXFraction < 0.5f) 0f else 1f
                                            prefsManager.setQuickBarPosition(context, keptXFraction, newYFraction, bottomDocked = false)
                                        } else {
                                            com.example.util.AppHaptics.performClick(edgeHandleView, edgeHandleHaptic)
                                            isEdgeCollapsed = false
                                            interactionTick++
                                        }
                                        change.consume()
                                        break
                                    }

                                    val totalDx = change.position.x - downPos.x
                                    val totalDy = change.position.y - downPos.y
                                    if (!draggedPastSlop && hypot(totalDx, totalDy) > edgeHandleViewConfig.touchSlop) {
                                        draggedPastSlop = true
                                        val liveBottomInset = latestResolveBottomSafeInset(latestBottomDrawerHeightProvider())
                                        val liveMaxY = (latestMaxH - liveBottomInset - latestBarHPx - latestEdgeSideMarginPx)
                                            .coerceAtLeast(latestTopLimitPx)
                                        isDragging = true
                                        dragLiveY = latestRestingStaticY.coerceIn(latestTopLimitPx, liveMaxY)
                                    }
                                    if (draggedPastSlop) {
                                        val delta = change.positionChange()
                                        change.consume()
                                        val liveBottomInset = latestResolveBottomSafeInset(latestBottomDrawerHeightProvider())
                                        val liveMaxY = (latestMaxH - liveBottomInset - latestBarHPx - latestEdgeSideMarginPx)
                                            .coerceAtLeast(latestTopLimitPx)
                                        dragLiveY = (dragLiveY + delta.y).coerceIn(latestTopLimitPx, liveMaxY)
                                    }
                                }
                            }
                        },
                    contentAlignment = if (isOnLeftEdge) Alignment.CenterStart else Alignment.CenterEnd
                ) {
                    Canvas(
                        modifier = Modifier
                            .width(14.dp)
                            .height(58.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        val insetTopBottom = 4.dp.toPx()
                        val edgePad = 3.dp.toPx()
                        val curveBow = 9.dp.toPx()

                        val arcPath = Path().apply {
                            if (isOnLeftEdge) {
                                moveTo(edgePad, insetTopBottom)
                                quadraticTo(edgePad + curveBow, h * 0.50f, edgePad, h - insetTopBottom)
                            } else {
                                moveTo(w - edgePad, insetTopBottom)
                                quadraticTo(w - edgePad - curveBow, h * 0.50f, w - edgePad, h - insetTopBottom)
                            }
                        }

                        drawPath(
                            path = arcPath,
                            color = Color.Black.copy(alpha = 0.22f),
                            style = Stroke(width = 5.2.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawPath(
                            path = arcPath,
                            color = themeColor.copy(alpha = 0.94f),
                            style = Stroke(width = 3.6.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawPath(
                            path = arcPath,
                            color = Color.White.copy(alpha = 0.26f),
                            style = Stroke(width = 1.0.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
            }

            // 3. EKRAN ORTASINDA CANLI AYAR PANELİ
            if (activeAdjustmentTool != null) {
                BackHandler {
                    ActiveReaderToolsController.activeAdjustmentTool = null
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(30f),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { ActiveReaderToolsController.activeAdjustmentTool = null }
                            )
                    )
                    when (prefsManager.readerToolsPanelStyle) {
                        ReaderToolsPanelStyle.ENLARGED_BUTTON -> {
                            ReaderEnlargedPillControl(
                                tool = activeAdjustmentTool,
                                palette = palette,
                                enlargedCornerStyle = prefsManager.readerEnlargedCornerStyle,
                                themeColor = themeColor
                            )
                        }
                        ReaderToolsPanelStyle.DETAILED_CARD -> {
                            ReaderLiveAdjustmentCard(
                                tool = activeAdjustmentTool,
                                themeColor = themeColor,
                                onSelectTool = { ActiveReaderToolsController.activeAdjustmentTool = it },
                                onDismiss = { ActiveReaderToolsController.activeAdjustmentTool = null }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatReaderToolValue(
    tool: ReaderToolKind,
    fontSizePx: Int,
    letterSpacingOffset: Float,
    lineSpacingOffset: Int,
    verticalOffsetDp: Int
): String = when (tool) {
    ReaderToolKind.FONT_SIZE -> "${fontSizePx}px"
    ReaderToolKind.LETTER_SPACING -> {
        val clean = if (letterSpacingOffset % 1f == 0f) {
            letterSpacingOffset.toInt().toString()
        } else {
            String.format(Locale.US, "%.1f", letterSpacingOffset)
        }
        if (letterSpacingOffset > 0f) "+${clean}sp" else "${clean}sp"
    }
    ReaderToolKind.LINE_SPACING -> {
        if (lineSpacingOffset > 0) "+${lineSpacingOffset}sp" else "${lineSpacingOffset}sp"
    }
    ReaderToolKind.VERTICAL_OFFSET -> {
        if (verticalOffsetDp > 0) "+${verticalOffsetDp}dp" else "${verticalOffsetDp}dp"
    }
    ReaderToolKind.CATEGORY,
    ReaderToolKind.KEEP_SCREEN_ON -> ""
}

@Composable
private fun ReaderLiveAdjustmentCard(
    tool: ReaderToolKind,
    themeColor: Color,
    onSelectTool: (ReaderToolKind) -> Unit,
    onDismiss: () -> Unit
) {
    val adjustmentTools = remember {
        listOf(
            ReaderToolKind.FONT_SIZE,
            ReaderToolKind.LETTER_SPACING,
            ReaderToolKind.LINE_SPACING,
            ReaderToolKind.VERTICAL_OFFSET
        )
    }

    val fontSizePx = ActiveReaderToolsController.fontSizePx
    val letterSpacingOffset = ActiveReaderToolsController.letterSpacingOffset
    val lineSpacingOffset = ActiveReaderToolsController.lineSpacingOffset
    val verticalOffsetDp = ActiveReaderToolsController.verticalOffsetDp

    val formattedValue = remember(tool, fontSizePx, letterSpacingOffset, lineSpacingOffset, verticalOffsetDp) {
        when (tool) {
            ReaderToolKind.FONT_SIZE -> "${fontSizePx}px"
            ReaderToolKind.LETTER_SPACING -> {
                val clean = if (letterSpacingOffset % 1f == 0f) {
                    letterSpacingOffset.toInt().toString()
                } else {
                    String.format(Locale.US, "%.1f", letterSpacingOffset)
                }
                if (letterSpacingOffset > 0f) "+${clean}sp" else "${clean}sp"
            }
            ReaderToolKind.LINE_SPACING -> {
                if (lineSpacingOffset > 0) "+${lineSpacingOffset}sp" else "${lineSpacingOffset}sp"
            }
            ReaderToolKind.VERTICAL_OFFSET -> {
                if (verticalOffsetDp > 0) "+${verticalOffsetDp}dp" else "${verticalOffsetDp}dp"
            }
            ReaderToolKind.CATEGORY,
            ReaderToolKind.KEEP_SCREEN_ON -> ""
        }
    }

    val defaultLabel = when (tool) {
        ReaderToolKind.FONT_SIZE -> "Varsayılan: ${REFERENCE_PAGINATION_FONT_SIZE_PX}px"
        ReaderToolKind.LETTER_SPACING -> "Varsayılan: 0sp"
        ReaderToolKind.LINE_SPACING -> "Varsayılan: 0sp"
        ReaderToolKind.VERTICAL_OFFSET -> "Varsayılan: 0dp"
        ReaderToolKind.CATEGORY,
        ReaderToolKind.KEEP_SCREEN_ON -> ""
    }

    val isDefaultValue = when (tool) {
        ReaderToolKind.FONT_SIZE -> fontSizePx == REFERENCE_PAGINATION_FONT_SIZE_PX
        ReaderToolKind.LETTER_SPACING -> letterSpacingOffset == 0f
        ReaderToolKind.LINE_SPACING -> lineSpacingOffset == 0
        ReaderToolKind.VERTICAL_OFFSET -> verticalOffsetDp == 0
        ReaderToolKind.CATEGORY,
        ReaderToolKind.KEEP_SCREEN_ON -> true
    }

    val canDecrease = when (tool) {
        ReaderToolKind.FONT_SIZE -> fontSizePx > 28
        ReaderToolKind.LETTER_SPACING -> letterSpacingOffset > -5.0f
        ReaderToolKind.LINE_SPACING -> lineSpacingOffset > -24
        ReaderToolKind.VERTICAL_OFFSET -> true
        ReaderToolKind.CATEGORY,
        ReaderToolKind.KEEP_SCREEN_ON -> false
    }

    val canIncrease = when (tool) {
        ReaderToolKind.FONT_SIZE -> fontSizePx < 68
        ReaderToolKind.LETTER_SPACING -> letterSpacingOffset < 25.0f
        ReaderToolKind.LINE_SPACING -> lineSpacingOffset < 60
        ReaderToolKind.VERTICAL_OFFSET -> true
        ReaderToolKind.CATEGORY,
        ReaderToolKind.KEEP_SCREEN_ON -> false
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(1.dp, themeColor.copy(alpha = 0.28f)),
        shadowElevation = 0.dp,
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .widthIn(min = 280.dp, max = 336.dp)
            .pointerInput(Unit) { detectTapGestures { } }
            .testTag("reader_live_adjustment_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Başlık satırı
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = iconForReaderTool(tool),
                    contentDescription = tool.label,
                    tint = themeColor,
                    modifier = Modifier.size(21.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tool.label,
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFF0F172A)
                    ),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(Color(0xFFDC2626))
                        .clickable(onClick = onDismiss)
                        .testTag("reader_live_panel_close"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Kapat",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            // 4 araç arasında hızlı geçiş şeridi
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                adjustmentTools.forEach { tabTool ->
                    val isSelected = tabTool == tool
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) themeColor else Color(0xFFF1F5F9))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = themeColor),
                                onClick = { onSelectTool(tabTool) }
                            )
                            .testTag("reader_live_tab_${tabTool.key}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tabTool.shortLabel,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (isSelected) Color.White else Color(0xFF475569)
                            ),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // Büyük − / Canlı Değer / + Kontrolü
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Azalt / Yukarı düğmesi
                Box(
                    modifier = Modifier
                        .size(width = 66.dp, height = 60.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (canDecrease) themeColor.copy(alpha = 0.10f) else Color(0xFFF8FAFC))
                        .border(
                            width = 1.dp,
                            color = if (canDecrease) themeColor.copy(alpha = 0.28f) else Color(0xFFE2E8F0),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable(
                            enabled = canDecrease,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = themeColor),
                            onClick = {
                                when (tool) {
                                    ReaderToolKind.FONT_SIZE -> ActiveReaderToolsController.changeFontSize(-4)
                                    ReaderToolKind.LETTER_SPACING -> ActiveReaderToolsController.changeLetterSpacing(-0.5f)
                                    ReaderToolKind.LINE_SPACING -> ActiveReaderToolsController.changeLineSpacing(-2)
                                    ReaderToolKind.VERTICAL_OFFSET -> ActiveReaderToolsController.changeVerticalOffset(-3)
                                    ReaderToolKind.CATEGORY,
                                    ReaderToolKind.KEEP_SCREEN_ON -> Unit
                                }
                            }
                        )
                        .testTag("reader_live_minus_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "−",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = if (tool == ReaderToolKind.VERTICAL_OFFSET) 22.sp else 26.sp,
                                lineHeight = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (canDecrease) Color(0xFF0F172A) else Color(0xFFCBD5E1)
                            )
                        )
                        if (tool == ReaderToolKind.VERTICAL_OFFSET) {
                            Text(
                                text = "Yukarı",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF475569)
                                )
                            )
                        }
                    }
                }

                // Canlı değer göstergesi
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = formattedValue,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDefaultValue) Color(0xFF0F172A) else themeColor
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("reader_live_value_text")
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = defaultLabel,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        ),
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }

                // Artır / Aşağı düğmesi
                Box(
                    modifier = Modifier
                        .size(width = 66.dp, height = 60.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (canIncrease) themeColor.copy(alpha = 0.12f) else Color(0xFFF8FAFC))
                        .border(
                            width = 1.dp,
                            color = if (canIncrease) themeColor.copy(alpha = 0.34f) else Color(0xFFE2E8F0),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable(
                            enabled = canIncrease,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = themeColor),
                            onClick = {
                                when (tool) {
                                    ReaderToolKind.FONT_SIZE -> ActiveReaderToolsController.changeFontSize(4)
                                    ReaderToolKind.LETTER_SPACING -> ActiveReaderToolsController.changeLetterSpacing(0.5f)
                                    ReaderToolKind.LINE_SPACING -> ActiveReaderToolsController.changeLineSpacing(2)
                                    ReaderToolKind.VERTICAL_OFFSET -> ActiveReaderToolsController.changeVerticalOffset(3)
                                    ReaderToolKind.CATEGORY,
                                    ReaderToolKind.KEEP_SCREEN_ON -> Unit
                                }
                            }
                        )
                        .testTag("reader_live_plus_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "+",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = if (tool == ReaderToolKind.VERTICAL_OFFSET) 22.sp else 26.sp,
                                lineHeight = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (canIncrease) themeColor else Color(0xFFCBD5E1)
                            )
                        )
                        if (tool == ReaderToolKind.VERTICAL_OFFSET) {
                            Text(
                                text = "Aşağı",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = themeColor
                                )
                            )
                        }
                    }
                }
            }

            // Sıfırlama düğmesi
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (!isDefaultValue) themeColor.copy(alpha = 0.10f) else Color(0xFFF8FAFC))
                    .border(
                        width = 1.dp,
                        color = if (!isDefaultValue) themeColor.copy(alpha = 0.30f) else Color(0xFFE2E8F0),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable(
                        enabled = !isDefaultValue,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = themeColor),
                        onClick = {
                            when (tool) {
                                ReaderToolKind.FONT_SIZE -> ActiveReaderToolsController.resetFontSize()
                                ReaderToolKind.LETTER_SPACING -> ActiveReaderToolsController.resetLetterSpacing()
                                ReaderToolKind.LINE_SPACING -> ActiveReaderToolsController.resetLineSpacing()
                                ReaderToolKind.VERTICAL_OFFSET -> ActiveReaderToolsController.resetVerticalOffset()
                                ReaderToolKind.CATEGORY,
                                ReaderToolKind.KEEP_SCREEN_ON -> Unit
                            }
                        }
                    )
                    .testTag("reader_live_reset_btn"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.RestartAlt,
                    contentDescription = "Sıfırla",
                    tint = if (!isDefaultValue) themeColor else Color(0xFF94A3B8),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (!isDefaultValue) "Varsayılana Sıfırla" else "Varsayılan Değerde",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (!isDefaultValue) themeColor else Color(0xFF94A3B8)
                    )
                )
            }
        }
    }
}

@Composable
private fun ReaderEnlargedPillControl(
    tool: ReaderToolKind,
    palette: QuickAccessPalette,
    enlargedCornerStyle: ReaderEnlargedCornerStyle,
    themeColor: Color
) {
    val fontSizePx = ActiveReaderToolsController.fontSizePx
    val letterSpacingOffset = ActiveReaderToolsController.letterSpacingOffset
    val lineSpacingOffset = ActiveReaderToolsController.lineSpacingOffset
    val verticalOffsetDp = ActiveReaderToolsController.verticalOffsetDp

    val formattedValue = remember(tool, fontSizePx, letterSpacingOffset, lineSpacingOffset, verticalOffsetDp) {
        formatReaderToolValue(tool, fontSizePx, letterSpacingOffset, lineSpacingOffset, verticalOffsetDp)
    }

    val isDefaultValue = when (tool) {
        ReaderToolKind.FONT_SIZE -> fontSizePx == REFERENCE_PAGINATION_FONT_SIZE_PX
        ReaderToolKind.LETTER_SPACING -> letterSpacingOffset == 0f
        ReaderToolKind.LINE_SPACING -> lineSpacingOffset == 0
        ReaderToolKind.VERTICAL_OFFSET -> verticalOffsetDp == 0
        ReaderToolKind.CATEGORY,
        ReaderToolKind.KEEP_SCREEN_ON -> true
    }

    val canDecrease = when (tool) {
        ReaderToolKind.FONT_SIZE -> fontSizePx > 28
        ReaderToolKind.LETTER_SPACING -> letterSpacingOffset > -5.0f
        ReaderToolKind.LINE_SPACING -> lineSpacingOffset > -24
        ReaderToolKind.VERTICAL_OFFSET -> true
        ReaderToolKind.CATEGORY,
        ReaderToolKind.KEEP_SCREEN_ON -> false
    }

    val canIncrease = when (tool) {
        ReaderToolKind.FONT_SIZE -> fontSizePx < 68
        ReaderToolKind.LETTER_SPACING -> letterSpacingOffset < 25.0f
        ReaderToolKind.LINE_SPACING -> lineSpacingOffset < 60
        ReaderToolKind.VERTICAL_OFFSET -> true
        ReaderToolKind.CATEGORY,
        ReaderToolKind.KEEP_SCREEN_ON -> false
    }

    val outerCornerDp = enlargedCornerStyle.radiusDp.dp
    val innerCornerDp = (enlargedCornerStyle.radiusDp - 2).coerceAtLeast(3).dp
    val pillShape = RoundedCornerShape(outerCornerDp)
    val innerBadgeShape = RoundedCornerShape(innerCornerDp)

    val onReset: () -> Unit = {
        when (tool) {
            ReaderToolKind.FONT_SIZE -> ActiveReaderToolsController.resetFontSize()
            ReaderToolKind.LETTER_SPACING -> ActiveReaderToolsController.resetLetterSpacing()
            ReaderToolKind.LINE_SPACING -> ActiveReaderToolsController.resetLineSpacing()
            ReaderToolKind.VERTICAL_OFFSET -> ActiveReaderToolsController.resetVerticalOffset()
            ReaderToolKind.CATEGORY,
            ReaderToolKind.KEEP_SCREEN_ON -> Unit
        }
    }

    val isVerticalPill = tool == ReaderToolKind.LINE_SPACING || tool == ReaderToolKind.VERTICAL_OFFSET

    Surface(
        shape = pillShape,
        color = palette.barBg,
        border = BorderStroke(1.2.dp, palette.barBorder),
        shadowElevation = 0.dp,
        modifier = Modifier
            .pointerInput(Unit) { detectTapGestures { } }
            .testTag("reader_enlarged_pill")
    ) {
        if (!isVerticalPill) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(68.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(innerBadgeShape)
                        .clickable(
                            enabled = canDecrease,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true, color = themeColor),
                            onClick = {
                                when (tool) {
                                    ReaderToolKind.FONT_SIZE -> ActiveReaderToolsController.changeFontSize(-4)
                                    ReaderToolKind.LETTER_SPACING -> ActiveReaderToolsController.changeLetterSpacing(-0.5f)
                                    else -> Unit
                                }
                            }
                        )
                        .testTag("reader_live_minus_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "−",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (canDecrease) palette.iconTint else palette.disabledIconTint
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(32.dp)
                        .background(palette.dividerColor)
                )

                Box(
                    modifier = Modifier
                        .widthIn(min = 96.dp)
                        .height(68.dp)
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                        .clip(innerBadgeShape)
                        .background(if (!isDefaultValue) palette.activeBg else Color.Transparent)
                        .clickable(
                            enabled = !isDefaultValue,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true, color = themeColor),
                            onClick = onReset
                        )
                        .padding(horizontal = 12.dp)
                        .testTag("reader_live_value_text"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = formattedValue,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (!isDefaultValue) palette.activeIconTint else palette.iconTint
                        ),
                        maxLines = 1,
                        softWrap = false,
                        textAlign = TextAlign.Center
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(32.dp)
                        .background(palette.dividerColor)
                )

                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(innerBadgeShape)
                        .clickable(
                            enabled = canIncrease,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true, color = themeColor),
                            onClick = {
                                when (tool) {
                                    ReaderToolKind.FONT_SIZE -> ActiveReaderToolsController.changeFontSize(4)
                                    ReaderToolKind.LETTER_SPACING -> ActiveReaderToolsController.changeLetterSpacing(0.5f)
                                    else -> Unit
                                }
                            }
                        )
                        .testTag("reader_live_plus_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (canIncrease) palette.iconTint else palette.disabledIconTint
                        )
                    )
                }
            }
        } else {
            val isVerticalOffset = tool == ReaderToolKind.VERTICAL_OFFSET
            val topEnabled = if (isVerticalOffset) canDecrease else canIncrease
            val bottomEnabled = if (isVerticalOffset) canIncrease else canDecrease

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(84.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(66.dp)
                        .clip(innerBadgeShape)
                        .clickable(
                            enabled = topEnabled,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true, color = themeColor),
                            onClick = {
                                if (isVerticalOffset) {
                                    ActiveReaderToolsController.changeVerticalOffset(-3)
                                } else {
                                    ActiveReaderToolsController.changeLineSpacing(2)
                                }
                            }
                        )
                        .testTag(if (isVerticalOffset) "reader_live_minus_btn" else "reader_live_plus_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = if (isVerticalOffset) "Yukarı" else "Satır Aralığını Artır",
                        tint = if (topEnabled) palette.iconTint else palette.disabledIconTint,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(1.dp)
                        .background(palette.dividerColor)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .clip(innerBadgeShape)
                        .background(if (!isDefaultValue) palette.activeBg else Color.Transparent)
                        .clickable(
                            enabled = !isDefaultValue,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true, color = themeColor),
                            onClick = onReset
                        )
                        .testTag("reader_live_value_text"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = formattedValue,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (!isDefaultValue) palette.activeIconTint else palette.iconTint
                        ),
                        maxLines = 1,
                        softWrap = false,
                        textAlign = TextAlign.Center
                    )
                }

                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(1.dp)
                        .background(palette.dividerColor)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(66.dp)
                        .clip(innerBadgeShape)
                        .clickable(
                            enabled = bottomEnabled,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true, color = themeColor),
                            onClick = {
                                if (isVerticalOffset) {
                                    ActiveReaderToolsController.changeVerticalOffset(3)
                                } else {
                                    ActiveReaderToolsController.changeLineSpacing(-2)
                                }
                            }
                        )
                        .testTag(if (isVerticalOffset) "reader_live_plus_btn" else "reader_live_minus_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = if (isVerticalOffset) "Aşağı" else "Satır Aralığını Azalt",
                        tint = if (bottomEnabled) palette.iconTint else palette.disabledIconTint,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ReaderModeSetSlot(
    isVertical: Boolean,
    buttonSize: Dp,
    palette: QuickAccessPalette,
    onInteraction: () -> Unit
) {
    val modes = remember {
        listOf(
            ReaderContentMode.ARAPCA,
            ReaderContentMode.OKUNUSU,
            ReaderContentMode.ANLAM
        )
    }
    val isReaderOpen = ActiveReaderModeController.isReaderOpen
    val currentMode = ActiveReaderModeController.currentMode
    val availableModes = ActiveReaderModeController.availableModes
    val pillShape = RoundedCornerShape(7.dp)

    if (isVertical) {
        Column(
            modifier = Modifier
                .width(buttonSize)
                .height(88.dp)
                .padding(horizontal = 4.dp, vertical = 3.dp)
                .testTag("qa_bar_slot_${QUICK_ACTION_READER_MODE_SET_ID}"),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            modes.forEach { mode ->
                val isEnabled = isReaderOpen && availableModes.contains(mode)
                val isSelected = isReaderOpen && currentMode == mode && isEnabled
                ReaderModeMiniPill(
                    mode = mode,
                    isEnabled = isEnabled,
                    isSelected = isSelected,
                    palette = palette,
                    shape = pillShape,
                    modifier = Modifier
                        .width(32.dp)
                        .height(26.dp),
                    onClick = {
                        onInteraction()
                        ActiveReaderModeController.requestModeChange(mode)
                    }
                )
            }
        }
    } else {
        Row(
            modifier = Modifier
                .height(buttonSize)
                .width(88.dp)
                .padding(horizontal = 3.dp, vertical = 4.dp)
                .testTag("qa_bar_slot_${QUICK_ACTION_READER_MODE_SET_ID}"),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            modes.forEach { mode ->
                val isEnabled = isReaderOpen && availableModes.contains(mode)
                val isSelected = isReaderOpen && currentMode == mode && isEnabled
                ReaderModeMiniPill(
                    mode = mode,
                    isEnabled = isEnabled,
                    isSelected = isSelected,
                    palette = palette,
                    shape = pillShape,
                    modifier = Modifier
                        .width(26.dp)
                        .height(32.dp),
                    onClick = {
                        onInteraction()
                        ActiveReaderModeController.requestModeChange(mode)
                    }
                )
            }
        }
    }
}

@Composable
private fun ReaderModeMiniPill(
    mode: ReaderContentMode,
    isEnabled: Boolean,
    isSelected: Boolean,
    palette: QuickAccessPalette,
    shape: Shape,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bgColor = when {
        isSelected -> palette.activeBg
        isEnabled -> palette.iconTint.copy(alpha = 0.08f)
        else -> Color.Transparent
    }
    val textColor = when {
        !isEnabled -> palette.disabledIconTint
        isSelected -> palette.activeIconTint
        else -> palette.iconTint
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .clickable(
                enabled = isEnabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .semantics { contentDescription = mode.label }
            .testTag("qa_reader_mode_${mode.storageKey}"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = mode.shortLabel,
            style = TextStyle(
                fontFamily = LocalTurkishFontFamily.current,
                fontSize = 11.sp,
                lineHeight = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = textColor
            ),
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun QuickAccessSlotButton(
    item: QuickAccessItem,
    buttonSize: Dp,
    palette: QuickAccessPalette,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        enabled = item.isEnabled,
        modifier = Modifier
            .size(buttonSize)
            .background(
                if (item.isActive) palette.activeBg else Color.Transparent,
                CircleShape
            )
            .testTag("qa_bar_slot_${item.id}")
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = item.title,
            tint = when {
                !item.isEnabled -> palette.disabledIconTint
                item.isActive -> palette.activeIconTint
                else -> palette.iconTint
            },
            modifier = Modifier.size(18.dp)
        )
    }
}
