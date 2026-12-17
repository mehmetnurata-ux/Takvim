package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.ui.components.AppConfirmationDialog
import com.example.ui.components.BookReaderPage
import com.example.ui.components.InReaderSearchDialog
import com.example.ui.components.ReaderContentMode
import com.example.ui.components.ReaderPassageBlock
import com.example.ui.components.ReaderStyleConfig
import com.example.ui.components.ReadingFilterDialog

@Composable
internal fun BoxScope.ReaderTopOverlayBar(
    isFullScreenMode: Boolean,
    isEditMode: Boolean,
    isScrolledAwayFromTop: Boolean,
    topBarEstimatedHeight: Dp,
    readModeTopBarHeight: Dp,
    topBarHeight: Dp,
    shadowAlpha: Float,
    topBarContentColor: Color,
    iconColorByScroll: Color,
    themeColor: Color,
    hasNotificationEnabled: Boolean,
    showDeleteAction: Boolean,
    filterActive: Boolean,
    filterColor: Color,
    onSaveEdit: () -> Unit,
    onEnterEditMode: () -> Unit,
    onDeleteClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onSearchClick: () -> Unit,
    onFilterClick: () -> Unit,
    onCloseClick: () -> Unit
) {
    AnimatedVisibility(
        visible = isFullScreenMode && !isEditMode && isScrolledAwayFromTop,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = Modifier
            .align(Alignment.TopCenter)
            .zIndex(15f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(topBarEstimatedHeight)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.55f),
                            Color.Black.copy(alpha = 0.38f),
                            Color.Black.copy(alpha = 0.20f),
                            Color.Black.copy(alpha = 0.06f),
                            Color.Transparent
                        )
                    )
                )
        )
    }

    AnimatedVisibility(
        visible = !isFullScreenMode || isEditMode,
        enter = fadeIn() + slideInVertically { -it },
        exit = fadeOut() + slideOutVertically { -it },
        modifier = Modifier
            .align(Alignment.TopCenter)
            .zIndex(50f)
    ) {
        val activeTopBarContainerHeight = if (isEditMode) topBarEstimatedHeight else readModeTopBarHeight
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(activeTopBarContainerHeight)
                .background(Color.Transparent)
        ) {
            if (shadowAlpha > 0.001f) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer { alpha = shadowAlpha }
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.55f),
                                    Color.Black.copy(alpha = 0.38f),
                                    Color.Black.copy(alpha = 0.20f),
                                    Color.Black.copy(alpha = 0.06f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (isFullScreenMode) Modifier else Modifier.statusBarsPadding())
                    .height(topBarHeight)
            ) {
                val isCompactWidth = maxWidth < 380.dp
                val horizontalPadding = if (isEditMode || !isCompactWidth) 16.dp else 12.dp
                val actionIconSize = 18.dp
                val actionIconPadH = if (isCompactWidth) 4.dp else 6.dp

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = horizontalPadding),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isEditMode) "DÜZENLEME MODU" else "OKUMA SAYFASI",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = topBarContentColor
                            ),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .testTag("reader_top_bar_title")
                        )

                        if (isEditMode) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Kaydet",
                                tint = Color(0xFF16A34A),
                                modifier = Modifier
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = onSaveEdit
                                    )
                                    .padding(8.dp)
                                    .size(18.dp)
                                    .testTag("edit_header_save_tick")
                            )
                        } else {
                            Spacer(modifier = Modifier.width(if (isCompactWidth) 2.dp else 4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(0.dp)
                            ) {
                                if (ElementVisibilityManager.showEditButton) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit",
                                        tint = iconColorByScroll,
                                        modifier = Modifier
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null,
                                                onClick = onEnterEditMode
                                            )
                                            .padding(horizontal = actionIconPadH, vertical = 8.dp)
                                            .size(actionIconSize)
                                            .testTag("reader_icon_edit")
                                    )
                                }
                                if (showDeleteAction) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = Color(0xFFEF4444),
                                        modifier = Modifier
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null,
                                                onClick = onDeleteClick
                                            )
                                            .padding(horizontal = actionIconPadH, vertical = 8.dp)
                                            .size(actionIconSize)
                                            .testTag("reader_icon_delete")
                                    )
                                }
                                Icon(
                                    imageVector = if (hasNotificationEnabled) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                                    contentDescription = "Bildirim",
                                    tint = if (hasNotificationEnabled && !isScrolledAwayFromTop) themeColor else iconColorByScroll,
                                    modifier = Modifier
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            onClick = onNotificationClick
                                        )
                                        .padding(horizontal = actionIconPadH, vertical = 8.dp)
                                        .size(actionIconSize)
                                        .testTag("reader_icon_notification")
                                )
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Bölüm İçi Arama",
                                    tint = iconColorByScroll,
                                    modifier = Modifier
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            onClick = onSearchClick
                                        )
                                        .padding(horizontal = actionIconPadH, vertical = 8.dp)
                                        .size(actionIconSize)
                                        .testTag("reader_icon_search")
                                )
                                if (ElementVisibilityManager.showFilterButton) {
                                    Icon(
                                        imageVector = Icons.Default.Visibility,
                                        contentDescription = "Göz Koruma",
                                        tint = if (filterActive) filterColor else iconColorByScroll,
                                        modifier = Modifier
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null,
                                                onClick = onFilterClick
                                            )
                                            .padding(horizontal = actionIconPadH, vertical = 8.dp)
                                            .size(actionIconSize)
                                            .testTag("reader_icon_filter")
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    if (isEditMode || ElementVisibilityManager.showCloseButton) {
                        Box(
                            modifier = Modifier
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = onCloseClick
                                )
                                .padding(vertical = 7.dp)
                                .size(20.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(Color(0xFFDC2626))
                                .testTag("reader_icon_close"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Kapat",
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun BoxScope.ReaderModalOverlays(
    showInReaderSearchDialog: Boolean,
    isEditMode: Boolean,
    zikirKey: String,
    cardTitle: String,
    allPassages: List<ReaderPassageBlock>,
    hasBeenEdited: Boolean,
    styleConfig: ReaderStyleConfig,
    paginationWidthPx: Int,
    paginationHeightPx: Int,
    userNoteText: String,
    currentPaginatedPages: List<BookReaderPage>,
    contentMode: ReaderContentMode,
    themeColor: Color,
    onSelectSearchResult: (ReaderContentMode, Int) -> Unit,
    onDismissSearch: () -> Unit,
    showFilterDialog: Boolean,
    topBarEstimatedHeight: Dp,
    filterActive: Boolean,
    filterIntensity: Float,
    filterColorIndex: Int,
    onFilterActiveChange: (Boolean) -> Unit,
    onFilterIntensityChange: (Float) -> Unit,
    onFilterColorIndexChange: (Int) -> Unit,
    onDismissFilter: () -> Unit,
    showImageViewer: Boolean,
    visualNoteImageUris: List<String>,
    selectedImageIndex: Int,
    onDismissImageViewer: () -> Unit,
    showDeleteDialog: Boolean,
    onConfirmDelete: () -> Unit,
    onDismissDelete: () -> Unit,
    showCategoryPlacementScreen: Boolean,
    categoryPlacementData: CategoryPlacementData,
    onDismissCategoryPlacement: () -> Unit
) {
    if (showInReaderSearchDialog && !isEditMode) {
        InReaderSearchDialog(
            sectionTitle = cardTitle.ifBlank { "Okuma Sayfası" },
            pages = currentPaginatedPages,
            contentMode = contentMode,
            themeColor = themeColor,
            onSelectPage = { pageIdx -> onSelectSearchResult(contentMode, pageIdx) },
            onDismiss = onDismissSearch,
            zikirKey = zikirKey,
            allPassages = allPassages,
            hasBeenEdited = hasBeenEdited,
            styleConfig = styleConfig,
            paginationWidthPx = paginationWidthPx,
            paginationHeightPx = paginationHeightPx,
            userNoteText = userNoteText,
            onSelectSearchResult = onSelectSearchResult
        )
    }

    if (showFilterDialog) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(110f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissFilter
                )
        )
    }

    AnimatedVisibility(
        visible = showFilterDialog,
        enter = fadeIn() + slideInVertically { -it },
        exit = fadeOut() + slideOutVertically { -it },
        modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(top = topBarEstimatedHeight)
            .zIndex(120f)
    ) {
        ReadingFilterDialog(
            themeColor = themeColor,
            isActive = filterActive,
            onActiveChange = onFilterActiveChange,
            intensity = filterIntensity,
            onIntensityChange = onFilterIntensityChange,
            colorIndex = filterColorIndex,
            onColorIndexChange = onFilterColorIndexChange,
            onDismiss = onDismissFilter
        )
    }

    if (showImageViewer && visualNoteImageUris.isNotEmpty()) {
        ImageViewerDialog(
            imageUris = visualNoteImageUris,
            initialIndex = selectedImageIndex,
            onDismiss = onDismissImageViewer
        )
    }

    if (showDeleteDialog) {
        AppConfirmationDialog(
            title = "Silme Onayı",
            message = "\"${if (cardTitle.isNotBlank()) cardTitle else "Bu zikri"}\" silmek istediğinizden emin misiniz?",
            confirmText = "SİL",
            onConfirm = onConfirmDelete,
            onDismiss = onDismissDelete,
            themeColor = themeColor
        )
    }

    if (showCategoryPlacementScreen) {
        CategoryPlacementScreen(
            data = categoryPlacementData,
            themeColor = themeColor,
            onDismiss = onDismissCategoryPlacement,
            modifier = Modifier
                .fillMaxSize()
                .zIndex(200f)
        )
    }
}

@Composable
internal fun AttachReaderControllersBridge(
    zikirKey: String,
    isEditMode: Boolean,
    isModalOverlayOpen: Boolean,
    contentMode: ReaderContentMode,
    activeToolsScopeKey: String,
    availableReaderModes: List<ReaderContentMode>,
    fontSizePx: Int,
    effectiveArabicLetterSpacingOffset: Float,
    effectiveArabicLineSpacingOffset: Int,
    textVerticalOffsetDp: Int,
    keepScreenOn: Boolean,
    showMiniCounter: Boolean,
    onToggleKeepScreenOn: () -> Unit,
    onToggleMiniCounter: () -> Unit,
    onSelectMode: (ReaderContentMode) -> Unit,
    onOpenCategory: () -> Unit,
    onOpenSearch: () -> Unit,
    onChangeFontSize: (Int) -> Unit,
    onResetFontSize: () -> Unit,
    onChangeLetterSpacing: (Float) -> Unit,
    onResetLetterSpacing: () -> Unit,
    onChangeLineSpacing: (Int) -> Unit,
    onResetLineSpacing: () -> Unit,
    onChangeVerticalOffset: (Int) -> Unit,
    onResetVerticalOffset: () -> Unit
) {
    val latestSelectMode by rememberUpdatedState(onSelectMode)
    val latestOpenCategory by rememberUpdatedState(onOpenCategory)
    val latestOpenSearch by rememberUpdatedState(onOpenSearch)
    val latestToggleKeepScreenOn by rememberUpdatedState(onToggleKeepScreenOn)
    val latestToggleMiniCounter by rememberUpdatedState(onToggleMiniCounter)
    val latestChangeFontSize by rememberUpdatedState(onChangeFontSize)
    val latestResetFontSize by rememberUpdatedState(onResetFontSize)
    val latestChangeLetterSpacing by rememberUpdatedState(onChangeLetterSpacing)
    val latestResetLetterSpacing by rememberUpdatedState(onResetLetterSpacing)
    val latestChangeLineSpacing by rememberUpdatedState(onChangeLineSpacing)
    val latestResetLineSpacing by rememberUpdatedState(onResetLineSpacing)
    val latestChangeVerticalOffset by rememberUpdatedState(onChangeVerticalOffset)
    val latestResetVerticalOffset by rememberUpdatedState(onResetVerticalOffset)

    LaunchedEffect(zikirKey, contentMode, availableReaderModes, isEditMode) {
        if (!isEditMode) {
            com.example.ui.components.ActiveReaderModeController.attach(
                zikirKey = zikirKey,
                mode = contentMode,
                available = availableReaderModes,
                onSelectMode = { targetMode -> latestSelectMode(targetMode) }
            )
        } else {
            com.example.ui.components.ActiveReaderModeController.detach(zikirKey)
        }
    }

    LaunchedEffect(
        zikirKey,
        contentMode,
        activeToolsScopeKey,
        isEditMode,
        isModalOverlayOpen,
        fontSizePx,
        effectiveArabicLetterSpacingOffset,
        effectiveArabicLineSpacingOffset,
        textVerticalOffsetDp,
        keepScreenOn,
        showMiniCounter
    ) {
        if (!isEditMode && !isModalOverlayOpen) {
            com.example.ui.components.ActiveReaderToolsController.attach(
                zikirKey = zikirKey,
                fontSizePx = fontSizePx,
                letterSpacingOffset = effectiveArabicLetterSpacingOffset,
                lineSpacingOffset = effectiveArabicLineSpacingOffset,
                verticalOffsetDp = textVerticalOffsetDp,
                onOpenCategory = { latestOpenCategory() },
                onChangeFontSize = { delta -> latestChangeFontSize(delta) },
                onResetFontSize = { latestResetFontSize() },
                onChangeLetterSpacing = { delta -> latestChangeLetterSpacing(delta) },
                onResetLetterSpacing = { latestResetLetterSpacing() },
                onChangeLineSpacing = { delta -> latestChangeLineSpacing(delta) },
                onResetLineSpacing = { latestResetLineSpacing() },
                onChangeVerticalOffset = { delta -> latestChangeVerticalOffset(delta) },
                onResetVerticalOffset = { latestResetVerticalOffset() },
                onOpenSearch = { latestOpenSearch() },
                keepScreenOn = keepScreenOn,
                showMiniCounter = showMiniCounter,
                onToggleKeepScreenOn = { latestToggleKeepScreenOn() },
                onToggleMiniCounter = { latestToggleMiniCounter() }
            )
        } else {
            com.example.ui.components.ActiveReaderToolsController.detach(zikirKey)
        }
    }

    DisposableEffect(zikirKey) {
        onDispose {
            com.example.ui.components.ActiveReaderModeController.detach(zikirKey)
            com.example.ui.components.ActiveReaderToolsController.detach(zikirKey)
        }
    }
}
