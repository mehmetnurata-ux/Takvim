@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.example.ui.screens

import com.example.ui.components.ZeroPaddingOutlinedTextField
import com.example.ui.components.SectionAlignmentSelector
import com.example.ui.components.getTurkishTextAlign
import com.example.ui.components.getArabicTextAlign

import com.example.ui.components.AppConfirmationDialog
import com.example.ui.components.AppTopBar
import com.example.ui.components.HtmlText
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.unit.em

import android.app.Activity
import android.net.Uri
import androidx.compose.material.icons.filled.Visibility
import com.example.ui.components.ReadingFilterDialog
import com.example.ui.screens.ReadingFilterManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.zIndex
import androidx.compose.material3.*

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import com.example.notification.ZikirNotification
import com.example.notification.ZikirReminderManager

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.Job
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.ui.components.SelectableTextReader
import com.example.ui.components.TextSelectionState
import android.content.ClipboardManager
import android.content.ClipData
import android.content.Context
import android.widget.Toast
import android.content.Intent
import com.example.ui.components.SubPageTopBar
import com.example.ui.theme.PureWhite
import com.example.ui.theme.LocalArabicFontFamily
import com.example.ui.theme.LocalTurkishFontFamily
import kotlin.math.abs

private val htmlRegex = Regex("<[^>]*>")

/**
 * Screen displaying the Categories list for Kayıtlar (Records) or Ezberler (Memorization).
 */
@Composable
fun CategoryListScreen(
    categoryType: String, // "records" or "memorization"
    headingTitle: String, // "Aylık Notlar kategorileri" or "Özel Notlarım kategorileri"
    themeColor: Color,
    cardColorId: String = "slate",
    isMixedColors: Boolean = false,
    cardViewMode: String = "full",
    searchQuery: String = "",
    listState: LazyListState = rememberLazyListState(),
    onCategoryClick: (CategoryItem) -> Unit,
    onAddCategoryClick: () -> Unit,
    onScrollStateChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val isLandscape = androidx.compose.ui.platform.LocalConfiguration.current.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val topBarEstimatedHeight = statusBarHeight + 56.dp

    var draggedCategoryId by remember { mutableStateOf<String?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    var isSettling by remember { mutableStateOf(false) }
    val settleAnim = remember { Animatable(0f) }

    var isHeaderVisible by remember { mutableStateOf(false) }
    var isGestureActive by remember { mutableStateOf(false) }
    var activeGestureCanToggleHeader by remember { mutableStateOf(false) }
    var activeGestureHandledToggle by remember { mutableStateOf(false) }

    val isScrolledAwayFromTop by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }

    LaunchedEffect(isScrolledAwayFromTop) {
        onScrollStateChange(isScrolledAwayFromTop)
    }

    LaunchedEffect(listState.isScrollInProgress) {
        if (!listState.isScrollInProgress) {
            isGestureActive = false
            activeGestureHandledToggle = false
        }
    }

    LaunchedEffect(isHeaderVisible) {
        if (!isHeaderVisible && listState.firstVisibleItemIndex == 0) {
            listState.scrollToItem(0, 0)
        }
    }

    val nestedScrollConnection = remember(listState, isHeaderVisible, draggedCategoryId) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (draggedCategoryId != null) return Offset.Zero
                val delta = available.y
                if (!isGestureActive) {
                    if (source == NestedScrollSource.Drag) {
                        isGestureActive = true
                        activeGestureHandledToggle = false
                        activeGestureCanToggleHeader = (listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset <= 2)
                    }
                }

                // Bir önceki adımda başlık açma veya kapama işlemi tetiklendiyse gesture bitene kadar tüm kaydırmayı tüket
                if (activeGestureHandledToggle) {
                    return Offset(0f, available.y)
                }

                if (source == NestedScrollSource.Drag) {
                    if (isHeaderVisible) {
                        // Başlık açıkken yukarı kaydırıldığında (gizlemek için):
                        // Listenin kaymasını önlemek için yukarı kaydırma delta'sını en baştan itibaren tamamen tüket!
                        if (delta < 0f) {
                            if (delta < -4f) {
                                isHeaderVisible = false
                                activeGestureHandledToggle = true
                                coroutineScope.launch {
                                    listState.scrollToItem(0, 0)
                                }
                            }
                            return Offset(0f, available.y)
                        }
                    } else if (activeGestureCanToggleHeader) {
                        // Sadece hareket en üstteyken ve durmuşken başlayan aşağı kaydırışta başlığı açar
                        if (delta > 6f) {
                            isHeaderVisible = true
                            activeGestureHandledToggle = true
                            coroutineScope.launch {
                                listState.scrollToItem(0, 0)
                            }
                            return Offset(0f, available.y)
                        }
                    }
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (activeGestureHandledToggle) {
                    activeGestureHandledToggle = false
                    isGestureActive = false
                    return available // Fling'i tüket ki sayfa kayması olmasın
                }
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                activeGestureHandledToggle = false
                isGestureActive = false
                return Velocity.Zero
            }
        }
    }

    val categories = CategoryDataStore.getCategories(categoryType)

    val filteredCategories = if (searchQuery.isBlank()) {
        categories
    } else {
        val query = searchQuery.trim().lowercase(java.util.Locale("tr"))
        categories.filter { category ->
            category.name.lowercase(java.util.Locale("tr")).contains(query) ||
            category.zikirs.any { zikir ->
                zikir.title.lowercase(java.util.Locale("tr")).contains(query) ||
                zikir.arabicReading1.lowercase(java.util.Locale("tr")).contains(query) ||
                zikir.arabicReading2.lowercase(java.util.Locale("tr")).contains(query) ||
                zikir.turkishTranslation.lowercase(java.util.Locale("tr")).contains(query) ||
                zikir.virtuesAndSecrets.lowercase(java.util.Locale("tr")).contains(query)
            }
        }
    }

    val headerCardColor = getCardBackgroundColor(
        index = 0,
        isMixedColors = isMixedColors,
        cardColorId = cardColorId
    )

    val bottomNavInset = com.example.ui.components.LocalBottomNavOverlayHeight.current
    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(nestedScrollConnection)
            .filterBackground()
            .testTag("category_list_screen_$categoryType"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = topBarEstimatedHeight + 12.dp,
            bottom = 24.dp + bottomNavInset
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Pull-down reveal Category Card (like CategoryDetailScreen) with Title, Count and Add Category (+) Button on far right
        item {
            AnimatedVisibility(
                visible = isHeaderVisible,
                enter = expandVertically(animationSpec = tween(280)) + fadeIn(animationSpec = tween(280)),
                exit = shrinkVertically(animationSpec = tween(280)) + fadeOut(animationSpec = tween(280))
            ) {
                Box(modifier = Modifier.padding(bottom = 6.dp)) {
                    CategoryListHeaderCard(
                        title = headingTitle,
                        categoryCount = categories.size,
                        backgroundColor = headerCardColor,
                        onAddCategoryClick = onAddCategoryClick
                    )
                }
            }
        }

        // List of category cards
        if (categories.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectVerticalDragGestures { _, dragAmount ->
                                if (dragAmount < -5f) {
                                    isHeaderVisible = false
                                } else if (dragAmount > 5f) {
                                    isHeaderVisible = true
                                }
                            }
                        }
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(themeColor.copy(alpha = 0.10f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = null,
                                tint = themeColor,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Henüz kategori eklenmedi",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFF64748B)
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Yukarıdaki + butonuna basarak ilk kategorinizi oluşturun.",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 13.sp,
                                color = Color(0xFF94A3B8),
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }
            }
        } else if (filteredCategories.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectVerticalDragGestures { _, dragAmount ->
                                if (dragAmount < -5f) {
                                    isHeaderVisible = false
                                } else if (dragAmount > 5f) {
                                    isHeaderVisible = true
                                }
                            }
                        }
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(themeColor.copy(alpha = 0.10f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = null,
                                tint = themeColor,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Arama sonucu bulunamadı",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFF64748B)
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "\"$searchQuery\" ile eşleşen kategori veya not bulunamadı.",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 13.sp,
                                color = Color(0xFF94A3B8),
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }
            }
        } else {
            itemsIndexed(
                filteredCategories,
                key = { _, item -> item.id },
                contentType = { _, _ -> "category_card" }
            ) { index, category ->
                val cardBgColor = getCardBackgroundColor(
                    index = index,
                    isMixedColors = isMixedColors,
                    cardColorId = cardColorId
                )
                val isDragging = draggedCategoryId == category.id
                val scale by animateFloatAsState(
                    targetValue = if (isDragging && !isSettling) 1.04f else 1.0f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "category_card_scale"
                )
                val elevation by animateDpAsState(
                    targetValue = if (isDragging && !isSettling) 14.dp else 0.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "category_card_elevation"
                )

                val isListScrolling = listState.isScrollInProgress
                val canReorder = searchQuery.isBlank() && ElementVisibilityManager.enableDragAndDrop && !isListScrolling

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (isDragging) {
                                Modifier
                            } else {
                                Modifier.animateItem(
                                    fadeInSpec = null,
                                    fadeOutSpec = null,
                                    placementSpec = spring(
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                        )
                        .zIndex(if (isDragging) 10f else 1f)
                        .graphicsLayer {
                            translationY = if (isDragging) {
                                if (isSettling) settleAnim.value else dragOffsetY
                            } else 0f
                            scaleX = scale
                            scaleY = scale
                            shadowElevation = elevation.toPx()
                        }
                        .pointerInput(category.id, canReorder) {
                            if (!canReorder) return@pointerInput
                            detectDragGesturesAfterLongPress(
                                onDragStart = {
                                    if (isSettling || isListScrolling) return@detectDragGesturesAfterLongPress
                                    draggedCategoryId = category.id
                                    dragOffsetY = 0f
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                },
                                onDrag = { change, dragAmount ->
                                    if (isSettling) return@detectDragGesturesAfterLongPress
                                    change.consume()
                                    dragOffsetY += dragAmount.y

                                    val visibleItems = listState.layoutInfo.visibleItemsInfo
                                    val currentInfo = visibleItems.find { it.key == category.id } ?: return@detectDragGesturesAfterLongPress
                                    val liveCategories = CategoryDataStore.getCategories(categoryType)
                                    val currentIndexInList = liveCategories.indexOfFirst { it.id == category.id }
                                    if (currentIndexInList == -1) return@detectDragGesturesAfterLongPress

                                    val draggedTop = currentInfo.offset + dragOffsetY
                                    val draggedBottom = draggedTop + currentInfo.size
                                    val swapThresholdBuffer = 8f

                                    var swapped = false
                                    if (currentIndexInList < liveCategories.lastIndex) {
                                        val targetCat = liveCategories[currentIndexInList + 1]
                                        val targetInfo = visibleItems.find { it.key == targetCat.id }
                                        if (targetInfo == null || currentInfo.offset <= targetInfo.offset) {
                                            val targetHalfway = targetInfo?.let { it.offset + (it.size * 0.5f) }
                                                ?: (currentInfo.offset + currentInfo.size * 1.1f)
                                            val offsetDiff = targetInfo?.let { (it.offset - currentInfo.offset).toFloat() }
                                                ?: currentInfo.size.toFloat()

                                            if (draggedBottom > targetHalfway + swapThresholdBuffer) {
                                                dragOffsetY -= offsetDiff
                                                CategoryDataStore.moveCategory(categoryType, currentIndexInList, currentIndexInList + 1, saveImmediately = false)
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                swapped = true
                                            }
                                        }
                                    }
                                    if (!swapped && currentIndexInList > 0) {
                                        val targetCat = liveCategories[currentIndexInList - 1]
                                        val targetInfo = visibleItems.find { it.key == targetCat.id }
                                        if (targetInfo == null || currentInfo.offset >= targetInfo.offset) {
                                            val targetHalfway = targetInfo?.let { it.offset + (it.size * 0.5f) }
                                                ?: (currentInfo.offset - currentInfo.size * 0.1f)
                                            val offsetDiff = targetInfo?.let { (it.offset - currentInfo.offset).toFloat() }
                                                ?: (-currentInfo.size.toFloat())

                                            if (draggedTop < targetHalfway - swapThresholdBuffer) {
                                                dragOffsetY -= offsetDiff
                                                CategoryDataStore.moveCategory(categoryType, currentIndexInList, currentIndexInList - 1, saveImmediately = false)
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        }
                                    }

                                    // Auto scroll when dragging near viewport edges
                                    val viewportHeight = listState.layoutInfo.viewportSize.height
                                    val topThreshold = if (isLandscape) 40f else (viewportHeight * 0.25f).coerceAtMost(topBarEstimatedHeight.toPx() + 24f)
                                    val bottomThreshold = if (isLandscape) viewportHeight - 40f else viewportHeight - (viewportHeight * 0.25f).coerceAtMost(80f)
                                    val currentTop = currentInfo.offset + dragOffsetY
                                    val currentBottom = currentTop + currentInfo.size

                                    if (currentTop < topThreshold) {
                                        val scrollDelta = (topThreshold - currentTop).coerceIn(4f, 20f)
                                        coroutineScope.launch { listState.scrollBy(-scrollDelta) }
                                    } else if (currentBottom > bottomThreshold) {
                                        val scrollDelta = (currentBottom - bottomThreshold).coerceIn(4f, 20f)
                                        coroutineScope.launch { listState.scrollBy(scrollDelta) }
                                    }
                                },
                                onDragEnd = {
                                    if (dragOffsetY == 0f) {
                                        draggedCategoryId = null
                                        isSettling = false
                                        context?.let { CategoryDataStore.saveToDb(it) }
                                    } else {
                                        coroutineScope.launch {
                                            isSettling = true
                                            val startVal = dragOffsetY
                                            settleAnim.snapTo(startVal)
                                            settleAnim.animateTo(
                                                targetValue = 0f,
                                                animationSpec = spring(
                                                    dampingRatio = 0.85f,
                                                    stiffness = 380f
                                                )
                                            )
                                            dragOffsetY = 0f
                                            draggedCategoryId = null
                                            isSettling = false
                                            context?.let { CategoryDataStore.saveToDb(it) }
                                        }
                                    }
                                },
                                onDragCancel = {
                                    if (dragOffsetY == 0f) {
                                        draggedCategoryId = null
                                        isSettling = false
                                        context?.let { CategoryDataStore.saveToDb(it) }
                                    } else {
                                        coroutineScope.launch {
                                            isSettling = true
                                            val startVal = dragOffsetY
                                            settleAnim.snapTo(startVal)
                                            settleAnim.animateTo(
                                                targetValue = 0f,
                                                animationSpec = spring(
                                                    dampingRatio = 0.85f,
                                                    stiffness = 380f
                                                )
                                            )
                                            dragOffsetY = 0f
                                            draggedCategoryId = null
                                            isSettling = false
                                            context?.let { CategoryDataStore.saveToDb(it) }
                                        }
                                    }
                                }
                            )
                        }
                ) {
                    CategoryCardItem(
                        category = category,
                        backgroundColor = cardBgColor,
                        isDragging = isDragging,
                        onClick = {
                            if (draggedCategoryId == null) {
                                onCategoryClick(category)
                            }
                        }
                    )
                }
            }
        }
    }
}

/**
 * Individual Category Card Item (Exact same look and feel as SettingItemCard)
 */
@Composable
fun CategoryCardItem(
    category: CategoryItem,
    backgroundColor: Color,
    isDragging: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 130.dp)
            .testTag("category_card_${category.id}")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = Color.White),
                onClick = onClick
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        border = if (isDragging) BorderStroke(2.dp, Color.White.copy(alpha = 0.9f)) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth().heightIn(min = 130.dp)) {
            // Optional cover image
            val hasCategoryCover = ElementVisibilityManager.showCustomCoverImages && category.coverImageUri != null
            if (hasCategoryCover) {
                AsyncImage(
                    model = category.coverImageUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            }
            CardVisualDepthOverlay(
                hasCoverImage = hasCategoryCover,
                cornerRadius = 20.dp,
                modifier = Modifier.matchParentSize()
            )

            // Title and zikir count aligned to bottom-left
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 130.dp)
                    .padding(20.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = category.name.replace(htmlRegex, "").uppercase(),
                    style = TextStyle(
                        fontFamily = LocalTurkishFontFamily.current,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        lineHeight = 24.sp,
                        color = Color.White
                    ),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("category_title_${category.id}")
                )

                val isSaadetudDareynFamily = category.id == "saadetud_dareyn_category" ||
                        category.id == "efdalus_salavat_category" ||
                        category.id == "cubbeli_derlemeleri_category" ||
                        category.id == "cubbeli_salavat_muzaafat" ||
                        category.id == "cubbeli_dugumleri_cozen" ||
                        category.id == "cubbeli_sifail_kulub" ||
                        category.id == "cubbeli_kirk_salavat" ||
                        category.id == "cubbeli_cuma_salavat" ||
                        category.id == "cubbeli_ruyet_salavat" ||
                        category.id == "cubbeli_ahzab_salavat"

                if (!category.innerTitle.isNullOrBlank() && !isSaadetudDareynFamily && category.innerTitle.trim() != category.name.trim()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = category.innerTitle,
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.5.sp,
                            lineHeight = 17.sp,
                            color = Color.White.copy(alpha = 0.90f)
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                val itemCountText = if (category.subCategories.isNotEmpty()) {
                    "${category.subCategories.size} Kategori"
                } else {
                    "${category.zikirs.size} Not"
                }

                Text(
                    text = itemCountText,
                    style = TextStyle(
                        fontFamily = LocalTurkishFontFamily.current,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                )
            }
        }
    }
}

/**
 * Screen to create or edit a category (with cover image changer box)
 */
@Composable
fun AddCategoryScreen(
    categoryType: String,
    themeColor: Color,
    editingCategory: CategoryItem? = null,
    parentCategoryId: String? = null,
    onCategorySaved: (CategoryItem) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val view = androidx.compose.ui.platform.LocalView.current

    BackHandler { onBack() }

    var categoryName by rememberSaveable { mutableStateOf(editingCategory?.name ?: "") }
    var innerTitle by rememberSaveable { mutableStateOf(editingCategory?.innerTitle ?: "") }
    var coverImageUri by rememberSaveable { mutableStateOf(editingCategory?.coverImageUri) }

    val coverPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { coverImageUri = it.toString() }
    }

    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val topBarEstimatedHeight = statusBarHeight + 56.dp
    val scrollState = rememberScrollState()
    val isScrolled by remember { derivedStateOf { scrollState.value > 0 } }

    LaunchedEffect(scrollState.isScrollInProgress) {
        com.example.MainActivity.isGlobalScrolling = scrollState.isScrollInProgress
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .filterBackground()
    ) {
        val bottomNavInset = com.example.ui.components.LocalBottomNavOverlayHeight.current
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = topBarEstimatedHeight + 16.dp,
                    bottom = 60.dp + bottomNavInset
                ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Category Name Section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Kategori İsmi",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF1E293B)
                    )
                )

                ZeroPaddingOutlinedTextField(
                    value = categoryName,
                    onValueChange = { categoryName = it },
                    placeholder = {
                        Text(
                            "Kategori adını giriniz...",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 15.sp,
                                color = Color(0xFF94A3B8)
                            )
                        )
                    },
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 15.sp,
                        color = Color(0xFF1E293B)
                    ),
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 50.dp).testTag("category_name_input"),
                    singleLine = true,
                    forceTopLeftOnSelectAll = true,
                    focusedBorderColor = themeColor,
                    unfocusedBorderColor = Color.Black.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // Inner Header Section (İç Başlık)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "İç Başlık",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF1E293B)
                    )
                )

                ZeroPaddingOutlinedTextField(
                    value = innerTitle,
                    onValueChange = { innerTitle = it },
                    placeholder = {
                        Text(
                            "İç başlığı giriniz...",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 15.sp,
                                color = Color(0xFF94A3B8)
                            )
                        )
                    },
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 15.sp,
                        color = Color(0xFF1E293B)
                    ),
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 50.dp).testTag("category_inner_title_input"),
                    singleLine = true,
                    forceTopLeftOnSelectAll = true,
                    focusedBorderColor = themeColor,
                    unfocusedBorderColor = Color.Black.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // Cover Image Changer Box Section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Kapak Görseli",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF1E293B)
                    )
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black.copy(alpha = 0.03f))
                        .border(0.6.dp, Color.Black.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
                        .clickable { coverPickerLauncher.launch("image/*") }
                        .padding(8.dp)
                        .testTag("category_cover_picker"),
                    contentAlignment = Alignment.Center
                ) {
                    if (coverImageUri != null) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            AsyncImage(
                                model = coverImageUri,
                                contentDescription = "Cover Image Preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            // Remove cover button
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(26.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFDC2626))
                                    .clickable { coverImageUri = null },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Kapağı Kaldır",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black.copy(alpha = 0.65f))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "Değiştir",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                )
                            }
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = "Upload Cover",
                                tint = Color(0xFF64748B),
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Kapak Resmi Seç / Değiştir",
                                style = TextStyle(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF64748B),
                                    fontFamily = FontFamily.Default
                                )
                            )
                        }
                    }
                }
            }

            // Save Button right below cover image box
            Button(
                onClick = {
                    com.example.util.AppHaptics.performClick(view, haptic)
                    if (categoryName.isNotBlank()) {
                        val finalInnerTitle = innerTitle.trim().ifBlank { null }
                        if (editingCategory != null) {
                            CategoryDataStore.updateCategory(
                                type = categoryType,
                                categoryId = editingCategory.id,
                                name = categoryName,
                                coverImageUri = coverImageUri,
                                innerTitle = finalInnerTitle
                            )
                            onCategorySaved(
                                editingCategory.copy(
                                    name = categoryName.trim(),
                                    coverImageUri = coverImageUri,
                                    innerTitle = finalInnerTitle
                                )
                            )
                        } else if (parentCategoryId != null) {
                            val newSub = CategoryDataStore.addSubCategory(
                                type = categoryType,
                                parentCategoryId = parentCategoryId,
                                name = categoryName,
                                coverImageUri = coverImageUri,
                                innerTitle = finalInnerTitle
                            )
                            if (newSub != null) {
                                onCategorySaved(newSub)
                            }
                        } else {
                            val newCat = CategoryDataStore.addCategory(
                                type = categoryType,
                                name = categoryName,
                                coverImageUri = coverImageUri,
                                innerTitle = finalInnerTitle
                            )
                            onCategorySaved(newCat)
                        }
                    }
                },
                enabled = categoryName.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_category_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = themeColor,
                    disabledContainerColor = themeColor.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "KAYDET",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                )
            }
        }

        // SubPageTopBar with scroll-triggered shadow effect
        SubPageTopBar(
            title = if (editingCategory != null) "Kategoriyi Düzenle" else "Kategori Ekle",
            onBack = onBack,
            showBackArrow = false,
            isScrolling = isScrolled,
            themeColor = themeColor,
            transparentBackground = true,
            titleFontSize = 20.sp,
            fontFamily = FontFamily.Default
        )
    }
}

/**
 * Category Header Card for CategoryListScreen (Kayıtlar & Ezberler)
 * Shown on pull-down gesture, styled as a card with title, category count and Add Category (+) button on the far right.
 */
@Composable
fun CategoryListHeaderCard(
    title: String,
    categoryCount: Int,
    backgroundColor: Color,
    onAddCategoryClick: () -> Unit,
    showCategoryCount: Boolean = true,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp)
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 130.dp)
            .testTag("category_list_header_card"),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth().heightIn(min = 130.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 130.dp)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Title & Count (Left)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = title.uppercase(),
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            lineHeight = 24.sp,
                            color = Color.White
                        ),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("category_list_header_title")
                    )

                    if (showCategoryCount) {
                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "$categoryCount Kategori",
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        )
                    }
                }

                // Add Category Button on the far right
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = Color.White),
                            onClick = onAddCategoryClick
                        )
                        .testTag("category_list_header_add_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Kategori Ekle",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/**
 * Category Header Card displayed at the top of CategoryDetailScreen (like SettingDetailScreen)
 * with Category Title, Zikir Count and action buttons on the right:
 * Delete (if canDelete), Edit, and Add SubCategory (+) on the FAR RIGHT.
 */
@Composable
fun CategoryDetailHeaderCard(
    category: CategoryItem,
    backgroundColor: Color,
    onAddSubCategoryClick: (() -> Unit)? = null,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    canDelete: Boolean = true,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp)
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 130.dp)
            .testTag("category_detail_header_card_${category.id}"),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (shape == RoundedCornerShape(0.dp)) 0.dp else 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth().heightIn(min = 130.dp)) {
            // Optional cover image
            val hasHeaderCover = ElementVisibilityManager.showCustomCoverImages && category.coverImageUri != null
            if (hasHeaderCover) {
                AsyncImage(
                    model = category.coverImageUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            }
            CardVisualDepthOverlay(
                hasCoverImage = hasHeaderCover,
                cornerRadius = if (shape == RoundedCornerShape(0.dp)) 0.dp else 20.dp,
                modifier = Modifier.matchParentSize()
            )

            // Category Details (Left) and Action Icons (Right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 130.dp)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Category Title & Count
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = category.name.replace(htmlRegex, "").uppercase(),
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            lineHeight = 24.sp,
                            color = Color.White
                        ),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("category_header_title_${category.id}")
                    )

                    val isSaadetudDareynFamily = category.id == "saadetud_dareyn_category" ||
                            category.id == "efdalus_salavat_category" ||
                            category.id == "cubbeli_derlemeleri_category" ||
                            category.id == "cubbeli_salavat_muzaafat" ||
                            category.id == "cubbeli_dugumleri_cozen" ||
                            category.id == "cubbeli_sifail_kulub" ||
                            category.id == "cubbeli_kirk_salavat" ||
                            category.id == "cubbeli_cuma_salavat" ||
                            category.id == "cubbeli_ruyet_salavat" ||
                            category.id == "cubbeli_ahzab_salavat"

                    if (!category.innerTitle.isNullOrBlank() && !isSaadetudDareynFamily && category.innerTitle.trim() != category.name.trim()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = category.innerTitle,
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.Normal,
                                fontSize = 13.5.sp,
                                lineHeight = 17.sp,
                                color = Color.White.copy(alpha = 0.90f)
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    val itemCountText = if (category.subCategories.isNotEmpty()) {
                        "${category.subCategories.size} Kategori"
                    } else {
                        "${category.zikirs.size} Not"
                    }

                    Text(
                        text = itemCountText,
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    )
                }

                // Right side action buttons: Edit (left), Delete (middle, if canDelete), Add (+) (far right)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Edit Category Button (Left)
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = Color.White),
                                onClick = onEditClick
                            )
                            .testTag("category_header_edit_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Kategoriyi Düzenle",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Delete Category Button (Only shown if category is not protected against deletion - in the MIDDLE)
                    if (canDelete) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = Color.White),
                                    onClick = onDeleteClick
                                )
                                .testTag("category_header_delete_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Kategoriyi Sil",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Add SubCategory Button (Placed at the far right)
                    if (onAddSubCategoryClick != null) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = Color.White),
                                    onClick = onAddSubCategoryClick
                                )
                                .testTag("category_header_add_sub_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Alt Kategori Ekle",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
